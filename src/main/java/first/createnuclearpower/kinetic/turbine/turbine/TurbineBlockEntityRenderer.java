package first.createnuclearpower.kinetic.turbine.turbine;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import first.createnuclearpower.Models.PartialModelRegister;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

public class TurbineBlockEntityRenderer extends ShaftRenderer<TurbineBlockEntity> {

    public TurbineBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void renderSafe(TurbineBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource bufferSource, int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, bufferSource, light, overlay);
        BlockState blockState = getRenderedBlockState(be);
        Direction.Axis axis = getRotationAxisOf(be);
        if (be.isFan()) {
            renderFan(be, ms, bufferSource, light, blockState, axis);
        }
        renderShell(be, ms, bufferSource, light, blockState, axis);
        renderWater(be, ms, bufferSource, light, blockState, axis);
    }

    private static void renderWater(TurbineBlockEntity be, PoseStack ms, MultiBufferSource bufferSource, int light, BlockState blockState, Direction.Axis axis) {
        SmartFluidTank waterTank = be.getWaterTank();
        if (!waterTank.isEmpty()) {
            FluidStack fluidStack = waterTank.getFluid();
            int capacity = waterTank.getCapacity();
            int fluidAmount = waterTank.getFluidAmount();
            float percent = (float) fluidAmount / capacity;
            float yMax = 0.7f * percent + 0.15f;
            if (axis == Direction.Axis.Y) {
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(
                        fluidStack,
                        -0.8f,
                        0.15f,
                        -0.8f,
                        1.8f,
                        yMax,
                        1.8f,
                        bufferSource,
                        ms,
                        light,
                        true,
                        true
                );
            }
            yMax = 2.6f * percent - 0.8f;
            if (axis == Direction.Axis.Z) {
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(
                        fluidStack,
                        -0.8f,
                        -0.8f,
                        0.15f,
                        1.8f,
                        yMax,
                        0.85f,
                        bufferSource,
                        ms,
                        light,
                        true,
                        true
                );
            }
            if (axis == Direction.Axis.X) {
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(
                        fluidStack,
                        0.15f,
                        -0.8f,
                        -0.8f,
                        0.85f,
                        yMax,
                        1.8f,
                        bufferSource,
                        ms,
                        light,
                        true,
                        true
                );
            }
        }
    }

    private static void renderShell(TurbineBlockEntity be, PoseStack ms, MultiBufferSource bufferSource, int light, BlockState blockState, Direction.Axis axis) {
        SuperByteBuffer cover = CachedBuffers.partial(PartialModelRegister.TurbineShellOpen, blockState);
        KineticBlockEntityRenderer.kineticRotationTransform(cover, be, axis, 0, light);
        if (axis == Direction.Axis.Z) {
            cover.center().rotateXDegrees(90).uncenter();
        } else if (axis == Direction.Axis.X) {
            cover.center().rotateZDegrees(90).uncenter();
        }
        cover.center().scale(1, 1.0005f, 1).uncenter();
        cover.translate(-0.004, 0.5, -0.0018);
        cover.renderInto(ms, bufferSource.getBuffer(RenderType.solid()));
    }

    private static void renderFan(TurbineBlockEntity be, PoseStack ms, MultiBufferSource bufferSource, int light, BlockState blockState, Direction.Axis axis) {
        SuperByteBuffer buffer = CachedBuffers.partial(PartialModelRegister.TurbineFan, blockState);
        KineticBlockEntityRenderer.kineticRotationTransform(buffer, be, axis, KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), axis), light);
        if (axis == Direction.Axis.Z) {
            buffer.center().rotateXDegrees(90).uncenter();
        } else if (axis == Direction.Axis.X) {
            buffer.center().rotateZDegrees(90).uncenter();
        }
        buffer.center().scale(1.55f, 1.25f, 1.55f).uncenter();
        buffer.translate(0.5, 0.25, 0.5);
        buffer.renderInto(ms, bufferSource.getBuffer(RenderType.solid()));
    }

}