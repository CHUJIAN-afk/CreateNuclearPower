package first.createnuclearpower.event;

import first.createnuclearpower.CreateNuclearPower;
import first.createnuclearpower.Register.AttachmentRegister;
import first.createnuclearpower.attachment.NuclearPollution;
import first.createnuclearpower.kinetic.fissionUnit.FissionUnitBlockEntity;
import first.createnuclearpower.kinetic.solarEvaporator.SolarEvaporatorBlockEntity;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlockEntity;
import first.createnuclearpower.kinetic.turbine.turbineStructure.TurbineStructureBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.Map;

@EventBusSubscriber(modid = CreateNuclearPower.MODID)
public class Event {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        FissionUnitBlockEntity.getFluidCapability(event);
        TurbineBlockEntity.registerCapabilities(event);
        TurbineStructureBlockEntity.getFluidCapability(event);
        SolarEvaporatorBlockEntity.getFluidCapability(event);
    }

    @SubscribeEvent
    public static void entityTickEvent(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity livingEntity && livingEntity.tickCount % 10 == 0) {
            Level level = livingEntity.level();
            if (!level.isClientSide()) {
                float pollution = NuclearPollution.calculateTotalRadiation(level, livingEntity.getBoundingBox().getCenter());
                if (pollution > 5) {
                    livingEntity.hurt(livingEntity.damageSources().generic(), pollution * 0.05f);
                }
            }
        }
    }

    @SubscribeEvent
    public static void entityJoinLevelEvent(FinalizeSpawnEvent event) {
        Entity entity = event.getEntity();
        Level level = entity.level();
        if (!level.isClientSide() && event.getSpawnType().equals(MobSpawnType.NATURAL)) {
            if (NuclearPollution.calculateTotalRadiation(level, entity.getBoundingBox().getCenter()) > 5) {
                event.setSpawnCancelled(true);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void levelTickEvent(LevelTickEvent.Post event) {
        Level level = event.getLevel();
        if (!level.isClientSide()) {
            if (!level.hasData(AttachmentRegister.NuclearPollutionData)) {
                level.setData(AttachmentRegister.NuclearPollutionData, new NuclearPollution());
            }
            NuclearPollution data = level.getData(AttachmentRegister.NuclearPollutionData);
            Map<BlockPos, Float> nuclearPollutionData = data.nuclearPollutionData();
            double pow = Math.pow(0.5, 1.0 / 24000.0);
            nuclearPollutionData.entrySet().forEach(entry -> {
                float pollution = entry.getValue();
                float newValue = (float) (pollution * pow);
                if (newValue <= 0) {
                    nuclearPollutionData.remove(entry.getKey());
                } else {
                    entry.setValue(newValue);
                }
            });
            level.syncData(AttachmentRegister.NuclearPollutionData);
        }
    }

}


