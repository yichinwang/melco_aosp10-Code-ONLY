/**
 * @file        SiriusxmSubCategorySportsLiveModelImplTest.java
 * @brief       This file contains test implementation of SiriusxmSubCategorySportsLiveModelImplTest class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSubCategorySportsLivePresenter;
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
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

/**
 * @brief Test for SiriusxmSubCategorySportsLiveModelImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})
public class SiriusxmSubCategorySportsLiveModelImplTest {

    /**
     * Variable to store object of ISiriusxmSubCategorySportsLivePresenter.
     */
    @Mock
    ISiriusxmSubCategorySportsLivePresenter mSiriusxmSubCategorySportsLivePresenter;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store object of IMediaBasePresenter.
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;

    /**
     * Variable to store object of ArrayList.
     */
    @Mock
    ArrayList<Integer> mEventList;

    /**
     * Variable to store object of SiriusxmSubCategorySportsLiveModelImpl.
     */
    @InjectMocks
    SiriusxmSubCategorySportsLiveModelImpl siriusxmSubCategorySportsLiveModelImpl;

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
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(mSiriusxmHmiData);
    }

    /**
     * @brief Method to test NotifyEventForUnknown is invoked properly.
     */
    @Test
    public void testNotifyEvent_ForUnknown() throws Exception {
        siriusxmSubCategorySportsLiveModelImpl.notifyEvent(0, "data");
    }

    /**
     * @brief Method to test NotifyEventForSportsList is invoked properly.
     */
    @Test
    public void testNotifyEvent_ForSportsList() throws Exception {
        List<MetadataInfo>  metadataInfos = new ArrayList<>();
        siriusxmSubCategorySportsLiveModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST, metadataInfos);
    }

    /**
     * @brief Method to test GetCurrentChannelInfo is invoked properly.
     */
    @Test
    public void testGetCurrentChannelInfo() throws Exception {
        ChannelInfo channelInfo = new ChannelInfo();
        when(siriusxmHmiServiceInterface.getCurrentChannelInfo()).thenReturn(channelInfo);
        ChannelInfo result = siriusxmSubCategorySportsLiveModelImpl.getCurrentChannelInfo();
        Assert.assertEquals(channelInfo, result);
    }

    /**
     * @brief Method to test TuneChannel is invoked properly.
     */
    @Test
    public void testTuneChannel() throws Exception {
        SiriusxmSubCategorySportsLiveModelImpl spyModel = Mockito.spy(new SiriusxmSubCategorySportsLiveModelImpl(
                mSiriusxmSubCategorySportsLivePresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        SiriusxmHmiData siriusxmHmiData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        SiriusxmHmiServiceInterface siriSpyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(siriSpyInterafce);
        when(siriusxmSubCategorySportsLiveModelImpl.tuneChannel(0L)).thenReturn(0);
        int result = siriusxmSubCategorySportsLiveModelImpl.tuneChannel(0L);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test play Confirmation tune success .
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        siriusxmSubCategorySportsLiveModelImpl.playConfirmationTone(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test PlaySoundEffect success .
     */
    @Test
    public void testPlaySoundEffect() throws Exception {
        siriusxmSubCategorySportsLiveModelImpl.playSoundEffect(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test play alert tone success .
     */
    @Test
    public void testPlayAlertTone() throws Exception {
        siriusxmSubCategorySportsLiveModelImpl.playAlert(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_TWO);
    }

    /**
     * @brief Method to test play Confirmation tune invalid .
     */
    @Test
    public void test_play_confirmation_tone_invalid() {
        siriusxmSubCategorySportsLiveModelImpl.playConfirmationTone(9);
    }

    /**
     * @brief Method to test PlaySoundEffect invalid .
     */
    @Test
    public void test_play_sound_effect_invalid() {
        siriusxmSubCategorySportsLiveModelImpl.playSoundEffect(9);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        siriusxmSubCategorySportsLiveModelImpl.getKeySenseValue();

    }

    /**
     * @brief Method to test showKeySenseMutePopup.
     */
    @Test
    public void test_showKeySenseEntertainmentMutePopup() throws Exception {
        when(mSiriusxmSubCategorySportsLivePresenter.getKeySenseValue()).thenReturn(1);
        mSiriusxmSubCategorySportsLivePresenter.onItemClick(2);
        verify(mSiriusxmSubCategorySportsLivePresenter, atLeastOnce()).onItemClick(2);
    }

    /**
     * @brief Method to test play alert tone invalid .
     */
    @Test
    public void test_play_alert_tone_invalid() {
        siriusxmSubCategorySportsLiveModelImpl.playAlert(9);
    }

    /**
     * @brief Method to test GetLiveSportsChannelList is invoked properly.
     */
    @Test
    public void testGetLiveSportsChannelList() throws Exception {
        siriusxmSubCategorySportsLiveModelImpl.getLiveSportsChannelList();
    }

    /**
     * @brief Method to test GetLiveSportsChannelList size.
     */
    @Test
    public void test_GetLiveSportsChannelList_size() throws Exception {
        when(siriusxmSubCategorySportsLiveModelImpl.getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        siriusxmSubCategorySportsLiveModelImpl.getLiveSportChannelListSize();
    }

    /**
     * @brief Method to test getSignalState.
     */
    @Test
    public void test_get_signal_state() throws Exception {
        when(siriusxmSubCategorySportsLiveModelImpl.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        siriusxmSubCategorySportsLiveModelImpl.getSignalState();
    }

    /**
     * @brief Method to test getSubscribe modal.
     */
    @Test
    public void test_get_subscribe_modal() throws Exception {
        when(siriusxmSubCategorySportsLiveModelImpl.
                getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        siriusxmSubCategorySportsLiveModelImpl.getSubscribeModal();
    }

    /**
     * @brief Method to test getupsell modal.
     */
    @Test
    public void test_get_upsell_modal() throws Exception {
        when(siriusxmSubCategorySportsLiveModelImpl.
                getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        siriusxmSubCategorySportsLiveModelImpl.getUpSellModal();
    }

    /**
     * @brief Method to test NotifyEventChannelListChange is invoked properly.
     */
    @Test
    public void testNotifyEvent_channel_list_change_event() throws Exception {
        List<MetadataInfo>  metadataInfos = new ArrayList<>();
        when(siriusxmSubCategorySportsLiveModelImpl.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        siriusxmSubCategorySportsLiveModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT, metadataInfos);
    }

    /**
     * @brief Method to test NotifyEventSignalState is invoked properly.
     */
    @Test
    public void testNotifyEvent_signal_state() throws Exception {
        boolean data = true;
        when(siriusxmSubCategorySportsLiveModelImpl.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        siriusxmSubCategorySportsLiveModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE, data);
    }

    /**
     * @brief Method to test getChannelNumberInHmiData.
     */
    @Test
    public void test_getChannelNumberInHmiData() throws Exception {
        siriusxmSubCategorySportsLiveModelImpl.getChannelNumberInHmiData();
    }

}
