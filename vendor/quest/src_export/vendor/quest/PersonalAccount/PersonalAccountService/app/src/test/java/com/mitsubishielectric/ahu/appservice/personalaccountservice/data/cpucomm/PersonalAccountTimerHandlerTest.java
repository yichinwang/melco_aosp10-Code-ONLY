/**
 * @file PersonalAccountDatabaseTest.java
 * @brief Test class for PersonalAccountDatabase.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shimly Ramesh.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Timer;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_DATA_VALUE;

/**
 * @brief Class used to test PersonalAccountTimerHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountTimerHandler.class, LogUtility.class})
public class PersonalAccountTimerHandlerTest {

    /**
     * Instance of Timer for memory recall
     */
    @Mock
    Timer mMemoryReCallTimer;

    /**
     * Instance of Timer - clear personal data
     */
    @Mock
    Timer mClearPersonalDataTimer;

    /**
     * Instance of PersonalAccountITimer
     */
    @Mock
    PersonalAccountITimer mPersonalAccountITimer;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of PersonalAccountTimerHandler
     */
    @InjectMocks
    PersonalAccountTimerHandler personalAccountTimerHandler;

    /**
     * Method to initialize all objects. It run before the test begins.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test cancelTimer() - null case
     */
    @Test
    public void test_cancelTimer_null() {
        personalAccountTimerHandler.cancelTimer();
    }

    /**
     * @brief Method to test cancelTimer()
     */
    @Test
    public void test_cancelTimer() {
        personalAccountTimerHandler.beginTimer(DATA_VALUE_ZERO);
        personalAccountTimerHandler.cancelTimer();
    }

    /**
     * @brief Method to test cancelTimerClearPersonalData()
     */
    @Test
    public void test_cancelTimerClearPersonalData() {
        personalAccountTimerHandler.beginTimerForClearPersonalData(DATA_VALUE_ZERO, DATA_VALUE_ZERO, DATA_VALUE_ONE);
        int result = personalAccountTimerHandler.cancelTimerClearPersonalData();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test beginTimer()
     */
    @Test
    public void test_beginTimer() {
        personalAccountTimerHandler.beginTimer(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test beginTimerForClearPersonalData()
     */
    @Test
    public void test_beginTimerForClearPersonalData() {
        personalAccountTimerHandler.beginTimerForClearPersonalData(DATA_VALUE_ZERO, DATA_VALUE_ZERO, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test beginTimerForClearPersonalData()
     */
    @Test
    public void test_beginTimerForClearPersonalData1() {
        personalAccountTimerHandler.beginTimerForClearPersonalData(DATA_VALUE_ONE, DATA_VALUE_ZERO, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test beginTimerForClearPersonalData()
     */
    @Test
    public void test_beginTimerForClearPersonalData2() {
        personalAccountTimerHandler.beginTimerForClearPersonalData(INVALID_DATA_VALUE, DATA_VALUE_ZERO, DATA_VALUE_ONE);
    }

}