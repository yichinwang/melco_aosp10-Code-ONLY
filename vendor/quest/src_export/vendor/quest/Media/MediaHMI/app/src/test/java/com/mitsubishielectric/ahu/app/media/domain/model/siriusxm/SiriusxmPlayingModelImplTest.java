/**
 * @file       SiriusxmlayingModelImplTest.java
 * @brief      This file contains test implementation of SiriusxmPlayingModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.os.AsyncTask;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPlayingPresenter;


import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;


import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for MetadataModelImpl class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmPlayingModelImpl.class,ServiceInterfaceManager.class})
@Config(manifest = Config.NONE)
public class SiriusxmPlayingModelImplTest {
    /**
     * Variable to store object of SiriusxmPlayingModelImpl.
     */
    SiriusxmPlayingModelImpl mSiriusxmPlayingModelImpl;

    /**
     * Variable to store mock object of ISiriusxmPlayingPresenter.
     */
    @Mock
    ISiriusxmPlayingPresenter mSiriusxmPlayingPresenter;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData siriusxmHmiData;

    /**
     * Variable to store ChannelInfo object.
     */
    @Mock
    ChannelInfo mChannelInfo;

    /**
     * Variable to store AsyncTask.
     */
    @Mock
    AsyncTask mAsyncTask;

    /**
     * @brief     Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mSiriusxmPlayingModelImpl = new SiriusxmPlayingModelImpl(mSiriusxmPlayingPresenter);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(siriusxmHmiData);
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_SIRIUSXM_CHANNEL_LIST.
     */
    @Test
    public void test_notifyEvent_channel_list() {
        mSiriusxmPlayingModelImpl = new SiriusxmPlayingModelImpl(mSiriusxmPlayingPresenter);
        mSiriusxmPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST, 1);
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_CHANNEL_CHANGE.
     */
    @Test
    public void test_notifyEvent_channel_change() {
        mSiriusxmPlayingModelImpl = new SiriusxmPlayingModelImpl(mSiriusxmPlayingPresenter);
        mSiriusxmPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE, mChannelInfo);
        verify(mSiriusxmPlayingPresenter,
                times(1)).onNotifyChannelChange(mChannelInfo);
    }

    /**
     * @brief Method to test getSubscriptionStatus() for subscribed.
     */
    @Test
    public void test_getSubscriptionStatus_ForSubscribed() {
        when(mSiriusxmPlayingModelImpl.getSubscriptionStatus()).thenReturn(SiriusxmConstants
                .SubscriptionStatus.SUBSCRIBED);
        assertEquals(SiriusxmConstants.SubscriptionStatus.SUBSCRIBED,
                mSiriusxmPlayingModelImpl.getSubscriptionStatus());

    }

    /**
     * @brief Method to test showSubscriptionModal() for un subscribed.
     */
    @Test
    public void test_showSubscriptionModal_ForUnSubscribed() {
        when(mSiriusxmPlayingModelImpl.showSubscriptionModal()).thenReturn(SiriusxmConstants
                .ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS,
                mSiriusxmPlayingModelImpl.showSubscriptionModal());
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly.
     */
    @Test
    public void testNotifyEvent_sportsBannerList() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, new ArrayList<>());
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly
     *        with banner and channel list values.
     */
    @Test
    public void testNotifyEvent_sportsBannerList_withValues() throws Exception {
        List<ChannelInfo> mList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelNumber(5L);
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        channelInfo.setContextualBanner(SiriusxmConstants.SiriusxmGameState.FINAL);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(false);
        mList.add(channelInfo);
        Field field = mSiriusxmPlayingModelImpl.getClass()
                .getDeclaredField("mRelatedChannelList");
        field.setAccessible(true);
        field.set(mSiriusxmPlayingModelImpl, mList);
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, mList);
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly
     *        with null banner list.
     */
    @Test
    public void testNotifyEvent_sportsBannerList_null_bannerList() throws Exception {
        List<ChannelInfo> mList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelNumber(5L);
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        channelInfo.setContextualBanner(SiriusxmConstants.SiriusxmGameState.ABANDONED);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(false);
        mList.add(channelInfo);
        Field field = mSiriusxmPlayingModelImpl.getClass()
                .getDeclaredField("mRelatedChannelList");
        field.setAccessible(true);
        field.set(mSiriusxmPlayingModelImpl, mList);
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, null);
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly
     *        with null channel list.
     */
    @Test
    public void testNotifyEvent_sportsBannerList_null_channelList() throws Exception {
        List<ChannelInfo> mList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelNumber(5L);
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        channelInfo.setContextualBanner(SiriusxmConstants.SiriusxmGameState.ABANDONED);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(false);
        mList.add(channelInfo);
        Field field = mSiriusxmPlayingModelImpl.getClass()
                .getDeclaredField("mRelatedChannelList");
        field.setAccessible(true);
        field.set(mSiriusxmPlayingModelImpl, null);
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, mList);
    }

    /**
     * @brief Method to test NotifyEvent for related channel list is invoked properly.
     */
    @Test
    public void testNotifyEvent_relatedList() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_RELATED_CHANNEL_LIST, new ArrayList<>());
    }

    /**
     * @brief Method to test NotifyEvent for channel list change is invoked properly.
     */
    @Test
    public void testNotifyEvent_channelListChange() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT, null);
    }

    /**
     * @brief Method to test NotifyEvent for sxm service ready is invoked properly.
     */
    @Test
    public void testNotifyEvent_serviceReady() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY,
                        SiriusxmConstants.ServiceState.READY);
    }

    /**
     * @brief Method to test NotifyEvent for sxm subscription status is invoked properly.
     */
    @Test
    public void testNotifyEvent_subscibtionStatus() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE,
                        SiriusxmConstants.SubscriptionStatus.SUBSCRIBED);
    }

    /**
     * @brief Method to test NotifyEvent for sxm screen navigation is invoked properly.
     */
    @Test
    public void testNotifyEvent_screenNavigation() throws Exception {
        Bundle bundle = new Bundle();
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT, bundle);
    }

    /**
     * @brief Method to test NotifyEvent for sxm antenna state is invoked properly.
     */
    @Test
    public void testNotifyEvent_antennaState() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT, true);
    }

    /**
     * @brief Method to test NotifyEvent for sxm logo change is invoked properly.
     */
    @Test
    public void testNotifyEvent_logoChange() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE,
                        SiriusxmConstants.LogoItem.LIVE_CHANNEL);
    }

    /**
     * @brief Method to test NotifyEvent for sxm signal state change is invoked properly.
     */
    @Test
    public void testNotifyEvent_signalState() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE, true);
    }

    /**
     * @brief Method to test NotifyEvent for sxm direct tune logo change is invoked properly.
     */
    @Test
    public void testNotifyEvent_directTuneLogo() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        mSiriusxmPlayingModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_DIRECT_TUNE_LOGO_CHANGE,
                        SiriusxmConstants.LogoItem.LIVE_CHANNEL);
    }

    /**
     * @brief Method to test service status state.
     */
    @Test
    public void test_getServiceState() throws Exception {
        when(siriusxmHmiServiceInterface.getServiceState()).thenReturn(1);
        int result = mSiriusxmPlayingModelImpl.getServiceState();
        Assert.assertEquals(1, result);
        mSiriusxmPlayingModelImpl.getServiceState();
    }

    /**
     * @brief Method to test showSubscriptionModal method.
     */
    @Test
    public void test_showSubscriptionModal() throws Exception {
        when(siriusxmHmiServiceInterface.showSubscriptionModal()).thenReturn(1);
        int result = mSiriusxmPlayingModelImpl.showSubscriptionModal();
        Assert.assertEquals(1, result);
        mSiriusxmPlayingModelImpl.showSubscriptionModal();
    }

    /**
     * @brief Method to test getSubscriptionStatus method.
     */
    @Test
    public void test_getSubscriptionStatus() throws Exception {
        when(mSiriusxmPlayingModelImpl.
                getSiriusxmHmiData().getSubscriptionStatus()).thenReturn(1);
        int result = mSiriusxmPlayingModelImpl.getSubscriptionStatus();
        Assert.assertEquals(1, result);
        mSiriusxmPlayingModelImpl.getSubscriptionStatus();
    }

    /**
     * @brief Method to test getReplayToggleState method.
     */
    @Test
    public void test_getReplayToggleState() throws Exception {
        when(siriusxmHmiServiceInterface.getReplayToggleState()).thenReturn(true);
        boolean result = mSiriusxmPlayingModelImpl.getReplayToggleState();
        Assert.assertEquals(true, result);
        mSiriusxmPlayingModelImpl.getReplayToggleState();
    }

    /**
     * @brief Method to test setReplayToggleState method.
     */
    @Test
    public void test_setReplayToggleState() throws Exception {
        mSiriusxmPlayingModelImpl.setReplayToggleState(true);
        verify(siriusxmHmiServiceInterface, atLeastOnce()).setReplayToggleState(true);
    }

    /**
     * @brief Method to test setReplayToggleState method.
     */
    @Test
    public void test_setPlaybackPressed() throws Exception {
        mSiriusxmPlayingModelImpl.setPlaybackPressed(true);
        verify(siriusxmHmiData, atLeastOnce()).setPlaybackPressed(true);
    }

    /**
     * @brief Method to test getSubscribeStatusService().
     */
    @Test
    public void test_getSubscribeStatusService(){
        mSiriusxmPlayingModelImpl.getSubscribeStatusService();
    }

    /**
     * @brief Method to test tuneChannelWithStep().
     */
    @Test
    public void test_tuneChannelWithStep(){
        mSiriusxmPlayingModelImpl.tuneChannelWithStep(1,1);
    }

    /**
     * @brief Method to test tuneChannelWithStep().
     */
    @Test
    public void test_notifyEvent(){
        mSiriusxmPlayingModelImpl.notifyEvent(1,1);
    }

    /**
     * @brief Method to test cancelRelatedAsyncTask().
     */
    @Test
    public void test_cancelRelatedAsyncTask(){
        mSiriusxmPlayingModelImpl.cancelRelatedAsyncTask();
    }

    /**
     * @brief Method to test getStatusAsync().
     */
    @Test
    public void test_getStatusAsyncForRunning() throws Exception {
        when(mAsyncTask.getStatus()).thenReturn(AsyncTask.Status.RUNNING);
        Whitebox.invokeMethod(mSiriusxmPlayingModelImpl,"getStatusAsync",mAsyncTask);
    }

    /**
     * @brief Method to test getStatusAsync().
     */
    @Test
    public void test_getStatusAsyncForPending() throws Exception {
        when(mAsyncTask.getStatus()).thenReturn(AsyncTask.Status.PENDING);
        Whitebox.invokeMethod(mSiriusxmPlayingModelImpl,"getStatusAsync",mAsyncTask);
    }

    /**
     * @brief Method to test getStatusAsync().
     */
    @Test
    public void test_getStatusAsyncForFinished() throws Exception {
        when(mAsyncTask.getStatus()).thenReturn(AsyncTask.Status.FINISHED);
        Whitebox.invokeMethod(mSiriusxmPlayingModelImpl,"getStatusAsync",mAsyncTask);
    }

    /**
     * @brief Method to test processListComparison().
     */
    @Test
    public void test_processListComparison() throws Exception {
        Whitebox.invokeMethod(mSiriusxmPlayingModelImpl,"processListComparison",
                mChannelInfo,mChannelInfo);
    }

}