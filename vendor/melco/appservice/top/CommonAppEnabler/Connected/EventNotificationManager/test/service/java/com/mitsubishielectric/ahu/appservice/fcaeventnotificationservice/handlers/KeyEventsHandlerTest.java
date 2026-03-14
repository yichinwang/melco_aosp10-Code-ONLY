/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers;

import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_APP_NAME;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_KEY;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_SOURCE;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_STATE;

import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventNotificationLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.FeatureSetAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.KeyEventsHandler;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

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
@PrepareForTest({MLog.class, Binder.class, KeyEventsHandler.class, VehicleConfigManager.class,
        AospAdapter.class, Bundle.class, FeatureSetAdapter.class, EventsDispatcher.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter",
        "com.mitsubishielectric.ahu.efw.lib.common.Error"})
public class KeyEventsHandlerTest {

    private final String START_MONITORING_METHOD_NAME = "startMonitoring";
    private final String STOP_MONITORING_METHOD_NAME = "stopMonitoring";
    private final String IS_NATIVE_LIB_LOAD_FIELD_NAME = "mIsNativeLibraryLoad";
    private final String KEY_EVENTS_HANDLER_FIELD_NAME = "mKeyEventsHandlerThreadPool";
    private final String CACHED_VEH_MODEL_STR_FIELD_NAME = "mCachedVehicleModelStr";
    private final String ANY_PACKAGE_NAME = "com.mitsubishielectric.ahu.efw.lib";
    private final String EMPTY_STRING = "";

    private final String VC_KEY_VEHICLE_MODEL =                  "VEHICLE_MODEL";
    private final String VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE = "G.Cherokee";
    private final String VC_VALUE_VEHICLE_MODEL_DJ_D2 =          "DJ/D2";
    private final String VC_VALUE_VEHICLE_MODEL_DT =             "DT";
    private final String VC_VALUE_VEHICLE_MODEL_RU =             "RU";

    private final String EXTRA_KEY_STATE_RELEASE = "STATE_RELEASED";
    private final String EXTRA_KEY_STATE_PRESS =   "STATE_PRESSED";
    private final String EXTRA_KEY_SOURCE_ICS =    "ics";
    private final String EXTRA_KEY_SOURCE_SWC =    "swc";

    @Mock private ExecutorService mExecutorServiceMock;
    @Mock private VehicleConfigManager mVehicleConfigManagerMock;
    @Mock private AospAdapter mAospAdapterMock;
    @Mock private Bundle mBundleMock;
    @Mock private FeatureSetAdapter mFeatureSetAdapterMock;
    @Mock private EventsDispatcher mEventsDispatcherMock;

    @Captor private ArgumentCaptor<Runnable> mRunnableCaptor;

