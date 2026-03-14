/**
 * @file      PresetInfoTest.java
 * @brief     This class contains the Junit test case for PresetInfo.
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
 * @brief Junit Test class for PresetInfo.
 */
public class PresetInfoTest {

    /**
     * To create a Mock instance of StationIdInfo class
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * To create a Mock instance of Parcel class
     */
    @Mock
    private Parcel parcel;

    /**
     * To create instance of PresetInfo class
     */
    private PresetInfo presetInfo;

    /**
     * Member variable for keeping the preset index
     */
    private int mPresetIndex;

    /**
     * Member variable for keeping the band name
     */
    private int mBand;

    /**
     * Member variable for keeping the frequency
     */
    private int mFrequency;

    /**
     * Member variable for keeping the icon
     */
    private String mIcon;

    /**
     * Member variable for keeping the station name
     */
    private String mStationName;

    /**
     * Member variable for keeping the genre name
     */
    private String mGenreName;

    /**
     * Member variable for keeping the station short name
     */
    private String mStationShortName;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        presetInfo = new PresetInfo();
        mStationIdInfo =  parcel.readParcelable(StationIdInfo.class.getClassLoader());
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test() {
        try {
            Field privateField = presetInfo.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(presetInfo);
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
            field = presetInfo.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(presetInfo);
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
     * To test StringBuilder
     * @throws Exception
     */
    @Test
    public void testToString() throws Exception {
        mPresetIndex = parcel.readInt();
        mBand = parcel.readInt();
        mFrequency = parcel.readInt();
        mIcon = parcel.readString();
        mStationName = parcel.readString();
        mGenreName = parcel.readString();
        mStationShortName = parcel.readString();

        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mPresetIndex : " + mPresetIndex);
        strBuffer.append(", mBand : " + mBand );
        strBuffer.append(", mFrequency : " +  mFrequency);
        strBuffer.append(", mIcon : " + mIcon);
        strBuffer.append(", mStationName : " + mStationName);
        strBuffer.append(", mGenreName : " + mGenreName);
        strBuffer.append(", mStationShortName : " + mStationShortName);
        String result = presetInfo.toString();
        Assert.assertEquals(strBuffer.toString(), result);
    }

    /**
     * To test GetBand
     */
    @Test
    public void testGetBand(){
        int expected = 1;
        presetInfo.setBand(expected);
        int band = presetInfo.getBand();
        Assert.assertEquals(expected, band);
    }

    /**
     * To test GetFrequency
     */
    @Test
    public void testGetFrequency(){
        int expected = 1;
        presetInfo.setFrequency(expected);
        int frequency = presetInfo.getFrequency();
        Assert.assertEquals(expected, frequency);
    }

    /**
     * To test GetGenreName
     */
    @Test
    public void testGetGenreName(){
        String expected = "abc";
        presetInfo.setGenreName(expected);
        String radioText = presetInfo.getGenreName();
        Assert.assertEquals(expected, radioText);
    }

    /**
     * To test GetIcon
     */
    @Test
    public void testGetIcon(){
        String expected = "abc";
        presetInfo.setIcon(expected);
        String icon = presetInfo.getIcon();
        Assert.assertEquals(expected, icon);
    }

    /**
     * To test GetId
     */
    @Test
    public void testGetId(){
        presetInfo.setId(mStationIdInfo);
        StationIdInfo id = presetInfo.getId();
        Assert.assertEquals(mStationIdInfo, id);
    }

    /**
     * To test GetIndex
     */
    @Test
    public void testGetIndex(){
        int expected = 1;
        presetInfo.setPresetIndex(expected);
        int index = presetInfo.getPresetIndex();
        Assert.assertEquals(expected, index);
    }

    /**
     * To test GetStationName
     */
    @Test
    public void testGetStationName(){
        String expected = "abc";
        presetInfo.setStationName(expected);
        String stationName = presetInfo.getStationName();
        Assert.assertEquals(expected, stationName);
    }

    /**
     * To test Describe Contents
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = presetInfo.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * To test GetStationShortName
     */
    @Test
    public void testGetStationShortName(){
        String expected = "abc";
        presetInfo.setStationShortName(expected);
        String stationShortName = presetInfo.getStationShortName();
        Assert.assertEquals(expected, stationShortName);
    }

    /**
     * To test write to parcel method
     */
    @Test
    public void testWriteToParcel() throws Exception {
        presetInfo.writeToParcel(parcel, 0);

        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mPresetIndex);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mBand);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mFrequency);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mIcon);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mStationName);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mStationShortName);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeParcelable(mStationIdInfo,0);
    }
}
