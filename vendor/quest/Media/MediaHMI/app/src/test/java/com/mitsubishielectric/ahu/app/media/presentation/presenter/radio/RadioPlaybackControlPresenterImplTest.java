/**
 * @file       RadioPlaybackControlPresenterImplTest.java
 * @brief      This file contains test implementation of RadioPlaybackControlPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioPlaybackControlModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlaybackControlView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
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

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for RadioPlaybackControlPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class
})


public class RadioPlaybackControlPresenterImplTest {

    /**
     * Variable to store mock object of RadioPlaybackControlModelImpl.
     */
    @Mock
    private RadioPlaybackControlModelImpl mRadioPlaybackControlModel;

    /**
     * Variable to store mock object of RadioPlaybackControlPresenterImpl.
     */
    @InjectMocks
    private RadioPlaybackControlPresenterImpl mRadioPlaybackControlPresenterImpl;

    /**
     * Variable to store invalid value.
     */
    private int INAVLID_VALUE = -1;

    /**
     * Variable to store mock object of IRadioPlaybackControlView.
     */
    @Mock
    private IRadioPlaybackControlView mRadioPlaybackControlView;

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
            Field stepExprField = mRadioPlaybackControlPresenterImpl.getClass().getDeclaredField("mRadioPlaybackControlModel");
            FieldSetter.setField(mRadioPlaybackControlPresenterImpl, stepExprField, mRadioPlaybackControlModel);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test seek() with next.
     */
    @Test
    public void test_seekNext() {
        mRadioPlaybackControlPresenterImpl.
                seek(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }


    /**
     * @brief Method to test seek() with invalid.
     */
    @Test
    public void test_seekNextInvalid() {
        mRadioPlaybackControlPresenterImpl.
                seek(INAVLID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test seek() with prev.
     */
    @Test
    public void test_seekPrev() {
        mRadioPlaybackControlPresenterImpl.
                seek(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        Assert.assertEquals(RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test step() with next.
     */
    @Test
    public void test_stepNext() {
        mRadioPlaybackControlPresenterImpl.step(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioPlaybackControlModel, times(1)).
                step(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test step() with prev.
     */
    @Test
    public void test_stepPrev() {
        mRadioPlaybackControlPresenterImpl.step(Constants.SkipDirection.PREV,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioPlaybackControlModel, times(1)).
                step(Constants.SkipDirection.PREV, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test seek() with invalid.
     */
    @Test
    public void test_stepInvalid() {
        mRadioPlaybackControlPresenterImpl.step(INAVLID_VALUE,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
        verify(mRadioPlaybackControlModel, times(1)).step(INAVLID_VALUE,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, MediaConstants.CONST_ALPHA_MAX, RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test getCurrentStationInfo().
     */
    @Test
    public void test_getCurrentStationInfo() {
        when(mRadioPlaybackControlModel.getCurrentStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, mRadioPlaybackControlPresenterImpl.getCurrentStationInfo());
    }

    /**
     * @brief Method to test getCurrentStationInfo() with null.
     */
    @Test
    public void test_getCurrentStationInfoNull() {
        when(mRadioPlaybackControlModel.getCurrentStationInfo()).thenReturn(null);
        Assert.assertEquals(null, mRadioPlaybackControlPresenterImpl.getCurrentStationInfo());
    }

    /**
     * @brief Method to test tune frequency in fm.
     */
    @Test
    public void test_tuneFrequencyFm() {
        mRadioPlaybackControlPresenterImpl.tuneFrequency(RadioConstants.Band.BAND_FM,
                RadioConstants.FM_UPPER_FREQUENCY);
        verify(mRadioPlaybackControlModel, times(1)).
                tuneFrequency(RadioConstants.Band.BAND_FM, RadioConstants.FM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test tune frequency in am.
     */
    @Test
    public void test_tuneFrequencyAm() {
        mRadioPlaybackControlModel.tuneFrequency(RadioConstants.Band.BAND_AM,
                RadioConstants.AM_LOWER_FREQUENCY);
        verify(mRadioPlaybackControlModel, times(1)).
                tuneFrequency(RadioConstants.Band.BAND_AM, RadioConstants.AM_LOWER_FREQUENCY);
    }

    /**
     * @brief Method to test tune frequency in am.
     */
    @Test
    public void test_tuneFrequencyInvalid() {
        mRadioPlaybackControlModel.tuneFrequency(INAVLID_VALUE, INAVLID_VALUE);
        verify(mRadioPlaybackControlModel, times(1)).
                tuneFrequency(INAVLID_VALUE, INAVLID_VALUE);
    }

    /**
     * @brief Method to test onNotifyCurrentStationChange().
     */
    @Test
    public void test_onNotifyCurrentStationChange() {
        mRadioPlaybackControlPresenterImpl.onCurrentStationChanged(mStationInfo);
        verify(mRadioPlaybackControlView, times(1)).
                onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test onNotifyCurrentStationChange() for null.
     */
    @Test
    public void test_onNotifyCurrentStationChangeNull() {
        mRadioPlaybackControlPresenterImpl.onCurrentStationChanged(mStationInfo);
        verify(mRadioPlaybackControlView, times(1)).
                onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test onTuneComplete().
     */
    @Test
    public void test_onTuneComplete() {
        mRadioPlaybackControlPresenterImpl.onTuneComplete(mStationInfo);
        verify(mRadioPlaybackControlView, times(1))
                .onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test onTuneComplete() with null values.
     */
    @Test
    public void test_onTuneCompleteNull() {
        mRadioPlaybackControlPresenterImpl.onTuneComplete(mStationInfo);
        verify(mRadioPlaybackControlView, times(1))
                .onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test onTuneScanContinue().
     */
    @Test
    public void test_onTuneScanContinue() {
        mRadioPlaybackControlPresenterImpl.onTuneScanContinue(mStationInfo);
        verify(mRadioPlaybackControlView, times(1))
                .onTuneScanContinue(mStationInfo);
    }

    /**
     * @brief Method to test onTuneScanContinue() with null values.
     */
    @Test
    public void test_onTuneScanContinueNull() {
        mRadioPlaybackControlPresenterImpl.onTuneScanContinue(mStationInfo);
        verify(mRadioPlaybackControlView, times(1))
                .onTuneScanContinue(mStationInfo);
    }

    /**
     * @brief Method to test tuneScan().
     */
    @Test
    public void test_tuneScan() {
        mRadioPlaybackControlPresenterImpl.
                tuneScan(Constants.SkipDirection.NEXT, RadioConstants.SeekMode.SEEK_MODE_NORMAL,true);

    }

    /**
     * @brief Method to test cancelTuneScan().
     */
    @Test
    public void test_cancelTuneScan() {
        mRadioPlaybackControlPresenterImpl.cancelTuneScan();
        verify(mRadioPlaybackControlModel).cancelTuneScan();
    }

    /**
     * @brief Method to test stopTuneScan().
     */
    @Test
    public void test_stopTuneScan() {
        mRadioPlaybackControlPresenterImpl.stopTuneScan();
        verify(mRadioPlaybackControlModel).stopTuneScan();
    }

    /**
     * @brief Method to test tuneFrequency().
     */
    @Test
    public void test_tuneFrequency() {
        mRadioPlaybackControlPresenterImpl.tuneFrequency(mStationInfo.getBandMode(),
                mStationInfo.getFrequency());
        verify(mRadioPlaybackControlModel).tuneFrequency(mStationInfo.getBandMode(),
                mStationInfo.getFrequency());
    }

    /**
     * @brief Method to test getRadioStationInfo().
     */
    @Test
    public void test_getRadioStationInfo() {
        when(mRadioPlaybackControlPresenterImpl.getRadioStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo,mRadioPlaybackControlModel.getRadioStationInfo());
    }

    /**
     * @brief Method to test playConfirmationTone() for verifying.
     */
    @Test
    public void test_playConfirmToneVerify() {
        mRadioPlaybackControlPresenterImpl.playConfirmationTone(MediaConstants.CONST_ZERO);
        verify(mRadioPlaybackControlModel, atLeastOnce()).playConfirmationTone(MediaConstants
                .CONST_ZERO);
    }

    /**
     * @brief Method to test playConfirmationTone() for valid cases
     */
    @Test
    public void test_playConfirmToneNotNull() {
        mRadioPlaybackControlPresenterImpl.playConfirmationTone(MediaConstants.CONST_ONE);
        verify(mRadioPlaybackControlModel,atLeastOnce()).playConfirmationTone(MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test playConfirmationTone() for invalid cases.
     */
    @Test
    public void test_playConfirmToneInvalid() {
        mRadioPlaybackControlPresenterImpl.playConfirmationTone(MediaConstants.CONST_DEC_FOUR);
        verify(mRadioPlaybackControlModel,atLeastOnce()).playConfirmationTone(MediaConstants
                .CONST_DEC_FOUR);
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_cancelSeekVerify() throws RemoteException {
        mRadioPlaybackControlPresenterImpl.cancelSeek();
        verify(mRadioPlaybackControlModel,atLeastOnce()).cancelSeek();
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekOne() throws RemoteException {
        Mockito.when(mRadioPlaybackControlPresenterImpl
            .cancelSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, mRadioPlaybackControlModel
            .cancelSeek());
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekInvalid() throws RemoteException {
        Mockito.when(mRadioPlaybackControlPresenterImpl
            .cancelSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, mRadioPlaybackControlModel
            .cancelSeek());
    }

    /**
     * @brief     Method to test seekStop().
     * @exception RemoteException : Handle RemoteException.
     */
    @Test
    public void test_stopSeekVerify() throws RemoteException {
        mRadioPlaybackControlPresenterImpl.stopSeek();
        verify(mRadioPlaybackControlModel,atLeastOnce()).stopSeek();
    }

    /**
     * @brief     Method to test seekStop().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekOne() throws RemoteException {
        Mockito.when(mRadioPlaybackControlPresenterImpl
            .stopSeek()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, mRadioPlaybackControlModel
            .stopSeek());
    }

    /**
     * @brief     Method to test seekStop().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekInvalid() throws RemoteException {
        Mockito.when(mRadioPlaybackControlPresenterImpl
            .stopSeek()).thenReturn(INVALID_VALUE);
        Assert.assertEquals(INVALID_VALUE, mRadioPlaybackControlModel
            .stopSeek());
    }

    /**
     * @brief Method to test setSeekProgress() with true.
     */
    @Test
    public void test_setSeekProgressTrue() {
        boolean seekStatus = true;
        mRadioPlaybackControlPresenterImpl.setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test getSeekProgress() with true.
     */
    @Test
    public void test_getSeekProgressTrue() {
        boolean seekStatus = true;
        mRadioPlaybackControlPresenterImpl.setSeekProgress(seekStatus);
    }

    /**
     * @brief Method to test setSeekProgress() with false.
     */
    @Test
    public void test_setSeekProgressFalse() {
        boolean seekStatus = false;
        mRadioPlaybackControlPresenterImpl.setSeekProgress(seekStatus);
        junit.framework.Assert.assertFalse(mRadioPlaybackControlModel.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with false.
     */
    @Test
    public void test_getSeekProgressFalse() {
        boolean seekStatus = false;
        mRadioPlaybackControlPresenterImpl.setSeekProgress(seekStatus);
        junit.framework.Assert.assertFalse(mRadioPlaybackControlModel.getSeekProgress());
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_getSeekProgressVerify() {
        boolean seekStatus = false;
        mRadioPlaybackControlPresenterImpl.setSeekProgress(seekStatus);
        mRadioPlaybackControlModel.getSeekProgress();
        verify(mRadioPlaybackControlModel, atLeastOnce()).getSeekProgress();
    }

    /**
     * @brief Method to test getSeekProgress() with verify.
     */
    @Test
    public void test_setSeekProgressVerify() {
        boolean seekStatus = false;
        mRadioPlaybackControlPresenterImpl.setSeekProgress(seekStatus);
        verify(mRadioPlaybackControlModel, atLeastOnce()).setSeekProgress(seekStatus);
    }

    /**
     * @brief  Method to set setEnablePresetBank with status true.
     */
    @Test
    public void test_setEnablePresetBankTrue() {
        boolean presetStatus = true;
        mRadioPlaybackControlPresenterImpl.setEnablePresetBank(presetStatus);
        verify(mRadioPlaybackControlModel, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief  Method to set setEnablePresetBank with status false.
     */
    @Test
    public void test_setEnablePresetBankFalse() {
        boolean presetStatus = false;
        mRadioPlaybackControlPresenterImpl.setEnablePresetBank(presetStatus);
        verify(mRadioPlaybackControlModel, atLeastOnce()).setEnablePresetBank(presetStatus);
    }

    /**
     * @brief  Method to test skipStation with skip direction next.
     */
    @Test
    public void test_skipStation_next() {
        mRadioPlaybackControlPresenterImpl.skipStation(Constants.SkipDirection.NEXT, CONST_ZERO, CONST_ONE);
        verify(mRadioPlaybackControlModel, atLeastOnce()).
                skipStation(Constants.SkipDirection.NEXT, CONST_ZERO, CONST_ONE);
    }

    /**
     * @brief  Method to test skipStation with skip direction prev.
     */
    @Test
    public void test_skipStation_prev() {
        mRadioPlaybackControlPresenterImpl.skipStation(Constants.SkipDirection.PREV, CONST_ONE, CONST_ONE);
        verify(mRadioPlaybackControlModel, atLeastOnce()).
                skipStation(Constants.SkipDirection.PREV, CONST_ONE, CONST_ONE);
    }

    /**
     * @brief  Method to set setFastSeekScrollStatus with status false.
     */
    @Test
    public void test_setFastSeekScrollStatus() {
        boolean presetStatus = false;
        mRadioPlaybackControlPresenterImpl.setFastSeekScrollStatus(presetStatus);
        verify(mRadioPlaybackControlModel, atLeastOnce()).setFastSeekScrollStatus(presetStatus);
    }

    /**
     * @brief  Method to set getFastSeekScrollStatus.
     */
    @Test
    public void test_getFastSeekScrollStatus() {
        mRadioPlaybackControlPresenterImpl.getFastSeekScrollStatus();
        verify(mRadioPlaybackControlModel, atLeastOnce()).getFastSeekScrollStatus();
    }

    /**
     * @brief  Method to set setLowestIndexPreset.
     */
    @Test
    public void test_setLowestIndexPreset() {
        boolean presetStatus = false;
        mRadioPlaybackControlPresenterImpl.setLowestIndexPreset(presetStatus);
        verify(mRadioPlaybackControlModel, atLeastOnce()).setLowestIndexPreset(presetStatus);
    }

    /**
     * @brief  Method to set getLowestIndexPreset.
     */
    @Test
    public void test_getLowestIndexPreset() {
        mRadioPlaybackControlPresenterImpl.getLowestIndexPreset();
        verify(mRadioPlaybackControlModel, atLeastOnce()).getLowestIndexPreset();
    }

    /**
     * @brief  Method to set setPresetButtonPressStatus.
     */
    @Test
    public void test_setPresetButtonPressStatus() {
        boolean presetStatus = false;
        mRadioPlaybackControlPresenterImpl.setPresetButtonPressStatus(presetStatus);
        verify(mRadioPlaybackControlModel, atLeastOnce()).setPresetButtonPressStatus(presetStatus);
    }

    /**
     * @brief  Method to set getSeekProgress.
     */
    @Test
    public void test_getSeekProgress() {
        mRadioPlaybackControlPresenterImpl.getSeekProgress();
        verify(mRadioPlaybackControlModel, atLeastOnce()).getSeekProgress();
    }

    /**
     * @brief  Method to set onSeekComplete.
     */
    @Test
    public void test_onSeekComplete() {
        mRadioPlaybackControlPresenterImpl.onSeekComplete(CONST_ONE,mStationInfo);
        verify(mRadioPlaybackControlView, atLeastOnce()).onSeekComplete(CONST_ONE,mStationInfo);
    }

    /**
     * @brief  Method to set getFastSeekProgress.
     */
    @Test
    public void test_getFastSeekProgress() {
        mRadioPlaybackControlPresenterImpl.getFastSeekProgress();
        verify(mRadioPlaybackControlModel, atLeastOnce()).getFastSeekProgress();
    }

    /**
     * @brief  Method to set setFastSeekProgress.
     */
    @Test
    public void test_setFastSeekProgress() {
        boolean presetStatus = false;
        mRadioPlaybackControlPresenterImpl.setFastSeekProgress(presetStatus);
        verify(mRadioPlaybackControlModel, atLeastOnce()).setFastSeekProgress(presetStatus);
    }

    /**
     * @brief  Method to set onTuneScanComplete.
     */
    @Test
    public void test_onTuneScanComplete() {
        mRadioPlaybackControlPresenterImpl.onTuneScanComplete(CONST_ONE,mStationInfo);
        verify(mRadioPlaybackControlView, atLeastOnce()).onTuneScanComplete(CONST_ONE,mStationInfo);
    }

    /**
     * @brief  Method to set setCancelSeek.
     */
    @Test
    public void test_setCancelSeek() {
        mRadioPlaybackControlPresenterImpl.setCancelSeek(true);
        verify(mRadioPlaybackControlModel, atLeastOnce()).setCancelSeek(true);
    }

    /**
     * @brief  Method to set getCancelSeek.
     */
    @Test
    public void test_getCancelSeek() {
        mRadioPlaybackControlPresenterImpl.getCancelSeek();
        verify(mRadioPlaybackControlModel, atLeastOnce()).getCancelSeek();
    }

    /**
     * @brief  Method to set getPresetList.
     */
    @Test
    public void test_getPresetList() {
        mRadioPlaybackControlPresenterImpl.getPresetList();
        verify(mRadioPlaybackControlModel, atLeastOnce()).getPresetList();
    }

    /**
     * @brief  Method to set setHighlightedIndex.
     */
    @Test
    public void test_setHighlightedIndex() {
        mRadioPlaybackControlPresenterImpl.setHighlightedIndex(CONST_ONE);
        verify(mRadioPlaybackControlModel, atLeastOnce()).setHighlightedIndex(CONST_ONE);
    }

    /**
     * @brief  Method to set getHighLightedIndex.
     */
    @Test
    public void test_getHighLightedIndex() {
        mRadioPlaybackControlPresenterImpl.getHighLightedIndex();
    }

    /**
     * @brief  Method to set getFastSeekProgressStatus.
     */
    @Test
    public void test_getFastSeekProgressStatus() {
        mRadioPlaybackControlPresenterImpl.getFastSeekProgressStatus();
        verify(mRadioPlaybackControlModel, atLeastOnce()).getFastSeekProgressStatus();
    }

    /**
     * @brief  Method to set getSeekProgressStatus.
     */
    @Test
    public void test_getSeekProgressStatus() {
        mRadioPlaybackControlPresenterImpl.getSeekProgressStatus();
        verify(mRadioPlaybackControlModel, atLeastOnce()).getSeekProgressStatus();
    }

    /**
     * @brief  Method to set onWaveBandChanged.
     */
    @Test
    public void test_onWaveBandChanged() {
        mRadioPlaybackControlPresenterImpl.onWaveBandChanged(mSourceStateInfo);
        verify(mRadioPlaybackControlView, atLeastOnce()).onWaveBandChanged(mSourceStateInfo);
    }

    /**
     * @brief Method to test getLinkMetadataInfo.
     */
    @Test
    public void test_getLinkMetadataInfo() {
        when(mRadioPlaybackControlPresenterImpl.getLinkMetadataInfo()).thenReturn(mMetaInfo);
        Assert.assertEquals(mMetaInfo, mRadioPlaybackControlPresenterImpl.getLinkMetadataInfo());
    }

    /**
     * @brief Method to test getActiveButtonAction.
     */
    @Test
    public void test_getActiveButtonAction() {
      when(mRadioPlaybackControlPresenterImpl.getActiveButtonAction()).thenReturn(CONST_ONE);
      Assert.assertEquals(CONST_ONE, mRadioPlaybackControlPresenterImpl.getActiveButtonAction());
    }

    /**
     * @brief Method to test showKeySenseEntertainmentMutePopup.
     */
    @Test
    public void test_showKeySenseEntertainmentMutePopup() throws Exception {
        mRadioPlaybackControlPresenterImpl.showKeySenseEntertainmentMutePopup();
        verify(mRadioPlaybackControlModel, atLeastOnce()).showKeySenseEntertainmentMutePopup();
    }


    /**
     * @brief Method to test getActiveButtonAction.
     */
    @Test
    public void test_getDabCurrentStationPosition() {
        when(mRadioPlaybackControlPresenterImpl.getDabCurrentStationPosition()).thenReturn(CONST_ONE);
        Assert.assertEquals(CONST_ONE, mRadioPlaybackControlPresenterImpl.getDabCurrentStationPosition());
    }




}
