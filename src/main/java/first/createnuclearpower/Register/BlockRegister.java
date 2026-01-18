package first.createnuclearpower.Register;


import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.BlockStateGen;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import first.createnuclearpower.kinetic.fissionUnit.FissionUnitBlock;
import first.createnuclearpower.kinetic.solarEvaporator.SolarEvaporatorBlock;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlock;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlockItem;
import first.createnuclearpower.kinetic.turbine.turbineStructure.TurbineStructureBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import static com.simibubi.create.api.behaviour.display.DisplaySource.displaySource;
import static com.simibubi.create.foundation.data.ModelGen.customItemModel;
import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;
import static first.createnuclearpower.CreateNuclearPower.Registrate;

public class BlockRegister {

    public static final BlockEntry<TurbineBlock> Turbine =
            Registrate.block("turbine", TurbineBlock::new)
                    .initialProperties(SharedProperties::netheriteMetal)
                    .properties(p -> p.mapColor(MapColor.COLOR_BLACK))
                    .properties(BlockBehaviour.Properties::noOcclusion)
                    .transform(pickaxeOnly())
                    .blockstate((c, p) -> BlockStateGen.axisBlock(c, p, s -> AssetLookup.partialBaseModel(c, p)))
                    .item(TurbineBlockItem::new)
                    .transform(customItemModel())
                    .register();

    public static final BlockEntry<SolarEvaporatorBlock> SolarEvaporator =
            Registrate.block("solar_evaporator", SolarEvaporatorBlock::new)
                    .initialProperties(SharedProperties::softMetal)
                    .properties(p -> p.mapColor(MapColor.COLOR_GRAY))
                    .transform(pickaxeOnly())
                    .item(BlockItem::new)
                    .model((c, p) -> p.blockItem(c, "/item"))
                    .build()
                    .register();

    public static final BlockEntry<FissionUnitBlock> FissionUnit =
            Registrate.block("fission_unit", FissionUnitBlock::new)
                    .initialProperties(SharedProperties::netheriteMetal)
                    .properties(p -> p.mapColor(MapColor.COLOR_GRAY))
                    .transform(pickaxeOnly())
                    .transform(displaySource(DisplaySourceRegister.ThermalLoadFactor))
                    .item(BlockItem::new)
                    .model((c, p) -> p.blockItem(c, "/item"))
                    .build()
                    .register();

    public static final BlockEntry<Block> Graphite =
            Registrate.block("graphite", Block::new)
                    .initialProperties(SharedProperties::netheriteMetal)
                    .properties(p -> p.mapColor(MapColor.COLOR_BLACK))
                    .transform(pickaxeOnly())
                    .item(BlockItem::new)
                    .model((c, p) -> p.blockItem(c, "/item"))
                    .build()
                    .register();

    public static final BlockEntry<TurbineStructureBlock> TurbineStructure =
            Registrate.block("turbine_structure", TurbineStructureBlock::new)
                    .initialProperties(SharedProperties::netheriteMetal)
                    .properties(p -> p.mapColor(MapColor.COLOR_BLACK))
                    .transform(pickaxeOnly())
                    .register();

    public static void register() {
        //AllBlocks.LARGE_WATER_WHEEL;
    }

}
