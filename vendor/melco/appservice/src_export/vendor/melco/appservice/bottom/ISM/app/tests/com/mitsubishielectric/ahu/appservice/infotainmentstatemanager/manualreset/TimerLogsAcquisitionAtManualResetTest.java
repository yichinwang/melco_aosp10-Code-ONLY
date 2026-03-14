/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.manualreset;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.ILogSnapshotWriter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent.EPowerKeyOnPressEvent;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Timer;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.fw.common.MLog",
})
@PrepareForTest({
    TimerLogsAcquisitionAtManualReset.class,
    TimerTaskLogAcquisition.class,
    MLog.class
})
public class TimerLogsAcquisitionAtManualResetTest {
    @Mock private TimerTaskLogAcquisition mTimerTaskLogAcquisitionMock;

    @Mock private Timer mTimerMock;

    private TimerLogsAcquisitionAtManualReset mTimer;

    @Before
    public void setUp() throws Exception {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));

        mTimer = new TimerLogsAcquisitionAtManualReset(mock(ILogSnapshotWriter.class));

        Whitebox.setInternalState(mTimer, "mTimer", mTimerMock);

        whenNew(Timer.class).withNoArguments().thenReturn(mTimerMock);
        whenNew(TimerTaskLogAcquisition.class)
                .withAnyArguments()
                .thenReturn(mTimerTaskLogAcquisitionMock);
    }

    @Test
    public void startTimer() {
        mTimer.onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);

        verify(mTimerMock).schedule(any(TimerTaskLogAcquisition.class), anyLong());
        verifyZeroInteractions(mTimerTaskLogAcquisitionMock);
    }

    @Test
    public void resetTimerFailedTaskIsCanceled() {
        when(mTimerTaskLogAcquisitionMock.isTaskFinished()).thenReturn(true);

        mTimer.onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
        mTimer.onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
        mTimer.onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);

        verify(mTimerMock).schedule(any(TimerTaskLogAcquisition.class), anyLong());
        verify(mTimerTaskLogAcquisitionMock, times(0)).cancel();
        verify(mTimerMock, times(0)).purge();
    }

    @Test
    public void resetTimerFailedTaskIsFinished() {
        when(mTimerTaskLogAcquisitionMock.isTaskFinished()).thenReturn(true);

        mTimer.onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
        mTimer.onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);

        verify(mTimerMock).schedule(any(TimerTaskLogAcquisition.class), anyLong());
        verify(mTimerTaskLogAcquisitionMock, times(0)).cancel();
        verify(mTimerMock, times(0)).purge();
    }

    @Test
    public void resetTimerFailedTaskIsNull() {
        mTimer.onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);

        verify(mTimerTaskLogAcquisitionMock, times(0)).cancel();
        verify(mTimerMock, times(0)).purge();
    }

    @Test
    public void resetTimerSuccessfully() {
        when(mTimerTaskLogAcquisitionMock.isTaskFinished()).thenReturn(false);

        mTimer.onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
        mTimer.onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);

        verify(mTimerMock).schedule(any(TimerTaskLogAcquisition.class), anyLong());
        verify(mTimerTaskLogAcquisitionMock).cancel();
        verify(mTimerMock).purge();
    }
}
