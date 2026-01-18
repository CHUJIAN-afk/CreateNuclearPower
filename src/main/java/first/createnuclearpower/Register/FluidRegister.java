package first.createnuclearpower.Register;

import com.simibubi.create.content.fluids.VirtualFluid;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.NotNull;

import static first.createnuclearpower.CreateNuclearPower.MODID;
import static first.createnuclearpower.CreateNuclearPower.Registrate;

public class FluidRegister {

    public static final FluidEntry<VirtualFluid> Steam = Registrate.virtualFluid(
                    "steam",
                    ResourceLocation.fromNamespaceAndPath(MODID, "block/steam_still"),
                    ResourceLocation.fromNamespaceAndPath(MODID, "block/steam_flow")
            )
            .properties(properties -> properties.density(-1))
            .bucket()
            .onRegister(FluidRegister::registerFluidDispenseBehavior)
            .build()
            .register();

    public static void register() {

    }

    private static void registerFluidDispenseBehavior(BucketItem bucket) {
        DispenserBlock.registerBehavior(bucket, new DefaultDispenseItemBehavior() {
            @Override
            protected @NotNull ItemStack execute(@NotNull BlockSource blockSource, @NotNull ItemStack itemStack) {
                DispensibleContainerItem dispensibleContainerItem = (DispensibleContainerItem) itemStack.getItem();
                BlockPos pos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                Level level = blockSource.level();
                if (dispensibleContainerItem.emptyContents(null, level, pos, null, itemStack)) {
                    return new ItemStack(Items.BUCKET);
                }
                return new DefaultDispenseItemBehavior().dispense(blockSource, itemStack);
            }
        });
    }
    
}

