/**
 * @file      SettingsValueConstantsTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth R
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.util.ArrayMap;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        SettingsValueConstants.class
})

public class SettingsValueConstantsTest {

    /**
     * Member variable for keeping the instance of sSettingsConstantsValue.
     */
    @Mock
    SettingsValueConstants sSettingsConstantsValue;

    /**
     * Member variable for keeping the instance of settingsValueConstants.
     */
    @InjectMocks
    SettingsValueConstants settingsValueConstants;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test GetInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        Assert.assertNotNull(SettingsValueConstants.getInstance());
    }

    @Test
    public void testsetSettings() throws Exception {
        ArrayMap<Integer, Integer> settingsValue = new ArrayMap<>();
        sSettingsConstantsValue.setSettings(settingsValue);
    }

}

