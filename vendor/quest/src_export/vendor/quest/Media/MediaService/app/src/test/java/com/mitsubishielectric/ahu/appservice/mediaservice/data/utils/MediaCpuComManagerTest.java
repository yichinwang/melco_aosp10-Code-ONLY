/**
 * @file        MediaCpuComManagerTest.java
 * @brief       This file contains the Junit test cases for MediaCpuComManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for MediaCpuComManager class.
 * All the test cases for methods in the MediaCpuComManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtSrvManager.class, CpuComManager.class, LogUtility.class})
public class MediaCpuComManagerTest {

    /**
     * Instance of CpuComManager.
     */
    @Mock
    CpuComManager mCpuComManager;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of MediaCpuComManager.
     */
    MediaCpuComManager mMediaCpuComManager;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaCpuComManager = MediaCpuComManager.getInstance();
        PowerMockito.mockStatic(ExtSrvManager.class);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager.getService(Const.CPU_COM_SERVICE)).thenReturn(iBinder);
        PowerMockito.mockStatic(CpuComManager.class);
        CpuComManager cpuComManager = mock(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
    }

    /**
     * @brief Test method to test getInstance Method
     */
    @Test
    public void testGetInstance() throws Exception {

        MediaCpuComManager result = MediaCpuComManager.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test method to test init Method
     */
    @Test
    public void testInit() throws Exception {
        mMediaCpuComManager.init();
    }

    /**
     * @brief Test method to test Subscribe Method
     */
    @Test
    public void testSubscribe() throws Exception {
        CpuCommand cpuCommand = mock(CpuCommand.class);
        ICpuComServiceListener cpuComServiceListener = mock(ICpuComServiceListener.class);
        mMediaCpuComManager.subscribe(cpuCommand, cpuComServiceListener);
    }

    /**
     * @brief Test method to test UnSubscribe Method
     */
    @Test
    public void testunSubscribe() throws Exception {
        CpuCommand cpuCommand = mock(CpuCommand.class);
        ICpuComServiceListener cpuComServiceListener = mock(ICpuComServiceListener.class);
        mMediaCpuComManager.unSubscribe(cpuCommand, cpuComServiceListener);
    }

    /**
     * @brief Test method to test sendCmd Method
     */
    @Test
    public void testSendCmd() throws Exception {
        CpuCommand cpuCommand = mock(CpuCommand.class);
        mMediaCpuComManager.sendCmd(cpuCommand);
    }
}