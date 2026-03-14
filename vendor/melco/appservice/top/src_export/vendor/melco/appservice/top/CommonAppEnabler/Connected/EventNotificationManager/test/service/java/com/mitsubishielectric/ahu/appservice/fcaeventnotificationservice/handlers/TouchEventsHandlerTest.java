/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers;

import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_APP_NAME;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_KEY_ACTION;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_TIMESTAMP;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_TOUCH_X_LOCATION;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_TOUCH_Y_LOCATION;

import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventNotificationLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.TouchEventsHandler;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, TouchEventsHandler.class, AospAdapter.class, EventsDispatcher.class,
        Bundle.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter"})
public class TouchEventsHandlerTest {

    private final String IS_NATIVE_LIB_LOAD_FIELD_NAME = "mIsNativeLibraryLoad";
    private final String INITIALIZE_CONNECTION_METHOD_NAME = "initializeConnection";
    private final String TERMINATE_CONNECTION_METHOD_NAME = "terminateConnection";
    private final String TOUCH_HANDLER_FIELD_NAME = "mTouchEventsHandlerThreadPool";
    private final String BUNDLE_FIELD_NAME = "mActiveBundle";
    private final String POS_X_FIELD_NAME = "mCachedPosX";
    private final String POS_Y_FIELD_NAME = "mCachedPosY";

    private final String ANY_PACKAGE_NAME = "com.mitsubishielectric.ahu.efw.lib";
    private final String EMPTY_STRING = "";

    private final String ACTION_UP = "ACTION_UP";
    private final String ACTION_DOWN = "ACTION_DOWN";

    private final int ABS_MT_SLOT = 0x2F;
    private final int ABS_MT_POSITION_X = 0x35;
    private final int ABS_MT_POSITION_Y = 0x36;
    private final int ABS_MT_TRACKING_ID = 0x39;
    private final int DEFAULT_POSITION_VALUE = -1;

    private final int POSITIVE_EVENT_VALUE = 1;
    private final int NEGATIVE_EVENT_VALUE = -1;
    private final long ANY_POS_X = 32;
    private final long ANY_POS_Y = 134;

    @Mock ExecutorService mExecutorServiceMock;
    @Mock private AospAdapter mAospAdapterMock;
    @Mock private Bundle mBundleMock;
    @Mock private EventsDispatcher mEventsDispatcherMock;

    @Captor private ArgumentCaptor<Runnable> mRunnableCaptor;

