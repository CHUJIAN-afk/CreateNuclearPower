package first.createnuclearpower.kinetic.solarEvaporator;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import first.createnuclearpower.Register.BlockEntityRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class SolarEvaporatorBlock extends KineticBlock implements IBE<SolarEvaporatorBlockEntity> {

    public SolarEvaporatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof SolarEvaporatorBlockEntity solarEvaporatorBlockEntity && !level.isClientSide() && player.getUsedItemHand() == hand) {
            solarEvaporatorBlockEntity.setSolarPanels(solarEvaporatorBlockEntity.getSolarPanels() + 1);
            AllSoundEvents.WRENCH_ROTATE.playOnServer(level, pos);
            player.swing(hand, true);
            solarEvaporatorBlockEntity.setUpdate();
            return ItemInteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return null;
    }

    @Override
    public Class<SolarEvaporatorBlockEntity> getBlockEntityClass() {
        return SolarEvaporatorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SolarEvaporatorBlockEntity> getBlockEntityType() {
        return BlockEntityRegister.SolarEvaporatorBlockEntity.get();
    }

}
