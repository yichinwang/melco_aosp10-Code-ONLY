/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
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
public class ECallErrorStatusProcessorTest {
    private ECallErrorStatusProcessor mECallErrorStatusProcessor;
    private List<IECallErrorStatusProcessorListener> mListeners;

    @Mock private IECallErrorStatusProcessorListener mMockListener;

    @Before
    public void createECallErrorStatusProcessor() {
        mockStatic(MLog.class);
        mListeners = new ArrayList<>();
        mListeners.add(mMockListener);

        mECallErrorStatusProcessor = new ECallErrorStatusProcessor(mListeners);
    }

    /**
     * Verifies that the IllegalArgumentException can be thrown when the list of listeners contain
     * the null object
     */
    @Test(expected = IllegalArgumentException.class)
    public void constructorTestIllegalArgumentException() {
        mListeners.add(null);
        mECallErrorStatusProcessor = new ECallErrorStatusProcessor(mListeners);
    }

    /**
     * Verifies that the function onECallErrorStatusChanged() of the interface
     * IECallErrorStatusProcessorListener will not be called if the same status received.
     */
    @Test
    public void onECallErrorStatusChangedNoCallTest() {
        EECallErrorStatus status = EECallErrorStatus.OFF;
        mECallErrorStatusProcessor.onECallErrorStatusNotification(status);
        verify(mMockListener, times(0)).onECallErrorStatusChanged(status);
    }

    /**
     * Verifies that the function onECallErrorStatusChanged() of the interface
     * IECallErrorStatusProcessorListener will be called if different status received.
     */
    @Test
    public void onECallErrorStatusChangedCallTest() {
        EECallErrorStatus status = EECallErrorStatus.ON;
        mECallErrorStatusProcessor.onECallErrorStatusNotification(status);
        verify(mMockListener, times(1)).onECallErrorStatusChanged(status);
    }

    /**
     * Verifies that the function onECallErrorStatusChanged() of the interface
     * IECallErrorStatusProcessorListener will throw an IndexOutOfBoundsException
     */
    @Test
    public void onECallErrorStatusNotificationException() {
        doThrow(new IndexOutOfBoundsException())
                .when(mMockListener)
                .onECallErrorStatusChanged(any());

        EECallErrorStatus status = EECallErrorStatus.ON;
        mECallErrorStatusProcessor.onECallErrorStatusNotification(status);
        verify(mMockListener).onECallErrorStatusChanged(EECallErrorStatus.ON);
    }

    @Test
    public void resetECallErrorStatusInAppStop() {
        EECallErrorStatus status = EECallErrorStatus.ON;
        mECallErrorStatusProcessor.onECallErrorStatusNotification(status);
        mECallErrorStatusProcessor.onAppStop();
        verify(mMockListener).onECallErrorStatusChanged(EECallErrorStatus.ON);
        verify(mMockListener).onECallErrorStatusChanged(EECallErrorStatus.OFF);
    }

    @Test
    public void doNotUpdateECallErrorStatusInAppStart() {
        EECallErrorStatus status = EECallErrorStatus.ON;
        mECallErrorStatusProcessor.onECallErrorStatusNotification(status);
        mECallErrorStatusProcessor.onAppStart();
        verify(mMockListener).onECallErrorStatusChanged(EECallErrorStatus.ON);
        verifyNoMoreInteractions(mMockListener);
    }

    @Test
    public void doNotUpdateECallErrorStatusInAppRestart() {
        EECallErrorStatus status = EECallErrorStatus.ON;
        mECallErrorStatusProcessor.onECallErrorStatusNotification(status);
        mECallErrorStatusProcessor.onAppRestart();
        verify(mMockListener).onECallErrorStatusChanged(EECallErrorStatus.ON);
        verifyNoMoreInteractions(mMockListener);
    }

    @Test
    public void doNotUpdateECallErrorStatusInAppResume() {
        EECallErrorStatus status = EECallErrorStatus.ON;
        mECallErrorStatusProcessor.onECallErrorStatusNotification(status);
        mECallErrorStatusProcessor.onAppResume();
        verify(mMockListener).onECallErrorStatusChanged(EECallErrorStatus.ON);
        verifyNoMoreInteractions(mMockListener);
    }
}
