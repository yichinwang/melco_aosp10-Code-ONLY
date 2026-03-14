/**
 * @file       PersonalAccountDeletePresenterTest.java
 * @brief      test case for PersonalAccountDeletePresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     AshwiniSuresh k
 */
package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountDeleteModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountDeleteView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief test class for PersonalAccountDeletePresenterTest
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountDeletePresenterTest {

    /**
     * Instance of PersonalAccountDeletePresenter
     */
    @InjectMocks
    private PersonalAccountDeletePresenter mPersonalAccountDeletePresenter;

    /**
     * Instance of PersonalAccountDeleteModel
     */
    @Mock
    private PersonalAccountDeleteModel mPersonalAccountDeleteModel;

    /**
     * Instance of IPersonalAccountDeleteView
     */
    @Mock
    private IPersonalAccountDeleteView mPersonalAccountDeleteView;

    /**
     *  @brief Method to test deleteAccount
     * @throws Exception
     */
    @Test
    public void test_deleteAccount() throws Exception {
        Field field = mPersonalAccountDeletePresenter.getClass()
                .getDeclaredField("mProfileDeleteView");
        field.setAccessible(true);
        field.set(mPersonalAccountDeletePresenter, mPersonalAccountDeleteView);
        mPersonalAccountDeletePresenter.deleteAccount(1);
    }
}
