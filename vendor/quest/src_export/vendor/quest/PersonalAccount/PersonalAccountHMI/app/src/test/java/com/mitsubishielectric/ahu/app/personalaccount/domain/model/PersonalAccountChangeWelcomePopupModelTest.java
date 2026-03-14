/**
 * @file       PersonalAccountChangeWelcomePopupModelTest.java
 * @brief      test case for PersonalAccountChangeWelcomePopupModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model
        .PersonalAccountChangeWelcomePopupModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.when;

/**
 * @brief Test class for PersonalAccountChangeWelcomePopupModel.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountChangeWelcomePopupModelTest {

    /**
     * @brief mock object for PersonalAccountChangeWelcomePopupModel
     */
    @Mock
    private PersonalAccountChangeWelcomePopupModel mPersonalAccountChangeWelcomePopupModel;

    /**
     * @brief mock object for PersonalAccountServiceInterfaceManager.
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceManager;

    /**
     * @brief Method to run before all test cases.
     */
    @Before
    public void setUp() {
        mPersonalAccountChangeWelcomePopupModel = new PersonalAccountChangeWelcomePopupModel();
    }

    /**
     * @brief test case for setAccountPopupSize with invalid popup size.
     */
    @Test
    public void test_setAccountPopupSize_WithInvalidPopupSize() throws NoSuchFieldException
            , IllegalAccessException {
        int accountId = 6;
        int newSize = 1;
        Field field = mPersonalAccountChangeWelcomePopupModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeWelcomePopupModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountPopupSize(accountId, newSize))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountChangeWelcomePopupModel
                .setAccountPopupSize(accountId, newSize));
    }

    /**
     * @brief test case for setAccountPopupSize with valid popup size.
     */
    @Test
    public void test_setAccountPopupSize_ValidPopupSize() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 6;
        int newSize = 1;
        Field field = mPersonalAccountChangeWelcomePopupModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeWelcomePopupModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountPopupSize(accountId, newSize))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountChangeWelcomePopupModel
                .setAccountPopupSize(accountId, newSize));
    }

    /**
     * @brief test case for setAccountPopupSize when no Account selected.
     */
    @Test
    public void test_setAccountPopupSize_NoAccountSelected() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 6;
        int newSize = 1;
        Field field = mPersonalAccountChangeWelcomePopupModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeWelcomePopupModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountPopupSize(accountId, newSize))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountChangeWelcomePopupModel
                .setAccountPopupSize(accountId, newSize));
    }
}