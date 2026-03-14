/**
 * @file VehicleSettingsManagerTest.java
 * @brief This file contains the Junit test cases for VehicleSettingsManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shimly Ramesh
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.featuresetservice;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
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

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static org.mockito.Mockito.*;

/**
 * @brief Junit Test class for PersonalAccountFssManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountFssManager.class, LogUtility.class})
public class PersonalAccountFssManagerTest {

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of IFeatureSetService
     */
    @Mock
    IFeatureSetService mIFeatureSetService;

    /**
     * Instance of PersonalAccountFssManager
     */
    @InjectMocks
    private PersonalAccountFssManager personalAccountFssManager;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        personalAccountFssManager = PersonalAccountFssManager.getInstance();
        Assert.assertNotNull(personalAccountFssManager);
    }

    /**
     * @brief Method to test bindFeatureSetService
     */
    @Test
    public void testBindFeatureSetService() throws Exception {
        personalAccountFssManager.bindFeatureSetService(mContext);
    }

    /**
     * @brief Method to test onServiceConnected
     */
    @Test
    public void testOnServiceConnected_Ibinder() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        personalAccountFssManager.onServiceConnected(null, iBinder);
    }

    /**
     * @brief Method to test onServiceConnected for null case
     */
    @Test
    public void testOnServiceConnected() throws Exception {
        personalAccountFssManager.onServiceConnected(null, null);
    }

    /**
     * @brief Method to test onServiceDisconnected
     */
    @Test
    public void testOnServiceDisconnected() throws Exception {
        personalAccountFssManager.onServiceDisconnected(null);
    }

    /**
     * @brief Method to test isFeatureAvailable
     */
    @Test
    public void testIsFeatureAvailable() throws Exception {
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(DATA_VALUE_ZERO);
        personalAccountFssManager.isFeatureAvailable(DATA_VALUE_ZERO);
    }
    /**
     * @brief Method to test isFeatureAvailable exception
     */
    @Test
    public void testIsFeatureAvailables() throws Exception {
        Field fieldContext = personalAccountFssManager.getClass().getDeclaredField("mIFeatureSetService");
        fieldContext.setAccessible(true);
        fieldContext.set(personalAccountFssManager, null);
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(DATA_VALUE_ZERO);
        personalAccountFssManager.isFeatureAvailable(DATA_VALUE_ZERO);
    }
}
