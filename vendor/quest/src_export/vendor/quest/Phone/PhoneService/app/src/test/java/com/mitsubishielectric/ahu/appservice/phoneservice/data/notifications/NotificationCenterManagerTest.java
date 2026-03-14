/**
 * @file        NotificationCenterManagerTest.java
 * @brief       This class handles the Notification management
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.widget.RemoteViews;

import androidx.core.content.ContextCompat;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.mockito.Mockito.*;

/**
 * @brief Class used to test NotificationCenterManager
 */
public class NotificationCenterManagerTest {

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of NotificationManager
     */
    @Mock
    NotificationManager mNotificationManager;

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of NotificationCenterManager
     */
    NotificationCenterManager notificationCenterManager;

    /**
     * Represent PendingIntent.
     */
    @Mock
    PendingIntent mContentIntent;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        notificationCenterManager=new NotificationCenterManager(null,"ChannelID","ChannelName","ChannelDescription");
        Field notificationManager=NotificationCenterManager.class.getDeclaredField("mNotificationManager");
        notificationManager.setAccessible(true);
        notificationManager.set(notificationCenterManager,mNotificationManager);
    }

    /**
     * @brief Test case to test the Method to show a basic default notification
     */
    @Test
    public void test_showNotification_basicDefault() throws Exception {
        try {
            notificationCenterManager.showNotification(0, 0, "title", "subTitle", mContentIntent);
        }
        catch (Exception ex){
            TraceLog.exceptionLog("Exception in ShowNotification method to show a basic default notification", ex);

        }
    }

    /**
     * @brief Test case to test the Method to show a basic default notification with title null.
     */
    @Test
    public void test_showNotification_basicDefaultTitlenull() throws Exception {
        try {
            notificationCenterManager.showNotification(0, 0, null, "subTitle", mContentIntent);
        }
        catch (Exception ex){
            TraceLog.exceptionLog("Exception in ShowNotification method to show a basic default notification", ex);

        }
    }

    /**
     * @brief Test case to test the Method to show a basic notification with an action button
     */
    @Test
    public void test_showNotification_basicWithAction() throws Exception {
        try {
            int result = notificationCenterManager.showNotification(0, "title",
                    "subTitle", mContentIntent, new CustomNotificationAction(0,
                            "actionText", null));
            Assert.assertEquals(0, result);
        } catch (Exception ex) {
            TraceLog.exceptionLog("Exception in ShowNotification method to show a basic notification with an action button", ex);
        }
    }

    /**
     * @brief Test case to test the Method to show a basic notification with multiple actions
     */
    @Test
    public void test_showNotification_basicWithMultipleAction() throws Exception {
        try {
            int result = notificationCenterManager.showNotification(0, "title",
                    "subTitle", mContentIntent, Arrays.<CustomNotificationAction>asList(new
                            CustomNotificationAction(0, "actionText", null)));
            Assert.assertEquals(0, result);
        } catch (Exception ex) {
            TraceLog.exceptionLog("Exception in ShowNotification method to show a basic notification with multiple actions", ex);
        }
    }

    /**
     * @brief Test case to test the Method to show a custom notification with Remoteviews
     */
    @Test
    public void test_showNotification_customRemotViews() throws Exception {
        try {

            Field context = NotificationCenterManager.class.getDeclaredField("mContext");
            context.setAccessible(true);
            context.set(notificationCenterManager, mContext);
            int result = notificationCenterManager.showNotification(22, "title", "subTitle", null, new RemoteViews((RemoteViews)null));

        } catch (Exception ex) {
            TraceLog.exceptionLog("Exception in ShowNotification method  to show a custom notification with Remoteviews", ex);
        }

    }
    /**
     * @brief Test case to test the Method to cancel an existing notification
     */
    @Test
    public void test_cancelNotitifcation() throws Exception {

        notificationCenterManager.cancelNotitifcation(null, 0);
    }

    /**
     * @brief Test case to test the Method createNotificationChannel
     */
    @Test
    public void test_createNotificationChannel() throws Exception {
        Method method = NotificationCenterManager.class.getDeclaredMethod("createNotificationChannel", String.class, String.class);
        method.setAccessible(true);
        Context context = mock(Context.class);
        Field field = NotificationCenterManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(notificationCenterManager, context);
        Field field1 = NotificationCenterManager.class.getDeclaredField("mNotificationManager");
        field1.setAccessible(true);
        NotificationChannel channel = mock(NotificationChannel.class);
        channel.setDescription("BBB");
        channel.setShowBadge(true);
        PowerMockito.whenNew(NotificationChannel.class).withAnyArguments().thenReturn(channel);
        NotificationManager notificationManager = mock(NotificationManager.class);
        when(context.getSystemService(NotificationManager.class)).thenReturn(notificationManager);
        field1.set(notificationCenterManager, notificationManager);
        method.invoke(notificationCenterManager, "AAA", "BBB");
    }
}

