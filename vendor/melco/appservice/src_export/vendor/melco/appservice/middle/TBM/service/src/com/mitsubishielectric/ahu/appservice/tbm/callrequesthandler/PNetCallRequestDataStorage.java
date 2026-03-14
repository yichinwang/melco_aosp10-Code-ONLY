/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B1_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B2_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B3_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B4_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_E_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_IVA_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_1;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_2;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_3;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_4;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.CallNumber.PHONE_NUMBER_5;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.EndCallType.END_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.EndCallType.NO_END_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.RequestType.ASSIST_CALL_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.RequestType.ASSIST_CALL_REQUEST_CONFIRM;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.RequestType.E_CALL_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.RequestType.IVA_CALL_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.RequestType.NO_CALL_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.CANCEL;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.INIZIATE;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.NO_ACTION;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.START;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.TERMINATE;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig;

import java.util.HashMap;
import java.util.Map;

public final class PNetCallRequestDataStorage {

    private final Map<PNetCallRequestPair, byte[]> mCallRequestDataMap = new HashMap<>();

    public PNetCallRequestDataStorage(EACallButtonConfig aCallButtonConfig) {
        initDataMap(aCallButtonConfig);
    }

    private void initDataMap(EACallButtonConfig aCallButtonConfig) {
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_NO_CALL, NO_ACTION),
                new byte[] { NO_CALL_REQUEST, NO_END_REQUEST, NO_CALL });

        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_E_CALL, INIZIATE),
                new byte[] { E_CALL_REQUEST, NO_END_REQUEST, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_E_CALL, CANCEL),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_E_CALL, TERMINATE),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });

        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_IVA_CALL, INIZIATE),
                new byte[] { IVA_CALL_REQUEST, NO_END_REQUEST, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_IVA_CALL, START),
                new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_IVA_CALL, CANCEL),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_IVA_CALL, TERMINATE),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });

        if (aCallButtonConfig == EACallButtonConfig.REMOTE_TBM_DIRECT
                || aCallButtonConfig == EACallButtonConfig.HARD_WIRED_TBM_DIRECT) {
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, NO_CALL });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B1_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, NO_CALL });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B2_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, NO_CALL });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B3_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, NO_CALL });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B4_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, NO_CALL });

            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, NO_CALL });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B1_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, NO_CALL });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B2_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, NO_CALL });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B3_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, NO_CALL });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B4_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, NO_CALL });
        } else {
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, PHONE_NUMBER_1 });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B1_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, PHONE_NUMBER_2 });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B2_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, PHONE_NUMBER_3 });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B3_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, PHONE_NUMBER_4 });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B4_CALL, INIZIATE),
                    new byte[] { ASSIST_CALL_REQUEST, NO_END_REQUEST, PHONE_NUMBER_5 });

            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, PHONE_NUMBER_1 });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B1_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, PHONE_NUMBER_2 });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B2_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, PHONE_NUMBER_3 });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B3_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, PHONE_NUMBER_4 });
            mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B4_CALL, START),
                    new byte[] { ASSIST_CALL_REQUEST_CONFIRM, NO_END_REQUEST, PHONE_NUMBER_5 });
        }

        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B_CALL, CANCEL),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B1_CALL, CANCEL),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B2_CALL, CANCEL),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B3_CALL, CANCEL),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B4_CALL, CANCEL),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });

        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B_CALL, TERMINATE),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B1_CALL, TERMINATE),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B2_CALL, TERMINATE),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B3_CALL, TERMINATE),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
        mCallRequestDataMap.put(new PNetCallRequestPair(CALL_REQUEST_B4_CALL, TERMINATE),
                new byte[] { NO_CALL_REQUEST, END_CALL, NO_CALL });
    }

    public byte[] getCallRequestData(PNetCallRequestPair callRequestPair) {
        return mCallRequestDataMap.get(callRequestPair);
    }
}
