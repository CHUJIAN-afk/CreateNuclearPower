package first.createnuclearpower.mixin.minecraft;

import first.createnuclearpower.attachment.NuclearPollution;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeColors.class)
public class BiomeColorsMixin {

    @Inject(
            method = "getAverageColor",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void modifyBlockPosForRadiation(BlockAndTintGetter level, BlockPos blockPos, ColorResolver colorResolver, CallbackInfoReturnable<Integer> cir) {
        int value = cir.getReturnValue();
        cir.setReturnValue(NuclearPollution.getPollutionMixColor(blockPos, value));
    }

}
