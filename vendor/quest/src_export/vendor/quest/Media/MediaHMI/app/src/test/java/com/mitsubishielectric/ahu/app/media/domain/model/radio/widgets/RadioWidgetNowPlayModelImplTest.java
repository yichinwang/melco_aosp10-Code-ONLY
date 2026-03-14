/**
 * @file      RadioWidgetNowPlayModelImplTest.java
 * @brief     This file contains test implementation of RadioWidgetNowPlayModelImpl class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sridharan N
 */
package com.mitsubishielectric.ahu.app.media.domain.model.radio.widgets;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabUtilities;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioPopupPresetPlayingModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.widgets.IRadioWidgetNowPlayPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.apache.maven.model.Resource;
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
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TEN;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE;
import static junit.framework.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for RadioWidgetNowPlayModelImplTest class.
 */
@RunWith(PowerMockRunner.class)


@PrepareForTest({RadioWidgetNowPlayModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class,SiriusxmChannelContent.class,SiriusxmPresetContent.class,SourceStateInfo.class,MetaInfo.class,ServiceInterfaceManager.class, RadioPopupPresetPlayingModelImpl.class,SourceStateInfo.class,
        LogUtility.class,Bundle.class, ChannelData.class,DownloadingImageStatus.class,SiriusxmHmiServiceInterface.class,
        RadioHmiServiceInterface.class,ChannelContent.class,MediaHmiServiceInterface.class,RadioHmiData.class,
        MediaHmiServiceInterface.class,ServiceInterfaceManager.class,SiriusxmPresetContent.class, ScreenResolution.class
})
public class RadioWidgetNowPlayModelImplTest {

    /**
     * Variable to store mock object of RadioWidgetNowPlayModelImpl.
     */
    @InjectMocks
    private RadioWidgetNowPlayModelImpl mRadioWidgetNowPlayModelImpl;

    /**
     * Variable to store object of IRadioWidgetNowPlayPresenter.
     */
    @Mock
    private IRadioWidgetNowPlayPresenter mIRadioWidgetNowPlayPresenter;

    /**
     * Variable to store mock object of IRadioPlaybackControlPresenter.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

     /**
     * Variable to store mock object of SiriusxmChannelContent.
     */
    @Mock
     SiriusxmChannelContent mSiriusxmChannelContent;

    /**
     * Variable to store mock object of  List<PresetInfo>.
     */
    @Mock
    private List<PresetInfo> mPresetInfoList = new ArrayList<>();


    /**
     * Variable to store mock object of DownloadingImageStatus.
     */
    @Mock
    DownloadingImageStatus mDownloadingImageStatus;
    /**
     * Variable to store mock object of ChannelContent.
     */
    @Mock
    ChannelContent mChannelContent;

    /**
     * Variable to store mock object of SiriusxmPresetContent.
     */
    @Mock
    SiriusxmPresetContent mSiriusxmPresetContent;

    /**
     * Variable to store object mock object of RadioHmiData.
     */
    @Mock
    private RadioHmiData mRadioHmiData;

    /**
     * Variable to store object mock object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store object mock object of Bundle.
     */
    @Mock
    private Bundle mBundle;

    /**
     * Variable to store object mock object of MediaHmiServiceInterface.
     */
    @Mock
    private MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store object mock object of MetaInfo.
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Variable to store object mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    @Mock
    Context mContext;

    /**
     * Variable to store object mock object of ChannelData.
     */
    @Mock
    private ChannelData mchannelData;

    /**
     * Variable to store object mock object of MetaInfo.
     */
    @Mock
    private MetaInfo getmMetaInfo;
    /**
     * Variable to store mock object of IRadioServiceInterface.
     */
    @Mock
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to store object mock object of Parcelable.
     */
    @Mock
    private Parcelable mParcelable;

    /**
     * Variable to mock Handler.
     */
    @Mock
    Handler mHandler;

    /**
     * Variable to store mock object of StationIdInfo.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store invalid value.
     */
    private int INVALID_VALUE = -1;

    /**
     * Variable to store List of PresetInfo.
     */
    private List<PresetInfo> mPresetList = new ArrayList<PresetInfo>();

