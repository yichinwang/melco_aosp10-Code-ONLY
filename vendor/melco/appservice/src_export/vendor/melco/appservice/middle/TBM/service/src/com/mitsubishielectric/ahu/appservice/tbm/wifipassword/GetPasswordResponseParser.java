/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.GPRP_WRONG_MESSAGE_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.GPRP_WRONG_START_SEQUENCE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class in intended to parse get password response packet received from TBM.
 * This validates packet header, message id and converts received bytes to ASCII string
 * with received size.
 */
public final class GetPasswordResponseParser {

    private static final int MAX_GET_RESPONSE_SIZE = 261;
    private static final int GET_RESPONSE_MESSAGE_ID = 0x01;
    private static final int HEADER_OFFSET = 6;

    private final byte[] mBytes = new byte[MAX_GET_RESPONSE_SIZE];

    private int mCursor = 0;
    private int mDataSize = -1;
    private boolean mHeaderValidated = false;
    private boolean mResultReady = false;

    public void addBytes(byte[] bytes) {
        int i = 0;
        int bytesToCopy = (bytes.length + mCursor < MAX_GET_RESPONSE_SIZE) ?
                bytes.length : (MAX_GET_RESPONSE_SIZE - mCursor);
        for (; i < bytesToCopy; i++) {
            mBytes[mCursor + i] = bytes[i];
        }
        mCursor += i;

        // 6 or more bytes were received and now it's time to validate header
        if (!mHeaderValidated && mCursor >= HEADER_OFFSET) {
            validateHeader();
        }
        if (mCursor >= HEADER_OFFSET + mDataSize) {
            mResultReady = true;
        }
    }

    private void validateHeader() {
        mHeaderValidated = true;

        // check start frame sequence
        for (int i = 0; i < 4; i++) {
            if (mBytes[i] != 0) {
                MLog.w(TBM_FUNCTION_ID, GPRP_WRONG_START_SEQUENCE);
                mResultReady = true;
                return;
            }
        }

        // check message ID
        if (mBytes[4] != GET_RESPONSE_MESSAGE_ID) {
            MLog.w(TBM_FUNCTION_ID, GPRP_WRONG_MESSAGE_ID);
            mResultReady = true;
            return;
        }

        // store data size
        mDataSize = mBytes[5];
        if (mDataSize == 0) {
            mResultReady = true;
        }
    }


    public boolean getResponseReady() {
        return mResultReady;
    }

    public String result() {
        if (mDataSize == -1) {
            return null;
        }
        byte[] data = Arrays.copyOfRange(mBytes, HEADER_OFFSET, HEADER_OFFSET + mDataSize);
        String result = new String(data, StandardCharsets.US_ASCII);
        return result;
    }
}
