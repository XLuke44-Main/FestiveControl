package xluke44.festivecontrol.core;

import xluke44.festivecontrol.api.FestiveControlAPI;

public final class FestiveControlCoreHooks {
    private FestiveControlCoreHooks() {
    }

    public static boolean isZombiePumpkinsEnabled() {
        return FestiveControlAPI.isZombiePumpkinsEnabled();
    }

    public static boolean isSkeletonPumpkinsEnabled() {
        return FestiveControlAPI.isSkeletonPumpkinsEnabled();
    }

    public static boolean areBatSpawnChangesEnabled() {
        return FestiveControlAPI.areBatSpawnChangesEnabled();
    }

    public static boolean areChristmasChestTexturesEnabled() {
        return FestiveControlAPI.areChestPresentTexturesEnabled();
    }
}
