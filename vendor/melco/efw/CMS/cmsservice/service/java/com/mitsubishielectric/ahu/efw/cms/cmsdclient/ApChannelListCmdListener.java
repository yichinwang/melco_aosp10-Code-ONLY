/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ApCurrentChannelCmdListenerEnum.GET_RESULT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.AP_CURRENT_CHANNEL_CMD_LISTENER;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Arrays;

/** Listens for {@link CmsMsgType#GET_AP_CHANNEL_LIST_MSG} command response from cmsd. */
public class ApChannelListCmdListener extends BaseCmdListener {

    private static final LogdogCMS mLog = new LogdogCMSImpl(AP_CURRENT_CHANNEL_CMD_LISTENER);

    /**
     * Returns result of {@link CmsMsgType#GET_AP_CHANNEL_LIST_MSG} command.
     *
     * @param timeout - time of response waiting in milliseconds
     * @return list of available AP channels in int[] representation
     */
    @NonNull
    public int[] getResult(int timeout) {
        int[] result = new int[0];
        byte[] payload = getRawMessage(timeout);
        mLog.m(GET_RESULT, "payload: " + Arrays.toString(payload));
        if (payload.length > 1) {
            int status = Byte.toUnsignedInt(payload[0]);
            if (status == CommandExecutionStatus.OK.toByte()) {
                result = new int[payload.length - 1];

                byte[] clearPayload = Arrays.copyOfRange(payload, 1, payload.length);
                for (int i = 0; i < clearPayload.length; i++) {
                    result[i] = Byte.toUnsignedInt(clearPayload[i]);
                }
            }
        }
        return result;
    }
}
