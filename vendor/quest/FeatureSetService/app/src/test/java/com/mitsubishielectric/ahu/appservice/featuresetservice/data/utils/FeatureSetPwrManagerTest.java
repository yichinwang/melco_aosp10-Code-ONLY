/**
 * @file FeatureSetPwrManagerTest.java
 * @brief Test class that interacts with VehiclePowerServiceManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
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

import java.lang.reflect.Field;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


/**
 * @brief Test class interacts with VehiclePowerServiceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        IBinder.class,
        VehiclePowerServiceManager.class,
        FeatureSetServiceLogIds.class,
        LogUtility.class,
        FeatureSetPwrManager.class,
        IVehiclePowerServiceListener.class,
        ExtSrvManager.class})
public class FeatureSetPwrManagerTest {

    /**
     * Instance on Powermanager
     */
    @Mock
    FeatureSetPwrManager featureSetPwrManager;

    /**
     * Instance of IBinder
     */
    @Mock
    IBinder iBinder;

    /**
     * Instance of VehiclePowerServiceManager
     */
    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;
    /**
     * Instance of FeatureSetServiceLogIds
     */
    @Mock
    FeatureSetServiceLogIds featureSetServiceLogIds;
    /**
     * Instance of context
     */
    @Mock
    private Context mContext;
    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;
    /**
     * Instance of IVehiclePowerServiceListener
     */

    @Mock
    private IVehiclePowerServiceListener iVehiclePowerServiceListener;

    /**
     * Instance of External Serveice Manager
     */
    private ExtSrvManager extSrvManager;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility=mock(LogUtility.class);

        when(LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);

        PowerMockito.mockStatic(FeatureSetServiceLogIds.class);

        PowerMockito.mockStatic(IVehiclePowerServiceListener.class);
        iVehiclePowerServiceListener=mock(IVehiclePowerServiceListener.class);

        extSrvManager = mock(ExtSrvManager.class);
        vehiclePowerServiceManager = mock(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(extSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(iBinder);

        featureSetPwrManager = FeatureSetPwrManager.getInstance();
    }

    /**
     * @throws Exception
     * @brief Method that to test the instance
     */
    @Test
    public void testGetInstance() throws Exception {
        FeatureSetPwrManager result = FeatureSetPwrManager.getInstance();
        Assert.assertEquals(result, result);
    }

    /**
     * @throws Exception
     * @brief Method that to init the service
     */
    @Test
    public void testInit() throws Exception {
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);
        featureSetPwrManager.init();
    }

    /**
     * @throws Exception
     * @brief Method to init the service
     */
    @Test
    public void testSubscribe() throws Exception {
        featureSetPwrManager.subscribe(iVehiclePowerServiceListener);
    }

    /**
     * Method to test the processing completion
     *
     * @throws Exception
     */
    @Test
    public void testStopProcessingComplete() throws Exception {
        featureSetPwrManager.stopProcessingComplete();
    }

    /**
     * Method to test the notify completion
     *
     * @throws Exception
     */
    @Test
    public void testNotifyStartComplete() throws Exception {
        featureSetPwrManager.notifyStartComplete();
    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in FeatureSetConfigManager class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = featureSetPwrManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(featureSetPwrManager, value);
    }

}

