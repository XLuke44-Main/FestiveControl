package xluke44.festivecontrol.client.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.ConfigGuiType;
import net.minecraftforge.fml.client.config.DummyConfigElement;
import net.minecraftforge.fml.client.config.DummyConfigElement.DummyCategoryElement;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xluke44.festivecontrol.FestiveControl;
import xluke44.festivecontrol.config.FestiveControlConfig;

@SideOnly(Side.CLIENT)
public final class FestiveControlGuiFactory implements IModGuiFactory {
    private static final Logger LOGGER = LogManager.getLogger("Festive Control");
    private static final Map<String, DummyConfigElement> ACTIVE_ELEMENTS =
        new LinkedHashMap<String, DummyConfigElement>();

    @Override
    public void initialize(Minecraft minecraftInstance) {

    }

    @Override
    public boolean hasConfigGui() {
        return true;
    }

    @Override
    public GuiScreen createConfigGui(GuiScreen parentScreen) {
        Map<String, Boolean> current = FestiveControlConfig.getSettingsSnapshot();
        List<IConfigElement> categories = new ArrayList<IConfigElement>(4);

        synchronized (ACTIVE_ELEMENTS) {
            ACTIVE_ELEMENTS.clear();

            categories.add(createCategory(
                "general",
                "Master switches. Each master switch controls all features for that holiday.",
                setting("general", "enableHalloween", "Enable all Halloween features.", current),
                setting("general", "enableChristmas", "Enable all Christmas features.", current),
                setting("general", "enableNewYear", "Enable all New Year features.", current)
            ));

            categories.add(createCategory(
                "halloween",
                "Halloween gameplay and visual features.",
                setting("halloween", "enableZombiePumpkins", "Allow vanilla Halloween pumpkin and jack-o'-lantern head equipment for zombie-family mobs.", current),
                setting("halloween", "enableSkeletonPumpkins", "Allow vanilla Halloween pumpkin and jack-o'-lantern head equipment for skeleton-family mobs.", current),
                setting("halloween", "enableBatSpawnChanges", "Allow vanilla Halloween-specific bat spawn conditions.", current),
                setting("halloween", "enableMainMenuSplashText", "Allow the vanilla Halloween main-menu splash text.", current)
            ));

            categories.add(createCategory(
                "christmas",
                "Christmas visual features.",
                setting("christmas", "enableChestPresentTextures", "Allow vanilla Christmas present textures for normal and trapped chests.", current),
                setting("christmas", "enableMainMenuSplashText", "Allow the vanilla Christmas main-menu splash text.", current)
            ));

            categories.add(createCategory(
                "newyear",
                "New Year visual features.",
                setting("newyear", "enableMainMenuSplashText", "Allow the vanilla New Year main-menu splash text.", current)
            ));
        }

        return new FestiveControlGui(parentScreen, categories);
    }

    private static final class FestiveControlGui extends GuiConfig {
        private static final int DONE_BUTTON_ID = 2000;

        private FestiveControlGui(GuiScreen parentScreen, List<IConfigElement> categories) {
            super(
                parentScreen,
                categories,
                FestiveControl.MODID,
                "festivecontrol",
                false,
                false,
                "Festive Control"
            );
        }

        @Override
        protected void actionPerformed(GuiButton button) {
            super.actionPerformed(button);
            if (button != null && button.id == DONE_BUTTON_ID) {
                savePendingChanges();
            }
        }
    }

    private static IConfigElement createCategory(String name, String comment,
                                                  IConfigElement... children) {
        List<IConfigElement> childElements = new ArrayList<IConfigElement>(children.length);
        Collections.addAll(childElements, children);
        return new DummyCategoryElement(name, name, childElements) {
            @Override
            public String getComment() {
                return comment;
            }
        };
    }

    private static IConfigElement setting(String category, String name, String comment,
                                          Map<String, Boolean> current) {
        final String key = category + "." + name;
        boolean value = Boolean.TRUE.equals(current.get(key));

        MutableBooleanConfigElement element = new MutableBooleanConfigElement(name, comment);
        element.set(Boolean.valueOf(value));
        ACTIVE_ELEMENTS.put(key, element);
        return element;
    }

    private static final class MutableBooleanConfigElement extends DummyConfigElement {
        private final String comment;

        private MutableBooleanConfigElement(String name, String comment) {
            super(name, Boolean.TRUE, ConfigGuiType.BOOLEAN, name);
            this.comment = comment;
        }

        @Override
        public void set(Object value) {
            this.value = Boolean.valueOf(String.valueOf(value));
        }

        @Override
        public String getComment() {
            return comment;
        }
    }

    public static void savePendingChanges() {
        Map<String, Boolean> editedValues = new LinkedHashMap<String, Boolean>();
        synchronized (ACTIVE_ELEMENTS) {
            if (ACTIVE_ELEMENTS.isEmpty()) {
                return;
            }
            for (Map.Entry<String, DummyConfigElement> entry : ACTIVE_ELEMENTS.entrySet()) {
                editedValues.put(entry.getKey(), Boolean.valueOf(
                    Boolean.TRUE.equals(entry.getValue().get())
                ));
            }
        }

        try {
            FestiveControlConfig.saveSettings(editedValues);
        } catch (Exception exception) {
            LOGGER.error("Unable to save Festive Control settings from the in-game config screen.", exception);
        }
    }

    @Override
    public Set<IModGuiFactory.RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return Collections.emptySet();
    }
}
