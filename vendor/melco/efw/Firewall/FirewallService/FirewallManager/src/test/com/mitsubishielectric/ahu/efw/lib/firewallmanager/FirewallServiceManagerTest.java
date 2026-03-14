/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.firewallmanager;

import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_OK;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_CARPLAY;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IFirewallService.class})
public final class FirewallServiceManagerTest {
    private FirewallServiceManager firewallServiceManager;
    @Mock private IFirewallService iFirewallServiceMock;
    @Mock private IBinder iBinderMock;

    @Before
    public void init() {
        mockStatic(IFirewallService.class);
        mockStatic(IFirewallService.Stub.class);
        iBinderMock = mock(IBinder.class);
        FirewallServiceManager.setBinder(iBinderMock);
        Whitebox.setInternalState(FirewallServiceManager.class, "sInstance", (Object[]) null);
    }

    @Test(expected = IllegalStateException.class)
    public void firewallServiceManagerErrorFlow() {
        when(IFirewallService.Stub.asInterface(any(android.os.IBinder.class))).thenReturn(null);
        firewallServiceManager = FirewallServiceManager.getInstance();
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void setBinderNormalFlow() {
        when(IFirewallService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iFirewallServiceMock);
        firewallServiceManager = FirewallServiceManager.getInstance();
        assertEquals(firewallServiceManager, FirewallServiceManager.getInstance());
    }

    @Test(expected = IllegalStateException.class)
    public void irewallServiceManagerErrorFlowIBinderNotSet() {
        when(IFirewallService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iFirewallServiceMock);
        FirewallServiceManager.setBinder(null);
        firewallServiceManager = FirewallServiceManager.getInstance();
    }

    @Test
    public void pinRulesetNormalFlow() throws RemoteException {
        Map<Integer, String> params = new HashMap<>();
        params.put(
                FirewallServiceManager.PARAM_DST_ADDR_V6,
                "2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        params.put(FirewallServiceManager.PARAM_DST_ADDR_V4, "172.16.2.100");
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");
        params.put(FirewallServiceManager.PARAM_PROTOCOL, "tcp");
        when(IFirewallService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iFirewallServiceMock);
        firewallServiceManager = FirewallServiceManager.getInstance();
        when(iFirewallServiceMock.pinRuleset(RULE_CARPLAY, params)).thenReturn(PIN_RET_OK);
        assertEquals(PIN_RET_OK, firewallServiceManager.pinRuleset(RULE_CARPLAY, params));
    }

    @Test
    public void unpinRulesetNormalFlow() throws RemoteException {
        when(IFirewallService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iFirewallServiceMock);
        firewallServiceManager = FirewallServiceManager.getInstance();
        when(iFirewallServiceMock.unpinRuleset(RULE_CARPLAY)).thenReturn(PIN_RET_OK);
        assertEquals(PIN_RET_OK, firewallServiceManager.unpinRuleset(RULE_CARPLAY));
    }

    @Test
    public void getRulesetNormalFlow() throws RemoteException {
        String[] ruleset = new String[1];
        ruleset[0] = "test";
        when(IFirewallService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iFirewallServiceMock);
        firewallServiceManager = FirewallServiceManager.getInstance();
        when(iFirewallServiceMock.getRuleset()).thenReturn(ruleset);
        assertArrayEquals(ruleset, firewallServiceManager.getRuleset());
    }

    @Test
    public void getActiveRulesetNormalFlow() throws RemoteException {
        String[] ruleset = new String[1];
        ruleset[0] = "test";
        when(IFirewallService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iFirewallServiceMock);
        firewallServiceManager = FirewallServiceManager.getInstance();
        when(iFirewallServiceMock.getActiveRuleset()).thenReturn(ruleset);
        assertArrayEquals(ruleset, firewallServiceManager.getActiveRuleset());
    }
}
