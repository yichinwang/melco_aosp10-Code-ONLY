/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.Const.EMERGENCY_POPUP_SHOW_PRIORITY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.Const.SPLASH_POPUP_SHOW_PRIORITY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.Const.STARTUP_POPUP_SHOW_PRIORITY;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyNoMoreInteractions;

import android.content.Context;
import android.os.RemoteException;
import android.util.ArrayMap;
import android.widget.RemoteViews;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    RemoteViews.class,
    Context.class,
    ArrayMap.class,
    MLog.class,
    PopupServiceNotificator.class
})
public class PopupServiceNotificatorTest {
    private ExtPopupNotificationListener mExtPopupNotificationListenerMock;

    private ExtPopupReqInfo mRestrictionPopupReqInfoMock;

    private PopupManager mPopupManagerMock;

    private PopupServiceNotificator mPopupServiceNotificator;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(RemoteViews.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ArrayMap.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ISMLogMsg.class));

        mExtPopupNotificationListenerMock = mock(ExtPopupNotificationListener.class);
        mRestrictionPopupReqInfoMock = mock(ExtPopupReqInfo.class);
        mPopupManagerMock = mock(PopupManager.class);
        Context mContextMock = mock(Context.class);

        mPopupServiceNotificator = new PopupServiceNotificator(mContextMock, mPopupManagerMock);

        Whitebox.setInternalState(
                mPopupServiceNotificator, "mRestrictionPopupReqInfo", mRestrictionPopupReqInfoMock);
        Whitebox.setInternalState(
                mPopupServiceNotificator,
                "mExtPopupNotificationListener",
                mExtPopupNotificationListenerMock);
    }

    @Test
    public void onStateChangedCameraRear() throws RemoteException {
        mPopupServiceNotificator.onStateChanged(EISState.CameraRear);
        verify(mRestrictionPopupReqInfoMock).setShowPriority(PopupConstants.SHOW_PRIORITY_MAX);
        verify(mPopupManagerMock)
                .show(mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock);
    }

    @Test
    public void onStateChangedSplash() throws RemoteException {
        mPopupServiceNotificator.onStateChanged(EISState.Splash);
        verify(mRestrictionPopupReqInfoMock).setShowPriority(SPLASH_POPUP_SHOW_PRIORITY);
        verify(mPopupManagerMock)
                .show(mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock);
    }

    @Test
    public void onStateChangedEmergency() throws RemoteException {
        mPopupServiceNotificator.onStateChanged(EISState.Emergency);
        verify(mRestrictionPopupReqInfoMock).setShowPriority(EMERGENCY_POPUP_SHOW_PRIORITY);
        verify(mPopupManagerMock)
                .show(mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock);
    }

    @Test
    public void onStateChangedVcpuUpdate() {
        mPopupServiceNotificator.onStateChanged(EISState.VcpuUpdate);
        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mExtPopupNotificationListenerMock);
        verifyZeroInteractions(mPopupManagerMock);
    }

    @Test
    public void onStateChangedOtaLock() {
        mPopupServiceNotificator.onStateChanged(EISState.OtaLock);
        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mExtPopupNotificationListenerMock);
        verifyZeroInteractions(mPopupManagerMock);
    }

    @Test
    public void onStateChangedMMI_OFF() {
        mPopupServiceNotificator.onStateChanged(EISState.MMI_OFF);
        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mExtPopupNotificationListenerMock);
        verifyZeroInteractions(mPopupManagerMock);
    }

    @Test
    public void onStateChangedLoadShed() {
        mPopupServiceNotificator.onStateChanged(EISState.LoadShed);
        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mExtPopupNotificationListenerMock);
        verifyZeroInteractions(mPopupManagerMock);
    }

    @Test
    public void onStateChangedAbnormal() {
        mPopupServiceNotificator.onStateChanged(EISState.Abnormal);
        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mExtPopupNotificationListenerMock);
        verifyZeroInteractions(mPopupManagerMock);
    }

    @Test
    public void onStateChangedScreenOff() {
        mPopupServiceNotificator.onStateChanged(EISState.ScreenOff);
        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mExtPopupNotificationListenerMock);
        verifyZeroInteractions(mPopupManagerMock);
    }

    @Test
    public void onStateChangedAntiTheft() {
        mPopupServiceNotificator.onStateChanged(EISState.AntiTheft);
        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mExtPopupNotificationListenerMock);
        verifyZeroInteractions(mPopupManagerMock);
    }

    @Test
    public void onStateChangedDefault() {
        mPopupServiceNotificator.onStateChanged(EISState.Default);
        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mExtPopupNotificationListenerMock);
        verifyZeroInteractions(mPopupManagerMock);
    }

    @Test(expected = IllegalStateException.class)
    public void onStateChangedUnknown() {
        mPopupServiceNotificator.onStateChanged(EISState.Unknown);
        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mExtPopupNotificationListenerMock);
        verifyZeroInteractions(mPopupManagerMock);
    }

    @Test
    public void onStateChanged_exceptionThrowable() throws RemoteException {
        given(mPopupManagerMock.show(any(), any()))
                .willAnswer(
                        invocation -> {
                            throw new Throwable("Message");
                        });

        // when
        mPopupServiceNotificator.onStateChanged(EISState.CameraRear);
    }

    @Test
    public void cancelPreviousPopupRemoteException()
            throws RemoteException, IllegalAccessException {
        final int popupReceiptNumber = 0;
        doThrow(new RemoteException()).when(mPopupManagerMock).cancel(popupReceiptNumber, false);
        Whitebox.setInternalState(
                mPopupServiceNotificator, "mRestrictionPopupReceiptNumber", popupReceiptNumber);

        Field field = Whitebox.getField(PopupServiceNotificator.class, "mPopups");
        Map<Integer, PopupServiceNotificator.EPopupStatus> popups =
                (Map<Integer, PopupServiceNotificator.EPopupStatus>)
                        field.get(mPopupServiceNotificator);
        popups.put(popupReceiptNumber, PopupServiceNotificator.EPopupStatus.DISPLAYING);

        mPopupServiceNotificator.onStateChanged(EISState.Default);
        verify(mPopupManagerMock).cancel(0, false);
    }

    @Test
    public void cancelPreviousPopupRequestResultSuccess()
            throws RemoteException, IllegalAccessException {
        final int popupReceiptNumber = 0;
        Whitebox.setInternalState(
                mPopupServiceNotificator, "mRestrictionPopupReceiptNumber", popupReceiptNumber);
        when(mPopupManagerMock.cancel(popupReceiptNumber, false)).thenReturn(true);

        Field field = Whitebox.getField(PopupServiceNotificator.class, "mPopups");
        Map<Integer, PopupServiceNotificator.EPopupStatus> popups =
                (Map<Integer, PopupServiceNotificator.EPopupStatus>)
                        field.get(mPopupServiceNotificator);
        popups.put(popupReceiptNumber, PopupServiceNotificator.EPopupStatus.DISPLAYING);

        mPopupServiceNotificator.onStateChanged(EISState.Default);
        verify(mPopupManagerMock).cancel(0, false);
        assertNull(popups.get(popupReceiptNumber));
    }

    @Test
    public void cancelPreviousPopupRequestResultFailed()
            throws RemoteException, IllegalAccessException {
        final int popupReceiptNumber = 0;
        Whitebox.setInternalState(
                mPopupServiceNotificator, "mRestrictionPopupReceiptNumber", popupReceiptNumber);
        when(mPopupManagerMock.cancel(popupReceiptNumber, false)).thenReturn(false);

        Field field = Whitebox.getField(PopupServiceNotificator.class, "mPopups");
        Map<Integer, PopupServiceNotificator.EPopupStatus> popups =
                (Map<Integer, PopupServiceNotificator.EPopupStatus>)
                        field.get(mPopupServiceNotificator);
        popups.put(popupReceiptNumber, PopupServiceNotificator.EPopupStatus.DISPLAYING);

        mPopupServiceNotificator.onStateChanged(EISState.Default);
        verify(mPopupManagerMock).cancel(0, false);
        assertEquals(
                popups.get(popupReceiptNumber), PopupServiceNotificator.EPopupStatus.DISPLAYING);
    }

    @Test
    public void cancelPreviousPopupIsDelayed() throws RemoteException {
        when(mPopupManagerMock.show(
                        mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock))
                .thenReturn(0);
        mPopupServiceNotificator.onStateChanged(EISState.Splash);
        mPopupServiceNotificator.onStateChanged(EISState.Default);
        verify(mPopupManagerMock)
                .show(mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock);
        verify(mPopupManagerMock, times(0)).cancel(0, false);
    }

    @Test
    public void cancelPreviousPopupReceiptNumberNotFound() throws RemoteException {
        final int popupReceiptNumber = 0;
        Whitebox.setInternalState(
                mPopupServiceNotificator, "mRestrictionPopupReceiptNumber", popupReceiptNumber);

        mPopupServiceNotificator.onStateChanged(EISState.Splash);
        verify(mPopupManagerMock, times(0)).cancel(popupReceiptNumber, false);
    }

    @Test
    public void enableNewPopupRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mPopupManagerMock)
                .show(mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock);
        mPopupServiceNotificator.onStateChanged(EISState.CameraRear);
        verify(mRestrictionPopupReqInfoMock).setShowPriority(PopupConstants.SHOW_PRIORITY_MAX);
        verify(mPopupManagerMock)
                .show(mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock);
    }

    @Test
    public void enableNewPopup() throws RemoteException, IllegalAccessException {
        when(mPopupManagerMock.show(
                        mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock))
                .thenReturn(0);

        Field field = Whitebox.getField(PopupServiceNotificator.class, "mPopups");
        Map<Integer, PopupServiceNotificator.EPopupStatus> popups =
                (Map<Integer, PopupServiceNotificator.EPopupStatus>)
                        field.get(mPopupServiceNotificator);

        mPopupServiceNotificator.onStateChanged(EISState.CameraRear);
        verify(mRestrictionPopupReqInfoMock).setShowPriority(PopupConstants.SHOW_PRIORITY_MAX);
        verify(mPopupManagerMock)
                .show(mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock);
        assertEquals(popups.get(0), PopupServiceNotificator.EPopupStatus.REQUESTED);
    }

    @Test
    public void showPopupReturnsAlreadyExistingNumber()
            throws RemoteException, IllegalAccessException {
        when(mPopupManagerMock.show(
                        mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock))
                .thenReturn(0);

        Field field = Whitebox.getField(PopupServiceNotificator.class, "mPopups");
        Map<Integer, PopupServiceNotificator.EPopupStatus> popups =
                (Map<Integer, PopupServiceNotificator.EPopupStatus>)
                        field.get(mPopupServiceNotificator);
        popups.put(0, PopupServiceNotificator.EPopupStatus.DISPLAYING);

        mPopupServiceNotificator.onStateChanged(EISState.CameraRear);
        verify(mRestrictionPopupReqInfoMock).setShowPriority(PopupConstants.SHOW_PRIORITY_MAX);
        verify(mPopupManagerMock)
                .show(mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock);
        assertEquals(popups.get(0), PopupServiceNotificator.EPopupStatus.DISPLAYING);
    }

    @Test
    public void onStateChangedSplashDuringStartupPopupRestriction() throws RemoteException {
        mPopupServiceNotificator.onPopupRestrictionStatusChanged(true);
        mPopupServiceNotificator.onStateChanged(EISState.CameraRear);
        verify(mRestrictionPopupReqInfoMock).setShowPriority(STARTUP_POPUP_SHOW_PRIORITY);
        verify(mPopupManagerMock)
                .show(mRestrictionPopupReqInfoMock, mExtPopupNotificationListenerMock);
        verifyNoMoreInteractions(mRestrictionPopupReqInfoMock);
        verifyNoMoreInteractions(mPopupManagerMock);
    }

    @Test
    public void onStateChangedSplashDuringStartupPopupRestrictionFalse() {
        mPopupServiceNotificator.onPopupRestrictionStatusChanged(false);

        verifyZeroInteractions(mRestrictionPopupReqInfoMock);
        verifyZeroInteractions(mPopupManagerMock);
    }
}
