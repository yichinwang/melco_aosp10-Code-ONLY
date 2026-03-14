/**
 * @file       PersonalAccountValetKeypadModelTest.java
 * @brief      test case for PersonalAccountValetKeypadModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     AshwiniSuresh k
 */
package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief Test class for PersonalAccountValetKeypadModel.class
 */
@RunWith(PowerMockRunner.class)
public class PersonalAccountValetKeypadModelTest {
    /**
     * Instance of PersonalAccountValetKeypadModel
     */
    @InjectMocks
    private PersonalAccountValetKeypadModel mPersonalAccountValetKeypadModel;

    /**
     * Instance of PersonalAccountServiceInterfaceManager
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceInterfaceManager;

    /**
     * @brief Test case to check setValetModePinNumber
     * @throws Exception
     */
    @Test
    public void test_setValetModePinNumber() throws Exception {
        Field field = mPersonalAccountValetKeypadModel.getClass()
                .getDeclaredField("mPersonalAccountServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountValetKeypadModel.setValetModePinNumber("1234");
    }

    /**
     * @brief Test case to check getValetModePin
     * @throws Exception
     */
    @Test
    public void test_getValetModePin() throws Exception {
        Field field = mPersonalAccountValetKeypadModel.getClass()
                .getDeclaredField("mPersonalAccountServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountValetKeypadModel.getValetModePin();
    }

    /**
     * @brief Test case to check deactivateValetMode
     * @throws Exception
     */
    @Test
    public void test_deactivateValetMode() throws Exception {
        Field field = mPersonalAccountValetKeypadModel.getClass()
                .getDeclaredField("mPersonalAccountServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountValetKeypadModel.deactivateValetMode();
    }

    /**
     * @brief Test case to check activateValetMode
     * @throws Exception
     */
    @Test
    public void test_activateValetMode() throws Exception {
        Field field = mPersonalAccountValetKeypadModel.getClass()
                .getDeclaredField("mPersonalAccountServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountValetKeypadModel.activateValetMode();
    }

    /**
     * @brief Test case to check playBonkTone
     * @throws Exception
     */
    @Test
    public void test_playBonkTone() throws Exception {
        Field field = mPersonalAccountValetKeypadModel.getClass()
                .getDeclaredField("mPersonalAccountServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountValetKeypadModel.playBonkTone();
    }

    /**
     * @brief Test case to check startTimer
     * @throws Exception
     */
    @Test
    public void test_startTimer() throws Exception {
        Field field = mPersonalAccountValetKeypadModel.getClass()
                .getDeclaredField("mPersonalAccountServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountValetKeypadModel.startTimer();
    }

    /**
     * @brief Test case to check setFullScreenVisible
     * @throws Exception
     */
    @Test
    public void test_setFullScreenVisible() throws Exception {
        Field field = mPersonalAccountValetKeypadModel.getClass()
                .getDeclaredField("mPersonalAccountServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountValetKeypadModel.setFullScreenVisible(true);
    }

    /**
     * @brief Test case to check setRestrictionStatus
     * @throws Exception
     */
    @Test
    public void test_setRestrictionStatus() throws Exception {
        Field field = mPersonalAccountValetKeypadModel.getClass()
                .getDeclaredField("mPersonalAccountServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountValetKeypadModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountValetKeypadModel.setRestrictionStatus(true);
    }
}
