/**
 * @file       RadioSettingsManagerTest.java
 * @brief      This class contains the Junit test case for IpcRadioServiceManagerTest.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreekanth R
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.settings;

import android.content.Context;
import android.os.RemoteException;
import android.util.ArrayMap;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.ProfileManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SettingsValueConstants;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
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
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ONE_VALUE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ZERO_VALUE;
import static com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES;
import static com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES;
import static com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant.Kind.RADIO_REGIONAL_RES;
import static com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import androidx.collection.ArraySet;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SettingsValueConstants.class,
        VehicleFuncServiceManager.class,
        RadioFrameworkInterface.class,
        RadioFrameworkListener.class,
        RadioFrameworkDiagEngListener.class,
        LogUtility.class,
        VehicleFuncServiceManager.class,
        RadioServiceManager.class,
        ProfileManager.class,
        RadioCommonInfo.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioSettingsManagerTest {

    /**
     * Constant value to denote the dummy settings json data response..
     */
    public static final String DUMMY_SETTINGS_JSON_DATA_RESPONSE = "createRadioSettingsJsonDataResponse";

    /**
     * Member variable for keeping the instance of mVehicleFuncServiceManager.
     */
    @Mock
    VehicleFuncServiceManager mVehicleFuncServiceManager;

    /**
     * Member variable for keeping the instance of mRadioFrameWorkInterface.
     */
    @Mock
    RadioFrameworkInterface mRadioFrameWorkInterface;

    /**
     * Member variable for keeping the instance of mSourceNotifications.
     */
    @Mock
    SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of mContext.
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of mProfileManager.
     */
    @Mock
    ProfileManager mProfileManager;

    /**
     * Member variable for keeping the instance of mLogUtility.
     */
    LogUtility mLogUtility;

    @Mock
    SettingsValueConstants mSettingsValueConstants;

    /**
     * Member variable for keeping the instance of radioSettingsManager.
     */
    RadioSettingsManager radioSettingsManager;

    /**
     * Member variable for keeping the instance of ArrayMap.
     */
    @Mock
    ArrayMap<Integer, Integer> cacheData;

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
     * Member variable for keeping the instance of RadioCommonInfo.
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    @Before
    public void setUp() {
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);

        //Fix for stub issue in RadioFrameworkListener.
        PowerMockito.mockStatic(RadioFrameworkListener.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);
        suppress(MemberMatcher.constructor(RadioFrameworkListener.class));

        //Fix for stub issue in RadioFrameworkDiagEngListener
        PowerMockito.mockStatic(RadioFrameworkDiagEngListener.class);
        when(RadioFrameworkDiagEngListener.getInstance()).thenReturn(mRadioFrameworkDiagEngListener);
        suppress(MemberMatcher.constructor(RadioFrameworkDiagEngListener.class));

        PowerMockito.mockStatic(SettingsValueConstants.class);
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.mockStatic(VehicleFuncServiceManager.class);
        PowerMockito.mockStatic(RadioFrameworkInterface.class);
        when(RadioFrameworkInterface.getInstance()).thenReturn(mRadioFrameWorkInterface);
        when(VehicleFuncServiceManager.getInstance()).thenReturn(mVehicleFuncServiceManager);
        when(SettingsValueConstants.getInstance()).thenReturn(mSettingsValueConstants);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mock(RadioServiceManager.class));
        when(mSettingsValueConstants.getSettings())
                .thenReturn(cacheData);
        when(cacheData.get(anyInt()))
                .thenReturn(0);
        ArraySet<Integer> arraySet = new ArraySet<>();
        arraySet.add(0);
        when(cacheData.keySet())
                .thenReturn(arraySet);
        PowerMockito.mockStatic(ProfileManager.class);
        when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        radioSettingsManager = RadioSettingsManager.getRadioSettingsManager();
        Whitebox.setInternalState(radioSettingsManager, "mProfileManager", mProfileManager);
        Whitebox.setInternalState(radioSettingsManager, "mSourceNotifications", mSourceNotifications);
    }

    /**
     * @brief Method to test GetRadioSettingsManager.
     */
    @Test
    public void testGetRadioSettingsManager() throws Exception {
        try {
            Field stepExprField = radioSettingsManager.getClass().getDeclaredField("sRadioSettingsManager");
            FieldSetter.setField(radioSettingsManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        when(RadioSettingsManager.getRadioSettingsManager()).thenReturn(null);
        RadioSettingsManager result = RadioSettingsManager.getRadioSettingsManager();
        Assert.assertNotNull(null, result);
    }

    /**
     * @brief Method to test GetInstance.
     */
    @Test
    public void testInit() throws Exception {
        radioSettingsManager.init(null);
    }

    /**
     * @brief Method to test SetRadioTrafficAnnouncement.
     */
    @Test
    public void testSetRadioTrafficAnnouncement() throws Exception {
        radioSettingsManager.setRadioTrafficAnnouncement(0);
    }

    /**
     * @brief Method to test SetRadioDabAnnouncement.
     */
    @Test
    public void testSetRadioDabAnnouncement() throws Exception {
        radioSettingsManager.setRadioDabAnnouncement(0);
    }


    /**
     * @brief Method to test SetRadioAlternativeFrequency.
     */
    @Test
    public void testSetRadioAlternativeFrequency() throws Exception {
        radioSettingsManager.setRadioAlternativeFrequency(0);
    }

    /**
     * @brief Method to test SetRadioRegional.
     */
    @Test
    public void testSetRadioRegional() throws Exception {
        radioSettingsManager.setRadioRegional(0);
    }

    /**
     * @brief Method to test SetRadioDabEventAnnouncement.
     */
    @Test
    public void testSetRadioDabEventAnnouncement() throws Exception {
        radioSettingsManager.setRadioDabEventAnnouncement(0);
    }

    /**
     * @brief Method to test SetRadioDabFinancialReport.
     */
    @Test
    public void testSetRadioDabFinancialReport() throws Exception {
        radioSettingsManager.setRadioDabFinancialReport(0);
    }

    /**
     * @brief Method to test SetRadioDabNewsFlash.
     */
    @Test
    public void testSetRadioDabNewsFlash() throws Exception {
        radioSettingsManager.setRadioDabNewsFlash(0);
    }

    /**
     * @brief Method to test SetRadioDabProgramInformation.
     */
    @Test
    public void testSetRadioDabProgramInformation() throws Exception {
        radioSettingsManager.setRadioDabProgramInformation(0);
    }


    /**
     * @brief Method to test setRadioSetup
     */
    @Test
    public void testsetRadioSetup() throws Exception {
        radioSettingsManager.setRadioSetup();
    }


    /**
     * @brief Method to test SetRadioDabSpecialEvent.
     */
    @Test
    public void testSetRadioDabSpecialEvent() throws Exception {
        radioSettingsManager.setRadioDabSpecialEvent(0);
    }

    /**
     * @brief Method to test SetRadioDabSportReport.
     */
    @Test
    public void testSetRadioDabSportReport() throws Exception {
        radioSettingsManager.setRadioDabSportReport(0);
    }

    /**
     * @brief Method to test SetRadioDabTransportFlash.
     */
    @Test
    public void testSetRadioDabTransportFlash() throws Exception {
        radioSettingsManager.setRadioDabTransportFlash(0);
    }

    /**
     * @brief Method to test SetRadioDabWarningAnnouncement.
     */
    @Test
    public void testSetRadioDabWarningAnnouncement() throws Exception {
        radioSettingsManager.setRadioDabWarningAnnouncement(0);
    }

    /**
     * @brief Method to test SetRadioDabWeatherFlash.
     */
    @Test
    public void testSetRadioDabWeatherFlash() throws Exception {
        radioSettingsManager.setRadioDabWeatherFlash(0);
    }

    /**
     * @brief Method to test SetRadioDabRoadTrafficFlash.
     */
    @Test
    public void testSetRadioDabRoadTrafficFlash() throws Exception {
        radioSettingsManager.setRadioDabRoadTrafficFlash(0);
    }

    /**
     * @brief Method to test setRadioEmergencyAlarm
     */
    @Test
    public void testsetRadioEmergencyAlarm() throws Exception {
        radioSettingsManager.setRadioEmergencyAlarm(0);
    }


    /**
     * @brief Method to test SetRadioDabSelectAll.
     */
    @Test
    public void testSetRadioDabSelectAll() throws Exception {
        radioSettingsManager.setRadioDabSelectAll(0);
    }

    /**
     * @brief Method to test UpdateTrafficAnnouncementStatus.
     */
    @Test
    public void testUpdateTrafficAnnouncementStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(265)).thenReturn(1);
        radioSettingsManager.updateTrafficAnnouncementStatus(0);
    }


    /**
     * @brief Method to test ClearAnnouncement.
     */
    @Test
    public void testClearRadioTraficAnnouncement() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(RADIO_DAB_ANNOUNCEMENT_RES)).thenReturn(RadioConstants.DEFAULT_VALUE);
        when(cacheData.get(RADIO_TRAFFIC_ANNOUNCEMENT_RES)).thenReturn(RadioConstants.ONE_VALUE);
        radioSettingsManager.clearAnnouncement(0);
    }

    /**
     * @brief Method to test ClearAnnouncement.
     */
    @Test
    public void testClearAnnouncement() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(RADIO_DAB_ANNOUNCEMENT_RES)).thenReturn(RadioConstants.ONE_VALUE);
        when(cacheData.get(RADIO_TRAFFIC_ANNOUNCEMENT_RES)).thenReturn(RadioConstants.ONE_VALUE);
        radioSettingsManager.clearAnnouncement(ZERO_VALUE);
    }

    /**
     * @brief Method to test UpdateDabAnnouncementStatus.
     */
    @Test
    public void testUpdateDabAnnouncementStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(RADIO_DAB_ANNOUNCEMENT_RES)).thenReturn(ZERO_VALUE);
        radioSettingsManager.updateDabAnnouncementStatus(ZERO_VALUE);
    }

    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void testUpdateAlternativeFrequencyStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(0);
        when(cacheData.get(267)).thenReturn(0);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateAlternativeFrequencyStatus(0);
    }

    /**
     * @brief Method to test UpdateRegionalStatus.
     */
    @Test
    public void testUpdateRegionalStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(RADIO_ALTERNATIVE_FREQUENCY_RES)).thenReturn(ZERO_VALUE);
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES)).thenReturn(ONE_VALUE);;
        when(cacheData.get(RADIO_ALTERNATIVE_FREQUENCY_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(RADIO_REGIONAL_RES)).thenReturn(ZERO_VALUE);
        radioSettingsManager.updateEventAnnouncementStatus(ZERO_VALUE);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(ZERO_VALUE);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(ZERO_VALUE);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn(DUMMY_SETTINGS_JSON_DATA_RESPONSE);
        radioSettingsManager.updateRegionalStatus(ZERO_VALUE);
    }

    /**
     * @brief Method to test UpdateEventAnnouncementStatus.
     */
    @Test
    public void testUpdateEventAnnouncementStatus() throws Exception {

        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateEventAnnouncementStatus(0);
    }

    /**
     * @brief Method to test updateDabAlarmStatus
     */
    @Test
    public void testupdateDabAlarmStatus() throws Exception {

        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateDabAlarmStatus(0);
    }


    /**
     * @brief Method to test updateEmergencyAlarmStatus
     */
    @Test
    public void testupdateEmergencyAlarmStatus() throws Exception {

        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateEmergencyAlarmStatus(0);
    }

    /**
     * @brief Method to test UpdateFinancialReportStatus.
     */
    @Test
    public void testUpdateFinancialReportStatus() throws Exception {

        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateFinancialReportStatus(0);
    }

    /**
     * @brief Method to test UpdateNewsFlashStatus.
     */
    @Test
    public void testUpdateNewsFlashStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateNewsFlashStatus(0);
    }

    /**
     * @brief Method to test UpdateDabProgramInformationStatus.
     */
    @Test
    public void testUpdateDabProgramInformationStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateDabProgramInformationStatus(0);
    }

    /**
     * @brief Method to test UpdateDabSpecialEventStatus.
     */
    @Test
    public void testUpdateDabSpecialEventStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateDabSpecialEventStatus(0);
    }

    /**
     * @brief Method to test UpdateProfile.
     */
    @Test
    public void testUpdateProfile() throws Exception {
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateProfile();
        verify(mProfileManager,atLeastOnce()).saveRadioSettingsData("createRadioSettingsJsonDataResponse");
    }

    /**
     * @brief Method to test UpdateSportsReportStatus.
     */
    @Test
    public void testUpdateSportsReportStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateSportsReportStatus(0);
    }

    /**
     * @brief Method to test UpdateTransportFlashStatus.
     */
    @Test
    public void testUpdateTransportFlashStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateTransportFlashStatus(0);
    }

    /**
     * @brief Method to test UpdateWeatherFlashStatus.
     */
    @Test
    public void testUpdateWeatherFlashStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateWeatherFlashStatus(0);
    }

    /**
     * @brief Method to test UpdateRoadTrafficFlashStatus.
     */
    @Test
    public void testUpdateRoadTrafficFlashStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateRoadTrafficFlashStatus(0);

    }

    /**
     * @brief Method to test UpdateSettingsListItemState.
     */
    @Test
    public void testUpdateSettingsListItemState() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateSettingsListItemState(0);
    }

    /**
     * @brief Method to test UpdateWarningAnnouncementStatus.
     */
    @Test
    public void testUpdateWarningAnnouncementStatus() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.updateWarningAnnouncementStatus(0);
    }

    /**
     * @brief Method to test SetSelectAll.
     */
    @Test
    public void testSetSelectAll() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(0);
        radioSettingsManager.setSelectAll();
    }

    /**
     * @brief Method to test UpdateDabAnnouncemntCategory.
     */
    @Test
    public void testUpdateDabAnnouncemntCategory() throws Exception {
        radioSettingsManager.updateDabAnnouncemntCategory(0);
    }


    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void testUpdateAlternativeFrequencyStatusEnabled() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(1);
        when(cacheData.get(267)).thenReturn(0);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateAlternativeFrequencyStatus(0);
    }

    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void testUpdateAlternativeFrequencyStatusDisabled() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(0);
        when(cacheData.get(267)).thenReturn(1);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateAlternativeFrequencyStatus(0);
    }


    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void testUpdateAlternativeFrequencyStatusBothEnabled() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(1);
        when(cacheData.get(267)).thenReturn(1);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateAlternativeFrequencyStatus(0);
    }


    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void testUpdateAlternativeFrequencyStatusInvalid() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(2);
        when(cacheData.get(267)).thenReturn(1);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateAlternativeFrequencyStatus(0);
    }






    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void test_updateRegionalStatusEnabled() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(1);
        when(cacheData.get(267)).thenReturn(0);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateRegionalStatus(0);
    }

    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void test_updateRegionalStatussDisabled() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(0);
        when(cacheData.get(267)).thenReturn(1);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateRegionalStatus(0);
    }


    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void test_updateRegionalStatusBothEnabled() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(1);
        when(cacheData.get(267)).thenReturn(1);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateRegionalStatus(0);
    }


    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void testupdateRegionalStatusInvalid() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(2);
        when(cacheData.get(267)).thenReturn(1);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateRegionalStatus(0);
    }
    /**
     * @brief Method to test UpdateAlternativeFrequencyStatus.
     */
    @Test
    public void test_updateRegionalStatusInvalid() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(266)).thenReturn(0);
        when(cacheData.get(267)).thenReturn(0);
        when(mRadioFrameWorkInterface.setAf(anyInt())).thenReturn(0);
        when(mRadioFrameWorkInterface.setServiceFollowing(anyInt())).thenReturn(0);
        when(mProfileManager.createRadioSettingsJsonData((ArrayMap<Integer, Integer>) any())).thenReturn("createRadioSettingsJsonDataResponse");
        radioSettingsManager.updateRegionalStatus(0);
    }


    /**
     * @brief Method to test SetSelectAll.
     */
    @Test
    public void test_SetSelectAllNonZeroCount() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES)).thenReturn(ONE_VALUE);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES)).thenReturn(ONE_VALUE);;
        radioSettingsManager.setSelectAll();
    }

    /**
     * @brief Method to test updateTimeFormat.
     */
    @Test
    public void testupdateTimeFormat() throws Exception {
        radioSettingsManager.updateTimeFormat(0);
        verify(mRadioCommonInfo, times(1)).setTimeFormat(0);
        Mockito.verifyNoMoreInteractions(mRadioCommonInfo);
    }

    /**
     * @brief Method to test setDisplayImageType.
     */
    @Test
    public void test_setDisplayImageType() throws Exception {
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES)).thenReturn(0);
        radioSettingsManager.setDisplayImageType(0);
    }

    /**
     * @brief Method to test setDabSlideShowSettingStatus.
     */
    @Test
    public void test_setDabSlideShowSettingStatus() throws Exception {
        radioSettingsManager.setDabSlideShowSettingStatus(0);
    }

    /**
     * @brief Method to test notifySlideShowSettingsToHmi.
     */
    @Test
    public void test_notifySlideShowSettingsToHmi() throws Exception {
        radioSettingsManager.notifySlideShowSettingsToHmi(0);
    }

    /**
     * @brief Method to test notifySlideShowSettingsToHmi.
     */
    @Test
    public void test_setAfStatusForHmi() throws Exception {
        radioSettingsManager.setAfStatusForHmi(0);
    }

    /**
     * @brief Method to test setSourceNotification
     */
    @Test
    public void test_setSourceNotifications(){
        radioSettingsManager.setSourceNotifications(mSourceNotifications);
    }

}
