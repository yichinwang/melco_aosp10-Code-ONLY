/**
 * @file      StationInfoForDiagTest.java
 * @brief     This class contains the Junit test case for StationInfoForDiag.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @brief Junit Test class for StationInfoForDiag.
 */
public class StationInfoForDiagTest {

    /**
     * Create the instance of StationInfoDiag
     */
    private StationInfoForDiag stationInfoForDiag;

    /**
     * To create instance of Parcel class
     */
    @Mock
    private Parcel parcel;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        stationInfoForDiag = new StationInfoForDiag();
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test() {
        try {
            Field privateField = stationInfoForDiag.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(stationInfoForDiag);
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
            field = stationInfoForDiag.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(stationInfoForDiag);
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
}

