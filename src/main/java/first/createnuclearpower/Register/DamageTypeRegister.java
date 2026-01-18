package first.createnuclearpower.Register;

import com.simibubi.create.foundation.damageTypes.DamageTypeBuilder;
import first.createnuclearpower.CreateNuclearPower;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;

public class DamageTypeRegister {

    public static final ResourceKey<DamageType>
            Radiation = key("radiation");


    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, CreateNuclearPower.rl(name));
    }

    public static void bootstrap(BootstrapContext<DamageType> ctx) {
        new DamageTypeBuilder(Radiation).scaling(DamageScaling.ALWAYS).register(ctx);
        //new DamageTypeBuilder(FAN_LAVA).effects(DamageEffects.BURNING).register(ctx);
    }

}
