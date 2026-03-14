/**
 * @file       TelematicTimeDateStatusNotificationStructure.java
 * @brief      This file contains the Junit test cases for TelematicTimeDateStatusNotificationStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief  This file contains the Junit test cases for TelematicTimeDateStatusNotificationStructure class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicTimeDateStatusNotificationStructure.class, AbstractCommand.class,LogUtility.class})
@PowerMockIgnore("org.mockito.*")

public class TelematicTimeDateStatusNotificationStructureTest {

    /**
     * Variable to store mocked object of TelematicTimeDateStatusNotificationStructure.
     */
    @Mock
    TelematicTimeDateStatusNotificationStructure telematicTimeDateStatusNotificationStructure;

    /**
     * Variable to store mocked byte array.
     */
    byte mockedData[] = new byte[]{2,0,1,9,0,1,2,2,1,4,5,7};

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
        telematicTimeDateStatusNotificationStructure = new TelematicTimeDateStatusNotificationStructure();
    }

    /**
     * Method to test to get the year.
     */
    @Test
    public void testGetYear1() {
        telematicTimeDateStatusNotificationStructure.setYear1(mockedData[0]);
        int result = telematicTimeDateStatusNotificationStructure.getYear1();
        Assert.assertEquals(mockedData[0], result);
    }

    /**
     * Method to test to get the year.
     */
    @Test
    public void testGetYear2() {
        telematicTimeDateStatusNotificationStructure.setYear2(mockedData[1]);
        int result = telematicTimeDateStatusNotificationStructure.getYear2();
        Assert.assertEquals(mockedData[1], result);
    }

    /**
     * Method to test to get the year.
     */
    @Test
    public void testGetYear3() {
        telematicTimeDateStatusNotificationStructure.setYear3(mockedData[2]);
        int result = telematicTimeDateStatusNotificationStructure.getYear3();
        Assert.assertEquals(mockedData[2], result);
    }

    /**
     * Method to test to get the year.
     */
    @Test
    public void testGetYear4(){
        telematicTimeDateStatusNotificationStructure.setYear4(mockedData[3]);
        int result = telematicTimeDateStatusNotificationStructure.getYear4();
        Assert.assertEquals(mockedData[3], result);
    }

    /**
     * Method to test to get the year.
     */
    @Test
    public void testGetYear() {
        int result = telematicTimeDateStatusNotificationStructure.getYear();
        Assert.assertEquals(2019, result);
    }


    /**
     * Method to test to get and set the day.
     */
    @Test
   public void testGetDay() {
       int result = telematicTimeDateStatusNotificationStructure.getDay();
      Assert.assertEquals(22, result);
    }

    /**
     * Method to test to get and set the hour.
     */
    @Test
    public void testGetHour() {
       int result = telematicTimeDateStatusNotificationStructure.getHour();
        Assert.assertEquals(14, result);
    }

    /**
     * Method to test to get and set the minute.
     */
    @Test
    public void testGetMinute() {
        int result = telematicTimeDateStatusNotificationStructure.getMinute();
       Assert.assertEquals(mockedData[2], result);
       Assert.assertEquals(57, result);
    }

    /**
     * Method to test to get and set the month.
     */
    @Test
    public void testGetMonth1() {
        telematicTimeDateStatusNotificationStructure.setMonth1(mockedData[4]);
        int result = telematicTimeDateStatusNotificationStructure.getMonth1();
        Assert.assertEquals(mockedData[4], result);
    }

    /**
     * Method to test to get and set the month.
     */
    @Test
    public void testGetMonth2() {
        telematicTimeDateStatusNotificationStructure.setMonth2(mockedData[5]);
        int result = telematicTimeDateStatusNotificationStructure.getMonth2();
        Assert.assertEquals(mockedData[5], result);
    }

    /**
     * Method to test to get and set the day.
     */
    @Test
    public void testGetDay1() {
        telematicTimeDateStatusNotificationStructure.setDay1(mockedData[6]);
        int result = telematicTimeDateStatusNotificationStructure.getDay1();
        Assert.assertEquals(mockedData[6], result);
    }

    /**
     * Method to test to get and set the day.
     */
    @Test
    public void testGetDay2() {
        telematicTimeDateStatusNotificationStructure.setDay2(mockedData[7]);
        int result = telematicTimeDateStatusNotificationStructure.getDay2();
        Assert.assertEquals(mockedData[7], result);
    }

    /**
     * Method to test to get and set the hour.
     */
    @Test
    public void testGetHour1() {
        telematicTimeDateStatusNotificationStructure.setHour1(mockedData[8]);
        int result = telematicTimeDateStatusNotificationStructure.getHour1();
        Assert.assertEquals(mockedData[8], result);
    }

    /**
     * Method to test to get and set the hour.
     */
    @Test
    public void testGetHour2() {
        telematicTimeDateStatusNotificationStructure.setHour2(mockedData[9]);
        int result = telematicTimeDateStatusNotificationStructure.getHour2();
        Assert.assertEquals(mockedData[9], result);
    }

    /**
     * Method to test to get and set the minute.
     */
    @Test
    public void testGetMinute1() {
        telematicTimeDateStatusNotificationStructure.setMinute1(mockedData[10]);
        int result = telematicTimeDateStatusNotificationStructure.getMinute1();
        Assert.assertEquals(mockedData[10], result);
    }

    /**
     * Method to test to get and set the minute.
     */
    @Test
    public void testGetMinute2() {
        telematicTimeDateStatusNotificationStructure.setMinute2(mockedData[11]);
        int result = telematicTimeDateStatusNotificationStructure.getMinute2();
        Assert.assertEquals(mockedData[11], result);
    }

    /**
     * Method to test ipc valid
     */
    @Test
    public void testCheckIpcValid() {
        telematicTimeDateStatusNotificationStructure.setYear1((byte) SystemSettingServiceConstant.DEFAULT_INT_VALUE);
        boolean result = telematicTimeDateStatusNotificationStructure.checkIpcValid();
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test ipc valid with invalid data
     */
    @Test
    public void testCheckIpcValidTest() {
        byte mockedData[] = new byte[]{12,11,19,19,11,16,19,19,19,19,19,19};
        telematicTimeDateStatusNotificationStructure = new TelematicTimeDateStatusNotificationStructure(mockedData);
        boolean result = telematicTimeDateStatusNotificationStructure.checkIpcValid();
        Assert.assertEquals(false, result);
    }
}
