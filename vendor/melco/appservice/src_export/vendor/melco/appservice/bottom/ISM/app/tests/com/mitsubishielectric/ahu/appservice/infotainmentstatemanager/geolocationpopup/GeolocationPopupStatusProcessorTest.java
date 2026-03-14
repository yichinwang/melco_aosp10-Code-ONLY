/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class GeolocationPopupStatusProcessorTest {
    IGeolocationPopupStatusProcessorListener mListenerMock1 =
            mock(IGeolocationPopupStatusProcessorListener.class);

    IGeolocationPopupStatusProcessorListener mListenerMock2 =
            mock(IGeolocationPopupStatusProcessorListener.class);

    List<IGeolocationPopupStatusProcessorListener> mListeners;
    GeolocationPopupStatusProcessor mGeolocationPopupStatusProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mListeners = new ArrayList<>();
        mListeners.add(mListenerMock1);
        mListeners.add(mListenerMock2);

        mGeolocationPopupStatusProcessor = new GeolocationPopupStatusProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createProcessorWithNullListenerInList() {
        List<IGeolocationPopupStatusProcessorListener> listeners = new ArrayList<>();
        listeners.add(null);
        mGeolocationPopupStatusProcessor = new GeolocationPopupStatusProcessor(listeners);
    }

    @Test
    public void onGeolocationPopupStatusNotificationAfterStatusChanged() {
        EGeolocationPopupStatus newStatus = EGeolocationPopupStatus.SHOW;

        mGeolocationPopupStatusProcessor.onGeolocationPopupStatusNotification(newStatus);

        verify(mListenerMock1, times(1)).onGeolocationPopupStatusChanged(newStatus);
        verify(mListenerMock2, times(1)).onGeolocationPopupStatusChanged(newStatus);
    }

    @Test
    public void onGeolocationPopupStatusNotificationAfterStatusWasNotChanged() {
        EGeolocationPopupStatus newStatus = EGeolocationPopupStatus.HIDE;

        mGeolocationPopupStatusProcessor.onGeolocationPopupStatusNotification(newStatus);

        verifyZeroInteractions(mListenerMock1);
        verifyZeroInteractions(mListenerMock2);
    }

    @Test
    public void onGeolocationPopupStatusNotificationExceptiom() {
        EGeolocationPopupStatus newStatus = EGeolocationPopupStatus.SHOW;

        doThrow(IllegalArgumentException.class)
                .when(mListenerMock1)
                .onGeolocationPopupStatusChanged(newStatus);
        doThrow(IllegalArgumentException.class)
                .when(mListenerMock2)
                .onGeolocationPopupStatusChanged(newStatus);

        mGeolocationPopupStatusProcessor.onGeolocationPopupStatusNotification(newStatus);
    }
}
