/**
 * @file       RadioBrowseScanPresenterImplTest.java
 * @brief      This file contains test implementation of RadioBrowseScanPresenterImplTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioBrowseScanModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseScanView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioBrowseScanFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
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
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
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
 * @brief Test for RadioBrowseScanPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioBrowseScanPresenterImplTest {

    /**
     * Variable to store mock object of RadioBrowsePresenterImpTest.
     */
    @InjectMocks
    private RadioBrowseScanPresenterImpl mRadioBrowseScanPresenter;

    /**
     * Variable to store mock object of IRadioBrowseScanModel.
     */
    @Mock
    private IRadioBrowseScanModel mRadioBrowseScanModel;

    /**
     * Variable to store mock object of IRadioBrowseScanView.
     */
    @Mock
    private IRadioBrowseScanView mIradioBrowseScanView;

    /**
     * Variable to store mock object of Station info list.
     */
    @Mock
    private List<StationInfo> mStationInfoList;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store object of IRadioBrowseScanModel.
     */
    @Mock
    private IRadioBrowseScanModel mIradioBrowseScanModel;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of RadioBrowseScanFragment.
     */
    @Mock
    private RadioBrowseScanFragment mRadioBrowseScanFragment;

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
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ServiceInterfaceManager.class));
        suppress(methodsDeclaredIn(ServiceInterfaceManager.class));
        suppress(constructor(MediaBaseModelImpl.class));
        suppress(methodsDeclaredIn(MediaBaseModelImpl.class));
        try {
            Field stepExprField = mRadioBrowseScanPresenter.getClass().getDeclaredField("mIradioBrowseScanModel");
            FieldSetter.setField(mRadioBrowseScanPresenter, stepExprField, mIradioBrowseScanModel);
            Field fieldRadioBrowseScanModel = mRadioBrowseScanPresenter.getClass().getDeclaredField("mIradioBrowseScanModel");
            FieldSetter.setField(mRadioBrowseScanPresenter, fieldRadioBrowseScanModel, mRadioBrowseScanModel);
            Field fieldmIradioBrowseScanView = mRadioBrowseScanPresenter.getClass().getDeclaredField("mIradioBrowseScanView");
            FieldSetter.setField(mRadioBrowseScanPresenter, fieldmIradioBrowseScanView, mIradioBrowseScanView);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test scan station list request.
     */
    @Test
    public void test_requestScanStationList() {
        mRadioBrowseScanPresenter.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBrowseScanModel, times(1))
                .requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test scan station list request return zero.
     */
    @Test
    public void test_requestScanStationListZero() {
        when(mRadioBrowseScanModel.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY)).thenReturn(0);
        assertEquals(0, mRadioBrowseScanPresenter
                .requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY));
    }

    /**
     * @brief Method to test scan station list request return one.
     */
    @Test
    public void test_requestScanStationListOne() {
        when(mRadioBrowseScanPresenter.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY)).thenReturn(1);
        assertEquals(1, mRadioBrowseScanPresenter.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY));
    }

    /**
     * @brief Method to test get AM station list when invalid band.
     */
    @Test
    public void test_requestGetStationListInvalidSource() {
        mRadioBrowseScanPresenter.requestGetStationList(INVALID_POSITION, CONST_ZERO, CONST_ZERO,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBrowseScanModel, times(1))
                .requestGetStationList(INVALID_POSITION, CONST_ZERO, CONST_ZERO,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test get AM station list.
     */
    @Test
    public void test_requestGetStationListAm() {
        mRadioBrowseScanPresenter.requestGetStationList(Constants.SourceType.RADIO_AM, CONST_ZERO, CONST_ZERO,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBrowseScanModel, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_AM, CONST_ZERO, CONST_ZERO,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test get FM station list when index is zero.
     */
    @Test
    public void test_requestGetStationListFmIndexZero() {
        mRadioBrowseScanPresenter.requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ZERO, CONST_ZERO,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBrowseScanModel, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ZERO, CONST_ZERO,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test get FM station list if index is one.
     */
    @Test
    public void test_requestGetStationListFmIndexOne() {
        mRadioBrowseScanPresenter.requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ONE, CONST_ZERO,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBrowseScanModel, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ONE, CONST_ZERO,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test get FM station list if index is invalid.
     */
    @Test
    public void test_requestGetStationListFmIndexInvalid() {
        mRadioBrowseScanPresenter.requestGetStationList(Constants.SourceType.RADIO_FM, INVALID_POSITION,
                CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBrowseScanModel, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM,
                        INVALID_POSITION, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test get FM station list if list size is invalid.
     */
    @Test
    public void test_requestGetStationListFmListSizeInvalid() {
        mRadioBrowseScanPresenter.requestGetStationList(Constants.SourceType.RADIO_FM,
                CONST_ZERO, INVALID_POSITION, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBrowseScanModel, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM,
                        CONST_ZERO, INVALID_POSITION, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test get FM station list if list size is 1.
     */
    @Test
    public void test_requestGetStationListFmListSizeOne() {
        mRadioBrowseScanPresenter.requestGetStationList(Constants.SourceType.RADIO_FM,
                CONST_ZERO, CONST_ONE, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBrowseScanModel, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM,
                        CONST_ZERO, CONST_ONE, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test get FM station list if listSize is zero.
     */
    @Test
    public void test_requestGetStationFmListSizeZero() {
        mRadioBrowseScanPresenter.requestGetStationList(Constants.SourceType.RADIO_FM,
                CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBrowseScanModel, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM,
                        CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test scan list request cancel.
     */
    @Test
    public void test_cancelRequestScanStationList() {
        mRadioBrowseScanPresenter.cancelRequestScanStationList();
        verify(mRadioBrowseScanModel, times(1))
                .cancelRequestScanStationList();
    }

    /**
     * @brief Method to test scan list request cancel return one.
     */
    @Test
    public void test_cancelRequestScanStationListOne() {
        when(mRadioBrowseScanModel.cancelRequestScanStationList()).thenReturn(1);
        assertEquals(1, mRadioBrowseScanPresenter.cancelRequestScanStationList());
    }

    /**
     * @brief Method to test scan list request cancel return zero.
     */
    @Test
    public void test_cancelRequestScanStationListZero() {
        when(mRadioBrowseScanModel.cancelRequestScanStationList()).thenReturn(0);
        assertEquals(0, mRadioBrowseScanPresenter.cancelRequestScanStationList());
    }

    /**
     * @brief Method to test scan complete status notification.
     */
    @Test
    public void test_onNotifyScanComplete() {
        mRadioBrowseScanPresenter.onNotifyScanComplete(CONST_ZERO);
        verify(mIradioBrowseScanView, times(1))
                .onNotifyScanComplete(CONST_ZERO);
    }

    /**
     * @brief Method to test request station list notification.
     */
    @Test
    public void test_onNotifyRequestStationList() {
        mRadioBrowseScanPresenter.onNotifyRequestStationList(mStationInfoList);
        verify(mIradioBrowseScanView, times(1))
                .onNotifyRequestStationList(mStationInfoList);
    }

    /**
     * @brief Method to test scan progress.
     */
    @Test
    public void test_onNotifyScanProgress() {
        mRadioBrowseScanPresenter.onNotifyScanProgress(CONST_ZERO);
        verify(mIradioBrowseScanView, times(1))
                .onNotifyScanProgress(CONST_ZERO);
    }

    /**
     * @brief Method to test request station list complete status.
     */
    @Test
    public void test_onNotifyRequestStationListComplete() {
        mRadioBrowseScanPresenter.onNotifyRequestStationListComplete(CONST_ZERO);
        verify(mIradioBrowseScanView, times(1))
                .onNotifyRequestStationListComplete(CONST_ZERO);
    }

    /**
     * @brief method to test tunePreset() with return zero case.
     */
    @Test
    public void test_tunePresetReturnZero() {
        when(mRadioBrowseScanModel
                .tuneService(mStationIdInfo))
                .thenReturn(0);
        assertEquals(0, mRadioBrowseScanPresenter
                .tuneService(mStationIdInfo));
    }

    /**
     * @brief method to test tunePreset() with return one case.
     */
    @Test
    public void test_tunePresetReturnOne() {
        when(mRadioBrowseScanModel
                .tuneService(mStationIdInfo))
                .thenReturn(1);
        assertEquals(1, mRadioBrowseScanPresenter
                .tuneService(mStationIdInfo));
    }

    /**
     * @brief method to test onCurrentStationChanged().
     */
    @Test
    public void test_onCurrentStationChanged() {
        mRadioBrowseScanPresenter.onCurrentStationChanged(mStationInfo);
        verify(mIradioBrowseScanView, atLeastOnce()).onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief method to test onCurrentStationChanged().
     */
    @Test
    public void test_onWaveBandChanged() {
        mRadioBrowseScanPresenter.onWaveBandChanged(mSourceStateInfo);
        verify(mIradioBrowseScanView, atLeastOnce()).onWaveBandChanged(mSourceStateInfo);
    }

    /**
     * @brief Method to test changeRadioMute() for verify.
     */
    @Test
    public void test_changeRadioMuteVerify() {
        mRadioBrowseScanPresenter.changeRadioMute(INVALID_POSITION);
        verify(mRadioBrowseScanModel, atLeastOnce()).changeRadioMute(INVALID_POSITION);
    }

    /**
     * @brief Method to test changeRadioMute() with one.
     */
    @Test
    public void test_changeRadioMuteOne() {
        mRadioBrowseScanPresenter.changeRadioMute(CONST_TWO);
        when(mRadioBrowseScanPresenter.requestRadioMuteState()).thenReturn(CONST_TWO);
        assertEquals(CONST_TWO, mRadioBrowseScanModel.requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute() with zero.
     */
    @Test
    public void test_changeRadioMuteZero() {
        mRadioBrowseScanPresenter.changeRadioMute(CONST_ZERO);
        when(mRadioBrowseScanPresenter.requestRadioMuteState()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mRadioBrowseScanModel.requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute() with invalid.
     */
    @Test
    public void test_changeRadioMuteInvalid() {
        mRadioBrowseScanPresenter.changeRadioMute(INVALID_POSITION);
        when(mRadioBrowseScanPresenter.requestRadioMuteState()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mRadioBrowseScanModel.requestRadioMuteState());
    }

    /**
     * @brief method to test requestRadioMuteState return with one.
     */
    @Test
    public void test_requestRadioMuteStateOne() {
        when(mRadioBrowseScanModel.requestRadioMuteState()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioBrowseScanPresenter.requestRadioMuteState());
    }

    /**
     * @brief method to test requestRadioMuteState for verify.
     */
    @Test
    public void test_requestRadioMuteStateVerify() {
        mRadioBrowseScanPresenter.requestRadioMuteState();
        verify(mRadioBrowseScanModel, atLeastOnce()).requestRadioMuteState();
    }

    /**
     * @brief method to test requestRadioMuteState return with invalid.
     */
    @Test
    public void test_requestRadioMuteStateInvalid() {
        when(mRadioBrowseScanModel.requestRadioMuteState()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mRadioBrowseScanPresenter.requestRadioMuteState());
    }

    /**
     * @brief method to test requestRadioMuteState return with zero.
     */
    @Test
    public void test_requestRadioMuteStateZero() {
        when(mRadioBrowseScanModel.requestRadioMuteState()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mRadioBrowseScanPresenter.requestRadioMuteState());
    }

    /**
     * @brief Method to test onRequestScanStationListCancel.
     */
    @Test
    public void test_onRequestScanStationListCancel() throws Exception {
        mRadioBrowseScanPresenter.onRequestScanStationListCancel();
        verify(mIradioBrowseScanView, atLeastOnce())
                .onRequestScanStationListCancel();
    }

    /**
     * @brief Method to test setSelectedSource.
     */
    @Test
    public void test_setSelectedSource() throws Exception {
        mRadioBrowseScanPresenter.setSelectedSource(CONST_ONE);
    }

    /**
     * @brief Method to test getPresetList.
     */
    @Test
    public void test_getPresetList() throws Exception {
        mRadioBrowseScanPresenter.getPresetList();
        assertNotNull(mIradioBrowseScanModel.getPresetList());
    }

    /**
     * @brief Method to test setHighlightedIndex.
     */
    @Test
    public void test_setHighlightedIndex() throws Exception {
        mRadioBrowseScanPresenter.setHighlightedIndex(CONST_ONE);
    }

    /**
     * @brief Method to test onUpdateStationList.
     */
    @Test
    public void test_onUpdateStationList() throws Exception {
        mRadioBrowseScanPresenter.onUpdateStationList(CONST_ONE);
        verify(mIradioBrowseScanView, atLeastOnce())
                .onUpdateStationList(CONST_ONE);
    }

    /**
     * @brief Method to test onRequestScanStationListComplete.
     */
    @Test
    public void test_onRequestScanStationListComplete() throws Exception {
        mRadioBrowseScanPresenter.onRequestScanStationListComplete(CONST_ONE, CONST_TWO);
        verify(mIradioBrowseScanView, atLeastOnce())
                .onRequestScanStationListComplete(CONST_ONE, CONST_TWO);
    }

    /**
     * @brief Method to test setStationSelectFromBrowse.
     */
    @Test
    public void test_setStationSelectFromBrowse() throws Exception {
        mRadioBrowseScanPresenter.setStationSelectFromBrowse(true);
        verify(mRadioBrowseScanModel, atLeastOnce())
                .setStationSelectFromBrowse(true);
    }

    /**
     * @brief Method to test setLowestIndexPreset.
     */
    @Test
    public void test_setLowestIndexPreset() throws Exception {
        mRadioBrowseScanPresenter.setLowestIndexPreset(true);
        verify(mRadioBrowseScanModel, atLeastOnce())
                .setLowestIndexPreset(true);
    }
    /**
     * @brief Method to  test clearFilteredStationList() with next.
     */
    @Test
    public void test_clearFilteredStationList() {
        mRadioBrowseScanPresenter.
                clearFilteredStationList(1003);
        when(mRadioBrowseScanPresenter.
                clearFilteredStationList(1003)).thenReturn(CONST_ZERO);

        Assert.assertEquals(mRadioBrowseScanPresenter.
                clearFilteredStationList(1003),CONST_ZERO);
    }




}