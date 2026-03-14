/**
 * @file SettingsPresenterImplTest.java
 * @brief This file contains test implementation of SettingPresenterImpl class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen P G
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.model.ISettingsModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;


/**
 * @brief Test for SettingsPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
public class SettingsPresenterImplTest extends MediaBaseTest  {

    /**
     * Variable to store mock object of ISettingsView
     */
    @Mock
    ISettingsView mSettingView;

    /**
     * Variable to store object of negative boundary
     */
    private static final int NEGATIVE_BOUNDARY = -10;

    /**
     * Variable to store object of positive boundary
     */
    private static final int POSITIVE_BOUNDARY = 10;

    /**
     * Variable to store mock object of SettingsPresenterImpl
     */

    SettingsPresenterImpl mSettingsPresenter;

    /**
     * Variable to store mock object of ISettingsModel
     */
    @Mock
    private ISettingsModel mSettingsModel;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store the mock object of Balance/Fade.
     */
    @Mock
    BalanceFadeValues mBalanceFadeValues;

    /**
     * Variable to store mock object of SoundSettingAdjust
     */
    @Mock
    SoundSettingAdjust mSourceSettingsAdjest;

    /**
     * Variable to store mock object of EqualizerValues
     */
    @Mock
    EqualizerValues mEqualizerValues;

    /**
     * Variable to store mock object of SportsTeamAlertInfo list
     */
    List<SportsTeamAlertInfo> mSportsTeamAlertInfoList;

    /**
     * Variable to store mock object of SportsTeamAlertInfo
     */
    @Mock
    SportsTeamAlertInfo mSportsTeamAlertInfo;

    /**
     * Variable to store mock object of LeagueInfo list
     */
    List<LeagueInfo> mLeagueInfoList;

    /**
     * Variable to store mock object of LeagueInfo
     */
    @Mock
    LeagueInfo mLeagueInfo;


    /**
     * @brief Method to be called before a test case
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mSportsTeamAlertInfoList=new ArrayList<>();
        mSportsTeamAlertInfoList.add(mSportsTeamAlertInfo);
        mLeagueInfoList=new ArrayList<>();
        mLeagueInfoList.add(mLeagueInfo);

        mSettingsPresenter = new SettingsPresenterImpl(mSettingView);
        FieldSetter.setField(mSettingsPresenter,mSettingsPresenter.getClass().getDeclaredField("mSettingsModel"),mSettingsModel);
    }

    /**
     * @brief Method to test onNotifySourceChange
     */
    @Test
    public void test_onNotifySourceChange() {
        mSettingsPresenter.onNotifySourceStateChange(mSourceStateInfo);
        verify(mSettingView, times(1)).
                onNotifySourceStateChange(mSourceStateInfo);
    }

    /**
     * @brief Method to test getAvailableSettingCategory
     */
    @Test
    public void test_getAvailableSettingsListCategory() {
        mSettingsPresenter.getAvailableSettingsListCategory();
        verify(mSettingsModel, times(1)).
                getAvailableSettingsListCategory();
    }

    /**
     * @brief Method to test getBalanceFadeSettings
     */
    @Test
    public void test_getBalanceFadeSettings() {
        when(mSettingsModel.getBalanceFadeSettings()).thenReturn(mBalanceFadeValues);
        assertEquals(mBalanceFadeValues, mSettingsPresenter.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test getBalanceFadeSettings with null
     */
    @Test
    public void test_getBalanceFadeSettings_null() {
        BalanceFadeValues balanceFadeValues = null;
        when(mSettingsModel.getBalanceFadeSettings()).thenReturn(balanceFadeValues);
        assertEquals(balanceFadeValues, mSettingsPresenter.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test setBalanceFadeSettings
     */
    @Test
    public void test_setBalanceFadeSettings() {
        mSettingsPresenter.setBalanceFadeSettings(mBalanceFadeValues);
        verify(mSettingsModel, times(1)).
                setBalanceFadeSettings(mBalanceFadeValues);
    }

    /**
     * @brief Method to test setBalanceFadeSettings with null
     */
    @Test
    public void test_setBalanceFadeSettings_null() {
        BalanceFadeValues balanceFadeValues = null;
        mSettingsPresenter.setBalanceFadeSettings(balanceFadeValues);
        verify(mSettingsModel, times(1)).
                setBalanceFadeSettings(balanceFadeValues);
    }

    /**
     * @brief Method to test getSpeedAdjustedVolSetting
     */
    @Test
    public void test_getSpeedAdjustedVolSetting() {
        mSettingsPresenter.getSpeedAdjustedVolSetting();
        verify(mSettingsModel, times(1)).
                getSpeedAdjustedVolSetting();
    }

    /**
     * @brief Method to test getSurroundSetting
     */
    @Test
    public void test_getSurroundSoundSettings() {
        mSettingsPresenter.getSurroundSoundSettings();
        verify(mSettingsModel, times(1)).
                getSurroundSoundSettings();
    }

    /**
     * @brief Method to test onNotifySurroundSoundChange with available
     */
    @Test
    public void test_onNotifySurroundSoundChange_available() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(Constants
                .SurroundStatus.AVAILABLE);
        verify(mSettingView, times(1)).onNotifySpeedAdjustedVolumeChange(
                Constants.SurroundStatus.AVAILABLE);
    }

    /**
     * @brief Method to test onNotifySurroundSoundChange with not available
     */
    @Test
    public void test_onNotifySurroundSoundChange_notAvailable() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(Constants
                .SurroundStatus.NOT_AVAILABLE);
        verify(mSettingView, times(1)).onNotifySpeedAdjustedVolumeChange(
                Constants.SurroundStatus.NOT_AVAILABLE);
    }

    /**
     * @brief Method to test onNotifySurroundSoundChange with negative boundary
     */
    @Test
    public void test_onNotifySurroundSoundChange_negativeBoundary() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(NEGATIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifySpeedAdjustedVolumeChange(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifySurroundSoundChange with positive boundary
     */
    @Test
    public void test_onNotifySurroundSoundChange_positiveBoundary() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(POSITIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifySpeedAdjustedVolumeChange(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifySpeedAdjustedVolumeChange with vol off
     */
    @Test
    public void test_onNotifySpeedAdjustedVolumeChange_volOff() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        verify(mSettingView, times(1)).onNotifySpeedAdjustedVolumeChange(
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
    }

    /**
     * @brief Method to test onNotifySpeedAdjustedVolumeChange with vol one
     */
    @Test
    public void test_onNotifySpeedAdjustedVolumeChange_volOne() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        verify(mSettingView, times(1)).onNotifySpeedAdjustedVolumeChange(
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
    }

    /**
     * @brief Method to test onNotifySpeedAdjustedVolumeChange with vol two
     */
    @Test
    public void test_onNotifySpeedAdjustedVolumeChange_volTwo() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        verify(mSettingView, times(1)).onNotifySpeedAdjustedVolumeChange(
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
    }

    /**
     * @brief Method to test onNotifySpeedAdjustedVolumeChange with vol three
     */
    @Test
    public void test_onNotifySpeedAdjustedVolumeChange_volThree() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
        verify(mSettingView, times(1)).onNotifySpeedAdjustedVolumeChange(
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
    }

    /**
     * @brief Method to test onNotifySpeedAdjustedVolumeChange with negative boundary
     */
    @Test
    public void test_onNotifySpeedAdjustedVolumeChange_negativeBoundary() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(NEGATIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifySpeedAdjustedVolumeChange(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifySpeedAdjustedVolumeChange with positive boundary
     */
    @Test
    public void test_onNotifySpeedAdjustedVolumeChange_positiveBoundary() {
        mSettingsPresenter.onNotifySpeedAdjustedVolumeChange(POSITIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifySpeedAdjustedVolumeChange(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifyRadioOffWithDoorStatus with positive boundary
     */
    @Test
    public void test_onNotifyRadioOffWithDoorStatus_positive_boundary() {
        mSettingsPresenter.onNotifyRadioOffWithDoorStatus(POSITIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifyRadioOffWithDoorStatus(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifyRadioOffWithDoorStatus with negative boundary
     */
    @Test
    public void test_onNotifyRadioOffWithDoorStatus_negative_boundary() {
        mSettingsPresenter.onNotifyRadioOffWithDoorStatus(NEGATIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifyRadioOffWithDoorStatus(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifyRadioOffWithDoorStatus with ON
     */
    @Test
    public void test_onNotifyRadioOffWithDoorStatus_on() {
        mSettingsPresenter.onNotifyRadioOffWithDoorStatus(Constants.RadioOffWithDoorStatus
                .RADIO_OFF_WITH_DOOR_ON);
        verify(mSettingView, times(1))
                .onNotifyRadioOffWithDoorStatus(Constants
                        .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
    }

    /**
     * @brief Method to test onNotifyRadioOffWithDoorStatus with OFF
     */
    @Test
    public void test_onNotifyRadioOffWithDoorStatus_off() {
        mSettingsPresenter.onNotifyRadioOffWithDoorStatus(Constants.RadioOffWithDoorStatus
                .RADIO_OFF_WITH_DOOR_OFF);
        verify(mSettingView, times(1))
                .onNotifyRadioOffWithDoorStatus(Constants.RadioOffWithDoorStatus
                        .RADIO_OFF_WITH_DOOR_OFF);
    }

    /**
     * @brief Method to test onNotifyAutoRadioStatus with positive boundary
     */
    @Test
    public void test_onNotifyAutoRadioStatus_positive_boundary() {
        mSettingsPresenter.onNotifyAutoRadioStatus(POSITIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifyAutoRadioStatus(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifyAutoRadioStatus with negative boundary
     */
    @Test
    public void test_onNotifyAutoRadioStatus_negative_boundary() {
        mSettingsPresenter.onNotifyAutoRadioStatus(NEGATIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifyAutoRadioStatus(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifyAutoRadioStatus with ON
     */
    @Test
    public void test_onNotifyAutoRadioStatus_on() {
        mSettingsPresenter.onNotifyAutoRadioStatus(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        verify(mSettingView, times(1))
                .onNotifyAutoRadioStatus(Constants.AutoRadioStatus.AUTO_RADIO_ON);
    }

    /**
     * @brief Method to test onNotifyAutoRadioStatus with OFF
     */
    @Test
    public void test_onNotifyAutoRadioStatus_off() {
        mSettingsPresenter.onNotifyAutoRadioStatus(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        verify(mSettingView, times(1))
                .onNotifyAutoRadioStatus(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
    }

    /**
     * @brief Method to test onNotifyAutoRadioStatus with Recall Last
     */
    @Test
    public void test_onNotifyAutoRadioStatus_recall() {
        mSettingsPresenter.onNotifyAutoRadioStatus(Constants.AutoRadioStatus
                .AUTO_RADIO_RECALL_LAST);
        verify(mSettingView, times(1))
                .onNotifyAutoRadioStatus(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
    }

    /**
     * @brief Method to test onNotifyAutoPlayStatus with positive boundary
     */
    @Test
    public void test_onNotifyAutoPlayStatus_positive_boundary() {
        mSettingsPresenter.onNotifyAutoPlayStatus(POSITIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifyAutoPlayStatus(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifyAutoPlayStatus with negative boundary
     */
    @Test
    public void test_onNotifyAutoPlayStatus_negative_boundary() {
        mSettingsPresenter.onNotifyAutoPlayStatus(NEGATIVE_BOUNDARY);
        verify(mSettingView, times(1))
                .onNotifyAutoPlayStatus(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test onNotifyAutoPlayStatus with ON
     */
    @Test
    public void test_onNotifyAutoPlayStatus_on() {
        mSettingsPresenter.onNotifyAutoPlayStatus(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        verify(mSettingView, times(1))
                .onNotifyAutoPlayStatus(Constants.AutoPlayStatus.AUTO_PLAY_ON);
    }

    /**
     * @brief Method to test onNotifyAutoPlayStatus with OFF
     */
    @Test
    public void test_onNotifyAutoPlayStatus_off() {
        mSettingsPresenter.onNotifyAutoPlayStatus(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        verify(mSettingView, times(1))
                .onNotifyAutoPlayStatus(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
    }

    /**
     * @brief Method to test onNotifyAutoPlayStatus with Recall Last
     */
    @Test
    public void test_onNotifyAutoPlayStatus_recall() {
        mSettingsPresenter.onNotifyAutoPlayStatus(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        verify(mSettingView, times(1))
                .onNotifyAutoPlayStatus(Constants.AutoRadioStatus.AUTO_RADIO_ON);
    }

    /**
     * @brief Method to test onNotifyLoudnessStatus with OFF
     */
    @Test
    public void test_onNotifyLoudnessStatus_off() {
        mSettingsPresenter.onNotifyLoudnessStatus(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
        verify(mSettingView, times(1))
                .onNotifyLoudnessStatus(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
    }

    /**
     * @brief Method to test onNotifyLoudnessStatus on
     */
    @Test
    public void test_onNotifyLoudnessStatus_on() {
        mSettingsPresenter.onNotifyLoudnessStatus(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
        verify(mSettingView, times(1))
                .onNotifyLoudnessStatus(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
    }

    /**
     * @brief Method to test setVolumeGroupVolLevel for media
     */
    @Test
    public void test_setVolumeGroupVolLevel_media() {
        int[] volumeData = {10, 15, 19, 1};
        mSettingsPresenter.setVolumeGroupVolLevel(new VolumeData(0, volumeData, 0));

    }

    /**
     * @brief Method to test setVolumeGroupVolLevel for phone
     */
    @Test
    public void test_setVolumeGroupVolLevel_phone() {
        int[] volumeData = {10, 15, 19, 1};
        mSettingsPresenter.setVolumeGroupVolLevel(new VolumeData(1, volumeData, 0));

    }

    /**
     * @brief Method to test setVolumeGroupVolLevel for navigation
     */
    @Test
    public void test_setVolumeGroupVolLevel_navigation() {
        int[] volumeData = {10, 15, 19, 1};
        mSettingsPresenter.setVolumeGroupVolLevel(new VolumeData(2, volumeData, 0));

    }

    /**
     * @brief Method to test setVolumeGroupVolLevel for VR
     */
    @Test
    public void test_setVolumeGroupVolLevel_voice() {
        int[] volumeData = {10, 15, 19, 1};
        mSettingsPresenter.setVolumeGroupVolLevel(new VolumeData(3, volumeData, 0));

    }

    /**
     * @brief Method to test setVolAdjSettings
     */
    @Test
    public void test_setVolAdjSettings() {
        mSettingsPresenter.setAuxVolOffsetSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setAuxVolOffsetSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setSurroundSoundSettings with not Available
     */
    @Test
    public void test_setSurroundSoundSettings_notAvailable() {
        mSettingsPresenter.setSurroundSoundSettings(Constants.SurroundStatus.AVAILABLE);
        verify(mSettingsModel, times(1))
                .setSurroundSoundSettings(Constants.SurroundStatus.AVAILABLE);
    }

    /**
     * @brief Method to test setSurroundSoundSettings with available
     */
    @Test
    public void test_setSurroundSoundSettings_available() {
        mSettingsPresenter.setSurroundSoundSettings(Constants.SurroundStatus.NOT_AVAILABLE);
        verify(mSettingsModel, times(1))
                .setSurroundSoundSettings(Constants.SurroundStatus.NOT_AVAILABLE);
    }

    /**
     * @brief Method to test setSurroundSoundSettings with negative boundary
     */
    @Test
    public void test_setSurroundSoundSettings_negativeBoundary() {
        mSettingsPresenter.setSurroundSoundSettings(NEGATIVE_BOUNDARY);
        verify(mSettingsModel, times(1))
                .setSurroundSoundSettings(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test setSurroundSoundSettings with positive boundary
     */
    @Test
    public void test_setSurroundSoundSettings_positiveBoundary() {
        mSettingsPresenter.setSurroundSoundSettings(POSITIVE_BOUNDARY);
        verify(mSettingsModel, times(1))
                .setSurroundSoundSettings(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting with vol off
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volOff() {
        mSettingsPresenter.setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        verify(mSettingsModel, times(1)).setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting with vol one
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volOne() {
        mSettingsPresenter.setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        verify(mSettingsModel, times(1)).setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting with vol two
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volTwo() {
        mSettingsPresenter.setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        verify(mSettingsModel, times(1)).setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting with vol three
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volThree() {
        mSettingsPresenter.setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
        verify(mSettingsModel, times(1)).setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting with negative boundary
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_negativeBoundary() {
        mSettingsPresenter.setSpeedAdjustedVolSetting(NEGATIVE_BOUNDARY);
        verify(mSettingsModel, times(1))
                .setSpeedAdjustedVolSetting(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting with positive boundary
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_positiveBoundary() {
        mSettingsPresenter.setSpeedAdjustedVolSetting(POSITIVE_BOUNDARY);
        verify(mSettingsModel, times(1))
                .setSpeedAdjustedVolSetting(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test getAuxVolOffsetSettings for invalid
     */
    @Test
    public void getAuxVolOffsetSettings_invalid() {
        when(mSettingsModel.getAuxVolOffsetSettings())
                .thenReturn(MediaConstants.ITEM_INVALID);
        assertEquals(MediaConstants.ITEM_INVALID, mSettingsPresenter.getAuxVolOffsetSettings());
    }

    /**
     * @brief Method to test getAuxVolOffsetSettings
     */
    @Test
    public void getAuxVolOffsetSettings() {
        mSettingsPresenter.getAuxVolOffsetSettings();
        when(mSettingsModel.getAuxVolOffsetSettings())
                .thenReturn(MediaConstants.CONST_ZERO);
        assertEquals(MediaConstants.CONST_ZERO, mSettingsPresenter.getAuxVolOffsetSettings());
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings
     */
    @Test
    public void test_setAuxVolOffsetSettings() {
        mSettingsPresenter.setAuxVolOffsetSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setAuxVolOffsetSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings for null value
     */
    @Test
    public void test_setAuxVolOffsetSettings_null() {
        SoundSettingAdjust mSourceSettingsAdjest = null;
        mSettingsPresenter.setAuxVolOffsetSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1))
                .setAuxVolOffsetSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings for invalid value negative boundary
     */
    @Test
    public void test_setAuxVolOffsetSettings_negative_boundary() {
        SoundSettingAdjust mSourceSettingsAdjest = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, NEGATIVE_BOUNDARY);
        mSettingsPresenter.setAuxVolOffsetSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setAuxVolOffsetSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings for valid value
     */
    @Test
    public void test_setAuxVolOffsetSettings_valid() {
        SoundSettingAdjust mSourceSettingsAdjest = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, POSITIVE_BOUNDARY);
        mSettingsPresenter.setAuxVolOffsetSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setAuxVolOffsetSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test getEqualizerSettings
     */
    @Test
    public void test_getEqualizerSettings() {
        when(mSettingsModel.getEqualizerSettings()).thenReturn(mEqualizerValues);
        assertEquals(mEqualizerValues, mSettingsPresenter.getEqualizerSettings());
    }

    /**
     * @brief Method to test setEqualizerBassSettings
     */
    @Test
    public void test_setEqualizerBassSettings() {
        mSettingsPresenter.setEqualizerBassSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setEqualizerBassSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerBassSettings with null value
     */
    @Test
    public void test_setEqualizerBassSettings_null() {
        SoundSettingAdjust mSourceSettingsAdjest = null;
        mSettingsPresenter.setEqualizerBassSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1))
                .setEqualizerBassSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerBassSettings for invalid value negative boundary
     */
    @Test
    public void test_setEqualizerBassSettings_negative_boundary() {
        SoundSettingAdjust mSourceSettingsAdjest = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, NEGATIVE_BOUNDARY);
        mSettingsPresenter.setEqualizerBassSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setEqualizerBassSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerBassSettings for valid value
     */
    @Test
    public void test_setEqualizerBassSettings_valid() {
        SoundSettingAdjust mSourceSettingsAdjest = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, POSITIVE_BOUNDARY);
        mSettingsPresenter.setEqualizerBassSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setEqualizerBassSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings
     */
    @Test
    public void test_setEqualizerMiddleSettings() {
        mSettingsPresenter.setEqualizerMiddleSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setEqualizerMiddleSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings with null
     */
    @Test
    public void test_setEqualizerMiddleSettings_null() {
        SoundSettingAdjust mSourceSettingsAdjest = null;
        mSettingsPresenter.setEqualizerMiddleSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1))
                .setEqualizerMiddleSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings for invalid value negative boundary
     */
    @Test
    public void test_setEqualizerMiddleSettings_negative_boundary() {
        SoundSettingAdjust mSourceSettingsAdjest = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, NEGATIVE_BOUNDARY);
        mSettingsPresenter.setEqualizerMiddleSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setEqualizerMiddleSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings for valid value
     */
    @Test
    public void test_setEqualizerMiddleSettings_valid() {
        SoundSettingAdjust mSourceSettingsAdjest = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, POSITIVE_BOUNDARY);
        mSettingsPresenter.setEqualizerMiddleSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setEqualizerMiddleSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings
     */
    @Test
    public void test_setEqualizerTrebleSettings() {
        mSettingsPresenter.setEqualizerTrebleSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setEqualizerTrebleSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings with null value
     */
    @Test
    public void test_setEqualizerTrebleSettings_null() {
        SoundSettingAdjust mSourceSettingsAdjest = null;
        mSettingsPresenter.setEqualizerTrebleSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1))
                .setEqualizerTrebleSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings with positive boundry
     */
    @Test
    public void test_setRadioOffWithDoorSettings_positive_boundry() {
        mSettingsPresenter.setRadioOffWithDoorSettings(POSITIVE_BOUNDARY);
        verify(mSettingsModel, times(1))
                .setRadioOffWithDoorSettings(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test setAutoRadioSettings with positive boundry
     */
    @Test
    public void test_setAutoRadioSettings_positive_boundry() {
        mSettingsPresenter.setAutoRadioSettings(POSITIVE_BOUNDARY);
        verify(mSettingsModel, times(1))
                .setAutoRadioSettings(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test setAutoRadioSettings with negative boundry
     */
    @Test
    public void test_setAutoRadioSettings_negative_boundry() {
        mSettingsPresenter.setAutoRadioSettings(NEGATIVE_BOUNDARY);
        verify(mSettingsModel, times(1)).
                setAutoRadioSettings(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test getAutoPlaySettings with status Setting
     */
    @Test
    public void test_getAutoPlaySettings() {
        when(mSettingsModel.getAutoPlaySettings()).thenReturn(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mSettingsPresenter.getAutoPlaySettings());
    }

    /**
     * @brief Method to test setAutoPlaySettings with positive boundry
     */
    @Test
    public void test_setAutoPlaySettings_positive_boundry() {
        mSettingsPresenter.setAutoRadioSettings(POSITIVE_BOUNDARY);
        verify(mSettingsModel, times(1)).
                setAutoRadioSettings(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings Off Settings
     */
    @Test
    public void test_setRadioOffWithDoorSettings_off() {
        mSettingsPresenter
                .setRadioOffWithDoorSettings(Constants.RadioOffWithDoorStatus
                        .RADIO_OFF_WITH_DOOR_OFF);
    }

    /**
     * @brief Method to test set setRadioOffWithDoorSettings On Settings
     */
    @Test
    public void test_setRadioOffWithDoorSettings_on() {
        mSettingsPresenter
                .setRadioOffWithDoorSettings(Constants.RadioOffWithDoorStatus
                        .RADIO_OFF_WITH_DOOR_ON);
    }

    /**
     * @brief Method to test set setAutoRadioSettings On Settings
     */
    @Test
    public void test_setAutoRadioSettings_on() {
        mSettingsPresenter
                .setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
    }
    /**
     * @brief Method to test set setAutoRadioSettings Off Settings
     */
    @Test
    public void test_setAutoRadioSettings_off() {
        mSettingsPresenter
                .setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
    }

    /**
     * @brief Method to test set setAutoRadioSettings recall Settings
     */
    @Test
    public void test_setAutoRadioSettings_recall() {
            mSettingsPresenter
                    .setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
        }
    /**
     * @brief Method to test get auto radio on status Settings
     */
    @Test
    public void test_getAutoRadioSettings() {
        mSettingsPresenter.getAutoRadioSettings();
        verify(mSettingsModel, times(1)).getAutoRadioSettings();
    }

    /**
     * @brief Method to test get radio off with door status Settings
     */
    @Test
    public void test_getRadioOffWithDoorSettings() {
        mSettingsPresenter.getRadioOffWithDoorSettings();
        verify(mSettingsModel, times(1)).getRadioOffWithDoorSettings();
    }

    /**
     * @brief Method to test set auto play On Settings
     */
    @Test
    public void test_setAutoPlaySettings_on() {
        mSettingsPresenter
                .setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        verify(mSettingsModel, times(1))
                .setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_ON);
    }

    /**
     * @brief Method to test set auto play Off Settings
     */
    @Test
    public void test_setAutoPlaySettings_off() {
        mSettingsPresenter
                .setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        verify(mSettingsModel, times(1))
                .setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
    }

    /**
     * @brief Method to test set auto play recall Settings
     */
    @Test
    public void test_setAutoPlaySettings_recall() {
        mSettingsPresenter
                .setAutoPlaySettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        verify(mSettingsModel, times(1))
                .setAutoPlaySettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings for invalid value negative boundary
     */
    @Test
    public void test_setEqualizerTrebleSettings_negative_boundary() {
        SoundSettingAdjust mSourceSettingsAdjest = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, NEGATIVE_BOUNDARY);
        mSettingsPresenter.setEqualizerTrebleSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setEqualizerTrebleSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings for valid value
     */
    @Test
    public void test_setEqualizerTrebleSettings_valid() {
        SoundSettingAdjust mSourceSettingsAdjest = new SoundSettingAdjust(MediaConstants.KeyEvents.UP_EVENT, POSITIVE_BOUNDARY);
        mSettingsPresenter.setEqualizerTrebleSettings(mSourceSettingsAdjest);
        verify(mSettingsModel, times(1)).
                setEqualizerTrebleSettings(mSourceSettingsAdjest);
    }

    /**
     * @brief Method to test stopSeek
     */
    @Test
    public void test_stopSeek() {
        when(mSettingsModel.stopSeek()).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        assertEquals(Constants.DEFAULT_INT_VALUE_ONE, mSettingsPresenter.stopSeek());
    }

    /**
     * @brief Method to test getSeekProgress
     */
    @Test
    public void test_getSeekProgress() {
        when(mSettingsModel.getSeekProgress()).thenReturn(true);
        assertEquals(true, mSettingsPresenter.getSeekProgress());
    }

    /**
     * @brief Method to test stopTuneScan
     */
    @Test
    public void test_stopTuneScan() {
        mSettingsPresenter.stopTuneScan();
        verify(mSettingsModel, times(1)).
                stopTuneScan();
    }

    /**
     * @brief Method to test getFastSeekProgress
     */
    @Test
    public void test_getFastSeekProgress() {
        when(mSettingsModel.getFastSeekProgress()).thenReturn(true);
        assertEquals(true, mSettingsPresenter.getFastSeekProgress());
    }

    /**
     * @brief Method to test onNotifyBalanceFadeChange
     */
    @Test
    public void test_onNotifyBalanceFadeChange() {
        BalanceFadeValues balanceFadeValue = new BalanceFadeValues(1, 1, 1, 1, 1);
        mSettingsPresenter.onNotifyBalanceFadeChange(balanceFadeValue);
        verify(mSettingView, times(1)).
                onNotifyBalanceFadeChange(balanceFadeValue);
    }

    /**
     * @brief Method to test onNotifySurroundSoundChange
     */
    @Test
    public void test_onNotifySurroundSoundChange() {
        mSettingsPresenter.onNotifySurroundSoundChange(Constants.DEFAULT_INT_VALUE_ONE);
        verify(mSettingView, times(1)).
                onNotifySurroundSoundChange(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to test onNotifyEqualizerStatus
     */
    @Test
    public void test_onNotifyEqualizerStatus() {
        EqualizerValues equalizerValues = new EqualizerValues(1, 1, 1);
        mSettingsPresenter.onNotifyEqualizerStatus(equalizerValues);
        verify(mSettingView, times(1)).
                onNotifyEqualizerStatus(equalizerValues);
    }

    /**
     * @brief Method to test onNotifyAuxVolumeOffsetStatus
     */
    @Test
    public void onNotifyAuxVolumeOffsetStatus() {
        mSettingsPresenter.onNotifyAuxVolumeOffsetStatus(Constants.DEFAULT_INT_VALUE_ONE);
        verify(mSettingView, times(1)).
                onNotifyAuxVolumeOffsetStatus(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to test RemoveArtistAndSongAlert
     */
    @Test
    public void testRemoveArtistAndSongAlert() {
        mSettingsPresenter.removeArtistAndSongAlert(2);
    }

    /**
     * @brief Method to test EnablArtistAndSongAlertAll
     */
    @Test
    public void testEnablArtistAndSongAlertAll() {
        mSettingsPresenter.enablArtistAndSongAlertAll(1);
    }

    /**
     * @brief Method to test GetSportsAlerts
     */
    @Test
    public void testGetSportsAlerts() {
        mSettingsPresenter.getSportsAlerts();
    }

    /**
     * @brief Method to test EnableOrDisableTeamSportsAlerts
     */
    @Test
    public void testEnableOrDisableTeamSportsAlerts() {
        mSettingsPresenter.enableOrDisableTeamSportsAlerts(1,1);
    }

    /**
     * @brief Method to test GetSportsLeagueList
     */
    @Test
    public void testGetSportsLeagueList() {
        mSettingsPresenter.getSportsLeagueList();

    }

    /**
     * @brief Method to test GetParkingStatus
     */
    public void testGetParkingStatus() {
        verify(mSettingsModel,atLeastOnce()).getParkingStatus(1);
    }

    /**
     * @brief Method to test GetSportsLeagueTeamList
     */
    @Test
    public void testGetSportsLeagueTeamList() {
        mSettingsPresenter.getSportsLeagueTeamList(1);
    }

    /**
     * @brief Method to test AddNewSportsTeamAlerts
     */
    @Test
    public void testAddNewSportsTeamAlerts( ) {
        mSettingsPresenter.addNewSportsTeamAlerts(mock(SportsTeamAlertInfo.class) ,0);
    }

    /**
     * @brief Method to test RemoveSportsTeamAlert
     */
    @Test
    public void testRemoveSportsTeamAlert() {

        mSettingsPresenter.removeSportsTeamAlert(1,1 , 0);
    }

    /**
     * @brief Method to test EnableSportsAlert
     */
    @Test
    public void testEnableSportsAlert() {
        mSettingsPresenter.enableSportsAlert(1);

    }

    /**
     * @brief Method to test SetTuneStart
     */
    @Test
    public void testSetTuneStart() {
        mSettingsPresenter.setTuneStart(true);
    }

    /**
     * @brief Method to test SetBlockExplicit
     */
    @Test
    public void testSetBlockExplicit() {
        mSettingsPresenter.setBlockExplicit(true);
    }

    /**
     * @brief Method to test GetBlockExplicit
     */
    @Test
    public void testGetBlockExplicit() {
        mSettingsPresenter.getBlockExplicit();
    }

    /**
     * @brief Method to test GetTuneStart
     */
    @Test
    public void testGetTuneStart() {
        mSettingsPresenter.getTuneStart();
    }

    /**
     * @brief Method to test GetAvailableNotificationSettings
     */
    public void testGetAvailableNotificationSettings() {
        mSettingsPresenter.getAvailableNotificationSettings();
    }

    /**
     * @brief Method to test GetAvailableSettingsListCategory
     */
    public void testGetAvailableSettingsListCategory() {
        mSettingsPresenter.getAvailableSettingsListCategory();
    }

    /**
     * @brief Method to test GetArtistSongNotificationStatus
     */
    @Test
    public void testGetArtistSongNotificationStatus() {
        mSettingsPresenter.getArtistSongNotificationStatus();
    }

    /**
     * @brief Method  to test GetSportsNotificationStatus
     */
    @Test
    public void testGetSportsNotificationStatus() {
        mSettingsPresenter.getSportsNotificationStatus();
    }

    /**
     * @brief This method to test OnNotifyFamilySafe
     */
    @Test
    public void testOnNotifyFamilySafe() {
        mSettingsPresenter.onNotifyFamilySafe(true);
    }

    /**
     * @brief This method to test OnNotifyTuneStart
     */
    @Test
    public void testOnNotifyTuneStart() {
        mSettingsPresenter.onNotifyTuneStart(true);
    }

    /**
     * @brief Method  to test GetBlockExplicitStatus
     */
    @Test
    public void testGetBlockExplicitStatus() {
        mSettingsPresenter.getBlockExplicitStatus();
    }

    /**
     * @brief Method  to test GetTuneStartStatus
     */
    @Test
    public void testGetTuneStartStatus() {
        mSettingsPresenter.getTuneStartStatus();
    }

   @Test
    public void testOnNotifyAllArtistSongAlertStatus(){
       mSettingsPresenter.onNotifyAllArtistSongAlertStatus(true);
    }

    /**
     * @brief This method  to test OnNotifyAllArtistSongAlertStatus
     */
    @Test
    public void testOnNotifyAllSportsTeamAlertStatus(){
        mSettingsPresenter.onNotifyAllSportsTeamAlertStatus(true);
    }

    /**
     * @brief This method to test OnNotifyAllSportsTeamAlertStatus
     */
    @Test
    public void testOnNotifyFavouriteSportsTeamList(){


        mSettingsPresenter.onNotifyFavouriteSportsTeamList(mSportsTeamAlertInfoList);

    }

    /**
     * @brief This method to test OnNotifyFavouriteSportsTeamList
     */
    @Test
    public void testOnNotifySportsTeamListForLeague(){
        mSettingsPresenter.onNotifySportsTeamListForLeague(1,mSportsTeamAlertInfoList);
    }

    /**
     * @brief This method to test OnNotifySportsTeamListForLeague
     */
    @Test
    public void testOnNotifySportsLeagueList() {
        mSettingsPresenter.onNotifySportsLeagueList(mLeagueInfoList);
    }

    /**
     * @brief This method to test OnNotifySportsLeagueList
     */
    @Test
    public void testGetAllNotifications() {
        mSettingsPresenter.getAllNotifications();
    }

    /**
     * @brief Method to test GetAllNotifications
      */
    @Test
    public void testGetAllNotificationStatus() {
        mSettingsPresenter.getAllNotificationStatus();
    }

    /**
     * @brief Method to test GetSportsAlertStatus
     */
    @Test
    public void testGetSportsAlertStatus() {
        mSettingsPresenter.getSportsAlertStatus();
    }

    /**
     * Brief This method to test OnNotifyParkingStatus
     */
    @Test
    public void testOnNotifyParkingStatus() {
        mSettingsPresenter.onNotifyParkingStatus(1,2);
    }

    /**
     * @brief Method to test GetContactPhoneNumber
     */
    @Test
    public void testGetContactPhoneNumber() {
        mSettingsPresenter.getContactPhoneNumber();
    }

    /**
     * @brief This method  to test OnNotifyContactPhoneNumber
     */
    @Test
    public void testOnNotifyContactPhoneNumber() {
        mSettingsPresenter.onNotifyContactPhoneNumber("TestString");
    }

    /**
     * @brief This method to test GetRadioId
     */
    @Test
    public void testGetRadioId() {
        mSettingsPresenter.getRadioId();
    }

    /**
     * @brief Method to test GetServiceState

     */
    @Test
    public void testGetServiceState() {
        mSettingsPresenter.getServiceState();
    }

    /**
     * @brief Method to test setLoudnessSettings
     */
    @Test
    public void test_setLoudnessSettings() {
        mSettingsPresenter.setLoudnessSettings(CONST_ONE);
        when(mSettingsModel.getLoudnessSettings()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE,mSettingsPresenter.getLoudnessSettings());
    }


    /**
     * @brief Method to test isSettingAbsent
     */
    @Test
    public void test_isSettingAbsent() {
        when(mSettingsModel.isSettingAbsent(CONST_ONE)).thenReturn(false);
        Assert.assertEquals(false, mSettingsPresenter.isSettingAbsent(CONST_ONE));
    }

    /**
     * @brief Method to test skip
     */
    @Test
    public void test_skip() {
        mSettingsPresenter.skip(Constants.SkipDirection.NEXT, CONST_ONE);
        verify(mSettingsModel, atLeastOnce()).skip(Constants.SkipDirection.NEXT, CONST_ONE);
    }


    /**
     * @brief Method to test getAvailableNotificationSettings
     */
    @Test
    public void test_getAvailableNotificationSettings() {
        Assert.assertNotNull(mSettingsPresenter.getAvailableNotificationSettings());
    }

    /**
     * @brief Method to test getAvailableNotificationSettings
     */
    @Test
    public void test_getSubscriptionStatusFromHmiData() {
        when(mSettingsPresenter.getSubscriptionStatusFromHmi()).thenReturn(0);
        Assert.assertEquals(0,mSettingsPresenter.getSubscriptionStatusFromHmi());
    }

    /**
     * @brief Method to test getActivePhone.
     */
    @Test
    public void test_getActivePhone() {
        String activePhone= "00:12:00:11";
        when(mSettingsModel.getActivePhone()).thenReturn(activePhone);
        Assert.assertEquals(activePhone, mSettingsPresenter.getActivePhone());
    }

    /**
     * @brief Method to test getAllVolumeLevel
     */
    @Test
    public void test_getAllVolumeLevel() {
        mSettingsPresenter.getAllVolumeLevel(Constants.VolumeRequest.REQ_MED_VOL_ADJ_GET);
        verify(mSettingsModel,atLeastOnce()).getAllVolumeLevel(Constants.VolumeRequest.REQ_MED_VOL_ADJ_GET);
    }

    /**
     * @brief Method to test onNotifyLogoUpdateEvent
     */
    @Test
    public void test_onNotifyLogoUpdateEvent() {
        mSettingsPresenter.onNotifyLogoUpdateEvent(SiriusxmConstants.LogoItem.SPORTS_LEAGUE);
        verify(mSettingView,atLeastOnce()).onNotifyLogoUpdateEvent(SiriusxmConstants.LogoItem.SPORTS_LEAGUE);
    }

    /**
     * @brief Method to test onNotifySportsTeamAlertStatus
     */
    @Test
    public void test_onNotifySportsTeamAlertStatus() {
        mSettingsPresenter.onNotifySportsTeamAlertStatus(1,1);
        verify(mSettingView,atLeastOnce()).onNotifySportsTeamAlertStatus(1,1);
    }

    /**
     * @brief Method to test getArtistAndSongAlerts
     */
    @Test
    public void test_notifyAllVolumeLevel() {
        int[] data = {10, 15, 19, 1};
        VolumeData volumeData = (new VolumeData(1, data,0));
        mSettingsPresenter.notifyAllVolumeLevel(volumeData);
        verify(mSettingView,atLeastOnce()).notifyAllVolumeLevel(volumeData);
    }



    /**
     * @brief Method to test getArtistAndSongAlerts
     */
    @Test
    public void test_getArtistAndSongAlerts() {
        List<ArtistSongAlertInfo> songAlertInfos = new ArrayList<>();
        songAlertInfos.add(new ArtistSongAlertInfo());
        songAlertInfos.add(new ArtistSongAlertInfo());
        when(mSettingsModel.getArtistAndSongAlerts()).thenReturn(songAlertInfos);
        Assert.assertEquals(songAlertInfos, mSettingsPresenter.getArtistAndSongAlerts());
    }

    /**
     * @brief Method to test getArtistAndSongAlerts
     */
    @Test
    public void test_getPreviousSourceInfo() {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.NONE);
        Mockito.when(mSettingsModel.getPreviousSourceInfo()).thenReturn(sourceStateInfo);
        assertEquals(sourceStateInfo, mSettingsPresenter.getPreviousSourceInfo());
    }


    /**
     * @brief Method to test GetAllSportsAlertStatus
     */
    @Test
    public void testGetAllSportsAlertStatus() {
        mSettingsPresenter.getAllSportsAlertStatus();
    }

    /**
     * @brief Method to test GetAllArtistAlertStatus
     */
    @Test
    public void testGetAllArtistAlertStatus() {
        mSettingsPresenter.getAllArtistAlertStatus();
    }

    /**
     * @brief Method to test onNotifyAllNotificationStatus
     */
    @Test
    public void testOnNotifyAllNotificationStatus() {
        mSettingsPresenter.onNotifyAllNotificationStatus(true);
    }

    /**
     * @brief Method to test setAllNotifications
     */
    @Test
    public void testsetAllNotifications() {
        mSettingsPresenter.setAllNotifications(1);
    }

    /**
     * @brief Method to test showSubscriptionModal
     */
    @Test
    public void testshowSubscriptionModal() {
        mSettingsPresenter.showSubscriptionModal();
    }

    /**
     * @brief This method to test getSubscriptionStatus
     */
    @Test
    public void testgetSubscriptionStatus() {
        mSettingsPresenter.getSubscriptionStatus();
    }

    /**
     * @brief This method to test GetSupportWebAddress
     */
    @Test
    public void testGetSupportWebAddress() {
        mSettingsPresenter.getSupportWebAddress();
    }

    /**
     * @brief This method to test NotifySupportWebAddress
     */
    @Test
    public void testNotifySupportWebAddress() {
        mSettingsPresenter.notifySupportWebAddress("WebAddress");
    }

    /**
     * @brief Method to GetActivePhone
     */
    public void testGetActivePhone() {
        mSettingsPresenter.getActivePhone();
    }

    /**
     * @brief Method to test Dial
     */
    @Test
    public void testDial() {
        mSettingsPresenter.dial("90377777","11:23:44:22");
    }

    /**
     * @brief Method to test NotifyCallStatusChanged
     */
    @Test
    public void testNotifyCallStatusChanged() {
        mSettingsPresenter.notifyCallStatusChanged(true);
    }

    /**
     * @brief This method to test IsActiveCallAvailable
     */
    @Test
    public void testIsActiveCallAvailable() {
        mSettingsPresenter.isActiveCallAvailable();
    }

    /**
     * @brief Method to test NotifyProfileStatusChanged
     */
    @Test
    public void testNotifyProfileStatusChanged() {
        mSettingsPresenter.notifyProfileStatusChanged(true);
    }

    /**
     * @brief This method to test OnNotifyServiceStateReady
     */
    @Test
    public void testOnNotifyServiceStateReady() {
        mSettingsPresenter.onNotifyServiceStateReady(1);
    }

    /**
     * @brief This method to test OnNotifySubscriptionStatusChange
     */
    @Test
    public void testOnNotifySubscriptionStatusChange() {
        mSettingsPresenter.onNotifySubscriptionStatusChange(2);
    }

    /**
     * @brief This method to test AddSportsTeamAlertState
     */
    @Test
    public void testAddSportsTeamAlertState() {
        mSettingsPresenter.addSportsTeamAlertState(1,1,true);
    }

    /**
     * @brief Method to test SxmScreenNavigationEvent
     */
    @Test
    public void testSxmScreenNavigationEvent() {
        mSettingsPresenter.sxmScreenNavigationEvent("screen");
    }

    /**
     * @brief Method      to test GetManageNotificationPopupStatus
     */
    @Test
    public void testGetManageNotificationPopupStatus() {
        mSettingsPresenter.getManageNotificationPopupStatus();
    }

    /**
     * @brief Method to test onSurroundSoundAvailabilityChange.
     */
    @Test
    public void test_onSurroundSoundAvailabilityChange() {
        mSettingsPresenter.onSurroundSoundAvailabilityChange(true);
    }

}