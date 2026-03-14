/**
 * @file       PersonalAccountMemorySeatSavePopupModelTest.java
 * @brief      test case for PersonalAccountMemorySeatSavePopupModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     AshwiniSuresh k
 */
package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

/**
 * @brief Test class for PersonalAccountMemorySeatSavePopupModelTest
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountMemorySeatSavePopupModelTest {
    /**
     * instance for PersonalAccountMemorySeatSavePopupModel
     */
    @InjectMocks
    private PersonalAccountMemorySeatSavePopupModel personalAccountMemorySeatSavePopupModel;

    /**
     * @brief method to run before all test methods.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test MemorySeatSaveAccount
     * @throws Exception
     */
    @Test
    public void testMemorySeatSaveAccount() throws Exception {
        personalAccountMemorySeatSavePopupModel.memorySeatSaveAccount(1, 1);
    }
}

