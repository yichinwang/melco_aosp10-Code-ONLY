/**
 * @file       PersonalAccountAvatarCategoryPresenterTest.java
 * @brief      test case for PersonalAccountAvatarCategoryPresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     AshwiniSuresh k
 */
package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountAvatarCategoryModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountAvatarCategoryView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief test class for PersonalAccountAvatarCategoryPresenterTest
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountAvatarCategoryPresenterTest {

    /**
     * variable to store mock object of PersonalAccountAvatarCategoryPresenter
     */
    @InjectMocks
    private PersonalAccountAvatarCategoryPresenter mPersonalAccountAvatarCategoryPresenter;

    /**
     * variable to store mock object of PersonalAccountAvatarCategoryModel
     */
    @Mock
    private PersonalAccountAvatarCategoryModel mPersonalAccountAvatarCategoryModel;

    /**
     * variable to store mock object of IPersonalAccountAvatarCategoryView
     */
    @Mock
    private IPersonalAccountAvatarCategoryView mPersonalAccountAvatarCategoryView;

    /**
     * @brief method to test getAvailableAvatarCategory
     * @throws Exception
     */
    @Test
    public void test_getAvailableAvatarCategory() throws Exception {
        Field field = mPersonalAccountAvatarCategoryPresenter.getClass()
                .getDeclaredField("mProfileAvatarCategoryModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAvatarCategoryPresenter, mPersonalAccountAvatarCategoryModel);
        mPersonalAccountAvatarCategoryPresenter.getAvailableAvatarCategory(true,1);
    }

    /**
     * @brief method to test nullifyInstance
     * @throws Exception
     */
    @Test
    public void test_nullifyInstance() throws Exception {
        Field field = mPersonalAccountAvatarCategoryPresenter.getClass()
                .getDeclaredField("mProfileAvatarCategoryModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAvatarCategoryPresenter, mPersonalAccountAvatarCategoryModel);
        mPersonalAccountAvatarCategoryPresenter.nullifyInstance();
    }
}
