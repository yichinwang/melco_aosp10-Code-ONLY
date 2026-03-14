/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * Test for {@link AtlMiWiFiFailReceiver} class
 */
@RunWith(MockitoJUnitRunner.class)
public class AtlMiWiFiFailReceiverTest {

    @Mock
    private IWiFiFailProcessor mProcessor;

    @Mock
    private ICpuCommandValidator mValidator;

    private final byte STATUS_NOT_FAIL = 0x00;
    private final byte STATUS_FAIL = 0x01;
    private final byte STATUS_DEFAULT = (byte)0xff;

    private final byte STATUS_ILLEGAL__ = (byte)0xff - 1;

    private final int STATUS_INDEX = 16 - 1; // According to requirements
    private CpuCommand mCpuCmd = new CpuCommand(0x00, 0x00, new byte[STATUS_INDEX + 1]);

    private AtlMiWiFiFailReceiver mReceiver;

    @Before
    public void setUp() throws Exception {
        mReceiver = new AtlMiWiFiFailReceiver(mProcessor, mValidator);
    }

    /**
     * In this test checks creation behaviour
     * when dependent to {@link IWiFiFailProcessor} is null
     *
     * Expect result: {@link NullPointerException} should be raised
     */
    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullILteStatusProcessorDependent() {
        mReceiver = new AtlMiWiFiFailReceiver(null, mValidator);
    }

    /**
     * In this test checks creation behaviour
     * when dependent to {@link ICpuCommandValidator} is null
     *
     * Expect result: {@link NullPointerException} should be raised
     */
    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullICpuCommandValidatorDependent() {
        mReceiver = new AtlMiWiFiFailReceiver(mProcessor, null);
    }

    /**
     * In this test checks that {@link AtlMiWiFiFailReceiver#onCpuCommand(CpuCommand)}
     * with invalid argument doesn't transmit request to
     * {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)} invokes 0 time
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
        order.verify(mProcessor, never()).onWiFiFail(any());
    }

    /**
     * In this test checks that {@link AtlMiWiFiFailReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)}
     * Argument: {@link EFailStatus#FAIL_STATUS_NOT_PRESENT}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusNotFail() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_NOT_FAIL;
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
        order.verify(mProcessor, times(1)).onWiFiFail(EFailStatus.FAIL_STATUS_NOT_PRESENT);
    }

    /**
     * In this test checks that {@link AtlMiWiFiFailReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)}
     * Argument: {@link EFailStatus#FAIL_STATUS_PRESENT}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)} invokes 1 time
     */
    @Test
    public void onCpuCommandValidCmdStatusFail() {
        /*
         * Before actions
         */
        mCpuCmd.data[STATUS_INDEX] = STATUS_FAIL;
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
        order.verify(mProcessor, times(1)).onWiFiFail(EFailStatus.FAIL_STATUS_PRESENT);
    }

    /**
     * In this test checks that {@link AtlMiWiFiFailReceiver#onCpuCommand(CpuCommand)}
     * with valid argument transmit request to
     * {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)}
     * Argument: {@link EFailStatus#DEFAULT}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)} invokes 1 time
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
        order.verify(mProcessor, times(1)).onWiFiFail(EFailStatus.DEFAULT);
    }

    /**
     * In this test checks that {@link AtlMiWiFiFailReceiver#onCpuCommand(CpuCommand)}
     * with null argument transmit doesn't request to
     * {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICpuCommandValidator#validate(CpuCommand)} invokes 1 time
     *  {@link IWiFiFailProcessor#onWiFiFail(EFailStatus)} invokes 0 time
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
        order.verify(mProcessor, never()).onWiFiFail(any());
    }
}