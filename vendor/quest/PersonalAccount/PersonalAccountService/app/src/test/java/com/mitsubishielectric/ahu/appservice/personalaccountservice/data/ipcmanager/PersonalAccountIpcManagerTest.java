/**
 * @file VehicleSettingsManagerTest.java
 * @brief This file contains the Junit test cases for VehicleSettingsManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shimly Ramesh
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ipcmanager;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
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

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountIpcManager.class, LogUtility.class, IipcMangerServiceListener.Stub.class})
public class PersonalAccountIpcManagerTest {
    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of PersonalAccountFssManager
     */
    @InjectMocks
    private PersonalAccountIpcManager personalAccountIpcManager;

    /**
     * Instance of IipcManagerTelematicRequestInterface
     */
    @Mock
    IipcManagerTelematicRequestInterface mIpcServiceCallback = null;

    /**
     * Instance of IipcMangerServiceListener Stub
     */
    @Mock
    IipcMangerServiceListener.Stub mIpcMangerServiceListener;


    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        personalAccountIpcManager = PersonalAccountIpcManager.getInstance();
        Assert.assertNotNull(personalAccountIpcManager);
    }

    @Test
    public void testGetInstance_null() throws Exception {
        Field field = personalAccountIpcManager.getClass().getDeclaredField("sInstance");
        field.setAccessible(true);
        field.set(personalAccountIpcManager, personalAccountIpcManager);
        personalAccountIpcManager = PersonalAccountIpcManager.getInstance();
    }

    /**
     * @brief Method to test bindIPCSetService
     */
    @Test
    public void testBindiPcSetService() throws Exception {
        personalAccountIpcManager.bindIpcManagerService(mContext);
    }

    /**
     * @brief Method to test onServiceConnected
     */
    @Test
    public void testOnServiceConnected_Ibinder() throws Exception {
        try {
            doThrow(RemoteException.class).when(mIpcServiceCallback).unsubscribe(mIpcMangerServiceListener);

            IBinder iBinder = mock(IBinder.class);
            personalAccountIpcManager.onServiceConnected(null, iBinder);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test onServiceConnected for null case
     */
    @Test
    public void testOnServiceConnected() throws Exception {
        personalAccountIpcManager.onServiceConnected(null, null);
    }

    /**
     * @brief Method to test onServiceDisconnected
     */
    @Test
    public void testOnServiceDisconnected() throws Exception {
        personalAccountIpcManager.onServiceDisconnected(null);
    }

    /**
     * @brief Method to test onServiceDisconnected
     */
    @Test
    public void testOnServiceDisconnected_exception() throws Exception {
        doThrow(RemoteException.class).when(mIpcServiceCallback).unsubscribe(mIpcMangerServiceListener);
        personalAccountIpcManager.onServiceDisconnected(null);
    }

    /**
     * @brief Method to test setStatus
     */
    @Test
    public void test_setStatus() throws Exception {
        doThrow(RemoteException.class).when(mIpcServiceCallback).setStatus(DATA_VALUE_ONE, DATA_VALUE_ONE);
        personalAccountIpcManager.setStatus(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }
    /**
     * @brief Method to test setStatus null
     */
    @Test
    public void test_setStatus_null() throws Exception {
        Field field = personalAccountIpcManager.getClass().getDeclaredField("mIpcServiceCallback");
        field.setAccessible(true);
        field.set(personalAccountIpcManager, null);
        personalAccountIpcManager.setStatus(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

}
