/**
 * @file       OutSideRtcGetResStructureTest.java
 * @brief      This file contains the Junit test cases for OutSideRtcGetResStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief  This file contains the Junit test cases for OutSideRtcGetResStructure class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({OutSideRtcGetResStructure.class})

public class OutSideRtcGetResStructureTest {

    /**
     * Variable to store mocked object of OutSideRtcGetResStructure.
     */
    OutSideRtcGetResStructure outSideRtcGetResStructure;

    /**
     * Variable to store mocked byte array.
     */
    private byte[] mockedData = new byte[] {0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07};

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        outSideRtcGetResStructure = new OutSideRtcGetResStructure(mockedData);
    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setMockedData() {
        outSideRtcGetResStructure = new OutSideRtcGetResStructure(mockedData);
    }

    /**
     * Method to test to get the year.
     */
    @Test
    public void testGetYear() {
        byte[] result = outSideRtcGetResStructure.getYear();
    }

    /**
     * Method to test to set the year.
     */
    @Test
    public void testSetYear() {
        outSideRtcGetResStructure.setYear(new byte[]{mockedData[0], mockedData[1]});
    }

    /**
     * Method to test to get and set the month.
     */
    @Test
    public void testGetMonth() {
        outSideRtcGetResStructure.setMonth(mockedData[2]);
        byte result = outSideRtcGetResStructure.getMonth();
        Assert.assertEquals(mockedData[2], result);
    }

    /**
     * Method to test to get and set the day.
     */
    @Test
    public void testGetDay() {
        outSideRtcGetResStructure.setDay(mockedData[3]);
        byte result = outSideRtcGetResStructure.getDay();
        Assert.assertEquals(mockedData[3], result);
    }

    /**
     * Method to test to get and set the hour.
     */
    @Test
    public void testGetHour() {
        outSideRtcGetResStructure.setHour(mockedData[4]);
        byte result = outSideRtcGetResStructure.getHour();
        Assert.assertEquals(mockedData[4], result);
    }

    /**
     * Method to test to get and set the minute.
     */
    @Test
    public void testGetMinute() {
        outSideRtcGetResStructure.setMinute(mockedData[5]);
        byte result = outSideRtcGetResStructure.getMinute();
        Assert.assertEquals(mockedData[5], result);
    }

    /**
     * Method to test to get and set the second.
     */
    @Test
    public void testGetSecond() {
        outSideRtcGetResStructure.setSecond(mockedData[6]);
        byte result = outSideRtcGetResStructure.getSecond();
        Assert.assertEquals(mockedData[6], result);
    }


    /**
     * Method to test to get and set the state.
     */
    @Test
    public void testGetState()  {
        outSideRtcGetResStructure.setState(mockedData[7]);
        byte result = outSideRtcGetResStructure.getState();
        Assert.assertEquals(mockedData[7], result);

    }

    /**
     * Method to test to get and set the year.
     */
    @Test
    public void testGetResultYear() {
        outSideRtcGetResStructure.setResultYear((int) mockedData[7]);
        int result = outSideRtcGetResStructure.getResultYear();
        Assert.assertEquals((int) mockedData[7], result);
    }

    /**
     * Method to test the rtc valid
     */
    @Test
    public void testCheckRtcValid() {
        outSideRtcGetResStructure = new OutSideRtcGetResStructure(new byte[]{0x09,0x09,13, 32, 24, 60, 0 ,0});
        boolean result = outSideRtcGetResStructure.checkRtcValid();
    }
}

