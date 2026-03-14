/**
 * @file       PersonalAccountPreferenceModelTest.java
 * @brief      test case for PersonalAccountPreferenceModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPreferenceModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * @brief Test class for PersonalAccountPreferenceModel.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountPreferenceModelTest {

    /**
     * instance for PersonalAccountServiceInterfaceManager
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceManager;

    /**
     * Instance of PersonalAccountPreferenceModel
     */
    @Mock
    private PersonalAccountPreferenceModel mPersonalAccountPreferenceModel;

    /**
     * @brief method to run before all test methods.
     */
    @Before
    public void setup() {
        mPersonalAccountPreferenceModel = new PersonalAccountPreferenceModel();
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Success
     */
    @Test
    public void test_addAccount_Success() throws IllegalAccessException,
            NoSuchFieldException {
        String profileName = "Driver1";
        int avatar = 1;
        int restorevalue = 1;
        Field field = mPersonalAccountPreferenceModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferenceModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.addAccount(profileName, avatar, restorevalue))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountPreferenceModel
                .addProfile(profileName, avatar, restorevalue));
    }

    /**
     * @brief Test case to check addProfile() method On Operation Status Failure with
     * invalid profile
     */
    @Test
    public void test_addProfile_WithNullAccount() throws IllegalAccessException,
            NoSuchFieldException {
        String accountName = null;
        int avatar = 1;
        int restorevalue = 1;
        Field field = mPersonalAccountPreferenceModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferenceModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.addAccount(accountName, avatar, restorevalue))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountPreferenceModel
                .addProfile(accountName, avatar, restorevalue));
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Failure with
     *  profile name preceding white space
     */
    @Test
    public void test_addAccount_WithProfilePrecedingSpace() throws IllegalAccessException,
            NoSuchFieldException {
        String accountName = "  driver1";
        int avatar = 1;
        int restorevalue = 1;
        Field field = mPersonalAccountPreferenceModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferenceModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.addAccount(accountName, avatar, restorevalue))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountPreferenceModel
                .addProfile(accountName, avatar, restorevalue));
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Failure with
     *  lengthy profile name
     */
    @Test
    public void test_addAccount_WithLengthyProfileName() throws IllegalAccessException,
            NoSuchFieldException {
        String accountName = "safdasfsdgfsgdgsgsgsgsggfdg";
        int avatar = 1;
        int restorevalue = 1;
        Field field = mPersonalAccountPreferenceModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferenceModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.addAccount(accountName, avatar, restorevalue))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountPreferenceModel
                .addProfile(accountName, avatar, restorevalue));
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Failure
     * invalid avatar id
     */
    @Test
    public void test_addAccount_WithInvalidAvatar() throws IllegalAccessException,
            NoSuchFieldException {
        String accountName = null;
        int avatar = 65;
        int restorevalue = 1;
        Field field = mPersonalAccountPreferenceModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferenceModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.addAccount(accountName, avatar, restorevalue))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountPreferenceModel
                .addProfile(accountName, avatar, restorevalue));
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Failure
     * with invalid RestorePreference
     */
    @Test
    public void test_addAccount_WithInvalidRestorePreference() throws IllegalAccessException,
            NoSuchFieldException {
        String accountName = null;
        int avatar = 65;
        int restorevalue = 5000000;
        Field field = mPersonalAccountPreferenceModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferenceModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.addAccount(accountName, avatar, restorevalue))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountPreferenceModel
                .addProfile(accountName, avatar, restorevalue));
    }

    /**
     * @brief Method to test setRestrictionStatus
     */
    @Test
    public void test_setRestrictionStatus() {
        mPersonalAccountPreferenceModel.setRestrictionStatus(true);
    }


}