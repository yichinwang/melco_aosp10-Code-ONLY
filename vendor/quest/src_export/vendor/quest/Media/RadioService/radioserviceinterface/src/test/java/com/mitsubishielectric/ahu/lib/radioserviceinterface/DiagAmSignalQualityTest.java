/**
 * @file      DiagAmSignalQualityTest.java
 * @brief     This class contains the Junit test case for DiagAmSignalQuality.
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
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @brief Junit Test class for DiagAmSignalQuality.
 */
public class DiagAmSignalQualityTest {

    /**
     * To create the instance of DiagAmSignalQuality class
     */
    private DiagAmSignalQuality diagAmSignalQuality;

    /**
     * To create the instance of parcel
     */
    @Mock
    Parcel parcelable;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        diagAmSignalQuality = new DiagAmSignalQuality();
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test() {
        try {
            Field privateField = diagAmSignalQuality.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(diagAmSignalQuality);
            } catch (IllegalAccessException e) {
                TraceLog.exceptionLog("Exception",e);
            }
            try {
                Class[] params = new Class[1];
                params[0] = Parcel.class;
                assert fieldValue != null;
                Method myMethod = fieldValue.getClass().getDeclaredMethod("createFromParcel", params);
                try {
                    myMethod.invoke(fieldValue, parcelable);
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
            field = diagAmSignalQuality.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(diagAmSignalQuality);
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
     * To test string builder
     * @throws Exception
     */
    @Test
    public void testToString() throws Exception {
        int mAdjacent = parcelable.readInt();
        int mCoChannel = parcelable.readInt();
        int mFeadbackAgc = parcelable.readInt();
        int mIfKHz = parcelable.readInt();
        int mInputAgc = parcelable.readInt();
        int mLevel = parcelable.readInt();

        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mAdjacent : " + mAdjacent);
        strBuffer.append(", mCoChannel : " + mCoChannel);
        strBuffer.append(", mFeadbackAgc : " + mFeadbackAgc);
        strBuffer.append(", mIfKHz : " + mIfKHz);
        strBuffer.append(", mInputAgc : " + mInputAgc);
        strBuffer.append(", mLevel : " + mLevel);
        String result = diagAmSignalQuality.toString();
        Assert.assertEquals(strBuffer.toString(), result);
    }

    /**
     * To test setAdjacent() method
     */
    @Test
    public void testSetAdjacent() {
        int test = 2;
        diagAmSignalQuality.setAdjacent(test);
        Assert.assertEquals(diagAmSignalQuality.getAdjacent(),test);
    }

    /**
     * To test setCoChannel() method
     */
    @Test
    public void testSetCoChannel() {
        int test = 2;
        diagAmSignalQuality.setCoChannel(test);
        Assert.assertEquals(diagAmSignalQuality.getCoChannel(),test);
    }

    /**
     * To test setFeedbackAgc() method
     */
    @Test
    public void testSetFeedbackAgc() {
        int test = 2;
        diagAmSignalQuality.setFeadbackAgc(test);
        Assert.assertEquals(diagAmSignalQuality.getFeadbackAgc(),test);
    }

    /**
     * To test setIfKHz() method
     */
    @Test
    public void testSetIfKHz() {
        int test = 0;
        diagAmSignalQuality.setIfKHz(test);
        Assert.assertEquals(diagAmSignalQuality.getIfKHz(),test);
    }

    /**
     * To test setInputAgc() method
     */
    @Test
    public void testSetInputAgc() {
        int test = 2;
        diagAmSignalQuality.setInputAgc(test);
        Assert.assertEquals(diagAmSignalQuality.getInputAgc(),test);
    }

    /**
     * To test setLevel() method
     */
    @Test
    public void testSetLevel() {
        int test = 2;
        diagAmSignalQuality.setLevel(test);
        Assert.assertEquals(diagAmSignalQuality.getLevel(),test);
    }

    /**
     * To test Describe Contents method
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = diagAmSignalQuality.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * To test Write To Parcel method
     */
    @Test
    public void testWriteToParcel() throws Exception {
        diagAmSignalQuality.writeToParcel(parcelable, 0);
    }
}

