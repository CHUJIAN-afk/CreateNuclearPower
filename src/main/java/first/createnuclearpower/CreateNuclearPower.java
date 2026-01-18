package first.createnuclearpower;

import com.simibubi.create.foundation.data.CreateRegistrate;
import first.createnuclearpower.Models.PartialModelRegister;
import first.createnuclearpower.Register.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CreateNuclearPower.MODID)
public class CreateNuclearPower {

    public static final String MODID = "createnuclearpower";

    public static final Logger Logger = LoggerFactory.getLogger(MODID);

    public static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static final CreateRegistrate Registrate = CreateRegistrate.create(MODID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);
    //.setTooltipModifierFactory(item -> new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE).andThen(TooltipModifier.mapNull(KineticStats.create(item))));


    public CreateNuclearPower(IEventBus eventBus) {
        Registrate.registerEventListeners(eventBus);
        BlockRegister.register();
        BlockEntityRegister.register();
        FluidRegister.register();
        ItemRegister.register();
        DisplaySourceRegister.register();
        CreativeModeTabRegister.register(eventBus);
        AttachmentRegister.register(eventBus);
        eventBus.addListener(this::initCommon);
        eventBus.addListener(this::initClient);
    }

    private void initCommon(final FMLCommonSetupEvent event) {
        BoilerHeaterRegister.init();
    }

    private void initClient(final FMLClientSetupEvent event) {
        PartialModelRegister.init();
    }

}
