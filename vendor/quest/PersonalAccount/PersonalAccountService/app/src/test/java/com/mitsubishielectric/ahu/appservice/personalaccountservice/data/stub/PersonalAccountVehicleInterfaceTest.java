/**
 * @file PersonalAccountVehicleInterfaceTest.java
 * @brief test case for PersonalAccountVehicleInterface.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Sandeep CG.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;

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
import static org.mockito.Mockito.verify;

/**
 * @brief test case for PersonalAccountServiceCallback.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountManager.class, PersonalAccountListenerInterface.class})
public class PersonalAccountVehicleInterfaceTest {

    /**
     * instance of PersonalAccountServiceCallback
     */
    @InjectMocks
    private PersonalAccountVehicleInterface mPersonalAccountVehicleInterface;
    /**
     * instance of PersonalAccountManager
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManagerInstance;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountListenerInterface.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(PersonalAccountVehicleInterface.class);

        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManagerInstance);
        mPersonalAccountVehicleInterface = new PersonalAccountVehicleInterface();
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_restoreSettingsToDefault() {
        mPersonalAccountVehicleInterface.restoreSettingsToDefault();
        verify(mPersonalAccountManagerInstance, atLeast(1)).restoreVehicleModuleSettingsToDefault();
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_clearPersonalAccountData() {
        mPersonalAccountVehicleInterface.clearPersonalAccountData(1);
        verify(mPersonalAccountManagerInstance, atLeast(1)).clearPersonalAccountDataForVehicleModule(1);
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_getDefaultTextLanguage() {
        mPersonalAccountVehicleInterface.getDefaultTextLanguage();
        verify(mPersonalAccountManagerInstance, atLeast(1)).getTextLanguage();
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_getDefaultVoiceLanguage() {
        mPersonalAccountVehicleInterface.getDefaultVoiceLanguage();
        verify(mPersonalAccountManagerInstance, atLeast(1)).getVoiceLanguage();
    }

    /**
     * @brief method to test getDefaultClusterLanguage.
     */
    @Test
    public void test_getDefaultClusterLanguage() {
        mPersonalAccountVehicleInterface.getDefaultClusterLanguage();
        verify(mPersonalAccountManagerInstance, atLeast(1)).getClusterLanguage();
    }


    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_getTextLanguagetSet() {
        mPersonalAccountVehicleInterface.getTextLanguagetSet();
        verify(mPersonalAccountManagerInstance, atLeast(1)).getTextLanguageSet();
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_getVoiceLanguagetSet() {
        mPersonalAccountVehicleInterface.getVoiceLanguagetSet();
        verify(mPersonalAccountManagerInstance, atLeast(1)).getVoiceLanguageSet();
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_getClusterLanguagetSet() {
        mPersonalAccountVehicleInterface.getClusterLanguagetSet();
        verify(mPersonalAccountManagerInstance, atLeast(1)).getClusterLanguageSet();
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_getAdditionalLanguagetSet() {
        mPersonalAccountVehicleInterface.getAdditionalLanguagetSet();
        verify(mPersonalAccountManagerInstance, atLeast(1)).getAdditionalLanguageSet();
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_getAccountName() {
        mPersonalAccountVehicleInterface.getAccountName();
        verify(mPersonalAccountManagerInstance, atLeast(1)).getAccountName();
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_onSettingsLoadedTrue() {
        mPersonalAccountVehicleInterface.onSettingsLoaded(true);
        verify(mPersonalAccountManagerInstance, atLeast(1)).onSettingsLoaded(true);
    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_onSettingsLoadedFalse() {
        mPersonalAccountVehicleInterface.onSettingsLoaded(false);
        verify(mPersonalAccountManagerInstance, atLeast(1)).onSettingsLoaded(false);
    }

    /**
     * @brief method to test  Valet mode status
     */
    @Test
    public void test_getValetModeStatus() {
        mPersonalAccountVehicleInterface.getValetModeStatus();
        verify(mPersonalAccountManagerInstance, atLeast(1)).valetModeStatus();
    }

    /**
     * @brief method to test  getCurrentLanguageSet
     */
    @Test
    public void test_getCurrentLanguageSet() {
        mPersonalAccountVehicleInterface.getCurrentLanguageSet();
    }


}
