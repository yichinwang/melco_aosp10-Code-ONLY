/**
 * @file       PersonalAccountChangeAvatarModelTest.java
 * @brief      test case for PersonalAccountChangeAvatarModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChangeAvatarModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * @brief Test class for PersonalAccountChangeAvatarModel.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountChangeAvatarModelTest {

    /**
     * @brief variable to store mock object of PersonalAccountChangeAvatarModel.
     */
    @InjectMocks
    private PersonalAccountChangeAvatarModel mPersonalAccountChangeAvatarModel;

    /**
     * @brief variable to store mock object of personalAccountServiceInterfaceManager
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceManager;

    /**
     * @brief variable to store mock object of integer list
     */
    @Mock
    private List<PersonalAvatarData> mIntegerList = new ArrayList<>();

    /**
     * @brief method to be called before a test case.
     */
    @Before
    public void setup() {
        mPersonalAccountChangeAvatarModel = new PersonalAccountChangeAvatarModel();
    }

    /**
     * @brief method to test getAvailableAvatar() with avatarlist
     */
    @Test
    public void test_getAvailableAvatar_NotEmptyList() throws IllegalAccessException,
            NoSuchFieldException {
        Field field = mPersonalAccountChangeAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeAvatarModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.getAvailableAvatar()).
                thenReturn(mIntegerList);
        assertEquals(mIntegerList,
                mPersonalAccountChangeAvatarModel.getAvailableAvatar());
    }

    /**
     * @brief method to test getAvailableAvatar() with empty avatar list
     */
    @Test
    public void test_getAvailableAvatar_EmptyList() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountChangeAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeAvatarModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.getAvailableAvatar()).
                thenReturn(null);
        assertEquals(null,
                mPersonalAccountChangeAvatarModel.getAvailableAvatar());
    }

    /**
     * @brief method to test setAccountAvatar() with avatar
     */
    @Test
    public void test_setAccountAvatar_withAvatar() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 3;
        int avatar = 1;
        Field field = mPersonalAccountChangeAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeAvatarModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountAvatar(accountId, avatar)).
                thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS,
                mPersonalAccountChangeAvatarModel.setAccountAvatar(accountId, avatar));
    }

    /**
     * @brief method to test setAccountAvatar() with invalid account
     */
    @Test
    public void test_setAccountAvatar_withNoAccountPresent() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 3;
        int avatar = 1;
        Field field = mPersonalAccountChangeAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeAvatarModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountAvatar(accountId, avatar)).
                thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE,
                mPersonalAccountChangeAvatarModel.setAccountAvatar(accountId, avatar));
    }

    /**
     * @brief method to test setAccountAvatar() with invalid avatar id
     */
    @Test
    public void test_setAccountAvatar_withInvalidAvatar() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 3;
        int avatar = 2000;
        Field field = mPersonalAccountChangeAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeAvatarModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountAvatar(accountId, avatar)).
                thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE,
                mPersonalAccountChangeAvatarModel.setAccountAvatar(accountId, avatar));
    }

    /**
     * @brief method to test setAccountAvatar() with account name preceding white space
     */
    @Test
    public void test_setAccountAvatar_WithAccountNamePrecedingSpace() throws NoSuchFieldException,
            IllegalAccessException {
        int accountId = 3;
        int avatar = 2;
        Field field = mPersonalAccountChangeAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeAvatarModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.setAccountAvatar(accountId, avatar)).
                thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE,
                mPersonalAccountChangeAvatarModel.setAccountAvatar(accountId, avatar));
    }

    /**
     * @brief method to test notifyAppEvent
     * @throws Exception
     */
    @Test
    public void test_notifyAppEvent() throws Exception {
        Field field = mPersonalAccountChangeAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeAvatarModel, mPersonalAccountServiceManager);
        mPersonalAccountChangeAvatarModel.notifyAppEvent(1);
    }

    /**
     * @brief method to test getAvatarByCategory
     * @throws Exception
     */
    @Test
    public void test_getAvatarByCategory() throws Exception {
        Field field = mPersonalAccountChangeAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeAvatarModel, mPersonalAccountServiceManager);
        mPersonalAccountChangeAvatarModel.getAvatarByCategory("Text");
    }

    /**
     * @brief method to test getAvailableAvatarCategory
     * @throws Exception
     */
    @Test
    public void test_getAvailableAvatarCategory() throws Exception {
        Field field = mPersonalAccountChangeAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChangeAvatarModel, mPersonalAccountServiceManager);
        mPersonalAccountChangeAvatarModel.getAvailableAvatarCategory(true, 1);
    }
}