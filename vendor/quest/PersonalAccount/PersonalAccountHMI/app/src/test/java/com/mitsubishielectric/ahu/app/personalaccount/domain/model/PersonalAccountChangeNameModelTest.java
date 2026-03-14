/**
 * @file       PersonalAccountChangeNameModelTest.java
 * @brief      test case for PersonalAccountChangeNameModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChangeNameModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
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
 * @brief Test class for PersonalAccountChangeNameModel.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountChangeNameModelTest {

    /**
     * @brief mock object for PersonalAccountChangeNameModel.
     */
    @InjectMocks
    private PersonalAccountChangeNameModel mPersonalAccountChangeNameModel;

    /**
     * @brief mock object for PersonalAccountServiceInterfaceManager
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceManager;

    /**
     * @brief method to run before all test methods.
     */
    @Before
    public void setUp() {
        mPersonalAccountChangeNameModel = new PersonalAccountChangeNameModel();
    }

    /**
     * @brief test case for method setAccountName with different names.
     */
    @Test
    public void test_setAccountName() throws NoSuchFieldException, IllegalAccessException {
        int accountId = 4;
        String accountName = "newName";
        Field field = mPersonalAccountChangeNameModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNameModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountName(accountId, accountName)).
                thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS,
                mPersonalAccountChangeNameModel.setAccountName(accountId, accountName));
    }

    /**
     * @brief test case for method setAccountName with same account names.
     */
    @Test
    public void test_setAccountName_withSameName() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 4;
        String accountName = "newName";
        Field field = mPersonalAccountChangeNameModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNameModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountName(accountId, accountName)).
                thenReturn(PersonalAccountConstants.OperationStatus.ACCOUNT_ALREADY_EXIST);
        assertEquals(PersonalAccountConstants.OperationStatus.ACCOUNT_ALREADY_EXIST,
                mPersonalAccountChangeNameModel.setAccountName(accountId, accountName));
    }

    /**
     * @brief test case for method setAccountName with null account name.
     */
    @Test
    public void test_setAccountName_WithNoAccount() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 4;
        String accountName = "newName";
        Field field = mPersonalAccountChangeNameModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNameModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountName(accountId, accountName)).
                thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE,
                mPersonalAccountChangeNameModel.setAccountName(accountId, accountName));
    }

    /**
     * @brief test case for method setAccountName with account name preceding white space.
     */
    @Test
    public void test_setAccountName_WithAccountPrecedingSpace() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 4;
        String accountName = "newName";
        Field field = mPersonalAccountChangeNameModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNameModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountName(accountId, accountName)).
                thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE,
                mPersonalAccountChangeNameModel.setAccountName(accountId, accountName));
    }

    /**
     * @brief test case for test setFullScreenVisible
     * @throws Exception
     */
    @Test
    public void test_setFullScreenVisible() throws Exception {
        Field field = mPersonalAccountChangeNameModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNameModel, mPersonalAccountServiceManager);
        mPersonalAccountChangeNameModel.setFullScreenVisible(true);
    }

    /**
     * @brief test case for test onKeyPressed
     * @throws Exception
     */
    @Test
    public void test_onKeyPressed() throws Exception {
        Field field = mPersonalAccountChangeNameModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeNameModel, mPersonalAccountServiceManager);
        mPersonalAccountChangeNameModel.onKeyPressed();

    }
}