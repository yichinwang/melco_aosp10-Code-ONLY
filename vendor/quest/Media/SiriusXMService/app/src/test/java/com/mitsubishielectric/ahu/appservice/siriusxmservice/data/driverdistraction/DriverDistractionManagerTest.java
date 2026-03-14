/*
 * @file      DriverDistractionManagerTest.java
 * @brief     SiriusXM testing class file for DriverDistractionManagerTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.driverdistraction;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.driverdistraction.DriverDistractionManager.getInstance;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief SiriusXM testing class file for DriverDistractionManagerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ DriverDistractionManager.class,EJudgmentType.class,
        DdControlServiceManager.class,ExtSrvManager.class, ERestrictionState.class})
public class DriverDistractionManagerTest {

    /**
     * Member variable to keep instance of DriverDistractionManager.
     */
    @Mock
    DriverDistractionManager sInstance;

    /**
     * Member variable to keep instance of SiriusxmCommonInfo.
     */
    @Mock
    SiriusxmCommonInfo mSiriusxmCommonInfo;

    /**
     * Instance of ExtSrvManager
     */
    @Mock
    private ExtSrvManager mExtSrvManager;

    /**
     * Member variable to keep instance of EJudgmentType.
     */
    @Mock
    EJudgmentType enumValue;

    /**
     * Instance of DdControlServiceManager
     */
    DdControlServiceManager mDdControlServiceManager;


    /**
     * Instance of DriverDistractionManager
     */
    @Mock
    DriverDistractionManager driverDistractionManager;

    /**
     * @brief Method which initializes mocks.
     * @throws Exception Throws exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.siriusxmservice.data.driverdistraction.DriverDistractionManager$DdJudgementListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DriverDistractionManager.class);
        constructor.setAccessible(true);

        PowerMockito.whenNew(innerClass).withNoArguments().thenReturn(null);
        driverDistractionManager =  getInstance();
        PowerMockito.mockStatic(DdControlServiceManager.class);
        mDdControlServiceManager=PowerMockito.mock(DdControlServiceManager.class);

        PowerMockito.when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManager);
        mExtSrvManager=mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManager);
    }

    /**
     * Method to test get instance.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testGetInstance() throws Exception {
        DriverDistractionManager result = getInstance();
        Assert.assertEquals(driverDistractionManager, result);
    }

    /**
     * Method to test init.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testInit_if_case() throws Exception {
        IBinder ddServiceManagerBinder = mock(IBinder.class);
        DdControlServiceManager.setBinder(ddServiceManagerBinder);
        driverDistractionManager.registerDdListener();
        driverDistractionManager.init();
    }

    /**
     * Method to test init.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testInit_else_case() throws Exception {
        IBinder ddServiceManagerBinder = mock(IBinder.class);
        when(DdControlServiceManager.getInstance()).thenReturn(null);
        driverDistractionManager.registerDdListener();

    }

    /**
     * Method to test get instance.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testStop() throws Exception {
        driverDistractionManager.stop();
    }

    /**
     * Method to testRegisterDdListener.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testRegisterDdListener() throws Exception {
        Field field = DriverDistractionManager.class.getDeclaredField("mDdJudgementListener");
        field.setAccessible(true);
        driverDistractionManager.registerDdListener();
    }

    /**
     * Method to test UnRegisterDdListener
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testUnRegisterDdListener() throws Exception {
        driverDistractionManager.unRegisterDdListener();
    }

    /**
     * @brief Private method to create Object for  InnerClass of DriverDistractionManager
     * @return Object : Returns Object of Inner class.
     * @throws Exception : Exception thrown.
     */
    private Object createInnerClassobject(String innerClassName) throws Exception
    {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.siriusxmservice.data.driverdistraction" +
                ".DriverDistractionManager$"+innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DriverDistractionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(driverDistractionManager);
    }

    /**
     * @brief Testcase for test onStateChanged method
     */
    @Test
    public void onStateChanged() throws Exception {
        EJudgmentType judgmentType = null;
        ERestrictionState restrictionState = null;
        Object onStateChanged=createInnerClassobject("DdJudgementListener");
        Method privateMethod = null;
        privateMethod = onStateChanged.getClass().getDeclaredMethod("onStateChanged"
                , EJudgmentType.class, ERestrictionState.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(onStateChanged,judgmentType,restrictionState);
    }

    /**
     * @brief Testcase for test init method
     */
    @Test
    public void testinit() throws RemoteException {
        when(ExtSrvManager.getInstance()).thenReturn(mock(ExtSrvManager.class));
        when(ExtSrvManager.getInstance().getService(any())).thenReturn(mock(IBinder.class));
        driverDistractionManager.init();
    }

    /**
     * @brief Testcase for test GetJudgementState method
     */
    @Test
    public void testGetJudgementState() throws RemoteException {
        when(mSiriusxmCommonInfo.getParkingStatus()).thenReturn(true);
        when(DdControlServiceManager.getInstance().getJudgmentState(any())).thenReturn(ERestrictionState.NOT_RESTRICTED);
        driverDistractionManager.getJudgementState();
    }
}

