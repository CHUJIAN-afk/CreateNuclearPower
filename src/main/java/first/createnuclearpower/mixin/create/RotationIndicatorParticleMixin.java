package first.createnuclearpower.mixin.create;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.base.RotationIndicatorParticle;
import com.simibubi.create.content.kinetics.base.RotationIndicatorParticleData;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlockEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RotationIndicatorParticle.Factory.class)
public class RotationIndicatorParticleMixin {

    @WrapOperation(
            method = "createParticle(Lcom/simibubi/create/content/kinetics/base/RotationIndicatorParticleData;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/content/equipment/goggles/GogglesItem;isWearingGoggles(Lnet/minecraft/world/entity/player/Player;)Z"
            )
    )
    private boolean isWearingGoggles(Player predicate, Operation<Boolean> original, @Local(argsOnly = true) RotationIndicatorParticleData data) {
        int color = ((RotationIndicatorParticleDataAccessor) data).getColor();
        if (color == TurbineBlockEntity.steamColor || color == TurbineBlockEntity.waterColor) {
            return true;
        }
        return original.call(predicate);
    }

}
