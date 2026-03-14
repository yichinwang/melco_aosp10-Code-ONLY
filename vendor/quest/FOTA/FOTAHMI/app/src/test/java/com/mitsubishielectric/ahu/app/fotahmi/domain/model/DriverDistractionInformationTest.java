/**
 * @file      DriverDistractionInformationTest.java
 * @brief     Test class for DriverDistractionInformation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief test class for DriverDistractionInformation.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, DriverDistractionInformation.class})
public class DriverDistractionInformationTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of DriverDistractionInformation.
     */
    @Mock
    DriverDistractionInformation driverDistractionInformation;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(DriverDistractionInformation.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        driverDistractionInformation = new DriverDistractionInformation();
    }

    /**
     * @brief Test Method to get the Driver Distraction Type
     */
    @Test
    public void testGetJudgementType() throws Exception {
        driverDistractionInformation.setJudgementType(EJudgmentType.Type4);
        EJudgmentType result = driverDistractionInformation.getJudgementType();
        Assert.assertEquals(EJudgmentType.Type4, result);
    }

    /**
     * @brief Test Method to set the Driver Distraction Type
     */
    @Test
    public void testSetJudgementType() throws Exception {
        driverDistractionInformation.setJudgementType(EJudgmentType.Type4);
    }

    /**
     * @brief  Test Method to get the restriction state
     */
    @Test
    public void testGetState() throws Exception {
        driverDistractionInformation.setState(ERestrictionState.RESTRICTED);
        ERestrictionState result = driverDistractionInformation.getState();
        Assert.assertEquals(ERestrictionState.RESTRICTED, result);
    }

    /**
     * @brief Test Method to set the restriction state
     */
    @Test
    public void testSetState() throws Exception {
        driverDistractionInformation.setState(ERestrictionState.RESTRICTED);
    }

    /**
     * @brief Test Method for storing Driver Distraction details
     */
    @Test
    public void testSetDdStateChangeDetails() throws Exception {
        driverDistractionInformation.setDdStateChangeDetails(EJudgmentType.Type4, ERestrictionState.RESTRICTED);
    }
}
