/**
 * @file       RadioMetadataModelImplTest.java
 * @brief      This file contains test implementation of RadioMetadataModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */
package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.os.Bundle;
import android.os.Handler;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TWO;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for RadioMetadataModelImpl class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioMetadataModelImpl.class,
        LogUtility.class,
        RadioPlaybackControlModelImpl.class,RadioPopupPresetPlayingModelImpl.class,SourceStateInfo.class,
        LogUtility.class,Bundle.class,SiriusxmHmiServiceInterface.class,StationInfo.class,
        RadioHmiServiceInterface.class, ChannelContent.class,RadioHmiData.class,MetaInfo.class,
        MediaHmiServiceInterface.class,ServiceInterfaceManager.class, SiriusxmPresetContent.class})
public class RadioMetadataModelImplTest {


    /**
     * Variable to store object of RadioMetadataModelImpl.
     */
    RadioMetadataModelImpl mRadioMetadataModelImpl;

    /**
     * Variable to store mock object of IRadioMetadataPresenter.
     */
    @Mock
    IRadioMetadataPresenter mRadioMetadataPresenter;

    /**
     * Variable to store mock object of List< AnnouncementSettingInfo>.
     */
    @Mock
    List< AnnouncementSettingInfo> mAnnouncementSettingInfos;

    /**
     * Variable to store mock object of List<String>
     */
    @Mock
    List<String> radioLinkingData;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    StationInfo mStationInfo;

    /**
     * Variable to store object mock object of Bundle
     */
    @Mock
    Bundle mBundle;

    /**
     * Variable to store mock object of MetaInfo.
     */
    @Mock
    MetaInfo mMetaInfo;

    /**
     * Variable to store mock object of RadioHmiData.
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store mock object of IRadioPlaybackControlPresenter.
     */
    @Mock
    private IRadioPlaybackControlPresenter mRadioPlaybackControlPresenter;

