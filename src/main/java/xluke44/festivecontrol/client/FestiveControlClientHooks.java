package xluke44.festivecontrol.client;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xluke44.festivecontrol.api.FestiveControlAPI;

@SideOnly(Side.CLIENT)
public final class FestiveControlClientHooks {
    private static final Field SPLASH_TEXT_FIELD =
        ObfuscationReflectionHelper.findField(GuiMainMenu.class, "field_73975_c");

    private static final Map<GuiMainMenu, String> DEFAULT_SPLASHES =
        new WeakHashMap<GuiMainMenu, String>();

    private FestiveControlClientHooks() {
    }

    public static synchronized void captureDefaultSplash(Object screenObject) {
        if (!(screenObject instanceof GuiMainMenu)) {
            return;
        }

        GuiMainMenu screen = (GuiMainMenu) screenObject;
        if (!DEFAULT_SPLASHES.containsKey(screen)) {
            DEFAULT_SPLASHES.put(screen, readSplashText(screen));
        }
    }

    public static synchronized void applyHolidaySplashControls(Object screenObject) {
        if (!(screenObject instanceof GuiMainMenu)) {
            return;
        }

        GuiMainMenu screen = (GuiMainMenu) screenObject;
        String current = readSplashText(screen);
        boolean disabledSeasonalSplash =
            ("OOoooOOOoooo! Spooky!".equals(current)
                && !FestiveControlAPI.isHalloweenSplashTextEnabled())
            || ("Merry X-mas!".equals(current)
                && !FestiveControlAPI.isChristmasSplashTextEnabled())
            || ("Happy new year!".equals(current)
                && !FestiveControlAPI.isNewYearSplashTextEnabled());

        if (disabledSeasonalSplash) {
            String ordinarySplash = DEFAULT_SPLASHES.get(screen);
            writeSplashText(screen, ordinarySplash == null ? "Minecraft" : ordinarySplash);
        }
    }

    private static String readSplashText(GuiMainMenu screen) {
        try {
            return (String) SPLASH_TEXT_FIELD.get(screen);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Unable to read GuiMainMenu splash text.", exception);
        }
    }

    private static void writeSplashText(GuiMainMenu screen, String value) {
        try {
            SPLASH_TEXT_FIELD.set(screen, value);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Unable to write GuiMainMenu splash text.", exception);
        }
    }
}
