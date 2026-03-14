package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.STANDBY;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import android.net.wifi.WifiManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockFirewallWrapper;
import com.mitsubishielectric.ahu.efw.cms.networkcontroller.INetworkController;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.IFirewallService;

import junit.framework.TestCase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FirewallWrapperTest extends TestCase {

    private IDeviceInfoManager mMockedDevManager;
    private FirewallServiceManager mMockedFirewall;
    private MockFirewallWrapper mFirewallWrapper;
    private INetworkController mMockedNetworkController;

    @Override @BeforeEach
    protected void setUp() throws RemoteException {
        mMockedDevManager = mock(IDeviceInfoManager.class);
        mMockedNetworkController = mock(INetworkController.class);
        mMockedFirewall = mock(FirewallServiceManager.class);

        ICmsContext mockedContext = mock(ICmsContext.class);
        IDeviceInfoManager devMng =
                spy(new DeviceInformationManager(mock(IDeviceStorage.class), mockedContext));
        when(mockedContext.getAndroidService(WifiManager.class)).thenReturn(mock(WifiManager.class));
        when(mockedContext.getLocalService(IDeviceInfoManager.class)).thenReturn(devMng);

        IWifiManager cmsWifiManager = spy(new WifiManagerImpl(mockedContext));
        doAnswer(i -> cmsWifiManager).when(mockedContext).getLocalService(eq(IWifiManager.class));

        doReturn(mMockedDevManager).
                when(mockedContext).getLocalService(eq(IDeviceInfoManager.class));
        doReturn(mMockedNetworkController).
                when(mockedContext).getLocalService(eq(INetworkController.class));

        IFirewallService.Stub.setDefaultImpl(mock(IFirewallService.Stub.class));

        mFirewallWrapper = new MockFirewallWrapper(mockedContext);
        mFirewallWrapper.setFirewallBinder(mock(IFirewallService.Stub.class));

        mMockedFirewall = mFirewallWrapper.getFirewallServiceManagerMock();
        doReturn(FirewallServiceManager.PIN_RET_OK).
                when(mMockedFirewall).pinRuleset(anyString(), anyMap());
        doReturn(FirewallServiceManager.PIN_RET_OK).
                when(mMockedFirewall).unpinRuleset(anyString());
    }

    @Test
    public void testNoDevice() throws RemoteException {
        mFirewallWrapper.firewallAct(0, true);
        verify(mMockedFirewall, never()).pinRuleset(anyString(), anyMap());

        mFirewallWrapper.firewallAct(0, false);
        verify(mMockedFirewall, never()).unpinRuleset(anyString());
    }


    @Test
    public void testDeviceWithNoCapablities() throws RemoteException {
        setupDevice(0, null);

        mFirewallWrapper.firewallAct(0, true);
        verify(mMockedFirewall, never()).pinRuleset(anyString(), anyMap());

        mFirewallWrapper.firewallAct(0, false);
        verify(mMockedFirewall, never()).unpinRuleset(anyString());
    }

    @Test
    public void testDeviceWithWrongCapabilities() throws RemoteException {
        setupDevice(0, DeviceInformation.DeviceCapability.CAP_MTP);

        mFirewallWrapper.firewallAct(0, true);
        verify(mMockedFirewall, never()).pinRuleset(anyString(), anyMap());

        mFirewallWrapper.firewallAct(0, false);
        verify(mMockedFirewall, never()).unpinRuleset(anyString());
    }

    @Test
    public void testCleanUpCapabilitiesOnRemove() throws RemoteException {
        setupDevice(0, DeviceInformation.DeviceCapability.CAP_CARPLAY);

        mFirewallWrapper.firewallAct(0, true);
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_CARPLAY), anyMap());
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY), anyMap());

        assertEquals(FirewallWrapper.REMOVE_NO_RULES_TO_UNSET,
                mFirewallWrapper.cleanUpDevice(10));

        verify(mMockedFirewall, never()).unpinRuleset(eq(FirewallServiceManager.RULE_CARPLAY));
        verify(mMockedFirewall, never()).unpinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY));

        assertEquals(FirewallWrapper.REMOVE_RULES_REMOVED, mFirewallWrapper.cleanUpDevice(0));

        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_CARPLAY));
        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY));
    }

    @Test
    public void testDeviceWithCPStandbyCapability() throws RemoteException {
        setupDevice(0, DeviceInformation.DeviceCapability.CAP_CARPLAY);

        mFirewallWrapper.firewallAct(0, true);
        verify(mMockedFirewall).pinRuleset(eq(FirewallServiceManager.RULE_CARPLAY), anyMap());

        mFirewallWrapper.firewallAct(0, false);
        verify(mMockedFirewall).unpinRuleset(eq(FirewallServiceManager.RULE_CARPLAY));
    }

    @Test
    public void testDeviceWithCPWirelessStandbyCapability() throws RemoteException {
        setupDevice(0, DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);

        mFirewallWrapper.firewallAct(0, true);
        verify(mMockedFirewall).pinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY), anyMap());

        mFirewallWrapper.firewallAct(0, false);
        verify(mMockedFirewall).unpinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY));
    }

    @Test
    public void testDeviceWithAAStandbyCapability() throws RemoteException {
        setupDevice(0, DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO);

        mFirewallWrapper.firewallAct(0, true);
        verify(mMockedFirewall).
                pinRuleset(eq(FirewallServiceManager.RULE_WIFI_ANDROID_AUTO), anyMap());

        mFirewallWrapper.firewallAct(0, false);
        verify(mMockedFirewall).unpinRuleset(eq(FirewallServiceManager.RULE_WIFI_ANDROID_AUTO));

    }

    @Test
    public void testDoubleUnpin() throws RemoteException {
        setupDevice(0, DeviceInformation.DeviceCapability.CAP_CARPLAY);

        mFirewallWrapper.firewallAct(0, true);
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_CARPLAY), anyMap());
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY), anyMap());

        mFirewallWrapper.firewallAct(0, false);
        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_CARPLAY));
        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY));

        mFirewallWrapper.firewallAct(0, false);
        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_CARPLAY));
        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY));

    }

    @Test
    public void testReconnectSequence() throws RemoteException {
        int firstId = 0;
        setupDevice(firstId, DeviceInformation.DeviceCapability.CAP_CARPLAY);

        int secondId = 1;
        setupDevice(secondId, DeviceInformation.DeviceCapability.CAP_CARPLAY);

        mFirewallWrapper.firewallAct(firstId, true);
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_CARPLAY), anyMap());
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY), anyMap());

        mFirewallWrapper.firewallAct(firstId, true);
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_CARPLAY), anyMap());
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY), anyMap());

        mFirewallWrapper.firewallAct(secondId, true);
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_CARPLAY), anyMap());
        verify(mMockedFirewall, times(1)).
                pinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY), anyMap());

        mFirewallWrapper.firewallAct(secondId, false);
        verify(mMockedFirewall, times(0)).
                unpinRuleset(eq(FirewallServiceManager.RULE_CARPLAY));
        verify(mMockedFirewall, times(0)).
                unpinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY));

        mFirewallWrapper.firewallAct(firstId, false);
        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_CARPLAY));
        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY));

        mFirewallWrapper.firewallAct(firstId, false);
        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_CARPLAY));
        verify(mMockedFirewall, times(1)).
                unpinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY));

        mFirewallWrapper.firewallAct(firstId, true);
        verify(mMockedFirewall, times(2)).
                pinRuleset(eq(FirewallServiceManager.RULE_CARPLAY), anyMap());
        verify(mMockedFirewall, times(2)).
                pinRuleset(eq(FirewallServiceManager.RULE_WIFI_CARPLAY), anyMap());

    }

    private void setupDevice(int deviceId, String capability) {
        DeviceInformation dev = new DeviceInformation(deviceId);
        if (capability != null) {
            dev.setCapability(capability);
            dev.setCapabilityState(capability, STANDBY);
        }
        when(mMockedDevManager.getDeviceInformation(eq(deviceId))).thenReturn(dev);
    }
}
