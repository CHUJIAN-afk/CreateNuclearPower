package first.createnuclearpower.Register;

import first.createnuclearpower.attachment.NuclearPollution;
import first.createnuclearpower.CreateNuclearPower;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class AttachmentRegister {

    private static final DeferredRegister<AttachmentType<?>> AttachmentRegister = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateNuclearPower.MODID);

    public static final Supplier<AttachmentType<NuclearPollution>> NuclearPollutionData = AttachmentRegister.register("nuclear_pollution", () -> {
        Supplier<NuclearPollution> pollutionSupplier = NuclearPollution::new;
        AttachmentType.Builder<NuclearPollution> builder = AttachmentType.serializable(pollutionSupplier);
        builder.sync(pollutionSupplier.get());
        return builder.build();
    });

    public static void register(IEventBus eventBus) {
        AttachmentRegister.register(eventBus);
    }

}
