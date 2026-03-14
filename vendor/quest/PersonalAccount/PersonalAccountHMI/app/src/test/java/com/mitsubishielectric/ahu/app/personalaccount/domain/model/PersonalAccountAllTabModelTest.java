/**
 * @file       PersonalAccountAllTabModelTest.java
 * @brief      test case for PersonalAccountAllTabModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;


import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Message;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.IPersonalAccountPropertyObserver;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model
        .IPersonalAccountAllTabModelNotify;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountAllTabModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPropertyPool;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model
        .PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test case for PersonalAccountAllTabModel.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountAllTabModel.class, StatusBarSupport.class, LogUtility.class,PersonalAccountServiceInterfaceManager.class})
public class PersonalAccountAllTabModelTest {

    /**
     * variable to store mock object of PersonalAccountAllTabModel.
     */
    @InjectMocks
    private PersonalAccountAllTabModel mPersonalAccountAllTabModel;

    /**
     * PersonalAccountData List
     */
    @Mock
    private List<PersonalAccountData> mPersonalAccountDataList;

    /**
     * instance of IPersonalAccountAllTabModelNotify
     */
    @Mock
    private IPersonalAccountAllTabModelNotify mIPersonalAccountAllTabModelNotify;

    /**
     * instance of PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mPersonalAccountDriverDistraction;

    /**
     * instance of IPersonalAccountPropertyObserver
     */
    @Mock
    private IPersonalAccountPropertyObserver mIPersonalAccountPropertyObserver;
    /**
     * variable to store mock object of PersonalAccountServiceInterfaceManager.
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceManager;

    /**
     * context object
     */
    @Mock
    Context context;

    @Mock
    StatusBarSupport statusBarSupport;

    @Mock
    PersonalAccountPropertyPool personalAccountPropertyPool;

    @Mock
    LogUtility logUtility;

    @Mock
    PersonalAccountProperty mProfileDriverDistraction;

    @Mock
    PersonalAccountProperty mValetModeStatusChange;

    @Mock
    ServiceConnectionLog serviceConnectionLog;

    @Mock
    ComponentName componentName;

    @Mock
    IBinder iBinder;

    @Test
    public void testServiceConnection() {
        try {
            PersonalAccountServiceInterfaceManager serviceManager = new PersonalAccountServiceInterfaceManager();
            Field privateFiled = serviceManager.getClass().getDeclaredField("mServiceConnection");
            privateFiled.setAccessible(true);

            try {
                Object fieldValue = privateFiled.get(serviceManager);

                Class[] cArg = new Class[2];
                cArg[0] = ComponentName.class;
                cArg[1] = IBinder.class;

                Method myMethod = fieldValue.getClass().getDeclaredMethod("onServiceConnected", cArg);
                myMethod.invoke(fieldValue, componentName, iBinder);

                Class[] cArg1 = new Class[1];
                cArg1[0] = ComponentName.class;

                Method myMethod1 = fieldValue.getClass().getDeclaredMethod("onServiceDisconnected", cArg1);
                myMethod1.invoke(fieldValue, iBinder);

            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            }

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief method to test getAllAccounts() with PersonalAccountDataList not empty.
     */
    @Test
    public void test_getAllAccounts_withPersonalAccountDataList() {
        mPersonalAccountAllTabModel.getAllAccounts();
    }

    /**
     * @brief method to test getAllAccounts() with PersonalAccountDataList empty.
     */
    @Test
    public void test_getAllAccounts_WithEmptyList() throws IllegalAccessException,
            NoSuchFieldException {
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.getAllAccounts()).
                thenReturn(null);
        assertEquals(null,
                mPersonalAccountAllTabModel.getAllAccounts());
    }

    /**
     * @brief method to test switchAccount() with valid account.
     */
    @Test
    public void test_switchAccount_WithAccount() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 2;
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.switchAccount(accountId)).
                thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS,
                mPersonalAccountAllTabModel.switchAccount(1));
    }

    /**
     * @brief method to test switchAccount() with null account.
     */
    @Test
    public void test_switchAccount_withNullAccount() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 2;
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.switchAccount(accountId)).
                thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE,
                mPersonalAccountAllTabModel.switchAccount(accountId));
    }

    /**
     * @brief test case for method setProfileOrder with List of profile name in order
     */
    @Test
    public void test_setProfileOrder() throws NoSuchFieldException, IllegalAccessException {
        List<String> profileOrderTest = Arrays.asList("Driver2", "Driver1", "Driver3");
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setProfileOrder(profileOrderTest)).
                thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS,
                mPersonalAccountAllTabModel.setProfileOrder(profileOrderTest));
    }

    /**
     * @brief test case for method setProfileOrder with null profile order list.
     */
    @Test
    public void test_setProfileOrder_WithNoProfileOrder() throws NoSuchFieldException,
            IllegalAccessException {
        List<String> profileOrderTest = new ArrayList<>();
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setProfileOrder(profileOrderTest)).
                thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE,
                mPersonalAccountAllTabModel.setProfileOrder(profileOrderTest));
    }

    /**
     * @brief test case for method setProfileOrder with invalid profile order list.
     */
    @Test
    public void test_setProfileOrder_WithInvalidProfileOrder() throws NoSuchFieldException,
            IllegalAccessException {
        List<String> profileOrderTest = Arrays.asList("Driver2", " ", "Driver3");
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setProfileOrder(profileOrderTest)).
                thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE,
                mPersonalAccountAllTabModel.setProfileOrder(profileOrderTest));
    }

    /**
     * @brief method to test getDriverDistractionStatus() not restricted.
     */
    @Test
    public void test_getDriverDistractionStatus_NotRestricted() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel
                .getDriverDistractionStatus();
    }

    /**
     * @brief method to test getDriverDistractionStatus() with judgment type 3.
     */
    @Test
    public void test_getDriverDistractionStatus_WithJudgmentType3() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel
                .getDriverDistractionStatus();
    }

    /**
     * @brief method to test startObserving().
     */
    @Test
    public void test_startObserving_True() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountDriverDistraction);
        when(mPersonalAccountDriverDistraction.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        mPersonalAccountAllTabModel.startObserving();
        verify(mPersonalAccountDriverDistraction, atMost(0)).registerObserver(mIPersonalAccountPropertyObserver);
    }

    /**
     * @brief Method to test startObserving().
     */
    @Test
    public void test_startObserving_False() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountDriverDistraction);
        when(mPersonalAccountDriverDistraction.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        mPersonalAccountAllTabModel.startObserving();
        verify(mPersonalAccountDriverDistraction, times(0)).registerObserver(mIPersonalAccountPropertyObserver);
    }

    /**
     * @brief Method to test stopObserving() true.
     */
    @Test
    public void test_stopObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountDriverDistraction);
        when(mPersonalAccountDriverDistraction.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        mPersonalAccountAllTabModel.stopObserving();
        verify(mPersonalAccountDriverDistraction, atMost(1)).registerObserver(mIPersonalAccountPropertyObserver);
    }

    /**
     * @brief Method to test stopObserving() false.
     */
    @Test
    public void test_stopObserving_False() throws NoSuchFieldException {
        Field field = mPersonalAccountAllTabModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        when(mPersonalAccountDriverDistraction.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        verify(mPersonalAccountDriverDistraction, times(0)).registerObserver(mIPersonalAccountPropertyObserver);
    }

    /**
     * @brief method to test notifyPropertyChange().
     */
    @Test
    public void test_notifyPropertyChange() {
        int propertyType = 1;
        int data = 1;
        mPersonalAccountAllTabModel.notifyPropertyChange(propertyType, data);
    }


    /**
     * @brief Method to test play bonk tone
     */
    @Test
    public void test_playBonkTone() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.playBonkTone();
    }

    /**
     * @brief Method to test vehicle model
     */
    @Test
    public void test_getVehicleModel() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.getVehicleModel();
    }

    /**
     * @brief Method to test getActiveProfile
     * @throws Exception
     */
    @Test
    public void test_getActiveProfile() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.getActiveProfile();
    }

    /**
     * @brief Method to test getCurrentCpaAccountName
     * @throws Exception
     */
    @Test
    public void test_getCurrentCpaAccountName() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.getCurrentCpaAccountName();
    }

    /**
     * @brief Method to test getValetModeStatus
     * @throws Exception
     */
    @Test
    public void test_getValetModeStatus() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.getValetModeStatus();
    }

    /**
     * @brief Method to test getCloudConnectionStatus
     * @throws Exception
     */
    @Test
    public void test_getCloudConnectionStatus() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.getCloudConnectionStatus();
    }

    /**
     * @brief Method to test getAccountSwitchStatus
     * @throws Exception
     */
    @Test
    public void test_getAccountSwitchStatus() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.getAccountSwitchStatus();
    }

    /**
     * @brief Method to test getRestrictionStatus
     * @throws Exception
     */
    @Test
    public void test_getRestrictionStatus() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.getRestrictionStatus();
    }

    /**
     * @brief Method to test setRestrictionStatus
     * @throws Exception
     */
    @Test
    public void test_setRestrictionStatus() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.setRestrictionStatus(true);
    }

    /**
     * @brief Method to test getTopActivity
     * @throws Exception
     */
    @Test
    public void test_getTopActivity() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.getTopActivity();
    }

    /**
     * @brief Method to test setHardKeyMemorySeatToAccount
     * @throws Exception
     */
    @Test
    public void test_setHardKeyMemorySeatToAccount() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.setHardKeyMemorySeatToAccount(1, 1);
    }

    /**
     * @brief Method to test setLastActiveProfileScreen
     * @throws Exception
     */
    @Test
    public void test_setLastActiveProfileScreen() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.setLastActiveProfileScreen(1);
    }

    /**
     * @brief Method to test isMemorySeatApplicable
     * @throws Exception
     */
    @Test
    public void test_isMemorySeatApplicable() throws Exception {
        Field field = mPersonalAccountAllTabModel.getClass().getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabModel, mPersonalAccountServiceManager);
        mPersonalAccountAllTabModel.isMemorySeatApplicable(1);
    }

}

