package first.createnuclearpower.kinetic.solarEvaporator;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.utility.CreateLang;
import first.createnuclearpower.Register.BlockEntityRegister;
import first.createnuclearpower.Register.FluidRegister;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SolarEvaporatorBlockEntity extends KineticBlockEntity {

    private final SmartFluidTank waterTank;
    private final SmartFluidTank steamTank;
    private final SolarEvaporatorFluidHandler solarEvaporatorFluidHandler;
    private final Map<Long, Double> temperatureHistory;
    private boolean update = false;
    private double temperature;
    private double lastTemperature;
    private int solarPanels;

    public SolarEvaporatorBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
        this.waterTank = createTank();
        this.steamTank = createTank();
        this.solarEvaporatorFluidHandler = new SolarEvaporatorFluidHandler(this);
        this.temperature = 25;
        this.lastTemperature = 25.0;
        this.temperatureHistory = new HashMap<>();
        this.solarPanels = 0;
    }

    private SmartFluidTank createTank() {
        return new SmartFluidTank(4000, this::updateCallback);
    }

    public void updateCallback(FluidStack fluidStack) {
        if (!fluidStack.isEmpty()) {
            update = true;
            updateData();
        }
    }

    private void updateData() {
        if (level != null && !level.isClientSide() && update) {
            update = false;
            setChanged();
            sendData();
        }
    }

    public void setUpdate() {
        this.update = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null) {
            if (!level.isClientSide()) {
                updateTemperature();
                updateWaterAndSteam();
                updateTemperatureHistory();
                updateData();
            }
        }
    }

    private void updateWaterAndSteam() {
        if (level != null && !level.isClientSide() && waterTank.getFluid().getAmount() > 0 && temperature >= 100) {
            if (waterTank.getFluid().is(Fluids.WATER) && (steamTank.getFluid().isEmpty() || steamTank.getFluid().getFluidType().equals(FluidRegister.Steam.getType()))) {
                int fluid = (int) (((temperature - 100) / temperature) * temperature);
                fluid = Math.min(fluid, waterTank.getFluid().getAmount());
                fluid = Math.min(fluid, steamTank.getCapacity() - steamTank.getFluid().getAmount());
                if (fluid > 0) {
                    waterTank.getFluid().shrink(fluid);
                    steamTank.fill(new FluidStack(FluidRegister.Steam, fluid), IFluidHandler.FluidAction.EXECUTE);
                    temperature -= fluid * 0.01;
                    updateData();
                }
            }
        }
    }

    private void updateTemperature() {
        if (level != null && !level.isClientSide()) {
            if (level.isDay() && !level.isRaining()) {
                long dayTime = level.getDayTime();
                float temperatureChange = 0.005f * solarPanels * (6000 - Math.abs(6000 - dayTime)) / 6000;
                temperature += temperatureChange;
                setUpdate();
            }
            if (temperature > 25) {
                temperature *= 0.995;
                if (level.isNight()) {
                    temperature -= 0.01;
                }
                if (level.isRaining()) {
                    temperature -= temperature * 0.01;
                }
                if (level.isNight() && level.isRaining()) {
                    temperature -= temperature * 0.01;
                }
                setUpdate();
            }
        }
    }

    private void updateTemperatureHistory() {
        if (level != null && !level.isClientSide()) {
            long gameTime = level.getGameTime();
            temperatureHistory.put(gameTime, temperature);
            if (temperatureHistory.containsKey(gameTime - 1)) {
                lastTemperature = temperatureHistory.get(gameTime - 1);
                if (lastTemperature != temperature) {
                    setUpdate();
                }
            }
        }
    }

    public void setSolarPanels(int solarPanels) {
        this.solarPanels = solarPanels;
    }

    public int getSolarPanels() {
        return solarPanels;
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (compound.contains("solarPanels")) {
            solarPanels = compound.getInt("solarPanels");
        }
        if (compound.contains("temperature")) {
            temperature = compound.getDouble("temperature");
        }
        if (compound.contains("LastTemperature")) {
            lastTemperature = compound.getDouble("LastTemperature");
        }
        if (compound.contains("waterTank")) {
            waterTank.readFromNBT(registries, compound.getCompound("waterTank"));
        }
        if (compound.contains("steamTank")) {
            steamTank.readFromNBT(registries, compound.getCompound("steamTank"));
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("solarPanels", solarPanels);
        compound.putDouble("temperature", temperature);
        compound.putDouble("LastTemperature", lastTemperature);
        compound.put("waterTank", waterTank.writeToNBT(registries, new CompoundTag()));
        compound.put("steamTank", steamTank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        //太阳能蒸发器
        CreateLang.text("太阳能蒸发器：").style(ChatFormatting.WHITE)
                .forGoggles(tooltip);
        //导热板面积
        CreateLang.text("导热板面积").style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
        CreateLang.number(this.solarPanels)
                .space()
                .text("m²")
                .style(ChatFormatting.RED)
                .forGoggles(tooltip, 2);
        //温度
        CreateLang.text("温度").style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
        CreateLang.number(this.temperature)
                .space()
                .text("°C")
                .style(ChatFormatting.RED)
                .forGoggles(tooltip, 2);
        //温度变化
        CreateLang.text("温度变化").style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
        double temperatureChange = this.temperature - this.lastTemperature;
        LangBuilder langBuilder = CreateLang.number(temperatureChange).style(ChatFormatting.RED)
                .space()
                .add(CreateLang.text("°C").style(ChatFormatting.RED))
                .add(CreateLang.text(" / ").style(ChatFormatting.GRAY))
                .add(CreateLang.text("每tick").style(ChatFormatting.DARK_GRAY));
        if (temperatureChange > 0) {
            langBuilder = CreateLang.text("+").style(ChatFormatting.RED).add(langBuilder);
        }
        langBuilder.forGoggles(tooltip, 2);
        //水
        CreateLang.text("水").style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
        CreateLang.number(this.waterTank.getFluidAmount()).style(ChatFormatting.BLUE)
                .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.BLUE))
                .add(CreateLang.text(" / ").style(ChatFormatting.GRAY))
                .add(CreateLang.number(this.waterTank.getCapacity()).style(ChatFormatting.DARK_GRAY))
                .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 2);
        //蒸汽
        CreateLang.text("蒸汽").style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
        CreateLang.number(this.steamTank.getFluidAmount()).style(ChatFormatting.WHITE)
                .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.WHITE))
                .add(CreateLang.text(" / ").style(ChatFormatting.GRAY))
                .add(CreateLang.number(this.steamTank.getCapacity()).style(ChatFormatting.DARK_GRAY))
                .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 2);
        return true;
    }

    public static void getFluidCapability(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                BlockEntityRegister.SolarEvaporatorBlockEntity.get(),
                (fissionUnitBlockEntity, context) -> fissionUnitBlockEntity.getFluidCapability()
        );
    }

    public SolarEvaporatorFluidHandler getFluidCapability() {
        return solarEvaporatorFluidHandler;
    }

    public record SolarEvaporatorFluidHandler(SolarEvaporatorBlockEntity self) implements IFluidHandler {

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int i) {
            if (i == 0) {
                return self.waterTank.getFluid();
            } else if (i == 1) {
                return self.steamTank.getFluid();
            }
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int i) {
            if (i == 0) {
                return self.waterTank.getCapacity();
            } else if (i == 1) {
                return self.steamTank.getCapacity();
            }
            return 0;
        }

        @Override
        public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            return switch (tank) {
                case 0 -> stack.is(Fluids.WATER);
                case 1 -> stack.is(FluidRegister.Steam);
                default -> false;
            };
        }

        @Override
        public int fill(@NotNull FluidStack fluidStack, @NotNull FluidAction action) {
            int filled = 0;
            if (self.waterTank.isEmpty() || fluidStack.getFluidType().equals(self.waterTank.getFluid().getFluidType())) {
                filled = self.waterTank.fill(fluidStack, action);
            } else if (self.steamTank.isEmpty() && fluidStack.getFluidType().equals(self.steamTank.getFluid().getFluidType())) {
                filled = self.steamTank.fill(fluidStack, action);
            }
            return filled;
        }

        @Override
        public @NotNull FluidStack drain(@NotNull FluidStack fluidStack, @NotNull FluidAction action) {
            FluidStack drained = FluidStack.EMPTY;
            if (fluidStack.is(FluidRegister.Steam)) {
                drained = self.steamTank.drain(fluidStack, action);
            } else if (fluidStack.is(Fluids.WATER)) {
                drained = self.waterTank.drain(fluidStack, action);
            }
            return drained;
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, @NotNull FluidAction fluidAction) {
            FluidStack drained = FluidStack.EMPTY;
            if (!self.steamTank.isEmpty()) {
                drained = self.steamTank.drain(maxDrain, fluidAction);
            } else if (!self.waterTank.isEmpty()) {
                drained = self.waterTank.drain(maxDrain, fluidAction);
            }
            return drained;
        }

    }

}
