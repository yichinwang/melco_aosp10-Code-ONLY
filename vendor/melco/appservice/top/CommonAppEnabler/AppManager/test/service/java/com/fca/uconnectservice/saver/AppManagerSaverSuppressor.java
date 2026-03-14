/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.saver;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;

public final class AppManagerSaverSuppressor {

    public static void suppressClear() {
        suppressAppManagerSaverMethod("clear");
    }

    public static void suppressGetAll() {
        suppressAppManagerSaverMethod("getAll");
    }

    public static void suppressContains() {
        suppressAppManagerSaverMethod("contains");
    }

    public static void suppressRemoveValue() {
        suppressAppManagerSaverMethod("removeValue");
    }

    public static void suppressSaveIntData() {
        suppressAppManagerSaverMethod("saveIntData");
    }

    public static void suppressGetBoolean() {
        suppressAppManagerSaverMethod("getBoolean");
    }

    public static void suppressSaveBoolean() {
        suppressAppManagerSaverMethod("saveBoolean");
    }

    public static void suppressGetFloat() {
        suppressAppManagerSaverMethod("getFloat");
    }

    public static void suppressSaveFloat() {
        suppressAppManagerSaverMethod("saveFloat");
    }

    public static void suppressSaveFloatData() {
        suppressAppManagerSaverMethod("saveFloatData");
    }

    public static void suppressSaveInt() {
        suppressAppManagerSaverMethod("saveInt");
    }

    public static void suppressGetInt() {
        suppressAppManagerSaverMethod("getInt");
    }

    public static void suppressGetLong() {
        suppressAppManagerSaverMethod("getLong");
    }

    public static void suppressSaveLong() {
        suppressAppManagerSaverMethod("saveLong");
    }

    public static void suppressGetString() {
        suppressAppManagerSaverMethod("getString");
    }

    public static void suppressSaveString() {
        suppressAppManagerSaverMethod("saveString");
    }

    private static void suppressAppManagerSaverMethod(String methodName) {
        PowerMockito.suppress(MemberMatcher.method(AppManagerSaver.class, methodName));
    }

}
