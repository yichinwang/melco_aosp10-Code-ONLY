/**
 * @file       PersonalAccountEnggModeInterfaceTest.java
 * @brief      test case for PersonalAccountEnggModeInterface.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Sandeep CG.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;


import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountKeyCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * @brief test case for PersonalAccountServiceCallback.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountEnggModeInterface.class, PersonalAccountManager.class})

public class PersonalAccountEnggModeInterfaceTest {

    @InjectMocks
    private PersonalAccountEnggModeInterface mPersonalAccountEnggModeInterface;

    /**
     * instance of PersonalAccountManager
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManagerInstance;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(PersonalAccountEnggModeInterface.class);
        //PowerMockito.mockStatic(LogUtility.class);

        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManagerInstance);
        mPersonalAccountEnggModeInterface = new PersonalAccountEnggModeInterface();

    }

    /**
     * @brief method to test restoreAccountDataFromEngineeringMode success.
     */
    @Test
    public void test_restoreAccountDataFromEngineeringMode() {
        mPersonalAccountEnggModeInterface.restoreAccountDataFromEngineeringMode("TEST");
        verify(mPersonalAccountManagerInstance, times(1))
                .restoreAccountDataValues("TEST");
    }

    /**
     * @brief method to test restoreAccountDataFromEngineeringMode failure.
     */
    @Test
    public void test_restoreAccountDataFromEngineeringMode_fail() {
        mPersonalAccountEnggModeInterface.restoreAccountDataFromEngineeringMode(null);
    }

    /**
     * @brief method to test restoreSettingsDataFromEngineeringMode success.
     */
    @Test
    public void test_restoreSettingsDataFromEngineeringMode() {
        mPersonalAccountEnggModeInterface.restoreSettingsDataFromEngineeringMode("TEST");
        verify(mPersonalAccountManagerInstance, times(1))
                .restoreSettingsDataValues("TEST");
    }

    /**
     * @brief method to test restoreSettingsDataFromEngineeringMode fail.
     */
    @Test
    public void test_restoreSettingsDataFromEngineeringMode_fail() {
        mPersonalAccountEnggModeInterface.restoreSettingsDataFromEngineeringMode(null);
    }
}
