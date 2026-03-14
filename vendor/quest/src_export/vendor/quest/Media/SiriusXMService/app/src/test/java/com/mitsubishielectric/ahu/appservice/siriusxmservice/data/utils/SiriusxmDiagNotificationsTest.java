/*
 * @file      SiriusxmDiagNotificationsTest.java
 * @brief     SiriusXM testing class file for SiriusxmDiagNotifications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.Handler;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @brief Junit Test class for SiriusxmDiagNotifications.
 */
public class SiriusxmDiagNotificationsTest {

    /**
     * Member variable for keeping the instance of Handler.
     */
    @Mock
    Handler mDiagnosticHandler;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of SiriusxmDiagNotifications.
     */
    @InjectMocks
    SiriusxmDiagNotifications siriusxmDiagNotifications;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test onNotifyIndicationCode.
     */
    @Test
    public void testOnNotifyIndicationCode() throws Exception {
        siriusxmDiagNotifications.onNotifyIndicationCode(0);
    }

    /**
     * @brief Method to test onNotifyPellet.
     */
    @Test
    public void testOnNotifyPellet() throws Exception {
        siriusxmDiagNotifications.onNotifyPellet(new int[]{0});
    }
}
