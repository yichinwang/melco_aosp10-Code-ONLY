/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SecondAppPopupStatusProcessorTest {
    @Mock private ISecondAppPopupStatusProcessorListener mMockListener1;

    @Mock private ISecondAppPopupStatusProcessorListener mMockListener2;

    private List<ISecondAppPopupStatusProcessorListener> mListeners;

    private SecondAppPopupStatusProcessor mSecondAppPopupStatusProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mSecondAppPopupStatusProcessor = new SecondAppPopupStatusProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mSecondAppPopupStatusProcessor = new SecondAppPopupStatusProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mSecondAppPopupStatusProcessor = new SecondAppPopupStatusProcessor(null);
    }

    @Test
    public void onESecondAppPopupStatusNotificationError() {
        ESecondAppPopupStatus state = ESecondAppPopupStatus.DISPLAY;
        doThrow(new RuntimeException("Error!"))
                .when(mMockListener1)
                .onSecondAppPopupStatusChanged(state);
        mSecondAppPopupStatusProcessor.onSecondAppPopupStatusNotification(state);
        verify(mMockListener1, times(1)).onSecondAppPopupStatusChanged(state);
        verify(mMockListener2, times(1)).onSecondAppPopupStatusChanged(state);
    }

    @Test
    public void onESecondAppPopupStatusNotification() {
        ESecondAppPopupStatus state = ESecondAppPopupStatus.PENDING;
        mSecondAppPopupStatusProcessor.onSecondAppPopupStatusNotification(state);
        verify(mMockListener1, times(1)).onSecondAppPopupStatusChanged(state);
        verify(mMockListener2, times(1)).onSecondAppPopupStatusChanged(state);
    }

    @Test
    public void onESecondAppPopupStatusInactiveNotification() {
        ESecondAppPopupStatus state = ESecondAppPopupStatus.INACTIVE;
        mSecondAppPopupStatusProcessor.onSecondAppPopupStatusNotification(state);
        verify(mMockListener1, times(0)).onSecondAppPopupStatusChanged(state);
        verify(mMockListener2, times(0)).onSecondAppPopupStatusChanged(state);
    }

    @Test
    public void onAppStop() {
        final ESecondAppPopupStatus statusDisplay = ESecondAppPopupStatus.DISPLAY;
        final ESecondAppPopupStatus statusInactive = ESecondAppPopupStatus.INACTIVE;

        mSecondAppPopupStatusProcessor.onSecondAppPopupStatusNotification(statusDisplay);
        mSecondAppPopupStatusProcessor.onAppStop();

        verify(mMockListener1).onSecondAppPopupStatusChanged(statusDisplay);
        verify(mMockListener2).onSecondAppPopupStatusChanged(statusDisplay);
        verify(mMockListener1).onSecondAppPopupStatusChanged(statusInactive);
        verify(mMockListener2).onSecondAppPopupStatusChanged(statusInactive);
    }

    @Test
    public void onAppStart() {
        mSecondAppPopupStatusProcessor.onAppStart();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppRestart() {
        mSecondAppPopupStatusProcessor.onAppRestart();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppResume() {
        mSecondAppPopupStatusProcessor.onAppResume();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }
}
