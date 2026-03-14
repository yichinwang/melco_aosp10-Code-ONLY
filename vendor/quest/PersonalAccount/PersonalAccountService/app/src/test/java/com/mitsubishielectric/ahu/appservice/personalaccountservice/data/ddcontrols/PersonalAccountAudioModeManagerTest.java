/**
 * @file PersonalAccountAudioModeManagerTest.java
 * @brief Test class for PersonalAccountAudioModeManager class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Anila Baby
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief Test class for PersonalAccountAudioModeManager class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, PersonalAccountAudioModeManager.class})
public class PersonalAccountAudioModeManagerTest {

    /**
     * Instance of PersonalAccountAudioModeManager
     */
    @Mock
    private PersonalAccountAudioModeManager mPersonalAccountAudioModeManager;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * @brief Method to initialize all objects. It run before the test begins.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mPersonalAccountAudioModeManager = PersonalAccountAudioModeManager.getInstance();
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
    }

    /**
     * @brief Method to test playBonkTone
     */
    @Test
    public void test_init() {
        PersonalAccountAudioModeManager mPersonalAccountAudioModeManager = PersonalAccountAudioModeManager.getInstance();
        Assert.assertNotNull(mPersonalAccountAudioModeManager);


    }

    /**
     * @brief Method to test playBonkTone
     */
    @Test
    public void test_playBonkTone() throws IllegalAccessException, NoSuchFieldException {
        Field fieldContext = mPersonalAccountAudioModeManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountAudioModeManager, mLogUtility);
        mPersonalAccountAudioModeManager.playBonkTone();
    }

    /**
     * @brief Method to test playBonkTone
     */
    @Test
    public void test_playKeyPressTone() throws IllegalAccessException, NoSuchFieldException {
        Field fieldContext = mPersonalAccountAudioModeManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountAudioModeManager, mLogUtility);
        mPersonalAccountAudioModeManager.playKeyPressTone();
    }
}