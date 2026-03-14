/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_ATTEMPT_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALLBACK_WAIT;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_ENDED;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_ESTABLISHED;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_UPGRADE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_DIALING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_INCOMING_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_LOADING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_MENU;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_SNA;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ACNCALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST_1;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST_2;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST_3;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST_4;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_CONCIERGE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ECALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_IVA;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_SNA;

import java.util.HashSet;
import java.util.Set;

public final class IgnoredCallStateStorage {

    private static Set<CallStatePair> sIgnoredCallStates = new HashSet<>();

    static {
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_CALL_NOT_AVAILABLE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_IDLE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_DIALING));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_ATTEMPT_FAIL));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_CALL_ESTABLISHED));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_CALL_FAIL));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_CALL_ENDED));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_CALLBACK_WAIT));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_INCOMING_CALL));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_LOADING));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_MENU));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_CALL_UPGRADE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_SNA, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_NO_CALL, STATE_CALL_DIALING));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_NO_CALL, STATE_CALL_ATTEMPT_FAIL));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_NO_CALL, STATE_CALL_CALL_ESTABLISHED));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_NO_CALL, STATE_CALL_CALL_FAIL));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_NO_CALL, STATE_CALL_CALL_ENDED));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_NO_CALL, STATE_CALL_INCOMING_CALL));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_NO_CALL, STATE_CALL_LOADING));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_NO_CALL, STATE_CALL_CALL_UPGRADE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_NO_CALL, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST, STATE_CALL_CALL_UPGRADE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_CONCIERGE, STATE_CALL_CALL_UPGRADE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_CONCIERGE, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ECALL, STATE_CALL_IDLE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ECALL, STATE_CALL_MENU));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ECALL, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ACNCALL, STATE_CALL_IDLE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ACNCALL, STATE_CALL_MENU));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ACNCALL, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST_1, STATE_CALL_CALL_UPGRADE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST_1, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST_2, STATE_CALL_CALL_UPGRADE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST_2, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST_3, STATE_CALL_CALL_UPGRADE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST_3, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST_4, STATE_CALL_CALL_UPGRADE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_ASSIST_4, STATE_CALL_SNA));

        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_IVA, STATE_CALL_CALL_UPGRADE));
        sIgnoredCallStates.add(new CallStatePair(TYPE_CALL_IVA, STATE_CALL_SNA));
    }

    private IgnoredCallStateStorage() {
    }

    public static boolean contains(CallStatePair callStatePair) {
        return sIgnoredCallStates.contains(callStatePair);
    }
}
