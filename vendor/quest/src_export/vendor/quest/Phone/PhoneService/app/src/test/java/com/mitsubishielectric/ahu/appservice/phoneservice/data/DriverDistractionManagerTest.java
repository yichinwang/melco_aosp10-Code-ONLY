/**
 * @file DriverDistractionManagerTest.java
 * @brief Test class for DriverDistractionManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Context;
import android.os.RemoteCallbackList;


import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief This class includes JUNIT testcase for DriverDistractionManager
 *         and all its related methods
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DriverDistractionManager.class, DdControlServiceManager.class})
public class DriverDistractionManagerTest {
    /**
     * Instance of the LogUtility
     */
    @Mock
    LogUtility sLogerInstance;
    /**
     * Instance of the DriverDistractionManager
     */
    @Mock
    DriverDistractionManager sInstance;
    /**
     * Instance of the IDdListener
     */
    @Mock
    DriverDistractionManager.IDdListener mIdListener;
    /**
     * Instance of the RemoteCallbackList
     */
    @Mock
    RemoteCallbackList<INotifyHMI> mCallbacks;

    /**
     * Instance of the DdControlServiceManager
     */
    DdControlServiceManager mDdControlServiceManager;

    /**
     * Instance of the Context
     */
    @Mock
    Context mContext;
    /**
     * Instance of the DriverDistractionManager
     */
    DriverDistractionManager mDriverDistractionManager;

    /**
     * @brief Method that run before @Test method
     *
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.DriverDistractionManager$DdJudgementListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DriverDistractionManager.class);
        constructor.setAccessible(true);
        PowerMockito.whenNew(innerClass).withNoArguments().thenReturn(null);
        PowerMockito.mockStatic(DdControlServiceManager.class);
        mDdControlServiceManager = mock(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManager);
        mDriverDistractionManager = DriverDistractionManager.getInstance(EJudgmentType.Type1, ECallEmergencyConstants.COUNTRY_CODE_HONG_KONG);

    }
    /**
     * @brief Testcase for getInstance
     */
    @Test
    public void test_getInstance() throws Exception {

        mDriverDistractionManager = DriverDistractionManager.getInstance(EJudgmentType.Type1, ECallEmergencyConstants.COUNTRY_CODE_HONG_KONG);
        Assert.assertNotEquals(null, mDriverDistractionManager);
    }
    /**
     * @brief Testcase for setDdListener
     */
    @Test
    public void test_setDdListener() throws Exception {
        mDriverDistractionManager.setDdListener(null);
    }

    /**
     * @brief Testcase for registerDdListener with DdControlServiceManager instance null
     */
    @Test
    public void test_registerDdListener_withDdControlServiceManagerInstancenull() throws Exception {
        when(DdControlServiceManager.getInstance()).thenReturn(null);
        mDriverDistractionManager.registerDdListener();
    }
    /**
     * @brief Testcase for registerDdListener
     */
    @Test
    public void test_registerDdListener() throws Exception {
        mDriverDistractionManager.registerDdListener();
    }

    /**
     * @brief Testcase for unRegisterDdListener
     */
    @Test
    public void test_unRegisterDdListener() throws Exception {
        mDriverDistractionManager.unRegisterDdListener();
    }

    /**
     * @brief Testcase for unRegisterDdListener with DdControlServiceManager instance null
     */
    @Test
    public void test_unRegisterDdListener_withDdControlServiceManagerInstancenull() throws Exception {
        Field field = mDriverDistractionManager.getClass().getDeclaredField("mDdControlServiceManager");
        field.setAccessible(true);
        field.set(mDriverDistractionManager, null);
        mDriverDistractionManager.unRegisterDdListener();
    }

    /**
     * @brief Testcase for GetJudgementState
     */
    @Test
    public void test_getJudgementState() throws Exception {

        when(mDdControlServiceManager.getJudgmentState(EJudgmentType.Type1)).thenReturn(ERestrictionState.RESTRICTED);
        ERestrictionState result = mDriverDistractionManager.getJudgementState(EJudgmentType.Type1);
        Assert.assertEquals(ERestrictionState.RESTRICTED, result);
    }

}
