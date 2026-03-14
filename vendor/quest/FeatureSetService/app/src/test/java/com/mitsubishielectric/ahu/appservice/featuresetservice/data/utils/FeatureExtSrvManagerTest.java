/**
 * @file FeatureExtSrvManagerTest.java
 * @brief FeatureExtSrvManagerTest class to mocking the Ext srv manager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static junit.framework.Assert.assertNotNull;
import static org.mockito.Mockito.*;


/**
 * @brief This is a test call to mock the ext service manager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        IBinder.class,
        ExtSrvManager.class,
        IFeatureSetExtSrvCallback.class,
        FeatureExtSrvManager.class})
public class FeatureExtSrvManagerTest {

    /**
     * Logutility mock instance
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of FeatureSetExtSrvCallback
     */
    @Mock
    private IFeatureSetExtSrvCallback mFeatureSetExtSrvCallback;

    /**
     * Instance of FeatureExtSrvManager
     */
    @Mock
    FeatureExtSrvManager featureExtSrvManager;


    /**
     * Instance of FeatureExtSrvManager
     */
    @Mock
    IFeatureSetExtSrvCallback iFeatureSetExtSrvCallback;

    /**
     * Instance of Context
     */
    @Mock
    Context context;

    @Mock
    IBinder iBinder;
    /**
     * Instance of IBinder
     */

    /**
     * Instance of External Serveice Manager
     */
    private ExtSrvManager extSrvManager;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);


        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility=mock(LogUtility.class);

        when(LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);

        extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);

        iFeatureSetExtSrvCallback = mock(IFeatureSetExtSrvCallback.class);
        PowerMockito.mockStatic(IFeatureSetExtSrvCallback.class);

        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);

        featureExtSrvManager = FeatureExtSrvManager.getInstance();
    }

    /**
     * @brief Method to test the ext srv instance.
     */
    @Test
    public void test_getInstance() throws Exception {
        assertNotNull(FeatureExtSrvManager.getInstance());
    }

    /**
     * Method to test the Init functionality of the class
     */
    @Test
    public void test_init() {
        featureExtSrvManager.init(context, mFeatureSetExtSrvCallback);
    }


    /**
     * Method to test the Init functionality of the class
     */
    @Test
    public void test_extSrvMngConnected() {
        featureExtSrvManager.extSrvMngConnected(iBinder);
    }
}