/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiSosFailReceiverTest {
    private static final int COMMAND = 0x40;
    private static final int SUB_COMMAND = 0x82;
    private static final int COMMAND_DATA_SIZE = 33;
    private static final int SOS_FAIL_STS_POSITION = 28;
    private static final int SOS_FAIL_STS_NOT_PRESENT = 0x00;
    private static final int SOS_FAIL_STS_PRESENT = 0x01;
    private static final int SOS_FAIL_STS_DEFAULT = 0XFF;
    private static final int SOS_FAIL_STS_INVALID = 0X0F;


    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private ISosFailProcessor mProcessorMock;

    private AtlHiSosFailReceiver mSosFailReceiver;

    @Before
    public void setUp() {
        mSosFailReceiver = new AtlHiSosFailReceiver(mProcessorMock, mValidatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void processorIsNull() {
        mSosFailReceiver = new AtlHiSosFailReceiver(null, mValidatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void validatorIsNull() {
        mSosFailReceiver = new AtlHiSosFailReceiver(mProcessorMock, null);
    }

    @Test
    public void invalidCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        mSosFailReceiver.onCpuCommand(null);
        verify(mProcessorMock, times(0)).onSosFail(any(EFailStatus.class));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        mSosFailReceiver.onCpuCommand(createCommand(SOS_FAIL_STS_NOT_PRESENT));
        mSosFailReceiver.onCpuCommand(createCommand(SOS_FAIL_STS_PRESENT));
        mSosFailReceiver.onCpuCommand(createCommand(SOS_FAIL_STS_DEFAULT));

        verify(mProcessorMock, times(1)).onSosFail(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        verify(mProcessorMock, times(1)).onSosFail(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mProcessorMock, times(1)).onSosFail(EFailStatus.DEFAULT);
    }

    private CpuCommand createCommand(int status) {
        CpuCommand command = new CpuCommand(COMMAND, SUB_COMMAND, new byte[COMMAND_DATA_SIZE]);
        command.data[SOS_FAIL_STS_POSITION] = (byte) status;

        return command;
    }
}