/*
 * @file      VehicleFuncServiceManagerTest.java
 * @brief     This class contains the Junit test case for VehicleFuncServiceManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roshan K
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.ArrayMap;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.settings.RadioSettingsManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SettingsValueConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import androidx.collection.ArraySet;

/**
 * @brief Junit Test class for VehicleFuncServiceManagerTest.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleFuncServiceManager.class,
        RadioServiceManager.class,
        RadioSettingsManager.class,
        ISystemSettingServiceInterface.Stub.class, SettingsValueConstants.class})
public class VehicleFuncServiceManagerTest {

    /**
     * Member variable for keeping the instance of RadioServiceInterface
     */
    @InjectMocks
    private VehicleFuncServiceManager vehicleFuncServiceManager;

    /**
     * Instance of ISystemSettingServiceInterface
     */
    @Mock
    private ISystemSettingServiceInterface mSystemSettingServiceInterface;


    /**
     * Member variable for keeping the instance of IVehicleFuncListener.
     */
    @Mock
    VehicleFuncServiceManager.IVehicleFuncListener mVehicleFuncListener;

    /**
     * Member variable for keeping the instance of mContext.
     */
    @Mock
    private Context mContext;

    @Mock
    SettingsValueConstants mSettingsValueConstants;

    /**
     * Member variable for keeping the instance of ArrayMap.
     */
    @Mock
    ArrayMap<Integer, Integer> cacheData;





    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        vehicleFuncServiceManager = new VehicleFuncServiceManager();
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SettingsValueConstants.class);
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.mockStatic(ISystemSettingServiceInterface.Stub.class);
        PowerMockito.mockStatic(RadioSettingsManager.class);
        PowerMockito.when(RadioServiceManager.getRadioServiceManagerInstance())
                .thenReturn(mock(RadioServiceManager.class));
        PowerMockito.when(RadioSettingsManager.getRadioSettingsManager())
                .thenReturn(mock(RadioSettingsManager.class));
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
    }

        @Test
        public void notifySelectAllSettingsTest() {
            try {
                setReflectPrivateField("mSystemSettingServiceInterface").set(vehicleFuncServiceManager, mSystemSettingServiceInterface);
            } catch (IllegalAccessException | NoSuchFieldException e) {
                e.printStackTrace();
            }
            vehicleFuncServiceManager.setRadioTrafficAnnouncement(100);
            try {
                verify(mSystemSettingServiceInterface,times(1)).setStatus(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES, 100);
                verify(mSystemSettingServiceInterface,times(1)).setStatus(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY, 1);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
            verifyNoMoreInteractions(mSystemSettingServiceInterface);
            Assert.assertNotNull(mSystemSettingServiceInterface);
        }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = vehicleFuncServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test GetInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        VehicleFuncServiceManager result = VehicleFuncServiceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test InitVfSettings.
     */
    @Test
    public void testInitVfSettings() throws Exception {
        vehicleFuncServiceManager.initVfSettings();
    }

    /**
     * @brief Method to test SetRadioTrafficAnnouncement.
     */
    @Test
    public void testSetRadioTrafficAnnouncement() throws Exception {
        vehicleFuncServiceManager.setRadioTrafficAnnouncement(0);
    }

    /**
     * @brief Method to test getTimeFormat.
     */
    @Test
    public void testGetTimeFormat() throws Exception {
        vehicleFuncServiceManager.getTimeFormat();
    }

    /**
     * @brief Method to test SetRadioDabAnnouncement.
     */
    @Test
    public void testSetRadioDabAnnouncement() throws Exception {
        vehicleFuncServiceManager.setRadioDabAnnouncement(0);
    }

    /**
     * @brief Method to test SetRadioAlternativeFrequency.
     */
    @Test
    public void testSetRadioAlternativeFrequency() throws Exception {
        vehicleFuncServiceManager.setRadioAlternativeFrequency(0);
    }

    /**
     * @brief Method to test SetRadioRegional.
     */
    @Test
    public void testSetRadioRegional() throws Exception {
        vehicleFuncServiceManager.setRadioRegional(0);
    }

    /**
     * @brief Method to test SetRadioDabEventAnnouncement.
     */
    @Test
    public void testSetRadioDabEventAnnouncement() throws Exception {
        vehicleFuncServiceManager.setRadioDabEventAnnouncement(0);
    }

    /**
     * @brief Method to test SetRadioDabFinancialReport.
     */
    @Test
    public void testSetRadioDabFinancialReport() throws Exception {
        vehicleFuncServiceManager.setRadioDabFinancialReport(0);
    }

    /**
     * @brief Method to test SetRadioDabNewsFlash.
     */
    @Test
    public void testSetRadioDabNewsFlash() throws Exception {
        vehicleFuncServiceManager.setRadioDabNewsFlash(0);
    }

    /**
     * @brief Method to test SetRadioDabProgramInformation.
     */
    @Test
    public void testSetRadioDabProgramInformation() throws Exception {
        vehicleFuncServiceManager.setRadioDabProgramInformation(0);
    }

    /**
     * @brief Method to test SetRadioDabSpecialEvent.
     */
    @Test
    public void testSetRadioDabSpecialEvent() throws Exception {
        vehicleFuncServiceManager.setRadioDabSpecialEvent(0);
    }

    /**
     * @brief Method to test testSetRadioDabSportReport.
     */
    @Test
    public void testSetRadioDabSportReport() throws Exception {
        vehicleFuncServiceManager.setRadioDabSportReport(0);
    }

    /**
     * @brief Method to test SetRadioDabTransportFlash.
     */
    @Test
    public void testSetRadioDabTransportFlash() throws Exception {
        vehicleFuncServiceManager.setRadioDabTransportFlash(0);
    }

    /**
     * @brief Method to test SetRadioDabWarningAnnouncement.
     */
    @Test
    public void testSetRadioDabWarningAnnouncement() throws Exception {
        vehicleFuncServiceManager.setRadioDabWarningAnnouncement(0);
    }

    /**
     * @brief Method to test SetRadioDabWeatherFlash.
     */
    @Test
    public void testSetRadioDabWeatherFlash() throws Exception {
        PowerMockito.mockStatic(SettingsValueConstants.class);
        when(SettingsValueConstants.getInstance()).thenReturn(mSettingsValueConstants);
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(265)).thenReturn(1);
        vehicleFuncServiceManager.setRadioDabWeatherFlash(0);
    }

    /**
     * @brief Method to test SetRadioDabTrafficFlashFlash.
     */
    @Test
    public void testSetRadioDabTrafficFlashFlash() throws Exception {
        vehicleFuncServiceManager.setRadioDabTrafficFlashFlash(0);
    }

    /**
     * @brief Method to test setRadioEmergencyAlarm disable.
     */
    @Test
    public void test_setRadioEmergencyAlarm_disable() throws Exception {
        PowerMockito.mockStatic(SettingsValueConstants.class);
        when(SettingsValueConstants.getInstance()).thenReturn(mSettingsValueConstants);
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(265)).thenReturn(1);
        vehicleFuncServiceManager.setRadioEmergencyAlarm(RadioConstants.ZERO_VALUE);
    }

    /**
     * @brief Method to test setRadioEmergencyAlarm enable.
     */
    @Test
    public void test_setRadioEmergencyAlarm_enable() throws Exception {
        PowerMockito.mockStatic(SettingsValueConstants.class);
        when(SettingsValueConstants.getInstance()).thenReturn(mSettingsValueConstants);
        when(mSettingsValueConstants.getSettings()).thenReturn(cacheData);
        when(cacheData.get(265)).thenReturn(1);
        vehicleFuncServiceManager.setRadioEmergencyAlarm(RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test SetRadioDabSelectAll.
     */
    @Test
    public void testSetRadioDabSelectAll() throws Exception {
        vehicleFuncServiceManager.setRadioDabSelectAll(0);
    }

    /**
     * @brief Method to test SetRadioSetupListItem.
     */
    @Test
    public void testSetRadioSetupListItem() throws Exception {
        vehicleFuncServiceManager.setRadioSetupListItem();
    }

    /**
     * @brief Method to test SetRadioSetupListItemMarket.
     */
    @Test
    public void testSetRadioSetupListItemMarket() throws Exception {
        PowerMockito.when(RadioServiceManager.getRadioServiceManagerInstance().getMarketArea()).thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        vehicleFuncServiceManager.setRadioSetupListItem();
    }

    /**
     * @brief Method to test setRadioDabAlarm.
     */
    @Test
    public void testSetRadioDabAlarm() throws Exception {
        vehicleFuncServiceManager.setRadioDabAlarm(0);
    }

    /**
     * @brief Method to test notifySelectAllSettings.
     */
    @Test
    public void test_notifySelectAllSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ, 1);
    }

    /**
     * @brief Method to test notifyDabAnnouncementCategory.
     */
    @Test
    public void test_notifyDabAnnouncementCategory() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_REQ, 1);
    }

    /**
     * @brief Method to test notifyWeatherFlashSettings.
     */
    @Test
    public void test_notifyWeatherFlashSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ, 1);
    }

    /**
     * @brief Method to test notifyTimeFormat.
     */
    @Test
    public void test_notifyTimeFormat() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.FORMAT_12_24, 1);
    }

    /**
     * @brief Method to test notifyDabAlarm.
     */
    @Test
    public void test_notifyDabAlarm() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_REQ, 1);
    }


    /**
     * @brief Method to test notifyRoadTrafficFlashSettings.
     */
    @Test
    public void test_notifyRoadTrafficFlashSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_REGIONAL_REQ, 1);
    }

    /**
     * @brief Method to test notifyWarningAnnouncementSettings.
     */
    @Test
    public void test_notifyWarningAnnouncementSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ, 1);
    }

    /**
     * @brief Method to test notifyTransportFlashSettings.
     */
    @Test
    public void test_notifyTransportFlashSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_REQ, 1);
    }

    /**
     * @brief Method to test notifySportsReportSettings.
     */
    @Test
    public void test_notifySportsReportSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_REQ, 1);
    }

    /**
     * @brief Method to test notifySpecialEventSettings.
     */
    @Test
    public void test_notifySpecialEventSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ, 1);
    }

    /**
     * @brief Method to test notifyProgramInformationSettings.
     */
    @Test
    public void test_notifyProgramInformationSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_REQ, 1);
    }

    /**
     * @brief Method to test notifyNewsFlashSettings.
     */
    @Test
    public void test_notifyNewsFlashSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_REQ, 1);
    }

    /**
     * @brief Method to test notifyFinancialReportSettings.
     */
    @Test
    public void test_notifyFinancialReportSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_REQ, 1);
    }

    /**
     * @brief Method to test notifyEventAnnouncementSettings.
     */
    @Test
    public void test_notifyEventAnnouncementSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ, 1);
    }

    /**
     * @brief Method to test notifyRegionalSettings.
     */
    @Test
    public void test_notifyRegionalSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_REQ, 1);
    }

    /**
     * @brief Method to test notifyAlternativefrequencySettings.
     */
    @Test
    public void test_notifyAlternativefrequencySettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ, 1);
    }

    /**
     * @brief Method to test notifyRadioTrafficAnnouncementSettings.
     */
    @Test
    public void test_notifyRadioTrafficAnnouncementSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ, 1);
    }

    /**
     * @brief Method to test notifyDabAnnouncementSettings.
     */
    @Test
    public void test_notifyDabAnnouncementSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES, 1);
    }

    /**
     * @brief Method to test notifyEmergencyAlarmSettings method.
     */
    @Test
    public void test_notifyEmergencyAlarmSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_REQ, RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test notifyRadioSetup.
     */
    @Test
    public void test_notifyRadioSetup() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_SET_UP, 1);
    }

    /**
     * @brief Method to test getSystemSettingsListenerField.
     */
    private Field getSystemSettingsListenerField(String mSystemSettingServiceListener) throws NoSuchFieldException {
        Field privateField = VehicleFuncServiceManager.class.getDeclaredField(mSystemSettingServiceListener);
        privateField.setAccessible(true);
        return privateField;
    }

    /**
     * @brief Method to test service_connected.
     */
    @Test
    public void test_service_connected() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = getSystemSettingsListenerField("mServiceConnection");
        ServiceConnection connection = (ServiceConnection) privateField.get(vehicleFuncServiceManager);
        connection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * @brief Method to test service_disconnected.
     */
    @Test
    public void test_service_disconnected() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = getSystemSettingsListenerField("mServiceConnection");
        ServiceConnection connection = (ServiceConnection) privateField.get(vehicleFuncServiceManager);
        connection.onServiceDisconnected(mock(ComponentName.class));
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void test_init() {
        vehicleFuncServiceManager.init(mContext, mVehicleFuncListener);
    }

    /**
     * @brief Method to test notifySlideShowSettings.
     */
    @Test
    public void test_notifySlideShowSettings() throws Exception {
        Field privateField = getSystemSettingsListenerField("mSystemSettingServiceListener");
        ISystemSettingServiceListener listener = (ISystemSettingServiceListener) privateField.get(vehicleFuncServiceManager);
        listener.notifyStatus(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_REQ, 1);
    }

    /**
     * @brief Method to test setDisplayImageTypeToVf.
     */
    @Test
    public void test_setDisplayImageTypeToVf() throws Exception {
        vehicleFuncServiceManager.setDisplayImageTypeToVf(0);
    }
}
