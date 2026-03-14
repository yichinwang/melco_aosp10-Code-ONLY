/**
 * @file      SiriusxmPlaybackControlModelImplTest.java
 * @brief     This file contains test implementation of SiriusxmPlaybackControlModelImpl class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPlaybackControlPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmPlaybackControlModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})
public class SiriusxmPlaybackControlModelImplTest {

    /**
     * variable to store mock object of ISiriusxmPlaybackControlPresenter.
     */
    @Mock
    private ISiriusxmPlaybackControlPresenter mSiriusxmPlaybackControlPresenter;

    /**
     * variable to store invalid value.
     */
    private int INVALID_VALUE = -1;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    private SiriusxmHmiData siriusxmHmiData;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store SiriusxmPlaybackControlModelImpl.
     */
    SiriusxmPlaybackControlModelImpl siriusxmPlaybackControlModel;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store MetadataInfo.
     */
    @Mock
    MetadataInfo mMetadataInfo;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        siriusxmPlaybackControlModel = new SiriusxmPlaybackControlModelImpl(mSiriusxmPlaybackControlPresenter);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(siriusxmHmiData);
    }

    /**
     * @brief Method to test seek() with next.
     */
    @Test
    public void test_seek_next() {

        SiriusxmPlaybackControlModelImpl spyModel =
                Mockito.spy(new SiriusxmPlaybackControlModelImpl(mSiriusxmPlaybackControlPresenter));
        SiriusxmHmiServiceInterface spyInterafce =
                Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));

        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.seek(Constants.SkipDirection.NEXT, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(spyInterafce, times(1)).
                seek(Constants.SkipDirection.NEXT, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
    }

    /**
     * @brief Method to test seek() with prev.
     */
    @Test
    public void test_seek_prev() {
        SiriusxmPlaybackControlModelImpl spyModel =
                Mockito.spy(new SiriusxmPlaybackControlModelImpl(mSiriusxmPlaybackControlPresenter));
        SiriusxmHmiServiceInterface spyInterafce =
                Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));

        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.seek(Constants.SkipDirection.PREV, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(spyInterafce, times(1)).
                seek(Constants.SkipDirection.PREV, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
    }

    /**
     * @brief Method to test seek() with Invalid case.
     */
    @Test
    public void test_seek_invalid() {
        SiriusxmPlaybackControlModelImpl spyModel =
                Mockito.spy(new SiriusxmPlaybackControlModelImpl(mSiriusxmPlaybackControlPresenter));
        SiriusxmHmiServiceInterface spyInterafce =
                Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));

        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.seek(INVALID_VALUE, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(spyInterafce, times(1)).
                seek(INVALID_VALUE, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
    }

    /**
     * @brief Method to test play Confirmation tune success .
     */
    @Test
    public void test_play_confirmation_tone() {
        siriusxmPlaybackControlModel.playConfirmationTone(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test PlaySoundEffect success .
     */
    @Test
    public void test_play_sound_effect() {
        siriusxmPlaybackControlModel.playSoundEffect(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        siriusxmPlaybackControlModel.getKeySenseValue();
    }

    /**
     * @brief Method to test play alert tone success .
     */
    @Test
    public void test_play_alert_tone() {
        siriusxmPlaybackControlModel.playAlert(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_TWO);
    }

    /**
     * @brief Method to test play Confirmation tune invalid .
     */
    @Test
    public void test_play_confirmation_tone_invalid() {
        siriusxmPlaybackControlModel.playConfirmationTone(9);
    }

    /**
     * @brief Method to test PlaySoundEffect invalid .
     */
    @Test
    public void test_play_sound_effect_invalid() {
        siriusxmPlaybackControlModel.playSoundEffect(9);
    }

    /**
     * @brief Method to test play alert tone invalid .
     */
    @Test
    public void test_play_alert_tone_invalid() {
        siriusxmPlaybackControlModel.playAlert(9);
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_PLAY_STATE.
     */
    @Test
    public void test_notifyEvent_meta_data() {
        siriusxmPlaybackControlModel.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_PLAY_STATE, 1);
        verify(mSiriusxmPlaybackControlPresenter, times(1))
                .onNotifyPlayState(1);
    }

    /**
     * @brief Method to test notifyEvent() with default.
     */
    @Test
    public void test_notifyEvent_default() {
        siriusxmPlaybackControlModel.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE, 1);
    }

    /**
     * @brief Method to test requestPlayState for verify.
     */
    @Test
    public void test_requestPlayState_ForVerify() {
        siriusxmPlaybackControlModel.requestPlayState(SiriusxmConstants.PlayState.PLAY);
        verify(siriusxmHmiServiceInterface, atLeastOnce()).requestPlayState(SiriusxmConstants.PlayState.PLAY);
    }

    /**
     * @brief Method to test requestPlayState for success.
     */
    @Test
    public void test_requestPlayState_ForSuccess() {
        when(siriusxmPlaybackControlModel.requestPlayState(SiriusxmConstants.PlayState.PLAY)).thenReturn(SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS, siriusxmPlaybackControlModel
                .requestPlayState(SiriusxmConstants.PlayState.PLAY));
    }

    /**
     * @brief Method to test getCurrentPlayState for verify.
     */
    @Test
    public void test_getCurrentPlayState_ForVerify() {
        siriusxmPlaybackControlModel.getCurrentPlayState();
        verify(siriusxmHmiServiceInterface, atLeastOnce()).getCurrentPlayState();
    }

    /**
     * @brief Method to test getCurrentPlayState for success.
     */
    @Test
    public void test_getCurrentPlayState_ForSuccess() {
        when(siriusxmPlaybackControlModel.getCurrentPlayState()).thenReturn(SiriusxmConstants.PlayState.PLAY);
        assertEquals(SiriusxmConstants.PlayState.PLAY, siriusxmPlaybackControlModel
                .getCurrentPlayState());
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_SIRIUSXM_METADATA.
     */
    @Test
    public void test_notifyEvent_meta_data_change() {
        siriusxmPlaybackControlModel.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_METADATA, mMetadataInfo);
        verify(mSiriusxmPlaybackControlPresenter, times(1)).onNotifyMetaDataChange(mMetadataInfo);
    }

    /**
     * @brief Method to test setPlaybackPressed() for true.
     */
    @Test
    public void test_setPlaybackPressed_ForTrue() {
        siriusxmPlaybackControlModel.setPlaybackPressed(true);
        verify(siriusxmHmiData, atLeastOnce()).setPlaybackPressed(true);
    }

    /**
     * @brief Method to test getCurrentMetadataInfo() for valid.
     */
    @Test
    public void test_getCurrentMetadataInfo_ForValid() {
        when(siriusxmPlaybackControlModel.getCurrentMetadataInfo()).thenReturn(mMetadataInfo);
        assertEquals(mMetadataInfo, siriusxmPlaybackControlModel.getCurrentMetadataInfo());
    }

    /**
     * @brief Method to test getNowPlayUpdateReceiveFlag.
     */
    @Test
    public void test_getNowPlayUpdateReceiveFlag() {
        siriusxmPlaybackControlModel.getNowPlayUpdateReceiveFlag();
    }

    /**
     * @brief Method to test getCurrentChannelIndex.
     */
    @Test
    public void test_getCurrentChannelIndex() {
        siriusxmPlaybackControlModel.getCurrentChannelIndex();
    }

    /**
     * @brief Method to test getCurrentChannelIndexFromEmma.
     */
    @Test
    public void test_getCurrentChannelIndexFromEmma() {
        siriusxmPlaybackControlModel.getCurrentChannelIndexFromEmma();
    }

    /**
     * @brief Method to test nearChannelFinder.
     */
    @Test
    public void test_nearChannelFinder() {
        siriusxmPlaybackControlModel.nearChannelFinder(1);
        verify(siriusxmHmiData, atLeastOnce()).getChannelList();
    }

    /**
     * @brief Method to test getCurrentChannelInfo.
     */
    @Test
    public void test_getCurrentChannelInfo() {
        siriusxmPlaybackControlModel.getCurrentChannelInfo();
    }

}