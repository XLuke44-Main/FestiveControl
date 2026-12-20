package xluke44.festivecontrol.event;

import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xluke44.festivecontrol.config.FestiveControlConfig;

public final class ServerConfigReloadHandler {
    private int ticks;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ++ticks >= 20) {
            ticks = 0;
            FestiveControlConfig.reloadIfChanged();
        }
    }
}
