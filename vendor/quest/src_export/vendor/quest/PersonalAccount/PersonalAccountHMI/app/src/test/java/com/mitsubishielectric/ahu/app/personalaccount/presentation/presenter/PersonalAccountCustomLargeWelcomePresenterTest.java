/**
 * @file       PersonalAccountCustomLargeWelcomePresenterTest.java
 * @brief      test case for PersonalAccountCustomLargeWelcomePresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     AshwiniSuresh k
 */
package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountCustomLargeWelcomeModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountCustomLargeWelcomeView;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * @brief test class for PersonalAccountCustomLargeWelcomePresenterTest
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountCustomLargeWelcomePresenterTest {
    /**
     * Instance of PersonalAccountCustomLargeWelcomePresenter
     */
    @InjectMocks
    private PersonalAccountCustomLargeWelcomePresenter mPersonalAccountCustomLargeWelcomePresenter;

    /**
     * Instance of PersonalAccountCustomLargeWelcomeModel
     */
    @Mock
    private PersonalAccountCustomLargeWelcomeModel mPersonalAccountCustomLargeWelcomeModel;

    /**
     * Instance of IPersonalAccountCustomLargeWelcomeView
     */
    @Mock
    private IPersonalAccountCustomLargeWelcomeView mPersonalAccountCustomLargeWelcomeView;


    /**
     * @Brief method to test onPostExecute
     * @throws Exception
     */
    @Test
    public void test_onPostExecute() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomePresenter.getClass()
                .getDeclaredField("mProfileAccountCustomLargeWelcomeView");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomePresenter, mPersonalAccountCustomLargeWelcomeView);
        List<PersonalAccountData> profileList = mPersonalAccountCustomLargeWelcomeModel
                .getAllAccounts();
        mPersonalAccountCustomLargeWelcomeView.updatedAllProfileView(profileList);
    }

    /**
     * @Brief method to test switchAccount
     * @throws Exception
     */
    @Test
    public void test_switchAccount() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomePresenter.getClass()
                .getDeclaredField("mProfilePersonalAccountCustomLargeWelcomeModel");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomePresenter, mPersonalAccountCustomLargeWelcomeModel);
        mPersonalAccountCustomLargeWelcomePresenter.switchAccount(1);
    }

    /**
     * @Brief method to test playBonkTone
     * @throws Exception
     */
    @Test
    public void test_playBonkTone() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomePresenter.getClass()
                .getDeclaredField("mProfilePersonalAccountCustomLargeWelcomeModel");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomePresenter, mPersonalAccountCustomLargeWelcomeModel);
        mPersonalAccountCustomLargeWelcomePresenter.playBonkTone();
    }

    /**
     * @Brief method to test getTopActivity
     * @throws Exception
     */
    @Test
    public void test_getTopActivity() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomePresenter.getClass()
                .getDeclaredField("mProfilePersonalAccountCustomLargeWelcomeModel");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomePresenter, mPersonalAccountCustomLargeWelcomeModel);
        mPersonalAccountCustomLargeWelcomePresenter.getTopActivity();
    }

    /**
     * @Brief method to test isMemorySeatApplicable
     * @throws Exception
     */
    @Test
    public void test_isMemorySeatApplicable() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomePresenter.getClass()
                .getDeclaredField("mProfilePersonalAccountCustomLargeWelcomeModel");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomePresenter, mPersonalAccountCustomLargeWelcomeModel);
        mPersonalAccountCustomLargeWelcomePresenter.isMemorySeatApplicable();
    }

    /**
     * @Brief method to test nullifyInstance
     * @throws Exception
     */
    @Test
    public void test_nullifyInstance() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomePresenter.getClass()
                .getDeclaredField("mProfileAccountCustomLargeWelcomeView");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomePresenter, mPersonalAccountCustomLargeWelcomeView);
        mPersonalAccountCustomLargeWelcomePresenter.nullifyInstance();
    }

    /**
     * @Brief method to test notifyDistractionStatus
     * @throws Exception
     */
    @Test
    public void test_notifyDistractionStatus() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomePresenter.getClass()
                .getDeclaredField("mProfileAccountCustomLargeWelcomeView");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomePresenter, mPersonalAccountCustomLargeWelcomeView);
        mPersonalAccountCustomLargeWelcomeView.enableRestrictionMode();
    }

    /**
     * @Brief method to test onValetModeStatusChanged
     */
    @Test
    public void test_onValetModeStatusChanged() {
        mPersonalAccountCustomLargeWelcomePresenter.onValetModeStatusChanged(1);
    }

    /**
     * @Brief method to test onIgnOffEvent
     */
    @Test
    public void test_onIgnOffEvent() {
        mPersonalAccountCustomLargeWelcomePresenter.onIgnOffEvent();
    }

    /**
     * @Brief method to test getDriverDistractionStatus
     */
    @Test
    public void test_getDriverDistractionStatus() {
        mPersonalAccountCustomLargeWelcomePresenter.getDriverDistractionStatus();
    }


    /**
     * @Brief method to test setProfileOrder
     * @throws Exception
     */
    @Test
    public void test_setProfileOrder() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomePresenter.getClass()
                .getDeclaredField("mProfilePersonalAccountCustomLargeWelcomeModel");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomePresenter, mPersonalAccountCustomLargeWelcomeModel);
        List<String> mProfileListOrder = Arrays.asList("Driver2", "Driver1", "Driver3");
        mPersonalAccountCustomLargeWelcomePresenter.setProfileOrder(mProfileListOrder);
    }

    /**
     * @Brief method to test onDistractionStatusChanged
     */
    @Test
    public void test_onDistractionStatusChanged() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomePresenter.getClass()
                .getDeclaredField("mProfilePersonalAccountCustomLargeWelcomeModel");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomePresenter, mPersonalAccountCustomLargeWelcomeModel);
        mPersonalAccountCustomLargeWelcomePresenter.onDistractionStatusChanged(1);
    }

}
