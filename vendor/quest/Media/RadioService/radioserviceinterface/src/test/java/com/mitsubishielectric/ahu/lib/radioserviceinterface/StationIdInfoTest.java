/**
 * @file      StationIdInfoTest.java
 * @brief     This class contains the Junit test case for StationIdInfo.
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
 * @brief Junit Test class for StationIdInfo.
 */
public class StationIdInfoTest {

    /**
     * To create instance of stationIdInfo
     */
    private StationIdInfo stationIdInfo;

    /**
     * To create instance of parcel class
     */
    @Mock
    private Parcel parcel;

    /**
     * Member variable for keeping the band mode.
     */
    private  int mBand;

    /**
     * Member variable for keeping the logical id.
     */
    private long mLogicalId;

    /**
     * Member variable for keeping the logical id type.
     */
    private int  mLogicalIdType;

    /**
     * Member variable for keeping the physical id.
     */
    private long mPhysicalId;

    /**
     * Member variable for keeping the physical id type.
     */
    private int mPhysicalIdType;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        stationIdInfo = new StationIdInfo();
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test() {
        try {
            Field privateField = stationIdInfo.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(stationIdInfo);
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
            field = stationIdInfo.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(stationIdInfo);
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
     * To test GetBand
     */
    @Test
    public void testGetBand(){
        int expected = 1;
        stationIdInfo.setBand(expected);
        int band = stationIdInfo.getBand();
        Assert.assertEquals(expected, band);
    }

    /**
     * To test GetLogicalId
     */
    @Test
    public void testGetLogicalId(){
        long expected = 1L;
        stationIdInfo.setLogicalid(expected);
        long logicalId = stationIdInfo.getLogicalid();
        Assert.assertEquals(expected, logicalId);
    }

    /**
     * To test GetLogicalIdType
     */
    @Test
    public void testGetLogicalIdType(){
        int expected = 1;
        stationIdInfo.setLogicalidtype(expected);
        int logicalidtype = stationIdInfo.getLogicalidtype();
        Assert.assertEquals(expected, logicalidtype);
    }

    /**
     * To test GetPhysicalId
     */
    @Test
    public void testGetPhysicalId(){
        long expected = 1L;
        stationIdInfo.setPhysicalid(expected);
        long physicalid = stationIdInfo.getPhysicalid();
        Assert.assertEquals(expected, physicalid);
    }

    /**
     * To test GetPhysicalType
     */
    @Test
    public void testGetPhysicalType(){
        int expected = 1;
        stationIdInfo.setPhysicalidtype(expected);
        int physicaltype = stationIdInfo.getPhysicalidtype();
        Assert.assertEquals(expected, physicaltype);
    }

    /**
     * To test String Builder
     */
    @Test
    public void testToString() throws Exception {
        final StringBuilder strBuffer = new StringBuilder();

        mBand = parcel.readInt();
        mLogicalId = parcel.readLong();
        mLogicalIdType = parcel.readInt();
        mPhysicalId = parcel.readLong();
        mPhysicalIdType = parcel.readInt();

        strBuffer.append(", mBand : " +  mBand);
        strBuffer.append(", mLogicalId : " + mLogicalId);
        strBuffer.append(", mLogicalIdType : " + mLogicalIdType );
        strBuffer.append(", mPhysicalId : " + mPhysicalId);
        strBuffer.append(", mPhysicalIdType : " + mPhysicalIdType);
        String result = stationIdInfo.toString();
        Assert.assertEquals(strBuffer.toString(), result);

    }

    /**
     * Test Describe contents method
     * @throws Exception
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = stationIdInfo.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * Test write to parcel
     * @throws Exception
     */
    @Test
    public void testWriteToParcel() throws Exception {
        stationIdInfo.writeToParcel(parcel, 0);

        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mBand);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeLong(mLogicalId);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mLogicalIdType);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeLong(mPhysicalId);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeLong(mPhysicalIdType);
    }
}

