/**
 * @file       InteractionResponseStructureTest.java
 * @brief      This file contains the Junit test cases for InteractionResponseStructure class.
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
 * @brief Test for InteractionResponseStructure class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({InteractionResponseStructure.class, AbstractCommand.class})
@PowerMockIgnore("org.mockito.*")
public class InteractionResponseStructureTest {

    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store mocked byte array.
     */
    private byte[] mockedData = new byte[] {0x00, 0x01, 0x02, 0x03,
            0x04, 0x05, 0x06, 0x0F, 0x00, 0x01, 0x02, 0x03,
            0x04, 0x05, 0x06, 0x0F, 0x00, 0x01, 0x02, 0x03,
            0x04};

    /**
     * Variable to store object of InteractionResponseStructure.
     */
    InteractionResponseStructure interactionResponseStructure;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.TEST_LOG_FUNCTION_ID)).thenReturn(mLogUtility);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        interactionResponseStructure = new InteractionResponseStructure();
    }
    /**
     * Method to be called before a test case
     */
    @Before
    public void setMockedData () {
        interactionResponseStructure = new InteractionResponseStructure();
        interactionResponseStructure = new InteractionResponseStructure(mockedData);
    }

    /**
     * Method to test the AudioAutoOnRadio
     */
    @Test
    public void testAudioAutoOnRadio() {
        interactionResponseStructure.setAudioAutoOnRadio(mockedData[18]);
        byte result = interactionResponseStructure.getAudioAutoOnRadio();
        Assert.assertEquals(mockedData[18],result);
    }

    /**
     * Method to test the RadioOffWithDoor
     */
    @Test
    public void testRadioOffWithDoor() {
        interactionResponseStructure.setRadioOffWithDoor(mockedData[17]);
        byte result = interactionResponseStructure.getRadioOffWithDoor();
        Assert.assertEquals(mockedData[17],result);
    }

}