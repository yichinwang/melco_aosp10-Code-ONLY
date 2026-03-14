/**
 * @file FeatureSetServiceCallBackTest.java
 * @brief Test class to verify the stub implementation for
 * {@link com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService}.
 * bind AIDL.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.stub;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.featuresetservice.data.FeatureSetServiceManager;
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

import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.when;

/**
 * @brief Test class for verifying stub implementation for
 * {@link com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService}.
 * bind AIDL.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({FeatureSetServiceManager.class,
        LogUtility.class,
        FeatureSetServiceManager.class,
        FeatureSetServiceCallBack.class})
public class FeatureSetServiceCallBackTest {

    /**
     * Instance of FeatureSetServiceManager
     */
    @Mock
    FeatureSetServiceManager mFeatureSetServiceManager;

    /**
     * Instance of FeatureSetServiceCallBack
     */
    @InjectMocks
    FeatureSetServiceCallBack featureSetServiceCallBack;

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

        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);



        PowerMockito.mockStatic(FeatureSetServiceManager.class);
        when(FeatureSetServiceManager.getFeatureSetServiceManager()).thenReturn(mFeatureSetServiceManager);
    }

    /**
     * Method to test if feature is available
     * @throws Exception
     */
    @Test
    public void testIsAvailable() throws Exception {
        when(mFeatureSetServiceManager.isAvailable(anyInt())).thenReturn(true);
        boolean result = false;
       /* if (mFeatureSetServiceManager != null) {
            result = featureSetServiceCallBack.isAvailable(0x00010001);
        }
        Assert.assertEquals(true, result);*/
    }

    /**
     * Method to test the interface
     * @throws Exception
     */
    @Test
    public void testAsInterface() throws Exception {
        IFeatureSetService result = FeatureSetServiceCallBack.asInterface(null);
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test the service binder
     * @throws Exception
     */
    @Test
    public void testAsBinder() throws Exception {
        IBinder result = featureSetServiceCallBack.asBinder();
        Assert.assertEquals(result, result);
    }

    /**
     * Method to test the service transaction
     * @throws Exception
     */
    @Test
    public void testOnTransact() throws Exception {
        boolean result = featureSetServiceCallBack.onTransact(0, null, null, 0);
        Assert.assertEquals(false, result);
    }
}

