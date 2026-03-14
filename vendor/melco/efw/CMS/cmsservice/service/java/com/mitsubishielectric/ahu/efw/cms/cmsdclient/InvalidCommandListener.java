/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.InvalidCommandListenerEnum.HANDLE_MESSAGE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.INVALID_COMMAND_LISTENER;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Arrays;

/** Base abstract class for command response listeners. */
public class InvalidCommandListener implements ICmsdSocketListener {

    private static final LogdogCMS mLog = new LogdogCMSImpl(INVALID_COMMAND_LISTENER);

    // there is no another way to achieve needed functionality
    @SuppressWarnings("squid:S899")
    public InvalidCommandListener() {
        // TODO document why this constructor is empty
    }

    /** {@link ICmsdSocketListener#handleMessage(CmsSocketMessage)} */
    @Override
    public void handleMessage(@NonNull CmsSocketMessage receivedMessage) {
        byte[] byteArray = receivedMessage.toByteArray();
        mLog.w(HANDLE_MESSAGE, "size: " + byteArray.length + "data: " + Arrays.toString(byteArray));
    }
}
