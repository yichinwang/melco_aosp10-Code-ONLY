/**
 * @file      RadioDiagEngModeNotificationsTest.java
 * @brief     This class contains the Junit test case for RadioDiagEngModeNotifications
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Junit Test class for RadioDiagEngModeNotifications.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioDiagEngModeNotifications.class,
        LogUtility.class,
})
public class RadioDiagEngModeNotificationsTest {

    /**
     * Member variable for keeping the instance of RadioDiagEngModeNotifications
     */
    private RadioDiagEngModeNotifications radioDiagEngModeNotifications;

    /**
     * Member variable for keeping the instance of int
     */
    private int  CONSTANT_TWO = 2 ;

    /**
     * Member variable for keeping the instance of int
     */
    private int  CONSTANT_FIVE = 5 ;

    /**
     * Member variable for keeping the instances of diag/engineering mode handler.
     */
    @Mock
    private Handler mRadioDeviceInfoHandler;

    @Mock
    private Handler mRadioConnectionInfoHandler;

    /**
     * Member variable for keeping the instances of diag/engineering mode RadioDeviceInfo handler.
     */
    private Handler mRadioHardwareInspectionHandler;


    /**
     * Member variable for keeping the instance of StationInfoForDiag
     */
    @Mock
    private StationInfoForDiag mStationInfoForDiag;

    /**
     * Member variable for keeping the instance of Handler
     */
    @Mock
    private Handler mHandler;

    /**
     * Member variable for keeping the instance of StationInfo
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of DiagFmSignalQuality
     */
    @Mock
    private DiagFmSignalQuality mFmSignalQuality;

    /**
     * Member variable for keeping the instance of DiagAmSignalQuality
     */
    @Mock
    private DiagAmSignalQuality mAmSignalQuality;

    @Mock
    private DiagDabSignalQuality mDiagDabsignalQuality;

    /**
     * Member variable for keeping the instance of DiagAntennaStatus
     */
    @Mock
    private DiagAntennaStatus mDiagAntennaStatus;

    /**
     * Member variable for keeping the instance of TunerUseStatus
     */
    @Mock
    private TunerUseStatus mTunerUseStatus;

    @Mock
    private String mString;

    /**
     * Member variable for keeping the instance of DiagHistoricalData
     */
    @Mock
    private DiagHistoricalData mDiagHistoricalData;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup(){
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        radioDiagEngModeNotifications = new RadioDiagEngModeNotifications(mHandler);
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test onModeStart success.
     */
    @Test
    public void test_onModeStartSuccess() {
        radioDiagEngModeNotifications.onModeStart(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
    }

    /**
     * @brief Method to test onModeStart null.
     */
    @Test
    public void test_onModeStartNull() {
        setDiagEngModeHandlerNull();
        radioDiagEngModeNotifications.onModeStart(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
    }

    /**
     * @brief Method to test onModeStart fail.
     */
    @Test
    public void test_onModeStartFail() {
        radioDiagEngModeNotifications.onModeStart(RadioConstants.TunerResult.TUNER_RESULT_FAILED);
    }

    /**
     * @brief Method to test onModeEnd success.
     */
    @Test
    public void test_onModeEndSuccess() {
        radioDiagEngModeNotifications.onModeEnd(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
    }

    /**
     * @brief Method to test onModeEnd else.
     */
    @Test
    public void test_onModeEndNull() {
        setDiagEngModeHandlerNull();
        radioDiagEngModeNotifications.onModeEnd(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
    }

    /**
     * @brief Method to test onModeEnd fail.
     */
    @Test
    public void test_onModeEndFail() {
        radioDiagEngModeNotifications.onModeEnd(RadioConstants.TunerResult.TUNER_RESULT_FAILED);
    }

    /**
     * @brief Method to test onSignalQualityFm success.
     */
    @Test
    public void test_onSignalQualityFmSuccess() {
        setRadioDeviceInfoHandler();
        List<DiagFmSignalQuality> signalQualityList = new ArrayList<>();
        signalQualityList.add(mFmSignalQuality);
        radioDiagEngModeNotifications.onSignalQualityFm(signalQualityList,1);
    }

    /**
     * @brief Method to test onSignalQualityFm handler null.
     */
    @Test
    public void test_onSignalQualityFmHandlerNull() {
        setRadioDeviceInfoHandlerToNull();
        List<DiagFmSignalQuality> signalQualityList = new ArrayList<>();
        signalQualityList.add(mFmSignalQuality);
        radioDiagEngModeNotifications.onSignalQualityFm(signalQualityList, 1);
    }

    /**
     * @brief Method to test onSignalQualityFm null.
     */
    @Test
    public void test_onSignalQualityFmNull() {
        radioDiagEngModeNotifications.onSignalQualityFm(null,1);
    }

    /**
     * @brief Method to test onSignalQualityAm success.
     */
    @Test
    public void test_onSignalQualityAmSuccess() {
        setRadioDeviceInfoHandler();
        List<DiagAmSignalQuality> signalQualityList = new ArrayList<>();
        signalQualityList.add(mAmSignalQuality);
        radioDiagEngModeNotifications.onSignalQualityAm(signalQualityList, 1);
    }

    /**
     * @brief Method to test onSignalQualityAm else.
     */
    @Test
    public void test_onSignalQualityAmHandlerNull() {
        setRadioDeviceInfoHandlerToNull();
        List<DiagAmSignalQuality> signalQualityList = new ArrayList<>();
        signalQualityList.add(mAmSignalQuality);
        radioDiagEngModeNotifications.onSignalQualityAm(signalQualityList, 1);
    }

    /**
     * @brief Method to test onSignalQualityAm null.
     */
    @Test
    public void test_onSignalQualityAmNull() {
        radioDiagEngModeNotifications.onSignalQualityAm(null, RadioConstants.ONE_VALUE);
    }



    /**
     * @brief Method to test onSignalQualityDab success.
     */
    @Test
    public void test_onSignalQualityDabSuccess() {
        setRadioDeviceInfoHandler();
        List<DiagDabSignalQuality> signalQualityList = new ArrayList<>();
        signalQualityList.add(mDiagDabsignalQuality);
        radioDiagEngModeNotifications.onSignalQualityDab(signalQualityList,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onSignalQualityDab else.
     */
    @Test
    public void test_onSignalQualityDabHandlerNull() {
        setRadioDeviceInfoHandlerToNull();
        List<DiagDabSignalQuality> signalQualityList = new ArrayList<>();
        signalQualityList.add(mDiagDabsignalQuality);
        radioDiagEngModeNotifications.onSignalQualityDab(signalQualityList,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onSignalQualityDab null.
     */
    @Test
    public void test_onSignalQualityDabNull() {
        radioDiagEngModeNotifications.onSignalQualityDab(null,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onCurrentStation success.
     */
    @Test
    public void test_onCurrentStationSuccess() {
        setRadioDeviceInfoHandler();
        radioDiagEngModeNotifications.onCurrentStation(mStationInfoForDiag,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onCurrentStation else.
     */
    @Test
    public void test_onCurrentStationWithHandlerNull() {
        setRadioDeviceInfoHandlerToNull();
        radioDiagEngModeNotifications.onCurrentStation(mStationInfoForDiag,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onCurrentStation null.
     */
    @Test
    public void test_onCurrentStationNull() {
        radioDiagEngModeNotifications.onCurrentStation(null,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onRadioHistoricalData success.
     */
    @Test
    public void test_onRadioHistoricalDataSuccess() {
        setRadioDeviceInfoHandler();
        List<DiagHistoricalData> historicalData = new ArrayList<>();
        historicalData.add(mDiagHistoricalData);
        radioDiagEngModeNotifications.onRadioHistoricalData(historicalData,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onRadioHistoricalData else.
     */
    @Test
    public void test_onRadioHistoricalDataElse() {
        setRadioDeviceInfoHandlerToNull();
        List<DiagHistoricalData> historicalData = new ArrayList<>();
        historicalData.add(mDiagHistoricalData);
        radioDiagEngModeNotifications.onRadioHistoricalData(historicalData,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onRadioHistoricalData null.
     */
    @Test
    public void test_onRadioHistoricalDataNull() {
        radioDiagEngModeNotifications.onRadioHistoricalData(null,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onAntennaStatus success.
     */
    @Test
    public void test_onAntennaStatusSuccess() {
        setRadioDeviceInfoHandler();
        List<DiagAntennaStatus> signalQualityList = new ArrayList<>();
        signalQualityList.add(mDiagAntennaStatus);
        radioDiagEngModeNotifications.onAntennaStatus(signalQualityList,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onAntennaStatus else.
     */
    @Test
    public void test_onAntennaStatusHandlerNull() {
        setRadioDeviceInfoHandlerToNull();
        List<DiagAntennaStatus> signalQualityList = new ArrayList<>();
        signalQualityList.add(mDiagAntennaStatus);
        radioDiagEngModeNotifications.onAntennaStatus(signalQualityList,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onAntennaStatus null.
     */
    @Test
    public void test_onAntennaStatusNull() {
        radioDiagEngModeNotifications.onSignalQualityFm(null,  RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test onDiagRequestResult success for tune frequency.
     */
    @Test
    public void test_onDiagRequestResultTuneFrequency() {
        radioDiagEngModeNotifications
                .onDiagRequestResult(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,
                        RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_TUNE_FREQUENCY);
    }

    /**
     * @brief Method to test onDiagRequestResult else for tune frequency.
     */
    @Test
    public void test_onDiagRequestResultFrequencyNull() {
        setDiagEngModeHandlerNull();
        radioDiagEngModeNotifications
                .onDiagRequestResult(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,
                        RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_TUNE_FREQUENCY);
    }

    /**
     * @brief Method to test onDiagRequestResult success for seek.
     */
    @Test
    public void test_onDiagRequestResultSeek() {
        radioDiagEngModeNotifications
                .onDiagRequestResult(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,
                        RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_SEEK);
    }

    /**
     * @brief Method to test onDiagRequestResult success for cancel seek.
     */
    @Test
    public void test_onDiagRequestResultCancelSeek() {
        radioDiagEngModeNotifications
                .onDiagRequestResult(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,
                        RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CANCELSEEK);
    }

    /**
     * @brief Method to test onDiagRequestResult success for stop seek.
     */
    @Test
    public void test_onDiagRequestResultStopSeek() {
        radioDiagEngModeNotifications
                .onDiagRequestResult(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,
                        RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STOPSEEK);
    }

    /**
     * @brief Method to test onDiagRequestResult success for tune step.
     */
    @Test
    public void test_onDiagRequestResultStep() {
        radioDiagEngModeNotifications
                .onDiagRequestResult(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,
                        RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STEP);
    }

    /**
     * @brief Method to test onDiagRequestResult success for change band.
     */
    @Test
    public void test_onDiagRequestResultChangeBand() {
        radioDiagEngModeNotifications
                .onDiagRequestResult(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,
                        RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CHANGEBAND);
    }

    /**
     * @brief Method to test onDiagRequestResult null.
     */
    @Test
    public void test_onDiagRequestResultNull() {
        radioDiagEngModeNotifications
                .onDiagRequestResult(RadioConstants.TunerResult.TUNER_RESULT_FAILED, 0);
    }

    /**
     * @brief Method to test onTuneComplete success.
     */
    @Test
    public void test_onTuneCompleteSuccess() {
        radioDiagEngModeNotifications.onTuneComplete(mStationInfoForDiag);
    }

    /**
     * @brief Method to test onTuneComplete else.
     */
    @Test
    public void test_onTuneCompleteHandlerNull() {
        setDiagEngModeHandlerNull();
        radioDiagEngModeNotifications.onTuneComplete(mStationInfoForDiag);
    }

    /**
     * @brief Method to test onTuneComplete null.
     */
    @Test
    public void test_onTuneCompleteNull() {
        radioDiagEngModeNotifications.onTuneComplete(mStationInfoForDiag);
    }

    /**
     * @brief Method to test onStepComplete success.
     */
    @Test
    public void test_onStepCompleteSuccess() {
        radioDiagEngModeNotifications.onStepComplete(mStationInfoForDiag);
    }

    /**
     * @brief Method to test onStepComplete .
     */
    @Test
    public void test_onStepCompleteHandler() {
        setDiagEngModeHandlerNull();
        radioDiagEngModeNotifications.onStepComplete(mStationInfoForDiag);
    }

    /**
     * @brief Method to test onStepComplete null.
     */
    @Test
    public void test_onStepCompleteNull() {
        radioDiagEngModeNotifications.onStepComplete(null);
    }

    /**
     * @brief Method to test onSeekComplete success.
     */
    @Test
    public void test_onSeekCompleteSuccess() {
        radioDiagEngModeNotifications
                .onSeekComplete(RadioConstants.SeekResult.SEEK_RESULT_SUCCESS, mStationInfoForDiag);
    }

    /**
     * @brief Method to test onSeekComplete else.
     */
    @Test
    public void test_onSeekCompleteHandlerNull() {
        setDiagEngModeHandlerNull();
        radioDiagEngModeNotifications
                .onSeekComplete(RadioConstants.SeekResult.SEEK_RESULT_SUCCESS, mStationInfoForDiag);
    }

    /**
     * @brief Method to test onSeekComplete cancel seek.
     */
    @Test
    public void test_onSeekCompleteSeekCancel() {
        radioDiagEngModeNotifications
                .onSeekComplete(RadioConstants.SeekResult.SEEK_RESULT_CANCEL, mStationInfoForDiag);
    }

    /**
     * @brief Method to test onSeekComplete stop seek.
     */
    @Test
    public void test_onSeekCompleteSeekStop() {
        radioDiagEngModeNotifications
                .onSeekComplete(RadioConstants.SeekResult.SEEK_RESULT_STOP, mStationInfoForDiag);
    }

    /**
     * @brief Method to test onSeekComplete null.
     */
    @Test
    public void test_onSeekCompleteNull() {
        radioDiagEngModeNotifications
                .onSeekComplete(RadioConstants.TunerResult.TUNER_RESULT_FAILED, null);
    }

    /**
     * @brief Method to test onChangeBandComplete .
     */
    @Test
    public void test_onChangeBandComplete() {
        radioDiagEngModeNotifications
                .onChangeBandComplete(mStationInfoForDiag);
    }

    /**
     * @brief Method to test onChangeBandComplete null
     */
    @Test
    public void test_onChangeBandCompleteNull() {
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mDiagEngModeHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications
                .onChangeBandComplete(mStationInfoForDiag);
    }

    /**
     * @brief Method to test onRadioConnected .
     */
    @Test
    public void test_onRadioConnected() {
        radioDiagEngModeNotifications
                .onRadioConnected();
    }

    /**
     * @brief Method to test onRadioConnected null
     */
    @Test
    public void test_onRadioConnectedNull() {
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioConnectionInfoHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications
                .onRadioConnected();
    }

    /**
     * @brief Method to test onRadioConnected notnull
     */
    @Test
    public void test_onRadioConnectedNotNull() {
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioConnectionInfoHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, mRadioConnectionInfoHandler);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications
                .onRadioConnected();
    }

    /**
     * @brief Method to test onRadioDisconnected .
     */
    @Test
    public void test_onRadioDisconnected() {
        radioDiagEngModeNotifications
                .onRadioDisconnected();
    }

    /**
     * @brief Method to test onRadioDisconnected null
     */
    @Test
    public void test_onRadioDisconnectedNull() {
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioConnectionInfoHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications
                .onRadioDisconnected();
    }

    /**
     * @brief Method to test onRadioDisconnectedNotnull
     */
    @Test
    public void test_onRadioDisconnectedNotNull() {
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioConnectionInfoHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField,mRadioConnectionInfoHandler );
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications
                .onRadioDisconnected();
    }

    /**
     * @brief Method to test onTunerUseStateChanged success.
     */
    @Test
    public void test_onTunerUseStateChangedSuccess() {
        setRadioDeviceInfoHandler();
        List<TunerUseStatus> signalQualityList = new ArrayList<>();
        signalQualityList.add(mTunerUseStatus);
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioHardwareInspectionHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, mRadioHardwareInspectionHandler);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications.onTunerUseStateChanged(signalQualityList);
    }

    /**
     * @brief Method to test onTunerUseStateChangedHandlerNull else.
     */
    @Test
    public void test_onTunerUseStateChangedHandlerNull() {
        setRadioDeviceInfoHandlerToNull();
        List<TunerUseStatus> signalQualityList = new ArrayList<>();
        signalQualityList.add(mTunerUseStatus);
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioHardwareInspectionHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications.onTunerUseStateChanged(signalQualityList);
    }

    /**
     * @brief Method to test onAntennaStatus null.
     */
    @Test
    public void test_onTunerUseStateChangedNull() {
        radioDiagEngModeNotifications.onSignalQualityFm(null, 1);
    }

    /**
     * @brief Method to test onVendorStatusChanged success.
     */
    @Test
    public void test_onVendorStatusChanged() {
        setRadioDeviceInfoHandler();
        List<String> signalQualityList = new ArrayList<>();
        signalQualityList.add(mString);
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioHardwareInspectionHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, mRadioHardwareInspectionHandler);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications.onVendorStatusChanged(1,signalQualityList);
    }

    /**
     * @brief Method to test onTunerUseStateChangedHandlerNull else.
     */
    @Test
    public void test_test_onVendorStatusChangedNull() {
        setRadioDeviceInfoHandlerToNull();
        List<String> signalQualityList = new ArrayList<>();
        signalQualityList.add(mString);
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioHardwareInspectionHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications.onVendorStatusChanged(1,signalQualityList);
    }



    /**
     * @brief Method to test onReadDevice
     */
    @Test
    public void test_onReadDevice() {
        radioDiagEngModeNotifications
                .onReadDevice(CONSTANT_TWO,CONSTANT_FIVE,"");
    }

    /**
     * @brief Method to test onReadDevice Null value
     */
    @Test
    public void test_onReadDeviceNull() {
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mDiagEngModeHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioDiagEngModeNotifications
                .onReadDevice(CONSTANT_TWO,CONSTANT_FIVE,"");
    }

    /**
     * @brief Method to test setRadioDeviceInfoHandler
     */
    @Test
    public void test_setRadioDeviceInfoHandler() {
        Handler mradioDeviceInfoHandler = new Handler();
        radioDiagEngModeNotifications.setRadioDeviceInfoHandler(mradioDeviceInfoHandler);
    }

    /**
     * @brief Method to test setRadioHardwareInspectionHandler
     */
    @Test
    public void test_setRadioHardwareInspectionHandler() {
        Handler mradioDeviceInfoHandler = new Handler();
        radioDiagEngModeNotifications.setRadioDeviceInfoHandler(mradioDeviceInfoHandler);
    }

    /**
     * @brief Method to test setRadioConnectionInfoHandler
     */
    @Test
    public void test_setRadioConnectionInfoHandler() {
        Handler mradioDeviceInfoHandler = new Handler();
        radioDiagEngModeNotifications.setRadioConnectionInfoHandler(mradioDeviceInfoHandler);
    }


    /**
     * @brief Method to set mDiagEngModeHandler to null
     */
    public  void setDiagEngModeHandlerNull(){
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mDiagEngModeHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to set mRadioDeviceInfoHandler
     */
    public  void setRadioDeviceInfoHandler(){
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioDeviceInfoHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, mRadioDeviceInfoHandler);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to set mRadioDeviceInfoHandler  null
     */
    public  void setRadioDeviceInfoHandlerToNull(){
        try {
            Field stepExprField = radioDiagEngModeNotifications.getClass().getDeclaredField("mRadioDeviceInfoHandler");
            FieldSetter.setField(radioDiagEngModeNotifications, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }


    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        radioDiagEngModeNotifications = null;
    }
}
