/*
 * @file     RadioUtilsTest.java
 * @brief     his class contains the Junit test case for RadioUtils
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Althaf Ahammed
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;


import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        RadioUtils.class,
})
public class RadioUtilsTest {

    /**
     * Member variable for keeping the instance of mContext.
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of mLogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Constant value for SIX.
     */
    public static final int CONST_SIX = 6;


    /**
     * Constant value for FIVE.
     */
    public static final int CONST_FIVE = 5;

    /**
     * Constant value for THIRTY.
     */
    public static final int CONST_THIRTY = 30;

    /**
     * Constant value for SIX.
     */
    public static final String STRING = "hello";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        try {
            Field stepExprField = RadioUtils.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(RadioUtils.class, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test IsSeven
     */
    @Test
    public void testIsSeven() throws Exception {
        boolean result = RadioUtils.isSeven(mContext);
        Assert.assertEquals(false, result);
    }


    /**
     * @brief Method to test isTenPointTwoFive
     */
    @Test
    public void testisTenPointTwoFive() throws Exception {
        boolean result = RadioUtils.isTenPointTwoFive(mContext);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test isTenPointOneP
     */
    @Test
    public void testisTenPointOneP() throws Exception {
        boolean result = RadioUtils.isTenPointOneP(mContext);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test isTenPointOneL
     */
    @Test
    public void testisTenPointOneL() throws Exception {
        boolean result = RadioUtils.isTenPointOneL(mContext);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test isEightPointFour
     */
    @Test
    public void testisEightPointFour() throws Exception {
        boolean result = RadioUtils. isEightPointFour(mContext);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getTotalPresetCount
     */
    @Test
    public void testgetTotalPresetCount() throws Exception {
        int result = RadioUtils.getTotalPresetCount(Constants.INDEX_ONE, mContext);
        Assert.assertEquals(CONST_THIRTY, result);
    }

    /**
     * @brief Method to test getPresetBankCount
     */
    @Test
    public void testgetPresetBankCount() throws Exception {
        int result = RadioUtils.getPresetBankCount(mContext);
        Assert.assertEquals(CONST_SIX, result);
    }

    /**
     * @brief Method to test isNullOrEmpty
     */
    @Test
    public void testisNullOrEmpty() throws Exception {
        boolean result = RadioUtils.isNullOrEmpty(STRING);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getPresetCountPerBank
     */
    @Test
    public void testgetPresetCountPerBank() throws Exception {
        int result = RadioUtils.getPresetCountPerBank(Constants.INDEX_ONE, mContext);
        Assert.assertEquals(CONST_FIVE, result);
    }

}