    private TouchEventsHandler mTouchEventsHandlerInstance;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);
        mockStatic(Executors.class);
        mockStatic(AospAdapter.class);
        mockStatic(EventsDispatcher.class);

        // for local method variables
        whenNew(Bundle.class).withAnyArguments().thenReturn(mBundleMock);

        when(AospAdapter.getInstance()).thenReturn(mAospAdapterMock);
        when(EventsDispatcher.getInstance()).thenReturn(mEventsDispatcherMock);
        when(Executors.newSingleThreadExecutor()).thenReturn(mExecutorServiceMock);

        mTouchEventsHandlerInstance = TouchEventsHandler.getInstance();

        PowerMockito.suppress(MemberMatcher.method(TouchEventsHandler.class,
                INITIALIZE_CONNECTION_METHOD_NAME));
        PowerMockito.suppress(MemberMatcher.method(TouchEventsHandler.class,
                TERMINATE_CONNECTION_METHOD_NAME));

        Whitebox.setInternalState(mTouchEventsHandlerInstance, BUNDLE_FIELD_NAME, mBundleMock);
    }

    private void initHandler() {
        Whitebox.setInternalState(TouchEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);

        mTouchEventsHandlerInstance.initialize();
    }

    private void setCachedPositions(long x, long y) {
        Whitebox.setInternalState(mTouchEventsHandlerInstance, POS_X_FIELD_NAME, x);
        Whitebox.setInternalState(mTouchEventsHandlerInstance, POS_Y_FIELD_NAME, y);
    }

    private void verifyOnTouchEvent(long posX, long posY, String action) {
        verify(mBundleMock).putLong(EXTRA_TOUCH_X_LOCATION, posX);
        verify(mBundleMock).putLong(EXTRA_TOUCH_Y_LOCATION, posY);
        verify(mBundleMock).putString(EXTRA_KEY_ACTION, action);
        verify(mEventsDispatcherMock).sendBroadcast(FirmwareEventsManager.TOUCH_EVENT, mBundleMock);
    }

    @Test
    public void REF_28975_UT_001_getInstance() {
        assertNotNull(TouchEventsHandler.getInstance());
    }

    @Test
    public void REF_28975_UT_002_initialize_success() {
        Whitebox.setInternalState(TouchEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);

        mTouchEventsHandlerInstance.initialize();
        verifyStatic(Executors.class);
        Executors.newSingleThreadExecutor();
        verifyStatic(MLog.class);
        MLog.i(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_TOUCH_EVENTS_HANDLER_INITIALIZE);
    }

    @Test
    public void REF_28975_UT_003_initialize_nativeLibNotLoad() {
        Whitebox.setInternalState(TouchEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, false);

        mTouchEventsHandlerInstance.initialize();
        verifyStatic(MLog.class);
        MLog.w(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_TOUCH_EVENTS_JNI_NOT_LOADED);
    }

    @Test
    public void REF_28975_UT_004_terminate_success() {
        Whitebox.setInternalState(TouchEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);

        mTouchEventsHandlerInstance.initialize();
        mTouchEventsHandlerInstance.terminate();

        verify(mExecutorServiceMock).shutdownNow();
    }

    @Test
    public void REF_28975_UT_005_terminate_nativeLibNotLoad() {
        Whitebox.setInternalState(TouchEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, false);

        mTouchEventsHandlerInstance.terminate();

        verifyStatic(MLog.class);
        MLog.w(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_TOUCH_EVENTS_HANDLER_NOT_INITIALIZE);
    }

    @Test
    public void REF_28975_UT_006_terminate_handlerNull() {
        Whitebox.setInternalState(TouchEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);
        Whitebox.setInternalState(mTouchEventsHandlerInstance, TOUCH_HANDLER_FIELD_NAME,
                (ExecutorService)null);

        mTouchEventsHandlerInstance.terminate();

        verifyStatic(MLog.class);
        MLog.w(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_TOUCH_EVENTS_HANDLER_NOT_INITIALIZE);
    }

    @Test
    public void REF_28975_UT_007_onTouchEvent_upAction_positionsNotCached() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_TRACKING_ID};
        long[] providedEventValues = {NEGATIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_UP);

        setCachedPositions(DEFAULT_POSITION_VALUE, DEFAULT_POSITION_VALUE);
        when(mBundleMock.getLong(EXTRA_TOUCH_X_LOCATION)).thenReturn(ANY_POS_X);
        when(mBundleMock.getLong(EXTRA_TOUCH_Y_LOCATION)).thenReturn(ANY_POS_Y);

        obj.run();

        verifyOnTouchEvent(ANY_POS_X, ANY_POS_Y, ACTION_UP);
    }

    @Test
    public void REF_28975_UT_008_onTouchEvent_upAction_positionsCached() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_TRACKING_ID};
        long[] providedEventValues = {NEGATIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_UP);

        setCachedPositions(ANY_POS_X, ANY_POS_Y);

        obj.run();

        verifyOnTouchEvent(ANY_POS_X, ANY_POS_Y, ACTION_UP);
    }

    @Test
    public void REF_28975_UT_009_onTouchEvent_upAction_onlyOnePositionsCached() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_TRACKING_ID};
        long[] providedEventValues = {NEGATIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_UP);

        setCachedPositions(ANY_POS_Y, DEFAULT_POSITION_VALUE);
        when(mBundleMock.getLong(EXTRA_TOUCH_X_LOCATION)).thenReturn(ANY_POS_X);
        when(mBundleMock.getLong(EXTRA_TOUCH_Y_LOCATION)).thenReturn(ANY_POS_Y);

        obj.run();

        verifyOnTouchEvent(ANY_POS_X, ANY_POS_Y, ACTION_UP);
    }

    @Test
    public void REF_28975_UT_010_onTouchEvent_upAction_prevNotFinished() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_TRACKING_ID};
        long[] providedEventValues = {NEGATIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_DOWN);

        obj.run();

        verifyStatic(MLog.class);
        MLog.w(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_TOUCH_DATA_LOSS_PREV_NOT_FINISHED);
    }

    @Test
    public void REF_28975_UT_011_onTouchEvent_detectdownActionAndWaitForCoordinates() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_TRACKING_ID};
        long[] providedEventValues = {POSITIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);

        obj.run();

        verify(mBundleMock).putString(EXTRA_KEY_ACTION, ACTION_DOWN);
        verify(mBundleMock).putString(EXTRA_APP_NAME, ANY_PACKAGE_NAME);
    }

    @Test
    public void REF_28975_UT_012_onTouchEvent_detectdownActionAndWaitForCoordinates_topActivityEmpty() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_TRACKING_ID};
        long[] providedEventValues = {POSITIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(EMPTY_STRING);

        obj.run();

        verify(mBundleMock).putString(EXTRA_KEY_ACTION, ACTION_DOWN);
        verify(mBundleMock).putString(EXTRA_APP_NAME, null);
    }

    @Test
    public void REF_28975_UT_013_onTouchEvent_downAction_posX() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_POSITION_X};
        long[] providedEventValues = {POSITIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(EMPTY_STRING);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_DOWN);
        when(mBundleMock.containsKey(EXTRA_TOUCH_Y_LOCATION)).thenReturn(true);

        obj.run();

        verify(mBundleMock).putLong(EXTRA_TOUCH_X_LOCATION, POSITIVE_EVENT_VALUE);
        verify(mBundleMock, never()).putLong(eq(EXTRA_TOUCH_Y_LOCATION), anyLong());
        verify(mBundleMock, never()).putString(eq(EXTRA_APP_NAME), anyString());
        verify(mEventsDispatcherMock).sendBroadcast(FirmwareEventsManager.TOUCH_EVENT, mBundleMock);
    }

    @Test
    public void REF_28975_UT_014_onTouchEvent_downAction_posY_withoutXKey() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_POSITION_Y};
        long[] providedEventValues = {ANY_POS_X};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(EMPTY_STRING);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_DOWN);
        when(mBundleMock.containsKey(EXTRA_TOUCH_Y_LOCATION)).thenReturn(false);

        obj.run();

        verify(mBundleMock).putLong(EXTRA_TOUCH_Y_LOCATION, ANY_POS_X);
        verify(mBundleMock, never()).putLong(eq(EXTRA_TOUCH_X_LOCATION), anyLong());
        verify(mBundleMock, never()).putString(eq(EXTRA_APP_NAME), anyString());
        verify(mEventsDispatcherMock, never()).
                sendBroadcast(FirmwareEventsManager.TOUCH_EVENT, mBundleMock);
    }

    @Test
    public void REF_28975_UT_015_onTouchEvent_downAction_posY_activeBundleActionUp() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_POSITION_Y};
        long[] providedEventValues = {ANY_POS_X};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(EMPTY_STRING);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_UP);

        obj.run();

        verify(mBundleMock, never()).putLong(EXTRA_TOUCH_Y_LOCATION, ANY_POS_X);
        verify(mBundleMock, never()).putLong(eq(EXTRA_TOUCH_X_LOCATION), anyLong());
        verify(mBundleMock, never()).putString(eq(EXTRA_APP_NAME), anyString());
        verify(mEventsDispatcherMock, never()).
                sendBroadcast(FirmwareEventsManager.TOUCH_EVENT, mBundleMock);
    }

    @Test
    public void REF_28975_UT_016_onTouchEvent_mtSlot_valueCached() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_SLOT};
        long[] providedEventValues = {POSITIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        setCachedPositions(ANY_POS_X, ANY_POS_Y);
        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(EMPTY_STRING);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_UP);

        obj.run();

        verify(mBundleMock).putLong(EXTRA_TOUCH_X_LOCATION, ANY_POS_X);
        verify(mBundleMock).putLong(EXTRA_TOUCH_Y_LOCATION, ANY_POS_Y);
        verify(mEventsDispatcherMock, never()).
                sendBroadcast(FirmwareEventsManager.TOUCH_EVENT, mBundleMock);
    }

    @Test
    public void REF_28975_UT_017_onTouchEvent_mtSlot_valueNotCached() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_SLOT};
        long[] providedEventValues = {POSITIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        setCachedPositions(ANY_POS_X, DEFAULT_POSITION_VALUE);
        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(EMPTY_STRING);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_UP);

        obj.run();

        verify(mBundleMock, never()).putLong(EXTRA_TOUCH_X_LOCATION, ANY_POS_X);
        verify(mBundleMock, never()).putLong(EXTRA_TOUCH_Y_LOCATION, ANY_POS_Y);
        verify(mEventsDispatcherMock, never()).
                sendBroadcast(FirmwareEventsManager.TOUCH_EVENT, mBundleMock);
    }

    @Test
    public void REF_28975_UT_018_onTouchEvent_mtSlot_valueNotCached() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_SLOT};
        long[] providedEventValues = {POSITIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        setCachedPositions(DEFAULT_POSITION_VALUE, ANY_POS_X);
        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(EMPTY_STRING);
        when(mBundleMock.getString(EXTRA_KEY_ACTION)).thenReturn(ACTION_UP);

        obj.run();

        verify(mBundleMock, never()).putLong(EXTRA_TOUCH_X_LOCATION, ANY_POS_X);
        verify(mBundleMock, never()).putLong(EXTRA_TOUCH_Y_LOCATION, ANY_POS_Y);
        verify(mEventsDispatcherMock, never()).
                sendBroadcast(FirmwareEventsManager.TOUCH_EVENT, mBundleMock);
    }

    @Test
    public void REF_28975_UT_019_onTouchEvent_otherEventCode() {
        initHandler();

        int[] providedEventCodes = {POSITIVE_EVENT_VALUE};
        long[] providedEventValues = {POSITIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        obj.run();

        verify(mEventsDispatcherMock, never()).
                sendBroadcast(FirmwareEventsManager.TOUCH_EVENT, mBundleMock);
    }

    @Test
    public void REF_28975_UT_020_onTouchEvent_eventCodeAndValuesLengthsAreDifferents() {
        initHandler();

        int[] providedEventCodes = {ABS_MT_SLOT};
        long[] providedEventValues = {POSITIVE_EVENT_VALUE, POSITIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        obj.run();

        verifyStatic(MLog.class);
        MLog.w(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_TOUCH_DATA_LOSS_CODES_NEQ_VALUES);
    }

    @Test
    public void REF_28975_UT_021_onTouchEvent_handlerIsNull() {
        Whitebox.setInternalState(mTouchEventsHandlerInstance, TOUCH_HANDLER_FIELD_NAME,
                (ExecutorService)null);

        int[] providedEventCodes = {ABS_MT_SLOT};
        long[] providedEventValues = {POSITIVE_EVENT_VALUE, POSITIVE_EVENT_VALUE};

        mTouchEventsHandlerInstance.onTouchEvent(providedEventCodes, providedEventValues);

        verify(mExecutorServiceMock, never()).execute(any());
    }
}
