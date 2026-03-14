package com.mitsubishielectric.ahu.efw.firewall;

import static com.mitsubishielectric.ahu.efw.firewall.RuleBuilder.supportedRuleSets;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_FAIL;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_NOTHINGTODO;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_OK;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_CARPLAY;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.FirewallLogMsg"})
@PrepareForTest({RuleBuilder.class, FirewallDaemonClient.class, FirewallLogMsg.class})
public class FirewallServiceImplTest {
    private Context mContext;
    private FirewallServiceImpl mService;
    private FirewallDaemonClient mFirewallDaemonClient;
    private RuleBuilder mRuleBuilder;
    private String[] rules = new String[1];

    @Before
    public void init() {
        suppress(everythingDeclaredIn(FirewallLogMsg.class));
        mContext = spy(new Context());
        mFirewallDaemonClient = mock(FirewallDaemonClient.class);
        mRuleBuilder = mock(RuleBuilder.class);
        mService = spy(new FirewallServiceImpl(mContext, mFirewallDaemonClient, mRuleBuilder));
    }

    @Test
    public void onDestroy() {
        mService.onDestroy();
        verify(mFirewallDaemonClient, times(1)).cleanUp();
    }

    @Test
    public void pinRulesetNormalFlow() throws Exception {
        Map<Integer, String> params = new HashMap<>();
        params.put(
                FirewallServiceManager.PARAM_DST_ADDR_V6,
                "2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        params.put(FirewallServiceManager.PARAM_DST_ADDR_V4, "172.16.2.100");
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");
        params.put(FirewallServiceManager.PARAM_PROTOCOL, "tcp");

        when(mRuleBuilder.buildFlushRules()).thenReturn(rules);
        when(mRuleBuilder.buildRuleset()).thenReturn(rules);
        when(mFirewallDaemonClient.execCommands(any())).thenReturn(Boolean.TRUE);
        mService.initRulesets();
        assertEquals(PIN_RET_OK, mService.pinRuleset(RULE_CARPLAY, params));

        assertNotNull(mService.getActiveRuleset());
    }

    @Test
    public void pinRulesetErrorFlowUnsupportedRuleset() throws Exception {
        Map<Integer, String> params = new HashMap<>();

        when(mRuleBuilder.buildFlushRules()).thenReturn(rules);
        when(mRuleBuilder.buildRuleset()).thenReturn(rules);
        when(mFirewallDaemonClient.execCommands(any())).thenReturn(Boolean.TRUE);
        mService.initRulesets();
        assertEquals(PIN_RET_FAIL, mService.pinRuleset("test", params));
    }

    @Test
    public void pinRulesetErrorFlowParamsNull() throws Exception {
        when(mRuleBuilder.buildFlushRules()).thenReturn(rules);
        when(mRuleBuilder.buildRuleset()).thenReturn(rules);
        when(mFirewallDaemonClient.execCommands(any())).thenReturn(Boolean.TRUE);
        mService.initRulesets();
        assertEquals(PIN_RET_FAIL, mService.pinRuleset(RULE_CARPLAY, null));
    }

    @Test
    public void pinRulesetErrorFlowParamsAlreadySet() throws Exception {
        Map<Integer, String> params = new HashMap<>();
        params.put(
                FirewallServiceManager.PARAM_DST_ADDR_V6,
                "2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        params.put(FirewallServiceManager.PARAM_DST_ADDR_V4, "172.16.2.100");
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");
        params.put(FirewallServiceManager.PARAM_PROTOCOL, "tcp");

        when(mRuleBuilder.buildFlushRules()).thenReturn(rules);
        when(mRuleBuilder.buildRuleset()).thenReturn(rules);
        when(mFirewallDaemonClient.execCommands(any())).thenReturn(Boolean.TRUE);
        mService.initRulesets();
        assertEquals(PIN_RET_OK, mService.pinRuleset(RULE_CARPLAY, params));
        assertEquals(PIN_RET_NOTHINGTODO, mService.pinRuleset(RULE_CARPLAY, params));
    }

    @Test
    public void pinRulesetErrorFlowImplError() throws Exception {
        Map<Integer, String> params = new HashMap<>();
        params.put(
                FirewallServiceManager.PARAM_DST_ADDR_V6,
                "2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        params.put(FirewallServiceManager.PARAM_DST_ADDR_V4, "172.16.2.100");
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");
        params.put(FirewallServiceManager.PARAM_PROTOCOL, "tcp");
        when(mRuleBuilder.buildFlushRules()).thenReturn(rules);
        when(mRuleBuilder.buildRuleset()).thenReturn(rules);
        when(mFirewallDaemonClient.execCommands(any())).thenReturn(Boolean.FALSE);
        mService.initRulesets();

        assertEquals(PIN_RET_FAIL, mService.pinRuleset(RULE_CARPLAY, params));
    }

    @Test
    public void unpinRulesetErrorFlowUnsupportedRulset() throws RemoteException {
        assertEquals(PIN_RET_FAIL, mService.unpinRuleset("test"));
    }

    @Test
    public void unpinRulesetErrorFlowRulsetNotSet() throws RemoteException {
        mService.initRulesets();
        assertEquals(PIN_RET_NOTHINGTODO, mService.unpinRuleset(RULE_CARPLAY));
    }

    @Test
    public void unpinRulesetNormalFlow() throws Exception {
        Map<Integer, String> params = new HashMap<>();
        params.put(
                FirewallServiceManager.PARAM_DST_ADDR_V6,
                "2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        params.put(FirewallServiceManager.PARAM_DST_ADDR_V4, "172.16.2.100");
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");
        params.put(FirewallServiceManager.PARAM_PROTOCOL, "tcp");

        when(mRuleBuilder.buildFlushRules()).thenReturn(rules);
        when(mRuleBuilder.buildRuleset()).thenReturn(rules);
        when(mFirewallDaemonClient.execCommands(any())).thenReturn(Boolean.TRUE);
        mService.initRulesets();
        assertEquals(PIN_RET_OK, mService.pinRuleset(RULE_CARPLAY, params));
        assertEquals(PIN_RET_OK, mService.unpinRuleset(RULE_CARPLAY));
    }

    @Test
    public void unpinRulesetImplNormalFlow() throws Exception {
        String[] rules_unpin = new String[1];
        rules_unpin[0] = "test";
        Map<Integer, String> params = new HashMap<>();
        params.put(
                FirewallServiceManager.PARAM_DST_ADDR_V6,
                "2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        params.put(FirewallServiceManager.PARAM_DST_ADDR_V4, "172.16.2.100");
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");
        params.put(FirewallServiceManager.PARAM_PROTOCOL, "tcp");

        when(mRuleBuilder.buildFlushRules()).thenReturn(rules_unpin);
        when(mRuleBuilder.buildRuleset()).thenReturn(rules);
        when(mFirewallDaemonClient.execCommands(rules)).thenReturn(Boolean.TRUE);
        mService.initRulesets();
        assertEquals(PIN_RET_OK, mService.pinRuleset(RULE_CARPLAY, params));
        when(mRuleBuilder.buildFlushRules()).thenReturn(rules_unpin);
        when(mFirewallDaemonClient.execCommands(rules_unpin)).thenReturn(Boolean.FALSE);
        assertEquals(PIN_RET_FAIL, mService.unpinRuleset(RULE_CARPLAY));
    }

    @Test
    public void getRulesetNormalFLow() throws RemoteException {
        assertArrayEquals(supportedRuleSets, mService.getRuleset());
    }

    @Test
    public void getActiveRulesetErrorFlowRulesetEmpty() throws RemoteException {
        assertNotNull(mService.getActiveRuleset());
    }
}
