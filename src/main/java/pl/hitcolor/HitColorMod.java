package pl.hitcolor;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.config.Configuration;
import pl.hitcolor.core.HitColorHook;

@Mod(modid = "hitcolor", name = "HitColor", version = "1.0", acceptableRemoteVersions = "*")
public class HitColorMod {

    static Configuration config;
    static boolean enabled = true;
    static int r = 255, g = 0, b = 0, a = 40; // a = przezroczystosc w % (vanilla = 40)

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        config = new Configuration(e.getSuggestedConfigurationFile());
        enabled = config.getBoolean("enabled", "hitcolor", true, "Wlacz/wylacz mod");
        r = config.getInt("red", "hitcolor", 255, 0, 255, "Czerwony 0-255");
        g = config.getInt("green", "hitcolor", 0, 0, 255, "Zielony 0-255");
        b = config.getInt("blue", "hitcolor", 0, 0, 255, "Niebieski 0-255");
        a = config.getInt("opacity", "hitcolor", 40, 0, 100, "Krycie nakladki w % (vanilla = 40)");
        if (config.hasChanged()) config.save();
        HitColorHook.set(enabled, r, g, b, a);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        ClientCommandHandler.instance.registerCommand(new HitColorCommand());
    }

    static void apply() {
        config.get("hitcolor", "enabled", true).set(enabled);
        config.get("hitcolor", "red", 255).set(r);
        config.get("hitcolor", "green", 0).set(g);
        config.get("hitcolor", "blue", 0).set(b);
        config.get("hitcolor", "opacity", 40).set(a);
        config.save();
        HitColorHook.set(enabled, r, g, b, a);
    }
}
