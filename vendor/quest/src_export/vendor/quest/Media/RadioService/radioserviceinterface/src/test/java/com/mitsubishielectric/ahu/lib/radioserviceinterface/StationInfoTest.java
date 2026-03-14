/**
 * @file      StationInfoTest.java
 * @brief     This class contains the Junit test case for StationInfo.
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
 * @brief Junit Test class for StationInfo.
 */
public class StationInfoTest {

    /**
     * To create a mock instance of StationIdInfo class
     */
    @Mock
    private StationIdInfo mId;

    /**
     * To create the instance of StationInfo class
     */
    private StationInfo stationInfo;

    @Mock
    private Parcel parcel;

    /**
     * Member variable for keeping the band mode
     */
    private int mBandMode;

    /**
     * Member variable for keeping the frequency
     */
    private int mFrequency;

    /**
     * Member variable for keeping the station name.
     */
    private String mStationName;

    /**
     * Member variable for keeping the short station name.
     */
    private String mStationShortName;

    /**
     * Member variable for keeping the genre name
     */
    private String mGenreName;

    /**
     * Member variable for keeping the signal strength
     */
    private int mSignalStrength;

    /**
     * Member variable for keeping information about traffic program.
     */
    private boolean mTp;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        stationInfo = new StationInfo();
        mId = parcel.readParcelable(StationIdInfo.class.getClassLoader());
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test() {
        try {
            Field privateField = stationInfo.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(stationInfo);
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
            field = stationInfo.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(stationInfo);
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
        mBandMode = parcel.readInt();
        mFrequency = parcel.readInt();
        mStationName = parcel.readString();
        mStationShortName = parcel.readString();
        mGenreName = parcel.readString();
        mId = parcel.readParcelable(StationIdInfo.class.getClassLoader());
        mSignalStrength = parcel.readInt();
        mTp = parcel.readInt() == 1;

        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mBandMode : " + mBandMode);
        strBuffer.append(", mFrequency : " + mFrequency);
        strBuffer.append(", mStationName : " + mStationName);
        strBuffer.append(", mStationShortName : " +mStationShortName);
        strBuffer.append(", mGenreName : " +mGenreName);
        strBuffer.append(", mId : " + mId);
        strBuffer.append(", mSignalStrength : " + mSignalStrength);
        strBuffer.append(", mTp : " + mTp);

        String result = stationInfo.toString();
        Assert.assertEquals(strBuffer.toString(), result);
    }

    /**
     * To test GetBandMode
     */
    @Test
    public void testGetBandMode(){
        int expected = 1;
        stationInfo.setBandMode(expected);
        int bandMode = stationInfo.getBandMode();
        Assert.assertEquals(expected, bandMode);
    }

    /**
     * To test GetFrequency
     */
    @Test
    public void testGetFrequency(){
        int expected = 1;
        stationInfo.setFrequency(expected);
        int frequency = stationInfo.getFrequency();
        Assert.assertEquals(expected, frequency);
    }

    /**
     * To test GetGenreName
     */
    @Test
    public void testGetGenreName(){
        String expected = "abc";
        stationInfo.setGenreName(expected);
        String genreName = stationInfo.getGenreName();
        Assert.assertEquals(expected, genreName);
    }

    /**
     * To test GetId
     */
    @Test
    public void testGetId(){
        stationInfo.setId(mId);
        StationIdInfo id = stationInfo.getId();
        Assert.assertEquals(mId, id);
    }

    /**
     * To test GetSignalStrength
     */
    @Test
    public void testGetSignalStrength(){
        int expected = 1;
        stationInfo.setSignalStrength(expected);
        int signalStrength = stationInfo.getSignalStrength();
        Assert.assertEquals(expected, signalStrength);
    }

    /**
     * To test GetStationName
     */
    @Test
    public void testGetStationName(){
        String expected = "abc";
        stationInfo.setStationName(expected);
        String stationName = stationInfo.getStationName();
        Assert.assertEquals(expected, stationName);
    }

    /**
     * To test GetStationShortName
     */
    @Test
    public void testGetStationShortName(){
        String expected = "abc";
        stationInfo.setStationShortName(expected);
        String stationShortName = stationInfo.getStationShortName();
        Assert.assertEquals(expected, stationShortName);
    }

    /**
     * To test Description contents
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = stationInfo.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * To Test write to parse
     * @throws Exception
     */
    @Test
    public void testWriteToParcel() throws Exception {
        stationInfo.writeToParcel(parcel, 0);

        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mBandMode);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mFrequency);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mStationName);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mStationShortName);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mGenreName);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeParcelable(mId,0);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mSignalStrength);
    }
}
