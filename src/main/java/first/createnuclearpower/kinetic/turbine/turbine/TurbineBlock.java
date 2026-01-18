package first.createnuclearpower.kinetic.turbine.turbine;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.block.IBE;
import first.createnuclearpower.Register.BlockEntityRegister;
import first.createnuclearpower.Register.BlockRegister;
import first.createnuclearpower.Register.ItemRegister;
import first.createnuclearpower.kinetic.turbine.turbineStructure.TurbineStructureBlock;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class TurbineBlock extends RotatedPillarKineticBlock implements IBE<TurbineBlockEntity>, SpecialBlockItemRequirement {

    public static final BooleanProperty Fan = BooleanProperty.create("fan");

    public TurbineBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(Fan, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(Fan);
    }

    public Direction.Axis getAxisForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state != null && state.hasProperty(AXIS)) {
            return state.getValue(AXIS);
        }
        return null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        BlockPos pos = context.getClickedPos();
        if (state != null && state.hasProperty(AXIS)) {
            Direction.Axis axis = state.getValue(AXIS);
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (axis.choose(x, y, z) != 0) {
                            continue;
                        }
                        BlockPos offset = new BlockPos(x, y, z);
                        if (offset.equals(BlockPos.ZERO)) {
                            continue;
                        }
                        BlockState occupiedState = context.getLevel().getBlockState(pos.offset(offset));
                        if (!occupiedState.canBeReplaced()) {
                            return null;
                        }
                    }
                }
            }
        }
        return state;
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, @NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        if (stack.is(ItemRegister.TurbineFan) && !level.isClientSide() && stack.getCount() > 0) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof TurbineBlockEntity turbineBlockEntity && !turbineBlockEntity.isFan()) {
                turbineBlockEntity.setFan(true);
                AllSoundEvents.WRENCH_ROTATE.playOnServer(level, pos);
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                player.swing(hand, true);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected @NotNull List<ItemStack> getDrops(@NotNull BlockState state, LootParams.@NotNull Builder params) {
        List<ItemStack> itemStacks = super.getDrops(state, params);
        if (state.hasProperty(Fan) && state.getValue(Fan)) {
            itemStacks.add(ItemRegister.TurbineFan.asStack());
        }
        return itemStacks;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide() && context.getPlayer() instanceof Player player) {
            BlockPos pos = context.getClickedPos();
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof TurbineBlockEntity turbineBlockEntity) {
                if (turbineBlockEntity.isFan()) {
                    turbineBlockEntity.setFan(false);
                    player.swing(context.getHand(), true);
                    AllSoundEvents.WRENCH_ROTATE.playOnServer(level, pos);
                    if (!player.isCreative()) {
                        player.getInventory().placeItemBackInInventory(ItemRegister.TurbineFan.asStack());
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return super.onSneakWrenched(state, context);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, 1);
    }

    @Override
    public void tick(BlockState pState, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource randomSource) {
        Direction.Axis axis = pState.getValue(AXIS);
        Block structureBlock = BlockRegister.TurbineStructure.get();
        DirectionProperty facingProperty = TurbineStructureBlock.FACING;
        for (Direction side : Iterate.directions) {
            if (side.getAxis() == axis) {
                continue;
            }
            for (boolean secondary : Iterate.falseAndTrue) {
                Direction targetSide = secondary ? side.getClockWise(axis) : side;
                BlockPos structurePos = (secondary ? pos.relative(side) : pos).relative(targetSide);
                BlockState occupiedState = level.getBlockState(structurePos);
                Direction requiredFacing = targetSide.getOpposite();
                BlockState requiredStructure = structureBlock.defaultBlockState().setValue(facingProperty, requiredFacing);
                if (occupiedState.is(structureBlock) && occupiedState.getValue(facingProperty) == requiredFacing) {
                    continue;
                }
                if (!occupiedState.canBeReplaced() && !occupiedState.is(structureBlock)) {
                    level.destroyBlock(pos, false);
                    return;
                }
                level.setBlockAndUpdate(structurePos, requiredStructure);
            }
        }
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (world.isClientSide || state.getBlock() == newState.getBlock() || isMoving) {
            super.onRemove(state, world, pos, newState, isMoving);
            return;
        }
        Direction.Axis axis = state.getValue(AXIS);
        Block structureBlock = BlockRegister.TurbineStructure.get();

        for (Direction side : Iterate.directions) {
            if (side.getAxis() == axis)
                continue;
            for (boolean secondary : Iterate.falseAndTrue) {
                Direction targetSide = secondary ? side.getClockWise(axis) : side;
                BlockPos structurePos = (secondary ? pos.relative(side) : pos).relative(targetSide);
                if (world.getBlockState(structurePos).is(structureBlock)) {
                    world.destroyBlock(structurePos, false);
                }
            }
        }
        super.onRemove(state, world, pos, newState, false);
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState pState) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntityType<? extends TurbineBlockEntity> getBlockEntityType() {
        return BlockEntityRegister.TurbineBlockEntity.get();
    }

    @Override
    public Class<TurbineBlockEntity> getBlockEntityClass() {
        return TurbineBlockEntity.class;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public float getParticleTargetRadius() {
        return 2.5f;
    }

    @Override
    public float getParticleInitialRadius() {
        return 2.25f;
    }

    @Override
    public boolean isFlammable(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull Direction direction) {
        return false;
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, BlockEntity blockEntity) {
        List<ItemStack> list = new ArrayList<>();
        list.add(BlockRegister.Turbine.asStack());
        if (state.hasProperty(Fan) && state.getValue(Fan)) {
            list.add(ItemRegister.TurbineFan.asStack());
        }
        return new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, list);
    }

}