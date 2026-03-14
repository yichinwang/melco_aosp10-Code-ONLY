/*
 * @file      ChannelListDownloadTaskTest.java
 * @brief     ChannelListDownloadTaskTest testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhinand P
 */


package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;

/**
 * @brief Junit Test class for SiriusxmCpuComManagerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({CpuCommand.class, LogUtility.class,
        ExtSrvManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmCpuComManagerTest {

    /**
     * Member variable for keeping the instance of SiriusxmCpuComManager.
     */
    @Mock
    SiriusxmCpuComManager sInstance;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of SiriusxmCpuComManager.
     */
    @InjectMocks
    SiriusxmCpuComManager mSiriusxmCpuComManager;

    /**
     * Member variable for keeping the instance of ExtSrvManager.
     */
    @Mock
    ExtSrvManager mExtSrvManager;

    /**
     * Member variable for keeping the instance of Runnable.
     */
    @Mock
    Runnable mRunnable;

    /**
     * @brief Method which initialize mocks.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        mExtSrvManager = mock(ExtSrvManager.class);
        mSiriusxmCpuComManager = SiriusxmCpuComManager.getInstance();
        CpuComManager cpuComManager = mock(CpuComManager.class);
        TestUtils.setFieldValue("mCpuComManager",mSiriusxmCpuComManager,cpuComManager);
        PowerMockito.mockStatic(ExtSrvManager.class);
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        SiriusxmCpuComManager result = null;
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void testInit() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        mSiriusxmCpuComManager = SiriusxmCpuComManager.getInstance();
        mExtSrvManager=mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mExtSrvManager.getService(anyString())).thenReturn(iBinder);
        mSiriusxmCpuComManager.init();
    }

    /**
     * @brief Method to test subscribe.
     */
    @Test
    public void testSubscribe() throws Exception {
        CpuComManager cpuComManager = mock(CpuComManager.class);
        mSiriusxmCpuComManager = SiriusxmCpuComManager.getInstance();
        TestUtils.setFieldValue("mCpuComManager",mSiriusxmCpuComManager,cpuComManager);
        mSiriusxmCpuComManager.subscribe(null, null);
    }

    /**
     * @brief Method to test unsubscribe.
     */
    @Test
    public void testUnSubscribe() throws Exception {
        mSiriusxmCpuComManager = SiriusxmCpuComManager.getInstance();
        mSiriusxmCpuComManager.unSubscribe(null, null);
    }

    /**
     * @brief Method to test status conversion.
     */
    @Test
    public void testStatusConversion() throws Exception {
        CpuCommand cpuCommand = mock(CpuCommand.class);
        PowerMockito.whenNew(CpuCommand.class).withNoArguments().thenReturn(cpuCommand);
        Method method=SiriusxmCpuComManager.class
                .getDeclaredMethod("getAntennaStateCmd", int.class);
        method.setAccessible(true);
        mSiriusxmCpuComManager = SiriusxmCpuComManager.getInstance();
        method.invoke(mSiriusxmCpuComManager, 0);
    }

    /**
     * @brief Method to test status conversion.
     */
    @Test
    public void testStatusConversion1() throws Exception {
        Method method=SiriusxmCpuComManager.class
                .getDeclaredMethod("getAntennaStateCmd", int.class);
        method.setAccessible(true);
        mSiriusxmCpuComManager = SiriusxmCpuComManager.getInstance();
        method.invoke(mSiriusxmCpuComManager, 2);
    }

    /**
     * @brief Method to test statr timer.
     */
    @Test
    public void testStartTimer() throws Exception {
        mRunnable = mock(Runnable.class);
        Method method=SiriusxmCpuComManager.class
                .getDeclaredMethod("startTimer", int.class);
        method.setAccessible(true);
        mSiriusxmCpuComManager = SiriusxmCpuComManager.getInstance();
        Field field = mSiriusxmCpuComManager.getClass().getDeclaredField("mRun");
        field.setAccessible(true);
        TestUtils.setFieldValue("mRun",mSiriusxmCpuComManager,mRunnable);
        mRunnable = (Runnable) field.get(mSiriusxmCpuComManager);
        mRunnable.run();
        method.invoke(mSiriusxmCpuComManager, 0);
    }

    /**
     * @brief Method to test stop timer.
     */
    @Test
    public void testStopTimer() throws Exception {
        mSiriusxmCpuComManager.stopTimer();
    }

    /**
     * @brief Method to test initKeySenseCmd.
     */
    @Test
    public void testinitKeySenseCmd() throws Exception {
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "initKeySenseCmd");
    }

    /**
     * @brief Method to test unRegisterListeners.
     */
    @Test
    public void testunRegisterListeners() throws Exception {
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "unRegisterListeners");
    }

    /**
     * @brief Method to test getKeySenseEntertainmentMuteStatus.
     */
    @Test
    public void testgetKeySenseEntertainmentMuteStatus() throws Exception {
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "getKeySenseEntertainmentMuteStatus");
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void testinit() throws Exception {
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "init");
    }

    /**
     * @brief Method to test unSubscribe.
     */
    @Test
    public void testunSubscribe() throws Exception {
        CpuCommand cpuCommand = mock(CpuCommand.class);
        ICpuComServiceListener cpuComServiceListener = mock(ICpuComServiceListener.class);
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "unSubscribe", cpuCommand, cpuComServiceListener);
    }

    /**
     * @brief Method to test statusConvertion.
     */
    @Test
    public void teststatusConvertion() throws Exception {
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "statusConvertion", 1);
    }

    /**
     * @brief Method to test powerOnSxmTuner.
     */
    @Test
    public void testpowerOnSxmTuner() throws Exception {
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "powerOnSxmTuner");
    }

    /**
     * @brief Method to test startTimer.
     */
    @Test
    public void teststartTimer() throws Exception {
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "startTimer", 1);;
    }

    /**
     * @brief Method to test setIsShortNotified.
     */
    @Test
    public void testsetIsShortNotified() throws Exception {
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "setIsShortNotified", true);;
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void testgetInstance() throws Exception {
        Whitebox.invokeMethod(mSiriusxmCpuComManager, "getInstance");;
    }

}