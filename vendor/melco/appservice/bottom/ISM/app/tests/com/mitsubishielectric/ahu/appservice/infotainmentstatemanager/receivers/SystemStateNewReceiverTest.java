/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ANR_USER_SYSTEM_MISMATCH;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes.SYSTEM_STATE_INDEX;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_ON;
import static junit.framework.Assert.assertTrue;
import static junit.framework.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateNewNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest({MLog.class, ISystemStateNewNotificationProcessor.class})
public class SystemStateNewReceiverTest {
    private static final int INTERACTION_STATUS_INVALID_DATA_SIZE = 20;
    private static final int USER_ON_OFF_INDEX = 0;
    private static final int SYSTEM_STATE_SLEEP = 0;
    private static final int SYSTEM_STATE_STANDBY = 1;
    private static final int INVALID_VALUE = -1;
    // since there is no mapping for System state 'Unknown',
    // the number of real values received from V-CPU is one less than possible System states number
    private static final int SYSTEM_STATE_VALUES_SIZE = ESystemState.values().length - 1;

    private static final List<ESystemState> USER_ON_SYSTEM_STATES =
            new ArrayList<>(
                    Arrays.asList(ESystemState.FULL, ESystemState.BENCH, ESystemState.TIMED));

    @Mock private ISystemStateNewNotificationProcessor mProcessorMock;

    private SystemStateNewReceiver mReceiver;

    @Before
    public void setUp() {
        mReceiver = new SystemStateNewReceiver(mProcessorMock);
    }

    @Test
    public void checkAllStatesWithUserOff() throws InvalidObjectException {
        PowerMockito.mockStatic(MLog.class);

        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = new byte[INTERACTION_STATUS_DATA_SIZE];

        for (byte i = 0; i < SYSTEM_STATE_VALUES_SIZE; i++) {
            cpuCommand.data[SYSTEM_STATE_INDEX] = i;
            ESystemState systemState = ESystemState.fromInt(i);

            mReceiver.notify(cpuCommand);

            verify(mProcessorMock, times(1)).onSystemStateNewNotification(systemState);
            if (USER_ON_SYSTEM_STATES.contains(systemState)) {
                PowerMockito.verifyStatic(MLog.class);
                MLog.w(ISM_FUNCTION_ID, ANR_USER_SYSTEM_MISMATCH, logMessage(false, systemState));
            } else {
                PowerMockito.verifyZeroInteractions(MLog.class);
            }
        }
    }

    @Test
    public void checkAllStatesWithUserOn() throws InvalidObjectException {
        PowerMockito.mockStatic(MLog.class);

        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        cpuCommand.data[USER_ON_OFF_INDEX] = USER_ON;

        for (byte i = 0; i < SYSTEM_STATE_VALUES_SIZE; i++) {
            cpuCommand.data[SYSTEM_STATE_INDEX] = i;
            ESystemState systemState = ESystemState.fromInt(i);

            mReceiver.notify(cpuCommand);

            verify(mProcessorMock, times(1)).onSystemStateNewNotification(systemState);
            if (!USER_ON_SYSTEM_STATES.contains(systemState)) {
                PowerMockito.verifyStatic(MLog.class);
                MLog.w(ISM_FUNCTION_ID, ANR_USER_SYSTEM_MISMATCH, logMessage(true, systemState));
            } else {
                PowerMockito.verifyZeroInteractions(MLog.class);
            }
        }
    }

    @Test
    public void notificationNormalTest() throws InvalidObjectException {
        CpuCommand cpuCmdSleep = new CpuCommand();
        CpuCommand cpuCmdStandBy = new CpuCommand();

        byte[] sleepCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] standByCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];

        sleepCmdData[SYSTEM_STATE_INDEX] = SYSTEM_STATE_SLEEP;
        standByCmdData[SYSTEM_STATE_INDEX] = SYSTEM_STATE_STANDBY;

        cpuCmdSleep.data = sleepCmdData;

        cpuCmdStandBy.data = standByCmdData;

        mReceiver.notify(cpuCmdSleep);
        mReceiver.notify(cpuCmdSleep);
        mReceiver.notify(cpuCmdStandBy);
        mReceiver.notify(cpuCmdStandBy);
        mReceiver.notify(cpuCmdSleep);

        verify(mProcessorMock, times(3)).onSystemStateNewNotification(ESystemState.SLEEP);
        verify(mProcessorMock, times(2)).onSystemStateNewNotification(ESystemState.STANDBY);
    }

    @Test
    public void notificationInvalidDataTest() throws InvalidObjectException {
        CpuCommand cpuCmdStandBy = new CpuCommand();
        CpuCommand cpuCmdInvalidData = new CpuCommand();
        CpuCommand cpuCmdInvalidDataLen = new CpuCommand();
        CpuCommand cpuCmdNullData = new CpuCommand();

        byte[] standByCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] invalidCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] invalidDataLen = new byte[INTERACTION_STATUS_INVALID_DATA_SIZE];

        standByCmdData[SYSTEM_STATE_INDEX] = SYSTEM_STATE_STANDBY;
        invalidCmdData[SYSTEM_STATE_INDEX] = INVALID_VALUE;

        cpuCmdStandBy.data = standByCmdData;
        cpuCmdInvalidData.data = invalidCmdData;
        cpuCmdInvalidDataLen.data = invalidDataLen;
        cpuCmdNullData.data = null;

        mReceiver.notify(cpuCmdStandBy);
        mReceiver.notify(cpuCmdStandBy);

        try {
            mReceiver.notify(cpuCmdInvalidData);
            fail();
        } catch (Exception e) {
            assertTrue(e instanceof InvalidObjectException);
        }

        try {
            mReceiver.notify(cpuCmdInvalidDataLen);
            fail();
        } catch (Exception e) {
            assertTrue(e instanceof InvalidObjectException);
        }

        try {
            mReceiver.notify(cpuCmdNullData);
            fail();
        } catch (Exception e) {
            assertTrue(e instanceof InvalidObjectException);
        }

        mReceiver.notify(cpuCmdStandBy);

        verify(mProcessorMock, times(3)).onSystemStateNewNotification(ESystemState.STANDBY);
    }

    private String logMessage(Boolean userOn, ESystemState systemState) {
        return "User status: "
                + Boolean.toString(userOn)
                + ", system state: "
                + systemState.toString();
    }
}
