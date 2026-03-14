package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({BhBcm1StatusNotification.class, AbstractCommand.class})
@PowerMockIgnore("org.mockito.*")
public class BhBcm1StatusNotificationTest {
    /**
     * Variable to store object of BhBcm1StatusNotification.
     */
    BhBcm1StatusNotification mBhBcm1StatusNotification;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mBhBcm1StatusNotification = new BhBcm1StatusNotification();
    }
    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        BhBcm1StatusNotification result = new BhBcm1StatusNotification();
        Assert.assertNotNull(result);
    }
}