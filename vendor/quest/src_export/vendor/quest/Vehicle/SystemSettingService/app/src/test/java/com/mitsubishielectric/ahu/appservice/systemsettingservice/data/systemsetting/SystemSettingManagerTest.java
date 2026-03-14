package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting;

import static android.content.Context.LOCATION_SERVICE;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyByte;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.graphics.drawable.Icon;
import android.location.Location;
import android.location.LocationManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.LocationTracker;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.OutSideRtcGetResStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TelematicTimeDateStatusNotificationStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.InteractionResponseStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.SettingResponseStructure;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountManager.class})
public class SystemSettingManagerTest {

    @Mock
    VehicleCfgManager mVehicleCfgManager;

    @Mock
    PopupControlManager mPopupControlManager;

    @Mock
    InteractionResponseStructure mInteractionData;

    @Mock
    DdControlManager mDdControlManager;

    @Mock
    Util mUtil;

    @Mock
    OutSideRtcGetResStructure mRtcGetResStructucture;

    @Mock
    TelematicTimeDateStatusNotificationStructure mTimeDateStatus;

    @Mock
    LocationTracker mLocaionTracker;

    PersonalAccountManager mPersonalAccountManager;

    @Mock
    ICpuComServiceListener mCpuComServiceListener;

    SettingResponseStructure mSettingData;

    @Mock
    Timer mLanguagePopupCancelTimer;

    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    HashMap<Integer, Integer> mPropertyValueMap;

    @Mock
    Context mContext;
    /**
     * Variable to store mocked object of Location.
     */
    @Mock
    Location mLocation;
    /**
     * Variable to store mocked object of LocationManager.
     */
    @Mock
    LocationManager mLocationManager;

