/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ApCurrentChannelCmdListenerEnum.GET_RESULT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.AP_CURRENT_CHANNEL_CMD_LISTENER;

import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Arrays;

/** Listens for {@link CmsMsgType#GET_AP_CURRENT_CHANNEL_MSG} command response from cmsd. */
public class ApCurrentChannelCmdListener extends BaseCmdListener {

    /** Default value for current AP channel. */
    public static final int INVALID_AP_CHANNEL_NUMBER = 0;

    private static final LogdogCMS mLog = new LogdogCMSImpl(AP_CURRENT_CHANNEL_CMD_LISTENER);

    /**
     * Returns result of {@link CmsMsgType#GET_AP_CURRENT_CHANNEL_MSG} command.
     *
     * @param timeout - time of response waiting in milliseconds
     * @return current AP channel
     */
    public int getResult(int timeout) {
        int result = INVALID_AP_CHANNEL_NUMBER;
        byte[] payload = getRawMessage(timeout);
        mLog.m(GET_RESULT, "payload: " + Arrays.toString(payload));
        if (payload.length == 2) {
            int status = Byte.toUnsignedInt(payload[0]);
            if (status == CommandExecutionStatus.OK.toByte()) {
                result = Byte.toUnsignedInt(payload[1]);
            }
        }
        return result;
    }
}
