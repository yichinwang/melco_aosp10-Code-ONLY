/**
 * @file       PersonalAccountDialogPresenterTest.java
 * @brief      test case for PersonalAccountDialogPresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountDialogModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountDialogView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view
        .PersonalAccountDialogFragment;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * @brief test case for PersonalAccountDialogPresenter.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountDialogPresenterTest {

    /**
     * instance of PersonalAccountDialogModel
     */
    @Mock
    private PersonalAccountDialogModel mPersonalAccountDialogModel;
    /**
     * instance of IPersonalAccountDialogView
     */
    @Mock
    private IPersonalAccountDialogView mPersonalAccountDialogView;
    /**
     * instance of PersonalAccountDialogPresenter
     */
    @InjectMocks
    private PersonalAccountDialogPresenter mPersonalAccountDialogPresenter;

    /**
     * @brief method to test getDriverDistractionStatus() not restricted.
     */
    @Test
    public void test_getDriverDistractionStatus_NotRestricted() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogModel");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogModel);
        mPersonalAccountDialogModel.getDriverDistractionStatus();
        Field field1 = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogView);
        mPersonalAccountDialogView.disableRestrictionMode();
        mPersonalAccountDialogPresenter.getDriverDistractionStatus();
        verify(mPersonalAccountDialogModel, atLeast(1))
                .getDriverDistractionStatus();
    }

    /**
     * @brief method to test startObserving() true.
     */
    @Test
    public void test_startObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogModel");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogModel);
        mPersonalAccountDialogPresenter.startObserving();
        verify(mPersonalAccountDialogModel, times(1))
                .startObserving();
    }

    /**
     * @brief method to test startObserving() false.
     */
    @Test
    public void test_startObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogModel");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogModel);
        mPersonalAccountDialogPresenter.startObserving();
        verify(mPersonalAccountDialogModel, times(1))
                .startObserving();
    }

    /**
     * @brief method to test stopObserving() true.
     */
    @Test
    public void test_stopObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogModel");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogModel);
        mPersonalAccountDialogPresenter.stopObserving();
        verify(mPersonalAccountDialogModel, times(1))
                .stopObserving();
    }

    /**
     * @brief method to test stopObserving() false.
     */
    @Test
    public void test_stopObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogModel");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogModel);
        mPersonalAccountDialogPresenter.stopObserving();
        verify(mPersonalAccountDialogModel, times(1))
                .stopObserving();
    }

    /**
     * @brief method to test onDistractionStatusChanged().
     */
    @Test
    public void test_onDistractionStatusChanged() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogModel");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogModel);
        Field field1 = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogView);
        mPersonalAccountDialogView.disableRestrictionMode();
        verify(mPersonalAccountDialogView, atLeast(1))
                .disableRestrictionMode();
    }

    /**
     * @brief method to test onDistractionStatusChanged() enableRestrictionMode.
     */
    @Test
    public void test_onDistractionStatusChanged_WithEnableRestrictionMode()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogModel");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogModel);
        Field field1 = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogView);
        mPersonalAccountDialogView.enableRestrictionMode();
        verify(mPersonalAccountDialogView, atLeast(1))
                .enableRestrictionMode();
    }

    /**
     * @brief method to test onDistractionStatusChanged() enableRestrictionMode.
     */
    @Test
    public void test_onDistractionStatusChangedStatus() throws NoSuchFieldException,
            IllegalAccessException {
        PersonalAccountDialogFragment dialogFragment = Mockito.mock(PersonalAccountDialogFragment.class);
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogView");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, dialogFragment);
        mPersonalAccountDialogPresenter.onDistractionStatusChanged(1);
    }

    /**
     * @brief method to test onDistractionStatusChanged() enableRestrictionMode.
     */
    @Test
    public void test_onDistractionStatusChangedStatus_notRestricted() throws NoSuchFieldException,
            IllegalAccessException {
        PersonalAccountDialogFragment dialogFragment = Mockito.mock(PersonalAccountDialogFragment.class);
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogView");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, dialogFragment);
        mPersonalAccountDialogPresenter.onDistractionStatusChanged(0);
    }

    /**
     * @brief method to test onRvcStateChanged
     * @throws Exception
     */
    @Test
    public void test_onRvcStateChanged() throws Exception {
        Field field1 = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogView);
        mPersonalAccountDialogPresenter.onRvcStateChanged();
    }

    /**
     * @brief method to test nullifyInstance
     * @throws Exception
     */
    @Test
    public void test_nullifyInstance() throws Exception {
        Field field = mPersonalAccountDialogPresenter.getClass()
                .getDeclaredField("mProfileDialogModel");
        field.setAccessible(true);
        field.set(mPersonalAccountDialogPresenter, mPersonalAccountDialogModel);
        mPersonalAccountDialogPresenter.nullifyInstance();
    }
}