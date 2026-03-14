/**
 * @file        FeatureSetManagerTest.java
 * Class used to test feature set manger.
 * @copyright   COPYRIGHT (C) 202 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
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
import org.powermock.reflect.Whitebox;

/**
 * Class used to test feature set manger.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, SharedMemory.class,
        ExtSrvManager.class, VehicleConfigManager.class})
public class FeatureSetManagerTest {

    /**
     * Variable to store the object of IFeatureSetServiceListener.
     */
    @Mock
    private FeatureSetManager.IFeatureSetServiceListener mFeatureSetServiceListener;

    /**
     * Variable to store the object of IFeatureSetService.
     */
    @Mock
    private IFeatureSetService mIFeatureSetService;

    /**
     * Variable to store the object of FeatureSetManager.
     */
    private FeatureSetManager mFeatureSetManager;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        AlexaAdapterLog logUtility = PowerMockito.mock(AlexaAdapterLog.class);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                logUtility);
        mFeatureSetManager = FeatureSetManager.getInstance();
        Whitebox.setInternalState(mFeatureSetManager, "mLogUtility",
                logUtility);
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                mIFeatureSetService);
        Whitebox.setInternalState(mFeatureSetManager, "mFeatureSetServiceListener",
                mFeatureSetServiceListener);
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() {
        Context context = mock(Context.class);
        mFeatureSetManager.init(context, mFeatureSetServiceListener);
        verify(mFeatureSetServiceListener).notifyServiceConnected();
    }

    /**
     * Method to test init with serviceBindStatus null.
     */
    @Test
    public void test_init_serviceBindStatus() {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                (Object) null);
        Context context = mock(Context.class);
        when(context.bindService(any(), any(), anyInt())).thenReturn(true);
        mFeatureSetManager.init(context, mFeatureSetServiceListener);
        verify(context).bindService(any(), any(), anyInt());
    }

    /**
     * Method to test init featureSetServiceListenerNull.
     */
    @Test
    public void test_init_featureSetServiceListenerNull() {
        Whitebox.setInternalState(mFeatureSetManager, "mFeatureSetServiceListener",
                (Object) null);
        Context context = mock(Context.class);
        mFeatureSetManager.init(context, null);
        verify(mFeatureSetServiceListener, never()).notifyServiceConnected();
    }

    /**
     * Method to test init feature set null.
     */
    @Test
    public void test_init_featureSetServiceNull() {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                (Object) null);
        Context context = mock(Context.class);
        mFeatureSetManager.init(context, mFeatureSetServiceListener);
        verify(context).bindService(any(), any(), anyInt());
    }

    /**
     * Method to test on service connected.
     */
    @Test
    public void test_onServiceConnected() {
        ComponentName componentName = mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        mFeatureSetManager.onServiceConnected(componentName, iBinder);
        verify(mFeatureSetServiceListener, never()).notifyServiceConnected();
    }

    /**
     * Method to test on service connected featureSetServiceListenerNull.
     */
    @Test
    public void test_onServiceConnected_featureSetServiceListenerNull() {
        Whitebox.setInternalState(mFeatureSetManager, "mFeatureSetServiceListener", (Object) null);
        ComponentName componentName = mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        mFeatureSetManager.onServiceConnected(componentName, iBinder);
        verify(mFeatureSetServiceListener, never()).notifyServiceConnected();
    }

    /**
     * Method to test on service disconnected.
     */
    @Test
    public void test_onServiceDisconnected() {
        ComponentName componentName = mock(ComponentName.class);
        mFeatureSetManager.onServiceDisconnected(componentName);
        mIFeatureSetService = Whitebox.getInternalState(mFeatureSetManager,
                "mIFeatureSetService");
        assertNull(mIFeatureSetService);
    }

    /**
     * Method to test request features availability.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestFeaturesAvailability() throws Exception {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                mIFeatureSetService);
        when(mIFeatureSetService.isAvailable(0)).thenReturn(true);
        boolean result = mFeatureSetManager.requestFeaturesAvailability(0);
        assertTrue(result);
    }

    /**
     * Method to test request features availability featureSetServiceListenerNull.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestFeaturesAvailability_featureSetServiceNull() throws Exception {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                (Object) null);
        when(mIFeatureSetService.isAvailable(0)).thenReturn(true);
        boolean result = mFeatureSetManager.requestFeaturesAvailability(0);
        assertFalse(result);
    }

    /**
     * Method to test request features availability featureSetServiceThrowsException.
     * @throws Exception : exception.
     */
    @Test
    public void test_requestFeaturesAvailability_featureSetServiceThrowsException() throws Exception {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                mIFeatureSetService);
        when(mIFeatureSetService.isAvailable(0)).thenThrow(RemoteException.class);
        boolean result = mFeatureSetManager.requestFeaturesAvailability(0);
        assertFalse(result);
    }

    /**
     * Method to test get int feature.
     * @throws Exception : exception.
     */
    @Test
    public void test_getIntFeature() throws Exception  {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                mIFeatureSetService);
        when(mIFeatureSetService.getIntFeature(0)).thenReturn(1);
        int result = mFeatureSetManager.getIntFeature(0);
        Assert.assertEquals(1, result);
    }

    /**
     * Method to test get int feature featureSetServiceThrowsException.
     * @throws Exception : exception.
     */
    @Test
    public void test_getIntFeature_featureSetServiceThrowsException() throws Exception  {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                mIFeatureSetService);
        when(mIFeatureSetService.getIntFeature(0)).thenThrow(RemoteException.class);
        int result = mFeatureSetManager.getIntFeature(0);
        Assert.assertEquals(-1, result);
    }

    /**
     * Method to test get int feature featureSetServiceNull.
     * @throws Exception : exception.
     */
    @Test
    public void test_getIntFeature_featureSetServiceNull() throws Exception  {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                (Object) null);
        when(mIFeatureSetService.getIntFeature(0)).thenReturn(1);
        int result = mFeatureSetManager.getIntFeature(0);
        Assert.assertEquals(-1, result);
    }

    /**
     * Method to test is feature available.
     * @throws Exception : exception.
     */
    @Test
    public void test_isFeatureAvailable() throws Exception {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                mIFeatureSetService);
        when(mIFeatureSetService.isAvailable(FeatureSet.FEATURE_SYSTEM_APPMANAGER.getFeatureId()))
                .thenReturn(true);
        boolean result = mFeatureSetManager.isFeatureAvailable(FeatureSet.FEATURE_SYSTEM_APPMANAGER);
        assertTrue(result);
    }

    /**
     * Method to test is feature available featureSetServiceNull.
     * @throws Exception : exception.
     */
    @Test
    public void test_isFeatureAvailable_featureSetServiceNull() throws Exception {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                (Object) null);
        when(mIFeatureSetService.isAvailable(FeatureSet.FEATURE_SYSTEM_APPMANAGER.getFeatureId()))
                .thenReturn(true);
        boolean result = mFeatureSetManager.isFeatureAvailable(FeatureSet.FEATURE_SYSTEM_APPMANAGER);
        assertFalse(result);
    }

    /**
     * Method to test is feature available featureSetServiceThrowsException.
     * @throws Exception : exception.
     */
    @Test
    public void test_isFeatureAvailable_featureSetServiceThrowsException() throws Exception {
        Whitebox.setInternalState(mFeatureSetManager, "mIFeatureSetService",
                mIFeatureSetService);
        when(mIFeatureSetService.isAvailable(FeatureSet.FEATURE_SYSTEM_APPMANAGER.getFeatureId()))
                .thenThrow(RemoteException.class);
        boolean result = mFeatureSetManager.isFeatureAvailable(FeatureSet.FEATURE_SYSTEM_APPMANAGER);
        assertFalse(result);
    }
}