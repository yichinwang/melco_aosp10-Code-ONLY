/**
 * @file       PersonalAccountBaseModelTest.java
 * @brief      test case for PersonalAccountBaseModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.content.Context;
import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.personalaccount.common.components
        .IPersonalAccountPropertyObserver;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.IPersonalAccountBaseModelNotify;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBaseModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model
        .PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountBasePresenter;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test case for PersonalAccountBaseModel.class
 */
@RunWith(MockitoJUnitRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountBaseModelTest {

    /**
     * instance of IPersonalAccountPropertyObserver
     */
    @Mock
    private IPersonalAccountPropertyObserver mIPersonalAccountPropertyObserver;
    /**
     * variable to store mock object of PersonalAccountBaseModel.
     */
    @InjectMocks
    private PersonalAccountBaseModel mPersonalAccountBaseModel;
    /**
     * instance of PersonalAccountBasePresenter
     */
    private PersonalAccountBasePresenter mPersonalAccountBasePresenterObject;

    /**
     * instance of  PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mPersonalAccountServiceInitialize;

    /**
     * instance of PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mCompleted;

    /**
     * instance of PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mAccountSwitching;

    /**
     * instance of PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mDeleting;

    /**
     * variable to store mock object of PersonalAccountServiceInterfaceManager.
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceInterfaceManager;

    /**
     * mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * variable to store mock object of IPersonalAccountBaseModelNotify.
     */
    @Mock
    private IPersonalAccountBaseModelNotify mPersonalAccountBasePresenter;

    /**
     * @brief method to test initializeService() with context.
     */
    @Test
    public void test_initializeService_withContext() {
        verify(mPersonalAccountServiceInitialize,times(0))
                .registerObserver(mIPersonalAccountPropertyObserver);
    }

    /**
     * @brief method to test addPresenterListener().
     */
    @Test
    public void test_addPresenterListener_true() {
        mPersonalAccountBaseModel.addPresenterListener(mPersonalAccountBasePresenterObject);
        verify(mPersonalAccountBasePresenter, atMost(1))
                .onServiceConnected(1);
    }

    /**
     * @brief method to test startObserving() true.
     */
    @Test
    public void test_startObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass()
                .getDeclaredField("mProfileServiceInitialize");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInitialize);

        Field field1 = mPersonalAccountBaseModel.getClass()
                .getDeclaredField("mCompleted");
        field1.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mCompleted);

        Field field2 = mPersonalAccountBaseModel.getClass()
                .getDeclaredField("mAccountSwitching");
        field2.setAccessible(true);
        field2.set(mPersonalAccountBaseModel, mAccountSwitching);

        Field field3 = mPersonalAccountBaseModel.getClass()
                .getDeclaredField("mDeleting");
        field3.setAccessible(true);
        field3.set(mPersonalAccountBaseModel, mDeleting);
        mPersonalAccountBaseModel.startObserving();
        verify(mPersonalAccountServiceInitialize, atMost(1))
                .registerObserver(mIPersonalAccountPropertyObserver);
    }

    /**
     * @brief method to test startObserving() false.
     */
    @Test
    public void test_startObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass()
                .getDeclaredField("mProfileServiceInitialize");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInitialize);
        mPersonalAccountBaseModel.startObserving();
        verify(mPersonalAccountServiceInitialize, times(0))
                .registerObserver(mIPersonalAccountPropertyObserver);
    }

    /**
     * @brief method to test stopObserving() true.
     */
    @Test
    public void test_stopObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass()
                .getDeclaredField("mProfileServiceInitialize");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInitialize);
        mPersonalAccountBaseModel.stopObserving();
        verify(mPersonalAccountServiceInitialize, atMost(1))
                .unRegisterObserver(mIPersonalAccountPropertyObserver);
    }

    /**
     * @brief method to test stopObserving() false.
     */
    @Test
    public void test_stopObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass()
                .getDeclaredField("mProfileServiceInitialize");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInitialize);
        mPersonalAccountBaseModel.stopObserving();
        verify(mPersonalAccountServiceInitialize, times(0))
                .registerObserver(mIPersonalAccountPropertyObserver);
    }

    /**
     * @brief method to test notifyPropertyChange().
     */
    @Test
    public void test_notifyPropertyChange() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mProfileBasePresenter");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountBasePresenter);
        mPersonalAccountBasePresenter.onServiceConnected(PersonalAccountConstants.Property.PROFILE_SERVICE_CONNECTION);
        mPersonalAccountBaseModel.notifyPropertyChange(1, 1);
        verify(mPersonalAccountBasePresenter, atMost(2))
                .onServiceConnected(1);
    }

    /**
     * @brief method to test notifyPropertyChange().
     */
    @Test
    public void test_notifyPropertyChange_notServiceConnection() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mProfileBasePresenter");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountBasePresenter);
        mPersonalAccountBasePresenter.onServiceConnected(PersonalAccountConstants.Property.PROFILE_SERVICE_CONNECTION);
        mPersonalAccountBaseModel.notifyPropertyChange(0, 1);
        verify(mPersonalAccountBasePresenter, atMost(2))
                .onServiceConnected(1);
    }

    /**
     * @brief method to test initializeService
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_initializeService() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.initializeService(mContext);
    }

    /**
     * @brief method to test activeAccountSwitching
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_activeAccountSwitching() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.activeAccountSwitching(1);
    }

    /**
     * @brief method to test getLastActiveAccount
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getLastActiveAccount() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.getLastActiveAccount();
    }

    /**
     * @brief method to test unInitializeService
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_unInitializeService() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.unInitializeService(mContext);
    }

    /**
     * @brief method to test getTimerRunningStatus
     * @throws Exception
     */
    @Test
    public void test_getTimerRunningStatus() throws Exception {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.getTimerRunningStatus();
    }

    /**
     * @brief method to test setRestrictionStatus
     * @throws Exception
     */
    @Test
    public void test_setRestrictionStatus() throws Exception {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.setRestrictionStatus(true);
    }

    /**
     * @brief method to test getLastActiveProfileScreen
     * @throws Exception
     */
    @Test
    public void test_getLastActiveProfileScreen() throws Exception {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.getLastActiveProfileScreen();
    }

    /**
     * @brief method to test setLastActiveProfileScreen
     * @throws Exception
     */
    @Test
    public void test_setLastActiveProfileScreen() throws Exception {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.setLastActiveProfileScreen(1);
    }

    /**
     * @brief method to test getTopActivity
     * @throws Exception
     */
    @Test
    public void test_getTopActivity() throws Exception {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.getTopActivity();
    }

    /**
     * @brief method to test playBonkTone
     * @throws Exception
     */
    @Test
    public void test_playBonkTone() throws Exception {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.playBonkTone();
    }

    /**
     * @brief method to test isServiceConnected
     * @throws Exception
     */
    @Test
    public void test_isServiceConnected() throws Exception {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.isServiceConnected();
    }

    /**
     * @brief method to test nullifyActivityContext
     * @throws Exception
     */
    @Test
    public void test_nullifyActivityContext() throws Exception {
        Field field = mPersonalAccountBaseModel.getClass().getDeclaredField("mPersonalAccountServiceInterfaceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountBaseModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountBaseModel.nullifyActivityContext();
    }
}

