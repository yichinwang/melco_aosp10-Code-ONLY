/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers;

import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_LAYER_NAME;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_SCREEN_NAME;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_STATE;

import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.graphics.Rect;
import android.os.Binder;
import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventNotificationLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter.ITopActivityChangeListener;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.ScreenChangeEventsHandler;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.ScreenChangeEventsHandler.LayerType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;

import org.junit.After;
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
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class, AospAdapter.class, Bundle.class, Rect.class,
        ScreenChangeEventsHandler.class, EventsDispatcher.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter"})
public class ScreenChangeEventsHandlerTest {

    private final String NORMALRVC_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.normalrvc";
    private final String VEHICLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";
    private final String ANY_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.package";
    private final String SHOW_PROJECTION_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.showprojection";
    private final String EXTRA_STATE_ON = "ON";
    private final String EXTRA_STATE_OFF = "OFF";
    private final String EMPTY_STRING = "";

    private static final String PREV_NOTIFIED_TOP_ACTIVITY_FIELD_NAME = "mPrevNotifiedTopActivity";
    private static final String PREV_NOTIFIED_LAYER_TYPE_FIELD_NAME = "mPrevNotifiedLayerType";
    private static final String PACKAGES_LAYER_MAP_FIELD_NAME = "sPackageNameToLayerNameMap";

    private final int ANY_POSITIVE_INT = 3;
    private final int ZERO_INT = 0;
    private final double SHOW_PROJECTION_LIMIT_DISPLAY_SIZE = 8.0d;
    private final double SHOW_PROJECTION_DISPLAY_SIZE = 5.0d;

    @Mock private PopupManager mPopupManagerMock;
    @Mock private AospAdapter mAospAdapterMock;
    @Mock private PopupStatus mPopupStatusMock;
    @Mock private Bundle mBundleMock;
    @Mock private Rect mRectMock;
    @Mock private EventsDispatcher mEventsDispatcherMock;

    @Captor private ArgumentCaptor<IPopupObserver> mIPopupObserverCaptor;
    @Captor private ArgumentCaptor<ITopActivityChangeListener> mITopActivityChangeListenerCaptor;

    private ScreenChangeEventsHandler mScreenChangeEventsHandlerInstance;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(AospAdapter.class);
        mockStatic(MLog.class);
        mockStatic(EventsDispatcher.class);

        when(AospAdapter.getInstance()).thenReturn(mAospAdapterMock);
        when(EventsDispatcher.getInstance()).thenReturn(mEventsDispatcherMock);

        whenNew(Bundle.class).withNoArguments().thenReturn(mBundleMock);

