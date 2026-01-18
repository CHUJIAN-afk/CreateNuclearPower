package first.createnuclearpower.Items;

import first.createnuclearpower.Register.AttachmentRegister;
import first.createnuclearpower.attachment.NuclearPollution;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class GeigerCounterItem extends Item {

    public GeigerCounterItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!level.isClientSide() && player != null && level.hasData(AttachmentRegister.NuclearPollutionData)) {
            BlockPos pos = context.getClickedPos();
            float pollution = NuclearPollution.calculateTotalRadiation(level, pos.getCenter());
            player.displayClientMessage(Component.literal("目标位置辐射强度：" + pollution).withStyle(ChatFormatting.RED), true);
            return InteractionResult.SUCCESS_NO_ITEM_USED;
        }
        return super.useOn(context);
    }

}
