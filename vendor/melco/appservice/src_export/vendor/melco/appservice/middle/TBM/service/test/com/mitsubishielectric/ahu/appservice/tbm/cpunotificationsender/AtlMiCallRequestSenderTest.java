/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

/**
 * Test for {@link AtlMiCallRequestSender} class
 */
@RunWith(MockitoJUnitRunner.class)
public class AtlMiCallRequestSenderTest {

    @Mock
    private ICpuComSender mCpuComSender;

    @Mock
    private ICallCommandFactory mCallCommandFactory;

    private AtlMiCallRequestSender mAtlMiCallRequestSender;

    /*
     * Default values
     */
    private final ECallRequest mCallType = ECallRequest.CALL_REQUEST_B1_CALL;
    private final ECallAction mCallAction = ECallAction.NO_ACTION;

    private final CpuCommand mCpuCommand = new CpuCommand();

    @Before
    public void setUp() {
        mAtlMiCallRequestSender = new AtlMiCallRequestSender(mCpuComSender, mCallCommandFactory);
    }

    /**
     * In this test checks creation behaviour
     * when dependent to {@link ICpuNotificationReceiver} is null.
     *
     * Expect result: {@link NullPointerException} should be raised
     */
    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullPtrCpuNotificationReceiverDependent() {
        mAtlMiCallRequestSender = new AtlMiCallRequestSender(null, mCallCommandFactory);
    }

    /**
     * In this test checks creation behaviour,
     * when dependent to {@link ICallCommandFactory} is null.
     *
     * Expect result: {@link NullPointerException} should be raised
     */
    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullPtrCallCommandFactoryDependent() {
        mAtlMiCallRequestSender = new AtlMiCallRequestSender(mCpuComSender, null);
    }

    /**
     * In this test checks that {@link ICallRequestSender#sendCallRequest(ECallRequest, ECallAction)}
     * with not null arguments transmits request to
     * {@link ICpuNotificationReceiver#onCpuCommand(CpuCommand)}
     *
     * Expected result:
     *  -- In next order
     *  {@link ICallCommandFactory#createCallRequestCommand(ECallRequest, ECallAction)} invokes 1 time
     *  {@link ICpuNotificationReceiver#onCpuCommand(CpuCommand)} invokes 1 time
     */
    @Test
    public void sendCallRequest() {
        /*
         * Before actions
         */
        when(mCallCommandFactory.createCallRequestCommand(any(), any())).thenReturn(mCpuCommand);

        /*
         * Actions
         */
        mAtlMiCallRequestSender.sendCallRequest(mCallType, mCallAction);

        /*
         * Checks
         */
        InOrder order = inOrder(mCallCommandFactory, mCpuComSender);

        order.verify(mCallCommandFactory, times(1)).createCallRequestCommand(mCallType, mCallAction);
        order.verify(mCpuComSender, times(1)).sendCommand(mCpuCommand);
    }

    /**
     * In this test checks that {@link ICallRequestSender#sendCallRequest(ECallRequest, ECallAction)}
     * with null ECallType argument does not transmit request to
     * {@link ICpuNotificationReceiver#onCpuCommand(CpuCommand)}
     *
     * Expected result:
     *  Warning message should be printed
     *
     *  -- In next order
     *  {@link ICallCommandFactory#createCallRequestCommand(ECallRequest, ECallAction)} invokes 0 time
     *  {@link ICpuNotificationReceiver#onCpuCommand(CpuCommand)} invokes 0 time
     */
    @Test
    public void sendCallRequestWithNullCallType() {
        /*
         * Actions
         */
        mAtlMiCallRequestSender.sendCallRequest(null, mCallAction);

        /*
         * Checks
         */
        InOrder order = inOrder(mCallCommandFactory, mCpuComSender);

        order.verify(mCallCommandFactory, never()).createCallRequestCommand(null, mCallAction);
        order.verify(mCpuComSender, never()).sendCommand(any());
    }

    /**
     * In this test checks that {@link ICallRequestSender#sendCallRequest(ECallRequest, ECallAction)}
     * with null ECallAction argument does not transmit request to
     * {@link ICpuNotificationReceiver#onCpuCommand(CpuCommand)}
     *
     * Expected result:
     *  Warning message should be printed
     *
     *  -- In next order
     *  {@link ICallCommandFactory#createCallRequestCommand(ECallRequest, ECallAction)} invokes 0 time
     *  {@link ICpuNotificationReceiver#onCpuCommand(CpuCommand)} invokes 0 time
     */
    @Test
    public void sendCallRequestWithNullCallStatus() {
        /*
         * Actions
         */
        mAtlMiCallRequestSender.sendCallRequest(mCallType, null);

        /*
         * Checks
         */
        InOrder order = inOrder(mCallCommandFactory, mCpuComSender);

        order.verify(mCallCommandFactory, never()).createCallRequestCommand(mCallType, null);
        order.verify(mCpuComSender, never()).sendCommand(any());
    }

}