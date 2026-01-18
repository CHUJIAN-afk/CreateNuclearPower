package first.createnuclearpower.mixin.minecraft;

import com.mojang.blaze3d.systems.RenderSystem;
import first.createnuclearpower.attachment.NuclearPollution;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {

    @Shadow private static float fogRed;

    @Shadow private static float fogGreen;

    @Shadow private static float fogBlue;

    @Inject(
            method = "levelFogColor",
            at = @At("HEAD")
    )
    private static void levelFogColor(CallbackInfo ci) {
        Vec3 vec3 = new Vec3(fogRed, fogGreen, fogBlue);
        Vec3 pollutionColor = NuclearPollution.getPollutionMixColor(vec3);
        RenderSystem.setShaderFogColor((float) pollutionColor.x, (float) pollutionColor.y * 1.5f, (float) pollutionColor.z);
    }

}
