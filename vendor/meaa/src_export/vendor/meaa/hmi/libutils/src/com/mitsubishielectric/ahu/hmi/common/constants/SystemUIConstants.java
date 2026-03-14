package com.mitsubishielectric.ahu.hmi.common.constants;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Created by kluzan on 12/23/15.
 */
public class SystemUIConstants {
    // Duplicate here till completely switched to Andorid N
    public static final String ACTION_USER_UNLOCKED = "android.intent.action.USER_UNLOCKED";
    public static final int LIBSYSTEMUI_VERSION = 3;
    public static final String PREF_EXITED_CLEANLY = "EXITED_CLEANLY";
    public static final String PREF_DIRTY_EXITS_COUNT = "DIRTY_EXIT_COUNT";
    // max count of process terminations(because of crash) until it needs to clean workspace
    public static final int DIRTY_EXIT_MAX_COUNT = 3;
    public static final String NAVIGATION_INITIALISED_ACTION = "NAVIGATION_INITIALISED";
    public static final String NAVBAR_STATE_CHANGED_ACTION = "NAVBAR_STATE_CHANGED";
    public static final String NAVBAR_STATE_EXTRA = "NAVBAR_STATE";
    // Second-party apps
    public static final String PACKAGE_ASSIST = "com.fca.uconnect.assist";
    public static final String PACKAGE_SOS = "com.fca.uconnect.sos";
    public static final String PACKAGE_WIFIHOTSPOT = "com.fca.uconnect.wifihotspot";
    public static final String PACKAGE_IVA = "com.fca.uconnect.iva";
    public static final String PACKAGE_AOTA = "com.fca.uconnect.aota";
    public static final String PACKAGE_AOTA_UPDATER = "com.fca.uconnect.aotaupdater";
    public static final String PACKAGE_TC = "com.fca.uconnect.tc";
    public static final String PACKAGE_APP_DRAWER = "com.mitsubishielectric.ahu.appdrawer";
    public static final Set<String> SECOND_PARTY_APPS =
            new HashSet<>(Arrays.asList(PACKAGE_ASSIST, PACKAGE_SOS,
                    PACKAGE_WIFIHOTSPOT, PACKAGE_IVA, PACKAGE_AOTA, PACKAGE_AOTA_UPDATER, PACKAGE_TC));

}
