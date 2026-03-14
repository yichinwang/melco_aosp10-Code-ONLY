package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;


import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief  This file contains the Junit test cases for TimeAndDate class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({TimeAndDateForPNet.class})

public class TimeAndDateForPNetTest {

    /**
     * Variable to store mocked object of TimeAndDateForPNet.
     */
    TimeAndDateForPNet timeAndDateForPNet;

    /**
     * Variable to store mocked byte array.
     */
    int[] mockedData = new int[]{01,2019,01,01,01,01,01};

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        timeAndDateForPNet = new TimeAndDateForPNet(mockedData);

    }

    /**
     * Method to test to get and set the hour mode.
     */
    @Test
    public void testGetSetHorMode() {
        timeAndDateForPNet.setHourMode((byte) mockedData[0]);
        byte result = timeAndDateForPNet.getHourMode();
        Assert.assertEquals((byte) mockedData[0], result);
    }

    /**
     * Method to test to get and set the year.
     */
    @Test
    public void testGetSetYear() {
        timeAndDateForPNet.setYear(mockedData[1]);
        int result = timeAndDateForPNet.getYear();
        Assert.assertEquals(mockedData[1], result);
    }

    /**
     * Method to test to get and set the month.
     */
    @Test
    public void testGetSetMonth() {
        timeAndDateForPNet.setMonth((byte) mockedData[2]);
        byte result = timeAndDateForPNet.getMonth();
        Assert.assertEquals((byte) mockedData[2], result);
    }

    /**
     * Method to test to get and set the day.
     */
    @Test
    public void testGetSetDay() {
        timeAndDateForPNet.setDay((byte) mockedData[3]);
        byte result = timeAndDateForPNet.getDay();
        Assert.assertEquals((byte) mockedData[3], result);
    }

    /**
     * Method to test to get and set the hour.
     */
    @Test
    public void testGetSetHour() {
        timeAndDateForPNet.setHour((byte) mockedData[4]);
        byte result = timeAndDateForPNet.getHour();
        Assert.assertEquals((byte) mockedData[4], result);
    }

    /**
     * Method to test to get and set the minute.
     */
    @Test
    public void testGetSetMinute() {
        timeAndDateForPNet.setMinute((byte) mockedData[5]);
        byte result = timeAndDateForPNet.getMinute();
        Assert.assertEquals((byte) mockedData[5], result);
    }

    /**
     * Method to test to get and set the second.
     */
    @Test
    public void testGetSetSecond() {
        timeAndDateForPNet.setSecond((byte) mockedData[6]);
        byte result = timeAndDateForPNet.getSecond();
        Assert.assertEquals((byte) mockedData[6], result);
    }

    /**
     * Method to test to get and set the year high.
     */
    @Test
    public void testGetSetYearHigh() {
        timeAndDateForPNet.setYearHigh((byte) mockedData[1]);
        byte result = timeAndDateForPNet.getYearHigh();
        Assert.assertEquals((byte) mockedData[1], result);
    }

    /**
     * Method to test to get and set the year low.
     */
    @Test
    public void testGetSetYearLow() {
        timeAndDateForPNet.setYearLow((byte) mockedData[1]);
        byte result = timeAndDateForPNet.getYearLow();
        Assert.assertEquals((byte) mockedData[1], result);
    }

}