    private KeyEventsHandler mKeyEventsHandlerInstance;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);
        mockStatic(Executors.class);
        mockStatic(AospAdapter.class);
        mockStatic(FeatureSetAdapter.class);
        mockStatic(EventsDispatcher.class);

        when(AospAdapter.getInstance()).thenReturn(mAospAdapterMock);
        when(FeatureSetAdapter.getInstance()).thenReturn(mFeatureSetAdapterMock);
        when(EventsDispatcher.getInstance()).thenReturn(mEventsDispatcherMock);

        whenNew(Bundle.class).withNoArguments().thenReturn(mBundleMock);

        mKeyEventsHandlerInstance = KeyEventsHandler.getInstance();

            PowerMockito.suppress(MemberMatcher.method(KeyEventsHandler.class,
                    START_MONITORING_METHOD_NAME));
            PowerMockito.suppress(MemberMatcher.method(KeyEventsHandler.class,
                    STOP_MONITORING_METHOD_NAME));
    }

    private void onKeyEventVerify(String appName, String key, String source, String state) {
        verify(mBundleMock).putString(EXTRA_APP_NAME, appName);
        verify(mBundleMock).putString(EXTRA_KEY, key);
        verify(mBundleMock).putString(EXTRA_SOURCE, source);
        verify(mBundleMock).putString(EXTRA_STATE, state);
        verify(mEventsDispatcherMock).sendBroadcast(FirmwareEventsManager.KEY_EVENT, mBundleMock);
    }
    private void handlerInit() {
        Whitebox.setInternalState(KeyEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);
        Whitebox.setInternalState(mKeyEventsHandlerInstance, CACHED_VEH_MODEL_STR_FIELD_NAME,
                EMPTY_STRING);
        when(Executors.newSingleThreadExecutor()).thenReturn(mExecutorServiceMock);
        mKeyEventsHandlerInstance.initialize(mVehicleConfigManagerMock);
    }

    @Test
    public void REF_28770_UT_001_getInstance() {
        assertNotNull(KeyEventsHandler.getInstance());
    }

    @Test
    public void REF_28770_UT_002_initialize() {
        Whitebox.setInternalState(KeyEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);
        when(Executors.newSingleThreadExecutor()).thenReturn(mExecutorServiceMock);

        mKeyEventsHandlerInstance.initialize(mVehicleConfigManagerMock);

        verifyStatic(Executors.class);
        Executors.newSingleThreadExecutor();
        verifyStatic(MLog.class);
        MLog.i(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_KEY_EVENTS_HANDLER_INITIALIZE);
    }

    @Test
    public void REF_28770_UT_003_terminate() {
        Whitebox.setInternalState(KeyEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);
        when(Executors.newSingleThreadExecutor()).thenReturn(mExecutorServiceMock);

        mKeyEventsHandlerInstance.initialize(mVehicleConfigManagerMock);
        mKeyEventsHandlerInstance.terminate();

        verify(mExecutorServiceMock).shutdownNow();
        verifyStatic(MLog.class, never());
        MLog.w(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_KEY_EVENTS_HANDLER_NOT_INITIALIZE);
    }

    @Test
    public void REF_28770_UT_004_initialize_nativeLibNotLoad() {
        Whitebox.setInternalState(KeyEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, false);

        mKeyEventsHandlerInstance.initialize(mVehicleConfigManagerMock);

        verifyStatic(MLog.class);
        MLog.w(EventNotificationLog.FUNC_ID, EventNotificationLog.LOG_ID_KEY_EVENTS_JNI_NOT_LOADED);
    }

    @Test
    public void REF_28770_UT_005_terminate_nativeLibNotLoad() {
        Whitebox.setInternalState(KeyEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, false);

        mKeyEventsHandlerInstance.terminate();

        verify(mExecutorServiceMock, never()).shutdownNow();
        verifyStatic(MLog.class);
        MLog.w(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_KEY_EVENTS_HANDLER_NOT_INITIALIZE);
    }

    @Test
    public void REF_28770_UT_006_terminate_HandlerIsNull() {
        Whitebox.setInternalState(KeyEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);
        Whitebox.setInternalState(mKeyEventsHandlerInstance, KEY_EVENTS_HANDLER_FIELD_NAME,
                (ExecutorService)null);

        mKeyEventsHandlerInstance.terminate();

        verify(mExecutorServiceMock, never()).shutdownNow();
        verifyStatic(MLog.class);
        MLog.w(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_KEY_EVENTS_HANDLER_NOT_INITIALIZE);
    }

    @Test
    public void REF_28770_UT_007_onKeyEvent_ReleasePower() {
        handlerInit();

        mKeyEventsHandlerInstance.onKeyEvent(EKey.POWER, 0, EKeyAction.RELEASE);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        when(mFeatureSetAdapterMock.isEceFeatureEnabled()).thenReturn(true);
        doAnswer(inv -> {
            VCString vcString = inv.getArgument(1, VCString.class);
            vcString.value = VC_VALUE_VEHICLE_MODEL_DJ_D2;
            return Error.ERR_SUCCESS;
        }).when(mVehicleConfigManagerMock).getString(eq(VC_KEY_VEHICLE_MODEL), any());

        obj.run();

        onKeyEventVerify(ANY_PACKAGE_NAME, "ICS_MSG.ICS_btn_46", EXTRA_KEY_SOURCE_ICS,
                EXTRA_KEY_STATE_RELEASE);
    }

    @Test
    public void REF_28770_UT_008_onKeyEvent_PressPreset() {
        Whitebox.setInternalState(KeyEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);
        Whitebox.setInternalState(mKeyEventsHandlerInstance, CACHED_VEH_MODEL_STR_FIELD_NAME,
                VC_VALUE_VEHICLE_MODEL_DT);
        when(Executors.newSingleThreadExecutor()).thenReturn(mExecutorServiceMock);
        mKeyEventsHandlerInstance.initialize(mVehicleConfigManagerMock);

        mKeyEventsHandlerInstance.onKeyEvent(EKey.PRESET, 0, EKeyAction.PRESS);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        when(mFeatureSetAdapterMock.isEceFeatureEnabled()).thenReturn(true);

        obj.run();

        onKeyEventVerify(ANY_PACKAGE_NAME, EMPTY_STRING, EXTRA_KEY_SOURCE_SWC,
                EXTRA_KEY_STATE_PRESS);
    }

    @Test
    public void REF_28770_UT_009_onKeyEvent_PressModeAdvance_eceFeatureDisable() {
        handlerInit();

        mKeyEventsHandlerInstance.onKeyEvent(EKey.MODE_ADVANCE, 0, EKeyAction.PRESS);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        when(mFeatureSetAdapterMock.isEceFeatureEnabled()).thenReturn(false);
        doAnswer(inv -> {
            VCString vcString = inv.getArgument(1, VCString.class);
            vcString.value = VC_VALUE_VEHICLE_MODEL_RU;
            return Error.ERR_SUCCESS;
        }).when(mVehicleConfigManagerMock).getString(eq(VC_KEY_VEHICLE_MODEL), any());

        obj.run();

        onKeyEventVerify(ANY_PACKAGE_NAME, "SWS_8.Command_03", EXTRA_KEY_SOURCE_SWC,
                EXTRA_KEY_STATE_PRESS);
    }

    @Test
    public void REF_28770_UT_010_onKeyEvent_PressPhone() {
        handlerInit();

        mKeyEventsHandlerInstance.onKeyEvent(EKey.PHONE, 0, EKeyAction.PRESS);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        when(mFeatureSetAdapterMock.isEceFeatureEnabled()).thenReturn(true);
        doAnswer(inv -> {
            VCString vcString = inv.getArgument(1, VCString.class);
            vcString.value = VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE;
            return Error.ERR_SUCCESS;
        }).when(mVehicleConfigManagerMock).getString(eq(VC_KEY_VEHICLE_MODEL), any());

        obj.run();

        onKeyEventVerify(ANY_PACKAGE_NAME, EMPTY_STRING, EXTRA_KEY_SOURCE_SWC,
                EXTRA_KEY_STATE_PRESS);
    }

    @Test
    public void REF_28770_UT_011_onKeyEvent_ErrorDetermineVehModel() {
        handlerInit();

        mKeyEventsHandlerInstance.onKeyEvent(EKey.PHONE, 0, EKeyAction.PRESS);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        doAnswer(inv -> {
            VCString vcString = inv.getArgument(1, VCString.class);
            vcString.value = EMPTY_STRING;
            return Error.ERR_FAILED;
        }).when(mVehicleConfigManagerMock).getString(eq(VC_KEY_VEHICLE_MODEL), any());

        obj.run();

        onKeyEventVerify(ANY_PACKAGE_NAME, EMPTY_STRING, EXTRA_KEY_SOURCE_SWC,
                EXTRA_KEY_STATE_PRESS);
        verifyStatic(MLog.class);
        MLog.i(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_KEY_EVENT_ERROR_VEH_MODEL);
        verifyStatic(MLog.class);
        MLog.i(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_KEY_EVENT_UNKNOWN_VEH_MODEL, EMPTY_STRING);
    }

    @Test
    public void REF_28770_UT_012_onKeyEvent_handlerIsDetermined() {
        Whitebox.setInternalState(KeyEventsHandler.class, IS_NATIVE_LIB_LOAD_FIELD_NAME, true);
        Whitebox.setInternalState(mKeyEventsHandlerInstance, CACHED_VEH_MODEL_STR_FIELD_NAME,
                VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE);
        when(Executors.newSingleThreadExecutor()).thenReturn(mExecutorServiceMock);
        mKeyEventsHandlerInstance.initialize(mVehicleConfigManagerMock);
        mKeyEventsHandlerInstance.terminate();

        mKeyEventsHandlerInstance.onKeyEvent(EKey.BROWSE_ENTER, 0, EKeyAction.PRESS);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);
        when(mFeatureSetAdapterMock.isEceFeatureEnabled()).thenReturn(true);

        obj.run();

        onKeyEventVerify(ANY_PACKAGE_NAME, "CLIMATIC_PANEL.Radio_btn1", EXTRA_KEY_SOURCE_ICS,
                EXTRA_KEY_STATE_PRESS);
    }

    @Test
    public void REF_28770_UT_013_onKeyEvent_unknownKey() {
        handlerInit();

        mKeyEventsHandlerInstance.onKeyEvent(EKey.TUNE_SCROLL, 0, EKeyAction.PRESS);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);

        obj.run();

        onKeyEventVerify(ANY_PACKAGE_NAME, EMPTY_STRING, EMPTY_STRING, EXTRA_KEY_STATE_PRESS);
        verifyStatic(MLog.class);
        MLog.i(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_KEY_EVENT_UNKNOWN_EKEY, (int)EKey.TUNE_SCROLL);
    }

    @Test
    public void REF_28770_UT_014_onKeyEvent_unknownKeyState() {
        handlerInit();

        mKeyEventsHandlerInstance.onKeyEvent(EKey.TUNE_SCROLL, 0, EKeyAction.LONG_PRESS);
        verify(mExecutorServiceMock).execute(mRunnableCaptor.capture());
        Runnable obj = mRunnableCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(ANY_PACKAGE_NAME);

        obj.run();

        verify(mEventsDispatcherMock, never()).sendBroadcast(
                FirmwareEventsManager.KEY_EVENT, mBundleMock);
    }

    @Test
    public void REF_28770_UT_015_onKeyEvent_handlerNotInit() {
        Whitebox.setInternalState(mKeyEventsHandlerInstance, KEY_EVENTS_HANDLER_FIELD_NAME,
                (ExecutorService)null);

        mKeyEventsHandlerInstance.onKeyEvent(EKey.TUNE_SCROLL, 0, EKeyAction.LONG_PRESS);

        verify(mExecutorServiceMock, never()).execute(any());
    }
}
