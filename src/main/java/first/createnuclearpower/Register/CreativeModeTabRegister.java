package first.createnuclearpower.Register;

import com.simibubi.create.AllItems;
import com.tterrag.registrate.util.entry.RegistryEntry;
import first.createnuclearpower.CreateNuclearPower;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

import static first.createnuclearpower.CreateNuclearPower.Registrate;

public class CreativeModeTabRegister {

    private static final DeferredRegister<CreativeModeTab> CreativeModeTabRegister = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateNuclearPower.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CreativeTab = CreativeModeTabRegister.register("creative_tab", () -> CreativeModeTab.builder()
            .title(Component.literal("核工程"))
            .icon(() -> AllItems.STURDY_SHEET.asItem().getDefaultInstance())
            .displayItems((itemDisplayParameters, output) -> {
                List<ItemStack> itemStackList = Registrate.getAll(Registries.ITEM).stream()
                        .map(RegistryEntry::get)
                        .map(Item::getDefaultInstance)
                        .toList();
                output.acceptAll(itemStackList);
            })
            .build());

    public static void register(IEventBus eventBus) {
        CreativeModeTabRegister.register(eventBus);
    }

}
