package xluke44.festivecontrol;

import java.io.File;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import xluke44.festivecontrol.config.FestiveControlConfig;
import xluke44.festivecontrol.proxy.CommonProxy;

@Mod(
    modid = FestiveControl.MODID,
    name = FestiveControl.NAME,
    version = FestiveControl.VERSION,
    acceptedMinecraftVersions = "[1.12.2]",
    acceptableRemoteVersions = "*",
    guiFactory = "xluke44.festivecontrol.client.gui.FestiveControlGuiFactory"
)
public final class FestiveControl {
    public static final String MODID = "festivecontrol";
    public static final String NAME = "Festive Control";
    public static final String VERSION = "1.0.0";

    @SidedProxy(
        clientSide = "xluke44.festivecontrol.proxy.ClientProxy",
        serverSide = "xluke44.festivecontrol.proxy.CommonProxy"
    )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        File configFile = event.getSuggestedConfigurationFile();
        FestiveControlConfig.load(configFile);
        proxy.preInit();
    }

    public static void reloadConfiguration() {
        FestiveControlConfig.reloadFromDisk();
    }
}
