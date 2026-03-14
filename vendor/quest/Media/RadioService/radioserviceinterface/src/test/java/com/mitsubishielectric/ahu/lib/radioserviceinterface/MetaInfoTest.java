/**
 * @file      MetaInfoTest.java
 * @brief     This class contains the Junit test case for MetaInfo.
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
 * @brief Junit Test class for MetaInfo.
 */
public class MetaInfoTest {

    /**
     * To create instance of parcel class
     */
    @Mock
    private Parcel parcel;

    /**
     * To create the instance of MetaInfo class
     */
    private MetaInfo metaInfo;

    /**
     * Member variable for keeping the title name.
     */
    private String mTitle;

    /**
     * Member variable for keeping the artist name.
     */
    private String mArtist;

    /**
     * Member variable for keeping the album name.
     */
    private String mAlbum;

    /**
     * Member variable for keeping station name.
     */
    private String mProgramName;

    /**
     * Member variable for keeping icon.
     */
    private String mIcon;

    /**
     * Member variable for keeping art.
     */
    private String mArt;

    /**
     * To create a mock instance of StationInfo class
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the composer name.
     */
    private String mComposer;

    /**
     * Member variable for keeping the conductor name.
     */
    private String mConductor;

    /**
     * Member variable for keeping the band name.
     */
    private String mBand;

    /**
     * Member variable for keeping the comment.
     */
    private String mComment;

    /**
     * Member variable for keeping the composition type.
     */
    private String mComposition;

    /**
     * Member variable for keeping the movement form.
     */
    private String mMovement;

