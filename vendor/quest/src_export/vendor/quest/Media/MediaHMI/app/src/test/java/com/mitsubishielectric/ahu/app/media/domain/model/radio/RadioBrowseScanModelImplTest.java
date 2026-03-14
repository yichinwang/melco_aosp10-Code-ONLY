/**
 * @file       RadioBrowseScanModelImplTest.java
 * @brief      This file contains test implementation of RadioBrowseScanModelImplTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmRelatedContentModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseScanPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TEN;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INVALID_POSITION;
import static junit.framework.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for RadioBrowseScanModelImpl class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioBrowseScanModelImpl.class
})

public class RadioBrowseScanModelImplTest {

    /**
     * Variable to store mock object of IRadioPlaybackControlPresenter.
     */
    @Mock
    private IRadioBrowseScanPresenter mRadioBrowseScanPresenter;

    /**
     * Variable to store mock object of IRadioServiceInterface.
     */
    @Mock
    IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to store mock object of Handler.
     */
    @Mock
    private Handler mAsyncTaskHandler;

    /**
     * Variable to store object of IRadioBrowseScanPresenter.
     */
    @InjectMocks
    private RadioBrowseScanModelImpl mRadioBrowseScanModelImpl;

    /**
     * Variable to store mock object of Station Info list.
     */
    @Mock
    private List<StationInfo> stationInfoList;

    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store mock object of Station Info.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store mock object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of RadioHmiData.
     */
    @Mock
    private RadioHmiData mRadioHmiData;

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
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(ServiceInterfaceManager.class));
        suppress(methodsDeclaredIn(ServiceInterfaceManager.class));
        suppress(constructor(MediaBaseModelImpl.class));
        suppress(methodsDeclaredIn(MediaBaseModelImpl.class));
        try {
            Field stepExprField = mRadioBrowseScanModelImpl.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioBrowseScanModelImpl, stepExprField, mLogUtility);
            Field stepExprFieldInterface = mRadioBrowseScanModelImpl.getClass().getDeclaredField("mRadioServiceInterface");
            FieldSetter.setField(mRadioBrowseScanModelImpl, stepExprFieldInterface, mRadioServiceInterface);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SCAN_PROGRESS.
     */
    @Test
    public void test_notifyEventScanProgressCase() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_PROGRESS, 0);
        verify(mRadioBrowseScanPresenter,
                times(1)).onNotifyScanProgress(0);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_STATION_CHANGE.
     */
    @Test
    public void test_notifyEventStationChangeCase() {
        setIradioBrowseScanPresenter();
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        Whitebox.setInternalState(spyModel, "mLogUtility", mLogUtility);
        when(spyModel.getRadioHmiData()).thenReturn(mRadioHmiData);
        spyModel.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE, mStationInfo);
        verify(mRadioBrowseScanPresenter,
                times(1)).onCurrentStationChanged(mStationInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SCAN_COMPLETE.
     */
    @Test
    public void test_notifyEventScanProgressComplete() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_COMPLETE, 1);
        verify(mRadioBrowseScanPresenter,
                times(1)).onNotifyScanComplete(1);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE.
     */
    @Test
    public void test_notifyEventScanStationListCompleteCase() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE, 1);
        verify(mRadioBrowseScanPresenter,
                times(1)).onNotifyRequestStationListComplete(1);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST.
     */
    @Test
    public void test_notifyEventScanStationList() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST, stationInfoList);
        verify(mRadioBrowseScanPresenter,
                times(1)).onNotifyRequestStationList(stationInfoList);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_CHANGE_WAVE_BAND.
     */
    @Test
    public void test_notifyEventChangeWaveBandCase() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND, mSourceStateInfo);
        verify(mRadioBrowseScanPresenter,
                times(1)).onWaveBandChanged(mSourceStateInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE_RESULT.
     */
    @Test
    public void test_notifyEventScanStationListComplete() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE_RESULT, 1);
        verify(mRadioBrowseScanPresenter,
                times(1)).onRequestScanStationListComplete(0,1);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_UPDATE_STATION_LIST.
     */
    @Test
    public void test_notifyEventScanStationUpdationList() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST, 1);
        verify(mRadioBrowseScanPresenter,
                times(1)).onUpdateStationList(1);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_CANCEL_STATION_SCAN with invalid value.
     */
    @Test
    public void test_notifyEventCancelStationNull() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CANCEL_STATION_SCAN,
                MediaConstants.ITEM_INVALID);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_CANCEL_STATION_SCAN.
     */
    @Test
    public void test_notifyEventCancelStationScanCase() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CANCEL_STATION_SCAN, 0);
        verify(mRadioBrowseScanPresenter,
                times(1)).onRequestScanStationListCancel();
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUDIO_STATE_CHANGED with invalid value.
     */
    @Test
    public void test_notifyEventAudioStateChangedNull() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED,
                MediaConstants.ITEM_INVALID);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_AUDIO_STATE_CHANGED with state pause.
     */
    @Test
    public void test_notifyEventAudioStateChangedPause() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED, 1);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_DEVICE_CONNECT with null
     */
    @Test
    public void test_notifyEventDeviceConnectNull() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                null);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_DEVICE_CONNECT with USB connected.
     */
    @Test
    public void test_notifyEventDeviceConnectUsb() {
        setIradioBrowseScanPresenter();
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.USB1,
                Constants.ConnectionStatus.CONNECTED, Constants.DeviceType.NONE);
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.USB1);
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        MediaHmiSettingsServiceInterface spyInterafce = new MediaHmiSettingsServiceInterface(mMediaHmiData);
        try {
            Field handlerField = MediaHmiSettingsServiceInterface.class.getDeclaredField("mAsyncTaskHandler");
            FieldSetter.setField(spyInterafce, handlerField, mAsyncTaskHandler);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(spyModel.getMediaHmiSettingsServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprField = RadioBrowseScanModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
            Field handlerField = MediaHmiSettingsServiceInterface.class.getDeclaredField("mAsyncTaskHandler");
            FieldSetter.setField(spyInterafce, handlerField, mAsyncTaskHandler);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, deviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_BIND_STATUS.
     */
    @Test
    public void test_notifyEventDefaultCase() {
        setIradioBrowseScanPresenter();
        mRadioBrowseScanModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS,0 );
    }

    /**
     * @brief Method to test requestGetStationList() with valid params.
     */
    @Test
    public void test_requestGetStationListAm() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprField = RadioBrowseScanModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.requestGetStationList(Constants.SourceType.RADIO_AM, CONST_ZERO, CONST_ZERO,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(spyInterafce, times(1)).
                requestGetStationList(Constants.SourceType.RADIO_AM, CONST_ZERO, CONST_ZERO,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test requestGetStationList() invalid params.
     */
    @Test
    public void test_requestGetListAmInvalid() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        try {
            Field stepExprField = RadioBrowseScanModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.requestGetStationList(INVALID_POSITION, CONST_ZERO, CONST_ZERO,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(spyInterafce, times(1))
                .requestGetStationList(INVALID_POSITION, CONST_ZERO, CONST_ZERO,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test requestGetStationList() with valid params.
     */
    @Test
    public void test_requestGetListFmSortModeZero() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprField = RadioBrowseScanModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ZERO, CONST_ZERO,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(spyInterafce, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ZERO, CONST_ZERO,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test requestGetStationList() with valid params.
     */
    @Test
    public void test_requestGetListFmOrderModeZero() {

        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprField = RadioBrowseScanModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ONE, CONST_ZERO,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(spyInterafce, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ONE, CONST_ZERO,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test requestGetStationList() with valid params.
     */
    @Test
    public void test_requestGetStationListFmSortModeOne() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprField = RadioBrowseScanModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ONE, CONST_ZERO,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(spyInterafce, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ONE, CONST_ZERO,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test requestGetStationList() with valid params.
     */
    @Test
    public void test_requestGetStationListOne() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprField = RadioBrowseScanModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        spyModel.requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ZERO, CONST_ONE,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(spyInterafce, times(1))
                .requestGetStationList(Constants.SourceType.RADIO_FM, CONST_ZERO, CONST_ONE,
                        RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test cancelRequestScanStationList() with return one.
     */
    @Test
    public void test_cancelRequestListOne() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.cancelRequestScanStationList()).thenReturn(1);
        assertEquals(1, spyModel.cancelRequestScanStationList());
    }

    /**
     * @brief Method to test cancelRequestScanStationList() with return zero.
     */
    @Test
    public void test_cancelRequestListZero() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.cancelRequestScanStationList()).thenReturn(0);
        assertEquals(0, spyModel.cancelRequestScanStationList());
    }

    /**
     * @brief Method to test requestScanStationList() with return zero.
     */
    @Test
    public void test_requestScanStationListZero() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY)).thenReturn(0);
        assertEquals(0, spyModel.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY));
    }

    /**
     * @brief Method to test requestScanStationList() with return one.
     */
    @Test
    public void test_requestScanStationListOne() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY)).thenReturn(1);
        assertEquals(1, spyModel.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY));
    }

    /**
     * @brief Method to test test_tuneStation_one() with return one.
     */
    @Test
    public void test_tuneStationOne() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.tuneService(mStationIdInfo)).thenReturn(1);
        assertEquals(1, spyInterafce.tuneService(mStationIdInfo));
    }

    /**
     * @brief Method to test test_tuneStation_zero() with return zero.
     */
    @Test
    public void test_tuneStationZero() {
        RadioBrowseScanModelImpl spyModel = Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.tuneService(mStationIdInfo)).thenReturn(0);
        assertEquals(0, spyModel.tuneService(mStationIdInfo));
    }

    /**
     * @brief Method to test requestRadioMuteState() with return invalid.
     */
    @Test
    public void test_requestRadioMuteStateInvalid() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        when(spyInterafce.requestRadioMuteState()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, spyModel
                .requestRadioMuteState());
    }

    /**
     * @brief Method to test requestRadioMuteState() with return one.
     */
    @Test
    public void test_requestRadioMuteStateOne() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        when(spyInterafce.requestRadioMuteState()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, spyModel
                .requestRadioMuteState());
    }

    /**
     * @brief Method to test requestRadioMuteState() with return zero.
     */
    @Test
    public void test_requestRadioMuteStateZero() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce = mock(RadioHmiServiceInterface.class);
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
        when(spyInterafce.requestRadioMuteState()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, spyModel
                .requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute() is called atleast once..
     */
    @Test
    public void test_changeRadioMuteForVerify() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
    }

    /**
     * @brief Method to test changeRadioMute() with zero.
     */
    @Test
    public void test_changeRadioMuteZero() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
    }

    /**
     * @brief Method to test changeRadioMute() with invalid.
     */
    @Test
    public void test_changeRadioMuteInvalid() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce =
                Mockito.spy(new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface())
                .thenReturn(spyInterafce);
    }

    /**
     * @brief Method to set the private field IradioBrowseScanPresenter
     */
    private void setIradioBrowseScanPresenter(){
        try {
            Field stepExprField = mRadioBrowseScanModelImpl.getClass().getDeclaredField("mIradioBrowseScanPresenter");
            FieldSetter.setField(mRadioBrowseScanModelImpl, stepExprField, mRadioBrowseScanPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test setSelectedSource
     */
    @Test
    public void test_setSelectedSource() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        try {
            Field stepExprField = RadioBrowseScanModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }

        spyModel.setSelectedSource(5);
        verify(spyInterface, atLeastOnce()).setSelectedSource(5);
    }

    /**
     * @brief Method to test getLowestIndexPreset() with true.
     */
    @Test
    public void test_getLowestIndexPresetTrue() {
        boolean presetStatus = true;
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiData spyInterafce = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterafce);
        RadioHmiServiceInterface spyInterface = Mockito.spy(new RadioHmiServiceInterface(
                spyInterafce));
        try {
            Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyInterface, stepExprField, mLogUtility);
            Field stepExprFieldInterface = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
            FieldSetter.setField(spyInterface, stepExprFieldInterface, mRadioServiceInterface);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.setLowestIndexPreset(presetStatus);
        assertTrue(spyInterafce.getLowestIndexPreset());
    }

    /**
     * @brief Method to test setStationSelectFromBrowse
     */
    @Test
    public void test_setStationSelectFromBrowse() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.setStationSelectFromBrowse(true);
    }

    /**
     * @brief Method to test setHighLightedIndeex() is called atleast once.
     */

    @Test
    public void test_setHighlightedIndexForVerify() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiData spyData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprField = RadioBrowseScanModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyModel, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test getPresetList
     */
    @Test
    public void test_getPresetList() {
        RadioBrowseScanModelImpl spyModel =
                Mockito.spy(new RadioBrowseScanModelImpl(mRadioBrowseScanPresenter));
        RadioHmiServiceInterface spyInterafce = Mockito.spy
                (new RadioHmiServiceInterface(mRadioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        RadioHmiData spyInterface = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(spyInterface);
        spyModel.getPresetList();
    }

}