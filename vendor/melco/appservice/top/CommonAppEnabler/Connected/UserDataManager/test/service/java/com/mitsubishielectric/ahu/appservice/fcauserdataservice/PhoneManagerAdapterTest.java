/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Binder;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemClock;

import com.fca.uconnect.managers.IUserDataManager;
import com.fca.uconnect.managers.IUserDataManager.BTProfile;
import com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyCallStatus;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@PrepareForTest({MLog.class, DeviceManagerAdapter.class, PhoneManagerAdapter.class,
        Handler.class, SystemClock.class, Binder.class})
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"android.os.SystemClock", "android.os.Binder"})
public class PhoneManagerAdapterTest {

    PhoneManagerAdapter mPMAdapter = null;
    private PhoneManagerAdapter.PhoneCallStatusCallback mPhoneCallStatusCallback = null;

    @Mock private IPhoneService mPhoneBinderMock;
    @Mock private IFCAIUserDataCallback mIFCAIUserDataCallbackMock;
    @Mock private static DeviceManagerAdapter mDMAdapterMock;
    // PowerMockito mocks
    private Handler mHandlerMock = mock(Handler.class);;
    private RemoteCallbackList<IFCAIUserDataCallback> mRemoteListMock
            = mock(RemoteCallbackList.class);

    @Before
    public void createInstance() {
        suppress(everythingDeclaredIn(SystemClock.class));
        suppress(everythingDeclaredIn(Binder.class));

        MockitoAnnotations.openMocks(this);

        when(mRemoteListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteListMock.getBroadcastItem(anyInt()))
                .thenReturn(mIFCAIUserDataCallbackMock);
        doAnswer(invocation -> {
            Runnable r = (Runnable) invocation.getArgument(0);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));

        mockStatic(MLog.class);
        mockStatic(DeviceManagerAdapter.class);
        when(DeviceManagerAdapter.getInstance()).thenReturn(mDMAdapterMock);

        mPMAdapter = PhoneManagerAdapter.getInstance();
        mPhoneCallStatusCallback = mPMAdapter.new PhoneCallStatusCallback();
        resetSingleton();
    }

    private void resetSingleton() {
        Whitebox.setInternalState(mPMAdapter,
                "mAidlUserDataCallbacks", new RemoteCallbackList<>());
        Whitebox.setInternalState(mPMAdapter,
                "mAidlCallbacksEventsHandler", (Handler) null);
        Whitebox.setInternalState(mPMAdapter,
                "mPhoneBinder", (IPhoneService) null);
        Whitebox.setInternalState(mPMAdapter,
                "mLastPhoneCallStatusMap", new ConcurrentHashMap<String, String>());
    }

    private boolean mockConnection() throws RemoteException {
        mPMAdapter.initializeCallback(mHandlerMock, mRemoteListMock);
        return mPMAdapter.initializeConnection(mPhoneBinderMock);
    }

    private void mockConnectedBtDevices(String... ids) throws RemoteException {
        when(mDMAdapterMock.getConnectedDevicesByBtProfile(BTProfile.HFP))
                .thenReturn(Arrays.asList(ids));
    }

    @Test
    public void REF_19464_UT_001_PhoneManagerAdapter_initializeConnection_adapterInitialized()
            throws RemoteException {
        mockConnection();

        assertTrue(mPMAdapter.initializeConnection(mPhoneBinderMock));

        verify(mPhoneBinderMock).unregisterCallStatusCallbacks(any(INotifyCallStatus.class));
        verify(mPhoneBinderMock, times(2))
                .registerCallStatusCallbacks(any(INotifyCallStatus.class));
    }

    @Test
    public void REF_19464_UT_002_PhoneManagerAdapter_initializeConnection() throws RemoteException {
        assertTrue(mockConnection());

        verify(mPhoneBinderMock).registerCallStatusCallbacks(any(INotifyCallStatus.class));
    }

