/**
 * @file       PersonalAccountChangeNamePresenterTest.java
 * @brief      test case for PersonalAccountChangeNamePresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChangeNameModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view
        .PersonalAccountChangeNameFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test class for PersonalAccountChangeNamePresenter.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountChangeNamePresenterTest {

    /**
     * @brief mock object for PersonalAccountChangeNamePresenter
     */
    @InjectMocks
    private PersonalAccountChangeNamePresenter mPersonalAccountChangeNamePresenter;

    /**
     * @brief mock object for PersonalAccountChangeNameFragment
     */
    @Mock
    private PersonalAccountChangeNameFragment mPersonalAccountChangeNameFragment;

    /**
     * @brief mock object for PersonalAccountChangeNameModel
     */
    @Mock
    private PersonalAccountChangeNameModel mPersonalAccountChangeNameModel;

    /**
     * @brief method to be called before a test case
     */
    @Before
    public void setup() {
        mPersonalAccountChangeNamePresenter = new PersonalAccountChangeNamePresenter(mPersonalAccountChangeNameFragment);
    }

    /**
     * @brief method to test setAccountName with null Account
     */
    @Test
    public void test_setAccountName_WithNullAccount() throws NoSuchFieldException,
            IllegalAccessException { 
        String accountName = null;
        Field field = mPersonalAccountChangeNamePresenter.getClass()
                .getDeclaredField("mPersonalAccountChangeNameModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNamePresenter, mPersonalAccountChangeNameModel);
        when(mPersonalAccountChangeNameModel.setAccountName(3, accountName))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountChangeNamePresenter.setAccountName(3, accountName);
        verify(mPersonalAccountChangeNameFragment, atMost(1))
                .updateEditTabView();
    }

    /**
     * @brief method to test setAccountName,if a account already exist
     */
    @Test
    public void test_setAccountName_WithAccountAlreadyExist() throws NoSuchFieldException,
            IllegalAccessException { 
        String accountName = "driver1";
        Field field = mPersonalAccountChangeNamePresenter.getClass()
                .getDeclaredField("mPersonalAccountChangeNameModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNamePresenter, mPersonalAccountChangeNameModel);
        when(mPersonalAccountChangeNameModel.setAccountName(2, accountName))
                .thenReturn(PersonalAccountConstants.OperationStatus.ACCOUNT_ALREADY_EXIST);
        mPersonalAccountChangeNamePresenter.setAccountName(2, accountName);
        verify(mPersonalAccountChangeNameFragment, atMost(1))
                .updateEditTabView();
    }

    /**
     * @brief method to test setAccountName,if a account name preceding white space
     */
    @Test
    public void test_setAccountName_WithAccountPrecedingSpace() throws NoSuchFieldException,
            IllegalAccessException { 
        String accountName = "  driver1";
        Field field = mPersonalAccountChangeNamePresenter.getClass()
                .getDeclaredField("mPersonalAccountChangeNameModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNamePresenter, mPersonalAccountChangeNameModel);
        when(mPersonalAccountChangeNameModel.setAccountName(2, accountName))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountChangeNamePresenter.setAccountName(2, accountName);
        verify(mPersonalAccountChangeNameFragment, atMost(1))
                .updateEditTabView();
    }

    /**
     * @brief method to test setAccountName success
     */
    @Test
    public void test_setAccountName_Success() throws NoSuchFieldException,
            IllegalAccessException {
        String accountName = "  driver1";
        Field field = mPersonalAccountChangeNamePresenter.getClass()
                .getDeclaredField("mPersonalAccountChangeNameModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNamePresenter, mPersonalAccountChangeNameModel);
        when(mPersonalAccountChangeNameModel.setAccountName(2, accountName))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        mPersonalAccountChangeNamePresenter.setAccountName(2, accountName);
        verify(mPersonalAccountChangeNameFragment, atMost(1))
                .updateEditTabView();
    }

    /**
     * @brief Method to test setFullScreenVisible
     * @throws Exception
     */
    @Test
    public void test_setFullScreenVisible() throws Exception {
        Field field = mPersonalAccountChangeNamePresenter.getClass()
                .getDeclaredField("mPersonalAccountChangeNameModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNamePresenter, mPersonalAccountChangeNameModel);
        mPersonalAccountChangeNamePresenter.setFullScreenVisible(true);
    }

    /**
     *@brief Method to test onKeyPressed
     * @throws Exception
     */
    @Test
    public void test_onKeyPressed() throws Exception {
        Field field = mPersonalAccountChangeNamePresenter.getClass()
                .getDeclaredField("mPersonalAccountChangeNameModel");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNamePresenter, mPersonalAccountChangeNameModel);
        mPersonalAccountChangeNamePresenter.onKeyPressed();
    }
}
