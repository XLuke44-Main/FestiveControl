package xluke44.festivecontrol.proxy;

import net.minecraftforge.common.MinecraftForge;
import xluke44.festivecontrol.client.ClientConfigReloadHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        super.preInit();
        MinecraftForge.EVENT_BUS.register(new ClientConfigReloadHandler());
    }
}
