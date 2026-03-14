/**
 * @file       PersonalAccountDialogModelTest.java
 * @brief      test case for PersonalAccountDialogModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.components.IPersonalAccountPropertyObserver;

import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model
        .IPersonalAccountDialogModelNotify;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountDialogModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPropertyPool;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief test case for PersonalAccountDialogModel.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})

public class PersonalAccountDialogModelTest {

    /**
     * instance of PersonalAccountDialogModel
     */
    @InjectMocks
    private PersonalAccountDialogModel mPersonalAccountDialogModel;

    /**
     * instance of PersonalAccountProperty
     */
    @Mock
    private PersonalAccountProperty mPersonalAccountDriverDistraction;

    /**
     * instance of  IPersonalAccountDialogModelNotify
     */
    @Mock
    private IPersonalAccountDialogModelNotify mPersonalAccountDialogPresenter;

    /**
     * @brief method to test  notifyPropertyChange().
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        mPersonalAccountDialogModel = new PersonalAccountDialogModel();
        Field field = mPersonalAccountDialogModel.getClass()
                .getDeclaredField("mProfileDialogPresenter");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogModel, mPersonalAccountDialogPresenter);
        mPersonalAccountDialogPresenter.onDistractionStatusChanged(1);
        mPersonalAccountDialogModel.notifyPropertyChange(2, 1);
        verify(mPersonalAccountDialogPresenter, times(2))
                .onDistractionStatusChanged(1);
    }

    /**
     * @brief method to test startObserving() true.
     */
    @Test
    public void test_startObserving_True() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountDialogModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogModel, mPersonalAccountDriverDistraction);
        when(mPersonalAccountDriverDistraction.registerObserver(mPersonalAccountDialogModel))
                .thenReturn(true);
        mPersonalAccountDialogModel.startObserving();
    }

    /**
     * @brief method to test startObserving() false.
     */
    @Test
    public void test_startObserving_False() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountDialogModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogModel, mPersonalAccountDriverDistraction);
        when(mPersonalAccountDriverDistraction.registerObserver(mPersonalAccountDialogModel))
                .thenReturn(false);
        mPersonalAccountDialogModel.startObserving();
    }

    /**
     * @brief method to test stopObserving() true.
     */
    @Test
    public void test_stopObserving_True() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountDialogModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogModel, mPersonalAccountDriverDistraction);
        when(mPersonalAccountDriverDistraction.unRegisterObserver(mPersonalAccountDialogModel))
                .thenReturn(true);
        mPersonalAccountDialogModel.stopObserving();
    }

    /**
     * @brief method to test stopObserving() false.
     */
    @Test
    public void test_stopObserving_False() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountDialogModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogModel, mPersonalAccountDriverDistraction);
        when(mPersonalAccountDriverDistraction.unRegisterObserver(mPersonalAccountDialogModel))
                .thenReturn(false);
        mPersonalAccountDialogModel.stopObserving();
    }

    /**
     * @brief method to test getDriverDistractionStatus().
     */
    @Test
    public void test_getDriverDistractionStatus() throws Exception {
        Field field = mPersonalAccountDialogModel.getClass()
                .getDeclaredField("mProfileDriverDistraction");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogModel, mPersonalAccountDriverDistraction);
        mPersonalAccountDialogModel.getDriverDistractionStatus();
    }

    /**
     * @brief method to test addPresenterListener().
     */
    @Test
    public void test_addPresenterListener() {
        mPersonalAccountDialogModel.addPresenterListener(mPersonalAccountDialogPresenter);
        verify(mPersonalAccountDialogPresenter, never()).onDistractionStatusChanged(1);
    }
}