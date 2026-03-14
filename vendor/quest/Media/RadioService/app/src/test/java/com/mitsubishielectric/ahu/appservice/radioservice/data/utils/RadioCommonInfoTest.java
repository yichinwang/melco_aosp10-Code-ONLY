/*
 * @file      RadioCommonInfoTest.java
 * @brief     This class contains the Junit test case for RadioCommonInfoTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Harish Kumar K
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import static com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.STATUS_ERROR;
import static com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.STATUS_OK;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ActionTypes.ACTION_START;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.Band.BAND_DAB;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.Band.NONE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DiagMode.DIAG_MODE_DEALERMODE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.MarketType.MARKET_TYPE_APAC;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ProxiCountryCodeNorthAmerica.CANADA;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.isNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.VenderInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Null;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * @brief Junit Test class for RadioServiceInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioCommonInfo.class,
        DabManager.class,
        RadioObjectConverter.class,
        EPhoneCallState.class,
        LogUtility.class,
        ESystemState.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioCommonInfoTest {


    /**
     * Constant value to denote string physical id
     */
    public static final long PHYSICAL_ID_100 = 100L;

    /**
     * Constant value to denote string physical id
     */
    public static final long LOGICAL_ID_10L = 10L;

    /**
     * Constant value to denote string physical id
     */
    public static final int BAND_102 = 102;

    /**
     * Constant value to denote string TATION_INFO_FOR_DIAG
     */
    public static final String STATION_INFO_FOR_DIAG_FIELD_NAME = "mStationInfoForDiag";

    /**
     * Constant value to denote string EFRESH_LIST_STATUS_FIELD
     */
    public static final String REFRESH_LIST_STATUS_FIELD_NAME = "mRefreshListStatus";

    /**
     * Constant value to denote string PS_BAND
     */
    public static final String PS_BAND_FIELD_NAME = "mPsBand";

    /**
     * Constant value to denote string PS_FREQUENCY
     */
    public static final String PS_FREQUENCY_FIELD_NAME = "mPsFrequency";

    /**
     * Constant value to denote string PS_SERVICE
     */
    public static final String PS_SERVICE_ID_FIELD_NAME = "mPsServiceId";

    /**
     * Constant value to denote string ACTIVE_STATION_INFO
     */
    public static final String ACTIVE_STATION_INFO_FIELD_NAME = "mActiveStationInfo";

    /**
     * Constant value to denote string diag station info
     */
    public static final String STATION_INFO_FOR_DIAG_FILED_NAME = "mStationInfoForDiag";

    /**
     * Constant value to denote string diag station info
     */
    public static final String FIELD_SOURCE_TYPE = "mSourceType";

    /**
     * Constant value to denote string diag station info
     */
    public static final String FIELD_DIAG_ENG_MODE = "mDiagEngMode";

    /**
     * Constant value to denote field scan progress
     */
    public static final String FIELD_SET_SCAN_PROGRESS = "mScanProgress";

    /**
     * Constant value to denote sfield AM settings info
     */
    public static final String FIELD_AM_SETTING_INFO = "mAmSettingInfo";

    /**
     * Constant value to denote sfiled preset highlight index
     */
    public static final String FIELD_HIGHLIGHT_INDEX = "mHighlightIndex";

    /**
     * Constant value to denote Fm settings info
     */
    public static final String FIELD_FM_SETTING_INFO = "mFmSettingInfo";

    /**
     * Constant value to denote field servic connection status
     */
    public static final String FIELD_SERVICE_CONNECTION_STATUS = "mServiceConnectionStatus";

    /**
     * Constant value to denote the field announcement status.
     */
    public static final String FIELD_ANNOUNCEMENT_STATUS = "mAnnouncementStatus";

    /**
     * Constant value to denote the field market area.
     */
    public static final String FIELD_MARKET_AREA = "mMarketArea";

    /**
     * Constant value to denote the field vehicle model.
     */
    public static final String FIELD_VEHICLE_MODEL_STRING = "mVehicleModelString";

    /**
     * Constant value to denote the field announcement status.
     */
    public static final String CONST_VEHICLE_MODEL = "vehicleModel";

    /**
     * Constant value to denote the field country code.
     */
    public static final String FIELD_COUNTRY_CODE = "mCountryCode";

    /**
     * Constant value to denote the field call active status.
     */
    public static final String FIELD_CALL_ACTIVE_STATUS = "mCallActiveStatus";

    /**
     * Constant value to denote the field mute state.
     */
    public static final String FIELD_MUTE_STATE = "mMuteState";

    /**
     * Constant value to denote the field ongoing scan progress.
     */
    public static final String FIELD_SCAN_PROGRESS_ON_GOING = "mScanProgressOnGoing";

    /**
     * Constant value to denote the field Lowest preset Item.
     */
    public static final String FIELD_LOWEST_PRESET_ITEM = "mIsLowestPresetItem";

    /**
     * Constant value to denote the field Lowest preset Item.
     */
    public static final String FIELD_RADIO_STARTUP_SEQUENCE = "mIsRadioStartupSequence";

    /**
     * Constant value to denote the field Band Change.
     */
    public static final String FIELD_BAND_CHANGE = "mBandChange";

    /**
     * Constant value to denote the field Phone call active state.
     */
    public static final String FIELD_PHONE_CALL_ACTIVE_STATE = "mPhoneCallActiveState";

    /**
     * Constant value to denote the field action during announcement..
     */
    public static final String FIELD_ACTION_DURING_ANNOUNCEMENT = "mActionDuringAnnouncement";

    /**
     * Constant value to denote the field action during announcement..
     */
    public static final String FIELD_ACTION_PARAMS_DURING_ANNOUNCEMENT = "mActionParamsDuringAnnouncement";


    /**
     * Constant value to denote the field vender info.
     */
    public static final String FIELD_VENDER_INFO = "mVenderInfo";

    /**
     * Constant value to denote the field SWC Fast seek status.
     */
    public static final String FIELD_SWC_FAST_SEEK_STATUS = "mSwcFastSeekStatus";

    /**
     * Constant value to denote the field announcement status.
     */
    public static final String FIELD_PROFILE_SWITCHED_STATUS = "mProfileSwitchedStatus";

    /**
     * Constant value to denote the field Previous radio Band
     */
    public static final String FIELD_PREVIOUS_RADIO_BAND = "mPreviousRadioBand";

    /**
     * Constant value to denote the field announcement status.
     */
    public static final String CONST_STATION_NAME = "station_name";

    /**
     * Constant value to denote the field Tuned Preset station name
     */
    public static final String FIELD_TUNED_PRESET_STATION_NAME = "mTunedPresetStationName";

    /**
     * Constant value to denote the field DAB presence.
     */
    public static final String FIELD_DAB_PRESENCE = "mDabPresence";

    /**
     * Constant value to denote the field dab setting info
     */
    public static final String FIELD_DAB_SETTING_INFO = "mDabSettingInfo";

    /**
     * Constant value to denote the field SYSTEM_STATE.
     */
    public static final String FIELD_SYSTEM_STATE = "mSystemState";

    /**
     * Constant value to denote the field FIELD_AUDIO_REPETATION.
     */
    public static final String FIELD_AUDIO_REPETATION = "mAudioRepetition";

    /**
     * Constant value to denote the field FIELD_NEXTSOURCE.
     */
    public static final String FIELD_NEXTSOURCE = "mNextSource";

    /**
     * Constant value to denote the field FIELD_CANARCHITECTURE.
     */
    public static final String FIELD_CANARCHITECTURE = "mCanArchitecture";

    /**
     * Constant value to denote the field FIELD_ONAPPSTOP.
     */
    public static final String FIELD_ONAPPSTOP = "mIsOnAppStop";


    /**
     * Constant value to denote the field FIELD_PROFILE_INFO.
     */
    public static final String FIELD_PROFILE_INFO = "mCurrentProfileStationInfo";


    /**
     * Constant value to denote the field FIELD_SORT_MODE.
     */
    public static final String FIELD_SORT_MODE = "mSortMode";

    /**
     * Constant value to denote the field FIELD_HARD_KEY.
     */
    public static final String FIELD_HARD_KEY = "mIsHardKeyPressed";


    /**
     * Constant value to denote the field FIELD_LINKING_ENABLED.
     */
    public static final String FIELD_LINKING_ENABLED = "mIsLinkingEnabled";


    /**
     * Constant value to denote the field SHORT_NAME.
     */
    public static final String SHORT_NAME = "Short name";

    /**
     * Constant value to denote the field FIELD_TUNE_PRESET_SHORT_NAME.
     */
    public static final String FIELD_TUNE_PRESET_SHORT_NAME = "mTunedPresetStationShortName";


    /**
     * Constant value to denote the field FIELD_LINK_STATUS.
     */
    public static final String FIELD_LINK_STATUS = "mLinkStatus";


    /**
     * Constant value to denote the field FIELD_LAST_MODE.
     */
    public static final String FIELD_LAST_MODE = "mIsLastModeRestored";


    /**
     * Constant value to denote the field FIELD_PERSONAL_ACCOUNT_READY.
     */
    public static final String FIELD_PERSONAL_ACCOUNT_READY = "mIsRadioPersonalAccountReady";

    /**
     * Constant value to denote the field FIELD_PERSONAL_ACCOUNT_READY.
     */
    public static final String FIELD_DAB_PRESENCE_CHECK = "mDabPresenceUpdateStatusCheck";

    /**
     * Member variable for keeping the instance of RadioCommonInfo
     */
    @Mock
    RadioCommonInfo sRadioCommonInfo;

    /**
     * Member variable for keeping the instance of StationInfo
     */
    @Mock
    StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of MetaInfo
     */
    @Mock
    MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of RadioObjectConverter
     */
    @Mock
    private RadioObjectConverter mRadioObjectConverter;

    /**
     * Member variable for keeping the instance of RadioCommonInfo
     */
    RadioCommonInfo radioCommonInfo;

    /**
     * Member variable for keeping the instance of ServiceId
     */
    @Mock
    private DabManager mDabManager;

    /**
     * Member variable for keeping the instance of RadioCommonInfo
     */
    @Mock
    private RadioManager.ServiceId mServiceId;

    /**
     * Member variable for keeping the instance of StationIdInfo
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the instance of StationInfoForDiag
     */
    @Mock
    private StationInfoForDiag mStationInfoForDiag;

    /**
     * Member variable for keeping the instance of AmSettingInfo
     */
    @Mock
    private AmSettingInfo mAmSettingInfo;

    /**
     * Member variable for keeping the instance of AmSettingInfo
     */
    @Mock
    private FmSettingInfo mFmSettingInfo;

    /**
     * Member variable for keeping the instance of EPhoneCallState
     */
    private EPhoneCallState mEPhoneCallState;

    /**
     * Member variable for keeping the instance of EPhoneCallState
     */
    private ESystemState mESystemState;

    /**
     * Member variable for keeping the instance of EPhoneCallState
     */
    @Mock
    private VenderInfo mVenderInfo;

    /**
     * Member variable for keeping the instance of DabSettingInfo
     */
    @Mock
    private DabSettingInfo mDabSettingInfo;

    /**
     * Member variable for keeping the instance of ProgramInfo.
     */
    @Mock
    private RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameworkInterface;


    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    @NonNull
    RadioManager.EpgCalendar time;

    List<RadioManager.EpgInfo> epgInfo;

    List<EpgInfo> epgInfoList;

    @NonNull
    int[] actionParamsDuringAnnouncement;

    Collection<RadioAnnouncement> collection;

    Context context;

    List<RadioManager.ProgramInfo> fwStationList;

    RadioManager.ServiceId epgServiceId;

    /**
     * Method to setupTest.
     */
    @Before
    public void setUp() {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(DabManager.class);
        PowerMockito.mockStatic(RadioObjectConverter.class);
        PowerMockito.mockStatic(EPhoneCallState.class);
        mEPhoneCallState = mock(EPhoneCallState.class);

        PowerMockito.mockStatic(ESystemState.class);
        mESystemState = mock(ESystemState.class);

        when(RadioObjectConverter.getInstance()).thenReturn(mRadioObjectConverter);
        when(DabManager.getInstance()).thenReturn(mDabManager);
        radioCommonInfo = RadioCommonInfo.getInstance();

    }

    /**
     * @brief  Method to get the instance of RadioCommonInfo
     */
    @Test
    public void test_getInstance() throws Exception {
        RadioCommonInfo result = RadioCommonInfo.getInstance();
        assertNotNull(result);
    }

    /**
     * @brief Method to test  the instance of RadioCommonInfo is not null
     */
    @Test
    public void test_getInstanceNotNull() throws Exception {
        try {
            Field stepExprField = sRadioCommonInfo.getClass().getDeclaredField("sRadioCommonInfo");
            FieldSetter.setField(sRadioCommonInfo, stepExprField, sRadioCommonInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        RadioCommonInfo result = RadioCommonInfo.getInstance();
        assertNotNull(result);
    }

    /**
     * @brief Method to test  the getStationList
     */
    @Test
    public void test_getStationList() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_SOURCE_TYPE, RadioConstants.Band.BAND_AM);
        List<StationInfo> result = radioCommonInfo.getStationList();
        assertNotNull(result);
    }

    /**
     * @brief Method to test  the getStationList Band Fm
     */
    @Test
    public void test_getStationListBandFm() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField(FIELD_SOURCE_TYPE);
            FieldSetter.setField(radioCommonInfo, stepExprField,  RadioConstants.Band.BAND_FM);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        List<StationInfo> result = radioCommonInfo.getStationList();
        assertNotNull(result);
    }

    /**
     * @brief Method to test  the radioSettingsKindConstants
     */
    @Test
    public void test_radioSettingsKindConstants() throws Exception {
        int[] result = radioCommonInfo.radioSettingsKindConstants();
        assertNotNull(result);
    }

    /**
     * @brief Method to test  the getStationList else
     */
    @Test
    public void test_getStationListBandInvalid() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField(FIELD_SOURCE_TYPE);
            FieldSetter.setField(radioCommonInfo, stepExprField,  RadioConstants.Band.BAND_OFF);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        List<StationInfo> result = radioCommonInfo.getStationList();
    }

    /**
     *@brief  Method to test  the setStationList
     */
    @Test
    public void test_setStationList() throws Exception {
        radioCommonInfo.setStationList(Arrays.<StationInfo>asList(new StationInfo()),RadioConstants.Band.BAND_FM);
    }

    /**
     * @brief Method to test  the setStationList  Band Fm
     */
    @Test
    public void test_setStationListBandFm() throws Exception {
        radioCommonInfo.setStationList(Arrays.<StationInfo>asList(new StationInfo()),RadioConstants.Band.BAND_AM);
    }

    /**
     * @brief Method to test  the setStationList  Band else part
     */
    @Test
    public void test_setStationListBandNotValid() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField(FIELD_SOURCE_TYPE);
            FieldSetter.setField(radioCommonInfo, stepExprField,  RadioConstants.Band.BAND_OFF);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioCommonInfo.setStationList(Arrays.<StationInfo>asList(new StationInfo()),RadioConstants.Band.BAND_AM);
    }

    /**
     * @brief Method to test  the getBandMode
     */
    @Test
    public void testGetBandMode() throws Exception {
        when(mStationInfo.getBandMode()).thenReturn(0);
        int result = radioCommonInfo.getBandMode();
    }

    /**
     * @brief Method to test  the isRadioSource
     */
    @Test
    public void testIsRadioSource() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField(FIELD_SOURCE_TYPE);
            FieldSetter.setField(radioCommonInfo, stepExprField,RadioConstants.Band.BAND_FM );
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        boolean result = radioCommonInfo.isRadioSource();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test  the getCurrentStationInfo
     */
    @Test
    public void test_getCurrentStationInfo() throws Exception {
        radioCommonInfo.getCurrentStationInfo();
        assertNull(radioCommonInfo.getCurrentStationInfo());
    }

    /**
     * @brief Method to test  the setCurrentStationInfo
     */
    @Test
    public void test_setCurrentStationInfo() throws Exception {
        when(mStationInfo.getId()).thenReturn(mStationIdInfo);
        when(mRadioObjectConverter.convertToServiceIdInfo(mStationIdInfo)).thenReturn(mServiceId);
        when(mServiceId.getBand()).thenReturn(RadioConstants.THREE_VALUE);
        radioCommonInfo.setCurrentStationInfo(mStationInfo);
        assertNotNull(radioCommonInfo.getCurrentStationInfo());

    }

    /**
     * @brief Method to test  the getCurrentMetaData
     */
    @Test
    public void test_getCurrentMetaData() throws Exception {
        radioCommonInfo.getCurrentMetaData();
        assertNull(radioCommonInfo.getCurrentMetaData());
    }

    /**
     * @brief Method to test  the setCurrentMetaData
     */
    @Test
    public void test_setCurrentMetaData() throws Exception {
        try {
            Field stepExprField = sRadioCommonInfo.getClass().getDeclaredField("mMetaInfo");
            FieldSetter.setField(sRadioCommonInfo, stepExprField, mMetaInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioCommonInfo.setCurrentMetaData(mMetaInfo);
        assertNotNull(radioCommonInfo.getCurrentMetaData());
    }

    /**
     * @brief Method to test  the getFrameworkInterfaceId
     */
    @Test
    public void test_getFrameworkInterfaceId() throws Exception {
        radioCommonInfo.getFrameworkInterfaceId();
        assertNotNull(radioCommonInfo.getFrameworkInterfaceId());
    }

    /**
     * @brief Method to test  the setFrameworkInterfaceId
     */
    @Test
    public void test_setFrameworkInterfaceId() throws Exception {
        try {
            Field stepExprField = sRadioCommonInfo.getClass().getDeclaredField("mInterfaceId");
            FieldSetter.setField(sRadioCommonInfo, stepExprField, 0);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioCommonInfo.setFrameworkInterfaceId(0);
        assertNotNull(radioCommonInfo.getFrameworkInterfaceId());
    }

    /**
     * @brief Method to test  the getSeekProgress
     */
    @Test
    public void test_getSeekProgress() throws Exception {
        radioCommonInfo.getSeekProgress();
        assertNotNull(radioCommonInfo.getSeekProgress());
    }

    /**
     * @brief Method to test  the getTimeFormat
     */
    @Test
    public void test_getTimeFormat() throws Exception {
        radioCommonInfo.getTimeFormat();
        assertNotNull(radioCommonInfo.getTimeFormat());
    }

    /**
     * @brief Method to test  the getPhaseDiversityStatus
     */
    @Test
    public void test_getPhaseDiversityStatus() throws Exception {
        radioCommonInfo.getPhaseDiversityStatus();
        assertNotNull(radioCommonInfo.getPhaseDiversityStatus());
    }


    /**
     * @brief Method to test  the setSeekProgress
     */
    @Test
    public void test_setSeekProgress() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mSeekProgress");
            FieldSetter.setField(radioCommonInfo, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioCommonInfo.setSeekProgress(true);
        assertNotNull(radioCommonInfo.getSeekProgress());
    }

    /**
     * @brief Method to test  the getPresetIndex
     */
    @Test
    public void test_getPresetIndex() throws Exception {
        radioCommonInfo.getPresetIndex();
        assertNotNull(radioCommonInfo.getPresetIndex());
    }

    /**
     * @brief Method to test  the setPresetIndex
     */
    @Test
    public void test_setPresetIndex() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mPresetIndex");
            FieldSetter.setField(radioCommonInfo, stepExprField, 1);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioCommonInfo.setPresetIndex(0);
    }

    /**
     * @brief Method to test  the setTimeFormat
     */
    @Test
    public void test_setTimeFormat() {
        radioCommonInfo.setTimeFormat(Constants.INDEX_ONE);
    }

    /**
     * @brief Method to test  the setPhaseDiversityStatus
     */
    @Test
    public void test_setPhaseDiversityStatus() {
        radioCommonInfo.setPhaseDiversityStatus(Constants.INDEX_ONE);
    }


    /**
     * @brief Method to test  the setAnnouncementType
     */
    @Test
    public void test_setAnnouncementType() {
        radioCommonInfo.setAnnouncementType(Constants.INDEX_ONE);
    }

    /**
     * @brief Method to test  the getSourceType
     */
    @Test
    public void test_getSourceType() throws Exception {
        radioCommonInfo.getSourceType();
        assertNotNull(radioCommonInfo.getSourceType());
    }

    /**
     * @brief Method to test  the getAnnouncementType
     */
    @Test
    public void test_getAnnouncementType() throws Exception {
        radioCommonInfo.getAnnouncementType();
        assertNotNull(radioCommonInfo.getAnnouncementType());
    }

    /**
     * @brief Method to test  the setSourceType
     */
    @Test
    public void test_setSourceType() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField(FIELD_SOURCE_TYPE);
            FieldSetter.setField(radioCommonInfo, stepExprField, 1);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioCommonInfo.setSourceType(0);
    }

    /**
     * @brief Method to test  the getFastSeekProgress
     */
    @Test
    public void test_getFastSeekProgress() throws Exception {
        radioCommonInfo.getFastSeekProgress();
        assertNotNull(radioCommonInfo.getFastSeekProgress());
    }

    /**
     * @brief Method to test  the setSourceType
     */
    @Test
    public void test_setFastSeekProgress() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mFastSeekProgress");
            FieldSetter.setField(radioCommonInfo, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioCommonInfo.setFastSeekProgress(true);
    }

    /**
     * @brief Method to test  the isMediaHmiVisible
     */
    @Test
    public void test_isMediaHmiVisible() throws Exception {
        radioCommonInfo.isMediaHmiVisible();
        assertNotNull(radioCommonInfo.getFastSeekProgress());
    }

    /**
     * @brief Method to test  the setMediaHmiStatus
     */
    @Test
    public void test_setMediaHmiStatus() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mIsMediaHmiVisible");
            FieldSetter.setField(radioCommonInfo, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioCommonInfo.setMediaHmiStatus(true);
    }

    /**
     * @brief Method to test  the setMediaHmiStatus
     */
    @Test
    public void test_refreshListStatus() throws Exception {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mRefreshListStatus");
            FieldSetter.setField(radioCommonInfo, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertTrue(radioCommonInfo.getRefreshListStatus());
    }

    @Test
    public void test_convertToRadioServiceReturnValue_diagSResultuccess() {
        Assert.assertEquals(DIAG_REQUEST_RESULT_SUCCESS, radioCommonInfo.convertToRadioServiceReturnValue(STATUS_OK));
    }

    @Test
    public void test_convertToRadioServiceReturnValue_diagResult() {
        Assert.assertEquals(-1, radioCommonInfo.convertToRadioServiceReturnValue(-1));
    }

    @Test
    public void test_convertToRadioServiceReturnValue_statusBand() {
        Assert.assertEquals(-3, radioCommonInfo.convertToRadioServiceReturnValue(-22));
    }

    @Test
    public void test_convertToRadioServiceReturnValue_Deadobject() {
        Assert.assertEquals(-1, radioCommonInfo.convertToRadioServiceReturnValue(-32));
    }

    @Test
    public void test_convertToRadioServiceReturnValue_StatusTimedOut() {
        Assert.assertEquals(-1, radioCommonInfo.convertToRadioServiceReturnValue(-110));
    }

    @Test
    public void test_convertToRadioServiceReturnValue_StatusUnSuppoerted() {
        Assert.assertEquals(-5, radioCommonInfo.convertToRadioServiceReturnValue(-1000));
    }

    @Test
    public void test_convertToRadioServiceReturnValue_defaultValue() {
        Assert.assertEquals(-2000, radioCommonInfo.convertToRadioServiceReturnValue(-2000));
    }

    @Test
    public void test_convertToRadioServiceReturnValue_InvalidStatus() {
        Assert.assertEquals(-1, radioCommonInfo.convertToRadioServiceReturnValue(-38));
    }

    @Test
    public  void test_getDiagEngMod() {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mDiagEngMode");
            FieldSetter.setField(radioCommonInfo, stepExprField, 2);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(2, radioCommonInfo.getDiagEngModeStatus());
    }


    @Test
    public  void test_getScanProgress() {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mScanProgress");
            FieldSetter.setField(radioCommonInfo, stepExprField, 20);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(20, radioCommonInfo.getScanProgress());
    }

    @Test
    public void test_getRegionFromProxiCountryCode_VendorSouthAfrica() {
        radioCommonInfo.setCurrentRegion(1003);
        Assert.assertEquals(1003,radioCommonInfo.getRegionFromProxiCountryCode());
        Assert.assertEquals(1003, radioCommonInfo.mapCurrentRegion(RadioConstants.FssRegion
                .REGION_FSS_SOUTH_AMERICA));
    }

    @Test
    public void test_getRegionFromProxiCountryCode_VendorNorthAmerica() {
        radioCommonInfo.setCurrentRegion(1002);
        Assert.assertEquals(1002,radioCommonInfo.getRegionFromProxiCountryCode());
        Assert.assertEquals(1002, radioCommonInfo.mapCurrentRegion(RadioConstants.FssRegion
                .REGION_FSS_NORTH_AMERICA));
    }

    @Test
    public void test_isDifferentPriorityAnnouncement_forTrue() {
        AnnouncementInfo info = new AnnouncementInfo();
        info.setType(1000);
        AnnouncementInfo info2 = new AnnouncementInfo();
        info2.setType(1001);
        ArrayList<AnnouncementInfo> announcemnetInfo = new ArrayList<>();
        announcemnetInfo.add(info);
        announcemnetInfo.add(info2);
        Assert.assertTrue(radioCommonInfo.isDifferentPriorityAnnouncement(announcemnetInfo));

    }


    @Test
    public void test_isDifferentPriorityAnnouncement_forFalse() {
        AnnouncementInfo info = new AnnouncementInfo();
        info.setType(1005);
        AnnouncementInfo info2 = new AnnouncementInfo();
        info2.setType(1000);
        ArrayList<AnnouncementInfo> announcemnetInfo = new ArrayList<>();
        announcemnetInfo.add(info);
        announcemnetInfo.add(info2);
        Assert.assertTrue(radioCommonInfo.isDifferentPriorityAnnouncement(announcemnetInfo));

    }

@Test
public void test_getChannelMap(){
    assertNotNull(radioCommonInfo.getChannelMap(1005));
}

    @Test
    public void test_getChannelMap_VendorAustralia(){
        assertNotNull(radioCommonInfo.getChannelMap(1004));
    }

    @Test
    public void test_getChannelMap_VendorAmerica(){
        assertNotNull(radioCommonInfo.getChannelMap(1001));
    }


    @Test
    public void test_getPrimaryComponentinfoFromSecondaryStationInfo(){

        List<StationInfo> allStationInfo = new ArrayList<>();

        StationInfo stationInfo = new StationInfo();
        StationIdInfo info = new StationIdInfo();
        info.setPhysicalid(10);
        stationInfo.setId(info);

        allStationInfo.add(stationInfo);

        when(mDabManager.getStationInfoList()).thenReturn(allStationInfo);

        StationIdInfo stationIdInfo = new StationIdInfo();
        stationIdInfo.setPhysicalid(10);

        StationInfo secondaryStationInfo = new StationInfo();
        secondaryStationInfo.setPrimaryId(stationIdInfo);

        radioCommonInfo.getPrimaryComponentFromSecondaryStation(secondaryStationInfo);

    }

    @Test
    public void test_getActionDuringAnnouncement() {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mActionDuringAnnouncement");
            FieldSetter.setField(radioCommonInfo, stepExprField, 20);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        Assert.assertEquals(20, radioCommonInfo.getActionDuringAnnouncement());
    }


    @Test
    public void test_getSwcFastSeekStatus() {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mSwcFastSeekStatus");
            FieldSetter.setField(radioCommonInfo, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        Assert.assertTrue(radioCommonInfo.getSwcFastSeekStatus());
    }


    @Test
    public void test_isSameAnnouncement() {

        AnnouncementInfo oldInfo = new AnnouncementInfo();

        StationInfo oldStationInfo = new StationInfo();
        StationIdInfo oldStationIdInfo = new StationIdInfo();
        oldStationIdInfo.setPhysicalid(100);
        oldStationIdInfo.setLogicalid(200);
        oldStationIdInfo.setBand(90);
        oldStationInfo.setId(oldStationIdInfo);

        oldInfo.setStationInfo(oldStationInfo);

        AnnouncementInfo newInfo = new AnnouncementInfo();

        StationInfo newStationInfo = new StationInfo();
        StationIdInfo newStationIdInfo = new StationIdInfo();
        newStationIdInfo.setPhysicalid(100);
        newStationIdInfo.setLogicalid(200);
        newStationIdInfo.setBand(90);
        newStationInfo.setId(newStationIdInfo);

        newInfo.setStationInfo(newStationInfo);

        Assert.assertTrue(radioCommonInfo.isSameAnnouncement(oldInfo,newInfo));

    }

    @Test
    public void test_getAnnouncementIdForPTY_Alarm() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_RDS_PTY_ALARM,mServiceId);
    }

    /**
     * @brief Method to test  the announcement id for Traffic  alarm
     */
    @Test
    public void test_getAnnouncementIdForTraffic_Alarm() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_RDS_TRAFFIC,mServiceId);
    }

    /**
     * @brief Method to test  the announcement id for Dab alarm
     */
    @Test
    public void test_getAnnouncementIdForDab_Alarm() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 1);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_ALARM,mServiceId);
    }

    /**
     * @brief Method to test  the announcement id for Trafic Flash
     */
    @Test
    public void test_getAnnouncementIdForRoadtraficFlash() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH,mServiceId);
    }

    /**
     * @brief Method to test  the announcement id for Road transport flash.
     */
    @Test
    public void test_getAnnouncementIdForRoadtransportFlash() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH,mServiceId);
    }

    /**
     * @brief Method to test  the announcement id for Dab warning services .
     */
    @Test
    public void test_getAnnouncementIdForDabWarningServices() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE,mServiceId);
    }

    /**
     * @brief Method to test  the announcement id for Dab News flash.
     */
    @Test
    public void test_getAnnouncementIdForDabNewsFlash() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_NEWS_FLASH,mServiceId);
    }

    /**
     * @brief Method to test  the announcement id for Dab Weather flash.
     */
    @Test
    public void test_getAnnouncementIdForWeatherFlash() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH,mServiceId);
    }

    /**
     * @brief Method to test  the announcement for Dab event announcement.
     */
    @Test
    public void test_getAnnouncementIdForDabEventAnnouncement() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId( RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS,mServiceId);
    }

    /**
     * @brief Method to test  the announcement for Dab special event
     */
    @Test
    public void test_getAnnouncementIdForDabSpecialEvent() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT,mServiceId);
    }

    /**
     * @brief Method to test  the announcement for Dab program information
     */
    @Test
    public void test_getAnnouncementIdForDabProgramInformation() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION,mServiceId);
    }

    /**
     * @brief Method to test  the announcement for Dab sport event
     */
    @Test
    public void test_getAnnouncementIdForDabSportEvent() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_SPORT_REPORT,mServiceId);
    }

    /**
     * @brief Method to test  the announcement for Dab Financial event
     */
    @Test
    public void test_getAnnouncementIdForDabSFinancialEvent() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT,mServiceId);
    }

    /**
     * @brief Method to test  the announcement default case.
     */
    @Test
    public void test_getAnnouncementIdDefaultCase() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, 0);
        int result = radioCommonInfo.getAnnouncementId(RadioConstants.DEFAULT_VALUE,mServiceId);
    }

    /**
     * @brief Method to test  the stations are same.
     */
    @Test
    public void test_isSameStation() {
        Mockito.when(mServiceId.getPhysicalId()).thenReturn(PHYSICAL_ID_100);
        Mockito.when(mServiceId.getLogicalId()).thenReturn(LOGICAL_ID_10L);
        Mockito.when(mServiceId.getBand()).thenReturn(BAND_102);
        Mockito.when(sRadioCommonInfo.isRadioSource()).thenReturn(Boolean.TRUE);
        radioCommonInfo.isSameStation(mServiceId,mServiceId);
    }

    /**
     * @brief Method to test  the station index
     */
    @Test
    public void test_getCurrentStationIndex() {
        List<StationInfo> stationInfoList = new ArrayList<>();
        stationInfoList.add(mStationInfo);
        when(mDabManager.getStationInfoList()).thenReturn(stationInfoList);

        when(mStationInfo.getId()).thenReturn(mStationIdInfo);
        when(mStationIdInfo.getLogicalid()).thenReturn(LOGICAL_ID_10L);
        int result = radioCommonInfo.getCurrentStationIndex(mStationInfo,"");
        Assert.assertEquals(RadioConstants.DEFAULT_VALUE,result);
    }

    /**
     * @brief Method to test  the station index for seek
     */
    @Test
    public void test_getCurrentStationIndexForSeekUp() {
        List<StationInfo> stationInfoList = new ArrayList<>();
        stationInfoList.add(mStationInfo);
        stationInfoList.add(mStationInfo);
        stationInfoList.add(mStationInfo);
        when(mDabManager.getStationInfoList()).thenReturn(stationInfoList);
        when(mStationInfo.getId()).thenReturn(mStationIdInfo);
        StationInfo stationInfo = new StationInfo();
        stationInfo.setId(new StationIdInfo());
        when(mStationIdInfo.getLogicalid()).thenReturn(LOGICAL_ID_10L);
        int result = radioCommonInfo.getCurrentStationIndex(stationInfo,RadioConstants.SEEK_UP);
        Assert.assertEquals(RadioConstants.ZERO_VALUE,result);
    }

    /**
     * @brief Method to test  tactive station info
     */
    @Test
    public void test_getActiveStationInfo() {
        Whitebox.setInternalState(radioCommonInfo, ACTIVE_STATION_INFO_FIELD_NAME, mStationInfo);
        Assert.assertEquals(mStationInfo,radioCommonInfo.getActiveStationInfo());
    }


    /**
     * @brief Method to test  getPsServiceId method
     */
    @Test
    public void test_getPsServiceId() {
        Whitebox.setInternalState(radioCommonInfo, PS_SERVICE_ID_FIELD_NAME, mServiceId);
        Assert.assertEquals(mServiceId,radioCommonInfo.getPsServiceId());
    }


    /**
     * @brief Method to test  getPsFrequency method
     */
    @Test
    public void test_getPsFrequency() {
        Whitebox.setInternalState(radioCommonInfo, PS_FREQUENCY_FIELD_NAME, RadioConstants.THREE_VALUE);
        Assert.assertEquals(RadioConstants.THREE_VALUE,radioCommonInfo.getPsFrequency());
    }

    /**
     * @brief Method to test  getPsBand method
     */
    @Test
    public void test_getPsBand() {
        Whitebox.setInternalState(radioCommonInfo, PS_BAND_FIELD_NAME, RadioConstants.THREE_VALUE);
        Assert.assertEquals(RadioConstants.THREE_VALUE,radioCommonInfo.getPsBand());
    }

    /**
     * @brief Method to test  setRefreshListStatus method
     */
    @Test
    public void test_setRefreshListStatus() {
        radioCommonInfo.setRefreshListStatus(Boolean.TRUE);
        Assert.assertTrue(Whitebox.<Boolean>getInternalState(radioCommonInfo, REFRESH_LIST_STATUS_FIELD_NAME));
    }

    /**
     * @brief Method to test  getStationInfoForDiag method
     */
    @Test
    public void test_getStationInfoForDiag() {
        Whitebox.setInternalState(radioCommonInfo, STATION_INFO_FOR_DIAG_FIELD_NAME, mStationInfo);
        Assert.assertEquals(mStationInfo, radioCommonInfo.getStationInfoForDiag());
    }

    /**
     * @brief Method to test  getStationInfoForDiag method
     */
    @Test
    public void test_setStationInfoForDiag() {
        radioCommonInfo.setStationInfoForDiag(mStationInfoForDiag);
        Assert.assertEquals(mStationInfoForDiag, Whitebox.getInternalState(radioCommonInfo, STATION_INFO_FOR_DIAG_FILED_NAME));
    }

    /**
     * @brief Method to test  setting of DiagEngMode.
     */
    @Test
    public void test_setDiagEngModeStatus() {
        radioCommonInfo.setDiagEngModeStatus(DIAG_MODE_DEALERMODE);
        Assert.assertEquals(DIAG_MODE_DEALERMODE, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_DIAG_ENG_MODE));
    }


    /**
     * @brief Method to test  setting of scan progress.
     */
    @Test
    public void test_setScanProgress() {
        radioCommonInfo.setScanProgress(RadioConstants.TWO_VALUE);
        Assert.assertEquals(RadioConstants.TWO_VALUE, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_SET_SCAN_PROGRESS));
    }

    /**
     * @brief Method to test  getPresetHighlightIndex.
     */
    @Test
    public void test_getPresetHighlightIndex() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_HIGHLIGHT_INDEX, RadioConstants.TWO_VALUE);
        Assert.assertEquals(RadioConstants.TWO_VALUE, radioCommonInfo.getPresetHighlightIndex());
    }

    /**
     * @brief Method to test  setPresetHighlightIndex.
     */
    @Test
    public void test_setPresetHighlightIndex() {
        radioCommonInfo.setPresetHighlightIndex(RadioConstants.TWO_VALUE);
        Assert.assertEquals(RadioConstants.TWO_VALUE, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_HIGHLIGHT_INDEX));
    }


    /**
     * @brief Method to test  getAmSettingInfo.
     */
    @Test
    public void test_getAmSettingInfo() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_AM_SETTING_INFO, mAmSettingInfo);
        Assert.assertEquals(mAmSettingInfo, radioCommonInfo.getAmSettingInfo());
    }

    /**
     * @brief Method to test  setAmSettingInfo.
     */
    @Test
    public void test_setAmSettingInfo() {
        radioCommonInfo.setAmSettingInfo(mAmSettingInfo);
        Assert.assertEquals(mAmSettingInfo, Whitebox.getInternalState(radioCommonInfo, FIELD_AM_SETTING_INFO));
    }

    /**
     * @brief Method to test  getFmSettingInfo.
     */
    @Test
    public void test_getFmSettingInfo() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_FM_SETTING_INFO, mFmSettingInfo);
        Assert.assertEquals(mFmSettingInfo, radioCommonInfo.getFmSettingInfo());
    }

    /**
     * @brief Method to test  setFmSettingInfo.
     */
    @Test
    public void test_setFmSettingInfo() {
        radioCommonInfo.setFmSettingInfo(mFmSettingInfo);
        Assert.assertEquals(mFmSettingInfo, Whitebox.getInternalState(radioCommonInfo, FIELD_FM_SETTING_INFO));
    }

    /**
     * @brief Method to test  service connection status.
     */
    @Test
    public void test_getServiceConnectionStatus() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_SERVICE_CONNECTION_STATUS, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getServiceConnectionStatus());
    }

    /**
     * @brief Method to test  service connection status.
     */
    @Test
    public void test_setServiceConnectionStatus() {
        radioCommonInfo.setServiceConnectionStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE,  Whitebox.getInternalState(radioCommonInfo, FIELD_SERVICE_CONNECTION_STATUS));
    }

    /**
     * @brief Method to test setting of announcement status.
     * for brazil
     */
    @Test
    public void test_setAnnouncementStatus() {
        radioCommonInfo.setAnnouncementStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_ANNOUNCEMENT_STATUS));
    }

    /**
     * @brief Method to test fetching region from country proxi code.
     */
    @Test
    public void test_getRegionFromProxiCountryCode_VendorBrazil() {
        radioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        Assert.assertEquals(RadioConstants.Region.REGION_VENDOR_BRAZIL,
                radioCommonInfo.getRegionFromProxiCountryCode());
        Assert.assertEquals(1009, radioCommonInfo.mapCurrentRegion(RadioConstants.FssRegion
                .REGION_FSS_BRAZIL));
    }

    /**
     * @brief Method to test fetching region from country proxi code
     */
    @Test
    public void test_getRegionFromProxiCountryCode_VendorVatican() {
        radioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_EUROPE);
        Assert.assertEquals(RadioConstants.Region.REGION_VENDOR_EUROPE,
                radioCommonInfo.getRegionFromProxiCountryCode());
        Assert.assertEquals(1001, radioCommonInfo.mapCurrentRegion(RadioConstants.FssRegion
                .REGION_FSS_EUROPE));
    }


    /**
     * @brief Method to test fetching region from country proxi code
     */
    @Test
    public void test_getRegionFromProxiCountryCode_VendorAustralia() {
        radioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_AUSTRALIA);
        Assert.assertEquals(RadioConstants.Region.REGION_VENDOR_AUSTRALIA,
                radioCommonInfo.getRegionFromProxiCountryCode());
        Assert.assertEquals(1004, radioCommonInfo.mapCurrentRegion(RadioConstants.FssRegion
                .REGION_FSS_AUSTRALIA));
    }


    /**
     * @brief Method to test fetching region from country proxi code
     */
    @Test
    public void test_getRegionFromProxiCountryCode_VendorChina() {
        radioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_CHINA);
        Assert.assertEquals(RadioConstants.Region.REGION_VENDOR_CHINA,
                radioCommonInfo.getRegionFromProxiCountryCode());
        Assert.assertEquals(1007, radioCommonInfo.mapCurrentRegion(RadioConstants.FssRegion
                .REGION_FSS_CHINA));
    }

    /**
     * @brief Method to test fetching region from country proxi code
     */
    @Test
    public void test_getRegionFromProxiCountryCode_VendorJapan() {
        radioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_JAPAN);
        Assert.assertEquals(RadioConstants.Region.REGION_VENDOR_JAPAN,
                radioCommonInfo.getRegionFromProxiCountryCode());
        Assert.assertEquals(1006, radioCommonInfo.mapCurrentRegion(RadioConstants.FssRegion
                .REGION_FSS_JAPAN));
    }

    /**
     * @brief Method to test fetching region from country proxi code
     */
    @Test
    public void test_getRegionFromProxiCountryCode_VendorSouthKorea() {
        radioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA);
        Assert.assertEquals(RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA,
                radioCommonInfo.getRegionFromProxiCountryCode());
        Assert.assertEquals(1008, radioCommonInfo.mapCurrentRegion(RadioConstants.FssRegion
                .REGION_FSS_SOUTH_KOREA));
    }

    /**
     * @brief Method to test fetching region from country proxi code
     */
    @Test
    public void test_getRegionFromProxiCountryCode_VendorRow() {
        radioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_ROW);
        Assert.assertEquals(RadioConstants.Region.REGION_VENDOR_ROW,
                radioCommonInfo.getRegionFromProxiCountryCode());
        Assert.assertEquals(1005, radioCommonInfo.mapCurrentRegion(RadioConstants.FssRegion
                .REGION_FSS_ROW));
    }

    /**
     * @brief Method to test fetching market area
     */
    @Test
    public void test_getMarketArea() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_MARKET_AREA, MARKET_TYPE_APAC);
        Assert.assertEquals(MARKET_TYPE_APAC, radioCommonInfo.getMarketArea());
    }


    /**
     * @brief Method to test fetching market area
     */
    @Test
    public void test_setMarketArea() {
        radioCommonInfo.setMarketArea(MARKET_TYPE_APAC);
        Assert.assertEquals(MARKET_TYPE_APAC, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_MARKET_AREA));
    }

    /**
     * @brief Method to test fetching market area
     */
    @Test
    public void test_getVehicleModelString() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_VEHICLE_MODEL_STRING, CONST_VEHICLE_MODEL);
        Assert.assertEquals(CONST_VEHICLE_MODEL, radioCommonInfo.getVehicleModelString());
    }

    /**
     * @brief Method to test fetching market area
     */
    @Test
    public void test_setVehicleModelString() {
        radioCommonInfo.setVehicleModelString(CONST_VEHICLE_MODEL);
        Assert.assertEquals(CONST_VEHICLE_MODEL,  Whitebox.getInternalState(radioCommonInfo,FIELD_VEHICLE_MODEL_STRING ));
    }

    /**
     * @brief Method to test fetching country code
     */
    @Test
    public void test_getCountryCode() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_COUNTRY_CODE, CANADA);
        Assert.assertEquals(CANADA, radioCommonInfo.getCountryCode());
    }

    @Test
    public void test_getContext() throws Exception {
        radioCommonInfo.getContext();
    }

    @Test
    public void test_setContext() throws Exception {
        radioCommonInfo.setContext(context);
    }

    @Test (expected = NullPointerException.class)
    public void test_setFwStationList() throws Exception {
        radioCommonInfo.setFwStationList(fwStationList);
    }

    @Test
    public void test_getFwStationList() throws Exception {
        radioCommonInfo.getFwStationList();
    }

    @Test
    public void test_setEpgServiceId() throws Exception {
        radioCommonInfo.setEpgServiceId(epgServiceId);
    }

    /**
     * @brief Method to test configutring country code.
     */
    @Test
    public void test_setCountryCode() {
        radioCommonInfo.setCountryCode(CANADA);
        Assert.assertEquals(CANADA, (int) Whitebox.getInternalState(radioCommonInfo,FIELD_COUNTRY_CODE));
    }

    /**
     * @brief Method to test fetching call staus.
     */
    @Test
    public void test_getCallStatus() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_CALL_ACTIVE_STATUS, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getCallStatus());
    }


    /**
     * @brief Method to test fetching call staus.
     */
    @Test
    public void test_setCallStatus() {
        radioCommonInfo.setCallStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_CALL_ACTIVE_STATUS));
    }


    /**
     * @brief Method to test fetching call staus.
     */
    @Test
    public void test_setMuteState() {
        radioCommonInfo.setMuteState(RadioConstants.TWO_VALUE);
        Assert.assertEquals(RadioConstants.TWO_VALUE, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_MUTE_STATE));
    }

    /**
     * @brief Method to test scan progress.
     */
    @Test
    public void test_getScanProgressOnGoing() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_SCAN_PROGRESS_ON_GOING, RadioConstants.TWO_VALUE);
        Assert.assertEquals(RadioConstants.TWO_VALUE, radioCommonInfo.getScanProgressOnGoing());
    }

    /**
     * @brief Method to test scan progress.
     */
    @Test
    public void test_setScanProgressOnGoing() {
        radioCommonInfo.setScanProgressOnGoing(RadioConstants.TWO_VALUE);
        Assert.assertEquals(RadioConstants.TWO_VALUE, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_SCAN_PROGRESS_ON_GOING));
    }

    /**
     * @brief Method to check lowest preset items.
     */
    @Test
    public void test_setFindLowestHighlightIndexStatus() {
        radioCommonInfo.setFindLowestHighlightIndexStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_LOWEST_PRESET_ITEM));
    }

    /**
     * @brief Method to check configuring of band statys
     *
     */
    @Test
    public void test_setBandChangeStatus() {
        radioCommonInfo.setBandChangeStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_BAND_CHANGE));
    }


    /**
     * @brief Method to check configuring of band statys
     *
     */
    @Test
    public void test_getBandChangeStatus() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_BAND_CHANGE, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getBandChangeStatus());
    }

    /**
     * @brief Method to check lowest preset items.
     */
    @Test
    public void test_getFindLowestHighlightIndexStatus() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_LOWEST_PRESET_ITEM, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getFindLowestHighlightIndexStatus());
    }

    /**
     * @brief Method to check lowest preset items.
     */
    @Test
    public void test_getInitRadioStartupSeqStatus() {
        radioCommonInfo.getInitRadioStartupSeqStatus();
    }


    /**
     * @brief Method to test fetching active call state.
     */
    @Test
    public void test_getPhoneCallActiveStates() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_PHONE_CALL_ACTIVE_STATE, mEPhoneCallState);
        Assert.assertEquals(mEPhoneCallState, radioCommonInfo.getPhoneCallActiveState());
    }


    /**
     * @brief Method to test fetching active phonecall staus.
     */
    @Test
    public void test_setPhoneCallActiveStates() {
        radioCommonInfo.setPhoneCallActiveState(mEPhoneCallState);
        Assert.assertEquals(mEPhoneCallState, Whitebox.getInternalState(radioCommonInfo, FIELD_PHONE_CALL_ACTIVE_STATE));
    }


    /**
     * @brief Method to test  the announcement id for PTY  alarm
     */
    @Test
    public void test_getAnnouncementIdForOtherPTY_Alarm() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_RDS_PTY_ALARM,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM,result);
    }

    /**
     * @brief Method to test  the announcement id for Traffic  alarm
     */
    @Test
    public void test_getAnnouncementIdForOtherTraffic_Alarm() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_RDS_TRAFFIC,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_TRAFFIC,result);
    }

    /**
     * @brief Method to test  the announcement id for Dab alarm
     */
    @Test
    public void test_getAnnouncementIdForOtherDab_Alarm() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_ALARM,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM,result);
    }

    /**
     * @brief Method to test  the announcement id for Trafic Flash
     */
    @Test
    public void test_getAnnouncementIdForOtherRoadtraficFlash() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ROAD_TRAFFIC_FLASH,result);
    }

    /**
     * @brief Method to test  the announcement id for Road transport flash.
     */
    @Test
    public void test_getAnnouncementIdForOtherRoadtransportFlash() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_TRANSPORT_FLASH,result);
    }

    /**
     * @brief Method to test  the announcement id for Dab warning services .
     */
    @Test
    public void test_getAnnouncementIdForOtherDabWarningServices() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_WARNING_AND_SERVICE,result);
    }

    /**
     * @brief Method to test  the announcement id for Dab News flash.
     */
    @Test
    public void test_getAnnouncementIdForOtherDabNewsFlash() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_NEWS_FLASH,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_NEWS_FLASH,result);
    }

    /**
     * @brief Method to test  the announcement id for Dab Weather flash.
     */
    @Test
    public void test_getAnnouncementIdForOtherWeatherFlash() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_AREA_WEATHER_FLASH,result);
    }

    /**
     * @brief Method to test  the announcement for Dab event announcement.
     */
    @Test
    public void test_getAnnouncementIdForOtherDabEventAnnouncement() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId( RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_EVENT_ANNOUNCEMENTS,result);
    }

    /**
     * @brief Method to test  the announcement for Dab special event
     */
    @Test
    public void test_getAnnouncementIdForOtherDabSpecialEvent() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPECIAL_EVENT,result);
    }

    /**
     * @brief Method to test  the announcement for Dab program information
     */
    @Test
    public void test_getAnnouncementIdForOtherDabProgramInformation() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_PROGRAM_INFORMATION,result);
    }

    /**
     * @brief Method to test  the mapping of current station
     */
    @Test
    public void test_getCurrentRegion() {
        radioCommonInfo.setCurrentRegion(RadioConstants.FssRegion.REGION_FSS_EUROPE);
        int currentRegion = radioCommonInfo.getCurrentRegion();
        Assert.assertEquals(0, currentRegion);
    }

    /**
     * @brief Method to test  the announcement for Dab sport event
     */
    @Test
    public void test_getAnnouncementIdForOtherDabSportEvent() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_SPORT_REPORT,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPORT_REPORT,result);
    }

    /**
     * @brief Method to test  the announcement for Dab Financial event
     */
    @Test
    public void test_getAnnouncementIdForOtherDabSFinancialEvent() {
        when(sRadioCommonInfo.getActiveServiceId()).thenReturn(mServiceId);
        Whitebox.setInternalState(RadioCommonInfo.getInstance(), FIELD_SOURCE_TYPE, NONE);
        int result = radioCommonInfo.getAnnouncementId(RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT,mServiceId);
        Assert.assertEquals(RadioConstants.AnnouncementIds
                .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FIANANCIAL_REPORT,result);
    }

    /**
     * @brief Method to test fetching active phonecall staus.
     */
    @Test
    public void test_setActionDuringAnnouncement() {
        radioCommonInfo.setActionDuringAnnouncement(ACTION_START);
        Assert.assertEquals(ACTION_START, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_ACTION_DURING_ANNOUNCEMENT));
    }

    /**
     * @brief Method to test fetching active phonecall staus.
     */
    @Test
    public void test_getVenderInfo() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_VENDER_INFO, mVenderInfo);
        Assert.assertEquals(mVenderInfo,radioCommonInfo.getVenderInfo());
    }

    /**
     * @brief Method to test fetching active phonecall staus.
     */
    @Test
    public void test_setVenderInfo() {
        radioCommonInfo.setVenderInfo(mVenderInfo);
        Assert.assertEquals(mVenderInfo, Whitebox.getInternalState(radioCommonInfo, FIELD_VENDER_INFO));
    }

    /**
     * @brief Method to test fetching active phonecall staus.
     */
    @Test
    public void test_setSwcFastSeekStatus() {
        radioCommonInfo.setSwcFastSeekStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_SWC_FAST_SEEK_STATUS));
    }

    /**
     * @brief Method to test Profile switch status.
     */
    @Test
    public void test_getProfileSwitchedStatus() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_PROFILE_SWITCHED_STATUS, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE,radioCommonInfo.getProfileSwitchedStatus());
    }

    /**
     * @brief Method to test Profile switch status.
     */
    @Test
    public void test_setProfileSwitchedStatus() {
        radioCommonInfo.setProfileSwitchedStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_PROFILE_SWITCHED_STATUS));
    }

    /**
     * @brief Method to test previous radio band.
     */
    @Test
    public void test_getPreviousRadioBand() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_PREVIOUS_RADIO_BAND, BAND_DAB);
        Assert.assertEquals(BAND_DAB, radioCommonInfo.getPreviousRadioBand());
    }

    /**
     * @brief Method to test configuring previous band.
     */
    @Test
    public void test_setPreviousRadioBand() {
        radioCommonInfo.setPreviousRadioBand(BAND_DAB);
        Assert.assertEquals(BAND_DAB, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_PREVIOUS_RADIO_BAND));
    }



    /**
     * @brief Method to test configuring station name
     */
    @Test
    public void test_getTunedPresetStationName() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_TUNED_PRESET_STATION_NAME, CONST_STATION_NAME);
        Assert.assertEquals(CONST_STATION_NAME, radioCommonInfo.getTunedPresetStationName());
    }

    /**
     * @brief Method to test configuring DAB Presence
     */
    @Test
    public void test_getDabPresence() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_DAB_PRESENCE, Boolean.TRUE);
        Assert.assertEquals( Boolean.TRUE, radioCommonInfo.getDabPresence());
    }

    /**
     * @brief Method to test configuring DAB Presence
     */
    @Test
    public void test_setDabPresence() {
        radioCommonInfo.setDabPresence(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_DAB_PRESENCE));
    }

    /**
     * @brief Method to test configuring DAB Presence
     */
    @Test
    public void test_setDabSettingInfo() {
        radioCommonInfo.setDabSettingInfo(mDabSettingInfo);
        Assert.assertEquals(mDabSettingInfo, Whitebox.getInternalState(radioCommonInfo, FIELD_DAB_SETTING_INFO));
    }

    /**
     * @brief Method to test configuring DAB settings info
     */
    @Test
    public void test_getDabSettingInfo() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_DAB_SETTING_INFO, mDabSettingInfo);
        Assert.assertEquals(mDabSettingInfo, radioCommonInfo.getDabSettingInfo());
    }


    /**
     * @brief Method to test setting of system state value
     */
    @Test
    public void test_setSystemState() {
        radioCommonInfo.setSystemState(mESystemState);
        Assert.assertEquals(mESystemState, Whitebox.getInternalState(radioCommonInfo, FIELD_SYSTEM_STATE));
    }

    /**
     * @brief Method to test configuring DAB settings info
     */
    @Test
    public void test_getSystemState() {
        Whitebox.setInternalState(radioCommonInfo, FIELD_SYSTEM_STATE, mESystemState);
        Assert.assertEquals(mESystemState, radioCommonInfo.getSystemState());
    }

    /**
     * @brief Method to test invalid vendor for channel map.
     */
    @Test
    public void test_getChannelMap_InvalidVendor(){
        assertNotNull(radioCommonInfo.getChannelMap(RadioConstants.INVALID_VALUE));
    }

    /**
     * @brief Method to announcements which are different
     */
    @Test
    public void test_announcementsForDissimilar() {

        Assert.assertFalse(radioCommonInfo.isSameAnnouncement(null,null));
    }

    /**
     * @brief Method to test error in convertToRadioService function.
     */
    @Test
    public void test_convertToRadioServiceReturnValuError() {
        Assert.assertEquals(DIAG_REQUEST_RESULT_FAILED,
                radioCommonInfo.convertToRadioServiceReturnValue(STATUS_ERROR));
    }

    /**
     * @brief Method to test  getIsFmSupportedRegion
     */
    @Test
    public void testGetIsFmSupportedRegion() {
        boolean status = radioCommonInfo.getIsFmSupportedRegion();
        Assert.assertEquals(Boolean.TRUE, status);
    }

    /**
     * @brief Method to test  getIsRadioSetupSupported
     */
    @Test
    public void testGetIsRadioSetupSupported() {
        boolean status = radioCommonInfo.getIsRadioSetupSupported();
        Assert.assertEquals(Boolean.TRUE, status);
    }

    @Test
    public void testIsVehicleDT25() {
        boolean isVehicleDT25 = radioCommonInfo.isVehicleDT25();
        Assert.assertEquals(Boolean.FALSE, isVehicleDT25);
    }

    /**
     * @brief Method to test getEpgList
     */
    @Test
    public void test_getEpgList() {
        List<EpgInfo>  epgInfoList = radioCommonInfo.getEpgList();
        Assert.assertTrue(epgInfoList.isEmpty());
    }

    /**
     * @brief Method to test setEpgList
     */
    @Test
    public void test_setEpgList() {

        List<EpgInfo> epgInfoList = new ArrayList<>();
        EpgInfo epgInfo = PowerMockito.mock(EpgInfo.class);
        epgInfoList.add(epgInfo);
        sRadioCommonInfo.setEpgList(epgInfoList);
        verify(sRadioCommonInfo, times(RadioConstants.ONE_VALUE)).setEpgList(epgInfoList);
    }

    /**
     * @brief Method to test the getEpgServiceId
     */
    @Test
    public void test_getEpgServiceId() throws Exception {
        RadioManager.ServiceId serviceId;
        serviceId = radioCommonInfo.getEpgServiceId();
    }


    /**
     * @brief Method to test setActiveServiceId during linking.
     */
    @Test
    public void test_setActiveServiceId_linking() {
        when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(mProgramInfo);
        when(mProgramInfo.getServiceId()).thenReturn(mServiceId);
        radioCommonInfo.setActiveServiceId(mServiceId, true);

    }

    /**
     * @brief Method to test setActiveServiceId during linking when programInfo is null.
     */
    @Test
    public void test_setActiveServiceId_null() {
        when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(null);
        radioCommonInfo.setActiveServiceId(mServiceId, true);
    }

    /**
     * @brief Method to test setActiveServiceId without linking.
     */
    @Test
    public void test_setActiveServiceId() {
        radioCommonInfo.setActiveServiceId(mServiceId, false);
    }

    /**
     * @brief Method to test setClusterDisplayType.
     */
    @Test
    public void test_setClusterDisplayType() { radioCommonInfo.setClusterDisplayType(5); }

    /**
     * @brief Method to test getClusterDisplayType.
     */
    @Test
    public void test_getClusterDisplayType() {
        when(sRadioCommonInfo.getClusterDisplayType()).thenReturn(4);
        radioCommonInfo.getClusterDisplayType();
    }

    /**
     * @brief Method to test setModelYear.
     */
    @Test
    public void test_setModelYear() { radioCommonInfo.setModelYear(2); }

    /**
     * @brief Method to test getPresetCount.
     */
    @Test
    public void test_getPresetCount() {
        when(sRadioCommonInfo.getPresetCount()).thenReturn(22);
        radioCommonInfo.getPresetCount();
    }

    /**
     * @brief Method to test getModelYear.
     */
    @Test
    public void test_getModelYear() {
        when(sRadioCommonInfo.getModelYear()).thenReturn(22);
        radioCommonInfo.getModelYear();
    }

    /**
     * @brief Method to test getBandAmm.
     */
    @Test
    public void test_getBandAmm() {
        when(sRadioCommonInfo.getBandAmm()).thenReturn(22);
        radioCommonInfo.getBandAmm();
    }


    /**
     * @brief Method to test isRenegadeMca.
     */
    @Test
    public void test_isRenegadeMca() {
        when(sRadioCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.RENEGADE);
        when(sRadioCommonInfo.getModelYear()).thenReturn(22);
        radioCommonInfo.isRenegadeMca();
    }

    /**
     * @brief Method to test isRenegadeMca when vehicle is not renegade.
     */
    @Test
    public void test_isRenegadeMca_diff_vehicle() {
        when(sRadioCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.COMPASS);
        when(sRadioCommonInfo.getModelYear()).thenReturn(22);
        radioCommonInfo.isRenegadeMca();
    }

    /**
     * @brief Method to test isRenegadeMca when model year is less than MY22.
     */
    @Test
    public void test_isRenegadeMca_MY21() {
        when(sRadioCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.RENEGADE);
        when(sRadioCommonInfo.getModelYear()).thenReturn(21);
        radioCommonInfo.isRenegadeMca();
    }

    /**
     * @brief Method to test is363Or376WithTftDisplay.
     */
    @Test
    public void test_is363Or376WithTftDisplay() {
        when(sRadioCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.BUV);
        when(sRadioCommonInfo.getClusterDisplayType()).thenReturn(5);
        radioCommonInfo.is363Or376WithTftDisplay();
    }

    /**
     * @brief Method to test is363Or376WithTftDisplay for different vehicle model.
     */
    @Test
    public void test_not_is363Or376WithTftDisplay_diff_vehicle() {
        when(sRadioCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.RENEGADE);
        when(sRadioCommonInfo.getClusterDisplayType()).thenReturn(5);
        radioCommonInfo.is363Or376WithTftDisplay();
    }

    /**
     * @brief Method to test iis363Or376WithTftDisplay for not tft color display.
     */
    @Test
    public void test_not_is363Or376WithTftDisplay_not_color() {
        when(sRadioCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.FASTBACK);
        when(sRadioCommonInfo.getClusterDisplayType()).thenReturn(4);
        radioCommonInfo.is363Or376WithTftDisplay();
    }

    /**
     * @brief Method to test getTunedPresetStationShortName
     */
    @Test
    public void test_getTunedPresetStationShortName() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_TUNE_PRESET_SHORT_NAME, SHORT_NAME);
        Assert.assertEquals(SHORT_NAME, radioCommonInfo.getTunedPresetStationShortName());
    }

    /**
     * @brief Method to test getDabPresenceUpdateStatusCheck
     */
    @Test
    public void test_getDabPresenceUpdateStatusCheck() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_DAB_PRESENCE_CHECK, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getDabPresenceUpdateStatusCheck());
    }

    /**
     * @brief Method to test getRadioPersonalAccountStatus
     */
    @Test
    public void test_getRadioPersonalAccountStatus() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_PERSONAL_ACCOUNT_READY, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getRadioPersonalAccountStatus());
    }

    /**
     * @brief Method to test setDabPresenceUpdateStatusCheck
     */
    @Test
    public void test_setDabPresenceUpdateStatusCheck() {
        radioCommonInfo.setDabPresenceUpdateStatusCheck(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_DAB_PRESENCE_CHECK));
    }

    /**
     * @brief Method to test setRadioPersonalAccountStatus
     */
    @Test
    public void test_setRadioPersonalAccountStatus() {
        radioCommonInfo.setRadioPersonalAccountStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_PERSONAL_ACCOUNT_READY));
    }

    /**
     * @brief Method to test setIsLastModeRestored
     */
    @Test
    public void test_setIsLastModeRestored() {
        radioCommonInfo.setIsLastModeRestored(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_LAST_MODE));
    }

    /**
     * @brief Method to test setLinkStatus
     */
    @Test
    public void test_setLinkStatus() {
        radioCommonInfo.setLinkStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_LINK_STATUS));
    }

    /**
     * @brief Method to test getIsLastModeRestored
     */
    @Test
    public void test_getIsLastModeRestored() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_LAST_MODE, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getIsLastModeRestored());
    }

    /**
     * @brief Method to test getLinkStatus
     */
    @Test
    public void test_getLinkStatus() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_LINK_STATUS, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getLinkStatus());
    }

    /**
     * @brief Method to test getLinkEnableStatus
     */
    @Test
    public void test_getLinkEnableStatus() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_LINKING_ENABLED, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getLinkEnableStatus());
    }

    /**
     * @brief Method to test setHardKeyPressStatus
     */
    @Test
    public void test_setHardKeyPressStatus() {
        radioCommonInfo.setHardKeyPressStatus(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_HARD_KEY));
    }

    /**
     * @brief Method to test getHardKeyPressStatus
     */
    @Test
    public void test_getHardKeyPressStatus() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_HARD_KEY, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getHardKeyPressStatus());
    }

    /**
     * @brief Method to test getSortMode
     */
    @Test
    public void test_getSortMode() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_SORT_MODE, 1);
        Assert.assertEquals(RadioConstants.ONE_VALUE, radioCommonInfo.getSortMode());
    }

    /**
     * @brief Method to test getInternalState
     */
    @Test
    public void test_setSortMode() {
        radioCommonInfo.setSortMode(RadioConstants.ONE_VALUE);
        Assert.assertEquals(RadioConstants.ONE_VALUE, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_SORT_MODE));
    }

    /**
     * @brief Method to test getCurrentProfileStationInfo
     */
    @Test
    public void test_getCurrentProfileStationInfo() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_PROFILE_INFO, mStationInfo);
        Assert.assertEquals(mStationInfo, radioCommonInfo.getCurrentProfileStationInfo());
    }

    /**
     * @brief Method to test getInternalState
     */
    @Test
    public void test_setCurrentProfileStationInfo() {
        radioCommonInfo.setCurrentProfileStationInfo(mStationInfo);
        Assert.assertEquals(mStationInfo, Whitebox.getInternalState(radioCommonInfo, FIELD_PROFILE_INFO));
    }

    /**
     * @brief Method to test getIsAppStop
     */
    @Test
    public void test_getIsAppStop() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_ONAPPSTOP, Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, radioCommonInfo.getIsAppStop());
    }

    /**
     * @brief Method to test getInternalState
     */
    @Test
    public void test_setIsOnAppStop() {
        radioCommonInfo.setIsOnAppStop(Boolean.TRUE);
        Assert.assertEquals(Boolean.TRUE, Whitebox.getInternalState(radioCommonInfo, FIELD_ONAPPSTOP));
    }

    /**
     * @brief Method to test getCANArchitecture
     */
    @Test
    public void test_getCANArchitecture() throws Exception {
        int canArchitecture = radioCommonInfo.getCanArchitecture();
        Assert.assertEquals(RadioConstants.INVALID_VALUE, canArchitecture);
    }

    /**
     * @brief Method to test getInternalState
     */
    @Test
    public void test_setCANArchitecture() {
        radioCommonInfo.setCanArchitecture(RadioConstants.ONE_VALUE);
        Assert.assertEquals(RadioConstants.ONE_VALUE, radioCommonInfo.getCanArchitecture());
    }

    /**
     * @brief Method to test getNextSource
     */
    @Test
    public void test_getNextSource() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_NEXTSOURCE, RadioConstants.ONE_VALUE);
        Assert.assertEquals(RadioConstants.ONE_VALUE, radioCommonInfo.getNextSource());
    }

    /**
     * @brief Method to test getInternalState
     */
    @Test
    public void test_setNextSource() {
        radioCommonInfo.setNextSource(RadioConstants.ONE_VALUE);
        Assert.assertEquals(RadioConstants.ONE_VALUE, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_NEXTSOURCE));
    }

    /**
     * @brief Method to test getInternalState
     */
    @Test
    public void test_setAudioRepetition() {
        radioCommonInfo.setAudioRepetition(RadioConstants.ONE_VALUE);
        Assert.assertEquals(RadioConstants.ONE_VALUE, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_AUDIO_REPETATION));
    }

    /**
     * @brief Method to test getAudioRepetition
     */
    @Test
    public void test_getAudioRepetition() throws Exception {
        Whitebox.setInternalState(radioCommonInfo, FIELD_AUDIO_REPETATION, RadioConstants.ONE_VALUE);
        Assert.assertEquals(RadioConstants.ONE_VALUE, radioCommonInfo.getAudioRepetition());
    }

    /**
     * @brief Method to test isGen3BaseModel invalid case.
     */
    @Test
    public void test_isGen3BaseModel_false() {
        radioCommonInfo.isGen3BaseModel(new String[]{"Compass"});
        Assert.assertEquals(false, radioCommonInfo.isGen3BaseModel(new String[]{"Compass"}));
    }

    /**
     * @brief Method to test isGen3BaseModel valid case.
     */
    @Test
    public void test_isGen3BaseModel_true() {
        radioCommonInfo.isGen3BaseModel(new String[]{"DT"});
        Assert.assertEquals(false, radioCommonInfo.isGen3BaseModel(new String[]{"DT"}));
    }

    /**
     * @brief Method to test getActiveButtonAction.
     */
    @Test
    public void test_getActiveButtonAction() {
        assertNotNull(radioCommonInfo.getActiveButtonAction());
    }
    /**
     * @brief Method to test setActiveButtonAction.
     */
    @Test
    public void test_setActiveButtonAction() {
        radioCommonInfo.setActiveButtonAction(RadioConstants.ActiveButtonAction.NO_ACTION);
        assertNotNull(radioCommonInfo.getActiveButtonAction());
    }

    /**
     * @brief Method to test  the current station index
     */
    @Test
    public void test_getCurrentIndex() {
        List<StationInfo> stationInfoList = new ArrayList<>();
        stationInfoList.add(mStationInfo);
        when(mDabManager.getStationInfoList()).thenReturn(stationInfoList);

        when(mStationInfo.getId()).thenReturn(mStationIdInfo);
        when(mStationIdInfo.getLogicalid()).thenReturn(LOGICAL_ID_10L);
        int result = radioCommonInfo.getCurrentIndex(mStationInfo);
        Assert.assertEquals(RadioConstants.DEFAULT_VALUE,result);
    }

    @Test
    public void test_setTunerInitConnectStatus() throws Exception {
        radioCommonInfo.setTunerInitConnectStatus(true);
    }

    @Test
    public void test_isTunerInitConnectStatus() throws Exception {
        radioCommonInfo.isTunerInitConnectStatus();
    }

    @Test (expected = NullPointerException.class)
    public void test_setOffset() throws Exception {
        radioCommonInfo.setOffset(time);
    }

    @Test
    public void test_convertEpgList() throws Exception {
        radioCommonInfo.convertEpgList(epgInfo);
    }

    @Test
    public void test_setEpgList1() throws Exception {
        radioCommonInfo.setEpgList(epgInfoList);
    }

    @Test
    public void test_getDabCurrentStationPosition() throws Exception {
        radioCommonInfo.getDabCurrentStationPosition();
    }

    /**
     * @brief Method to test fetching active phonecall staus.
     */
    @Test (expected = NullPointerException.class)
    public void test_setActionParamsDuringAnnouncement() {
        radioCommonInfo.setActionParamsDuringAnnouncement(actionParamsDuringAnnouncement);
        Assert.assertEquals(actionParamsDuringAnnouncement, (int) Whitebox.getInternalState(radioCommonInfo, FIELD_ACTION_PARAMS_DURING_ANNOUNCEMENT));
    }

    @Test (expected = NullPointerException.class)
    public void test_getActionParamsDuringAnnouncement() {
        try {
            Field stepExprField = radioCommonInfo.getClass().getDeclaredField("mActionParamsDuringAnnouncement");
            FieldSetter.setField(radioCommonInfo, stepExprField, 20);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioCommonInfo.getActionParamsDuringAnnouncement();
    }

    @Test
    public void test_storeAnnouncements() throws Exception {
        radioCommonInfo. storeAnnouncements(collection);
    }
}
