package first.createnuclearpower.kinetic.turbine.turbineStructure;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import first.createnuclearpower.Register.BlockEntityRegister;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlock;
import first.createnuclearpower.kinetic.turbine.turbine.TurbineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.List;

import static com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING;

public class TurbineStructureBlockEntity extends SmartBlockEntity {

    public TurbineStructureBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide()) {
            if (getMaster() == null) {
                level.setBlockAndUpdate(getBlockPos(), Blocks.AIR.defaultBlockState());
            }
        }
    }

    public TurbineBlockEntity getMaster() {
        if (level != null) {
            BlockPos blockPos = getBlockPos();
            BlockState blockState = level.getBlockState(blockPos);
            if (level.getBlockEntity(TurbineStructureBlock.getMaster(level, blockPos, blockState)) instanceof TurbineBlockEntity turbineBlockEntity) {
                return turbineBlockEntity;
            }
        }
        return null;
    }

    public static void getFluidCapability(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                BlockEntityRegister.TurbineStructureBlockEntity.get(),
                (turbineStructureBlock, context) -> {
                    Level level = turbineStructureBlock.getLevel();
                    Direction fancing = turbineStructureBlock.getBlockState().getValue(FACING);
                    TurbineBlockEntity master = turbineStructureBlock.getMaster();
                    if (level != null && master != null) {
                        if (fancing.getOpposite() == context) {
                            return master.getClockwiseTurbineFluidHandler();
                        }
                        BlockState fancingBlockState = level.getBlockState(turbineStructureBlock.getBlockPos().relative(fancing));
                        if (fancingBlockState.hasProperty(FACING) && fancingBlockState.getValue(FACING).getOpposite() == context) {
                            return master.getCounterclockwiseTurbineFluidHandler();
                        }
                        if (fancingBlockState.getBlock() instanceof TurbineBlock) {
                            return master.getFluidCapability();
                        }
                        return master.getFluidCapability();
                    }
                    return null;
                }
        );
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {

    }

}
