/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.efw.firewall;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.res.Resources;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class RuleBuilderTest {

    // iptables_cli.xml
    private final String iptables = "/system/bin/iptables-wrapper-1.0";
    private final String ip6tables = "/system/bin/ip6tables-wrapper-1.0";
    private final String ins_key = "-I";
    private final String intf_key = "-i";
    private final String dest_key = "-d";
    private final String flush_key = "-F";
    private final String port_key = "--dport";
    private final String prot_key = "-p";
    private final String jump_key = "-j";
    private final String match_key = "-m";
    private final String v4 = "v4";
    private final String v6 = "v6";

    // rulesets.xml
    private final String ver_rule_key = "ver";
    private final String prot_rule_key = "prot";
    private final String port_rule_key = "port";
    private final String match_rule_key = "match";
    private final String noipaddr_rule_key = "noipaddr";
    private final String noport_rule_key = "noport";
    private final String jump_rule_key = "jump";

    private final String[] carplay_ruleset_array_v6 = {
        "noipaddr=true:ver=v6",
    };
    private final String[] carplay_ruleset_array_v6_noport_true = {
        "ver=v6:noport=true",
    };
    private final String[] carplay_ruleset_array_v6_noport_false = {
        "ver=v6:noport=false",
    };
    private final String[] carplay_ruleset_array_v6_port = {
        "ver=v6:port=5000",
    };
    private final String[] carplay_ruleset_array_v46 = {
        "noipaddr=true:ver=v4v6",
    };
    private final String[] carplay_ruleset_array_incorrect = {
        "ls -la",
    };
    private final String[] carplay_ruleset_array_v6_with_protocol = {
        "noipaddr=true:ver=v6:prot=tcp",
    };
    private final String[] carplay_ruleset_array_v6_with_jump = {
        "noipaddr=true:ver=v6:jump=true",
    };
    private final String[] carplay_ruleset_array_v7 = {
        "noipaddr=true:ver=v7",
    };
    private final String[] carplay_ruleset_array_v6_noipaddr_false = {
        "noipaddr=false:ver=v6",
    };

    // oem_chains.xml
    private final String carplay_ruleset = "oem_in_carplay";
    private final String oem_accept = "oem_ACCEPT";
    private RuleBuilder mRuleBuilder = new RuleBuilder();

    @Mock private Resources mResources;

    @Before
    public void init() {
        // iptables_cli.xml
        when(mResources.getString(R.string.iptables)).thenReturn(iptables);
        when(mResources.getString(R.string.ip6tables)).thenReturn(ip6tables);
        when(mResources.getString(R.string.ins_key)).thenReturn(ins_key);
        when(mResources.getString(R.string.intf_key)).thenReturn(intf_key);
        when(mResources.getString(R.string.dest_key)).thenReturn(dest_key);
        when(mResources.getString(R.string.flush_key)).thenReturn(flush_key);
        when(mResources.getString(R.string.port_key)).thenReturn(port_key);
        when(mResources.getString(R.string.prot_key)).thenReturn(prot_key);
        when(mResources.getString(R.string.jump_key)).thenReturn(jump_key);
        when(mResources.getString(R.string.match_key)).thenReturn(match_key);
        when(mResources.getString(R.string.v4)).thenReturn(v4);
        when(mResources.getString(R.string.v6)).thenReturn(v6);

        // rulesets.xml
        when(mResources.getString(R.string.ver_rule_key)).thenReturn(ver_rule_key);
        when(mResources.getString(R.string.prot_rule_key)).thenReturn(prot_rule_key);
        when(mResources.getString(R.string.port_rule_key)).thenReturn(port_rule_key);
        when(mResources.getString(R.string.match_rule_key)).thenReturn(match_rule_key);
        when(mResources.getString(R.string.jump_rule_key)).thenReturn(jump_rule_key);

        mockStatic(MLog.class);

        // TODO FIXME disabled due to migration to new platform.
        // currently native methods are disabled in MLog
        //        suppress(method(MLog.class, "nativeInitialize"));
        //        suppress(method(MLog.class, "nativeAddLogMessageFormat", int.class, int.class,
        //                String.class, MLog.DisplayType[].class));
        //        suppress(method(MLog.class, "nativeDumpToCsv"));
        //        suppress(method(MLog.class, "nativeTerminate"));
    }

    @Test
    public void RuleBuilderTestFlushRulesCarplay() {
        when(mResources.getString(R.string.carplay_ruleset)).thenReturn(carplay_ruleset);

        String[] arrTestRuleCarplay = {
            "/system/bin/iptables-wrapper-1.0 -w -F oem_in_carplay",
            "/system/bin/ip6tables-wrapper-1.0 -w -F oem_in_carplay"
        };

        mRuleBuilder.prepareRulesets(FirewallServiceManager.RULE_CARPLAY, null, mResources);
        String[] arrRuleCarplay = mRuleBuilder.buildFlushRules();

        assertThat(arrRuleCarplay, is(arrTestRuleCarplay));
    }

    private String[] CarPlaySuccessWithBuildDifferentRuleSets(String[] ruleSet) {
        when(mResources.getString(R.string.carplay_ruleset)).thenReturn(carplay_ruleset);
        when(mResources.getString(R.string.oem_accept)).thenReturn(oem_accept);
        when(mResources.getStringArray(R.array.carplay_ruleset_array)).thenReturn(ruleSet);

        Map<Integer, String> params = new HashMap<>();
        params.put(
                FirewallServiceManager.PARAM_DST_ADDR_V6,
                "2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        params.put(FirewallServiceManager.PARAM_DST_ADDR_V4, "172.16.2.100");
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");
        params.put(FirewallServiceManager.PARAM_PROTOCOL, "tcp");

        mRuleBuilder.prepareRulesets(FirewallServiceManager.RULE_CARPLAY, params, mResources);
        return mRuleBuilder.buildRuleset();
    }

    private final String[] arrTestRuleCarplayCommonArr = new String[1];

    private final String arrTestRuleCarplayCommon =
            "/system/bin/ip6tables-wrapper-1.0 -w -I oem_in_carplay -i usb0 "
                    + "-d 2001:0db8:85a3:0000:0000:8a2e:0370:7334 -p tcp";

    private final String portTrue = " --dport 5000";

    private final String acceptOem = " -j oem_ACCEPT";

    private final String portTrueAndAcceptOem = portTrue + acceptOem;

    private final String[] arrTestRuleCarplayTwoVersionsWithIps = {
        arrTestRuleCarplayCommon + portTrueAndAcceptOem,
        "/system/bin/iptables-wrapper-1.0 -w -I oem_in_carplay -i usb0 "
                + "-d 172.16.2.100 -p tcp --dport 5000 "
                + "-j oem_ACCEPT",
    };

    private final String[] arrTestRuleCarplayCommonTwoVersions = {
        "/system/bin/ip6tables-wrapper-1.0 -w -I oem_in_carplay -i usb0 "
                + "-p tcp --dport 5000 "
                + "-j oem_ACCEPT",
        "/system/bin/iptables-wrapper-1.0 -w -I oem_in_carplay -i usb0 "
                + "-p tcp --dport 5000 "
                + "-j oem_ACCEPT",
    };

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv6() {
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v6);
        arrTestRuleCarplayCommonArr[0] = arrTestRuleCarplayCommon + portTrueAndAcceptOem;
        assertThat(arrTestRuleCarplayCommonArr, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv6NoPort() {
        when(mResources.getString(R.string.noport_rule_key)).thenReturn(noport_rule_key);
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v6_noport_true);
        arrTestRuleCarplayCommonArr[0] = arrTestRuleCarplayCommon + acceptOem;
        assertThat(arrTestRuleCarplayCommonArr, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv6NoPortFalse() {
        when(mResources.getString(R.string.noport_rule_key)).thenReturn(noport_rule_key);
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v6_noport_false);
        arrTestRuleCarplayCommonArr[0] = arrTestRuleCarplayCommon + portTrueAndAcceptOem;
        assertThat(arrTestRuleCarplayCommonArr, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv6Port() {
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v6_port);
        arrTestRuleCarplayCommonArr[0] = arrTestRuleCarplayCommon + portTrueAndAcceptOem;
        assertThat(arrTestRuleCarplayCommonArr, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv46() {
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v46);
        arrTestRuleCarplayCommonArr[0] = arrTestRuleCarplayCommon + portTrueAndAcceptOem;
        assertThat(arrTestRuleCarplayTwoVersionsWithIps, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv6NoIpAddr() {
        when(mResources.getString(R.string.noipaddr_rule_key)).thenReturn(noipaddr_rule_key);
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v6);
        assertThat(arrTestRuleCarplayCommonTwoVersions, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv6WithProtocol() {
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v6_with_protocol);
        arrTestRuleCarplayCommonArr[0] = arrTestRuleCarplayCommon + portTrueAndAcceptOem;
        assertThat(arrTestRuleCarplayCommonArr, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv6WithJump() {
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v6_with_jump);
        arrTestRuleCarplayCommonArr[0] = arrTestRuleCarplayCommon + portTrue + " -j true";
        assertThat(arrTestRuleCarplayCommonArr, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv6NoIpaddrFalse() {
        when(mResources.getString(R.string.noipaddr_rule_key)).thenReturn(noipaddr_rule_key);
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v6_noipaddr_false);
        arrTestRuleCarplayCommonArr[0] = arrTestRuleCarplayCommon + portTrueAndAcceptOem;
        assertThat(arrTestRuleCarplayCommonArr, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestBuildRulesetCarplayIpv7() {
        String[] arrRuleCarplay =
                CarPlaySuccessWithBuildDifferentRuleSets(carplay_ruleset_array_v7);
        assertThat(new String[0], is(arrRuleCarplay));
    }

    @Test(expected = IllegalArgumentException.class)
    public void RuleBuilderTestNegativeWrongRuleName() {
        mRuleBuilder.prepareRulesets("Wrong ID", null, mResources);
    }

    @Test(expected = IllegalArgumentException.class)
    public void RuleBuilderTestNegativeWrongRuleNameWithParameters() {
        mRuleBuilder.prepareRulesets("Wrong ID", new HashMap<>(), mResources);
    }

    @Test
    public void RuleBuilderTestNegativeNullParamsFlush() {
        mRuleBuilder.prepareRulesets(FirewallServiceManager.RULE_CARPLAY, null, mResources);
        mRuleBuilder.buildFlushRules();
    }

    @Test
    public void RuleBuilderTestNegativeNullParams() {
        mRuleBuilder.prepareRulesets(FirewallServiceManager.RULE_CARPLAY, null, mResources);
        String[] arrRuleCarplay = mRuleBuilder.buildRuleset();
        String[] arrTestRuleCarplay = new String[0];
        assertThat(arrTestRuleCarplay, is(arrRuleCarplay));
    }

    @Test
    public void RuleBuilderTestNegativeIncorrectRule() {
        when(mResources.getString(R.string.carplay_ruleset)).thenReturn(carplay_ruleset);
        when(mResources.getStringArray(R.array.carplay_ruleset_array))
                .thenReturn(carplay_ruleset_array_incorrect);
        Map<Integer, String> params = new HashMap<>();
        params.put(
                FirewallServiceManager.PARAM_DST_ADDR_V6,
                "2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        params.put(FirewallServiceManager.PARAM_DST_ADDR_V4, "172.16.2.100");
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");
        params.put(FirewallServiceManager.PARAM_PROTOCOL, "tcp");

        mRuleBuilder.prepareRulesets(FirewallServiceManager.RULE_CARPLAY, params, mResources);
        String[] arrRuleCarplay = mRuleBuilder.buildRuleset();
        String[] arrTestRuleCarplay = new String[0];
        assertThat(arrTestRuleCarplay, is(arrRuleCarplay));
    }

    @Test(expected = IllegalArgumentException.class)
    public void RuleBuilderTestNegativeNullParamsAndRes() {
        mRuleBuilder.prepareRulesets(FirewallServiceManager.RULE_CARPLAY, null, null);
    }
    //
    //    // TODO FIXME disabled due to migration to new platform.
    //    //    @Test(expected = IllegalArgumentException.class)
    //    //    public void RuleBuilderTestBuildRulesetCarplayMissingParameter() {
    //    //        Map<Integer, String> params = new HashMap<>();
    //    //        RuleBuilder ruleBuilder =
    //    //                new RuleBuilder(FirewallServiceManager.RULE_CARPLAY, params,
    // mResources);
    //    //    }
}
