/**
 * @file      DiagHistoricalDataTest.java
 * @brief     This class contains the Junit test case for DiagHistoricalData.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @brief Junit Test class for DiagHistoricalData.
 */
public class DiagHistoricalDataTest {

    /**
     * To create the instance of DialHistoricalData class
     */
    private DiagHistoricalData diagHistoricalData;

    /**
     * To create the Mock instance of Parcel class
     */
    @Mock
    private Parcel parcel;

    /**
     * Member variable for keeping wave band.
     */
    private int mBand;

    /**
     * Member variable for keeping accumulated usage time(15min/unit).
     */
    private int mTotalUsageTime;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        diagHistoricalData = new DiagHistoricalData(parcel);
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test() {
        try {
            Field privateField = diagHistoricalData.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(diagHistoricalData);
            } catch (IllegalAccessException e) {
                TraceLog.exceptionLog("Exception",e);
            }
            try {
                Class[] params = new Class[1];
                params[0] = Parcel.class;
                assert fieldValue != null;
                Method myMethod = fieldValue.getClass().getDeclaredMethod("createFromParcel", params);
                try {
                    myMethod.invoke(fieldValue, parcel);
                } catch (IllegalAccessException | InvocationTargetException e) {
                    TraceLog.exceptionLog("Exception",e);
                }
            } catch (NoSuchMethodException e) {
                TraceLog.exceptionLog("Exception",e);
            }
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("Exception",e);
        }

        Field field = null;
        try {
            field = diagHistoricalData.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(diagHistoricalData);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Exception",e);
        }
        try {
            Class[] params = new Class[1];
            params[0] = int.class;
            assert fieldValue != null;
            Method myMethod = fieldValue.getClass().getDeclaredMethod("newArray", params);
            try {
                myMethod.invoke(fieldValue, 4);
            } catch (IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog("Exception",e);
            }
        } catch (NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception",e);
        }
    }

    /**
     * To test String Builder
     * @throws Exception
     */
    @Test
    public void testToString() throws Exception {
        mBand = parcel.readInt();
        mTotalUsageTime = parcel.readInt();

        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mBand : " + mBand);
        strBuffer.append(", mTotalUsageTime : " + mTotalUsageTime);
        String result = diagHistoricalData.toString();
        Assert.assertEquals(strBuffer.toString(), result);
    }

    /**
     * To test GetBand() method
     */
    @Test
    public void testGetBand(){
        int expected = 1;
        diagHistoricalData.setBand(expected);
        int band = diagHistoricalData.getBand();
        Assert.assertEquals(expected, band);
    }

    /**
     * To test GetTotalUsageTime() method
     */
    @Test
    public void testGetTotalUsageTime(){
        int expected = 1;
        diagHistoricalData.setTotalUsageTime(expected);
        int usageTime = diagHistoricalData.getTotalUsageTime();
        Assert.assertEquals(expected, usageTime);
    }

    /**
     * To test Describe Content method
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = diagHistoricalData.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * To test Write to parcel method
     */
    @Test
    public void testWriteToParcel() throws Exception {
        diagHistoricalData.writeToParcel(parcel, 0);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mBand);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mTotalUsageTime);
    }
}

