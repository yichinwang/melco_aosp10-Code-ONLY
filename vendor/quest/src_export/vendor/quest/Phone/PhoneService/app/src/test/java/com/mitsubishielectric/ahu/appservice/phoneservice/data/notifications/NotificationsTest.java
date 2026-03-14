package com.mitsubishielectric.ahu.appservice.phoneservice.data.notifications;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
/**
 * @brief Class used to test Notification class
 */
public class NotificationsTest {

    /**
     * Instance of Notifications
     */
    private Notifications mNotifications;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setup() throws Exception {
        mNotifications=new Notifications();

    }
    /**
     * @brief  test case to run GetNotificationId
     */
    @Test
    public void test_getNotificationId() {
        Assert.assertNotEquals(null,mNotifications.getNotificationId());
    }

    /**
     * @brief  test case to run SetNotificationId
     */
    @Test
    public void test_setNotificationId() {
        mNotifications.setNotificationId(2);
    }

    /**
     * @brief  test case to run GetDeviceID
     */
    @Test
    public void test_getDeviceId() {
        Assert.assertEquals(null,mNotifications.getDeviceId());
    }

    /**
     * @brief  test case to run SetDeviceId
     */
    @Test
    public void test_setDeviceId() {
        mNotifications.setDeviceId("DeviceId");
    }
}

