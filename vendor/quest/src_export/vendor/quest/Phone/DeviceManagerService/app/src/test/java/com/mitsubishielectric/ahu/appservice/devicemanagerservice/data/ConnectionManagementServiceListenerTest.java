package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothDevice;
import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;

/**
 * @brief This class is for JUNIT test cases of ConnectionManagementServiceListener
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class,ConnectionManagementServiceListener.class ,IConnectionManagementServiceListener.Stub.class})
public class ConnectionManagementServiceListenerTest {
    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of ConnectionManagerEventHandler
     */
    @Mock
    ConnectionManagerEventHandler mConnectionManagerEventHandler;

    /**
     * Instance of ConnectionManagementServiceListener
     */
    @InjectMocks
    ConnectionManagementServiceListener mConnectionManagementServiceListener;

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * @brief This method will run to
     *         initialise the member variables before running test.
     */
    @Before
    public void setUp() throws Exception {

        MockitoAnnotations.initMocks(this);


        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);

        IConnectionManagementServiceListener.Stub sample = PowerMockito.mock(IConnectionManagementServiceListener.Stub.class);
        Parcel var1 = Parcel.obtain();
        Parcel var2 = Parcel.obtain();
        IConnectionManagementServiceListener IC=  PowerMockito.mock(IConnectionManagementServiceListener.class);
        PowerMockito.mockStatic(IConnectionManagementServiceListener.Stub.class);
