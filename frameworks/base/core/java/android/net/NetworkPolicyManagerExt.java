/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.net;

import static android.net.ConnectivityManager.isNetworkTypeValid;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.NetworkCapabilities;
import android.net.NetworkPolicyRule;
import android.util.ArrayMap;
import android.util.ArraySet;
import android.util.Pair;
import android.util.Slog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Class that creates and modifies network policy rules for service ExtNetworkService.
 *
 * {@hide}
 */
public class NetworkPolicyManagerExt extends INetworkPolicyManagerExt.Stub {

    static final String TAG = "NetworkPolicyExt";
    private static final boolean LOGD = true;

    private enum ErrorCode {
        ERR_OK,
        ERR_NULL, //Argument not applicable or null
        ERR_NOTFOUND
    }

    /**
     * The map stores pair of type and capabilities mask as a key and default policy as a value.
     */
    private final ArrayMap<Pair<Integer, Long>, Boolean> mDefaultPolicyList = new ArrayMap<>();

    /**
     * The map stores pair of type and capabilities mask as a key and the list of NetworkPolicyRule
     * as a value.
     */
    private final ArrayMap<Pair<Integer, Long>, List<NetworkPolicyRule>> mRuleList = new ArrayMap<>();
    private final Context mContext;

    public NetworkPolicyManagerExt(Context context) {
        logd("Created");
        mContext = context;
    }

    /**
     * Set default policy (allow/deny) for the selected network type and capabilities descriptor.
     *
     * @param type - network type
     * @param capabilities - network capabilities
     * @param isBlockedByDefault - if true the access will be denied by default for all
     *                          applications, otherwise it will be allowed.
     * @return operation result code
     */
    @Override
    public int setDefaultPolicy(
            int type, NetworkCapabilities capabilities, boolean isBlockedByDefault) {
        ErrorCode result = ErrorCode.ERR_NULL;
        logd("setDefaultPolicy(type, capabilities, isBlockedByDefault) with "
                + type + " "
                + capabilities + " "
                + isBlockedByDefault);
        if (isNetworkTypeValid(type) && capabilities != null) {
            synchronized (this) {
                long capsMask = getCapabilityMask(capabilities);
                Pair<Integer, Long> pair = Pair.create(type, capsMask);
                mDefaultPolicyList.put(pair, isBlockedByDefault);
                result = ErrorCode.ERR_OK;
            }
        }
        return result.ordinal();
    }

    /**
     * Replaces the current list (possibly empty) of network policies by the new one.
     *
     * @param type - network type
     * @param capabilities - network capabilities
     * @param policies - list of network block policies
     * @return operation result code
     */
    @Override
    public int replacePolicies(
            int type, NetworkCapabilities capabilities, List<NetworkPolicyRule> policies) {
        ErrorCode result = ErrorCode.ERR_NULL;
        logd("replacePolicies(type, capabilities, policies) with "
                + type + " "
                + capabilities + " "
                + policies);
        if (isNetworkTypeValid(type) && capabilities != null && policies != null) {
            synchronized (this) {
                long capsMask = getCapabilityMask(capabilities);
                Pair<Integer, Long> pair = Pair.create(type, capsMask);
                mRuleList.put(pair, policies);
                result = ErrorCode.ERR_OK;
            }
        }
        return result.ordinal();
    }

