/**
 * @file       PersonalAccountEditTabModelTest.java
 * @brief      test case for PersonalAccountEditTabModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.os.Bundle;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.personalaccount.common.components
        .IPersonalAccountPropertyObserver;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model
        .IPersonalAccountEditTabModelNotify;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountEditTabModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model
        .PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test class for PersonalAccountEditTabModel.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountEditTabModelTest {

    /**
     * instance for PersonalAccountData
     */
    @Mock
    private PersonalAccountData mPersonalAccountData;

    /**
     * instance of IPersonalAccountPropertyObserver
     */
    @Mock
    private IPersonalAccountPropertyObserver mIPersonalAccountPropertyObserver;

    /**
     * instance of IPersonalAccountEditTabModelNotify
     */
    @Mock
    private IPersonalAccountEditTabModelNotify mIPersonalAccountEditTabModelNotify;

    /**
     * instance for PersonalAccountServiceInterfaceManager
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceManager;

    /**
     * instance of PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mPersonalAccountDriverDistraction;

    /**
     * instance of PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mTuneKnobEnter;

    /**
     * instance of PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mTuneKnobLeft;

    /**
     * instance of PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mTuneKnobRight;


    @Mock
    private PersonalAccountProperty mScreenOff;

    /**
     * Instance of PersonalAccountEditTabModel
     */
    @InjectMocks
    private PersonalAccountEditTabModel mPersonalAccountEditTabModel;

    /**
     * @brief method to run before all test methods.
     */
    @Before
    public void setup() {
        mPersonalAccountEditTabModel = new PersonalAccountEditTabModel();
    }

    /**
     * @brief Test case to check getActiveAccount() with valid account
     */
    @Test
    public void test_getActiveAccount_WithValidAccount() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.getActiveAccount()).thenReturn(mPersonalAccountData);
        assertEquals(mPersonalAccountData, mPersonalAccountEditTabModel.getActiveProfile());
    }

    /**
     * @brief Test case to check getActiveAccount() with invalid account
     */
    @Test
    public void test_getActiveAccount_NullAccount() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.getActiveAccount()).thenReturn(null);
        assertEquals(null, mPersonalAccountEditTabModel.getActiveProfile());
    }

    /**
     * @brief method to test getDriverDistractionStatus() not restricted.
     */
    @Test
    public void test_getDriverDistractionStatus_NotRestricted() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.getDriverDistractionStatus();
        verify(mPersonalAccountServiceManager, times(1))
                .getDistractionJudgementState();
    }

    /**
     * @brief method to test getDriverDistractionStatus() with judgment type 3.
     */
    @Test
    public void test_getDriverDistractionStatus_WithJudgmentType3() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.getDriverDistractionStatus();
        verify(mPersonalAccountServiceManager, times(1))
                .getDistractionJudgementState();
    }

    /**
     * @brief method to test startObserving() true.
     */
    @Test
    public void test_startObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountDriverDistraction);

        Field field1 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobEnter");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabModel, mTuneKnobEnter);

        Field field2 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobLeft");
        field2.setAccessible(true);
        field2.set(mPersonalAccountEditTabModel, mTuneKnobLeft);


        Field field3 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobRight");
        field3.setAccessible(true);
        field3.set(mPersonalAccountEditTabModel, mTuneKnobRight);

        Field field4 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mScreenOff");
        field4.setAccessible(true);
        field4.set(mPersonalAccountEditTabModel, mScreenOff);

        when(mPersonalAccountDriverDistraction.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        when(mTuneKnobEnter.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        when(mTuneKnobLeft.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        when(mTuneKnobRight.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        mPersonalAccountEditTabModel.startObserving();
    }

    /**
     * @brief method to test startObserving() false.
     */
    @Test
    public void test_startObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountDriverDistraction);

        Field field1 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobEnter");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabModel, mTuneKnobEnter);

        Field field2 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobLeft");
        field2.setAccessible(true);
        field2.set(mPersonalAccountEditTabModel, mTuneKnobLeft);


        Field field3 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobRight");
        field3.setAccessible(true);
        field3.set(mPersonalAccountEditTabModel, mTuneKnobRight);

        Field field4 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mScreenOff");
        field4.setAccessible(true);
        field4.set(mPersonalAccountEditTabModel, mScreenOff);

        when(mPersonalAccountDriverDistraction.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        when(mTuneKnobEnter.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        when(mTuneKnobLeft.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        when(mTuneKnobRight.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        when(mScreenOff.registerObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        mPersonalAccountEditTabModel.startObserving();
    }

    /**
     * @brief method to test stopObserving() true.
     */
    @Test
    public void test_stopObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountDriverDistraction);

        Field field1 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobEnter");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabModel, mTuneKnobEnter);

        Field field2 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobLeft");
        field2.setAccessible(true);
        field2.set(mPersonalAccountEditTabModel, mTuneKnobLeft);


        Field field3 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobRight");
        field3.setAccessible(true);
        field3.set(mPersonalAccountEditTabModel, mTuneKnobRight);

        Field field4 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mScreenOff");
        field4.setAccessible(true);
        field4.set(mPersonalAccountEditTabModel, mScreenOff);

        when(mPersonalAccountDriverDistraction.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        when(mTuneKnobEnter.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        when(mTuneKnobLeft.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        when(mTuneKnobRight.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        when(mScreenOff.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(true);
        mPersonalAccountEditTabModel.stopObserving();
    }

    /**
     * @brief method to test stopObserving() false.
     */
    @Test
    public void test_stopObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountDriverDistraction);

        Field field1 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobEnter");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabModel, mTuneKnobEnter);

        Field field2 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobLeft");
        field2.setAccessible(true);
        field2.set(mPersonalAccountEditTabModel, mTuneKnobLeft);


        Field field3 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mTuneKnobRight");
        field3.setAccessible(true);
        field3.set(mPersonalAccountEditTabModel, mTuneKnobRight);

        Field field4 = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mScreenOff");
        field4.setAccessible(true);
        field4.set(mPersonalAccountEditTabModel, mScreenOff);

        when(mPersonalAccountDriverDistraction.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        when(mTuneKnobEnter.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        when(mTuneKnobLeft.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        when(mTuneKnobRight.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        when(mScreenOff.unRegisterObserver(mIPersonalAccountPropertyObserver))
                .thenReturn(false);
        mPersonalAccountEditTabModel.stopObserving();
    }

    /**
     * @brief method to test addPresenterListener().
     */
    @Test
    public void test_addPresenterListener() {
        mPersonalAccountEditTabModel.addPresenterListener(mIPersonalAccountEditTabModelNotify);
    }

    /**
     * @brief method to test notifyPropertyChange().
     */
    @Test
    public void test_notifyPropertyChange() {
        int propertyType = 1;
        int data = 1;
        mPersonalAccountEditTabModel.notifyPropertyChange(propertyType, data);
    }

    /**
     * @brief Method to test handleMessage().
     */
    @Test(expected = NullPointerException.class)
    public void test_handleMessage_NotDriverDistraction() throws IllegalAccessException,
            NoSuchFieldException,
            NoSuchMethodException, InvocationTargetException {
        Message message = Mockito.mock(Message.class);
        Field field = mPersonalAccountEditTabModel.getClass().getDeclaredField("mHandler");
        field.setAccessible(true);
        Object object = field.get(mPersonalAccountEditTabModel);
        Method method = object.getClass().getDeclaredMethod(
                "handleMessage", Message.class);
        method.setAccessible(true);
        Bundle bundle = Mockito.mock(Bundle.class);
        when(message.getData()).thenReturn(bundle);
        method.invoke(object, message);
    }

    /**
     * @brief Method to test tuneKnob_register
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_tuneKnob_register() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.tuneKnobRegisterService();
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceManager).tuneKnobRegisterService();
        mPersonalAccountEditTabModel.tuneKnobRegisterService();
    }

    /**
     * @brief Method to test tuneKnob_unregister
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_tuneKnob_unregister() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.tuneKnobUnRegisterService();
        doThrow(new RemoteException()).when(mPersonalAccountServiceManager).tuneKnobUnRegisterService();
        mPersonalAccountEditTabModel.tuneKnobUnRegisterService();
    }

    /**
     * @brief Method to test playBonkTone
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_playBonkTone() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.playBonkTone();
    }

    /**
     * @brief Method to test getVehicleModel
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getVehicleModel() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.getVehicleModel();
    }

    /**
     * @brief Method to test getTopActivity
     * @throws Exception
     */
    @Test
    public void test_getTopActivity() throws Exception {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.getTopActivity();
    }

    /**
     * @brief Method to test setLastActiveProfileScreen
     * @throws Exception
     */
    @Test
    public void test_setLastActiveProfileScreen() throws Exception {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.setLastActiveProfileScreen(1);
    }

    /**
     * @brief Method to test getAllAccounts
     * @throws Exception
     */
    @Test
    public void test_getAllAccounts() throws Exception {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.getAllAccounts();
    }

    /**
     * @brief Method to test isMemorySeatAvailable
     * @throws Exception
     */
    @Test
    public void test_isMemorySeatAvailable() throws Exception {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.isMemorySeatAvailable(1);
    }

    /**
     * @brief Method to test notifyAppEvent
     * @throws Exception
     */
    @Test
    public void test_notifyAppEvent() throws Exception {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.notifyAppEvent(1);
    }

    /**
     * @brief Method to test setAccountMemorySeat
     * @throws Exception
     */
    @Test
    public void test_setAccountMemorySeat() throws Exception {
        Field field = mPersonalAccountEditTabModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabModel, mPersonalAccountServiceManager);
        mPersonalAccountEditTabModel.setAccountMemorySeat(1, 1);
    }

    /**
     * @brief Method to test handleMessage
     * @throws Exception
     */
    @Test
    public void test_handleMessage() throws Exception {
        Message message = Mockito.mock(Message.class);
        Field field = mPersonalAccountEditTabModel.getClass().getDeclaredField("mHandler");
        field.setAccessible(true);
        Object object = field.get(mPersonalAccountEditTabModel);
        Method method = object.getClass().getDeclaredMethod("handleMessage", Message.class);
        method.setAccessible(true);
        Bundle bundle = Mockito.mock(Bundle.class);
        when(message.getData()).thenReturn(bundle);
        when(bundle.getInt("value")).thenReturn(0);
        method.invoke(object, message);
    }
}