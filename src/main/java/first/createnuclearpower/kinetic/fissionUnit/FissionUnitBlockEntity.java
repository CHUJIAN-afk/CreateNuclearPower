package first.createnuclearpower.kinetic.fissionUnit;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.utility.CreateLang;
import first.createnuclearpower.attachment.NuclearPollution;
import first.createnuclearpower.Register.*;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FissionUnitBlockEntity extends KineticBlockEntity implements IHaveGoggleInformation {

    private final SmartFluidTank fuelTank;
    private final SmartFluidTank waterTank;
    private final SmartFluidTank steamTank;
    private final FissionUnitFluidHandler fluidCapability;
    private double temperature;
    private double lastTemperature;
    private final Map<Long, Double> temperatureHistory;
    public static final double MaxTemperature = 2500;
    public static final int BaseFuelCapacity = 1000;
    public static final int BaseWaterCapacity = 4000;
    public static final int BaseSteamCapacity = 4000;
    private boolean update;
    private double removeFuel;

    public FissionUnitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.fuelTank = createTank(BaseFuelCapacity);
        this.waterTank = createTank(BaseWaterCapacity);
        this.steamTank = createTank(BaseSteamCapacity);
        this.fluidCapability = new FissionUnitFluidHandler(this);
        this.temperature = 25.0;
        this.lastTemperature = 25.0;
        this.temperatureHistory = new HashMap<>();
        this.update = true;
        this.removeFuel = 0;
    }

    public static void getFluidCapability(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                BlockEntityRegister.FissionUnitBlockEntity.get(),
                (fissionUnitBlockEntity, context) -> fissionUnitBlockEntity.getFluidCapability()
        );
    }

    public double getTemperature() {
        return temperature;
    }

    public SmartFluidTank getSteamTank() {
        return steamTank;
    }

    public SmartFluidTank getWaterTank() {
        return waterTank;
    }

    public SmartFluidTank getFuelTank() {
        return fuelTank;
    }

    private SmartFluidTank createTank(int capacity) {
        return new SmartFluidTank(capacity, this::updateCallback);
    }

    public void updateCallback(FluidStack fluidStack) {
        update = true;
        updateData();
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide()) {
            if (isController()) {
                updateControllerCapacities();
                updateTemperature();
                updateWaterAndSteam();
                updateTemperatureHistory();
                if (temperature > 2500) {
                    explode();
                }
            } else {
                transferFluidToController();
            }
            updateData();
        }
    }

    private void updateTemperatureHistory() {
        if (level != null && !level.isClientSide() && isController()) {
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

    private int getControllerFissionUnitLevel() {
        int level = 0;
        List<FissionUnitBlockEntity> units = getAboveUnits();
        units.add(this);
        for (FissionUnitBlockEntity unit : units) {
            level += unit.getFissionUnitLevel();
        }
        return level;
    }

    private int getFissionUnitLevel() {
        int resonance = 1;
        if (level != null) {
            Direction[] horizontalDirections = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
            for (Direction dir : horizontalDirections) {
                BlockPos adjacentPos = worldPosition.relative(dir);
                if (level.getBlockEntity(adjacentPos) instanceof FissionUnitBlockEntity) {
                    resonance += 2;
                }
                if (level.getBlockState(adjacentPos).is(BlockRegister.Graphite)) {
                    continue;
                }
                BlockPos twoBlocksPos = worldPosition.relative(dir, 2);
                if (level.getBlockEntity(twoBlocksPos) instanceof FissionUnitBlockEntity) {
                    resonance += 1;
                }
            }
        }
        return resonance;
    }

    public FissionUnitBlockEntity getControllerBE() {
        if (level != null) {
            BlockPos currentPos = worldPosition;
            BlockPos controllerPos = currentPos;
            while (true) {
                BlockPos belowPos = currentPos.below();
                if (level.getBlockEntity(belowPos) instanceof FissionUnitBlockEntity) {
                    currentPos = belowPos;
                    controllerPos = belowPos;
                } else {
                    break;
                }
            }
            if (controllerPos.equals(worldPosition)) {
                return this;
            }
            if (level.getBlockEntity(controllerPos) instanceof FissionUnitBlockEntity fissionUnitBlock) {
                return fissionUnitBlock;
            }
        }
        return null;
    }

    public boolean isController() {
        return getControllerBE() == this;
    }

    public List<FissionUnitBlockEntity> getAboveUnits() {
        List<FissionUnitBlockEntity> list = new ArrayList<>();
        if (level != null) {
            BlockPos currentPos = worldPosition;
            while (true) {
                BlockPos above = currentPos.above();
                if (level.getBlockEntity(above) instanceof FissionUnitBlockEntity fissionUnitBlockEntity) {
                    list.add(fissionUnitBlockEntity);
                    currentPos = above;
                } else {
                    break;
                }
            }
        }
        return list;
    }

    private void transferFluidToController() {
        if (level != null && !level.isClientSide() && !isController()) {
            if (getControllerBE() instanceof FissionUnitBlockEntity controller) {
                if (!fuelTank.isEmpty()) {
                    FluidStack fluidStack = FluidUtil.tryFluidTransfer(
                            controller.fuelTank,
                            fuelTank,
                            fuelTank.getFluidAmount(),
                            true
                    );
                    if (!fluidStack.isEmpty()){
                        setUpdate();
                        controller.setUpdate();
                    }
                }
                if (!waterTank.isEmpty()) {
                    FluidStack fluidStack = FluidUtil.tryFluidTransfer(
                            controller.waterTank,
                            waterTank,
                            waterTank.getFluidAmount(),
                            true
                    );
                    if (!fluidStack.isEmpty()){
                        setUpdate();
                        controller.setUpdate();
                    }
                }
                if (!steamTank.isEmpty()) {
                    FluidStack fluidStack = FluidUtil.tryFluidTransfer(
                            controller.steamTank,
                            steamTank,
                            steamTank.getFluidAmount(),
                            true
                    );
                    if (!fluidStack.isEmpty()){
                        setUpdate();
                        controller.setUpdate();
                    }
                }
            }
        }
    }

    private void updateControllerCapacities() {
        if (level != null && !level.isClientSide() && isController()) {
            updateControllerCapacity(fuelTank);
            updateControllerCapacity(waterTank);
            updateControllerCapacity(steamTank);
        }
    }

    private void updateControllerCapacity(SmartFluidTank fluidTank) {
        List<FissionUnitBlockEntity> units = getAboveUnits();
        int baseCapacity = 0;
        if (fluidTank.equals(fuelTank)) {
            baseCapacity = BaseFuelCapacity;
        }
        if (fluidTank.equals(waterTank)) {
            baseCapacity = BaseWaterCapacity;
        }
        if (fluidTank.equals(steamTank)) {
            baseCapacity = BaseSteamCapacity;
        }
        int fuelTankCapacity = baseCapacity * (units.size() + 1);
        if (fluidTank.getCapacity() != fuelTankCapacity) {
            fluidTank.setCapacity(fuelTankCapacity);
            setUpdate();
        }
        if (fluidTank.getFluidAmount() > fuelTankCapacity) {
            fluidTank.getFluid().setAmount(fuelTankCapacity);
            setUpdate();
        }
    }

    private void updateTemperature() {
        if (isController()) {
            if (!fuelTank.isEmpty()) {
                double heat = fuelTank.getFluidAmount() * getControllerFissionUnitLevel() * 0.01;
                temperature += heat;
                removeFuel += heat * 0.1;
                if (removeFuel > 1) {
                    int removedAmount = (int) removeFuel;
                    removeFuel -= removedAmount;
                    fuelTank.getFluid().shrink(removedAmount);
                    setUpdate();
                }
            }
            if (temperature > 25) {
                temperature -= 0.1;
                setUpdate();
            }
            //waterTank.setFluid(new FluidStack(Fluids.WATER, waterTank.getCapacity()));
            //steamTank.getFluid().setAmount(0);
        } else if (getControllerBE() instanceof FissionUnitBlockEntity controller) {
            temperature = controller.getTemperature();
            setUpdate();
        }
    }

    public void explode() {
        if (level != null && !level.isClientSide() && fuelTank.getFluidAmount() != 0) {
            int maxRadius = (int) Math.min(192, fuelTank.getFluidAmount() * 0.05f);
            BlockPos centerPos = getBlockPos();
            NuclearPollution data = level.getData(AttachmentRegister.NuclearPollutionData);
            if (!level.hasData(AttachmentRegister.NuclearPollutionData)) {
                NuclearPollution nuclearPollution = new NuclearPollution();
                level.setData(AttachmentRegister.NuclearPollutionData, nuclearPollution);
                data = nuclearPollution;
            }
            data.addNuclearPollution(centerPos, fuelTank.getFluidAmount() * 1000);
            AABB inflate = new AABB(centerPos).inflate(maxRadius);
            List<Player> playerList = level.getEntitiesOfClass(Player.class, inflate);
            for (Player player : playerList) {
                level.playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.GENERIC_EXPLODE.value(),
                        SoundSource.BLOCKS,
                        (float) (10 * (1 - (maxRadius - centerPos.getCenter().distanceTo(player.getBoundingBox().getCenter())) / maxRadius)),
                        0.05f
                );
            }
            List<LivingEntity> livingEntityList = level.getEntitiesOfClass(LivingEntity.class, inflate);
            for (LivingEntity livingEntity : livingEntityList) {
                livingEntity.hurt(
                        livingEntity.damageSources().source(DamageTypes.EXPLOSION),
                        (float) (fuelTank.getFluidAmount() * (10 * (1 - (maxRadius - centerPos.getCenter().distanceTo(livingEntity.getBoundingBox().getCenter())) / maxRadius)))
                );
            }
            for (int y = maxRadius; y >= -maxRadius; y--) {
                for (int x = -maxRadius; x <= maxRadius; x++) {
                    for (int z = -maxRadius; z <= maxRadius; z++) {
                        if (x * x + y * y * 3 + z * z <= maxRadius * maxRadius || x * x * 3 + y * y + z * z * 3 <= maxRadius * maxRadius) {
                            BlockPos pos = centerPos.offset(x, y, z);
                            if (level.isLoaded(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK) && !level.getBlockState(pos).isAir() && pos.getY() < level.getMaxBuildHeight() && pos.getY() > level.getMinBuildHeight()) {
                                double distanceTo = pos.getCenter().distanceTo(centerPos.getCenter());
                                if (distanceTo < maxRadius * 0.5 || level.getRandom().nextDouble() > (distanceTo / maxRadius)) {
                                    if (level.random.nextDouble() < 0.95) {
                                        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                                    } else {
                                        level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
                                        if (/*level.random.nextDouble() < 0.05 && */level instanceof ServerLevel serverLevel) {

                                            serverLevel.sendParticles(
                                                    ParticleTypes.EXPLOSION_EMITTER,
                                                    pos.getX(),
                                                    pos.getY(),
                                                    pos.getY(),
                                                    1,
                                                    0,
                                                    0,
                                                    0,
                                                    0.01
                                            );
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void updateWaterAndSteam() {
        if (isController() && temperature > 100 && !waterTank.isEmpty() && steamTank.getSpace() > 0) {
            int amount = (int) (((temperature - 100) / temperature) * temperature * (((double) waterTank.getFluidAmount() / waterTank.getCapacity()) * 0.95 + 0.05) * getControllerFissionUnitLevel());
            int waterAmount = waterTank.getFluidAmount();
            int steamSpace = steamTank.getSpace();
            amount = Math.max(amount, 1);
            amount = Math.min(amount, waterAmount);
            amount = Math.min(amount, steamSpace);
            waterTank.getFluid().shrink(amount);
            if (steamTank.isEmpty()) {
                steamTank.setFluid(new FluidStack(FluidRegister.Steam, amount));
            } else {
                steamTank.getFluid().setAmount(steamTank.getFluidAmount() + amount);
            }
            double tempDrop = ((temperature - 100) / temperature) * amount * 0.0025;
            temperature -= tempDrop;
            setUpdate();
        }
    }

    public FissionUnitFluidHandler getFluidCapability() {
        if (isController()) {
            return fluidCapability;
        } else {
            return getControllerBE().fluidCapability;
        }
    }

    public record FissionUnitFluidHandler(FissionUnitBlockEntity self) implements IFluidHandler {

        private FissionUnitBlockEntity getTargetBE() {
            return self.getControllerBE();
        }

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int tank) {
            FissionUnitBlockEntity controller = getTargetBE();
            return controller != null ? switch (tank) {
                case 0 -> controller.fuelTank.getFluid();
                case 1 -> controller.waterTank.getFluid();
                case 2 -> controller.steamTank.getFluid();
                default -> FluidStack.EMPTY;
            } : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            FissionUnitBlockEntity controller = getTargetBE();
            return controller != null ? switch (tank) {
                case 0 -> controller.fuelTank.getCapacity();
                case 1 -> controller.waterTank.getCapacity();
                case 2 -> controller.steamTank.getCapacity();
                default -> 0;
            } : 0;
        }

        @Override
        public int fill(@NotNull FluidStack stack, @NotNull FluidAction action) {
            FissionUnitBlockEntity controller = getTargetBE();
            if (controller == null) return 0;
            int filled = 0;
            if (stack.is(Fluids.LAVA)) {
                filled = controller.fuelTank.fill(stack, action);
            } else if (stack.is(Fluids.WATER)) {
                filled = controller.waterTank.fill(stack, action);
            } else if (stack.getFluid().getFluidType() == FluidRegister.Steam.getType()) {
                filled = controller.steamTank.fill(stack, action);
            }

            if (filled > 0 && action.execute()) {
                controller.setUpdate();
            }
            return filled;
        }

        @Override
        public @NotNull FluidStack drain(@NotNull FluidStack stack, @NotNull FluidAction action) {
            FissionUnitBlockEntity controller = getTargetBE();
            FluidStack drained = FluidStack.EMPTY;
            if (controller != null) {
                if (stack.getFluid().getFluidType() == FluidRegister.Steam.getType()) {
                    drained = controller.steamTank.drain(stack, action);
                } else if (stack.is(Fluids.WATER)) {
                    drained = controller.waterTank.drain(stack, action);
                } else if (stack.is(Fluids.LAVA)) {
                    drained = controller.fuelTank.drain(stack, action);
                }
                if (action.execute() && !drained.isEmpty()) {
                    controller.setUpdate();
                }
            }
            return drained;
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, @NotNull FluidAction action) {
            FissionUnitBlockEntity controller = getTargetBE();
            if (controller == null) return FluidStack.EMPTY;
            FluidStack drained = FluidStack.EMPTY;
            if (!controller.steamTank.getFluid().isEmpty()) {
                drained = controller.steamTank.drain(maxDrain, action);
            } else if (!controller.waterTank.getFluid().isEmpty()) {
                drained = controller.waterTank.drain(maxDrain, action);
            } else if (!controller.fuelTank.getFluid().isEmpty()) {
                drained = controller.fuelTank.drain(maxDrain, action);
            }
            if (action.execute() && !drained.isEmpty()) {
                controller.setUpdate();
            }
            return drained;
        }

        @Override
        public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            return switch (tank) {
                case 0 -> stack.is(Fluids.LAVA);
                case 1 -> stack.is(Fluids.WATER);
                case 2 -> stack.is(FluidRegister.Steam);
                default -> false;
            };
        }

    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (compound.contains("FuelTank")) {
            fuelTank.readFromNBT(registries, compound.getCompound("FuelTank"));
        }
        if (compound.contains("CoolantTank")) {
            waterTank.readFromNBT(registries, compound.getCompound("CoolantTank"));
        }
        if (compound.contains("ProductTank")) {
            steamTank.readFromNBT(registries, compound.getCompound("ProductTank"));
        }
        if (compound.contains("Temperature")) {
            temperature = compound.getDouble("Temperature");
        }
        if (compound.contains("LastTemperature")) {
            lastTemperature = compound.getDouble("LastTemperature");
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("FuelTank", fuelTank.writeToNBT(registries, new CompoundTag()));
        compound.put("CoolantTank", waterTank.writeToNBT(registries, new CompoundTag()));
        compound.put("ProductTank", steamTank.writeToNBT(registries, new CompoundTag()));
        compound.putDouble("Temperature", temperature);
        compound.putDouble("LastTemperature", lastTemperature);
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null) {
            if (isController()) {
                explode();
            } else if (getControllerBE() instanceof FissionUnitBlockEntity controller) {
                controller.explode();
            }
            BlockState state = getBlockState();
            BlockPos pos = getBlockPos();
            if (state.hasBlockEntity()) {
                if (level.getBlockState(pos.relative(Direction.UP)).is(BlockRegister.FissionUnit)) {
                    level.destroyBlock(pos.relative(Direction.UP), true);
                }
            }
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if (getControllerBE() instanceof FissionUnitBlockEntity controller) {
            int level = controller.getControllerFissionUnitLevel();
            int UnitsSize = controller.getAboveUnits().size() + 1;
            CreateLang.text("裂变单元状态：").style(ChatFormatting.WHITE)
                    .space()
                    .add(CreateLang.text("等级" + level).style(ChatFormatting.GREEN))
                    .forGoggles(tooltip);

            CreateLang.text("温度").style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);
            CreateLang.number(controller.temperature)
                    .space()
                    .text("°C")
                    .style(ChatFormatting.RED)
                    .forGoggles(tooltip, 2);

            CreateLang.text("温度变化").style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);
            double temperatureChange = controller.temperature - controller.lastTemperature;
            LangBuilder langBuilder = CreateLang.number(temperatureChange).style(ChatFormatting.RED)
                    .space()
                    .add(CreateLang.text("°C").style(ChatFormatting.RED))
                    .add(CreateLang.text(" / ").style(ChatFormatting.GRAY))
                    .add(CreateLang.text("每tick").style(ChatFormatting.DARK_GRAY));
            if (temperatureChange > 0) {
                langBuilder = CreateLang.text("+").style(ChatFormatting.RED).add(langBuilder);
            }
            langBuilder.forGoggles(tooltip, 2);

            //燃料
            SmartFluidTank controllerFuelTank = controller.getFuelTank();
            CreateLang.text("燃料").style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);
            CreateLang.number(controllerFuelTank.getFluidAmount()).style(ChatFormatting.GOLD)
                    .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.GOLD))
                    .add(CreateLang.text(" / ").style(ChatFormatting.GRAY))
                    .add(CreateLang.number(controllerFuelTank.getCapacity() * UnitsSize).style(ChatFormatting.DARK_GRAY))
                    .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.DARK_GRAY))
                    .forGoggles(tooltip, 2);
            //水
            SmartFluidTank controllerWaterTank = controller.getWaterTank();
            CreateLang.text("水").style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);
            CreateLang.number(controllerWaterTank.getFluidAmount()).style(ChatFormatting.BLUE)
                    .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.BLUE))
                    .add(CreateLang.text(" / ").style(ChatFormatting.GRAY))
                    .add(CreateLang.number(controllerWaterTank.getCapacity() * UnitsSize).style(ChatFormatting.DARK_GRAY))
                    .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.DARK_GRAY))
                    .forGoggles(tooltip, 2);
            //蒸汽
            SmartFluidTank controllerSteamTank = controller.getSteamTank();
            CreateLang.text("蒸汽").style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);
            CreateLang.number(controllerSteamTank.getFluidAmount()).style(ChatFormatting.WHITE)
                    .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.WHITE))
                    .add(CreateLang.text(" / ").style(ChatFormatting.GRAY))
                    .add(CreateLang.number(controllerSteamTank.getCapacity() * UnitsSize).style(ChatFormatting.DARK_GRAY))
                    .add(CreateLang.translate("generic.unit.millibuckets").style(ChatFormatting.DARK_GRAY))
                    .forGoggles(tooltip, 2);

            return true;
        }
        return false;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
    }

}