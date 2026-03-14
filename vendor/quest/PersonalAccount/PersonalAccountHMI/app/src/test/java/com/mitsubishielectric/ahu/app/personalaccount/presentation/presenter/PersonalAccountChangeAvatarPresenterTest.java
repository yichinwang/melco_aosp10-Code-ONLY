/**
 * @file       PersonalAccountChangeAvatarPresenterTest.java
 * @brief      test case for PersonalAccountChangeAvatarPresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;


import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChangeAvatarModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountChangeAvatarFragment;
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

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test case for PersonalAccountChangeAvatarPresenter.class
 */

@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountChangeAvatarPresenterTest {

    /**
     * mock object for PersonalAccountChangeAvatarPresenter
     */
    @InjectMocks
    private PersonalAccountChangeAvatarPresenter mPersonalAccountAvatarPresenter;

    /**
     * mock object for PersonalAccountChangeAvatarFragment
     */
    @Mock
    private PersonalAccountChangeAvatarFragment mPersonalAccountChangeAvatarFragment;

    /**
     * mock object for integer List
     */
    @Mock
    private List<PersonalAvatarData> mIntegerList = new ArrayList<>();

    /**
     * mock object for PersonalAccountChangeAvatarModel
     */
    @Mock
    private PersonalAccountChangeAvatarModel mPersonalAccountChangeAvatarModel;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        mPersonalAccountAvatarPresenter =
                new PersonalAccountChangeAvatarPresenter(mPersonalAccountChangeAvatarFragment);
    }

    /**
     * @brief method to test getAvailableAvatar() with avatarList not null
     */
    @Test
    public void test_getAvailableAvatar_WithAvatarListNotNull() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAvatarPresenter.getClass()
                .getDeclaredField("mProfileChangeAvatarModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAvatarPresenter, mPersonalAccountChangeAvatarModel);
        when(mPersonalAccountChangeAvatarModel.getAvailableAvatar())
                .thenReturn(mIntegerList);
        mPersonalAccountAvatarPresenter.getAvailableAvatar();
    }


    /**
     * @brief method to test getAvailableAvatar() with avatarList null
     */
    @Test
    public void test_getAvailableAvatar_WithAvatarListNull() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAvatarPresenter.getClass()
                .getDeclaredField("mProfileChangeAvatarModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAvatarPresenter, mPersonalAccountChangeAvatarModel);
        when(mPersonalAccountChangeAvatarModel.getAvailableAvatar())
                .thenReturn(null);
        mPersonalAccountAvatarPresenter.getAvailableAvatar();
        verify(mPersonalAccountChangeAvatarFragment, times(0))
                .updateAvatarView(mIntegerList);
    }

    /**
     * @brief method to test setAccountAvatar with Account
     */
    @Test
    public void test_setAccountAvatar_WithProfile() throws NoSuchFieldException,
            IllegalAccessException {
        String profileName = "profile1";
        int avatar = 1;
        Field field = mPersonalAccountAvatarPresenter.getClass()
                .getDeclaredField("mProfileChangeAvatarModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAvatarPresenter, mPersonalAccountChangeAvatarModel);
        when(mPersonalAccountChangeAvatarModel.setAccountAvatar(2, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        mPersonalAccountAvatarPresenter.setAccountAvatar(2, avatar);
        verify(mPersonalAccountChangeAvatarFragment, times(1)).updateEditTabView();
    }

    /**
     * @brief method to test setAccountAvatar with null Account
     */
    @Test
    public void test_setAccountAvatar_WithNullAccount() throws NoSuchFieldException,
            IllegalAccessException {
        String profileName = null;
        int avatar = 1;
        Field field = mPersonalAccountAvatarPresenter.getClass()
                .getDeclaredField("mProfileChangeAvatarModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAvatarPresenter, mPersonalAccountChangeAvatarModel);
        when(mPersonalAccountChangeAvatarModel.setAccountAvatar(2, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountAvatarPresenter.setAccountAvatar(2, avatar);
        verify(mPersonalAccountChangeAvatarFragment, times(0)).updateEditTabView();
    }

    /**
     * @brief method to test setAccountAvatar with invalid avatar id
     */
    @Test
    public void test_setAccountAvatar_WithInvalidAvatarId() throws NoSuchFieldException,
            IllegalAccessException {
        String profileName = "driver1";
        int avatar = 1500;
        Field field = mPersonalAccountAvatarPresenter.getClass()
                .getDeclaredField("mProfileChangeAvatarModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAvatarPresenter, mPersonalAccountChangeAvatarModel);
        mPersonalAccountAvatarPresenter.setAccountAvatar(2, avatar);
        verify(mPersonalAccountChangeAvatarFragment, times(0))
                .updateAvatarView(mIntegerList);
    }

    /**
     * @brief method to test nullifyInstance
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_nullifyInstance() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAvatarPresenter.getClass()
                .getDeclaredField("mProfileChangeAvatarModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAvatarPresenter, mPersonalAccountChangeAvatarModel);
       mPersonalAccountAvatarPresenter.nullifyInstance();
    }

    /**
     * @brief method to test getAvailableAvatarCategory
     * @throws Exception
     */
    @Test
    public void test_getAvailableAvatarCategory() throws Exception {
        Field field = mPersonalAccountAvatarPresenter.getClass()
                .getDeclaredField("mProfileChangeAvatarModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAvatarPresenter, mPersonalAccountChangeAvatarModel);
        mPersonalAccountAvatarPresenter.getAvailableAvatarCategory(true, 1);
    }

}

