package first.createnuclearpower.Register;

import com.simibubi.create.api.boiler.BoilerHeater;
import first.createnuclearpower.kinetic.fissionUnit.FissionUnitBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class BoilerHeaterRegister {

    public static void init() {
        BoilerHeater.REGISTRY.register(BlockRegister.FissionUnit.get(), BoilerHeaterRegister::fissionUnit);
    }

    public static int fissionUnit(Level level, BlockPos pos, BlockState state) {
        int heat = 0;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FissionUnitBlockEntity fissionUnitBlockEntity) {
            double temperature = fissionUnitBlockEntity.getTemperature();
            heat += (int) (temperature / 250);
        }
        return heat;
    }

}
