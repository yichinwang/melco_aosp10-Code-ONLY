/**
 * @file      RadioDeviceInfoDiagEngModeHandlerTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioDeviceInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Junit Test class for RadioDeviceInfoDiagEngModeHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        RadioDeviceInfoDiagEngModeHandler.class,
        LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioDeviceInfoDiagEngModeHandlerTest {

    /**
     * Constant value to denote filed argument.
     */
    public static final int CONST_ARG_1 = 1;

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of  WeakReference<RadioServiceManager>.
     */
    @Mock
    WeakReference<RadioServiceManager> mWeakRadioServiceManager;

    /**
     * Member variable for keeping the instance of RadioDeviceInfoDiagEngModeHandler.
     */
    private RadioDeviceInfoDiagEngModeHandler mRadioDeviceInfoDiagEngModeHandler;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store IRadioServiceCallback instance.
     */
    @Mock
    private IRadioDeviceInfoCallback mRadioDeviceInfoCallback;

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private RemoteCallbackList<IRadioDeviceInfoCallback> mRadioDeviceInfoCallbackList;

    /**
     * @brief Method to set up the handler
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = mock(RadioServiceManager.class);
        mRadioDeviceInfoDiagEngModeHandler = new RadioDeviceInfoDiagEngModeHandler(mRadioServiceManager);
        try {
            Field fieldRadioAudioManager = mRadioDeviceInfoDiagEngModeHandler.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioDeviceInfoDiagEngModeHandler, fieldRadioAudioManager, mWeakRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        Mockito.when(mWeakRadioServiceManager.get()).thenReturn(mRadioServiceManager);
        Mockito.when(mRadioServiceManager.beginDiagEngDeviceInfoBroadcast()).thenReturn(5);
        Mockito.when(mRadioServiceManager.getRadioDeviceInfoList()).thenReturn(mRadioDeviceInfoCallbackList);
        Mockito.when(mRadioDeviceInfoCallbackList.getBroadcastItem(anyInt())).thenReturn(mRadioDeviceInfoCallback);
    }

    /**
     * @brief Method to test switchCases
     */
    @Test
    public void test_switchCases() throws RemoteException {
        List<DiagAmSignalQuality> diagAmSignalQualities = new ArrayList<>();
        DiagAmSignalQuality diagAmSignalQuality = new DiagAmSignalQuality();
        diagAmSignalQuality.setAdjacent(125);
        diagAmSignalQuality.setCoChannel(1);
        diagAmSignalQuality.setFeadbackAgc(555);
        diagAmSignalQuality.setIfKHz(1002);
        diagAmSignalQuality.setLevel(75);
        diagAmSignalQualities.add(diagAmSignalQuality);
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_SIGNAL_QUALITY_AM;
        mMessage.obj= diagAmSignalQualities;
        mMessage.arg1=2;
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioDeviceInfoCallback, atLeastOnce()).onSignalQualityAm(2, diagAmSignalQualities);
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_radioServiceManagerNull() {
        Mockito.when(mWeakRadioServiceManager.get()).thenReturn(null);
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_SIGNAL_QUALITY_AM;
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, never()).finishDiagEngDeviceInfoBroadcast();
    }

    /**
     * @brief Method to test broadcast count zero
     */
    @Test
    public void test_beginBroadcastZero() {
        Mockito.when(mRadioServiceManager.beginDiagEngDeviceInfoBroadcast()).thenReturn(0);
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_SIGNAL_QUALITY_AM;
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishDiagEngDeviceInfoBroadcast();
    }

    /**
     * @brief Method to test handle message on onCurrentStation.
     */
    @Test
    public void test_handleMessageOnCurrentStation() throws RemoteException {
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_CURRENT_STATION;
        mMessage.arg1 = 1;
        mMessage.obj = new StationInfoForDiag();
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioDeviceInfoCallback, atLeastOnce()).onCurrentStation(anyInt(), any(StationInfoForDiag.class));
        doThrow(RemoteException.class).when(mRadioDeviceInfoCallback).onCurrentStation(mMessage.arg1, (StationInfoForDiag) mMessage.obj);
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        doThrow(IllegalStateException.class).when(mRadioDeviceInfoCallback).onCurrentStation(mMessage.arg1, (StationInfoForDiag) mMessage.obj);
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handle message on onAntennaStatus.
     */
    @Test
    public void test_handleMessageOnAntennaStatus() throws RemoteException {
        List<DiagAntennaStatus> diagAntennaStatusList = new ArrayList<>();
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_ANTENNA_STATUS;
        mMessage.arg1 = 1;
        mMessage.obj = diagAntennaStatusList;
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioDeviceInfoCallback, atLeastOnce()).onAntennaStatus(1, diagAntennaStatusList);
    }
    

    /**
     * @brief Method to test handle message on onSignalQualityFm.
     */
    @Test
    public void test_handleMessageOnSignalQualityFm() throws RemoteException {
        List<DiagFmSignalQuality> signalQualityList = new ArrayList<>();
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_SIGNAL_QUALITY_FM;
        mMessage.arg1 = 1;
        mMessage.obj = signalQualityList;
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioDeviceInfoCallback, atLeastOnce()).onSignalQualityFm(1, signalQualityList);
    }


    /**
     * @brief Method to test handle message on onRadioHistoricalData.
     */
    @Test
    public void test_handleMessageOnRadioHistoricalData() throws RemoteException {
        List<DiagHistoricalData> diagHistoricalDataList = new ArrayList<>();
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_HISTORICAL_DATA;
        mMessage.arg1 = 1;
        mMessage.obj = diagHistoricalDataList;
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioDeviceInfoCallback, atLeastOnce()).onRadioHistoricalData(1, diagHistoricalDataList);
    }

    /**
     * @brief Method to test handle message on onRadioHistoricalData.
     */
    @Test
    public void test_handleDefault() {
        Message mMessage = new Message();
        mMessage.what = 0;
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioServiceManager, atLeastOnce()).finishDiagEngDeviceInfoBroadcast();
    }

    /**
     * @brief Method to test handle message on DAB sigal quality .
     */
    @Test
    public void test_DabSignalQuality() throws RemoteException {
        List<DiagDabSignalQuality> diagDabSignalQualities = new ArrayList<>();
        Message mMessage = new Message();
        mMessage.what = RadioConstants.EngModeAidlNotification.NOTIFY_SIGNAL_QUALITY_DAB;
        mMessage.arg1 = CONST_ARG_1;
        mMessage.obj = diagDabSignalQualities;
        mRadioDeviceInfoDiagEngModeHandler.handleMessage(mMessage);
        verify(mRadioDeviceInfoCallback, atLeastOnce()).onSignalQualityDab(CONST_ARG_1,diagDabSignalQualities);
    }
}

