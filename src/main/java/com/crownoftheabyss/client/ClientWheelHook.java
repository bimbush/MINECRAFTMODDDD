package com.crownoftheabyss.client;

/** Decides what pressing the wheel key does. Step 3 swaps the toggle for opening SovereignWheelScreen. */
public class ClientWheelHook {
    /** @return true if the key should simply toggle Authority Mode. */
    public static boolean onWheelKey() { return true; }
}
