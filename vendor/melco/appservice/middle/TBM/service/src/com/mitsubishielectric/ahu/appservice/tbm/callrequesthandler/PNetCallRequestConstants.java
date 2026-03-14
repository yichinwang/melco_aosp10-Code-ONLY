/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

public final class PNetCallRequestConstants {

    public static final int PNET_CALL_REQUEST_CMD = 0x40;
    public static final int PNET_CALL_REQUEST_SUB_CMD = 0x0D;

    public static class RequestType {

        public static final byte NO_CALL_REQUEST = 0;
        public static final byte E_CALL_REQUEST = 1;
        public static final byte ASSIST_CALL_REQUEST = 2;
        public static final byte IVA_CALL_REQUEST = 3;
        public static final byte ASSIST_CALL_REQUEST_CONFIRM = 4;
        public static final byte SNA = 7;

        private RequestType() {
        }
    }

    public static class EndCallType {

        public static final byte NO_END_REQUEST = 0;
        public static final byte END_CALL = 1;

        private EndCallType() {
        }
    }

    public static class CallNumber {

        public static final byte NO_CALL = 0;
        public static final byte PHONE_NUMBER_1 = 1;
        public static final byte PHONE_NUMBER_2 = 2;
        public static final byte PHONE_NUMBER_3 = 3;
        public static final byte PHONE_NUMBER_4 = 4;
        public static final byte PHONE_NUMBER_5 = 5;
        public static final byte PHONE_NUMBER_6 = 6;
        public static final byte PHONE_NUMBER_7 = 7;

        private CallNumber() {
        }
    }

    private PNetCallRequestConstants() {
    }
}
