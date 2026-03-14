
/**
 * @file PersonalAccountListenerInterfaceTest.java
 * @brief test case for PersonalAccountListenerInterface.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Sandeep CG.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.PersonalAccountService;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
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

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

/**
 * @brief test case for PersonalAccountServiceCallback.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountService.class, PersonalAccountManager.class
        , IPersonalAccountVehicleListener.class, LogUtility.class
        , IPersonalAccountListener.class, PersonalAccountListenerInterface.class
        , IPersonalAccountBroadcastInterface.class})
public class PersonalAccountListenerInterfaceTest {

    /**
     * instance of PersonalAccountServiceCallback
     */
    @InjectMocks
    private PersonalAccountListenerInterface mPersonalAccountListenerInterface;

    /**
     * instance of PersonalAccountManager
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManagerInstance;

    /**
     * instance of IProfileListener
     */
    @Mock
    private IPersonalAccountListener mIProfileListener;

    /**
     * instance of IPersonalAccountConnectedProfileListener
     */
    @Mock
    private IPersonalAccountConnectedProfileListener mIpersonalAccountConnectedProfileListener;

    /**
     * instance of IPersonalAccountVehicleListener
     */
    @Mock
    private IPersonalAccountVehicleListener mIPersonalAccountVehicleListener;

    /**
     * instance of IPersonalAccountBroadcastInterface
     */
    @Mock
    private IPersonalAccountBroadcastInterface mIPersonalAccountBroadcastInterface;

    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountService.class);
        PowerMockito.mockStatic(PersonalAccountService.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(IPersonalAccountVehicleListener.class);
        PowerMockito.mockStatic(IPersonalAccountBroadcastInterface.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(PersonalAccountListenerInterface.class);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManagerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        mPersonalAccountListenerInterface = new PersonalAccountListenerInterface();

    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_Constructor() {
        mPersonalAccountListenerInterface = new PersonalAccountListenerInterface();
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ZERO)).setBroadcastListener(mPersonalAccountListenerInterface);
    }

    /**
     * @brief method to test isPersonalAccountInitialised function .
     */
    @Test
    public void test_isPersonalAccountInitialised() throws Exception {
        doThrow(RemoteException.class).when(mIProfileListener).notifyPersonalAccountChange(PersonalAccountListenerConstants
                .OperationStatus.ACCOUNT_LOADED);
        PowerMockito.when(mPersonalAccountManagerInstance.isPersonalAccountInitialised()).thenReturn(true);
        mPersonalAccountListenerInterface.registerCallBack(mIProfileListener);
    }

    /**
     * @brief method to test registerCallback success
    //     */
    @Test
    public void test_registerCallBack_success() throws Exception {
        PowerMockito.when(mPersonalAccountManagerInstance.isPersonalAccountInitialised()).thenReturn(false);
        mPersonalAccountListenerInterface.registerCallBack(mIProfileListener);
    }

    /**
     * @brief method to test registerCallback failure.
     */
    @Test
    public void test_registerCallBack_fail() throws NoSuchMethodException {
        mPersonalAccountListenerInterface.registerCallBack(null);
    }


    /**
     * @brief method to test broadcastCallbacks() .
     */
    @Test
    public void test_broadcastCallbacks() throws NoSuchMethodException {
        Bundle bundle = new Bundle();
        mPersonalAccountListenerInterface.broadcastCallbacks(DATA_VALUE_ONE, bundle);
    }

    /**
     * @brief method to test unregisterCallback
     */
    @Test
    public void test_unregisterCallback() {
        mPersonalAccountListenerInterface.unregisterCallback(mIProfileListener);
    }
    /**
     * @brief method to test unregisterCallback null
     */
    @Test
    public void test_unregisterCallback_null() {
        mPersonalAccountListenerInterface.unregisterCallback(null);
    }

    /**
     * @brief method to test registerVehicleModuleCallback
     */
    @Test
    public void test_registerCallBackForVehicleModule() {
        mPersonalAccountListenerInterface.registerCallBackForVehicleModule(mIPersonalAccountVehicleListener);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ZERO)).registerVehicleModuleCallback(mIPersonalAccountVehicleListener);
    }

    /**
     * @brief method to test unregisterVehicleModuleCallback
     */
    @Test
    public void test_unRegisterCallBackForVehicleModule() {
        mPersonalAccountListenerInterface.unregisterCallbackForVehicleModule(mIPersonalAccountVehicleListener);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ZERO)).unregisterVehicleModuleCallback(mIPersonalAccountVehicleListener);
    }
    /**
     * @brief method to test registerUtilInterfaces
     */
    @Test
    public void test_registerUtilInterfaces() {
        Assert.assertNotNull(mPersonalAccountListenerInterface.registerUtilInterfaces());
    }
    /**
     * @brief method to test registerVehicleInterface
     */
    @Test
    public void test_registerVehicleInterface() {
        Assert.assertNotNull(mPersonalAccountListenerInterface.registerVehicleInterface());
    }
    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_registerEventNotificationInterface() {
        Assert.assertNotNull(mPersonalAccountListenerInterface.registerEventNotificationInterface());
    }
    /**
     * @brief method to test registerCallBackForCloudData
     */
    @Test
    public void test_registerCallBackForCloudData() {
        mPersonalAccountListenerInterface.registerCallBackForCloudData(mIpersonalAccountConnectedProfileListener);
    }
    /**
     * @brief method to test unregisterCallbackForCloudData
     */
    @Test
    public void test_unregisterCallbackForCloudData() {
        mPersonalAccountListenerInterface.unregisterCallbackForCloudData(mIpersonalAccountConnectedProfileListener);
    }
    /**
     * @brief method to test broadcastEventNotificationCallbacks
     */
    @Test
    public void test_broadcastEventNotificationCallbacks() {
        mPersonalAccountListenerInterface.broadcastEventNotificationCallbacks(DATA_VALUE_ZERO);
    }

}
