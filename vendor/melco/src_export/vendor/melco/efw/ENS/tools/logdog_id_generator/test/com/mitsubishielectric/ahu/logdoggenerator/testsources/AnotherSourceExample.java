package com.mitsubishielectric.ahu.logdoggenerator.testsources;

public class AnotherSourceExample {
    public static boolean isWifiApEnabled(WifiManager manager) {
        return false;
    }

    public static boolean intToBoolean(int value) {
        return false;
    }

    public static boolean isWifiApEnabled(WifiManager manager, int band) {
        return false;
    }

    private static class WifiManager {
        WifiManager get() {
            return this;
        }
    }
}
