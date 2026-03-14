/**
 * @file       MediaStatusBarManagerTest.java
 * @brief      This file contains test implementation of MediaStatusBarManager class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Resmi T.M
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.statusbar;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static androidx.constraintlayout.widget.Constraints.TAG;
import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for MediaStatusBarManager class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, StatusBarSupport.class, MediaStatusBarManager.class, MediaUtils.class
})

public class MediaStatusBarManagerTest {


    /**
     * Variable to store MediaStatusBarManager
     */
    MediaStatusBarManager mMediaStatusBarManager;

    /**
     * Variable to store mock object of LogUtility
     */
    @Mock
    LogUtility mLogUtility;


    /**
     * Variable to lock statusBar object .
     */@Mock
    private  Object mStatusBarUpdateLock;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of remoteview
     */
    @Mock
    RemoteViews remoteViews;

    /**
     * Variable to store mock object of PendingIntent
     */
    @Mock
    PendingIntent mPendingIntent;

    /**
     * Variable to store mock object of Icon
     */

    //@Mock
    Icon mIcon;

    /**
     * Varible to store mock object of Pending intent
     */
    @Mock
    PendingIntent mPendingintent;

    /**
     * Mock variable to store the object of StatusBarSupport
     **/
    @Mock
    private StatusBarSupport mStatusBarSupport;

    /**
     * Mock variable to store object of StatusBarSupport.OnInitializedListener
     */
    @Mock
    private StatusBarSupport.OnInitializedListener onInitializedListener;

    /**
     * @brief Method to be called before a test case
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(StatusBarSupport.class);
        PowerMockito.mockStatic(MediaUtils.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(PendingIntent.class).withAnyArguments().thenReturn(mPendingintent);
        mMediaStatusBarManager = MediaStatusBarManager.getInstance();
        FieldSetter.setField(mMediaStatusBarManager, mMediaStatusBarManager.getClass().getDeclaredField("mContext"),mContext);
        FieldSetter.setField(mMediaStatusBarManager, mMediaStatusBarManager.getClass().getDeclaredField("mStatusBarSupport"),mStatusBarSupport);
    }

    /**
     * Method to test initStatusbar method
     */
    @Test
    public void test_initStatusBar() {
        mMediaStatusBarManager.initStatusBar(mContext);
    }


    /**
     * Method to test initStatusbar method
     */
    @Test
    public void test_initStatusBar_null() {
        mMediaStatusBarManager.initStatusBar(null);
    }


    /**
     * Method to test addStatusBarInfoView for announcement
     */
    @Test
    public void test_addStatusBarInfoViewForAnnouncement() {
        Whitebox.getInternalState(mMediaStatusBarManager, "mStatusBarSupport");
        mMediaStatusBarManager.addStatusBarInfoView(remoteViews);
    }

    /**
     * Method to test addStatusBarInfoView for announcement
     */
    @Test
    public void test_addStatusBarInfoViewForAnnouncement_null() {
        mMediaStatusBarManager.addStatusBarInfoView(null);
    }

    /**
     * Method to test removeStatusBarInfoView
     */
    @Test
    public void removeStatusBarInfoView() {
        mMediaStatusBarManager.removeStatusBarInfoView(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
    }

    /**
     * Method to test removeStatusBarInfoView
     */
    @Test
    public void removeStatusBarInfoView_2() {
        mMediaStatusBarManager.removeStatusBarInfoView(remoteViews);
    }


    /**
     * Method to test removeStatusBarInfoView
     */
    @Test
    public void test_addStatusBarInfoView_2() {
        mMediaStatusBarManager.addStatusBarInfoView(null,MediaConstants.MediaStatusBarType.AUDIO_MUTED);
        mMediaStatusBarManager.addStatusBarInfoView(remoteViews,MediaConstants.MediaStatusBarType.AUDIO_MUTED);
    }


    /**
     * Method to test setStatusBarStyle
     */
    @Test
    public void setStatusBarStyle() {
        mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);

        Whitebox.setInternalState(mMediaStatusBarManager, "mStatusBarSupport", (Object[]) null);
        mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
    }

    /**
     * Method to test getStatusBarPriority
     */
    @Test
    public void getStatusBarPriority_songInfo() {
        mMediaStatusBarManager.getStatusBarPriority(MediaConstants.MediaStatusBarType.SONG_INFO);
        mMediaStatusBarManager.getStatusBarPriority(-1);
    }

    /**
     * Method to test getStatusBarPriority
     */
    @Test
    public void getStatusBarPriority_projection() {
        mMediaStatusBarManager.getStatusBarPriority(MediaConstants.MediaStatusBarType.PROJECTION);
    }

    /**
     * Method to test getStatusBarPriority
     */
    @Test
    public void getStatusBarPriority_noDevice() {
        mMediaStatusBarManager.getStatusBarPriority(MediaConstants.MediaStatusBarType.NO_DEVICE);
    }

    /**
     * Method to test getStatusBarPriority
     */
    @Test
    public void getStatusBarPriority_audioMuted() {
        mMediaStatusBarManager.getStatusBarPriority(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
    }


    /**
     * Method to test getStatusBarPriority
     */
    @Test
    public void getStatusBarPriority_announcement() {
        mMediaStatusBarManager.getStatusBarPriority(MediaConstants.MediaStatusBarType.ANNOUNCEMENT);
    }

    /**
     * Method to test getStatusBarPriority
     */
    @Test
    public void getStatusBarPriority_carlife() {
        mMediaStatusBarManager.getStatusBarPriority(MediaConstants.MediaStatusBarType.CARLIFE);
    }

    /**
     * Method to test getRemoteView
     */
    @Test
    public void test_getRemoteView_songInfo() {
        mMediaStatusBarManager.getRemoteView(MediaConstants.MediaStatusBarType.SONG_INFO);
//        mMediaStatusBarManager.getRemoteView(-1);
    }

    /**
     * Method to test getRemoteView
     */
    @Test
    public void test_getRemoteView_projection() {
        mMediaStatusBarManager.getRemoteView(MediaConstants.MediaStatusBarType.PROJECTION);
    }

    /**
     * Method to test getRemoteView
     */
    @Test
    public void test_getRemoteView_noDevice() {
        mMediaStatusBarManager.getRemoteView(MediaConstants.MediaStatusBarType.NO_DEVICE);
    }

    /**
     * Method to test getRemoteView
     */
    @Test
    public void test_getRemoteView_audioMuted() {
        mMediaStatusBarManager.getRemoteView(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
    }

    /**
     * Method to test getRemoteView
     */
    @Test
    public void test_getRemoteView_announcement() {
        mMediaStatusBarManager.getRemoteView(MediaConstants.MediaStatusBarType.ANNOUNCEMENT);
    }

    /**
     * Method to test getRemoteView
     */
    @Test
    public void test_getRemoteView_carlife() {
        mMediaStatusBarManager.getRemoteView(MediaConstants.MediaStatusBarType.CARLIFE);
    }

    /**
     * Method to test addStatusBarInfoView.
     **/
    @Test
    public void test_addStatusBarInfoView() throws Exception {
        mMediaStatusBarManager.addStatusBarInfoView(1, "test", mock(Icon.class),
                mock(PendingIntent.class));
    }

    /**
     * Method to test updateStatusBar.
     **/
    @Test
    public void test_updateStatusBar() throws Exception {
        Whitebox.invokeMethod(mMediaStatusBarManager, "updateStatusBar", 0, true);
        Whitebox.invokeMethod(mMediaStatusBarManager, "updateStatusBar", 1, true);
        Whitebox.invokeMethod(mMediaStatusBarManager, "updateStatusBar", 3, true);
        Whitebox.invokeMethod(mMediaStatusBarManager, "updateStatusBar", 5, true);
        Whitebox.invokeMethod(mMediaStatusBarManager, "updateStatusBar", 4, true);
        Whitebox.invokeMethod(mMediaStatusBarManager, "updateStatusBar", 2, true);
        Whitebox.invokeMethod(mMediaStatusBarManager, "updateStatusBar", -1, true);
    }

    /**
     * Method to test getStatusBarAdded.
     **/
    @Test
    public void test_getStatusBarAdded() throws Exception {
        Whitebox.invokeMethod(mMediaStatusBarManager, "getStatusBarAdded", 0);
        Whitebox.invokeMethod(mMediaStatusBarManager, "getStatusBarAdded", 1);
        Whitebox.invokeMethod(mMediaStatusBarManager, "getStatusBarAdded", 2);
        Whitebox.invokeMethod(mMediaStatusBarManager, "getStatusBarAdded", 3);
        Whitebox.invokeMethod(mMediaStatusBarManager, "getStatusBarAdded", 4);
        Whitebox.invokeMethod(mMediaStatusBarManager, "getStatusBarAdded", 5);
        Whitebox.invokeMethod(mMediaStatusBarManager, "getStatusBarAdded", -1);
    }

    /**
     * Method to test removeStatusBarInfoView.
     **/
    @Test
    public void test_removeStatusBarInfoView() throws Exception {
        mMediaStatusBarManager.removeStatusBarInfoView(null);
    }

    /**
     * Method to test removeStatusBarInfoView with checking isAdded status .
     **/
    @Test
    public void test_removeStatusBarInfoView_isAddedStatus () throws Exception {
        mMediaStatusBarManager.removeStatusBarInfoView (0);
        mMediaStatusBarManager.removeStatusBarInfoView (10);
    }

    /**
     * Method to test getNotificationId.
     **/
    @Test
    public void test_getNotificationId() throws Exception {
        mMediaStatusBarManager.getNotificationId(2);
        mMediaStatusBarManager.getNotificationId(3);
        mMediaStatusBarManager.getNotificationId(4);
        mMediaStatusBarManager.getNotificationId(5);
        mMediaStatusBarManager.getNotificationId(-1);
    }

    /**
     * Method to test removeStatusBarInfoViewWithoutStatus.
     **/
    @Test
    public void testremoveStatusBarInfoViewWithoutStatus() throws Exception {
        mMediaStatusBarManager.removeStatusBarInfoViewWithoutStatus(1);
    }

}