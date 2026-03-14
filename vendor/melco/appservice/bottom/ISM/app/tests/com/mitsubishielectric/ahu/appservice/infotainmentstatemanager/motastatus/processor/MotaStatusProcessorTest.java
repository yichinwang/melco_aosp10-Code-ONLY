/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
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
public class MotaStatusProcessorTest {
    @Mock private IMotaStatusProcessorListener mMockListener1;

    @Mock private IMotaStatusProcessorListener mMockListener2;

    private List<IMotaStatusProcessorListener> mListeners;

    private MotaStatusProcessor uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        uut = new MotaStatusProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        uut = new MotaStatusProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        uut = new MotaStatusProcessor(null);
    }

    @Test
    public void onESecondAppPopupStatusNotificationError() {
        EMotaUpdateStatus state = EMotaUpdateStatus.AVAILABLE;
        doThrow(new RuntimeException("Error!")).when(mMockListener1).onMotaStatusChanged(state);
        uut.onMotaStatusNotification(state);
        verify(mMockListener1).onMotaStatusChanged(state);
        verify(mMockListener2).onMotaStatusChanged(state);
    }

    @Test
    public void onESecondAppPopupStatusNotification() {
        EMotaUpdateStatus state = EMotaUpdateStatus.NOT_AVAILABLE;
        uut.onMotaStatusNotification(state);
        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppStop() {
        final EMotaUpdateStatus stateAvailable = EMotaUpdateStatus.AVAILABLE;
        final EMotaUpdateStatus stateNotAvailable = EMotaUpdateStatus.NOT_AVAILABLE;

        uut.onMotaStatusNotification(stateAvailable);
        uut.onAppStop();

        verify(mMockListener1).onMotaStatusChanged(stateAvailable);
        verify(mMockListener2).onMotaStatusChanged(stateAvailable);
        verify(mMockListener1).onMotaStatusChanged(stateNotAvailable);
        verify(mMockListener2).onMotaStatusChanged(stateNotAvailable);
    }

    @Test
    public void onAppStart() {
        uut.onAppStart();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppRestart() {
        uut.onAppRestart();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppResume() {
        uut.onAppResume();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }
}
