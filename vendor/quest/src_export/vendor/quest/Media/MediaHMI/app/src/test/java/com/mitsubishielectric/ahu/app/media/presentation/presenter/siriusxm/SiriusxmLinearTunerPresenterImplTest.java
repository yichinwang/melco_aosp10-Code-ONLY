/**
 * @file       SiriusxmLinearTunerPresenterImplTest.java
 * @brief      This file contains test implementation of SiriusxmLinearTunerPresenterImplTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.os.Handler;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmLinearTunerModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmLinearTunerView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmLinearTunerFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.holders.LinearTunerNormalHolder;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmLinearTunerPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
public class SiriusxmLinearTunerPresenterImplTest {

    /**
     * variable to store mock object of SiriusxmLinearTunerPresenterImpl.
     */
    @InjectMocks
    SiriusxmLinearTunerPresenterImpl mSiriusxmLinearTunerPresenterImpl;

    /**
     * Variable to store object of ISiriusxmLinearTunerView.
     */
    @Mock
    ISiriusxmLinearTunerView mSiriusxmLinearTunerView;

    /**
     * Variable to store object of ISiriusxmLinearTunerModel.
     */
    @Mock
    ISiriusxmLinearTunerModel mSiriusxmLinearTunerModel;

    /**
     * Variable to store object of Handler.
     */
    @Mock
    private Handler mInitialTuneHandler;

    /**
     * Variable to store object of channelInfoList.
     */
    @Mock
    private List<ChannelInfo> channelInfoList;

    /**
     * Variable to store object of channelInfo.
     */
    @Mock
    private ChannelInfo channelInfo;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

    }

    /**
     * @brief Method to test getChannelList() to verify getChannelList is called at least once.
     */
    @Test
    public void test_getChannelList_ForVerify(){
        mSiriusxmLinearTunerPresenterImpl.getChannelList();
        verify(mSiriusxmLinearTunerModel,atLeastOnce()).getChannelList(false);
    }

    /**
     * @brief Method to test onNotifyTuneChannelStatus for valid channel.
     */
    @Test
    public void test_onNotifyTuneChannelStatus_validChannel() {
        mSiriusxmLinearTunerPresenterImpl.onNotifyTuneChannelStatus(1);
        verify(mSiriusxmLinearTunerView, times(1))
                .onSuccessTuningChannel(1);
    }

    /**
     * @brief Method to test onNotifyTuneChannelStatus for invalid channel.
     */
    @Test
    public void test_onNotifyTuneChannelStatus_invalidChannel() {
        mSiriusxmLinearTunerPresenterImpl.onNotifyTuneChannelStatus(0);
        verify(mSiriusxmLinearTunerView, times(1))
                .onFailedTuningChannel(0);
    }

    /**
     * @brief Method to test onNotifyGetChannelListSuccess() is called at least once.
     */
    @Test
    public void test_onNotifyGetChannelListSuccess() {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfoArrayList.add(channelInfo);
        channelInfoArrayList.add(channelInfo);
        Whitebox.setInternalState(mSiriusxmLinearTunerPresenterImpl,"mUiHandler",Mockito.mock(Handler.class));
        mSiriusxmLinearTunerPresenterImpl.onNotifyGetChannelListSuccess(channelInfoArrayList);
        }

    /**
     * @brief Method to test onNotifyGetChannelListFailure() is called at least once.
     */
    @Test
    public void test_onNotifyGetChannelListFailure() {
        mSiriusxmLinearTunerPresenterImpl.onNotifyGetChannelListFailure("Error");
    }

    /**
     * @brief Method to test getChannelList().
     */
    @Test
    public void test_getChannelList() {
        mSiriusxmLinearTunerPresenterImpl.getChannelList();
        verify(mSiriusxmLinearTunerModel, times(1)).getChannelList(false);
    }

    /**
     * @brief Method to test releaseModelResource().
     */
    @Test
    public void test_releaseModelResource() {
        mSiriusxmLinearTunerPresenterImpl.releaseModelResource();
    }

    /**
     * @brief Method to test getChannelListSize().
     */
    @Test
    public void test_getChannelListSize() throws Exception {
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mTuneHandler");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, mInitialTuneHandler);
        int result = mSiriusxmLinearTunerPresenterImpl.getChannelListSize();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test onFocusChannelTuning().
     */
    @Test(expected =  Exception.class)
    public void test_onFocusChannelTuning() throws Exception {
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mInitialTuneHandler");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, mInitialTuneHandler);
        mSiriusxmLinearTunerPresenterImpl.onFocusChannelTuning(0);
    }

    /**
     * @brief     Method to test onItemClick() for isUpsell.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_onItemClick_upSell() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(true);
        channelInfoArrayList.add(channelInfo);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);
        mSiriusxmLinearTunerPresenterImpl.onItemClick(0);
    }

    /**
     * @brief     Method to test onItemClick() for isSubscribed.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_onItemClick_isSubscribed() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(false);
        channelInfo.setIsUpSell(false);
        channelInfoArrayList.add(channelInfo);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);
        mSiriusxmLinearTunerPresenterImpl.onItemClick(0);
    }

    /**
     * @brief     Method to test onItemClick() for normal channel.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_onItemClick() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 1L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(false);
        channelInfoArrayList.add(channelInfo);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);
        Field field1 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mInitialTuneHandler");
        field1.setAccessible(true);
        field1.set(mSiriusxmLinearTunerPresenterImpl, mInitialTuneHandler);
        mSiriusxmLinearTunerPresenterImpl.onItemClick(0);
    }

    /**
     * @brief     Method to test onItemClick() for channel zero case.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_onItemClick_channelZero() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(false);
        channelInfoArrayList.add(channelInfo);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);
        mSiriusxmLinearTunerPresenterImpl.onItemClick(0);
    }

    /**
     * @brief Method to test getRowsCount().
     */
    @Test
    public void test_getRowsCount() {
        int result = mSiriusxmLinearTunerPresenterImpl.getRowsCount();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief     Method to test onBindRowViewAtPosition() with isUpsell.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_onBindRowViewAtPosition_isUpsell() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 1L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(true);
        channelInfoArrayList.add(channelInfo);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);

        LinearTunerNormalHolder linearTunerNormalHolder = Mockito.mock(LinearTunerNormalHolder.class);
        when(mSiriusxmLinearTunerModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        mSiriusxmLinearTunerPresenterImpl.onBindRowViewAtPosition(linearTunerNormalHolder, 0);
    }

    /**
     * @brief     Method to test onBindRowViewAtPosition() with isSubscribed.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_onBindRowViewAtPosition_isSubscribed() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 1L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(false);
        channelInfo.setIsUpSell(false);
        channelInfoArrayList.add(channelInfo);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);

        LinearTunerNormalHolder linearTunerNormalHolder = Mockito.mock(LinearTunerNormalHolder.class);
        when(mSiriusxmLinearTunerModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        mSiriusxmLinearTunerPresenterImpl.onBindRowViewAtPosition(linearTunerNormalHolder, 0);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        mSiriusxmLinearTunerPresenterImpl.getKeySenseValue();
    }

    /**
     * @brief Method to test showKeySenseMutePopup.
     */
    @Test
    public void test_showKeySenseEntertainmentMutePopup() throws Exception {
        when(mSiriusxmLinearTunerPresenterImpl.getKeySenseValue()).thenReturn(1);
        Whitebox.invokeMethod(mSiriusxmLinearTunerPresenterImpl, "beforeTuneChannel",1,true);;
    }

    /**
     * @brief     Method to test onBindRowViewAtPosition() with isFreetoAir.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_onBindRowViewAtPosition_isFreetoAir() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 1L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(true);
        channelInfo.setIsSubscribed(false);
        channelInfo.setIsUpSell(false);
        channelInfoArrayList.add(channelInfo);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);

        LinearTunerNormalHolder linearTunerNormalHolder = Mockito.mock(LinearTunerNormalHolder.class);
        when(mSiriusxmLinearTunerModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        mSiriusxmLinearTunerPresenterImpl.onBindRowViewAtPosition(linearTunerNormalHolder, 0);
    }

    /**
     * @brief     Method to test onBindRowViewAtPosition() for zero channel case.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_onBindRowViewAtPosition_Zero() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(1, 0L, "channelName", "channelDescription", true);
        channelInfoArrayList.add(channelInfo);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);

        LinearTunerNormalHolder linearTunerNormalHolder = Mockito.mock(LinearTunerNormalHolder.class);
        when(mSiriusxmLinearTunerModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        mSiriusxmLinearTunerPresenterImpl.onBindRowViewAtPosition(linearTunerNormalHolder, 0);
    }

    /**
     * @brief     Method to test getRowViewType().
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_getRowViewType() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "channelName", "channelDescription", true);
        channelInfoArrayList.add(channelInfo);
        Field field2 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field2.setAccessible(true);
        field2.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);
        int result = mSiriusxmLinearTunerPresenterImpl.getRowViewType(0);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief     Method to test nextPreChannelFinder() with previous channel mode.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_nextPreChannelFinder_PrevMode() throws IllegalAccessException, NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(1, 1L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(true);
        channelInfo.setIsSubscribed(false);
        channelInfoArrayList.add(channelInfo);
        Field field2 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field2.setAccessible(true);
        field2.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mDirection");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, MediaConstants.CONST_PREV_CHANNEL_MODE);
        Field field3 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelIndex");
        field3.setAccessible(true);
        field3.set(mSiriusxmLinearTunerPresenterImpl, 1);
        Field field4 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mInitialTuneHandler");
        field4.setAccessible(true);
        field4.set(mSiriusxmLinearTunerPresenterImpl, mInitialTuneHandler);
        mSiriusxmLinearTunerPresenterImpl.nextPreChannelFinder();
    }

    /**
     * @brief     Method to test nextPreChannelFinder() with previous channel mode and channelindex zero.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_nextPreChannelFinder_ZeroIndex() throws IllegalAccessException,
            NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(0, 1L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(true);
        channelInfo.setIsSubscribed(false);
        channelInfoArrayList.add(channelInfo);
        Field field2 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field2.setAccessible(true);
        field2.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mDirection");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, MediaConstants.CONST_PREV_CHANNEL_MODE);
        Field field3 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelIndex");
        field3.setAccessible(true);
        field3.set(mSiriusxmLinearTunerPresenterImpl, 0);
        Field field4 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mInitialTuneHandler");
        field4.setAccessible(true);
        field4.set(mSiriusxmLinearTunerPresenterImpl, mInitialTuneHandler);

        mSiriusxmLinearTunerPresenterImpl.nextPreChannelFinder();
    }

    /**
     * @brief     Method to test nextPreChannelFinder() with channel mode next.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_nextPreChannelFinder_NextMode() throws IllegalAccessException,
            NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(1, 1L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(true);
        channelInfo.setIsSubscribed(false);
        channelInfoArrayList.add(channelInfo);
        channelInfo.setChannelIndex(2);
        channelInfoArrayList.add(channelInfo);
        Field field2 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field2.setAccessible(true);
        field2.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mDirection");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, MediaConstants.CONST_NEXT_CHANNEL_MODE);
        Field field3 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelIndex");
        field3.setAccessible(true);
        field3.set(mSiriusxmLinearTunerPresenterImpl, 1);
        Field field4 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mInitialTuneHandler");
        field4.setAccessible(true);
        field4.set(mSiriusxmLinearTunerPresenterImpl, mInitialTuneHandler);
        mSiriusxmLinearTunerPresenterImpl.nextPreChannelFinder();
    }

    /**
     * @brief     Method to test nextPreChannelFinder() with isUpsell true.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_nextPreChannelFinder_isUpsell() throws IllegalAccessException,
            NoSuchFieldException {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(1, 1L, "channelName", "channelDescription", true);
        channelInfo.setIsFreeToAir(false);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(true);
        channelInfoArrayList.add(channelInfo);
        Field field2 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelInfoList");
        field2.setAccessible(true);
        field2.set(mSiriusxmLinearTunerPresenterImpl, channelInfoArrayList);
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mDirection");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, 3);
        Field field3 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mChannelIndex");
        field3.setAccessible(true);
        field3.set(mSiriusxmLinearTunerPresenterImpl, 1);
        Field field4 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mInitialTuneHandler");
        field4.setAccessible(true);
        field4.set(mSiriusxmLinearTunerPresenterImpl, mInitialTuneHandler);
        mSiriusxmLinearTunerPresenterImpl.nextPreChannelFinder();
    }

    /**
     * @brief Method to test setUpRunnable().
     */
    @Test
    public void test_setUpRunnable() {
        mSiriusxmLinearTunerPresenterImpl.setUpRunnable();
    }

    /**
     * @brief Method to test startTrackingIdleState().
     */
    @Test
    public void test_startTrackingIdleState() {
        mSiriusxmLinearTunerPresenterImpl.startTrackingIdleState();
    }

    /**
     * @brief Method to test stopTrackingIdleState().
     */
    @Test
    public void test_stopTrackingIdleState() {
        mSiriusxmLinearTunerPresenterImpl.stopTrackingIdleState();
    }

    /**
     * @brief Method to test setChannelModeIndex().
     */
    @Test
    public void test_setChannelModeIndex() {
        mSiriusxmLinearTunerPresenterImpl.setChannelModeIndex(0, 0);
    }

    /**
     * @brief Method to test initHandler().
     */
    @Test
    public void test_initHandler() throws Exception{
        Field field4 = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mInitialTuneHandler");
        field4.setAccessible(true);
        field4.set(mSiriusxmLinearTunerPresenterImpl, mInitialTuneHandler);
        mSiriusxmLinearTunerPresenterImpl.initHandler();
    }

    /**
     * @brief Method to test removeTunerCallbacksAndMessages().
     */
    @Test
    public void test_removeTunerCallbacksAndMessages() {
        mSiriusxmLinearTunerPresenterImpl.removeTunerCallbacksAndMessages();
    }

    /**
     * @brief Method to test cleanUpResources().
     */
    @Test
    public void test_cleanUpResources() throws Exception {
        Field field = mSiriusxmLinearTunerPresenterImpl.getClass()
                .getDeclaredField("mInitialTuneHandler");
        field.setAccessible(true);
        field.set(mSiriusxmLinearTunerPresenterImpl, mInitialTuneHandler);
        mSiriusxmLinearTunerPresenterImpl.cleanUpResources();
    }

    /**
     * @brief Method to test onTuneKnobTuneChannel().
     */
    @Test
    public void test_onTuneKnobTuneChannel() {
        mSiriusxmLinearTunerPresenterImpl.onTuneKnobTuneChannel(1);
    }

    /**
     * @brief Method to test setIsScrolling().
     */
    @Test
    public void test_setIsScrolling() {
        mSiriusxmLinearTunerPresenterImpl.setIsScrolling(true);
    }

    /**
     * @brief Method to test onNotifySignalStateChangeEvent().
     */
    @Test
    public void test_onNotifySignalStateChangeEvent() {
        Whitebox.setInternalState(mSiriusxmLinearTunerPresenterImpl,"mUiHandler",Mockito.mock(Handler.class));
        mSiriusxmLinearTunerPresenterImpl.onNotifySignalStateChangeEvent(true);
    }

    /**
     * @brief Method to test showSubscriptionModal().
     */
    @Test
    public void test_showSubscriptionModal() throws Exception {
        TestUtils.setMethod("showSubscriptionModal",mSiriusxmLinearTunerPresenterImpl);
        Whitebox.invokeMethod(mSiriusxmLinearTunerPresenterImpl,"showSubscriptionModal");
    }

    /**
     * @brief Method to test showUpsellModal().
     */
    @Test
    public void test_showUpsellModal() throws Exception {
        TestUtils.setMethod("showUpsellModal",mSiriusxmLinearTunerPresenterImpl);
        Whitebox.invokeMethod(mSiriusxmLinearTunerPresenterImpl,"showUpsellModal");
    }

    /**
     * @brief Method to test onNotifyChannelListChange().
     */
    @Test
    public void test_onNotifyChannelListChange() throws Exception {
        mSiriusxmLinearTunerPresenterImpl.onNotifyChannelListChange(channelInfoList);
    }

    /**
     * @brief Method to test onChannelNotSubscribed().
     */
    @Test
    public void test_onChannelNotSubscribed() throws Exception {
        Whitebox.invokeMethod(mSiriusxmLinearTunerPresenterImpl,"onChannelNotSubscribed",true,channelInfo);
    }

    /**
     * @brief Method to test onChannelUpgradetoListen().
     */
    @Test
    public void test_onChannelUpgradetoListen() throws Exception {
        Whitebox.invokeMethod(mSiriusxmLinearTunerPresenterImpl,"onChannelUpgradetoListen",true);
    }

}