        mScreenChangeEventsHandlerInstance = ScreenChangeEventsHandler.getInstance();
    }

    @After
    public void resetInternalState() {
        setPrevNotifiedValues(EMPTY_STRING, null);
    }

    private void setPrevNotifiedValues(String topActivity, LayerType layerType) {
        Whitebox.setInternalState(mScreenChangeEventsHandlerInstance,
                PREV_NOTIFIED_TOP_ACTIVITY_FIELD_NAME, topActivity);
        Whitebox.setInternalState(mScreenChangeEventsHandlerInstance,
                PREV_NOTIFIED_LAYER_TYPE_FIELD_NAME, layerType);
    }

    private ITopActivityChangeListener captureITopActivityChangeListener() {
        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);

        verify(mAospAdapterMock).startActivityStackListener(
                mITopActivityChangeListenerCaptor.capture());
        return mITopActivityChangeListenerCaptor.getValue();
    }

    @Test
    public void REF_28751_UT_001_getInstance() {
        assertNotNull(ScreenChangeEventsHandler.getInstance());
    }

    @Test
    public void REF_28751_UT_002_initialize() throws Exception {
        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);

        verify(mPopupManagerMock).addObserver(any());
    }

    @Test
    public void REF_28751_UT_003_initialize_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mPopupManagerMock).addObserver(any());

        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);

        verifyStatic(MLog.class);
        MLog.e(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION), anyString());
    }

    @Test
    public void REF_28751_UT_004_initialize_popupManagerNull() throws Exception {
        mScreenChangeEventsHandlerInstance.initialize(null);

        verify(mPopupManagerMock, never()).addObserver(any());
    }

    @Test
    public void REF_28751_UT_005_terminate() throws Exception {
        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);
        mScreenChangeEventsHandlerInstance.terminate();

        verify(mPopupManagerMock).removeObserver(any());
    }

    @Test
    public void REF_28751_UT_006_terminate_throwRemoteException() throws Exception {
        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);
        doThrow(RemoteException.class).when(mPopupManagerMock).removeObserver(any());

        mScreenChangeEventsHandlerInstance.terminate();

        verifyStatic(MLog.class);
        MLog.w(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION), anyString());
    }

    @Test
    public void REF_28751_UT_007_terminate_notInit() throws Exception {
        mScreenChangeEventsHandlerInstance.terminate();

        verify(mPopupManagerMock, never()).removeObserver(any());
    }

    private void verifySendEvent(int numPutScreenName, String screenName, String layerName,
            String extraState) {
        verify(mBundleMock, times(numPutScreenName)).putString(EXTRA_SCREEN_NAME, screenName);
        verify(mBundleMock).putString(EXTRA_LAYER_NAME, layerName);
        verify(mBundleMock).putString(EXTRA_STATE, extraState);
    }

    @Test
    public void REF_28751_UT_008_onChangeTest_stateON() throws Exception {
        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);

        verify(mPopupManagerMock).addObserver(mIPopupObserverCaptor.capture());
        IPopupObserver callback = mIPopupObserverCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(VEHICLE_PACKAGE_NAME);
        when(mPopupStatusMock.getRect()).thenReturn(mRectMock);
        when(mRectMock.height()).thenReturn(ANY_POSITIVE_INT);
        when(mRectMock.width()).thenReturn(ANY_POSITIVE_INT);

        callback.onChange(mPopupStatusMock);
        verifySendEvent(1, VEHICLE_PACKAGE_NAME, LayerType.POPUPS.name(), EXTRA_STATE_ON);
    }

    @Test
    public void REF_28751_UT_009_onChangeTest_stateOFF() throws Exception {
        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);

        verify(mPopupManagerMock).addObserver(mIPopupObserverCaptor.capture());
        IPopupObserver callback = mIPopupObserverCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(NORMALRVC_PACKAGE_NAME);
        when(mPopupStatusMock.getRect()).thenReturn(mRectMock);
        when(mRectMock.height()).thenReturn(ZERO_INT);

        callback.onChange(mPopupStatusMock);
        verifySendEvent(1, NORMALRVC_PACKAGE_NAME, LayerType.POPUPS.name(), EXTRA_STATE_OFF);
    }

    @Test
    public void REF_28751_UT_010_onChangeTest_stateOFF_getRectNull() throws Exception {
        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);

        verify(mPopupManagerMock).addObserver(mIPopupObserverCaptor.capture());
        IPopupObserver callback = mIPopupObserverCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(NORMALRVC_PACKAGE_NAME);
        when(mPopupStatusMock.getRect()).thenReturn(null);

        callback.onChange(mPopupStatusMock);
        verifySendEvent(1, NORMALRVC_PACKAGE_NAME, LayerType.POPUPS.name(), EXTRA_STATE_OFF);
    }

    @Test
    public void REF_28751_UT_011_onChangeTest_stateOFF_topActivityPackageNameNull()
            throws Exception {
        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);

        verify(mPopupManagerMock).addObserver(mIPopupObserverCaptor.capture());
        IPopupObserver callback = mIPopupObserverCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(EMPTY_STRING);
        when(mPopupStatusMock.getRect()).thenReturn(mRectMock);
        when(mRectMock.height()).thenReturn(ANY_POSITIVE_INT);
        when(mRectMock.width()).thenReturn(ZERO_INT);

        callback.onChange(mPopupStatusMock);
        verifySendEvent(1, null, LayerType.POPUPS.name(), EXTRA_STATE_OFF);
    }

    @Test
    public void REF_28751_UT_012_onChangeTest_stateOFF_popupStatusNull()
            throws Exception {
        mScreenChangeEventsHandlerInstance.initialize(mPopupManagerMock);

        verify(mPopupManagerMock).addObserver(mIPopupObserverCaptor.capture());
        IPopupObserver callback = mIPopupObserverCaptor.getValue();

        when(mAospAdapterMock.getTopActivityPackageName()).thenReturn(EMPTY_STRING);

        callback.onChange(null);
        verifySendEvent(1, null, LayerType.POPUPS.name(), EXTRA_STATE_OFF);
    }

    @Test
    public void REF_28751_UT_013_onTopActivityChanged_volatileLayerType_middle() {
        ITopActivityChangeListener callback = captureITopActivityChangeListener();

        when(mAospAdapterMock.getPhysicalDisplaySize()).thenReturn(
                SHOW_PROJECTION_LIMIT_DISPLAY_SIZE);

        callback.onTopActivityChanged(SHOW_PROJECTION_PACKAGE_NAME);
        verifySendEvent(1, SHOW_PROJECTION_PACKAGE_NAME, LayerType.MIDDLE.name(), EXTRA_STATE_ON);
    }

    @Test
    public void REF_28751_UT_014_onTopActivityChanged_volatileLayerType_global() {
        ITopActivityChangeListener callback = captureITopActivityChangeListener();

        when(mAospAdapterMock.getPhysicalDisplaySize()).thenReturn(SHOW_PROJECTION_DISPLAY_SIZE);

        callback.onTopActivityChanged(SHOW_PROJECTION_PACKAGE_NAME);
        verifySendEvent(0, SHOW_PROJECTION_PACKAGE_NAME, LayerType.GLOBAL.name(), EXTRA_STATE_ON);
    }

    @Test
    public void REF_28751_UT_015_onTopActivityChanged_middleLayerType() {
        ITopActivityChangeListener callback = captureITopActivityChangeListener();

        callback.onTopActivityChanged(VEHICLE_PACKAGE_NAME);
        verifySendEvent(1, VEHICLE_PACKAGE_NAME, LayerType.MIDDLE.name(), EXTRA_STATE_ON);
    }

    @Test
    public void REF_28751_UT_016_onTopActivityChanged_otherPackage() {
        setPrevNotifiedValues(VEHICLE_PACKAGE_NAME, LayerType.MIDDLE);

        ITopActivityChangeListener callback = captureITopActivityChangeListener();

        callback.onTopActivityChanged(ANY_PACKAGE_NAME);
        verifySendEvent(1, VEHICLE_PACKAGE_NAME, LayerType.MIDDLE.name(), EXTRA_STATE_OFF);

        // coverage when previously notified top activity is empty
        callback.onTopActivityChanged(ANY_PACKAGE_NAME);
        verifyStatic(MLog.class);
        MLog.w(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_SCREEN_EVENT_UNKNOWN_PACKAGENAME, ANY_PACKAGE_NAME);
    }

    @Test
    public void REF_28751_UT_017_onTopActivityChanged_volatileOther() {
        setPrevNotifiedValues(VEHICLE_PACKAGE_NAME, LayerType.MIDDLE);

        ITopActivityChangeListener callback = captureITopActivityChangeListener();

        Map<String, LayerType> packages = Whitebox.getInternalState(
                ScreenChangeEventsHandler.class, PACKAGES_LAYER_MAP_FIELD_NAME);
        packages.put(ANY_PACKAGE_NAME, LayerType.VOLATILE);

        callback.onTopActivityChanged(ANY_PACKAGE_NAME);
        verify(mEventsDispatcherMock, never()).
                sendBroadcast(eq(FirmwareEventsManager.SCREEN_EVENT), any());

        packages.remove(ANY_PACKAGE_NAME);
    }
}