    @Test
    public void REF_19464_UT_003_PhoneManagerAdapter_initialize_RemoteException()
            throws RemoteException {
        doThrow(new RemoteException())
                .when(mPhoneBinderMock).registerCallStatusCallbacks(any(INotifyCallStatus.class));

        assertFalse(mockConnection());

        verifyStatic(MLog.class);
        MLog.e(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_PHONE_MANAGER_ADAPTER_INIT);
    }

    @Test
    public void REF_19464_UT_004_PhoneManagerAdapter_terminate_adapterNotInitialized()
            throws RemoteException {
        mPMAdapter.terminateConnection();

        verify(mPhoneBinderMock, never())
                .unregisterCallStatusCallbacks(any(INotifyCallStatus.class));
    }

    @Test
    public void REF_19464_UT_005_PhoneManagerAdapter_terminate() throws RemoteException {
        mockConnection();

        mPMAdapter.terminateConnection();

        verify(mPhoneBinderMock).unregisterCallStatusCallbacks(any(INotifyCallStatus.class));
    }

    @Test
    public void REF_19464_UT_006_PhoneManagerAdapter_terminate_RemoteException()
            throws RemoteException {
        doThrow(new RemoteException())
                .when(mPhoneBinderMock).unregisterCallStatusCallbacks(any(INotifyCallStatus.class));

        mockConnection();

        mPMAdapter.terminateConnection();

        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_PHONE_MANAGER_ADAPTER_TERMINATE);
    }

    @Test
    public void REF_19464_UT_007_PhoneManagerAdapter_isAdapterInitialized_true()
            throws RemoteException {
        mockConnection();

        assertTrue(mPMAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_008_PhoneManagerAdapter_isAdapterInitialized_falseConnection()
            throws RemoteException {
        mPMAdapter.initializeCallback(mHandlerMock, mRemoteListMock);

        assertFalse(mPMAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_009_PhoneManagerAdapter_isAdapterInitialized_falseCallback()
            throws RemoteException {
        mPMAdapter.initializeConnection(mPhoneBinderMock);

        assertFalse(mPMAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_010_PhoneManagerAdapter_getDevicePhoneCallStatus_adapterNotInit()
            throws RemoteException {
        assertTrue(mPMAdapter.getDevicePhoneCallStatus().isEmpty());
        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_GET_PHONE_CALL_STATUS_FAILED_BINDER_IS_NULL);
    }

    @Test
    public void REF_19464_UT_011_PhoneManagerAdapter_getDevicePhoneCallStatus_RemoteException()
            throws RemoteException {
        mockConnection();

        when(mPhoneBinderMock.getDevicePhoneCallStatus())
                .thenThrow(new RemoteException());

        assertTrue(mPMAdapter.getDevicePhoneCallStatus().isEmpty());
        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_GET_PHONE_CALL_STATUS);
    }

    @Test
    public void REF_19464_UT_012_PhoneManagerAdapter_getDevicePhoneCallStatus_callStatusNull()
            throws RemoteException {
        mockConnection();

        when(mPhoneBinderMock.getDevicePhoneCallStatus()).thenReturn(null);

        assertTrue(mPMAdapter.getDevicePhoneCallStatus().isEmpty());
        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_PHONE_CALL_NULL_MAP_RETURNED_FROM_SERVICE);
    }

    @Test
    public void REF_19464_UT_013_PhoneManagerAdapter_getDevicePhoneCallStatus_notEmptyMap()
            throws RemoteException {
        mockConnection();

        HashMap<String, String> callStatusMap = new HashMap<>();
        callStatusMap.put("id1", PhoneManagerAdapter.PS_CALL_STATUS_ACTIVE);
        callStatusMap.put("id2", PhoneManagerAdapter.PS_CALL_STATUS_IDLE);
        when(mPhoneBinderMock.getDevicePhoneCallStatus()).thenReturn(callStatusMap);

        mockConnectedBtDevices("id1", "id3");

        HashMap<String, Integer> expectedOutputMap = new HashMap<>();
        expectedOutputMap.put("id1", PhoneCallStatus.ACTIVE.ordinal());

        assertTrue(expectedOutputMap.equals(mPMAdapter.getDevicePhoneCallStatus()));
    }

    @Test
    public void REF_19464_UT_014_PhoneManagerAdapter_getDevicePhoneCallStatus_empMapDeviceConnect()
            throws RemoteException {
        mockConnection();

        HashMap<String, String> callStatusMap = new HashMap<>();
        when(mPhoneBinderMock.getDevicePhoneCallStatus()).thenReturn(callStatusMap);

        mockConnectedBtDevices("id1");

        HashMap<String, Integer> expectedOutputMap = new HashMap<>();
        expectedOutputMap.put("id1", PhoneCallStatus.IDLE.ordinal());

        assertTrue(expectedOutputMap.equals(mPMAdapter.getDevicePhoneCallStatus()));
    }

    @Test
    public void REF_19464_UT_015_PhoneManagerAdapter_getDevicePhoneCallStatus_empMapDeviceDiscon()
            throws RemoteException {
        mockConnection();

        HashMap<String, String> callStatusMap = new HashMap<>();
        when(mPhoneBinderMock.getDevicePhoneCallStatus()).thenReturn(callStatusMap);

        mockConnectedBtDevices("id1", "id2");

        // init local cache
        mPMAdapter.getDevicePhoneCallStatus();

        mockConnectedBtDevices("id1");

        HashMap<String, Integer> expectedOutputMap = new HashMap<>();
        expectedOutputMap.put("id1", PhoneCallStatus.IDLE.ordinal());

        assertTrue(expectedOutputMap.equals(mPMAdapter.getDevicePhoneCallStatus()));
    }

    @Test
    public void REF_19464_UT_016_PhoneManagerAdapter_getDevicePhoneCallStatus_mappingNotFound()
            throws RemoteException {
        mockConnection();

        HashMap<String, String> callStatusMap = new HashMap<>();
        callStatusMap.put("id1", "InvalidMapping");
        when(mPhoneBinderMock.getDevicePhoneCallStatus()).thenReturn(callStatusMap);

        mockConnectedBtDevices("id1");

        assertTrue(mPMAdapter.getDevicePhoneCallStatus().isEmpty());
        verifyStatic(MLog.class, never());
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_GET_PHONE_CALL_STATUS_FAILED_BINDER_IS_NULL);
        verifyStatic(MLog.class, never());
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_PHONE_CALL_NULL_MAP_RETURNED_FROM_SERVICE);
        verifyStatic(MLog.class, never());
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_GET_PHONE_CALL_STATUS);
    }

    @Test
    public void REF_19464_UT_017_PhoneManagerAdapter_onPhoneCallStatusChange_callStatusMapNull()
            throws RemoteException {
        mockConnection();

        mPhoneCallStatusCallback.onPhoneCallStatusChange(null);

        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_PHONE_CALL_NULL_MAP_NOTIFIED_FROM_SERVICE);
    }

    @Test
    public void REF_19464_UT_018_PhoneManagerAdapter_onPhoneCallStatusChange_callStatMapDuplicate()
            throws RemoteException {
        mockConnection();

        HashMap<String, String> callStatusMap = new HashMap<>();
        callStatusMap.put("id1", PhoneManagerAdapter.PS_CALL_STATUS_DIALING);
        when(mPhoneBinderMock.getDevicePhoneCallStatus()).thenReturn(callStatusMap);

        mockConnectedBtDevices("id1");

        mPhoneCallStatusCallback.onPhoneCallStatusChange(callStatusMap);
        mPhoneCallStatusCallback.onPhoneCallStatusChange(callStatusMap);

        verify(mIFCAIUserDataCallbackMock, times(1))
                .onPhoneCallStatusChange("id1", PhoneCallStatus.DIALING.ordinal());
    }

    @Test
    public void REF_19464_UT_019_PhoneManagerAdapter_onPhoneCallStatusChange_callStatMapNewStatus()
            throws RemoteException {
        mockConnection();

        HashMap<String, String> callStatusMap = new HashMap<>();
        callStatusMap.put("id1", PhoneManagerAdapter.PS_CALL_STATUS_HOLD);
        when(mPhoneBinderMock.getDevicePhoneCallStatus()).thenReturn(callStatusMap);

        mockConnectedBtDevices("id1");

        // init local cache
        mPhoneCallStatusCallback.onPhoneCallStatusChange(callStatusMap);

        callStatusMap.put("id1", PhoneManagerAdapter.PS_CALL_STATUS_RINGING);

        mPhoneCallStatusCallback.onPhoneCallStatusChange(callStatusMap);

        verify(mIFCAIUserDataCallbackMock, times(1))
                .onPhoneCallStatusChange("id1", PhoneCallStatus.ON_HOLD.ordinal());
        verify(mIFCAIUserDataCallbackMock, times(1))
                .onPhoneCallStatusChange("id1", PhoneCallStatus.RINGING.ordinal());
    }

    @Test
    public void REF_19464_UT_020_PhoneManagerAdapter_onPhoneCallStatusChange_RemoteException()
            throws RemoteException {
        mockConnection();

        HashMap<String, String> callStatusMap = new HashMap<>();
        callStatusMap.put("id1", PhoneManagerAdapter.PS_CALL_STATUS_WAITING);
        when(mPhoneBinderMock.getDevicePhoneCallStatus()).thenReturn(callStatusMap);

        mockConnectedBtDevices("id1");

        doThrow(new RemoteException())
                .when(mIFCAIUserDataCallbackMock)
                .onPhoneCallStatusChange(anyString(), anyInt());

        mPhoneCallStatusCallback.onPhoneCallStatusChange(callStatusMap);

        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_PHONE_CALL_STATUS_BROADCAST);
    }

    @Test
    public void REF_19464_UT_021_PhoneManagerAdapter_checkMapping() throws RemoteException {
        mockConnection();

        HashMap<String, String> callStatusMap = new HashMap<>();
        callStatusMap.put("id1", PhoneManagerAdapter.PS_CALL_STATUS_IDLE);
        callStatusMap.put("id2", PhoneManagerAdapter.PS_CALL_STATUS_DIALING);
        callStatusMap.put("id3", PhoneManagerAdapter.PS_CALL_STATUS_ACTIVE);
        callStatusMap.put("id4", PhoneManagerAdapter.PS_CALL_STATUS_HOLD);
        callStatusMap.put("id5", PhoneManagerAdapter.PS_CALL_STATUS_RINGING);
        callStatusMap.put("id6", PhoneManagerAdapter.PS_CALL_STATUS_WAITING);
        callStatusMap.put("id7", "InvalidMapping");
        when(mPhoneBinderMock.getDevicePhoneCallStatus()).thenReturn(callStatusMap);

        mockConnectedBtDevices("id1", "id2", "id3", "id4", "id5", "id6", "id7");

        HashMap<String, Integer> expectedOutputMap = new HashMap<>();
        expectedOutputMap.put("id1", PhoneCallStatus.IDLE.ordinal());
        expectedOutputMap.put("id2", PhoneCallStatus.DIALING.ordinal());
        expectedOutputMap.put("id3", PhoneCallStatus.ACTIVE.ordinal());
        expectedOutputMap.put("id4", PhoneCallStatus.ON_HOLD.ordinal());
        expectedOutputMap.put("id5", PhoneCallStatus.RINGING.ordinal());
        expectedOutputMap.put("id6", PhoneCallStatus.WAITING.ordinal());
        // "id7" is skipped due to invalid constant

        assertTrue(expectedOutputMap.equals(mPMAdapter.getDevicePhoneCallStatus()));
    }
}