    /**
     * Checks block condition for the UID and selected network type and capabilities.
     * Used by ConnectivityService.
     *
     * @param uid UID of the application
     * @param type - network type
     * @param caps - network capabilities
     * @return true if blocked, otherwise is false
     */
    public boolean isUidNetworkingBlockedByTypeAndCapabilities(
            int uid, int type, NetworkCapabilities caps) {
        boolean isBlocked = getDefaultPolicy(type, caps);
        logd("isUidNetworkingBlockedByType(uid, type, caps) with "
                + uid + " "
                + type + " "
                + caps);
        List<NetworkPolicyRule> netRuleList = getPolicies(type, caps);
        if (netRuleList != null) {
            ArraySet<String> packetMatchList = getPackageMatchList(uid);
            synchronized (this) {
                for (NetworkPolicyRule netRule : netRuleList) {
                    boolean ruleFound = false;
                    if (netRule.getType() == NetworkPolicyType.AID) {
                        if (Integer.parseInt(netRule.getValue()) == uid) {
                            isBlocked = netRule.isBlocked();
                            break;
                        }
                    } else if (packetMatchList != null) {
                        for (String key : packetMatchList) {
                            if (netRule.getType() == NetworkPolicyType.PACKAGE_MATCHES) {
                                if (key.matches(netRule.getValue())) {
                                    isBlocked = netRule.isBlocked();
                                    ruleFound = true;
                                    break;
                                }
                            } else if (netRule.getType() == NetworkPolicyType.PACKAGE_BELONGS) {
                                if (key.equals(netRule.getValue())) {
                                    isBlocked = netRule.isBlocked();
                                    ruleFound = true;
                                    break;
                                }
                            }
                        }
                    }
                    if (ruleFound == true) break;
                }
            }
        }
        logd(uid + " isBlocked=" + isBlocked);
        return isBlocked;
    }

    /**
     * Returns network policy rules list for the selected pair of network type/capabilities.
     *
     * @param type - network type
     * @param caps - network capabilities
     * @return list of network block policies
     */
    private List<NetworkPolicyRule> getPolicies(int type, NetworkCapabilities caps) {
        logd("getPolicies(type, caps) with " + type + " " + caps);
        List<NetworkPolicyRule> policies = null;
        synchronized (this) {
            long capsMask = getCapabilityMask(caps);
            for (Pair<Integer, Long> key : mRuleList.keySet()) {
                boolean netTypeMatches = type == key.first;
                boolean capabilityMatches = key.second == (capsMask & key.second);
                if (netTypeMatches && capabilityMatches) {
                    policies = mRuleList.get(key);
                    break;
                }
            }
        }
        return policies;
    }

    /**
     * Get default policy (allow/deny) for the selected pair of network type/capabilities.
     *
     * @param type - network type
     * @param caps - network capabilities
     * @return true if the access is blocked by default, otherwise returns false.
     */
    private boolean getDefaultPolicy(int type, NetworkCapabilities caps) {
        logd("getDefaultPolicy(type, caps) with " + type + " " + caps);
        boolean retVal = false;
        synchronized (this) {
            long capsMask = getCapabilityMask(caps);
            for (Pair<Integer, Long> key : mDefaultPolicyList.keySet()) {
                boolean netTypeMatches = type == key.first;
                boolean capabilityMatches = key.second == (capsMask & key.second);
                if (netTypeMatches && capabilityMatches) {
                    Boolean defaultPolicy = mDefaultPolicyList.get(key);
                    retVal = defaultPolicy != null ? defaultPolicy : false;
                    break;
                }
            }
        }
        return retVal;
    }

    private ArraySet<String> getPackageMatchList(int uid) {
        PackageManager pm = mContext.getPackageManager();
        logd("getPackageMatchList pm=" + (pm != null ? "not null" : "null"));
        ArraySet<String> keySet = new ArraySet<>();
        try {
            String[] packages = pm.getPackagesForUid(uid);
            keySet.addAll(Arrays.asList(packages));;
        } catch (Exception e) {
            logd("getPackageMatchList Exception");
            keySet = null;
        }
        return keySet;
    }

    private void logd(String message) {
        if (LOGD) {
            Slog.d(TAG, message);
        }
    }

    private long getCapabilityMask(NetworkCapabilities capabilities) {
        long capsMask = 0L;
        int[] caps = capabilities.getCapabilities();
        for (int cap : caps) {
            capsMask |= (1L << cap);
        }
        return capsMask;
    }
}
