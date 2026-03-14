/**
 * @file      DeviceReadDataTest.java
 * @brief     This class contains the Junit test case for DeviceReadData.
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
 * @brief Junit Test class for DeviceReadData.
 */
public class DeviceReadDataTest {

    /**
     * To create the instance of DeviceReadData class
     */
    private DeviceReadData deviceReadData;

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
        deviceReadData = new DeviceReadData();
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test(){
        try {
            Field privateField = deviceReadData.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(deviceReadData);
            } catch (IllegalAccessException e) {
                TraceLog.exceptionLog("Exception",e);
            }
            try {
                Class[] params=new Class[1];
                params[0]=Parcel.class;
                assert fieldValue != null;
                Method myMethod = fieldValue.getClass().getDeclaredMethod("createFromParcel", params);
                try {
                    myMethod.invoke(fieldValue,parcelable);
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
            field = deviceReadData.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(deviceReadData);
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
     * To test setReadData
     * @throws NoSuchFieldException
     */
    @Test
    public void testSetReadData() throws NoSuchFieldException {
        final String test = "data";
        deviceReadData.setReadData(test);
        Assert.assertEquals(deviceReadData.getReadData(), test);
    }

    /**
     * To test getReadData()
     */
    @Test
    public void testGetReadData(){
        String expected = "readData";
        deviceReadData.setReadData(expected);
        String readData = deviceReadData.getReadData();
        Assert.assertEquals(expected, readData);
    }

    /**
     * To test setResult
     * @throws NoSuchFieldException
     */
    @Test
    public void testSetResult() throws NoSuchFieldException {
        final int test = 7;
        deviceReadData.setResult(test);
        Assert.assertEquals(deviceReadData.getResult(), test);
    }

    /**
     * To test getResult()
     */
    @Test
    public void testGetResult(){
        int expected = 1;
        deviceReadData.setResult(expected);
        int result = deviceReadData.getResult();
        Assert.assertEquals(expected, result);
    }

    /**
     * To test setLength()
     * @throws NoSuchFieldException
     */
    @Test
    public void testSetLength() throws NoSuchFieldException {
        final int test = 7;
        deviceReadData.setLength(test);
        Assert.assertEquals(deviceReadData.getLength(), test);
    }

    /**
     * To test getLength()
     */
    @Test
    public void testGetLength(){
        int expected = 9;
        deviceReadData.setLength(expected);
        int result = deviceReadData.getLength();
        Assert.assertEquals(expected, result);
    }

    /**
     * To test describe contents method
     * @throws Exception
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = deviceReadData.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * To test writ to parcel method
     * @throws Exception
     */
    @Test
    public void testWriteToParcel() throws Exception {
        deviceReadData.writeToParcel(parcelable, 0);
    }
}

