/**
 * @file       RadioWidgetNowPlayPresenterImplTest.java
 * @brief      This file contains test implementation of RadioWidgetNowPlayPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sridharan N
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.widgets;


import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.widgets.RadioWidgetNowPlayModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets.IRadioWidgetNowPlayView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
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

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_FIVE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for RadioWidgetNowPlayPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({RadioWidgetNowPlayPresenterImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class
})


public class RadioWidgetNowPlayPresenterImplTest {

    /**
     * Variable to store mock object of RadioWidgetNowPlayModelImpl.
     */
    @Mock
    private RadioWidgetNowPlayModelImpl mRadioWidgetNowPlayModelImpl;

    /**
     * Variable to store mock object of RadioWidgetNowPlayPresenterImpl.
     */
    @InjectMocks
    private RadioWidgetNowPlayPresenterImpl mRadioWidgetNowPlayPresenterImpl;

    /**
     * variable store object of IRadioWidgetNowPlayView.
     */
    @Mock
    private IRadioWidgetNowPlayView mRadioWidgetNowPlayView;

    @Mock
    Context mContext;
    /**
     * Variable to store mock object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store mock object of PresetInfo.
     */
    @Mock
    private PresetInfo mPresetinfo;

    /**
     * Variable to store invalid value.
     */
    private int INAVLID_VALUE = -1;

    /**
     * Variable to store mock object of MetaInfo.
     */
    @Mock
    MetaInfo mMetaInfo;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(ServiceInterfaceManager.class));
        suppress(methodsDeclaredIn(ServiceInterfaceManager.class));
        suppress(constructor(MediaBaseModelImpl.class));
        suppress(methodsDeclaredIn(MediaBaseModelImpl.class));
        try {
            Field stepExprField = mRadioWidgetNowPlayPresenterImpl.getClass().getDeclaredField("mRadioPlaybackControlModel");
            FieldSetter.setField(mRadioWidgetNowPlayPresenterImpl, stepExprField, mRadioWidgetNowPlayModelImpl);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }


    /**
     * @brief Method to test seek() with next.
     */
    @Test
    public void test_seekNext() {
        mRadioWidgetNowPlayPresenterImpl.
                seek(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test seek() with invalid.
     */
    @Test
    public void test_seekNextInvalid() {
        mRadioWidgetNowPlayPresenterImpl.
                seek(INAVLID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test seek() with prev.
     */
    @Test
    public void test_seekPrev() {
        mRadioWidgetNowPlayPresenterImpl.
                seek(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test step() with next.
     */
    @Test
    public void test_stepNext() {
        mRadioWidgetNowPlayPresenterImpl.step(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioWidgetNowPlayModelImpl, times(1)).
                step(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test step() with prev.
     */
    @Test
    public void test_stepPrev() {
        mRadioWidgetNowPlayPresenterImpl.step(Constants.SkipDirection.PREV,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioWidgetNowPlayModelImpl, times(1)).
                step(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test seek() with invalid.
     */
    @Test
    public void test_stepInvalid() {
        mRadioWidgetNowPlayPresenterImpl.step(INAVLID_VALUE,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioWidgetNowPlayModelImpl, times(1)).step(INAVLID_VALUE,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test getCurrentStationInfo().
     */
    @Test
    public void test_getCurrentStationInfo() {
        when(mRadioWidgetNowPlayModelImpl.getCurrentStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, mRadioWidgetNowPlayPresenterImpl.getCurrentStationInfo());
    }

    /**
     * @brief Method to test getCurrentStationInfo() with null.
     */
    @Test
    public void test_getCurrentStationInfoNull() {
        when(mRadioWidgetNowPlayModelImpl.getCurrentStationInfo()).thenReturn(null);
        Assert.assertEquals(null, mRadioWidgetNowPlayPresenterImpl.getCurrentStationInfo());
    }

    /**
     * @brief Method to test tune frequency in fm.
     */
    @Test
    public void test_tuneFrequencyFm() {
        mRadioWidgetNowPlayPresenterImpl.tuneFrequency(RadioConstants.Band.BAND_FM,
                RadioConstants.FM_UPPER_FREQUENCY);
        verify(mRadioWidgetNowPlayModelImpl, times(1)).
                tuneFrequency(RadioConstants.Band.BAND_FM, RadioConstants.FM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test tune frequency in am.
     */
    @Test
    public void test_tuneFrequencyAm() {
        mRadioWidgetNowPlayPresenterImpl.tuneFrequency(RadioConstants.Band.BAND_AM,
                RadioConstants.AM_LOWER_FREQUENCY);
        verify(mRadioWidgetNowPlayModelImpl, times(1)).
                tuneFrequency(RadioConstants.Band.BAND_AM, RadioConstants.AM_LOWER_FREQUENCY);
    }

    /**
     * @brief Method to test tune frequency in am.
     */
    @Test
    public void test_tuneFrequencyInvalid() {
        mRadioWidgetNowPlayPresenterImpl.tuneFrequency(INAVLID_VALUE, INAVLID_VALUE);
        verify(mRadioWidgetNowPlayModelImpl, times(1)).
                tuneFrequency(INAVLID_VALUE, INAVLID_VALUE);
    }

    /**
     * @brief Method to test onNotifyCurrentStationChange().
     */
    @Test
    public void test_onNotifyCurrentStationChange() {
        mRadioWidgetNowPlayPresenterImpl.onCurrentStationChanged(mStationInfo);
        verify(mRadioWidgetNowPlayView, times(1)).
                onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test onNotifyCurrentStationChange() for null.
     */
    @Test
    public void test_onNotifyCurrentStationChangeNull() {
        mRadioWidgetNowPlayPresenterImpl.onCurrentStationChanged(mStationInfo);
        verify(mRadioWidgetNowPlayView, times(1)).
                onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test onTuneComplete().
     */
    @Test
    public void test_onTuneComplete() {
        mRadioWidgetNowPlayPresenterImpl.onTuneComplete(mStationInfo);
        verify(mRadioWidgetNowPlayView, times(1))
                .onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test onTuneComplete() with null values.
     */
    @Test
    public void test_onTuneCompleteNull() {
        mRadioWidgetNowPlayPresenterImpl.onTuneComplete(mStationInfo);
        verify(mRadioWidgetNowPlayView, times(1))
                .onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test onTuneScanContinue().
     */
    @Test
    public void test_onTuneScanContinue() {
        mRadioWidgetNowPlayPresenterImpl.onTuneScanContinue(mStationInfo);
        verify(mRadioWidgetNowPlayView, times(1))
                .onTuneScanContinue(mStationInfo);
    }

    /**
     * @brief Method to test onTuneScanContinue() with null values.
     */
    @Test
    public void test_onTuneScanContinueNull() {
        mRadioWidgetNowPlayPresenterImpl.onTuneScanContinue(mStationInfo);
        verify(mRadioWidgetNowPlayView, times(1))
                .onTuneScanContinue(mStationInfo);
    }

    /**
     * @brief Method to test tuneScan().
     */
    @Test
    public void test_tuneScan() {
        mRadioWidgetNowPlayPresenterImpl.
                tuneScan(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL,true);

    }

    /**
     * @brief Method to test cancelTuneScan().
     */
    @Test
    public void test_cancelTuneScan() {
        mRadioWidgetNowPlayPresenterImpl.cancelTuneScan();
        verify(mRadioWidgetNowPlayModelImpl).cancelTuneScan();
    }

    /**
     * @brief Method to test stopTuneScan().
     */
    @Test
    public void test_stopTuneScan() {
        mRadioWidgetNowPlayPresenterImpl.stopTuneScan();
        verify(mRadioWidgetNowPlayModelImpl).stopTuneScan();
    }

    /**
     * @brief Method to test tuneFrequency().
     */
    @Test
    public void test_tuneFrequency() {
        mRadioWidgetNowPlayPresenterImpl.tuneFrequency(mStationInfo.getBandMode(),
                mStationInfo.getFrequency());
        verify(mRadioWidgetNowPlayModelImpl).tuneFrequency(mStationInfo.getBandMode(),
                mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test getRadioStationInfo().
     */
    @Test
    public void test_getRadioStationInfo() {
        when(mRadioWidgetNowPlayPresenterImpl.getRadioStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo,mRadioWidgetNowPlayModelImpl.getRadioStationInfo());
    }

    /**
     * @brief Method to test playConfirmationTone() for verifying.
     */
    @Test
    public void test_playConfirmToneVerify() {
        mRadioWidgetNowPlayPresenterImpl.playConfirmationTone(MediaConstants.CONST_ZERO);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).playConfirmationTone(MediaConstants.CONST_ZERO);
    }

    /**
     * @brief Method to test playConfirmationTone() for valid cases
     */
    @Test
    public void test_playConfirmToneNotNull() {
        mRadioWidgetNowPlayPresenterImpl.playConfirmationTone(MediaConstants.CONST_ONE);
        verify(mRadioWidgetNowPlayModelImpl,atLeastOnce()).playConfirmationTone(MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test playConfirmationTone() for invalid cases.
     */
    @Test
    public void test_playConfirmToneInvalid() {
        mRadioWidgetNowPlayPresenterImpl.playConfirmationTone(MediaConstants.CONST_DEC_FOUR);
        verify(mRadioWidgetNowPlayModelImpl,atLeastOnce()).playConfirmationTone(MediaConstants
                .CONST_DEC_FOUR);
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_cancelSeekVerify() throws RemoteException {
        mRadioWidgetNowPlayPresenterImpl.cancelSeek();
        verify(mRadioWidgetNowPlayModelImpl,atLeastOnce()).cancelSeek();
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekOne() throws RemoteException {
        Mockito.when(mRadioWidgetNowPlayPresenterImpl
                .cancelSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, mRadioWidgetNowPlayModelImpl
                .cancelSeek());
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekInvalid() throws RemoteException {
        Mockito.when(mRadioWidgetNowPlayPresenterImpl
                .cancelSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, mRadioWidgetNowPlayModelImpl
                .cancelSeek());
    }

    /**
     * @brief     Method to test seekStop().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_stopSeekVerify() throws RemoteException {
        mRadioWidgetNowPlayPresenterImpl.stopSeek();
        verify(mRadioWidgetNowPlayModelImpl,atLeastOnce()).stopSeek();
    }

    /**
     * @brief     Method to test seekStop().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekOne() throws RemoteException {
        Mockito.when(mRadioWidgetNowPlayPresenterImpl
                .stopSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, mRadioWidgetNowPlayModelImpl
                .stopSeek());
    }

    /**
     * @brief     Method to test seekStop().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekInvalid() throws RemoteException {
        Mockito.when(mRadioWidgetNowPlayPresenterImpl
                .stopSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, mRadioWidgetNowPlayModelImpl
                .stopSeek());
    }

    /**
     * @brief Method to test setSeekProgress() with true.
     */
    @Test
    public void test_setSeekProgressTrue() {
        boolean seekStatus = true;
        mRadioWidgetNowPlayPresenterImpl.setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test getSeekProgress() with true.
     */
    @Test
    public void test_getSeekProgressTrue() {
        boolean seekStatus = true;
        mRadioWidgetNowPlayPresenterImpl.setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test setSeekProgress() with false.
     */
    @Test
    public void test_setSeekProgressFalse() {
        boolean seekStatus = false;
        mRadioWidgetNowPlayPresenterImpl.setSeekProgress(seekStatus);
        junit.framework.Assert.assertFalse(mRadioWidgetNowPlayModelImpl.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with false.
     */
    @Test
    public void test_getSeekProgressFalse() {
        boolean seekStatus = false;
        mRadioWidgetNowPlayPresenterImpl.setSeekProgress(seekStatus);
        junit.framework.Assert.assertFalse(mRadioWidgetNowPlayModelImpl.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_getSeekProgressVerify() {
        boolean seekStatus = false;
        mRadioWidgetNowPlayPresenterImpl.setSeekProgress(seekStatus);
        assertEquals(seekStatus, mRadioWidgetNowPlayModelImpl.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_setSeekProgressVerify() {
        boolean seekStatus = false;
        mRadioWidgetNowPlayPresenterImpl.setSeekProgress(seekStatus);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setSeekProgress(seekStatus);
    }

    /**
     * @brief  Method to set setEnablePresetBank with status true.
     */
    @Test
    public void test_setEnablePresetBankTrue() {
        boolean presetStatus = true;
        mRadioWidgetNowPlayPresenterImpl.setEnablePresetBank(presetStatus);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief  Method to set setEnablePresetBank with status false.
     */
    @Test
    public void test_setEnablePresetBankFalse() {
        boolean presetStatus = false;
        mRadioWidgetNowPlayPresenterImpl.setEnablePresetBank(presetStatus);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief  Method to set setFastSeekScrollStatus with status false.
     */
    @Test
    public void test_setFastSeekScrollStatus() {
        boolean presetStatus = false;
        mRadioWidgetNowPlayPresenterImpl.setFastSeekScrollStatus(presetStatus);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setFastSeekScrollStatus(presetStatus);
    }

    /**
     * @brief  Method to set getFastSeekScrollStatus.
     */
    @Test
    public void test_getFastSeekScrollStatus() {
        mRadioWidgetNowPlayPresenterImpl.getFastSeekScrollStatus();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getFastSeekScrollStatus();
    }

    /**
     * @brief  Method to set setLowestIndexPreset.
     */
    @Test
    public void test_setLowestIndexPreset() {
        boolean presetStatus = false;
        mRadioWidgetNowPlayPresenterImpl.setLowestIndexPreset(presetStatus);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setLowestIndexPreset(presetStatus);
    }

    /**
     * @brief  Method to set getLowestIndexPreset.
     */
    @Test
    public void test_getLowestIndexPreset() {
        mRadioWidgetNowPlayPresenterImpl.getLowestIndexPreset();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getLowestIndexPreset();
    }

    /**
     * @brief  Method to set setPresetButtonPressStatus.
     */
    @Test
    public void test_setPresetButtonPressStatus() {
        boolean presetStatus = false;
        mRadioWidgetNowPlayPresenterImpl.setPresetButtonPressStatus(presetStatus);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setPresetButtonPressStatus(presetStatus);
    }

    /**
     * @brief  Method to set getSeekProgress.
     */
    @Test
    public void test_getSeekProgress() {
        mRadioWidgetNowPlayPresenterImpl.getSeekProgress();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getSeekProgress();
    }

    /**
     * @brief  Method to set onSeekComplete.
     */
    @Test
    public void test_onSeekComplete() {
        mRadioWidgetNowPlayPresenterImpl.onSeekComplete(CONST_ONE,mStationInfo);
        verify(mRadioWidgetNowPlayView, atLeastOnce()).onSeekComplete(CONST_ONE,mStationInfo);
    }

    /**
     * @brief  Method to set getFastSeekProgress.
     */
    @Test
    public void test_getFastSeekProgress() {
        mRadioWidgetNowPlayPresenterImpl.getFastSeekProgress();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getFastSeekProgress();
    }

    /**
     * @brief  Method to set setFastSeekProgress.
     */
    @Test
    public void test_setFastSeekProgress() {
        boolean presetStatus = false;
        mRadioWidgetNowPlayPresenterImpl.setFastSeekProgress(presetStatus);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setFastSeekProgress(presetStatus);
    }

    /**
     * @brief  Method to set onTuneScanComplete.
     */
    @Test
    public void test_onTuneScanComplete() {
        mRadioWidgetNowPlayPresenterImpl.onTuneScanComplete(CONST_ONE,mStationInfo);
        verify(mRadioWidgetNowPlayView, atLeastOnce()).onTuneScanComplete(CONST_ONE,mStationInfo);
    }

    /**
     * @brief  Method to set setCancelSeek.
     */
    @Test
    public void test_setCancelSeek() {
        mRadioWidgetNowPlayPresenterImpl.setCancelSeek(true);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setCancelSeek(true);
    }

    /**
     * @brief  Method to set getCancelSeek.
     */
    @Test
    public void test_getCancelSeek() {
        mRadioWidgetNowPlayPresenterImpl.getCancelSeek();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getCancelSeek();
    }

    /**
     * @brief  Method to set getPresetList.
     */
    @Test
    public void test_getPresetList() {
        mRadioWidgetNowPlayPresenterImpl.getPresetList();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getPresetList();
    }

    /**
     * @brief  Method to set setHighlightedIndex.
     */
    @Test
    public void test_setHighlightedIndex() {
        mRadioWidgetNowPlayPresenterImpl.setHighlightedIndex(CONST_ONE);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setHighlightedIndex(CONST_ONE);
    }

    /**
     * @brief  Method to set getHighLightedIndex.
     */
    @Test
    public void test_getHighLightedIndex() {
        mRadioWidgetNowPlayPresenterImpl.getHighLightedIndex();
    }

    /**
     * @brief  Method to set getFastSeekProgressStatus.
     */
    @Test
    public void test_getFastSeekProgressStatus() {
        mRadioWidgetNowPlayPresenterImpl.getFastSeekProgressStatus();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getFastSeekProgressStatus();
    }

    /**
     * @brief  Method to set getSeekProgressStatus.
     */
    @Test
    public void test_getSeekProgressStatus() {
        mRadioWidgetNowPlayPresenterImpl.getSeekProgressStatus();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getSeekProgressStatus();
    }

    /**
     * @brief  Method to set onWaveBandChanged.
     */
    @Test
    public void test_onWaveBandChanged() {
        mRadioWidgetNowPlayPresenterImpl.onWaveBandChanged(mSourceStateInfo);
        verify(mRadioWidgetNowPlayView, atLeastOnce()).onWaveBandChanged(mSourceStateInfo);
    }

    /**
     * @brief  Method to set setTouchedPresetItemPosition.
     */
    @Test
    public void test_setTouchedPresetItemPosition() {
        mRadioWidgetNowPlayPresenterImpl.setTouchedPresetItemPosition(CONST_ONE);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setTouchedPresetItemPosition(CONST_ONE);
    }

    /**
     * @brief  Method to set getPresetButtonPressStatus.
     */
    @Test
    public void test_getPresetButtonPressStatus() {
        mRadioWidgetNowPlayPresenterImpl.getPresetButtonPressStatus();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getPresetButtonPressStatus();
    }

    /**
     * @brief  Method to set getCurrentMetadata.
     */
    @Test
    public void test_getCurrentMetadata() {
        mRadioWidgetNowPlayPresenterImpl.getCurrentMetadata();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getCurrentMetadata();
    }

    /**
     * @brief  Method to set onMetaDataChanged.
     */
    @Test
    public void test_onMetaDataChanged() {
        MetaInfo metadataInfo = new MetaInfo();
        mRadioWidgetNowPlayPresenterImpl.onMetaDataChanged(metadataInfo);
        verify(mRadioWidgetNowPlayView, atLeastOnce()).onMetaDataChanged(metadataInfo);
    }

    /**
     * @brief  Method to set getVisibleItemCount.
     */
    @Test
    public void test_getVisibleItemCount() {
        mRadioWidgetNowPlayPresenterImpl.getVisibleItemCount(mContext);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getVisibleItemCount(mContext);
    }

    /**
     * @brief  Method to set getPresetListVisibleItems.
     */
    @Test
    public void test_getPresetListVisibleItems() {
        mRadioWidgetNowPlayPresenterImpl.getPresetListVisibleItems(CONST_FIVE);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getPresetListVisibleItems(CONST_FIVE);
    }

    /**
     * @brief  Method to set storeMixedPreset.
     */
    @Test
    public void test_storeMixedPreset() {
        Object presetContent = new Object();
        mRadioWidgetNowPlayPresenterImpl.storeMixedPreset(CONST_FIVE,presetContent);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).storeMixedPreset(CONST_FIVE,presetContent);
    }

    /**
     * @brief  Method to set onPresetChanged.
     */
    @Test
    public void test_onPresetChanged() {
        mRadioWidgetNowPlayPresenterImpl.onPresetChanged(CONST_ONE);
        verify(mRadioWidgetNowPlayView, atLeastOnce()).onPresetChanged(CONST_ONE);
    }

    /**
     * @brief  Method to set tunePresetWithKey.
     */
    @Test
    public void test_tunePresetWithKey() {
        mRadioWidgetNowPlayPresenterImpl.tunePresetWithKey(CONST_ONE,true);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).tunePresetWithKey(CONST_ONE,true);
    }


    /**
     * @brief  Method to set onNotifyImageUpdateState.
     */
    @Test
    public void test_onNotifyImageUpdateState() {
        mRadioWidgetNowPlayPresenterImpl.onNotifyImageUpdateState();
        verify(mRadioWidgetNowPlayView, atLeastOnce()).onNotifyImageUpdateState();
    }

    /**
     * @brief  Method to set getBlockExplicitPopupStatus.
     */
    @Test
    public void test_getBlockExplicitPopupStatus() {
        mRadioWidgetNowPlayPresenterImpl.getBlockExplicitPopupStatus();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getBlockExplicitPopupStatus();
    }

    /**
     * @brief  Method to set getNextSourceType.
     */
    @Test
    public void test_getNextSourceType() {
        mRadioWidgetNowPlayPresenterImpl.getNextSourceType();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getNextSourceType();
    }

    /**
     * @brief  Method to set setPresetListToHmiData.
     */
    @Test
    public void test_setPresetListToHmiData() {
        List<PresetInfo> mStationList = new ArrayList<>();
        mRadioWidgetNowPlayPresenterImpl.setPresetListToHmiData(mStationList);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setPresetListToHmiData(mStationList);
    }

    /**
     * @brief  Method to set getPresetListFromHmiDat.
     */
    @Test
    public void test_getPresetListFromHmiData() {
        mRadioWidgetNowPlayPresenterImpl.getPresetListFromHmiData();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).getPresetListFromHmiData();
    }

    /**
     * @brief  Method to set setHardKeyPressStatusTrue.
     */
    @Test
    public void test_setHardKeyPressStatusTrue() {
        mRadioWidgetNowPlayPresenterImpl.setHardKeyPressStatus(Boolean.TRUE);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setHardKeyPressStatus(Boolean.TRUE);
    }

    /**
     * @brief  Method to set setHardKeyPressStatusFalse.
     */
    @Test
    public void test_setHardKeyPressStatusFalse() {
        mRadioWidgetNowPlayPresenterImpl.setHardKeyPressStatus(Boolean.FALSE);
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).setHardKeyPressStatus(Boolean.FALSE);
    }

    /**
     * @brief  Method to test getActiveButtonAction.
     */
    @Test
    public void test_getActiveButtonAction() {
        when(mRadioWidgetNowPlayPresenterImpl.getActiveButtonAction()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, mRadioWidgetNowPlayPresenterImpl.getActiveButtonAction());
    }
    /**
     * @brief method to testGetAmSettingInfo .
     */
    @Test
    public void test_getAmSettingInfo() throws Exception {

    }

    /**
     * @brief method to test GetFmSettingInfo .
     */
    @Test
    public void test_getFmSettingInfo() throws Exception {

    }

    /**
     * @brief Method to test getLinkMetadataInfo.
     */
    @Test
    public void test_getLinkMetadataInfo() {
        when(mRadioWidgetNowPlayModelImpl.getLinkMetadataInfo()).thenReturn(mMetaInfo);
        assertEquals(mMetaInfo, mRadioWidgetNowPlayPresenterImpl.getLinkMetadataInfo());
    }


    /**
     * @brief Method to test showKeySenseEntertainmentMutePopup.
     */
    @Test
    public void test_showKeySenseEntertainmentMutePopup() throws Exception {
        mRadioWidgetNowPlayPresenterImpl.showKeySenseEntertainmentMutePopup();
        verify(mRadioWidgetNowPlayModelImpl, atLeastOnce()).showKeySenseEntertainmentMutePopup();
    }

}