/**
 * @file      DiagFmSignalQualityTest.java
 * @brief     This class contains the Junit test case for DiagFmSignalQuality.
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
 * @brief Junit Test class for DiagFmSignalQuality.
 */
public class DiagFmSignalQualityTest {

    /**
     * To create the instance of DialFmSignalQuality
     */
    private DiagFmSignalQuality diagFmSignalQuality;

    /**
     * To create the instance of BandWidth
     */
    private int mBw;

    /**
     * Member variable for keeping FeedBackAgc.
     */
    private int mFeadbackAgc;

    /**
     * Member variable for keeping IfKHz.
     */
    private int mIfKHz;

    /**
     * Member variable for keeping mInputAgc.
     */
    private int mInputAgc;

    /**
     * Member variable for keeping Level.
     */
    private int mLevel;

    /**
     * Member variable for keeping Multipath.
     */
    private int mMultipath;

    /**
     * Member variable for keeping TypeTuner.
     */
    private int mTypeTuner;

    /**
     * Member variable for keeping Usn.
     */
    private int mUsn;

    /**
     * To create a mock instance of Parcel class
     */
    @Mock
    private Parcel parcel;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        diagFmSignalQuality = new DiagFmSignalQuality();
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test(){
        try {
            Field privateField = diagFmSignalQuality.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(diagFmSignalQuality);
            } catch (IllegalAccessException e) {
                TraceLog.exceptionLog("Exception",e);
            }
            try {
                Class[] params=new Class[1];
                params[0]=Parcel.class;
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

        Field field= null;
        try {
            field = diagFmSignalQuality.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(diagFmSignalQuality);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Exception",e);
        }
        try {
            Class[] params=new Class[1];
            params[0]=int.class;
            assert fieldValue != null;
            Method myMethod = fieldValue.getClass().getDeclaredMethod("newArray", params);
            try {
                myMethod.invoke(fieldValue,4);
            } catch (IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog("Exception",e);
            }
        } catch (NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception",e);
        }
    }

    /**
     * To test GetUsn() method
     */
    @Test
    public void testGetUsn(){
        int expected = 1;
        diagFmSignalQuality.setUsn(expected);
        int usn = diagFmSignalQuality.getUsn();
        Assert.assertEquals(expected, usn);
    }

    /**
     * To test SetBw() method
     */
    @Test
    public void testSetBw(){
        int expected = 1;
        diagFmSignalQuality.setBw(expected);
        int bw = diagFmSignalQuality.getBw();
        Assert.assertEquals(expected, bw);
    }

    /**
     * To test setFeedbackAgc() method
     */
    @Test
    public void testSetFeedbackAgc(){
        int expected = 1;
        diagFmSignalQuality.setFeadbackAgc(expected);
        int feedBackAgc = diagFmSignalQuality.getFeadbackAgc();
        Assert.assertEquals(expected, feedBackAgc);
    }

    /**
     * To test setIfKHz() method
     */
    @Test
    public void testSetIfKHz(){
        int expected = 1;
        diagFmSignalQuality.setIfKHz(expected);
        int ifKHz = diagFmSignalQuality.getIfKHz();
        Assert.assertEquals(expected, ifKHz);
    }

    /**
     * To test setInputAgc() method
     */
    @Test
    public void testSetInputAgc(){
        int expected = 1;
        diagFmSignalQuality.setInputAgc(expected);
        int inputAgc = diagFmSignalQuality.getInputAgc();
        Assert.assertEquals(expected, inputAgc);
    }

    /**
     * To test setLevel() method
     */
    @Test
    public void testSetLevel(){
        int expected = 1;
        diagFmSignalQuality.setLevel(expected);
        int level = diagFmSignalQuality.getLevel();
        Assert.assertEquals(expected, level);
    }

    /**
     * To test setMultiPath() method
     */
    @Test
    public void testSetMultiPath(){
        int expected = 1;
        diagFmSignalQuality.setMultipath(expected);
        int multiPath = diagFmSignalQuality.getMultipath();
        Assert.assertEquals(expected, multiPath);
    }

    /**
     * To test getTypeTuner() method
     */
    @Test
    public void testGetTypeTuner(){
        int expected = 1;
        diagFmSignalQuality.setTypeTuner(expected);
        int typeTuner = diagFmSignalQuality.getTypeTuner();
        Assert.assertEquals(expected, typeTuner);
    }

    /**
     * To test String builder
     */
    @Test
    public void testToString() throws Exception {
        mBw = parcel.readInt();
        mFeadbackAgc = parcel.readInt();
        mIfKHz = parcel.readInt();
        mInputAgc = parcel.readInt();
        mLevel = parcel.readInt();
        mMultipath = parcel.readInt();
        mTypeTuner = parcel.readInt();
        mUsn = parcel.readInt();

        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mBw : " + mBw);
        strBuffer.append(", mFeadbackAgc : " + mFeadbackAgc);
        strBuffer.append(", mIfKHz : " + mIfKHz);
        strBuffer.append(", mInputAgc : " + mInputAgc);
        strBuffer.append(", mLevel : " + mLevel);
        strBuffer.append(", mMultipath : " + mMultipath);
        strBuffer.append(", mTypeTuner : " + mTypeTuner);
        strBuffer.append(", mUsn : " + mUsn);

        String result = diagFmSignalQuality.toString();
        Assert.assertEquals(strBuffer.toString(), result);
    }

    /**
     * To test test describe Content
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = diagFmSignalQuality.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * To test test to write parcel method
     */
    @Test
    public void testWriteToParcel() throws Exception {
        diagFmSignalQuality.writeToParcel(parcel, 0);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mBw);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mFeadbackAgc);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mIfKHz);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mInputAgc);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mLevel);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mMultipath);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mTypeTuner);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mUsn);
    }
}

