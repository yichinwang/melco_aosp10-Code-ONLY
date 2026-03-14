package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;


import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief  This file contains the Junit test cases for TimeAndDate class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({SwcMarketChangeNotification.class})

public class SwcMarketChangeNotificationTest {

    /**
     * Variable to store mocked object of TimeDateNotificationForPNet.
     */
    SwcMarketChangeNotification swcMarketChangeNotification;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        swcMarketChangeNotification = new SwcMarketChangeNotification();
    }

    /**
     * Method to test to get and set the swcMarketChangeNotification.
     */
    @Test
    public void testTimeDateNotificationForPNet() {
        swcMarketChangeNotification = new SwcMarketChangeNotification();
    }
}
