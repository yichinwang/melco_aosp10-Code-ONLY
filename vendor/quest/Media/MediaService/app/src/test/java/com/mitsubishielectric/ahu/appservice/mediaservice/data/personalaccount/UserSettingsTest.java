/**
 * @file        UserSettingsTest.java
 * @brief       This file contains the Junit test cases for UserSettings class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for UserSettings class.
 * All the test cases for methods in the UserSettings is included in this class.
 */
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility")
@PrepareForTest({UserSettings.class, JSONObject.class})
public class UserSettingsTest {

    /**
     * Instance of UserSettings
     */
    UserSettings mUserSettings ;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        mUserSettings = new UserSettings("settings");
    }

    /**
     * @brief Test case for toString Method
     */
    @Test
    public void testToString() throws Exception {
        String result = mUserSettings.toString();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case for Clear Method
     */
    @Test
    public void testClear() throws Exception {
        Method method=mUserSettings.getClass().getDeclaredMethod("clear", null);
        method.setAccessible(true);
        method.invoke(mUserSettings,null);
    }
}