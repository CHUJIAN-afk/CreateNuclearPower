package first.createnuclearpower.kinetic.turbine.turbineStructure;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import first.createnuclearpower.Register.BlockEntityRegister;
import first.createnuclearpower.Register.BlockRegister;
import first.createnuclearpower.Register.ItemRegister;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlock;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;

public class TurbineStructureBlock extends DirectionalBlock implements IBE<TurbineStructureBlockEntity>, IWrenchable, IProxyHoveringInformation {

    public static final MapCodec<TurbineStructureBlock> CODEC = simpleCodec(TurbineStructureBlock::new);

    public TurbineStructureBlock(Properties properties) {
        super(properties.noOcclusion());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        super.createBlockStateDefinition(pBuilder.add(FACING));
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public PushReaction getPistonPushReaction(@NotNull BlockState state) {
        return PushReaction.BLOCK;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockPos masterPos = getMaster(level, pos, state);
        BlockState masterState = level.getBlockState(masterPos);
        if (masterState.getBlock() instanceof TurbineBlock turbineBlock) {
            context = new UseOnContext(level, context.getPlayer(), context.getHand(), context.getItemInHand(),
                    new BlockHitResult(context.getClickLocation(), context.getClickedFace(), masterPos, context.isInside()));
            turbineBlock.onWrenched(masterState, context);
        }
        return InteractionResult.PASS;
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        // 假设 AllBlocks.TurbineFan.get() 对应 TurbineBlock
        return BlockRegister.Turbine.get().asItem().getDefaultInstance();
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        BlockPos clickedPos = context.getClickedPos();
        Level level = context.getLevel();
        if (stillValid(level, clickedPos, state, false)) {
            BlockPos masterPos = getMaster(level, clickedPos, state);
            context = new UseOnContext(level, context.getPlayer(), context.getHand(), context.getItemInHand(),
                    new BlockHitResult(context.getClickLocation(), context.getClickedFace(), masterPos, context.isInside()));
            state = level.getBlockState(masterPos);
        }
        return IWrenchable.super.onSneakWrenched(state, context);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(ItemRegister.TurbineFan) && !level.isClientSide() && stack.getCount() > 0) {
            BlockEntity blockEntity = level.getBlockEntity(getMaster(level, pos, state));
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
        return ItemInteractionResult.FAIL;
    }

    /**
     * 当结构方块被移除时，无条件地递归找到主方块（涡轮）并破坏它。
     * 移除 stillValid 检查以确保破坏传递，解决角落方块破坏 Bug。
     */
    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        // 只有当方块被替换为不同方块或被活塞移动时才执行
        if (pState.getBlock() != pNewState.getBlock() && !pIsMoving) {
            // 递归查找 Master Block 的位置
            BlockPos masterPos = getMaster(pLevel, pPos, pState);

            // 检查 MasterPos 上的方块是否是 TurbineBlock，如果是，则破坏它。
            if (pLevel.getBlockState(masterPos).is(BlockRegister.Turbine.get())) {
                // 破坏主方块，主方块的 onRemove 会处理所有剩余的结构方块
                pLevel.destroyBlock(masterPos, true);
            }
        }
        super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
        if (stillValid(pLevel, pPos, pState, false)) {
            BlockPos masterPos = getMaster(pLevel, pPos, pState);
            // 设置主方块的破坏动画进度为 -1 (移除动画)
            pLevel.destroyBlockProgress(masterPos.hashCode(), masterPos, -1);
            // 如果是创造模式，直接破坏主方块，但不掉落（因为结构方块本身会掉落，防止重复掉落）
            if (!pLevel.isClientSide() && pPlayer.isCreative())
                pLevel.destroyBlock(masterPos, false);
        }
        return super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
    }

    // 修复：移除自我清除逻辑，避免与主方块的修复 Tick 冲突
    @Override
    public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, LevelAccessor pLevel,
                                  BlockPos pCurrentPos, BlockPos pFacingPos) {
        if (stillValid(pLevel, pCurrentPos, pState, false)) {
            BlockPos masterPos = getMaster(pLevel, pCurrentPos, pState);
            // 如果有效，触发主方块（涡轮）Tick，让它来检查和修复结构
            if (!pLevel.getBlockTicks()
                    .hasScheduledTick(masterPos, BlockRegister.Turbine.get()))
                pLevel.scheduleTick(masterPos, BlockRegister.Turbine.get(), 1);
            return pState;
        }
        // 关键修改：如果无效，不安排 Tick 来自我清除
        // 涡轮 Tick 逻辑最终会发现结构不完整并破坏自身，从而引发结构方块的 onRemove 清理
        return pState;
    }

    /**
     * 递归查找主方块（涡轮）的位置。
     */
    public static BlockPos getMaster(BlockGetter level, BlockPos pos, BlockState state) {
        Direction direction = state.getValue(FACING);
        BlockPos targetedPos = pos.relative(direction);
        BlockState targetedState = level.getBlockState(targetedPos);

        // 如果下一个方块仍然是结构方块，则继续递归查找
        if (targetedState.is(BlockRegister.TurbineStructure.get()))
            return getMaster(level, targetedPos, targetedState);

        // 否则，它应该是主方块（涡轮）的位置
        return targetedPos;
    }

    /**
     * 检查结构方块是否仍然指向一个有效的涡轮结构。
     * 修复递归条件以正确处理角落方块。
     */
    public boolean stillValid(BlockGetter level, BlockPos pos, BlockState state, boolean directlyAdjacent) {
        if (!state.is(this))
            return false;

        Direction direction = state.getValue(FACING);
        BlockPos targetedPos = pos.relative(direction);
        BlockState targetedState = level.getBlockState(targetedPos);

        // 1. 如果目标是主方块 (TurbineBlock)
        if (targetedState.getBlock() instanceof TurbineBlock) {
            // 确保涡轮的轴线与结构方块的朝向垂直 (这是结构最外层相邻方块的条件)
            return targetedState.getValue(RotatedPillarKineticBlock.AXIS) != direction.getAxis();
        }

        // 2. 如果目标是另一个结构方块 (WaterWheelStructuralBlock) - 针对角落方块的递归检查
        if (targetedState.is(BlockRegister.TurbineStructure.get())) {
            // 只有在当前方块不是直接相邻（即是角落方块）时，才允许递归检查
            // 否则，它应该直接指向 TurbineBlock。
            // 注意：大水车的 stillValid 逻辑是：角落方块 (directlyAdjacent=false) 检查相邻方块 (targetedState)，相邻方块再检查主方块 (directlyAdjacent=true)
            if (!directlyAdjacent) {
                return stillValid(level, targetedPos, targetedState, true);
            }
        }

        return false;
    }

    /**
     * 自我清除的 Tick 逻辑。
     */
    @Override
    public void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        // 如果结构不再有效，则移除自身
        if (!stillValid(pLevel, pPos, pState, false))
            pLevel.setBlockAndUpdate(pPos, Blocks.AIR.defaultBlockState());
    }

    @Override
    public BlockPos getInformationSource(Level level, BlockPos pos, BlockState state) {
        return stillValid(level, pos, state, false) ? getMaster(level, pos, state) : pos;
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return false;
    }

    @Override
    protected @NotNull MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public Class<TurbineStructureBlockEntity> getBlockEntityClass() {
        return TurbineStructureBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TurbineStructureBlockEntity> getBlockEntityType() {
        return BlockEntityRegister.TurbineStructureBlockEntity.get();
    }

}