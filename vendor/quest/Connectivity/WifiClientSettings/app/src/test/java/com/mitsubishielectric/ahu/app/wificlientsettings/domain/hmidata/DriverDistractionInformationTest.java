/**
 * @file        DriverDistractionInformationTest.java
 * @brief       test class for DriverDistractionInformation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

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

import java.lang.reflect.Field;

/**
 * @brief test class for DriverDistractionInformation.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, DriverDistractionInformation.class})
public class DriverDistractionInformationTest {

    /**
     * Instance of DriverDistractionInformation.
     */
    @Mock
    DriverDistractionInformation mDriverDistractionInformation;


    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Before
    public void setup() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(DriverDistractionInformation.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        mDriverDistractionInformation = new DriverDistractionInformation();
    }


    /**
     * @brief method to test setJudgementType().
     */
    @Test
    public void test_setJudgementType() throws Exception {
        mDriverDistractionInformation.setJudgementType(EJudgmentType.Type4);
    }

    /**
     * @brief method to test getJudgementType().
     */
    @Test
    public void test_getJudgementType() {
        mDriverDistractionInformation.setJudgementType(EJudgmentType.Type4);
        EJudgmentType result = mDriverDistractionInformation.getJudgementType();
        Assert.assertEquals(EJudgmentType.Type4, result);
    }

    /**
     * @brief method to test setState().
     */
    @Test
    public void test_setState() throws Exception {
        mDriverDistractionInformation.setState(ERestrictionState.RESTRICTED);
    }
    /**
     * @brief method to test getState().
     */
    @Test
    public void test_getState() throws Exception {
        mDriverDistractionInformation.setState(ERestrictionState.RESTRICTED);
        ERestrictionState result = mDriverDistractionInformation.getState();
        Assert.assertEquals(ERestrictionState.RESTRICTED, result);
    }



    /**
     * @brief method to test setDdStateChangeDetails().
     */
    @Test
    public void test_setDdStateChangeDetails() throws Exception {
        mDriverDistractionInformation.setDdStateChangeDetails(EJudgmentType.Type4, ERestrictionState.RESTRICTED);
    }
}