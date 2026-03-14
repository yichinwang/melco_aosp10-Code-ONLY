/**
 * @file        SiriusxmSubCategoryPresenterImplTest.java
 * @brief       This file contains test implementation of SiriusxmSubCategoryPresenterImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.model.BrowseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmSubCategoryModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmSubCategorySportsLiveView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmSubCategoryView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSubCategoryFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Test for SiriusxmSubCategoryPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ISiriusxmSubCategoryModel.class,
        ISiriusxmSubCategoryView.class, SiriusxmSubCategoryPresenterImpl.class })
public class SiriusxmSubCategoryPresenterImplTest {

    /**
     * Variable to store object of ISiriusxmSubCategoryModel.
     */
    @Mock
    ISiriusxmSubCategoryModel mSiriusxmSubCategoryModel;

    /**
     * Variable to store object of ISiriusxmSubCategoryView.
     */
    @Mock
    ISiriusxmSubCategoryView mSiriusxmSubCategoryView;

    /**
     * Variable to store object of viewHolder class.
     */
    @Mock
    SiriusxmSubCategoryFragment.SiriusxmSubCategoryAdapter.SiriusxmSubCategoryViewHolder viewHolder;

    /**
     * Variable to store object of ISiriusxmSubCategorySportsLiveView.
     */
    @Mock
    ISiriusxmSubCategorySportsLiveView IMediaBaseView;

    /**
     * Variable to store object of IMediaBaseView.
     */
    @Mock
    IMediaBaseView mMediaBaseView;


    /**
     * Variable to store object of ChannelInfo List.
     */
    private List<ChannelInfo> mChannelAdapterList;

    /**
     * Variable to store object of IMediaBaseModel.
     */
    @Mock
    IMediaBaseModel mMediaBaseModel;

    /**
     * Variable to store object of SiriusxmSubCategoryPresenterImpl.
     */
    @InjectMocks
    SiriusxmSubCategoryPresenterImpl siriusxmSubCategoryPresenterImpl;

    /**
     * LogUtility mock Instance
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store the mock object of ui update handler.
     */
    @Mock
    private  Handler mUiHandler;

    /**
     * Variable to store the mock object of ChannelInfo.
     */
    @Mock
    ChannelInfo channelInfo;

    /**
     * @brief Method to be called before a test case.
     * @throws Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() {

        MockitoAnnotations.initMocks(this);

        mChannelAdapterList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setIsSubscribed(true);
        channelInfo.setChannelNumber(20);
        mChannelAdapterList.add(channelInfo);
        try {
            Field stepExprField = siriusxmSubCategoryPresenterImpl.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(siriusxmSubCategoryPresenterImpl, stepExprField, mLogUtility);
            Field stepExprFieldHandler = siriusxmSubCategoryPresenterImpl.getClass().getDeclaredField("mUiHandler");
            FieldSetter.setField(siriusxmSubCategoryPresenterImpl, stepExprFieldHandler, mUiHandler);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        ChannelInfo channelInfo1 = new ChannelInfo();
        channelInfo1.setIsSubscribed(true);
        channelInfo1.setChannelNumber(2);
        channelInfo1.setIsFreeToAir(true);
        mChannelAdapterList.add(channelInfo1);

        mChannelAdapterList.add(new ChannelInfo());
        siriusxmSubCategoryPresenterImpl.setSubCategoryList(mChannelAdapterList);
        when(mSiriusxmSubCategoryModel.getCurrentChannelInfo()).thenReturn(new ChannelInfo());
    }

    /**
     * @brief Method to test constructor.
     */
    @Test
    public void test_SiriusxmSubCategoryPresenterImpl() throws Exception {
        siriusxmSubCategoryPresenterImpl = new SiriusxmSubCategoryPresenterImpl(mSiriusxmSubCategoryView);
    }

    /**
     * @brief Method to test get GetCurrentChannelInfo returns valid list .
     */
    @Test
    public void test_GetCurrentChannelInfo() throws Exception {
        ChannelInfo channelInfo = new ChannelInfo();
        when(mSiriusxmSubCategoryModel.getCurrentChannelInfo()).thenReturn(channelInfo);
        ChannelInfo result = siriusxmSubCategoryPresenterImpl.getCurrentChannelInfo();
        Assert.assertEquals(channelInfo, result);
    }

    /**
     * @brief Method to test get GetCurrentChannelInfo is successfully tuned .
     */
    @Test
    public void testTuneChannel() throws Exception {
        when(mSiriusxmSubCategoryModel.tuneChannel(anyLong())).thenReturn(1);
        int result = siriusxmSubCategoryPresenterImpl.tuneChannel(20L);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test get GetImageUriString is returned valid URI .
     */
    @Test
    public void test_GetImageUriString() throws Exception {
        when(mSiriusxmSubCategoryModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        Uri result = siriusxmSubCategoryPresenterImpl.getImageUriString(0, 0L);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test get GetFilteredChannelList is returned valid URI.
     */
    @Test
    public void test_GetFilteredChannelList() throws Exception {
        siriusxmSubCategoryPresenterImpl.getFilteredChannelList("superCategoryName",
                "categoryName");
        verify(mSiriusxmSubCategoryModel,
                times(1)).getFilteredChannelList("superCategoryName",
                "categoryName");
    }

    /**
     * @brief Method to test play Confirmation tune success .
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        siriusxmSubCategoryPresenterImpl.playConfirmationTone(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test PlaySoundEffect success .
     */
    @Test
    public void testPlaySoundEffect() throws Exception {
        siriusxmSubCategoryPresenterImpl.playSoundEffect(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test play alert tone success .
     */
    @Test
    public void testPlayAlertTone() throws Exception {
        siriusxmSubCategoryPresenterImpl.playAlert(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_TWO);
    }

    /**
     * @brief Method to test play Confirmation tune invalid .
     */
    @Test
    public void test_play_confirmation_tone_invalid() {
        siriusxmSubCategoryPresenterImpl.playConfirmationTone(9);
    }

    /**
     * @brief Method to test PlaySoundEffect invalid .
     */
    @Test
    public void test_play_sound_effect_invalid() {
        siriusxmSubCategoryPresenterImpl.playSoundEffect(9);
    }

    /**
     * @brief Method to test channel change event .
     */
    @Test
    public void test_notify_channel_change() {
        siriusxmSubCategoryPresenterImpl.onNotifyBrowseChannelChange();
    }

    /**
     * @brief Method to test signal change event true .
     */
    @Test
    public void test_notify_signal_change_true() {
        siriusxmSubCategoryPresenterImpl.onNotifySignalStateChangeEvent(true);
    }

    /**
     * @brief Method to test signal change event false .
     */
    @Test
    public void test_notify_signal_change_false() {
        siriusxmSubCategoryPresenterImpl.onNotifySignalStateChangeEvent(false);
    }

    /**
     * @brief Method to test get subscription modal popup .
     */
    @Test
    public void test_notify_subscription_modal() {
        siriusxmSubCategoryPresenterImpl.getSubscribeModal();
    }

     /**
     * @brief Method to test get upgrade to listen modal popup .
     */
    @Test
    public void test_notify_upgrade_to_listen_modal() {
        siriusxmSubCategoryPresenterImpl.getUpSellModal();
    }

    /**
     * @brief Method to test play alert tone invalid .
     */
    @Test
    public void test_play_alert_tone_invalid() {
        siriusxmSubCategoryPresenterImpl.playAlert(9);
    }

    /**
     * @brief Method to test get OnNotifyBrowseChannelList is invoked properly.
     */
    @Test
    public void test_OnNotifyBrowseChannelList() throws Exception {
        siriusxmSubCategoryPresenterImpl.onNotifyBrowseChannelList(Arrays.<ChannelInfo>asList(new ChannelInfo(0,
                0L, null, null, true)));
    }

    /**
     * @brief Method to test get getCategoryRecyclerState is invoked properly.
     */
    @Test
    public void testGetCategoryRecyclerState() throws Exception {
        when(mSiriusxmSubCategoryModel.getCategoryRecyclerState(anyString())).thenReturn(null);

        Parcelable result = siriusxmSubCategoryPresenterImpl.getCategoryRecyclerState("type");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test get setCategoryRecyclerState is invoked properly.
     */
    @Test
    public void testSetCategoryRecyclerState() throws Exception {
        siriusxmSubCategoryPresenterImpl.setCategoryRecyclerState("type", null);
    }

    /**
     * @brief Method to test get setSubCategoryList is invoked properly.
     */
    @Test
    public void testSetSubCategoryList() throws Exception {
        siriusxmSubCategoryPresenterImpl.setSubCategoryList(Arrays.<ChannelInfo>asList(new ChannelInfo(
                0, 0L, null, null, true)));
    }

    /**
     * @brief Method to test get getRowCount is invoked properly.
     */
    @Test
    public void testGetRowCount() throws Exception {

        int result = siriusxmSubCategoryPresenterImpl.getRowCount();
        Assert.assertEquals(mChannelAdapterList.size(), result);
    }

    /**
     * @brief Method to test OnBindRepositoryRowViewAtPosition is invoked properly.
     */
    @Test
    public void testOnBindRepositoryRowViewAtPosition() throws Exception {
        when(mSiriusxmSubCategoryModel.getCurrentChannelInfo()).thenReturn(new ChannelInfo(
                0, 0L, null, null, true));
        siriusxmSubCategoryPresenterImpl.onBindRepositoryRowViewAtPosition(viewHolder, 0,1);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        siriusxmSubCategoryPresenterImpl.getKeySenseValue();
    }

    /**
     * @brief Method to test showKeySenseMutePopup.
     */
    @Test
    public void test_showKeySenseEntertainmentMutePopup() throws Exception {
        when(siriusxmSubCategoryPresenterImpl.getKeySenseValue()).thenReturn(1);
        siriusxmSubCategoryPresenterImpl.onItemClick(2);
    }

    /**
     * @brief Method to test click of WithTuneSuccess is invoked properly.
     */
    @Test
    public void test_OnClick_WithTuneSuccess(){
        when(mSiriusxmSubCategoryModel.tuneChannel(anyLong())).thenReturn(SiriusxmConstants.TUNER_RESULT_SUCCESS);
        when(mSiriusxmSubCategoryModel.getSignalState()).thenReturn(true);
        when(mSiriusxmSubCategoryModel.tuneChannel(anyLong())).thenReturn(1);
        siriusxmSubCategoryPresenterImpl.onItemClick(0);
    }

    /**
     * @brief Method to test click of WithTuneFailure is invoked properly.
     */
    @Test
    public void test_OnClick_WithTuneFailure(){
        when(mSiriusxmSubCategoryModel.tuneChannel(anyLong())).thenReturn(0);
        siriusxmSubCategoryPresenterImpl.onItemClick(0);
    }

    /**
     * @brief Method to test onClick method.
     */
    @Test
    public void test_OnClick_Category_info_null(){
        when(mSiriusxmSubCategoryModel.tuneChannel(anyLong())).thenReturn(2);
        when(mSiriusxmSubCategoryModel.getCurrentChannelInfo()).thenReturn(null);
        siriusxmSubCategoryPresenterImpl.onItemClick(2);
    }

    /**
     * @brief Method to test FreeToAir method.
     */
    @Test
    public void test_OnClick_free_to_air(){
        when(mSiriusxmSubCategoryModel.getSignalState()).thenReturn(true);
        when(mSiriusxmSubCategoryModel.tuneChannel(2)).thenReturn(1);
        siriusxmSubCategoryPresenterImpl.onItemClick(1);
    }

    /**
     * @brief Method to test click of WithUnSubscribedChannel is invoked properly.
     */
    @Test
    public void test_OnClick_WithUnSubscribedChannel(){
        siriusxmSubCategoryPresenterImpl.onItemClick(1);
        when(mSiriusxmSubCategoryModel.getCurrentChannelInfo()).thenReturn(new ChannelInfo());
        when(mSiriusxmSubCategoryModel.getSignalState()).thenReturn(true);
        siriusxmSubCategoryPresenterImpl.onNotifySignalStateChangeEvent(true);

    }

    /**
     * @brief Method to test NowPlayingChannel is invoked properly.
     */
    @Test
    public void test_OnClick_NowPlayingChannel(){
        siriusxmSubCategoryPresenterImpl.onItemClick(1);
    }

    /**
     * @brief Private Method to set private data member.
     */
    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField= SiriusxmSubCategoryPresenterImpl.class.getSuperclass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(mSiriusxmSubCategoryModel,field);
    }

    /**
     * @brief     Method to test onNotifyLogoUpdateEvent.
     */
    @Test
    public void test_onNotifyLogoUpdateEvent() throws Exception {
        siriusxmSubCategoryPresenterImpl.onNotifyLogoUpdateEvent();
    }

    /**
     * @brief     Method to test updateTuneKnobDetails.
     */
    @Test
    public void test_updateTuneKnobDetails() throws Exception {
        siriusxmSubCategoryPresenterImpl.updateTuneKnobDetails(1,true);
    }

    /**
     * @brief     Method to test setChannelNumberInHmiData.
     */
    @Test
    public void test_setChannelNumberInHmiData() throws Exception {
        Whitebox.invokeMethod(siriusxmSubCategoryPresenterImpl,"setChannelNumberInHmiData",1L);
    }

    /**
     * @brief     Method to test onChannelNotSubscribed.
     */
    @Test
    public void test_onChannelNotSubscribed() throws Exception {
        Whitebox.invokeMethod(siriusxmSubCategoryPresenterImpl,"onChannelNotSubscribed",channelInfo);
    }

}