/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;


/**
 * Test for {@link AtlMiBubFailReceiver} class
 */
@RunWith(MockitoJUnitRunner.class)
public class AtlMiBubFailReceiverTest {
    @Mock
    private IBubFailProcessor mProcessor;

    @Mock
    private ICpuCommandValidator mValidator;

    private final byte STATUS_NO_FAIL = 0x00;
    private final byte STATUS_MAINTENANCE_FAIL = 0x01;
    private final byte STATUS_DOWN_FAIL = 0x02;
    private final byte STATUS_DEFAULT = (byte)0xff;

    private final byte STATUS_ILLEGAL__ = (byte)0xff - 1;
    private final int STATUS_INDEX = 2 - 1; // According to requirements
    private CpuCommand mCpuCmd = new CpuCommand(0x00, 0x00, new byte[STATUS_INDEX + 1]);

    private AtlMiBubFailReceiver mReceiver;

    @Before
    public void setUp() throws Exception {
        mReceiver = new AtlMiBubFailReceiver(mProcessor, mValidator);
    }

    /**
     * In this test checks creation behaviour
     * when dependent to {@link IBubFailProcessor} is null
     *
     * Expect result: {@link NullPointerException} should be raised
     */
    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullILteStatusProcessorDependent() {
        mReceiver = new AtlMiBubFailReceiver(null, mValidator);
    }

    /**
     * In this test checks creation behaviour
     * when dependent to {@link ICpuCommandValidator} is null
     *
     * Expect result: {@link NullPointerException} should be raised
     */
    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullICpuCommandValidatorDependent() {
        mReceiver = new AtlMiBubFailReceiver(mProcessor, null);
    }

    /**
     * In this test checks that {@link AtlMiBubFailReceiver#onCpuCommand(CpuCommand)}
     * with invalid argument doesn't transmit request to
     * {@link IBubFailProcessorListener#onBubFailChange(EBUBFailStatus)}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IBubFailProcessorListener#onBubFailChange(EBUBFailStatus)}
     */
    @Test
    public void onCpuCommandInvalidCmd() {
        /*
         * Before actions
         */
        when(mValidator.validate(any())).thenReturn(false);

        /*
         * Actions
         */
        mReceiver.onCpuCommand(new CpuCommand());

        /*
         * Checks
         */
        InOrder order = inOrder(mValidator, mProcessor);
        order.verify(mValidator, times(1)).validate(mCpuCmd);
        order.verify(mProcessor, never()).onBubFail(any());
    }

    /**
     * In this test checks that {@link AtlMiBubFailReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link IBubFailProcessorListener#onBubFailChange(EBUBFailStatus)}
     * Argument: {@link EBUBFailStatus#BUB_FAIL_STATUS_NO_FAIL}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IBubFailProcessor#onBubFail(EBUBFailStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusNotFail() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_NO_FAIL;
        when(mValidator.validate(any())).thenReturn(true);

        /*
         * Actions
         */
        mReceiver.onCpuCommand(mCpuCmd);

        /*
         * Checks
         */
        InOrder order = inOrder(mValidator, mProcessor);
        order.verify(mValidator, times(1)).validate(mCpuCmd);
        order.verify(mProcessor, times(1)).onBubFail(EBUBFailStatus.BUB_FAIL_STATUS_NO_FAIL);
    }

    /**
     * In this test checks that {@link AtlMiBubFailReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link IBubFailProcessorListener#onBubFailChange(EBUBFailStatus)}
     * Argument: {@link EBUBFailStatus#BUB_FAIL_STATUS_MAINTENANCE_FAIL}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IBubFailProcessor#onBubFail(EBUBFailStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusMaintenanceFail() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_MAINTENANCE_FAIL;
        when(mValidator.validate(any())).thenReturn(true);

        /*
         * Actions
         */
        mReceiver.onCpuCommand(mCpuCmd);

        /*
         * Checks
         */
        InOrder order = inOrder(mValidator, mProcessor);
        order.verify(mValidator, times(1)).validate(mCpuCmd);
        order.verify(mProcessor, times(1)).onBubFail(EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL);
    }

    /**
     * In this test checks that {@link AtlMiBubFailReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link IBubFailProcessorListener#onBubFailChange(EBUBFailStatus)}
     * Argument: {@link EBUBFailStatus#BUB_FAIL_STATUS_DOWN_FAIL}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IBubFailProcessor#onBubFail(EBUBFailStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusDownFail() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_DOWN_FAIL;
        when(mValidator.validate(any())).thenReturn(true);

        /*
         * Actions
         */
        mReceiver.onCpuCommand(mCpuCmd);

        /*
         * Checks
         */
        InOrder order = inOrder(mValidator, mProcessor);
        order.verify(mValidator, times(1)).validate(mCpuCmd);
        order.verify(mProcessor, times(1)).onBubFail(EBUBFailStatus.BUB_FAIL_STATUS_DOWN_FAIL);
    }

    /**
     * In this test checks that {@link AtlMiBubFailReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link IBubFailProcessorListener#onBubFailChange(EBUBFailStatus)}
     * Argument: {@link EBUBFailStatus#BUB_FAIL_STATUS_DEFAULT}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IBubFailProcessor#onBubFail(EBUBFailStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusDefault() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_DEFAULT;
        when(mValidator.validate(any())).thenReturn(true);

        /*
         * Actions
         */
        mReceiver.onCpuCommand(mCpuCmd);

        /*
         * Checks
         */
        InOrder order = inOrder(mValidator, mProcessor);
        order.verify(mValidator, times(1)).validate(mCpuCmd);
        order.verify(mProcessor, times(1)).onBubFail(EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT);
    }

    /**
     * In this test checks that {@link AtlMiBubFailReceiver#onCpuCommand(CpuCommand)}
     * with null argument transmit doesn't request to
     * {@link IBubFailProcessorListener#onBubFailChange(EBUBFailStatus)}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IBubFailProcessor#onBubFail(EBUBFailStatus)}  invokes 0 time
     */
    @Test
    public void onCpuCommandNullCmd() {
        /*
         * Before actions
         */
        when(mValidator.validate(any())).thenReturn(false);

        /*
         * Actions
         */
        mReceiver.onCpuCommand(null);

        /*
         * Checks
         */
        InOrder order = inOrder(mValidator, mProcessor);
        order.verify(mValidator, times(1)).validate(null);
        order.verify(mProcessor, never()).onBubFail(any());
    }
}