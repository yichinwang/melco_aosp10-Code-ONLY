/**
 * @file      PresetListTest.java
 * @brief     This class contains the Junit test case for PresetList.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import android.os.Parcel;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.verify;

/**
 * @brief Junit Test class for PresetListTest.
 */
@RunWith(org.mockito.junit.MockitoJUnitRunner.class)

public class PresetListTest {

    /**
     * Create an instance of LastModeInfo
     */
    private PresetList mPresetList;

    /**
     * Create a mock instance of Parcel
     */
    @Mock
    private Parcel parcel;

    /**
     * Variable to represent radio band.
     */
    private int mBand;

    /**
     * Variable to represent radio frequency.
     */
    private int mFrequency;

    /**
     * Variable to represent radio preset index. This is the primary key.
     */
    private int mPresetIndex;

    /**
     * Member variable for keeping the object of StationIdInfo.
     */
    private StationIdInfo mStationIdInfo;

    /**
     * Variable to represent station icon.
     */
    private String mIcon;

    /**
     * Variable to represent station name.
     */
    private String mStationName;

    /**
     * Variable to represent Genre name.
     */
    private String mGenreName;

    /**
     * Variable to represent station short name.
     */
    private String mStationShortName;

    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mPresetList = new PresetList();
        mPresetIndex = parcel.readInt();
        mBand = parcel.readInt();
        mFrequency = parcel.readInt();
        mIcon = parcel.readString();
        mStationName = parcel.readString();
        mGenreName = parcel.readString();
        mStationShortName = parcel.readString();
        mStationIdInfo =  parcel.readParcelable(StationIdInfo.class.getClassLoader());
    }

    /**
     * @brief  To test string builder
     * @throws Exception
     */
    @Test
    public void test_ToString() throws Exception {
        String strBuffer=("PresetList{"
                + "mBand=" + mBand
                + ", mFrequency=" + mFrequency
                + ", mPresetIndex=" + mPresetIndex
                + ", mSourceType=" + "0"
                + ", mChannelContent=" + "null"
                + ", mStationIdInfo=" + mStationIdInfo
                + ", mStationInfo=" + null
                + ", mIcon='" + mIcon
                + ", mStationName='" + mStationName
                + ", mGenreName='" + mGenreName
                + ", mBroadcastId='" + 0 + "'"
                + ", mStationShortName=" + mStationShortName
                +'}');


        String result = mPresetList.toString();
        Assert.assertTrue(strBuffer.contentEquals(result));
    }

    /**
     * @brief To test getIndex() method
     */
    @Test
    public void test_GetIndex(){
        mPresetList.setId(mStationIdInfo);
        StationIdInfo index = mPresetList.getId();
        Assert.assertEquals(mStationIdInfo, index);
    }

    /**
     * @brief To test instances of Parcelable class is generated
     */
    @Test
    public void test_creatorTest() {
        try {
            Field privateField = mPresetList.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(mPresetList);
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
            field = mPresetList.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            e1.printStackTrace();
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(mPresetList);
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
     * @brief Method to test get band function for first index in boundary
     */
    @Test
    public void test_getBandFirstIndex() {
        PresetList presetList = new PresetList();
        int firstBandType = RadioConstants.Band.BAND_OFF;
        presetList.setBand(firstBandType);
        assertEquals(firstBandType, presetList.getBand());
    }

    /**
     * @brief Method to test get band function for last index in boundary
     */
    @Test
    public void test_getBandLastIndex() {
        PresetList presetList = new PresetList();
        int lastBandType = RadioConstants.Band.BAND_DAB;
        presetList.setBand(lastBandType);
        assertEquals(lastBandType, presetList.getBand());
    }

    /**
     * @brief Method to test get band function with invalid value
     */
    @Test
    public void test_getBandInvalid() {
        PresetList presetList = new PresetList();
        presetList.setBand(RadioConstants.INVALID_VALUE);
        assertEquals(RadioConstants.INVALID_VALUE, presetList.getBand());
    }

    /**
     * @brief Method to test get frequency function for start frequency of AM
     */
    @Test
    public void test_getFrequencyStartFrequencyAM() {
        PresetList presetList = new PresetList();
        int startFrequency_AM = RadioConstants.AM_LOWER_FREQUENCY;
        presetList.setFrequency(startFrequency_AM);
        assertEquals(startFrequency_AM, presetList.getFrequency());
    }

    /**
     * @brief Method to test get frequency function for start frequency of FM
     */
    @Test
    public void test_getFrequencyStartFrequencyFM() {
        PresetList presetList = new PresetList();
        int startFrequency_FM = RadioConstants.FM_LOWER_FREQUENCY;
        presetList.setFrequency(startFrequency_FM);
        assertEquals(startFrequency_FM, presetList.getFrequency());
    }

    /**
     * @brief Method to test get frequency function for end frequency of AM
     */
    @Test
    public void test_getFrequencyEndFrequencyAM() {
        PresetList presetList = new PresetList();
        int endFrequency_AM = RadioConstants.AM_UPPER_FREQUENCY;
        presetList.setFrequency(endFrequency_AM);
        assertEquals(endFrequency_AM, presetList.getFrequency());
    }

    /**
     * @brief Method to test get frequency function for end frequency of FM
     */
    @Test
    public void test_getFrequencyEndFrequencyFM() {
        PresetList presetList = new PresetList();
        int endFrequency_FM = RadioConstants.FM_UPPER_FREQUENCY;
        presetList.setFrequency(endFrequency_FM);
        assertEquals(endFrequency_FM, presetList.getFrequency());
    }

    /**
     * @brief Method to test get frequency function with invalid value
     */
    @Test
    public void test_getFrequencyInvalid() {
        PresetList presetList = new PresetList();
        presetList.setFrequency(RadioConstants.INVALID_VALUE);
        assertEquals(RadioConstants.INVALID_VALUE, presetList.getFrequency());
    }

    /**
     * @brief Method to test get preset index function
     */
    @Test
    public void test_getPresetIndex() {
        PresetList presetList = new PresetList();
        int presetIndex = 10;
        presetList.setPresetIndex(presetIndex);
        assertEquals(presetIndex, presetList.getPresetIndex());
    }

    /**
     * @brief Method to test get preset index function for start index
     */
    @Test
    public void test_getPresetIndexStartIndex() {
        PresetList presetList = new PresetList();
        int presetIndex = 1;
        presetList.setPresetIndex(presetIndex);
        assertEquals(presetIndex, presetList.getPresetIndex());
    }

    /**
     * @brief To test Describe content method
     */
    @Test
    public void test_describeContents() throws Exception {
        int result = mPresetList.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test get preset index function for end index
     */
    @Test
    public void test_getPresetIndexLast() {
        PresetList presetList = new PresetList();
        int presetIndex = 24;
        presetList.setPresetIndex(presetIndex);
        assertEquals(presetIndex, presetList.getPresetIndex());
    }

    /**
     * @brief Method to test get preset index function with invalid value
     */
    @Test
    public void test_getPresetIndexInvalid() {
        PresetList presetList = new PresetList();
        presetList.setPresetIndex(RadioConstants.INVALID_VALUE);
        assertEquals(RadioConstants.INVALID_VALUE, presetList.getPresetIndex());
    }

    /**
     * @brief Method to test get station name
     */
    @Test
    public void test_getStationName() {
        PresetList presetList = new PresetList();
        presetList.setStationName("Radio Mango");
        assertEquals("Radio Mango", presetList.getStationName());
    }

    /**
     * @brief Method to test get station name when empty
     */
    @Test
    public void test_getStationNameEmpty() {
        PresetList presetList = new PresetList();
        String stationName = " ";
        presetList.setStationName(stationName);
        assertEquals(stationName, presetList.getStationName());
    }

    /**
     * @brief Method to test get genre name
     */
    @Test
    public void test_getGenreName() {
        PresetList presetList = new PresetList();
        String genre = "FM";
        presetList.setGenreName(genre);
        assertEquals(genre, presetList.getGenreName());
    }

    /**
     * @brief Method to test get station short name
     */
    @Test
    public void test_getStationShortName() {
        PresetList presetList = new PresetList();
        presetList.setStationShortName("R Mango");
        assertEquals("R Mango", presetList.getStationShortName());
    }

    /**
     * @brief Method to test get station short name when empty
     */
    @Test
    public void test_getStationShortNameEmpty() {
        PresetList presetList = new PresetList();
        String stationShortName = " ";
        presetList.setStationShortName(stationShortName);
        assertEquals(stationShortName, presetList.getStationShortName());
    }

    /**
     * @brief Method to test get genre name when empty
     */
    @Test
    public void test_getGenreNameEmpty() {
        PresetList presetList = new PresetList();
        String genre = " ";
        presetList.setGenreName(genre);
        assertEquals(genre, presetList.getGenreName());
    }

    /**
     * @brief Method to test get icon
     */
    @Test
    public void test_getIcon() {
        PresetList presetList = new PresetList();
        presetList.setIcon("Icon name");
        assertEquals("Icon name", presetList.getIcon());
    }

    /**
     * @brief Method to test get icon when empty
     */
    @Test
    public void test_getIconEmpty() {
        PresetList presetList = new PresetList();
        String iconName = " ";
        presetList.setIcon(iconName);
        assertEquals(iconName, presetList.getIcon());
    }

    /**
     * @brief Method to test setBand() for first index
     */
    @Test
    public void test_setBandFirstIndex() {
        int firstIndex = RadioConstants.Band.BAND_OFF;
        PresetList presetList = new PresetList();
        presetList.setBand(firstIndex);
        assertEquals(firstIndex, presetList.getBand());
    }

    /**
     * @brief Method to test setBand() for last index
     */
    @Test
    public void test_setBandLastIndex() {
        int lastIndex = RadioConstants.Band.BAND_AM;
        PresetList presetList = new PresetList();
        presetList.setBand(lastIndex);
        assertEquals(lastIndex, presetList.getBand());
    }

    /**
     * @brief Method to test setBand() for invalid value
     */
    @Test
    public void test_setBandInvalid() {
        PresetList presetList = new PresetList();
        presetList.setBand(RadioConstants.INVALID_VALUE);
        assertEquals(RadioConstants.INVALID_VALUE, presetList.getBand());
    }

    /**
     * @brief Method to test setFrequency() for start frequency of AM
     */
    @Test
    public void test_setFrequencyStartFrequencyAM() {
        int startFrequency_AM = RadioConstants.AM_LOWER_FREQUENCY;
        PresetList presetList = new PresetList();
        presetList.setFrequency(startFrequency_AM);
        assertEquals(startFrequency_AM, presetList.getFrequency());
    }

    /**
     * @brief Method to test setFrequency() for start frequency of FM
     */
    @Test
    public void test_setFrequencyStartFrequencyFM() {
        int startFrequency_FM = RadioConstants.FM_LOWER_FREQUENCY;
        PresetList presetList = new PresetList();
        presetList.setFrequency(startFrequency_FM);
        assertEquals(startFrequency_FM, presetList.getFrequency());
    }

    /**
     * @brief Method to test setFrequency() for end frequency of AM
     */
    @Test
    public void test_setFrequencyEndFrequencyAM() {
        int endFrequency_AM = RadioConstants.AM_UPPER_FREQUENCY;
        PresetList presetList = new PresetList();
        presetList.setFrequency(endFrequency_AM);
        assertEquals(endFrequency_AM, presetList.getFrequency());
    }

    /**
     * @brief Method to test setFrequency() for end frequency of FM
     */
    @Test
    public void test_setFrequencyEndFrequencyFM() {
        int endFrequency_FM = RadioConstants.FM_UPPER_FREQUENCY;
        PresetList presetList = new PresetList();
        presetList.setFrequency(RadioConstants.FM_UPPER_FREQUENCY);
        assertEquals(RadioConstants.FM_UPPER_FREQUENCY, presetList.getFrequency());
    }

    /**
     * @brief Method to test setFrequency() for invalid frequency value
     */
    @Test
    public void test_setFrequencyInvalid() {
        PresetList presetList = new PresetList();
        presetList.setFrequency(RadioConstants.INVALID_VALUE);
        assertEquals(RadioConstants.INVALID_VALUE, presetList.getFrequency());
    }

    /**
     * @brief Method to test setPresetIndex() for start index
     */
    @Test
    public void test_setPresetIndexStartIndex() {
        int startPresetIndex = 1;
        PresetList presetList = new PresetList();
        presetList.setPresetIndex(startPresetIndex);
        assertEquals(startPresetIndex, presetList.getPresetIndex());
    }

    /**
     * @brief Method to test setPresetIndex() for last index
     */
    @Test
    public void test_setPresetIndexLastIndex() {
        int lastPresetIndex = 24;
        PresetList presetList = new PresetList();
        presetList.setPresetIndex(lastPresetIndex);
        assertEquals(lastPresetIndex, presetList.getPresetIndex());
    }

    /**
     * @brief Method to test setPresetIndex()
     */
    @Test
    public void test_setPresetIndex() {
        int presetIndex = 11;
        PresetList presetList = new PresetList();
        presetList.setPresetIndex(presetIndex);
        assertEquals(presetIndex, presetList.getPresetIndex());
    }

    /**
     * @brief Method to test setPresetIndex() with invalid index
     */
    @Test
    public void test_setPresetIndexInvalid() {
        PresetList presetList = new PresetList();
        presetList.setPresetIndex(RadioConstants.INVALID_VALUE);
        assertEquals(RadioConstants.INVALID_VALUE, presetList.getPresetIndex());
    }

    /**
     * @brief Method to test setStationName()
     */
    @Test
    public void test_setStationName() {
        PresetList presetList = new PresetList();
        presetList.setStationName("Radio Mango");
        assertEquals("Radio Mango", presetList.getStationName());
    }

    /**
     * @brief Method to test setStationName() when empty
     */
    @Test
    public void test_setStationNameEmpty() {
        String stationName = " ";
        PresetList presetList = new PresetList();
        presetList.setStationName(stationName);
        assertEquals(stationName, presetList.getStationName());
    }

    /**
     * @brief Method to test setGenreName()
     */
    @Test
    public void test_setGenreName() {
        PresetList presetList = new PresetList();
        presetList.setGenreName("AM");
        assertEquals("AM", presetList.getGenreName());
    }

    /**
     * @brief Method to test setStationShortName()
     */
    @Test
    public void test_setStationShortName() {
        PresetList presetList = new PresetList();
        presetList.setStationShortName("Radio Mango");
        assertEquals("Radio Mango", presetList.getStationShortName());
    }

    /**
     * @brief Method to test setStationShortName() when empty
     */
    @Test
    public void test_setStationShortNameEmpty() {
        String stationShortName = " ";
        PresetList presetList = new PresetList();
        presetList.setStationShortName(stationShortName);
        assertEquals(stationShortName, presetList.getStationShortName());
    }

    /**
     * @brief Method to test setGenreName() when empty
     */
    @Test
    public void test_setGenreNameEmpty() {
        String genre = " ";
        PresetList presetList = new PresetList();
        presetList.setGenreName(genre);
        assertEquals(genre, presetList.getGenreName());
    }

    /**
     * @brief Method to test setGenreName()
     */
    @Test
    public void test_setIcon() {
        String iconName = "icon name";
        PresetList presetList = new PresetList();
        presetList.setIcon(iconName);
        assertEquals(iconName, presetList.getIcon());
    }

    /**
     * @brief Method to test setGenreName() when empty
     */
    @Test
    public void test_setIconEmpty() {
        String iconName = " ";
        PresetList presetList = new PresetList();
        presetList.setIcon(iconName);
        assertEquals(iconName, presetList.getIcon());
    }

    /**
     * To test write to parcel method
     */
    @Test
    public void test_WriteToParcel() throws Exception {
        mPresetList.writeToParcel(parcel, 0);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mPresetIndex);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mBand);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeInt(mFrequency);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mIcon);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mStationName);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mGenreName);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mStationShortName);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeParcelable(mStationIdInfo,0);
    }
}
