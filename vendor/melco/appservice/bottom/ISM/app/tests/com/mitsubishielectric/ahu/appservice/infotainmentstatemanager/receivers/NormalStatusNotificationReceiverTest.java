/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason.DisplayTemperature1;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason.HUTemperature;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason.LoadShedMode;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason.OverVoltage1;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason.OverVoltage2;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason.UnderVoltage1;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason.UnderVoltage2;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason.Unknown;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.ABNORMAL_STATUS_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DISPLAY_TEMPERATURE1;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DISPLAY_TEMPERATURE2;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.HU_TEMPERATURE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.LOAD_SHED_MODE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.OVER_VOLTAGE1;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.OVER_VOLTAGE2;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.UNDER_VOLTAGE1;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.UNDER_VOLTAGE2;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAbnormalStatusNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class NormalStatusNotificationReceiverTest {
    @Mock private IAbnormalStatusNotificationProcessor mProcessorMock;

    private NormalStatusNotificationReceiver uut;

    @Before
    public void setUp() {
        uut = new NormalStatusNotificationReceiver(mProcessorMock);
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyEAbnormalStatusReasonInvalidData() throws InvalidObjectException {
        CpuCommand givenCpuCommandInvalid = new CpuCommand(0, 0, new byte[] {127});

        uut.notify(givenCpuCommandInvalid);
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyEAbnormalStatusReasonNullData() throws InvalidObjectException {
        CpuCommand givenCpuCommandInvalid = new CpuCommand(0, 0, null);

        uut.notify(givenCpuCommandInvalid);
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyEAbnormalStatusReasonInvalidDataSize() throws InvalidObjectException {
        CpuCommand givenCpuCommandInvalid = new CpuCommand(0, 0, new byte[999]);

        uut.notify(givenCpuCommandInvalid);
    }

    @Test
    public void notifyEAbnormalStatusReasonUnderVoltage1() throws InvalidObjectException {
        CpuCommand givenCpuCommandUnderVoltage1;
        givenCpuCommandUnderVoltage1 = new CpuCommand(0, 0, new byte[] {UNDER_VOLTAGE1});

        uut.notify(givenCpuCommandUnderVoltage1);

        verify(mProcessorMock, times(1)).onAbnormalStatus(ABNORMAL_STATUS_OFF, UnderVoltage1);
    }

    @Test
    public void notifyEAbnormalStatusReasonUnderVoltage2() throws InvalidObjectException {
        CpuCommand givenCpuCommandUnderVoltage2;
        givenCpuCommandUnderVoltage2 = new CpuCommand(0, 0, new byte[] {UNDER_VOLTAGE2});

        uut.notify(givenCpuCommandUnderVoltage2);

        verify(mProcessorMock, times(1)).onAbnormalStatus(ABNORMAL_STATUS_OFF, UnderVoltage2);
    }

    @Test
    public void notifyEAbnormalStatusReasonOverVoltage1() throws InvalidObjectException {
        CpuCommand givenCpuCommandOverVoltage1;
        givenCpuCommandOverVoltage1 = new CpuCommand(0, 0, new byte[] {OVER_VOLTAGE1});

        uut.notify(givenCpuCommandOverVoltage1);

        verify(mProcessorMock, times(1)).onAbnormalStatus(ABNORMAL_STATUS_OFF, OverVoltage1);
    }

    @Test
    public void notifyEAbnormalStatusReasonOverVoltage2() throws InvalidObjectException {
        CpuCommand givenCpuCommandOverVoltage2;
        givenCpuCommandOverVoltage2 = new CpuCommand(0, 0, new byte[] {OVER_VOLTAGE2});

        uut.notify(givenCpuCommandOverVoltage2);

        verify(mProcessorMock, times(1)).onAbnormalStatus(ABNORMAL_STATUS_OFF, OverVoltage2);
    }

    @Test
    public void notifyEAbnormalStatusReasonHUTemperature() throws InvalidObjectException {
        CpuCommand givenCpuCommandHUTemperature;
        givenCpuCommandHUTemperature = new CpuCommand(0, 0, new byte[] {HU_TEMPERATURE});

        uut.notify(givenCpuCommandHUTemperature);

        verify(mProcessorMock, times(1)).onAbnormalStatus(ABNORMAL_STATUS_OFF, HUTemperature);
    }

    @Test
    public void notifyEAbnormalStatusReasonDisplayTemperature1() throws InvalidObjectException {
        CpuCommand givenCpuCommandDisplayTemperature1;
        givenCpuCommandDisplayTemperature1 =
                new CpuCommand(0, 0, new byte[] {DISPLAY_TEMPERATURE1});

        uut.notify(givenCpuCommandDisplayTemperature1);

        verify(mProcessorMock, times(1)).onAbnormalStatus(ABNORMAL_STATUS_OFF, DisplayTemperature1);
    }

    @Test
    public void notifyEAbnormalStatusReasonDisplayTemperature2() throws InvalidObjectException {
        CpuCommand givenCpuCommandDisplayTemperature2;
        givenCpuCommandDisplayTemperature2 =
                new CpuCommand(0, 0, new byte[] {DISPLAY_TEMPERATURE2});

        uut.notify(givenCpuCommandDisplayTemperature2);

        verify(mProcessorMock, times(1)).onAbnormalStatus(ABNORMAL_STATUS_OFF, Unknown);
    }

    @Test
    public void notifyEAbnormalStatusReasonLoadShedMode() throws InvalidObjectException {
        CpuCommand givenCpuCommandLoadShedMode;
        givenCpuCommandLoadShedMode = new CpuCommand(0, 0, new byte[] {LOAD_SHED_MODE});

        uut.notify(givenCpuCommandLoadShedMode);

        verify(mProcessorMock, times(1)).onAbnormalStatus(ABNORMAL_STATUS_OFF, LoadShedMode);
    }
}
