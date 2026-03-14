/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B2_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B3_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_2;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_3;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_4;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.EndCallType.NO_END_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.RequestType.ASSIST_CALL_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig.HARD_WIRED_HU_SELECTION;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig.HARD_WIRED_TBM_DIRECT;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig.REMOTE_HU_SELECTION;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig.REMOTE_TBM_DIRECT;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.INIZIATE;

import org.junit.Assert;
import org.junit.Test;

public class PNetCallRequestDataStorageTest {

    @Test
    public void testGetCallRequestDataTbmDirectHandling() {
        PNetCallRequestDataStorage storage = new PNetCallRequestDataStorage(HARD_WIRED_TBM_DIRECT);
        PNetCallRequestPair pair = new PNetCallRequestPair(CALL_REQUEST_B_CALL, INIZIATE);
        byte[] expectedData = new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, NO_CALL };
        Assert.assertArrayEquals(expectedData, storage.getCallRequestData(pair));
    }

    @Test
    public void testGetCallRequestDataTbmDirectHandlingRemote() {
        PNetCallRequestDataStorage storage = new PNetCallRequestDataStorage(REMOTE_TBM_DIRECT);
        PNetCallRequestPair pair = new PNetCallRequestPair(CALL_REQUEST_B3_CALL, INIZIATE);
        byte[] expectedData = new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, NO_CALL };
        Assert.assertArrayEquals(expectedData, storage.getCallRequestData(pair));
    }

    @Test
    public void testGetCallRequestDataHuSelection() {
        PNetCallRequestDataStorage storage =
                new PNetCallRequestDataStorage(HARD_WIRED_HU_SELECTION);
        PNetCallRequestPair pair = new PNetCallRequestPair(CALL_REQUEST_B3_CALL, INIZIATE);
        byte[] expectedData = new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, PHONE_NUMBER_4 };
        Assert.assertArrayEquals(expectedData, storage.getCallRequestData(pair));
    }

    @Test
    public void testGetCallRequestDataHuSelectionRemote() {
        PNetCallRequestDataStorage storage = new PNetCallRequestDataStorage(REMOTE_HU_SELECTION);
        PNetCallRequestPair pair = new PNetCallRequestPair(CALL_REQUEST_B2_CALL, INIZIATE);
        byte[] expectedData = new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, PHONE_NUMBER_3 };
        Assert.assertArrayEquals(expectedData, storage.getCallRequestData(pair));
    }
}
