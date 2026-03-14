/**
 * @file       SettingsModelImplTest.java
 * @brief      This file contains test implementation of SettingsModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen P G
 */
package com.mitsubishielectric.ahu.app.media.domain.model;


import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioPresetManagerModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISettingPresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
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
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SettingsModelImpl class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,ServiceInterfaceManager.class,SettingsModelImpl.class})

public class SettingsModelImplTest  {


    /**
     * Variable to store object of negative boundary
     */
    private static final int NEGATIVE_BOUNDARY = -10;

    /**
     * Variable to store object of positive boundary
     */
    private static final int POSITIVE_BOUNDARY = 10;

    /**
     * variable to store object of bundle object
     */
    @Mock
    Bundle bundle;

    /**
     * variable to store object of ISettingPresenter
     */
    @Mock
    private ISettingPresenter mSettingPresenter;

    /**
     * Variable to store mock object of SettingsModelImpl
     */

    SettingsModelImpl mSettingsModel;

    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store the mock object of BalanceFadeValues.
     */
    @Mock
    BalanceFadeValues mBalanceFadeValues;

    /**
     * Variable to store the mock object of EqualizerValues.
     */
    @Mock
    EqualizerValues mEqualizerValues;

    /**
     * Variable to store the mock object of SportsTeamAlertInfo list.
     */
    @Mock
    List<SportsTeamAlertInfo> mFavouriteTeamList;

    /**
     * Variable to store the mock object of LeagueInfo list.
     */
    @Mock
    List<LeagueInfo> mLeagueInfo;

    /**
     * Variable to store the mock object of mSportsTeamAlertInfo.
     */
    @Mock
    SportsTeamAlertInfo mSportsTeamAlertInfo;
    /**
     * Variable to store the mock object of SoundSettingAdjust.
     */
    @Mock
    SoundSettingAdjust mSoundSettingAdjust;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData siriusxmHmiData;

    /**
     * Variable to store object of ServiceEventManager.
     */
    @Mock
    ServiceEventManager mServiceEventManager;

