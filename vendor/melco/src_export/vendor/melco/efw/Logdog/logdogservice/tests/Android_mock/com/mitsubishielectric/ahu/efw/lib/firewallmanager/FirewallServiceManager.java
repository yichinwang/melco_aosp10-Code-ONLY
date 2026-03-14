/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.firewallmanager;

import android.os.IBinder;
import java.util.Map;
import android.os.RemoteException;

import java.lang.invoke.MethodHandles;

public final class FirewallServiceManager {

    public static final String RULE_CARPLAY = "rule_carplay";
    public static final String RULE_WIFI_CARPLAY = "rule_wifi_carplay";
    public static final String RULE_WIFI_ANDROID_AUTO = "rule_wifi_android_auto";
    public static final String RULE_ADB_OVER_WIFI = "rule_adb_over_wifi";
    public static final String RULE_NUANCE_TOOL = "rule_nuance_tool";
    public static final String RULE_EXTERNAL_LOGGING = "rule_external_logging";
    public static final int PARAM_DST_ADDR_V4 = 0;
    public static final int PARAM_DST_ADDR_V6 = 1;
    public static final int PARAM_IN_INTERFACE = 2;
    public static final int PARAM_DST_PORT = 3;
    public static final int PIN_RET_FAIL = 0;
    public static final int PIN_RET_OK = 1;
    public static final int PIN_RET_NOTHINGTODO = 2;

    private static FirewallServiceManager sInstance = null;

    private FirewallServiceManager() {
    }

    public static synchronized FirewallServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new FirewallServiceManager();
        }
        return sInstance;
    }

    public static void setBinder(IBinder iBinder) {
    }

    public int pinRuleset(String ruleset_name, Map params) throws RemoteException {
        return PIN_RET_NOTHINGTODO;
    }

    public int unpinRuleset(String ruleset_name) throws RemoteException {
        return PIN_RET_NOTHINGTODO;
    }

    public String[] getRuleset() throws RemoteException {
        return new String[]{ RULE_ADB_OVER_WIFI };
    }

    public String[] getActiveRuleset() throws RemoteException {
        return new String[]{ RULE_ADB_OVER_WIFI };
    }
}
