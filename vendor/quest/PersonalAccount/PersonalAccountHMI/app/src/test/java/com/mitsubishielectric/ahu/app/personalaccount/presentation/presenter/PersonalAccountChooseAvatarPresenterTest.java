/**
 * @file       PersonalAccountChooseAvatarPresenterTest.java
 * @brief      test case for PersonalAccountChooseAvatarPresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */


package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChooseAvatarModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountChooseAvatarView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view
        .PersonalAccountChangeAvatarFragment;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountChooseAvatarFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test class for PersonalAccountChooseAvatarPresenter.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountChooseAvatarPresenterTest {

    /**
     * Instance of PersonalAccountChangeAvatarFragment
     */
    @Mock
    private PersonalAccountChangeAvatarFragment mProfileChangeAvatarFragment;
    /**
     * Instance of PersonalAccountChooseAvatarPresenter
     */
    @Mock
    private PersonalAccountChooseAvatarPresenter mProfileChooseAvatarPresenter;
    /**
     * Instance of PersonalAccountChooseAvatarFragment
     */
    @Mock
    private PersonalAccountChooseAvatarFragment mProfileChooseAvatarFragment;

    /**
     * Instance of IPersonalAccountChooseAvatarView
     */
    @Mock
    private IPersonalAccountChooseAvatarView mProfileChooseAvatarView;

    /**
     * Instance of integer List
     */
    @Mock
    private List<PersonalAvatarData> mIntegerList;

    /**
     * Instance of PersonalAccountChooseAvatarModel
     */
    @Mock
    private PersonalAccountChooseAvatarModel mPersonalAccountChangeAvatarModel;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        mProfileChooseAvatarFragment = new PersonalAccountChooseAvatarFragment();
        mProfileChooseAvatarPresenter
                = new PersonalAccountChooseAvatarPresenter(mProfileChooseAvatarFragment);
    }

    /**
     * @brief Test case to check getAvailableAvatar() method.
     */
    @Test
    public void test_getAvailableAvatar() throws Exception{
        Field field = mProfileChooseAvatarPresenter.getClass()
                .getDeclaredField("mProfileChooseAvatarModel");
        field.setAccessible(true);
        field.set(mProfileChooseAvatarPresenter, mPersonalAccountChangeAvatarModel);
        mPersonalAccountChangeAvatarModel.getAvailableAvatars();
        verify(mProfileChangeAvatarFragment, atMost(1))
                .updateAvatarView(mIntegerList);

    }

    /**
     * @brief Test case to check getAvailableAvatar() method when view  is null.
     */
    @Test
    public void test_getAvailableAvatar_WithNullView() throws NoSuchFieldException,
            IllegalAccessException {
        mProfileChooseAvatarView = null;
        Field field1 = mProfileChooseAvatarPresenter.getClass()
                .getDeclaredField("mProfileChooseAvatarView");
        field1.setAccessible(true);
        field1.set(mProfileChooseAvatarPresenter, mProfileChooseAvatarView);
        Field field = mProfileChooseAvatarPresenter.getClass()
                .getDeclaredField("mProfileChooseAvatarModel");
        field.setAccessible(true);
        field.set(mProfileChooseAvatarPresenter, mPersonalAccountChangeAvatarModel);
        when(mPersonalAccountChangeAvatarModel.getAvailableAvatars()).thenReturn(mIntegerList);
        mProfileChooseAvatarPresenter.getAvailableAvatar();
        verify(mProfileChangeAvatarFragment, atMost(0))
                .updateAvatarView(mIntegerList);
    }

    /**
     * @brief Test case to check getAvailableAvatarCategory
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getAvailableAvatarCategory() throws NoSuchFieldException,
            IllegalAccessException {
        Field field1 = mProfileChooseAvatarPresenter.getClass()
                .getDeclaredField("mProfileChooseAvatarModel");
        field1.setAccessible(true);
        field1.set(mProfileChooseAvatarPresenter, mPersonalAccountChangeAvatarModel);
        Field field = mProfileChooseAvatarPresenter.getClass()
                .getDeclaredField("mProfileChooseAvatarView");
        field.setAccessible(true);
        field.set(mProfileChooseAvatarPresenter, mProfileChooseAvatarView);
        List<PersonalAvatarData> availableAvatar = mPersonalAccountChangeAvatarModel
                .getAvailableAvatarCategory(true, 1);
        mProfileChooseAvatarView.updateAvatarCategoryView(availableAvatar);
        mProfileChooseAvatarPresenter.getAvailableAvatarCategory(true, 1);
    }

    /**
     * @brief Test case to check addProfile
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_addProfile() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mProfileChooseAvatarPresenter.getClass()
                .getDeclaredField("mProfileChooseAvatarView");
        field.setAccessible(true);
        field.set(mProfileChooseAvatarPresenter, mProfileChooseAvatarView);
        Field field1 = mProfileChooseAvatarPresenter.getClass()
                .getDeclaredField("mProfileChooseAvatarModel");
        field1.setAccessible(true);
        field1.set(mProfileChooseAvatarPresenter, mPersonalAccountChangeAvatarModel);
        mProfileChooseAvatarPresenter.addProfile("aa", 1, 1);
        mProfileChooseAvatarView.profileCreationSuccess(1);
    }

    /**
     * @brief Test case to check getAvatarByCategory
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getAvatarByCategory() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mProfileChooseAvatarPresenter.getClass()
                .getDeclaredField("mProfileChooseAvatarView");
        field.setAccessible(true);
        field.set(mProfileChooseAvatarPresenter, mProfileChooseAvatarView);
        Field field1 = mProfileChooseAvatarPresenter.getClass()
                .getDeclaredField("mProfileChooseAvatarModel");
        field1.setAccessible(true);
        field1.set(mProfileChooseAvatarPresenter, mPersonalAccountChangeAvatarModel);
        List<PersonalAvatarData> availableAvatars = mPersonalAccountChangeAvatarModel.getAvatarByCategory("jj");
        mProfileChooseAvatarPresenter.getAvatarByCategory("h");
    }
}