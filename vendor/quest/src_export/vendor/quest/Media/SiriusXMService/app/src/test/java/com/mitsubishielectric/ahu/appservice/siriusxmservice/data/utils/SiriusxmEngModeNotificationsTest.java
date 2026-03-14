/*
 * @file      SiriusxmEngModeNotificationsTest.java
 * @brief     SiriusXM testing class file for SiriusxmEngModeNotifications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;


import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Handler;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.EngModeInfo;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockitoAnnotations;

/**
 * @brief SiriusXM testing class file for SiriusxmEngModeNotificationsTest.
 */
public class SiriusxmEngModeNotificationsTest {

    /**
     * Member variable for keeping the SiriusxmEngModeNotifications instance
     */
    private SiriusxmEngModeNotifications siriusxmEngModeNotifications;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test onNotifyEngModeParamsUpdate.
     */
    @Test
    public void testOnNotifyEngModeParamsUpdate() throws Exception {
        Handler handler = mock(Handler.class);
        siriusxmEngModeNotifications = new SiriusxmEngModeNotifications(handler);
        EngModeInfo engModeInfo = mock(EngModeInfo.class);
        siriusxmEngModeNotifications.onNotifyEngModeParamsUpdate(engModeInfo);
    }
}