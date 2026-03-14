/*
* COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Binder;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemClock;

import com.fca.uconnect.managers.IUserDataManager.BTProfile;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerConnectionCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@PrepareForTest({MLog.class, DeviceManagerAdapter.class, Handler.class, SystemClock.class,
        Binder.class, DeviceData.class})
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"android.os.SystemClock", "android.os.Binder"})
public class DeviceManagerAdapterTest {

    private static final String FIELD_AIDL_USERDATA_CALLBACKS = "mAidlUserDataCallbacks";
    private static final String FIELD_AIDL_CALLBACKS_HANDLER = "mAidlCallbacksEventsHandler";
    private static final String FIELD_DEVICE_MANAGER_BINDER = "mDeviceManagerSrvBinder";
    private static final String FIELD_DEVICE_MANAGER_CALLBACK = "mDeviceManagerConnectionListener";

    private static final String DEVICE_ID_1 = "aa:11:11:11";
    private static final String DEVICE_ID_2 = "bb:22:22:22";
    private static final String DEVICE_ID_3 = "cc:33:33:33";

    @Mock private IDeviceManagerService mIDeviceManagerServiceMock;
    @Mock private IFCAIUserDataCallback mIFcaIUserDataCallbackMock;
    @Mock private Handler mHandlerMock;
    @Mock private RemoteCallbackList<IFCAIUserDataCallback> mRemoteListMock;
    @Mock private DeviceData mDeviceDataMock;

    private DeviceManagerAdapter mDmAdapter = null;
    private IDeviceManagerConnectionCallbacks mDmConnectionCallback = null;

    private void reset() {
        Whitebox.setInternalState(mDmAdapter,
                FIELD_AIDL_USERDATA_CALLBACKS, new RemoteCallbackList<>());
        Whitebox.setInternalState(mDmAdapter,
                FIELD_AIDL_CALLBACKS_HANDLER, (Handler) null);
        Whitebox.setInternalState(mDmAdapter,
                FIELD_DEVICE_MANAGER_BINDER, (IDeviceManagerService) null);
    }

    /*
     * Used to access instance of the internal callback to use if for asynchronous notifications
     * simulation
     */
    private void accessInternalDMConnectionCallback() {
        mDmConnectionCallback =
                Whitebox.getInternalState(mDmAdapter, FIELD_DEVICE_MANAGER_CALLBACK);
    }

    private void setupFcaUserDataManagerCallback(int numberOfClients) {
        when(mRemoteListMock.beginBroadcast()).thenReturn(numberOfClients);
        when(mRemoteListMock.getBroadcastItem(anyInt()))
                .thenReturn(mIFcaIUserDataCallbackMock);
    }

    private void setupHandlerBehavior() {
        doAnswer(invocation -> {
            invocation.getArgument(0, Runnable.class).run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));
    }

    private boolean setupConnection() throws RemoteException {
        mDmAdapter.initializeCallback(mHandlerMock, mRemoteListMock);
        return mDmAdapter.initializeConnection(mIDeviceManagerServiceMock);
    }

    private void setupConnectedDeviceList(int profile, List<String> deviceIds) throws Exception {
        List<DeviceData> devices = new ArrayList<>();
        for (String deviceId : deviceIds) {
            DeviceData deviceDataMock = mock(DeviceData.class);
            when(deviceDataMock.getDeviceId()).thenReturn(deviceId);
            devices.add(deviceDataMock);
        }

        when(mIDeviceManagerServiceMock.getConnectedDeviceList(profile))
                .thenReturn(devices);
    }

    private void verifyInitializeCallback(Handler handler,
            RemoteCallbackList<IFCAIUserDataCallback> callback) {
        assertEquals(handler, Whitebox.getInternalState(mDmAdapter, FIELD_AIDL_CALLBACKS_HANDLER));
        assertEquals(callback,
                Whitebox.getInternalState(mDmAdapter, FIELD_AIDL_USERDATA_CALLBACKS));
    }

    private void verifyConnectionInitialized(int times, IDeviceManagerService binder)
            throws Exception {
        verify(binder, times(times)).registerDeviceConnectionCallbacks(mDmConnectionCallback);
    }

    private void verifyConnectionTerminated(int times, IDeviceManagerService binder)
            throws Exception {
        verify(binder, times(times)).unregisterDeviceConnectionCallbacks(mDmConnectionCallback);
    }

    private void verifyOnBTDeviceStatusChange(int times, String deviceId, int profile,
            boolean isConnected) throws Exception {
        verify(mIFcaIUserDataCallbackMock, times(times))
                .onBTDeviceStatusChange(deviceId, profile, isConnected);
    }

    private void verifyNeverOnBTDeviceStatusChange() throws Exception {
        verify(mIFcaIUserDataCallbackMock, times(0))
                .onBTDeviceStatusChange(anyString(), anyInt(), anyBoolean());
    }

    @Before
    public void before() {
        suppress(everythingDeclaredIn(SystemClock.class));
        suppress(everythingDeclaredIn(Binder.class));

        setupFcaUserDataManagerCallback(1);
        setupHandlerBehavior();

        mockStatic(MLog.class);

        mDmAdapter = DeviceManagerAdapter.getInstance();
        reset();
        accessInternalDMConnectionCallback();
    }

    @Test
    public void REF_19464_UT_001_DeviceManagerAdapter_getInstance() {
        assertNotNull(mDmAdapter);
        assertEquals(mDmAdapter, DeviceManagerAdapter.getInstance());
    }

    @Test
    public void REF_19464_UT_002_DeviceManagerAdapter_initializeCallback() {
        mDmAdapter.initializeCallback(mHandlerMock, mRemoteListMock);

        verifyInitializeCallback(mHandlerMock, mRemoteListMock);
    }

    @Test
    public void REF_19464_UT_003_DeviceManagerAdapter_initializeConnection() throws Exception {
        assertTrue(mDmAdapter.initializeConnection(mIDeviceManagerServiceMock));

        verifyConnectionInitialized(1, mIDeviceManagerServiceMock);
        assertEquals(mIDeviceManagerServiceMock,
                Whitebox.getInternalState(mDmAdapter, FIELD_DEVICE_MANAGER_BINDER));
    }

    @Test
    public void REF_19464_UT_004_DeviceManagerAdapter_initializeConnection_alreadyInitialized()
            throws Exception {
        setupConnection();
        assertTrue(mDmAdapter.initializeConnection(mIDeviceManagerServiceMock));

        verifyConnectionInitialized(2, mIDeviceManagerServiceMock);
        verifyConnectionTerminated(1, mIDeviceManagerServiceMock);
        assertEquals(mIDeviceManagerServiceMock,
                Whitebox.getInternalState(mDmAdapter, FIELD_DEVICE_MANAGER_BINDER));
    }

    @Test
    public void REF_19464_UT_005_DeviceManagerAdapter_initializeConnection_remoteException()
            throws Exception {
        doThrow(new RemoteException()).when(mIDeviceManagerServiceMock)
                .registerDeviceConnectionCallbacks(mDmConnectionCallback);

        assertFalse(mDmAdapter.initializeConnection(mIDeviceManagerServiceMock));

        verifyConnectionInitialized(1, mIDeviceManagerServiceMock);
    }

    @Test
    public void REF_19464_UT_006_DeviceManagerAdapter_terminateConnection() throws Exception {
        setupConnection();

        assertTrue(mDmAdapter.terminateConnection());

        verifyConnectionTerminated(1, mIDeviceManagerServiceMock);
        assertNull(Whitebox.getInternalState(mDmAdapter, FIELD_DEVICE_MANAGER_BINDER));
    }

    @Test
    public void REF_19464_UT_007_DeviceManagerAdapter_terminateConnection_notInitialized()
            throws Exception {
        assertTrue(mDmAdapter.terminateConnection());

        verifyConnectionTerminated(0, mIDeviceManagerServiceMock);
    }

    @Test
    public void REF_19464_UT_008_DeviceManagerAdapter_terminateConnection_remoteException()
            throws Exception {
        setupConnection();
        doThrow(new RemoteException()).when(mIDeviceManagerServiceMock)
                .unregisterDeviceConnectionCallbacks(mDmConnectionCallback);

        assertTrue(mDmAdapter.terminateConnection());

        verifyConnectionTerminated(1, mIDeviceManagerServiceMock);
        assertNull(Whitebox.getInternalState(mDmAdapter, FIELD_DEVICE_MANAGER_BINDER));
    }

    @Test
    public void REF_19464_UT_009_DeviceManagerAdapter_isAdapterInitialized_callbackNotInit() {
        assertTrue(mDmAdapter.initializeConnection(mIDeviceManagerServiceMock));
        assertFalse(mDmAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_010_DeviceManagerAdapter_isAdapterInitialized_binderNotInitialized() {
        assertFalse(mDmAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_011_DeviceManagerAdapter_isAdapterInitialized_true() throws Exception {
        setupConnection();

        assertTrue(mDmAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_012_DeviceManagerAdapter_getConnectedDevicesByBtProfile_notInit()
            throws Exception {
        List<String> result = mDmAdapter.getConnectedDevicesByBtProfile(BTProfile.HFP);

        assertTrue(result.isEmpty());
    }

    @Test
    public void REF_19464_UT_013_DeviceManagerAdapter_getConnectedDevicesByBtProfile_HFP()
            throws Exception {
        String[] providedList = {DEVICE_ID_1, DEVICE_ID_2, DEVICE_ID_3};
        List<String> expected = Arrays.asList(providedList);

        setupConnection();
        setupConnectedDeviceList(DeviceConstants.PROFILE_HFP, Arrays.asList(providedList));

        List<String> result = mDmAdapter.getConnectedDevicesByBtProfile(BTProfile.HFP);

        assertEquals(expected, result);
    }

    @Test
    public void REF_19464_UT_014_DeviceManagerAdapter_getConnectedDevicesByBtProfile_A2DP()
            throws Exception {
        String[] providedList = {DEVICE_ID_1, DEVICE_ID_2, DEVICE_ID_3};
        List<String> expected = Arrays.asList(providedList);

        setupConnection();
        setupConnectedDeviceList(DeviceConstants.PROFILE_A2DP, Arrays.asList(providedList));

        List<String> result = mDmAdapter.getConnectedDevicesByBtProfile(BTProfile.A2DP);

        assertEquals(expected, result);
    }

    @Test
    public void REF_19464_UT_015_DeviceManagerAdapter_getConnectedDevicesByBtProfile_PBAP()
            throws Exception {
        String[] providedList = {DEVICE_ID_1, DEVICE_ID_2, DEVICE_ID_3};
        List<String> expected = Arrays.asList(providedList);

        setupConnection();
        setupConnectedDeviceList(DeviceConstants.PROFILE_PBAP, Arrays.asList(providedList));

        List<String> result = mDmAdapter.getConnectedDevicesByBtProfile(BTProfile.PBAP);

        assertEquals(expected, result);
    }

    @Test
    public void REF_19464_UT_016_DeviceManagerAdapter_getConnectedDevicesByBtProfile_exception()
            throws Exception {
        doThrow(new RemoteException()).when(mIDeviceManagerServiceMock)
                .getConnectedDeviceList(anyInt());

        setupConnection();

        List<String> result = mDmAdapter.getConnectedDevicesByBtProfile(BTProfile.HFP);

        assertTrue(result.isEmpty());
    }

    @Test
    public void REF_19464_UT_017_DeviceManagerAdapter_getConnectedDevices_adapterNotInitialized()
            throws Exception {
        Map<String, Integer> result = mDmAdapter.getConnectedDevices();

        assertTrue(result.isEmpty());
    }

    @Test
    public void REF_19464_UT_018_DeviceManagerAdapter_getConnectedDevices() throws Exception {
        Map<String, Integer> expected = new HashMap<>();
        expected.put(DEVICE_ID_1, BTProfile.PBAP.ordinal());
        expected.put(DEVICE_ID_2, BTProfile.A2DP.ordinal());
        expected.put(DEVICE_ID_3, BTProfile.HFP.ordinal());

        setupConnection();
        setupConnectedDeviceList(DeviceConstants.PROFILE_HFP,
                Arrays.asList(DEVICE_ID_1, DEVICE_ID_2, DEVICE_ID_3));
        setupConnectedDeviceList(DeviceConstants.PROFILE_A2DP,
                Arrays.asList(DEVICE_ID_1, DEVICE_ID_2));
        setupConnectedDeviceList(DeviceConstants.PROFILE_PBAP,
                Arrays.asList(DEVICE_ID_1));

        Map<String, Integer> result = mDmAdapter.getConnectedDevices();

        assertEquals(expected, result);
    }

    @Test
    public void REF_19464_UT_019_DeviceManagerAdapter_notifyProfileStatusChanged_HFP_connected()
            throws Exception {
        setupConnection();

        mDmConnectionCallback.notifyProfileStatusChanged(DEVICE_ID_1,
                DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.CONNECTED);

        verifyOnBTDeviceStatusChange(1, DEVICE_ID_1, BTProfile.HFP.ordinal(), true);
    }

    @Test
    public void REF_19464_UT_020_DeviceManagerAdapter_notifyProfileStatusChanged_HFP_disconnected()
            throws Exception {
        setupConnection();

        mDmConnectionCallback.notifyProfileStatusChanged(DEVICE_ID_1,
                DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED);

        verifyOnBTDeviceStatusChange(1, DEVICE_ID_1, BTProfile.HFP.ordinal(), false);
    }

    @Test
    public void REF_19464_UT_021_DeviceManagerAdapter_notifyProfileStatusChanged_A2DP_connected()
            throws Exception {
        setupConnection();

        mDmConnectionCallback.notifyProfileStatusChanged(DEVICE_ID_1,
                DeviceConstants.PROFILE_A2DP, DeviceConstants.ConnectionState.CONNECTED);

        verifyOnBTDeviceStatusChange(1, DEVICE_ID_1, BTProfile.A2DP.ordinal(), true);
    }

    @Test
    public void REF_19464_UT_022_DeviceManagerAdapter_notifyProfileStatusChanged_A2DP_disconnected()
            throws Exception {
        setupConnection();

        mDmConnectionCallback.notifyProfileStatusChanged(DEVICE_ID_1,
                DeviceConstants.PROFILE_A2DP, DeviceConstants.ConnectionState.DISCONNECTED);

        verifyOnBTDeviceStatusChange(1, DEVICE_ID_1, BTProfile.A2DP.ordinal(), false);
    }

    @Test
    public void REF_19464_UT_023_DeviceManagerAdapter_notifyProfileStatusChanged_PBAP_connected()
            throws Exception {
        setupConnection();

        mDmConnectionCallback.notifyProfileStatusChanged(DEVICE_ID_1,
                DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTED);

        verifyOnBTDeviceStatusChange(1, DEVICE_ID_1, BTProfile.PBAP.ordinal(), true);
    }

    @Test
    public void REF_19464_UT_024_DeviceManagerAdapter_notifyProfileStatusChanged_PBAP_disconnected()
            throws Exception {
        setupConnection();

        mDmConnectionCallback.notifyProfileStatusChanged(DEVICE_ID_1,
                DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.DISCONNECTED);

        verifyOnBTDeviceStatusChange(1, DEVICE_ID_1, BTProfile.PBAP.ordinal(), false);
    }

    @Test
    public void REF_19464_UT_025_DeviceManagerAdapter_notifyProfileStatusChanged_other_connected()
            throws Exception {
        setupConnection();

        mDmConnectionCallback.notifyProfileStatusChanged(DEVICE_ID_1,
                DeviceConstants.PROFILE_MTP, DeviceConstants.ConnectionState.CONNECTED);

        verifyNeverOnBTDeviceStatusChange();
    }

    @Test
    public void REF_19464_UT_026_DeviceManagerAdapter_notifyProfileStatusChanged_other_discon()
            throws Exception {
        setupConnection();

        mDmConnectionCallback.notifyProfileStatusChanged(DEVICE_ID_1,
                DeviceConstants.PROFILE_MTP, DeviceConstants.ConnectionState.DISCONNECTED);

        verifyNeverOnBTDeviceStatusChange();
    }

    @Test
    public void REF_19464_UT_027_DeviceManagerAdapter_notifyProfileStatusChanged_remoteException()
            throws Exception {
        doThrow(new RemoteException()).when(mIFcaIUserDataCallbackMock)
                .onBTDeviceStatusChange(anyString(), anyInt(), anyBoolean());

        setupConnection();

        mDmConnectionCallback.notifyProfileStatusChanged(DEVICE_ID_1,
                DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED);
    }

    @Test
    public void REF_19464_UT_028_DeviceManagerAdaptergetTypeOfCurrentConnectedDevice_notInit()
            throws Exception {
        DeviceManagerAdapter.ConnectionType result = mDmAdapter.getTypeOfCurrentConnectedDevice();

        assertEquals(DeviceManagerAdapter.ConnectionType.NO_CONNECTIONS, result);
    }

    @Test
    public void REF_19464_UT_029_DeviceManagerAdapter_getTypeOfCurrentConnectedDevice_hfpConnect()
            throws Exception {
        setupConnection();
        setupConnectedDeviceList(DeviceConstants.PROFILE_HFP, Arrays.asList(DEVICE_ID_1));

        DeviceManagerAdapter.ConnectionType result = mDmAdapter.getTypeOfCurrentConnectedDevice();

        assertEquals(DeviceManagerAdapter.ConnectionType.HFP_PROTOCOL_CONNECTION, result);
    }

    @Test
    public void REF_19464_UT_030_DeviceManagerAdapter_getTypeOfCurrentConnectedDevice_projection()
            throws Exception {
        setupConnection();
        setupConnectedDeviceList(DeviceConstants.PROFILE_HFP, new ArrayList<String>());
        when(mIDeviceManagerServiceMock.getActiveProjectionProfile())
                .thenReturn(DeviceConstants.FUNCTION_ANDROID_AUTO);

        DeviceManagerAdapter.ConnectionType result = mDmAdapter.getTypeOfCurrentConnectedDevice();

        assertEquals(DeviceManagerAdapter.ConnectionType.PROJECTION_CONNECTION, result);
    }

    @Test
    public void REF_19464_UT_031_DeviceManagerAdapter_getTypeOfCurrentConnectedDevice_noConnect()
            throws Exception {
        setupConnection();
        setupConnectedDeviceList(DeviceConstants.PROFILE_HFP, new ArrayList<String>());
        when(mIDeviceManagerServiceMock.getActiveProjectionProfile())
                .thenReturn(DeviceConstants.FUNCTION_INVALID);

        DeviceManagerAdapter.ConnectionType result = mDmAdapter.getTypeOfCurrentConnectedDevice();

        assertEquals(DeviceManagerAdapter.ConnectionType.NO_CONNECTIONS, result);
    }

    @Test
    public void REF_19464_UT_032_DeviceManagerAdapter_getTypeOfCurrentConnectedDevice_exception()
            throws Exception {
        setupConnection();
        setupConnectedDeviceList(DeviceConstants.PROFILE_HFP, new ArrayList<String>());
        doThrow(new RemoteException())
                .when(mIDeviceManagerServiceMock).getActiveProjectionProfile();

        DeviceManagerAdapter.ConnectionType result = mDmAdapter.getTypeOfCurrentConnectedDevice();

        assertEquals(DeviceManagerAdapter.ConnectionType.NO_CONNECTIONS, result);
    }
}
