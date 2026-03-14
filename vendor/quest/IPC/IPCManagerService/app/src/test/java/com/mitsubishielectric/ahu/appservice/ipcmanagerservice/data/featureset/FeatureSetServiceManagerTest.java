package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.featureset;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

@RunWith(PowerMockRunner.class)
@PrepareForTest({FeatureSetServiceManager.class, ComponentName.class})
public class FeatureSetServiceManagerTest {

    /**
     * Member variable to hold the instance of FeatureSetServiceManager
     */
    @InjectMocks
    FeatureSetServiceManager featureSetServiceManager;

    /**
     * Member variable to hold the instance of IFeatureSetService
     */
    @Mock
    IFeatureSetService mFeatureSetServiceInterface;

    /**
     * Member variable to hold the instance of ComponentName
     */
    @Mock
    ComponentName mComponentName;

    /**
     * Member variable to hold the instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Member variable to hold the instance of Ibinder
     */
    @Mock
    IBinder mIBinder;

    /**
     * Member variable to hold the instance of Intent
     */
    @Mock
    Intent mIntent;

    /**
     * Member variable to hold the instance of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        Whitebox.setInternalState(featureSetServiceManager, "mLoggerInstance", mLoggerInstance);
    }

    /**
     * @brief Method to check getinstance.
     */
    @Test
    public void getinstance() {
        FeatureSetServiceManager.getInstance();
    }

    /**
     * @brief Method to check isSettingsApplicable.
     */
    @Test
    public void test_isSettingsApplicable_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(mFeatureSetServiceInterface).getIntFeature(1);
        featureSetServiceManager.isSettingsApplicable(1);
    }

    /**
     * @brief Method to check isSettingsApplicable.
     */
    @Test
    public void test_isSettingsApplicable() throws Exception {
        when(mFeatureSetServiceInterface.getIntFeature(1)).thenReturn(1);
        featureSetServiceManager.isSettingsApplicable(1);
    }

    /**
     * @brief Method to check isSettingsApplicable.
     */
    @Test
    public void test_isSettingsApplicable_null() {
        Whitebox.setInternalState(featureSetServiceManager, "mFeatureSetServiceInterface", (Object[]) null);
        featureSetServiceManager.isSettingsApplicable(1);
    }

    /**
     * @brief Method to check isFeatureAvailable.
     */
    @Test
    public void test_isFeatureAvailable_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(mFeatureSetServiceInterface).isAvailable(1);
        featureSetServiceManager.isFeatureAvailable(1);
    }

    /**
     * @brief Method to check isFeatureAvailable.
     */
    @Test
    public void test_isFeatureAvailable() throws Exception {
        when(mFeatureSetServiceInterface.isAvailable(1)).thenReturn(true);
        featureSetServiceManager.isFeatureAvailable(1);
    }

    /**
     * @brief Method to check isFeatureAvailable.
     */
    @Test
    public void test_isFeatureAvailable_null() {
        Whitebox.setInternalState(featureSetServiceManager, "mFeatureSetServiceInterface", (Object[]) null);
        featureSetServiceManager.isFeatureAvailable(1);
    }

    /**
     * @brief Method to check bindService.
     */
    @Test
    public void test_bindservice() {
        Whitebox.setInternalState(featureSetServiceManager, "mFeatureSetServiceInterface", (Object[]) null);
        featureSetServiceManager.bindService(mContext);
        when(mContext.bindService(any(Intent.class), any(ServiceConnection.class), anyInt())).thenReturn(true);
        featureSetServiceManager.bindService(mContext);
    }

    /**
     * @brief Method to check onServiceConnected.
     */
    @Test
    public void test_OnServiceConnected() {
        PowerMockito.when(IFeatureSetService.Stub.asInterface(mIBinder)).thenReturn(mFeatureSetServiceInterface);
        featureSetServiceManager.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Method to check onServiceDisconnected.
     */
    @Test
    public void test_OnServiceDisConnected() {
        featureSetServiceManager.onServiceDisconnected(mComponentName);
    }

}