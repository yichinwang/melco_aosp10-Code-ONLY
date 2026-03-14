/**
 * @file      RadioServiceHandlerTest.java
 * @brief     This class contains the Junit test case for RadioServiceHandler.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Bundle;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Any;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Junit Test class for RadioServiceHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        RadioServiceManager.class,
        IRadioServiceCallback.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioServiceHandlerTest {

    /**
     * Constant for keeping Value 10
     */
    public static final int CONST_TEN = 10;

    /**
     * Constant for keeping Value 10
     */
    public static final int CONST_HUNDRED = 100;

    /**
     * Member variable for keeping the instance of RadioServiceHandler
     */
    private RadioServiceHandler mRadioServiceHandler;

    /**
     * Member variable for keeping the instance of RadioServiceManager
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of WeakReference for RadioServiceManager
     */
    @Mock
    private WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Member variable for keeping the instance of Message
     */
    @Mock
    private Message mMessage;

    @Mock
    Bundle epgBundle;
    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store IRadioServiceCallback instance.
     */
    @Mock
    private IRadioServiceCallback mRadioServiceCallback;

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private RemoteCallbackList<IRadioServiceCallback> mCallbackList;

    /**
     * Member variable for keeping the instance of StationIdInfo
     */
    @Mock
    private StationIdInfo serviceId;

    /**
     * @brief Method to set up the handler
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = mock(RadioServiceManager.class);
        mRadioServiceHandler = new RadioServiceHandler(mRadioServiceManager);
        try {
            Field fieldLogUtility = mRadioServiceHandler.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioServiceHandler, fieldLogUtility, mLogUtility);

            Field fieldRadioAudioManager = mRadioServiceHandler.getClass().getDeclaredField("mRadioServiceInstance");
            FieldSetter.setField(mRadioServiceHandler, fieldRadioAudioManager, mRadioServiceInstance);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        when(mRadioServiceInstance.get()).thenReturn(mRadioServiceManager);
        when(mRadioServiceManager.beginBroadcast()).thenReturn(RadioConstants.ONE_VALUE);
        when(mRadioServiceManager.getCallbackList()).thenReturn(mCallbackList);
        when(mCallbackList.getBroadcastItem(RadioConstants.ZERO_VALUE)).thenReturn(mRadioServiceCallback);
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_radioServiceManagerNull() {
        mRadioServiceManager = null;
        mMessage.what = RadioConstants.AIDL_NOTIFY_STATION_CHANGE;
        mRadioServiceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_beginBroadcastZero() {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_STATION_CHANGE;
        when(mRadioServiceInstance.get()).thenReturn(mRadioServiceManager);
        when(mRadioServiceManager.beginBroadcast()).thenReturn(RadioConstants.ZERO_VALUE);
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceManager, times(RadioConstants.ONE_VALUE)).finishBroadcast();
    }

    /**
     * @brief Method to test broadcast count two
     */
    @Test
    public void test_beginBroadcastTwo() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_STATION_CHANGE;
        message.obj = new StationInfo();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE)).onCurrentStationChanged(any(StationInfo.class));
    }

    /**
     * @brief Method to test handlemessage on onWaveBandChanged.
     */
    @Test
    public void test_handleMessageOnWaveBandChanged() throws RemoteException{
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_BAND_CHANGE;
        StationInfo stationInfo = new StationInfo();
        message.obj = stationInfo;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE)).onWaveBandChanged(any(StationInfo.class));
        doThrow(RemoteException.class).when(mRadioServiceCallback).onWaveBandChanged(stationInfo);
        mRadioServiceHandler.handleMessage(message);
        doThrow(IllegalStateException.class).when(mRadioServiceCallback).onWaveBandChanged(stationInfo);
        mRadioServiceHandler.handleMessage(message);
    }

    /**
     * @brief Method to test handlemessage on onCurrentStationChanged.
     */
    @Test
    public void test_handleMessageOnCurrentStationChanged() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_STATION_CHANGE;
        message.obj = new StationInfo();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE)).onCurrentStationChanged(any(StationInfo.class));
    }

    /**
     * @brief Method to test handlemessage on onMetaDataChanged.
     */
    @Test
    public void test_handleMessageOnMetaDataChanged() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_METADATA_CHANGE;
        message.obj = new MetaInfo();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE)).onMetaDataChanged(any(MetaInfo.class));
    }

    /**
     * @brief Method to test handlemessage on onNotifyScanProgress.
     */
    @Test
    public void test_handleMessageOnNotifyScanProgress() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_SCAN_PROGRESS;
        message.obj = CONST_TEN;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE)).onNotifyScanProgress(CONST_TEN);
    }

    /**
     * @brief Method to test handlemessage on onRequestStationListComplete
     */
    @Test
    public void test_messageOnRequestStationListComplete() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_REQUEST_STATION_LIST_STATUS;
        message.obj = CONST_TEN;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE)).onRequestStationListComplete(CONST_TEN);
    }

    /**
     * @brief Method to test handlemessage on onNotifyRequestStationList
     */
    @Test
    public void test_messageOnNotifyRequestStationList() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_REQUEST_STATION_LIST_UPDATE;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = new ArrayList<StationInfo>();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onNotifyRequestStationList(message.arg1, (List<StationInfo>) message.obj);
    }

    /**
     * @brief Method to test handlemessage on default condition.
     */
    @Test
    public void test_handleMessageDefault() {
        Message message =  new Message();
        message.what = CONST_HUNDRED;
        message.obj = CONST_TEN;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceManager, times(RadioConstants.ONE_VALUE)).finishBroadcast();
    }

    /**
     * @brief Method to test handle message on onPresetChanged.
     */
    @Test
    public void test_handleMessageOnPresetChanged() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_PRESET_STATUS;
        message.arg1 = RadioConstants.ZERO_VALUE;
        message.arg2 = RadioConstants.ZERO_VALUE;
        message.obj = new PresetInfo();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onPresetChanged(anyInt(), anyInt(), any(PresetInfo.class));
    }

    /**
     * @brief Method to test handle message on onTuneComplete.
     */
    @Test
    public void test_handleMessageOnTuneComplete() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_TUNE_STATUS;
        message.obj = new StationInfo();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onTuneComplete(any(StationInfo.class));
    }

    /**
     * @brief Method to test handle message on onTuneScanComplete.
     */
    @Test
    public void test_handleMessageOnTuneScanComplete() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_TUNE_SCAN_COMPLETE_STATUS;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = new StationInfo();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onTuneScanComplete(anyInt(), any(StationInfo.class));
    }

    /**
     * @brief Method to test handle message on onTuneScanComplete.
     */
    @Test
    public void test_handleMessageOnTuneScanContinue() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_TUNE_SCAN_CONTINUE_STATUS;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = new StationInfo();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onTuneScanContinue(any(StationInfo.class));
    }

    /**
     * @brief Method to test handlemessage on onSeekComplete.
     */
    @Test
    public void test_onSeekComplete() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_SEEK_STATUS;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = new StationInfo();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onSeekComplete(anyInt(), any(StationInfo.class));

    }

    /**
     * @brief Method to test handlemessage on onRequestScanStationListComplete.
     */
    @Test
    public void test_onRequestScanStationListComplete() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_STATUS;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.arg2 = RadioConstants.ONE_VALUE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onRequestScanStationListComplete(anyInt(),anyInt());

    }

    /**
     * @brief Method to test handlemessage on onUpdateStationList.
     */
    @Test
    public void test_onUpdateStationList() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_STATION_LIST_SIZE;
        message.arg1 =RadioConstants.ONE_VALUE;
        message.obj = RadioConstants.ONE_VALUE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onUpdateStationList(anyInt());

    }

    /**
     * @brief Method to test handlemessage on onRadioActiveChanged.
     */
    @Test
    public void test_onRadioActiveChanged() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_ACTIVE_CHANGED;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = Constants.CONST_TRUE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onRadioActiveChanged(anyBoolean());

    }

    /**
     * @brief Method to test handlemessage on onRequestScanStationListCancel.
     */
    @Test
    public void test_onRequestScanStationListCancel() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_CANCEL_STATION_SCAN;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = new StationInfo();
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onRequestScanStationListCancel();

    }

    /**
     * @brief Method to test handlemessage on onAudioStateChanged.
     */
    @Test
    public void test_onAudioStateChanged() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_AUDIO_STATE_CHANGED;
        message.arg1 =RadioConstants.ONE_VALUE;
        message.obj = RadioConstants.ONE_VALUE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onAudioStateChanged(anyInt());

    }

    /**
     * @brief Method to test handlemessage on onTunerInitialize.
     */
    @Test
    public void test_onTunerInitialize() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_TUNER_INITIALIZE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onTunerInitialize();

    }

    /**
     * @brief Method to test handlemessage on onRadioDisconnected.
     */
    @Test
    public void test_onRadioDisconnected() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_FW_DISCONNECTED;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onRadioDisconnected();

    }

    /**
     * @brief Method to test handlemessage on onRadioPersonalAccountReady.
     */
    @Test
    public void test_onRadioPersonalAccountReady() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onRadioPersonalAccountReady();
    }

    /**
     * @brief Method to test handlemessage on onRadioPersonalAccountReady.
     */
    @Test (expected = NullPointerException.class)
    public void test_onCurrentEpgChanged() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_EPG_LIST_UPDATE;
        mRadioServiceHandler.handleMessage(message);
        List<EpgInfo> epgs  = new ArrayList<>();
        StationIdInfo serviceid = null;
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onCurrentEpgChanged(1,null,epgs);
    }



    /**
     * @brief Method to test handlemessage on oonAFStatusChanged.
     */
    @Test
    public void test_onAFStatusChanged() throws RemoteException {
        Message message = new Message();
        message.what = RadioConstants.AIDL_NOTIFY_AF_STATUS_CHANGE;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = RadioConstants.ONE_VALUE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onAFStatusChanged(anyInt());
    }

    /**
     * @brief Method to test handlemessage on onTimeFormatChanged.
     */
    @Test
    public void test_onTimeFormatChanged() throws RemoteException {
        Message message = new Message();
        message.what = RadioConstants.AIDL_NOTIFY_TIME_FORMAT;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = RadioConstants.ONE_VALUE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onTimeFormatChanged(anyInt());
    }

    /**
     * @brief Method to test handlemessage on onPhoneCallStateChanged.
     */
    @Test
    public void test_onPhoneCallStateChanged() throws RemoteException {
        Message message = new Message();
        message.what = RadioConstants.AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = Constants.CONST_TRUE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .onPhoneCallStateChanged(anyBoolean());
    }

    /**
     * @brief Method to test handlemessage on broadcastAnnouncementChange.
     */
    @Test
    public void test_broadcastAnnouncementChange() {
        Message message = new Message();
        message.what = RadioConstants.AIDL_NOTIFY_ANNOUNCEMENT_CHANGE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceManager, times(RadioConstants.ONE_VALUE)).finishBroadcast();
    }

    /**
     * @brief Method to test handlemessage on notifyKeySensePopupStatus.
     */
    @Test
    public void test_notifyKeySensePopupStatus() throws RemoteException {
        Message message = new Message();
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_KEYSENSE_POPUP_STATUS;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = RadioConstants.ONE_VALUE;
        mRadioServiceHandler.handleMessage(message);
        verify(mRadioServiceCallback, times(RadioConstants.ONE_VALUE))
                .notifyKeySensePopupStatus(anyInt());
    }


    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mRadioServiceHandler = null;
    }
}
