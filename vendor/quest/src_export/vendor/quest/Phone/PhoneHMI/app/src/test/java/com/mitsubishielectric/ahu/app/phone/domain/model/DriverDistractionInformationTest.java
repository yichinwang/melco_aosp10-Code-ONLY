/**
 * @file      DriverDistractionInformationTest.java
 * @brief     Test class for DriverDistractionInformation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;

/*
 *@brief   This class is for JUNIT testcases of  DriverDistractionInformation.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class DriverDistractionInformationTest {

    @InjectMocks
    private DriverDistractionInformation driverDistractionInformation;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup()throws  Exception{
        MockitoAnnotations.initMocks(this);
    }

    /*
     *@brief   Testcase for SetDdStateChangeDetails.
     */
    @Test
    public void testSetDdStateChangeDetails() throws Exception {
        driverDistractionInformation.setDdStateChangeDetails(0, 0);
    }

    /*
     *@brief   Testcase for setJudgementType.
     */
    @Test
    public void testsetJudgementType() throws Exception {
        driverDistractionInformation.setJudgementType(0);
    }

    /*
     *@brief   Testcase for getState.
     */
    @Test
    public void testgetState() throws Exception {
        driverDistractionInformation.getState();
    }

    /*
     *@brief   Testcase for getJudgementType.
     */
    @Test
    public void testgetJudgementType() throws Exception {
        assertEquals(0, driverDistractionInformation.getJudgementType());
    }
    /*
     *@brief   Testcase for SetState.
     */
    @Test
    public void testSetState() throws Exception {
        driverDistractionInformation.setState(0);
    }
}

