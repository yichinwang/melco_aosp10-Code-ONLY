/**
 * @file       RadioPresetManagerPresenterImplTest.java
 * @brief      This file contains test implementation of RadioPresetManagerPresenterImplTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioPresetManagerModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPresetManagerView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TEN;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TWO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INVALID_POSITION;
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
 * @brief Test for RadioPresetManagerPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class,StationInfo.class,SiriusxmPresetContent.class
})
public class RadioPresetManagerPresenterImplTest {

    /**
     * Variable to store mock object of IRadioPresetManagerView.
     */
    @Mock
    private IRadioPresetManagerView mIRadioBrowsePmListView;

    /**
     * Variable to store mock object of IRadioPresetManagerModel.
     */
    @Mock
    private IRadioPresetManagerModel mIRadioBrowsePmListModel;

    @Mock
    Context mContext;

    /**
     * Variable to store mock object of RadioPresetManagerPresenterImpl.
     */
    @InjectMocks
    RadioPresetManagerPresenterImpl mRadioPresetManagerPresenterImpl;

    /**
     * Variable to store mock object of station info list.
     */
    @Mock
    List<StationInfo> stationList;

    /**
     * Variable to store mock object of SiriusxmPresetContent
     */
    @Mock
    SiriusxmPresetContent mSiriusxmPresetContent;

    /**
     * Variable to store mock object of station info list.
     */
    @Mock
    List<PresetInfo> mPresetList;

    /**
     * Variable to store mock object of station info.
     */
    @Mock
    StationInfo mStationInfo;

    /**
     * Variable to store mock object of MediaHmiData.
     */
    @Mock
    private MediaHmiData mMediaHmiData;

    /**
     * Variable to store mock object of StationIdInfo.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(ServiceInterfaceManager.class));
        suppress(methodsDeclaredIn(ServiceInterfaceManager.class));
        suppress(constructor(MediaBaseModelImpl.class));
        suppress(methodsDeclaredIn(MediaBaseModelImpl.class));
        MockitoAnnotations.initMocks(this);
        try {
            Field stepExprField = mRadioPresetManagerPresenterImpl.getClass().getDeclaredField("mIRadioBrowsePmListModel");
            FieldSetter.setField(mRadioPresetManagerPresenterImpl, stepExprField, mIRadioBrowsePmListModel);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief method to test storePreset() with AM and return zero case.
     */
    @Test
    public void test_storePresetReturnZeroCase() {
        when(mIRadioBrowsePmListModel
                .storePreset(CONST_ZERO,
                        mStationInfo, "")).thenReturn(0);
        assertEquals(0, mRadioPresetManagerPresenterImpl
                .storePreset(CONST_ZERO, mStationInfo, ""));
    }

    /**
     * @brief method to test storePreset() with AM and return one case.
     */
    @Test
    public void test_storePresetReturnOne() {
        when(mIRadioBrowsePmListModel
                .storePreset(CONST_ZERO,
                        mStationInfo, "")).thenReturn(1);
        assertEquals(1, mRadioPresetManagerPresenterImpl
                .storePreset(CONST_ZERO, mStationInfo, ""));
    }

    /**
     * @brief method to test deletePreset() with return zero case.
     */
    @Test
    public void test_deletePresetReturnZero() {
        when(mIRadioBrowsePmListModel
                .deletePreset(CONST_ZERO))
                .thenReturn(0);
        assertEquals(0, mRadioPresetManagerPresenterImpl
                .deletePreset(CONST_ZERO));
    }

    /**
     * @brief method to test deletePreset() with return one case.
     */
    @Test
    public void test_deletePresetReturnOne() {
        when(mIRadioBrowsePmListModel
                .deletePreset(CONST_ZERO))
                .thenReturn(1);
        assertEquals(1, mRadioPresetManagerPresenterImpl
                .deletePreset(CONST_ZERO));
    }

    /**
     * @brief method to test tunePreset() with return zero case.
     */
    @Test
    public void test_tunePresetReturnZero() {
        when(mIRadioBrowsePmListModel
                .tunePreset(CONST_ZERO, mStationIdInfo))
                .thenReturn(0);
        assertEquals(0, mRadioPresetManagerPresenterImpl
                .tunePreset(CONST_ZERO, mStationIdInfo));
    }

    /**
     * @brief method to test tunePreset() with return one case.
     */
    @Test
    public void test_tunePresetReturnOne() {
        when(mIRadioBrowsePmListModel
                .tunePreset(CONST_ONE, mStationIdInfo))
                .thenReturn(1);
        assertEquals(1, mRadioPresetManagerPresenterImpl
                .tunePreset(CONST_ONE, mStationIdInfo));
    }

    /**
     * @brief method to test onNotifyPresetChange().
     */
    @Test
    public void test_onNotifyPresetChange() {
        mRadioPresetManagerPresenterImpl.onPresetChanged(0);
        verify(mIRadioBrowsePmListView, times(1))
                .onPresetChanged(0);
    }

    /**
     * @brief method to test onNotifyCurrentStationChange().
     */
    @Test
    public void test_onNotifyCurrentStationChange() {
        mRadioPresetManagerPresenterImpl.onCurrentStationChanged(mStationInfo);
        verify(mIRadioBrowsePmListView, times(1))
                .onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief method to test onNotifyTuneComplete().
     */
    @Test
    public void test_onNotifyTuneComplete() {
        mRadioPresetManagerPresenterImpl.onTuneComplete(mStationInfo);
        verify(mIRadioBrowsePmListView, times(1))
                .onTuneComplete(mStationInfo);
    }

    /**
     * @brief method to test requestRadioMuteState return with one.
     */
    @Test
    public void test_requestRadioMuteStateOne() {
        when(mIRadioBrowsePmListModel.requestRadioMuteState()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioPresetManagerPresenterImpl.requestRadioMuteState());
    }

    /**
     * @brief method to test requestRadioMuteState for verify.
     */
    @Test
    public void test_requestRadioMuteStateVerify() {
        mRadioPresetManagerPresenterImpl.requestRadioMuteState();
        verify(mIRadioBrowsePmListModel,atLeastOnce()).requestRadioMuteState();
    }

    /**
     * @brief method to test requestRadioMuteState return with invalid.
     */
    @Test
    public void test_requestRadioMuteStateInvalid() {
        when(mIRadioBrowsePmListModel.requestRadioMuteState()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mRadioPresetManagerPresenterImpl.requestRadioMuteState());
    }

    /**
     * @brief method to test requestRadioMuteState return with zero.
     */
    @Test
    public void test_requestRadioMuteStateZero() {
        when(mIRadioBrowsePmListModel.requestRadioMuteState()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mRadioPresetManagerPresenterImpl.requestRadioMuteState());
    }

    /**
     * @brief method to test getPresetList().
     */
    @Test
    public void test_getPresetList() {
        when(mIRadioBrowsePmListModel.getPresetList()).thenReturn(mPresetList);
        assertEquals(mPresetList, mRadioPresetManagerPresenterImpl.getPresetList());
    }

    /**
     * @brief method to test getPresetList() return null.
     */
    @Test
    public void test_getPresetListNull() {
        when(mIRadioBrowsePmListModel.getPresetList()).thenReturn(null);
        assertEquals(null, mRadioPresetManagerPresenterImpl.getPresetList());
    }

    /**
     * @brief Method to test changeRadioMute() for verify.
     */
    @Test
    public void test_changeRadioMuteForVerify() {
        mRadioPresetManagerPresenterImpl.changeRadioMute(INVALID_POSITION);
        verify(mIRadioBrowsePmListModel, atLeastOnce()).changeRadioMute(INVALID_POSITION);
    }

    /**
     * @brief Method to test changeRadioMute() with one.
     */
    @Test
    public void test_changeRadioMuteOne() {
        mRadioPresetManagerPresenterImpl.changeRadioMute(CONST_TWO);
        when(mRadioPresetManagerPresenterImpl.requestRadioMuteState()).thenReturn(CONST_TWO);
        assertEquals(CONST_TWO, mRadioPresetManagerPresenterImpl.requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute() with zero.
     */
    @Test
    public void test_changeRadioMuteZero() {
        mRadioPresetManagerPresenterImpl.changeRadioMute(CONST_ZERO);
        when(mRadioPresetManagerPresenterImpl.requestRadioMuteState()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mRadioPresetManagerPresenterImpl.requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute() with invalid.
     */
    @Test
    public void test_changeRadioMuteInvalid() {
        mRadioPresetManagerPresenterImpl.changeRadioMute(INVALID_POSITION);
        when(mRadioPresetManagerPresenterImpl.requestRadioMuteState()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mRadioPresetManagerPresenterImpl.requestRadioMuteState());
    }

    /**
     * @brief Method to test setHighlightedIndex() for verify.
     */
    @Test
    public void test_setHighlightedIndexForVerify() {
        mRadioPresetManagerPresenterImpl.setHighlightedIndex(CONST_TEN);
        verify(mIRadioBrowsePmListModel, atLeastOnce()).setHighlightedIndex(CONST_TEN);
    }

    /**
     * @brief Method to test setHighlightedIndex() for valid index.
     */
    @Test
    public void test_setHighlightedIndexForValid() {
        mRadioPresetManagerPresenterImpl.setHighlightedIndex(CONST_TEN);
        when(mRadioPresetManagerPresenterImpl.getHighLightedIndex()).thenReturn(CONST_TEN);
        assertEquals(CONST_TEN, mRadioPresetManagerPresenterImpl.getHighLightedIndex());
    }

    /**
     * @brief Method to test setHighlightedIndex() for invalid index.
     */
    @Test
    public void test_setHighlightedIndexForInValid() {
        mRadioPresetManagerPresenterImpl.setHighlightedIndex(INVALID_POSITION);
        when(mRadioPresetManagerPresenterImpl.getHighLightedIndex()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mRadioPresetManagerPresenterImpl.getHighLightedIndex());
    }

    /**
     * @brief Method to test getHighlightedIndex() for verify.
     */
    @Test
    public void test_getHighlightedIndexForVerify() {
        mRadioPresetManagerPresenterImpl.getHighLightedIndex();
        verify(mIRadioBrowsePmListModel, atLeastOnce()).getHighLightedIndex();
    }

    /**
     * @brief Method to test getHighlightedIndex() for valid index.
     */
    @Test
    public void test_getHighlightedIndexForValid() {
        mRadioPresetManagerPresenterImpl.setHighlightedIndex(CONST_TEN);
        when(mRadioPresetManagerPresenterImpl.getHighLightedIndex()).thenReturn(CONST_TEN);
        int index = mRadioPresetManagerPresenterImpl.getHighLightedIndex();
        assertEquals(CONST_TEN, index);
    }

    /**
     * @brief Method to test getHighlightedIndex() for invalid index.
     */
    @Test
    public void test_getHighlightedIndexForInValid() {
        mRadioPresetManagerPresenterImpl.setHighlightedIndex(INVALID_POSITION);
        when(mRadioPresetManagerPresenterImpl.getHighLightedIndex()).thenReturn(INVALID_POSITION);
        int index = mRadioPresetManagerPresenterImpl.getHighLightedIndex();
        assertEquals(INVALID_POSITION, index);
    }

    /**
     * @brief method to test setVisibleItemCount() with verify.
     */
    @Test
    public void test_setVisibleItemCountVerify() {
        int visibleItemCount = 4;
        mRadioPresetManagerPresenterImpl.setVisibleItemCount(visibleItemCount);
        verify(mIRadioBrowsePmListModel, times(1))
                .setVisibleItemCount(visibleItemCount);
    }

    /**
     * @brief method to test getVisibleItemCount() with verify.
     */
    @Test
    public void test_getVisibleItemCountVerify() {
        mRadioPresetManagerPresenterImpl.getVisibleItemCount(mContext);
        verify(mIRadioBrowsePmListModel, times(1))
                .getVisibleItemCount(mContext);
    }

    /**
     * @brief method to test getVisibleItemCount() with equals.
     */
    @Test
    public void test_getVisibleItemCountEquals() {
        int visibleItemCount = 4;
        when(mRadioPresetManagerPresenterImpl.getVisibleItemCount(mContext)).thenReturn(visibleItemCount);
        assertEquals(visibleItemCount, mIRadioBrowsePmListModel.getVisibleItemCount(mContext));
    }

    /**
     * @brief method to test getVisibleItemCount() with not null.
     */
    @Test
    public void test_getVisibleItemCountNotNull() {
        int visibleItemCount = 4;
        when(mRadioPresetManagerPresenterImpl.getVisibleItemCount(mContext)).thenReturn(visibleItemCount);
        assertNotNull( mIRadioBrowsePmListModel.getVisibleItemCount(mContext));
    }

    /**
     * @brief Method to test playConfirmationTone() for verifying.
     */
    @Test
    public void test_confirmationToneVerify() {
        mRadioPresetManagerPresenterImpl.playConfirmationTone(MediaConstants.CONST_ZERO);
        verify(mIRadioBrowsePmListModel, atLeastOnce()).playConfirmationTone(MediaConstants
                .CONST_ZERO);
    }

    /**
     * @brief Method to test playConfirmationTone() for valid cases.
     */
    @Test
    public void test_playConfirmationToneNotNull() {
        mRadioPresetManagerPresenterImpl.playConfirmationTone(MediaConstants.CONST_ONE);
        verify(mIRadioBrowsePmListModel,atLeastOnce()).playConfirmationTone(MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test setTouchedPresetItemPosition.
     */
    @Test
    public void test_setTouchedPresetItemPosition() {
        mRadioPresetManagerPresenterImpl.setTouchedPresetItemPosition(MediaConstants.CONST_ONE);
        verify(mIRadioBrowsePmListModel,atLeastOnce()).setTouchedPresetItemPosition(MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test getMarketType.
     */
    @Test
    public void test_getMarketType() {
        mRadioPresetManagerPresenterImpl.getMarketType();
        verify(mIRadioBrowsePmListModel,atLeastOnce()).getMarketType();
    }

    /**
     * @brief Method to test getChannelAvailabilability.
     */
    @Test
    public void test_getChannelAvailabilability() {
        mRadioPresetManagerPresenterImpl.getChannelAvailabilability(2L);
        verify(mIRadioBrowsePmListModel,atLeastOnce()).getChannelAvailabilability(2L);
    }

    /**
     * @brief Method to test isContainSxmChannel.
     */
    @Test
    public void test_isContainSxmChannel() {
        mRadioPresetManagerPresenterImpl.isContainSxmChannel();
        verify(mIRadioBrowsePmListModel,atLeastOnce()).isContainSxmChannel();
    }

    /**
     * @brief Method to test onSeekComplete.
     */
    @Test
    public void test_onSeekComplete() throws Exception {
        PowerMockito.mockStatic(StationInfo.class);
        PowerMockito.whenNew(StationInfo.class).withAnyArguments().thenReturn(mStationInfo);
        mRadioPresetManagerPresenterImpl.onSeekComplete(2, mStationInfo);
    }


    /**
     * @brief Method to test setPresetButtonPressStatus.
     */
    @Test
    public void test_setPresetButtonPressStatus() throws Exception {
        mRadioPresetManagerPresenterImpl.setPresetButtonPressStatus(true);
    }

    /**
     * @brief Method to test getNoDataModalStatus.
     */
    @Test
    public void test_getNoDataModalStatus() throws Exception {
        mRadioPresetManagerPresenterImpl.getNoDataModalStatus();
    }

    /**
     * @brief Method to test getNoDataModalStatus.
     */
    @Test
    public void test_reloadPresetadapter() throws Exception {
        mRadioPresetManagerPresenterImpl.reloadPresetadapter();
    }

    /**
     * @brief Method to test getPresetFallbackStatus.
     */
    @Test
    public void test_getPresetFallbackStatus() throws Exception {
        mRadioPresetManagerPresenterImpl.getPresetFallbackStatus();
    }

    /**
     * @brief Method to test reloadPresetList.
     */
    @Test
    public void test_reloadPresetList() throws Exception {
        mRadioPresetManagerPresenterImpl.reloadPresetList();
    }

    /**
     * @brief Method to test getBlockExplicitPopupStatus.
     */
    @Test
    public void test_getBlockExplicitPopupStatus() throws Exception {
        mRadioPresetManagerPresenterImpl.getBlockExplicitPopupStatus();
    }

    /**
     * @brief Method to test getChannelContent.
     */
    @Test
    public void test_getChannelContent() throws Exception {
        mRadioPresetManagerPresenterImpl.getChannelContent();
    }

    /**
     * @brief Method to test sxmScreenNavigationEvent.
     */
    @Test
    public void test_sxmScreenNavigationEvent() throws Exception {
        mRadioPresetManagerPresenterImpl.sxmScreenNavigationEvent("");
    }

    /**
     * @brief Method to test playConfirmationTone() for invalid cases.
     */
    @Test
    public void test_playConfirmationToneInvalid() {
        mRadioPresetManagerPresenterImpl.playConfirmationTone(MediaConstants.CONST_DEC_FOUR);
        verify(mIRadioBrowsePmListModel,atLeastOnce()).playConfirmationTone(MediaConstants
                .CONST_DEC_FOUR);
    }

    /**
     * @brief Method to test setSelectedSource()
     */
    @Test
    public void test_setSelectedSource() {
        mRadioPresetManagerPresenterImpl.setSelectedSource(MediaConstants.CONST_ONE);
        verify(mIRadioBrowsePmListModel,atLeastOnce()).setSelectedSource(MediaConstants
                .CONST_ONE);
    }

    /**
     * @brief Method to test storeMixedPreset()
     */
    @Test
    public void test_storeMixedPreset() throws Exception {
        PowerMockito.mockStatic(SiriusxmPresetContent.class);
        PowerMockito.whenNew(SiriusxmPresetContent.class).withAnyArguments().thenReturn(mSiriusxmPresetContent);
        mRadioPresetManagerPresenterImpl.storeMixedPreset(MediaConstants.CONST_ONE,mSiriusxmPresetContent);
        verify(mIRadioBrowsePmListModel,atLeastOnce()).storeMixedPreset(MediaConstants
                .CONST_ONE,mSiriusxmPresetContent);
    }

    /**
     * @brief Method to test setStationSelectFromBrowse().
     */
    @Test
    public void test_setStationSelectFromBrowse() {
        mRadioPresetManagerPresenterImpl.setStationSelectFromBrowse(true);
        verify(mIRadioBrowsePmListModel,atLeastOnce()).setStationSelectFromBrowse(true);
    }

    /**
     * @brief Method to test getCurrentSxmChannel().
     */
    @Test
    public void test_getCurrentSxmChannel() {
        mRadioPresetManagerPresenterImpl.getCurrentSxmChannel();
        verify(mIRadioBrowsePmListModel,atLeastOnce()).getCurrentSxmChannel();
    }

    /**
     * @brief Method to test refreshPresetContents().
     */
    @Test
    public void test_refreshPresetContents() {
        mRadioPresetManagerPresenterImpl.refreshPresetContents();
    }

    /**
     * @brief Method to test getLowestIndexPreset() .
     */
    @Test
    public void test_getLowestIndexPreset() {
        mRadioPresetManagerPresenterImpl.getLowestIndexPreset();
        verify(mIRadioBrowsePmListModel,atLeastOnce()).getLowestIndexPreset();
    }

    /**
     * @brief Method to test setLowestIndexPreset() .
     */
    @Test
    public void test_setLowestIndexPreset() {
        mRadioPresetManagerPresenterImpl.setLowestIndexPreset(true);
        verify(mIRadioBrowsePmListModel,atLeastOnce()).setLowestIndexPreset(true);
    }

    /**
     * @brief Method to test setPresetStoredStatus.
     */
    @Test
    public void test_setPresetStoredStatus() {
        mRadioPresetManagerPresenterImpl.setPresetStoredStatus(true);
        verify(mIRadioBrowsePmListModel, atLeastOnce()).setPresetStoredStatus(true);
    }

    /**
     * @brief Method to test getPresetStoredStatus.
     */
    @Test
    public void test_getPresetStoredStatus() {
        mRadioPresetManagerPresenterImpl.getPresetStoredStatus();
        verify(mIRadioBrowsePmListModel, atLeastOnce()).getPresetStoredStatus();
    }
}