/**
 * @file RadioPopupPresetPlayingPresenterImplTest.java
 * @brief This file contains the test implementations for MixedPresetModelImpl class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Harish Kumar K
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioPopupPresetPlayingModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPopupPresetPlayingView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for RadioPopupPresetPlayingPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        ServiceInterfaceManager.class,
        RadioHmiServiceInterface.class,SourceStateInfo.class,RadioHmiData.class,StationInfo.class
})
public class RadioPopupPresetPlayingPresenterImplTest {

    /**
     * Variable to store  mock object of IRadioPopupPresetPlayingView.
     */
    @Mock
    IRadioPopupPresetPlayingView mRadioPopupPresetPlayingView;

    /**
     * variable store object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store object mock object of IRadioPopupPresetPlayingModel.
     */
    @Mock
    IRadioPopupPresetPlayingModel mRadioPopupPresetPlayingModel;

    /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store object mock object of SourceStateInfo.
     */
    @Mock
    SourceStateInfo mSorceStateInfo;

    /**
     * Variable to store object mock object of SourceStateInfo.
     */
    @Mock
    StationInfo mStationInfo;

    /**
     * Variable to store object mock object of IMediaBaseView.
     */
    @Mock
    IMediaBaseView mMediaBaseView;

    /**
     * variable to store mock object of MediaHmiData.
     */
    @Mock
    MediaHmiData mediaHmiData;

    /**
     * Variable to store object mock object of IMediaBaseModel.
     */
    @Mock
    IMediaBaseModel mMediaBaseModel;

    /**
     * Variable to store object mock object of MediaHmiServiceInterface.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * variable to store mock object of RadioHmiServiceInterface.
     */
    @Mock
    private RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store mock object.
     */
    @Mock
    private Object mObject;

    /**
     * variable to store mock object of RadioPopupPresetPlayingPresenterImpl.
     */
    @InjectMocks
    RadioPopupPresetPlayingPresenterImpl radioPopupPresetPlayingPresenterImpl;

    @Mock
    Context mContext;


    /**
     *  Method to setup test.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        suppress(constructor(MediaBaseModelImpl.class));
        suppress(methodsDeclaredIn(MediaBaseModelImpl.class));
        suppress(constructor(MediaBasePresenterImpl.class));
        suppress(methodsDeclaredIn(MediaBasePresenterImpl.class));
        suppress(methodsDeclaredIn(IMediaServiceRequests.class));
        suppress(methodsDeclaredIn(IMediaBaseModel.class));
        suppress(methodsDeclaredIn(IMediaBasePresenter.class));
        try {
            Field stepExprField = radioPopupPresetPlayingPresenterImpl.getClass().getDeclaredField("mRadioPopupPresetPlayingModel");
            FieldSetter.setField(radioPopupPresetPlayingPresenterImpl, stepExprField, mRadioPopupPresetPlayingModel);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        Mockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        Mockito.when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mediaHmiData);
        Mockito.when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        Mockito.when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
    }

    /**
     * @brief method to test getPresetInfoList .
     */
    @Test
    public void test_getPresetInfoList() throws Exception {
        radioPopupPresetPlayingPresenterImpl.getPresetInfoList(mContext);
    }

    /**
     * @brief method to test onNotifyGetPresetInfoListSuccess with not null.
     */
    @Test
    public void test_onNotifyGetPresetInfoListSuccess() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyGetPresetInfoListSuccess(new ArrayList<>(Collections.singletonList(new PresetInfo())));
    }

    /**
     * @brief method to test onNotifyGetPresetInfoListFailure .
     */
    @Test
    public void test_onNotifyGetPresetInfoListFailure() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyGetPresetInfoListFailure("errorMsg");
    }

    /**
     * @brief method to test tunePreset.
     */
    @Test
    public void test_tunePreset() throws Exception {
        radioPopupPresetPlayingPresenterImpl.tunePreset(0, new StationIdInfo());
    }

    /**
     * @brief method to test OnNotifyTuneStationStatus .
     */
    @Test
    public void test_onNotifyTuneStationStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyTuneStationStatus(0);
    }

    /**
     * @brief method to test onNotifyTuneStationStatusElsePart .
     */
    @Test
    public void test_onNotifyTuneStationStatusElsePart() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyTuneStationStatus(1);
    }

    /**
     * @brief method to test setSelectedSource  .
     */
    @Test
    public void test_setSelectedSource() throws Exception {
        radioPopupPresetPlayingPresenterImpl.setSelectedSource(0);
    }

    /**
     * @brief method to test setHighlightedIndex .
     */
    @Test
    public void test_setHighlightedIndex() throws Exception {
        radioPopupPresetPlayingPresenterImpl.setHighlightedIndex(0);
    }

    /**
     * @brief method to test releaseModelResource .
     */
    @Test
    public void test_releaseModelResource() throws Exception {
        radioPopupPresetPlayingPresenterImpl.releaseModelResource();
    }

    /**
     * @brief method to test setPresetButtonPressStatus .
     */
    @Test
    public void test_setPresetButtonPressStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.setPresetButtonPressStatus(true);
    }

    /**
     * @brief method to test getHighLightedIndex .
     */
    @Test
    public void test_getHighLightedIndex() throws Exception {
        when(mRadioPopupPresetPlayingModel.getHighLightedIndex()).thenReturn(0);
        int result = radioPopupPresetPlayingPresenterImpl.getHighLightedIndex();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test InitBasePresenter   .
     */

    @Test
    public void test_initBasePresenter() throws Exception {
        radioPopupPresetPlayingPresenterImpl.start();
    }

    /**
     * @brief method to test start .
     */
    @Test
    public void test_start() throws Exception {
        radioPopupPresetPlayingPresenterImpl.start();
    }

    /**
     * @brief method to test stop.
     */
    @Test
    public void test_stop() throws Exception {
        radioPopupPresetPlayingPresenterImpl.stop();
    }

    /**
     * @brief method to test getCurrentPlayStatus   .
     */
    @Test
    public void test_getCurrentPlayStatus() throws Exception {
        when(mRadioPopupPresetPlayingModel.getCurrentPlayStatus()).thenReturn(0);
        when(mMediaBaseModel.getCurrentPlayStatus()).thenReturn(0);
        int result = radioPopupPresetPlayingPresenterImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test onTuneKnobBrowseEnter .
     */
    @Test
    public void test_onTuneKnobBrowseEnter() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onTuneKnobBrowseEnter();
    }

    /**
     * @brief method to test onTuneKnobScrolledRight.
     */
    @Test
    public void test_onTuneKnobScrolledRight() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onTuneKnobScrolledRight(0);
    }

    /**
     * @brief method to test onTuneKnobScrolledLeft .
     */
    @Test
    public void test_onTuneKnobScrolledLeft() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onTuneKnobScrolledLeft(0);
    }

    /**
     * @brief method to test onPresetButtonPressed .
     */
    @Test
    public void test_onPresetButtonPressed() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onPresetButtonPressed(0, new StationIdInfo(), 1,1);
    }

    /**
     * @brief method to test getCurrentFragment.
     */
    @Test
    public void test_getCurrentFragment() throws Exception {
        when(mRadioPopupPresetPlayingModel.getCurrentFragment()).thenReturn(0);
        when(mMediaBaseModel.getCurrentFragment()).thenReturn(0);
        int result = radioPopupPresetPlayingPresenterImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test setCurrentFragment.
     */
    @Test
    public void test_setCurrentFragment() throws Exception {
        radioPopupPresetPlayingPresenterImpl.setCurrentFragment(0);
    }

    /**
     * @brief method to test getAppActiveStatus .
     */
    @Test
    public void test_getAppActiveStatus() throws Exception {
        when(mRadioPopupPresetPlayingModel.getAppActiveStatus()).thenReturn(0);
        when(mMediaBaseModel.getAppActiveStatus()).thenReturn(0);
        int result = radioPopupPresetPlayingPresenterImpl.getAppActiveStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test setAppActiveStatus .
     */
    @Test
    public void test_setAppActiveStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.setAppActiveStatus(0);
    }

    /**
     * @brief method to test getCurrentSourceState .
     */
    @Test
    public void test_getCurrentSourceState() throws Exception {
        when(mRadioPopupPresetPlayingModel.getCurrentSourceState()).thenReturn(new SourceStateInfo(0));
        when(mMediaBaseModel.getCurrentSourceState()).thenReturn(new SourceStateInfo(0));
        SourceStateInfo result = radioPopupPresetPlayingPresenterImpl.getCurrentSourceState();
    }

    /**
     * @brief method to test getConnectionStatus .
     */
    @Test
    public void test_getConnectionStatus() throws Exception {
        when(mRadioPopupPresetPlayingModel.getConnectionStatus(anyInt())).thenReturn(0);
        when(mMediaBaseModel.getConnectionStatus(anyInt())).thenReturn(0);
        int result = radioPopupPresetPlayingPresenterImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test getConnectedDeviceType .
     */
    @Test
    public void test_getConnectedDeviceType() throws Exception {
        when(mRadioPopupPresetPlayingModel.getConnectedDeviceType(anyInt())).thenReturn(0);
        when(mMediaBaseModel.getConnectedDeviceType(anyInt())).thenReturn(0);
        int result = radioPopupPresetPlayingPresenterImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test getJudgementState  .
     */
    @Test
    public void test_getJudgementState() throws Exception {
        when(mRadioPopupPresetPlayingModel.getJudgementState(anyInt())).thenReturn(0);
        when(mMediaBaseModel.getJudgementState(anyInt())).thenReturn(0);
        int result = radioPopupPresetPlayingPresenterImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test getIndexingStatus .
     */
    @Test
    public void test_getIndexingStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.getIndexingStatus();
    }

    /**
     * @brief method to test playConfirmationTone .
     */
    @Test
    public void test_playConfirmationTone() throws Exception {
        radioPopupPresetPlayingPresenterImpl.playConfirmationTone(0);
    }

    /**
     * @brief method to test OnNotifyDdStateChanged .
     */
    @Test
    public void test_onNotifyDdStateChangedJudgeAndRestricState() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyDdStateChanged(0, 0);
    }

    /**
     * @brief method to test OnNotifyPersonalAccountUpdated .
     */
    @Test
    public void test_onNotifyPersonalAccountUpdatedSingleParam() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyPersonalAccountUpdated(0);
    }

    /**
     * @brief method to test GetVehicleConfiguration .
     */
    @Test
    public void test_getVehicleConfiguration() throws Exception {
        try {
            Field stepExprFieldRadioPopupPresetPlayingModel = radioPopupPresetPlayingPresenterImpl.getClass().getDeclaredField("mRadioPopupPresetPlayingModel");
            FieldSetter.setField(radioPopupPresetPlayingPresenterImpl, stepExprFieldRadioPopupPresetPlayingModel, mRadioPopupPresetPlayingModel);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(mRadioPopupPresetPlayingModel.getVehicleConfiguration()).thenReturn(new VehicleConfig(null));
        when(mMediaBaseModel.getVehicleConfiguration()).thenReturn(new VehicleConfig(null));
        radioPopupPresetPlayingPresenterImpl.getVehicleConfiguration();
    }

    /**
     * @brief method to test RequestRadioMuteState .
     */
    @Test
    public void test_requestRadioMuteState() throws Exception {
        when(mRadioPopupPresetPlayingModel.requestRadioMuteState()).thenReturn(0);
        when(mMediaBaseModel.requestRadioMuteState()).thenReturn(0);
        int result = radioPopupPresetPlayingPresenterImpl.requestRadioMuteState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test ChangeRadioMute .
     */
    @Test
    public void test_changeRadioMute() throws Exception {
        radioPopupPresetPlayingPresenterImpl.changeRadioMute(0);
    }

    /**
     * @brief method to testSwitchSource with .
     */
    @Test
    public void test_switchSource() throws Exception {
        radioPopupPresetPlayingPresenterImpl.switchSource(0);
    }

    /**
     * @brief method to testGetAmSettingInfo .
     */
    @Test
    public void test_getAmSettingInfo() throws Exception {
        when(mRadioPopupPresetPlayingModel.getAmSettingInfo()).thenReturn(new AmSettingInfo());
        when(mMediaBaseModel.getAmSettingInfo()).thenReturn(new AmSettingInfo());
        AmSettingInfo result = radioPopupPresetPlayingPresenterImpl.getAmSettingInfo();
    }

    /**
     * @brief method to test GetFmSettingInfo .
     */
    @Test
    public void test_getFmSettingInfo() throws Exception {
        when(mRadioPopupPresetPlayingModel.getFmSettingInfo()).thenReturn(new FmSettingInfo());
        when(mMediaBaseModel.getFmSettingInfo()).thenReturn(new FmSettingInfo());
        FmSettingInfo result = radioPopupPresetPlayingPresenterImpl.getFmSettingInfo();
    }

    /**
     * @brief method to test OnNotifyPlayStatus .
     */
    @Test
    public void test_onNotifyPlayStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyPlayStatus(0);
    }

    /**
     * @brief method to test OnNotifyTrackChange .
     */
    @Test
    public void test_onNotifyTrackChange() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyTrackChange(new TrackInfo(new MediaMetaData("id", "albumName", 0, "albumSongName", "songUrl", "albumSongDuration", "artist", "year", "composer", "genre"), 0, 0));
    }

    /**
     * @brief method to test OnNotifyProgressUpdate .
     */
    @Test
    public void test_onNotifyProgressUpdate() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyProgressUpdate(new MediaProgress(0, 0));
    }

    /**
     * @brief method to test OnNotifyDeviceConnection .
     */
    @Test
    public void test_onNotifyDeviceConnection() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyDeviceConnection(new DeviceConnectionInfo(0, 0, 0));
    }

    /**
     * @brief method to test OnNotifyShuffleStatus .
     */
    @Test
    public void test_onNotifyShuffleStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyShuffleStatus(0);
    }

    /**
     * @brief method to test OnNotifyRepeatStatus .
     */
    @Test
    public void test_onNotifyRepeatStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyRepeatStatus(0);
    }

    /**
     * @brief method to testOnNotifyFileError .
     */
    @Test
    public void test_onNotifyFileError() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyFileError(0);
    }

    /**
     * @brief method to testOnNotifyFavoriteChange .
     */
    @Test
    public void test_onNotifyFavoriteChange() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyFavoriteChange(new int[]{0});
    }

    /**
     * @brief method to test OnNotifyIndexingStatus .
     */
    @Test
    public void test_onNotifyIndexingStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyIndexingStatus(new MediaIndexingStatus(0, 0));
    }

    /**
     * @brief method to test OnNotifyEqualizerStatus.
     */
    @Test
    public void test_onNotifyEqualizerStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyEqualizerStatus(new EqualizerValues(0, 0, 0));
    }

    /**
     * @brief method to test OnNotifyAuxVolumeOffsetStatus.
     */
    @Test
    public void test_onNotifyAuxVolumeOffsetStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyAuxVolumeOffsetStatus(0);
    }

    /**
     * @brief method to test OnNotifyBalanceFadeChange .
     */
    @Test
    public void test_onNotifyBalanceFadeChange() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyBalanceFadeChange(new BalanceFadeValues(0, 0, 0, 0f, 0f));
    }

    /**
     * @brief method to test OnNotifySpeedAdjustedVolumeChange .
     */
    @Test
    public void test_onNotifySpeedAdjustedVolumeChange() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifySpeedAdjustedVolumeChange(0);
    }

    /**
     * @brief method to test OnNotifySurroundSoundChange .
     */
    @Test
    public void test_onNotifySurroundSoundChange() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifySurroundSoundChange(0);
    }

    /**
     * @brief method to test OnNotifyAutoRadioStatus .
     */
    @Test
    public void test_onNotifyAutoRadioStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyAutoRadioStatus(0);
    }

    /**
     * @brief method to test OnNotifyRadioOffWithDoorStatus.
     */
    @Test
    public void test_onNotifyRadioOffWithDoorStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyRadioOffWithDoorStatus(0);
    }

    /**
     * @brief method to test OnNotifyAutoPlayStatus .
     */
    @Test
    public void test_onNotifyAutoPlayStatus() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyAutoPlayStatus(0);
    }

    /**
     * @brief method to test OnNotifyCategoryListItems .
     */
    @Test
    public void test_onNotifyCategoryListItems() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyCategoryListItems(new BrowseList(0, 0, Arrays.<BrowseItem>asList(new BrowseItem("id", "itemName", 0))));
    }

    /**
     * @brief method to test OnNotifyCoverArtPath .
     */
    @Test
    public void test_onNotifyCoverArtPath() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyCoverArtPath("coverArtPath");
    }

    /**
     * @brief method to test OnNotifyCurrentTrackListItems .
     */
    @Test
    public void test_onNotifyCurrentTrackListItems() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyCurrentTrackListItems(new BrowseList(0, 0, Arrays.<BrowseItem>asList(new BrowseItem("id", "itemName", 0))));
    }

    /**
     * @brief method to test OnNotifyDdStateChanged
     */
    @Test
    public void test_onNotifyDdStateChanged() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyDdStateChanged(0, 0);
    }

    /**
     * @brief method to test OnNotifyPersonalAccountUpdated
     */
    @Test
    public void test_onNotifyPersonalAccountUpdated() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyPersonalAccountUpdated(0);
    }

    /**
     * @brief method to test OnNotifyMtpBrowseListSize
     */
    @Test
    public void test_onNotifyMtpBrowseListSize() throws Exception {
        radioPopupPresetPlayingPresenterImpl.onNotifyMtpBrowseListSize(0);
    }

    /**
     * @brief Method to test storeMixedPreset().
     */
    @Test
    public void test_storeMixedPreset() {
        int index = MediaConstants.CONST_ZERO;
        radioPopupPresetPlayingPresenterImpl.storeMixedPreset(index, mObject);
        verify(mRadioPopupPresetPlayingModel, times(1)).
                storeMixedPreset(index, mObject);
    }

    /**
     * @brief Method to test setLowestIndexPreset() with verify.
     */
    @Test
    public void test_setLowestIndexPresetVerify() {
        boolean presetStatus = true;
        radioPopupPresetPlayingPresenterImpl.setLowestIndexPreset(presetStatus);
        verify(mRadioPopupPresetPlayingModel, times(1)).setLowestIndexPreset(presetStatus);
    }

    /**
     * @brief Method to test onNotifyPresetChange().
     */
    @Test
    public void test_onNotifyPresetChange() {
        int presetStatus = MediaConstants.CONST_FOUR;
        radioPopupPresetPlayingPresenterImpl.onPresetChanged(presetStatus);
        verify(mRadioPopupPresetPlayingView,
                times(1)).onPresetChanged(presetStatus);
    }

    /**
     * @brief Method to test getCurrentChannelInfo().
     */
    @Test
    public void test_getCurrentChannelInfo() {
        SiriusxmHmiChannelData siriusxmHmiChannelData = new SiriusxmHmiChannelData();
        when(radioPopupPresetPlayingPresenterImpl.getCurrentChannelInfo()).thenReturn(siriusxmHmiChannelData);
        assertEquals(siriusxmHmiChannelData, radioPopupPresetPlayingPresenterImpl.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test getCurrentChannelInfo() for null.
     */
    @Test
    public void test_getCurrentChannelInfoNull() {
        SiriusxmHmiChannelData siriusxmHmiChannelData = null;
        when(radioPopupPresetPlayingPresenterImpl.getCurrentChannelInfo()).thenReturn(siriusxmHmiChannelData);
        assertEquals(null, radioPopupPresetPlayingPresenterImpl.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test setPresetStoredStatus.
     */
    @Test
    public void test_setPresetStoredStatus() {
        radioPopupPresetPlayingPresenterImpl.setPresetStoredStatus(true);
        verify(mRadioPopupPresetPlayingModel, atLeastOnce()).setPresetStoredStatus(true);
    }

    /**
     * @brief Method to test getPresetStoredStatus.
     */
    @Test
    public void test_getPresetStoredStatus() {
        radioPopupPresetPlayingPresenterImpl.getPresetStoredStatus();
        verify(mRadioPopupPresetPlayingModel, atLeastOnce()).getPresetStoredStatus();
    }

    /**
     * @brief Method to test getChannelAvailabilability.
     */
    @Test
    public void test_getChannelAvailabilability() {
        radioPopupPresetPlayingPresenterImpl.getChannelAvailabilability(2L);
        verify(mRadioPopupPresetPlayingModel, atLeastOnce()).getChannelAvailabilability(2L);
    }

    /**
     * @brief Method to test setTouchedPresetItemPosition.
     */
    @Test
    public void test_setTouchedPresetItemPosition() {
        radioPopupPresetPlayingPresenterImpl.setTouchedPresetItemPosition(2);
        verify(mRadioPopupPresetPlayingModel, atLeastOnce()).setTouchedPresetItemPosition(2);
    }

    /**
     * @brief Method to test getTouchedPresetItemPosition.
     */
    @Test
    public void test_getTouchedPresetItemPosition() {
        radioPopupPresetPlayingPresenterImpl.getTouchedPresetItemPosition();
        verify(mRadioPopupPresetPlayingModel, atLeastOnce()).getTouchedPresetItemPosition();
    }

    /**
     * @brief Method to test onNotifySourceStateChange.
     */
    @Test
    public void test_onNotifySourceStateChange() throws Exception {
        PowerMockito.mockStatic(SourceStateInfo.class);
        PowerMockito.whenNew(SourceStateInfo.class).withAnyArguments().thenReturn(mSorceStateInfo);
        radioPopupPresetPlayingPresenterImpl.onNotifySourceStateChange(mSorceStateInfo);
    }

    /**
     * @brief Method to test getRadioStationInfo.
     */
    @Test
    public void test_getRadioStationInfo() throws Exception {
        radioPopupPresetPlayingPresenterImpl.getRadioStationInfo();
    }

    /**
     * @brief Method to test getMarketArea.
     */
    @Test
    public void test_getMarketArea() throws Exception {
        radioPopupPresetPlayingPresenterImpl.getMarketArea();
    }

    /**
     * @brief Method to test onSeekComplete.
     */
    @Test
    public void test_onSeekComplete() throws Exception {
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);
        radioPopupPresetPlayingPresenterImpl.onSeekComplete(2, mStationInfo);
    }

    /**
     * @brief Method to test onTuneComplete.
     */
    @Test
    public void test_onTuneComplete() throws Exception {
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);
        radioPopupPresetPlayingPresenterImpl.onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test tunePresetWithKey.
     */
    @Test
    public void test_tunePresetWithKey() throws Exception {
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);

    }

    /**
     * @brief Method to test getNoDataModalStatus.
     */
    @Test
    public void getNoDataModalStatus() throws Exception {

        radioPopupPresetPlayingPresenterImpl.getNoDataModalStatus();
    }
    /**
     * @brief Method to test getCurrentSxmChannel.
     */
    @Test
    public void getCurrentSxmChannel() throws Exception {

        radioPopupPresetPlayingPresenterImpl.getCurrentSxmChannel();
    }

    /**
     * @brief Method to test getCurrentSource.
     */
    @Test
    public void getCurrentSource() throws Exception {

        radioPopupPresetPlayingPresenterImpl.getCurrentSource();
    }

    /**
     * @brief Method to test getPresetFallbackStatus.
     */
    @Test
    public void getPresetFallbackStatus() throws Exception {

        radioPopupPresetPlayingPresenterImpl.getPresetFallbackStatus();
    }

    /**
     * @brief Method to test getBlockExplicitPopupStatus.
     */
    @Test
    public void getBlockExplicitPopupStatus() throws Exception {

        radioPopupPresetPlayingPresenterImpl.getBlockExplicitPopupStatus();
    }

    /**
     * @brief Method to test setVisibleItemCount.
     */
    @Test
    public void setVisibleItemCount() throws Exception {

        radioPopupPresetPlayingPresenterImpl.setVisibleItemCount(2);
    }

    /**
     * @brief Method to test setStationTunedStatus.
     */
    @Test
    public void setStationTunedStatus() throws Exception {

        radioPopupPresetPlayingPresenterImpl.setStationTunedStatus(true);
    }

    /**
     * @brief Method to test refreshAllPresets.
     */
    @Test
    public void refreshAllPresets() throws Exception {

        radioPopupPresetPlayingPresenterImpl.refreshAllPresets();
    }
}

