package first.createnuclearpower.Register;

import com.tterrag.registrate.util.entry.ItemEntry;
import first.createnuclearpower.Items.GeigerCounterItem;
import net.minecraft.world.item.Item;

import static first.createnuclearpower.CreateNuclearPower.Registrate;

public class ItemRegister {

    public static final ItemEntry<Item> TurbineFan =
            Registrate.item("turbine_fan", Item::new)
                    .properties(properties -> properties.stacksTo(64))
                    .register();

    public static final ItemEntry<GeigerCounterItem> GeigerCounter =
            Registrate.item("geiger_counter", GeigerCounterItem::new)
                    .properties(properties -> properties.stacksTo(1))
                    .register();

    public static void register() {
    }

}
