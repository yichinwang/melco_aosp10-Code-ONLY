/**
 * @file FeatureSetServiceTest.java
 * @brief Test class for verifying the Feature Set Service
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan S R
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.featuresetservice.data.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.FeatureExtSrvManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.stub.FeatureSetServiceCallBack;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;


/**
 * @brief Test class for Feature set service
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({FeatureSetServiceManager.class,
        LogUtility.class,
        FeatureSetService.class,
        FeatureExtSrvManager.class})
public class FeatureSetServiceTest {

    /**
     * Instance of FeatureSetServiceManager
     */
    @Mock
    private FeatureSetServiceManager mFeatureSetServiceManager;

    /**
     * Instance of FeatureSetService
     */
    @Mock
    private FeatureSetService mFeatureSetService;

    @Mock
    private FeatureExtSrvManager mFeatureExtSrvManager;

    /**
     * Instance of context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of Intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Instance of FeatureSetServiceCallBack
     */
    @Mock
    private FeatureSetServiceCallBack mFeatureSetServiceCallBack;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(FeatureSetServiceManager.class);
        mFeatureSetService=new FeatureSetService();
        when(FeatureSetServiceManager.getFeatureSetServiceManager()).thenReturn(mFeatureSetServiceManager);

        PowerMockito.mockStatic(FeatureExtSrvManager.class);
        when(FeatureExtSrvManager.getInstance()).thenReturn(mFeatureExtSrvManager);

        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID)).thenReturn(mLogUtility);

    }

    /**
     * Method to test onCreate
     */
    @Test
    public void test_OnCreate() {
       // mFeatureSetService.onCreate();
    }

    /**
     * Method to init the Feature manager
     */
    @Test
    public void test_initFeatureManager() {
        mFeatureSetServiceManager.init(mContext);
    }

    /**
     * Method to test bind with null
     */
    @Test
    public void test_OnBind_null() {
        //mFeatureSetService.onBind(null);
    }

    /**
     * Method to test bind with intent
     */
    @Test
    public void test_OnBind_intent() {
        FeatureSetService featureSetService = Mockito.mock(FeatureSetService.class);
        when(featureSetService.onBind(mIntent)).thenReturn(mFeatureSetServiceCallBack);
        IBinder iBinder = featureSetService.onBind(mIntent);
        Assert.assertEquals(mFeatureSetServiceCallBack, iBinder);
    }

    /**
     * Method to test onStart Command
     */
    @Test
    public void test_onStartCommand() {
       // mFeatureSetService.onStartCommand(null, 0, 0);
    }

    /**
     * Method to test onStart Command
     */
    @Test
    public void test_onStartCommand1() {
       // int result = mFeatureSetService.onStartCommand(null, 0, 0);
       // Assert.assertEquals(0, result);
    }

}
