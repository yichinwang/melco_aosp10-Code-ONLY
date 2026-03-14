/*
 * @file      FeatureSetManagerTest.java
 * @brief     FeatureSetManagerTest testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyEventListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief SiriusXM testing class file for FeatureSetManagerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ExternalInputKeyEventListener.class,
        IFeatureSetService.class,
        FeatureSetManager.class, Context.class})
@PowerMockListener(AnnotationEnabler.class)
public class FeatureSetManagerTest {

    /**
     * Member variable to keep class FeatureSetManager.
     */
    @Mock
    FeatureSetManager FEATURE_SET_SERVICE_MANAGER;

    /**
     * Member variable to keep class IFeatureSetService.
     */
    @Mock
    IFeatureSetService mIFeatureSetService;

    /**
     * Member variable to keep class LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable to keep class Context.
     */
    @Mock
    Context mContext;

    /**
     * Member variable to keep class ExternalInputKeyEventListener.
     */
    @Mock
    ExternalInputKeyEventListener mExternalInputKeyEventListener;

    /**
     * Member variable to keep class Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Member variable to keep class ServiceConnection.
     */
    @Mock
    ServiceConnection mExtSrvMgrConnection;


    /**
     * Member variable to keep class FeatureSetManager.
     */
    FeatureSetManager featureSetManager;

    /**
     * @brief Method which initializes mocks.
     * @throws Exception Throws exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExternalInputKeyEventListener.class);

        ExternalInputKeyEventListener externalInputKeyEventListener = mock
                (ExternalInputKeyEventListener.class);
        whenNew(ExternalInputKeyEventListener.class).withAnyArguments()
                .thenReturn(externalInputKeyEventListener);

        ExternalInputKeyServiceManager externalInputKeyServiceManager = mock
                (ExternalInputKeyServiceManager.class);
        whenNew(ExternalInputKeyServiceManager.class).withAnyArguments()
                .thenReturn(externalInputKeyServiceManager);
        featureSetManager = FeatureSetManager.getInstance();
    }

    /**
     * Method to test GetInstance.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testGetInstance() throws Exception {
        FeatureSetManager result = FeatureSetManager.getInstance();
        Assert.assertEquals(featureSetManager, result);
    }

    /**
     * Method to test BindFeatureSetService
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testBindFeatureSetService() throws Exception {
        boolean result = featureSetManager.bindFeatureSetService(mContext, mIntent);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test OnServiceConnected
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testOnServiceConnected() throws Exception {
        Intent intent = mock(Intent.class);
        Method method = FeatureSetManager.class
                .getDeclaredMethod("initSiriusxmServiceStartup", Intent.class);
        method.setAccessible(true);
        Whitebox.setInternalState(featureSetManager,
                "mContext", mContext);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        method.invoke(featureSetManager, intent);
    }

    /**
     * Method to test onServiceConnected
     */
    @Test
    public void testFeatureOnServiceConnected() {
        featureSetManager.onServiceConnected(null,null);
    }

    /**
     * Method to test OnServiceDisconnected.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testOnServiceDisconnected() throws Exception {
        when(FEATURE_SET_SERVICE_MANAGER.bindFeatureSetService(mContext, mIntent)).thenReturn(true);
        featureSetManager.onServiceDisconnected(null);
    }

    /**
     * Method to test checkFeaturesAvailability.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testCheckFeaturesAvailability() throws Exception{
        Method method = FeatureSetManager.class.getDeclaredMethod("checkFeaturesAvailability");
        method.setAccessible(true);
        method.invoke(featureSetManager);
    }

    /**
     * Method to test requestFeaturesAvailability.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testRequestFeaturesAvailability() throws Exception{
        Method method = FeatureSetManager.class.getDeclaredMethod("requestFeaturesAvailability", int.class);
        method.setAccessible(true);
        method.invoke(featureSetManager, 64);
    }

    /**
     * Method to test initSiriusxmServiceStartup.
     * @throws RemoteException : Exception thrown.
     */
    @Test
    public void testInitSiriusxmServiceStartup() throws Exception{
        Method method = FeatureSetManager.class.getDeclaredMethod("initSiriusxmServiceStartup", Intent.class);
        method.setAccessible(true);
        method.invoke(featureSetManager, mIntent);
    }

    /**
     * Method to test bindExtendedService.
     * @throws RemoteException : Exception thrown.
     */
   @Test
    public void testBindExtendedService() throws Exception{
        PowerMockito.mockStatic(Context.class);
        Method method = FeatureSetManager.class.getDeclaredMethod("bindExtendedService");
        method.setAccessible(true);
       Whitebox.setInternalState(featureSetManager,
               "mContext", mContext);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        method.invoke(featureSetManager);
    }

    /**
     * Method to test onServiceDisconnected.
     * @throws IllegalAccessException : Exception thrown.
     * @throws NoSuchFieldException : Exception thrown.
     */
    @Test
    public void testExtOnServiceDisconnected() throws IllegalAccessException, NoSuchFieldException {
        Field field = featureSetManager.getClass().getDeclaredField("mExtSrvMgrConnection");
        field.setAccessible(true);
        Whitebox.setInternalState(featureSetManager,"mContext",mContext);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        ServiceConnection serviceConnection = (ServiceConnection) field.get(featureSetManager);
        serviceConnection.onServiceDisconnected(null);
    }
}
