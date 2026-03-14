/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_1;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_2;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_3;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_4;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_5;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.EndCallType.NO_END_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.RequestType.ASSIST_CALL_REQUEST_CONFIRM;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.PNetGlobLtmCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.atomic.AtomicReference;

@RunWith(MockitoJUnitRunner.class)
public class PNetCallRequestSenderTest {

    private static final byte WIFI_OFF = 0;

    private static final byte[] INIT_ECALL_DATA = new byte[] {
            PNetCallRequestConstants.RequestType.E_CALL_REQUEST,
            PNetCallRequestConstants.EndCallType.NO_END_REQUEST,
            PNetCallRequestConstants.CallNumber.NO_CALL
    };

    private static final byte[] FINISH_ECALL_DATA = new byte[] {
            PNetCallRequestConstants.RequestType.NO_CALL_REQUEST,
            PNetCallRequestConstants.EndCallType.END_CALL,
            PNetCallRequestConstants.CallNumber.NO_CALL
    };

    private static final byte[] NO_CALL_DATA = new byte[] {
            PNetCallRequestConstants.RequestType.NO_CALL_REQUEST,
            PNetCallRequestConstants.EndCallType.NO_END_REQUEST,
            PNetCallRequestConstants.CallNumber.NO_CALL
    };

    @Mock
    private ICpuComSender mCpuComSender;

    private ICallRequestSender mCallRequestSender;

    @Before
    public void setUp() {
        mCallRequestSender = new PNetCallRequestSender(
                mCpuComSender, EACallButtonConfig.REMOTE_TBM_DIRECT);
    }

    @Test
    public void testInitializeECall() {
        PNetGlobLtmCommand expectedCommand = new PNetGlobLtmCommand();
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_E_CALL, ECallAction.INIZIATE);
        Mockito.verify(mCpuComSender, Mockito.times(1))
                .sendCommand(Mockito.eq(expectedCommand));
    }

    @Test
    public void testCancelECall() throws InterruptedException {
        PNetGlobLtmCommand expectedCommand = new PNetGlobLtmCommand();
        new Thread(() -> mCallRequestSender.sendCallRequest(
                ECallRequest.CALL_REQUEST_E_CALL, ECallAction.CANCEL)).start();

        // End_Call reset request is sent after 2000 ms timer, so we need to wait..
        Thread.sleep(2100);

        Mockito.verify(mCpuComSender, Mockito.times(2))
                .sendCommand(expectedCommand);
    }

    @Test
    public void testTerminateECall() {
        PNetGlobLtmCommand expectedCommand = new PNetGlobLtmCommand();
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_E_CALL, ECallAction.TERMINATE);
        Mockito.verify(mCpuComSender, Mockito.times(1))
                .sendCommand(Mockito.eq(expectedCommand));
    }

    @Test
    public void testECallRequestWithInvalidAction() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_E_CALL, ECallAction.START);
        Mockito.verifyZeroInteractions(mCpuComSender);
    }

    @Test
    public void testRequestNoCallNoAction() {
        PNetGlobLtmCommand expectedCommand = new PNetGlobLtmCommand();
        mCallRequestSender.sendCallRequest(
                ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.NO_ACTION);
        Mockito.verify(mCpuComSender, Mockito.times(1))
                .sendCommand(Mockito.eq(expectedCommand));
    }

    @Test
    public void testNoCallRequestWithInvalidAction() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.START);
        Mockito.verifyZeroInteractions(mCpuComSender);
    }

    @Test
    public void testUnsupportedCallRequests() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.INIZIATE);
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.START);
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.CANCEL);
        mCallRequestSender.sendCallRequest(
                ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.TERMINATE);
        Mockito.verifyZeroInteractions(mCpuComSender);
    }

    @Test
    public void testAssistCallStartSequenceHuSelection() throws InterruptedException {
        mCallRequestSender = new PNetCallRequestSender(
                mCpuComSender, EACallButtonConfig.REMOTE_HU_SELECTION);

        AtomicReference<CpuCommand> command = new AtomicReference<>();
        Mockito.doAnswer(invocation -> {
            command.set(invocation.getArgument(0));
            return null;
        }).when(mCpuComSender).sendCommand(Mockito.any(CpuCommand.class));

        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_B_CALL, ECallAction.INIZIATE);
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_B_CALL, ECallAction.START);
        Assert.assertNotNull(command.get());
        Assert.assertArrayEquals(
                getAssistStartDataHuSelection(ECallRequest.CALL_REQUEST_B_CALL),
                command.get().data);

        // Confirm call request reset after 2000 ms timer, so we need to wait..
        Thread.sleep(2100);
        Assert.assertArrayEquals(new byte[4], command.get().data);

        mCallRequestSender = new PNetCallRequestSender(
                mCpuComSender, EACallButtonConfig.HARD_WIRED_HU_SELECTION);
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.START);
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_B1_CALL, ECallAction.START);
        Assert.assertNotNull(command.get());
        Assert.assertArrayEquals(
                getAssistStartDataHuSelection(ECallRequest.CALL_REQUEST_B1_CALL),
                command.get().data);
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_B2_CALL, ECallAction.START);
        Assert.assertNotNull(command.get());
        Assert.assertArrayEquals(
                getAssistStartDataHuSelection(ECallRequest.CALL_REQUEST_B2_CALL),
                command.get().data);
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_B3_CALL, ECallAction.START);
        Assert.assertNotNull(command.get());
        Assert.assertArrayEquals(
                getAssistStartDataHuSelection(ECallRequest.CALL_REQUEST_B3_CALL),
                command.get().data);
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_B4_CALL, ECallAction.START);
        Assert.assertNotNull(command.get());
        Assert.assertArrayEquals(
                getAssistStartDataHuSelection(ECallRequest.CALL_REQUEST_B4_CALL),
                command.get().data);
    }

    @Test
    public void testAssistCallStartSequenceTbmDirect() {
        AtomicReference<CpuCommand> command = new AtomicReference<>();
        Mockito.doAnswer(invocation -> {
            command.set(invocation.getArgument(0));
            return null;
        }).when(mCpuComSender).sendCommand(Mockito.any(CpuCommand.class));

        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_B1_CALL, ECallAction.START);
        Assert.assertNotNull(command.get());
        Assert.assertArrayEquals(
                new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, NO_CALL, WIFI_OFF },
                command.get().data);
    }

    private byte[] getAssistStartDataHuSelection(ECallRequest callRequest) {
        byte callNumber = -1;
        switch (callRequest) {
            case CALL_REQUEST_B_CALL:
                callNumber = PHONE_NUMBER_1;
                break;
            case CALL_REQUEST_B1_CALL:
                callNumber = PHONE_NUMBER_2;
                break;
            case CALL_REQUEST_B2_CALL:
                callNumber = PHONE_NUMBER_3;
                break;
            case CALL_REQUEST_B3_CALL:
                callNumber = PHONE_NUMBER_4;
                break;
            case CALL_REQUEST_B4_CALL:
                callNumber = PHONE_NUMBER_5;
                break;
            default:
                break;
        }
        return new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, callNumber, WIFI_OFF };
    }
}
