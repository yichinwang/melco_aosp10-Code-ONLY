/**
 * @file       PersonalAccountChooseAvatarModelTest.java
 * @brief      test case for PersonalAccountChooseAvatarModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChooseAvatarModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

/**
 * @brief Test class for PersonalAccountChooseAvatarModel.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountChooseAvatarModelTest {

    /**
     * @brief mock object for PersonalAccountServiceInterfaceManager.
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceManager;

    /**
     * @brief Integer List.
     */
    @Mock
    private List<PersonalAvatarData> mIntegerList = new ArrayList<>();

    /**
     * Instance of PersonalAccountChooseAvatarModel
     */
    @Mock
    private PersonalAccountChooseAvatarModel mPersonalAccountChooseAvatarModel;

    /**
     * @brief method to run before all test methods.
     */
    @Before
    public void setup() {
        mPersonalAccountChooseAvatarModel = new PersonalAccountChooseAvatarModel();
    }

    /**
     * @brief Test case to check getAvailableAvatars() with avatarList
     */
    @Test
    public void test_getAvailableAvatars_WithAvatarList() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountChooseAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChooseAvatarModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.getAvailableAvatar()).thenReturn(mIntegerList);
        Assert.assertEquals(mIntegerList, mPersonalAccountChooseAvatarModel.getAvailableAvatars());

    }

    /**
     * @brief Test case to check getAvailableAvatars() with empty avatarList
     */
    @Test
    public void test_getAvailableAvatars_WithAvatarEmptyList() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountChooseAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChooseAvatarModel, mPersonalAccountServiceManager);
        when(mPersonalAccountServiceManager.getAvailableAvatar()).thenReturn(null);
        Assert.assertEquals(null, mPersonalAccountChooseAvatarModel.getAvailableAvatars());
    }

    /**
     * @brief Test case to check addProfile
     * @throws Exception
     */
    @Test
    public void test_addProfile() throws Exception {
        Field field = mPersonalAccountChooseAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChooseAvatarModel, mPersonalAccountServiceManager);
        mPersonalAccountChooseAvatarModel.addProfile("Driver1", 1, 1);
    }

    /**
     * @brief Test case to check getAvatarByCategory
     * @throws Exception
     */
    @Test
    public void test_getAvatarByCategory() throws Exception {
        Field field = mPersonalAccountChooseAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChooseAvatarModel, mPersonalAccountServiceManager);
        mPersonalAccountChooseAvatarModel.getAvatarByCategory("Text");
    }

    /**
     * @brief Test case to check getAvailableAvatarCategory
     * @throws Exception
     */
    @Test
    public void test_getAvailableAvatarCategory() throws Exception {
        Field field = mPersonalAccountChooseAvatarModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountChooseAvatarModel, mPersonalAccountServiceManager);
        mPersonalAccountChooseAvatarModel.getAvailableAvatarCategory(true, 1);
    }
}