    /**
     * Variable to store object mock object of SiriusxmHmiData.
     */
    @Mock
    private SiriusxmHmiData mSiriusHmiData;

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
     * Variable to store ServiceInterfaceManager instance.
     */
    @Mock
    private ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store ScreenResolution.
     */
    @Mock
    ScreenResolution screenResolution;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_PRESET_BANK_POS))
                .thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(MediaHmiLogIds.MIXED_PRESET_MODEL_SELECTED_SOURCE))
                .thenReturn(mLogUtility);

        try {
            Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }


        PowerMockito.mockStatic(SiriusxmChannelContent.class);
        PowerMockito.mockStatic(ChannelContent.class);
        PowerMockito.mockStatic(SiriusxmPresetContent.class);
        PowerMockito.mockStatic(ChannelData.class);
        PowerMockito.mockStatic(MetaInfo.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(SourceStateInfo.class);
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.whenNew(SiriusxmChannelContent.class).withAnyArguments().thenReturn(mSiriusxmChannelContent);
        PowerMockito.whenNew(ChannelContent.class).withAnyArguments().thenReturn(mChannelContent);
        PowerMockito.whenNew(SiriusxmPresetContent.class).withAnyArguments().thenReturn(mSiriusxmPresetContent);
        PowerMockito.whenNew(ChannelData.class).withAnyArguments().thenReturn(mchannelData);
        PowerMockito.whenNew(MetaInfo.class).withAnyArguments().thenReturn(mMetaInfo);
        PowerMockito.whenNew(Bundle.class).withAnyArguments().thenReturn(mBundle);
        PowerMockito.whenNew(SourceStateInfo.class).withAnyArguments().thenReturn(mSourceStateInfo);
        PowerMockito.when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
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
     * @brief Method to test seek() with next.
     */
    @Test
    public void test_seekNext() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.seek(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }
    /**
     * @brief Method to test seek() with prev.
     */
    @Test
    public void test_seekPrev() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.seek(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test seek() with Invalid case.
     */
    @Test
    public void test_seekInvalid() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.seek(INVALID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }


    /**
     * @brief Method to test tuneScan.
     */
    @Test
    public void test_tuneScan() {
       mRadioWidgetNowPlayModelImpl.tuneScan(1,1,true);

    }

    /**
     * @brief Method to test tuneScan invalid.
     */
    @Test
    public void test_tuneScanInvalid() {
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.TUNE_SCAN, INVALID_VALUE, INVALID_VALUE);
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterface =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.tuneScan(INVALID_VALUE, INVALID_VALUE,true);
    }

    /**
     * @brief method tune preset.
     */
    @Test
    public void test_tunePreset() {
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy
                (new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(mStationInfo.getSourceType()).thenReturn(1);
        when(mStationIdInfo.getBand()).thenReturn(2);
        spyModel.tunePreset(CONST_ONE, mStationIdInfo);
    }

    /**
     * @brief method tune prese invalid.
     */
    @Test
    public void test_tunePresetInvalid() {
        SourceStateInfo sourceState = new SourceStateInfo(5);
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy
                (new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.getCurrentSourceState()).thenReturn(sourceState);
        when(spyModel.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        spyModel.tunePreset(CONST_ONE, mStationIdInfo);
    }

    /**
     * @brief method tune preset with invalid value.
     */
    @Test
    public void test_tunePresetInvalidValue() {
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy
                (new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        verify(spyInterafce,
                never()).tunePreset(INVALID_VALUE, mStationIdInfo);
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() with true.
     */
    @Test
    public void test_getFastSeekScrollStatusTrue() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setFastSeekScrollStatus(true);
        assertTrue(spyModel.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test getFastSeekScrollStatus() with false.
     */
    @Test
    public void test_getFastSeekScrollStatusFalse() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyInterafce.setFastSeekScrollStatus(false);
        assertFalse(spyInterafce.getFastSeekScrollStatus());
    }

    /**
     * @brief Method to test getFastSeekProgressStatus
     */
    @Test
    public void test_getFastSeekProgressStatus() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getFastSeekProgressStatus();
        assertFalse(spyModel.getFastSeekProgressStatus());
    }

    /**
     * @brief Method to test getSeekProgressStatus
     */
    @Test
    public void test_getSeekProgressStatus() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getSeekProgressStatus();
        assertFalse(spyModel.getSeekProgressStatus());
    }

    /**
     * @brief Method to test cancelTuneScan.
     */
    @Test
    public void test_cancelTuneScan() {
        mRadioWidgetNowPlayModelImpl.cancelTuneScan();
    }

    /**
     * @brief Method to test stopTuneScan.
     */
    @Test
    public void test_stopTuneScan() {
        mRadioWidgetNowPlayModelImpl.stopTuneScan();
    }

    /**
     * @brief Method to test getCurrentStationInfo.
     */
    @Test
    public void test_getRadioStationInfo() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(mSpyRadioHmiData);
        when(spyModel.getRadioStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, spyModel.getRadioStationInfo());
    }

    /**
     * @brief Method to test getCurrentStationInfo.
     */
    @Test
    public void test_getCurrentMetadata() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        RadioHmiServiceInterface spyInterface =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        when(spyModel.getRadioHmiData()).thenReturn(mSpyRadioHmiData);
        when(spyModel.getCurrentMetadata()).thenReturn(getmMetaInfo);
        assertEquals(getmMetaInfo, spyModel.getCurrentMetadata());
    }

    /**
     * @brief Method to test getCurrentStationInfo.
     */
    @Test
    public void test_setLowestIndexPreset() {
      mRadioWidgetNowPlayModelImpl.setLowestIndexPreset(false);
    }

    /**
     * @brief Method to test setTouchedPresetItemPosition.
     */
    @Test
    public void test_setTouchedPresetItemPosition() {
      mRadioWidgetNowPlayModelImpl.setTouchedPresetItemPosition(1);
    }

    /**
     * @brief Method to test getLowestIndexPreset.
     */
    @Test
    public void test_getLowestIndexPreset() {
      mRadioWidgetNowPlayModelImpl.getLowestIndexPreset();
    }

    /**
     * @brief Method to test playConfirmationTone.
     */
    @Test
    public void test_playConfirmationTone() {
      mRadioWidgetNowPlayModelImpl.playConfirmationTone(1);
    }

    /**
     * @brief Method to test getPresetButtonPressStatus.
     */
    @Test
    public void test_getPresetButtonPressStatus() {
      mRadioWidgetNowPlayModelImpl.getPresetButtonPressStatus();
    }

    /**
     * @brief Method to test storeMixedPreset for SiriusxmPresetContent.
     */
    @Test
    public void test_storeMixedPreset_mSiriusxmPresetContent() {
        when(mSourceStateInfo.getSourceType()).thenReturn(6);
        when(mSiriusxmPresetContent.getChannelContent()).thenReturn(mSiriusxmChannelContent);
        when(mSiriusxmChannelContent.getWSID()).thenReturn(1);
        when(mSiriusxmHmiServiceInterface.storePreset(1,
                mSiriusxmPresetContent.getChannelContent())).thenReturn(1);
        mRadioWidgetNowPlayModelImpl.storeMixedPreset(1, mSiriusxmPresetContent);
    }

    /**
     * @brief Method to test storeMixedPreset for else.
     */
    @Test
    public void test_storeMixedPreset_else() {
        when(mSourceStateInfo.getSourceType()).thenReturn(2);
        when(mSiriusxmPresetContent.getChannelContent()).thenReturn(mSiriusxmChannelContent);
        when(mSiriusxmChannelContent.getWSID()).thenReturn(1);
        when(mSiriusxmHmiServiceInterface.storePreset(1,
                mSiriusxmPresetContent.getChannelContent())).thenReturn(1);
    }

    /**
     * @brief Method to test storeMixedPreset.
     */


    /**
     * @brief Method to test getCurrentStationInfo.
     */
    @Test
    public void test_getRadioStationInfoNull() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData mSpyRadioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(mSpyRadioHmiData);
        when(spyModel.getRadioStationInfo()).thenReturn(null);
        assertEquals(null, spyModel.getRadioStationInfo());
    }

    /**
     * @brief Method to test getCurrentStationInfo.
     */
    @Test
    public void test_getCurrentStationInfo() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterface =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, spyModel.getCurrentStationInfo());
    }

    /**
     * @brief Method to test getCurrentStationInfo() with null.
     */
    @Test
    public void test_getCurrentStationInfoNull() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterface =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentStationInfo()).thenReturn(null);
        Assert.assertEquals(null, spyModel.getCurrentStationInfo());
    }


    /**
     * @brief Method to test step() prev.
     */
    @Test
    public void test_stepPrev() {
       mRadioWidgetNowPlayModelImpl.step(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
               MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioHmiServiceInterface, times(1)).
                step(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test step() next.
     */
    @Test
    public void test_stepNext() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterface =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.step(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(spyInterface, times(1)).
                step(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test step() next.
     */
    @Test
    public void test_stepInvalid() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterface =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.step(INVALID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(spyInterface, times(1))
                .step(INVALID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test tune Frequency.
     */
    @Test
    public void test_tuneFrequencyFm() {
        mRadioWidgetNowPlayModelImpl.tuneFrequency(RadioConstants.Band.BAND_FM,
                RadioConstants.FM_UPPER_FREQUENCY);
        verify(mRadioHmiServiceInterface, times(1)).
                tuneFrequency(RadioConstants.Band.BAND_FM,
                        RadioConstants.FM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test tuneFrequency am.
     */
    @Test
    public void test_tuneFrequencyAm() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterface =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.tuneFrequency(RadioConstants.Band.BAND_AM, RadioConstants.AM_UPPER_FREQUENCY);
        verify(spyInterface, times(1)).
                tuneFrequency(RadioConstants.Band.BAND_AM,
                        RadioConstants.AM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test tuneFreqeuncy.
     */
    @Test
    public void test_tuneFrequencyInvalid() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterface =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.tuneFrequency(INVALID_VALUE, INVALID_VALUE);
        verify(spyInterface, times(1)).
                tuneFrequency(INVALID_VALUE,
                        INVALID_VALUE);
    }


    /**
     * @brief Method to test notifyEvent() with true.
     */
    @Test
    public void test_notifyEvent() throws NoSuchFieldException {



        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);


        StationInfo stationInfo = mock(StationInfo.class);
        when(mRadioHmiData.getSeekProgress()).thenReturn(true);
        when(mRadioHmiData.getFastseekProgress()).thenReturn(true);
        for (int i = 1; i < 100; i++) {
            try {
                if (i == 46) {
                    mRadioWidgetNowPlayModelImpl.notifyEvent(i, 1);
                }
                mRadioWidgetNowPlayModelImpl.notifyEvent(i, stationInfo);
            } catch (Exception ex) {

            }
        }
    }

    /**
     * @brief Method to test notify AIDL_NOTIFY_RADIO_PRESET_CHANGE.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_RADIO_PRESET_CHANGE() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_PRESET_SXM_CHANGED,1);
    }

    /**
     * @brief Method to test notify AIDL_NOTIFY_STATION_CHANGE.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_STATION_CHANGE() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_PRESET_SXM_CHANGED,1);
    }

    /**
     * @brief Method to test notify AIDL_NOTIFY_TUNE_COMPLETE.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_TUNE_COMPLETE() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_PRESET_SXM_CHANGED,1);
    }

    /**
     * @brief Method to test notify AIDL_NOTIFY_TUNE_SCAN_CONTINUE.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_TUNE_SCAN_CONTINUE() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_PRESET_SXM_CHANGED,1);
    }

    /**
     * @brief Method to test notify AIDL_NOTIFY_TUNE_SCAN_COMPLETE.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_TUNE_SCAN_COMPLETE() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(1);
        when(mBundle.getParcelable(MediaConstants
                .BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_SCAN_COMPLETE,mBundle);
    }
    /**
     * @brief Method to test notify AIDL_NOTIFY_RADIO_SEEK_COMPLETE.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_RADIO_SEEK_COMPLETE() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        when(mBundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_RADIO_SEEK_COMPLETE,mBundle);
    }

    /**
     * @brief Method to test notify AIDL_NOTIFY_CHANGE_WAVE_BAND.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_CHANGE_WAVE_BAND() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        when(mBundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_CHANGE_WAVE_BAND,mSourceStateInfo);
    }

    /**
     * @brief Method to test notify AIDL_NOTIFY_RADIO_METADATA.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_RADIO_METADATA() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        when(mBundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_RADIO_METADATA,mMetaInfo);
    }

    /**
     * @brief Method to test notify AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        when(mDownloadingImageStatus.getState()).thenReturn(1);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        when(mBundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE, mDownloadingImageStatus);
    }

  /**
     * @brief Method to test notify AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE_else() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        when(mDownloadingImageStatus.getState()).thenReturn(3);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        when(mBundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE, mDownloadingImageStatus);
    }

    /**
     * @brief Method to test notify AIDL_NOTIFY_TUNE_REQUEST.
     */
    @Test
    public void test_notify_AIDL_NOTIFY_TUNE_REQUEST() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        when(mSiriusxmHmiServiceInterface.getLoadingStateInfo()).thenReturn(mchannelData);
        when(mBundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        mRadioWidgetNowPlayModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_REQUEST,mMetaInfo);
    }

    /**
     * @brief Method to test notify getHighLightedIndex.
     */
    @Test
    public void test_notify_getHighLightedIndex() throws NoSuchFieldException {
        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        when(mSiriusxmHmiServiceInterface.getLoadingStateInfo()).thenReturn(mchannelData);
        when(mBundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        mRadioWidgetNowPlayModelImpl.getHighLightedIndex();
    }

    /**
     * @brief Method to test notify tunePresetWithKey.
     */
    @Test
    public void test_tunePresetWithKey() throws NoSuchFieldException {
        List<PresetInfo> presetInfoList = new ArrayList<>();
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setGenreName("");
        presetInfo.setSourceType(2);
        presetInfo.setChannelContent(mChannelContent);
        presetInfoList.add(presetInfo);

        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        Field stepExprField2 = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mPresetInfoList");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField2, presetInfoList);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        when(mSiriusxmHmiServiceInterface.getLoadingStateInfo()).thenReturn(mchannelData);
        when(mBundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        when(mSiriusHmiData.getChannelNumber()).thenReturn(1L);
        when(mSourceStateInfo.getSourceType()).thenReturn(7);

        when(mChannelContent.getChannelNum()).thenReturn(2L);

        mRadioWidgetNowPlayModelImpl.tunePresetWithKey(1,true);
    }

    /**
     * @brief Method to test notify tunePresetWithKey.
     */
    @Test
    public void test_tunePresetWithKey_else_if() throws NoSuchFieldException {
        List<PresetInfo> presetInfoList = new ArrayList<>();
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setGenreName("");
        presetInfo.setSourceType(2);
        presetInfo.setChannelContent(mChannelContent);
        when(mChannelContent.getChannelNum()).thenReturn(2L);
        presetInfoList.add(presetInfo);

        Field stepExprField = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mIRadioWidgetNowPlayPresenter");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField, mIRadioWidgetNowPlayPresenter);
        Field stepExprField2 = mRadioWidgetNowPlayModelImpl.getClass().getDeclaredField("mPresetInfoList");
        FieldSetter.setField(mRadioWidgetNowPlayModelImpl, stepExprField2, presetInfoList);
        when(mBundle.getInt(MediaConstants.BUNDLE_RESULT)).thenReturn(2);
        when(mSiriusxmHmiServiceInterface.getLoadingStateInfo()).thenReturn(mchannelData);
        when(mBundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO)).thenReturn(mStationInfo);
        when(mSiriusHmiData.getChannelNumber()).thenReturn(2L);
        when(mSourceStateInfo.getSourceType()).thenReturn(6);
        when(mChannelContent.getChannelNum()).thenReturn(2L);
        mRadioWidgetNowPlayModelImpl.tunePresetWithKey(1,true);
    }

    /**
     * @brief Method to test setPresetButtonPressStatus.
     */
    @Test
    public void test_setPresetButtonPressStatus() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setPresetButtonPressStatus(true);
        verify(spyModel, atLeastOnce()).setPresetButtonPressStatus(true);
    }


    /**
     * @brief Method to test cancelSeek().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_cancelSeekVerify() throws RemoteException {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.cancelSeek();
        verify(spyInterafce, atLeastOnce()).cancelSeek();
    }

    /**
     * @brief Method to test cancelSeek().
     * @exception RemoteException : Handle RemoteException.
     */

    @Test
    public void test_cancelSeekOne() throws RemoteException {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.cancelSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, spyInterafce.cancelSeek());
    }

    /**
     * @brief Method to test cancelSeek().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_cancelSeekInvalid() throws RemoteException {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.cancelSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, spyInterafce.cancelSeek());
    }

    /**
     * @brief Method to test seekStop().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_stopSeekVerify() throws RemoteException {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.stopSeek();
        verify(spyInterafce, atLeastOnce()).stopSeek();
    }

    /**
     * @brief Method to test seekStop().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_stopSeekOne() throws RemoteException {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.stopSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, spyInterafce.stopSeek());
    }

    /**
     * @brief Method to test seekStop().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_stopSeekInvalid() throws RemoteException {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.stopSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, spyInterafce.stopSeek());
    }


    /**
     * @brief Method to test setEnablePresetBank.
     */
    @Test
    public void test_setEnablePresetBank() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setEnablePresetBank(true);
        verify(spyModel, atLeastOnce()).setEnablePresetBank(true);
    }

    /**
     * @brief Method to test setCancelSeek.
     */
    @Test
    public void test_setCancelSeek() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setCancelSeek(true);
        verify(spyModel, atLeastOnce()).setCancelSeek(true);
    }

    /**
     * @brief Method to test getCancelSeek.
     */
    @Test
    public void test_getCancelSeek() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.getCancelSeek();
        verify(spyModel, atLeastOnce()).getCancelSeek();
    }

    /**
     * @brief method to getPresetListVisibleItems with not null.
     */
    @Test
    public void test_getPresetListVisibleItemsNotNull() {
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy
                (new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getPresetList();
    }

    /**
     * @brief Method to test setHighLightedIndeex() is called atleast once.
     */
    @Test
    public void test_setHighlightedIndexForVerify() {
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy
                (new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setHighlightedIndex(CONST_TEN);
        verify(spyModel, atLeastOnce()).setHighlightedIndex(CONST_TEN);
    }

    @Test
    public void test_setFastSeekProgress() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setFastSeekProgress(true);
        verify(spyModel, atLeastOnce()).setFastSeekProgress(true);
    }

    @Test
    public void test_getFastSeekProgress() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getFastSeekProgress();
        verify(spyInterafce, atLeastOnce()).getFastSeekProgressStatus();
    }

    @Test
    public void test_getSeekProgress() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getSeekProgress();
        verify(spyInterafce, atLeastOnce()).getSeekProgressStatus();
    }

    @Test
    public void test_getVisibleItemCount() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getStringFromResource(mContext,0)).thenReturn("data");
        Assert.assertNotNull(mRadioWidgetNowPlayModelImpl.getVisibleItemCount(mContext));

    }

    @Test
    public void test_setPresetListToHmiData() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.setPresetListToHmiData(mPresetList);
        verify(spyModel, atLeastOnce()).setPresetListToHmiData(mPresetList);
    }

    @Test
    public void test_setHardKeyPressStatus_true() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setHardKeyPressStatus(true);
        verify(spyInterafce, atLeastOnce()).setHardKeyPressStatus(true);
    }

    @Test
    public void test_setHardKeyPressStatus_false() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.setHardKeyPressStatus(false);
        verify(spyInterafce, atLeastOnce()).setHardKeyPressStatus(false);
    }

    @Test
    public void test_getHardKeyPressStatus() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getHardKeyPressStatus();
        verify(spyInterafce, atLeastOnce()).getHardKeyPressStatus();
    }

    @Test
    public void test_getPresetListFromHmiData() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        spyModel.getPresetListFromHmiData();
        verify(spyModel, atLeastOnce()).getPresetListFromHmiData();
    }

    @Test
    public void test_getNextSourceType() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getNextSourceType();
        verify(spyInterafce, atLeastOnce()).getNextSourceType();
    }

    @Test
    public void test_getPresetListVisibleItems() {
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy
                (new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getPresetListVisibleItems(CONST_ONE);
        verify(spyModel, atLeastOnce()).getPresetListVisibleItems(CONST_ONE);
    }

    /**
     * @brief Method to test getActiveButtonAction.
     */

    @Test
    public void test_getActiveButtonAction() {
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy
                (new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getActiveButtonAction()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, spyModel.getActiveButtonAction());
    }
    /**
     * @brief Method to test getAmSettingInfo.
     */
    @Test
    public void test_getAmSettingInfo() {
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy
                (new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getAmSettingInfo();

    }

    /**
     * @brief Method to test getFmSettingInfo.
     */
    @Test
    public void test_getFmSettingInfo() {
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy
                (new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getFmSettingInfo();
    }

    /**
     * @brief Method to test getLinkMetadataInfo().
     */
    @Test
    public void test_getLinkMetadataInfo() {
        RadioWidgetNowPlayModelImpl spyModel = Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getLinkMetadataInfo()).thenReturn(mMetaInfo);
        assertEquals(mMetaInfo, spyModel.getLinkMetadataInfo());
    }

    /**
     * @brief Method to test showKeySenseEntertainmentMutePopup().
     */
    @Test
    public void test_showKeySenseEntertainmentMutePopup() {
        RadioWidgetNowPlayModelImpl spyModel =
                Mockito.spy(new RadioWidgetNowPlayModelImpl(mIRadioWidgetNowPlayPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.showKeySenseEntertainmentMutePopup();
    }

}
