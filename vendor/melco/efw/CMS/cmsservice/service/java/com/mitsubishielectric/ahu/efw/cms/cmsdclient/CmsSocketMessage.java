/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** Represents structure of socket message for communication with cmsd. */
public class CmsSocketMessage {

    private static final int HEADER_SIZE = 4;
    /** {@link CmsMsgType} of socket message. */
    private CmsMsgType mType;
    /** Socket message payload. */
    private byte[] mPayloadResult;

    public CmsSocketMessage(@NonNull byte[] payload) {
        initMessage(payload);
    }

    public CmsSocketMessage(@NonNull CmsMsgType type) {
        this(addHeader(new byte[] {type.toByte()}));
    }

    /**
     * Checks if byte array is null or empty.
     *
     * @param array - byte array to check
     * @return true is array is null or empty, false otherwise
     */
    private static boolean isEmpty(@NonNull byte[] array) {
        return array.length == 0;
    }

    /**
     * Checks if byte array size is correct.
     *
     * @param array - byte array to check
     * @return true is array has correct length declared in first 4 bytes
     */
    private static boolean isSizeCorrect(@NonNull byte[] array) {
        return array.length == HEADER_SIZE + getSize(array);
    }

    /**
     * Returns declared byte array size from header.
     *
     * @param array - input byte array
     * @return declared byte array size
     */
    private static int getSize(@NonNull byte[] array) {
        return ByteBuffer.wrap(array).getInt();
    }

    /**
     * Adds the length of the input byte array.
     *
     * @param array - byte array to transform
     * @return inputs a byte array with its length at the beginning
     */
    private static byte[] addHeader(byte[] array) {
        return ByteBuffer.allocate(array.length + HEADER_SIZE)
                .putInt(array.length)
                .put(array)
                .array();
    }

    /**
     * Removes the length of the input byte array.
     *
     * @param array - byte array to transform
     * @return inputs a byte array without its length at the beginning
     */
    private static byte[] removeHeader(byte[] array) {
        byte[] result = new byte[array.length - HEADER_SIZE];
        System.arraycopy(array, HEADER_SIZE, result, 0, array.length - HEADER_SIZE);
        return result;
    }

    /** @return type of socket message */
    @NonNull
    public CmsMsgType getType() {
        return mType;
    }

    /** @return message payload */
    @NonNull
    public byte[] getPayload() {
        return mPayloadResult;
    }

    /**
     * Performs message payload setting in synchronized block. Notifies payload lock about payload
     * updating.
     *
     * @param payload - payload to set
     */
    public void setPayload(@NonNull byte[] payload) {
        mPayloadResult = payload;
    }

    /**
     * Converts socket message to raw byte array. First byte of array is appropriate {@link
     * CmsMsgType}, the rest is payload.
     *
     * @return socket message in byte array representation
     */
    @NonNull
    public byte[] toByteArray() {
        byte[] result;
        if (isEmpty(mPayloadResult)) {
            result = new byte[] {mType.toByte()};
        } else {
            result = new byte[mPayloadResult.length + 1];
            result[0] = mType.toByte();
            System.arraycopy(mPayloadResult, 0, result, 1, mPayloadResult.length);
        }
        return addHeader(result);
    }

    /**
     * Initializes socket message according to passed raw data. First byte of array is appropriate
     * {@link CmsMsgType}, the rest is payload.
     *
     * @param payload - raw data for {@link CmsSocketMessage} building
     */
    private void initMessage(@NonNull byte[] payload) {
        if (isEmpty(payload) || !isSizeCorrect(payload)) {
            mType = CmsMsgType.INVALID_MSG;
            mPayloadResult = payload;
        } else {
            payload = removeHeader(payload);
            mType = CmsMsgType.fromByte(payload[0]);
            mPayloadResult = new byte[payload.length - 1];
            if (mPayloadResult.length != 0) {
                System.arraycopy(payload, 1, mPayloadResult, 0, mPayloadResult.length);
            }
        }
    }

    public static List<CmsSocketMessage> getMessageList(byte[] payload) {
        List<CmsSocketMessage> result = new ArrayList<>();
        if (payload.length > HEADER_SIZE) {
            int size = getSize(payload) + HEADER_SIZE;
            byte[] msgFrame = new byte[size];
            byte[] tail = new byte[payload.length - msgFrame.length];
            System.arraycopy(payload, 0, msgFrame, 0, size);
            System.arraycopy(payload, size, tail, 0, payload.length - size);

            CmsSocketMessage msg = new CmsSocketMessage(msgFrame);
            result.add(msg);

            List<CmsSocketMessage> nextMsg = getMessageList(tail);
            result.addAll(nextMsg);
        }
        return result;
    }
}
