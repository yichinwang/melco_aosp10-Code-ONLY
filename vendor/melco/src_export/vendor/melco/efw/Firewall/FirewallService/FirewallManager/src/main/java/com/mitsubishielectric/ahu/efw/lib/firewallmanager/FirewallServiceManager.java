/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.firewallmanager;

import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.RequiresPermission;
import java.util.Map;

/** FirewallServiceManager is wrapper class of FirewallService */
public final class FirewallServiceManager {
    /** Rule carplay allows to set neccessary firewall rules to enable carplay functionality */
    public static final String RULE_CARPLAY = "rule_carplay";

    /**
     * Rule wifi carplay allows to set neccessary firewall rules to enable carplay over wifi traffic
     * to go through
     */
    public static final String RULE_WIFI_CARPLAY = "rule_wifi_carplay";

    /**
     * Rule wifi android auto allows to set neccessary firewall rules to enable android auto over
     * wifi traffic to go through
     */
    public static final String RULE_WIFI_ANDROID_AUTO = "rule_wifi_android_auto";

    /**
     * Rule adb over wifi allows to set neccessary firewall rules to enable adb traffic to go
     * through wifi
     */
    public static final String RULE_ADB_OVER_WIFI = "rule_adb_over_wifi";

    /**
     * Rule nuance tool allows to set neccessary firewall rules to enable nuance related traffic to
     * go through
     */
    public static final String RULE_NUANCE_TOOL = "rule_nuance_tool";

    /**
     * Rule external logging allows to set neccessary firewall rules to enable external logging
     * related traffic to go through
     */
    public static final String RULE_EXTERNAL_LOGGING = "rule_external_logging";

    /**
     * Rule eqtool allows to set neccessary firewall rules to enable eqtool related traffic to go
     * through
     */
    public static final String RULE_EQTOOL = "rule_eqtool";

    /** Parameter used for providing ip v4 address while pinning a ruleset */
    public static final int PARAM_DST_ADDR_V4 = 0;

    /** Parameter used for providing ip v6 address while pinning a ruleset */
    public static final int PARAM_DST_ADDR_V6 = 1;

    /** Parameter used for providing interface while pinning a ruleset */
    public static final int PARAM_IN_INTERFACE = 2;

    /** Parameter used for providing destination port while pinning a ruleset */
    public static final int PARAM_DST_PORT = 3;

    /** Parameter used for providing protocol (TCP or UDP) while pinning a ruleset */
    public static final int PARAM_PROTOCOL = 4;

    /** Return value from (un)pin ruleset */
    public static final int PIN_RET_FAIL = 0;

    /** Return value from (un)pin ruleset */
    public static final int PIN_RET_OK = 1;

    /**
     * Return value from (un)pin ruleset pin: already pinned unpin: already unpinned or was not
     * pinned
     */
    public static final int PIN_RET_NOTHINGTODO = 2;

    public static final String ACCESS_MELCO_FIREWALL_PERMISSION_NAME =
            "com.mitsubishielectric.ahu.efw.firewall.permission.ACCESS_MELCO_FIREWALL";

    private final IFirewallService mService;
    private static IBinder sIBinder = null;
    private static FirewallServiceManager sInstance = null;
    /**
     * Constructor of FirewallServiceManager
     *
     * @throws IllegalStateException if sIBinder is null or Service is not initialized or
     */
    private FirewallServiceManager() {
        if (sIBinder != null) {
            mService = IFirewallService.Stub.asInterface(sIBinder);
            if (mService == null) {
                throw new IllegalStateException(
                        "Failed to find FirewallService, service is NULL, setBinder() has to be called");
            }
        } else {
            throw new IllegalStateException("IBinder not set");
        }
    }
    /**
     * This method is entry point to get instance of FirewallServiceManager
     *
     * @return FirewallServiceManager instance.
     */
    @RequiresPermission(ACCESS_MELCO_FIREWALL_PERMISSION_NAME)
    @NonNull
    public static synchronized FirewallServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new FirewallServiceManager();
        }
        return sInstance;
    }
    /**
     * This method set binder interface to FirewallServiceManager.
     *
     * @param iBinder This is binder interface to FirewallServiceManager.
     */
    @RequiresPermission(ACCESS_MELCO_FIREWALL_PERMISSION_NAME)
    public static void setBinder(@NonNull IBinder iBinder) {
        sIBinder = iBinder;
    }

    /**
     * Pin firewall according to predefined rule set.
     *
     * @param ruleSetName ruleset name to be set
     * @param params parameters to be used for preparing firewall rules
     * @return PIN_RET_OK/FAIL/NOTHINGTODO
     * @throws RemoteException rethrows Androids RemoteException
     */
    @RequiresPermission(ACCESS_MELCO_FIREWALL_PERMISSION_NAME)
    public int pinRuleset(@NonNull String ruleSetName, @NonNull Map<Integer, String> params)
            throws RemoteException {
        return mService.pinRuleset(ruleSetName, params);
    }

    /**
     * Unpin firewall according to predefined rule set.
     *
     * @param ruleSetName ruleset name to be set
     * @return PIN_RET_OK/FAIL/NOTHINGTODO
     * @throws RemoteException rethrows Androids RemoteException
     */
    @RequiresPermission(ACCESS_MELCO_FIREWALL_PERMISSION_NAME)
    public int unpinRuleset(@NonNull String ruleSetName) throws RemoteException {
        return mService.unpinRuleset(ruleSetName);
    }

    /**
     * Returns available signatures (rulesets)
     *
     * @return all supported rulesets. If any signature is included in result, client can use the
     *     signature for 1st argument of pinRuleset()
     * @throws RemoteException rethrows Androids RemoteException
     */
    @RequiresPermission(ACCESS_MELCO_FIREWALL_PERMISSION_NAME)
    @NonNull
    public String[] getRuleset() throws RemoteException {
        return mService.getRuleset();
    }

    /**
     * Returns active signatures (rulesets)
     *
     * @return applied rulesets
     * @throws RemoteException rethrows Androids RemoteException
     */
    @RequiresPermission(ACCESS_MELCO_FIREWALL_PERMISSION_NAME)
    @NonNull
    public String[] getActiveRuleset() throws RemoteException {
        return mService.getActiveRuleset();
    }
}
