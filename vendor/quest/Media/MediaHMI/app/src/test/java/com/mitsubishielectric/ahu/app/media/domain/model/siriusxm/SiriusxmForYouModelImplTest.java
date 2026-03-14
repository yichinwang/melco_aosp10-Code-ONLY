/**
 * @file        SiriusxmForYouModelImplTest.java
 * @brief       This file contains test implementation of SiriusxmForYouPresenterImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmForYouPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmForYouModelImplTest class.
 */

@RunWith(PowerMockRunner.class)
//@RunWith(RobolectricTestRunner.class)
//@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PrepareForTest({LogUtility.class,ServiceInterfaceManager.class,
        SiriusxmHmiServiceInterface.class,RadioHmiServiceInterface.class,
        SiriusxmForYouModelImpl.class, MediaKeySenseManager.class})
@Config(manifest = Config.NONE)
public class SiriusxmForYouModelImplTest {

    /**
     * Variable to store object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store object of RadioHmiServiceInterface.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store object of SiriusxmForYouModelImpl.
     */
    @InjectMocks
    SiriusxmForYouModelImpl siriusxmForYouModelImpl;

    /**
     * Variable to store object of ISiriusxmForYouPresenter.
     */
    @Mock
    ISiriusxmForYouPresenter mSiriusxmForYouPresenter;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData siriusxmHmiData;

    /**
     * Variable to store object of MediaHmiData.
     */
    @Mock
    MediaHmiData mediaHmiData;

