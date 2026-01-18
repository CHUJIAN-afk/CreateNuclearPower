package first.createnuclearpower.Models;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import first.createnuclearpower.CreateNuclearPower;
import net.minecraft.resources.ResourceLocation;

public class PartialModelRegister {

    public static final PartialModel
            TurbineFan = model("block/turbine/fan"),
            TurbineShellOpen = model("block/turbine/shell_open"),
            TurbineShell = model("block/turbine/shell");


    public static PartialModel model(String id) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateNuclearPower.MODID, id + "/model"));
    }

    public static void init() {

    }

}
