/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.firewall;

import android.content.res.Resources;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.Pair;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RuleBuilder {
    private RuleParser mRuleParser;
    private Map<Integer, String> mRuleKeyValuePairs;
    private String mOemChain;
    private String[] mRuleDataTobeParsed;
    private List<String> mRulesList;
    private Resources mResources;

    private static final String WAIT = "-w";

    private enum ipVersionEnum {
        IPV4,
        IPV6,
    }

    // The table names shall be in sync with the file StaticFirewall/oem-iptables-init.sh
    // due to the tables are created in that file
    static final String[] supportedRuleSets = {
        FirewallServiceManager.RULE_CARPLAY,
        FirewallServiceManager.RULE_WIFI_CARPLAY,
        FirewallServiceManager.RULE_WIFI_ANDROID_AUTO,
        FirewallServiceManager.RULE_ADB_OVER_WIFI,
        FirewallServiceManager.RULE_NUANCE_TOOL,
        FirewallServiceManager.RULE_EXTERNAL_LOGGING,
        FirewallServiceManager.RULE_EQTOOL
    };

    private static final Map<String, Pair<Integer, Integer>> ruleDataByRuleName = new HashMap<>();

    static {
        ruleDataByRuleName.put(
                FirewallServiceManager.RULE_CARPLAY,
                new Pair<>(R.string.carplay_ruleset, R.array.carplay_ruleset_array));
        ruleDataByRuleName.put(
                FirewallServiceManager.RULE_NUANCE_TOOL,
                new Pair<>(R.string.nuance_tool_ruleset, R.array.nuance_tool_ruleset_array));
        ruleDataByRuleName.put(
                FirewallServiceManager.RULE_WIFI_CARPLAY,
                new Pair<>(R.string.wifi_carplay_ruleset, R.array.wifi_carplay_ruleset_array));
        ruleDataByRuleName.put(
                FirewallServiceManager.RULE_WIFI_ANDROID_AUTO,
                new Pair<>(
                        R.string.wifi_androidauto_ruleset, R.array.wifi_androidauto_ruleset_array));
        ruleDataByRuleName.put(
                FirewallServiceManager.RULE_ADB_OVER_WIFI,
                new Pair<>(R.string.adb_overwifi_ruleset, R.array.adb_overwifi_ruleset_array));
        ruleDataByRuleName.put(
                FirewallServiceManager.RULE_EXTERNAL_LOGGING,
                new Pair<>(
                        R.string.external_logging_ruleset, R.array.external_logging_ruleset_array));
        ruleDataByRuleName.put(
                FirewallServiceManager.RULE_EQTOOL,
                new Pair<>(R.string.eqtool_ruleset, R.array.eqtool_ruleset_array));
    }

    private static final Map<String, Set<Integer>> ruleParameterCheckByRuleName = new HashMap<>();

    static {
        ruleParameterCheckByRuleName.put(FirewallServiceManager.RULE_CARPLAY, new HashSet<>());
        ruleParameterCheckByRuleName.put(FirewallServiceManager.RULE_NUANCE_TOOL, new HashSet<>());
        ruleParameterCheckByRuleName.put(FirewallServiceManager.RULE_WIFI_CARPLAY, new HashSet<>());
        ruleParameterCheckByRuleName.put(
                FirewallServiceManager.RULE_WIFI_ANDROID_AUTO,
                new HashSet<>(Arrays.asList(FirewallServiceManager.PARAM_IN_INTERFACE)));
        ruleParameterCheckByRuleName.put(
                FirewallServiceManager.RULE_ADB_OVER_WIFI,
                new HashSet<>(
                        Arrays.asList(
                                FirewallServiceManager.PARAM_IN_INTERFACE,
                                FirewallServiceManager.PARAM_DST_PORT)));
        ruleParameterCheckByRuleName.put(
                FirewallServiceManager.RULE_EXTERNAL_LOGGING,
                new HashSet<>(Arrays.asList(FirewallServiceManager.PARAM_IN_INTERFACE)));
        ruleParameterCheckByRuleName.put(
                FirewallServiceManager.RULE_EQTOOL,
                new HashSet<>(Arrays.asList(FirewallServiceManager.PARAM_DST_PORT)));
    }

    /**
     * Prepares rulesets to be sent to FirewallDaemon
     *
     * @param ruleName rule name to be processed, the allowed names are defined inside the
     *     FirewallServiceManager class
     * @param params parameters to be used for preparing firewall rules
     * @param resources Service Resources
     * @throws IllegalArgumentException throws the exception if ruleName is out of supported list
     */
    public void prepareRulesets(
            String ruleName, @Nullable Map<Integer, String> params, Resources resources) {
        if ((resources == null) || (params != null && !checkRulesetParams(ruleName, params))) {
            throw new IllegalArgumentException("Check ruleset parameters");
        }
        mResources = resources;
        Pair<Integer, Integer> ruleParametersIds = ruleDataByRuleName.get(ruleName);
        if (ruleParametersIds == null) {
            throw new IllegalArgumentException("wrong rule name:" + ruleName);
        }
        mOemChain = mResources.getString(ruleParametersIds.first);
        mRuleDataTobeParsed = mResources.getStringArray(ruleParametersIds.second);

        FirewallLogMsg.d("FIREWALL_SERVICE. %s to be processed", ruleName);

        mRulesList = new ArrayList<>();
        mRuleParser = new RuleParser();
        mRuleKeyValuePairs = params;
    }

    /**
     * Prepares flush rules
     *
     * @return array of rules to be sent to FirewallDaemon
     */
    public String[] buildFlushRules() {
        return new String[] {
            buildFlushRule(ipVersionEnum.IPV4), buildFlushRule(ipVersionEnum.IPV6)
        };
    }

    private String buildFlushRule(ipVersionEnum ipVersion) {
        Rule rule = new Rule();

        rule.addOptionArgPair(getIptablesCommand(ipVersion), null, false);
        rule.addOptionArgPair(WAIT, null, false);
        rule.addOptionArgPair(mResources.getString(R.string.flush_key), mOemChain, true);
        FirewallLogMsg.d("FIREWALL_SERVICE. buildFlushRule: %s", rule.toString());
        return rule.toString();
    }

    /**
     * Prepares rules to enable one of the ruleset
     *
     * @return array of rules to be sent to FirewallDaemon
     */
    public String[] buildRuleset() {
        if (mRuleKeyValuePairs == null) {
            FirewallLogMsg.i(
                    "FIREWALL_SERVICE. Flush rules are only available for the ruleset: %s",
                    mOemChain);
            return new String[0];
        }
        final String intf = mRuleKeyValuePairs.get(FirewallServiceManager.PARAM_IN_INTERFACE);
        final String ipaddrV4 = mRuleKeyValuePairs.get(FirewallServiceManager.PARAM_DST_ADDR_V4);
        final String ipaddrV6 = mRuleKeyValuePairs.get(FirewallServiceManager.PARAM_DST_ADDR_V6);
        final String destPort = mRuleKeyValuePairs.get(FirewallServiceManager.PARAM_DST_PORT);

        for (String rule : mRuleDataTobeParsed) {
            if (!mRuleParser.parse(rule)) {
                return new String[0];
            }
            String version = mRuleParser.getValue(mResources.getString(R.string.ver_rule_key));
            String protocol = mRuleParser.getValue(mResources.getString(R.string.prot_rule_key));
            if (protocol == null) {
                protocol = mRuleKeyValuePairs.get(FirewallServiceManager.PARAM_PROTOCOL);
            }
            String port = mRuleParser.getValue(mResources.getString(R.string.port_rule_key));
            String match = mRuleParser.getValue(mResources.getString(R.string.match_rule_key));
            String noipaddr =
                    mRuleParser.getValue(mResources.getString(R.string.noipaddr_rule_key));
            String noport = mRuleParser.getValue(mResources.getString(R.string.noport_rule_key));
            String jump = mRuleParser.getValue(mResources.getString(R.string.jump_rule_key));
            boolean doNotUsePort = ((noport != null) && noport.equals("true"));
            if ((port == null) && !doNotUsePort) {
                port = destPort;
            }

            if (jump == null) {
                jump = mResources.getString(R.string.oem_accept);
            }

            if ((noipaddr != null) && noipaddr.equals("true")) {
                mRulesList.add(
                        buildRule(ipVersionEnum.IPV6, protocol, port, intf, null, match, jump));
                mRulesList.add(
                        buildRule(ipVersionEnum.IPV4, protocol, port, intf, null, match, jump));
            } else if (version.equals(mResources.getString(R.string.v6))) {
                mRulesList.add(
                        buildRule(ipVersionEnum.IPV6, protocol, port, intf, ipaddrV6, match, jump));
            } else if (version.equals(
                    mResources.getString(R.string.v4) + mResources.getString(R.string.v6))) {
                mRulesList.add(
                        buildRule(ipVersionEnum.IPV6, protocol, port, intf, ipaddrV6, match, jump));
                mRulesList.add(
                        buildRule(ipVersionEnum.IPV4, protocol, port, intf, ipaddrV4, match, jump));
            }
        }
        return mRulesList.toArray(new String[mRulesList.size()]);
    }

    private String buildRule(
            @NonNull ipVersionEnum ipVersion,
            @NonNull String protocol,
            @Nullable String port,
            @NonNull String intf,
            @Nullable String ipAddr,
            @Nullable String match,
            @Nullable String jump) {
        Rule rule = new Rule();

        rule.addOptionArgPair(getIptablesCommand(ipVersion), null, false);
        rule.addOptionArgPair(WAIT, null, false);
        rule.addOptionArgPair(mResources.getString(R.string.ins_key), mOemChain, true);
        rule.addOptionArgPair(mResources.getString(R.string.intf_key), intf, true);
        rule.addOptionArgPair(mResources.getString(R.string.dest_key), ipAddr, true);
        rule.addOptionArgPair(mResources.getString(R.string.prot_key), protocol, true);
        rule.addOptionArgPair(mResources.getString(R.string.match_key), match, true);
        rule.addOptionArgPair(mResources.getString(R.string.port_key), port, true);
        rule.addOptionArgPair(mResources.getString(R.string.jump_key), jump, true);
        FirewallLogMsg.d("FIREWALL_SERVICE. buildRule: %s", rule.toString());
        return rule.toString();
    }

    private String getIptablesCommand(ipVersionEnum ipVersion) {
        String command = mResources.getString(R.string.ip6tables);
        if (ipVersion == ipVersionEnum.IPV4) {
            command = mResources.getString(R.string.iptables);
        }
        return command;
    }

    private boolean checkRulesetParams(String rulesetName, Map<Integer, String> params) {
        boolean result = true;
        String errorMessage = "";
        Set<Integer> ruleSetParameters = ruleParameterCheckByRuleName.get(rulesetName);
        if (ruleSetParameters == null) {
            errorMessage = "wrong rule name";
            result = false;
        } else {
            for (Integer parameterToCheck : ruleSetParameters) {
                if (!params.containsKey(parameterToCheck)) {
                    errorMessage =
                            "Parameter with id "
                                    + parameterToCheck
                                    + " has to be provided"
                                    + " for the rule set "
                                    + rulesetName;
                    result = false;
                }
            }
        }
        if (!result) {
            FirewallLogMsg.w("FIREWALL_SERVICE. checkRulesetParams(), error: %s", errorMessage);
        }
        return result;
    }
}