    /**
     * LogUtility mock  Instance
     */
    @Mock
    private LogUtility mLogUtility;
    private MediaKeySenseManager mediaKeySenseManager;


    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaKeySenseManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        mediaKeySenseManager = mock(MediaKeySenseManager.class);
        when(MediaKeySenseManager.getInstance())
                .thenReturn(mediaKeySenseManager);
        MockitoAnnotations.initMocks(this);
        try {
            setPrivateField(mLogUtility, "mLogUtility");
            setPrivateField(mSiriusxmForYouPresenter, "mSiriusxmForYouPresenter");

        } catch (Exception e) {
            e.printStackTrace();
        }
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(siriusxmHmiData);
        when(ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()).thenReturn
                (mRadioHmiServiceInterface);
    }

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void testTuneChannel() throws Exception {
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(siriusxmForYouModelImpl.getRadioHmiData()).thenReturn(radioHmiData);
        SiriusxmHmiData siriusxmHmiData = Mockito.spy(new SiriusxmHmiData());
        when(siriusxmForYouModelImpl.getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(siriusxmForYouModelImpl.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprFieldRadio = RadioHmiServiceInterface.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyInterafce, stepExprFieldRadio, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(siriusxmForYouModelImpl.getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        int result = siriusxmForYouModelImpl.tuneChannel(0L);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetCurrentChannelInfo() throws Exception {
        ChannelInfo channelInfo = new ChannelInfo(0,
                0L,
                "channelName", "channelDescription", true);
        when(siriusxmForYouModelImpl.getCurrentChannelInfo()).thenReturn(channelInfo);
        ChannelInfo result = siriusxmForYouModelImpl.getCurrentChannelInfo();
        Assert.assertEquals(channelInfo , result);
    }

    @Test
    public void testGetImageUriString() throws Exception {
        Uri result = siriusxmForYouModelImpl.getImageUriString(0, 0L);
        Assert.assertEquals(null, result);
    }

    @Test
    public void testNotifyEvent() throws Exception {
        siriusxmForYouModelImpl.notifyEvent(0, "data");
    }

    @Test
    public void testGetForYouList() throws Exception {
        siriusxmForYouModelImpl.getForYouList();
    }
    /**
     * @brief Method to test  notify filteredChannelList is invoked properly.
     */
    @Test
    public void test_NotifyEvent_filteredChannelList() throws Exception {
        ChannelInfo channelInfo = new ChannelInfo();
        siriusxmForYouModelImpl.notifyEvent(56, channelInfo);
    }

    /**
     * @brief Method to test  notify default case is invoked properly.
     */
    @Test
    public void test_NotifyEvent_Unknown() throws Exception {
        ChannelInfo channelInfo = new ChannelInfo();
        siriusxmForYouModelImpl.notifyEvent(0, channelInfo);
    }

    /**
     * @brief Method to test getupsell modal.
     */
    @Test
    public void test_get_upsell_modal() throws Exception {
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        siriusxmForYouModelImpl.getUpSellModal();
    }

    /**
     * @brief Method to test subscribe modal.
     */
    @Test
    public void test_get_subscribe_modal() throws Exception {
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        siriusxmForYouModelImpl.getSubscribeModal();
    }

    /**
     * @brief Method to test signal state.
     */
    @Test
    public void test_get_signal_state() throws Exception {
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        siriusxmForYouModelImpl.getSignalState();
    }

    /**
     * @brief Method to test NotifyEventChannelListChange is invoked properly.
     */
    @Test
    public void testNotifyEvent_channel_list_change_event() throws Exception {
        List<MetadataInfo> metadataInfos = new ArrayList<>();
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmForYouModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT, metadataInfos);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        when(mediaKeySenseManager.getKeySenseEntertainmentMuteStatus())
                .thenReturn(1);
        int keySenseValue = siriusxmForYouModelImpl.getKeySenseValue();
        assertEquals(keySenseValue, 1);
    }

    /**
     * @brief Method to test NotifyEventSignalState is invoked properly.
     */
    @Test
    public void testNotifyEvent_signal_state() throws Exception {
        boolean data = true;
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmForYouModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE, data);
    }

    /**
     * @brief Method to test NotifyEventForYouList is invoked properly.
     */
    @Test
    public void testNotifyEvent_for_you_list() throws Exception {
        List<ForYouInfo> foryouList = new ArrayList<>();
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmForYouModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_FOR_YOU_LIST, foryouList);
    }

    /**
     * @brief Method to test play Confirmation tune success .
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        siriusxmForYouModelImpl.playConfirmationTone(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test PlaySoundEffect success .
     */
    @Test
    public void testPlaySoundEffect() throws Exception {
        siriusxmForYouModelImpl.playSoundEffect(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test play alert tone success .
     */
    @Test
    public void testPlayAlertTone() throws Exception {
        siriusxmForYouModelImpl.playAlert(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_TWO);
    }

    /**
     * @brief Method to test play Confirmation tune invalid .
     */
    @Test
    public void test_play_confirmation_tone_invalid() {
        siriusxmForYouModelImpl.playConfirmationTone(9);
    }

    /**
     * @brief Method to test PlaySoundEffect invalid .
     */
    @Test
    public void test_play_sound_effect_invalid() {
        siriusxmForYouModelImpl.playSoundEffect(9);
    }

    /**
     * @brief Method to test play alert tone invalid .
     */
    @Test
    public void test_play_alert_tone_invalid() {
        siriusxmForYouModelImpl.playAlert(9);
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly.
     */
    @Test
    public void testNotifyEvent_sportsBannerList() throws Exception {
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmForYouModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, new ArrayList<>());
    }


    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly
     *        with banner and for you channel list values.
     */
    @Test
    public void testNotifyEvent_sportsBannerList_withValues() throws Exception {
        List<ChannelInfo> bannerList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelNumber(5L);
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        channelInfo.setContextualBanner(SiriusxmConstants.SiriusxmGameState.FINAL);
        bannerList.add(channelInfo);
        List<ForYouInfo> foryouList = new ArrayList<>();
        ForYouInfo forYouInfo = new ForYouInfo();
        forYouInfo.setChannelNumber(5L);
        forYouInfo.setForYouTileType(SiriusXmConstants.SXM_MUSIC);
        forYouInfo.setContextualBanner(SiriusxmConstants.SiriusxmGameState.FINAL);
        forYouInfo.setIsSubscribed(true);
        forYouInfo.setIsUpSell(false);
        foryouList.add(forYouInfo);
        Field field = siriusxmForYouModelImpl.getClass()
                .getDeclaredField("mForYouChannelList");
        field.setAccessible(true);
        field.set(siriusxmForYouModelImpl, foryouList);
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmForYouModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, bannerList);
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly
     *        with null banner list.
     */
    @Test
    public void testNotifyEvent_sportsBannerList_null_bannerList() throws Exception {
        List<ForYouInfo> foryouList = new ArrayList<>();
        ForYouInfo forYouInfo = new ForYouInfo();
        forYouInfo.setChannelNumber(5L);
        forYouInfo.setForYouTileType(SiriusXmConstants.SXM_MUSIC);
        forYouInfo.setContextualBanner(SiriusxmConstants.SiriusxmGameState.FINAL);
        forYouInfo.setIsSubscribed(true);
        forYouInfo.setIsUpSell(false);
        foryouList.add(forYouInfo);
        Field field = siriusxmForYouModelImpl.getClass()
                .getDeclaredField("mForYouChannelList");
        field.setAccessible(true);
        field.set(siriusxmForYouModelImpl, foryouList);
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmForYouModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, null);
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly
     *        with null for you channel list.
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
        Field field = siriusxmForYouModelImpl.getClass()
                .getDeclaredField("mForYouChannelList");
        field.setAccessible(true);
        field.set(siriusxmForYouModelImpl, null);
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmForYouModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, mList);
    }
    /**
     * @brief Private Method to set private data member.
     */
    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField = siriusxmForYouModelImpl.getClass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(siriusxmForYouModelImpl,field);
    }

    /**
     * @brief Method to test getChannelNumberInHmiData.
     */
    @Test
    public void test_getChannelNumberInHmiData() throws Exception {
        when(siriusxmForYouModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmForYouModelImpl.getChannelNumberInHmiData();
    }

    /**
     * @brief Method to test getTabIndex.
     */
    @Test
    public void test_getTabIndex() throws Exception {
        when(siriusxmForYouModelImpl.
                getMediaHmiData()).thenReturn(mediaHmiData);
        siriusxmForYouModelImpl.getTabIndex();
    }

}
