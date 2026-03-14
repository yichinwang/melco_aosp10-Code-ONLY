/**
 * @file       PersonalAccountDeleteModelTest.java
 * @brief      test case for PersonalAccountDeleteModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountDeleteModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model
        .PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter
        .PersonalAccountDeletePresenter;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * @brief test case for PersonalAccountDeleteModel.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountDeleteModelTest {

    /**
     * instance for PersonalAccountDeleteModel
     */
    @InjectMocks
    private PersonalAccountDeleteModel mPersonalAccountDeleteModel;

    /**
     * instance for PersonalAccountServiceInterfaceManager
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceManager;

    /**
     * instance for PersonalAccountDeletePresenter
     */
    @Mock
    private PersonalAccountDeletePresenter mPersonalAccountDeletePresenter;

    /**
     * @brief method which needs to be executed before the test
     */
    @Before
    public void setup() {
        mPersonalAccountDeleteModel = new PersonalAccountDeleteModel();
    }

    /**
     * @brief method to test deleteAccount() with valid account
     */
    @Test
    public void test_deleteAccount_account_notNull() throws Exception {
        int accountId = 3;
        Field field = mPersonalAccountDeleteModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountDeleteModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.deleteAccount(accountId))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus
                .SUCCESS, mPersonalAccountDeleteModel.deleteAccount(accountId));
    }

    /**
     * @brief method to test deleteAccount() with invalid account
     */
    @Test
    public void test_deleteAccount_for_account_Null() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 3;
        Field field = mPersonalAccountDeleteModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountDeleteModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.deleteAccount(accountId))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus
                .FAILURE, mPersonalAccountDeleteModel.deleteAccount(accountId));
    }

    /**
     * @brief method to test switchToLastActiveAccount() success
     */
    @Test
    public void test_switchToLastActiveAccount_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDeleteModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountDeleteModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.switchToLastActiveAccount())
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus
                .SUCCESS, mPersonalAccountDeleteModel.switchToLastActiveAccount());
    }

    /**
     * @brief method to test switchToLastActiveAccount() failure
     */
    @Test
    public void test_switchToLastActiveAccount_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDeleteModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountDeleteModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.switchToLastActiveAccount())
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus
                .FAILURE, mPersonalAccountDeleteModel.switchToLastActiveAccount());
    }

}