/**
 * @file TelematicNavigationTbtReqData.java
 * @brief Test class for TelematicNavigationTbtReqData.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nabeela Hussain
 */
package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import android.content.ComponentName;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.personalaccount.PersonalAccountServiceManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.*;

/**
 * @breif Junit test class for the TelematicNavigationTbtReqData.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicNavigationTbtReqData.class})
public class TelematicNavigationTbtReqDataTest {

    /**
     * Member variable to hold the instance of TelematicNavigationTbtReqData
     */
    @Mock
    TelematicNavigationTbtReqData telematicNavigationTbtReqData;
    /**
     * Member variable to hold the instance of TurnByTurnInfoMessage
     */
    @Mock
    TurnByTurnInfoMessage turnByTurnInfoMessage;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        telematicNavigationTbtReqData = new TelematicNavigationTbtReqData(turnByTurnInfoMessage);
    }


    /**
     * @brief Method to check getTelematicNavTbtData4.
     */

    @Test
    public void test_getTelematicNavTbtData4() {
        telematicNavigationTbtReqData.getTelematicNavTbtData4();
    }

    /**
     * @brief Method to check prepareDisToTurnData.
     */
    @Test
    public void test_prepareDisToTurnData() throws Exception {
        Whitebox.invokeMethod(telematicNavigationTbtReqData, "prepareDisToTurnData", 1);
    }

}