    /**
     * Variable to store object of MediaHmiServiceInterface.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store object of MediaHmiData.
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Variable to store object of MediaHmiData.
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;


    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {

        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.whenNew(LogUtility.class).withAnyArguments().thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mSettingsModel = new SettingsModelImpl(mSettingPresenter);
        Whitebox.setInternalState(mSettingsModel, "mLogUtility", logUtility);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);

        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        PowerMockito.when(mServiceInterfaceManager.getServiceEventManager()).thenReturn(mServiceEventManager);
        Subject mSubject=mock(Subject.class);
        PowerMockito.when(mServiceEventManager.getObservable(anyInt())).thenReturn(mSubject);
        PowerMockito.when(mSubject.getEvent()).thenReturn(1);

        PowerMockito.when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);

        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);

        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface()).thenReturn(mMediaHmiSettingsServiceInterface);
        when(mServiceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        when(mServiceInterfaceManager.getSiriusHmiData()).thenReturn(mSiriusxmHmiData);
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_SOURCE_CHANGE
     */
    @Test
    public void test_notifyEvent() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE, mSourceStateInfo);
        verify(mSettingPresenter, times(1)).
                onNotifySourceStateChange(mSourceStateInfo);
    }

    /**
     * @breif Method to test notifyEvent.
     */
    @Test
    public void test_NotifyEvent() throws Exception {
        when(mSourceStateInfo.getSourceStatus()).thenReturn(0);
        for (int i = 0; i < 120; i++) {
            try {
                mSettingsModel.notifyEvent(i, true);
            } catch (Exception ex) {
            }
        }
    }

    /**
     * @brief Method to test notifyEventScreenNavigationSxm with AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT.
     */
    @Test
    public void test_notifyEventScreenNavigationSxm() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT, bundle);

    }


    /**
     * @brief Method to test get available browsing categories when AUX is not active source
     */
    @Test
    public void test_getAvailableSettingsListCategory_AUXSelected() {

         mSettingsModel.getAvailableSettingsListCategory();


    }


    /**
     * @brief Method to test setAutoRadioSettings() with ON
     */
    @Test
    public void setAutoRadioSettings_on() {
        mSettingsModel.setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);

    }

    /**
     * @brief Method to test setAutoRadioSettings() with OFF
     */
    @Test
    public void setAutoRadioSettings_off() {
        mSettingsModel.setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).
                setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
    }

    /**
     * @brief Method to test setAutoRadioSettings() with Recall
     */
    @Test
    public void setAutoRadioSettings_recall() {
        mSettingsModel.setAutoRadioSettings(Constants.AutoRadioStatus
                .AUTO_RADIO_RECALL_LAST);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).
                setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings() with ON
     */
    @Test
    public void setRadioOffWithDoorSettings_on() {
        mSettingsModel.setRadioOffWithDoorSettings(Constants.RadioOffWithDoorStatus
                .RADIO_OFF_WITH_DOOR_ON);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).
                setRadioOffWithDoorSettings(Constants.RadioOffWithDoorStatus
                        .RADIO_OFF_WITH_DOOR_ON);
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings() with OFF
     */
    @Test
    public void setRadioOffWithDoorSettings_off() {
        mSettingsModel.setRadioOffWithDoorSettings(Constants.RadioOffWithDoorStatus
                .RADIO_OFF_WITH_DOOR_OFF);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).
                setRadioOffWithDoorSettings(Constants.RadioOffWithDoorStatus
                        .RADIO_OFF_WITH_DOOR_OFF);
    }

    /**
     * @brief Method to test setAutoPlaySettings() with OFF
     */
    @Test
    public void setAutoPlaySettings_off() {
        mSettingsModel.setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).
                setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
    }

    /**
     * @brief Method to test setAutoPlaySettings() with ON
     */
    @Test
    public void setAutoPlaySettings_on() {
        mSettingsModel.setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).
                setAutoPlaySettings(Constants.AutoPlayStatus
                        .AUTO_PLAY_ON);
    }

    /**
     * @brief Method to test setAutoPlaySettings() with Recall
     */
    @Test
    public void setAutoPlaySettings_recall() {
        mSettingsModel.setAutoPlaySettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).
                setAutoPlaySettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
    }

    /**
     * @brief Method to test getAutoPlaySettings() with Off
     */
    @Test
    public void test_getAutoPlaySettings_off() {
        mSettingsModel.getMediaHmiData().setAutoPlaySettings(Constants
         .AutoPlayStatus.AUTO_PLAY_OFF);
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_OFF, mSettingsModel.getAutoPlaySettings());
    }

    /**
     * @brief Method to test getAutoPlaySettings() with On
     */
    @Test
    public void test_getAutoPlaySettings_on() {
        mSettingsModel.getMediaHmiData().setAutoPlaySettings(Constants
                .AutoPlayStatus.AUTO_PLAY_ON);
        when(mSettingsModel.getAutoPlaySettings()).thenReturn(Constants
                .AutoPlayStatus.AUTO_PLAY_ON);
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_ON, mSettingsModel.getAutoPlaySettings());
    }

    /**
     * @brief Method to test getAutoPlaySettings() with Recall Last
     */
    @Test
    public void test_getAutoPlaySettings_recall() {
        mSettingsModel.getMediaHmiData().setAutoPlaySettings(Constants
                .AutoRadioStatus.AUTO_RADIO_ON);
        when(mSettingsModel.getAutoPlaySettings()).thenReturn(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_ON,
                mSettingsModel.getAutoPlaySettings());
    }

    /**
     * @brief Method to test setLoudnessSettings() with OFF
     */
    @Test
    public void setLoudnessSettings_off() {
        mSettingsModel.setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).
                setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
    }

    /**
     * @brief Method to test setLoudnessSettings() with ON
     */
    @Test
    public void setLoudnessSettings_on() {
        mSettingsModel.setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).
                setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
    }

    /**
     * @brief Method to test getLoudnessSettings() with Off
     */
    @Test
    public void test_getLoudnessSettings_off() {
        mSettingsModel.getMediaHmiData().setLoudnessSettings(Constants
                .LoudnessStatus.LOUDNESS_SETTING_OFF);
        assertEquals(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF, mSettingsModel.getLoudnessSettings());
    }

    /**
     * @brief Method to test getLoudnessSettings() with On
     */
    @Test
    public void test_getLoudnessSettings_on() {
        mSettingsModel.getMediaHmiData().setLoudnessSettings(Constants
                .LoudnessStatus.LOUDNESS_SETTING_ON);
        when(mSettingsModel.getLoudnessSettings()).thenReturn(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
        assertEquals(Constants.LoudnessStatus.LOUDNESS_SETTING_ON, mSettingsModel.getLoudnessSettings());
    }

    /**
     * @brief Method to test setVolAdjSettings() for media
     */
    @Test
    public void test_setVolAdjSettings_media() {
        int[] data = {10, 15, 19, 1};
        VolumeData volumeData = (new VolumeData(1, data,0));
        mSettingsModel.setVolumeGroupVolLevel(volumeData);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method to test setVolAdjSettings() for phone
     */
    @Test
    public void test_setVolAdjSettings_phone() {
        int[] data = {10, 15, 19, 1};
        VolumeData volumeData = (new VolumeData(1, data,0));
        mSettingsModel.setVolumeGroupVolLevel(volumeData);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method to test setVolAdjSettings() for navigation
     */
    @Test
    public void test_setVolAdjSettings_navigation() {
        int[] data = {10, 15, 19, 1};
        VolumeData volumeData = (new VolumeData(1, data,0));
        mSettingsModel.setVolumeGroupVolLevel(volumeData);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method to test setVolAdjSettings() for VR
     */
    @Test
    public void test_setVolAdjSettings_voice() {
        int[] data = {10, 15, 19, 1};
        VolumeData volumeData = (new VolumeData(1, data,0));
        mSettingsModel.setVolumeGroupVolLevel(volumeData);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method to test getRadioOffWithDoorSettings() with On
     */
    @Test
    public void test_getRadioOffWithDoorSettings_on() {
        mSettingsModel.getMediaHmiData().setRadioOffWithDoorSettings(Constants
                .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
        when(mSettingsModel.getRadioOffWithDoorSettings()).
                thenReturn(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
        assertEquals(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON,
                mSettingsModel.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test getRadioOffWithDoorSettings() with Off
     */
    @Test
    public void test_getRadioOffWithDoorSettings_off() {
        mSettingsModel.getMediaHmiData().setRadioOffWithDoorSettings(Constants
                .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
        assertEquals(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF,
                mSettingsModel.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test getAutoRadioSettings() with On
     */
    @Test
    public void test_getAutoRadioSettings_on() {
        mSettingsModel.getMediaHmiData()
                .setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        when(mSettingsModel.getAutoRadioSettings()).thenReturn(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_ON,
                mSettingsModel.getAutoRadioSettings());
    }

    /**
     * @brief Method to test getAutoRadioSettings() with Off
     */
    @Test
    public void test_getAutoRadioSettings_off() {
        mSettingsModel.getMediaHmiData().setAutoRadioSettings(Constants
                .AutoRadioStatus.AUTO_RADIO_OFF);
        when(mSettingsModel.getAutoRadioSettings()).thenReturn(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_OFF,
                mSettingsModel.getAutoRadioSettings());
    }

    /**
     * @brief Method to test getAutoRadioSettings() with Recall Last
     */
    @Test
    public void test_getAutoRadioSettings_recall() {
        mSettingsModel.getMediaHmiData().setAutoRadioSettings(Constants
                .AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
        when(mSettingsModel.getAutoRadioSettings()).thenReturn(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST,
                mSettingsModel.getAutoRadioSettings());
    }

    /**
     * @brief Method to test getBalanceFadeSettings()
     */
    @Test
    public void test_getBalanceFadeSettings() {
        mSettingsModel.getMediaHmiData().setBalanceFadeSettings(mBalanceFadeValues);
        when(mSettingsModel.getBalanceFadeSettings()).thenReturn(mBalanceFadeValues);
        assertEquals(mBalanceFadeValues, mSettingsModel.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test getBalanceFadeSettings() with null
     */
    @Test
    public void test_getBalanceFadeSettings_null() {
        BalanceFadeValues balanceFadeValues = null;
        mSettingsModel.getMediaHmiData().setBalanceFadeSettings(balanceFadeValues);
        when(mSettingsModel.getBalanceFadeSettings()).thenReturn(null);
        assertEquals(balanceFadeValues, mSettingsModel.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test setBalanceFadeSettings()
     */
    @Test
    public void test_setBalanceFadeSettings() {
        mSettingsModel.setBalanceFadeSettings(mBalanceFadeValues);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setBalanceFadeSettings(mBalanceFadeValues);
    }

    /**
     * @brief Method to test setBalanceFadeSettings() with null
     */
    @Test
    public void test_setBalanceFadeSettings_null() {
        BalanceFadeValues balanceFadeValues = null;
        mSettingsModel.setBalanceFadeSettings(balanceFadeValues);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setBalanceFadeSettings(balanceFadeValues);
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with not Available
     */
    @Test
    public void test_setSurroundSoundSettings_notAvailable() {
        mSettingsModel.setSurroundSoundSettings(Constants.SurroundStatus.NOT_AVAILABLE);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSurroundSoundSettings(Constants.SurroundStatus.NOT_AVAILABLE);
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with available
     */
    @Test
    public void test_setSurroundSoundSettings_available() {
        mSettingsModel.setSurroundSoundSettings(Constants.SurroundStatus.AVAILABLE);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSurroundSoundSettings(Constants.SurroundStatus.AVAILABLE);
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with negative boundary
     */
    @Test
    public void test_setSurroundSoundSettings_negativeBoundary() {
        mSettingsModel.setSurroundSoundSettings(NEGATIVE_BOUNDARY);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSurroundSoundSettings(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with positive boundary
     */
    @Test
    public void test_setSurroundSoundSettings_positiveBoundary() {
        mSettingsModel.setSurroundSoundSettings(POSITIVE_BOUNDARY);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSurroundSoundSettings(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol off
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volOff() {
        mSettingsModel.setSpeedAdjustedVolSetting(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_OFF);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSpeedAdjustVolSettings(Constants.SpeedAdjustedVol
                        .SPEED_ADJUSTED_VOL_OFF);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol one
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volOne() {
        mSettingsModel.setSpeedAdjustedVolSetting(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_ONE);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSpeedAdjustVolSettings(Constants.SpeedAdjustedVol
                        .SPEED_ADJUSTED_VOL_ONE);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol two
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volTwo() {
        mSettingsModel.setSpeedAdjustedVolSetting(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_TWO);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSpeedAdjustVolSettings(Constants.SpeedAdjustedVol
                        .SPEED_ADJUSTED_VOL_TWO);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol three
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volThree() {
        mSettingsModel.setSpeedAdjustedVolSetting(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_THREE);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSpeedAdjustVolSettings(Constants.SpeedAdjustedVol
                        .SPEED_ADJUSTED_VOL_THREE);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with negative boundary
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_negativeBoundary() {
        mSettingsModel.setSpeedAdjustedVolSetting(NEGATIVE_BOUNDARY);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSpeedAdjustVolSettings(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with positive boundary
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_positiveBoundary() {
        mSettingsModel.setSpeedAdjustedVolSetting(POSITIVE_BOUNDARY);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(), times(1))
                .setSpeedAdjustVolSettings(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test getSurroundSoundSettings() with available
     */
    @Test
    public void test_getSurroundSoundSettings_available() {
        mSettingsModel.getMediaHmiData().setSurroundSoundSettings(Constants.SurroundStatus.AVAILABLE);
        when(mSettingsModel.getSurroundSoundSettings()).thenReturn(Constants.SurroundStatus.AVAILABLE);
        assertEquals(Constants.SurroundStatus.AVAILABLE, mSettingsModel.getSurroundSoundSettings());
    }

    /**
     * @brief Method to test getSurroundSoundSettings() with not available
     */
    @Test
    public void test_getSurroundSoundSettings_notAvailable() {
        mSettingsModel.getMediaHmiData().setSurroundSoundSettings(Constants.SurroundStatus.NOT_AVAILABLE);
        assertEquals(Constants.SurroundStatus.NOT_AVAILABLE, mSettingsModel.getSurroundSoundSettings());
    }

    /**
     * @brief Method to test getSurroundSoundSettings() with negative boundary
     */
    @Test
    public void test_getSurroundSoundSettings_negativeBoundary() {
        mSettingsModel.getMediaHmiData().setSurroundSoundSettings(NEGATIVE_BOUNDARY);
        when(mSettingsModel.getSurroundSoundSettings()).thenReturn(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mSettingsModel.getSurroundSoundSettings());
    }

    /**
     * @brief Method to test getSurroundSoundSettings() with positive boundary
     */
    @Test
    public void test_getSurroundSoundSettings_positiveBoundary() {
        mSettingsModel.getMediaHmiData().setSurroundSoundSettings(POSITIVE_BOUNDARY);
        when(mSettingsModel.getSurroundSoundSettings()).thenReturn(POSITIVE_BOUNDARY);
        assertEquals(POSITIVE_BOUNDARY, mSettingsModel.getSurroundSoundSettings());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with vol off
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_volOff() {
        mSettingsModel.getMediaHmiData().setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        assertEquals(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_OFF, mSettingsModel.getSpeedAdjustedVolSetting());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with vol one
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_volOne() {
        when(mMediaHmiSettingsServiceInterface.getSpeedAdjustVolSettings()).thenReturn(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        mSettingsModel.getMediaHmiData().setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        assertEquals(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_ONE, mSettingsModel.getSpeedAdjustedVolSetting());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with vol two
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_volTwo() {
        when(mMediaHmiSettingsServiceInterface.getSpeedAdjustVolSettings()).thenReturn(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        mSettingsModel.getMediaHmiData().setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        assertEquals(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_TWO, mSettingsModel.getSpeedAdjustedVolSetting());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with vol three
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_volThree() {
        when(mMediaHmiSettingsServiceInterface.getSpeedAdjustVolSettings()).thenReturn(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
        mSettingsModel.getMediaHmiData().setSpeedAdjustedVolSetting(Constants
                .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
        assertEquals(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_THREE, mSettingsModel.getSpeedAdjustedVolSetting());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with negative boundary
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_negativeBoundary() {
        when(mMediaHmiSettingsServiceInterface.getSpeedAdjustVolSettings()).thenReturn(NEGATIVE_BOUNDARY);
        mSettingsModel.getMediaHmiData().setSpeedAdjustedVolSetting(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mSettingsModel.getSpeedAdjustedVolSetting());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with positive boundary
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_positiveBoundary() {
        when(mMediaHmiSettingsServiceInterface.getSpeedAdjustVolSettings()).thenReturn(POSITIVE_BOUNDARY);
        mSettingsModel.getMediaHmiData().setSpeedAdjustedVolSetting(POSITIVE_BOUNDARY);
        assertEquals(POSITIVE_BOUNDARY, mSettingsModel.getSpeedAdjustedVolSetting());
    }

    /**
     * @brief Method to test notifyEvent notifyAllVolumeLevel
     */
    @Test
    public void test_notifyEvent_notifyAllVolumeLevel() {
        int[] data = {10, 15, 19, 1};
        VolumeData volumeData = (new VolumeData(1, data,0));
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ALL_VOLUME_LEVEL, volumeData);
        verify(mSettingPresenter, times(1)).notifyAllVolumeLevel(
                volumeData);
    }

    /**
     * @brief Method to test notifyEvent notifyAllVolumeLevel
     */
    @Test
    public void test_notifyEvent_onNotifyParkingStatus() {
        HashMap<String, Integer> map = new HashMap<>();
        map.put(MediaConstants.KEY_DD_TYPE,0);
        map.put(MediaConstants.KEY_DD_STATUS,0);
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE, map);
        mSettingPresenter.onNotifyParkingStatus(
                0,0);
        verify(mSettingPresenter, times(1)).onNotifyParkingStatus(
                0,0);
    }

    /**
     * @brief Method to test notifyEvent soundSettings with available
     */
    @Test
    public void test_notifyEvent_surroundSoundSettings_available() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS, Constants
                        .SurroundStatus.AVAILABLE);
        verify(mSettingPresenter, times(1)).onNotifySurroundSoundChange(
                Constants.SurroundStatus.AVAILABLE);
    }

    /**
     * @brief Method to test notifyEvent soundSettings with not available
     */
    @Test
    public void test_notifyEvent_surroundSoundSettings_notAvailable() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS, Constants
                        .SurroundStatus.NOT_AVAILABLE);
        verify(mSettingPresenter, times(1)).onNotifySurroundSoundChange(
                Constants.SurroundStatus.NOT_AVAILABLE);
    }

    /**
     * @brief Method to test notifyEvent surroundSoundSettings with negative boundary
     */
    @Test
    public void test_notifyEvent_surroundSoundSettings_negativeBoundary() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS, NEGATIVE_BOUNDARY);
        verify(mSettingPresenter, times(1))
                .onNotifySurroundSoundChange(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test notifyEvent surroundSoundSettings with positive boundary
     */
    @Test
    public void test_notifyEvent_surroundSoundSettings_positiveBoundary() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS, POSITIVE_BOUNDARY);
        verify(mSettingPresenter, times(1))
                .onNotifySurroundSoundChange(POSITIVE_BOUNDARY);
    }

    /**
     *@brief Method to test notifyEvent speedAdjustedVolSetting with vol off
     */
    @Test
    public void test_notifyEvent_speedAdjustedVolSetting_volOff() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE, Constants
                        .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        verify(mSettingPresenter, times(1)).onNotifySpeedAdjustedVolumeChange
                (Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
    }

    /**
     *@brief Method to test notifyEvent speedAdjustedVolSetting with vol one
     */
    @Test
    public void test_notifyEvent_speedAdjustedVolSetting_volOne() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE, Constants
                        .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        verify(mSettingPresenter, times(1)).onNotifySpeedAdjustedVolumeChange
                (Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
    }

    /**
     *@brief Method to test notifyEvent speedAdjustedVolSetting) with vol two
     */
    @Test
    public void test_notifyEvent_speedAdjustedVolSetting_volTwo() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE, Constants
                        .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        verify(mSettingPresenter, times(1)).onNotifySpeedAdjustedVolumeChange
                (Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
    }

    /**
     *@brief Method to test notifyEvent speedAdjustedVolSetting with vol three
     */
    @Test
    public void test_notifyEvent_speedAdjustedVolSetting_volThree() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE, Constants
                        .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
        verify(mSettingPresenter, times(1)).onNotifySpeedAdjustedVolumeChange
                (Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
    }

    /**
     *@brief Method to test notifyEvent speedAdjustedVolSetting with negative boundary
     */
    @Test
    public void test_notifyEvent_speedAdjustedVolSetting_negativeBoundary() {
        mSettingsModel.notifyEvent(
                MediaConstants.ServiceEvent
                        .AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE,NEGATIVE_BOUNDARY);
        verify(mSettingPresenter, times(1)).onNotifySpeedAdjustedVolumeChange
                (NEGATIVE_BOUNDARY);
    }

    /**
     *@brief Method to test notifyEvent speedAdjustedVolSetting with positive boundary
     */
    @Test
    public void test_notifyEvent_speedAdjustedVolSetting_positiveBoundary() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE, POSITIVE_BOUNDARY);
        verify(mSettingPresenter, times(1)).onNotifySpeedAdjustedVolumeChange
                (POSITIVE_BOUNDARY);
    }

    /**
     *@brief Method to test notifyEvent loudness on setting
     */
    @Test
    public void test_notifyEvent_loudnessSetting_on() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_LOUDNESS_STATUS, POSITIVE_BOUNDARY);
    }

    /**
     *@brief Method to test notifyEvent loudness off setting
     */
    @Test
    public void test_notifyEvent_loudnessSetting_off() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_LOUDNESS_STATUS, NEGATIVE_BOUNDARY);

    }

    /**
     * @brief Method to test Method to test getEqualizerSettings()
     */
    @Test
    public void test_getEqualizerSettings() {
        mSettingsModel.getMediaHmiData().setEqualizerValues(mEqualizerValues);
        when(mSettingsModel.getEqualizerSettings()).thenReturn(mEqualizerValues);
        assertEquals(mEqualizerValues, mSettingsModel.getEqualizerSettings());
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings()
     */
    @Test
    public void test_setEqualizerTrebleSettings() {
        mSettingsModel.setEqualizerTrebleSettings(mSoundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerTrebleSettings(mSoundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings() with null value
     */
    @Test
    public void test_setEqualizerTrebleSettings_null() {
        SoundSettingAdjust soundSettingAdjust = null;
        mSettingsModel.setEqualizerTrebleSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerTrebleSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings() with invalid value negative boundary
     */
    @Test
    public void test_setEqualizerTrebleSettings_invalid() {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, NEGATIVE_BOUNDARY);
        mSettingsModel.setEqualizerTrebleSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerTrebleSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings() with invalid +value
     */
    @Test
    public void test_setEqualizerTrebleSettings_valid() {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, POSITIVE_BOUNDARY);
        mSettingsModel.setEqualizerTrebleSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerTrebleSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings()
     */
    @Test
    public void test_setEqualizerMiddleSettings() {
        mSettingsModel.setEqualizerMiddleSettings(mSoundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerMiddleSettings(mSoundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with null
     */
    @Test
    public void test_setEqualizerMiddleSettings_null() {
        SoundSettingAdjust soundSettingAdjust = null;
        mSettingsModel.setEqualizerMiddleSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerMiddleSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with invalid value negative boundary
     */
    @Test
    public void test_setEqualizerMiddleSettings_negative_boundary() {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, NEGATIVE_BOUNDARY);
        mSettingsModel.setEqualizerMiddleSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerMiddleSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with invalid +value
     */
    @Test
    public void test_setEqualizerMiddleSettings_valid() {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, POSITIVE_BOUNDARY);
        mSettingsModel.setEqualizerMiddleSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerMiddleSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerBassSettings()
     */
    @Test
    public void test_setEqualizerBassSettings() {
        mSettingsModel.setEqualizerBassSettings(mSoundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerBassSettings(mSoundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerBassSettings() with null
     */
    @Test
    public void test_setEqualizerBassSettings_null() {
        SoundSettingAdjust soundSettingAdjust = null;
        mSettingsModel.setEqualizerBassSettings(mSoundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerBassSettings(mSoundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerBassSettings() with invalid  negative value
     */
    @Test
    public void test_setEqualizerBassSettings_negative_boundary() {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, NEGATIVE_BOUNDARY);
        mSettingsModel.setEqualizerBassSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerBassSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with invalid +value
     */
    @Test
    public void test_setEqualizerBassSettings_valid() {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, POSITIVE_BOUNDARY);
        mSettingsModel.setEqualizerBassSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setEqualizerBassSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test getAuxVolOffsetSettings()
     */
    @Test
    public void test_getAuxVolOffsetSettings() {
        mSettingsModel.getMediaHmiData().setAuxVolumeOffset(MediaConstants.CONST_ZERO);
        assertEquals(MediaConstants.CONST_ZERO, mSettingsModel.getAuxVolOffsetSettings());
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings()
     */
    @Test
    public void test_setAuxVolOffsetSettings() {
        mSettingsModel.setAuxVolOffsetSettings(mSoundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setAuxVolOffsetSettings(mSoundSettingAdjust);
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings() with null
     */
    @Test
    public void test_setAuxVolOffsetSettings_null() {
        SoundSettingAdjust soundSettingAdjust = null;
        mSettingsModel.setAuxVolOffsetSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setAuxVolOffsetSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings() with invalid +value
     */
    @Test
    public void test_setAuxVolOffsetSettings_valid() {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, POSITIVE_BOUNDARY);
        mSettingsModel.setAuxVolOffsetSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setAuxVolOffsetSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings() with invalid -value
     */
    @Test
    public void test_setAuxVolOffsetSettings_invalid() {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, NEGATIVE_BOUNDARY);
        mSettingsModel.setAuxVolOffsetSettings(soundSettingAdjust);
        verify(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface(),
                times(1)).setAuxVolOffsetSettings(soundSettingAdjust);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUX_VOLUME_SETTINGS
     */
    @Test
    public void test_notifyEvent_auxVolStatus() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUX_VOLUME_SETTINGS,
                MediaConstants.CONST_ZERO);
        verify(mSettingPresenter, times(1))
                .onNotifyAuxVolumeOffsetStatus(MediaConstants.CONST_ZERO);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUX_VOLUME_SETTINGS with invalid
     */
    @Test
    public void test_notifyEvent_auxVolStatus_invalid() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUX_VOLUME_SETTINGS,
                MediaConstants.ITEM_INVALID);
        verify(mSettingPresenter, times(1))
                .onNotifyAuxVolumeOffsetStatus(MediaConstants.ITEM_INVALID);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_EQUALIZER_SETTINGS
     */
    @Test
    public void test_notifyEvent_equalizerval() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EQUALIZER_SETTINGS,
                mEqualizerValues);
        verify(mSettingPresenter, times(1))
                .onNotifyEqualizerStatus(mEqualizerValues);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_EQUALIZER_SETTINGS with null
     */
    @Test
    public void test_notifyEvent_equalizerval_null() {
        EqualizerValues equalizerValues = null;
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EQUALIZER_SETTINGS,
                equalizerValues);
        verify(mSettingPresenter, times(1))
                .onNotifyEqualizerStatus(equalizerValues);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS
     *        radio Off with door positive boundry
     */
    @Test
    public void test_notifyEvent_radio_off_with_door_positive_boundry() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent
                        .AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS, POSITIVE_BOUNDARY);
        verify(mSettingPresenter, times(1))
                .onNotifyRadioOffWithDoorStatus(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS
     *        radio Off with door negative boundry
     */
    @Test
    public void test_notifyEvent_radio_off_with_door_negative_boundry() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent
                        .AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS, NEGATIVE_BOUNDARY);
        verify(mSettingPresenter, times(1))
                .onNotifyRadioOffWithDoorStatus(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUTO_RADIO_STATUS auto radio On
     *        negative boundry
     */
    @Test
    public void test_notifyEvent_auto_radio_negative_boundry() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                NEGATIVE_BOUNDARY);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoRadioStatus(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test notifyEvent() with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT auto radio
     *        On out boundry
     */
    @Test
    public void test_notifyEvent_auto_radio_out_boundry() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                POSITIVE_BOUNDARY);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoRadioStatus(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUTO_PLAY_STATUS auto play positive
     *        boundry
     */
    @Test
    public void test_notifyEvent_auto_play_positive_boundry() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                POSITIVE_BOUNDARY);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoPlayStatus(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUTO_PLAY_STATUS  auto play negative
     *        boundry
     */
    @Test
    public void test_notifyEvent_auto_play_negative_boundry() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                NEGATIVE_BOUNDARY);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoPlayStatus(NEGATIVE_BOUNDARY);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUTO_PLAY_STATUS auto play On
     */
    @Test
    public void test_notifyEvent_auto_play_on() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                Constants.AutoPlayStatus.AUTO_PLAY_ON);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoPlayStatus(Constants.AutoPlayStatus.AUTO_PLAY_ON);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUTO_PLAY_STATUS auto play Off
     */
    @Test
    public void test_notifyEvent_auto_play_off() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoPlayStatus(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUTO_PLAY_STATUS auto play Recall
     */
    @Test
    public void test_notifyEvent_auto_play_recall() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                Constants.AutoRadioStatus.AUTO_RADIO_ON);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoPlayStatus(Constants.AutoRadioStatus.AUTO_RADIO_ON);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUTO_RADIO_STATUS auto radio On
     */
    @Test
    public void test_notifyEvent_auto_radio_on() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                Constants.AutoRadioStatus.AUTO_RADIO_ON);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoRadioStatus(Constants.AutoRadioStatus.AUTO_RADIO_ON);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUTO_RADIO_STATUS auto radio Off
     */
    @Test
    public void test_notifyEvent_auto_radio_off() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoRadioStatus(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUTO_RADIO_STATUS auto radio recall
     */
    @Test
    public void test_notifyEvent_auto_radio_recall() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
        verify(mSettingPresenter, times(1))
                .onNotifyAutoRadioStatus(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS
     *        radio Off with door On
     */
    @Test
    public void test_notifyEvent_radio_off_with_on() {
        mSettingsModel.notifyEvent(MediaConstants
                        .ServiceEvent.AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS,
                Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
        verify(mSettingPresenter, times(1))
                .onNotifyRadioOffWithDoorStatus(Constants
                        .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS
     *        radio Off with door Off
     */
    @Test
    public void test_notifyEvent_radio_off_with_off() {
        mSettingsModel.notifyEvent(MediaConstants
                        .ServiceEvent.AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS,
                Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
        verify(mSettingPresenter, times(1))
                .onNotifyRadioOffWithDoorStatus(Constants
                        .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST.
     */
    @Test
    public void test_notifyEvent_favouriteSportsTeamList() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST,
                mFavouriteTeamList);
        verify(mSettingPresenter, times(1))
                .onNotifyFavouriteSportsTeamList(mFavouriteTeamList);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST with null.
     */
    @Test
    public void test_notifyEvent_favouriteSportsTeamList_null() {
        List<SportsTeamAlertInfo> sportsTeamAlertInfo = null;
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST,
                sportsTeamAlertInfo);
        verify(mSettingPresenter, times(1))
                .onNotifyFavouriteSportsTeamList(sportsTeamAlertInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST.
     */
    @Test
    public void test_notifyEvent_SportsTeamListForLeague() {

        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST,
                bundle);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST with null.
     */
    @Test
    public void test_notifyEvent_SportsTeamListForLeague_null() {

        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST,
                bundle);

    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST.
     */
    @Test
    public void test_notifyEvent_onNotifySportsLeagueList() {
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST,
                mLeagueInfo);
        verify(mSettingPresenter, times(1))
                .onNotifySportsLeagueList(mLeagueInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SXM_NOTIFY_SPORTS_TEAM_STATUS.
     */
    @Test
    public void test_notifyEvent_onNotifySportsTeamAlertStatus() {
        Bundle alertBundle = new Bundle();
        alertBundle.putInt(SiriusXmConstants
                .BUNDLE_SXM_SPORTS_TEAM_POSITION, 1);
        alertBundle.putInt(SiriusXmConstants
                .BUNDLE_SXM_SPORTS_TEAM_ALERT_STATUS, 0);
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFY_SPORTS_TEAM_STATUS,
                alertBundle);
        mSettingPresenter.onNotifySportsTeamAlertStatus(1, 1);
        verify(mSettingPresenter, times(1))
                .onNotifySportsTeamAlertStatus(1, 1);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST with null.
     */
    @Test
    public void test_notifyEvent_onNotifySportsLeagueList_null() {
        List<LeagueInfo> leagueInfo = null;
        mSettingsModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST,
                leagueInfo);
        verify(mSettingPresenter, times(1))
                .onNotifySportsLeagueList((List<LeagueInfo>) leagueInfo);
    }

    /**
     * @brief Method to test getSportsAlerts().
     */
    @Test
    public void test_getSportsAlerts() {
        assertEquals(MediaConstants.CONST_ZERO, mSettingsModel.getSportsAlerts());
        verify(mSiriusxmHmiServiceInterface,
                times(1)).getSportsAlerts();
    }

    /**
     * @brief Method to test getSportsLeagueList().
     */
    @Test
    public void test_getSportsLeagueList() {
        assertEquals(MediaConstants.CONST_ZERO, mSettingsModel.getSportsLeagueList());
        verify(mSiriusxmHmiServiceInterface,
                times(1)).getSportsLeagueList();
    }

    /**
     * @brief Method to test getSportsLeagueTeamList().
     */
    @Test
    public void test_getSportsLeagueTeamList() {
        assertEquals(MediaConstants.CONST_ZERO, mSettingsModel.getSportsLeagueTeamList(POSITIVE_BOUNDARY));
        verify(mSiriusxmHmiServiceInterface,
                times(1)).getSportsLeagueTeamList(POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test removeSportsTeamAlert()
     */
    @Test
    public void test_removeSportsTeamAlert() {
        mSettingsModel.removeSportsTeamAlert(POSITIVE_BOUNDARY,POSITIVE_BOUNDARY , 0);
        verify(mSiriusxmHmiServiceInterface,
                times(1)).removeSportsTeamAlert(POSITIVE_BOUNDARY,POSITIVE_BOUNDARY , 0);
    }

    /**
     * @brief Method to test enableSportsAlert() with true.
     */
    @Test
    public void test_enableSportsAlert_true() {
        mSettingsModel.enableSportsAlert(SiriusxmConstants
                .AlertNotifications.ENABLE);
        verify(mSiriusxmHmiServiceInterface, times(1)).enableSportsAlert(SiriusxmConstants
                .AlertNotifications.ENABLE);
    }

    /**
     * @brief Method to test setTuneStart with true.
     */
    @Test
    public void test_setTuneStart_true() {
        mSettingsModel.setTuneStart(true);
        verify(mSiriusxmHmiServiceInterface, times(1)).setTuneStart(true);
    }

    /**
     * @brief Method to test setTuneStart with false.
     */
    @Test
    public void test_setTuneStart_false() {
        mSettingsModel.setTuneStart(false);
        verify(mSiriusxmHmiServiceInterface, times(1)).setTuneStart(false);
    }

    /**
     * @brief Method to test setBlockExplicit with false.
     */
    @Test
    public void test_setBlockExplicit_false() {
        mSettingsModel.setBlockExplicit(false);
        verify(mSiriusxmHmiServiceInterface, times(1)).setBlockExplicit(false);
    }


    /**
     * @brief Method to test getTuneStart with false.
     */
    @Test
    public void test_getTuneStart_true() {
        mSettingsModel.setTuneStart(true);
        when(mSiriusxmHmiServiceInterface.getTuneStart()).thenReturn(1);
        Assert.assertEquals(1,mSettingsModel.getTuneStart());
    }


    /**
     * @brief Method to test getAvailableNotificationSettings
     */
    @Test
    public void test_getAvailableNotificationSettings() {
        Assert.assertNotNull(mSettingsModel.getAvailableNotificationSettings());
    }

    /**
     * @brief Method to test getBlockExplicit with false.
     */
    @Test
    public void test_getBlockExplicit_false() {
        mSettingsModel.setBlockExplicit(false);
        Assert.assertEquals(0,mSettingsModel.getBlockExplicit());
    }

    /**
     * @brief Method to test getBlockExplicit with false.
     */
    @Test
    public void test_getSportsNotificationStatus() {
        when(mSiriusxmHmiServiceInterface.getAllSportsTeamAlertStatus()).thenReturn(0);
        Assert.assertEquals(0,mSettingsModel.getSportsNotificationStatus());
    }

    /**
     * @brief Method to test getBlockExplicitStatus with false.
     */
    @Test
    public void test_getBlockExplicitStatus() {
        when(mSiriusxmHmiData.getBlockExplicitStatus()).thenReturn(true);
        Assert.assertEquals(true,mSettingsModel.getBlockExplicitStatus());
    }


    /**
     * @brief Method to test getTuneStartStatus with false.
     */
    @Test
    public void test_getTuneStartStatus() {
        when(mSiriusxmHmiData.getTuneStartStatus()).thenReturn(true);
        Assert.assertEquals(true,mSettingsModel.getTuneStartStatus());
    }

    /**
     * @brief Method to test getSubscriptionStatus.
     */
    @Test
    public void test_getSubscriptionStatus() {
        when(mSiriusxmHmiData.getSubscriptionStatus()).thenReturn(0);
        Assert.assertEquals(0,mSettingsModel.getSubscriptionStatus());
    }

    /**
     * @brief Method to test getSubscriptionStatusFromHmiData.
     */
    @Test
    public void test_getSubscriptionStatusFromHmiData() {
        when(mSiriusxmHmiData.getSubscriptionStatus()).thenReturn(0);
        Assert.assertEquals(0,mSettingsModel.getSubscriptionStatusFromHmiData());
    }

    /**
     * @brief Method to test showSubscriptionModal.
     */
    @Test
    public void test_showSubscriptionModal() {
        when(mSiriusxmHmiServiceInterface.showSubscriptionModal()).thenReturn(0);
        Assert.assertEquals(0,mSettingsModel.showSubscriptionModal());
    }

    /**
     * @brief Method to test getSubscriptionStatus with false.
     */
    @Test
    public void test_setAllNotifications() {
        mSiriusxmHmiServiceInterface.setAllNotifications(1);
        verify(mSiriusxmHmiServiceInterface,atLeastOnce()).setAllNotifications(1);
    }

    /**
     * @brief Method to test enableSportsAlert() with false.
     */
    @Test
    public void test_enableSportsAlert_false() {
        mSettingsModel.enableSportsAlert(SiriusxmConstants
                .AlertNotifications.DISABLE);
        verify(mSiriusxmHmiServiceInterface, times(1)).enableSportsAlert(SiriusxmConstants
                .AlertNotifications.DISABLE);
    }

    /**
     * @brief Method to test addNewSportsTeamAlerts().
     */
    @Test
    public void test_addNewSportsTeamAlerts() {
        mSettingsModel.addNewSportsTeamAlerts(mSportsTeamAlertInfo, 0);
        verify(mSiriusxmHmiServiceInterface,
                times(1)).addNewSportsTeamAlerts(mSportsTeamAlertInfo, 0);
    }

    /**
     * @brief Method to test addNewSportsTeamAlerts() with null.
     */
    @Test
    public void test_addNewSportsTeamAlerts_null() {
        SportsTeamAlertInfo sportsTeamAlertInfo = null;
        mSettingsModel.addNewSportsTeamAlerts(sportsTeamAlertInfo ,0);
        verify(mSiriusxmHmiServiceInterface,
                times(1)).addNewSportsTeamAlerts(sportsTeamAlertInfo, 0);
    }

    /**
     * @brief Method to test enableOrDisableTeamSportsAlerts() with disable.
     */
    @Test
    public void test_enableOrDisableTeamSportsAlerts_enable() {
        assertEquals(MediaConstants.CONST_ZERO, mSettingsModel.enableOrDisableTeamSportsAlerts(0,POSITIVE_BOUNDARY));
        verify(mSiriusxmHmiServiceInterface,
                times(0)).enableOrDisableTeamSportsAlerts(1,POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method for test get all volume levels
     */
    @Test
    public void test_getAllVolumeLevel() {
        mSettingsModel.getAllVolumeLevel(Constants.VolumeRequest.REQ_MED_VOL_ADJ_GET);
    }

    /**
     * @brief Method for get all volume levels
     */
    public void test_getArtistAndSongAlerts() {
       Assert.assertNotNull(mSettingsModel.getArtistAndSongAlerts());
    }


    /**
     * @brief Method to test enableOrDisableTeamSportsAlerts() with enable.
     */
    @Test
    public void test_enableOrDisableTeamSportsAlerts_disable() {
        assertEquals(MediaConstants.CONST_ZERO, mSettingsModel.enableOrDisableTeamSportsAlerts(1,POSITIVE_BOUNDARY));
        verify(mSiriusxmHmiServiceInterface,
                times(1)).enableOrDisableTeamSportsAlerts(1,POSITIVE_BOUNDARY);
    }

    /**
     * @brief Method to test getArtistSongNotificationStatus.
     */
    @Test
    public void test_getArtistSongNotificationStatus() {
        when(mSiriusxmHmiServiceInterface.getAllArtistAndSongAlertStatus()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mSettingsModel.getArtistSongNotificationStatus());
    }

    /**
     * @brief Method to test getSupportWebAddress.
     */
    @Test
    public void test_getSupportWebAddress() {
        when(mSiriusxmHmiServiceInterface.getSupportWebAddress()).thenReturn(0);
        assertEquals(0, mSettingsModel.getSupportWebAddress());
    }

    /**
     * @brief Method to test getAllArtistAlertStatus.
     */
    @Test
    public void test_getAllArtistAlertStatus() {
        when(mSiriusxmHmiData.getArtistSongNotificationStatus()).thenReturn(true);
        assertEquals(true, mSettingsModel.getAllArtistAlertStatus());
    }

    /**
     * @brief Method to test getAllArtistAlertStatus.
     */
    @Test
    public void test_getActivePhoneus() {
        String activePhone= "00:12:00:11";
        when(mSiriusxmHmiServiceInterface.getActivePhone()).thenReturn(activePhone);
        assertEquals(activePhone, mSettingsModel.getActivePhone());
    }

    /**
     * @brief Method to test dial.
     */
    @Test
    public void test_dial() {
        mSiriusxmHmiServiceInterface.dial("0123","0E:1C");
        SettingsModelImpl settingsModel = Mockito.spy(mSettingsModel);
        settingsModel.dial("0123","0E:1C");
        verify(settingsModel, atLeastOnce()).dial("0123","0E:1C");
    }

    /**
     * @brief Method to test dial.
     */
    @Test
    public void test_isActiveCallAvailable() {
        when( mSiriusxmHmiServiceInterface.isActiveCallAvailable()).thenReturn(true);
        assertEquals(true, mSettingsModel.isActiveCallAvailable());
    }

    /**
     * @brief Method to test dial.
     */
    @Test
    public void test_addSportsTeamAlertState() {
        when(mSiriusxmHmiServiceInterface.
                addSportsTeamAlertState(1,1,true)).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mSettingsModel.addSportsTeamAlertState(1,1,true));
    }


    /**
     * @brief Method to test getAllSportsAlertStatus().
     */
    @Test
    public void test_getAllSportsAlertStatus() {
        when(mSiriusxmHmiData.getSportsNotificationStatus()).thenReturn(true);
        assertEquals(true, mSettingsModel.getAllSportsAlertStatus());
    }

    /**
     * @brief Method to test getServiceState().
     */
    @Test
    public void test_getServiceState() {
        when(mSiriusxmHmiServiceInterface.getServiceState()).thenReturn(1);
        assertEquals(1, mSettingsModel.getServiceState());
    }

    /**
     * @brief Method to test getRadioId for verify().
     */
    @Test
    public void test_getRadioId() {
        mSiriusxmHmiServiceInterface.getRadioId();
        verify(mSiriusxmHmiServiceInterface, atLeastOnce()).getRadioId();
    }

    /**
     * @brief Method to test getRadioId().
     */
    @Test
    public void test_getRadioId_ForValid() {
        when(mSiriusxmHmiServiceInterface.getRadioId()).thenReturn("R123456");
        assertEquals("R123456", mSettingsModel.getRadioId());
    }

    /**
     * @brief Method to test getContactPhoneNumber().
     */
    @Test
    public void test_getContactPhoneNumber() {
        when(mSiriusxmHmiServiceInterface.getContactPhoneNumber()).thenReturn(1);
        assertEquals(1, mSettingsModel.getContactPhoneNumber());
    }

    /**
     * @brief Method to test getSongArtistAlertStatus().
     */
    @Test
    public void test_getSongArtistAlertStatus() {
        when(mSiriusxmHmiData.getArtistSongNotificationStatus()).thenReturn(true);
        assertEquals(true, mSettingsModel.getSongArtistAlertStatus());
    }

    /**
     * @brief Method to test getSportsAlertStatus().
     */
    @Test
    public void test_getSportsAlertStatus() {
        when(mSiriusxmHmiData.getSportsNotificationStatus()).thenReturn(true);
        assertEquals(true, mSettingsModel.getSportsAlertStatus());
    }

    /**
     * @brief Method to test getSportsAlertStatus() for verify.
     */
    @Test
    public void test_getSportsAlertStatus_ForVerify() {
        mSettingsModel.getSportsAlertStatus();

    }

    /**
     * @brief Method to test getAllNotificationStatus().
     */
    @Test
    public void test_getAllNotificationStatus() {
        when(mSiriusxmHmiData.getAllNotificationStatus()).thenReturn(true);
        assertEquals(true, mSettingsModel.getAllNotificationStatus());
    }

    /**
     * @brief Method to test getAllNotificationStatus() for verify.
     */
    @Test
    public void test_getAllNotificationStatus_ForVerify() {
        mSettingsModel.getAllNotifications();
        verify(mSiriusxmHmiServiceInterface, atLeastOnce()).getAllNotifications();
    }
}
