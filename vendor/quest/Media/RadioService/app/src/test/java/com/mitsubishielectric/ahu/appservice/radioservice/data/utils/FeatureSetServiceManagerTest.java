/**
 * @file      FeatureSetServiceManagerTest.java
 * @brief     This class contains the Junit test case for FeatureSetServiceManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for FeatureSetServiceManagerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioCommonInfo.class, LogdogCyclic.class,
        IFeatureSetService.class,Intent.class,
        FeatureSetServiceManager.class, LogUtility.class,
        FeatureSetServiceManager.IFeatureSetServiceListener.class})
@PowerMockListener(AnnotationEnabler.class)
public class FeatureSetServiceManagerTest {

    /**
     * Variable to store object of FeatureSetServiceManager.
     */
    private FeatureSetServiceManager mFeatureSetServiceManager;


    /**
     * Variable to store object of IFeatureSetService.
     */
    @Mock
    private IFeatureSetService mFeatureSetService;

    /**
     * Variable to store object of Intent.
     */
    @Mock
    private Intent mIntent;

    /**
     * Member variable for keeping the instance of Preset list.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the value for ServiceConnection
     */
    private Object mServiceConnectionObject;

    /**
     * Member variable for keeping the value for ServiceConnection
     */
    private ServiceConnection mServiceConnection;

    /**
     * Member variable for keeping the value ComponentName
     */
    ComponentName name;

    /**
     * Member variable for keeping the value for LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the value IBinder
     */
    @Mock
    IBinder service;

    /**
     * Member variable for storing IFeatureSetServiceListener object.
     */
    @Mock
    private FeatureSetServiceManager.IFeatureSetServiceListener mFeatureSetServiceListener;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws NoSuchFieldException {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        Whitebox.setInternalState(mFeatureSetServiceManager, "mFeatureSetService", mFeatureSetService);
    }

    /**
     * @brief Method to test getInstance .
     */

    @Test
    public void test_getInstance() {
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        Assert.assertNotNull(FeatureSetServiceManager.getInstance());
    }

    /**
     * @brief Method to test getInstance .
     */

    @Test
    public void test_getInstance_null() throws NoSuchFieldException {
        Field fieldContext = mFeatureSetServiceManager.getClass().getDeclaredField("sFeatureSetServiceManager");
        FieldSetter.setField(mFeatureSetServiceManager, fieldContext, mFeatureSetServiceManager);
        Assert.assertNotNull(FeatureSetServiceManager.getInstance());
    }

    /**
     * @brief Method to test initService .ComponentName
     */
    @Test
    public void test_initService() {
        mFeatureSetServiceManager.initService(mContext,mFeatureSetServiceListener);
        Assert.assertNotNull(mFeatureSetServiceListener);
    }

    /**
     * @brief Method to test initService mFeatureSetService null.
     */
    @Test
    public void test_initService_mFeatureSetService_null() throws Exception {
        PowerMockito.mockStatic(Intent.class);
        PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mIntent);
        Field fieldContext = mFeatureSetServiceManager.getClass().getDeclaredField("mFeatureSetService");
        FieldSetter.setField(mFeatureSetServiceManager, fieldContext, null);

        when(mContext.bindService(mIntent, mServiceConnection, 1)).thenReturn(true);
        mFeatureSetServiceManager.initService(mContext,mFeatureSetServiceListener);
        Assert.assertNotNull(mFeatureSetServiceListener);
    }

    /**
     * @brief Method to test setRadioFrameworkInterfaceInstance .
     */
    @Test
    public void test_isFeatureAvailable() throws RemoteException {
        when(mFeatureSetService.isAvailable(FeatureSet.FEATURE_MEDIA_DAB.getFeatureId())).thenReturn(true);
        mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_MEDIA_DAB.getFeatureId());
    }

    /**
     * @brief Method to test isFeatureAvailableException .
     */
    @Test
    public void test_isFeatureAvailableException() throws RemoteException {
        doThrow(RemoteException.class).when(mFeatureSetService).isAvailable(FeatureSet
                .FEATURE_MEDIA_DAB.getFeatureId());
        mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_MEDIA_DAB.getFeatureId());
    }

    /**
     * @brief Method to test setRadioFrameworkInterfaceInstance .
     */
    @Test
    public void test_requestGetIntFeature() throws RemoteException {
        mFeatureSetServiceManager.requestGetIntFeature(FeatureSet
                .FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId());
        Assert.assertNotNull(mFeatureSetService.getIntFeature(FeatureSet
                .FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId()));

    }

    /**
     * @brief Method to test isFeatureAvailableException .
     */
    @Test
    public void test_requestGetIntFeatureException() throws RemoteException {
        doThrow(RemoteException.class).when(mFeatureSetService).getIntFeature(FeatureSet
                .FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId());
        mFeatureSetServiceManager.requestGetIntFeature(FeatureSet
                .FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId());

    }

    /**
     * @brief Method to test isFeatureAvailableException .
     */
    @Test
    public void test_requestGetIntFeatureException_mFeatureSetService_null() throws Exception {
        try {
            Field stepExprField = mFeatureSetServiceManager.getClass().getDeclaredField("mFeatureSetService");
            FieldSetter.setField(mFeatureSetServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mFeatureSetServiceManager.requestGetIntFeature(FeatureSet
                .FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId());

    }

    /**
     * @brief Method to  NotifyServiceConnected
     */
    @Test
    public void test_NotifyServiceConnected() throws Exception {
        mFeatureSetServiceListener.notifyFsServiceConnected();
        Assert.assertNotNull(mFeatureSetServiceManager);
    }

    /**
     * @brief Method to test onServiceConnected .
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field privateField = mFeatureSetServiceManager.getClass().getDeclaredField("mServiceConnection");
        privateField.setAccessible(true);
        mServiceConnectionObject =  privateField.get(mFeatureSetServiceManager);
        Method method = mServiceConnectionObject.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(mServiceConnectionObject, name, service);
    }

    /**
     * @brief Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception{
        Field privateField = mFeatureSetServiceManager.getClass().getDeclaredField("mServiceConnection");
        privateField.setAccessible(true);
        mServiceConnectionObject =  privateField.get(mFeatureSetServiceManager);
        Method method = mServiceConnectionObject.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(mServiceConnectionObject, name);
    }

}
