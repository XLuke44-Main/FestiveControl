package xluke44.festivecontrol.client;

import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xluke44.festivecontrol.config.FestiveControlConfig;

@SideOnly(Side.CLIENT)
public final class ClientConfigReloadHandler {
    private int ticks;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ++ticks >= 20) {
            ticks = 0;
            FestiveControlConfig.reloadIfChanged();
        }
    }
}
