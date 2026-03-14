/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.os.Handler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Handler.class, FOTAStateMachine.class})
public class ReportTimeoutHandlerTest {
    @Mock private FOTAStateMachine mockFotaStateMachine;
    private ReportTimeoutHandler mReportTimeoutHandler;

    @Before
    public void setUp() {
        mReportTimeoutHandler = new ReportTimeoutHandler(mockFotaStateMachine);
    }

    @Test
    public void onTimeOut(){
        mReportTimeoutHandler.onTimeOut();
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_ESTIMATED_REPORTING_TIME_PASSED);
    }
}
