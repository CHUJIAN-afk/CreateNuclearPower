package first.createnuclearpower.kinetic.fissionUnit;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.PercentOrProgressBarDisplaySource;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

public class FissionUnitDisplaySource extends PercentOrProgressBarDisplaySource {

    @Override
    protected String getTranslationKey() {
        return "裂变单元状态";
    }

    @Override
    protected MutableComponent formatNumeric(DisplayLinkContext context, Float currentLevel) {
        int mode = context.sourceConfig().getInt("Mode");
        if (mode == 0) {
            LangBuilder builder = CreateLang.number(currentLevel.intValue());
            builder.add(CreateLang.text("°C"));
            return builder.component();
        }
        return super.formatNumeric(context, currentLevel);
    }

    @Override
    protected @Nullable Float getProgress(DisplayLinkContext context) {
        if (context.getSourceBlockEntity() instanceof FissionUnitBlockEntity fissionUnitBlockEntity) {
            int mode = context.sourceConfig().getInt("Mode");
            if (mode == 0) {
                return (float) (fissionUnitBlockEntity.getControllerBE().getTemperature());
            }
            if (mode == 1) {
                return (float) (fissionUnitBlockEntity.getControllerBE().getTemperature() / FissionUnitBlockEntity.MaxTemperature);
            }
            if (mode == 2) {
                SmartFluidTank fuelTank = fissionUnitBlockEntity.getControllerBE().getFuelTank();
                return (float) fuelTank.getFluidAmount() / fuelTank.getCapacity();
            }
            if (mode == 3) {
                SmartFluidTank waterTank = fissionUnitBlockEntity.getControllerBE().getWaterTank();
                return (float) waterTank.getFluidAmount() / waterTank.getCapacity();
            }
            if (mode == 4) {
                SmartFluidTank steamTank = fissionUnitBlockEntity.getControllerBE().getSteamTank();
                return (float) steamTank.getFluidAmount() / steamTank.getCapacity();
            }
        }
        return 0f;
    }

    @Override
    protected boolean progressBarActive(DisplayLinkContext context) {
        return false;
    }

    @Override
    protected boolean allowsLabeling(DisplayLinkContext context) {
        return true;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        super.initConfigurationWidgets(context, builder, isFirstLine);
        if (isFirstLine)
            return;
        builder.addSelectionScrollInput(0, 120,
                (si, l) -> si.forOptions(CreateLang.translatedOptions(
                                "display_source.redstone_power",
                                "温度",
                                "热过载系数",
                                "裂变燃料",
                                "水",
                                "蒸汽"
                        ))
                        .titled(CreateLang.translateDirect("display_source.kinetic_stress.display")),
                "Mode"
        );
    }

}
