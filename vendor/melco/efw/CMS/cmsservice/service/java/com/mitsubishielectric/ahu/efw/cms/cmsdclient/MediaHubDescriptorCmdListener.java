/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;

/** Listens for {@link CmsMsgType#GET_AP_CURRENT_CHANNEL_MSG} command response from cmsd. */
public class MediaHubDescriptorCmdListener extends BaseCmdListener {

    /**
     * Returns result of {@link CmsMsgType#GET_AP_CURRENT_CHANNEL_MSG} command.
     *
     * @param timeout - time of response waiting in milliseconds
     * @return current AP channel
     */
    @NonNull
    public byte[] getResult(int timeout) {
        byte[] result;
        result = getRawMessage(timeout);
        return result;
    }
}
