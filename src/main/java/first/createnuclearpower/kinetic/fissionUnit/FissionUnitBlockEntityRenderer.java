package first.createnuclearpower.kinetic.fissionUnit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public class FissionUnitBlockEntityRenderer extends KineticBlockEntityRenderer<FissionUnitBlockEntity> {

    public FissionUnitBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(FissionUnitBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (be.isController()) {
            float height = be.getAboveUnits().size() + 1;
            SmartFluidTank fuelTank = be.getFuelTank();
            if (!fuelTank.isEmpty()) {
                FluidStack fluidStack = new FluidStack(Fluids.LAVA, 100);
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(
                        fluidStack,
                        0.3f,
                        0,
                        0.3f,
                        0.7f,
                        height,
                        0.7f,
                        buffer,
                        ms,
                        light,
                        true,
                        true
                );
            }
            SmartFluidTank waterTank = be.getWaterTank();
            SmartFluidTank steamTank = be.getSteamTank();
            height -= 0.01f;
            float waterPercent = (float) waterTank.getFluidAmount() / waterTank.getCapacity();
            float steamPercent = (float) steamTank.getFluidAmount() / steamTank.getCapacity();

            float waterHeight = waterPercent * 0.5f;

            float steamHeight = steamPercent * 0.5f;

            if (waterHeight > 0 && !waterTank.isEmpty()) {
                FluidStack waterStack = waterTank.getFluid();
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(
                        waterStack,
                        0.1f,
                        0.01f,
                        0.1f,
                        0.9f,
                        waterHeight,
                        0.9f,
                        buffer,
                        ms,
                        light,
                        true,
                        true
                );
            }
            if (steamHeight > 0 && !steamTank.isEmpty()) {
                FluidStack steamStack = steamTank.getFluid();
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(
                        steamStack,
                        0.1f,
                        height - steamHeight + 0.01f,
                        0.1f, 0.9f,
                        height,
                        0.9f,
                        buffer,
                        ms,
                        light,
                        true,
                        true
                );
            }
        }
    }

}
