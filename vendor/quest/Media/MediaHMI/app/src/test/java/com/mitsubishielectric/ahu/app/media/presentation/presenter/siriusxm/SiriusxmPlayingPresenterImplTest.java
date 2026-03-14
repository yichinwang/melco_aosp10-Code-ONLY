/**
 * @file       SiriusxmPlayingPresenterImplTest.java
 * @brief      This file contains test implementation of SiriusxmPlayingPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.content.ComponentName;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.BuildConfig;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmPlayingModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmPopupModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmPlayingView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmPlayingFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmPlayingPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
@Config(constants = BuildConfig.class)
@PrepareForTest({ServiceInterfaceManager.class, Log.class, LogUtility.class})
public class SiriusxmPlayingPresenterImplTest {
    /**
     * variable to store object of SiriusxmPlayingPresenterImpl.
     */
    @InjectMocks
    SiriusxmPlayingPresenterImpl mSiriusxmPlayingPresenterImpl;

    /**
     * variable to store mock object of ISiriusxmPlayingView.
     */
    @Mock
    ISiriusxmPlayingView mISiriusxmPlayingView;

    /**
     * Variable to store ChannelInfo.
     */
    @Mock
    ChannelInfo mChannelInfo;

    /**
     * Variable to store SiriusxmPlayingModelImpl.
     */
    SiriusxmPlayingModelImpl mSiriusxmPlayingModel;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    private ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store mock object of channelInfoList.
     */
    @Mock
    List<ChannelInfo> channelInfoList;

    /**
     * Variable to store mock object of metaData.
     */
    @Mock
    MetaData metaData;

    /**
     * Variable to store mock object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData mSiriusxmHmiData;

    /**
     * @brief Method to invoke constructor of SiriusxmPlayingPresenterImpl
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mSiriusxmPlayingModel = new SiriusxmPlayingModelImpl(mSiriusxmPlayingPresenterImpl);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(mSiriusxmHmiData);

    }

    /**
     * @brief Method to test onNotifyChannelChange().
     */
    @Test
    public void test_onNotifyChannelChange() {
        mSiriusxmPlayingPresenterImpl.onNotifyChannelChange(mChannelInfo);
    }

    /**
     * @brief Method to test showSubscriptionModal() for valid.
     */
    @Test
    public void test_showSubscriptionModal_ForValid() {
        when(mSiriusxmPlayingPresenterImpl.showSubscriptionModal())
                .thenReturn(SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS,
                mSiriusxmPlayingPresenterImpl.showSubscriptionModal());

    }

    /**
     * @brief Method to test checkSubscriptionStatus() for Subscribed.
     */
    @Test
    public void test_checkSubscriptionStatus_ForSubscribed() {
        when(mSiriusxmPlayingPresenterImpl.showSubscriptionModal())
                .thenReturn(SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS,
                mSiriusxmPlayingPresenterImpl.showSubscriptionModal());

    }

    /**
     * @brief Method to test startTimer() for progress bar.
     */
    @Test
    public void test_startTimer() {
        mSiriusxmPlayingPresenterImpl.startTimer();
    }

    /**
     * @brief Method to test killTimer() for progress bar.
     */
    @Test
    public void test_killTimer() {
        mSiriusxmPlayingPresenterImpl.killTimer();
    }

    /**
     * @brief Method to test onNotifyChannelChange() for UnSubscribed.
     */
    @Test
    public void test_onNotifyChannelChange_For_UnSubscribed() {
        mSiriusxmPlayingPresenterImpl.onNotifyChannelChange(mChannelInfo);
    }

    /**
     * @brief Method to test onNotifyChannelChange() for Subscribed.
     */
    @Test
    public void test_onNotifyChannelChange_For_Subscribed() {
        when(mSiriusxmPlayingModel.getSubscriptionStatus()).thenReturn(SiriusxmConstants
                .SubscriptionStatus.SUBSCRIBED);
        mSiriusxmPlayingPresenterImpl.onNotifyChannelChange(mChannelInfo);
    }

    /**
     * @brief Method to test onNotifyChannelChange() for NotSubscribed.
     */
    @Test
    public void test_onNotifyChannelChange_For_NotSubscribed() {
        when(mSiriusxmPlayingModel.getSubscriptionStatus()).thenReturn(SiriusxmConstants
                .SubscriptionStatus.NOT_SUBSCRIBED);
        mSiriusxmPlayingPresenterImpl.onNotifyChannelChange(mChannelInfo);
    }

    /**
     * @brief Method to test getSubscribeStatusService.
     */
    @Test
    public void test_getSubscribeStatusService() {
        mSiriusxmPlayingPresenterImpl.getSubscribeStatusService();
    }

    /**
     * @brief Method to test onNotifySubscriptionStatusChange.
     */
    @Test
    public void test_onNotifySubscriptionStatusChange() {
        mSiriusxmPlayingPresenterImpl.onNotifySubscriptionStatusChange(1);
    }

    /**
     * @brief Method to test sxmScreenNavigationEvent.
     */
    @Test
    public void test_sxmScreenNavigationEvent() {
        String screen = "screen";
        mSiriusxmPlayingPresenterImpl.sxmScreenNavigationEvent(screen);
    }

    /**
     * @brief Method to test onNotifyAntennaStateChangeEvent.
     */
    @Test
    public void test_onNotifyAntennaStateChangeEvent() {
        mSiriusxmPlayingPresenterImpl.onNotifyAntennaStateChangeEvent(true);
    }

    /**
     * @brief Method to test onNotifyLogoUpdateEvent.
     */
    @Test
    public void test_onNotifyLogoUpdateEvent() {
        mSiriusxmPlayingPresenterImpl.onNotifyLogoUpdateEvent(1);
    }

    /**
     * @brief Method to test setReplayToggleState.
     */
    @Test
    public void test_setReplayToggleState() {
        mSiriusxmPlayingPresenterImpl.setReplayToggleState(true);
    }

    /**
     * @brief Method to test getReplayToggleState.
     */
    @Test
    public void test_getReplayToggleState() {
        mSiriusxmPlayingPresenterImpl.getReplayToggleState();
    }

    /**
     * @brief Method to test onNotifySignalStateChangeEvent.
     */
    @Test
    public void test_onNotifySignalStateChangeEvent() {
        mSiriusxmPlayingPresenterImpl.onNotifySignalStateChangeEvent(true);
    }

    /**
     * @brief Method to test onNotifyDirectTuneLogoUpdateEvent.
     */
    @Test
    public void test_onNotifyDirectTuneLogoUpdateEvent() {
        mSiriusxmPlayingPresenterImpl.onNotifyDirectTuneLogoUpdateEvent();
    }

    /**
     * @brief Method to test onNotifyChannelListChange.
     */
    @Test
    public void test_onNotifyChannelListChange() {
        mSiriusxmPlayingPresenterImpl.onNotifyChannelListChange();
    }

    /**
     * @brief Method to test onNotifyRelatedListApiError.
     */
    @Test
    public void test_onNotifyRelatedListApiError() {
        mSiriusxmPlayingPresenterImpl.onNotifyRelatedListApiError();
    }

    /**
     * @brief Method to test cancelRelatedAsyncTask.
     */
    @Test
    public void test_cancelRelatedAsyncTask() {
        mSiriusxmPlayingPresenterImpl.cancelRelatedAsyncTask();
    }

    /**
     * @brief Method to test onNotifyFaultEvent.
     */
    @Test
    public void test_onNotifyFaultEvent() {
        mSiriusxmPlayingPresenterImpl.onNotifyFaultEvent(1);
    }

    /**
     * @brief Method to test tuneChannelWithStep.
     */
    @Test
    public void test_tuneChannelWithStep() {
        mSiriusxmPlayingPresenterImpl.tuneChannelWithStep(1,1);
    }

    /**
     * @brief Method to test onNotifyServiceStateReady.
     */
    @Test
    public void test_onNotifyServiceStateReady() {
        mSiriusxmPlayingPresenterImpl.onNotifyServiceStateReady(1);
    }

    /**
     * @brief Method to test enableRelatedIcon.
     */
    @Test
    public void test_enableRelatedIcon() {
        mSiriusxmPlayingPresenterImpl.enableRelatedIcon();
    }

    /**
     * @brief Method to test setPlaybackPressed.
     */
    @Test
    public void test_setPlaybackPressed() {
        mSiriusxmPlayingPresenterImpl.setPlaybackPressed(true);
    }

    /**
     * @brief Method to test onNotifyRelatedChannelList.
     */
    @Test
    public void test_onNotifyRelatedChannelList() {
        mSiriusxmPlayingPresenterImpl.onNotifyRelatedChannelList(channelInfoList);
    }

    /**
     * @brief Method to test onNotifyDirectTuneLiveMetaData.
     */
    @Test
    public void test_onNotifyDirectTuneLiveMetaData() {
        mSiriusxmPlayingPresenterImpl.onNotifyDirectTuneLiveMetaData(metaData);
    }

}