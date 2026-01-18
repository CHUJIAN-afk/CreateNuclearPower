package first.createnuclearpower.Register;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.tterrag.registrate.util.entry.RegistryEntry;
import first.createnuclearpower.kinetic.fissionUnit.FissionUnitDisplaySource;

import static first.createnuclearpower.CreateNuclearPower.Registrate;

public class DisplaySourceRegister {

    public static final RegistryEntry<DisplaySource, FissionUnitDisplaySource> ThermalLoadFactor = Registrate.displaySource("thermal_load_factor", FissionUnitDisplaySource::new).register();

    public static void register() {
    }

}
