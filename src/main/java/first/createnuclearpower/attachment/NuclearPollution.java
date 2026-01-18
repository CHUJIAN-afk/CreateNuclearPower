package first.createnuclearpower.attachment;

import first.createnuclearpower.Register.AttachmentRegister;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public record NuclearPollution(Map<BlockPos, Float> nuclearPollutionData) implements INBTSerializable<CompoundTag>, AttachmentSyncHandler<NuclearPollution> {

    public NuclearPollution() {
        this(new ConcurrentHashMap<>());
    }

    /**
     * 计算给定位置的总辐射值，并将其与原始颜色混合
     * @param blockPos 要计算辐射值的位置
     * @param color    原始颜色值
     * @return 混合后的颜色值
     */
    @OnlyIn(Dist.CLIENT)
    public static int getPollutionMixColor(BlockPos blockPos, int color) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel clientLevel = minecraft.level;
        if (clientLevel != null) {
            float pollution = calculateTotalRadiation(clientLevel, blockPos.getCenter());
            if (pollution > 0) {
                Vec3 grayColor = new Vec3(0.3, 0.3, 0.3);
                float mix = Math.min(pollution / 5, 1.0f);
                int r = color >> 16 & 0xFF;
                int g = color >> 8 & 0xFF;
                int b = color & 0xFF;
                int newR = (int) (r * (1 - mix) + grayColor.x * 255 * mix);
                int newG = (int) (g * (1 - mix) + grayColor.y * 255 * mix);
                int newB = (int) (b * (1 - mix) + grayColor.z * 255 * mix);
                return newR << 16 | newG << 8 | newB;
            }
        }
        return color;
    }

    /**
     * 计算玩家当前位置的总辐射值，并将其与原始颜色混合
     * @param origin 原始颜色值
     * @return 混合后的颜色值
     */
    @OnlyIn(Dist.CLIENT)
    public static Vec3 getPollutionMixColor(Vec3 origin) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player != null) {
            Level level = player.level();
            float pollution = calculateTotalRadiation(level, player.getBoundingBox().getCenter());
            if (pollution > 0) {
                //int color = TextColor.parseColor("#0035aa").getOrThrow().getValue();
                Vec3 grayColor = new Vec3(0.3, 0.3, 0.3);
                float mixFactor = Math.min(pollution / (float) 250, 1.0f);
                double r = origin.x * (1 - mixFactor) + grayColor.x * mixFactor;
                double g = origin.y * (1 - mixFactor) + grayColor.y * mixFactor;
                double b = origin.z * (1 - mixFactor) + grayColor.z * mixFactor;
                return new Vec3(r, g, b);
            }
        }
        return origin;
    }

    /**
     * 计算给定位置的总辐射值
     * @param level      世界级别
     * @param queryCenter 查询位置的中心坐标
     * @return 总辐射值
     */
    public static float calculateTotalRadiation(Level level, Vec3 queryCenter) {
        float totalRadiation = 0;
        if (level.hasData(AttachmentRegister.NuclearPollutionData)) {
            NuclearPollution data = level.getData(AttachmentRegister.NuclearPollutionData);
            for (Map.Entry<BlockPos, Float> entry : data.nuclearPollutionData.entrySet()) {
                BlockPos sourcePos = entry.getKey();
                float sourceStrength = entry.getValue();
                double distance = queryCenter.distanceToSqr(sourcePos.getCenter());
                if (distance > 0) {
                    totalRadiation += (float) (sourceStrength / distance);
                } else {
                    totalRadiation += sourceStrength;
                }
            }
        }
        return totalRadiation;
    }

    /**
     * 获取给定位置的总辐射值
     * @param blockPos 要查询的位置
     * @return 总辐射值
     */
    public float getNuclearPollution(BlockPos blockPos) {
        return nuclearPollutionData.getOrDefault(blockPos, 0f);
    }

    /**
     * 设置给定位置的总辐射值
     * @param blockPos       要设置的位置
     * @param nuclearPollution 要设置的辐射值
     */
    public void setNuclearPollution(BlockPos blockPos, float nuclearPollution) {
        if (nuclearPollution <= 0) {
            this.nuclearPollutionData.remove(blockPos);
        }
        this.nuclearPollutionData.put(blockPos, nuclearPollution);
    }

    /**
     * 增加给定位置的总辐射值
     *
     * @param blockPos         要增加的位置
     * @param nuclearPollution 要增加的辐射值
     */
    public void addNuclearPollution(BlockPos blockPos, int nuclearPollution) {
        setNuclearPollution(blockPos, getNuclearPollution(blockPos) + nuclearPollution);
    }

    /**
     * 减少给定位置的总辐射值
     *
     * @param blockPos         要减少的位置
     * @param nuclearPollution 要减少的辐射值
     */
    public void shrinkNuclearPollution(BlockPos blockPos, int nuclearPollution) {
        setNuclearPollution(blockPos, getNuclearPollution(blockPos) - nuclearPollution);
    }

    @Override
    public @UnknownNullability CompoundTag serializeNBT(HolderLookup.@NotNull Provider provider) {
        CompoundTag tag = new CompoundTag();
        ListTag listTag = new ListTag();
        for (Map.Entry<BlockPos, Float> entry : nuclearPollutionData.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putLong("pos", entry.getKey().asLong());
            entryTag.putFloat("value", entry.getValue());
            listTag.add(entryTag);
        }
        tag.put("pollution_data", listTag);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.@NotNull Provider provider, CompoundTag compoundTag) {
        nuclearPollutionData.clear();
        if (compoundTag.contains("pollution_data", Tag.TAG_LIST)) {
            ListTag listTag = compoundTag.getList("pollution_data", Tag.TAG_COMPOUND);
            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag entryTag = listTag.getCompound(i);
                BlockPos pos = BlockPos.of(entryTag.getLong("pos"));
                float value = entryTag.getFloat("value");
                nuclearPollutionData.put(pos, value);
            }
        }
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf, NuclearPollution data, boolean clientPacket) {
        Map<BlockPos, Float> map = data.nuclearPollutionData();
        buf.writeVarInt(map.size());
        for (Map.Entry<BlockPos, Float> entry : map.entrySet()) {
            buf.writeBlockPos(entry.getKey());
            buf.writeFloat(entry.getValue());
        }
    }

    @Override
    public @NotNull NuclearPollution read(@NotNull IAttachmentHolder holder, @NotNull RegistryFriendlyByteBuf buf, @Nullable NuclearPollution existingData) {
        NuclearPollution data = new NuclearPollution();
        int size = buf.readVarInt();
        for (int i = 0; i < size; i++) {
            data.nuclearPollutionData().put(buf.readBlockPos(), buf.readFloat());
        }
        return data;
    }

}
