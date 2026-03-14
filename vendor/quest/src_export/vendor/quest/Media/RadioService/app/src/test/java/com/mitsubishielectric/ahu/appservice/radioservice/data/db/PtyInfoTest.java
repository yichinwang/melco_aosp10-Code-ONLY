/**
 * @file      PtyInfoTest.java
 * @brief     This class contains the Junit test case for PtyInfo.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import android.database.sqlite.SQLiteDatabase;
import android.os.Parcel;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @brief Junit Test class for PtyInfo.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PtyInfo.class})
public class PtyInfoTest {

    /**
     * To create the Mock instance of Parcel class
     */
    @Mock
    private Parcel parcel;

    /**
     * To create the instance of PtyInfo class
     */
    private PtyInfo ptyInfo;

    /**
     * Variable to represent program type(pty) code.
     */
    private int mCode;

    /**
     * Variable to represent program type value.
     */
    private String mGenre;

    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        ptyInfo = new PtyInfo();
        mCode = parcel.readInt();
        mGenre = parcel.readString();
    }

    /**
     *  @brief To test instances of Parcelable class is generated
     */
    @Test
    public void test_creatorTest() {
        try {
            Field privateField = ptyInfo.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(ptyInfo);
            } catch (IllegalAccessException e) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
            }
            try {
                Class[] params = new Class[1];
                params[0] = Parcel.class;
                assert fieldValue != null;
                Method myMethod = fieldValue.getClass().getDeclaredMethod("createFromParcel", params);
                try {
                    myMethod.invoke(fieldValue, parcel);
                } catch (IllegalAccessException | InvocationTargetException e) {
                    TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
                }
            } catch (NoSuchMethodException e) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
            }
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        Field field = null;
        try {
            field = ptyInfo.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            e1.printStackTrace();
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(ptyInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Class[] params = new Class[1];
            params[0] = int.class;
            assert fieldValue != null;
            Method myMethod = fieldValue.getClass().getDeclaredMethod("newArray", params);
            try {
                myMethod.invoke(fieldValue, 4);
            } catch (IllegalAccessException | InvocationTargetException e) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
            }
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     *  @brief To test GetCode() method
     */
    @Test
    public void test_getCode(){
        int expected = 1;
        ptyInfo.setCode(expected);
        int code = ptyInfo.getCode();
        Assert.assertEquals(expected, code);
    }

    /**
     *  @brief To test GetGenre() method
     */
    @Test
    public void test_getGenre(){
        String  expected = "abc";
        ptyInfo.setGenre(expected);
        String genre = ptyInfo.getGenre();
        Assert.assertEquals(expected, genre);
    }

    /**
     *  @brief To test Describe contents method
     */
    @Test
    public void test_describeContents() {
        int result = ptyInfo.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     *  @brief To test write to parcel method
     */
    @Test
    public void test_writeToParcel() {
        ptyInfo.writeToParcel(parcel, 0);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mCode);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mGenre);
    }
}

