/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import java.util.concurrent.TimeUnit;

public class ReportTimeoutHandler extends TimeOutHandler {
    private final static long MAX_ELAPSED_TIME = 3;

    public ReportTimeoutHandler(FOTAStateMachine sm) {
        super(sm, MAX_ELAPSED_TIME, TimeUnit.MINUTES);
    }

    @Override
    public void onTimeOut() {
        getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_ESTIMATED_REPORTING_TIME_PASSED);
    }
}
