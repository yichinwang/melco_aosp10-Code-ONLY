package com.mitsubishielectric.ahu.efw.firewall;

import static com.mitsubishielectric.ahu.efw.firewall.RuleBuilder.supportedRuleSets;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.ACCESS_MELCO_FIREWALL_PERMISSION_NAME;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_FAIL;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_NOTHINGTODO;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_OK;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.IFirewallService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** IFirewallService implementation */
public class FirewallServiceImpl extends IFirewallService.Stub {
    private static final String EXCEPTION_TEXT =
            "Permission "
                    + ACCESS_MELCO_FIREWALL_PERMISSION_NAME
                    + " is required to call this function";
    private final Context mContext;
    private final Map<String, Boolean> mRuleSetMap = new HashMap<>();
    private final FirewallDaemonClient mFirewallDaemonClient;
    private final RuleBuilder mRuleBuilder;

    FirewallServiceImpl(Context context, FirewallDaemonClient client, RuleBuilder ruleBuilder) {
        mContext = context;
        mFirewallDaemonClient = client;
        mRuleBuilder = ruleBuilder;
    }

    /**
     * Pin firewall according to predefined rule set.
     *
     * @param rulesetName ruleset name to be set
     * @param params parameters to be used for preparing firewall rules
     * @return PIN_RET_OK/FAIL/NOTHINGTODO
     */
    @Override
    public synchronized int pinRuleset(@NonNull String rulesetName, @Nullable Map params) {
        mContext.enforceCallingOrSelfPermission(
                ACCESS_MELCO_FIREWALL_PERMISSION_NAME, EXCEPTION_TEXT);
        FirewallLogMsg.i("FIREWALL_SERVICE. to pin ruleset %s", rulesetName);

        int result = PIN_RET_OK;
        String errorMessage = "";

        if (!mRuleSetMap.containsKey(rulesetName)) {
            result = PIN_RET_FAIL;
            errorMessage = "Error: unsupported ruleset " + rulesetName;
        }

        if (result == PIN_RET_OK && Boolean.TRUE.equals(mRuleSetMap.get(rulesetName))) {
            result = PIN_RET_NOTHINGTODO;
            errorMessage = rulesetName + " ruleset already set. Nothing to be done";
        }

        if (result == PIN_RET_OK && params == null) {
            result = PIN_RET_FAIL;
            errorMessage = "Provide parameters for ruleset " + rulesetName;
        }

        if (result == PIN_RET_OK && !pinRulesetImpl(rulesetName, params)) {
            result = PIN_RET_FAIL;
            errorMessage = "Error while pinning ruleset" + rulesetName;
        }

        if (result == PIN_RET_OK) {
            mRuleSetMap.put(rulesetName, true);
        } else {
            FirewallLogMsg.w("FIREWALL_SERVICE. pinRuleset(), error: %s", errorMessage);
        }
        return result;
    }

    /**
     * Unpin firewall according to predefined rule set.
     *
     * @param rulesetName ruleset name to be set
     * @return PIN_RET_OK/FAIL/NOTHINGTODO
     */
    @Override
    public synchronized int unpinRuleset(@NonNull String rulesetName) {
        mContext.enforceCallingOrSelfPermission(
                ACCESS_MELCO_FIREWALL_PERMISSION_NAME, EXCEPTION_TEXT);
        FirewallLogMsg.i("FIREWALL_SERVICE. to unpin ruleset %s", rulesetName);
        int result = PIN_RET_OK;
        String errorMessage = "";

        if (!mRuleSetMap.containsKey(rulesetName)) {
            result = PIN_RET_FAIL;
            errorMessage = "Error: unsupported ruleset " + rulesetName;
        }

        if (result == PIN_RET_OK && Boolean.FALSE.equals(mRuleSetMap.get(rulesetName))) {
            result = PIN_RET_NOTHINGTODO;
            errorMessage = rulesetName + " ruleset is not set. Nothing to be done";
        }

        if (result == PIN_RET_OK && !unpinRulesetImpl(rulesetName)) {
            result = PIN_RET_FAIL;
            errorMessage = "Error while unpinning ruleset: " + rulesetName;
        }

        if (result == PIN_RET_OK) {
            mRuleSetMap.put(rulesetName, false);
        } else {
            FirewallLogMsg.w("FIREWALL_SERVICE. unpinRuleset(), error: %s", errorMessage);
        }
        return result;
    }

    /**
     * Returns available rulesets
     *
     * @return all supported rulesets. If any signature is included in result, client can use the
     *     signature for 1st argument of pinRuleset()
     */
    @Override
    @NonNull
    public String[] getRuleset() {
        mContext.enforceCallingOrSelfPermission(
                ACCESS_MELCO_FIREWALL_PERMISSION_NAME, EXCEPTION_TEXT);
        return supportedRuleSets;
    }

    /**
     * Returns active signatures (rulesets)
     *
     * @return applied rulesets
     */
    @Override
    @NonNull
    public String[] getActiveRuleset() {
        mContext.enforceCallingOrSelfPermission(
                ACCESS_MELCO_FIREWALL_PERMISSION_NAME, EXCEPTION_TEXT);
        if (mRuleSetMap.isEmpty()) {
            FirewallLogMsg.i("FIREWALL_SERVICE. No active rulesets");
            return new String[0];
        }

        List<String> activeRuleset = new ArrayList<>();
        for (Map.Entry<String, Boolean> entry : mRuleSetMap.entrySet()) {
            if (Boolean.TRUE.equals(entry.getValue())) {
                activeRuleset.add(entry.getKey());
            }
        }
        return activeRuleset.toArray(new String[activeRuleset.size()]);
    }

    /**
     * Inits chains which are handled by this service Meaning flushs each and every supported chain
     */
    public void initRulesets() {
        for (String rulesetName : supportedRuleSets) {
            mRuleSetMap.put(rulesetName, false);
            unpinRulesetImpl(rulesetName);
        }
    }

    /** Flushes chains realted to supported rulesets */
    private void flushRulesets() {
        for (String rulesetName : supportedRuleSets) {
            unpinRulesetImpl(rulesetName);
        }
    }

    /** Unpins ruleset by sending flush commands for particular chain */
    public boolean unpinRulesetImpl(@NonNull String rulesetName) {
        try {
            mRuleBuilder.prepareRulesets(rulesetName, null, mContext.getResources());
        } catch (IllegalArgumentException e) {
            FirewallLogMsg.w("FIREWALL_SERVICE. unpinRulesetImpl(), error: %s", e.toString());
            return false;
        }
        String[] rules = mRuleBuilder.buildFlushRules();
        return mFirewallDaemonClient.execCommands(rules);
    }

    /** Pins ruleset by sending "append" commands for particular chain */
    public boolean pinRulesetImpl(
            @NonNull String rulesetName, @Nullable Map<Integer, String> params) {
        try {
            mRuleBuilder.prepareRulesets(rulesetName, params, mContext.getResources());
        } catch (IllegalArgumentException e) {
            FirewallLogMsg.w("FIREWALL_SERVICE. pinRulesetImpl(), error: %s", e.toString());
            return false;
        }
        String[] rules = mRuleBuilder.buildRuleset();
        return mFirewallDaemonClient.execCommands(rules);
    }

    public void onDestroy() {
        flushRulesets();
        mFirewallDaemonClient.cleanUp();
    }
}