//        PowerMockito.doReturn(true).when(sample).onTransact(anyInt(), (Parcel)null, (Parcel)null, anyInt()); //Mock Failed
//        mConnectionManagementServiceListener=new ConnectionManagementServiceListener(mConnectionManagerEventHandler);
        Field field = mConnectionManagementServiceListener.getClass().getDeclaredField("mConnectionManagerEventHandler");
        field.setAccessible(true);
        field.set(mConnectionManagementServiceListener, mConnectionManagerEventHandler);
        Field field1 = mConnectionManagementServiceListener.getClass().getDeclaredField("sLogUtility");
        field1.setAccessible(true);
        field1.set(mConnectionManagementServiceListener, mLogUtility);
    }

    /**
     * @brief Test case for OnUsbDeviceAttach().
     */
    @Test
    public void test_OnUsbDeviceAttach() throws Exception {
        mConnectionManagementServiceListener.onUsbDeviceAttach(0, null, true, 0);
    }

    /**
     * @brief Test case for onUsbDeviceDetach().
     */
    @Test
    public void test_OnUsbDeviceDetach() throws Exception {
        mConnectionManagementServiceListener.onUsbDeviceDetach(0, null, true, 0);
    }

    /**
     * @brief Test case for OnBluetoothDeviceAttach().
     */
    @Test
    public void test_OnBluetoothDeviceAttach() throws Exception {
        mConnectionManagementServiceListener.onBluetoothDeviceAttach(0, null);
    }

    /**
     * @brief Test case for OnBluetoothDeviceDetach().
     */
    @Test
    public void test_OnBluetoothDeviceDetach() throws Exception {
        mConnectionManagementServiceListener.onBluetoothDeviceDetach(0, null);
    }

    /**
     * @brief Test case for NotifyWifiApInfo().
     */
    @Test
    public void test_NotifyWifiApInfo() throws Exception {
        mConnectionManagementServiceListener.notifyWifiApInfo(null, 0);
    }

    /**
     * @brief Test case for NotifyWifiConnectStatus().
     */
    @Test
    public void test_NotifyWifiConnectStatus() throws Exception {
        mConnectionManagementServiceListener.notifyWifiConnectStatus("mac", 0);
    }

    /**
     * @brief Test case for NotifyOtherBtDevicesStatus().
     */
    @Test
    public void test_NotifyOtherBtDevicesStatus() throws Exception {
        mConnectionManagementServiceListener.notifyOtherBtDevicesStatus("device");
    }

    /**
     * @brief Test case for NotifyBtDeviceDeleted()
     */
    @Test
    public void test_NotifyBtDeviceDeleted() throws Exception {
        mConnectionManagementServiceListener.notifyBtDeviceDeleted(null);
    }

    /**
     * @brief Test case for NotifyBtVisibleStatus()
     */
    @Test
    public void test_NotifyBtVisibleStatus() throws Exception {
        mConnectionManagementServiceListener.notifyBtVisibleStatus(0);
    }

    /**
     * @brief Test case for NotifyBluetoothPairingRequest()
     */
    @Test
    public void test_NotifyBluetoothPairingRequest() throws Exception {
        mConnectionManagementServiceListener.notifyBluetoothPairingRequest("mac", "passKey");
    }

    /**
     * @brief Test case for NotifyAboutSuccessfulBluetoothPairingRequest()
     */
    @Test
    public void test_NotifyAboutSuccessfulBluetoothPairingRequest() throws Exception {
        mConnectionManagementServiceListener.notifyAboutSuccessfulBluetoothPairingRequest("deviceAddress");
    }

    /**
     * @brief Test case for NotifyBluetoothHfpConnected()
     */
    @Test
    public void test_NotifyBluetoothHfpConnected() throws Exception {
        mConnectionManagementServiceListener.notifyBluetoothHfpConnected(null);
        BluetoothDevice a2dpDevice = mock(BluetoothDevice.class);
        mConnectionManagementServiceListener.notifyBluetoothHfpConnected(a2dpDevice);
    }

    /**
     * @brief Test case for NotifyDiscoveryFinished()
     */
    @Test
    public void test_NotifyDiscoveryFinished() throws Exception {
        mConnectionManagementServiceListener.notifyDiscoveryFinished();
    }

    /**
     * @brief Test case for NotifyBtDisconnected()
     */
    @Test
    public void test_NotifyBtDisconnected() throws Exception {
        mConnectionManagementServiceListener.notifyBtDisconnected(null, 0);
        BluetoothDevice a2dpDevice = mock(BluetoothDevice.class);
        mConnectionManagementServiceListener.notifyBtDisconnected(a2dpDevice, 0);
    }

    /**
     * @brief Test case for NotifyOobPairComplete()
     */
    @Test
    public void testNotifyOobPairComplete() throws Exception {
        mConnectionManagementServiceListener.notifyOobPairComplete(null, 0);
        BluetoothDevice a2dpDevice = mock(BluetoothDevice.class);
        mConnectionManagementServiceListener.notifyOobPairComplete(a2dpDevice, 0);
    }

    /**
     * @brief Test case for NotifyOtherBtDevicesDisconnected()
     */
    @Test
    public void test_NotifyOtherBtDevicesDisconnected() throws Exception {
        mConnectionManagementServiceListener.notifyOtherBtDevicesDisconnected();
    }

    /**
     * @brief Test case for NotifyProjectionDone()
     */
    @Test
    public void test_NotifyProjectionDone() throws Exception {
        mConnectionManagementServiceListener.notifyProjectionDone();
    }

    /**
     * @brief Test case for ChangedDeviceList()
     */
    @Test
    public void test_ChangedDeviceList() throws Exception {

        mConnectionManagementServiceListener.changedDeviceList(null);
    }

    /**
     * @brief Test case for ChangedDeviceStatus()
     */
    @Test
    public void test_ChangedDeviceStatus() throws Exception {
        mConnectionManagementServiceListener.changedDeviceStatus(0, 0,null);
    }

    /**
     * @brief Test case for NotifyActFail()
     */
    @Test
    public void test_NotifyActFail() throws Exception {
        mConnectionManagementServiceListener.notifyActFail(0);
    }

    /**
     * @brief Test case for RequestCapabilitiesUpdate()
     */
    @Test
    public void test_RequestCapabilitiesUpdate() throws Exception {
        mConnectionManagementServiceListener.requestCapabilitiesUpdate(0, null);
    }

    /**
     * @brief Test case for NotifyRequestCapabilitiesUpdateDone()
     */
    @Test
    public void test_NotifyRequestCapabilitiesUpdateDone() throws Exception {
        mConnectionManagementServiceListener.notifyRequestCapabilitiesUpdateDone(0, 0);
    }

    /**
     * @brief Test case for notifyWifiApClientDisconnected()
     */
    @Test
    public void test_notifyWifiApClientDisconnected() throws Exception {
        mConnectionManagementServiceListener.notifyWifiApClientDisconnected("mac",
                "txMac", 12);
    }

    /**
     * @brief Test case for notifyWifiApClientConnected()
     */
    @Test
    public void test_notifyWifiApClientConnected() throws Exception {
        mConnectionManagementServiceListener.notifyWifiApClientConnected("mac",
                "txMac");
    }
}

