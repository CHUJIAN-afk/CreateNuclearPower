package first.createnuclearpower.kinetic.turbine.turbine;


import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
public class TurbineBlockItem extends BlockItem {

    public TurbineBlockItem(Block pBlock, Properties pProperties) {
        super(pBlock, pProperties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        InteractionResult result = super.place(ctx);

        // 如果放置失败，尝试在点击面的反方向重新放置 (类似于水车延伸)
        if (result != InteractionResult.FAIL)
            return result;

        Direction clickedFace = ctx.getClickedFace();

        // 检查点击的面是否与预期的旋转轴不一致
        if (clickedFace.getAxis() != ((TurbineBlock) getBlock()).getAxisForPlacement(ctx))
            // 重新定位放置上下文：将位置移动到点击面的反方向
            result = super.place(BlockPlaceContext.at(ctx, ctx.getClickedPos()
                    .relative(clickedFace), clickedFace));

        // 如果仍然失败且在客户端，显示边界
        if (result == InteractionResult.FAIL && ctx.getLevel()
                .isClientSide())
            CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> showBounds(ctx));

        return result;
    }

    @OnlyIn(Dist.CLIENT)
    public void showBounds(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Direction.Axis axis = ((TurbineBlock) getBlock()).getAxisForPlacement(context);
        Vec3 contract = Vec3.atLowerCornerOf(Direction.get(Direction.AxisDirection.POSITIVE, axis)
                .getNormal());
        if (!(context.getPlayer() instanceof LocalPlayer localPlayer))
            return;
        Outliner.getInstance().showAABB(Pair.of("turbine", pos), new AABB(pos).inflate(1)
                        .deflate(contract.x, contract.y, contract.z))
                .colored(0xFF_ff5d6c);
        CreateLang.translate("large_water_wheel.not_enough_space")
                .color(0xFF_ff5d6c)
                .sendStatus(localPlayer);
    }

}