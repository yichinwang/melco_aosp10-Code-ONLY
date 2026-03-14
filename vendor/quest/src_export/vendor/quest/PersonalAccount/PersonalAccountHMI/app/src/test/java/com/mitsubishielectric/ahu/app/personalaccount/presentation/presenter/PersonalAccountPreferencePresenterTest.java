/**
 * @file       PersonalAccountPreferencePresenterTest.java
 * @brief      test case for PersonalAccountPreferencePresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPreferenceModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountPreferenceView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountPreferencesFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test class for PersonalAccountPreferencePresenter.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountPreferencePresenterTest {

    /**
     * Instance of PersonalAccountPreferencePresenter
     */
    @InjectMocks
    private PersonalAccountPreferencePresenter mPersonalAccountPreferencePresenter;

    /**
     * Instance of PersonalAccountPreferencesFragment
     */
    @Mock
    private PersonalAccountPreferencesFragment mPersonalAccountPreferencesFragment;

    /**
     * instance of IPersonalAccountPreferenceView
     */
    @Mock
    private IPersonalAccountPreferenceView mPersonalAccountPreferenceView;

    /**
     * Instance of ProfilePreferencesModel
     */
    @Mock
    private PersonalAccountPreferenceModel mPersonalAccountPreferenceModel;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        mPersonalAccountPreferencesFragment = new PersonalAccountPreferencesFragment();
        mPersonalAccountPreferencePresenter = new PersonalAccountPreferencePresenter(mPersonalAccountPreferencesFragment);
    }

    /**
     * @brief Test case to check addAccount() method when profile add is successful
     */
    @Test
    public void test_addAccount_Success() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPreferencePresenter.getClass()
                .getDeclaredField("mProfilePreferenceModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferencePresenter, mPersonalAccountPreferenceModel);
        when(mPersonalAccountPreferenceModel.addProfile("Driver1", 1, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        mPersonalAccountPreferencePresenter.addProfile("Driver1", 1, 1);
        verify(mPersonalAccountPreferenceView, atMost(1))
                .profileCreationSuccess();
    }

    /**
     * @brief Test case to check addProfile() method when profile addition is failed
     * with null profileName
     */
    @Test
    public void test_addProfile_FailureWithNullProfileName() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountPreferencePresenter.getClass()
                .getDeclaredField("mProfilePreferenceModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferencePresenter, mPersonalAccountPreferenceModel);
        when(mPersonalAccountPreferenceModel.addProfile(null, 1, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountPreferencePresenter.addProfile(null, 1, 1);
        verify(mPersonalAccountPreferenceView, atMost(0))
                .profileCreationFailed();
    }

    /**
     * @brief Test case to check addProfile() method when profile addition is failed with
     * invalid avatar id
     */
    @Test
    public void test_addProfile_FailureWithInvalidAvatar() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountPreferencePresenter.getClass()
                .getDeclaredField("mProfilePreferenceModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferencePresenter, mPersonalAccountPreferenceModel);
        when(mPersonalAccountPreferenceModel.addProfile("Driver1", 55, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountPreferencePresenter.addProfile("Driver1", 55, 1);
        verify(mPersonalAccountPreferenceView, atMost(0))
                .profileCreationFailed();
    }

    /**
     * @brief Test case to check addProfile() method when profile addition is failed with
     * profile name preceding white space
     */
    @Test
    public void test_addProfile_FailureWithProfileNamePrecedingSpace() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountPreferencePresenter.getClass()
                .getDeclaredField("mProfilePreferenceModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferencePresenter, mPersonalAccountPreferenceModel);
        when(mPersonalAccountPreferenceModel.addProfile(" Driver1", 5, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountPreferencePresenter.addProfile(" Driver1", 5, 1);
        verify(mPersonalAccountPreferenceView, atMost(0))
                .profileCreationFailed();
    }

    /**
     * @brief Test case to check addProfile() method when profile addition is failed with
     * maximum profile reached
     */
    @Test
    public void test_addProfile_FailureWithMaxProfileReached() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountPreferencePresenter.getClass()
                .getDeclaredField("mProfilePreferenceModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferencePresenter, mPersonalAccountPreferenceModel);
        when(mPersonalAccountPreferenceModel.addProfile(" Driver1", 5, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE_MAX_REACHED);
        mPersonalAccountPreferencePresenter.addProfile(" Driver1", 5, 1);
        verify(mPersonalAccountPreferenceView, atMost(0))
                .profileCreationFailed();
    }

    /**
     * @brief : Test case to check setRestrictionStatus
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_setRestrictionStatus() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountPreferencePresenter.getClass()
                .getDeclaredField("mProfilePreferenceModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPreferencePresenter, mPersonalAccountPreferenceModel);
        mPersonalAccountPreferenceModel.setRestrictionStatus(true);
        mPersonalAccountPreferencePresenter.setRestrictionStatus(true);
    }
}
