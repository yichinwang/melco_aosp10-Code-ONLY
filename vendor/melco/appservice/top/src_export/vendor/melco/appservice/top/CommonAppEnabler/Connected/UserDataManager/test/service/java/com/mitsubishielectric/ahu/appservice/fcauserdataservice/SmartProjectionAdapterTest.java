/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.ACTIVE;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.DIALING;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.IDLE;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.ON_HOLD;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.RINGING;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.WAITING;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.CALL_ACTIVED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.CALL_ENDED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.CALL_HELD;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.INCOMING_CALL;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.OUTGOING_CALL;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.PHONE_DISCONNECTED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.PHONE_READY;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Pair;

import com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorPhoneStatusListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@PrepareForTest(
        value = {
                Handler.class,
                DeviceMirrorPhoneStatusListener.class,
                MLog.class,
                CmsManagerAdapter.class,
                FcaUserDataServiceLog.class,
                LogUtil.class,
        },
        fullyQualifiedNames = {
                "com.mitsubishielectric.ahu.appservice.fcauserdataservice.SmartProjectionAdapter*"
        })
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcauserdataservice.CmsManagerAdapter",
        "com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog",
        "com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog"})
@RunWith(PowerMockRunner.class)
public class SmartProjectionAdapterTest {

    public static class TestDataEntry {

        public static class Input {

            public final int callId;

            public final PhoneStatus phoneStatus;

            public Input(int callId, PhoneStatus phoneStatus) {
                this.callId = callId;
                this.phoneStatus = phoneStatus;
            }

            @Override
            public String toString() {
                return "{callId:" + callId + "," + phoneStatus + "}";
            }
        }

        private PhoneCallStatus mExpected;
        private List<Input> mInput = new ArrayList<>();

        public TestDataEntry setExpected(PhoneCallStatus expected) {
            mExpected = expected;
            return this;
        }

        public PhoneCallStatus getExpected() {
            return mExpected;
        }

        public TestDataEntry addInput(int callId, PhoneStatus callStatus) {
            mInput.add(new Input(callId, callStatus));
            return this;
        }

        public List<Input> getInput() {
            return mInput;
        }

        @Override
        public String toString() {
            return "<|Input: " + mInput + " Expected: " + mExpected + "|>";
        }
    }

    private static final int CALL_ID_ZERO = 0;

    private static final int CALL_ID_FIRST = 1;

    private static final int CALL_ID_SECOND = 2;

    private static final int CALL_ID_THIRD = 3;

    private static final int UNDEFINED_PHONE_STATUS = -12345;

    private static final String DEFAULT_BT_ADDRESS = "DEFAULT_BT_ADDRESS";

