package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.featureset;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({FeatureSetServiceManager.class, IFeatureSetService.class,})
@PowerMockIgnore("org.mockito.*")
public class FeatureSetServiceManagerTest {

    /**
     * Variable to store  object of FeatureSetServiceManager.
     */
    FeatureSetServiceManager mFeatureSetServiceManager;

    /**
     * Member variable holds Sub Cmd Map.
     */
    HashMap<Integer, Object> mSystemSettingServiceMap;
    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    IBinder iBinder;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IFeatureSetService.Stub.class);
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        FeatureSetServiceManager result = FeatureSetServiceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getmSystemSettingServiceMap method.
     */
    @Test
    public void test_getmSystemSettingServiceMap() {
        mSystemSettingServiceMap = mFeatureSetServiceManager.getmSystemSettingServiceMap();
        Assert.assertNotNull(mSystemSettingServiceMap);
    }

    /**
     * @brief Method to test bindFeatureSetService method.
     */
    @Test
    public void test_bindFeatureSetService() {
        mFeatureSetServiceManager.bindFeatureSetService(mContext);

    }

    /**
     * @brief Method to test onServiceConnected method.
     */
    @Test
    public void test_onServiceConnected() {
        mFeatureSetServiceManager.onServiceConnected(null,iBinder);
    }

    /**
     * @brief Method to test onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected() {
        mFeatureSetServiceManager.onServiceDisconnected(null);

    }


    /**
     * @brief Method to test requestVsmFeaturesAvailability method.
     */
    @Test
    public void test_requestVsmFeaturesAvailability() throws NoSuchFieldException, IllegalAccessException {
        IFeatureSetService mockValue = mock(IFeatureSetService.class);
        Field privateField = mFeatureSetServiceManager.getClass().getDeclaredField("mIFeatureSetService");
        privateField.setAccessible(true);
        privateField.set(mFeatureSetServiceManager, mockValue);
        mFeatureSetServiceManager.requestVsmFeaturesAvailability();

    }

    /**
     * @brief Method to test getVsmIntFeature method.
     */
    @Test
    public void test_getVsmIntFeature() {
        int result =  mFeatureSetServiceManager.getVsmIntFeature(0);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test isVsmFeatureAvailable method.
     */
    @Test
    public void test_isVsmFeatureAvailable() {
        boolean result =  mFeatureSetServiceManager.isVsmFeatureAvailable(0);
        Assert.assertNotNull(result);
    }


    /**
     * @brief Method to test isFeatureSetInitialized method.
     */
    @Test
    public void test_isFeatureSetInitialized() {
        boolean result =  mFeatureSetServiceManager.isFeatureSetInitialized();
        Assert.assertNotNull(result);
    }


}