package first.createnuclearpower.mixin.minecraft;


import first.createnuclearpower.attachment.NuclearPollution;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {

    @Inject(
            method = "getSkyColor",
            at = @At("RETURN"),
            cancellable = true
    )
    private void getSkyColor(Vec3 pos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
        Vec3 skyColor = NuclearPollution.getPollutionMixColor(cir.getReturnValue());
        cir.setReturnValue(skyColor);
    }

    @Inject(
            method = "getCloudColor",
            at = @At("RETURN"),
            cancellable = true
    )
    private void getCloudColor(float partialTick, CallbackInfoReturnable<Vec3> cir) {
        Vec3 skyColor = NuclearPollution.getPollutionMixColor(cir.getReturnValue());
        cir.setReturnValue(skyColor);
    }

}
