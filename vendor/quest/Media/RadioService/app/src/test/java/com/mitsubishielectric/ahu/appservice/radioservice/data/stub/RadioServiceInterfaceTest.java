/*
 * @file      RadioServiceInterfaceTest.java
 * @brief     This class contains the Junit test case for RadioServiceInterface.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertNull;
import static junit.framework.Assert.assertSame;
import static junit.framework.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioAnnouncementCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioConnectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioDeviceInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioHardwareInspectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioImageInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioMediaCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.VenderInfo;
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
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Junit Test class for RadioServiceInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceInterface.class,
        RadioServiceManager.class,
        ExternalInputKeyServiceManager.class,
        RadioCommonInfo.class,
        EPhoneCallState.class,RadioConstants.class,RadioBandManager.class,
        RadioFrameworkInterface.class,
        RadioObjectConverter.class,
        LogUtility.class,
        VehicleFuncServiceManager.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioServiceInterfaceTest {

    /**
     * Constant variable to denote success value.
     */
    public static final int RESULT_OK = 1;

    /**
     * Constant variable to denote default skip size.
     */
    public static final int DEFAULT_SKIP_SIZE = 0;

    /**
     * Constant variable to denote value preset index.
     */
    public static final int CONST_PRESET_INDEX = 1;

    /**
     * Constant variable to denote field station icon.
     */
    public static final String STATION_ICON_PATH = " ";

    /**
     * Constant variable to denote the field radio service manager.
     */
    public static final String FIELD_RADIO_SERVICE_MANAGER = "mRadioServiceManager";

    /**
     * Member variable for keeping the instance of RadioServiceInterface
     */
    private RadioServiceInterface mRadioServiceInterface;

    /**
     * Member variable for keeping the instance of RadioServiceInterface
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of IExternalInputKeyCallback
     */
    @Mock
    private IExternalInputKeyCallback mIExternalInputKeyCallback;

    /**
     * Variable to store Constant
     */
    private static final int CONSTANT_DIAG_MODE = 1;

    /**
     * Variable to store Constant
     */
    private static final int CONSTANT_TONE = 2;

    /**
     * Variable to store ExternalInputKeyServiceManager instance.
     */
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the instance of StationInfo
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of IRadioDeviceInfoCallback
     */
    @Mock
    private IRadioDeviceInfoCallback mIRadioDeviceInfoCallback;

    /**
     * Member variable for keeping the instance of IRadioServiceCallback
     */
    @Mock
    private IRadioServiceCallback mRadioCallback;

    /**
     * Member variable for keeping the instance of StationIdInfo
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the instance of IRadioServiceDiagCallback
     */
    @Mock
    private IRadioServiceDiagCallback mRadioServiceDiagCallback;

    /**
     * Member variable for keeping the instance of EPhoneCallState
     */
    private EPhoneCallState mEPhoneCallState;

    /**
     * Member variable for keeping the instance of RadioCommonInfo
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of RadioConstants
     */
    @Mock
    private RadioConstants mRadioConstants;


    /**
     * Member variable for keeping the instance of IRadioMediaCallback
     */
    @Mock
    private IRadioMediaCallback mRadioMediaCallback;

   /**
     * Member variable for keeping the instance of RadioBandManager
     */
    @Mock
    private RadioBandManager mRadioBandManager;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameworkInterface;
    /**
     * Member variable for keeping the instance of TunerUseStatus
     */
    @Mock
    private RadioManager.TunerUseStatus mTunerUseStatus;

    /**
     * Member variable for keeping the instance of List<TunerUseStatus>.
     */
    @Mock
    List<RadioManager.TunerUseStatus> mTunerUseStatuses;

    /**
     * Member variable for keeping the instance of RadioObjectConverter
     */
    @Mock
    private RadioObjectConverter mRadioObjectConverter;

    /**
     * Member variable for keeping the instance of ProgramInfo
     */
    @Mock
    private RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of FmSettingInfo
     */
    @Mock
    private FmSettingInfo mFmSettingInfo;

    /**
     * Member variable for keeping the instance of AmSettingInfo
     */
    @Mock
    private AmSettingInfo mAmSettingInfo;


    /**
     * Member variable for keeping the instance of VehicleFuncServiceManager
     */
    @Mock
    private VehicleFuncServiceManager mFehicleFuncServiceManager;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;


    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setUp() {
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        mExternalInputKeyServiceManager = Mockito.mock(ExternalInputKeyServiceManager.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(mExternalInputKeyServiceManager);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.mockStatic(VehicleFuncServiceManager.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(VehicleFuncServiceManager.getInstance()).thenReturn(mFehicleFuncServiceManager);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(mStationInfo);

        PowerMockito.mockStatic(RadioObjectConverter.class);
        when(RadioObjectConverter.getInstance()).thenReturn(mRadioObjectConverter);

        PowerMockito.mockStatic(RadioFrameworkInterface.class);
        when(RadioFrameworkInterface.getInstance()).thenReturn(mRadioFrameworkInterface);
        mRadioServiceManager = mock(RadioServiceManager.class);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);
        mRadioServiceInterface = new RadioServiceInterface();

        PowerMockito.mockStatic(EPhoneCallState.class);
        mEPhoneCallState = mock(EPhoneCallState.class);
    }

    /**
     * @brief Method to test addTunerCallback
     */
    @Test
    public void test_addTunerCallback() throws RemoteException {
        mRadioServiceInterface.addTunerCallback(mRadioCallback);
    }

    /**
     * @brief Method to test removeTunerCallback.
     */
    @Test
    public void test_removeTunerCallback() throws RemoteException {
        mRadioServiceInterface.removeTunerCallback(mRadioCallback);
    }

    /**
     * @brief Method to test removeTunerCallback with null parameter
     */
    @Test
    public void test_removeTunerCallbackWithNull() throws RemoteException {
        mRadioServiceInterface.removeTunerCallback(null);
    }

    /**
     * @brief Method to test getCurrentBand
     */
    @Test
    public void test_getCurrentBand() throws RemoteException {
        mRadioServiceInterface.getCurrentBand();
    }

    /**
     * @brief Method to test cancelTuneScan
     */
    @Test
    public void test_cancelTuneScan() throws RemoteException {
        mRadioServiceInterface.cancelTuneScan();
    }

    /**
     * @brief Method to test stopTuneScan
     */
    @Test
    public void test_stopTuneScan() throws RemoteException {
        mRadioServiceInterface.stopTuneScan();
    }

    /**
     * @brief Method to test cancelSeek
     */
    @Test
    public void test_cancelSeek() throws RemoteException {
        mRadioServiceInterface.cancelSeek();
    }

    /**
     * @brief Method to test stopSeek
     */
    @Test
    public void test_stopSeek() throws RemoteException {
        mRadioServiceInterface.stopSeek();
    }

    /**
     * @brief Method to test changeWaveBand of FM
     */
    @Test
    public void test_changeWaveBandFm() throws RemoteException {
        mRadioServiceInterface.changeWaveBand(RadioConstants.Band.BAND_FM,RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test changeWaveBand of AM
     */
    @Test
    public void test_changeWaveBandAm() throws RemoteException {
        mRadioServiceInterface.changeWaveBand(RadioConstants.Band.BAND_AM,RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test change band to invalid source
     */
    @Test
    public void test_changeRadioWaveBandNone() throws RemoteException {
        mRadioServiceInterface.changeWaveBand(RadioConstants.Band.BAND_OFF,RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test seek to next available station of AM band
     */
    @Test
    public void test_seekNextAm() throws RemoteException {
        mRadioServiceInterface.seek(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL);
    }

    /**
     * @brief Method to test seek to prev available station of AM band
     */
    @Test
    public void test_seekPrevAm() throws RemoteException {
        mRadioServiceInterface.seek(
                RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.SeekMode.SEEK_MODE_PICODE);
    }

    /**
     * @brief Method to test seek to next available station of FM band
     */
    @Test
    public void test_seekNextFm() throws RemoteException {
        mRadioServiceInterface.seek(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL);
    }

    /**
     * @brief Method to test seek to prev available station of FM band
     */
    @Test
    public void test_seekPrevFm() throws RemoteException {
        mRadioServiceInterface.seek(
                RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.SeekMode.SEEK_MODE_PICODE);
    }

    /**
     * @brief Method to test seek with invalid mode
     */
    @Test
    public void test_seekNone() throws RemoteException {
        mRadioServiceInterface.seek(0, -1);
    }

    /**
     * @brief Method to test getCurrentStationInfo
     */
    @Test
    public void test_getCurrentStationInfo() throws RemoteException {
        mRadioServiceInterface.getCurrentStationInfo();
        verify(mRadioServiceManager, atLeastOnce()).getCurrentStationInfo();
    }

    /**
     * @brief Method to test getCurrentStationInfo when return is null
     */
    @Test
    public void test_getCurrentStationInfoNull() throws RemoteException {
        assertNull(mRadioServiceInterface.getCurrentStationInfo());
    }

    /**
     * @brief Method to test metadata
     */
    @Test
    public void test_getCurrentMetaData() throws RemoteException {
        assertEquals(mRadioServiceManager.getCurrentMetaData(),
                mRadioServiceInterface.getCurrentMetaData());
    }

    /**
     * @brief Method to test metadata when return is null
     */
    @Test
    public void test_getCurrentMetaDataNull() throws RemoteException {
        assertNull(mRadioServiceInterface.getCurrentMetaData());
    }

    /**
     * @brief Method to test tunePreset of AM band
     */
    @Test
    public void test_tunePresetAm() throws RemoteException {
        when(mRadioCommonInfo.getSeekProgress()).thenReturn(Boolean.TRUE);
        mRadioServiceInterface.tunePreset(0, mStationIdInfo);
    }

    /**
     * @brief Method to test tunePreset of FM band
     */
    @Test
    public void test_tunePresetFm() throws RemoteException {
        when(mRadioCommonInfo.getSeekProgress()).thenReturn(Boolean.TRUE);
        mRadioServiceInterface.tunePreset(RadioConstants.ZERO_VALUE, mStationIdInfo);
    }

    /**
     * @brief Method to test tunePreset with None
     */
    @Test
    public void test_tunePresetNone() {
        assertSame(0, mRadioServiceManager.tunePreset(0,mStationIdInfo));
        verify(mRadioServiceManager, atLeastOnce()).tunePreset(0, mStationIdInfo);
    }

    /**
     * @brief Method to test tuneFrequency of AM band
     */
    @Test
    public void test_tuneStationAm() throws RemoteException {
        assertEquals(mRadioServiceManager.tuneService(mStationIdInfo)
                , mRadioServiceInterface.tuneService(mStationIdInfo));
    }

    /**
     * @brief Method to test tuneFrequency of FM band
     */
    @Test
    public void test_tuneStationFm() throws RemoteException {
        assertEquals(mRadioServiceManager.tuneService(mStationIdInfo)
                , mRadioServiceInterface.tuneService(mStationIdInfo));
    }

    /**
     * @brief Method to test tuneFrequency of with invalid parameters
     */
    @Test
    public void test_tuneStationNone() throws RemoteException {
        assertEquals(mRadioServiceManager.tuneService(mStationIdInfo)
                , mRadioServiceInterface.tuneService(mStationIdInfo));
    }

    /**
     * @brief Method to test tuneFrequency of AM band
     */
    @Test
    public void test_tuneFrequencyAm() throws RemoteException {
        mRadioServiceInterface.tuneFrequency(RadioConstants.Band.BAND_AM,
                RadioConstants.AM_LOWER_FREQUENCY);
        assertEquals(mRadioServiceManager.tuneFrequency(RadioConstants.Band.BAND_AM,
                RadioConstants.AM_LOWER_FREQUENCY)
                , mRadioServiceInterface.tuneFrequency(RadioConstants.Band.BAND_AM,
                        RadioConstants.AM_LOWER_FREQUENCY));
    }

    /**
     * @brief Method to test tuneFrequency of FM band
     */
    @Test
    public void test_tuneFrequencyFm() throws RemoteException {
        assertEquals(mRadioServiceManager.tuneFrequency(RadioConstants.Band.BAND_FM,
                RadioConstants.FM_LOWER_FREQUENCY)
                , mRadioServiceInterface.tuneFrequency(RadioConstants.Band.BAND_FM,
                        RadioConstants.FM_LOWER_FREQUENCY));
    }

    /**
     * @brief Method to test tuneFrequency of with invalid parameters
     */
    @Test
    public void test_tuneFrequencyNone() throws RemoteException {
        assertEquals(mRadioServiceManager.tuneFrequency(0, 0)
                , mRadioServiceInterface.tuneFrequency(0, 0));
    }

    /**
     * @brief Method to test step to next frequency of AM band
     */
    @Test
    public void test_stepNextAm() {
        mRadioServiceInterface.step(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, RadioConstants.AM_LOWER_FREQUENCY
                , RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test step to previous frequency of AM band
     */
    @Test
    public void test_stepPrevAm() {
        mRadioServiceInterface.step(RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, RadioConstants.AM_UPPER_FREQUENCY
                , RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test step to next frequency of FM band
     */
    @Test
    public void test_stepNextFm() {
        mRadioServiceInterface.step(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, RadioConstants.FM_LOWER_FREQUENCY
                , RadioConstants.FM_STEP_SIZE);
    }

    /**
     * @brief Method to test step to previous frequency of FM band
     */
    @Test
    public void test_stepPrevFm() {
        mRadioServiceInterface.step(RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, RadioConstants.FM_UPPER_FREQUENCY
                , RadioConstants.FM_STEP_SIZE);
    }

    /**
     * @brief Method to test step to previous frequency of FM band
     */
    @Test
    public void test_stepNone() {
        mRadioServiceInterface.step(0,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, 0, RadioConstants.FM_STEP_SIZE);
    }

    /**
     * @brief Method to test requestScanStationList
     */
    @Test
    public void test_requestScanStationList() throws RemoteException {
        mRadioServiceInterface.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test cancelRequestScanStationList
     */
    @Test
    public void test_cancelRequestScanStationList() throws RemoteException {
        mRadioServiceInterface.cancelRequestScanStationList();
    }

    /**
     * @brief Method to test store preset band
     */
    @Test
    public void test_storePresetWithSeekProgress() throws RemoteException {
        when(mRadioCommonInfo.getSeekProgress()).thenReturn(Boolean.TRUE);
        mRadioServiceInterface.storePreset(CONST_PRESET_INDEX,
                mStationInfo, STATION_ICON_PATH);
    }

    /**
     * @brief Method to test store preset band
     */
    @Test
    public void test_storePresetWithFastSeekProgress() throws RemoteException {
        when(mRadioCommonInfo.getFastSeekProgress()).thenReturn(Boolean.FALSE);
        mRadioServiceInterface.storePreset(CONST_PRESET_INDEX,
                mStationInfo, STATION_ICON_PATH);
    }



    /**
     * @brief Method to test store preset band with invalid index
     */
    @Test
    public void test_storePresetInvalid_getFastSeekProgress_True() throws Exception {
        PowerMockito.mockStatic(RadioBandManager.class);
        PowerMockito.mockStatic(RadioConstants.class);
        PowerMockito.whenNew(RadioConstants.class).withAnyArguments().thenReturn(mRadioConstants);
        PowerMockito.whenNew(RadioBandManager.class).withAnyArguments().thenReturn(mRadioBandManager);


      when(RadioBandManager.getInstance()).thenReturn(mRadioBandManager);
        when(mRadioCommonInfo.getFastSeekProgress()).thenReturn(Boolean.TRUE);
        mRadioServiceInterface.storePreset(RadioConstants.INVALID_VALUE,
                mStationInfo, STATION_ICON_PATH);
    }

    /**
     * @brief Method to test store preset band with invalid index
     */
    @Test
    public void test_storePresetInvalid() throws RemoteException {
        mRadioServiceInterface.storePreset(RadioConstants.INVALID_VALUE,
                mStationInfo, STATION_ICON_PATH);
    }

    /**
     * @brief Method to test tune preset band
     */
    @Test
    public void test_tunePreset() throws RemoteException {
        mRadioServiceInterface.tunePreset(CONST_PRESET_INDEX, mStationIdInfo);
    }

    /**
     * @brief Method to test tune preset band with invalid index
     */
    @Test
    public void test_tunePresetInvalid() throws RemoteException {
        mRadioServiceInterface.tunePreset(RadioConstants.INVALID_VALUE, mStationIdInfo);
    }

    /**
     * @brief Method to test delete preset with start index
     */
    @Test
    public void test_deletePresetStartIndex() throws RemoteException {
        int startIndex = CONST_PRESET_INDEX;
        mRadioServiceInterface.deletePreset(startIndex);
    }

    /**
     * @brief Method to test delete preset with last index
     */
    @Test
    public void test_deletePresetLastIndex() throws RemoteException {
        int lastIndex = 24;
        mRadioServiceInterface.deletePreset(lastIndex);
    }

    /**
     * @brief Method to test delete preset
     */
    @Test
    public void test_deletePreset() throws RemoteException {
        int presetIndex = 10;
        mRadioServiceInterface.deletePreset(presetIndex);
    }

    /**
     * @brief Method to test delete preset with invalid index
     */
    @Test
    public void test_deletePresetInvalid() throws RemoteException {
        mRadioServiceInterface.deletePreset(RadioConstants.INVALID_VALUE);
    }

    /**
     * @brief Method to test getProgramList for AM band
     */
    @Test
    public void test_getPresetList() throws RemoteException {
        mRadioServiceInterface.getPresetList();
    }

    /**
     * @brief Method to test tuneScan with direction next and mode normal
     */
    @Test
    public void test_tuneScanNextNormal() throws RemoteException {
        mRadioServiceInterface.tuneScan(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL,true);
    }

    /**
     * @brief Method to test tuneScan with direction next and mode normal
     */
    @Test
    public void test_tuneScanPrevNormal() throws RemoteException {
        mRadioServiceInterface.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL,true);
    }

    /**
     * @brief Method to test tuneScan with direction next and mode PiCode
     */
    @Test
    public void test_tuneScanNextPi() throws RemoteException {
        mRadioServiceInterface.tuneScan(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.SeekMode.SEEK_MODE_PICODE,true);
    }

    /**
     * @brief Method to test tuneScan with direction next and mode PiCode
     */
    @Test
    public void test_tuneScanPrevPi() throws RemoteException {
        mRadioServiceInterface.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.SeekMode.SEEK_MODE_PICODE,true);
    }

    /**
     * @brief Method to test getFilterStationListSize
     */
    @Test
    public void test_getFilterStationListSize() throws RemoteException {
        mRadioServiceInterface.getFilterStationListSize();
    }

    /**
     * @brief Method to test requestGetStationList
     */
    @Test
    public void test_requestGetStationList() throws RemoteException {
        mRadioServiceInterface.requestGetStationList(
                RadioConstants.Band.BAND_FM, RadioConstants.STATION_LIST_FIRST_INDEX,
                RadioConstants.STATION_LIST_LAST_INDEX, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test cancelRequestGetStationList
     */
    @Test
    public void test_cancelRequestGetStationList() throws RemoteException {
        mRadioServiceInterface.cancelRequestGetStationList();
    }

    /**
     * @brief Method to test getMarketArea
     */
    @Test
    public void test_getMarketArea() throws RemoteException {
        mRadioServiceInterface.getMarketArea();
    }

    /**
     * @brief Method to test setHardKeyPressStatus
     */
    @Test
    public void test_setHardKeyPressStatus() throws Exception {
       PowerMockito.mockStatic(RadioCommonInfo.class);
       PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
       when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        mRadioServiceInterface.setHardKeyPressStatus(true);
    }

    /**
     * @brief Method to test getHardKeyPressStatus
     */
    @Test
    public void test_getHardKeyPressStatus() throws Exception {
       PowerMockito.mockStatic(RadioCommonInfo.class);
       PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
       when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        mRadioServiceInterface.getHardKeyPressStatus();
    }

    /**
     * @brief Method to test addRadioMediaDabpresenceCallback
     */
    @Test
    public void test_addRadioMediaDabpresenceCallback() throws Exception {
       PowerMockito.mockStatic(RadioCommonInfo.class);
       PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
       when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
       mRadioServiceInterface.addRadioMediaDabpresenceCallback(mRadioMediaCallback);
    }

   /**
     * @brief Method to test removeRadioMediaDabpresenceCallback
     */
    @Test
    public void test_removeRadioMediaDabpresenceCallback() throws Exception {
       PowerMockito.mockStatic(RadioCommonInfo.class);
       PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
       when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
       mRadioServiceInterface.removeRadioMediaDabpresenceCallback(mRadioMediaCallback);
    }

    /**
     * @brief Method to test requestGetSignalQualityDab
     */
    @Test
    public void test_requestGetSignalQualityDab() throws RemoteException {
        mRadioServiceInterface.requestGetSignalQualityDab(1,2);
    }

    /**
     * @brief Method to test requestRadioMuteState.
     */
    @Test
    public void test_requestRadioMuteState() throws RemoteException {
        mRadioServiceInterface.requestRadioMuteState();
    }

    /**
     * @brief Method to test changeRadioMute for mute off state.
     */
    @Test
    public void test_changeRadioMuteForMuteOff() throws RemoteException {
        int muteState = 0;
        mRadioServiceInterface.changeRadioMute(muteState);
    }

    /**
     * @brief Method to test changeRadioMute for mute on state.
     */
    @Test
    public void test_changeRadioMuteForMuteOn() throws RemoteException {
        int muteState = 1;
        mRadioServiceInterface.changeRadioMute(muteState);
    }

    /**
     * @brief Method to test changeRadioMute for mute toggle state.
     */
    @Test
    public void test_changeRadioMuteForMuteToggle() throws RemoteException {
        int muteState = 2;
        mRadioServiceInterface.changeRadioMute(muteState);
    }

    /**
     * @brief Method to test changeRadioMute for mute toggle state.
     */
    @Test
    public void test_changeRadioMuteForInvalid() throws RemoteException {
        mRadioServiceInterface.changeRadioMute(RadioConstants.INVALID_VALUE);
    }

    /**
     * @brief Method to test startDiagEngineeringMode for mode off.
     */
    @Test
    public void test_startDiagEngineeringModeOff() throws RemoteException {
        mRadioServiceInterface.startDiagEngineeringMode(RadioConstants
                .DiagMode.DIAG_MODE_OFF, mRadioServiceDiagCallback);
    }

    /**
     * @brief Method to test startDiagEngineeringMode for engineering mode.
     */
    @Test
    public void test_startDiagEngineeringEngMode() throws RemoteException {
        mRadioServiceInterface.startDiagEngineeringMode(RadioConstants
                .DiagMode.DIAG_MODE_ENGINEERINGMODE, mRadioServiceDiagCallback);
    }

    /**
     * @brief Method to test endDiagEngineeringMode for engineering mode.
     */
    @Test
    public void test_endDiagEngineeringEngMode() throws RemoteException {
        mRadioServiceInterface.startDiagEngineeringMode(RadioConstants
                .DiagMode.DIAG_MODE_ENGINEERINGMODE, mRadioServiceDiagCallback);
    }

    /**
     * @brief Method to test endDiagEngineeringMode for mode off.
     */
    @Test
    public void test_endDiagEngineeringModeOff() throws RemoteException {
        mRadioServiceInterface.startDiagEngineeringMode(RadioConstants
                .DiagMode.DIAG_MODE_OFF, mRadioServiceDiagCallback);
    }

    /**
     * @brief Method to test requestGetCurrentStation.
     */
    @Test
    public void test_requestGetCurrentStation() throws RemoteException {
        mRadioServiceInterface.requestGetCurrentStation(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 0);
    }

    /**
     * @brief Method to test requestGetSignalQualityAm.
     */
    @Test
    public void test_requestGetSignalQualityAm() throws RemoteException {
        mRadioServiceInterface.requestGetSignalQualityAm(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 0);
    }

    /**
     * @brief Method to test requestGetAntennaStatus.
     */
    @Test
    public void test_requestGetAntennaStatus() throws RemoteException {
        mRadioServiceInterface.requestGetAntennaStatus(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 0);
    }

    /**
     * @brief Method to test requestGetSignalQualityFm.
     */
    @Test
    public void test_requestGetSignalQualityFm() throws RemoteException {
        mRadioServiceInterface.requestGetSignalQualityFm(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 0);
    }

    /**
     * @brief Method to test getAf.
     */
    @Test
    public void test_getAf() throws RemoteException {
        mRadioServiceInterface.getAf();
    }

    /**
     * @brief Method to test requestGetRadioHistoricalData.
     */
    @Test
    public void test_requestGetRadioHistoricalData() throws RemoteException {
        mRadioServiceInterface.requestGetRadioHistoricalData(RadioConstants.DiagMode.DIAG_MODE_ENGINEERINGMODE, 0);
    }

    /**
     * @brief Method to test requestTuneFrequency.
     */
    @Test
    public void test_requestTuneFrequency() throws RemoteException {
        mRadioServiceInterface.requestTuneFrequency(RadioConstants.Band.BAND_FM,
                RadioConstants.TunerType.TUNER_TYPE_SUB,
                RadioConstants.FM_LOWER_FREQUENCY);
    }

    /**
     * @brief Method to test requestStep.
     */
    @Test
    public void test_requestStep() throws RemoteException {
        mRadioServiceInterface.requestStep(RadioConstants.Band.BAND_FM,
                RadioConstants.TunerType.TUNER_TYPE_SUB,
                RadioConstants.FM_LOWER_FREQUENCY);
    }

    /**
     * @brief Method to test requestSeek.
     */
    @Test
    public void test_requestSeek() throws RemoteException {
        mRadioServiceInterface.requestSeek(RadioConstants.Band.BAND_FM,
                RadioConstants.TunerType.TUNER_TYPE_SUB,
                RadioConstants.FM_LOWER_FREQUENCY);
    }

    /**
     * @brief Method to test requestCancelSeek.
     */
    @Test
    public void test_requestCancelSeek() throws RemoteException {
        mRadioServiceInterface.requestCancelSeek();
    }

    /**
     * @brief Method to test requestStopSeek.
     */
    @Test
    public void test_requestStopSeek() throws RemoteException {
        mRadioServiceInterface.requestStopSeek();
    }

    /**
     * @brief Method to test requestChangeBand AM.
     */
    @Test
    public void test_requestChangeBandAm() throws RemoteException {
        mRadioServiceInterface.requestChangeBand(RadioConstants.Band.BAND_AM);
    }

    /**
     * @brief Method to test requestChangeBand FM.
     */
    @Test
    public void test_requestChangeBandFm() throws RemoteException {
        mRadioServiceInterface.requestChangeBand(RadioConstants.Band.BAND_FM);
    }

    /**
     * @brief Method to test getSeekProgressStatus.
     */
    @Test
    public void test_getSeekProgressStatus() throws RemoteException {
        mRadioServiceInterface.getSeekProgressStatus();
    }

    /**
     * @brief Method to test getRegion
     */
    @Test
    public void test_getRegion() throws RemoteException {
        mRadioServiceInterface.getRegion();
    }

    /**
     * @brief Method to test getConvertedFrequencyToStep Am
     */
    @Test
    public void test_getConvertedFrequencyToStepBandAm() throws RemoteException {
        mRadioServiceInterface.getConvertedFrequencyToStep(RadioConstants.Band.BAND_AM,RadioConstants.AM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test getConvertedFrequencyToStep FM.
     */
    @Test
    public void test_getConvertedFrequencyToStepBandFm() throws RemoteException {
        mRadioServiceInterface.getConvertedFrequencyToStep(RadioConstants.Band.BAND_FM,RadioConstants.AM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test getConvertedFrequencyToStep OFF.
     */
    @Test
    public void test_getConvertedFrequencyToStep() throws RemoteException {
        mRadioServiceInterface.getConvertedFrequencyToStep(RadioConstants.Band.BAND_OFF,RadioConstants.AM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test ConvertedStepToFrequencyBandAm
     */
    @Test
    public void test_getConvertedStepToFrequencyBandAm() throws RemoteException {
        mRadioServiceInterface.getConvertedStepToFrequency(RadioConstants.Band.BAND_AM,1);
    }

    /**
     * @brief Method to test ConvertedStepToFrequencyBandFm
     */
    @Test
    public void test_getConvertedStepToFrequencyBandFm() throws RemoteException {
        mRadioServiceInterface.getConvertedStepToFrequency(RadioConstants.Band.BAND_FM,1);
    }

    /**
     * @brief Method to test ConvertedStepToFrequencyBandFm else
     */
    @Test
    public void test_getConvertedStepToFrequency() throws RemoteException {
        mRadioServiceInterface.getConvertedStepToFrequency(RadioConstants.Band.BAND_OFF,1);
    }

    /**
     * @brief Method to test removeRadioDeviceInfoCallback
     */
    @Test
    public void test_removeRadioDeviceInfoCallback() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.removeRadioDeviceInfoCallback(CONSTANT_DIAG_MODE,mIRadioDeviceInfoCallback);
    }

    /**
     * @brief Method to test addRadioDeviceInfoCallback
     */
    @Test
    public void test_addRadioDeviceInfoCallback() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.addRadioDeviceInfoCallback(CONSTANT_DIAG_MODE,mIRadioDeviceInfoCallback);
    }

    /**
     * @brief Method to test setAudioState
     */
    @Test
    public void test_setAudioState() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.setAudioState(CONSTANT_DIAG_MODE);
    }

    /**
     * @brief Method to test getConfiguredRegion
     */
    @Test
    public void test_getConfiguredRegion() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.getConfiguredRegion();
    }

    /**
     * @brief Method to test unregisterManageExtInputKey
     */
    @Test
    public void test_unregisterManageExtInputKey() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mExternalInputKeyServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mExternalInputKeyServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method to test registerManageExtInputKey
     */
    @Test
    public void test_registerManageExtInputKey() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mExternalInputKeyServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mExternalInputKeyServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test changeActiveRadio
     */
    @Test
    public void test_changeActiveRadio() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.changeActiveRadio(true);
    }

    /**
     * @brief Method to test setMixedPresetIndex
     */
    @Test
    public void test_setMixedPresetIndex() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.setMixedPresetIndex(CONSTANT_DIAG_MODE);
    }

    /**
     * @brief Method to test requestReadDevice
     */
    @Test
    public void test_requestReadDevice() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.requestReadDevice(CONSTANT_DIAG_MODE,"mRadioServiceManager");
    }

    /**
     * @brief Method to test requestWriteDevice
     */
    @Test
    public void test_requestWriteDevice() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.requestWriteDevice(CONSTANT_DIAG_MODE,"mRadioServiceManager");
    }

    /**
     * @brief Method to test addExternalInputKeyCallback
     */
    @Test
    public void test_addExternalInputKeyCallback() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mExternalInputKeyServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mExternalInputKeyServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.addExternalInputKeyCallback(mIExternalInputKeyCallback);
    }

    /**
     * @brief Method to test removeExternalInputKeyCallback
     */
    @Test
    public void test_removeExternalInputKeyCallback() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mExternalInputKeyServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mExternalInputKeyServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.removeExternalInputKeyCallback(mIExternalInputKeyCallback);
    }

    /**
     * @brief Method to test getPresetListVisibleItems
     */
    @Test
    public void test_getPresetListVisibleItems() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.getPresetListVisibleItems(CONSTANT_DIAG_MODE);
    }

    /**
     * @brief Method to test playConfirmationTone
     */
    @Test
    public void test_playConfirmationTone() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.playConfirmationTone(CONSTANT_TONE);
    }

    /**
     * @brief Method to test endDiagEngineeringMode
     */
    @Test
    public void test_endDiagEngineeringMode() throws RemoteException {
        try {
            Field stepExprField = mRadioServiceInterface.getClass().getDeclaredField("mRadioServiceManager");
            FieldSetter.setField(mRadioServiceInterface, stepExprField, mRadioServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceInterface.endDiagEngineeringMode(CONSTANT_TONE);
    }

    /**
     * @brief Method to test skipStation with valid inputs.
     */
    @Test
    public void test_skipStationDirectionUp() {
        when(mStationInfo.isFmLink()).thenReturn(Boolean.TRUE);
        when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(mProgramInfo);
        when(mRadioObjectConverter.convertToStationInfo(mProgramInfo)).thenReturn(mStationInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo,RadioConstants.SEEK_UP)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mRadioServiceManager.skipStation(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.DEFAULT_INT, DEFAULT_SKIP_SIZE)).thenReturn(RESULT_OK);
        assertEquals(RESULT_OK,mRadioServiceInterface.skipStation(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.DEFAULT_INT, DEFAULT_SKIP_SIZE));


    }

    /**
     * @brief Method to test skipStation with invalid inputs.
     */
    @Test
    public void test_skipStationDirectionDown() {
        when(mStationInfo.isFmLink()).thenReturn(Boolean.TRUE);
        when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(mProgramInfo);
        when(mRadioObjectConverter.convertToStationInfo(mProgramInfo)).thenReturn(mStationInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo,RadioConstants.SEEK_DOWN)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mRadioServiceManager.skipStation(RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.DEFAULT_INT, DEFAULT_SKIP_SIZE)).thenReturn(RESULT_OK);
        assertEquals(RESULT_OK,mRadioServiceInterface.skipStation(RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.DEFAULT_INT, DEFAULT_SKIP_SIZE));
    }

    /**
     * @brief Method to test getEnsembleList with valid inputs.
     */
    @Test
    public void test_getEnsembleListNormal() {
        try {
            setReflectPrivateField("mRadioServiceInterface")
                    .set(mRadioServiceInterface, mRadioServiceInterface);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceInterface.getEnsembleList();
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test getEnsembleList with invalid inputs.
     */
    @Test
    public void test_getEnsembleListAbnormal() {
        try {
            setReflectPrivateField("mRadioServiceInterface")
                    .set(mRadioServiceInterface, null);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceInterface.getEnsembleList();
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test getGenreList with valid inputs.
     */
    @Test
    public void test_getGenreListNormal() {
        try {
            setReflectPrivateField("mRadioServiceInterface")
                    .set(mRadioServiceInterface, mRadioServiceInterface);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceInterface.getGenreList(RadioConstants.Band.BAND_DAB);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test getGenreList with invalid inputs.
     */
    @Test
    public void test_getGenreListAbnormal() {
        try {
            setReflectPrivateField("mRadioServiceInterface")
                    .set(mRadioServiceInterface, null);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceInterface.getGenreList(RadioConstants.Band.BAND_DAB);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test setFilteredStationListByPty with valid inputs.
     */
    @Test
    public void test_setFilteredStationListByPtyNormal() throws RemoteException {
        try {
            setReflectPrivateField("mRadioServiceInterface")
                    .set(mRadioServiceInterface, mRadioServiceInterface);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        List<PtyInfo> ptyInfoList = new ArrayList<>();
        PtyInfo ptyInfo = new PtyInfo();
        ptyInfo.setCode(RadioConstants.ONE_VALUE);
        ptyInfo.setGenre(RadioConstants.ONE_VALUE);
        ptyInfoList.add(ptyInfo);
        mRadioServiceInterface.setFilteredStationListByPty(RadioConstants.Band.BAND_DAB,
                ptyInfoList);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test getGenreList with invalid inputs.
     */
    @Test
    public void test_setFilteredStationListByPtyAbnormal() throws RemoteException {
        try {
            setReflectPrivateField("mRadioServiceInterface")
                    .set(mRadioServiceInterface, null);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceInterface.setFilteredStationListByPty(RadioConstants.Band.BAND_DAB,
                null);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test setFilteredStationListByEnsemble with valid inputs.
     */
    @Test
    public void test_setFilteredStationListByEnsembleNormal() throws RemoteException {
        try {
            setReflectPrivateField("mRadioServiceInterface")
                    .set(mRadioServiceInterface, mRadioServiceInterface);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        List<EnsembleInfo> ensembleInfoList = new ArrayList<>();
        EnsembleInfo ensembleInfo = new EnsembleInfo();
        ensembleInfo.setId(RadioConstants.ONE_VALUE);
        ensembleInfo.setName("Ensemble " + RadioConstants.ONE_VALUE);
        ensembleInfo.setShortName("Ensemble short name " + RadioConstants.ONE_VALUE);
        ensembleInfoList.add(ensembleInfo);
        mRadioServiceInterface.setFilteredStationListByEnsemble(RadioConstants.Band.BAND_DAB, ensembleInfoList);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test setFilteredStationListByEnsemble with invalid inputs.
     */
    @Test
    public void test_setFilteredStationListByEnsembleAbnormal() throws RemoteException {
        try {
            setReflectPrivateField("mRadioServiceInterface")
                    .set(mRadioServiceInterface, null);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceInterface.setFilteredStationListByEnsemble(RadioConstants.Band.BAND_DAB,
                null);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method called when releasing an object
     */
    @org.junit.After
    public void releaseObj() {
        mRadioServiceInterface = null;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable: name of the declared variable
     * @return field: Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable) throws NoSuchFieldException {
        Field field = mRadioServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test clearing filtered station list.
     */
    @Test
    public void test_clearFilteredStationList() throws RemoteException {
        when(mRadioServiceManager.clearFilteredStationList(RadioConstants.Band.BAND_DAB)).
                thenReturn(RESULT_OK);
        Assert.assertEquals(RESULT_OK,mRadioServiceInterface.
                clearFilteredStationList(RadioConstants.Band.BAND_DAB));
    }

    /**
     * @brief Method to test clearing filtered station list.
     */
    @Test
    public void test_clearFilteredStationListElsePart() throws RemoteException {
        RadioServiceManager radioServiceManager = null;
        Whitebox.setInternalState(mRadioServiceInterface,
                FIELD_RADIO_SERVICE_MANAGER,radioServiceManager);
        Assert.assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED,
                mRadioServiceInterface.clearFilteredStationList(RadioConstants.Band.BAND_DAB));
    }

    /**
     * @brief Method to test clearing filtered station list.
     */
    @Test
    public void test_cancelCurrentAnnouncement() throws RemoteException {
        mRadioServiceInterface.cancelCurrentAnnouncement();
        verify(mRadioServiceManager,atLeastOnce()).cancelCurrentAnnouncement();
    }

    /**
     * @brief Method to test clearing filtered station list.
     */
    @Test
    public void test_cancelAnnouncement() throws RemoteException {
        mRadioServiceInterface.cancelAnnouncement(mStationIdInfo,RadioConstants.ONE_VALUE);
        verify(mRadioServiceManager,atLeastOnce()).cancelAnnouncement(mStationIdInfo,RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test clearing filtered station list.
     */
    @Test
    public void test_disableAnnouncement() throws RemoteException {
        mRadioServiceInterface.disableAnnouncement(anyInt());
        verify(mRadioServiceManager,atLeastOnce()).disableAnnouncement(anyInt());
    }

    /**
     * @brief Method to test clearing filtered station list.
     */
    @Test
    public void test_tuneAnnouncement() throws RemoteException {
        mRadioServiceInterface.tuneAnnouncement(mStationIdInfo,RadioConstants.ONE_VALUE);
        verify(mRadioServiceManager,atLeastOnce()).tuneAnnouncement(mStationIdInfo,RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test phone call  not active status
     */
    @Test
    public void test_getPhoneCallNotActiveState() throws RemoteException {
        when(mRadioCommonInfo.getPhoneCallActiveState()).thenReturn(mEPhoneCallState);
        assertEquals(RadioConstants.CallState.NOT_ACTIVE_STATE,mRadioServiceInterface.getPhoneCallActiveState());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getCallActiveStatus() throws RemoteException {
        when(mRadioCommonInfo.getCallStatus()).thenReturn(Boolean.TRUE);
        assertTrue(mRadioServiceInterface.getCallActiveStatus());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_setFindLowestHighlightIndexStatus() throws RemoteException {
        mRadioServiceInterface.setFindLowestHighlightIndexStatus(Boolean.TRUE);
        verify(mRadioCommonInfo,atLeastOnce()).setFindLowestHighlightIndexStatus(Boolean.TRUE);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getFindLowestHighlightIndexStatus() throws RemoteException {
        when(mRadioCommonInfo.getFindLowestHighlightIndexStatus()).thenReturn(Boolean.TRUE);
       assertTrue(mRadioServiceInterface.getFindLowestHighlightIndexStatus());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getVehicleModel() throws RemoteException {
        when(mRadioServiceManager.getVehicleModel()).thenReturn(RadioConstants.VehicleLineConfiguration.STRADA);
        assertEquals(RadioConstants.VehicleLineConfiguration.STRADA,mRadioServiceInterface.getVehicleModel());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_setBandChangeStatus() throws RemoteException {
        mRadioServiceInterface.setBandChangeStatus(Boolean.TRUE);
        verify(mRadioCommonInfo,atLeastOnce()).setBandChangeStatus(Boolean.TRUE);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getBandChangeStatus() throws RemoteException {
        when(mRadioCommonInfo.getBandChangeStatus()).thenReturn(Boolean.TRUE);
        assertTrue(mRadioServiceInterface.getBandChangeStatus());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getAnnouncementActiveStatus() throws RemoteException {
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.TRUE);
        assertTrue(mRadioServiceInterface.getAnnouncementActiveStatus());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getCurrentMuteStatus() throws RemoteException {
        when(mRadioCommonInfo.getMuteState()).thenReturn(RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
        assertEquals(RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF, mRadioServiceInterface.getCurrentMuteStatus());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getFm2Presence() throws RemoteException {
        when(mRadioServiceManager.getFm2Presence()).thenReturn(RadioConstants.TWO_VALUE);
        assertEquals(RadioConstants.TWO_VALUE, mRadioServiceInterface.getFm2Presence());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_requestAlbumArt() throws RemoteException {
        mRadioServiceInterface.requestAlbumArt(RadioConstants.THREE_VALUE);
        verify(mRadioServiceManager,atLeastOnce()).requestAlbumArt(RadioConstants.THREE_VALUE);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_addTunerImageCallback() throws RemoteException {
        IRadioImageInfoCallback iRadioImageInfoCallback = mock(IRadioImageInfoCallback.class);
        mRadioServiceInterface.addTunerImageCallback(iRadioImageInfoCallback);
        verify(mRadioServiceManager,atLeastOnce()).registerAsyncImageCallBack(iRadioImageInfoCallback);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_removeTunerImageCallback() throws RemoteException {
        IRadioImageInfoCallback iRadioImageInfoCallback = mock(IRadioImageInfoCallback.class);
        mRadioServiceInterface.removeTunerImageCallback(iRadioImageInfoCallback);
        verify(mRadioServiceManager,atLeastOnce()).unregisterAsyncImageCallBack(iRadioImageInfoCallback);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_setPhaseDiversity() throws RemoteException {
        mRadioServiceInterface.setPhaseDiversity(RadioConstants.TWO_VALUE);
        verify(mRadioServiceManager,atLeastOnce()).setPhaseDiversity(RadioConstants.TWO_VALUE);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_addRadioConnectionCallback() throws RemoteException {
        IRadioConnectionCallback iRadioConnectionCallback = mock(IRadioConnectionCallback.class);
        mRadioServiceInterface.addRadioConnectionCallback(iRadioConnectionCallback);
        verify(mRadioServiceManager,atLeastOnce()).registerConnectionCallBack(iRadioConnectionCallback);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_removeRadioConnectionCallback() throws RemoteException {
        IRadioConnectionCallback iRadioConnectionCallback = mock(IRadioConnectionCallback.class);
        mRadioServiceInterface.removeRadioConnectionCallback(iRadioConnectionCallback);
        verify(mRadioServiceManager,atLeastOnce()).unregisterConnectionCallBack(iRadioConnectionCallback);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_onRefreshButtonPressed() throws RemoteException {
        mRadioServiceInterface.onRefreshButtonPressed();
        verify(mRadioFrameworkInterface,atLeastOnce()).onStationListUpdated();
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getConvertedFrequencyToChannelLabel() throws RemoteException {
        mRadioServiceInterface.getConvertedFrequencyToChannelLabel(RadioConstants.ONE_VALUE,
                RadioConstants.TWO_VALUE);
        verify(mRadioServiceManager, atLeastOnce()).getConvertedFrequencyToChannelLabel(RadioConstants.ONE_VALUE,
                RadioConstants.TWO_VALUE);
    }


    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_addHardwareInspectionCallback() throws RemoteException {
        IRadioHardwareInspectionCallback iRadioHardwareInspectionCallback = mock(IRadioHardwareInspectionCallback.class);
        mRadioServiceInterface.addHardwareInspectionCallback(iRadioHardwareInspectionCallback);
        verify(mRadioServiceManager,atLeastOnce()).addHardwareInspectionCallback(iRadioHardwareInspectionCallback);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_removeHardwareInspectionCallback() throws RemoteException {
        IRadioHardwareInspectionCallback iRadioHardwareInspectionCallback = mock(IRadioHardwareInspectionCallback.class);
        mRadioServiceInterface.removeHardwareInspectionCallback(iRadioHardwareInspectionCallback);
        verify(mRadioServiceManager,atLeastOnce()).removeHardwareInspectionCallback(iRadioHardwareInspectionCallback);
    }


    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getTunerUseState() throws RemoteException {
        mTunerUseStatuses.add(mTunerUseStatus);
        when(mTunerUseStatuses.get(anyInt())).thenReturn(mTunerUseStatus);
        when(mTunerUseStatuses.size()).thenReturn(RadioConstants.ONE_VALUE);
        when(mRadioFrameworkInterface.getTunerUseState()).thenReturn(mTunerUseStatuses);
        List<TunerUseStatus> tunerUseStatuses = mRadioServiceInterface.getTunerUseState();
        assertEquals(mTunerUseStatuses.get(RadioConstants.ZERO_VALUE).getBand(),tunerUseStatuses.get(RadioConstants.ZERO_VALUE).getBand());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getVendorStatus() throws RemoteException {
        List<String> vendorStatus = new ArrayList<>();
        when(mRadioFrameworkInterface.getVendorStatus(RadioConstants.ZERO_VALUE)).thenReturn(vendorStatus);
        assertEquals(new ArrayList<>(vendorStatus), mRadioServiceInterface.getVendorStatus(RadioConstants.ZERO_VALUE));
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getDabSettingInfo() throws RemoteException {
        mRadioServiceInterface.getDabSettingInfo();
        verify(mRadioServiceManager,atLeastOnce()).getDabSettingsInfo();
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_requestDabPresence() throws RemoteException {
        mRadioServiceInterface.requestDabPresence();
        verify(mRadioServiceManager,atLeastOnce()).requestDabPresence();
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getVenderInfo() throws RemoteException {
        VenderInfo venderInfo = mock(VenderInfo.class);
        when(mRadioServiceManager.getVenderInfo()).thenReturn(venderInfo);
        assertEquals(venderInfo,mRadioServiceInterface.getVenderInfo());
    }

    /**
     * @brief Method to test getTunedPresetStationName
     */
    @Test
    public void test_getTunedPresetStationName() throws RemoteException {
        mRadioServiceInterface.getTunedPresetStationName();
       verify(mRadioCommonInfo,atLeastOnce()).getTunedPresetStationName();
    }

    /**
     * @brief Method to test getTunedPresetStationShortName
     */
    @Test
    public void test_getTunedPresetStationShortName() throws RemoteException {
        mRadioServiceInterface.getTunedPresetStationShortName();
       verify(mRadioCommonInfo,atLeastOnce()).getTunedPresetStationShortName();
    }

    /**
     * @brief Method to test getCountryCode
     */
    @Test
    public void test_getCountryCode() throws RemoteException {
        mRadioServiceInterface.getCountryCode();
       verify(mRadioCommonInfo,atLeastOnce()).getCountryCode();
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getRadioPersonalAccountStatus() throws RemoteException {
        when(mRadioCommonInfo.getRadioPersonalAccountStatus()).thenReturn(Boolean.TRUE);
        assertTrue(mRadioServiceInterface.getRadioPersonalAccountStatus());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getConvertedChannelLabelToFrequency() throws RemoteException {
        mRadioServiceInterface.getConvertedChannelLabelToFrequency(RadioConstants.ONE_VALUE,
                RadioConstants.DEFAULT_STRING);
        verify(mRadioServiceManager, atLeastOnce()).getConvertedChannelLabelToFrequency(RadioConstants.ONE_VALUE,
                RadioConstants.DEFAULT_STRING);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getFmSettingInfo() throws RemoteException {
        when(mRadioServiceManager.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        assertEquals(mFmSettingInfo,mRadioServiceInterface.getFmSettingInfo());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getAmSettingInfo() throws RemoteException {
        when(mRadioServiceManager.getAmSettingInfo()).thenReturn(mAmSettingInfo);
        assertEquals(mAmSettingInfo,mRadioServiceInterface.getAmSettingInfo());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_setPresetHighlightIndex() throws RemoteException {
        mRadioServiceInterface.setPresetHighlightIndex(RadioConstants.INDEX);
        verify(mRadioCommonInfo,atLeastOnce()).setPresetHighlightIndex(RadioConstants.INDEX);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getPresetHighlightIndex() throws RemoteException {
        mRadioServiceInterface.getPresetHighlightIndex();
        verify(mRadioCommonInfo,atLeastOnce()).getPresetHighlightIndex();
    }


    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_addRadioMediaCallback() throws RemoteException {
        IRadioMediaCallback iRadioMediaCallback = mock(IRadioMediaCallback.class);
        mRadioServiceInterface.addRadioMediaCallback(iRadioMediaCallback);
        verify(mRadioServiceManager,atLeastOnce()).addRadioMediaDiagCallback(iRadioMediaCallback);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_removeRadioMediaCallback() throws RemoteException {
        IRadioMediaCallback iRadioMediaCallback = mock(IRadioMediaCallback.class);
        mRadioServiceInterface.removeRadioMediaCallback(iRadioMediaCallback);
        verify(mRadioServiceManager,atLeastOnce()).removeRadioMediaDiagCallback(iRadioMediaCallback);
    }


    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getDiagEngineeringModeStatus() throws RemoteException {
       when(mRadioCommonInfo.getDiagEngModeStatus()).thenReturn(RadioConstants.DiagMode.DIAG_MODE_DEALERMODE);
       assertEquals(RadioConstants.DiagMode.DIAG_MODE_DEALERMODE, mRadioServiceInterface.getDiagEngineeringModeStatus());
    }


    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getFastSeekProgressStatus() throws RemoteException {
        when(mRadioCommonInfo.getFastSeekProgress()).thenReturn(Boolean.TRUE);
        assertTrue(mRadioServiceInterface.getFastSeekProgressStatus());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getAnnouncementType() throws RemoteException {
        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
        when(mRadioServiceManager.getAnnouncementStatusFromCache(true)).thenReturn(announcementSettingInfos);
        assertEquals(announcementSettingInfos, mRadioServiceInterface.getAnnouncementType());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_setAnnouncementType() throws RemoteException {
        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
        when(mRadioServiceManager.setAnnouncementType(announcementSettingInfos,
                RadioConstants.ONE_VALUE)).thenReturn(RESULT_OK);
        assertEquals(RESULT_OK, mRadioServiceInterface.setAnnouncementType(announcementSettingInfos));
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_setServiceFollowing() throws RemoteException {
        when(mRadioServiceManager.setServiceFollowing(RadioConstants.ONE_VALUE)).thenReturn(RESULT_OK);
        assertEquals(RESULT_OK, mRadioServiceInterface.setServiceFollowing(RadioConstants.ONE_VALUE));
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getServiceFollowing() throws RemoteException {
        when(mRadioServiceManager.getServiceFollowingFromCache()).thenReturn(RESULT_OK);
        assertEquals(RESULT_OK, mRadioServiceInterface.getServiceFollowing());
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_setAf() throws RemoteException {
        when(mRadioServiceManager.setAf(RadioConstants.ONE_VALUE)).thenReturn(RESULT_OK);
        assertEquals(RESULT_OK, mRadioServiceInterface.setAf(RadioConstants.ONE_VALUE));
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_addRadioAnnouncementCallback() throws RemoteException {
        IRadioAnnouncementCallback iRadioAnnouncementCallback = mock(IRadioAnnouncementCallback.class);
        mRadioServiceInterface.addRadioAnnouncementCallback(iRadioAnnouncementCallback);
        verify(mRadioServiceManager,atLeastOnce()).registerAsyncAnnouncementCallBack(iRadioAnnouncementCallback);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_removeRadioAnnouncementCallback() throws RemoteException {
        IRadioAnnouncementCallback iRadioAnnouncementCallback = mock(IRadioAnnouncementCallback.class);
        mRadioServiceInterface.removeRadioAnnouncementCallback(iRadioAnnouncementCallback);
        verify(mRadioServiceManager,atLeastOnce()).unregisterAsyncAnnouncementCallBack(iRadioAnnouncementCallback);
    }

    /**
     * @brief Method to test phone call active status
     */
    @Test
    public void test_getMarketType() throws RemoteException {
        when(mRadioServiceManager.getMarketType()).thenReturn(RadioConstants.MarketType.MARKET_TYPE_APAC);
        assertEquals(RadioConstants.MarketType.MARKET_TYPE_APAC, mRadioServiceInterface.getMarketType());
    }


    /**
     * @brief Method to test getLinkMetadataInfo().
     */
    @Test
    public void test_getLinkMetadataInfo() throws RemoteException {
        mRadioServiceInterface.getLinkMetadataInfo();
    }


    /**
     * @brief Method to test getCurrentStationEpgList
     */
    @Test
    public void test_getCurrentStationEpgList() throws RemoteException {
        List<EpgInfo> vendorStatus = new ArrayList<>();
        when(mRadioFrameworkInterface.getCurrentStationEpgList()).thenReturn(vendorStatus);
        assertEquals(new ArrayList<>(vendorStatus), mRadioServiceInterface.getCurrentStationEpgList());
    }

    /**
     * @brief Method to test getCurrentTimeFormat
     */
    @Test
    public void test_getCurrentTimeFormat() throws RemoteException {
        int currentTime = 0;
        when(mRadioServiceInterface.getCurrentTimeFormat()).thenReturn(currentTime);
        Assert.assertSame(currentTime, mRadioServiceInterface.getCurrentTimeFormat());
    }

    /**
     * @brief Method to test getDabCurrentStationPosition
     */
    @Test
    public void test_getDabCurrentStationPosition() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        mRadioServiceInterface.getDabCurrentStationPosition();
    }

    /**
     * @brief Method to test getNextSource
     */
    @Test
    public void test_getNextSource() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        mRadioServiceInterface.getNextSource();
    }

    /**
     * @brief Method to test getPresetButtonPressStatu
     */
    @Test
    public void test_getPresetButtonPressStatus() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        mRadioServiceInterface.getPresetButtonPressStatus();
    }

    /**
     * @brief Method to test getMixedPresetCount.
     */
    @Test
    public void test_getMixedPresetCount() throws RemoteException {
        mRadioServiceInterface.getMixedPresetCount();
    }

    /**
     * @brief Method to test savePresetCount.
     */
    @Test
    public void test_savePresetCount() throws RemoteException {
        mRadioServiceInterface.savePresetCount(anyInt());
        verify(mRadioServiceManager, atLeastOnce()).savePresetCount(anyInt());
    }

    /**
     * @brief Method to test setNextSource.
     */
    @Test
    public void test_setNextSource() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        mRadioServiceInterface.setNextSource(RadioConstants.ONE_VALUE);
    }


    /**
     * @brief Method to test setPresetButtonPressStatus.
     */
    @Test
    public void test_setPresetButtonPressStatus() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        mRadioServiceInterface.setPresetButtonPressStatus(true);
    }


    /**
     * @brief Method to test getActiveButtonAction  null or not
     */
    @Test
    public void test_getActiveButtonAction() throws RemoteException {
        assertNotNull(mRadioServiceInterface.getActiveButtonAction());
    }

    /**
     * @brief Method to test getDisplayImageType  null or not
     */
    @Test
    public void test_getDisplayImageType() throws RemoteException {
        assertNotNull(mRadioServiceInterface.getDisplayImageType());
    }
}
