/**
 * @file       SettingResponseStructureTest.java
 * @brief      This file contains the Junit test cases for SettingResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Test for SettingResponseStructure class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SettingResponseStructure.class, AbstractCommand.class, LogUtility.class})
@PowerMockIgnore("org.mockito.*")
public class SettingResponseStructureTest {

    /**
     * Variable to store object of SettingResponseStructureTest.
     */
    private SettingResponseStructure settingResponseStructure;


    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        settingResponseStructure = new SettingResponseStructure();
    }



    /**
     * Variable to store mocked byte array.
     */
    private byte[] mockedData = new byte[] {0x00, 0x01, 0x02, 0x03,
            0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0F, 0x00, 0x01, 0x02, 0x03,
            0x04, 0x05, 0x06, 0x07, 0x04, 0x05, 0x06, 0x07};
    /**
     * Method to be called before a test case
     */
    @Before
    public void setMockedData () {
        settingResponseStructure = new SettingResponseStructure();
    }

    /**
     * Method to test getSoundHornRemoteStart method.
     */
    @Test
    public void testGetLanguage() {
        settingResponseStructure.setLanguage(mockedData[18]);
        byte result = settingResponseStructure.getLanguage();
        Assert.assertEquals(mockedData[18], result);
    }

    /**
     * Method to test getPamAlertMode method.
     */
    @Test
    public void testGetPamAlertMode() {
        settingResponseStructure.setPamAlertMode(mockedData[16]);
        byte result = settingResponseStructure.getPamAlertMode();
        Assert.assertEquals(mockedData[16], result);
    }

    /**
     * Method to test getHourMode method.
     */
    @Test
    public void testGetHourMode() {
        settingResponseStructure.setHourMode(mockedData[15]);
        byte result = settingResponseStructure.getHourMode();
        Assert.assertEquals(mockedData[15], result);
    }

    /**
     * Method to test getPamAlertFrontVolume method.
     */
    @Test
    public void testGetPamAlertFrontVolume() {
        settingResponseStructure.setPamAlertFrontVolume(mockedData[17]);
        byte result = settingResponseStructure.getPamAlertFrontVolume();
        Assert.assertEquals(mockedData[17], result);
    }

    /**
     * Method to test getPamAlertRearVolume method.
     */
    @Test
    public void testGetPamAlertRearVolume() {
        settingResponseStructure.setPamAlertRearVolume(mockedData[18]);
        byte result = settingResponseStructure.getPamAlertRearVolume();
        Assert.assertEquals(mockedData[18], result);
    }

    /**
     * Method to test getPhoneRepetition method.
     */
    @Test
    public void testgetPhoneRepetition() {
        settingResponseStructure.setPhoneRepetition(mockedData[19]);
        byte result = settingResponseStructure.getPhoneRepetition();
        Assert.assertEquals(mockedData[19], result);
    }

}