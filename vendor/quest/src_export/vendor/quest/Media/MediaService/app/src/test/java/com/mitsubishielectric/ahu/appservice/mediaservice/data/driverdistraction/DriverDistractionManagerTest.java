/**
 * @file        DriverDistractionManagerTest.java
 * @brief       Test class for Driver Distraction related functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief class for testing Driver Distraction related functionality
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DriverDistractionManager.class, DdControlServiceManager.class,
        ExtSrvManager.class, LogUtility.class})
public class DriverDistractionManagerTest {

    /**
     * Instance of DriverDistractionManager
     */
    DriverDistractionManager mDriverDistractionManager;

    /**
     * Instance of IDdListener
     */
    @Mock
    DriverDistractionManager.IDdListener mIdListener;

    /**
     * Instance of DdControlServiceManager
     */
    @Mock
    DdControlServiceManager mDdControlServiceManager;

    /**
     * Instance of ExtSrvManager
     */
    ExtSrvManager mExtSrvManager;

    /**
     * Instance of mHandler
     */
    @Mock
    Handler mHandler;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction.DriverDistractionManager$DdJudgementListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DriverDistractionManager.class);
        constructor.setAccessible(true);
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(innerClass).withNoArguments().thenReturn(null);
        mDriverDistractionManager = DriverDistractionManager.getInstance();
        Whitebox.setInternalState(mDriverDistractionManager, "mIdListener", mIdListener);
        Whitebox.setInternalState(mDriverDistractionManager, "mDdControlServiceManager", mDdControlServiceManager);
        Whitebox.setInternalState(mDriverDistractionManager, "mHandler", mHandler);
        PowerMockito.mockStatic(DdControlServiceManager.class);
        mDdControlServiceManager = PowerMockito.mock(DdControlServiceManager.class);
        PowerMockito.when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManager);
        mExtSrvManager = mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
    }

    /**
     * @brief Method to test getInstance.
     */

    @Test
    public void test_getInstance() {
        assertNotNull(DriverDistractionManager.getInstance());
    }

    /**
     * @throws RemoteException      : remote exception
     * @throws NoSuchFieldException : private field exception
     * @brief Method to test registerDdListener()
     */
    @Test
    public void test_registerDdListener() throws Exception {
        mDriverDistractionManager.registerDdListener();
        Whitebox.setInternalState(mDriverDistractionManager, "mDdControlServiceManager", (Object[]) null);
        mDriverDistractionManager.registerDdListener();
    }

    /**
     * @brief Method to test getJudgementState.
     */
    @Test(expected = Exception.class)
    public void test_getJudgementState() throws Exception {
        mDriverDistractionManager.getJudgementState(EJudgmentType.Type1);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void test_init() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        when(mExtSrvManager
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(iBinder);
        mDriverDistractionManager.init(mIdListener);
    }

    /**
     * @brief Method to test init_else.
     */
    @Test
    public void test_init_else() throws Exception {
        when(ExtSrvManager.getInstance()).thenReturn(null);
        IBinder iBinder = mock(IBinder.class);
        when(mExtSrvManager
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(iBinder);
        mDriverDistractionManager.init(mIdListener);
    }

    /**
     * @brief Method to test stop_1.
     */
    @Test
    public void test_stop_1() throws Exception {
        mDriverDistractionManager.stop();
    }

    /**
     * @brief Method to test stop_2.
     */
    @Test
    public void test_stop_2() throws Exception {
        Field field = mDriverDistractionManager.getClass().getDeclaredField("mDdControlServiceManager");
        field.setAccessible(true);
        field.set(mDriverDistractionManager, null);
        mDriverDistractionManager.stop();
    }

    /**
     * @brief Method to test setBinder.
     */
    @Test
    public void test_setBinder() throws Exception {
        mDriverDistractionManager.setBinder(null);
    }

    /**
     * @brief Method to test setBinder_mHandler_null.
     */
    @Test
    public void test_setBinder_mHandler_null() throws Exception {
        Field field = mDriverDistractionManager.getClass().getDeclaredField("mHandler");
        field.setAccessible(true);
        field.set(mDriverDistractionManager, null);
        mDriverDistractionManager.setBinder(null);
    }

    /**
     * @brief Method to test mCheckDriverDistractionManagerBinderAction runnable.
     */
    @Test
    public void test_mCheckDriverDistractionManagerBinderAction_run() {
        Runnable runnable = Whitebox.getInternalState(mDriverDistractionManager, "mCheckDriverDistractionManagerBinderAction");
        runnable.run();
    }
}
