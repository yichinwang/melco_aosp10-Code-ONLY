/**
 * @file       PersonalAccountChangeWelcomePopupPresenterTest.java
 * @brief      test case for PersonalAccountChangeWelcomePopupPresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChangeWelcomePopupModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountChangePopupSizeFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test class for PersonalAccountChangeWelcomePopupPresenter.class
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class PersonalAccountChangeWelcomePopupPresenterTest {

    /**
     * @brief mock object for PersonalAccountChangeWelcomePopupPresenter
     */
    @InjectMocks
    private PersonalAccountChangeWelcomePopupPresenter mPersonalAccountChangeWelcomePopupPresenter;

    /**
     * @brief mock object for ProfileChangeWelcomePopupFragment
     */
    @Mock
    private PersonalAccountChangePopupSizeFragment mPersonalAccountChangePopupSizeFragment;

    /**
     * @brief mock object for PersonalAccountChangeWelcomePopupModel
     */
    @Mock
    private PersonalAccountChangeWelcomePopupModel mPersonalAccountChangeWelcomePopupModel;

    /**
     * @brief method to be called before a test case
     */
    @Before
    public void setup() {
        mPersonalAccountChangeWelcomePopupPresenter =
                new PersonalAccountChangeWelcomePopupPresenter(mPersonalAccountChangePopupSizeFragment);
    }

    /**
     * @brief method to test setAccountPopupSize() with valid popup size
     */
    @Test
    public void test_setAccountPopupSize_WithValidPopupSize() throws NoSuchFieldException,
            IllegalAccessException {
        int newSize = 1;
        Field field = mPersonalAccountChangeWelcomePopupPresenter.getClass()
                .getDeclaredField("mProfileWelcomePopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeWelcomePopupPresenter, mPersonalAccountChangeWelcomePopupModel);
        when(mPersonalAccountChangeWelcomePopupModel.setAccountPopupSize(2, newSize))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        mPersonalAccountChangeWelcomePopupPresenter.setAccountPopupSize(2, newSize);
        verify(mPersonalAccountChangePopupSizeFragment, times(1)).updateEditTabView();
    }

    /**
     * @brief method to test setAccountPopupSize() with invalid PopupSize
     */
    @Test
    public void test_setAccountPopupSize_WithInvalidPopupSize() throws NoSuchFieldException,
            IllegalAccessException {
        int newSize = 5;
        Field field = mPersonalAccountChangeWelcomePopupPresenter.getClass()
                .getDeclaredField("mProfileWelcomePopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeWelcomePopupPresenter, mPersonalAccountChangeWelcomePopupModel);
        when(mPersonalAccountChangeWelcomePopupModel.setAccountPopupSize(2, newSize))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountChangeWelcomePopupPresenter.setAccountPopupSize(2, newSize);
        verify(mPersonalAccountChangePopupSizeFragment, times(0)).updateEditTabView();

    }

    /**
     * @brief method to test setProfilePopupSize() with invalid Profile Name
     */
    @Test
    public void test_setAccountPopupSize_WithInvalidProfileName() throws NoSuchFieldException,
            IllegalAccessException {
        int newSize = 5;
        Field field = mPersonalAccountChangeWelcomePopupPresenter.getClass()
                .getDeclaredField("mProfileWelcomePopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeWelcomePopupPresenter, mPersonalAccountChangeWelcomePopupModel);
        when(mPersonalAccountChangeWelcomePopupModel.setAccountPopupSize(2, newSize))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountChangeWelcomePopupPresenter.setAccountPopupSize(2, newSize);
        verify(mPersonalAccountChangePopupSizeFragment, times(0)).updateEditTabView();

    }

    /**
     * @brief method to test nullifyInstance
     * @throws Exception
     */
    @Test
    public void test_nullifyInstance() throws Exception {
        Field field = mPersonalAccountChangeWelcomePopupPresenter.getClass()
                .getDeclaredField("mProfileWelcomePopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeWelcomePopupPresenter, mPersonalAccountChangeWelcomePopupModel);
        mPersonalAccountChangeWelcomePopupPresenter.nullifyInstance();
    }
}


