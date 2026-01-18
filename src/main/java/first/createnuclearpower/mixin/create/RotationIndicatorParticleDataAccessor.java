package first.createnuclearpower.mixin.create;


import com.simibubi.create.content.kinetics.base.RotationIndicatorParticleData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RotationIndicatorParticleData.class)
public interface RotationIndicatorParticleDataAccessor {

    @Accessor("color")
    int getColor();

}
