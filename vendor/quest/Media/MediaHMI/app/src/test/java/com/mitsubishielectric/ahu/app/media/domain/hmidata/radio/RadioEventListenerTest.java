/**
 * @file        RadioEventListenerTest.java
 * @brief       This file contains test implementation of RadioEventListener class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jasla MP
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import android.os.Bundle;
import android.os.Message;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertEquals;

/**
 * @brief Test for RadioEventListener class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioEventListener.class,
        RadioHmiServiceInterface.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioEventListenerTest {

    /**
     * Variable to store mock object of RadioEventListener.
     */
    @InjectMocks
    private RadioEventListener mRadioEventListener;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store mock object of ServiceEventHandler.
     */
    @Mock
    private ServiceEventHandler mServiceEventHandler;

    /**
     * Variable to store mock object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of MetaInfo.
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Variable to store mock object of PresetInfo.
     */
    @Mock
    private PresetInfo mPresetInfo;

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
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getRadioServiceListener().
     */
    @Test
    public void test_getRadioServiceListener() {
        assertEquals(mRadioEventListener, mRadioEventListener.getRadioServiceListener());
    }

    /**
     * @brief Method to test onWaveBandChanged().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onWaveBandChanged() throws Exception {
        mRadioEventListener.onWaveBandChanged(mStationInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND,
                mSourceStateInfo);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onWaveBandChanged() when null.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onWaveBandChangedNull() throws Exception {
        mRadioEventListener.onWaveBandChanged(null);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND,
                null);
        Mockito.verify(mServiceEventHandler,Mockito.never()).sendMessage(msg);
    }

    /**
     * @brief Method to test onCurrentStationChanged().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onCurrentStationChanged() throws Exception {
        mRadioEventListener.onCurrentStationChanged(mStationInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE, mStationInfo);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onMetaDataChanged().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onMetaDataChanged() throws Exception {
        mRadioEventListener.onMetaDataChanged(mMetaInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA, mMetaInfo);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onTuneComplete().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onTuneComplete() throws Exception {
        mRadioEventListener.onTuneComplete(mStationInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE, mStationInfo);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onTuneScanComplete() when success.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onTuneScanCompleteSuccess() throws Exception {
        int result = 1;
        mRadioEventListener.onTuneScanComplete(result,mStationInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_COMPLETE, result);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onTuneScanComplete() when failed.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onTuneScanCompleteFailure() throws Exception {
        int result = 0;
        mRadioEventListener.onTuneScanComplete(result,mStationInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_COMPLETE, result);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onTuneScanComplete() when invalid.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onTuneScanCompleteInvalid() throws Exception {
        int result = -1;
        mRadioEventListener.onTuneScanComplete(result,mStationInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_COMPLETE, result);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onTuneScanComplete() when null.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onTuneScanCompleteNull() throws Exception {
        int result = 1;
        mRadioEventListener.onTuneScanComplete(result,null);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_COMPLETE, result);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onTuneScanContinue().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onTuneScanContinue() throws Exception {
        mRadioEventListener.onTuneScanContinue(mStationInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE, mStationInfo);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onNotifyScanProgress().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onNotifyScanProgress() throws Exception {
        int progress = 1;
        mRadioEventListener.onNotifyScanProgress(progress);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_PROGRESS, progress);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onRequestStationListComplete() when success.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onRequestStationListCompleteSuccess() throws Exception {
        int result = 0;
        mRadioEventListener.onRequestStationListComplete(result);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE, result);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onRequestStationListComplete() when failed.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onRequestStationListCompleteFailed() throws Exception {
        int result = 1;
        mRadioEventListener.onRequestStationListComplete(result);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE, result);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onRequestStationListComplete() when invalid.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onRequestStationListCompleteInvalid() throws Exception {
        int result = -1;
        mRadioEventListener.onRequestStationListComplete(result);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE, result);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onPresetChanged() for add.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onPresetChangedAddPreset() throws Exception {
        int band = 1;
        int index = 0;
        mRadioEventListener.onPresetChanged(band, index, mPresetInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE, index);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onPresetChanged() for delete.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onPresetChangedDeletePreset() throws Exception {
        int band = 1;
        int index = 1;
        mRadioEventListener.onPresetChanged(band, index, mPresetInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE, index);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onPresetChanged() when invalid.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onPresetChangedInvalid() throws Exception {
        int band = 1;
        int index = -1;
        mRadioEventListener.onPresetChanged(band, index, mPresetInfo);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE, index);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onNotifyRequestStationList().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onNotifyRequestStationList() throws Exception {
        int startIndex = 1;
        int lastIndex = 10;
        List<StationInfo> stationList = new ArrayList<>();
        mRadioEventListener.onNotifyRequestStationList(startIndex, stationList);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE, stationList);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onTunerInitialize().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onTunerInitialize() throws Exception {
        mRadioEventListener.onTunerInitialize();
    }

    /**
     * @brief Method to test onUpdateStationList().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onUpdateStationList() throws Exception {
        int listSize=1;
        mRadioEventListener.onUpdateStationList(listSize);
    }

    /**
     * @brief Method to test onSeekComplete().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onSeekComplete() throws Exception {
        int result = 1;
        mRadioEventListener.onSeekComplete(result, mStationInfo);
    }

    /**
     * @brief Method to test onFailedServiceFollowing().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onFailedServiceFollowing() throws Exception {
        mRadioEventListener.onFailedServiceFollowing();
    }

    /**
     * @brief Method to test onRequestScanStationListComplete().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onRequestScanStationListComplete() throws Exception {
        int result = 1;
        int listSize = 1;
        mRadioEventListener.onRequestScanStationListComplete(result,listSize);
    }

    /**
     * @brief Method to test onUpdateStationListItem().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onUpdateStationListItem() throws Exception {
        int index = 1;
        mRadioEventListener.onUpdateStationListItem(index, mStationInfo);
    }

    /**
     * @brief Method to test onRequestScanStationListCancel().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onRequestScanStationListCancel() throws Exception {
        mRadioEventListener.onRequestScanStationListCancel();
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CANCEL_STATION_SCAN);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onRequestScanStationListCancel().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onRadioActiveChanged() throws Exception {
        mRadioEventListener.onRadioActiveChanged(true);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CANCEL_STATION_SCAN);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onRequestScanStationListCancel().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onAudioStateChanged() throws Exception {
        mRadioEventListener.onAudioStateChanged(1);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CANCEL_STATION_SCAN);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onCurrentEpgChanged().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onCurrentEpgChanged() throws Exception {
        StationIdInfo serviceId = PowerMockito.mock(StationIdInfo.class);
        List<EpgInfo> epgList = new ArrayList<>();
        EpgInfo epgInfo = PowerMockito.mock(EpgInfo.class);
        epgList.add(epgInfo);
        Bundle bundle = new Bundle();
        bundle.putInt(MediaConstants.BUNDLE_EPG_REASON, RadioConstants.EpgReason
                .EPG_UPDATE_REASON_CURRENT_STATION);
        bundle.putParcelable(MediaConstants.BUNDLE_SERVICE_ID, serviceId);
        bundle.putParcelableArrayList(RadioConstants.BUNDLE_EPG_LIST,
                (ArrayList<? extends Parcelable>) epgList);
        mRadioEventListener.onCurrentEpgChanged(RadioConstants.EpgReason
                .EPG_UPDATE_REASON_CURRENT_STATION, serviceId, epgList);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_EPG_LIST_UPDATE, bundle);
        Mockito.verify(mServiceEventHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onTimeFormatChanged().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onTimeFormatChanged() throws Exception {
        mRadioEventListener.onTimeFormatChanged(1);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TIME_FORMAT_CHANGE,RadioConstants.ONE_VALUE);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onAFStatusChanged().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onAFStatusChanged() throws Exception {
        mRadioEventListener.onAFStatusChanged(RadioConstants.ONE_VALUE);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_AF_STATUS_CHANGED,RadioConstants.ONE_VALUE);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onRadioPersonalAccountReady().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onRadioPersonalAccountReady() throws Exception {
        mRadioEventListener.onRadioPersonalAccountReady();
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onPhoneCallStateChanged().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onPhoneCallStateChanged() throws Exception {
        mRadioEventListener.onPhoneCallStateChanged(Boolean.TRUE);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE,Boolean.TRUE);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test onRadioDisconnected().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_onRadioDisconnected() throws Exception {
        mRadioEventListener.onRadioDisconnected();
    }

    /**
     * @brief Method to test notifyKeySensePopupStatus().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_notifyKeySensePopupStatus() throws Exception {
        mRadioEventListener.notifyKeySensePopupStatus(RadioConstants.ONE_VALUE);
        Message msg=mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_KEYSENSE_POPUP,RadioConstants.ONE_VALUE);
        Mockito.verify(mServiceEventHandler,Mockito.atLeastOnce()).sendMessage(msg);
    }

}
