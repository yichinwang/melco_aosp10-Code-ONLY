/**
 * @file        MediaScreenManagerTest.java
 * @brief       This file contains the Junit test cases for MediaScreenManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.content.Context;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.apache.tools.ant.taskdefs.Length;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for MediaScreenManager class.
 * All the test cases for methods in the MediaScreenManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ActivityManager.class})
public class MediaScreenManagerTest {

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;
    /**
     * Instance of Context.
     */
    @Mock
    IActivityManager mIActivityManager;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of MediaScreenManager.
     */
    MediaScreenManager mediaScreenManager;

    /**
     * @brief Method to setup test
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ActivityManager.class);
        LogUtility logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        when(ActivityManager.getService())
                .thenReturn(mIActivityManager);
        mediaScreenManager = MediaScreenManager.getInstance();
        mediaScreenManager.init(mContext);
    }

    /**
     * @brief Testcase for  GetInstance method
     */
    @Test
    public void testGetInstance() throws Exception {

        MediaScreenManager result = MediaScreenManager.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Testcase for  GetTopActivityName method
     */
    @Test
    public void testGetTopActivityName() throws Exception {
        Whitebox.setInternalState(mediaScreenManager, "mIActivityManager", mIActivityManager);
        mediaScreenManager.getTopActivityName();
        Whitebox.setInternalState(mediaScreenManager, "mIActivityManager", (Object[]) null);
        mediaScreenManager.getTopActivityName();
    }

    /**
     * @brief Testcase for  getTopActivity method
     */
    @Test
    public void testGetTopActivity() {
        mediaScreenManager.getTopActivity();
    }

    /**
     * @brief Testcase for  setMediaHmiReady method
     */
    @Test
    public void testSetMediaHmiReady() {
        mediaScreenManager.setMediaHmiReady();
    }

    /**
     * @brief Testcase for  setMediaHmiAlive method
     */
    @Test
    public void testSetMediaHmiAlive() {
        mediaScreenManager.setMediaHmiAlive();
    }

    /**
     * @brief Testcase for  stop method
     */
    @Test
    public void testStop() {
        mediaScreenManager.stop();
    }

    /**
     * @brief Testcase for  updateForegroundActivity method
     */
    @Test
    public void testUpdateForegroundActivity() throws Exception {

        Method method = mediaScreenManager.getClass().getDeclaredMethod("updateForegroundActivity", String.class);
        method.setAccessible(true);
        Field mTopActivity = mediaScreenManager.getClass().getDeclaredField("mTopActivity");
        mTopActivity.setAccessible(true);
        mTopActivity.set(mediaScreenManager, 2);
        method.invoke(mediaScreenManager, "com.mitsubishielectric.ahu.appservice.smartprojection.showprojection");
        method.invoke(mediaScreenManager, "com.mitsubishielectric.ahu.app.media");
        method.invoke(mediaScreenManager, "com.mitsubishielectric.ahu.launcher");
    }
}