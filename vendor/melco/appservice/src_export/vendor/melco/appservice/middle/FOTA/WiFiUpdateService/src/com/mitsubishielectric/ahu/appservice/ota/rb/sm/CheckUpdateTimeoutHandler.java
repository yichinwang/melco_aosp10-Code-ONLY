/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import java.util.concurrent.TimeUnit;

public class CheckUpdateTimeoutHandler extends TimeOutHandler {
    // Maximum time to wait of response from server about update availability
    private final static int MAX_ELAPSED_TIME_SECONDS = 30;

    public CheckUpdateTimeoutHandler(FOTAStateMachine sm) {
        super(sm, MAX_ELAPSED_TIME_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public void onTimeOut() {
        getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_ESTIMATED_UPDATE_CHECK_TIME_PASSED);
    }
}
