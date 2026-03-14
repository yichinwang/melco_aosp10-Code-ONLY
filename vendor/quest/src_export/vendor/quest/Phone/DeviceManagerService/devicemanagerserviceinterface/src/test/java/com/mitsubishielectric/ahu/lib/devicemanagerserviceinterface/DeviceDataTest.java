/**
 * @file        DeviceDataTest.java
 * @brief       This class is for JUNIT testcases of phone service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */
package com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface;

import android.os.Parcel;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;


/*
 * @brief This class is for JUNIT testcases of DeviceDataTest
 */
@RunWith(MockitoJUnitRunner.class)
public class DeviceDataTest {
    private DeviceData deviceData;

    private List<String> supportingProfiles;

    @Mock
    private Parcel dest;

    @Before
    public void setUp() {
        deviceData=new DeviceData("ADC","123",supportingProfiles);
    }

    @Test
    public void creator_Test(){
        try {
            Field privateField = deviceData.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(deviceData);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
            try {
                Class[] params=new Class[1];
                params[0]=Parcel.class;
                assert fieldValue != null;
                Method myMethod = fieldValue.getClass().getDeclaredMethod("createFromParcel", params);
                try {
                    myMethod.invoke(fieldValue,dest);
                } catch (IllegalAccessException | InvocationTargetException e) {
                    e.printStackTrace();
                }
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            }
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }

        Field field= null;
        try {
            field = deviceData.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            e1.printStackTrace();
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(deviceData);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        try {
            Class[] params=new Class[1];
            params[0]=int.class;
            assert fieldValue != null;
            Method myMethod = fieldValue.getClass().getDeclaredMethod("newArray", params);
            try {
                myMethod.invoke(fieldValue,4);
            } catch (IllegalAccessException | InvocationTargetException e) {
                e.printStackTrace();
            }
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }


    @Test
    public void describeContents_Test() {
        assertEquals(0,deviceData.describeContents());
    }

    @Test
    public void writeToParcel_Test() {
        deviceData.writeToParcel(dest,0);
        Mockito.verify(dest,Mockito.atLeastOnce()).writeString("ADC");
        Mockito.verify(dest,Mockito.atLeastOnce()).writeString("123");
    }

    @Test
    public void getDeviceName_Test() {
        String strDevName = deviceData.getDeviceName();
        assertNotNull(strDevName);
    }

    @Test
    public void getDeviceID_Test() {
        String stdDevId = deviceData.getDeviceId();
        assertNotNull(stdDevId);
    }

//    @Test
//    public void getSupportingProfiles_Test() {
//        List<String> profileList=deviceData.getSupportingProfiles();
//    }

}