/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;

/** Listens for {@link CmsMsgType#GET_AP_RSSI_MSG} command response from cmsd. */
public class ApGetRssiCmdListener extends BaseCmdListener {

    /**
     * Returns result of {@link CmsMsgType#GET_AP_RSSI_MSG} command.
     *
     * @param timeout - time of response waiting in milliseconds
     * @return output from the iwpriv $AP getRSSI command
     */
    @NonNull
    public byte[] getResult(int timeout) {
        byte[] result;
        result = getRawMessage(timeout);
        return result;
    }
}
