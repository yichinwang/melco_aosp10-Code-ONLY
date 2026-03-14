/**
 * @file       OutSideRtcSetResStructureTest.java
 * @brief      This file contains the Junit test cases for OutSideRtcGetResStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({OutSideRtcSetResStructure.class})

public class OutSideRtcSetResStructureTest {

    /**
     * Variable to store mocked object of OutSideRtcSetResStructure.
     */
    OutSideRtcSetResStructure outSideRtcSetResStructure;

    /**
     * Variable to store mocked byte .
     */
    byte mockedData = 0x00;


    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        outSideRtcSetResStructure = new OutSideRtcSetResStructure(mockedData);
    }

    /**
     * Method to test to get and set the OutSideRtcSetResStructure.
     */
    @Test
    public void testOutSideRtcSetResStructure() {
        outSideRtcSetResStructure = new OutSideRtcSetResStructure(mockedData);
    }

    /**
     * Method to test the data.
     */
    @Test
    public void testResult(){
        outSideRtcSetResStructure.setResult(mockedData);
        byte result = outSideRtcSetResStructure.getResult();
        Assert.assertEquals(mockedData, result);

    }
}
