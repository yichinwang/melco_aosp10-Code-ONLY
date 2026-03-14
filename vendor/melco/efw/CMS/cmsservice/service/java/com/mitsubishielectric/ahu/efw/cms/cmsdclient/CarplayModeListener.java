/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

public class CarplayModeListener extends BaseCmdListener {

    /**
     * Returns result of {@link CmsMsgType#REQUEST_USB_CARPLAY_MODE} command.
     *
     * @param timeout - time of response waiting in milliseconds
     * @return <cdoe>true</cdoe> if switch has been performed successfully
     */
    public boolean getResult(int timeout) {
        byte[] payload = getRawMessage(timeout);
        return payload.length == 1 && payload[0] == 0x01;
    }
}
