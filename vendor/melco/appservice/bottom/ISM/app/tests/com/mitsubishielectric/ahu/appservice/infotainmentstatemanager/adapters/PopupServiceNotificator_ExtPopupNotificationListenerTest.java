package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Context;
import android.os.RemoteException;
import android.util.ArrayMap;
import android.widget.RemoteViews;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@PrepareForTest({
    MLog.class,
    PopupServiceNotificator.class,
    PopupManager.class,
    RemoteViews.class,
    ArrayMap.class,
    Context.class
})
public class PopupServiceNotificator_ExtPopupNotificationListenerTest {
    @Mock private PopupManager mPopupManager;

    private PopupServiceNotificator mPopupServiceNotificator;

    private ExtPopupNotificationListener uut;

    private Map<Integer, PopupServiceNotificator.EPopupStatus> mPopups;

    private final int POPUP_ID = 100;

    @Before
    public void setUp() throws IllegalAccessException {
        mockStatic(MLog.class);
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(RemoteViews.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ArrayMap.class));

        mPopupServiceNotificator = new PopupServiceNotificator(mock(Context.class), mPopupManager);
        uut =
                (ExtPopupNotificationListener)
                        Whitebox.getField(
                                        PopupServiceNotificator.class,
                                        "mExtPopupNotificationListener")
                                .get(mPopupServiceNotificator);
        mPopups =
                (Map<Integer, PopupServiceNotificator.EPopupStatus>)
                        Whitebox.getField(PopupServiceNotificator.class, "mPopups")
                                .get(mPopupServiceNotificator);
        mPopups = spy(mPopups);
        Whitebox.setInternalState(mPopupServiceNotificator, "mPopups", mPopups);
    }

    @Test
    public void onListViewGetView() {
        assertNull(uut.onListViewGetView(0, 0, 0));
    }

    @Test
    public void onSeekBarProgressChanged() {
        uut.onSeekBarProgressChanged(0, 0, 0);
    }

    @Test
    public void onStateChanged_cancelPopup() throws RemoteException {
        mPopups.put(POPUP_ID, PopupServiceNotificator.EPopupStatus.PENDING_CANCELLATION);

        when(mPopupManager.cancel(eq(POPUP_ID), anyBoolean())).thenReturn(true);

        // when
        uut.onStateChanged(0, 0, POPUP_ID);

        // then
        verify(mPopups).get(POPUP_ID);
        verify(mPopups).remove(POPUP_ID);
    }

    @Test
    public void onStateChanged_remoteException() throws RemoteException {
        mPopups.put(POPUP_ID, PopupServiceNotificator.EPopupStatus.PENDING_CANCELLATION);

        when(mPopupManager.cancel(anyInt(), anyBoolean())).thenThrow(RemoteException.class);

        // when
        uut.onStateChanged(0, 0, POPUP_ID);

        // then
        verify(mPopups).put(POPUP_ID, PopupServiceNotificator.EPopupStatus.PENDING_CANCELLATION);
        verify(mPopups).get(POPUP_ID);
        verifyNoMoreInteractions(mPopups);
    }

    @Test
    public void onStateChanged_notContainsPopUpId_setPopupStatusDisplaying() {
        // when
        uut.onStateChanged(0, 0, POPUP_ID);

        // then
        verify(mPopups).get(POPUP_ID);
        verify(mPopups).put(POPUP_ID, PopupServiceNotificator.EPopupStatus.DISPLAYING);
        verifyNoMoreInteractions(mPopups);
        verifyZeroInteractions(mPopupManager);
    }

    @Test
    public void onStateChanged_setPopupStatusDisplaying() {
        mPopups.put(POPUP_ID, PopupServiceNotificator.EPopupStatus.REQUESTED);
        // when
        uut.onStateChanged(0, 0, POPUP_ID);

        // then
        verify(mPopups).put(POPUP_ID, PopupServiceNotificator.EPopupStatus.REQUESTED);
        verify(mPopups).get(POPUP_ID);
        verify(mPopups).put(POPUP_ID, PopupServiceNotificator.EPopupStatus.DISPLAYING);
        verifyNoMoreInteractions(mPopups);
        verifyZeroInteractions(mPopupManager);
    }
}
