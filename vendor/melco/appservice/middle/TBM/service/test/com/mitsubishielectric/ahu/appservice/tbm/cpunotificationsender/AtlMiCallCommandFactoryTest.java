/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.ServiceInfoDataStorage;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.*;

/**
 * Test for {@link AtlMiCallCommandFactory} class
 */
@RunWith(value = Parameterized.class)
public class AtlMiCallCommandFactoryTest {

    private ICallCommandFactory mCommandFactory;

    private final ECallRequest mCallRequest;
    private final ECallAction mCallAction;

    private final CpuCommand mExpectedCmd;

    public AtlMiCallCommandFactoryTest(ECallRequest callRequest, ECallAction callAction,
                                       CpuCommand cpuCommand) {
        mCallRequest = callRequest;
        mCallAction = callAction;

        mExpectedCmd = cpuCommand;
        ServiceInfoDataStorage.setWifiReq((byte) 0);
    }

    @Parameterized.Parameters(name = "AtlMiCallCommandFactoryTest_createCallRequestCommand_CallRequest=={0}_CallAction=={1}")
    public static Collection<Object[]> data() {
        Object[][] data = new Object[][] {
            { ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.NO_ACTION, new CpuCommand(0x40, 0x02, new byte[]{0x00, 0x00, 0x00}) },
            { ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.INIZIATE,  new CpuCommand(0x40, 0x02, new byte[]{0x00, 0x01, 0x00}) },
            { ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.START,     new CpuCommand(0x40, 0x02, new byte[]{0x00, 0x02, 0x00}) },
            { ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.CANCEL,    new CpuCommand(0x40, 0x02, new byte[]{0x00, 0x03, 0x00}) },
            { ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.TERMINATE, new CpuCommand(0x40, 0x02, new byte[]{0x00, 0x04, 0x00}) },

            { ECallRequest.CALL_REQUEST_E_CALL, ECallAction.NO_ACTION, new CpuCommand(0x40, 0x02, new byte[]{0x01, 0x00, 0x00}) },
            { ECallRequest.CALL_REQUEST_E_CALL, ECallAction.INIZIATE,  new CpuCommand(0x40, 0x02, new byte[]{0x01, 0x01, 0x00}) },
            { ECallRequest.CALL_REQUEST_E_CALL, ECallAction.START,     new CpuCommand(0x40, 0x02, new byte[]{0x01, 0x02, 0x00}) },
            { ECallRequest.CALL_REQUEST_E_CALL, ECallAction.CANCEL,    new CpuCommand(0x40, 0x02, new byte[]{0x01, 0x03, 0x00}) },
            { ECallRequest.CALL_REQUEST_E_CALL, ECallAction.TERMINATE, new CpuCommand(0x40, 0x02, new byte[]{0x01, 0x04, 0x00}) },

            { ECallRequest.CALL_REQUEST_B_CALL, ECallAction.NO_ACTION, new CpuCommand(0x40, 0x02, new byte[]{0x02, 0x00, 0x00}) },
            { ECallRequest.CALL_REQUEST_B_CALL, ECallAction.INIZIATE,  new CpuCommand(0x40, 0x02, new byte[]{0x02, 0x01, 0x00}) },
            { ECallRequest.CALL_REQUEST_B_CALL, ECallAction.START,     new CpuCommand(0x40, 0x02, new byte[]{0x02, 0x02, 0x00}) },
            { ECallRequest.CALL_REQUEST_B_CALL, ECallAction.CANCEL,    new CpuCommand(0x40, 0x02, new byte[]{0x02, 0x03, 0x00}) },
            { ECallRequest.CALL_REQUEST_B_CALL, ECallAction.TERMINATE, new CpuCommand(0x40, 0x02, new byte[]{0x02, 0x04, 0x00}) },

            { ECallRequest.CALL_REQUEST_B1_CALL, ECallAction.NO_ACTION, new CpuCommand(0x40, 0x02, new byte[]{0x03, 0x00, 0x00}) },
            { ECallRequest.CALL_REQUEST_B1_CALL, ECallAction.INIZIATE,  new CpuCommand(0x40, 0x02, new byte[]{0x03, 0x01, 0x00}) },
            { ECallRequest.CALL_REQUEST_B1_CALL, ECallAction.START,     new CpuCommand(0x40, 0x02, new byte[]{0x03, 0x02, 0x00}) },
            { ECallRequest.CALL_REQUEST_B1_CALL, ECallAction.CANCEL,    new CpuCommand(0x40, 0x02, new byte[]{0x03, 0x03, 0x00}) },
            { ECallRequest.CALL_REQUEST_B1_CALL, ECallAction.TERMINATE, new CpuCommand(0x40, 0x02, new byte[]{0x03, 0x04, 0x00}) },

            { ECallRequest.CALL_REQUEST_B2_CALL, ECallAction.NO_ACTION, new CpuCommand(0x40, 0x02, new byte[]{0x04, 0x00, 0x00}) },
            { ECallRequest.CALL_REQUEST_B2_CALL, ECallAction.INIZIATE,  new CpuCommand(0x40, 0x02, new byte[]{0x04, 0x01, 0x00}) },
            { ECallRequest.CALL_REQUEST_B2_CALL, ECallAction.START,     new CpuCommand(0x40, 0x02, new byte[]{0x04, 0x02, 0x00}) },
            { ECallRequest.CALL_REQUEST_B2_CALL, ECallAction.CANCEL,    new CpuCommand(0x40, 0x02, new byte[]{0x04, 0x03, 0x00}) },
            { ECallRequest.CALL_REQUEST_B2_CALL, ECallAction.TERMINATE, new CpuCommand(0x40, 0x02, new byte[]{0x04, 0x04, 0x00}) },

            { ECallRequest.CALL_REQUEST_B3_CALL, ECallAction.NO_ACTION, new CpuCommand(0x40, 0x02, new byte[]{0x05, 0x00, 0x00}) },
            { ECallRequest.CALL_REQUEST_B3_CALL, ECallAction.INIZIATE,  new CpuCommand(0x40, 0x02, new byte[]{0x05, 0x01, 0x00}) },
            { ECallRequest.CALL_REQUEST_B3_CALL, ECallAction.START,     new CpuCommand(0x40, 0x02, new byte[]{0x05, 0x02, 0x00}) },
            { ECallRequest.CALL_REQUEST_B3_CALL, ECallAction.CANCEL,    new CpuCommand(0x40, 0x02, new byte[]{0x05, 0x03, 0x00}) },
            { ECallRequest.CALL_REQUEST_B3_CALL, ECallAction.TERMINATE, new CpuCommand(0x40, 0x02, new byte[]{0x05, 0x04, 0x00}) },

            { ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.NO_ACTION, new CpuCommand(0x40, 0x02, new byte[]{0x06, 0x00, 0x00}) },
            { ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.INIZIATE,  new CpuCommand(0x40, 0x02, new byte[]{0x06, 0x01, 0x00}) },
            { ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.START,     new CpuCommand(0x40, 0x02, new byte[]{0x06, 0x02, 0x00}) },
            { ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.CANCEL,    new CpuCommand(0x40, 0x02, new byte[]{0x06, 0x03, 0x00}) },
            { ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.TERMINATE, new CpuCommand(0x40, 0x02, new byte[]{0x06, 0x04, 0x00}) },

        };

        return Arrays.asList(data);
    }

    @Before
    public void setUp() throws Exception {
        mCommandFactory = new AtlMiCallCommandFactory();
    }

    /**
     * In this test checks that all commands which
     * {@link AtlMiCallCommandFactory#createCallRequestCommand(ECallRequest, ECallAction)} generate
     * is correct for combination {@link ECallRequest} and {@link ECallAction}
     *
     * Expected result: actualCmd should be equal to third item from dataList
     */
    @Test
    public void createCallRequestCommand() {
        CpuCommand actualCmd = mCommandFactory.createCallRequestCommand(mCallRequest, mCallAction);

        /*
         * Checks
         */

        String failPattern = "For ECallRequest: " + mCallRequest.toString() + ", " +
                             "and ECallAction: " + mCallAction.toString() + "; ";

        assertEquals(failPattern + "CMD.CMD are different.",  actualCmd.cmd, mExpectedCmd.cmd);
        assertEquals(failPattern + "CMD.SUB_CMD are different.", actualCmd.subCmd, mExpectedCmd.subCmd);
        assertArrayEquals(failPattern + "CMD.DATA are different.", actualCmd.data, mExpectedCmd.data);
    }
}