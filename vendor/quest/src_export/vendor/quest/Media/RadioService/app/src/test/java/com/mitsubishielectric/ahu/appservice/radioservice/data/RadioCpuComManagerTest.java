/**
 * @file        RadioCpuComManagerTest.java
 * @brief       This file contains the Junit test cases for RadioCpuComManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Althaf Ahammed
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Handler;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyNoMoreInteractions;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtSrvManager.class,
        RadioCpuComManager.class,
        LogUtility.class,
        CpuComManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioCpuComManagerTest extends TestCase {

    /**
     * Instance of LogUtility.
     */
    LogUtility mLogUtility;

    /**
     * Instance of MediaCpuComManager.
     */
    RadioCpuComManager mRadioCpuComManager;

    /**
     * Variable to store the object of Runnable.
     */
    @Mock
    private Runnable mCheckCpuComManagerBinderAction;

    /**
     * Variable to store the object of Handler.
     */
    @Mock
    private Handler mHandler;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        mRadioCpuComManager = RadioCpuComManager.getInstance();
        PowerMockito.mockStatic(ExtSrvManager.class);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder=mock(IBinder.class);
        when(extSrvManager.getService(Const.CPU_COM_SERVICE)).thenReturn(iBinder);
        PowerMockito.mockStatic(CpuComManager.class);
        CpuComManager cpuComManager=mock(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
    }

    /**
     * @brief Test method to test getInstance Method
     */
    @Test
    public void testGetInstance() throws Exception {
        RadioCpuComManager result = RadioCpuComManager.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test method to test init Method
     */
    @Test
    public void testInit() throws Exception {
        mRadioCpuComManager.init();
    }

    /**
     * @brief Test method to test Subscribe Method
     */
    @Test
    public void testSubscribe() throws Exception {
        CpuCommand cpuCommand=mock(CpuCommand.class);
        ICpuComServiceListener cpuComServiceListener=mock(ICpuComServiceListener.class);
        mRadioCpuComManager.subscribe(cpuCommand,cpuComServiceListener);
    }

    /**
     * @brief Test method to test UnSubscribe Method
     */
    @Test
    public void testunSubscribe() throws Exception {
        CpuCommand cpuCommand=mock(CpuCommand.class);
        ICpuComServiceListener  cpuComServiceListener=mock(ICpuComServiceListener.class);
        mRadioCpuComManager.unSubscribe(cpuCommand,cpuComServiceListener);
    }

    /**
     * @brief Test method to test sendCmd Method
     */
    @Test
    public void testSendCmd() throws Exception {
        CpuCommand cpuCommand=mock(CpuCommand.class);
        mRadioCpuComManager.sendCmd(cpuCommand);
    }

    /**
     * Method to test test_audioModeManagerBinderAction.
     */
    @Test
    public void test_CpuComManagerBinderAction() {
        Whitebox.setInternalState(mRadioCpuComManager, "mHandler",
                (Object) null);
        when(ExtSrvManager.getInstance()).thenReturn(null);
        Runnable runnable
                = Whitebox.getInternalState(mRadioCpuComManager,
                "mCheckCpuComManagerBinderAction");
        runnable.run();
        verifyNoMoreInteractions(mHandler);
    }

    /**
     * Method to test test_AudioModeManagerBinderAction_esmNull.
     */
    @Test
    public void test_CpuComManagerBinderAction_esmNull() {
        Whitebox.setInternalState(mRadioCpuComManager, "mHandler", mHandler);
        Runnable runnable
                = Whitebox.getInternalState(mRadioCpuComManager,
                "mCheckCpuComManagerBinderAction");
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager.getService(Const.CPU_COM_SERVICE))
                .thenReturn(iBinder);
        runnable.run();
    }

}