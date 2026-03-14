/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public class SystemProperties {
    static boolean EQToolCanRun = false;

    public static int getInt(String s, int patternTwo) {
        return 0;
    }

    public static void set(String propertyPackage, String toString) {
    }

    public static void setEQToolCanRun(boolean flag) {
        EQToolCanRun = flag;
    }

    public static String get(String s) {
        if (EQToolCanRun) {
            if ("ro.build.type".equals(s)) {
                return "userdebug";
            } else if ("persist.audio.amm.eqtool.enabled".equals(s)) {
                return "1";
            } else {
                return null;
            }
        } else {
            return null;
        }
    }
}
