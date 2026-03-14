/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * Test for {@link AtlHiLteStatusReceiver} class
 */
@RunWith(MockitoJUnitRunner.class)
public class AtlHiLteStatusReceiverTest {

    @Mock
    private ILteStatusProcessor mProcessor;

    @Mock
    private ICpuCommandValidator mValidator;

    private final byte STATUS_NO_NETWORK = 0x00;
    private final byte STATUS_2G = 0x01;
    private final byte STATUS_3G = 0x02;
    private final byte STATUS_4G = 0x03;
    private final byte STATUS_E = 0x04;
    private final byte STATUS_H_PLUS = 0x05;
    private final byte STATUS_UNKNOWN = 0x06;
    private final byte STATUS_DEFAULT = (byte)0xff;

    private final byte STATUS_ILLEGAL__ = (byte)0xff - 1;

    private final int STATUS_INDEX = 22 - 1; // According to requirements
    private CpuCommand mCpuCmd = new CpuCommand(0x00, 0x00, new byte[STATUS_INDEX + 1]);

    private AtlHiLteStatusReceiver mReceiver;

    @Before
    public void setUp() throws Exception {
        mReceiver = new AtlHiLteStatusReceiver(mProcessor, mValidator);
    }

    /**
     * In this test checks creation behaviour
     * when dependent to {@link ILteStatusProcessor} is null
     *
     * Expect result: {@link NullPointerException} should be raised
     */
    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullILteStatusProcessorDependent() {
        mReceiver = new AtlHiLteStatusReceiver(null, mValidator);
    }

    /**
     * In this test checks creation behaviour
     * when dependent to {@link ICpuCommandValidator} is null
     *
     * Expect result: {@link NullPointerException} should be raised
     */
    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullICpuCommandValidatorDependent() {
        mReceiver = new AtlHiLteStatusReceiver(mProcessor, null);
    }

    /**
     * In this test checks that {@link AtlHiLteStatusReceiver#onCpuCommand(CpuCommand)}
     * with invalid argument doesn't transmit request to
     * {@link ILteStatusProcessor#onLteStatus(ELTEStatus)}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link ILteStatusProcessor#onLteStatus(ELTEStatus)} invokes 0 time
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
        order.verify(mProcessor, never()).onLteStatus(any());
    }

    /**
     * In this test checks that {@link AtlHiLteStatusReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link ILteStatusProcessor#onLteStatus(ELTEStatus)}
     * Argument: {@link ELTEStatus#STATE_LTE_NONE}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link ILteStatusProcessor#onLteStatus(ELTEStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusNoNetwork() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_NO_NETWORK;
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
        order.verify(mProcessor, times(1)).onLteStatus(ELTEStatus.STATE_LTE_NONE);
    }

    /**
     * In this test checks that {@link AtlHiLteStatusReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link ILteStatusProcessor#onLteStatus(ELTEStatus)}
     * Argument: {@link ELTEStatus#STATE_LTE_2G}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link ILteStatusProcessor#onLteStatus(ELTEStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatus2G() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_2G;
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
        order.verify(mProcessor, times(1)).onLteStatus(ELTEStatus.STATE_LTE_2G);
    }

    /**
     * In this test checks that {@link AtlHiLteStatusReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link ILteStatusProcessor#onLteStatus(ELTEStatus)}
     * Argument: {@link ELTEStatus#STATE_LTE_3G}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link ILteStatusProcessor#onLteStatus(ELTEStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatus3G() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_3G;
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
        order.verify(mProcessor, times(1)).onLteStatus(ELTEStatus.STATE_LTE_3G);
    }

    /**
     * In this test checks that {@link AtlHiLteStatusReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link ILteStatusProcessor#onLteStatus(ELTEStatus)}
     * Argument: {@link ELTEStatus#STATE_LTE_4G}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link ILteStatusProcessor#onLteStatus(ELTEStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatus4G() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_4G;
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
        order.verify(mProcessor, times(1)).onLteStatus(ELTEStatus.STATE_LTE_4G);
    }

    /**
     * In this test checks that {@link AtlHiLteStatusReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link ILteStatusProcessor#onLteStatus(ELTEStatus)}
     * Argument: {@link ELTEStatus#STATE_LTE_E}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link ILteStatusProcessor#onLteStatus(ELTEStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusE() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_E;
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
        order.verify(mProcessor, times(1)).onLteStatus(ELTEStatus.STATE_LTE_E);
    }

    /**
     * In this test checks that {@link AtlHiLteStatusReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link ILteStatusProcessor#onLteStatus(ELTEStatus)}
     * Argument: {@link ELTEStatus#STATE_LTE_H_PLUS}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link ILteStatusProcessor#onLteStatus(ELTEStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusHPlus() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_H_PLUS;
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
        order.verify(mProcessor, times(1)).onLteStatus(ELTEStatus.STATE_LTE_H_PLUS);
    }

    /**
     * In this test checks that {@link AtlHiLteStatusReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link ILteStatusProcessor#onLteStatus(ELTEStatus)}
     * Argument: {@link ELTEStatus#STATE_LTE_UNKNOWN}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link ILteStatusProcessor#onLteStatus(ELTEStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusUnknown() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_UNKNOWN;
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
        order.verify(mProcessor, times(1)).onLteStatus(ELTEStatus.STATE_LTE_UNKNOWN);
    }

    /**
     * In this test checks that {@link AtlHiLteStatusReceiver#onCpuCommand(CpuCommand)}
     * with null argument transmit doesn't request to
     * {@link ILteStatusProcessor#onLteStatus(ELTEStatus)}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link ILteStatusProcessor#onLteStatus(ELTEStatus)} invokes 0 time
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
        order.verify(mProcessor, never()).onLteStatus(any());
    }
}