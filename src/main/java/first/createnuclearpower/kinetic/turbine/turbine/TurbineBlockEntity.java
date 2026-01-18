package first.createnuclearpower.kinetic.turbine.turbine;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.RotationIndicatorParticleData;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.utility.CreateLang;
import first.createnuclearpower.Register.BlockEntityRegister;
import first.createnuclearpower.Register.FluidRegister;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TurbineBlockEntity extends GeneratingKineticBlockEntity {

    public static final int waterColor = TextColor.parseColor("#0035aa").getOrThrow().getValue();
    public static final int steamColor = TextColor.parseColor("#686868").getOrThrow().getValue();
    private static final float steamSupplyLevel = 1000;
    private final SmartFluidTank waterTank;
    private final IFluidHandler turbineFluidHandler;
    private final IFluidHandler clockwiseTurbineFluidHandler;
    private final IFluidHandler counterclockwiseTurbineFluidHandler;
    private final Map<Long, List<Integer>> steamFlowHistory;
    private int steamSupply;

    public TurbineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.waterTank = createTank();
        this.turbineFluidHandler = new TurbineFluidHandler(this);
        this.clockwiseTurbineFluidHandler = new ClockwiseTurbineFluidHandler(this);
        this.counterclockwiseTurbineFluidHandler = new CounterclockwiseTurbineFluidHandler(this);
        this.steamFlowHistory = new HashMap<>();
        this.steamSupply = 0;
    }

    public SmartFluidTank getWaterTank() {
        return waterTank;
    }

    private SmartFluidTank createTank() {
        return new SmartFluidTank(72000, this::updateCallback);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                BlockEntityRegister.TurbineBlockEntity.get(),
                (be, context) -> be.getFluidCapability()
        );
    }

    public boolean isFan() {
        if (level != null) {
            BlockState blockState = level.getBlockState(getBlockPos());
            return blockState.hasProperty(TurbineBlock.Fan) && blockState.getValue(TurbineBlock.Fan);
        }
        return false;
    }

    public void setFan(boolean fan) {
        if (level != null) {
            BlockPos pos = getBlockPos();
            BlockState blockState = level.getBlockState(pos);
            if (blockState.hasProperty(TurbineBlock.Fan)) {
                level.setBlockAndUpdate(pos, blockState.setValue(TurbineBlock.Fan, fan));
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null) {
            if (!level.isClientSide()) {
                updateSteamSupply();
                updateGeneratedRotation();
                setChanged();
                sendData();
            } else {
                steamParticle(steamSupply);
            }
        }
    }

    private void updateSteamSupply() {
        if (level != null && !level.isClientSide()) {
            long gameTime = level.getGameTime() - 1;
            int steam = 0;
            if (this.steamFlowHistory.containsKey(gameTime)) {
                List<Integer> integerList = this.steamFlowHistory.get(gameTime);
                steam = integerList.stream().mapToInt(Integer::intValue).sum();
            }
            steamSupply = steam;
        }
    }

    public void updateCallback(FluidStack fluidStack) {
        setChanged();
        if (level != null && !level.isClientSide()) {
            sendData();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        return (int) (Math.abs(steamSupply) / steamSupplyLevel) > 0 ? 8 : 0;
    }

    @Override
    public float calculateAddedStressCapacity() {
        return (int) (Math.abs(steamSupply) / steamSupplyLevel) * 16384 * 4;
    }

    public IFluidHandler getFluidCapability() {
        return turbineFluidHandler;
    }

    public IFluidHandler getClockwiseTurbineFluidHandler() {
        return clockwiseTurbineFluidHandler;
    }

    public IFluidHandler getCounterclockwiseTurbineFluidHandler() {
        return counterclockwiseTurbineFluidHandler;
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (compound.contains("waterTank")) {
            waterTank.readFromNBT(registries, compound.getCompound("waterTank"));
        }
        if (compound.contains("steamSupply")) {
            steamSupply = compound.getInt("steamSupply");
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("waterTank", waterTank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("steamSupply", steamSupply);
    }

    public static class TurbineFluidHandler implements IFluidHandler {

        TurbineBlockEntity self;

        public TurbineFluidHandler(TurbineBlockEntity self) {
            this.self = self;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int tank) {
            return self.waterTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return self.waterTank.getCapacity();
        }

        @Override
        public int fill(@NotNull FluidStack stack, @NotNull FluidAction action) {
            int filled = 0;
            if (isSteamFluid(stack)) {
                filled = stack.getAmount();
                FluidStack waterStack = new FluidStack(Fluids.WATER, filled);
                filled = self.waterTank.fill(waterStack, action);
            } else if (isWaterFluid(stack)) {
                filled = self.waterTank.fill(stack, action);
            }
            if (filled > 0 && action.execute()) {
                self.setChanged();
                self.sendData();
            }
            return filled;
        }

        @Override
        public @NotNull FluidStack drain(@NotNull FluidStack stack, @NotNull FluidAction action) {
            FluidStack drained = FluidStack.EMPTY;
            if (isWaterFluid(stack)) {
                drained = self.waterTank.drain(stack, action);
                if (!drained.isEmpty() && action.execute()) {
                    self.setChanged();
                    self.sendData();
                }
            }
            return drained;
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, @NotNull FluidAction action) {
            FluidStack drained = self.waterTank.drain(maxDrain, action);
            if (!drained.isEmpty() && action.execute()) {
                self.setChanged();
                self.sendData();
            }
            return drained;
        }

        @Override
        public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            return isSteamFluid(stack) || isWaterFluid(stack);
        }

        public boolean isSteamFluid(FluidStack stack) {
            FluidType fluidType = stack.getFluid().getFluidType();
            return fluidType == FluidRegister.Steam.getType();
        }

        public boolean isWaterFluid(FluidStack stack) {
            FluidType fluidType = stack.getFluid().getFluidType();
            return fluidType == Fluids.WATER.getFluidType();
        }

    }

    public static class ClockwiseTurbineFluidHandler extends TurbineFluidHandler {

        public ClockwiseTurbineFluidHandler(TurbineBlockEntity self) {
            super(self);
        }

        @Override
        public int fill(@NotNull FluidStack stack, @NotNull FluidAction action) {
            int filled = super.fill(stack, action);
            if (filled > 0 && action.execute() && isSteamFluid(stack)) {
                Level level = self.level;
                if (level != null && !level.isClientSide() && self.isFan()) {
                    long gameTime = level.getGameTime();
                    if (!self.steamFlowHistory.containsKey(gameTime)) {
                        ArrayList<Integer> integers = new ArrayList<>();
                        integers.add(filled);
                        self.steamFlowHistory.put(gameTime, integers);
                    } else {
                        self.steamFlowHistory.get(gameTime).add(filled);
                    }
                }
            }
            return filled;
        }

    }

    public static class CounterclockwiseTurbineFluidHandler extends TurbineFluidHandler {

        public CounterclockwiseTurbineFluidHandler(TurbineBlockEntity self) {
            super(self);
        }

        @Override
        public int fill(@NotNull FluidStack stack, @NotNull FluidAction action) {
            int filled = super.fill(stack, action);
            if (filled > 0 && action.execute() && isSteamFluid(stack) && self.isFan()) {
                Level level = self.level;
                if (level != null && !level.isClientSide()) {
                    long gameTime = level.getGameTime();
                    if (!self.steamFlowHistory.containsKey(gameTime)) {
                        ArrayList<Integer> integers = new ArrayList<>();
                        integers.add(-filled);
                        self.steamFlowHistory.put(gameTime, integers);
                    } else {
                        self.steamFlowHistory.get(gameTime).add(-filled);
                    }
                    //self.steamParticle(false, filled);
                }
            }
            return filled;
        }

    }

    public void steamParticle(int size) {
        BlockState state = this.getBlockState();
        Block block = state.getBlock();
        if (size != 0 && getGeneratedSpeed() != 0 && block instanceof KineticBlock kineticBlock) {
            Direction.Axis axis = kineticBlock.getRotationAxis(state);
            BlockPos pos = getBlockPos();
            Vec3 center = pos.getCenter();
            if (getLevel() instanceof ClientLevel clientLevel && axis != null) {
                RandomSource random = clientLevel.getRandom();
                int lifeSpan = 10;
                float radius = 1.5f;
                for (int i = 0; i < Math.max(Math.abs(size) / 1000, 1); i++) {
                    float speed = 0.5f * (random.nextFloat() * 0.75f + 0.25f) * getGeneratedSpeed();
                    RotationIndicatorParticleData particleData = new RotationIndicatorParticleData(
                            random.nextBoolean() ? waterColor : steamColor,
                            speed,
                            radius,
                            radius * 0.5f,
                            lifeSpan,
                            axis
                    );
                    clientLevel.addParticle(
                            particleData,
                            center.x() + (random.nextFloat() - 0.5f),
                            center.y() + (random.nextFloat() - 0.5f),
                            center.z() + (random.nextFloat() - 0.5f),
                            0,
                            0,
                            0
                    );
                }
            }
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        int turbineLevel = (int) (Math.abs(steamSupply) / steamSupplyLevel);
        CreateLang.text("涡轮状态：").style(ChatFormatting.WHITE)
                .space()
                .add(CreateLang.text(turbineLevel != 0 ? "等级 " + turbineLevel : "空闲").style(ChatFormatting.GREEN))
                .forGoggles(tooltip);
        CreateLang.text("有效蒸汽流量").style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
        CreateLang.number(Math.abs(steamSupply)).style(ChatFormatting.BLUE)
                .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.BLUE))
                .add(CreateLang.text(" / ").style(ChatFormatting.GRAY))
                .add(CreateLang.text("每tick").style(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 2);
        CreateLang.text("水箱状态").style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
        CreateLang.number(waterTank.getFluidAmount()).style(ChatFormatting.GOLD)
                .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.GOLD))
                .add(CreateLang.text(" / ").style(ChatFormatting.GRAY))
                .add(CreateLang.number(waterTank.getCapacity()).style(ChatFormatting.DARK_GRAY))
                .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 2);
        CreateLang.text("")
                .forGoggles(tooltip);
        float abs = Math.abs(getGeneratedSpeed() * calculateAddedStressCapacity());
        if (abs != 0) {
            CreateLang.text("应力量：").style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);
            CreateLang.number(abs).style(ChatFormatting.AQUA)
                    .add(CreateLang.text("su").style(ChatFormatting.AQUA))
                    .space()
                    .add(CreateLang.text("当前速度应力值").style(ChatFormatting.DARK_GRAY))
                    .forGoggles(tooltip, 2);
        } else {
            CreateLang.text("当前蒸汽流量不足以驱动涡轮").style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);
        }
        if (!this.isFan()) {
            CreateLang.text("涡轮缺少扇叶").style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);
        }
        return true;
    }

}