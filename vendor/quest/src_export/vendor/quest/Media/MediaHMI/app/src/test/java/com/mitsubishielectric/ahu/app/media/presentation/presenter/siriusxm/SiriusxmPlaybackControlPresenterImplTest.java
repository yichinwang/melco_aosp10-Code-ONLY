/**
 * @file       SiriusxmPlaybackControlPresenterImplTest.java
 * @brief      This file contains test implementation of SiriusxmPlaybackControlPresenterImpl class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmPlaybackControlModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmPlaybackControlView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmPlaybackControlPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
public class SiriusxmPlaybackControlPresenterImplTest {

    /**
     * variable to store mock object of SiriusxmPlaybackControlModelImpl.
     */
    @Mock
    SiriusxmPlaybackControlModelImpl mSiriusxmPlaybackControlModel;

    /**
     * variable to store mock object of SiriusxmPlaybackControlPresenterImpl.
     */
    @InjectMocks
    SiriusxmPlaybackControlPresenterImpl mSiriusxmPlaybackControlPresenterImpl;

    /**
     * Variable to store mock object of ISiriusxmPlaybackControlView.
     */
    @Mock
    ISiriusxmPlaybackControlView mSiriusxmPlaybackControlView;

    /**
     * Variable to store MetadataInfo.
     */
    @Mock
    MetadataInfo metadataInfo;

    /**
     * variable to store invalid value.
     */
    int INAVLID_VALUE = -1;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test seek() with next.
     */
    @Test
    public void test_seek_next() {
        when(mSiriusxmPlaybackControlModel.getCurrentMetadataInfo()).thenReturn(metadataInfo);
        when(metadataInfo.isForwardSkipAllowed()).thenReturn(true);
        mSiriusxmPlaybackControlPresenterImpl.
                seek(SiriusxmConstants.TimeShift.FORWARD, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(mSiriusxmPlaybackControlModel, times(1)).
                seek(SiriusxmConstants.TimeShift.FORWARD,SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
    }

    /**
     * @brief Method to test seek() with invalid.
     */
    @Test
    public void test_seek_next_invalid() {
        mSiriusxmPlaybackControlPresenterImpl.
                seek(INAVLID_VALUE,SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(mSiriusxmPlaybackControlModel, times(1)).
                setPlaybackPressed(true);
    }

    /**
     * @brief Method to test seek() with prev.
     */
    @Test
    public void test_seek_prev() {
        when(mSiriusxmPlaybackControlModel.getCurrentMetadataInfo()).thenReturn(metadataInfo);
        when(metadataInfo.isBackwardSkipAllowed()).thenReturn(true);
        mSiriusxmPlaybackControlPresenterImpl.
                seek(SiriusxmConstants.TimeShift.BACKWARD,SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(mSiriusxmPlaybackControlModel, times(1)).
                seek(SiriusxmConstants.TimeShift.BACKWARD,SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
    }

    /**
     * @brief Method to test play Confirmation tune success .
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        mSiriusxmPlaybackControlPresenterImpl.playConfirmationTone(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test PlaySoundEffect success .
     */
    @Test
    public void testPlaySoundEffect() throws Exception {
        mSiriusxmPlaybackControlPresenterImpl.playSoundEffect(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test play alert tone success .
     */
    @Test
    public void testPlayAlertTone() throws Exception {
        mSiriusxmPlaybackControlPresenterImpl.playAlert(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        mSiriusxmPlaybackControlPresenterImpl.getKeySenseValue();
    }

    /**
     * @brief Method to test play Confirmation tune invalid .
     */
    @Test
    public void test_play_confirmation_tone_invalid() {
        mSiriusxmPlaybackControlPresenterImpl.playConfirmationTone(9);
    }

    /**
     * @brief Method to test PlaySoundEffect invalid .
     */
    @Test
    public void test_play_sound_effect_invalid() {
        mSiriusxmPlaybackControlPresenterImpl.playSoundEffect(9);
    }

    /**
     * @brief Method to test play alert tone invalid .
     */
    @Test
    public void test_play_alert_tone_invalid() {
        mSiriusxmPlaybackControlPresenterImpl.playAlert(9);
    }


    /**
     * @brief Method to test onNotifyPlayState for verify.
     */
    @Test
    public void test_onNotifyPlayState_ForVerify() {
        mSiriusxmPlaybackControlPresenterImpl.onNotifyPlayState(SiriusxmConstants.PlayState.PLAY);
        verify(mSiriusxmPlaybackControlView, times(1)).
                onNotifyPlayState(SiriusxmConstants.PlayState.PLAY);
    }

    /**
     * @brief Method to test onNotifyPlayState for pause.
     */
    @Test
    public void test_onNotifyPlayState_ForPause() {
        mSiriusxmPlaybackControlPresenterImpl.onNotifyPlayState(SiriusxmConstants.PlayState.PAUSE);
        verify(mSiriusxmPlaybackControlView, times(1)).
                onNotifyPlayState(SiriusxmConstants.PlayState.PAUSE);
    }

    /**
     * @brief Method to test requestPlayState for verify.
     */
    @Test
    public void test_requestPlayState_ForVerify() {
        mSiriusxmPlaybackControlPresenterImpl.requestPlayState(SiriusxmConstants.PlayState.PLAY);
        verify(mSiriusxmPlaybackControlModel, times(1))
                .requestPlayState(SiriusxmConstants.PlayState.PLAY);
    }

    /**
     * @brief Method to test requestPlayState for pause.
     */
    @Test
    public void test_requestPlayState_ForPause() {
        mSiriusxmPlaybackControlPresenterImpl.requestPlayState(SiriusxmConstants.PlayState.PAUSE);
        verify(mSiriusxmPlaybackControlModel, times(1))
                .requestPlayState(SiriusxmConstants.PlayState.PAUSE);
    }

    /**
     * @brief Method to test getCurrentPlayState for Play.
     */
    @Test
    public void test_getCurrentPlayState_ForPlay() {
        when(mSiriusxmPlaybackControlModel.getCurrentPlayState()).
                thenReturn(SiriusxmConstants.PlayState.PLAY);
        assertEquals(SiriusxmConstants.PlayState.PLAY, mSiriusxmPlaybackControlPresenterImpl
                .getCurrentPlayState());
    }

    /**
     * @brief Method to test getCurrentPlayState for Pause.
     */
    @Test
    public void test_getCurrentPlayState_ForPause() {
        when(mSiriusxmPlaybackControlModel.getCurrentPlayState()).
                thenReturn(SiriusxmConstants.PlayState.PAUSE);
        assertEquals(SiriusxmConstants.PlayState.PAUSE, mSiriusxmPlaybackControlPresenterImpl
                .getCurrentPlayState());
    }

    /**
     * @brief Method to test onNotifyMetaDataChange() for skip
     *        forward not allowed.
     */
    @Test
    public void test_onNotifyMetaDataChange_ForSkipForwardNot() {
        when(metadataInfo.isForwardSkipAllowed()).thenReturn(false);
        mSiriusxmPlaybackControlPresenterImpl.onNotifyMetaDataChange(metadataInfo);
        verify(mSiriusxmPlaybackControlView, atLeastOnce()).showLiveIcon();
    }

    /**
     * @brief Method to test onNotifyMetaDataChange() for skip
     *        backward not allowed.
     */
    @Test
    public void test_onNotifyMetaDataChange_ForSkipBackWardNot() {
        when(metadataInfo.isBackwardSkipAllowed()).thenReturn(false);
        when(metadataInfo.isForwardSkipAllowed()).thenReturn(true);
        mSiriusxmPlaybackControlPresenterImpl.onNotifyMetaDataChange(metadataInfo);
        verify(mSiriusxmPlaybackControlView, atLeastOnce()).disableSkipBackward();
    }

    /**
     * @brief Method to test onNotifyMetaDataChange() for skip
     *        forward allowed.
     */
    @Test
    public void test_onNotifyMetaDataChange_ForSkipForwardOk() {
        when(metadataInfo.isBackwardSkipAllowed()).thenReturn(true);
        when(metadataInfo.isForwardSkipAllowed()).thenReturn(true);
        mSiriusxmPlaybackControlPresenterImpl.onNotifyMetaDataChange(metadataInfo);
        verify(mSiriusxmPlaybackControlView, atLeastOnce()).showSkipForward();
    }

    /**
     * @brief Method to test getForwardButtonStatus() for verify.
     */
    @Test
    public void test_getForwardButtonStatus_ForVerify() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = mSiriusxmPlaybackControlPresenterImpl.getClass().getDeclaredField
                ("mMetadataInfo");
        privateField.setAccessible(true);
        privateField.set(mSiriusxmPlaybackControlPresenterImpl, metadataInfo);
        when(metadataInfo.isForwardSkipAllowed()).thenReturn(false);
        mSiriusxmPlaybackControlPresenterImpl.getForwardButtonStatus();
        verify(mSiriusxmPlaybackControlView, atLeastOnce()).showLiveIcon();
    }

    /**
     * @brief Method to test getForwardButtonStatus() for skip forward.
     */
    @Test
    public void test_getForwardButtonStatus_ForSkipForward() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = mSiriusxmPlaybackControlPresenterImpl.getClass().getDeclaredField
                ("mMetadataInfo");
        privateField.setAccessible(true);
        privateField.set(mSiriusxmPlaybackControlPresenterImpl, metadataInfo);
        when(metadataInfo.isForwardSkipAllowed()).thenReturn(true);
        mSiriusxmPlaybackControlPresenterImpl.getForwardButtonStatus();
        verify(mSiriusxmPlaybackControlView, atLeastOnce()).showSkipForward();
    }

    /**
     * @brief Method to test seek() for skip forward.
     */
    @Test
    public void test_seek_ForSkipForward() throws NoSuchFieldException, IllegalAccessException {
        when(mSiriusxmPlaybackControlModel.getCurrentMetadataInfo()).thenReturn(metadataInfo);
        when(metadataInfo.isForwardSkipAllowed()).thenReturn(true);
        mSiriusxmPlaybackControlPresenterImpl.seek(SiriusxmConstants.TimeShift.FORWARD, 1);
        verify(mSiriusxmPlaybackControlModel, atLeastOnce()).seek(SiriusxmConstants.TimeShift.FORWARD, 1);
    }

    /**
     * @brief Method to test seek() for showing live icon.
     */
    @Test
    public void test_seek_ForShowLiveIcon() throws NoSuchFieldException, IllegalAccessException {
        when(mSiriusxmPlaybackControlModel.getCurrentMetadataInfo()).thenReturn(metadataInfo);
        when(metadataInfo.isForwardSkipAllowed()).thenReturn(false);
        mSiriusxmPlaybackControlPresenterImpl.seek(SiriusxmConstants.TimeShift.FORWARD, 1);
        verify(mSiriusxmPlaybackControlView).showLiveIcon();
    }

    /**
     * @brief Method to test seek() for skip backward not allowed.
     */
    @Test
    public void test_seek_SkipBackward() throws NoSuchFieldException, IllegalAccessException {
        when(mSiriusxmPlaybackControlModel.getCurrentMetadataInfo()).thenReturn(metadataInfo);
        when(metadataInfo.isBackwardSkipAllowed()).thenReturn(false);
        mSiriusxmPlaybackControlPresenterImpl.seek(SiriusxmConstants.TimeShift.BACKWARD, 1);
        verify(mSiriusxmPlaybackControlView, atLeastOnce()).disableSkipBackward();
    }

    /**
     * @brief Method to test seek() for skip backward .
     */
    @Test
    public void test_seek_ForSkipBackward() throws NoSuchFieldException, IllegalAccessException {
        when(mSiriusxmPlaybackControlModel.getCurrentMetadataInfo()).thenReturn(metadataInfo);
        when(metadataInfo.isBackwardSkipAllowed()).thenReturn(true);
        mSiriusxmPlaybackControlPresenterImpl.seek(SiriusxmConstants.TimeShift.BACKWARD, 1);
        verify(mSiriusxmPlaybackControlModel, atLeastOnce()).seek(SiriusxmConstants.TimeShift.BACKWARD, 1);
    }
}