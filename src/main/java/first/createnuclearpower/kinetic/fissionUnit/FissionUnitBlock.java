package first.createnuclearpower.kinetic.fissionUnit;

import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.block.IBE;
import first.createnuclearpower.Register.BlockEntityRegister;
import first.createnuclearpower.Register.BlockRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class FissionUnitBlock extends KineticBlock implements IBE<FissionUnitBlockEntity>, SpecialBlockItemRequirement, IProxyHoveringInformation {

    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");
    public static final EnumProperty<FluidTankBlock.Shape> SHAPE = EnumProperty.create("shape", FluidTankBlock.Shape.class);

    public FissionUnitBlock(Properties properties) {
        super(properties.noOcclusion());
    }

    @Override
    public void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos otherPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, otherPos, isMoving);
        boolean above = level.getBlockState(pos.above()).is(BlockRegister.FissionUnit);
        boolean below = level.getBlockState(pos.below()).is(BlockRegister.FissionUnit);
        if (above && below) {
            level.setBlockAndUpdate(pos, state.setValue(TOP, false).setValue(BOTTOM, false));
        } else if (above) {
            level.setBlockAndUpdate(pos, state.setValue(TOP, false).setValue(BOTTOM, true));
        } else if (below) {
            level.setBlockAndUpdate(pos, state.setValue(TOP, true).setValue(BOTTOM, false));
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TOP, BOTTOM, SHAPE);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, BlockEntity blockEntity) {
        List<ItemStack> list = new ArrayList<>();
        list.add(BlockRegister.FissionUnit.asStack());
        return new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, list);
    }

    @Override
    public void onRemove(BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public Class<FissionUnitBlockEntity> getBlockEntityClass() {
        return FissionUnitBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FissionUnitBlockEntity> getBlockEntityType() {
        return BlockEntityRegister.FissionUnitBlockEntity.get();
    }

    @Override
    public BlockPos getInformationSource(Level level, BlockPos pos, BlockState state) {
        if (level != null && level.getBlockEntity(pos) instanceof FissionUnitBlockEntity fissionUnitBlockEntity) {
            if (fissionUnitBlockEntity.getControllerBE() instanceof FissionUnitBlockEntity fissionUnitBlock) {
                return fissionUnitBlock.getBlockPos();
            }
        }
        return pos;
    }


    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

}