    /**
     * Variable to store  object of SystemSettingManager.
     */
    @Mock
    SystemSettingManager systemSettingManager;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in systemSettingManager class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = systemSettingManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(systemSettingManager, value);

    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
      /*  PowerMockito.mockStatic(SystemSettingManager.class);
        PowerMockito.when(SystemSettingManager.getInstance()).thenReturn(systemSettingManager);*/
       /* PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.when(PersonalAccountManager.getInstance()).thenReturn(mPersonalAccountManager);
    */
        when(mContext.getSystemService(LOCATION_SERVICE)).thenReturn(mLocationManager);
        when(mContext.getSystemService(LocationManager.GPS_PROVIDER)).thenReturn(mLocation);
    }


    @Test
    public void testGetInstance() throws Exception {
        Object result = systemSettingManager.getInstance();
        Assert.assertNotNull(result);
    }

    @Test
    public void testSubscribeListener() throws Exception {
        systemSettingManager.subscribeListener(null);
    }

    @Test
    public void testUnsubscribeListener() throws Exception {
        systemSettingManager.unsubscribeListener(null);
    }

    @Test
    public void testSubscribeSystemSettingsListener() throws Exception {
        systemSettingManager.subscribeSystemSettingsListener(0, null);
    }

    @Test
    public void testUnsubscribeSystemSettingsListener() throws Exception {
        systemSettingManager.unsubscribeSystemSettingsListener(0, null);
    }

    @Test
    public void testSetStatus() throws Exception {

        setPrivateField("mPropertyValueMap", mPropertyValueMap);
        setPrivateField("mLocaionTracker", mLocaionTracker);
        when(mPropertyValueMap.get(SysInterfaceConstant.Kind
                .PROXI_GPS_PRESENCE)).thenReturn(1);
        systemSettingManager.getStatus(0);

        systemSettingManager.checkGpsEnabled();
        systemSettingManager.setContext(mContext);
        systemSettingManager.isTelematicKind(0);
        systemSettingManager.isMainStatusNotificationKind(0);
        systemSettingManager.getIconFromDrawable(null);
        systemSettingManager.getStorageType();
        mPopupControlManager.createIntent();
        mPopupControlManager.setPopupPosition(0, 0);

    }


    @Test
    public void testPlayConfirmationTone() throws Exception {
        systemSettingManager.playConfirmationTone(0);
    }

    @Test
    public void testSetContext() throws Exception {
        systemSettingManager.setContext(null);
    }

    @Test
    public void testGetStatus() throws RemoteException {
        systemSettingManager.setContext(mContext);
        systemSettingManager.isTelematicKind(0);
        systemSettingManager.getStorageType();
        int result = systemSettingManager.getStatus(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testOnCpuComServiceBinderReceived() throws Exception {
        systemSettingManager.onCpuComServiceBinderReceived();
    }

    @Test
    public void testSetVehicleTime() throws Exception {
        when(mTimeDateStatus.getYear()).thenReturn(0);
        when(mTimeDateStatus.getMonth()).thenReturn(0);
        when(mTimeDateStatus.getDay()).thenReturn(0);
        when(mTimeDateStatus.getHour()).thenReturn(0);
        when(mTimeDateStatus.getMinute()).thenReturn(0);
        systemSettingManager.setVehicleTime();
    }

    @Test
    public void testNotifyDateTime() throws Exception {


        systemSettingManager.notifyDateTime();
    }

    @Test
    public void testSetDefaultDateTime() throws Exception {
        systemSettingManager.setDefaultDateTime();
    }

    @Test
    public void testHandleGpsTime() throws Exception {
        when(systemSettingManager.getStatus(anyInt())).thenReturn(0);
        when(systemSettingManager.isTelematicKind(anyInt())).thenReturn(true);
        when(systemSettingManager.getStorageType()).thenReturn(0);
        when(mLocaionTracker.getGpsTime()).thenReturn("getGpsTimeResponse");

        systemSettingManager.handleGpsTime();
    }


    @Test
    public void testHandleGpsState() throws Exception {
        when(systemSettingManager.checkGpsEnabled()).thenReturn(true);

        systemSettingManager.handleGpsState(false);
    }

    @Test
    public void testSetSystemTimeClock() throws Exception {
        systemSettingManager.setSystemTimeClock(null, "IPC", false);
    }

    @Test
    public void testRtcGetResponse() throws Exception {
        when(systemSettingManager.checkGpsEnabled()).thenReturn(true);
        when(mRtcGetResStructucture.getMonth()).thenReturn((byte) 0);
        when(mRtcGetResStructucture.getDay()).thenReturn((byte) 0);
        when(mRtcGetResStructucture.getHour()).thenReturn((byte) 0);
        when(mRtcGetResStructucture.getMinute()).thenReturn((byte) 0);
        when(mRtcGetResStructucture.getResultYear()).thenReturn(0);
        when(mRtcGetResStructucture.checkRtcValid()).thenReturn(true);


        systemSettingManager.rtcGetResponse(new byte[]{(byte) 0});
    }

    @Test
    public void testCheckGpsEnabled() throws Exception {


        boolean result = systemSettingManager.checkGpsEnabled();
        Assert.assertEquals(true, result);
    }

    @Test
    public void testSendManualDisplayModeData() throws Exception {
        systemSettingManager.sendManualDisplayModeData(0, 0);
    }

    @Test
    public void testSendInteractionStatusRequest() throws Exception {
        systemSettingManager.sendInteractionStatusRequest(0, 0);
    }

    @Test
    public void testNotifyStatus() throws Exception {
        systemSettingManager.notifyStatus(0, 0);
    }

    @Test
    public void testSendTelematicTimeDate() throws Exception {

        systemSettingManager.sendTelematicTimeDate();
    }

    @Test
    public void testOnVehicleConfigServiceBinderReceived() throws Exception {
        when(mVehicleCfgManager.getByte(anyString(), any())).thenReturn(0);

        systemSettingManager.onVehicleConfigServiceBinderReceived();
    }

    @Test
    public void testSetDefaultUnitValue() throws Exception {
        systemSettingManager.setDefaultUnitValue();
    }

    @Test
    public void testIsTelematicKind() throws Exception {
        boolean result = systemSettingManager.isTelematicKind(0);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testIsMainStatusNotificationKind() throws Exception {
        boolean result = systemSettingManager.isMainStatusNotificationKind(0);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testShowPopup() throws Exception {
        systemSettingManager.getIconFromDrawable(null);
        mPopupControlManager.createIntent();
        mPopupControlManager.setPopupPosition(0, 0);
        systemSettingManager.setContext(mContext);

    }

    @Test
    public void testSetInteractionCommand() throws Exception {
        when(mInteractionData.getAudioAutoOnRadio()).thenReturn((byte) 0);
        when(mInteractionData.getRadioOffWithDoor()).thenReturn((byte) 0);

        systemSettingManager.setInteractionCommand(new byte[]{(byte) 0});
    }

    @Test
    public void testOnDdServiceBinderReceived() throws Exception {
        when(mDdControlManager.getJudgementState(any())).thenReturn(ERestrictionState.RESTRICTED);

        systemSettingManager.onDdServiceBinderReceived();
    }

    @Test
    public void testGetDriverDistractionStatus() throws Exception {
        when(mDdControlManager.getJudgementState(any())).thenReturn(ERestrictionState.RESTRICTED);

        systemSettingManager.getDriverDistractionStatus();
    }

    @Test
    public void testOnIsmBinderReceived() throws Exception {
        systemSettingManager.onIsmBinderReceived();
    }

    @Test
    public void testRegisterIsmBinderReceiver() throws Exception {
        systemSettingManager.registerIsmBinderReceiver();
    }

    @Test
    public void testOnVehiclePwrManagerBinderReceived() throws Exception {
        systemSettingManager.onVehiclePwrManagerBinderReceived();
    }

    @Test
    public void testRegisterVehiclePwrManagerBinderReceiver() throws Exception {
        systemSettingManager.registerVehiclePwrManagerBinderReceiver();
    }

    @Test
    public void testSetSettingCommand() throws Exception {
        when(mPopupControlManager.cancel(anyInt(), anyBoolean())).thenReturn(true);
        when(mUtil.getPropertyValueMap()).thenReturn(new HashMap<Integer, Integer>() {{
            put(Integer.valueOf(0), Integer.valueOf(0));
        }});
        when(mUtil.getVehicleServicePropertyConstantForLanguage(anyInt(), anyByte())).thenReturn(0);
        when(mPersonalAccountManager.getInstance()).thenReturn(PersonalAccountManager.getInstance
        ());
        when(mPersonalAccountManager.getLanguageIds()).thenReturn(new int[]{0});
        when(mPersonalAccountManager.getDefaultLanguageIds()).thenReturn(0);
        when(mPersonalAccountManager.getmAdditionalLanguageIds()).thenReturn(new int[]{0});
        when(mPersonalAccountManager.getUpdateLanguageResponseStatus()).thenReturn(true);
        when(mSettingData.getLanguage()).thenReturn((byte) 0);
        when(mSettingData.getPamAlertMode()).thenReturn((byte) 0);
        when(mSettingData.getHourMode()).thenReturn((byte) 0);
        when(mSettingData.getPamAlertFrontVolume()).thenReturn((byte) 0);
        when(mSettingData.getPamAlertRearVolume()).thenReturn((byte) 0);
        when(mLanguagePopupCancelTimer.isRunning()).thenReturn(true);

        systemSettingManager.setSettingCommand(new byte[]{(byte) 0});
    }

    @Test
    public void testUpdateThemeId() throws Exception {
        systemSettingManager.updateThemeId(0);
    }

    @Test
    public void testHandleBroadcastEvent() throws Exception {
        if (systemSettingManager != null) {
            systemSettingManager.getIconFromDrawable(null);
            mPopupControlManager.createIntent();
            mPopupControlManager.setPopupPosition(0, 0);

            systemSettingManager.handleBroadcastEvent(null);
        }
    }

    @Test
    public void testSetDevOptionOnStart() throws Exception {
        if (systemSettingManager != null) {
            systemSettingManager.setDevOptionOnStart();
        }
    }

    @Test
    public void testGetSettingsList() throws Exception {
        List<SettingsListItem> result = systemSettingManager.getSettingsList(0);
        Assert.assertNotEquals(null, result);
    }

    @Test
    public void testGetIconFromDrawable() throws Exception {
        Icon result = SystemSettingManager.getIconFromDrawable(null);
        Assert.assertEquals(null, result);
    }

    @Test
    public void testGetStorageType() throws Exception {
        int result = systemSettingManager.getStorageType();
        Assert.assertEquals(0, result);
    }
}