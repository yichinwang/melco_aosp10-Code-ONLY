/**
 *  * @file       PersonalAccountValetKeypadPresenterTest.java
 *  * @brief      test case for PersonalAccountValetKeypadPresenter.class
 *  * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *  *             ALL RIGHTS RESERVED
 *  * @author     AshwiniSuresh k
 */
package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountValetKeypadModel;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief test class for PersonalAccountValetKeypadPresenterTest
 */
@RunWith(PowerMockRunner.class)
public class PersonalAccountValetKeypadPresenterTest {

    /**
     * Instance of PersonalAccountValetKeypadPresenter
     */
    @InjectMocks
    private PersonalAccountValetKeypadPresenter mPersonalAccountValetKeypadPresenter;

    /**
     * Instance of PersonalAccountValetKeypadModel
     */
    @Mock
    private PersonalAccountValetKeypadModel personalAccountValetKeypadModel;

    /**
     * @brief Method to test activateValeMode
     * @throws Exception
     */
    @Test
    public void test_activateValeMode() throws Exception {
        Field field = mPersonalAccountValetKeypadPresenter.getClass()
                .getDeclaredField("mPersonalAccountValetKeypadModel");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadPresenter, personalAccountValetKeypadModel);
        mPersonalAccountValetKeypadPresenter.activateValeMode();
    }

    /**
     * @brief Method to test playBonkTone
     * @throws Exception
     */
    @Test
    public void test_playBonkTone() throws Exception {
        Field field = mPersonalAccountValetKeypadPresenter.getClass()
                .getDeclaredField("mPersonalAccountValetKeypadModel");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadPresenter, personalAccountValetKeypadModel);
        mPersonalAccountValetKeypadPresenter.playBonkTone();
    }

    /**
     * @brief Method to test getValetModePin
     * @throws Exception
     */
    @Test
    public void test_getValetModePin() throws Exception {
        Field field = mPersonalAccountValetKeypadPresenter.getClass()
                .getDeclaredField("mPersonalAccountValetKeypadModel");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadPresenter, personalAccountValetKeypadModel);
        mPersonalAccountValetKeypadPresenter.getValetModePin();
    }

    /**
     * @brief Method to test deactivateValetMode
     * @throws Exception
     */
    @Test
    public void test_deactivateValetMode() throws Exception {
        Field field = mPersonalAccountValetKeypadPresenter.getClass()
                .getDeclaredField("mPersonalAccountValetKeypadModel");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadPresenter, personalAccountValetKeypadModel);
        mPersonalAccountValetKeypadPresenter.deactivateValetMode();
    }

    /**
     * @brief Method to test startTimer
     * @throws Exception
     */
    @Test
    public void test_startTimer() throws Exception {
        Field field = mPersonalAccountValetKeypadPresenter.getClass()
                .getDeclaredField("mPersonalAccountValetKeypadModel");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadPresenter, personalAccountValetKeypadModel);
        mPersonalAccountValetKeypadPresenter.startTimer();
    }

    /**
     * @brief Method to test setFullScreenVisible
     * @throws Exception
     */
    @Test
    public void test_setFullScreenVisible() throws Exception {
        Field field = mPersonalAccountValetKeypadPresenter.getClass()
                .getDeclaredField("mPersonalAccountValetKeypadModel");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadPresenter, personalAccountValetKeypadModel);
        mPersonalAccountValetKeypadPresenter.setFullScreenVisible(true);
    }

    /**
     * @brief Method to test setRestrictionStatus
     * @throws Exception
     */
    @Test
    public void test_setRestrictionStatus() throws Exception {
        Field field = mPersonalAccountValetKeypadPresenter.getClass()
                .getDeclaredField("mPersonalAccountValetKeypadModel");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadPresenter, personalAccountValetKeypadModel);
        mPersonalAccountValetKeypadPresenter.setRestrictionStatus(true);
    }

    /**
     * @brief Method to test setValetModePinNumber
     * @throws Exception
     */
    @Test
    public void test_setValetModePinNumber() throws Exception {
        Field field = mPersonalAccountValetKeypadPresenter.getClass()
                .getDeclaredField("mPersonalAccountValetKeypadModel");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadPresenter, personalAccountValetKeypadModel);
        mPersonalAccountValetKeypadPresenter.setValetModePinNumber("1234");
    }
}
