/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;
import java.util.List;

/** Provides high-level API for native socket operations to CmsdClient. */
public class JniConnector implements IJniConnector {

    /** Wrapper for calls to native methods from JNI library. */
    private final IJniCallWrapper mCallWrapper;

    public JniConnector(@NonNull IJniCallWrapper wrapper) {
        mCallWrapper = wrapper;
    }

    /** {@link IJniConnector#writeMessage(CmsSocketMessage)} */
    @Override
    public void writeMessage(@NonNull CmsSocketMessage message) {
        mCallWrapper.writeRawMessage(message.toByteArray());
    }

    /** {@link IJniConnector#readMessageList()} */
    @Override
    @NonNull
    public List<CmsSocketMessage> readMessageList() {
        byte[] data = mCallWrapper.readRawMessage();
        return CmsSocketMessage.getMessageList(data);
    }
}