    /**
     * Member variable for keeping the radio text.
     */
    private String mRadioText;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        metaInfo = new MetaInfo();
        mStationInfo = parcel.readParcelable(StationInfo.class.getClassLoader());
    }

    /**
     * To test instances of Parcelable class is generated
     */
    @Test
    public void creator_Test() {
        try {
            Field privateField = metaInfo.getClass().getDeclaredField("CREATOR");
            privateField.setAccessible(true);
            Object fieldValue = null;
            try {
                fieldValue = privateField.get(metaInfo);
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
            field = metaInfo.getClass().getDeclaredField("CREATOR");
        } catch (NoSuchFieldException e1) {
            TraceLog.exceptionLog("Exception",e1);
        }
        assert field != null;
        field.setAccessible(true);
        Object fieldValue = null;
        try {
            fieldValue = field.get(metaInfo);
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
     * To test GetTitle() method
     */
    @Test
    public void testGetTitle(){
        String expected = "abc";
        metaInfo.setTitle(expected);
        String title = metaInfo.getTitle();
        Assert.assertEquals(expected, title);
    }

    /**
     * To test GetAlbum() method
     */
    @Test
    public void testGetAlbum(){
        String expected = "abc";
        metaInfo.setAlbum(expected);
        String album = metaInfo.getAlbum();
        Assert.assertEquals(expected, album);
    }

    /**
     * To test GetArtist() method
     */
    @Test
    public void testGetArtist(){
        String expected = "abc";
        metaInfo.setArtist(expected);
        String artist = metaInfo.getArtist();
        Assert.assertEquals(expected, artist);
    }

    /**
     * To test GetBand() method
     */
    @Test
    public void testGetBand(){
        String expected = "abc";
        metaInfo.setBand(expected);
        String band = metaInfo.getBand();
        Assert.assertEquals(expected, band);
    }

    /**
     * To test GetComponent() method
     */
    @Test
    public void testGetComponent(){
        String expected = "abc";
        metaInfo.setComment(expected);
        String component = metaInfo.getComment();
        Assert.assertEquals(expected, component);
    }

    /**
     * To test GetComposer() method
     */
    @Test
    public void testGetComposer(){
        String expected = "abc";
        metaInfo.setComposer(expected);
        String composer = metaInfo.getComposer();
        Assert.assertEquals(expected, composer);
    }

    /**
     * To test GetComposition() method
     */
    @Test
    public void testGetComposition(){
        String expected = "abc";
        metaInfo.setComposition(expected);
        String composition = metaInfo.getComposition();
        Assert.assertEquals(expected, composition);
    }

    /**
     * To test GetConductor() method
     */
    @Test
    public void testGetConductor(){
        String expected = "abc";
        metaInfo.setConductor(expected);
        String conductor = metaInfo.getConductor();
        Assert.assertEquals(expected, conductor);
    }

    /**
     * To test GetIcon() method
     */
    @Test
    public void testGetIcon(){
        String expected = "abc";
        metaInfo.setIcon(expected);
        String icon = metaInfo.getIcon();
        Assert.assertEquals(expected, icon);
    }

    /**
     * To test GetMovement() method
     */
    @Test
    public void testGetMovement(){
        String expected = "abc";
        metaInfo.setMovement(expected);
        String movement = metaInfo.getMovement();
        Assert.assertEquals(expected, movement);
    }

    /**
     * To test GetProgramName() method
     */
    @Test
    public void testGetProgramName(){
        String expected = "abc";
        metaInfo.setProgramName(expected);
        String programName = metaInfo.getProgramName();
        Assert.assertEquals(expected, programName);
    }

    /**
     * To test GetRadioText() method
     */
    @Test
    public void testGetRadioText(){
        String expected = "abc";
        metaInfo.setRadioText(expected);
        String radioText = metaInfo.getRadioText();
        Assert.assertEquals(expected, radioText);
    }

    /**
     * To test GetStationInfo() method
     */
    @Test
    public void testGetStationInfo(){
        metaInfo.setStationInfo(mStationInfo);
        StationInfo stationInfo = metaInfo.getStationInfo();
        Assert.assertEquals(mStationInfo, stationInfo);
    }

    /**
     * To test String Builder method
     */
    @Test
    public void testToString() throws Exception {
        mTitle = parcel.readString();
        mArtist = parcel.readString();
        mAlbum = parcel.readString();
        mProgramName = parcel.readString();
        mArt = parcel.readString();
        mIcon = parcel.readString();
        mComposer = parcel.readString();
        mConductor = parcel.readString();
        mBand = parcel.readString();
        mComment = parcel.readString();
        mComposition = parcel.readString();
        mMovement = parcel.readString();
        mRadioText = parcel.readString();

        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mTitle : " + mTitle);
        strBuffer.append(", mArtist : " + mArtist);
        strBuffer.append(", mAlbum : " + mAlbum);
        strBuffer.append(", mComposer : " + mComposer);
        strBuffer.append(", mConductor : " + mConductor);
        strBuffer.append(", mBand : " + mBand);
        strBuffer.append(", mComment : " + mComment);
        strBuffer.append(", mComposition : " + mComposition);
        strBuffer.append(", mMovement : " + mMovement);
        strBuffer.append(", mProgramName : " + mProgramName);
        strBuffer.append(", mArt : " + mArt);
        strBuffer.append(", mIcon : " + mIcon);
        strBuffer.append(", mStationInfo : " + mStationInfo);
        strBuffer.append(", mRadioText : " + mRadioText);

        String result = metaInfo.toString();
        Assert.assertEquals(strBuffer.toString(), result);
    }

    /**
     * To test Describe Contents method
     * @throws Exception
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = metaInfo.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * To test Write to parcel method
     * @throws Exception
     */
    @Test
    public void testWriteToParcel() throws Exception {
        metaInfo.writeToParcel(parcel, 0);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mTitle);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mArtist);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mAlbum);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mProgramName);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mIcon);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mArt);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeParcelable(mStationInfo,0);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mComposer);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mConductor);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mBand);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mComment);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mComposition);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mMovement);
        Mockito.verify(parcel,Mockito.atLeastOnce()).writeString(mRadioText);
    }
}

