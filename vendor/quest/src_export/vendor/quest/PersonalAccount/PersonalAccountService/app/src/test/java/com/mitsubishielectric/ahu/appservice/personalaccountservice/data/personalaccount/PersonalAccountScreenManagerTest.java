/**
 * @file VehicleSettingsManagerTest.java
 * @brief This file contains the Junit test cases for VehicleSettingsManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shimly Ramesh
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

/**
 * @brief Junit Test class for PersonalAccountScreenManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountScreenManager.class, LogUtility.class})
public class PersonalAccountScreenManagerTest {

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of PersonalAccountScreenManager
     */
    @InjectMocks
    private PersonalAccountScreenManager personalAccountScreenManager;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        personalAccountScreenManager = PersonalAccountScreenManager.getInstance();
        Assert.assertNotNull(personalAccountScreenManager);
    }

    /**
     * @brief Method to test getTopActivity
     */
    @Test
    public void testgetTopActivity() throws Exception {
        personalAccountScreenManager.getTopActivity();
    }

    /**
     * @brief Method to test updateForegroundActivity
     */
    @Test
    public void testupdateForegroundActivity() throws Exception {
        personalAccountScreenManager.getTopActivity();
        Method privateMethod = PersonalAccountScreenManager.class.getDeclaredMethod("updateForegroundActivity", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountScreenManager, PersonalAccountServiceConstants.PROJECTION_ACTIVITY_NAME);
    }

    /**
     * @brief Method to test getTopActivity
     */
    @Test
    public void testupdateForegroundActivity_else() throws Exception {
        personalAccountScreenManager.getTopActivity();
        Method privateMethod = PersonalAccountScreenManager.class.getDeclaredMethod("updateForegroundActivity", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountScreenManager, PersonalAccountServiceConstants.ACCOUNT_ORDER);
    }


    /**
     * @brief Method to test getTopActivity
     */
    @Test
    public void testinitscreenmanager() throws Exception {
        personalAccountScreenManager.init(mContext);
    }


}
