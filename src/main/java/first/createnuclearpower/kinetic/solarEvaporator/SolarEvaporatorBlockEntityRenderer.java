package first.createnuclearpower.kinetic.solarEvaporator;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class SolarEvaporatorBlockEntityRenderer extends KineticBlockEntityRenderer<SolarEvaporatorBlockEntity> {

    public SolarEvaporatorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(SolarEvaporatorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        int solarPanels = be.getSolarPanels();
    }

}