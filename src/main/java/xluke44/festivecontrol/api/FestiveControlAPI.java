package xluke44.festivecontrol.api;

import xluke44.festivecontrol.config.FestiveControlConfig;

public final class FestiveControlAPI {
    private FestiveControlAPI() {
    }

    public static boolean isConfigurationLoaded() {
        return FestiveControlConfig.isLoaded();
    }

    public static boolean isHalloweenEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.isHalloweenEnabled();
    }

    public static boolean isChristmasEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.isChristmasEnabled();
    }

    public static boolean isNewYearEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.isNewYearEnabled();
    }

    public static boolean isZombiePumpkinsEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.isZombiePumpkinsEnabled();
    }

    public static boolean isSkeletonPumpkinsEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.isSkeletonPumpkinsEnabled();
    }

    public static boolean areBatSpawnChangesEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.areBatSpawnChangesEnabled();
    }

    public static boolean areChestPresentTexturesEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.areChestPresentTexturesEnabled();
    }

    public static boolean isHalloweenSplashTextEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.isHalloweenSplashTextEnabled();
    }

    public static boolean isChristmasSplashTextEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.isChristmasSplashTextEnabled();
    }

    public static boolean isNewYearSplashTextEnabled() {
        requireConfigurationLoaded();
        return FestiveControlConfig.isNewYearSplashTextEnabled();
    }

    private static void requireConfigurationLoaded() {
        if (!FestiveControlConfig.isLoaded()) {
            throw new IllegalStateException(
                "Festive Control configuration is not loaded yet. "
                    + "Call the API after Festive Control pre-initialization, "
                    + "or declare required-after:festivecontrol."
            );
        }
    }
}
