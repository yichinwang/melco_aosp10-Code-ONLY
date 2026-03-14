/**
 * @file      DiagAntennaStatusTest.java
 * @brief     This class contains the Junit test case for DiagAntennaStatus.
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
 * @brief Junit Test class for DiagAntennaStatus.
 */
public class DiagAntennaStatusTest {

    /**
     * To create the instance of DiagAntennaStatus class
     */
    private DiagAntennaStatus diagAntennaStatus;

    /**
     * creating antenna object
     */
    private int mAntenna;

    /**
     * creating antenna status object
     */
    private int mAntennaStatus ;

    /**
     * creating PhantomSupplyCurrent object
     */
    private int mPhantomSupplyCurrent;

    /**
     * creating PhantomSupplyVoltage object
     */
    private int mPhantomSupplyVoltage;

    /**
     * To create the instance of parcel
     */
    @Mock
    Parcel parcel;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        diagAntennaStatus = new DiagAntennaStatus(parcel);
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test(){
        try {
            Field privateField = diagAntennaStatus.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(diagAntennaStatus);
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
            field = diagAntennaStatus.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(diagAntennaStatus);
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
     * To test getAntenna() method
     */
    @Test
    public void testGetAntenna(){
        int expected = 1;
        diagAntennaStatus.setmAntenna(expected);
        int antenna = diagAntennaStatus.getAntenna();
        Assert.assertEquals(expected, antenna);
    }

    /**
     * To test getAntennaStatus() method
     */
    @Test
    public void testGetAntennaStatus(){
        int expected = 1;
        diagAntennaStatus.setmAntennaStatus(expected);
        int antenna = diagAntennaStatus.getAntennaStatus();
        Assert.assertEquals(expected, antenna);
    }

    /**
     * To test getPhantomSupplyCurrent() method
     */
    @Test
    public void testGetPhantomSupplyCurrent(){
        int expected = 1;
        diagAntennaStatus.setmPhantomSupplyCurrent(expected);
        int antennaStatus = diagAntennaStatus.getPhantomSupplyCurrent();
        Assert.assertEquals(expected, antennaStatus);
    }

    /**
     * To test getPhantomSupplyVoltage() method
     */
    @Test
    public void testGetPhantomSupplyVoltage(){
        int expected = 1;
        diagAntennaStatus.setPhantomSupplyVoltage(expected);
        int phantomSupplyVoltage = diagAntennaStatus.getPhantomSupplyVoltage();
        Assert.assertEquals(expected, phantomSupplyVoltage);
    }

    /**
     * To test the string builder
     */
    @Test
    public void testToString() throws Exception {
         mAntenna = parcel.readInt();
         mAntennaStatus = parcel.readInt();
         mPhantomSupplyCurrent = parcel.readInt();
         mPhantomSupplyVoltage = parcel.readInt();

        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mAntenna : " + mAntenna);
        strBuffer.append(", mAntennaStatus : " + mAntennaStatus);
        strBuffer.append(", mPhantomSupplyCurrent : " + mPhantomSupplyCurrent);
        strBuffer.append(", mPhantomSupplyVoltage : " + mPhantomSupplyVoltage);

        String result = diagAntennaStatus.toString();
        Assert.assertEquals(strBuffer.toString(), result);
    }

    /**
     * To test Describe contents method
     * @throws Exception
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = diagAntennaStatus.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * To test write to parcel method
     * @throws Exception
     */
    @Test
    public void testWriteToParcel() throws Exception {
        diagAntennaStatus.writeToParcel(parcel, 0);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mAntenna);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mAntennaStatus);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mPhantomSupplyCurrent);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mPhantomSupplyVoltage);

    }
}

