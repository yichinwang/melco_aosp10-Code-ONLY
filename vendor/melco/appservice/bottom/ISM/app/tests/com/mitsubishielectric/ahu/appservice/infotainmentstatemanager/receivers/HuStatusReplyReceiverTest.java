package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.HU_STATUS_DATA_MAX_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.HU_STATUS_DATA_MIN_SIZE;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EResetReason;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IHuStatusReplyProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class HuStatusReplyReceiverTest {
    private HuStatusReplyReceiver mHuStatusReplyReceiver;

    @Mock private IHuStatusReplyProcessor mHuStatusReplyProcessorMock;

    @Before
    public void initTest() {
        mHuStatusReplyReceiver = new HuStatusReplyReceiver(mHuStatusReplyProcessorMock);
    }

    @Test
    public void onHuStatusReplyMinSizeCommand() throws InvalidObjectException {
        CpuCommand cmd1 = new CpuCommand();
        CpuCommand cmd2 = new CpuCommand();
        CpuCommand cmd3 = new CpuCommand();
        CpuCommand cmd4 = new CpuCommand();
        cmd1.data = new byte[HU_STATUS_DATA_MIN_SIZE];
        cmd1.data[1] = 1;
        cmd2.data = new byte[HU_STATUS_DATA_MIN_SIZE];
        cmd2.data[1] = 4;
        cmd3.data = new byte[HU_STATUS_DATA_MIN_SIZE];
        cmd3.data[1] = 2;
        cmd4.data = new byte[HU_STATUS_DATA_MIN_SIZE];
        cmd4.data[1] = (byte) 0xFF;

        mHuStatusReplyReceiver.notify(cmd1);
        mHuStatusReplyReceiver.notify(cmd2);
        mHuStatusReplyReceiver.notify(cmd3);
        mHuStatusReplyReceiver.notify(cmd4);

        verify(mHuStatusReplyProcessorMock, times(1)).processResetReason(EResetReason.VCPUReset);
        verify(mHuStatusReplyProcessorMock, times(1)).processResetReason(EResetReason.MainSanity);
        verify(mHuStatusReplyProcessorMock, times(1)).processResetReason(EResetReason.HighVoltage);
        verify(mHuStatusReplyProcessorMock, times(1)).processResetReason(EResetReason.Other);
    }

    @Test
    public void onHuStatusReplyMaxSizeCommand() throws InvalidObjectException {
        CpuCommand cmd1 = new CpuCommand();
        CpuCommand cmd2 = new CpuCommand();
        CpuCommand cmd3 = new CpuCommand();
        CpuCommand cmd4 = new CpuCommand();
        cmd1.data = new byte[HU_STATUS_DATA_MAX_SIZE];
        cmd1.data[1] = 1;
        cmd2.data = new byte[HU_STATUS_DATA_MAX_SIZE];
        cmd2.data[1] = 4;
        cmd3.data = new byte[HU_STATUS_DATA_MAX_SIZE];
        cmd3.data[1] = 2;
        cmd4.data = new byte[HU_STATUS_DATA_MIN_SIZE];
        cmd4.data[1] = (byte) 0xFF;

        mHuStatusReplyReceiver.notify(cmd1);
        mHuStatusReplyReceiver.notify(cmd2);
        mHuStatusReplyReceiver.notify(cmd3);
        mHuStatusReplyReceiver.notify(cmd4);

        verify(mHuStatusReplyProcessorMock, times(1)).processResetReason(EResetReason.VCPUReset);
        verify(mHuStatusReplyProcessorMock, times(1)).processResetReason(EResetReason.MainSanity);
        verify(mHuStatusReplyProcessorMock, times(1)).processResetReason(EResetReason.HighVoltage);
        verify(mHuStatusReplyProcessorMock, times(1)).processResetReason(EResetReason.Other);
    }

    @Test(expected = InvalidObjectException.class)
    public void exceptionInvalidDataLengthTest() throws InvalidObjectException {
        CpuCommand cmd = new CpuCommand();
        cmd.data = new byte[15];
        mHuStatusReplyReceiver.notify(cmd);
    }

    @Test(expected = InvalidObjectException.class)
    public void exceptionNullDataLengthTest() throws InvalidObjectException {
        CpuCommand cmd = new CpuCommand();
        cmd.data = new byte[0];
        mHuStatusReplyReceiver.notify(cmd);
    }

    @Test(expected = InvalidObjectException.class)
    public void exceptionNullDataTest() throws InvalidObjectException {
        CpuCommand cmd = new CpuCommand();
        cmd.data = null;
        mHuStatusReplyReceiver.notify(cmd);
    }

    @Test(expected = InvalidObjectException.class)
    public void exceptionNullTest() throws InvalidObjectException {
        CpuCommand cmd = null;
        mHuStatusReplyReceiver.notify(cmd);
    }

    @Test(expected = InvalidObjectException.class)
    public void exceptionIllegalArgTest() throws InvalidObjectException {
        doThrow(IllegalArgumentException.class)
                .when(mHuStatusReplyProcessorMock)
                .processResetReason(EResetReason.FactoryReset);
        CpuCommand cmd = new CpuCommand();
        cmd.data = new byte[HU_STATUS_DATA_MIN_SIZE];
        cmd.data[1] = 7;
        mHuStatusReplyReceiver.notify(cmd);
    }
}
