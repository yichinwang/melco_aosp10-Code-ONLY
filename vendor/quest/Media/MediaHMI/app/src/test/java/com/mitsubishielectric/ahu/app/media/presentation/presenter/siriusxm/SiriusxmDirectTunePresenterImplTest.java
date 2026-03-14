/**
 * @file        SiriusxmDirectTunePresenterImplTest.java
 * @brief       This file contains test implementation of SiriusxmDirectTunePresenterImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhijith
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmDirectTuneModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmDirectTuneView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(MockitoJUnitRunner.Silent.class)
@PrepareForTest({SiriusxmDirectTunePresenterImplTest.class, LogUtility.class})
public class SiriusxmDirectTunePresenterImplTest {

    /**
     * Variable to store object of IsirusxmDirectTuneView.
     */
    @Mock
    private ISiriusxmDirectTuneView mSiriusxmDirectTuneView;

    /**
     * Variable to store mock object of SiriusxmDirectTuneModelImpl.
     */
    @Mock
    private ISiriusxmDirectTuneModel mSiriusxmDirectTuneModel;

    /**
     * Variable to store object of selected ChannelInfo.
     */
    @Mock
    private ChannelInfo mSelectedChannelInfo;

    /**
     * Variable to store object of now playing ChannelInfo.
     */
    @Mock
    private ChannelInfo mNowPlayChannelInfo;

    /**
     * Variable to store mock object of mSiriusxmDirectTunePresenterImpl.
     */
    @InjectMocks
    private SiriusxmDirectTunePresenterImpl mSiriusxmDirectTunePresenterImpl;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test the onChannelSeekClick().
     */
    @Test
    public void test_onChannelSeekClick() {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L,
                "channelName", "channelDescription", true);
        channelInfo.setIsSubscribed(true);
        when(mSiriusxmDirectTuneModel.getMetaDataByChannelNumber(anyLong()))
                .thenReturn(new MetaData("trackName", "artistName"));
        when(mSiriusxmDirectTuneModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mSiriusxmDirectTuneModel.getChannelInfo(anyInt(), anyInt()))
                .thenReturn(channelInfo);
        when(mSiriusxmDirectTuneModel.predictiveKeypad(anyString()))
                .thenReturn(Arrays.<Integer>asList(Integer.valueOf(0)));
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mSelectedChannelInfo.getChannelIndex()).thenReturn(0);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelIndex()).thenReturn(0);

        mSiriusxmDirectTunePresenterImpl.onChannelSeekClick(0, 0);
    }

    /**
     * @brief Method to test the onChannelSeekClick with isUpSell.
     */
    @Test
    public void test_onChannelSeekClick_isUpSell() {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L,
                "channelName", "channelDescription", true);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(true);
        when(mSiriusxmDirectTuneModel.getMetaDataByChannelNumber(anyLong()))
                .thenReturn(new MetaData("trackName", "artistName"));
        when(mSiriusxmDirectTuneModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mSiriusxmDirectTuneModel.getChannelInfo(anyInt(), anyInt()))
                .thenReturn(channelInfo);
        when(mSiriusxmDirectTuneModel.predictiveKeypad(anyString()))
                .thenReturn(Arrays.<Integer>asList(Integer.valueOf(0)));
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mSelectedChannelInfo.getChannelIndex()).thenReturn(0);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelIndex()).thenReturn(0);

        mSiriusxmDirectTunePresenterImpl.onChannelSeekClick(0, 0);
    }

    /**
     * @brief Method to test the onChannelSeekClick with isSubscribed.
     */
    @Test
    public void test_onChannelSeekClick_isSubscribed() {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L,
                "channelName", "channelDescription", true);
        when(mSiriusxmDirectTuneModel.getMetaDataByChannelNumber(anyLong()))
                .thenReturn(new MetaData("trackName", "artistName"));
        when(mSiriusxmDirectTuneModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mSiriusxmDirectTuneModel.getChannelInfo(anyInt(), anyInt()))
                .thenReturn(channelInfo);
        when(mSiriusxmDirectTuneModel.predictiveKeypad(anyString()))
                .thenReturn(Arrays.<Integer>asList(Integer.valueOf(0)));
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mSelectedChannelInfo.getChannelIndex()).thenReturn(0);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelIndex()).thenReturn(0);

        mSiriusxmDirectTunePresenterImpl.onChannelSeekClick(0, 0);
    }

    /**
     * @brief Method to test the onChannelSeekClick with isLocked.
     */
    @Test
    public void test_onChannelSeekClick_isLocked() {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L,
                "channelName", "channelDescription", true);
        channelInfo.setIsLocked(true);
        when(mSiriusxmDirectTuneModel.getMetaDataByChannelNumber(anyLong()))
                .thenReturn(new MetaData("trackName", "artistName"));
        when(mSiriusxmDirectTuneModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mSiriusxmDirectTuneModel.getChannelInfo(anyInt(), anyInt()))
                .thenReturn(channelInfo);
        when(mSiriusxmDirectTuneModel.predictiveKeypad(anyString()))
                .thenReturn(Arrays.<Integer>asList(Integer.valueOf(0)));
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mSelectedChannelInfo.getChannelIndex()).thenReturn(0);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelIndex()).thenReturn(0);

        mSiriusxmDirectTunePresenterImpl.onChannelSeekClick(0, 0);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        mSiriusxmDirectTunePresenterImpl.getKeySenseValue();
    }

     /**
     * @brief Method to test onClickGo.
     */
    @Test
    public void test_onClickGo() throws Exception {
        mSiriusxmDirectTunePresenterImpl.onClickGo();
    }

    /**
     * @brief Method to test the onChannelSeekClick with isFreetoAir.
     */
    @Test
    public void test_onChannelSeekClick_isFreetoAir() {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L,
                "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(true);
        when(mSiriusxmDirectTuneModel.getMetaDataByChannelNumber(anyLong()))
                .thenReturn(new MetaData("trackName", "artistName"));
        when(mSiriusxmDirectTuneModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mSiriusxmDirectTuneModel.getChannelInfo(anyInt(), anyInt()))
                .thenReturn(channelInfo);
        when(mSiriusxmDirectTuneModel.predictiveKeypad(anyString()))
                .thenReturn(Arrays.<Integer>asList(Integer.valueOf(0)));
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mSelectedChannelInfo.getChannelIndex()).thenReturn(0);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelIndex()).thenReturn(0);

        mSiriusxmDirectTunePresenterImpl.onChannelSeekClick(0, 0);
    }

    /**
     * @brief Method to test the nearChannelFinder.
     */
    @Test
    public void test_nearChannelFinder() {
        when(mSiriusxmDirectTuneModel.nearChannelFinder(anyString(), anyInt())).thenReturn(-1);

        int result = mSiriusxmDirectTunePresenterImpl.nearChannelFinder("channelNumber",
                0);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test the onInitialise().
     */
    @Test
    public void test_onInitialise() {
        when(mSiriusxmDirectTuneModel.getCurrentChannelInfo())
                .thenReturn(new ChannelInfo(0, 0L,
                        null, null, true));
        when(mSiriusxmDirectTuneModel.getMetaDataByChannelNumber(anyLong()))
                .thenReturn(new MetaData("trackName", "artistName"));
        when(mSiriusxmDirectTuneModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mSiriusxmDirectTuneModel.predictiveKeypad(anyString()))
                .thenReturn(Arrays.<Integer>asList(Integer.valueOf(0)));
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mSelectedChannelInfo.getChannelIndex()).thenReturn(0);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelIndex()).thenReturn(0);

        mSiriusxmDirectTunePresenterImpl.onInitialise();
    }

    /**
     * @brief Method to test getSelectedDisplayChannelName().
     */
    @Test
    public void testGetSelectedDisplayChannelName() {
        when(mSelectedChannelInfo.getDisplayChannelName()).thenReturn("getDisplayChannelNameResponse");
        when(mNowPlayChannelInfo.getDisplayChannelName()).thenReturn("getDisplayChannelNameResponse");
        String result = mSiriusxmDirectTunePresenterImpl.getSelectedDisplayChannelName();
        Assert.assertEquals("getDisplayChannelNameResponse", result);
    }

    /**
     * @brief Method to test onClickErase().
     */
    @Test
    public void test_OnClickErase() {
        when(mSiriusxmDirectTuneModel.getMetaDataByChannelNumber(anyLong()))
                .thenReturn(new MetaData("trackName", "artistName"));
        when(mSiriusxmDirectTuneModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mSiriusxmDirectTuneModel.checkChannelAvailability(anyLong()))
                .thenReturn(new ChannelInfo(0, 0L,
                        null, null, true));
        when(mSiriusxmDirectTuneModel.predictiveKeypad(anyString()))
                .thenReturn(Arrays.<Integer>asList(Integer.valueOf(0)));
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mSelectedChannelInfo.getChannelIndex()).thenReturn(0);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelIndex()).thenReturn(0);
        String text = mock(String.class);
        mSiriusxmDirectTunePresenterImpl.onClickErase(text);
    }

    /**
     * @brief Method to test onClickErase() as mIsFirstTimeClicked true.
     */
    @Test
    public void test_OnClickErase_isFirstClicked() throws Exception {
        Field field = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredField("mIsFirstTimeClicked");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTunePresenterImpl, true);
        when(mSiriusxmDirectTuneModel.getMetaDataByChannelNumber(anyLong()))
                .thenReturn(new MetaData("trackName", "artistName"));
        when(mSiriusxmDirectTuneModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mSiriusxmDirectTuneModel.checkChannelAvailability(anyLong()))
                .thenReturn(new ChannelInfo(0, 0L, null, null, true));
        when(mSiriusxmDirectTuneModel.predictiveKeypad(anyString()))
                .thenReturn(Arrays.<Integer>asList(Integer.valueOf(0)));
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mSelectedChannelInfo.getChannelIndex()).thenReturn(0);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelIndex()).thenReturn(0);

        String text = mock(String.class);
        mSiriusxmDirectTunePresenterImpl.onClickErase(text);
    }

    /**
     * @brief Method to test onClickGo() isUpsell.
     */
    @Test
    public void test_OnClickGo_isUpSell() throws IllegalAccessException, NoSuchFieldException {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(true);
        Field field = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredField("mSelectedChannelInfo");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTunePresenterImpl, channelInfo);

        when(mSiriusxmDirectTuneModel.tuneChannel(anyLong())).thenReturn(0);
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);

        mSiriusxmDirectTunePresenterImpl.onClickGo();
    }

    /**
     * @brief     Method to test onClickGo() isSubscribed.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_OnClickGo_isSubscribed() throws IllegalAccessException, NoSuchFieldException {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(false);
        channelInfo.setIsUpSell(false);
        Field field = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredField("mSelectedChannelInfo");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTunePresenterImpl, channelInfo);

        when(mSiriusxmDirectTuneModel.tuneChannel(anyLong())).thenReturn(0);
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);

        mSiriusxmDirectTunePresenterImpl.onClickGo();
    }

    /**
     * @brief     Method to test onClickGo() isFreetoAir.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_OnClickGo_isFreetoAir() throws IllegalAccessException, NoSuchFieldException {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(true);
        channelInfo.setIsSubscribed(false);
        channelInfo.setIsUpSell(false);
        Field field = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredField("mSelectedChannelInfo");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTunePresenterImpl, channelInfo);

        when(mSiriusxmDirectTuneModel.tuneChannel(anyLong())).thenReturn(0);
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);

        mSiriusxmDirectTunePresenterImpl.onClickGo();
    }

    /**
     * @brief     Method to test onClickGo() isLocked.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_OnClickGo_isLocked() throws IllegalAccessException, NoSuchFieldException {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfo.setIsLocked(true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(false);
        channelInfo.setIsUpSell(false);
        Field field = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredField("mSelectedChannelInfo");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTunePresenterImpl, channelInfo);

        when(mSiriusxmDirectTuneModel.tuneChannel(anyLong())).thenReturn(0);
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);

        mSiriusxmDirectTunePresenterImpl.onClickGo();
    }


    /**
     * @brief     Method to test onClickGo().
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_OnClickGo() throws IllegalAccessException, NoSuchFieldException {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(false);
        Field field = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredField("mSelectedChannelInfo");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTunePresenterImpl, channelInfo);

        when(mSiriusxmDirectTuneModel.tuneChannel(anyLong())).thenReturn(0);
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);

        mSiriusxmDirectTunePresenterImpl.onClickGo();
    }

    /**
     * @brief Method to test OnClickKeypad().
     */
    @Test
    public void test_OnClickKeypad() {
        when(mSiriusxmDirectTuneView.getCurrentEditChannelNumber()).thenReturn("0");
        when(mSiriusxmDirectTuneModel.getMetaDataByChannelNumber(anyLong()))
                .thenReturn(new MetaData("trackName", "artistName"));
        when(mSiriusxmDirectTuneModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mSiriusxmDirectTuneModel.checkChannelAvailability(anyLong()))
                .thenReturn(new ChannelInfo(0, 0L, null, null, true));
        ArrayList<Integer> value = new ArrayList<>();
        value.add(0);
        when(mSiriusxmDirectTuneModel.predictiveKeypad(anyString()))
                .thenReturn(value);
        when(mSelectedChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mSelectedChannelInfo.getChannelIndex()).thenReturn(0);
        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mNowPlayChannelInfo.getChannelIndex()).thenReturn(0);
        String buttonText = "01";
        mSiriusxmDirectTunePresenterImpl.onClickKeypad(buttonText);
    }

    /**
     * @brief Method to test initBasePresenter().
     */
    @Test
    public void test_initBasePresenter() {
        mSiriusxmDirectTunePresenterImpl.initBasePresenter(mSiriusxmDirectTuneView, mSiriusxmDirectTuneModel);
    }

    /**
     * @brief Method to test nearChannelFinder() for fetching next channel info.
     */
    @Test
    public void test_nearChannelFinder_ForNext(){
        when(mSiriusxmDirectTuneModel.nearChannelFinder("102",3))
                .thenReturn(103);
        assertEquals(103,mSiriusxmDirectTunePresenterImpl
                .nearChannelFinder("102",3));
    }

    /**
     * @brief Method to test nearChannelFinder() for fetching previous channel info.
     */
    @Test
    public void test_nearChannelFinder_ForPrev(){
        when(mSiriusxmDirectTuneModel.nearChannelFinder("102",1))
                .thenReturn(101);
        assertEquals(101,mSiriusxmDirectTunePresenterImpl
                .nearChannelFinder("102",1));
    }

    /**
     * @brief Method to test nearChannelFinder() handles Exception.
     */
    @Test
    public void test_nearChannelFinder_ForException() {
        when(mSiriusxmDirectTuneModel.nearChannelFinder("1051.1", 1))
                .thenThrow(NumberFormatException.class);
        assertEquals(0, mSiriusxmDirectTunePresenterImpl
                .nearChannelFinder("105", 1));
    }

    /**
     * @brief Method to test nearChannelFinder() returns Null.
     */
    @Test
    public void test_nearChannelFinder_ForNull(){
        when(mSiriusxmDirectTuneModel.nearChannelFinder("105",1))
                .thenReturn(MediaConstants.ITEM_INVALID);
        assertEquals(MediaConstants.ITEM_INVALID,mSiriusxmDirectTunePresenterImpl
                .nearChannelFinder("105",1));
    }

    /**
     * @brief Method to test nearChannelFinder() for invalid channel number.
     */
    @Test
    public void test_nearChannelFinder_ForInvalidChannelNo(){
        when(mSiriusxmDirectTuneModel.nearChannelFinder("20102.6",
                12)).thenReturn(MediaConstants.ITEM_INVALID);
        assertEquals(MediaConstants.ITEM_INVALID,mSiriusxmDirectTunePresenterImpl
                .nearChannelFinder("20102.6",12));
    }

    /**
     * @brief Method to test nearChannelFinder() for valid channel number.
     */
    @Test
    public void test_nearChannelFinder_ForValidChannelNo(){
        when(mSiriusxmDirectTuneModel.nearChannelFinder("25",1))
                .thenReturn(27);
        assertEquals(27,mSiriusxmDirectTunePresenterImpl
                .nearChannelFinder("25",1));
    }

    /**
     * @brief Method to test nearChannelFinder() for ChannelNumber is empty.
     */
    @Test
    public void test_nearChannelFinder_ForChannelIsEmpty(){
        when(mSiriusxmDirectTuneModel.nearChannelFinder("",2))
                .thenThrow(NullPointerException.class);
        assertEquals(0,mSiriusxmDirectTunePresenterImpl
                .nearChannelFinder(null,2));
    }

    /**
     * @brief     Method to test getChannelList() to fetch the added channels list.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_getCurrentChannelIndex() throws IllegalAccessException, NoSuchFieldException {
        int mCurrentChannelIndex = 10;
        Field field = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredField("mCurrentChannelIndex");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTunePresenterImpl, mCurrentChannelIndex);
        assertEquals(10, mSiriusxmDirectTunePresenterImpl.getCurrentChannelIndex());
    }

    /**
     * @brief     Method to test setCurrentChannelNumber().
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_setCurrentChannelNumber() throws IllegalAccessException, NoSuchFieldException {
        mSiriusxmDirectTunePresenterImpl.setCurrentChannelNumber("10");
        Field field = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredField("mCurrentChannelNumber");
        field.setAccessible(true);
        String currentChannelNumber = (String) field.get(mSiriusxmDirectTunePresenterImpl);
        assertEquals(currentChannelNumber,"10");
    }

    /**
     * @brief     Method to test setIsFirstTimeClicked().
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_setIsFirstTimeClicked() throws IllegalAccessException, NoSuchFieldException {
        mSiriusxmDirectTunePresenterImpl.setIsFirstTimeClicked(true);
        Field field = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredField("mIsFirstTimeClicked");
        field.setAccessible(true);
        Boolean isFirstTimeClicked = (Boolean) field.get(mSiriusxmDirectTunePresenterImpl);
        assertEquals(isFirstTimeClicked,true);
    }

    /**
     * @brief     Method to test handleContextualBanner().
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_handleContextualBanner() throws Exception {
        mSiriusxmDirectTunePresenterImpl.setIsFirstTimeClicked(true);
        Method method = mSiriusxmDirectTunePresenterImpl.getClass()
                .getDeclaredMethod("handleContextualBanner",ChannelInfo.class);
        method.setAccessible(true);
        method.invoke(mSiriusxmDirectTunePresenterImpl,mNowPlayChannelInfo);

        when(mSiriusxmDirectTuneModel.getSignalState()).thenReturn(true);


        method.invoke(mSiriusxmDirectTunePresenterImpl,mNowPlayChannelInfo);

        when(mNowPlayChannelInfo.getChannelNumber()).thenReturn((long)1);
    }

    /**
     * @brief     Method to test onNotifyChannelListChange.
     */
    @Test
    public void test_onNotifyChannelListChange() throws Exception {
        mSiriusxmDirectTunePresenterImpl.onNotifyChannelListChange();
        verify(mSelectedChannelInfo, atLeastOnce()).getChannelNumber();
    }

    /**
     * @brief     Method to test getBlockExplicit.
     */
    @Test
    public void test_getBlockExplicit() throws Exception {
        mSiriusxmDirectTunePresenterImpl.getBlockExplicit();
    }

    /**
     * @brief     Method to test getBlockExplicit.
     */
    @Test
    public void test_onClickFullErase() throws Exception {
        String text = "text";
        mSiriusxmDirectTunePresenterImpl.onClickFullErase(text);
        verify(mSiriusxmDirectTuneView, atLeastOnce()).setEditChannelNumberText(MediaConstants.EMPTY_STRING);
    }

    /**
     * @brief     Method to test onNotifySignalStateChangeEvent.
     */
    @Test
    public void test_onNotifySignalStateChangeEvent() throws Exception {
        mSiriusxmDirectTunePresenterImpl.onNotifySignalStateChangeEvent(true);
    }

    /**
     * @brief     Method to test stopDirectTuneLiveUpdate.
     */
    @Test
    public void test_stopDirectTuneLiveUpdate() throws Exception {
        mSiriusxmDirectTunePresenterImpl.stopDirectTuneLiveUpdate();
    }

    /**
     * @brief     Method to test getNowPlayChannelInfo.
     */
    @Test
    public void test_getNowPlayChannelInfo() throws Exception {
        mSiriusxmDirectTunePresenterImpl.getNowPlayChannelInfo();
    }

    /**
     * @brief     Method to test getSelectedChannelNumber.
     */
    @Test
    public void test_getSelectedChannelNumber() throws Exception {
        mSiriusxmDirectTunePresenterImpl.getSelectedChannelNumber();
        verify(mSelectedChannelInfo, atLeastOnce()).getChannelNumber();
    }

    /**
     * @brief     Method to test getSelectedChannelDetails.
     */
    @Test
    public void test_getSelectedChannelDetails() throws Exception {
        mSiriusxmDirectTunePresenterImpl.getSelectedChannelDetails();
    }

    /**
     * @brief     Method to test initHandler.
     */
    @Test
    public void test_initHandler() throws Exception {
        mSiriusxmDirectTunePresenterImpl.initHandler();
    }

    /**
     * @brief     Method to test setUpRunnable.
     */
    @Test
    public void test_setUpRunnable() throws Exception {
        mSiriusxmDirectTunePresenterImpl.setUpRunnable();
    }

    /**
     * @brief     Method to test startTrackingIdleState.
     */
    @Test
    public void test_startTrackingIdleState() throws Exception {
        mSiriusxmDirectTunePresenterImpl.startTrackingIdleState();
    }

    /**
     * @brief     Method to test stopTrackingIdleState.
     */
    @Test
    public void test_stopTrackingIdleState() throws Exception {
        mSiriusxmDirectTunePresenterImpl.stopTrackingIdleState();
    }

    /**
     * @brief     Method to test tuneChannel.
     */
    @Test
    public void test_tuneChannel() throws Exception {
        Whitebox.invokeMethod(mSiriusxmDirectTunePresenterImpl,"tuneChannel");
    }

    /**
     * @brief     Method to test tune.
     */
    @Test
    public void test_tune() throws Exception {
        Whitebox.invokeMethod(mSiriusxmDirectTunePresenterImpl,"tune");
    }

    /**
     * @brief     Method to test showSubscriptionModal.
     */
    @Test
    public void test_showSubscriptionModal() throws Exception {
        Whitebox.invokeMethod(mSiriusxmDirectTunePresenterImpl,"showSubscriptionModal");
    }

    /**
     * @brief     Method to test showUpsellModal.
     */
    @Test
    public void test_showUpsellModal() throws Exception {
        Whitebox.invokeMethod(mSiriusxmDirectTunePresenterImpl,"showUpsellModal");
    }

}