    /**
     * Variable to store mock object of IRadioPlaybackControlPresenter.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store object mock object of MediaHmiServiceInterface.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store object mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    private SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    private MediaHmiData mMediaHmiData;

    /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    private SiriusxmHmiData mSiriusHmiData;

    /**
     * Variable to store object mock object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store ServiceInterfaceManager instance.
     */
    @Mock
    private ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_PRESET_BANK_POS))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_SELECTED_SOURCE))
                .thenReturn(mLogUtility);
        try {
            Field stepExprField = RadioMetadataModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioMetadataModelImpl, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }

        mRadioMetadataModelImpl = new RadioMetadataModelImpl(mRadioMetadataPresenter);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(RadioHmiServiceInterface.class);
        PowerMockito.mockStatic(RadioHmiData.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        when(mServiceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);

        when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mServiceInterfaceManager.getSiriusHmiData()).thenReturn(mSiriusHmiData);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);

    }

    /**
     * @brief Method to test getCurrentMetadataInfo().
     */

    @Test
    public void test_getCurrentMetadataInfo() {
        RadioMetadataModelImpl spyModel = Mockito.spy(new RadioMetadataModelImpl(mRadioMetadataPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentMetadata()).thenReturn(mMetaInfo);
        assertEquals(mMetaInfo, spyModel.getCurrentMetadata());
    }

    /**
     * @brief Method to test getFastSeekProgress().
     */
    @Test
    public void test_getFastSeekProgress() {
        RadioMetadataModelImpl spyModel = Mockito.spy(new RadioMetadataModelImpl(mRadioMetadataPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        RadioHmiData mSpyRadioHmiData= Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(mSpyRadioHmiData);
        spyModel.getFastSeekProgress();
    }

    /**
     * @brief Method to test getCurrentMetadataInfo() with null.
     */
    @Test
    public void test_getCurrentMetadataInfoNull() {
        RadioMetadataModelImpl spyModel = Mockito.spy(new RadioMetadataModelImpl(mRadioMetadataPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentMetadata()).thenReturn(null);
        assertEquals(null, spyModel.getCurrentMetadata());
    }
    /**
     * @brief method to test notify event when radio preset is changed.
     */
    @Test
    public void test_notifyEventSeekComplete() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE,mBundle);
    }

       /**
     * @brief method to test notify AIDL_NOTIFY_FAILED_STATION_FETCHING
     */
    @Test
    public void test_AIDL_NOTIFY_FAILED_STATION_FETCHING() throws Exception {
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_FAILED_STATION_FETCHING,mStationInfo);
    }

    /**
     * @brief method to test notify AIDL_NOTIFY_STATION_LOGO_CHANGE
     */
    @Test
    public void test_AIDL_NOTIFY_STATION_LOGO_CHANGE() throws Exception {
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_LOGO_CHANGE,mStationInfo);
    }

    /**
     * @brief method to test notify AIDL_NOTIFY_ALBUM_ART_CHANGE
     */
    @Test
    public void test_AIDL_NOTIFY_ALBUM_ART_CHANGE() throws Exception {
        PowerMockito.mockStatic(MetaInfo.class);
        PowerMockito.whenNew(MetaInfo.class).withAnyArguments().thenReturn(mMetaInfo);
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_ALBUM_ART_CHANGE,mMetaInfo);
    }

    /**
     * @brief method to test notify AIDL_NOTIFY_TIME_FORMAT_CHANGE
     */
    @Test
    public void test_AIDL_NOTIFY_TIME_FORMAT_CHANGE() throws Exception {
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_TIME_FORMAT_CHANGE,2);
    }

    /**
     * @brief method to test notify AIDL_NOTIFY_AF_STATUS_CHANGED
     */
    @Test
    public void test_AIDL_NOTIFY_AF_STATUS_CHANGED() throws Exception {
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_AF_STATUS_CHANGED,2);
    }

    /**
     * @brief method to test notify getAnnouncementType
     */
    @Test
    public void test_getAnnouncementType() throws Exception {
        mRadioMetadataModelImpl.getAnnouncementType();
    }

    /**
     * @brief method to test notify getPresetList
     */
    @Test
    public void test_getPresetList() throws Exception {
        mRadioMetadataModelImpl.getPresetList();
    }

    /**
     * @brief method to test notify getReceptionStatus
     */
    @Test
    public void test_getReceptionStatus() throws Exception {
        mRadioMetadataModelImpl.getReceptionStatus();
    }

    /**
     * @brief method to test notify getRadioLinkingData
     */
    @Test
    public void test_getRadioLinkingData() throws Exception {
        mRadioMetadataModelImpl.getRadioLinkingData();
    }

    /**
     * @brief method to test notify setRadioLinkingData
     */
    @Test
    public void test_setRadioLinkingData() throws Exception {
        mRadioMetadataModelImpl.setRadioLinkingData(radioLinkingData);
    }

    /**
     * @brief method to test notify getTunedPresetStationName
     */
    @Test
    public void test_getTunedPresetStationName() throws Exception {
        mRadioMetadataModelImpl.getTunedPresetStationName();
    }

    /**
     * @brief method to test notify getStationTunedStatus
     */
    @Test
    public void test_getStationTunedStatus() throws Exception {
        mRadioMetadataModelImpl.getStationTunedStatus();
    }


    /**
     * @brief method to test notify setStationTunedStatus
     */
    @Test
    public void test_setStationTunedStatus() throws Exception {
        mRadioMetadataModelImpl.setStationTunedStatus(true);
    }

    /**
     * @brief method to test notify requestAlbumArt
     */
    @Test
    public void test_requestAlbumArt() throws Exception {
        mRadioMetadataModelImpl.requestAlbumArt(3);
    }

    /**
     * @brief method to test notify getCurrentTimeFormat
     */
    @Test
    public void test_getCurrentTimeFormat() throws Exception {
        mRadioMetadataModelImpl.getCurrentTimeFormat();
    }

    /**
     * @brief method to test notify getMarketArea
     */
    @Test
    public void test_getMarketArea() throws Exception {
        mRadioMetadataModelImpl.getMarketArea();
    }

    /**
     * @brief method to test notify AIDL_NOTIFY_UPDATE_TA_ICON
     */
    @Test
    public void test_AIDL_NOTIFY_UPDATE_TA_ICON() throws Exception {
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_TA_ICON,true);
    }

    /**
     * @brief method to test notify AIDL_NOTIFY_ANNOUNCEMENT_DISABLED
     */
    @Test
    public void test_AIDL_NOTIFY_ANNOUNCEMENT_DISABLED() throws Exception {
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_ANNOUNCEMENT_DISABLED,mAnnouncementSettingInfos);
    }

    /**
     * @brief method to test notify AIDL_NOTIFY_REQUEST_ALBUM_ART
     */
    @Test
    public void test_AIDL_NOTIFY_REQUEST_ALBUM_ART() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_ALBUM_ART,mBundle);
    }

    /**
     * @brief Method to test getCurrentStationInfo().
     */

    @Test
    public void test_getCurrentStationInfo() {
        RadioMetadataModelImpl spyModel = Mockito.spy(new RadioMetadataModelImpl(mRadioMetadataPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, spyModel.getCurrentStationInfo());
    }

    /**
     * @brief Method to test getCurrentStationInfo() with null.
     */
    @Test
    public void test_getCurrentStationInfoNull() {
        RadioMetadataModelImpl spyModel = Mockito.spy(new RadioMetadataModelImpl(mRadioMetadataPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentStationInfo()).thenReturn(null);
        assertEquals(null, spyModel.getCurrentStationInfo());
    }

    /**
     * @brief Method to test getTunedPresetStationShortName() with null.
     */
    @Test
    public void test_getTunedPresetStationShortNameNull() {
        when(mRadioMetadataModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        when(mRadioHmiServiceInterface.getTunedPresetStationShortName()).thenReturn(null);
        assertEquals(null, mRadioMetadataModelImpl.getTunedPresetStationShortName());
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_RADIO_METADATA.
     */
    @Test
    public void test_notifyEventMetaData() {
        mRadioMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA
                , mMetaInfo);
        verify(mRadioMetadataPresenter, times(1)).onMetaDataChanged(mMetaInfo);
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_STATION_CHANGE.
     */
    @Test
    public void test_notifyEventStationChange() {
        RadioMetadataModelImpl spyModel = Mockito.spy(new RadioMetadataModelImpl(mRadioMetadataPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        RadioHmiData mSpyRadioHmiData= Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(mSpyRadioHmiData);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentStationInfo()).thenReturn(null);
        spyModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE
                , mStationInfo);
        verify(mRadioMetadataPresenter,
                times(1)).onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUDIO_STATE_CHANGED.
     */
    @Test
    public void test_notifyEventAudioStateChanged() {
        RadioMetadataModelImpl spyModel = Mockito.spy(new RadioMetadataModelImpl(mRadioMetadataPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        RadioHmiData mSpyRadioHmiData= Mockito.spy(new RadioHmiData());
        when(mRadioMetadataModelImpl.getRadioHmiData()).thenReturn(mSpyRadioHmiData);
        when(mRadioMetadataModelImpl.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        when(mRadioMetadataModelImpl.getRadioHmiData().getSeekProgress()).thenReturn(true);
        when(mRadioMetadataModelImpl.getRadioHmiData().getFastseekProgress()).thenReturn(true);
        when(mRadioHmiServiceInterface.getCurrentStationInfo()).thenReturn(null);
        mRadioMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED
                , 1);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_TUNE_SCAN_CONTINUE.
     */
    @Test
    public void test_notifyEventOnTuneScanContinue() {
        RadioMetadataModelImpl spyModel = Mockito.spy(new RadioMetadataModelImpl(mRadioMetadataPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        RadioHmiData mSpyRadioHmiData= Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(mSpyRadioHmiData);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentStationInfo()).thenReturn(null);
        spyModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE
                , mStationInfo);
        verify(mRadioMetadataPresenter,
                times(1)).onTuneScanContinue(mStationInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_TUNE_COMPLETE.
     */
    @Test
    public void test_notifyEventOnTuneComplete() {
        mRadioMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE
                , mStationInfo);
        verify(mRadioMetadataPresenter,
                times(1)).onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_TUNE_SCAN_COMPLETE.
     */
    @Test
    public void test_notifyEventOnTuneScanComplete() throws Exception {
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        mRadioMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE
                , mBundle);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_BIND_STATUS.
     */

    @Test
    public void test_notifyEventDefault() {
        mRadioMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS
                , mStationInfo);
    }

    /**
     * @brief Method to test getLinkMetadataInfo().
     */

    @Test
    public void test_getLinkMetadataInfo() {
        RadioMetadataModelImpl spyModel = Mockito.spy(new RadioMetadataModelImpl(mRadioMetadataPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getLinkMetadataInfo()).thenReturn(mMetaInfo);
        assertEquals(mMetaInfo, spyModel.getLinkMetadataInfo());
    }

    /**
     * @brief method to test notify event when EPG LIST UPDATE.
     */
    @Test
    public void test_notifyEventEpgListUpdate() throws Exception {
        StationIdInfo serviceId = mock(StationIdInfo.class);
        List<EpgInfo> epgs = new ArrayList<>();
        EpgInfo epgInfo = mock(EpgInfo.class);
        epgs.add(epgInfo);
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_EPG_LIST_UPDATE, mBundle);
    }

    /**
     * @brief Method to test getCurrentStationEpgList().
     */

    @Test
    public void test_getCurrentStationEpgList() throws Exception {
        List<EpgInfo> epgs = new ArrayList<>();
        EpgInfo epgInfo = mock(EpgInfo.class);
        epgs.add(epgInfo);
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        mRadioMetadataModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_EPG_LIST_UPDATE, mBundle);

    }


    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE.
     */
    @Test
    public void test_notifyOnDisplayImageTypeChanged() throws Exception {
        mRadioMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE
                , RadioConstants.ONE_VALUE);
        verify(mRadioMetadataPresenter,
                times(RadioConstants.ONE_VALUE)).onDisplayImageTypeChanged((RadioConstants.ONE_VALUE));
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE off
     */
    @Test
    public void test_notifyOnDisplayImageTypeChanged_OFF() throws Exception {
        mRadioMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE
                , RadioConstants.ZERO_VALUE);
        verify(mRadioMetadataPresenter,
                times(RadioConstants.ONE_VALUE)).onDisplayImageTypeChanged((RadioConstants.ZERO_VALUE));
    }
    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE invalid
     */
    @Test
    public void test_notifyOnDisplayImageTypeChanged_INVALID() throws Exception {
        mRadioMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE
                , RadioConstants.DEFAULT_INT);
        verify(mRadioMetadataPresenter,
                times(RadioConstants.ONE_VALUE)).onDisplayImageTypeChanged((RadioConstants.DEFAULT_INT));
    }
    /**
     * @brief method to test notify getDisplayImageType
     */
    @Test
    public void test_getDisplayImageType() throws Exception {
        mRadioMetadataModelImpl.getDisplayImageType();
        verify(mRadioHmiServiceInterface,
                times(RadioConstants.ONE_VALUE)).getDisplayImageType();
    }

}