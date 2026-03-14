/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SPRP_WRONG_MESSAGE_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SPRP_WRONG_START_SEQUENCE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is intended to parse response to set request from TBM.
 * This validates start frame sequence, message ID and compares data byte with
 * value that means success.
 */
public final class SetPasswordResponseParser {
    private static final int SET_RESPONSE_SIZE = 6;
    private static final int SET_RESPONSE_MESSAGE_ID = 0x03;
    private static final int SET_RESPONSE_SUCCESSFUL = 0x01;

    private final byte[] mBytes = new byte[SET_RESPONSE_SIZE];

    private int cursor = 0;

    public void addBytes(byte[] bytes) {
        int i = 0;
        int bytesToCopy = bytes.length + cursor < SET_RESPONSE_SIZE ?
                bytes.length : SET_RESPONSE_SIZE - cursor;
        for (; i < bytesToCopy; i++) {
            mBytes[cursor + i] = bytes[i];
        }
        cursor += i;
    }

    public boolean setResponseReady() {
        return cursor == SET_RESPONSE_SIZE;
    }

    public boolean result() {
        // check start frame sequence
        for (int i = 0; i < 4; i++) {
            if (mBytes[i] != 0) {
                MLog.w(TBM_FUNCTION_ID, SPRP_WRONG_START_SEQUENCE);
                return false;
            }
        }

        // check message ID
        if (mBytes[4] != SET_RESPONSE_MESSAGE_ID) {
            MLog.w(TBM_FUNCTION_ID, SPRP_WRONG_MESSAGE_ID);
            return false;
        }

        // check if result true or false
        return mBytes[5] == SET_RESPONSE_SUCCESSFUL;
    }
}
