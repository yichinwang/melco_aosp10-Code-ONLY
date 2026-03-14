/**
 * @file      RadioFrameworkInterfaceAutoTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth R
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.icu.text.Transliterator;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.PtyInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.ProfileManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioLogoManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTunerDiag;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DeviceReadData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        Bitmap.class,
        RadioObjectConverter.class,
        RadioLogoManager.class,
        RadioStationListSortCommon.class,
        RadioStationListSortCommon.ServiceNameSort.class,
        RadioStationListSortCommon.ComponentLabelSort.class,
        RadioCommonInfo.class,RadioServiceManager.class,
        RadioFrameworkListener.class,
        Transliterator.class,
        RadioFrameworkDiagEngListener.class,
        RadioFrameworkInterface.class,
        RadioMetadata.class,
        DatabaseManager.class,
        RadioAnnouncement.class,
        RadioAudioManager.class,
        ProfileManager.class,
        RadioManager.class,
        RadioManager.AmBandDescriptor.class,
        RadioManager.FmBandDescriptor.class,
        RadioManager.DabBandDescriptor.class,
        RadioManager.ModuleProperties.class,
        RadioManager.VariantCoding.class,
        VehicleFuncServiceManager.class,
        RadioServiceManager.class,
        LogUtility.class,
        RadioBandManager.class})

public class RadioFrameworkInterfaceAutoTest {

    /**
     * Constant value to denote int RESULT_OK.
     */
    public static final int RESULT_OK = 0;

    /**
     * Constant value to denote string short name.
     */
    public static final String STRING_SHORT_NAME = "short_name";

    /**
     * Constant value to denote string Dab component name.
     */
    public static final String STRING_DAB_COMPONENT_NAME = "dab_component_name";

    /**
     * Constant value to denote field announcemnt pending
     */
    public static final String FIELD_IS_ANNOUNCEMENT_PENDING = "mIsAnnouncementPending";

    /**
     * Constant value to denote field IS_ANNOUNCEMENT_PLAYING
     */
    public static final String FIELD_IS_ANNOUNCEMENT_PLAYING = "mIsAnnouncementPlaying";

    /**
     * Constant value to field RADIO_MANAGER
     */
    public static final String FIELD_RADIO_MANAGER = "mRadioManager";

    /**
     * Constant value to string SERVICE_NAME.
     */
    public static final String STRING_SERVICE_NAME = "service_name";

   

    /**
     * Constant value to denote method name GET_AM_BAND_DESCRIPTOR .
     */
    public static final String METHOD_GET_DAB_BAND_DESCRIPTOR = "getDabBandDescriptor";

    /**
     * Constant value to denote method name AM_BAND_DESCRIPTOR .
     */
    public static final String METHOD_GET_AM_BAND_DESCRIPTOR = "getAmBandDescriptor";

    /**
     * Constant value to denote method name FM_BAND_DESCRIPTOR.
     */
    public static final String METHOD_GET_FM_BAND_DESCRIPTOR = "getFmBandDescriptor";

    /**
     * Constant value to denote method name GET_BROADCAST_PROPERTIES.
     */
    public static final String METHOD_GET_BROADCAST_PROPERTIES = "getBroadcastProperties";

    /**
     * Constant value to denote method name GET_ENABLED_META_DATA_VALUES .
     */
    public static final String METHOD_GET_ENABLED_META_DATA_VALUES = "getEnabledMetaDataValues";

    /**
     * Constant value to denote method name GET_LAST_MARKET.
     */
    public static final String METHOD_GET_LAST_MARKET = "getLastMarket";

    /**
     * Constant value to denote method name CONVERT_LIST_FOR_HMI.
     */
    public static final String METHOD_CONVERT_LIST_FOR_HMI = "convertListForHmi";

    /**
     * Constant value to denote method name UPDATE_IGNORED_LIST.
     */
    public static final String METHOD_UPDATE_IGNORED_LIST = "updateIgnoredList";

    /**
     * Constant value to denote method name FILTER_NEW_ANNOUNCEMENTS.
     */
    public static final String METHOD_FILTER_NEW_ANNOUNCEMENTS = "filterNewAnnouncements";

    /**
     * Constant value to denote method name MANAGE_NEW_ANNOUNCEMENT.
     */
    public static final String METHOD_MANAGE_NEW_ANNOUNCEMENT = "manageNewAnnouncement";

    /**
     * Constant value to denote method name MANAGE_PENDING_ANNOUNCEMENT.
     */
    public static final String METHOD_MANAGE_PENDING_ANNOUNCEMENT = "managePendingAnnouncement";

    /**
     * Constant value to denote Field name PENDING_ANNOUNCEMENT.
     */
    public static final String FIELD_PENDING_ANNOUNCEMENT = "mPendingAnnouncement";

    /**
     * Constant value to denote Field name PLAY_ANNOUNCEMENT_ALERT.
     */
    public static final String FIELD_PLAY_ANNOUNCEMENT_ALERT = "playAnnouncementAlert";

    /**
     * Constant value to denote Field name RADIO_HANDLER.
     */
    public static final String FIELD_RADIO_HANDLER = "mRadioHandler";

    /**
     * Constant value to denote param name ADD_PLAYING_ANNOUNCEMENT_TO_IGNORED_LIST.
     */
    public static final String PARAM_ADD_PLAYING_ANNOUNCEMENT_TO_IGNORED_LIST = "addPlayingAnnouncementToIgnoredList";

    /**
     * Constant value to denote Field name IGNORED_ANNOUNCEMENT_LIST.
     */
    public static final String FIELD_IGNORED_ANNOUNCEMENT_LIST = "mIgnoredAnnouncementList";

    /**
     * Constant value to denote int FOUR_VALUE.
     */
    public static final int FOUR_VALUE = 4;

    /**
      * Constant for keeping the fify0ne value
     */
    public static final int FIFTY_ONE = 51;

    /**
     * Constant for keeping the NINTY THREE value
     */
    public static final int NINTY_THREE = 93;

    /**
     * Constant value to denote string  EMPTY_STRING.
     */
    public static final String EMPTY_STRING = "";
    public static final String FIELD_STATION_LIST = "mStationList";

    /**
     * Member variable for keeping the instance of sRadioFrameWorkInstance.
     */
    @Mock
    RadioFrameworkInterface sRadioFrameWorkInstance;

    /**
     * Member variable for keeping the instance of mLogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    VehicleFuncServiceManager mVehicleFuncServiceManager;


    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    @Mock
    private RadioServiceManager mRadioServiceManager;


    /**
     * Member variable for keeping the instance of ProfileManager.
     */
    @Mock
    private ProfileManager mProfileManager;

    /**
     * Member variable for keeping the instance of mRadioTuner.
     */
    @Mock
    RadioTuner mRadioTuner;

    /**
     * Member variable for keeping the instance of mRadioTunerDiag.
     */
    @Mock
    RadioTunerDiag mRadioTunerDiag;

    /**
     * Member variable for keeping the instance of mRadioManager.
     */
    @Mock
    RadioManager mRadioManager;

    /**
     * Member variable for keeping the instance of Transliterator.
     */
    @Mock
    Transliterator mTransliterator;

    /**
     * Member variable for keeping the instance of mSourceNotifications.
     */
    @Mock
    SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of RadioManager.ProgramInfo.
     */
    @Mock
    RadioManager.ProgramInfo mInfo;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    RadioManager.ServiceId mServiceId;

    /**
     * Member variable for keeping the instance of mContext.
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of mPlayingAnnouncement.
     */
    @Mock
    AnnouncementInfo mPlayingAnnouncement;

    /**
     * Member variable for keeping the instance of mPendingAnnouncement.
     */
    @Mock
    AnnouncementInfo mPendingAnnouncement;

    /**
     * Member variable for keeping the instance of mRadioEngModeNotifications.
     */
    @Mock
    RadioDiagEngModeNotifications mRadioEngModeNotifications;

    /**
     * Member variable for keeping the instance of mIgnoredAnnouncementList.
     */
    @Mock
    List<AnnouncementInfo> mIgnoredAnnouncementList;

    /**
     * Member variable for keeping the instance of mRadioTunerConnection.
     */
    @Mock
    ServiceConnection mRadioTunerConnection;

    /**
     * Member variable for keeping the instance of radioFrameworkInterface.
     */
    @InjectMocks
    RadioFrameworkInterface radioFrameworkInterface;

    /**
     * Member variable for keeping the instance of radioFrameworkInterface.
     */
    @Mock
    private AnnouncementSettingInfo mAnnouncementSettingInfo;

    /**
     * Member variable for keeping the instance of RadioObjectConverter.
     */
    @Mock
    private RadioObjectConverter mRadioObjectConverter;

    /**
     * Member variable for keeping the instance of RadioCommonInfo.
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of onAnnouncementUpdatedListener.
     */
    @Mock
    private RadioAnnouncement.onAnnouncementUpdatedListener mOnAnnouncementUpdatedListener;

    /**
     * Member variable for keeping the instance of MetaInfo.
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of DiagHistoricalData.
     */
    @Mock
    private RadioManager.DiagHistoricalData mDiagHistoricalData;

    /**
     * Member variable for keeping the instance of DiagDabSignalQuality.
     */
    @Mock
    private RadioManager.DiagDabSignalQuality mDiagDabSignalQuality;

    /**
     * Member variable for keeping the instance of DiagFmSignalQuality.
     */
    @Mock
    private RadioManager.DiagFmSignalQuality mDiagFmSignalQuality;

    /**
     * Member variable for keeping the instance of mRadioFrameworkListener.
     */
    @Mock
    private RadioFrameworkListener mRadioFrameworkListener;

    /**
     * Member variable for keeping the instance of RadioFrameworkDiagEngListener.
     */
    @Mock
    private RadioFrameworkDiagEngListener mRadioFrameworkDiagEngListener;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameworkInterface;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of ProgramInfo
     * */
    @Mock
    private RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private RadioMetadata mRadioMetadata;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private DatabaseManager mDatabaseManager;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private PtyInfo mPtyInfo;

    /**
     * Member variable for keeping the instance of mServiceId.
     */

    private  RadioAnnouncement mRadioAnnouncement;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private  AnnouncementInfo mAnnouncementInfo;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private RadioManager.AmBandDescriptor mAmBandDescriptor;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private RadioManager.FmBandDescriptor mFmBandDescriptor;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private RadioManager.DabBandDescriptor mDabBandDescriptor;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private RadioManager.ModuleProperties mModuleProperties;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private RadioManager.VariantCoding mVariantCoding;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private SharedPreferences mSharedPreferences;

   

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mGetBandDescriptorMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mGetAmBandDescriptorMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mGetFmBandDescriptorMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mGetBroadcastPropertiesMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mGetEnabledMetaDataMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mGetLastMarketMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mConvertListForHmiMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mUpdateIgnoredList;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mFilterNewAnnouncementMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mManageNewAnnouncementMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mPlayAnnouncementAlertMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    private Method mManagePendingAnnouncementMethod;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private RadioLogoManager mRadioLogoManager;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private RadioBandManager mRadioBandManager;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    private RadioAudioManager mRadioAudioManager;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(VehicleFuncServiceManager.class);
        when(VehicleFuncServiceManager.getInstance()).thenReturn(mVehicleFuncServiceManager);

        PowerMockito.mockStatic(RadioServiceManager.class);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        PowerMockito.mockStatic(RadioStationListSortCommon.class);
        mGetBandDescriptorMethod = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_GET_DAB_BAND_DESCRIPTOR);
        mGetBandDescriptorMethod.setAccessible(true);

        mGetAmBandDescriptorMethod = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_GET_AM_BAND_DESCRIPTOR);
        mGetAmBandDescriptorMethod.setAccessible(true);

        mGetFmBandDescriptorMethod = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_GET_FM_BAND_DESCRIPTOR);
        mGetFmBandDescriptorMethod.setAccessible(true);

        mGetBroadcastPropertiesMethod = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_GET_BROADCAST_PROPERTIES);
        mGetBroadcastPropertiesMethod.setAccessible(true);

        mGetEnabledMetaDataMethod = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_GET_ENABLED_META_DATA_VALUES);
        mGetEnabledMetaDataMethod.setAccessible(true);

        mGetLastMarketMethod = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_GET_LAST_MARKET);
        mGetLastMarketMethod.setAccessible(true);


        mUpdateIgnoredList = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_UPDATE_IGNORED_LIST,List.class);
        mUpdateIgnoredList.setAccessible(true);

        mFilterNewAnnouncementMethod = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_FILTER_NEW_ANNOUNCEMENTS,List.class);
        mFilterNewAnnouncementMethod.setAccessible(true);

        mManageNewAnnouncementMethod = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_MANAGE_NEW_ANNOUNCEMENT,List.class);
        mManageNewAnnouncementMethod.setAccessible(true);

        mManagePendingAnnouncementMethod = RadioFrameworkInterface.class.getDeclaredMethod(METHOD_MANAGE_PENDING_ANNOUNCEMENT,List.class);
        mManagePendingAnnouncementMethod.setAccessible(true);

        mPlayAnnouncementAlertMethod = RadioFrameworkInterface.class.getDeclaredMethod(FIELD_PLAY_ANNOUNCEMENT_ALERT,int.class);
        mPlayAnnouncementAlertMethod.setAccessible(true);


        //Fix for stub issue in RadioFrameworkListener.
        PowerMockito.mockStatic(RadioFrameworkListener.class);
        when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);
        suppress(MemberMatcher.constructor(RadioFrameworkListener.class));

        //Fix for stub issue in RadioFrameworkDiagEngListener
        PowerMockito.mockStatic(RadioFrameworkDiagEngListener.class);
        when(RadioFrameworkDiagEngListener.getInstance()).thenReturn(mRadioFrameworkDiagEngListener);
        suppress(MemberMatcher.constructor(RadioFrameworkDiagEngListener.class));

        PowerMockito.mockStatic(RadioObjectConverter.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);

        when(RadioObjectConverter.getInstance()).thenReturn(mRadioObjectConverter);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getPsServiceId()).thenReturn(mServiceId);
        when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(mStationInfo);

        PowerMockito.mockStatic(RadioLogoManager.class);
        PowerMockito.mockStatic(RadioStationListSortCommon.ServiceNameSort.class);
        PowerMockito.mockStatic(RadioStationListSortCommon.ComponentLabelSort.class);
        suppress(constructor(RadioStationListSortCommon.ServiceNameSort.class));
        suppress(constructor(RadioStationListSortCommon.ComponentLabelSort.class));
        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);

        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);

        PowerMockito.mockStatic(RadioFrameworkInterface.class);
        when(RadioFrameworkInterface.getInstance()).thenReturn(radioFrameworkInterface);

        PowerMockito.mockStatic(RadioBandManager.class);
        when(RadioBandManager.getInstance()).thenReturn(mRadioBandManager);

        when(mProgramInfo.getServiceId()).thenReturn(mServiceId);
        when(mProgramInfo.getPrimaryServiceId()).thenReturn(mServiceId);
        RadioMetadata radioMetadata = PowerMockito.mock(RadioMetadata.class);
        when(mProgramInfo.getMetadata()).thenReturn(radioMetadata);
        when(radioMetadata.getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn(STRING_SHORT_NAME);
        when(radioMetadata.getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME)).thenReturn(STRING_DAB_COMPONENT_NAME);

        PowerMockito.mockStatic(DatabaseManager.class);
        when(DatabaseManager.getDatabaseManagerInstance()).thenReturn(mDatabaseManager);
        when(mDatabaseManager.getPtyInfo(anyInt())).thenReturn(mPtyInfo);

        mRadioAnnouncement = PowerMockito.mock(RadioAnnouncement.class);

        PowerMockito.whenNew(RadioManager.AmBandDescriptor.class).withAnyArguments().thenReturn(mAmBandDescriptor);
        PowerMockito.whenNew(RadioManager.FmBandDescriptor.class).withAnyArguments().thenReturn(mFmBandDescriptor);
        PowerMockito.whenNew(RadioManager.DabBandDescriptor.class).withAnyArguments().thenReturn(mDabBandDescriptor);

        PowerMockito.mockStatic(RadioManager.class);
        when(RadioManager.getInstance()).thenReturn(mRadioManager);
        when(mRadioManager.getProperties()).thenReturn(mModuleProperties);
        when(mModuleProperties.getVariantCoding()).thenReturn(mVariantCoding);

        when(mVariantCoding.getAm()).thenReturn(mAmBandDescriptor);
        when(mVariantCoding.getFm()).thenReturn(mFmBandDescriptor);
        when(mVariantCoding.getDab()).thenReturn(mDabBandDescriptor);

        when(mContext.getSharedPreferences(RadioConstants.PREF_RADIO, Context.MODE_PRIVATE)).thenReturn(mSharedPreferences);

        PowerMockito.whenNew(RadioManager.ServiceId.class).withAnyArguments().thenReturn(mServiceId);


    }

    /**
     * @brief Method to test GetInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        RadioFrameworkInterface result = RadioFrameworkInterface.getInstance();
        Assert.assertEquals(radioFrameworkInterface, result);
    }

    /**
     * @brief Method to test Close
     */
    @Test
    public void testClose() throws Exception {
        radioFrameworkInterface.close();
    }

    /**
     * @brief Method to test SetBand
     */
    @Test
    public void testSetBand() throws Exception {
        int result = radioFrameworkInterface.setBand(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test Tune
     */
    @Test
    public void testTune() throws Exception {
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.TRUE);
        int result = radioFrameworkInterface.tune(0, 0, 0);
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Method to test Tune4
     */
    @Test
    public void testTune4() throws Exception {
        int result = radioFrameworkInterface.tune(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test Seek
     */
    @Test
    public void testSeek() throws Exception {
        int result = radioFrameworkInterface.seek(0, true, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test Scan
     */
    @Test
    public void testScan() throws Exception {
        int result = radioFrameworkInterface.scan(0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test Step
     */
    @Test
    public void testStep() throws Exception {
        int result = radioFrameworkInterface.step(0, true, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test CancelSeek
     */
    @Test
    public void testCancelSeek() throws Exception {
        int result = radioFrameworkInterface.cancelSeek(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test CancelScan
     */
    @Test
    public void testCancelScan() throws Exception {
        int result = radioFrameworkInterface.cancelScan(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test GetStationList
     */
    @Test
    public void testGetStationList() throws Exception {
        List<RadioManager.ProgramInfo> mStationList = new ArrayList<>();
        Whitebox.setInternalState(radioFrameworkInterface, FIELD_STATION_LIST,mStationList);
        ArrayList<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        programInfoList.add(mProgramInfo);
        PowerMockito.whenNew(ArrayList.class).withAnyArguments().thenReturn(programInfoList);
        when(mRadioTuner.getStationList(RadioConstants.ZERO_VALUE, RadioConstants.ZERO_VALUE,
                RadioConstants.ZERO_VALUE, Boolean.FALSE)).thenReturn(programInfoList);
        when(mProgramInfo.getBand()).thenReturn(RadioConstants.Band.BAND_DAB);
        List<StationInfo> result = radioFrameworkInterface.getStationList(RadioConstants.ZERO_VALUE,
                RadioConstants.ZERO_VALUE, RadioConstants.ZERO_VALUE, false);
        Assert.assertEquals(programInfoList, result);
    }

    /**
     * @brief Method to test OnAnnouncementUpdated
     */
    @Test
    public void testOnAnnouncementUpdated() throws Exception {
        List<RadioAnnouncement> radioAnnouncements = new ArrayList<>();
        List<AnnouncementInfo> announcementInfos = new ArrayList<>();
        when(mRadioCommonInfo.storeAnnouncements(radioAnnouncements)).thenReturn(announcementInfos);
        radioFrameworkInterface.onAnnouncementUpdated(radioAnnouncements);
    }

    /**
     * @brief Method to test StartDiagEngineeringMode
     */
    @Test
    public void testStartDiagEngineeringMode() throws Exception {
        int result = radioFrameworkInterface.startDiagEngineeringMode(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test EndDiagEngineeringMode
     */
    @Test
    public void testEndDiagEngineeringMode() throws Exception {
        int result = radioFrameworkInterface.endDiagEngineeringMode(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestGetCurrentStation
     */
    @Test
    public void testRequestGetCurrentStation() throws Exception {
        StationInfoForDiag result = radioFrameworkInterface.requestGetCurrentStation();
        Assert.assertNull(result);
    }

    /**
     * @brief Method to test RequestGetSignalQualityAm
     */
    @Test
    public void testRequestGetSignalQualityAm() throws Exception {
        List<DiagAmSignalQuality> result = radioFrameworkInterface.requestGetSignalQualityAm();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test RequestGetAntennaStatus
     */
    @Test
    public void testRequestGetAntennaStatus() throws Exception {
        List<DiagAntennaStatus> result = radioFrameworkInterface.requestGetAntennaStatus();
        Assert.assertNotNull(result);

    }

    /**
     * @brief Method to test RequestGetSignalQualityFm
     */
    @Test
    public void testRequestGetSignalQualityFm() throws Exception {

        List<RadioManager.DiagFmSignalQuality> diabDabSignalQualityList = new ArrayList<>();
        diabDabSignalQualityList.add(mDiagFmSignalQuality);

        when(mRadioTunerDiag.getSignalQualityFm()).thenReturn(diabDabSignalQualityList);
        when(mDiagFmSignalQuality.getFrequency()).thenReturn(NINTY_THREE);

        List<DiagFmSignalQuality> result = radioFrameworkInterface.requestGetSignalQualityFm();

        Assert.assertEquals(NINTY_THREE, result.get(RadioConstants.ZERO_VALUE).getFrequency());
    }

    /**
     * @brief Method to test RequestGetSignalQualityDab
     */
    @Test
    public void testRequestGetSignalQualityDab() throws Exception {

        List<RadioManager.DiagDabSignalQuality> diabSignalQualityList = new ArrayList<>();
        diabSignalQualityList.add(mDiagDabSignalQuality);

        when(mRadioTunerDiag.getSignalQualityDab()).thenReturn(diabSignalQualityList);
        when(mDiagDabSignalQuality.getSid()).thenReturn(FIFTY_ONE);

        List<DiagDabSignalQuality> result = radioFrameworkInterface.requestGetSignalQualityDab();
        Assert.assertEquals(FIFTY_ONE, result.get(RadioConstants.ZERO_VALUE).getSid());
    }

    /**
     * @brief Method to test GetAf
     */
    @Test
    public void testGetAf() throws Exception {
        int result = radioFrameworkInterface.getAf();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test SetAf
     */
    @Test
    public void testSetAf() throws Exception {
        int result = radioFrameworkInterface.setAf(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestGetRadioHistoricalData
     */
    @Test
    public void testRequestGetRadioHistoricalData() throws Exception {
        List<RadioManager.DiagHistoricalData> historicalData = new ArrayList<>();
        historicalData.add(mDiagHistoricalData);
        when(mRadioTunerDiag.getRadioHistoricalData()).thenReturn(historicalData);
        List<DiagHistoricalData> result = radioFrameworkInterface.requestGetRadioHistoricalData();
        List<DiagHistoricalData> expectedData = new ArrayList<>();
        expectedData.add(new DiagHistoricalData(0, 0));
        Assert.assertEquals(expectedData.get(0).getBand(), result.get(0).getBand());
    }

    /**
     * @brief Method to test RequestTuneFrequency
     */
    @Test
    public void testRequestTuneFrequency() throws Exception {
        int result = radioFrameworkInterface.requestTuneFrequency(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestStep
     */
    @Test
    public void testRequestStep() throws Exception {
        int result = radioFrameworkInterface.requestStep(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestSeek
     */
    @Test
    public void testRequestSeek() throws Exception {
        int result = radioFrameworkInterface.requestSeek(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestCancelSeek
     */
    @Test
    public void testRequestCancelSeek() throws Exception {
        int result = radioFrameworkInterface.requestCancelSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestStopSeek
     */
    @Test
    public void testRequestStopSeek() throws Exception {
        int result = radioFrameworkInterface.requestStopSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestChangeBand
     */
    @Test
    public void testRequestChangeBand() throws Exception {
        int result = radioFrameworkInterface.requestChangeBand(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestWriteDevice
     */
    @Test
    public void testRequestWriteDevice() throws Exception {
        int result = radioFrameworkInterface.requestWriteDevice(0, "writeData");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestReadDevice
     */
    @Test
    public void testRequestReadDevice() throws Exception {
        RadioManager.DeviceReadData mock = mock(RadioManager.DeviceReadData.class);
        when(mRadioTunerDiag.readDevice(anyInt(), anyString())).thenReturn(mock);
        DeviceReadData result = radioFrameworkInterface.requestReadDevice(0, "readAddress");
        Assert.assertEquals(result.getLength(), 0);
    }

    /**
     * @brief Method to test ServiceFollowing
     */
    @Test
    public void testGetServiceFollowing() throws Exception {
        int result = radioFrameworkInterface.getServiceFollowing();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test SetServiceFollowing
     */
    @Test
    public void testSetServiceFollowing() throws Exception {
        int result = radioFrameworkInterface.setServiceFollowing(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test SetAnnouncementType
     */
    @Test
    public void testSetAnnouncementType() throws Exception {
        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
        announcementSettingInfos.add(mAnnouncementSettingInfo);
        Set<Integer> announcementType = new HashSet<>();
        when(mRadioManager.setAnnouncementListener(announcementType,mOnAnnouncementUpdatedListener)).thenReturn(0);
        int result = radioFrameworkInterface.setAnnouncementType(announcementSettingInfos);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test GetAnnouncementType
     */
    @Test
    public void testGetAnnouncementType() throws Exception {

        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
        announcementSettingInfos.add(mAnnouncementSettingInfo);

        Set<Integer> announcementType = new HashSet<>();

        when(mRadioManager.getAnnouncementType()).thenReturn(announcementType);
        when(mRadioObjectConverter.convertToAnnouncementSettingInfoList(announcementType)).thenReturn(announcementSettingInfos);

        List<AnnouncementSettingInfo> result = radioFrameworkInterface.getAnnouncementType();
        Assert.assertEquals(announcementSettingInfos, result);
    }

    /**
     * @brief Method to test CancelCurrentAnnouncement
     */
    @Test
    public void testCancelCurrentAnnouncement() throws Exception {
        radioFrameworkInterface.cancelCurrentAnnouncement();
    }

    /**
     * @brief Method to test CancelAnnouncement
     */
    @Test
    public void testCancelAnnouncement() throws Exception {
        StationIdInfo info = new StationIdInfo();
        when(mRadioObjectConverter.convertToServiceIdInfo(info)).thenReturn(mServiceId);
        radioFrameworkInterface.cancelAnnouncement(info, 0);
        verify(mRadioTuner,atLeastOnce()).cancelAnnouncement(mServiceId,0);
    }

    /**
     * @brief Method to test DisableAnnouncement
     */
    @Test
    public void testDisableAnnouncement() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        radioFrameworkInterface.disableAnnouncement(RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test TuneAnnouncement
     */
    @Test
    public void testTuneAnnouncement() throws Exception {
        when(sRadioFrameWorkInstance.setBand(anyInt())).thenReturn(RadioConstants.ZERO_VALUE);
        when(sRadioFrameWorkInstance.cancelSeek(anyInt())).thenReturn(RadioConstants.ZERO_VALUE);
        when(sRadioFrameWorkInstance.announcementBandOff()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mPlayingAnnouncement.getStationInfo()).thenReturn(new StationInfo());
        when(mPlayingAnnouncement.getType()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mPendingAnnouncement.getStationInfo()).thenReturn(new StationInfo());
        when(mPendingAnnouncement.getType()).thenReturn(RadioConstants.ZERO_VALUE);
        radioFrameworkInterface.tuneAnnouncement(new StationIdInfo(), RadioConstants.ZERO_VALUE);
    }

    /**
     * @brief Method to test TuneAnnouncement true.
     */
    @Test
    public void testTuneAnnouncement_announcement_status_true() throws Exception {
        when(sRadioFrameWorkInstance.setBand(anyInt())).thenReturn(RadioConstants.ZERO_VALUE);
        when(sRadioFrameWorkInstance.cancelSeek(anyInt())).thenReturn(RadioConstants.ZERO_VALUE);
        when(sRadioFrameWorkInstance.announcementBandOff()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mPlayingAnnouncement.getStationInfo()).thenReturn(new StationInfo());
        when(mPlayingAnnouncement.getType()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mPendingAnnouncement.getStationInfo()).thenReturn(new StationInfo());
        when(mPendingAnnouncement.getType()).thenReturn(RadioConstants.ZERO_VALUE);
        when(RadioCommonInfo.getInstance().getAnnouncementStatus()).thenReturn(true);
        radioFrameworkInterface.tuneAnnouncement(new StationIdInfo(), RadioConstants.ZERO_VALUE);
    }

    /**
     * @brief Method to test Initialize
     */
    @Test
    public void testInitialize() throws Exception {
        PowerMockito.mockStatic(RadioManager.class);
        when(RadioManager.getInstance()).thenReturn(mRadioManager);
        radioFrameworkInterface.initialize(mContext);
    }

    /**
     * @brief Method to test GetStationLogoImage
     */
    @Test
    public void testGetStationLogoImage() throws Exception {
        Bitmap result = radioFrameworkInterface.getStationLogoImage(0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test GetAlbumArtImage
     */
    @Test
    public void testGetAlbumArtImage() throws Exception {

        Bitmap result = radioFrameworkInterface.getAlbumArtImage(0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test RequestAlbumArt
     */
    @Test
    public void testRequestAlbumArt() throws Exception {
        when(mRadioCommonInfo.getCurrentMetaData()).thenReturn(mMetaInfo);
        when(sRadioFrameWorkInstance.getAlbumArtImage(anyInt())).thenReturn(null);
        radioFrameworkInterface.requestAlbumArt(0);
        verify(mSourceNotifications,atLeastOnce()).onRequestAlbumArt(-1,mMetaInfo);
    }



    /**
     * @brief Method to test SetPhaseDiversity
     */
    @Test
    public void testSetPhaseDiversity() throws Exception {
        int result = radioFrameworkInterface.setPhaseDiversity(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test IsTunerInitialized
     */
    @Test
    public void testIsTunerInitialized() throws Exception {
        boolean result = radioFrameworkInterface.isTunerInitialized();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test AnnouncementBandOff
     */
    @Test
    public void testAnnouncementBandOff() throws Exception {
        when(sRadioFrameWorkInstance.setBand(RadioConstants.Band.BAND_OFF)).thenReturn(0);
        int result = sRadioFrameWorkInstance.announcementBandOff();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test TuneInterruptAnnouncement
     */
    @Test
    public void testTuneInterruptAnnouncement() throws Exception {
        radioFrameworkInterface.tuneInterruptAnnouncement();
    }

    /**
     * @brief Method to test testClearAnnouncementPopup
     */
    @Test
    public void testClearAnnouncementPopup() throws Exception {
        radioFrameworkInterface.clearAnnouncementPopup();
    }

    /**
     * @brief Method to test AddPlayingAnnouncementToIgnoredList
     */
    @Test
    public void testAddPlayingAnnouncementToIgnoredList() throws Exception {
        radioFrameworkInterface.addPlayingAnnouncementToIgnoredList();
    }

    /**
     * @brief Method to  GetDabPresence
     */
    @Test
    public void testGetDabPresence() throws Exception {
        int result = radioFrameworkInterface.getDabPresence();
        Assert.assertEquals(RadioConstants.ZERO_VALUE, result);
    }

    /**
     * @brief Method to  FM Presence
     */
    @Test
    public void testGetFm2Presence() throws Exception {
        List<RadioManager.TunerProperties> prop = mock(List.class);
        when(mModuleProperties.getTunerProperties()).thenReturn(prop);
        RadioManager.TunerProperties properties = mock(RadioManager.TunerProperties.class);
        when(prop.size()).thenReturn(RadioConstants.TWO_VALUE);
        when(prop.get(anyInt())).thenReturn(properties);
        when(properties.getBand()).thenReturn(RadioConstants.Band.BAND_FM);
        when(properties.getType()).thenReturn(RadioCommon.TUNER_TYPE_SUB);
        int result = radioFrameworkInterface.getFm2Presence();
        Assert.assertEquals(RadioConstants.ONE_VALUE, result);
    }

    /**
     * @brief Method to test Tune function with announcement status FALSE.
     */
    @Test
    public void test_TuneWithAnnouncementStatusFalse() throws Exception {
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.FALSE);
        when(mRadioCommonInfo.getPreviousRadioBand()).thenReturn(RadioConstants.TWO_VALUE);
        when(mRadioTuner.tune(RadioConstants.Band.BAND_AM, RadioConstants.ZERO_VALUE,
                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_ON)).thenReturn(RESULT_OK);
        int result = radioFrameworkInterface.tune(RadioConstants.Band.BAND_AM,
                RadioConstants.ZERO_VALUE, RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_ON);
        Assert.assertEquals(RESULT_OK, result);
    }


    /**
     * @brief Method to test Tune with new band.
     */
    @Test
    public void test_TuneWithNewBand() throws Exception {
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.FALSE);
        when(mRadioTuner.tune(RadioConstants.Band.BAND_AM, RadioConstants.ZERO_VALUE,
                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_ON)).thenReturn(RESULT_OK);
        int result = radioFrameworkInterface.tune(RadioConstants.Band.BAND_AM,
                RadioConstants.ZERO_VALUE, RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_ON);
        Assert.assertEquals(RESULT_OK, result);
    }

    /**
     * @brief Method to test Tune with station id information.
     */
    @Test
    public void test_TuneWithStationIdInfo() throws Exception {
        when(mRadioCommonInfo.getPreviousRadioBand()).thenReturn(RadioConstants.TWO_VALUE);
        int result = radioFrameworkInterface.tune(mStationIdInfo,RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_ON);
        Assert.assertEquals(RESULT_OK, result);
    }

    /**
     * @brief Method to test else part of Tune with station id information.
     */
    @Test
    public void test_TuneWithStationIdInfoElsePart() throws Exception {
        int result = radioFrameworkInterface.tune(mStationIdInfo,RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_ON);
        Assert.assertEquals(RESULT_OK, result);
    }

    /**
     * @brief Method to test Tune with service id.
     */
    @Test
    public void test_TuneWithServiceId() throws Exception {
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.TRUE);
        when(mRadioCommonInfo.isSameStation(mServiceId,mServiceId)).thenReturn(Boolean.TRUE);
        int result = radioFrameworkInterface.tune(mServiceId,RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_ON);
        Assert.assertEquals(RESULT_OK, result);
    }

    /**
     * @brief Method to test else part of CancelSeek
     */
    @Test
    public void testCancelSeekElsePart() throws Exception {
        int result = radioFrameworkInterface.cancelSeek(RadioConstants.CancelType.CANCEL_TYPE_STOP);
        Assert.assertEquals(RESULT_OK, result);
    }

    /**
     * @brief Method to test is Combine method
     */
    @Test
    public void test_isCombine() throws Exception {
        when(mRadioTuner.getAf()).thenReturn(RadioConstants.ONE_VALUE);
        boolean result = radioFrameworkInterface.isCombine(RadioConstants.Band.BAND_FM);
        Assert.assertTrue(result);
    }

    /**
     * @brief Method to test CancelSeek
     */
    @Test
    public void test_isCombineForDab() throws Exception {
        when(mRadioTuner.getAf()).thenReturn(RadioConstants.ONE_VALUE);
        when(mRadioTuner.getServiceLink()).thenReturn(RadioStandard.SERVICELINK_TYPE_ON);
        boolean result = radioFrameworkInterface.isCombine(RadioConstants.Band.BAND_DAB);
        Assert.assertTrue(result);
    }

    /**
     * @brief Method to test sorting of station list details.
     */
    @Test
    public void test_sortStationList() throws Exception {
        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        List<RadioManager.ProgramInfo> result = radioFrameworkInterface.sortStationList(programInfoList,
                RadioConstants.Band.BAND_FM,RadioConstants.SORT_MODE.SORT_MODE_PTYCODE,
                RadioConstants.ZERO_VALUE,Boolean.TRUE);
        Assert.assertEquals(programInfoList, result);
    }


    /**
     * @brief MMethod to test sorting of station list for DAB
     */
    @Test
    public void test_sortStationListForBandDab() throws Exception {
        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        List<RadioManager.ProgramInfo> result = radioFrameworkInterface.sortStationList(programInfoList,
                RadioConstants.Band.BAND_DAB,RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY,
                RadioConstants.ZERO_VALUE,Boolean.FALSE);
        Assert.assertEquals(programInfoList, result);
    }

    /**
     * @brief Method to test announcement update callback.
     */
    @Test
    public void testOnAnnouncementUpdatedWithOutAnnouncement() throws Exception {
        Whitebox.setInternalState(radioFrameworkInterface, FIELD_IS_ANNOUNCEMENT_PENDING,Boolean.TRUE);
        List<RadioAnnouncement> radioAnnouncements = new ArrayList<>();
        List<AnnouncementInfo> announcementInfos = new ArrayList<>();
        when(mRadioCommonInfo.storeAnnouncements(radioAnnouncements)).thenReturn(announcementInfos);
        radioFrameworkInterface.onAnnouncementUpdated(radioAnnouncements);
    }

    /**
     * @brief Method to test announcement update callback whilw announcement playing.
     */
    @Test
    public void test_OnAnnouncementUpdatedWithAnnouncementPlaying() throws Exception {
        Whitebox.setInternalState(radioFrameworkInterface, FIELD_IS_ANNOUNCEMENT_PLAYING,Boolean.TRUE);
        List<RadioAnnouncement> radioAnnouncements = new ArrayList<>();
        List<AnnouncementInfo> announcementInfos = new ArrayList<>();
        when(mRadioCommonInfo.storeAnnouncements(radioAnnouncements)).thenReturn(announcementInfos);
        radioFrameworkInterface.onAnnouncementUpdated(radioAnnouncements);
    }

    /**
     * @brief Method to test OnAnnouncementUpdated all announcement playing
     */
    @Test
    public void test_OnAnnouncementUpdatedBothAnnouncementPlaying() throws Exception {
        Whitebox.setInternalState(radioFrameworkInterface,FIELD_IS_ANNOUNCEMENT_PLAYING,Boolean.TRUE);
        Whitebox.setInternalState(radioFrameworkInterface,FIELD_IS_ANNOUNCEMENT_PENDING,Boolean.TRUE);
        List<RadioAnnouncement> radioAnnouncements = new ArrayList<>();
        List<AnnouncementInfo> announcementInfos = new ArrayList<>();
        when(mRadioCommonInfo.storeAnnouncements(radioAnnouncements)).thenReturn(announcementInfos);
        radioFrameworkInterface.onAnnouncementUpdated(radioAnnouncements);
    }


    /**
     * @brief Method to test the initialization of diag eng mode.
     */
    @Test
    public void test_StartDiagEngineeringModeElsePart() throws Exception {
        RadioTuner radioTuner = null;
        Whitebox.setInternalState(radioFrameworkInterface, FIELD_RADIO_MANAGER,radioTuner);
        int result = radioFrameworkInterface.startDiagEngineeringMode(
                RadioConstants.DiagMode.DIAG_MODE_DIAG);
        Assert.assertEquals(RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT, result);
    }


    /**
     * @brief Method to test the shutting dowm of diag eng mode.
     */
    @Test
    public void test_EndDiagEngineeringModeElsePart() throws Exception {
        RadioTuner radioTuner = null;
        Whitebox.setInternalState(radioFrameworkInterface, FIELD_RADIO_MANAGER,radioTuner);
        int result = radioFrameworkInterface.endDiagEngineeringMode(
                RadioConstants.DiagMode.DIAG_MODE_DIAG);
        Assert.assertEquals(RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT, result);
    }


    /**
     * @brief Method to test else part of Initialize method
     */
    @Test
    public void test_InitializeElsePart() throws Exception {
        PowerMockito.mockStatic(RadioManager.class);
        when(RadioManager.getInstance()).thenReturn(null);
        radioFrameworkInterface.initialize(mContext);
    }

    /**
     * @brief Method to test the connection to tuner.
     */
    @Test
    public void test_connectToTuner() throws Exception {
        Handler mRadioHandler = null;
        Whitebox.setInternalState(radioFrameworkInterface, FIELD_RADIO_HANDLER, mRadioHandler);
        when(mRadioManager.openSession(RadioFrameworkListener.getInstance(),mRadioHandler)).thenReturn(mRadioTuner);
        radioFrameworkInterface.connectToTuner();
    }

    /**
     * @brief Method to test the else part of sorting secondary component..
     */
    @Test
    public void test_sortSecondaryComponentAfterPrimaryServiceElsePart() throws Exception {
        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        PowerMockito.mockStatic(Transliterator.class);
        programInfoList.add(mProgramInfo);
        when(mProgramInfo.getDabSCIdSType()).thenReturn( RadioStandard.AF_TYPE_ON);
        when(mProgramInfo.getServiceName()).thenReturn(STRING_SERVICE_NAME);
        when(mProgramInfo.getDabSCIdSType()).thenReturn(2);
        when(Transliterator.getInstance("Latin-ASCII")).thenReturn(mTransliterator);
        String s = "dab_component_name";
        when(mInfo.getServiceName()).thenReturn(s);
        when(mTransliterator.transliterate(s)).thenReturn("dab_component_name");
        Assert.assertNotNull(radioFrameworkInterface.sortSecondaryComponentAfterPrimaryService(programInfoList));

    }

    /**
     * @brief Method to test configuring of region details
     */
    @Test
    public void test_setRegionConfig() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);

        PowerMockito.mockStatic(ProfileManager.class);
        PowerMockito.whenNew(ProfileManager.class)
                .withNoArguments()
                .thenReturn(mProfileManager);
        when(RadioCommonInfo.getInstance().getIsRadioSetupSupported()).thenReturn(false);
        when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        radioFrameworkInterface.setRegionConfig(Boolean.FALSE);
    }

    /**
     * @brief Method to test configuring of region details
     */
    @Test
    public void test_setRegionConfig2() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);

        PowerMockito.mockStatic(ProfileManager.class);
        PowerMockito.whenNew(ProfileManager.class)
                .withNoArguments()
                .thenReturn(mProfileManager);
        when(RadioCommonInfo.getInstance().getIsRadioSetupSupported()).thenReturn(false);
        when(RadioCommonInfo.getInstance().getDabPresence()).thenReturn(false);
        when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        radioFrameworkInterface.setRegionConfig(Boolean.FALSE);
    }

    /**
     * @brief Method to test configuring of region details
     */
    @Test
    public void test_setRegionConfig3() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);

        PowerMockito.mockStatic(ProfileManager.class);
        PowerMockito.whenNew(ProfileManager.class)
                .withNoArguments()
                .thenReturn(mProfileManager);
        when(RadioCommonInfo.getInstance().getIsRadioSetupSupported()).thenReturn(true);
        when(RadioCommonInfo.getInstance().getDabPresence()).thenReturn(true);
        when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        radioFrameworkInterface.setRegionConfig(Boolean.TRUE);
    }

    /**
     * @brief Method to test configuring of region details else case
     */
    @Test
    public void test_setRegionConfigelse() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);

        PowerMockito.mockStatic(ProfileManager.class);
        PowerMockito.whenNew(ProfileManager.class)
                .withNoArguments()
                .thenReturn(mProfileManager);
        when(RadioCommonInfo.getInstance().getIsRadioSetupSupported()).thenReturn(true);
        when(RadioCommonInfo.getInstance().getDabPresence()).thenReturn(true);
        when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        radioFrameworkInterface.setRegionConfig(Boolean.FALSE);
    }

    /**
     * @brief Method to test configuring of region details true case
     */
    @Test
    public void test_setRegionConfig_True() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);

        PowerMockito.mockStatic(ProfileManager.class);
        PowerMockito.whenNew(ProfileManager.class)
                .withNoArguments()
                .thenReturn(mProfileManager);

        when(RadioCommonInfo.getInstance().getIsRadioSetupSupported()).thenReturn(true);
        when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        radioFrameworkInterface.setRegionConfig(Boolean.TRUE);
    }

   

    /**
     * @brief Method to check Dab band descriptor method.
     */
    @Test
    public void test_getDabBandDescriptor() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        Object result = null;
        try {
            result = mGetBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mDabBandDescriptor,result);

    }

    /**
     * @brief Method to check Dab band descriptor for Australia region .
     */
    @Test
    public void test_getDabBandDescriptorForAustralia() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_AUSTRALIA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_AUSTRALIA);
        Object result = null;
        try {
            result = mGetBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mDabBandDescriptor,result);

    }

    /**
     * @brief Method to check Dab band descriptor for Australia Row .
     */
    @Test
    public void test_getDabBandDescriptorForRow() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_ROW);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_ROW);
        Object result = null;
        try {
            result = mGetBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mDabBandDescriptor,result);

    }

    /**
     * @brief Method to check AM band descriptor for Brazil region .
     */
    @Test
    public void test_getAmBandDescriptorForBrazil() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        Object result = null;
        try {
            result = mGetAmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mAmBandDescriptor,result);

    }

    /**
     * @brief Method to check AM band descriptor for Europe region .
     */
    @Test
    public void test_getAmBandDescriptorForEurope() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        Object result = null;
        try {
            result = mGetAmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mAmBandDescriptor,result);

    }

    /**
     * @brief Method to check AM band descriptor for Australia region .
     */
    @Test
    public void test_getAmBandDescriptorForAustralia() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_AUSTRALIA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_AUSTRALIA);
        Object result = null;
        try {
            result = mGetAmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mAmBandDescriptor,result);

    }

    /**
     * @brief Method to check AM band descriptor for Row region .
     */
    @Test
    public void test_getAmBandDescriptorForRow() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_ROW);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_ROW);
        Object result = null;
        try {
            result = mGetAmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mAmBandDescriptor,result);

    }

    /**
     * @brief Method to check AM band descriptor for Japan region .
     */
    @Test
    public void test_getAmBandDescriptorForJapan() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_JAPAN);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_JAPAN);
        Object result = null;
        try {
            result = mGetAmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mAmBandDescriptor,result);

    }

    /**
     * @brief Method to check AM band descriptor for China region .
     */
    @Test
    public void test_getAmBandDescriptorForChina() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_CHINA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_CHINA);
        Object result = null;
        try {
            result = mGetAmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mAmBandDescriptor,result);

    }

    /**
     * @brief Method to check AM band descriptor for South Korea region .
     */
    @Test
    public void test_getAmBandDescriptorForSouthKorea() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA);
        Object result = null;
        try {
            result = mGetAmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mAmBandDescriptor,result);

    }

    /**
     * @brief Method to check FM band descriptor for Brazil region .
     */
    @Test
    public void test_getFmBandDescriptorForBrazil() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        Object result = null;
        try {
            result = mGetFmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mFmBandDescriptor,result);

    }

    /**
     * @brief Method to check FM band descriptor for Europe region .
     */
    @Test
    public void test_getFmBandDescriptorForEurope() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        Object result = null;
        try {
            result = mGetFmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mFmBandDescriptor,result);

    }

    /**
     * @brief Method to check FM band descriptor for Australia region .
     */
    @Test
    public void test_getFmBandDescriptorForAustralia() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_AUSTRALIA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_AUSTRALIA);
        Object result = null;
        try {
            result = mGetFmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mFmBandDescriptor,result);

    }

    /**
     * @brief Method to check FM band descriptor for Row region.
     */
    @Test
    public void test_geFmBandDescriptorForRow() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_ROW);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_ROW);
        Object result = null;
        try {
            result = mGetFmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mFmBandDescriptor,result);

    }

    /**
     * @brief Method to check FM band descriptor for Japan region .
     */
    @Test
    public void test_getFmBandDescriptorForJapan() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_JAPAN);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_JAPAN);
        Object result = null;
        try {
            result = mGetFmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mFmBandDescriptor,result);

    }

    /**
     * @brief Method to check FM band descriptor for China region .
     */
    @Test
    public void test_getFmBandDescriptorForChina() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_CHINA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_CHINA);
        Object result = null;
        try {
            result = mGetFmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mFmBandDescriptor,result);

    }

    /**
     * @brief Method to check FM band descriptor for South Korea region .
     */
    @Test
    public void test_getFmBandDescriptorForSouthKorea() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA);
        Object result = null;
        try {
            result = mGetFmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mFmBandDescriptor,result);

    }


    /**
     * @brief Method to check FM band descriptor for South America region .
     */
    @Test
    public void test_getFmBandDescriptorForSouthAmerica() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA);
        Object result = null;
        try {
            result = mGetFmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mFmBandDescriptor,result);

    }



    /**
     * @brief Method to check FM band descriptor for North Korea region .
     */
    @Test
    public void test_getFmBandDescriptorForNKorea() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA);
        Object result = null;
        try {
            result = mGetFmBandDescriptorMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(mFmBandDescriptor,result);

    }


    /**
     * @brief Method to verify configuring Radio tuner values for Brazil.
     */
    @Test
    public void test_setRadioTunerValuesForBrazil() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        radioFrameworkInterface.setRadioTunerValues();

    }

    /**
     * @brief Method to verify configuring radio tuner values for Europe.
     */
    @Test
    public void test_setRadioTunerValuesForEurope() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        radioFrameworkInterface.setRadioTunerValues();

    }


    /**
     * @brief Method to test broadcast properties.
     */
    @Test
    public void test_getBroadcastProperties() throws Exception {
        Set<Integer> propertySet = new HashSet<>();
        PowerMockito.whenNew(HashSet.class).withNoArguments().thenReturn((HashSet) propertySet);
        when(mVariantCoding.isSupportedBand((RadioConstants.Band.BAND_DAB))).thenReturn(Boolean.TRUE);
        Object result = null;
        try {
            result = mGetBroadcastPropertiesMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(propertySet,result);

    }


    /**
     * @brief Method to test getting of meta data values.
     */
    @Test
    public void test_getEnabledMetaDataValuesForAustralia() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_AUSTRALIA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_AUSTRALIA);
        Object result = null;
        try {
            result = mGetEnabledMetaDataMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertNotNull(result);
    }



    /**
     * @brief Method to test getting of meta data values.
     */
    @Test
    public void test_getEnabledMetaDataValuesForBrazil() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        Object result = null;
        try {
            result = mGetEnabledMetaDataMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertNotNull(result);
    }



    /**
     * @brief Method to test getting of meta data values.
     */
    @Test
    public void test_getEnabledMetaDataValuesForEurope() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        Object result = null;
        try {
            result = mGetEnabledMetaDataMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertNotNull(result);
    }


    /**
     * @brief Method to test getting of meta data values.
     */
    @Test
    public void test_getEnabledMetaDataValuesForRow() throws Exception {
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_ROW);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_ROW);
        when(mVariantCoding.isSupportedBand(RadioConstants.Band.BAND_DAB)).thenReturn(Boolean.TRUE);
        Object result = null;
        try {
            result = mGetEnabledMetaDataMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test last market area.
     */
    @Test
    public void test_getLastMarket() throws Exception {
        when(mSharedPreferences.getInt(RadioConstants.PREF_LAST_MARKET,
                RadioConstants.INVALID_VALUE)).thenReturn(RadioConstants.Region.REGION_VENDOR_JAPAN);
        Object result = null;
        try {
            result = mGetLastMarketMethod.invoke(radioFrameworkInterface);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Assert.assertEquals(RadioConstants.Region.REGION_VENDOR_JAPAN,result);
    }

    /**
     * @brief Method to test station list updated callback for Dab.
     */
    @Test
    public void test_onStationListUpdatedForDab() throws Exception {
        when(mRadioTuner.hasControl()).thenReturn(true);
        when(mRadioCommonInfo.getSourceType()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(mRadioTuner.getServiceLink()).thenReturn( RadioStandard.SERVICELINK_TYPE_ON);
        radioFrameworkInterface.onStationListUpdated();
        verify(mSourceNotifications,times(RadioConstants.ZERO_VALUE)).onRequestStationListComplete(
                RadioConstants.RequestResult.REQUEST_RESULT_COMPLETE);
    }

    /**
     * @brief Method to test station list updated callback for other bands..
     */
    @Test
    public void test_onStationListUpdatedForOtherBands() throws Exception {

        when(mRadioCommonInfo.getSourceType()).thenReturn(RadioConstants.Band.BAND_FM);
        when(mRadioTuner.getServiceLink()).thenReturn( RadioStandard.SERVICELINK_TYPE_ON);
        radioFrameworkInterface.onStationListUpdated();
    }

    /**
     * @brief Method to test requesting album art with bitmap.
     */
    @Test
    public void test_RequestAlbumArtWithBitmap() throws Exception {
        when(mRadioCommonInfo.getCurrentMetaData()).thenReturn(mMetaInfo);
        Bitmap bitmap = PowerMockito.mock(Bitmap.class);
        when(radioFrameworkInterface.getAlbumArtImage(RadioConstants.ZERO_VALUE)).thenReturn(bitmap);
        radioFrameworkInterface.requestAlbumArt(RadioConstants.ZERO_VALUE);
        verify(mSourceNotifications,atLeastOnce()).onRequestAlbumArt(
                RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,mMetaInfo);
    }

    /**
     * @brief Method to test stopping of announcement.
     */
    @Test
    public void test_stopAnnouncement() throws Exception {
        radioFrameworkInterface.stopAnnouncement();
        verify(mLogUtility,atLeastOnce()).info(RadioServiceLogIds.RADIO_ANNOUNCEMENT_ENDED_BY_AMM,
                PARAM_ADD_PLAYING_ANNOUNCEMENT_TO_IGNORED_LIST);
    }

    /**
     * @brief Method to test showing announcement status bar.
     */
    @Test
    public void test_showAnnouncementStatusBar() throws Exception {
        radioFrameworkInterface.showAnnouncementStatusBar();
        verify(mSourceNotifications,atLeastOnce()).showAnnouncementStatusBar(mPlayingAnnouncement);
    }

    /**
     * @brief Method to test tuning of PS station.
     */
    @Test
    public void test_tunePsStation() throws Exception {
        int[] params = {RadioConstants.ONE_VALUE,RadioConstants.ZERO_VALUE};
        when(mRadioObjectConverter.convertToStationIdInfo(mServiceId)).thenReturn(mStationIdInfo);
        when(mRadioCommonInfo.getPreviousRadioBand()).thenReturn(RadioConstants.TWO_VALUE);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.TRUE);
        when(mRadioCommonInfo.isSameStation(mServiceId,mServiceId)).thenReturn(Boolean.TRUE);
        when(mRadioCommonInfo.getActionDuringAnnouncement()).thenReturn(
                RadioConstants.INTERFACE_ID.SEEK);
        when(mRadioCommonInfo.getActionParamsDuringAnnouncement()).thenReturn(params);
        when(sRadioFrameWorkInstance.tune(mStationIdInfo,RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF)).
                thenReturn(RESULT_OK);
        radioFrameworkInterface.tunePsStation();
        verify(mRadioBandManager,atLeastOnce()).seek(RadioConstants.ONE_VALUE,RadioConstants.ZERO_VALUE);
    }

    /**
     * @brief Method to test tuning of PS station with source.
     */
    @Test
    public void test_tunePsStationWithSource() throws Exception {
        int[] params = {RadioConstants.ZERO_VALUE,
                RadioConstants.ONE_VALUE,RadioConstants.ZERO_VALUE,RadioConstants.THREE_VALUE};
        when(mRadioCommonInfo.getPreviousRadioBand()).thenReturn(RadioConstants.TWO_VALUE);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.TRUE);
        when(mRadioCommonInfo.isSameStation(mServiceId,mServiceId)).thenReturn(Boolean.TRUE);
        when(mRadioCommonInfo.getActionDuringAnnouncement()).thenReturn(RadioConstants.INTERFACE_ID.STEP);
        when(mRadioCommonInfo.getActionParamsDuringAnnouncement()).thenReturn(params);
        when(mRadioCommonInfo.getSourceType()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(mRadioCommonInfo.getPsBand()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(sRadioFrameWorkInstance.tune(mStationIdInfo,RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF)).thenReturn(RESULT_OK);
        radioFrameworkInterface.tunePsStation();
        verify(mRadioBandManager,atLeastOnce()).step(RadioConstants.ZERO_VALUE,RadioConstants.ONE_VALUE
                ,RadioConstants.ZERO_VALUE,RadioConstants.THREE_VALUE);
    }

    /**
     * @brief Method to test tuning of PS station with scan.
     */
    @Test
    public void test_tunePsStationWithScan() throws Exception {
        int[] params = {RadioConstants.ZERO_VALUE,
                RadioConstants.ONE_VALUE,RadioConstants.ZERO_VALUE,RadioConstants.THREE_VALUE};
        when(mRadioCommonInfo.getPreviousRadioBand()).thenReturn(RadioConstants.TWO_VALUE);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.TRUE);
        when(mRadioCommonInfo.isSameStation(mServiceId,mServiceId)).thenReturn(Boolean.TRUE);
        when(mRadioCommonInfo.getActionDuringAnnouncement()).thenReturn(RadioConstants.INTERFACE_ID.SCAN);
        when(mRadioCommonInfo.getActionParamsDuringAnnouncement()).thenReturn(params);
        when(mRadioCommonInfo.getSourceType()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(mRadioCommonInfo.getPsBand()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(sRadioFrameWorkInstance.tune(mStationIdInfo,RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF)).thenReturn(RESULT_OK);
        radioFrameworkInterface.tunePsStation();
        verify(mRadioBandManager,atLeastOnce()).requestScanStationList();
    }

    /**
     * @brief Method to test tuning of PS station with tune scan.
     */
    @Test
    public void test_tunePsStationWithTuneScan() throws Exception {
        int[] params = {RadioConstants.ZERO_VALUE,RadioConstants.ONE_VALUE};
        when(mRadioCommonInfo.getPreviousRadioBand()).thenReturn(RadioConstants.TWO_VALUE);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.TRUE);
        when(mRadioCommonInfo.isSameStation(mServiceId,mServiceId)).thenReturn(Boolean.TRUE);
        when(mRadioCommonInfo.getActionDuringAnnouncement()).thenReturn(RadioConstants.INTERFACE_ID.TUNE_SCAN);
        when(mRadioCommonInfo.getActionParamsDuringAnnouncement()).thenReturn(params);
        when(mRadioCommonInfo.getSourceType()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(mRadioCommonInfo.getPsBand()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(sRadioFrameWorkInstance.tune(mStationIdInfo,RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF)).thenReturn(RESULT_OK);
        radioFrameworkInterface.tunePsStation();
        verify(mRadioBandManager,atLeastOnce()).tuneScan(RadioConstants.ZERO_VALUE,RadioConstants.ONE_VALUE,Boolean.FALSE);
    }

    /**
     * @brief Method to test tuning of PS station with linking.
     */
    @Test
    public void test_tunePsStationWithLinking() throws Exception {
        when(mRadioCommonInfo.getLinkEnableStatus()).thenReturn(true);
        when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(mProgramInfo);
        when(mRadioObjectConverter.convertToStationIdInfo(mProgramInfo.getServiceId())).thenReturn(mStationIdInfo);
        radioFrameworkInterface.tunePsStation();
    }

    /**
     * @brief Method to test tuning of PS station with linking when programInfo is null.
     */
    @Test
    public void test_tunePsStationWithLinking_null() throws Exception {
        when(mRadioCommonInfo.getLinkEnableStatus()).thenReturn(true);
        when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(null);
        radioFrameworkInterface.tunePsStation();
    }

    /**
     * @brief Method to test updating of ignored list.
     */
    @Test
    public void test_updateIgnoredList() throws Exception {
        List<AnnouncementInfo> announcementInfos = new ArrayList<>();
        announcementInfos.add(mAnnouncementInfo);
        Whitebox.setInternalState(radioFrameworkInterface, FIELD_IGNORED_ANNOUNCEMENT_LIST, announcementInfos);
        Object result = null;
        try {
            result = mUpdateIgnoredList.invoke(radioFrameworkInterface,announcementInfos);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        verify(mLogUtility,atLeastOnce()).info(
                RadioServiceDabLogIds.IGNORED_ANNOUNCEMENT_LIST, RadioConstants.ONE_VALUE);
    }


    /**
     * @brief Method to test filtering of ignored list.
     */
    @Test
    public void test_filterNewAnnouncements() throws Exception {
        List<AnnouncementInfo> announcementInfos = new ArrayList<>();
        announcementInfos.add(mAnnouncementInfo);
        Object result = null;
        try {
            result = mFilterNewAnnouncementMethod.invoke(radioFrameworkInterface,announcementInfos);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        verify(mLogUtility,atLeastOnce()).info(RadioServiceDabLogIds.FILTER_NEW_ANNOUNCEMENT_LIST, RadioConstants.ONE_VALUE);
    }


    /**
     * @brief Method to test manage announcement feature.
     */
    @Test
    public void test_manageNewAnnouncement() throws Exception {
        List<AnnouncementInfo> announcementInfos = mock( List.class);
        when(announcementInfos.size()).thenReturn(RadioConstants.TWO_VALUE);
        when(announcementInfos.get(anyInt())).thenReturn(mAnnouncementInfo);
        when(mAnnouncementInfo.getType()).thenReturn(RadioAnnouncement.TYPE_DAB_ALARM);
        Object result = null;
        try {
            result = mManageNewAnnouncementMethod.invoke(radioFrameworkInterface,announcementInfos);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test managing of pending announcement feature with alarm.
     */
    @Test
    public void test_managePendingAnnouncementWithAlarm() throws Exception {
        List<AnnouncementInfo> announcementInfos = mock( List.class);
        when(announcementInfos.size()).thenReturn(RadioConstants.TWO_VALUE);
        when(announcementInfos.get(anyInt())).thenReturn(mAnnouncementInfo);
        when(mAnnouncementInfo.getType()).thenReturn(RadioAnnouncement.TYPE_DAB_ALARM);
        Object result = null;
        try {
            result = mManagePendingAnnouncementMethod.invoke(radioFrameworkInterface,announcementInfos);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }


    /**
     * @brief Method to test managing of pending announcement.
     */
    @Test
    public void test_managePendingAnnouncement() throws Exception {
        List<AnnouncementInfo> announcementInfos = mock(List.class);
        when(announcementInfos.get(anyInt())).thenReturn(mAnnouncementInfo);
        when(mAnnouncementInfo.getType()).thenReturn(RadioAnnouncement.TYPE_DAB_ALARM);
        when(announcementInfos.get(anyInt())).thenReturn(mAnnouncementInfo);
        when(announcementInfos.size()).thenReturn(RadioConstants.ZERO_VALUE,
                RadioConstants.ONE_VALUE,
                RadioConstants.TWO_VALUE,
                RadioConstants.THREE_VALUE,
                FOUR_VALUE,
                RadioConstants.INVALID_VALUE,
                RadioConstants.INVALID_VALUE,
                RadioConstants.ONE_VALUE);
        when(mRadioCommonInfo.isSameAnnouncement(mAnnouncementInfo, mAnnouncementInfo)).thenReturn(Boolean.TRUE);
        Whitebox.setInternalState(radioFrameworkInterface, FIELD_PENDING_ANNOUNCEMENT, mAnnouncementInfo);


        Object result = null;
        try {
            result = mManagePendingAnnouncementMethod.invoke(radioFrameworkInterface, announcementInfos);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }


    /**
     * @brief Method to test announcement alert.
     */
    @Test
    public void test_playAnnouncementAlert() throws Exception {

        Object result = null;
        try {
            result = mPlayAnnouncementAlertMethod.invoke(radioFrameworkInterface,
                    RadioAnnouncement.TYPE_RDS_PTY_SPORTS);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        verify(mRadioAudioManager,atLeastOnce()).playAlert(AudioModeManager.ALERT_TYPE_1);
    }

    /**
     * @brief Method to test announcement alert for weather.
     */
    @Test
    public void test_playAnnouncementAlertForWeather() throws Exception {

        Object result = null;
        try {
            result = mPlayAnnouncementAlertMethod.invoke(radioFrameworkInterface,
                    RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        verify(mRadioAudioManager,atLeastOnce()).playAlert(AudioModeManager.ALERT_TYPE_4);
    }


    /**
     * @brief Method to test Tuner use state.
     */
    @Test
    public void test_getTunerUseState() throws Exception {
        List<RadioManager.TunerUseStatus> tunerUseStatuses = new ArrayList<>();
        when(mRadioTunerDiag.getTunerUseState()).thenReturn(tunerUseStatuses);
        List<RadioManager.TunerUseStatus> result = radioFrameworkInterface.getTunerUseState();
        Assert.assertEquals(tunerUseStatuses,result);

    }

    /**
     * @brief Method to test vendor status.
     */
    @Test
    public void test_getVendorStatus() throws Exception {
        List<String> vendorStatus = new ArrayList<>();
        when(mRadioTunerDiag.getVendorStatus(RadioConstants.ZERO_VALUE)).thenReturn(vendorStatus);
        List<String> result = radioFrameworkInterface.getVendorStatus(RadioConstants.ZERO_VALUE);
        Assert.assertEquals(vendorStatus,result);
    }

    /**
     * @brief Method to test getCurrentStationEpgList
     */
    @Test
    public void test_getCurrentStationEpgList() throws Exception {
        List<EpgInfo> epgInfos = new ArrayList<>();
        List<RadioManager.EpgInfo> epgInfo = new ArrayList<>();
        RadioManager.EpgList epgInfoList = PowerMockito.mock(RadioManager.EpgList.class);
        PowerMockito.mockStatic(RadioManager.ServiceId.class);
        RadioManager.ServiceId serviceId = PowerMockito.mock(RadioManager.ServiceId.class);
        RadioManager.ServiceId returnServiceId = PowerMockito.mock(RadioManager.ServiceId.class);
        when(mRadioTuner.getCurrentEpgList()).thenReturn(epgInfoList);
        when(serviceId.createSelectorServiceId(epgInfoList.getSelector())).thenReturn(returnServiceId);
        when(epgInfoList.getEpgList()).thenReturn(epgInfo);
        List<EpgInfo> result = radioFrameworkInterface.getCurrentStationEpgList();
        Assert.assertEquals(epgInfos,result);
    }


    /**
     * @brief Method to test Link program information.
     */
    @Test
    public void test_getLinkProgramInformation() throws Exception {
        when(mRadioTuner.getLinkProgramInformation()).thenReturn(mProgramInfo);
        RadioManager.ProgramInfo result = radioFrameworkInterface.getLinkProgramInformation();
        Assert.assertEquals(mProgramInfo,result);
    }

    /**
     * @brief Method to test station list updated callback,
     */
    @Test
    public void test_onStationListUpdatedItem() throws Exception {
        when(mRadioTuner.hasControl()).thenReturn(true);
        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        programInfoList.add(mProgramInfo);
        when(mRadioTuner.getLinkProgramInformation()).thenReturn(mProgramInfo);
        when(mStationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);
        when(mStationInfo.getStationName()).thenReturn(EMPTY_STRING);
        radioFrameworkInterface.onStationListUpdatedItem(programInfoList);
        verify(mSourceNotifications,atLeastOnce()).onUpdateStationList(RadioConstants.ZERO_VALUE);
    }

    /**
     * @brief Method to test the sorting of secondary component after primary service.
     */
    @Test
    public void test_sortSecondaryComponentAfterPrimaryService() throws Exception {
        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        PowerMockito.mockStatic(Transliterator.class);
        programInfoList.add(mProgramInfo);
        when(mProgramInfo.getDabSCIdSType()).thenReturn(RadioStandard.DAB_SCIDS_TYPE_PRIMARY);
        when(mProgramInfo.getServiceName()).thenReturn(STRING_SERVICE_NAME);
        when(Transliterator.getInstance("Latin-ASCII")).thenReturn(mTransliterator);
        String s = "service_name";
        when(mInfo.getServiceName()).thenReturn(s);
        when(mTransliterator.transliterate(s)).thenReturn("service_name");
        Assert.assertNotNull(radioFrameworkInterface.sortSecondaryComponentAfterPrimaryService(programInfoList));

    }

}
