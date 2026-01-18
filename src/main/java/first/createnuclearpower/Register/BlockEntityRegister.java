package first.createnuclearpower.Register;

import com.simibubi.create.content.kinetics.base.ShaftVisual;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import first.createnuclearpower.kinetic.fissionUnit.FissionUnitBlockEntity;
import first.createnuclearpower.kinetic.fissionUnit.FissionUnitBlockEntityRenderer;
import first.createnuclearpower.kinetic.solarEvaporator.SolarEvaporatorBlockEntity;
import first.createnuclearpower.kinetic.solarEvaporator.SolarEvaporatorBlockEntityRenderer;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlockEntity;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlockEntityRenderer;
import first.createnuclearpower.kinetic.turbine.turbineStructure.TurbineStructureBlockEntity;

import static first.createnuclearpower.CreateNuclearPower.Registrate;

public class BlockEntityRegister {

    public static final BlockEntityEntry<FissionUnitBlockEntity> FissionUnitBlockEntity =
            Registrate.blockEntity("fission_unit_block_entity", FissionUnitBlockEntity::new)
                    .validBlock(BlockRegister.FissionUnit)
                    .renderer(() -> FissionUnitBlockEntityRenderer::new)
                    .register();

    public static final BlockEntityEntry<SolarEvaporatorBlockEntity> SolarEvaporatorBlockEntity =
            Registrate.blockEntity("solar_evaporator_block_entity", SolarEvaporatorBlockEntity::new)
                    .validBlock(BlockRegister.SolarEvaporator)
                    .renderer(() -> SolarEvaporatorBlockEntityRenderer::new)
                    .register();


    public static final BlockEntityEntry<TurbineBlockEntity> TurbineBlockEntity =
            Registrate.blockEntity("turbine_block_entity", TurbineBlockEntity::new)
                    .visual(() -> ShaftVisual::new)
                    .validBlock(BlockRegister.Turbine)
                    .renderer(() -> TurbineBlockEntityRenderer::new)
                    .register();

    public static final BlockEntityEntry<TurbineStructureBlockEntity> TurbineStructureBlockEntity =
            Registrate.blockEntity("turbine_structure_block_entity", TurbineStructureBlockEntity::new)
                    .validBlock(BlockRegister.TurbineStructure)
                    //.renderer(() -> FissionUnitBlockEntityRenderer::new)
                    .register();


    public static void register() {

    }

}
