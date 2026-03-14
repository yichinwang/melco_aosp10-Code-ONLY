/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.tbmcontroller;

import static com.fca.uconnect.managers.ITBMController.STATE_CALL_ATTEMPT_FAIL;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_AUTO_BCALL_LOADING;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_CALLBACK_WAIT;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_CALL_ESTABLISHED;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_CALL_UPGRADE;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_DIALING;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_ENDED;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_FAIL;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_IDLE;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_INCOMING_CALL;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_LOADING;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_MENU;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_NOT_AVAILABLE;
import static com.fca.uconnect.managers.ITBMController.STATE_CALL_SNA;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_ACNCall;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_ASSIST;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_ASSIST_1;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_ASSIST_2;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_ASSIST_3;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_ASSIST_4;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_Callback;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_Concierge;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_ECall;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_IVA;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_NoCall;
import static com.fca.uconnect.managers.ITBMController.TYPE_CALL_SNA;

import java.util.ArrayList;

public class EcallTypeStateDataSet {

    public static class Entry {

        private final int mCallType;

        private final int mCallState;

        private final boolean mIsEcallOngoing;

        public Entry(int callType, int callState, boolean isEcallOngoing) {
            mCallType = callType;
            mCallState = callState;
            mIsEcallOngoing = isEcallOngoing;
        }

        public int getCallType() {
            return mCallType;
        }

        public int getCallState() {
            return mCallState;
        }

        public boolean isIsEcallOngoing() {
            return mIsEcallOngoing;
        }

    }

    public static ArrayList<Entry> getData() {
        return mData;
    }

    private static final ArrayList<Entry> mData = new ArrayList<Entry>() {{
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_NoCall, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_ASSIST, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_Concierge, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_NOT_AVAILABLE, true));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_DIALING, true));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_ATTEMPT_FAIL, true));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_CALL_ESTABLISHED, true));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_FAIL, true));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_ENDED, true));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_CALLBACK_WAIT, true));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_INCOMING_CALL, true));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_LOADING, true));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_ECall, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_Callback, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_NOT_AVAILABLE, true));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_DIALING, true));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_ATTEMPT_FAIL, true));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_CALL_ESTABLISHED, true));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_FAIL, true));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_ENDED, true));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_CALLBACK_WAIT, true));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_INCOMING_CALL, true));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_LOADING, true));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_ACNCall, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_ASSIST_1, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_ASSIST_2, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_ASSIST_3, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_ASSIST_4, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_SNA, STATE_CALL_SNA, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_NOT_AVAILABLE, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_IDLE, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_DIALING, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_ATTEMPT_FAIL, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_CALL_ESTABLISHED, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_FAIL, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_ENDED, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_CALLBACK_WAIT, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_INCOMING_CALL, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_LOADING, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_MENU, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_AUTO_BCALL_LOADING, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_CALL_UPGRADE, false));
        add(new Entry(TYPE_CALL_IVA, STATE_CALL_SNA, false));
    }};

}
