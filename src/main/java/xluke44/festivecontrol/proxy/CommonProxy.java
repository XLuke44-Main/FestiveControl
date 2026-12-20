package xluke44.festivecontrol.proxy;

import net.minecraftforge.common.MinecraftForge;
import xluke44.festivecontrol.event.ServerConfigReloadHandler;

public class CommonProxy {
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(new ServerConfigReloadHandler());
    }
}
