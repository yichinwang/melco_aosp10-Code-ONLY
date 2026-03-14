/**
 * @file       PersonalAccountCustomLargeWelcomeModelTest.java
 * @brief      test case for PersonalAccountCustomLargeWelcomeModel.class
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
import java.util.Arrays;
import java.util.List;

/**
 * @brief test class for PersonalAccountCustomLargeWelcomeModel class
 */
@RunWith(PowerMockRunner.class)
public class PersonalAccountCustomLargeWelcomeModelTest {
    /**
     * Instance of PersonalAccountCustomLargeWelcomeModel
     */
    @InjectMocks
    private PersonalAccountCustomLargeWelcomeModel mPersonalAccountCustomLargeWelcomeModel;

    /**
     * Instance of PersonalAccountServiceInterfaceManager
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceInterfaceManager;

    /**
     * @brief method to test getTopActivity
     * @throws Exception
     */
    @Test
    public void test_getTopActivity() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomeModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomeModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountCustomLargeWelcomeModel.getTopActivity();
    }

    /**
     * @brief method to test isMemorySeatApplicable
     * @throws Exception
     */
    @Test
    public void test_isMemorySeatApplicable() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomeModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomeModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountCustomLargeWelcomeModel.isMemorySeatApplicable(1);
    }

    /**
     * @brief method to test switchAccount
     * @throws Exception
     */
    @Test
    public void test_switchAccount() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomeModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomeModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountCustomLargeWelcomeModel.switchAccount(1);
    }

    /**
     * @brief method to test playBonkTone
     * @throws Exception
     */
    @Test
    public void test_playBonkTone() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomeModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomeModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountCustomLargeWelcomeModel.playBonkTone();
    }

    /**
     * @brief method to test getVehicleModel
     * @throws Exception
     */
    @Test
    public void test_getVehicleModel() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomeModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomeModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountCustomLargeWelcomeModel.getVehicleModel();
    }

    /**
     * @brief method to test getActiveProfile
     * @throws Exception
     */
    @Test
    public void test_getActiveProfile() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomeModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomeModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountCustomLargeWelcomeModel.getActiveProfile();
    }

    /**
     * @brief method to test getAllAccounts
     * @throws Exception
     */
    @Test
    public void test_getAllAccounts() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomeModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomeModel, mPersonalAccountServiceInterfaceManager);
        mPersonalAccountCustomLargeWelcomeModel.getAllAccounts();
    }

    /**
     * @brief method to test setProfileOrder
     * @throws Exception
     */
    @Test
    public void test_setProfileOrder() throws Exception {
        Field field = mPersonalAccountCustomLargeWelcomeModel.getClass()
                .getDeclaredField("mProfileServiceManager");
        field.setAccessible(true);
        field.set(mPersonalAccountCustomLargeWelcomeModel, mPersonalAccountServiceInterfaceManager);
        List<String> profileOrderTest = Arrays.asList("Driver2", "Driver1", "Driver3");
        mPersonalAccountCustomLargeWelcomeModel.setProfileOrder(profileOrderTest);
    }

}
