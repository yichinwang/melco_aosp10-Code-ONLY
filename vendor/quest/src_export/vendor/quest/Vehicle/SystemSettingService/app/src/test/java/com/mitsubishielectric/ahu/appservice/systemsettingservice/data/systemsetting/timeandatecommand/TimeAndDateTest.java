/**
 * @file       TimeAndDateTest.java
 * @brief      This file contains the Junit test cases for TimeAndDate class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

/**
 * @brief  This file contains the Junit test cases for TimeAndDate class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({TimeAndDate.class})
public class TimeAndDateTest {

    /**
     * Variable to store mocked object of TimeAndDate.
     */
    TimeAndDate timeAndDate;

    /**
     * Variable to store mocked byte array.
     */
    int[] mockedData = new int[]{2019,01,01,01,01};

    /**
     * Variable to store mocked byte array.
     */
    byte mockedData1[] = new byte[]{2,0,1,9,0,1,0,1,0,1,0,1};

    @Mock
    LogUtility mLogUtility;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        timeAndDate = new TimeAndDate(mockedData,(byte) 0);
        timeAndDate = new TimeAndDate(mockedData[0],mockedData[1],mockedData[2],mockedData[3],mockedData[4]);

    }

    /**
     * Method to test to get and set the year.
     */
    @Test
    public void testGetYear() {
        timeAndDate.setYear(mockedData[0]);
        int result = timeAndDate.getYear();
        Assert.assertEquals(mockedData[0], result);
    }

    /**
     * Method to test to get and set the month.
     */
    @Test
    public void testGetMonth() {

        timeAndDate.setMonth((byte) mockedData[1]);
        byte result = timeAndDate.getMonth();
        Assert.assertEquals(mockedData[1], result);
    }

    /**
     * Method to test to get and set the day.
     */
    @Test
    public void testGetDay() {

        timeAndDate.setDay((byte) mockedData[2]);
        byte result = timeAndDate.getDay();
        Assert.assertEquals(mockedData[2], result);
    }

    /**
     * Method to test to get and set the hour.
     */
    @Test
    public void testGetHour() {
        timeAndDate.setHour((byte) mockedData[3]);
        byte result = timeAndDate.getHour();
        Assert.assertEquals(mockedData[3], result);
    }

    /**
     * Method to test to get and set the minute.
     */
    @Test
    public void testGetMinute() {
        timeAndDate.setMinute((byte) mockedData[4]);
        byte result = timeAndDate.getMinute();
        Assert.assertEquals((byte) mockedData[4], result);
    }

    /**
     * Method to test to get and set the state.
     */
    @Test
    public void testGetState() {
        timeAndDate.setState((byte) 0);
        byte result = timeAndDate.getState();
        Assert.assertEquals((byte) 0, result);
    }

    /**
     * Method to test to get and set the year.
     */
    @Test
    public void testGetYear1() {
        timeAndDate.setYear1(mockedData1[0]);
        byte result = timeAndDate.getYear1();
        Assert.assertEquals(mockedData1[0], result);
    }

    /**
     * Method to test to get and set the year.
     */
    @Test
    public void testGetYear2() {
        timeAndDate.setYear2(mockedData1[1]);
        byte result = timeAndDate.getYear2();
        Assert.assertEquals(mockedData1[1], result);
    }

    /**
     * Method to test to get and set the year.
     */
    @Test
    public void testGetYear3() {
        timeAndDate.setYear3(mockedData1[2]);
        byte result = timeAndDate.getYear3();
        Assert.assertEquals(mockedData1[2], result);
    }

    /**
     * Method to test to get and set the year.
     */
    @Test
    public void testGetYear4() {
        timeAndDate.setYear4(mockedData1[3]);
        byte result = timeAndDate.getYear4();
        Assert.assertEquals(mockedData1[3], result);
    }

    /**
     * Method to test to get and set the month.
     */
    @Test
    public void testGetMonth1() {
        timeAndDate.setMonth1(mockedData1[4]);
        byte result = timeAndDate.getMonth1();
        Assert.assertEquals(mockedData1[4], result);
    }

    /**
     * Method to test to get and set the month.
     */
    @Test
    public void testGetMonth2() {
        timeAndDate.setMonth2(mockedData1[5]);
        byte result = timeAndDate.getMonth2();
        Assert.assertEquals(mockedData1[5], result);
    }

    /**
     * Method to test to get and set the day.
     */
    @Test
    public void testGetDay1() {
        timeAndDate.setDay1(mockedData1[6]);
        byte result = timeAndDate.getDay1();
        Assert.assertEquals(mockedData1[6], result);
    }

    /**
     * Method to test to get and set the day.
     */
    @Test
    public void testGetDay2() {
        timeAndDate.setDay2(mockedData1[7]);
        byte result = timeAndDate.getDay2();
        Assert.assertEquals(mockedData1[7], result);
    }

    /**
     * Method to test to get and set the hour.
     */
    @Test
    public void testGetHour1() {
        timeAndDate.setHour1(mockedData1[8]);
        byte result = timeAndDate.getHour1();
        Assert.assertEquals(mockedData1[8], result);
    }

    /**
     * Method to test to get and set the hour.
     */
    @Test
    public void testGetHour2() {
        timeAndDate.setHour2(mockedData1[9]);
        byte result = timeAndDate.getHour2();
        Assert.assertEquals(mockedData1[9], result);
    }

    /**
     * Method to test to get and set the minute.
     */
    @Test
    public void testGetMinute1() {
        timeAndDate.setMinute1(mockedData1[10]);
        byte result = timeAndDate.getMinute1();
        Assert.assertEquals(mockedData1[10], result);
    }

    /**
     * Method to test to get and set the minute.
     */
    @Test
    public void testGetMinute2() {
        timeAndDate.setMinute2(mockedData1[11]);
        byte result = timeAndDate.getMinute2();
        Assert.assertEquals(mockedData1[11], result);
    }
}