    private static final TestDataEntry[] TEST_DATA = {
        // according to SYS.3
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, PHONE_READY)
                .setExpected(IDLE),
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, PHONE_DISCONNECTED)
                .setExpected(IDLE),
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, CALL_ENDED)
                .setExpected(IDLE),
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, INCOMING_CALL)
                .setExpected(RINGING),
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, OUTGOING_CALL)
                .setExpected(DIALING),
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, CALL_ACTIVED)
                .setExpected(ACTIVE),
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, CALL_HELD)
                .setExpected(ON_HOLD),
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, CALL_HELD)
                .addInput(CALL_ID_SECOND, INCOMING_CALL)
                .setExpected(WAITING),
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, CALL_ACTIVED)
                .addInput(CALL_ID_SECOND, INCOMING_CALL)
                .setExpected(WAITING),
        // whole input is for WAITING but call IDs 0 and 3
        new TestDataEntry()
                .addInput(CALL_ID_THIRD, CALL_ACTIVED)
                .addInput(CALL_ID_ZERO, INCOMING_CALL)
                .setExpected(WAITING),
        // some random "unexpected" call IDs
        new TestDataEntry()
                .addInput(-4, PHONE_READY)
                .setExpected(IDLE),
        new TestDataEntry()
                .addInput(Integer.MAX_VALUE, PHONE_READY)
                .setExpected(IDLE),
        new TestDataEntry()
                .addInput(4567, PHONE_READY)
                .setExpected(IDLE),
        // three-calls-WAITING
        new TestDataEntry()
                .addInput(CALL_ID_FIRST, CALL_ACTIVED)
                .addInput(CALL_ID_SECOND, OUTGOING_CALL)
                .addInput(CALL_ID_THIRD, INCOMING_CALL)
                .setExpected(WAITING),

    };

    @Mock private RemoteCallbackList<IFCAIUserDataCallback> mCbListMock;

    @Mock private Handler mHandlerMock;

    private IFCAIUserDataCallback mCbMock;

    private CmsManagerAdapter mCmsManagerAdapterMock;

    private DeviceMirrorManager mDmManagerMock;

    private String mNotifiedBtAddress;

    private Integer mNotifiedCallStatus;

    private DeviceMirrorPhoneStatusListener mPhoneListener;

    private SmartProjectionAdapter mAdapter;

    @Before
    public void before() {
        mockStatic(MLog.class);
        mockStatic(CmsManagerAdapter.class);
        mockStatic(FcaUserDataServiceLog.class);
        mockStatic(FcaUserDataServiceLog.MLog.class);
        mockStatic(LogUtil.class);

        mCmsManagerAdapterMock = mock(CmsManagerAdapter.class);
        mDmManagerMock = mock(DeviceMirrorManager.class);

        mAdapter = SmartProjectionAdapter.getInstance();

        resetInstance();
    }

    @Test
    public void REF_19464_UT_001_SmartProjectionAdapter_isAdapterInitialized_handlerAndManagerNull()
    {
        assertFalse(mAdapter.isAdapterInitialized());
    }


    @Test
    public void REF_19464_UT_002_SmartProjectionAdapter_isAdapterInitialized_manager_nulled() {
        mAdapter.initializeCallback(mHandlerMock, mCbListMock);

        assertFalse(mAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_003_SmartProjectionAdapter_isAdapterInitialized_handler_nulled() {
        mAdapter.initializeConnection(mDmManagerMock);

        assertFalse(mAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_004_SmartProjectionAdapter_isAdapterInitialized() {
        initializeAdapter();

        assertTrue(mAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_005_SmartProjectionAdapter_initializeConnection_adapter_initialized() {
        // +1 call to registerPhoneStatusListener
        initializeAdapter();

        // +1 call to registerPhoneStatusListener
        // +1 call to unregisterPhoneStatusListener
        assertTrue(mAdapter.initializeConnection(mDmManagerMock));

        verify(mDmManagerMock, times(2)).registerPhoneStatusListener(any());
        verify(mDmManagerMock).unregisterPhoneStatusListener(any());
    }

    @Test
    public void REF_19464_UT_006_SmartProjectionAdapter_initializeConnection_adapter_not_init() {
        assertTrue(mAdapter.initializeConnection(mDmManagerMock));

        verify(mDmManagerMock).registerPhoneStatusListener(any());
        verify(mDmManagerMock, never()).unregisterPhoneStatusListener(any());
    }

    @Test
    public void REF_19464_UT_007_SmartProjectionAdapter_terminateConnection_adapter_not_init() {
        assertTrue(mAdapter.terminateConnection());

        verify(mDmManagerMock, never()).unregisterPhoneStatusListener(any());
    }

    @Test
    public void REF_19464_UT_008_SmartProjectionAdapter_terminateConnection_adapter_initialized() {
        initializeAdapter();

        assertTrue("mAdapter.terminateConnection()", mAdapter.terminateConnection());
        assertFalse("mAdapter.isAdapterInitialized()", mAdapter.isAdapterInitialized());

        verify(mDmManagerMock).unregisterPhoneStatusListener(any());
    }

    @Test
    public void REF_19464_UT_009_SmartProjectionAdapter_getDevicePhoneCallStatus_adapterNotInit() {
        assertTrue(mAdapter.getDevicePhoneCallStatus().isEmpty());
    }

    @Test
    public void REF_19464_UT_010_SmartProjectionAdapter_getDevicePhoneCallStatus_noNotifications() {
        initializeAdapter();

        assertTrue(mAdapter.getDevicePhoneCallStatus().isEmpty());
    }

    @Test
    public void REF_19464_UT_011_SmartProjectionAdapter_phoneListener_check_unused_callbacks() {
        pullListener();
        SmartProjectionAdapter adapterSpy = spy(mAdapter);

        // exact arguments do not matter
        mPhoneListener.onNotifyPhoneCallTime(0, 0);
        mPhoneListener.onNotifyPhoneCallTime(0);
        mPhoneListener.onNotifyPhoneMuteStatus(0);
        mPhoneListener.onNotifyPhoneName(null);
        mPhoneListener.onNotifyPhoneName(0, null);
        mPhoneListener.onNotifyPhoneNumber(null);
        mPhoneListener.onNotifyPhoneNumber(0, null);
        mPhoneListener.onPhoneStatusChanged(0);

        // the only callback we are interested in is onPhoneStatusChanged(int, int),
        // thus check that the above calls do not affect the SmartProjectionAdapter in any way
        verifyNoInteractions(adapterSpy);
    }

    /**
     * Check correctness of the call status conversion.
     * Ensure that the get and notification gives same status.
     * @throws RemoteException
     */
    @Test
    public void REF_19464_UT_012_SmartProjectionAdapter_onPhoneStatusChanged_callStatus_update()
            throws RemoteException {
        setupNotificationListening();
        initializeAdapter();

        for (TestDataEntry entry : TEST_DATA) {
            subscribeToPhoneStatus();

            for (TestDataEntry.Input input : entry.getInput()) {
                mPhoneListener.onPhoneStatusChanged(input.callId, input.phoneStatus.toNumber());
            }

            assertEquals(entry.toString(),
                    (Integer) entry.getExpected().ordinal(),
                    mAdapter.getDevicePhoneCallStatus().get(DEFAULT_BT_ADDRESS));
            verifyNotifiedCallStatus(DEFAULT_BT_ADDRESS, entry.getExpected().ordinal());
        }
    }

    @Test
    public void REF_19464_UT_013_SmartProjectionAdapter_onPhoneStatusChanged_skipCallStatNotific()
            throws RemoteException {
        setupNotificationListening();
        initializeAdapter();
        subscribeToPhoneStatus();

        mPhoneListener.onPhoneStatusChanged(CALL_ID_FIRST, UNDEFINED_PHONE_STATUS);

        verifyNotifiedCallStatus(null, null);
    }

    @Test
    public void REF_19464_UT_014_SmartProjectionAdapter_onPhoneStatusChanged_getReturnsPrevStatus()
            throws RemoteException {
        setupNotificationListening();
        initializeAdapter();
        subscribeToPhoneStatus();

        mPhoneListener.onPhoneStatusChanged(CALL_ID_FIRST, PHONE_READY.toNumber());
        HashMap<String, Integer> lastStatus = mAdapter.getDevicePhoneCallStatus();
        mPhoneListener.onPhoneStatusChanged(CALL_ID_FIRST, UNDEFINED_PHONE_STATUS);

        assertEquals(lastStatus, mAdapter.getDevicePhoneCallStatus());
    }

    @Test
    public void REF_19464_UT_015_SmartProjectionAdapter_onPhoneStatusChanged_empty_bt_address()
            throws RemoteException {
        setupNotificationListening();
        initializeAdapter();
        subscribeToPhoneStatus();
        when(mCmsManagerAdapterMock.getBTAddress()).thenReturn("");

        mPhoneListener.onPhoneStatusChanged(CALL_ID_FIRST, PHONE_READY.toNumber());

        assertTrue(mAdapter.getDevicePhoneCallStatus().isEmpty());
    }

    @Test
    public void REF_19464_UT_016_SmartProjectionAdapter_onPhoneStatusChanged_exception()
            throws RemoteException {
        setupNotificationListening();
        initializeAdapter();
        when(mCbListMock.beginBroadcast()).thenReturn(3);
        IFCAIUserDataCallback firstClientMock = mock(IFCAIUserDataCallback.class);
        when(mCbListMock.getBroadcastItem(0)).thenReturn(firstClientMock);
        IFCAIUserDataCallback secondClientMock = mock(IFCAIUserDataCallback.class);
        doThrow(RemoteException.class).when(secondClientMock)
                .onPhoneCallStatusChange(anyString(), anyInt());
        when(mCbListMock.getBroadcastItem(1)).thenReturn(secondClientMock);
        IFCAIUserDataCallback thirdClientMock = mock(IFCAIUserDataCallback.class);
        when(mCbListMock.getBroadcastItem(2)).thenReturn(thirdClientMock);

        mPhoneListener.onPhoneStatusChanged(CALL_ID_FIRST, CALL_ACTIVED.toNumber());

        verify(firstClientMock).onPhoneCallStatusChange(anyString(), anyInt());
        verify(thirdClientMock).onPhoneCallStatusChange(anyString(), anyInt());
    }

    private void resetInstance() {
        Whitebox.setInternalState(mAdapter, "mAidlCallbacksEventsHandler", (Handler) null);
        Whitebox.setInternalState(mAdapter, "mAidlUserDataCallbacks", mCbListMock);
        Whitebox.setInternalState(mAdapter, "mDeviceMirrorManager", (DeviceMirrorManager) null);
        Whitebox.setInternalState(mAdapter, "mLastPhoneCallStatus", (Pair<String, Integer>) null);
        Whitebox.setInternalState(mAdapter, "mCallStatuses", new HashMap<Integer, Integer>());
    }

    private void initializeAdapter() {
        mAdapter.initializeCallback(mHandlerMock, mCbListMock);
        mAdapter.initializeConnection(mDmManagerMock);
    }

    private void subscribeToPhoneStatus() throws RemoteException {
        mCbMock = mock(IFCAIUserDataCallback.class);

        doAnswer(inv -> {
            mNotifiedBtAddress = inv.getArgument(0, String.class);
            mNotifiedCallStatus = inv.getArgument(1, Integer.class);
            return null;
        }).when(mCbMock).onPhoneCallStatusChange(anyString(), anyInt());

        when(mCbListMock.beginBroadcast()).thenReturn(1);
        when(mCbListMock.getBroadcastItem(0)).thenReturn(mCbMock);
    }

    private void verifyNotifiedCallStatus(String btAddress, Integer callStatus) {
        assertEquals(btAddress, mNotifiedBtAddress);
        assertEquals(callStatus, mNotifiedCallStatus);

        mNotifiedBtAddress = null;
        mNotifiedCallStatus = null;
    }

    private void setupCmsManagerAdapter(String btAddress) {
        when(CmsManagerAdapter.getInstance()).thenReturn(mCmsManagerAdapterMock);
        when(mCmsManagerAdapterMock.getBTAddress()).thenReturn(btAddress);
    }

    private void setupHandler() {
        doAnswer(inv -> {
            inv.getArgument(0, Runnable.class).run();
            return true;
        }).when(mHandlerMock).post(any());
    }

    private void pullListener() {
        doAnswer(inv -> {
            mPhoneListener = inv.getArgument(0);
            return null;
        }).when(mDmManagerMock).registerPhoneStatusListener(any());
        mAdapter.initializeConnection(mDmManagerMock);
        // drop pulling behavior from DeviceMirrorManager's mock
        mDmManagerMock = mock(DeviceMirrorManager.class);
    }

    private void setupNotificationListening() {
        setupCmsManagerAdapter(DEFAULT_BT_ADDRESS);
        setupHandler();
        pullListener();
    }

}
