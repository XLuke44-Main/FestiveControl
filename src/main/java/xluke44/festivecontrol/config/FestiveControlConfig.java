package xluke44.festivecontrol.config;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class FestiveControlConfig {
    private static final String TEMPLATE_RESOURCE = "/festivecontrol.cfg";
    private static final Pattern CATEGORY_PATTERN =
        Pattern.compile("^\\s*([A-Za-z0-9_]+)\\s*\\{\\s*$");
    private static final Pattern VALUE_PATTERN =
        Pattern.compile("^(\\s*B:)([A-Za-z0-9_]+)(\\s*=\\s*)(true|false)(.*)$", Pattern.CASE_INSENSITIVE);

    private static final Map<String, Boolean> DEFAULT_SETTINGS = createDefaultSettings();
    private static String templateText;

    private static File configFile;
    private static volatile boolean loaded;
    private static long lastModified;
    private static long lastLength;

    private static volatile boolean enableHalloween = true;
    private static volatile boolean enableChristmas = true;
    private static volatile boolean enableNewYear = true;

    private static volatile boolean enableZombiePumpkins = true;
    private static volatile boolean enableSkeletonPumpkins = true;
    private static volatile boolean enableBatSpawnChanges = true;
    private static volatile boolean enableHalloweenMainMenuSplashText = true;

    private static volatile boolean enableChestPresentTextures = true;
    private static volatile boolean enableChristmasMainMenuSplashText = true;

    private static volatile boolean enableNewYearMainMenuSplashText = true;

    private FestiveControlConfig() {
    }

    private static Map<String, Boolean> createDefaultSettings() {
        Map<String, Boolean> defaults = new LinkedHashMap<String, Boolean>();
        defaults.put("general.enableHalloween", true);
        defaults.put("general.enableChristmas", true);
        defaults.put("general.enableNewYear", true);
        defaults.put("halloween.enableZombiePumpkins", true);
        defaults.put("halloween.enableSkeletonPumpkins", true);
        defaults.put("halloween.enableBatSpawnChanges", true);
        defaults.put("halloween.enableMainMenuSplashText", true);
        defaults.put("christmas.enableChestPresentTextures", true);
        defaults.put("christmas.enableMainMenuSplashText", true);
        defaults.put("newyear.enableMainMenuSplashText", true);
        return defaults;
    }

    public static synchronized void load(File file) {
        if (file == null) {
            throw new IllegalArgumentException("The Forge-suggested config file must not be null.");
        }

        configFile = file;
        try {
            if (!file.isFile()) {
                writeFileAtomically(file, getTemplateText());
            }

            Map<String, Boolean> values = parseValues(readFile(file));
            applyValues(values);
            rememberFileState();
            loaded = true;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load Festive Control configuration: " + file, exception);
        }
    }

    public static synchronized Map<String, Boolean> getSettingsSnapshot() {
        Map<String, Boolean> values = new LinkedHashMap<String, Boolean>();
        values.put("general.enableHalloween", enableHalloween);
        values.put("general.enableChristmas", enableChristmas);
        values.put("general.enableNewYear", enableNewYear);
        values.put("halloween.enableZombiePumpkins", enableZombiePumpkins);
        values.put("halloween.enableSkeletonPumpkins", enableSkeletonPumpkins);
        values.put("halloween.enableBatSpawnChanges", enableBatSpawnChanges);
        values.put("halloween.enableMainMenuSplashText", enableHalloweenMainMenuSplashText);
        values.put("christmas.enableChestPresentTextures", enableChestPresentTextures);
        values.put("christmas.enableMainMenuSplashText", enableChristmasMainMenuSplashText);
        values.put("newyear.enableMainMenuSplashText", enableNewYearMainMenuSplashText);
        return values;
    }

    public static synchronized void saveSettings(Map<String, Boolean> newValues) throws IOException {
        if (configFile == null) {
            throw new IllegalStateException("Festive Control configuration has not been loaded yet.");
        }

        Map<String, Boolean> completeValues = getSettingsSnapshot();
        if (newValues != null) {
            for (String key : DEFAULT_SETTINGS.keySet()) {
                Boolean value = newValues.get(key);
                if (value != null) {
                    completeValues.put(key, value);
                }
            }
        }

        String existingContents = readFile(configFile);
        String updatedContents = updateValuesInExistingFile(existingContents, completeValues);
        if (!updatedContents.equals(existingContents)) {
            writeFileAtomically(configFile, updatedContents);
        }
        applyValues(completeValues);
        rememberFileState();
    }

    public static synchronized void reloadFromDisk() {
        if (configFile != null) {
            load(configFile);
        }
    }

    public static synchronized void reloadIfChanged() {
        if (configFile == null) {
            return;
        }

        if (!configFile.isFile()) {
            load(configFile);
            return;
        }

        long modified = configFile.lastModified();
        long length = configFile.length();
        if (modified != lastModified || length != lastLength) {
            load(configFile);
        }
    }

    private static String getTemplateText() throws IOException {
        if (templateText != null) {
            return templateText;
        }

        InputStream input = FestiveControlConfig.class.getResourceAsStream(TEMPLATE_RESOURCE);
        if (input == null) {
            throw new IOException("Bundled default config resource is missing: " + TEMPLATE_RESOURCE);
        }

        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            templateText = new String(output.toByteArray(), StandardCharsets.UTF_8);
            return templateText;
        } finally {
            input.close();
        }
    }

    private static String readFile(File file) throws IOException {
        byte[] bytes = Files.readAllBytes(file.toPath());
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static Map<String, Boolean> parseValues(String contents) {
        Map<String, Boolean> values = new LinkedHashMap<String, Boolean>(DEFAULT_SETTINGS);
        String currentCategory = null;
        String[] lines = contents.split("\\r?\\n", -1);

        for (String line : lines) {
            Matcher categoryMatcher = CATEGORY_PATTERN.matcher(line);
            if (categoryMatcher.matches()) {
                currentCategory = categoryMatcher.group(1).toLowerCase(Locale.ROOT);
                continue;
            }

            if (line.trim().equals("}")) {
                currentCategory = null;
                continue;
            }

            if (currentCategory == null) {
                continue;
            }

            Matcher valueMatcher = VALUE_PATTERN.matcher(line);
            if (valueMatcher.matches()) {
                String key = currentCategory + "." + valueMatcher.group(2);
                if (DEFAULT_SETTINGS.containsKey(key)) {
                    values.put(key, Boolean.valueOf(valueMatcher.group(4).toLowerCase(Locale.ROOT)));
                }
            }
        }

        return values;
    }

    private static String updateValuesInExistingFile(String contents, Map<String, Boolean> values) {
        String[] lines = contents.split("\\n", -1);
        StringBuilder output = new StringBuilder(contents.length() + 16);
        String currentCategory = null;

        for (int index = 0; index < lines.length; index++) {
            String line = lines[index];
            Matcher categoryMatcher = CATEGORY_PATTERN.matcher(line);
            if (categoryMatcher.matches()) {
                currentCategory = categoryMatcher.group(1).toLowerCase(Locale.ROOT);
            } else if (line.trim().equals("}")) {
                currentCategory = null;
            } else if (currentCategory != null) {
                Matcher valueMatcher = VALUE_PATTERN.matcher(line);
                if (valueMatcher.matches()) {
                    String key = currentCategory + "." + valueMatcher.group(2);
                    Boolean value = values.get(key);
                    if (value != null) {
                        line = valueMatcher.group(1) + valueMatcher.group(2)
                            + valueMatcher.group(3) + value.toString().toLowerCase(Locale.ROOT)
                            + valueMatcher.group(5);
                    }
                }
            }

            output.append(line);
            if (index < lines.length - 1) {
                output.append('\n');
            }
        }
        return output.toString();
    }

    private static void writeFileAtomically(File file, String contents) throws IOException {
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("Unable to create config directory: " + parent);
        }

        Path target = file.toPath();
        Path directory = target.toAbsolutePath().getParent();
        Path temporary = Files.createTempFile(directory, "festivecontrol-", ".tmp");
        try {
            Files.write(temporary, contents.getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static void applyValues(Map<String, Boolean> values) {
        enableHalloween = isTrue(values, "general.enableHalloween");
        enableChristmas = isTrue(values, "general.enableChristmas");
        enableNewYear = isTrue(values, "general.enableNewYear");
        enableZombiePumpkins = isTrue(values, "halloween.enableZombiePumpkins");
        enableSkeletonPumpkins = isTrue(values, "halloween.enableSkeletonPumpkins");
        enableBatSpawnChanges = isTrue(values, "halloween.enableBatSpawnChanges");
        enableHalloweenMainMenuSplashText = isTrue(values, "halloween.enableMainMenuSplashText");
        enableChestPresentTextures = isTrue(values, "christmas.enableChestPresentTextures");
        enableChristmasMainMenuSplashText = isTrue(values, "christmas.enableMainMenuSplashText");
        enableNewYearMainMenuSplashText = isTrue(values, "newyear.enableMainMenuSplashText");
    }

    private static boolean isTrue(Map<String, Boolean> values, String key) {
        return Boolean.TRUE.equals(values.get(key));
    }

    private static void rememberFileState() {
        if (configFile != null) {
            lastModified = configFile.lastModified();
            lastLength = configFile.length();
        }
    }

    public static boolean isLoaded() {
        return loaded;
    }

    public static boolean isHalloweenEnabled() {
        return enableHalloween;
    }

    public static boolean isChristmasEnabled() {
        return enableChristmas;
    }

    public static boolean isNewYearEnabled() {
        return enableNewYear;
    }

    public static boolean isZombiePumpkinsEnabled() {
        return enableHalloween && enableZombiePumpkins;
    }

    public static boolean isSkeletonPumpkinsEnabled() {
        return enableHalloween && enableSkeletonPumpkins;
    }

    public static boolean areBatSpawnChangesEnabled() {
        return enableHalloween && enableBatSpawnChanges;
    }

    public static boolean isHalloweenSplashTextEnabled() {
        return enableHalloween && enableHalloweenMainMenuSplashText;
    }

    public static boolean areChestPresentTexturesEnabled() {
        return enableChristmas && enableChestPresentTextures;
    }

    public static boolean isChristmasSplashTextEnabled() {
        return enableChristmas && enableChristmasMainMenuSplashText;
    }

    public static boolean isNewYearSplashTextEnabled() {
        return enableNewYear && enableNewYearMainMenuSplashText;
    }
}
