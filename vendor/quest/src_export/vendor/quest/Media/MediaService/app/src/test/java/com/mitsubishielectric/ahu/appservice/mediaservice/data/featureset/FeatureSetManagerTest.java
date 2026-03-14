/**
 * @file      FeatureSetManagerTest.java
 * @brief     This file contains the Junit test cases for FeatureSetManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.featureset;

import android.content.ComponentName;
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
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for FeatureSetManager class. .
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IFeatureSetService.Stub.class, LogUtility.class})
public class FeatureSetManagerTest {

    /**
     * Mock instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Mock instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Mock instance of FeatureSetManager
     */
    @Mock
    FeatureSetManager.IFeatureSetServiceListener mFeatureSetServiceListener;

    /**
     * Mock instance of IFeatureSetService
     */
    @Mock
    IFeatureSetService mIFeatureSetService;

    /**
     * Instance of FeatureSetManager
     */
    FeatureSetManager mFeatureSetManager;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IFeatureSetService.Stub.class);
        mFeatureSetManager = FeatureSetManager.getInstance();
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService", mIFeatureSetService);
        Whitebox.setInternalState(mFeatureSetManager, "mFeatureSetServiceListener", mFeatureSetServiceListener);
        Whitebox.setInternalState(mFeatureSetManager, "mContext", mContext);
    }

    /**
     * @brief Method to test GetInstance method
     */
    @Test
    public void testGetInstance() throws Exception {
        FeatureSetManager result = FeatureSetManager.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Method to test Init method
     */
    @Test
    public void testInit() throws Exception {
        mFeatureSetManager.init(mContext, mFeatureSetServiceListener);
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService", (Object) null);
        mFeatureSetManager.init(mContext, mFeatureSetServiceListener);
    }

    /**
     * @brief Method to test BindService method
     */
    @Test
    public void testBindService() throws Exception {
        mFeatureSetManager.bindFeatureSetService();
    }

    /**
     * @brief Method to test RequestFeaturesAvailability method
     */
    @Test
    public void testRequestFeaturesAvailability() throws Exception {
        mFeatureSetManager.requestFeaturesAvailability(1);
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService", (Object[]) null);
        mFeatureSetManager.requestFeaturesAvailability(0);
    }

    /**
     * @brief Method to test OnServiceConnected method
     */
    @Test
    public void testOnServiceConnected() throws Exception {
        mFeatureSetManager.onServiceConnected(null, mock(IBinder.class));
    }

    /**
     * @brief Method to test OnServiceDisConnected method
     */

    @Test
    public void testOnServiceDisConnected() throws Exception {
        mFeatureSetManager.onServiceDisconnected(mock(ComponentName.class));
    }

    /**
     * @brief Method to test getIntFeature method
     */

    @Test
    public void test_getIntFeature() throws Exception {
        mFeatureSetManager.getIntFeature(1);
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService", (Object[]) null);
        mFeatureSetManager.getIntFeature(0);
    }

    /**
     * @brief Method to test getIntFeature_catch
     */
    @Test
    public void test_getIntFeature_catch() throws Exception {
        Whitebox.setInternalState(mFeatureSetManager, "mFeatureSetServiceListener", mFeatureSetServiceListener);
        doThrow(RemoteException.class).when(mIFeatureSetService).getIntFeature(2);
        mIFeatureSetService.getIntFeature(anyInt());
    }
}
