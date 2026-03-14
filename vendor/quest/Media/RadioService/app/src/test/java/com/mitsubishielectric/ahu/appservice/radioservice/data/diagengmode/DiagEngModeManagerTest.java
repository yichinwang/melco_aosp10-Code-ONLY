/**
 * @file      DiagEngModeManagerTest.java
 * @brief     This class contains the Junit test case for DiagEngModeManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.diagengmode;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DeviceReadData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief JUnit test class for DiagEngModeManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        DiagEngModeManager.class,
        LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class DiagEngModeManagerTest {

    /**
     * Member variable for keeping the instance of DiagEngModeManager
     */
    @InjectMocks
    private DiagEngModeManager mDiagEngModeManager;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameWorkInterface;

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    @Mock
    private RadioDiagEngModeNotifications mRadioEngModeNotifications;

    /**
     * Member variable for keeping the instance of StationInfoForDiag.
     */
    @Mock
    private StationInfoForDiag mStationInfoForDiag;

    /**
     * Member variable for keeping the list of DiagAmSignalQuality.
     */
    @Mock
    private List<DiagAmSignalQuality> mDiagAmSignalQualityList;

    /**
     * Member variable for keeping the list of DiagAntennaStatus.
     */
    @Mock
    private List<DiagAntennaStatus> mAntennaStatuses;

    /**
     * Member variable for keeping the list of DiagFmSignalQuality.
     */
    @Mock
    private List<DiagFmSignalQuality> mFmSignalQualityList;

    /**
     * Member variable for keeping the list of DiagHistoricalData.
     */
    @Mock
    private List<DiagHistoricalData> mHistoricalDataList;

    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the list of DeviceReadData.
     */
    @Mock
    private DeviceReadData mDeviceReadData;


    /**
     * Member variable for keeping the list of DiagDabSignalQuality.
     */
    @Mock
    private DiagDabSignalQuality mDiagDabSignalQuality;
    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        try {
            Field stepExprField = mDiagEngModeManager.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mDiagEngModeManager, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test startDiagEngineeringMode framework interface call.
     */
    @Test
    public void test_startDiagEngineeringMode() {
        mDiagEngModeManager.startDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE);
        verify(mRadioFrameWorkInterface, atLeastOnce())
                .startDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE);
    }

    /**
     * @brief Method to test startDiagEngineeringMode success.
     */
    @Test
    public void test_startDiagEngineeringModeSuccess() {
        Mockito.when(mRadioFrameWorkInterface.startDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE))
                .thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mDiagEngModeManager
                .startDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE));
        verify(mRadioEngModeNotifications, atLeastOnce()).onModeStart(RadioCommon.STATUS_OK);
    }

    /**
     * @brief Method to test startDiagEngineeringMode fail.
     */
    @Test
    public void test_startDiagEngineeringModeFail() {
        Mockito.when(mRadioFrameWorkInterface.startDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE))
                .thenReturn(RadioCommon.STATUS_ERROR);
        assertEquals(RadioCommon.STATUS_ERROR, mDiagEngModeManager
                .startDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE));
    }

    /**
     * @brief Method to test endDiagEngineeringMode framework interface call.
     */
    @Test
    public void test_endDiagEngineeringMode() {
        mDiagEngModeManager.endDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE);
        verify(mRadioFrameWorkInterface, atLeastOnce())
                .endDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE);
    }

    /**
     * @brief Method to test endDiagEngineeringMode success.
     */
    @Test
    public void test_endDiagEngineeringModeSuccess() {
        Mockito.when(mRadioFrameWorkInterface.endDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE))
                .thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mDiagEngModeManager
                .endDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE));
        verify(mRadioEngModeNotifications, atLeastOnce()).onModeEnd(RadioCommon.STATUS_OK);
    }

    /**
     * @brief Method to test endDiagEngineeringMode fail.
     */
    @Test
    public void test_endDiagEngineeringModeFail() {
        Mockito.when(mRadioFrameWorkInterface.endDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE))
                .thenReturn(RadioCommon.STATUS_ERROR);
        assertEquals(RadioCommon.STATUS_ERROR, mDiagEngModeManager
                .endDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE));
    }

    /**
     * @brief Method to test requestGetCurrentStation framework interface call.
     */
    @Test
    public void test_requestGetCurrentStation() {
        mDiagEngModeManager.requestGetCurrentStation(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1);
        verify(mRadioFrameWorkInterface, atLeastOnce())
                .requestGetCurrentStation();
    }

    /**
     * @brief Method to test requestGetCurrentStation success.
     */
    @Test
    public void test_requestGetCurrentStationSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestGetCurrentStation())
                .thenReturn(mStationInfoForDiag);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mDiagEngModeManager
                .requestGetCurrentStation(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
        verify(mRadioEngModeNotifications, atLeastOnce()).onCurrentStation(mStationInfoForDiag, 1);
    }

    /**
     * @brief Method to test requestGetCurrentStation fail.
     */
    @Test
    public void test_requestGetCurrentStationFail() {
        Mockito.when(mRadioFrameWorkInterface.requestGetCurrentStation())
                .thenReturn(null);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED, mDiagEngModeManager
                .requestGetCurrentStation(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
    }

    /**
     * @brief Method to test requestGetSignalQualityAm framework interface call.
     */
    @Test
    public void test_requestGetSignalQualityAm() {
        mDiagEngModeManager.requestGetSignalQualityAm(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1);
        verify(mRadioFrameWorkInterface, atLeastOnce())
                .requestGetSignalQualityAm();
    }

    /**
     * @brief Method to test requestGetSignalQualityAm success.
     */
    @Test
    public void test_requestGetSignalQualityAmSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestGetSignalQualityAm())
                .thenReturn(mDiagAmSignalQualityList);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mDiagEngModeManager
                .requestGetSignalQualityAm(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
        verify(mRadioEngModeNotifications, atLeastOnce()).onSignalQualityAm(mDiagAmSignalQualityList, 1);
    }

    /**
     * @brief Method to test requestGetSignalQualityAm fail.
     */
    @Test
    public void test_requestGetSignalQualityAmFail() {
        Mockito.when(mRadioFrameWorkInterface.requestGetSignalQualityAm())
                .thenReturn(null);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED, mDiagEngModeManager
                .requestGetSignalQualityAm(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
    }

    /**
     * @brief Method to test requestGetAntennaStatus framework interface call.
     */
    @Test
    public void test_requestGetAntennaStatus() {
        mDiagEngModeManager.requestGetAntennaStatus(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1);
        verify(mRadioFrameWorkInterface, atLeastOnce())
                .requestGetAntennaStatus();
    }

    /**
     * @brief Method to test requestGetAntennaStatus success.
     */
    @Test
    public void test_requestGetAntennaStatusSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestGetAntennaStatus())
                .thenReturn(mAntennaStatuses);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mDiagEngModeManager
                .requestGetAntennaStatus(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
        verify(mRadioEngModeNotifications, atLeastOnce()).onAntennaStatus(mAntennaStatuses, 1);
    }

    /**
     * @brief Method to test requestGetAntennaStatus fail.
     */
    @Test
    public void test_requestGetAntennaStatusFail() {
        Mockito.when(mRadioFrameWorkInterface.requestGetAntennaStatus())
                .thenReturn(null);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED, mDiagEngModeManager
                .requestGetAntennaStatus(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
    }

    /**
     * @brief Method to test requestGetSignalQualityFm framework interface call.
     */
    @Test
    public void test_requestGetSignalQualityFm() {
        mDiagEngModeManager.requestGetSignalQualityFm(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1);
        verify(mRadioFrameWorkInterface, atLeastOnce())
                .requestGetSignalQualityFm();
    }

    /**
     * @brief Method to test requestGetSignalQualityFm success.
     */
    @Test
    public void test_requestGetSignalQualityFmSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestGetSignalQualityFm())
                .thenReturn(mFmSignalQualityList);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mDiagEngModeManager
                .requestGetSignalQualityFm(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
        verify(mRadioEngModeNotifications, atLeastOnce()).onSignalQualityFm(mFmSignalQualityList, 1);
    }

    /**
     * @brief Method to test requestGetSignalQualityFm fail.
     */
    @Test
    public void test_requestGetSignalQualityFmFail() {
        Mockito.when(mRadioFrameWorkInterface.requestGetSignalQualityFm())
                .thenReturn(null);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED, mDiagEngModeManager
                .requestGetSignalQualityFm(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
    }

    /**
     * @brief Method to test getAf framework interface call.
     */
    @Test
    public void test_getAf() {
        mDiagEngModeManager.getAf();
        verify(mRadioFrameWorkInterface, atLeastOnce())
                .getAf();
    }

    /**
     * @brief Method to test requestGetRadioHistoricalData framework interface call.
     */
    @Test
    public void test_requestGetRadioHistoricalData() {
        mDiagEngModeManager.requestGetRadioHistoricalData(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1);
        verify(mRadioFrameWorkInterface, atLeastOnce())
                .requestGetRadioHistoricalData();
    }

    /**
     * @brief Method to test requestGetRadioHistoricalData success.
     */
    @Test
    public void test_requestGetRadioHistoricalDataSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestGetRadioHistoricalData())
                .thenReturn(mHistoricalDataList);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mDiagEngModeManager
                .requestGetRadioHistoricalData(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
        verify(mRadioEngModeNotifications, atLeastOnce()).onRadioHistoricalData(mHistoricalDataList, 1);
    }

    /**
     * @brief Method to test requestGetRadioHistoricalData fail.
     */
    @Test
    public void test_requestGetRadioHistoricalDataFail() {
        Mockito.when(mRadioFrameWorkInterface.requestGetRadioHistoricalData())
                .thenReturn(new ArrayList<DiagHistoricalData>());
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED, mDiagEngModeManager
                .requestGetRadioHistoricalData(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 1));
    }

    /**
     * @brief Method to test requestTuneFrequency success.
     */
    @Test
    public void test_requestTuneFrequencySuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestTuneFrequency(RadioConstants.Band.BAND_FM,
                RadioConstants.TunerScanType.TUNER_SCAN_TYPE_FORETUNER, RadioConstants.FM_LOWER_FREQUENCY))
                .thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mDiagEngModeManager
                .requestTuneFrequency(RadioConstants.Band.BAND_FM,
                        RadioConstants.TunerScanType.TUNER_SCAN_TYPE_FORETUNER, RadioConstants.FM_LOWER_FREQUENCY));
    }

    /**
     * @brief Method to test requestStep success.
     */
    @Test
    public void test_requestStepSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestStep(RadioConstants.Band.BAND_FM,
                RadioConstants.TunerScanType.TUNER_SCAN_TYPE_FORETUNER, RadioConstants.Direction.DIRECTION_UP))
                .thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mDiagEngModeManager
                .requestStep(RadioConstants.Band.BAND_FM,
                        RadioConstants.TunerScanType.TUNER_SCAN_TYPE_FORETUNER, RadioConstants.Direction.DIRECTION_UP));
        verify(mRadioEngModeNotifications, atLeastOnce()).onDiagRequestResult(RadioCommon.STATUS_OK,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STEP);
    }

    /**
     * @brief Method to test requestSeek success.
     */
    @Test
    public void test_requestSeekSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestSeek(RadioConstants.Band.BAND_FM,
                RadioConstants.TunerScanType.TUNER_SCAN_TYPE_FORETUNER, RadioConstants.Direction.DIRECTION_UP))
                .thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mDiagEngModeManager
                .requestSeek(RadioConstants.Band.BAND_FM,
                        RadioConstants.TunerScanType.TUNER_SCAN_TYPE_FORETUNER, RadioConstants.Direction.DIRECTION_UP));
        verify(mRadioEngModeNotifications, atLeastOnce()).onDiagRequestResult(RadioCommon.STATUS_OK,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_SEEK);
    }

    /**
     * @brief Method to test requestCancelSeek success.
     */
    @Test
    public void test_requestCancelSeekSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestCancelSeek())
                .thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mDiagEngModeManager
                .requestCancelSeek());
        verify(mRadioEngModeNotifications, atLeastOnce()).onDiagRequestResult(RadioCommon.STATUS_OK,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CANCELSEEK);
    }

    /**
     * @brief Method to test requestStopSeek success.
     */
    @Test
    public void test_requestStopSeekSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestStopSeek())
                .thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mDiagEngModeManager
                .requestStopSeek());
        verify(mRadioEngModeNotifications, atLeastOnce()).onDiagRequestResult(RadioCommon.STATUS_OK,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STOPSEEK);
    }

    /**
     * @brief Method to test requestChangeBand success.
     */
    @Test
    public void test_requestChangeBandSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestChangeBand(RadioConstants.Band.BAND_AM))
                .thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mDiagEngModeManager
                .requestChangeBand(RadioConstants.Band.BAND_AM));
        verify(mRadioEngModeNotifications, atLeastOnce()).onDiagRequestResult(RadioCommon.STATUS_OK,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CHANGEBAND);
    }

    /**
     * @brief Method to test requestWriteDevice success.
     */
    @Test
    public void test_requestWriteDeviceSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestWriteDevice(14, "Xa7cghkltyuin"))
                .thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mDiagEngModeManager
                .requestWriteDevice(14, "Xa7cghkltyuin"));
        verify(mRadioEngModeNotifications, atLeastOnce()).onDiagRequestResult(RadioCommon.STATUS_OK,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_WRITE_DEVICE);
    }

    /**
     * @brief Method to test requestReadDevice framework interface call.
     */
    @Test
    public void test_requestReadDevice() {
        mDiagEngModeManager.requestReadDevice(14, "Xa7cghkltyuin");
        verify(mRadioFrameWorkInterface, atLeastOnce())
                .requestReadDevice(14, "Xa7cghkltyuin");
    }

    /**
     * @brief Method to test requestReadDevice success.
     */
    @Test
    public void test_requestReadDeviceSuccess() {
        Mockito.when(mRadioFrameWorkInterface.requestReadDevice(14, "Xa7cghkltyuin"))
                .thenReturn(mDeviceReadData);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mDiagEngModeManager
                .requestReadDevice(14, "Xa7cghkltyuin"));
        verify(mRadioEngModeNotifications, atLeastOnce())
                .onReadDevice(mDeviceReadData.getResult(), mDeviceReadData.getLength(), mDeviceReadData.getReadData());
    }

    /**
     * @brief Method to test requestReadDevice fail.
     */
    @Test
    public void test_requestReadDeviceFail() {
        Mockito.when(mRadioFrameWorkInterface.requestReadDevice(14, "Xa7cghkltyuin"))
                .thenReturn(null);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED, mDiagEngModeManager
                .requestReadDevice(14, "Xa7cghkltyuin"));
    }

    /**
     * @brief Method to test getConfiguredRegion .
     */
    @Test
    public void test_getConfiguredRegion() {
        mDiagEngModeManager.getConfiguredRegion();
    }

    /**
     * @brief Method to test test_init
     */
    @Test
    public void test_init() {
        mDiagEngModeManager.init(mRadioEngModeNotifications);
    }

    /**
     * @brief Method to test test_getInstance
     */
    @Test
    public void test_getInstance() {
       Assert.assertNotNull(mDiagEngModeManager.getInstance());
    }

    /**
     * @brief Method to test SignalQuality of Dab
     */
    @Test
    public void test_requestGetSignalQualityDabSucess() {
        List<DiagDabSignalQuality> diagDabSignalQualities = new ArrayList<>();
        diagDabSignalQualities.add(mDiagDabSignalQuality);

        when(mRadioFrameWorkInterface.requestGetSignalQualityDab()).thenReturn(diagDabSignalQualities);
        int result = mDiagEngModeManager.requestGetSignalQualityDab(0,0);
        Assert.assertEquals(0,result);
    }

    /**
     * @brief Method to test SignalQuality of Dab
     */
    @Test
    public void test_requestGetSignalQualityDabFailure() {

        when(mRadioFrameWorkInterface.requestGetSignalQualityDab()).thenReturn(null);
        int result = mDiagEngModeManager.requestGetSignalQualityDab(0,0);
        Assert.assertEquals(-1,result);
    }

}
