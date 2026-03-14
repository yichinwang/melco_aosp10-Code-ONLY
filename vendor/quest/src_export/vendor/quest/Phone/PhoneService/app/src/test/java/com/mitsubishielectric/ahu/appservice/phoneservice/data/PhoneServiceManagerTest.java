/**
 * @file      PhoneServiceManagerTest.java
 * @brief     Test class for testing all contacts and call related functionality.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha C N
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.telecom.Call;
import android.telecom.PhoneAccountHandle;
import android.telecom.TelecomManager;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.cpucom.CanSignalCpuComManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.BluetoothHeadsetManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.notifications.NotificationCenterManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.recents.RecentCallsManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.DisplayInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyMedia;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyVehicle;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyCallStatus;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Any;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.IntStream;

import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.MARKET_TYPE_APAC;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyByte;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.floatThat;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyObject;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


/**
 * @brief Class used to test PhoneServiceManager
 */

@Config(manifest= Config.NONE)
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, CallDbHandler.class, PhoneServiceManager.class, PhoneExternalInputKeyManager.class,
        DriverDistractionManager.class, PhoneInfotainmentStateManager.class, VCString.class, IpcPhoneServiceManager.class,
        VehicleConfigManager.class, BluetoothAdapter.class, PhoneAudioManager.class,AudioManager.class,
        IPersonalAccountListener.class, CallStateManager.class, BluetoothHeadsetManager.class, RecentCallsManager.class, FavoriteContactManager.class,
        PersonalAccountManager.class, SystemSettingsInterfaceManager.class, CanSignalCpuComManager.class, PhoneServiceUtilities.class,
        DeviceMirroringServiceManager.class, ExternalInputKeyManager.class, PhoneFeatureSetServiceManager.class})
public class PhoneServiceManagerTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    private LogUtility mLogerInstance;

    /**
     * Instance of IIpcPhoneServiceNotifications.
     */
    @Mock
    private IIpcPhoneServiceNotifications mIIpcPhoneServiceNotifications;

    /**
     * Instance of IpcPhoneServiceManager.
     */
    @Mock
    private IpcPhoneServiceManager mIpcPhoneServiceManager;

    /**
     * Instance of PhoneFeatureSetServiceManager to communicate with FeatureSetService.
     */
    @Mock
    private PhoneFeatureSetServiceManager mPhoneFeatureSetServiceManager;

    /**
     * Instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<INotifyHMI> mCallbacks;

    /**
     * Instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<INotifyVehicle> mVehicleCallbacks;

    /**
     * Instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<INotifyVehicle> mStatusCallbacks;

    /**
     * Instance of Context class.
     */
    @Mock
    Context mContext;

    /**
     * Instance of FavoriteContactManager.
     */
    private FavoriteContactManager mFavoriteContactManager;

    /**
     * Instance of IDeviceManagerService.
     */
    @Mock
    private IDeviceManagerService mDeviceService;

    /**
     * Instance of ContactsManager.
     */
    @Mock
    private ContactsManager mContactsManager;

    /**
     * Instance of List class.
     */
    @Mock
    private List<String> mEmergencyNumbers;

    /**
     * Instance of PhoneDbHandler.
     */
    private PhoneDbHandler mPhoneDbHandler;

    /**
     * Instance of DriverDistractionManager.
     */
    @Mock
    private DriverDistractionManager mDriverDistractionManager;

    /**
     * Instance of PhoneExternalInputKeyManager.
     */
    @Mock
    private PhoneExternalInputKeyManager mPhoneExternalInputKeyManager;

    /**
     * Instance of PhoneInfotainmentStateManager.
     */
    @Mock
    private PhoneInfotainmentStateManager mInfotainmentStateManager;

    /**
     * Instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<INotifyMedia> mMediaCallbacks;

    /**
     * Instance of CopyOnWriteArrayList.
     */
    @Mock
    private CopyOnWriteArrayList<String> mUserSelectedDevices;

    /**
     * Instance of NotificationCenterManager.
     */
    @Mock
    private NotificationCenterManager mNotificationCenterManager;

    /**
     * Instance of PhoneServiceManagerEventHandler.
     */
    @Mock
    private PhoneServiceManagerEventHandler mPhoneServiceManagerEventHandler;

    /**
     * Instance of Map.
     */
    @Mock
    private Map<String, DeviceData> mPairedDeviceListMap;

    /**
     * Instance of FavoriteContactData
     */
    @Mock
    PackageManager mPackageManager;

    /**
     * Instance of CallListItem
     */
    @Mock
    CallListItem mCallListItem;

    /**
     * Hashmap to store previously notified DeviceData
     */
    @Mock
    HashMap<String, DeviceData> mIpcPreviousDeviceDataMap;

    /**
     * Stores device id of connected devices.
     */
    Map<String, Integer> mConnectedDeviceListMap;

    /**
     * Instance of VCString
     */
    VCString mVcString;

    /**
     * Instance of CallData.
     */
    private CallData mCallData;

    /**
     * Instance of BluetoothDevice.
     */
    private BluetoothDevice mBluetoothDevice;

    /**
     * Instance of {@link DeviceData}
     */
    private DeviceData mDeviceData;

    /**
     * Device name for testing
     */
    private final String mDeviceName = "Melco Device";

    /**
     * Device address for testing
     */
    private final String mDeviceAddress = "00:11:22";

    /**
     * Connection Manager Id for testing
     */
    private int mConnectionManagerId = 9;

    /**
     * HashMap to store the deviceId id with CallStatus
     */
    private Map<String, String> mPhoneCallStatusMap = new HashMap<>();

    /**
     * Instance of FavoriteContactData
     */
    private FavoriteContactData mFavoriteContactData;

    /**
     * Instance of PhoneServiceManager
     */
    private PhoneServiceManager mPhoneServiceManager;

    /**
     * Instance of PhoneServiceManager
     */
    @Mock
    PhoneServiceManager mPhoneServiceManagerMock;

    /**
     * Instance of DeviceMirroringServiceManager
     */
    @Mock
    DeviceMirroringServiceManager mDeviceMirroringServiceManager;

    /**
     * Instance of BluetoothHeadsetManager
     */
    private BluetoothHeadsetManager mBluetoothHeadsetManager;

    /**
     * Instance of VehicleConfigManager class.
     */
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Instance of IDeviceManagerServiceStatus class.
     */
    @Mock
    IDeviceManagerServiceStatus mDeviceConnectionListener;

    /**
     * Instance of CallStateManager to handle the call operations
     */
    private CallStateManager mCallStateManager;

    /**
     * Instance of SystemSettingsInterfaceManager
     */
    SystemSettingsInterfaceManager mSystemSettingsInterfaceManager;

    /**
     * Instance of INotifyMedia
     */
    @Mock
    INotifyMedia mINotifyMedia;

    @Mock
    LogUtility sLogerInstance;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    private static final String LOG_MSG_EXCEPTION = "";
    private static final String CONST_CHANNEL_NAME_MISSED_CALLS = "Missed Calls";
    private static final String CONST_CHANNEL_DISCREPTION = "Channel Discreption";
    private static final String CONST_MISS_CALL_CHANNEL = "miss_call_channel";

    /**
     * @brief Private Method used to initialize the data members in PhoneServiceManager class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mPhoneServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPhoneServiceManager, value);

    }

    /**
     * @brief setUp method to initialize all objects
     */

    @Before
    public void setUp() throws Exception {
        mContext = PowerMockito.mock(Context.class);
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = PowerMockito.mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        Field field = ECallAssistant.class.getDeclaredField("sECallEmergencyLookUpMap");
        field.setAccessible(true);
        Map<Integer, List<String>> sECallEmergencyLookUpMap = mock(Map.class);
        field.set(mPhoneServiceManager, sECallEmergencyLookUpMap);
        when(sECallEmergencyLookUpMap.get(0)).thenReturn(null);
        mCallStateManager = PowerMockito.mock(CallStateManager.class);
        PowerMockito.whenNew(CallStateManager.class).withAnyArguments().thenReturn(mCallStateManager);
        PowerMockito.suppress(methodsDeclaredIn(CanSignalCpuComManager.class));
        PowerMockito.suppress(IExternalInputKeyServiceListener.Stub.class.getConstructor());
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleConfigManager = PowerMockito.mock(VehicleConfigManager.class);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        PowerMockito.mockStatic(BluetoothHeadsetManager.class);
        mBluetoothHeadsetManager = PowerMockito.mock(BluetoothHeadsetManager.class);
        when(BluetoothHeadsetManager.getInstance(mContext, mDeviceConnectionListener)).thenReturn(mBluetoothHeadsetManager);
        PowerMockito.suppress(methodsDeclaredIn(CallDbHandler.class));
        PowerMockito.suppress(RecentCallsManager.class.getConstructor(Context.class,  IDeviceManagerServiceStatus.class));
        PowerMockito.suppress(FavoriteContactManager.class.getConstructor(Context.class,  IDeviceManagerServiceStatus.class));
        PowerMockito.suppress(PersonalAccountManager.class.getConstructor(Context.class,   IPersonalAccountCallBacks .class));
        PowerMockito.suppress(PhoneServiceUtilities.class.getConstructor(Context.class));
        PowerMockito.suppress(SystemSettingsInterfaceManager.class.getConstructor());
        PowerMockito.mockStatic(VCString.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogerInstance);
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(mock(VCString.class));
        PowerMockito.whenNew(ContactsManager.class).withAnyArguments().thenReturn(mContactsManager);
        PowerMockito.whenNew(NotificationCenterManager.class).withArguments(mContext, CONST_MISS_CALL_CHANNEL,
                CONST_CHANNEL_NAME_MISSED_CALLS, CONST_CHANNEL_DISCREPTION).thenReturn(mNotificationCenterManager);

        PowerMockito.mockStatic(PhoneExternalInputKeyManager.class);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        PowerMockito.whenNew(DriverDistractionManager.class).withAnyArguments().thenReturn(mDriverDistractionManager);
        PowerMockito.mockStatic(PhoneInfotainmentStateManager.class);
        when(PhoneInfotainmentStateManager.getInstance(any())).thenReturn(mInfotainmentStateManager);
        PowerMockito.mockStatic(IpcPhoneServiceManager.class);
        when(IpcPhoneServiceManager.getInstance(any(), any())).thenReturn(mIpcPhoneServiceManager);
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(null);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);

        PowerMockito.mockStatic(PhoneFeatureSetServiceManager.class);
        PhoneFeatureSetServiceManager mPhoneFeatureSetServiceManager = mock(PhoneFeatureSetServiceManager.class);
        PowerMockito.when(PhoneFeatureSetServiceManager.getInstance(mContext)).thenReturn(mPhoneFeatureSetServiceManager);

        mDeviceMirroringServiceManager = PowerMockito.mock(DeviceMirroringServiceManager.class);
        PowerMockito.whenNew(DeviceMirroringServiceManager.class).withArguments(mContext,
                IDeviceManagerServiceStatus.class).thenReturn(mDeviceMirroringServiceManager);

        mCallData = mock(CallData.class);
        when(mCallData.getDeviceId()).thenReturn("DeviceId");
        PowerMockito.mockStatic(BluetoothAdapter.class);
        mBluetoothDevice = mock(BluetoothDevice.class);

        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.isDefault = true;
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.packageName = "com.mitsubishielectric.ahu.appservice.phoneservice.data";
        activityInfo.applicationInfo = applicationInfo;
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo = activityInfo;
        resolveInfo.activityInfo.name = "Example";
        resolveInfoList.add(resolveInfo);
        mDeviceData = new DeviceData();
        mPairedDeviceListMap = new HashMap<>();
        mPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        mIpcPreviousDeviceDataMap = new HashMap<>();
        mFavoriteContactData = new FavoriteContactData();
        mFavoriteContactData.setDeviceId("deviceId");
        INotifyHMI iNotifyHMI = mock(INotifyHMI.class);

        MockitoAnnotations.initMocks(this);
        mPhoneServiceManager = PhoneServiceManager.getInstance(mContext);
    }

    /**
     * @brief Testcase for test NotifyVehiclePowerStatus
     */
    @Test
    public void test_notifyVehiclePowerStatus() throws Exception {
        ContactsManager mContactsManager = mock(ContactsManager.class);
        setPrivateField("mContactsManager", mContactsManager);
        mPhoneServiceManager.notifyVehiclePowerStatus(1);
    }

    /**
     * @brief Testcase for test dialToDmm
     */
    @Test
    public void test_dialToDmm() throws Exception {
        DeviceMirroringServiceManager mDeviceMirroringServiceManager = mock(DeviceMirroringServiceManager.class);
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        mPhoneServiceManager.dialToDmm("9199292222");
    }

    /**
     * @brief Testcase for test dialToDmm with mDeviceMirroringServiceManager null.
     */
    @Test
    public void test_dialToDmm_withDeviceMirroringServiceManagernull() throws Exception {
        DeviceMirroringServiceManager mDeviceMirroringServiceManager = mock(DeviceMirroringServiceManager.class);
        setPrivateField("mDeviceMirroringServiceManager", null);
        mPhoneServiceManager.dialToDmm("9199292222");
    }

    /**
     * @brief Testcase for test SetIpcPhoneServiceNotifications
     */
    @Test
    public void test_setIpcPhoneServiceNotifications() throws Exception {
        mPhoneServiceManager.setIpcPhoneServiceNotifications(mIIpcPhoneServiceNotifications);
    }

    /**
     * @brief Testcase for test SetIpcPhoneServiceNotifications with parameter Null
     */
    @Test
    public void test_setIpcPhoneServiceNotifications_parameterNull() throws Exception {
        mPhoneServiceManager.setIpcPhoneServiceNotifications(null);
    }

    /**
     * @brief Testcase for test Dial method
     */
    @Test
    public void test_dial() throws Exception {
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(mDeviceData);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getActivePhone()).thenReturn("getActivePhoneResponse");
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);

        mPhoneServiceManager.dial("number", null);
    }

    /**
     * @brief Testcase for test Dial method with device list empty.
     */
    @Test
    public void test_dial_deviceListEmpty() throws Exception {
        when(mDeviceService.getActivePhone()).thenReturn("getActivePhoneResponse");
        setPrivateField("mDeviceService", mDeviceService);
        mPhoneServiceManager.dial("number", null);    }

    /**
     * @brief Testcase for test initialiseDriverDistractionManager
     */
    @Test
    public void test_initialiseDriverDistractionManager() throws Exception {
        setPrivateField("mVehicleConfigReaderService", null);
        DriverDistractionManager driverDistractionManager = mock(DriverDistractionManager.class);
        when(DriverDistractionManager.getInstance(EJudgmentType.Type4, 0)).thenReturn(driverDistractionManager);
        mPhoneServiceManager.initialiseDriverDistractionManager();
    }

    /**
     * @brief Testcase for test initialiseIsmManager
     */
    @Test
    public void test_initialiseIsmManager() throws Exception {
        mPhoneServiceManager.initialiseIsmManager();
    }

    /**
     * @brief Testcase for test GetIsmManager
     */
    @Test
    public void test_getIsmManager() throws Exception {
        PhoneInfotainmentStateManager result = mPhoneServiceManager.getIsmManager();
        assertNotEquals(null, result);
    }

    /**
     * @brief Testcase for test initializePhoneRepetitionStatus.
     */
    @Test
    public void test_initializePhoneRepetitionStatus() throws Exception {
        mPhoneServiceManager.initializePhoneRepetitionStatus();
    }

    /**
     * @brief Testcase for test playDtmfTone.
     */
    @Test
    public void test_playDtmfTone() throws Exception {
        mPhoneServiceManager.playDtmfTone(mCallData, 'a');
    }

    /**
     * @brief Testcase for test playDtmfTone with callData null.
     */
    @Test
    public void test_playDtmfTone_callDataNull() throws Exception {
        mPhoneServiceManager.playDtmfTone(null , 'a');
    }

    /**
     * @brief Testcase for test playDtmfTone with deviceId null.
     */
    @Test
    public void test_playDtmfTone_deviceIdNull() throws Exception {
        when(mCallData.getDeviceId()).thenReturn(null);
        mPhoneServiceManager.playDtmfTone(mCallData , 'a');
    }

    /**
     * @brief Testcase for test playDtmfTone with bluetoothDevice null.
     */
    @Test
    public void test_playDtmfTone_bluetoothDeviceNull() throws Exception {
        when(BluetoothAdapter.getDefaultAdapter()).thenReturn(null);
        mPhoneServiceManager.playDtmfTone(mCallData , 'a');
    }

    /**
     * @brief Testcase for test getEmergencyNumbers
     */
    @Test
    public void test_getEmergencyNumbers() throws Exception {
        List<String> emergencyNumberList = new ArrayList<>();
        emergencyNumberList.add("AAA");
        PersonalAccountManager mPersonalAccountManager = mock(PersonalAccountManager.class);
        setPrivateField("mPersonalAccountManager", mPersonalAccountManager);
        List<String> emergencyNumbers = mock(List.class);
        when(mPersonalAccountManager.getEmergencyNumbers()).thenReturn(emergencyNumbers);
        List<String> mEmergencyNumbers = mock(List.class);
        setPrivateField("mEmergencyNumbers", mEmergencyNumbers);
        when(emergencyNumbers.get(PhoneServiceConstants.EMERGENCY_NUMBER_INDEX)).thenReturn("AAA");
        when(emergencyNumbers.isEmpty()).thenReturn(false);
        List<String> result = mPhoneServiceManager.getEmergencyNumbers();
        assertNotEquals(emergencyNumberList, result);
    }

    /**
     * @brief Testcase for test getEmergencyNumbers
     */
    @Test
    public void test_getEmergencyNumbers_() throws Exception {
        List<String> emergencyNumberList = new ArrayList<>();
        emergencyNumberList.add("AAA");
        PersonalAccountManager mPersonalAccountManager = mock(PersonalAccountManager.class);
        setPrivateField("mPersonalAccountManager", mPersonalAccountManager);
        List<String> emergencyNumbers = mock(List.class);
        when(mPersonalAccountManager.getEmergencyNumbers()).thenReturn(emergencyNumbers);
        List<String> mEmergencyNumbers = mock(List.class);
        setPrivateField("mEmergencyNumbers", mEmergencyNumbers);
        when(emergencyNumbers.get(PhoneServiceConstants.EMERGENCY_NUMBER_INDEX)).thenReturn("AAA");
        when(emergencyNumbers.isEmpty()).thenReturn(true);
        List<String> result = mPhoneServiceManager.getEmergencyNumbers();
        assertNotEquals(emergencyNumberList, result);
    }

    /**
     * @brief Testcase for test isProxiNaviPresenceEnabled
     */
    @Test
    public void test_isProxiNaviPresenceEnabled() throws Exception {
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        mPhoneServiceManager.isProxiNaviPresenceEnabled();
    }

    /**
     * @brief Testcase for test setEmergencyNumbers
     */
    @Test
    public void test_setEmergencyNumbers() throws Exception {
        mPhoneServiceManager.setEmergencyNumbers(0, "changeNumber");
    }

    /**
     * @brief Testcase for test resetEmergencyNumber
     */
    @Test
    public void test_resetEmergencyNumber() throws Exception {
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        mPhoneServiceManager.resetEmergencyNumber(0);
    }

    /**
     * @brief Testcase for test getPhoneDataDownloadStatus
     */
    @Test
    public void test_getPhoneDataDownloadStatus() throws Exception {
        when(mContactsManager.getPhoneDataDownloadStatus(anyString())).thenReturn(0);
        int result = mPhoneServiceManager.getPhoneDataDownloadStatus("DeviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for test getRecentsDataDownloadStatus
     */
    @Test
    public void test_getRecentsDataDownloadStatus() throws Exception {
        RecentCallsManager mRecentsManager = mock(RecentCallsManager.class);
        setPrivateField("mRecentsManager", mRecentsManager);
        when(mRecentsManager.getRecentsDownloadStatus(anyString())).thenReturn(0);
        int result = mPhoneServiceManager.getRecentsDataDownloadStatus("DeviceId");
        assertSame(0, result);
    }

    /**
     * @brief Testcase for test registerMediaCallbacks
     */
    @Test
    public void test_registerMediaCallbacks() throws Exception {
        setPrivateField("mMediaCallbacks", mMediaCallbacks);
        mPhoneServiceManager.registerMediaCallbacks(mINotifyMedia);
    }

    /**
     * @brief Testcase for test unregisterMediaCallbacks
     */
    @Test
    public void test_unregisterMediaCallbacks() throws Exception {
        setPrivateField("mMediaCallbacks", mMediaCallbacks);
        mPhoneServiceManager.unregisterMediaCallbacks(mINotifyMedia);
    }

    /**
     * @brief Testcase for test terminateCall
     */
    @Test
    public void test_terminateCall() throws Exception {
        mPhoneServiceManager.terminateCall(null);
    }

    /**
     * @brief Testcase for test terminateCall with CallData not null
     */
    @Test
    public void test_terminateCall_callDataNotNull() throws Exception {
        mPhoneServiceManager.terminateCall(mCallData);
    }

    /**
     * @brief Testcase for test getCurrentCalls
     */
    @Test
    public void test_getCurrentCalls() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        DeviceMirroringServiceManager mDeviceMirroringServiceManager = mock(DeviceMirroringServiceManager.class);
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        when(mDeviceMirroringServiceManager.getCallDataListToNotify()).thenReturn(null);
        List<CallData> result = mPhoneServiceManager.getCurrentCalls();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Testcase for test getCurrentCalls with deviceList not null
     */
    @Test
    public void test_getCurrentCalls_deviceListNotNull() throws Exception {
        List<DeviceData> callDataList = new ArrayList<>();
        callDataList.add(mDeviceData);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mDeviceService", mDeviceService);
        setPrivateField("mCallStateManager", mCallStateManager);
        when(mDeviceService.getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE)).thenReturn(callDataList);
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        List<CallData> list = mock(List.class);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(list);
        List<CallData> result = mPhoneServiceManager.getCurrentCalls();
        assertNotNull(result);
    }

    /**
     * @brief Testcase for test acceptIncomingCall
     */
    @Test
    public void test_acceptIncomingCall() throws Exception {
        mPhoneServiceManager.acceptIncomingCall(null);
    }

    /**
     * @brief Testcase for test rejectIncomingCall
     */
    @Test
    public void test_rejectIncomingCall() throws Exception {
        mPhoneServiceManager.rejectIncomingCall(null);
    }

    /**
     * @brief Testcase for test holdCall
     */
    @Test
    public void test_holdCall() throws Exception {
        mPhoneServiceManager.holdCall(null);
    }

    /**
     * @brief Testcase for test holdCall with callData not null
     */
    @Test
    public void test_holdCall_callDataNotNull() throws Exception {
        mPhoneServiceManager.holdCall(mCallData);
    }

    /**
     * @brief Testcase for test unHoldCall
     */
    @Test
    public void test_unHoldCall() throws Exception {
        mPhoneServiceManager.unHoldCall(null);
    }

    /**
     * @brief Testcase for test unHoldCall with callData not null
     */
    @Test
    public void test_unHoldCall_callDataNotNull() throws Exception {
        mPhoneServiceManager.unHoldCall(mCallData);
    }

    /**
     * @brief Testcase for test makeConference
     */
    @Test
    public void test_makeConference() throws Exception {
        mPhoneServiceManager.makeConference(null, null);
    }

    /**
     * @brief Testcase for test getMuteStatus.
     */
    @Test
    public void test_getMuteStatus() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        boolean result = mPhoneServiceManager.getMuteStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase for test getMuteStatus with connected device size greater than zero.
     */
    @Test
    public void test_getMuteStatus_connectedDeviceSizeTwo() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        when(mCallStateManager.connectedDeviceListSize()).thenReturn(2);
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        boolean result = mPhoneServiceManager.getMuteStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase for test setMuteStatus
     */
    @Test
    public void test_setMuteStatus() throws Exception {
        List<DeviceData> callDataList = new ArrayList<>();
        callDataList.add(mDeviceData);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(callDataList);
        mPhoneServiceManager.setMuteStatus(true);
    }

    /**
     * @brief Testcase for test addShortcuts
     */
    @Test
    public void test_addShortcuts() throws Exception {
        List<FavoriteContactData> shortcutDatas = mock(List.class);
        mPhoneServiceManager.addShortcuts(shortcutDatas);
    }

    /**
     * @brief Testcase for test addFavoriteContact
     */
    @Test
    public void test_addFavoriteContact() throws Exception {
        FavoriteContactManager mFavoriteContactManager = mock(FavoriteContactManager.class);
        ContactsManager mContactsManager = mock(ContactsManager.class);
        setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        setPrivateField("mContactsManager", mContactsManager);
        when(mFavoriteContactManager.addFavoriteContact(any())).thenReturn(true);
        mPhoneServiceManager.addFavoriteContact(new FavoriteContactData());

    }

    /**
     * @brief Testcase for test removeFavoriteContact
     */
    @Test
    public void test_removeFavoriteContact() throws Exception {
      //  setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        mPhoneServiceManager.removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Testcase for test changeFavoriteContactListPosition
     */
    @Test
    public void test_changeFavoriteContactListPosition() throws Exception {
       // setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        mPhoneServiceManager.changeFavoriteContactListPosition(0, mFavoriteContactData);
    }

    /**
     * @brief Testcase for test getFavoriteContacts
     */
    @Test
    public void test_getFavoriteContacts() throws Exception {
     //   when(mFavoriteContactManager.getFavoriteContacts(anyString(), anyString())).thenReturn(Arrays.<FavoriteContactData>asList(new FavoriteContactData()));
        mPhoneServiceManager.getFavoriteContacts("deviceId", "profileId");
    }

    /**
     * @brief Testcase for test getShortCutContacts
     */
    @Test
    public void test_getShortcutContacts() throws Exception {
     //   setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        List<FavoriteContactData> shortcutContactList = mPhoneServiceManager
                .getShortcutContacts("deviceId");
        Assert.assertNotNull(shortcutContactList);
    }

    /**
     * @brief Testcase for test requestSearch
     */
    @Test
    public void test_requestSearch() throws Exception {
        mPhoneServiceManager.requestSearch("deviceId", "searchText", 0);
    }

    /**
     * @brief Testcase for test getContactDataFromNumber
     */
    @Test
    public void test_getContactDataFromNumber() throws Exception {
        when(mContactsManager.getContactDataFromNumber(anyString(), anyString(),anyBoolean())).thenReturn(new ContactEntry());
        ContactEntry result = mPhoneServiceManager.getContactDataFromNumber("deviceId", "number");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Testcase for test getContactDataFromNumberForShortcut
     */
    @Test
    public void test_getContactDataFromNumberForShortcut() throws Exception {
        when(mContactsManager.getContactDataFromNumber(anyString(), anyString(),anyBoolean())).thenReturn(new ContactEntry());
        ContactEntry result = mPhoneServiceManager.getContactDataFromNumberForShortcut("deviceId", "number");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Testcase for test getSearchResult
     */
    @Test
    public void test_getSearchResult() throws Exception {
        when(mContactsManager.getSearchResult(anyString(), anyString(), anyInt(), anyInt(), anyInt())).thenReturn(Arrays.<ContactEntry>asList(new ContactEntry()));
        List<ContactEntry> result = mPhoneServiceManager.getSearchList("deviceId", "searchText", 0, 0, 0);
        assertNotSame(null, result);
    }

    /**
     * @brief Testcase for test getSearchResult with market area MARKET_TYPE_APAC.
     */
    @Test
    public void test_getSearchResult_marketTypeApac() throws Exception {
        when(mContactsManager.getSearchResult(anyString(), anyString(), anyInt(), anyInt(),
                anyInt())).thenReturn(Arrays.<ContactEntry>asList(new ContactEntry()));
        PhoneServiceUtilities.setMarketArea(MARKET_TYPE_APAC);
        List<ContactEntry> result = mPhoneServiceManager.getSearchList("deviceId",
                "searchText", 0, 0, 0);
        assertNotSame(null, result);
    }

    /**
     * @brief Testcase for test getRecentsList
     */
    @Test
    public void test_getRecentsList() throws Exception {
        List<RecentData> recentDataList = new ArrayList<>();
        RecentData recentData = new RecentData();
        recentData.setDeviceId("deviceId");
        recentDataList.add(recentData);
        RecentCallsManager mRecentsManager = mock(RecentCallsManager.class);
        setPrivateField("mRecentsManager", mRecentsManager);
        when(mRecentsManager.getRecentsList(anyString(), anyInt(), anyInt())).thenReturn(recentDataList);
        List<RecentData> result = mPhoneServiceManager.getRecentsList("deviceId", 0, 0);
        Assert.assertEquals(recentDataList, result);
    }

    /**
     * @brief Testcase for test getRecentListByCallType
     */
    @Test
    public void test_getRecentListByType() throws Exception {
        List<RecentData> recentDataList = new ArrayList<>();
        RecentData recentData = new RecentData();
        recentData.setDeviceId("deviceId");
        recentDataList.add(recentData);
        //when(mRecentsManager.getRecentListByType(anyString(), anyInt(), anyInt(), anyInt())).thenReturn(recentDataList);
        List<RecentData> result = mPhoneServiceManager.getRecentListByCallType("deviceId", 0, 0, 1);
        Assert.assertNotSame(recentDataList, result);
    }

    /**
     * @brief Testcase for test getContactsList
     */
    @Test
    public void test_getContactsList() throws Exception {
        when(mContactsManager.getContactsList(anyString(), anyInt(), anyInt())).thenReturn(Arrays.<ContactEntry>asList(new ContactEntry()));
        List<ContactEntry> result = mPhoneServiceManager.getContactsList("deviceId", 0, 0);
        Assert.assertNotSame(Arrays.<ContactEntry>asList(new ContactEntry()), result);
    }

    /**
     * @brief Testcase for test getRecentsListCountByType
     */
    @Test
    public void test_getRecentsListCountByType() throws Exception {
        //when(mRecentsManager.getRecentTypeListCount("deviceId", 0)).thenReturn(1);
        int result = mPhoneServiceManager.getRecentsListCountByType("deviceId", 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for test getContactsListCount
     */
    @Test
    public void test_getContactsListCount() throws Exception {
        when(mContactsManager.getContactsListCount(anyString())).thenReturn(0);
        int result = mPhoneServiceManager.getContactsListCount("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for test getRecentsListCount
     */
    @Test
    public void test_getRecentsListCount() throws Exception {
       // when(mRecentsManager.getRecentsListCount(anyString())).thenReturn(0);
        int result = mPhoneServiceManager.getRecentsListCount("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for test deleteContactsData
     */
    @Test
    public void test_deleteContactsData() throws Exception {
        mPhoneServiceManager.deleteContactsData("deviceId");
    }

    /**
     * @brief Testcase for test deleteRecentsData
     */
    @Test
    public void test_deleteRecentsData() throws Exception {
        mPhoneServiceManager.deleteRecentsData("deviceId");
    }

    /**
     * @brief Testcase for test getContactDetailsFromNumber
     */
    @Test
    public void test_getContactDetailsFromNumber() throws Exception {
       // when(mRecentsManager.getContactDetailsFromNumber(anyString(), anyString())).thenReturn(new RecentData());
        RecentData result = mPhoneServiceManager.getContactDetailsFromNumber("deviceId", "number");
        Assert.assertNull(result);
    }

    /**
     * @brief Testcase for test getMarketArea
     */
    @Test
    public void test_getMarketArea() throws Exception {
        int result = mPhoneServiceManager.getMarketArea();
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Testcase for test getUniqueCoreSwc
     */
    @Test
    public void test_getUniqueCoreSwc() throws Exception {
        mPhoneServiceManager.getUniqueCoreSwc();
    }
    /**
     * @brief Testcase for test getProxyPhoneInformationOnCluster return Set
     */
    @Test
    public void testGetProxyPhoneInformationOnClusterSet() throws Exception {
        Field phoneFeatureSetServiceManager = PhoneServiceManager.class.getDeclaredField("mPhoneFeatureSetServiceManager");
        phoneFeatureSetServiceManager.setAccessible(true);
        phoneFeatureSetServiceManager.set(mPhoneServiceManager, mPhoneFeatureSetServiceManager);
        Field isFeatureSetServiceBondedField = PhoneServiceManager.class.getDeclaredField("mIsFeatureSetServiceBonded");
        isFeatureSetServiceBondedField.setAccessible(true);
        isFeatureSetServiceBondedField.set(mPhoneServiceManager, true);
        when(mPhoneFeatureSetServiceManager.getProxyPhoneInformationOnCluster()).thenReturn(1);
        int result = mPhoneServiceManager.getProxyPhoneInformationOnCluster();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Testcase for test getProxyPhoneInformationOnCluster return Not Set
     */
    @Test
    public void testGetProxyPhoneInformationOnClusterNotSet() throws Exception {
        Field phoneFeatureSetServiceManager = PhoneServiceManager.class.getDeclaredField("mPhoneFeatureSetServiceManager");
        phoneFeatureSetServiceManager.setAccessible(true);
        phoneFeatureSetServiceManager.set(mPhoneServiceManager, mPhoneFeatureSetServiceManager);
        Field isFeatureSetServiceBondedField = PhoneServiceManager.class.getDeclaredField("mIsFeatureSetServiceBonded");
        isFeatureSetServiceBondedField.setAccessible(true);
        isFeatureSetServiceBondedField.set(mPhoneServiceManager, true);
        when(mPhoneFeatureSetServiceManager.getProxyPhoneInformationOnCluster()).thenReturn(0);
        int result = mPhoneServiceManager.getProxyPhoneInformationOnCluster();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Testcase for test getProxyPhoneInformationOnCluster with mPhoneFeatureSetServiceManager null.
     */
    @Test
    public void test_getProxyPhoneInformationOnClusterSet_withPhoneFeatureSetServiceManagernull() throws Exception {
        Field phoneFeatureSetServiceManager = PhoneServiceManager.class.getDeclaredField("mPhoneFeatureSetServiceManager");
        phoneFeatureSetServiceManager.setAccessible(true);
        phoneFeatureSetServiceManager.set(mPhoneServiceManager, null);
        int result = mPhoneServiceManager.getProxyPhoneInformationOnCluster();
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Testcase for test notifyPhonePopupDisplayInCluster status Not Set
     */
    @Test
    public void testNotifyPhonePopupDisplayInClusterNotSet() throws Exception {
        boolean status = false;
        setPrivateField("mVehicleModel", "RU");
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        mPhoneServiceManager.notifyPhonePopupDisplayInCluster(status);
    }

    /**
     * @brief Testcase for test notifyPhonePopupDisplayInCluster status Set
     */
    @Test
    public void testNotifyPhonePopupDisplayInClusterSet() throws Exception {
        boolean status = true;
        setPrivateField("mVehicleModel", "OTHER");
        mPhoneServiceManager.notifyPhonePopupDisplayInCluster(status);
    }

    /**
     * @brief Testcase for test broadcastConfigChanges
     */
    @Test
    public void test_broadcastConfigChanges() throws Exception {
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        PackageManager pm = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(pm.queryBroadcastReceivers(intent,
                PhoneConstants.PopupFlags.FLAG_ZERO)).thenReturn(resolveInfoList);
        mPhoneServiceManager.broadcastConfigChanges();
    }

    /**
     * @brief Testcase for test onAppManagerRestoreComplete
     */
    @Test
    public void test_onAppManagerRestoreComplete() throws Exception {
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        PackageManager pm = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(pm);
        mPhoneServiceManager.onAppManagerRestoreComplete(true);
    }

    /**
     * @brief Testcase for test unSubscribeSwcKey
     */
    @Test
    public void test_unSubscribeSwcKey() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("unSubscribeSwcKey");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test registerAppRestoreCallback
     */
    @Test
    public void test_registerAppRestoreCallback() throws Exception {
        mPhoneServiceManager.registerAppRestoreCallback();
    }

    /**
     * @brief Testcase for test getTotalNumberOfCalls
     */
    @Test
    public void test_getTotalNumberOfCalls() throws Exception {
        CallDbHandler mCallDbHandler = mock(CallDbHandler.class);
        setPrivateField("mCallDbHandler", mCallDbHandler);
        int result = mPhoneServiceManager.getTotalNumberOfCalls();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for test getTotalNumberOfContactsDownloaded
     */
    @Test
    public void test_getTotalNumberOfContactsDownloaded() throws Exception {
        when(mContactsManager.getTotalDownloadedContacts()).thenReturn(0);
        int result = mPhoneServiceManager.getTotalNumberOfContactsDownloaded();
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Testcase for test getJudgementState
     */
    @Test
    public void test_getJudgementState() throws Exception {
        int result = mPhoneServiceManager.getJudgementState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for test isActiveCallAvailable
     */
    @Test
    public void test_isActiveCallAvailable() throws Exception {
        boolean result = mPhoneServiceManager.isActiveCallAvailable();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase for test isActiveCallAvailable with call list
     */
    @Test
    public void test_isActiveCallAvailable_withCallList() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(7);
        callList.add(callData);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        field.set(mCallStateManager, callList);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callList);
        boolean result = mPhoneServiceManager.isActiveCallAvailable();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Testcase for test isActiveCallAvailable with call status other
     */
    @Test
    public void test_isActiveCallAvailable_withCallStatus() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(4);
        callList.add(callData);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        field.set(mCallStateManager, callList);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callList);
        boolean result = mPhoneServiceManager.isActiveCallAvailable();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase for test getActiveCallListWithoutTerminatedCall
     */
    @Test
    public void test_getActiveCallListWithoutTerminatedCall() throws Exception {
        mPhoneServiceManager.getActiveCallListWithoutTerminatedCall();
    }

    /**
     * @brief Testcase for test subscribeBackButton
     */
    @Test
    public void test_subscribeBackButton() throws Exception {
        mPhoneServiceManager.subscribeBackButton();
    }

    /**
     * @brief Testcase for test subscribeBackButton with vehicle model "DS".
     */
    @Test
    public void test_subscribeBackButton_withVehicleModel() throws Exception {
        PhoneExternalInputKeyManager mPhoneExternalInputKeyManager = mock(PhoneExternalInputKeyManager.class);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        setPrivateField("mVehicleModel", "DS");
        mPhoneServiceManager.subscribeBackButton();
    }

    /**
     * @brief Testcase for test unSubscribeBackButton
     */
    @Test
    public void test_unSubscribeBackButton() throws Exception {
        PhoneExternalInputKeyManager mPhoneExternalInputKeyManager = mock(PhoneExternalInputKeyManager.class);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        setPrivateField("mVehicleModel", "DS");
        mPhoneServiceManager.unSubscribeBackButton();
    }

    /**
     * @brief Testcase for test isthreeWayCallAvailable
     */
    @Test
    public void test_isthreeWayCallAvailable() throws Exception {
      //  when(mCallStateManager.threeWayCallAvailability()).thenReturn(true);
        boolean result = mPhoneServiceManager.isthreeWayCallAvailable();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase for test registerTuneKnobScrollKey
     */
    @Test
    public void test_registerTuneKnobScrollKey() throws Exception {
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        mPhoneServiceManager.registerTuneKnobScrollKey();
    }

    /**
     * @brief Testcase for test unregisterTuneKnobScrollKey
     */
    @Test
    public void test_unregisterTuneKnobScrollKey() throws Exception {
        mPhoneServiceManager.unregisterTuneKnobScrollKey();
    }

    /**
     * @brief Testcase for test stopVoiceRecognition
     */
    @Test
    public void test_cancelVoiceRecognition() throws Exception {
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.stopVoiceRecognition()).thenReturn(true);
        mPhoneServiceManager.cancelVoiceRecognition();
    }

    /**
     * @brief Testcase for test getSearchResultCount
     */
    @Test
    public void test_getSearchResultCount() throws Exception {
        when(mContactsManager.getSearchResultCount(anyString())).thenReturn(0);
        int result = mPhoneServiceManager.getSearchResultCount("searchText");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for test playBonkTone
     */
    @Test
    public void test_playBonkTone() throws Exception {
        mPhoneServiceManager.playBonkTone();
    }

    /**
     * @brief Testcase for test getContactsCountFromProvider
     */
    @Test
    public void test_getContactsCountFromProvider() throws Exception {
        when(mContactsManager.getContactsCountFromProvider(anyString())).thenReturn(0);
        int result = mPhoneServiceManager.getContactsCountFromProvider("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for test getRingtoneMuteStatus
     */
    @Test
    public void test_getRingtoneMuteStatus() throws Exception {
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager phoneAudioManager = mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(phoneAudioManager);
        when(phoneAudioManager.getMuteStatus()).thenReturn(true);
        boolean result = mPhoneServiceManager.getRingtoneMuteStatus();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Testcase for test getRingtoneMuteStatus with phoneAudioManager null.
     */
    @Test
    public void test_getRingtoneMuteStatus_phoneAudioManagerNull() throws Exception {
        boolean result = mPhoneServiceManager.getRingtoneMuteStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase for test setRingtoneMuteStatus.
     */
    @Test
    public void test_setRingtoneMuteStatus() throws Exception {
        mPhoneServiceManager.setRingtoneMuteStatus(true);
    }

    /**
     * @brief Testcase for test setRingtoneMuteStatus with phoneAudioManager not null.
     */
    @Test
    public void test_setRingtoneMuteStatus_phoneAudioManagerNotNull() throws Exception {
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager phoneAudioManager = mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(phoneAudioManager);
        mPhoneServiceManager.setRingtoneMuteStatus(true);
    }

    /**
     * @brief Testcase for test setAudioManagerInterfaceListener.
     */
    @Test
    public void test_setAudioManagerInterfaceListener() throws Exception {
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager phoneAudioManager = mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(phoneAudioManager);
        mPhoneServiceManager.setAudioManagerInterfaceListener();
    }

    /**
     * @brief Testcase for test setAudioManagerInterfaceListener with PhoneAudioManager null.
     */
    @Test
    public void test_setAudioManagerInterfaceListener_withPhoneAudioManagernull() throws Exception {
        PowerMockito.mockStatic(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(null);
        mPhoneServiceManager.setAudioManagerInterfaceListener();
    }

    /**
     * @brief Testcase for test getShortcut
     */
    @Test
    public void test_getShortcut() throws Exception {
       // setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        FavoriteContactData result = mPhoneServiceManager.getShortcut("hashCode");
        Assert.assertNull(result);
    }

    /**
     * @brief Testcase for test userConnectedDevices
     */
    @Test
    public void test_userConnectedDevices() throws Exception {
        mPhoneServiceManager.userConnectedDevices("deviceId", true);
    }

    /**
     * @brief Testcase for test getNextAvailableKeys
     */
    @Test
    public void test_getNextAvailableKeys() throws Exception {
        when(mContactsManager.getNextAvailableKeysOfContactNames(anyString(), anyString(), anyInt())).thenReturn(new char[]{'a'});
        mPhoneServiceManager.getNextAvailableKeys("deviceId", "searchText");
    }

    /**
     * @brief Testcase for test setPowerOffStateToIsm
     */
    @Test
    public void test_setPowerOffStateToIsm() throws Exception {
        mPhoneServiceManager.setPowerOffStateToIsm(PhoneConstants.PowerOffState.POWER_OFF);
    }

    /**
     * @brief Testcase for test setPowerOffStateToIsm with not in power off state
     */
    @Test
    public void test_setPowerOffStateToIsm_notPowerOffState() throws Exception {
        mPhoneServiceManager.setPowerOffStateToIsm(PhoneConstants.PowerOffState.NOT_POWER_OFF);
    }

    /**
     * @brief Testcase for test setPowerOffStateToIsm with  InfotainmentStateManager null
     */
    @Test
    public void test_setPowerOffStateToIsm_infotainmentStateManagerNull() throws Exception {
        setPrivateField("mInfotainmentStateManager", null);
        mPhoneServiceManager.setPowerOffStateToIsm(0);
    }

    /**
     * @brief Testcase for test setPhoneDisplayStateToIsm
     */
    @Test
    public void test_setPhoneDisplayStateToIsm() throws Exception {
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        mPhoneServiceManager.setPhoneDisplayStateToIsm(PhoneConstants.PhoneDisplayState.SHOW);
    }

    /**
     * @brief Testcase for test setPhoneDisplayStateToIsm with display state hide
     */
    @Test
    public void test_setPhoneDisplayStateToIsm_displayStateHide() throws Exception {
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        mPhoneServiceManager.setPhoneDisplayStateToIsm(PhoneConstants.PhoneDisplayState.HIDE);
    }

    /**
     * @brief Testcase for test setPhoneDisplayStateToIsm with InfotainmentStateManager null
     */
    @Test
    public void test_setPhoneDisplayStateToIsm_infotainmentStateManagerNull() throws Exception {
        setPrivateField("mInfotainmentStateManager", null);
        mPhoneServiceManager.setPhoneDisplayStateToIsm(PhoneConstants.PhoneDisplayState.SHOW);
    }

    /**
     * @brief Testcase for test getContactListPosition
     */
    @Test
    public void test_getContactListPositionn() throws Exception {
        when(mContactsManager.getContactListPosition(anyInt())).thenReturn(0);
        int result = mPhoneServiceManager.getContactListPosition(0);
        assertSame(0, result);
    }

    /**
     * @brief Testcase for test getRecentPositionList
     */
    @Test
    public void test_getRecentPositionList() throws Exception {
      //  when(mRecentsManager.getRecentPositionList(anyInt())).thenReturn(new int[]{0});
        int[] result = mPhoneServiceManager.getRecentPositionList(0);
        assertArrayEquals(null, result);
    }

    /**
     * @brief Testcase for test getAvailableCharacters
     */
    @Test
    public void test_getAvailableCharacters() throws Exception {
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        AbcSectionIndex abcSectionIndex = new AbcSectionIndex("character", 0);
        abcSectionIndexList.add(abcSectionIndex);
        when(mContactsManager.getAvailableCharacters(anyString())).thenReturn(abcSectionIndexList);
        List<AbcSectionIndex> result = mPhoneServiceManager.getAvailableCharacters("deviceId");
        Assert.assertNotSame(abcSectionIndexList, result);
    }

    /**
     * @brief Testcase for test getAvailableCharacters device Id null
     */
    @Test
    public void test_getAvailableCharacters_deviceIdNull() throws Exception {
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        List<AbcSectionIndex> result = mPhoneServiceManager.getAvailableCharacters(null);
        Assert.assertEquals(abcSectionIndexList, result);
    }

    /**
     * @brief Testcase for test getUserConnectedDevices
     */
    @Test
    public void test_getUserConnectedDevices() throws Exception {
        CopyOnWriteArrayList<String> result = mPhoneServiceManager.getUserConnectedDevices();
        assertNotEquals(null, result);
    }

    /**
     * @brief Testcase for test setUserConnectedDevices
     */
    @Test
    public void test_setUserConnectedDevices() throws Exception {
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        mPhoneServiceManager.setUserConnectedDevices("deviceId", true);
    }

    /**
     * @brief Testcase for test playRejectionTone
     */
    @Test
    public void test_playRejectionTone() throws Exception {
        mPhoneServiceManager.playRejectionTone();
    }

    /**
     * @brief Testcase for test setFavourite
     */
    @Test
    public void test_setFavourite() throws Exception {
        mPhoneServiceManager.setFavourite(0, true);
    }

    /**
     * @brief Testcase for test callRequest
     */
    @Test
    public void test_callRequest() throws Exception {
        mPhoneServiceManager.callRequest(0, 0);
    }

    /**
     * @brief Testcase for test messageRequest
     */
    @Test
    public void test_messageRequest() throws Exception {
        mPhoneServiceManager.messageRequest(0, 0);
    }

    /**
     * @brief Testcase for test getDeviceData
     */
    @Test
    public void test_getDeviceData() throws Exception {
        DeviceData result = mPhoneServiceManager.getDeviceData("deviceId");
        Assert.assertNull(result);
    }

    /**
     * @brief Testcase for test getDeviceData with DeviceService null
     */
    @Test
    public void test_getDeviceData_deviceServiceNull() throws Exception {
        setPrivateField("mDeviceService", null);
        DeviceData result = mPhoneServiceManager.getDeviceData("deviceId");
        Assert.assertNull(result);
    }

    /**
     * @brief Testcase for test getHfpConnectionStatus
     */
    @Test
    public void test_getHfpConnectionStatus() throws Exception {
        when(mDeviceService.getHfpConnectionStatus(anyString())).thenReturn(0);
        int result = mPhoneServiceManager.getHfpConnectionStatus("deviceId");
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Testcase for test getHfpConnectionStatus with DeviceService null
     */
    @Test
    public void test_getHfpConnectionStatus_deviceServiceNull() throws Exception {
        setPrivateField("mDeviceService", null);
        int result = mPhoneServiceManager.getHfpConnectionStatus("deviceId");
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Testcase for test getAudioState
     */
    @Test
    public void test_getAudioState() throws Exception {
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getAudioState(anyString())).thenReturn(0);
        setPrivateField("mAudioState", -1);
        int result = mPhoneServiceManager.getAudioState("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for test getAudioState with DeviceService null
     */
    @Test
    public void test_getAudioState_deviceServiceNull() throws Exception {
        setPrivateField("mDeviceService", null);
        int result = mPhoneServiceManager.getAudioState("deviceId");
        Assert.assertEquals(-1, result);
    }


    /**
     * @brief Testcase for test notifyContactsSavedToDb
     */
    @Test
    public void test_notifyContactsSavedToDb() throws Exception {
        mPhoneServiceManager.notifyContactsSavedToDb("deviceId");
    }

    /**
     * @brief Testcase for test getPairedDeviceList
     */
    @Test
    public void test_getPairedDeviceList() throws Exception {
        Map<String, DeviceData> result = mPhoneServiceManager.getPairedDeviceList();
        Assert.assertNotSame(mPairedDeviceListMap, result);
    }

    /**
     * @brief Testcase for test getPairedDeviceList with PairedDeviceListMap null
     */
    @Test
    public void test_getPairedDeviceList_pairedDeviceListMapNull() throws Exception {
        setPrivateField("mPairedDeviceListMap", null);
        Map<String, DeviceData> result = mPhoneServiceManager.getPairedDeviceList();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Testcase for test disconnectAudio
     */
    @Test
    public void test_disconnectAudio() throws Exception {
        mPhoneServiceManager.disconnectAudio("deviceId");
    }

    /**
     * @brief Testcase for test broadCastCallbacks
     */
    @Test
    public void test_broadCastCallbacks() throws Exception {
        mPhoneServiceManager.broadCastCallbacks(0, null);
    }

    /**
     * @brief Testcase for test notifyMissCallAlert
     */
    @Test
    public void test_notifyMissCallAlert() throws Exception {
        when(mContactsManager.getContactDataFromNumber(anyString(), anyString(),anyBoolean())).thenReturn(new ContactEntry());
        Bundle bundle = mock(Bundle.class);
        Intent intent = new Intent();
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        bundle.putString("CallerNumber", "BBBB");
        bundle.putString("DeviceId", "AAAA");
        when(bundle.getString(PhoneServiceConstants.CONST_CALLER_NUMBER)).thenReturn("BBBB");
        when(bundle.getString(PhoneServiceConstants.CONST_DEVICE_ID)).thenReturn("AAAA");
        ComponentName componentName = mock(ComponentName.class);
        PackageManager pm = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        when(pm.queryBroadcastReceivers(intent,
                PhoneConstants.PopupFlags.FLAG_ZERO)).thenReturn(resolveInfoList);
        PowerMockito.whenNew(ComponentName.class).withArguments(anyString(), anyString()).thenReturn(componentName);
        ContactEntry missedCallContactData = mock(ContactEntry.class);
        ContactsManager mContactsManager = mock(ContactsManager.class);
        setPrivateField("mContactsManager", mContactsManager);
        when(mContactsManager.getContactDataFromNumber("AAAA", "BBBB", false)).thenReturn(missedCallContactData);
        ContactName value = mock(ContactName.class);
        when(missedCallContactData.getContactName()).thenReturn(value);
        when(value.getDisplayName()).thenReturn(null);
        mPhoneServiceManager.notifyMissCallAlert(bundle);
    }

    /**
     * @brief Testcase for test notifyMissCallAlert with parameter null
     */
    @Test
    public void test_notifyMissCallAlert_parameterNull() throws Exception {
        mPhoneServiceManager.notifyMissCallAlert(null);
    }

    /**
     * @brief Testcase for test subscribeForScreenOffStatus method
     */
    @Test
    public void test_subscribeForScreenOffStatus() throws Exception {
        setPrivateField("mIsBackButtonSubscribe", true);
        mPhoneServiceManager.subscribeForScreenOffStatus(0);
    }

    /**
     * @brief Testcase for test subscribeForScreenOffStatus method with screen status ON.
     */
    @Test
    public void test_subscribeForScreenOffStatus_withScreenOn() throws Exception {
        setPrivateField("mIsBackButtonScreenOff", true);
        mPhoneServiceManager.subscribeForScreenOffStatus(1);
    }

    /**
     * @brief Testcase for test subscribeForScreenOffStatus method with screen status other.
     */
    @Test
    public void test_subscribeForScreenOffStatus_withScreenOther() throws Exception {
        mPhoneServiceManager.subscribeForScreenOffStatus(2);
    }

    /**
     * @brief Testcase for test broadCastVehicleCallbacks
     */
    @Test
    public void test_broadCastVehicleCallbacks() throws Exception {
        mPhoneServiceManager.broadCastVehicleCallbacks(0, null);
    }

    /**
     * @brief Testcase for test broadcastPhoneCallStatus
     */
    @Test
    public void test_broadcastPhoneCallStatus() throws Exception {
        mPhoneServiceManager.broadcastPhoneCallStatus(0, null);
    }

    /**
     * @brief Testcase for test notifyCallStatusBroadcasts
     */
    @Test
    public void test_notifyCallStatusBroadcasts() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("notifyCallStatusBroadcasts");
        privateMethod.setAccessible(true);
        RemoteCallbackList<INotifyCallStatus> mSecondPartyAdapterCallbacks = mock(RemoteCallbackList.class);
        setPrivateField("mSecondPartyAdapterCallbacks", mSecondPartyAdapterCallbacks);
        when(mSecondPartyAdapterCallbacks.beginBroadcast()).thenReturn(1);
        Map<String, String> mPhoneCallDataMap = new ConcurrentHashMap<>();
        setPrivateField("mPhoneCallDataMap", mPhoneCallDataMap);
        INotifyCallStatus iNotifyCallStatus = mock(INotifyCallStatus.class);
        when(mSecondPartyAdapterCallbacks.getBroadcastItem(0)).thenReturn(iNotifyCallStatus);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test getDeviceProfileMap
     */
    @Test
    public void test_getDeviceProfileMap() throws Exception {
        Map<String, Integer> value = new ConcurrentHashMap<>();
        Map<String, Integer> result = mPhoneServiceManager.getDeviceProfileMap();
        Assert.assertNotSame(value, result);
    }

    /**
     * @brief Testcase for test getConnectedDeviceList
     */
    @Test
    public void test_getConnectedDeviceList() throws Exception {
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(mDeviceData);
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);
        mPhoneServiceManager.getConnectedDeviceList(0);
    }

    /**
     * @brief Testcase for test notifyVoiceRecognitionStatusChange
     */
    @Test
    public void test_notifyVoiceRecognitionStatusChange() throws Exception {
        mPhoneServiceManager.notifyVoiceRecognitionStatusChange(0);
    }

    /**
     * @brief Testcase for test notifyRingtoneMuteStatusChange
     */
    @Test
    public void test_notifyRingtoneMuteStatusChange() throws Exception {
        mPhoneServiceManager.notifyRingtoneMuteStatusChange(true);
    }

    /**
     * @brief Testcase for test broadCastMediaCallbacks
     */
    @Test
    public void test_broadCastMediaCallbacks() throws Exception {
        mPhoneServiceManager.broadCastMediaCallbacks(0, null);
    }

    /**
     * @brief Testcase for test onHardKeyPress
     */
    @Test
    public void test_onHardKeyPress() throws Exception {
        mPhoneServiceManager.onHardKeyPress(0, 0,true);
    }

    /**
     * @brief Testcase for test onHardKeyPress method with key 5
     */
    @Test
    public void test_onHardKeyPress_withKeyPhoneAnswer() throws Exception {
        mPhoneServiceManager.onHardKeyPress(5, 0,true);
    }

    /**
     * @brief Testcase for test onHardKeyPress method with key 6
     */
    @Test
    public void test_onHardKeyPress_withKeyPhoneHangup() throws Exception {
        mPhoneServiceManager.onHardKeyPress(6, 0,true);
    }

    /**
     * @brief Testcase for test onHardKeyPress method with key 8
     */
    @Test
    public void test_onHardKeyPress_withKeyVr() throws Exception {
        mPhoneServiceManager.onHardKeyPress(8, 0,true);
    }

    /**
     * @brief Testcase for test onHardKeyPress method with key 8 and vehicle model DUV
     */
    @Test
    public void test_onHardKeyPress_withKeyVrAndDuv() throws Exception {
        setPrivateField("mVehicleModel", "598");
        mPhoneServiceManager.onHardKeyPress(8, 0,true);
    }

    /**
     * @brief Testcase for test onHardKeyPress method with key 12
     */
    @Test
    public void test_onHardKeyPress_withKeyOk() throws Exception {
        mPhoneServiceManager.onHardKeyPress(12, 0,true);
    }

    /**
     * @brief Testcase for test onHardKeyPress method with key 14
     */
    @Test
    public void test_onHardKeyPress_withKeyBack() throws Exception {
        mPhoneServiceManager.onHardKeyPress(14, 0,true);
    }

    /**
     * @brief Testcase for test onHardKeyPress method with key 13
     */
    @Test
    public void test_onHardKeyPress_withKeyPhone() throws Exception {
        mPhoneServiceManager.onHardKeyPress(13, 0,true);
    }

    /**
     * @brief Testcase for test onBackHardKeyPressed method
     */
    @Test
    public void test_onBackHardKeyPressed() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onBackHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        List<CallData> callDataList = new ArrayList<>();
        setPrivateField("mCallStateManager", mCallStateManager);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        PackageManager pm = mock(PackageManager.class);
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceConstants.BACK_KEY_ACTION, true);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mPhoneServiceManager, 2);
    }

    /**
     * @brief Testcase for test onBackHardKeyPressed method with incoming call
     */
    @Test
    public void test_onBackHardKeyPressed_withIncomingCall() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onBackHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(4);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        setPrivateField("mCallStateManager", mCallStateManager);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        PackageManager pm = mock(PackageManager.class);
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceConstants.BACK_KEY_ACTION, true);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mPhoneServiceManager, 2);
    }

    /**
     * @brief Testcase for test onTuneKnobScroll
     */
    @Test
    public void test_onTuneKnobScroll() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callDataList = mock(List.class);
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(0);
        callDataList.add(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        mPhoneServiceManager.onTuneKnobScroll(2, -1);
    }

    /**
     * @brief Testcase for test onTuneKnobScroll with incoming call
     */
    @Test
    public void test_onTuneKnobScroll_withIncomingCall() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        callData.setDeviceId("AAA");
        when(callData.getCallStatus()).thenReturn(4);
        callDataList.add(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        mPhoneServiceManager.onTuneKnobScroll(2, -1);
    }

    /**
     * @brief Testcase for test onTuneKnobScroll with key 0
     */
    @Test
    public void test_onTuneKnobScroll_withKey() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callDataList = mock(List.class);
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(0);
        callDataList.add(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        mPhoneServiceManager.onTuneKnobScroll(0, -1);
    }

    /**
     * @brief Testcase for test onTuneKnobScroll with value > 0
     */
    @Test
    public void test_onTuneKnobScroll_withValue() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callDataList = mock(List.class);
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(0);
        callDataList.add(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        mPhoneServiceManager.onTuneKnobScroll(2, 1);
    }

    /**
     * @brief Testcase for test onTuneKnobScroll with value 0
     */
    @Test
    public void test_onTuneKnobScroll_withValueOther() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callDataList = mock(List.class);
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(0);
        callDataList.add(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        mPhoneServiceManager.onTuneKnobScroll(2, 0);
    }

    /**
     * @brief Testcase for test onTuneKnobScroll with mCallStateManager null
     */
    @Test
    public void test_onTuneKnobScroll_withCallStateManagernull() throws Exception {
        setPrivateField("mCallStateManager", null);
        mPhoneServiceManager.onTuneKnobScroll(2, 1);
    }

    /**
     * @brief Testcase for test onTuneKnobBrowseEnter
     */
    @Test
    public void test_onTuneKnobBrowseEnter() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        mPhoneServiceManager.onTuneKnobBrowseEnter(0);
    }

    /**
     * @brief Testcase for test onTuneKnobBrowseEnter with Incoming Call
     */
    @Test
    public void test_onTuneKnobBrowseEnter_withIncomingCall() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        callData.setDeviceId("AAA");
        when(callData.getCallStatus()).thenReturn(4);
        callDataList.add(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        mPhoneServiceManager.onTuneKnobBrowseEnter(0);
    }

    /**
     * @brief Testcase for test onTuneKnobBrowseEnter with mCallStateManager null
     */
    @Test
    public void test_onTuneKnobBrowseEnter_withCallStateManagernull() throws Exception {
        setPrivateField("mCallStateManager", null);
        mPhoneServiceManager.onTuneKnobBrowseEnter(0);
    }

    /**
     * @brief Testcase for test removeShortcut
     */
    @Test
    public void test_removeShortcut() throws Exception {
       // setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        mPhoneServiceManager.removeShortcut("shortcutId");
    }

    /**
     * @brief Testcase for test notifyERestrictionStateChanged
     */
    @Test
    public void test_notifyERestrictionStateChanged() throws Exception {
        mPhoneServiceManager.notifyERestrictionStateChanged(0, 0);
    }

    /**
     * @brief Testcase for test notifyPersonalAccountChanged
     */
    @Test
    public void test_notifyPersonalAccountChanged() throws Exception {
        List<String> emergencyNumberList = new ArrayList<>();
        emergencyNumberList.add("112");
        emergencyNumberList.add("222");
        PersonalAccountManager mPersonalAccountManager = mock(PersonalAccountManager.class);
        setPrivateField("mPersonalAccountManager", mPersonalAccountManager);
        when(mPersonalAccountManager.getEmergencyNumbers()).thenReturn(emergencyNumberList);
        mPhoneServiceManager.notifyPersonalAccountChanged();
    }

    /**
     * @brief Testcase for test notifyIpcCallStatus
     */
    @Test
    public void test_notifyIpcCallStatus() throws Exception {
        mPhoneServiceManager.notifyIpcCallStatus(Arrays.<CallData>asList(mCallData));
    }

    /**
     * @brief Testcase for test notifyIpcPhoneConnectionStatus
     */
    @Test
    public void test_notifyIpcPhoneConnectionStatus_disconnected() throws Exception {
        mPhoneServiceManager.notifyIpcPhoneConnectionStatus(0, 0, "deviceId");
    }

    /**
     * @brief Testcase for test notifyIpcPhoneConnectionStatus
     */
    @Test
    public void test_notifyIpcPhoneConnectionStatus_connected() throws Exception {
        mPhoneServiceManager.notifyIpcPhoneConnectionStatus(0, 2, "deviceId");
    }

    /**
     * @brief Testcase for test audioStateChangeListener
     */
    @Test
    public void test_audioStateChangeListener() throws Exception {
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager phoneAudioManager = Mockito.mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(phoneAudioManager);
        mPhoneServiceManager.audioStateChangeListener(EAudioMode.Unknown);
    }

    /**
     * @brief Testcase for test notifyPhoneServiceHandler
     */
    @Test
    public void test_notifyPhoneServiceHandler() throws Exception {
        HashMap hashMap = mock(HashMap.class);
        Bundle bundle = mock(Bundle.class);
        RecentCallsManager mRecentsManager = mock(RecentCallsManager.class);
        CopyOnWriteArrayList<String> mUserSelectedDevices = new CopyOnWriteArrayList<>();
        setPrivateField("mRecentsManager", mRecentsManager);
        setPrivateField("mUserSelectedDevices", mUserSelectedDevices);
        mUserSelectedDevices.add("BB");
        PhoneHandlerData phoneHandlerData = mock(PhoneHandlerData.class);
        setPrivateField("mEmergencyNumbers", null);
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_RESET_EMERGENCY_NUM)).thenReturn(1);
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_SET_EMERGENCY_NUM)).thenReturn(phoneHandlerData);
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_REQUEST_SEARCH)).thenReturn(phoneHandlerData);
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_DELETE_RECENT_DATA)).thenReturn("DD");
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_DISCONNECT_AUDIO)).thenReturn("SSS");
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_PERFORM_USER_CONNECTION)).thenReturn(phoneHandlerData);
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_SET_USER_CONNECTED_DEVICES)).thenReturn(phoneHandlerData);
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_CALLBACKS)).thenReturn(phoneHandlerData);
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_MEDIA_CALLBACKS)).thenReturn(phoneHandlerData);
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_VEHICLE_CALLBACKS)).thenReturn(phoneHandlerData);
        when(hashMap.get(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.PHONE_SERVICE_CONNECT_AUDIO)).thenReturn("CCC");
        when(phoneHandlerData.getEmergencyType()).thenReturn(1);
        when(phoneHandlerData.getNewEmergencyNumber()).thenReturn("AA");
        when(phoneHandlerData.getDeviceId()).thenReturn("BB");
        when(phoneHandlerData.getSearchText()).thenReturn("CC");
        when(phoneHandlerData.getSearchType()).thenReturn(1);
        when(phoneHandlerData.getConnectedDevicesStatus()).thenReturn(false);
        when(phoneHandlerData.getNotificationType()).thenReturn(1);
        when(phoneHandlerData.getNotificationBundle()).thenReturn(bundle);
        for( int i=0; i<15; i++) {
            mPhoneServiceManager.notifyPhoneServiceHandler(i, hashMap);
        }
    }

    /**
     * @brief Testcase for test notifyPhoneServiceHandler with hashmap null
     */
    @Test
    public void test_notifyPhoneServiceHandler_withHashmapnull() throws Exception {
        HashMap hashMap = null;
        mPhoneServiceManager.notifyPhoneServiceHandler(18, hashMap);
    }

    /**
     * @brief Testcase for test AsBinder method
     */
    @Test
    public void test_asBinder() throws Exception {
        IBinder result = mPhoneServiceManager.asBinder();
        assertNotEquals(null, result);
    }

    /**
     * @brief Testcase for test notifyIpcFullListLastCallDetails method
     */
    @Test
    public void test_notifyIpcFullListLastCallDetails() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("notifyIpcFullListLastCallDetails", String.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        privateMethod.invoke(mPhoneServiceManager, "DeviceId");
    }

    /**
     * @brief Testcase for test notifyIpcFullListLastCallDetails method with vehicle model Tipo.
     */
    @Test
    public void test_notifyIpcFullListLastCallDetails_withVehicleModel() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("notifyIpcFullListLastCallDetails", String.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        setPrivateField("mVehicleModel", "Tipo");
        privateMethod.invoke(mPhoneServiceManager, "DeviceId");
    }

    /**
     * @brief Testcase for test notifyIpcFullListLastCallDetails method with mIpcPhoneServiceManager.
     */
    @Test
    public void test_notifyIpcFullListLastCallDetails_withIpcPhoneServiceManager() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("notifyIpcFullListLastCallDetails", String.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        setPrivateField("mVehicleModel", "Tipo");
        setPrivateField("mActivePhone", "DeviceId");
        RecentCallsManager mRecentsManager = mock(RecentCallsManager.class);
        setPrivateField("mRecentsManager", mRecentsManager);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        List<CallListItem> callListItems = mock(List.class);
        when(mRecentsManager.getLatestCallDetails("DeviceId")).thenReturn(callListItems);
        privateMethod.invoke(mPhoneServiceManager, "DeviceId");
    }

    /**
     * @brief Testcase for test notifyIpcLastRowEntry method
     */
    @Test
    public void test_notifyIpcLastRowEntry() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("notifyIpcLastRowEntry", String.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        setPrivateField("mVehicleModel", "Tipo");
        setPrivateField("mActivePhone", "DeviceId");
        RecentCallsManager mRecentsManager = mock(RecentCallsManager.class);
        setPrivateField("mRecentsManager", mRecentsManager);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        List<CallListItem> callListItems = mock(List.class);
        when(callListItems.isEmpty()).thenReturn(false);
        when(mRecentsManager.getLastRecentCallEntry("DeviceId")).thenReturn(callListItems);
        privateMethod.invoke(mPhoneServiceManager, "DeviceId");
    }

    /**
     * @brief Testcase for test showPhoneHmiScreen method
     */
    @Test
    public void test_showPhoneHmiScreen() throws Exception {
        PackageManager pm = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(pm);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "showPhoneHmiScreen", int.class, int.class, String.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        when(mContext.getApplicationContext()).thenReturn(mContext);
        privateMethod.invoke(mPhoneServiceManager, 1, 1, "DeviceId");

    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method
     */
    @Test
    public void test_setPhoneCallStatusToIsm() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with call data list null
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withCallDataListnull() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        List<CallData> callDataList = null;
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with withAndroidAuto not active
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withAndroidAutoNotActive() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with System State not Idle
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withSystemStateNotIdle() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        when(mInfotainmentStateManager.getCurrentSystemState()).thenReturn(ESystemState.FULL);
        when(mInfotainmentStateManager.getCurrentScreenStatus()).thenReturn(true);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with AndroidAuto active
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withAndroidAutoActive() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        ConcurrentHashMap<String, Long> mAndroidAutoConnectionMap = mock(ConcurrentHashMap.class);
        setPrivateField("mAndroidAutoConnectionMap", mAndroidAutoConnectionMap);
        when(mAndroidAutoConnectionMap.size()).thenReturn(1);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with callDataList size 2.
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withCallDataListTwo() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callDataList.add(mCallData);
        callDataList.add(callData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with callDataList size 2 and incoming call.
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withIncomingCall() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallStatus(4);
        callDataList.add(mCallData);
        callDataList.add(callData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with callDataList size 2 and audio in hu.
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withAudioInHu() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callDataList.add(mCallData);
        callDataList.add(callData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        when(mCallStateManager.isAudioConnectedInHeadUnit()).thenReturn(true);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with callData null
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withCallDatanull() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = mock(List.class);
        when(callDataList.size()).thenReturn(1);
        when(callDataList.get(0)).thenReturn(null);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with call terminated
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withCallTerminated() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallStatus(7);
        callDataList.add(callData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with call incoming
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withCallIncoming() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallStatus(4);
        callDataList.add(callData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with audio disconnected
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withAudioDisconnected() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setDeviceId("AAA");
        callDataList.add(callData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        when(mDeviceService.getAudioState("AAA")).thenReturn(0);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test setPhoneCallStatusToIsm method with audio connected
     */
    @Test
    public void test_setPhoneCallStatusToIsm_withAudioConnected() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("setPhoneCallStatusToIsm", List.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getActivePhone()).thenReturn("DeviceId");
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setDeviceId("AAAA");
        callDataList.add(callData);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mInfotainmentStateManager", mInfotainmentStateManager);
        when(mDeviceService.getAudioState("AAAA")).thenReturn(2);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test notifySiriStatusToMediaWithoutHandler method
     */
    @Test
    public void test_notifySiriStatusToMediaWithoutHandler() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("notifySiriStatusToMediaWithoutHandler", String.class, String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mMediaCallbacks", mMediaCallbacks);
        when(mMediaCallbacks.beginBroadcast()).thenReturn(1);
        INotifyMedia value = mock(INotifyMedia.class);
        when(mMediaCallbacks.getBroadcastItem(0)).thenReturn(value);
        privateMethod.invoke(mPhoneServiceManager, "AAAA", "BBBB");
    }

    /**
     * @brief Testcase for test isAnyIncomingCallAvailable method
     */
    @Test
    public void test_isAnyIncomingCallAvailable() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("isAnyIncomingCallAvailable", List.class);
        privateMethod.setAccessible(true);
        when(mCallData.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        Assert.assertEquals(true, privateMethod.invoke(mPhoneServiceManager, callDataList));

    }

    /**
     * @brief Testcase for test isAnyIncomingCallAvailable method with call state not incoming
     */
    @Test
    public void test_isAnyIncomingCallAvailable_callStateNotIncoming() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("isAnyIncomingCallAvailable", List.class);
        privateMethod.setAccessible(true);
        when(mCallData.getCallStatus()).thenReturn(5);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        Assert.assertEquals(false, privateMethod.invoke(mPhoneServiceManager, callDataList));

    }

    /**
     * @brief Testcase for test isAnyIncomingCallAvailable method with parameter null
     */
    @Test
    public void test_isAnyIncomingCallAvailable_parameterNull() throws Exception {
        List<CallData> callDataList = null;
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("isAnyIncomingCallAvailable", List.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals(false, privateMethod.invoke(mPhoneServiceManager, callDataList));
    }

    /**
     * @brief Testcase for test onVoiceRecognitionStatusChanged method
     */
    @Test
    public void test_onVoiceRecognitionStatusChanged() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onVoiceRecognitionStatusChanged", int.class);
        privateMethod.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("deviceId");
        deviceDataList.add(mDeviceData);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        when(mDeviceService.getActivePhone()).thenReturn("deviceId");
        DeviceData deviceData= new DeviceData();
        Field field = DeviceData.class.getDeclaredField("mIsAppleorNot");
        field.setAccessible(true);
        field.set(deviceData, true);
        when(mPairedDeviceListMap.get("deviceId")).thenReturn(deviceData);
        privateMethod.invoke(mPhoneServiceManager, 2);
    }

    /**
     * @brief Testcase for test onVoiceRecognitionStatusChanged method with deviceData null.
     */
    @Test
    public void test_onVoiceRecognitionStatusChanged_withDeviceDatanull() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onVoiceRecognitionStatusChanged", int.class);
        privateMethod.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("deviceId");
        deviceDataList.add(mDeviceData);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        when(mDeviceService.getActivePhone()).thenReturn("deviceId");
        DeviceData deviceData= null;
        when(mPairedDeviceListMap.get("deviceId")).thenReturn(deviceData);
        privateMethod.invoke(mPhoneServiceManager, 2);
    }

    /**
     * @brief Testcase for test onVoiceRecognitionStatusChanged method with siristatus 1.
     */
    @Test
    public void test_onVoiceRecognitionStatusChanged_withSiristatus() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onVoiceRecognitionStatusChanged", int.class);
        privateMethod.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("deviceId");
        deviceDataList.add(mDeviceData);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        when(mDeviceService.getActivePhone()).thenReturn("deviceId");
        DeviceData deviceData= new DeviceData();
        Field field = DeviceData.class.getDeclaredField("mIsAppleorNot");
        field.setAccessible(true);
        field.set(deviceData, true);
        Field field1 = DeviceData.class.getDeclaredField("mIsSiriAvailableOrNot");
        field1.setAccessible(true);
        field1.set(deviceData, 1);
        when(mPairedDeviceListMap.get("deviceId")).thenReturn(deviceData);
        privateMethod.invoke(mPhoneServiceManager, 2);
    }

    /**
     * @brief Testcase for test onVoiceRecognitionStatusChanged method with siristatus 0.
     */
    @Test
    public void test_onVoiceRecognitionStatusChanged_withSiristatusFalse() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onVoiceRecognitionStatusChanged", int.class);
        privateMethod.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("deviceId");
        deviceDataList.add(mDeviceData);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        when(mDeviceService.getActivePhone()).thenReturn("deviceId");
        DeviceData deviceData= new DeviceData();
        Field field = DeviceData.class.getDeclaredField("mIsAppleorNot");
        field.setAccessible(true);
        field.set(deviceData, true);
        Field field1 = DeviceData.class.getDeclaredField("mIsSiriAvailableOrNot");
        field1.setAccessible(true);
        field1.set(deviceData, 0);
        when(mPairedDeviceListMap.get("deviceId")).thenReturn(deviceData);
        privateMethod.invoke(mPhoneServiceManager, 2);
    }

    /**
     * @brief Testcase for test onVoiceRecognitionStatusChanged method with siristatus 0 and action 0.
     */
    @Test
    public void test_onVoiceRecognitionStatusChanged_withSiristatusAndAction() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onVoiceRecognitionStatusChanged", int.class);
        privateMethod.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("deviceId");
        deviceDataList.add(mDeviceData);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        when(mDeviceService.getActivePhone()).thenReturn("deviceId");
        DeviceData deviceData= new DeviceData();
        Field field = DeviceData.class.getDeclaredField("mIsAppleorNot");
        field.setAccessible(true);
        field.set(deviceData, true);
        Field field1 = DeviceData.class.getDeclaredField("mIsSiriAvailableOrNot");
        field1.setAccessible(true);
        field1.set(deviceData, 0);
        when(mPairedDeviceListMap.get("deviceId")).thenReturn(deviceData);
        privateMethod.invoke(mPhoneServiceManager, 0);
    }

    /**
     * @brief Testcase for test onVoiceRecognitionStatusChanged method with action 1
     */
    @Test
    public void test_onVoiceRecognitionStatusChanged_withAction() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onVoiceRecognitionStatusChanged", int.class);
        privateMethod.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("deviceId");
        deviceDataList.add(mDeviceData);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        when(mDeviceService.getActivePhone()).thenReturn("deviceId");
        DeviceData deviceData= new DeviceData();
        Field field = DeviceData.class.getDeclaredField("mIsAppleorNot");
        field.setAccessible(true);
        field.set(deviceData, true);
        when(mPairedDeviceListMap.get("deviceId")).thenReturn(deviceData);
        privateMethod.invoke(mPhoneServiceManager, 1);
    }

    /**
     * @brief Testcase for test onVoiceRecognitionStatusChanged method with hfpConnectedDeviceList empty
     */
    @Test
    public void test_onVoiceRecognitionStatusChanged_withHfpConnectedDeviceList() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onVoiceRecognitionStatusChanged", int.class);
        privateMethod.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("deviceId");
        deviceDataList.add(mDeviceData);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        when(mDeviceService.getActivePhone()).thenReturn("deviceId");
        DeviceData deviceData= new DeviceData();
        Field field = DeviceData.class.getDeclaredField("mIsAppleorNot");
        field.setAccessible(true);
        field.set(deviceData, true);
        when(mPairedDeviceListMap.get("deviceId")).thenReturn(deviceData);
        List<DeviceData> hfpConnectedDeviceList = mock(List.class);
        when(hfpConnectedDeviceList.isEmpty()).thenReturn(true);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE)).thenReturn(hfpConnectedDeviceList);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mPhoneServiceManager, 2);
    }

    /**
     * @brief Testcase for test handleVoiceKeyPressEvents method
     */
    @Test
    public void test_handleVoiceKeyPressEvents() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleVoiceKeyPressEvents", boolean.class, int.class);
        privateMethod.setAccessible(true);
        Mockito.mock(BluetoothHeadsetManager.class);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        privateMethod.invoke(mPhoneServiceManager, true, 2);
    }

    /**
     * @brief Testcase for test handleVoiceKeyPressEvents method with pairedDeviceList not empty
     */
    @Test
    public void test_handleVoiceKeyPressEvents_withPairedDeviceList() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleVoiceKeyPressEvents", boolean.class, int.class);
        privateMethod.setAccessible(true);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        List<DeviceData> pairedDeviceList = mock(List.class);
        IDeviceManagerService  mDeviceService = mock(IDeviceManagerService .class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getPairedDeviceList()).thenReturn(pairedDeviceList);
        privateMethod.invoke(mPhoneServiceManager, true, 2);
    }

    /**
     * @brief Testcase for test handleVoiceKeyPressEvents method with connectedDeviceList not empty
     */
    @Test
    public void test_handleVoiceKeyPressEvents_withConnectedDeviceList() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleVoiceKeyPressEvents", boolean.class, int.class);
        privateMethod.setAccessible(true);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        List<DeviceData> pairedDeviceList = mock(List.class);
        IDeviceManagerService  mDeviceService = mock(IDeviceManagerService .class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getPairedDeviceList()).thenReturn(pairedDeviceList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        privateMethod.invoke(mPhoneServiceManager, true, 2);
    }

    /**
     * @brief Testcase for test handleVoiceKeyPressEvents method with connectedDeviceList not empty and ARGOX vehicle model.
     */
    @Test
    public void test_handleVoiceKeyPressEvents_withConnectedDeviceListVehicleArgox() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleVoiceKeyPressEvents", boolean.class, int.class);
        privateMethod.setAccessible(true);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        List<DeviceData> pairedDeviceList = mock(List.class);
        IDeviceManagerService  mDeviceService = mock(IDeviceManagerService .class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getPairedDeviceList()).thenReturn(pairedDeviceList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        setPrivateField("mVehicleModel", "363");
        privateMethod.invoke(mPhoneServiceManager, true, 2);
    }

    /**
     * @brief Testcase for test handleVoiceKeyPressEvents method with ARGOX vehicle model.
     */
    @Test
    public void test_handleVoiceKeyPressEvents_withVehicleArgoxAndVrStatus() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleVoiceKeyPressEvents", boolean.class, int.class);
        privateMethod.setAccessible(true);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(false);
        List<DeviceData> pairedDeviceList = mock(List.class);
        IDeviceManagerService  mDeviceService = mock(IDeviceManagerService .class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getPairedDeviceList()).thenReturn(pairedDeviceList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        setPrivateField("mVehicleModel", "363");
        privateMethod.invoke(mPhoneServiceManager, true, 2);
    }

    /**
     * @brief Testcase for test handleVoiceKeyPressEvents method with action 3
     */
    @Test
    public void test_handleVoiceKeyPressEvents_withAction() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleVoiceKeyPressEvents", boolean.class, int.class);
        privateMethod.setAccessible(true);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        privateMethod.invoke(mPhoneServiceManager, true, 3);
    }

    /**
     * @brief Testcase for test handleVoiceKeyPressEvents method with action 3 and PairedDeviceList null
     */
    @Test
    public void test_handleVoiceKeyPressEvents_withPairedDeviceListAction() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleVoiceKeyPressEvents", boolean.class, int.class);
        privateMethod.setAccessible(true);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        IDeviceManagerService  mDeviceService = mock(IDeviceManagerService .class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getPairedDeviceList()).thenReturn(null);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mPhoneServiceManager, true, 3);
    }

    /**
     * @brief Testcase for test handleVoiceKeyPressEvents method with connectedDeviceList null and action 3
     */
    @Test
    public void test_handleVoiceKeyPressEvents_withConnectedDeviceListAction() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleVoiceKeyPressEvents", boolean.class, int.class);
        privateMethod.setAccessible(true);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        List<DeviceData> pairedDeviceList = mock(List.class);
        IDeviceManagerService  mDeviceService = mock(IDeviceManagerService .class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getPairedDeviceList()).thenReturn(pairedDeviceList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(connectedDeviceList.isEmpty()).thenReturn(true);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mPhoneServiceManager, true, 3);
    }

    /**
     * @brief Testcase for test handleVoiceKeyPressEvents method with connectedDeviceList not empty and vrStatus false
     */
    @Test
    public void test_handleVoiceKeyPressEvents_withConnectedDeviceListAndVrStatus() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleVoiceKeyPressEvents", boolean.class, int.class);
        privateMethod.setAccessible(true);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(false);
        List<DeviceData> pairedDeviceList = mock(List.class);
        IDeviceManagerService  mDeviceService = mock(IDeviceManagerService .class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getPairedDeviceList()).thenReturn(pairedDeviceList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        privateMethod.invoke(mPhoneServiceManager, true, 3);
    }

    /**
     * @brief Testcase for test handleNoPhoneConnectedCaseOnVr method
     */
    @Test
    public void test_handleNoPhoneConnectedCaseOnVr() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleNoPhoneConnectedCaseOnVr");
        privateMethod.setAccessible(true);
        setPrivateField("mDriverDistractionSate", 1);
        PhoneServiceUtilities mPhoneServiceUtilities = mock(PhoneServiceUtilities.class);
        setPrivateField("mPhoneServiceUtilities", mPhoneServiceUtilities);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test handleNoPhoneConnectedCaseOnVr method with mDriverDistractionSate 0.
     */
    @Test
    public void test_handleNoPhoneConnectedCaseOnVr_withDriverDistractionSate() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("handleNoPhoneConnectedCaseOnVr");
        privateMethod.setAccessible(true);
        setPrivateField("mDriverDistractionSate", 0);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        DeviceData deviceData = new DeviceData();
        when(mPairedDeviceListMap.values()).thenReturn(Collections.singleton(deviceData));
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test onHangupHardKeyPress method
     */
    @Test
    public void test_onHangupHardKeyPress() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onHangupHardKeyPress", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Compass");
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(false);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onHangupHardKeyPress method with call list size 1 and not incoming
     */
    @Test
    public void test_onHangupHardKeyPress_withCallList() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onHangupHardKeyPress", int.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callList = mock(List.class);
        CallData callData = mock(CallData.class);
        when(callList.isEmpty()).thenReturn(false);
        when(callList.size()).thenReturn(1);
        when(callData.getCallStatus()).thenReturn(0);
        when(callList.get(PhoneServiceConstants.DEFAULT_INDEX_ZERO)).thenReturn(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callList);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onHangupHardKeyPress method with call list size 1 and incoming call
     */
    @Test
    public void test_onHangupHardKeyPress_withCallListIncoming() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onHangupHardKeyPress", int.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callList = mock(List.class);
        CallData callData = mock(CallData.class);
        when(callList.isEmpty()).thenReturn(false);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callList);
        when(callList.size()).thenReturn(1);
        when(callData.getCallStatus()).thenReturn(4);
        when(callList.get(PhoneServiceConstants.DEFAULT_INDEX_ZERO)).thenReturn(callData);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onHangupHardKeyPress method with call list size 2 and incoming call.
     */
    @Test
    public void test_onHangupHardKeyPress_withCallListTwoIncoming() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onHangupHardKeyPress", int.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        List<CallData> callList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        CallData callData1 = mock(CallData.class);
        callList.add(callData);
        callList.add(callData1);
        when(callData.getCallStatus()).thenReturn(4);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callList);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onHangupHardKeyPress method with call list size 2
     */
    @Test
    public void test_onHangupHardKeyPress_withCallListTwo() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onHangupHardKeyPress", int.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        CallData callData1 = mock(CallData.class);
        callList.add(callData);
        callList.add(callData1);
        when(callData.getCallStatus()).thenReturn(0);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callList);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onHangupHardKeyPress method with call list size 2 and call other
     */
    @Test
    public void test_onHangupHardKeyPress_withCallListOther() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onHangupHardKeyPress", int.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        CallData callData1 = mock(CallData.class);
        callList.add(callData);
        callList.add(callData1);
        when(callData.getCallStatus()).thenReturn(8);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callList);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Private method to create Object for  InnerClass of PhoneServiceManager
     */
    private Object createInnerClassobject(String innerClassName) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager$" + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneServiceManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test notifyDeviceDataStatusChanged method
     */
    @Test
    public void test_notifyDeviceDataStatusChanged() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyDeviceDataStatusChanged", DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData);


    }

    /**
     * @brief Testcase for test notifyPairedDeviceListChanged method
     */
    @Test
    public void test_notifyPairedDeviceListChanged() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(mDeviceData);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(deviceDataList);
        when(mDeviceService.getActivePhone()).thenReturn(mDeviceData.getDeviceId());
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyPairedDeviceListChanged");
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener);


    }

    /**
     * @brief Testcase for test notifyActivePhoneChanged method
     */
    @Test
    public void test_notifyActivePhoneChanged() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyActivePhoneChanged", String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mActivePhone", "AAA");
        privateMethod.invoke(deviceServiceEventListener, "AAA");
    }

    /**
     * @brief Testcase for test notifyDeviceDeletion method with deviceId null
     */
    @Test
    public void test_notifyDeviceDeletion_deviceIdNull() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        //setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyDeviceDeletion", String.class, boolean.class, DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, null, true, mDeviceData);
    }

    /**
     * @brief Testcase for test notifyDownloadPhoneBookSize method
     */
    @Test
    public void test_notifyDownloadPhoneBookSize() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyDownloadPhoneBookSize", String.class, String.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData.getDeviceId(),"SIM/telecom/pb.vcf",4);
    }

    /**
     * @brief Testcase for test notifyDownloadStateChanged method
     */
    @Test
    public void test_notifyDownloadStateChanged() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyDownloadStateChanged", String.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData.getDeviceId(), 242);
    }

    /**
     * @brief Testcase for test notifyDownloadStateChanged method with download state Outgoing call
     * download ended.
     */
    @Test
    public void test_notifyDownloadStateChanged_downloadStateOutgoingCallDownloadEnd() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyDownloadStateChanged", String.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData.getDeviceId(), 250);
    }

    /**
     * @brief Testcase for test notifyDownloadStateChanged method.
     */
    @Test
    public void test_notifyDownloadStateChanged_defaultCase() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyDownloadStateChanged", String.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData.getDeviceId(), 1000);
    }

    /**
     * @brief Testcase for test notifyPackageNameOnTopActivityChange method
     */
    @Test
    public void test_notifyPackageNameOnTopActivityChange() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyPackageNameOnTopActivityChange", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, "com.mitsubishielectric.ahu.app.phone");
    }

    /**
     * @brief Testcase for test notifyPackageNameOnTopActivityChange method with package name null.
     */
    @Test
    public void test_notifyPackageNameOnTopActivityChange_withPackageNamenull() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyPackageNameOnTopActivityChange", String.class);
        privateMethod.setAccessible(true);
        String name = null;
        privateMethod.invoke(deviceServiceEventListener, name);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method
     */
    @Test
    public void test_notifyProfileStatusChanged() throws Exception {
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("notifyProfileStatusChanged", String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        Context context = mock(Context.class);
        Map<String, Integer> mDeviceProfileMap = mock(Map.class);
        setPrivateField("mContext", context);
        setPrivateField("mDeviceProfileMap", mDeviceProfileMap);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        PackageInfo info = mock(PackageInfo.class);
        when(packageManager.getPackageInfo(PhoneServiceConstants.ALEXA_APP_PACKAGE_NAME, PhoneServiceConstants.DEFAULT_VALUE)).thenReturn(info);
        when(mDeviceProfileMap.containsKey("AAA")).thenReturn(true);
        when(mDeviceProfileMap.get("AAA")).thenReturn(0);
        privateMethod.invoke(deviceServiceMediaEventListener, "AAA", 0, 0);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method with profile status 2.
     */
    @Test
    public void test_notifyProfileStatusChanged_withProfileStatus() throws Exception {
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("notifyProfileStatusChanged", String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        Context context = mock(Context.class);
        Map<String, Integer> mDeviceProfileMap = mock(Map.class);
        setPrivateField("mContext", context);
        setPrivateField("mDeviceProfileMap", mDeviceProfileMap);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        PackageInfo info = mock(PackageInfo.class);
        when(packageManager.getPackageInfo(PhoneServiceConstants.ALEXA_APP_PACKAGE_NAME, PhoneServiceConstants.DEFAULT_VALUE)).thenReturn(info);
        when(mDeviceProfileMap.containsKey("AAA")).thenReturn(true);
        when(mDeviceProfileMap.get("AAA")).thenReturn(0);
        privateMethod.invoke(deviceServiceMediaEventListener, "AAA", 0, 2);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method with profileType 1.
     */
    @Test
    public void test_notifyProfileStatusChanged_withProfileTypeOne() throws Exception {
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("notifyProfileStatusChanged", String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceMediaEventListener, mDeviceData.getDeviceId(), 1, 0);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method with profileType 4.
     */
    @Test
    public void test_notifyProfileStatusChanged_withProfileTypeFour() throws Exception {
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("notifyProfileStatusChanged", String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceMediaEventListener, mDeviceData.getDeviceId(), 4, 0);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method with profileType 5.
     */
    @Test
    public void test_notifyProfileStatusChanged_withProfileTypeFive() throws Exception {
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("notifyProfileStatusChanged", String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceMediaEventListener, mDeviceData.getDeviceId(), 5, 0);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method with invalid profile type.
     */
    @Test
    public void test_notifyProfileStatusChanged_default() throws Exception {
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("notifyProfileStatusChanged",
                String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceMediaEventListener, mDeviceData.getDeviceId(), 20, 0);
    }

    /**
     * @brief Testcase for test onReceive method in MissedCallsBroadcastReceiver class
     */
    @Test
    public void test_onReceive() throws Exception {
        PhoneServiceManager.MissedCallsBroadcastReceiver missedCallsBroadcastReceiver = new PhoneServiceManager.MissedCallsBroadcastReceiver();
        Intent intent = mock(Intent.class);
        missedCallsBroadcastReceiver.onReceive(mContext, intent);
        when(intent.getIntExtra(TelecomManager.EXTRA_NOTIFICATION_COUNT, 0)).thenReturn(1);
        when(intent.getStringExtra(TelecomManager.EXTRA_NOTIFICATION_PHONE_NUMBER)).thenReturn("999");
        PendingIntent pendingIntent = mock(PendingIntent.class);
        when(intent.getParcelableExtra(PhoneServiceConstants.EXTRA_CLEAR_MISSED_CALLS_INTENT)).thenReturn(pendingIntent);
        missedCallsBroadcastReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Testcase for test notifyBroadcastCallback method
     */
    @Test
    public void test_notifyBroadcastCallback() throws Exception {
        Method privateMethod = null;
        CallData callData = mock(CallData.class);
        CallData callData1 = mock(CallData.class);
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        setPrivateField("mVehicleModel", "Tipo");
        RemoteCallbackList<INotifyHMI> mCallbacks = mock(RemoteCallbackList.class);
        setPrivateField("mCallbacks", mCallbacks);
        when(mCallbacks.beginBroadcast()).thenReturn(2);
        INotifyHMI value = mock(INotifyHMI.class);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        callDataList.add(callData1);
        when(mCallStateManager.getCallDataListToNotify()).thenReturn(callDataList);
        CanSignalCpuComManager mCanSignalCpucomManager = mock(CanSignalCpuComManager.class);
        setPrivateField("mCanSignalCpucomManager", mCanSignalCpucomManager);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        setPrivateField("mActivePhone", "BBB");
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getActivePhone()).thenReturn("BBB");
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("notifyBroadcastCallback", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        for (int i = 0; i < 34; i++) {
            when(mCallbacks.getBroadcastItem(i)).thenReturn(value);
            privateMethod.invoke(mPhoneServiceManager, i, bundle);
        }
    }

    /**
     * @brief Testcase for test notifyBroadcastCallback method with callBack null.
     */
    @Test
    public void test_notifyBroadcastCallback_withCallBacknull() throws Exception {
        Method privateMethod = null;
        setPrivateField("mAppStopStatus", false);
        setPrivateField("mCallbacks", null);
        Bundle bundle = mock(Bundle.class);
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("notifyBroadcastCallback", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, 1, bundle);
    }

    /**
     * @brief Testcase for test notifyBroadcastCallback method with mAppStopStatus true.
     */
    @Test
    public void test_notifyBroadcastCallback_withAppStopStatus() throws Exception {
        Method privateMethod = null;
        setPrivateField("mAppStopStatus", true);
        Bundle bundle = mock(Bundle.class);
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("notifyBroadcastCallback", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, 1, bundle);
    }

    /**
     * @brief Testcase for test notifyMediaCallbacks method with notificationType
     * notify phone data download state changed.
     */
    @Test
    public void test_notifyMediaCallbacks_notifyPhoneDataDownloadStateChanged() throws Exception {
        when(mMediaCallbacks.beginBroadcast()).thenReturn(1);
        INotifyMedia iNotifyMedia = mock(INotifyMedia.class);
        when(mMediaCallbacks.getBroadcastItem(anyInt())).thenReturn(iNotifyMedia);
        setPrivateField("mMediaCallbacks", mMediaCallbacks);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyMediaCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        privateMethod.invoke(mPhoneServiceManager, 17, bundle);
    }

    /**
     * @brief Testcase for test notifyMediaCallbacks method with notificationType
     * notify siri status to media.
     */
    @Test
    public void test_notifyMediaCallbacks_notifySiriStatusToMedia() throws Exception {
        when(mMediaCallbacks.beginBroadcast()).thenReturn(1);
        INotifyMedia iNotifyMedia = mock(INotifyMedia.class);
        when(mMediaCallbacks.getBroadcastItem(anyInt())).thenReturn(iNotifyMedia);
        setPrivateField("mMediaCallbacks", mMediaCallbacks);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyMediaCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        privateMethod.invoke(mPhoneServiceManager, 32, bundle);
    }

    /**
     * @brief Testcase for test notifyMediaCallbacks method
     */
    @Test
    public void test_notifyMediaCallbacks() throws Exception {
        when(mMediaCallbacks.beginBroadcast()).thenReturn(1);
        setPrivateField("mMediaCallbacks", mMediaCallbacks);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyMediaCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        privateMethod.invoke(mPhoneServiceManager, 18, bundle);
    }


    /**
     * @brief Testcase for test createIntentForPhoneBgListener method
     */
    @Test
    public void test_createIntentForPhoneBgListener() throws Exception {
        Method privateMethod = null;
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("createIntentForPhoneBgListener", Intent.class, Bundle.class);
        privateMethod.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        Intent intent = mock(Intent.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        PackageManager pm = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(pm);
        privateMethod.invoke(mPhoneServiceManager, intent, bundle);

    }

    /**
     * @brief Testcase for test notifyAudioStateChanged method
     */
    @Test
    public void test_notifyAudioStateChanged() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyAudioStateChanged", String.class, int.class);
        privateMethod.setAccessible(true);
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(0)).thenReturn(connectedDeviceList);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData.getDeviceId(), 0);
    }

    /**
     * @brief Testcase for test notifyAudioStateChanged method with vehicle model Tipo.
     */
    @Test
    public void test_notifyAudioStateChanged_withVehicleModel() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyAudioStateChanged", String.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(0)).thenReturn(connectedDeviceList);
        for (int i=0; i<3; i++) {
            privateMethod.invoke(deviceServiceEventListener, mDeviceData.getDeviceId(), i);
        }
    }

    /**
     * @brief Testcase for test notifyAudioStateChanged method with vehicle model other.
     */
    @Test
    public void test_notifyAudioStateChanged_withVehicleModelOther() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyAudioStateChanged", String.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Other");
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(0)).thenReturn(connectedDeviceList);
        for (int i=0; i<3; i++) {
            privateMethod.invoke(deviceServiceEventListener, mDeviceData.getDeviceId(), i);
        }
    }

    /**
     * @brief Testcase for test onAnswerHardKeyPress method
     */
    @Test
    public void test_onAnswerHardKeyPress() throws Exception {
        Method privateMethod = null;
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        setPrivateField("mDeviceService", null);

        when(mCallData.getCallStatus()).thenReturn(4);
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("onAnswerHardKeyPress",
                int.class, boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, 0, false);

    }

    /**
     * @brief Testcase for test onAnswerHardKeyPress method
     */
    @Test
    public void test_onAnswerHardKeyPress_actionTwo() throws Exception {
        Method privateMethod = null;
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        setPrivateField("mDeviceService", null);
        when(mCallData.getCallStatus()).thenReturn(4);
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("onAnswerHardKeyPress",
                int.class, boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, 2, false);
    }

    /**
     * @brief Testcase for test onAnswerHardKeyPress method with Incoming call in same device
     */
    @Test
    public void test_onAnswerHardKeyPress_withIncomingInSameDevice() throws Exception {
        Method privateMethod = null;
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        setPrivateField("mDeviceService", null);
        when(mCallData.getCallStatus()).thenReturn(4);
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("onAnswerHardKeyPress",
                int.class, boolean.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        when(mCallStateManager.isIncomingInSameDevice()).thenReturn(true);
        privateMethod.invoke(mPhoneServiceManager, 2, false);
    }

    /**
     * @brief Testcase for test onAnswerHardKeyPress method with action 2 and mDeviceService not null.
     */
    @Test
    public void test_onAnswerHardKeyPress_withActionTwoDeviceService() throws Exception {
        Method privateMethod = null;
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        setPrivateField("mDeviceService", mDeviceService);
        when(mCallData.getCallStatus()).thenReturn(4);
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("onAnswerHardKeyPress",
                int.class, boolean.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAA");
        when(mCallStateManager.getPickUpActionCallData()).thenReturn(callData);
        setPrivateField("mAndroidAutoConnectionMap", null);
        for (int i = 201; i< 208; i++) {
            when(mCallStateManager.handlePickUpActions(2)).thenReturn(i);
            privateMethod.invoke(mPhoneServiceManager, 2, false);
        }
    }

    /**
     * @brief Testcase for Method to set paired device id by paasing valid device
     */
    @Test
    public void test_setPairedDeviceId() throws Exception {
        String deviceId = "AA:BB";
        mPhoneServiceManager.setPairedDeviceId(deviceId);
    }

    /**
     * @brief Testcase for Method to set paired device id by paasing null for device
     */
    @Test
    public void test_setPairedDeviceId_Null() throws Exception {
        String deviceId = null;
        mPhoneServiceManager.setPairedDeviceId(deviceId);
    }

    /**
     * @brief Testcase for test notifyIpcChangedFavoriteDetails method
     */
    @Test
    public void test_notifyIpcChangedFavoriteDetails() {
        ArrayList<FavoriteContactData> favoriteContactData = new ArrayList<>();
        favoriteContactData.add(mFavoriteContactData);
        try {
            PowerMockito.whenNew(CallListItem.class).withNoArguments().thenReturn(mCallListItem);
        } catch (Exception e) {
            System.out.print("Exception occurred");
        }
        mPhoneServiceManager.notifyIpcChangedFavoriteDetails("deviceId", favoriteContactData);
        mPhoneServiceManager.notifyIpcChangedFavoriteDetails("deviceId", null);
    }

    /**
     * @brief Testcase for test getContactEntryFromNumber method
     */
    @Test
    public void test_getContactEntryFromNumber() {
        ContactEntry contactEntry = new ContactEntry();
        when(mContactsManager.getContactDataFromNumber(anyString(), anyString(),anyBoolean())).thenReturn(contactEntry);
        List<String> phoneCallList = new ArrayList<>();
        phoneCallList.add("123");
        when(mPhoneServiceManager.getContactDataFromNumber(mDeviceData.getDeviceId(),
                phoneCallList.get(PhoneServiceConstants.DEFAULT_INDEX_ZERO))).thenReturn(contactEntry);
    }

    /**
     * @brief Testcase for test getDeviceDataForIpc method
     */
    @Test
    public void test_getDeviceDataForIpc() {
        Assert.assertNull(mPhoneServiceManager.getDeviceDataForIpc("deviceId"));
    }

    /**
     * @brief Testcase for test connectedDeviceListSize method return non zero
     */
    @Test
    public void test_connectedDeviceListSize_nonZero() {
       // when(mCallStateManager.connectedDeviceListSize()).thenReturn(1);
        Assert.assertEquals(0, mPhoneServiceManager.connectedDeviceListSize());
    }

    /**
     * @brief Testcase for test connectedDeviceListSize method return zero
     */
    @Test
    public void test_connectedDeviceListSize_zero() {
      //  when(mCallStateManager.connectedDeviceListSize()).thenReturn(0);
        Assert.assertEquals(0, mPhoneServiceManager.connectedDeviceListSize());
    }

    /**
     * @brief Testcase for test notifyDeviceDetailsChange method
     */
    @Test
    public void test_notifyDeviceDetailsChange() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyDeviceDetailsChange", DeviceData.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(deviceServiceEventListener, mDeviceData);
    }

    /**
     * @brief Testcase for test notifyDeviceDetailsChange method repeated
     */
    @Test
    public void test_notifyDeviceDetailsChange_repeated() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyDeviceDetailsChange", DeviceData.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(deviceServiceEventListener, mDeviceData);
    }

    /**
     * @brief Testcase for test isDeviceDetailsRepeated method return false
     */
    @Test
    public void test_isDeviceDetailsRepeated_false() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("0");
        Method privateMethod = null;
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("isDeviceDetailsRepeated", DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, deviceData);
    }

    /**
     * @brief Testcase for test notifyDeviceDetailsChange method repeated
     */
    @Test
    public void test_isDeviceDetailsRepeated_true() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("0");
        ConcurrentHashMap<String, DeviceData> mIpcPreviousDeviceDataMap = new ConcurrentHashMap<>();
        mIpcPreviousDeviceDataMap.put("0", deviceData);
        setPrivateField("mIpcPreviousDeviceDataMap", mIpcPreviousDeviceDataMap);
        Method privateMethod = null;
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod("isDeviceDetailsRepeated", DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, deviceData);
    }

    /**
     * @brief Testcase for test isDeviceIdPresentInMap method true
     */
    @Test
    public void test_isDeviceIdPresentInMap_true() throws Exception {
        Map<String, Integer> connectedDeviceListMap = new ConcurrentHashMap<>();
        connectedDeviceListMap.put("1", 1);
        setPrivateField("mConnectedDeviceListMap", connectedDeviceListMap);
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("isDeviceIdPresentInMap", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceMediaEventListener, "1");
    }

    /**
     * @brief Testcase for test isDeviceIdPresentInMap method false
     */
    @Test
    public void test_isDeviceIdPresentInMap_false() throws Exception {
        Map<String, Integer> connectedDeviceListMap = new ConcurrentHashMap<>();
        connectedDeviceListMap.put("0", 1);
        setPrivateField("mConnectedDeviceListMap", connectedDeviceListMap);
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("isDeviceIdPresentInMap", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceMediaEventListener, "1");
    }

    /**
     * @brief Testcase for checkAnyProjectionActiveOrConnectingStatus mreturn true
     */
    @Test
    public void test_checkAnyProjectionActiveOrConnectingStatus_true() throws Exception {
        IDeviceManagerService mDeviceService = Mockito.mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.isProjectionActiveOrRequestOngoingForAnyDevice()).thenReturn(true);
        Assert.assertTrue(mPhoneServiceManager.checkAnyProjectionActiveOrConnectingStatus());
    }

    /**
     * @brief Testcase for checkAnyProjectionActiveOrConnectingStatus mreturn false
     */
    @Test
    public void test_checkAnyProjectionActiveOrConnectingStatus_false() throws Exception {
        IDeviceManagerService mDeviceService = Mockito.mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.isProjectionActiveOrRequestOngoingForAnyDevice()).thenReturn(false);
        Assert.assertFalse(mPhoneServiceManager.checkAnyProjectionActiveOrConnectingStatus());
    }

    /**
     * @brief Testcase for checkAnyProjectionActiveOrConnectingStatus variable null
     */
    @Test
    public void test_checkAnyProjectionActiveOrConnectingStatus_nullValue() throws Exception {
        IDeviceManagerService mDeviceService = null;
        setPrivateField("mDeviceService", mDeviceService);
        Assert.assertFalse(mPhoneServiceManager.checkAnyProjectionActiveOrConnectingStatus());
    }

    /**
     * @brief Testcase for isSwitchedToHfpFromAndroidAuto return True
     */
    @Test
    public void test_isSwitchedToHfpFromAndroidAuto_true() throws Exception {
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("isSwitchedToHfpFromAndroidAuto", int.class, String.class);
        privateMethod.setAccessible(true);
        int profile = PhoneServiceConstants.ProfileType.KEY_ANDROID_AUTO_PROFILE;
        List<DeviceData> hfpDevices = new ArrayList<>();
        DeviceData device = new DeviceData();
        device.setDeviceId("AA");
        hfpDevices.add(device);
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE)).thenReturn(hfpDevices);
        privateMethod.invoke(deviceServiceMediaEventListener, profile, "AA");
    }

    /**
     * @brief Testcase for isSwitchedToHfpFromAndroidAuto return False
     */
    @Test
    public void test_isSwitchedToHfpFromAndroidAuto_false() throws Exception {
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("isSwitchedToHfpFromAndroidAuto", int.class, String.class);
        privateMethod.setAccessible(true);
        int profile = PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE;
        privateMethod.invoke(deviceServiceMediaEventListener, profile, "1");
    }

    /**
     * @brief Testcase for isSwitchedToHfpFromAndroidAuto return False, device list empty
     */
    @Test
    public void test_isSwitchedToHfpFromAndroidAuto_deviceListEmpty() throws Exception {
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("isSwitchedToHfpFromAndroidAuto", int.class, String.class);
        privateMethod.setAccessible(true);
        int profile = PhoneServiceConstants.ProfileType.KEY_ANDROID_AUTO_PROFILE;
        when(mDeviceService.getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE)).thenReturn(connectedDeviceList);
        privateMethod.invoke(deviceServiceMediaEventListener, profile, "1");
    }

    /**
     * @brief Testcase for test test_notifyFavoriteDeviceListChanged method
     */
    @Test
    public void test_notifyFavoriteDeviceListChanged() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        List<String> favoriteListIds = mock(List.class);
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyFavoriteDeviceListChanged",
                List.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        ArrayList<String> mIpcLastAvailableFavorite = mock(ArrayList.class);
        setPrivateField("mIpcLastAvailableFavorite", mIpcLastAvailableFavorite);
        when(mIpcLastAvailableFavorite.size()).thenReturn(2);
        for (int i = 0; i< 4; i++) {
            when(favoriteListIds.size()).thenReturn(i);
            privateMethod.invoke(deviceServiceEventListener, favoriteListIds);

        }
    }

    /**
     * @brief Testcase for test test_notifyFavoriteDeviceListChanged method with mIpcPhoneServiceManager null.
     */
    @Test
    public void test_notifyFavoriteDeviceListChanged_withIpcPhoneServiceManagernull() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        List<String> favoriteListIds = new ArrayList<>();
        favoriteListIds.add(mDeviceData.getDeviceId());
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyFavoriteDeviceListChanged",
                List.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIpcPhoneServiceManager", null);
        privateMethod.invoke(deviceServiceEventListener, favoriteListIds);
    }

    /**
     * @brief Test for getCpFavoriteList
     */
    @Test
    public void test_getCpFavoriteList() throws Exception {
        List<FavoriteContactData> result = mPhoneServiceManager.getCpFavoriteList();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test for getCpFavoriteList with deviceMirroringServiceManager not null
     */
    @Test
    public void test_getCpFavoriteList_deviceMirroringServiceManagerNotNull() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        List<FavoriteContactData> result = mPhoneServiceManager.getCpFavoriteList();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test for notifyExitBrowsing
     */
    @Test
    public void test_notifyExitBrowsing() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("notifyExitBrowsing");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Test for notifyExitBrowsing with IpcPhoneServiceManager null
     */
    @Test
    public void test_notifyExitBrowsing_ipcPhoneServiceManagerNull() throws Exception {
        setPrivateField("mIpcPhoneServiceManager", null);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("notifyExitBrowsing");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Test for getCpRecentList
     */
    @Test
    public void test_getCpRecentList() throws Exception {
        List<RecentData> result = mPhoneServiceManager.getCpRecentList();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test for getCpRecentList with DeviceMirroringServiceManager Not Null
     */
    @Test
    public void test_getCpRecentList_deviceMirroringServiceManagerNotNull() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        List<RecentData> result = mPhoneServiceManager.getCpRecentList();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test for startCpPhoneCallFromWidget
     */
    @Test
    public void test_startCpPhoneCallFromWidget() throws Exception {
        int type = 1;
        int row = 2;
        mPhoneServiceManager.startCpPhoneCallFromWidget(type, row);
    }

    /**
     * @brief Test for startCpPhoneCallFromWidget with DeviceMirroringServiceManager not null
     */
    @Test
    public void test_startCpPhoneCallFromWidget_deviceMirroringServiceManagerNotNull() throws Exception {
        int type = 1;
        int row = 2;
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        mPhoneServiceManager.startCpPhoneCallFromWidget(type, row);
    }

    /**
     * @brief Test case to run sendBroadCastToTomTom method.
     */
    @Test
    public void sendBroadCastToTomTom() throws Exception {
        Field inbandSupportManagerField = PhoneServiceManager.class.getDeclaredField("mPhoneFeatureSetServiceManager");
        inbandSupportManagerField.setAccessible(true);
        inbandSupportManagerField.set(mPhoneServiceManager, mPhoneFeatureSetServiceManager);
        Field isFeatureSetServiceBondedField = PhoneServiceManager.class.getDeclaredField("mIsFeatureSetServiceBonded");
        isFeatureSetServiceBondedField.setAccessible(true);
        isFeatureSetServiceBondedField.set(mPhoneServiceManager, true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("sendBroadcastToTomTom");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test isHfpConnected method true
     */
    @Test
    public void test_isHfpConnected() throws Exception {
        Map<String, Integer> deviceProfileMap = new ConcurrentHashMap<>();
        deviceProfileMap.put(mDeviceAddress, 0);
        setPrivateField("mDeviceProfileMap", deviceProfileMap);
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod("isHfpConnected", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceMediaEventListener, mDeviceAddress);
    }

    /**
     * @brief Testcase to run isProjectionActive
     */
    @Test
    public void test_isProjectionActive() throws Exception {
        boolean result = mPhoneServiceManager.isProjectionActive(mDeviceAddress);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase to run notifyShowBrowsing
     */
    @Test
    public void test_notifyShowBrowsing() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("notifyShowBrowsing", String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        privateMethod.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyShowBrowsing with mIpcPhoneServiceManager not null.
     */
    @Test
    public void test_notifyShowBrowsing_withIpcPhoneServiceManager() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("notifyShowBrowsing", String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        IpcPhoneServiceManager ipcPhoneServiceManager = mock(IpcPhoneServiceManager.class);
        setPrivateField("mIpcPhoneServiceManager", ipcPhoneServiceManager);
        privateMethod.invoke(mPhoneServiceManager, "AAAA");
    }

    /**
     * @brief Testcase to run notifyShowBrowsing with mVehicleModel other.
     */
    @Test
    public void test_notifyShowBrowsing_withVehicleModel() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("notifyShowBrowsing", String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        setPrivateField("mVehicleModel", "AAA");
        privateMethod.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run onOkHardKeyPressed
     */
    @Test
    public void test_onOkHardKeyPressed() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("onOkHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, 12);
    }

    /**
     * @brief Testcase to run onOkHardKeyPressed with vehice model Wl
     */
    @Test
    public void test_onOkHardKeyPressed_withVehicleModel() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("onOkHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "G.Cherokee");
        privateMethod.invoke(mPhoneServiceManager, 2);
    }

    /**
     * @brief Testcase to run onOkHardKeyPressed with mCallStateManager null.
     */
    @Test
    public void test_onOkHardKeyPressed_withCsmObjectnull() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("onOkHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "G.Cherokee");
        setPrivateField("mCallStateManager", null);
        privateMethod.invoke(mPhoneServiceManager, 12);
    }

    /**
     * @brief Testcase for notifyVoiceRecognitionEnableDisable with VR connected
     */
    @Test
    public void test_notifyVoiceRecognitionEnableDisable_voiceRecognitionConnected() throws Exception {
        mPhoneServiceManager.notifyVoiceRecognitionEnableDisable(PhoneServiceConstants
                .VOICE_RECOGNITION_CONNECTED);
    }

    /**
     * @brief Testcase for notifyVoiceRecognitionEnableDisable with VR Disconnected
     */
    @Test
    public void test_notifyVoiceRecognitionEnableDisable_voiceRecognitionDisconnected() throws Exception {
        mPhoneServiceManager.notifyVoiceRecognitionEnableDisable(PhoneServiceConstants
                .VOICE_RECOGNITION_DISCONNECTED);
    }

    /**
     * @brief Testcase for notifyVoiceRecognitionStatusToMedia
     */
    @Test
    public void test_notifyVoiceRecognitionStatusToMedia() throws Exception {
        Intent intent = Mockito.mock(Intent.class);
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(device);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        mPhoneServiceManager.notifyVoiceRecognitionStatusToMedia(intent, 1);
    }

    /**
     * @brief Testcase for notifyVoiceRecognitionStatusToMedia with Bt device null
     */
    @Test
    public void test_notifyVoiceRecognitionStatusToMedia_withBtDevicenull() throws Exception {
        Intent intent = Mockito.mock(Intent.class);
        when(intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(null);
        mPhoneServiceManager.notifyVoiceRecognitionStatusToMedia(intent, 1);
    }

    /**
     * @brief Testcase for notifyVoiceRecognitionStatusToMedia with deviceData
     */
    @Test
    public void test_notifyVoiceRecognitionStatusToMedia_withDeviceData() throws Exception {
        Intent intent = Mockito.mock(Intent.class);
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(device.getAddress()).thenReturn("AAA");
        when(intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(device);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        DeviceData deviceData = new DeviceData();
        when(mPairedDeviceListMap.get("AAA")).thenReturn(deviceData);
        mPhoneServiceManager.notifyVoiceRecognitionStatusToMedia(intent, 1);
    }

    /**
     * @brief Testcase for notifyVoiceRecognitionStatusToMedia with mIsAppleorNot true
     */
    @Test
    public void test_notifyVoiceRecognitionStatusToMedia_withAppleDevice() throws Exception {
        Intent intent = Mockito.mock(Intent.class);
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(device.getAddress()).thenReturn("AAA");
        when(intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(device);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        setPrivateField("mMediaCallbacks", mMediaCallbacks);
        DeviceData deviceData = new DeviceData();
        deviceData.setAppleorNot(true);
        when(mPairedDeviceListMap.get("AAA")).thenReturn(deviceData);
        mPhoneServiceManager.notifyVoiceRecognitionStatusToMedia(intent, 1);
    }

    /**
     * @brief Testcase for notifyVoiceRecognitionStatusToMedia with mIsAppleorNot true and vrStatus 0
     */
    @Test
    public void test_notifyVoiceRecognitionStatusToMedia_withAppleAndVrStatus() throws Exception {
        Intent intent = Mockito.mock(Intent.class);
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(device.getAddress()).thenReturn("AAA");
        when(intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(device);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        setPrivateField("mMediaCallbacks", mMediaCallbacks);
        DeviceData deviceData = new DeviceData();
        deviceData.setAppleorNot(true);
        when(mPairedDeviceListMap.get("AAA")).thenReturn(deviceData);
        mPhoneServiceManager.notifyVoiceRecognitionStatusToMedia(intent, 0);
    }

    /**
     * @brief Testcase for notifyVoiceRecognitionStatusToMedia with mIsAppleorNot true and vrStatus other
     */
    @Test
    public void test_notifyVoiceRecognitionStatusToMedia_withAppleAndVrStatusOther() throws Exception {
        Intent intent = Mockito.mock(Intent.class);
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(device.getAddress()).thenReturn("AAA");
        when(intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(device);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        DeviceData deviceData = new DeviceData();
        deviceData.setAppleorNot(true);
        when(mPairedDeviceListMap.get("AAA")).thenReturn(deviceData);
        mPhoneServiceManager.notifyVoiceRecognitionStatusToMedia(intent, 3);
    }

    /**
     * @brief Testcase for getCountryCode
     */
    @Test
    public void test_getCountryCode() throws Exception {
        IBinder mVehicleConfigReaderService = mock(IBinder.class);
        setPrivateField("mVehicleConfigReaderService", mVehicleConfigReaderService);
        setPrivateField("mCountryCode", 1);
        mPhoneServiceManager.getCountryCode();
    }

    /**
     * @brief Testcase for getDeviceDataforHfpEnabled
     */
    @Test
    public void test_getDeviceDataforHfpEnabled() throws Exception {
        mPhoneServiceManager.getDeviceDataforHfpEnabled(mDeviceAddress);
    }

    /**
     * @brief Testcase for getDeviceDataforHfpEnabled
     */
    @Test
    public void test_getDeviceDataforHfpEnabled_pairedDeviceListMapNull() throws Exception {
        setPrivateField("mPairedDeviceListMap", null);
        DeviceData deviceData = mPhoneServiceManager.getDeviceDataforHfpEnabled(mDeviceAddress);
        Assert.assertNull(deviceData);
    }

    /**
     * @brief Testcase for notifyScreenOffStatus
     */
    @Test
    public void test_notifyScreenOffStatus() throws Exception {
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        mPhoneServiceManager.notifyScreenOffStatus(1);
    }

    /**
     * @brief Testcase to test method getConnectedList
     */
    @Test
    public void test_getConnectedList() throws Exception {
        List<DeviceData> result = mPhoneServiceManager.getConnectedList(1);
        Assert.assertNotNull(result);

    }

    /**
     * @brief Testcase to run notifySiriStatusToMedia
     */
    @Test
    public void test_notifySiriStatusToMedia() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("notifySiriStatusToMedia", String.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, "siriStatus", mDeviceAddress);
    }

    /**
     * @brief Testcase for method connectAudio
     */
    @Test
    public void test_connectAudio() throws Exception {
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        mPhoneServiceManager.connectAudio(mDeviceAddress);
    }

    /**
     * @brief Testcase for method clearActivePhoneId
     */
    @Test
    public void test_clearActivePhoneId() throws Exception {
        mPhoneServiceManager.clearActivePhoneId();
    }

    /**
     * @brief Testcase for method getActivePhoneId
     */
    @Test
    public void test_getActivePhoneId() throws Exception {
        mPhoneServiceManager.getActivePhoneId();
    }

    /**
     * @brief Testcase for method registerCallStatusCallbacks
     */
    @Test
    public void test_registerCallStatusCallbacks() throws Exception {
        INotifyCallStatus notifyCallStatus = Mockito.mock(INotifyCallStatus.class);
        mPhoneServiceManager.registerCallStatusCallbacks(notifyCallStatus);
    }

    /**
     * @brief Testcase for method registerCallStatusCallbacks with callBack null
     */
    @Test
    public void test_registerCallStatusCallbacks_withCallbacknull() throws Exception {
        mPhoneServiceManager.registerCallStatusCallbacks(null);
    }

    /**
     * @brief Testcase for method unregisterCallStatusCallbacks
     */
    @Test
    public void test_unregisterCallStatusCallbacks() throws Exception {
        INotifyCallStatus notifyCallStatus = Mockito.mock(INotifyCallStatus.class);
        mPhoneServiceManager.unregisterCallStatusCallbacks(notifyCallStatus);
    }

    /**
     * @brief Testcase for method unregisterCallStatusCallbacks with callBack null
     */
    @Test
    public void test_unregisterCallStatusCallbacks_withCallbacknull() throws Exception {
        mPhoneServiceManager.unregisterCallStatusCallbacks(null);
    }

    /**
     * @brief Testcase for method getDevicePhoneCallStatus
     */
    @Test
    public void test_getDevicePhoneCallStatus() throws Exception {
        mPhoneServiceManager.getDevicePhoneCallStatus();
    }
    /**
     * @brief Testcase for method setDevicePhoneCallStatusMap
     */
    @Test
    public void test_setDevicePhoneCallStatusMap() throws Exception {
        mPhoneCallStatusMap.put("AAA","BBB");
        mPhoneServiceManager.setDevicePhoneCallStatusMap(mPhoneCallStatusMap);
    }

    /**
     * @brief Testcase for method notifyPhoneCallStatus
     */
    @Test
    public void test_notifyPhoneCallStatus() throws Exception {
        mPhoneServiceManager.notifyPhoneCallStatus();
    }
    /**
     * @brief Testcase for method getActiveProjectionDeviceId
     */
    @Test
    public void test_getActiveProjectionDeviceId() throws Exception {
        Method method = mPhoneServiceManager.getClass()
                .getDeclaredMethod("getActiveProjectionDeviceId");
        method.setAccessible(true);
        method.invoke(mPhoneServiceManager);
    }
    /**
     * @brief Testcase for method updateCpCallStatusMap
     */
    @Test
    public void test_updateCpCallStatusMap() throws Exception {
        Method method = mPhoneServiceManager.getClass()
                .getDeclaredMethod("updateCpCallStatusMap", List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        mCallDataList.add(data);
        method.invoke(mPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief Testcase for method updateCpCallStatusMap
     */
    @Test
    public void test_updateCpCallStatusMap_() throws Exception {
        Method method = mPhoneServiceManager.getClass()
                .getDeclaredMethod("updateCpCallStatusMap", List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        mCallDataList.add(data);
        ConcurrentHashMap<String, Long> mCarPlayConnectionMap = mock(ConcurrentHashMap.class);
        setPrivateField("mCarPlayConnectionMap", mCarPlayConnectionMap);
        when(mCarPlayConnectionMap.size()).thenReturn(1);
        method.invoke(mPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief Testcase for method getCurrentCallsFromMap
     */
    @Test
    public void test_getCurrentCallsFromMap() throws Exception {
        mPhoneServiceManager.getCurrentCallsFromMap();
    }

    /**
     * @brief Testcase for method getCurrentCallsFromMap
     */
    @Test
    public void test_getCurrentCallsFromMap_() throws Exception {
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(connectedDeviceList.isEmpty()).thenReturn(false);
        when(mDeviceService.getConnectedDeviceList(0)).thenReturn(connectedDeviceList);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> list = mock(List.class);
        when(mCallStateManager.getCallDataListFromMap()).thenReturn(list);
        mPhoneServiceManager.getCurrentCallsFromMap();
    }

    /**
     * @brief Testcase for method getAudioStateOfPhone
     */
    @Test
    public void test_getAudioStateOfPhone() throws Exception {
        int result = mPhoneServiceManager.getAudioStateOfPhone(mDeviceAddress);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase for method unregisterVehicleCallbacks
     */
    @Test
    public void test_unregisterVehicleCallbacks() throws Exception {
        INotifyVehicle iNotifyVehicle = Mockito.mock(INotifyVehicle.class);
        mPhoneServiceManager.unregisterVehicleCallbacks(iNotifyVehicle);
    }

    /**
     * @brief Testcase for method registerVehicleCallbacks
     */
    @Test
    public void test_registerVehicleCallbacks() throws Exception {
        INotifyVehicle iNotifyVehicle = Mockito.mock(INotifyVehicle.class);
        setPrivateField("mVehicleCallbacks", mVehicleCallbacks);
        mPhoneServiceManager.registerVehicleCallbacks(iNotifyVehicle);
    }

    /**
     * @brief Testcase for method unregisterCallbacks
     */
    @Test
    public void test_unregisterCallbacks() throws Exception {
        INotifyHMI iNotifyHMI = Mockito.mock(INotifyHMI.class);
        setPrivateField("mCallbacks", mCallbacks);
        mPhoneServiceManager.unregisterCallbacks(iNotifyHMI);
    }

    /**
     * @brief Testcase for method registerCallbacks
     */
    @Test
    public void test_registerCallbacks() throws Exception {
        INotifyHMI iNotifyHMI = Mockito.mock(INotifyHMI.class);
        setPrivateField("mCallbacks", mCallbacks);
        mPhoneServiceManager.registerCallbacks(iNotifyHMI);
    }

    /**
     * @brief Testcase for method getDbDecryptionStatus
     */
    @Test
    public void test_getDbDecryptionStatus() throws Exception {
        mPhoneServiceManager.getDbDecryptionStatus();
    }

    /**
     * @brief Testcase for method getDbDecryptionStatus with ContactsManager null
     */
    @Test
    public void test_getDbDecryptionStatus_contactsManagerNull() throws Exception {
        setPrivateField("mContactsManager", null);
        mPhoneServiceManager.getDbDecryptionStatus();
    }

    /**
     * @brief Testcase for method onMarketTypeChanged
     */
    @Test
    public void test_onMarketTypeChanged() throws Exception {
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        mPhoneServiceManager.onMarketTypeChanged(1);
    }

    /**
     * @brief Testcase for method reSubscribeIsm
     */
    @Test
    public void test_reSubscribeIsm() throws Exception {
        mPhoneServiceManager.reSubscribeIsm();
    }

    /**
     * @brief Testcase for method reSubscribeIsm with InfotainmentStateManager null
     */
    @Test
    public void test_reSubscribeIsm_infotainmentStateManagerNull() throws Exception {
        setPrivateField("mInfotainmentStateManager", null);
        mPhoneServiceManager.reSubscribeIsm();
    }

    /**
     * @brief Testcase to run isDeviceDetailsRepeated
     */
    @Test
    public void test_isDeviceDetailsRepeated() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(mDeviceAddress);
        mIpcPreviousDeviceDataMap.put(mDeviceAddress, deviceData);
        ConcurrentHashMap<String, DeviceData> mIpcPreviousDeviceDataMap = new ConcurrentHashMap<>();
        setPrivateField("mIpcPreviousDeviceDataMap", mIpcPreviousDeviceDataMap);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("isDeviceDetailsRepeated", DeviceData.class);
        privateMethod.setAccessible(true);
        boolean result = (boolean) privateMethod.invoke(mPhoneServiceManager, mDeviceData);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Testcase to run isDeviceDetailsRepeated with no difference in battery level.
     */
    @Test
    public void test_isDeviceDetailsRepeated_batteryLevelSame() throws Exception {
        ConcurrentHashMap<String, DeviceData> mIpcPreviousDeviceDataMap = new ConcurrentHashMap<>();
        mIpcPreviousDeviceDataMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("mIpcPreviousDeviceDataMap", mIpcPreviousDeviceDataMap);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("isDeviceDetailsRepeated", DeviceData.class);
        privateMethod.setAccessible(true);
        boolean result = (boolean) privateMethod.invoke(mPhoneServiceManager, mDeviceData);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Testcase to run isDeviceDetailsRepeated with parameter null.
     */
    @Test
    public void test_isDeviceDetailsRepeated_parameterNull() throws Exception {
        mDeviceData = null;
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("isDeviceDetailsRepeated", DeviceData.class);
        privateMethod.setAccessible(true);
        boolean result = (boolean) privateMethod.invoke(mPhoneServiceManager, mDeviceData);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Testcase to run handleShowBrowsingOnCallPickup
     */
    @Test
    public void test_handleShowBrowsingOnCallPickup() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("handleShowBrowsingOnCallPickup", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase to run getProductEnabledStatus
     */
    @Test
    public void test_getProductEnabledStatus() throws Exception {
        mPhoneServiceManager.getProductEnabledStatus();
    }

    /**
     * @brief Testcase to run handleShowBrowsingOnCallPickup with IsPhoneBrowsingEnabled true
     */
    @Test
    public void test_handleShowBrowsingOnCallPickup_isPhoneBrowsingEnabledTrue() throws Exception {
        VCString vcString = new VCString();
        vcString.value = PhoneServiceConstants.VehicleModel.TORO_MCA;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        IpcPhoneServiceManager mIpcPhoneServiceManager = mock(IpcPhoneServiceManager.class);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        when(mIpcPhoneServiceManager.isPhoneBrowsingEnabled()).thenReturn(true);
        setPrivateField("mVehicleModel", "Tipo");
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("handleShowBrowsingOnCallPickup", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase to run handleShowBrowsingOnCallPickup with isPhoneBrowsingEnabled false
     */
    @Test
    public void test_handleShowBrowsingOnCallPickup_isPhoneBrowsingEnabledFalse() throws Exception {
        VCString vcString = new VCString();
        vcString.value = PhoneServiceConstants.VehicleModel.TORO_MCA;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        IpcPhoneServiceManager mIpcPhoneServiceManager = mock(IpcPhoneServiceManager.class);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        when(mIpcPhoneServiceManager.isPhoneBrowsingEnabled()).thenReturn(false);
        setPrivateField("mVehicleModel", "Tipo");
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("handleShowBrowsingOnCallPickup", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase to run handleShowBrowsingOnCallPickup with VoiceRecognitionStatus status
     * connected.
     */
    @Test
    public void test_handleShowBrowsingOnCallPickup_voiceRecognitionConnected() throws Exception {
        VCString vcString = new VCString();
        vcString.value = PhoneServiceConstants.VehicleModel.TORO_MCA;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        IpcPhoneServiceManager mIpcPhoneServiceManager = mock(IpcPhoneServiceManager.class);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        when(mIpcPhoneServiceManager.isPhoneBrowsingEnabled()).thenReturn(true);
        setPrivateField("mVehicleModel", "Tipo");
        setPrivateField("mVoiceRecognitionStatus", PhoneServiceConstants
                .VOICE_RECOGNITION_CONNECTED);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("handleShowBrowsingOnCallPickup", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase to run getSiriActiveStatus
     */
    @Test
    public void test_getSiriActiveStatus() throws Exception {
        setPrivateField("mActualSiriStatus", false);
        List<String> result = mPhoneServiceManager.getSiriActiveStatus();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run getSiriActiveStatus with ActualSiriStatus true
     */
    @Test
    public void test_getSiriActiveStatus_actualSiriStatusTrue() throws Exception {
        setPrivateField("mActualSiriStatus", true);
        List<String> result = mPhoneServiceManager.getSiriActiveStatus();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run notifyContactAccessDenied
     */
    @Test
    public void test_notifyContactAccessDenied() throws Exception {
        ContactsManager mContactsManager = mock(ContactsManager.class);
        setPrivateField("mContactsManager", mContactsManager);
        mPhoneServiceManager.notifyContactAccessDenied(mDeviceAddress);
    }

    /**
     * @brief Testcase to run setVrState
     */
    @Test
    public void test_setVrState() throws Exception {
        CanSignalCpuComManager mCanSignalCpucomManager = mock(CanSignalCpuComManager.class);
        setPrivateField("mCanSignalCpucomManager", mCanSignalCpucomManager);
        mPhoneServiceManager.setVrState(12);
    }

    /**
     * @brief Testcase to run updateAudioSourceIdForTomTomVR
     */
    @Test
    public void test_updateAudioSourceIdForTomTomVr() throws Exception {
        mPhoneServiceManager.updateAudioSourceIdForTomTomVr(0);
    }

    /**
     * @brief Testcase to run updateAudioSourceIdForAlexa
     */
    @Test
    public void test_updateAudioSourceIdForAlexa() throws Exception {
        mPhoneServiceManager.updateAudioSourceIdForAlexa(0);
    }

    /**
     * @brief Test case for isAlexaActive
     */
    @Test
    public void test_isAlexaActive() throws Exception {
        int action = EKeyAction.LONG_PRESS;
        int key = EKey.PHONE_ANSWER;
        int audioSourceIdForAlexaVr = 2;
        setPrivateField("mAudioSourceIdForAlexaVr" , audioSourceIdForAlexaVr);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("isAlexaActive", int.class, int.class);
        privateMethod.setAccessible(true);
        boolean result = (Boolean) privateMethod.invoke(mPhoneServiceManager, key, action);
        Assert.assertFalse(result);
    }

    /**
     * @brief Testcase to run notifyCallStateToVcpu
     */
    @Test
    public void test_notifyCallStateToVcpu() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setDeviceId(mDeviceAddress);
        callDataList.add(callData);
      //  setPrivateField("mCanSignalCpucomManager", mCanSignalCpuComManager);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod
                ("notifyCallStateToVcpu", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase to run setInitialCallVrState
     */
    @Test
    public void test_setInitialCallVrState() throws Exception {
        mPhoneServiceManager.setInitialCallVrState();
    }

    /**
     * @brief Testcase to run idOfConnectedDevice
     */
    @Test
    public void test_idOfConnectedDevice() throws Exception {

        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("idOfConnectedDevice", String.class);
        privateMethod.setAccessible(true);
        String result = (String) privateMethod.invoke(mPhoneServiceManager, mDeviceAddress);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run idOfConnectedDevice with PairedDeviceListMap null
     */
    @Test
    public void test_idOfConnectedDevice_pairedDeviceListMapNull() throws Exception {

        mPairedDeviceListMap = null;
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("idOfConnectedDevice", String.class);
        privateMethod.setAccessible(true);
        String result = (String) privateMethod.invoke(mPhoneServiceManager, mDeviceAddress);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run idOfConnectedDevice with deviceData null.
     */
    @Test
    public void test_idOfConnectedDevice_usbSerialNumbDifferent() throws Exception {

        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("idOfConnectedDevice", String.class);
        privateMethod.setAccessible(true);
        String result = (String) privateMethod.invoke(mPhoneServiceManager, "deviceAddress");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run idOfConnectedDevice with deviceData null and UsbSerialNumber equals deviceId.
     */
    @Test
    public void test_idOfConnectedDevice_deviceDataNull() throws Exception {

        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(mDeviceAddress);
        mDeviceData.setUsbSerialNumber("deviceAddress");
        mPairedDeviceListMap = new HashMap<>();
        mPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("idOfConnectedDevice", String.class);
        privateMethod.setAccessible(true);
        String result = (String) privateMethod.invoke(mPhoneServiceManager, "deviceAddress");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run onPhoneProjectionDeviceChanged
     */
    @Test
    public void test_onPhoneProjectionDeviceChanged() throws Exception {

        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("onPhoneProjectionDeviceChanged", DeviceData.class,
                        DeviceData.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Long> mAndroidAutoConnectionMap = new ConcurrentHashMap<>();
        setPrivateField("mAndroidAutoConnectionMap", mAndroidAutoConnectionMap);
        privateMethod.invoke(mPhoneServiceManager, mDeviceData, mDeviceData);
    }

    /**
     * @brief Testcase to run onPhoneProjectionDeviceStatusChanged
     */
    @Test
    public void test_onPhoneProjectionDeviceStatusChanged() throws Exception {

        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("onPhoneProjectionDeviceStatusChanged", DeviceData.class,
                        int.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Long> mAndroidAutoConnectionMap = new ConcurrentHashMap<>();
        setPrivateField("mAndroidAutoConnectionMap", mAndroidAutoConnectionMap);
        privateMethod.invoke(mPhoneServiceManager, mDeviceData,
                PhoneServiceConstants.PROJECTION_CONNECTED);
    }

    /**
     * @brief Testcase to run getActiveProjectionProfile
     */
    @Test
    public void test_getActiveProjectionProfile() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("getActiveProjectionProfile");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run getActiveProjectionProfile with mDeviceService null.
     */
    @Test
    public void test_getActiveProjectionProfile_withDeviceServicenull() throws Exception {
        setPrivateField("mDeviceService", null);
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("getActiveProjectionProfile");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run populateAndroidAutoList
     */
    @Test
    public void test_populateAndroidAutoList() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        ConcurrentHashMap<String, Long> mAndroidAutoConnectionMap = mock(ConcurrentHashMap.class);
        DeviceData deviceData = new DeviceData();
        setPrivateField("mDeviceService", mDeviceService);
        setPrivateField("mAndroidAutoConnectionMap", mAndroidAutoConnectionMap);
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("populateAndroidAutoList");
        privateMethod.setAccessible(true);
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        connectedDeviceList.add(deviceData);
        when(mAndroidAutoConnectionMap.isEmpty()).thenReturn(false);
        when(mDeviceService.getConnectedDeviceList(4)).thenReturn(connectedDeviceList);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run isAndroidAutoProjectionActive
     */
    @Test
    public void test_isAndroidAutoProjectionActive() throws Exception {
        ConcurrentHashMap<String, Long> androidAutoConnectionMap = new ConcurrentHashMap<>();
        androidAutoConnectionMap.put("Device1", (long) 1222);
        setPrivateField("mAndroidAutoConnectionMap", androidAutoConnectionMap);
        Boolean result = mPhoneServiceManager.isAndroidAutoProjectionActive();
        assertEquals(true, result);
    }

    /**
     * @brief Testcase to run isAndroidAutoProjectionActive with AndroidAutoConnectionMap null
     */
    @Test
    public void test_isAndroidAutoProjectionActive_androidAutoConnectionMapNull() throws Exception {
        setPrivateField("mAndroidAutoConnectionMap", null);
       mPhoneServiceManager.isAndroidAutoProjectionActive();
    }

    /**
     * @brief Testcase to run isCarLifeProjectionActive
     */
    @Test
    public void test_isCarLifeProjectionActive() throws Exception {
        mPhoneServiceManager.isCarLifeProjectionActive();
    }

    /**
     * @brief Testcase to run isCarPlayProjectionActive with CarPlayConnectionMap null
     */
    @Test
    public void test_isCarPlayProjectionActive_carPlayConnectionMapNull() throws Exception {
        //setPrivateField("mCarPlayConnectionMap", null);
        mPhoneServiceManager.isCarPlayProjectionActive();
    }

    /**
     * @brief Testcase to run isCarPlayProjectionActive
     */
    @Test
    public void test_isCarPlayProjectionActive() throws Exception {
        ConcurrentHashMap<String, Long> carPlayConnectionMap = new ConcurrentHashMap<>();
        carPlayConnectionMap.put("Device1", (long) 1222);
        setPrivateField("mCarPlayConnectionMap", carPlayConnectionMap);
        Boolean result = mPhoneServiceManager.isCarPlayProjectionActive();
        assertEquals(true, result);
    }

    /**
     * @brief Testcase to run projectionConnectionStatus
     */
    @Test
    public void test_projectionConnectionStatus() throws Exception {

        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("projectionConnectionStatus", int.class, String.class,
                        int.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Long> androidAutoConnectionMap = new ConcurrentHashMap<>();
        setPrivateField("mAndroidAutoConnectionMap", androidAutoConnectionMap);
        privateMethod.invoke(mPhoneServiceManager, PhoneServiceConstants
                .ProfileType.KEY_ANDROID_AUTO_PROFILE, mDeviceAddress, PhoneServiceConstants.PROJECTION_CONNECTED);
    }

    /**
     * @brief Testcase to run projectionConnectionStatus profile type KEY_CAR_PLAY_PROFILE
     */
    @Test
    public void test_projectionConnectionStatus_profileTypeKeyCarPlay() throws Exception {

        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("projectionConnectionStatus", int.class, String.class,
                        int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, PhoneServiceConstants
                .ProfileType.KEY_CAR_PLAY_PROFILE, mDeviceAddress, PhoneServiceConstants
                .PROJECTION_CONNECTED);
    }

    /**
     * @brief Testcase to run projectionConnectionStatus profile type KEY_CAR_LIFE_PROFILE
     */
    @Test
    public void test_projectionConnectionStatus_profileTypeKeyCarLife() throws Exception {

        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("projectionConnectionStatus", int.class, String.class,
                        int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, PhoneServiceConstants.ProfileType
                .KEY_CAR_LIFE_PROFILE, mDeviceAddress, PhoneServiceConstants
                .PROJECTION_CONNECTED);
    }

    /**
     * @brief Testcase to run projectionConnectionStatus with profile type KEY_ANDROID_AUTO_PROFILE
     * and status PROJECTION_NOT_CONNECTED
     */
    @Test
    public void test_projectionConnectionStatus_androidAutoNotConnected() throws Exception {

        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("projectionConnectionStatus", int.class, String.class,
                        int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, PhoneServiceConstants
                .ProfileType.KEY_ANDROID_AUTO_PROFILE, mDeviceAddress, PhoneServiceConstants
                .PROJECTION_NOT_CONNECTED);
    }

    /**
     * @brief Testcase to run projectionConnectionStatus with profile type KEY_CAR_PLAY_PROFILE
     * and status PROJECTION_NOT_CONNECTED
     */
    @Test
    public void test_projectionConnectionStatus_carPlayNotConnected() throws Exception {

        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("projectionConnectionStatus", int.class, String.class,
                        int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, PhoneServiceConstants
                .ProfileType.KEY_CAR_PLAY_PROFILE, mDeviceAddress, PhoneServiceConstants
                .PROJECTION_NOT_CONNECTED);
    }

    /**
     * @brief Testcase to run projectionConnectionStatus with profile type KEY_CAR_LIFE_PROFILE
     * and status PROJECTION_NOT_CONNECTED
     */
    @Test
    public void test_projectionConnectionStatus_carLifeNotConnected() throws Exception {

        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("projectionConnectionStatus", int.class, String.class,
                        int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, PhoneServiceConstants
                .ProfileType.KEY_CAR_LIFE_PROFILE, mDeviceAddress, PhoneServiceConstants
                .PROJECTION_NOT_CONNECTED);
    }

    /**
     * @brief Testcase to run getLastDisconnectedDeviceId
     */
    @Test
    public void test_getLastDisconnectedDeviceId() throws Exception {
        int result = mPhoneServiceManager.getLastDisconnectedDeviceId();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase to run checkVehicleSupportToNotifyIpc
     */
    @Test
    public void test_checkVehicleSupportToNotifyIpc() throws Exception {
        for (int i = 100; i <= 125; i++) {
            mPhoneServiceManager.checkVehicleSupportToNotifyIpc(i);
        }
    }

    /**
     * @brief Testcase to run getSosStatus with ecallProxy not null.
     */
    @Test
    public void test_getSosStatus_ecallProxyNotNull() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        Field field = PhoneServiceManager.class.getDeclaredField("mVehicleConfigReaderService");
        field.setAccessible(true);
        field.set(mPhoneServiceManager, iBinder);
        //setPrivateField("mVehicleConfigReaderService", iBinder);
        setPrivateField("mEcallProxy", 12);
        int result = mPhoneServiceManager.getSosStatus();
        Assert.assertEquals(12, result);
    }

    /**
     * @brief Testcase to run getSosStatus with VehicleConfigManager instance null.
     */
    @Test
    public void test_getSosStatus_vehicleConfigInstanceNull() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        setPrivateField("mVehicleConfigReaderService", iBinder);
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        int result = mPhoneServiceManager.getSosStatus();
        Assert.assertEquals(12, result);
    }

    /**
     * @brief Testcase to run notifyCallStateToDmm
     */
    @Test
    public void test_notifyCallStateToDmm() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        mPhoneServiceManager.notifyCallStateToDmm(true);
    }

    /**
     * @brief Testcase to run formatPhoneNumber
     */
    @Test
    public void test_formatPhoneNumber() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("formatPhoneNumber", String.class);
        privateMethod.setAccessible(true);
        String result = (String) privateMethod.invoke(mPhoneServiceManager, "7745658555");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run formatPhoneNumber with number < 8
     */
    @Test
    public void test_formatPhoneNumber_withNumber() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("formatPhoneNumber", String.class);
        privateMethod.setAccessible(true);
        String result = (String) privateMethod.invoke(mPhoneServiceManager, "7");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run formatPhoneNumber with parameter null
     */
    @Test
    public void test_formatPhoneNumber_withParameterNull() throws Exception {
        String phoneNumber = null;
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("formatPhoneNumber", String.class);
        privateMethod.setAccessible(true);
        String result = (String) privateMethod.invoke(mPhoneServiceManager, phoneNumber);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run clearFakeCallStatus
     */
    @Test
    public void test_clearFakeCallStatus() throws Exception {
        Call call = mock(Call.class);
        Call.Details value = mock(Call.Details.class);
        PhoneAccountHandle handle = mock(PhoneAccountHandle.class);
        when(call.getDetails()).thenReturn(value);
        when(call.getDetails().getAccountHandle()).thenReturn(handle);
        when(call.getDetails().getAccountHandle().getId()).thenReturn("AAA");
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        mPhoneServiceManager.clearFakeCallStatus(call);
    }

    /**
     * @brief Testcase to run clearFakeCallStatus with call details null.
     */
    @Test
    public void test_clearFakeCallStatus_withCallDetailsnull() throws Exception {
        Call call = mock(Call.class);
        when(call.getDetails()).thenReturn(null);
        mPhoneServiceManager.clearFakeCallStatus(call);
    }

    /**
     * @brief Testcase to run broadCastVrStatus
     */
    @Test
    public void test_broadCastVrStatus() throws Exception {
        Call call = mock(Call.class);
        Call.Details value = mock(Call.Details.class);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        PhoneAccountHandle handle = mock(PhoneAccountHandle.class);
        when(call.getState()).thenReturn(1);
        when(call.getDetails()).thenReturn(value);
        when(call.getDetails().getAccountHandle()).thenReturn(handle);
        when(call.getDetails().getAccountHandle().getId()).thenReturn("AAA");
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        for (int i = 0; i< 15; i+=7) {
            when(mCallStateManager.getCallStatusForCallData(1)).thenReturn(i);
            mPhoneServiceManager.broadCastVrStatus(call);
        }
    }

    /**
     * @brief Testcase to run broadCastVrStatus with call details null.
     */
    @Test
    public void test_broadCastVrStatus_withCallDetailsnull() throws Exception {
        Call call = Mockito.mock(Call.class);
        when(call.getDetails()).thenReturn(null);
        mPhoneServiceManager.broadCastVrStatus(call);
    }

    /**
     * @brief Testcase to run broadCastVrStatus with parameter Null
     */
    @Test
    public void test_broadCastVrStatus_parameterNull() throws Exception {
        mPhoneServiceManager.broadCastVrStatus(null);
    }

    /**
     * @brief Testcase to run getOwnPhoneNumber
     */
    @Test
    public void test_getOwnPhoneNumber() throws Exception {
        Call call = Mockito.mock(Call.class);
        Call.Details value = mock(Call.Details.class);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        PhoneAccountHandle handle = mock(PhoneAccountHandle.class);
        when(call.getDetails()).thenReturn(value);
        when(call.getDetails().getAccountHandle()).thenReturn(handle);
        when(call.getDetails().getAccountHandle().getId()).thenReturn("AAA");
        when(mCallStateManager.getNumberFromCallObject(call)).thenReturn("123456");
        ConcurrentHashMap<String, String> mHashMapNumber = mock(ConcurrentHashMap.class);
        when(mHashMapNumber.get("AAA")).thenReturn("123456");
        mPhoneServiceManager.getOwnPhoneNumber(call);
    }

    /**
     * @brief Testcase to run getOwnPhoneNumber with call details null.
     */
    @Test
    public void test_getOwnPhoneNumber_withCallDetailsnull() throws Exception {
        Call call = Mockito.mock(Call.class);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        when(call.getDetails()).thenReturn(null);
        ConcurrentHashMap<String, String> mHashMapNumber = mock(ConcurrentHashMap.class);
        when(mHashMapNumber.get("")).thenReturn("");
        mPhoneServiceManager.getOwnPhoneNumber(call);
    }

    /**
     * @brief Testcase to run getOwnPhoneNumber with parameter null.
     */
    @Test
    public void test_getOwnPhoneNumber_parameterNull() throws Exception {
        Call call = null;
        mPhoneServiceManager.getOwnPhoneNumber(call);
    }

    /**
     * @brief Testcase to run onAppStopStatus
     */
    @Test
    public void test_onAppStopStatus() throws Exception {
        mPhoneServiceManager.onAppStopStatus(true);
    }

    /**
     * @brief Testcase to run createExplicitIntent
     */
    @Test
    public void test_createExplicitIntent() throws Exception {
        PackageManager pm = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(pm);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "createExplicitIntent");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run isConnectedPhoneIdRequired
     */
    @Test
    public void test_isConnectedPhoneIdRequired() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "isConnectedPhoneIdRequired");
        privateMethd.setAccessible(true);
        boolean result = (boolean) privateMethd.invoke(mPhoneServiceManager);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase to run getCarPlayActiveStatus
     */
    @Test
    public void test_getCarPlayActiveStatus() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getCarPlayActiveStatus");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run notifyIpcDownloadedFavoriteDetails
     */
    @Test
    public void test_notifyIpcDownloadedFavoriteDetails() throws Exception {
        setPrivateField("mVehicleModel", "Tipo");
        List<FavoriteContactData> favList = new ArrayList<>();
        FavoriteContactData favItem = mock(FavoriteContactData.class);
        favList.add(favItem);
        FavoriteContactManager mFavoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        when(mFavoriteContactManager.getFavoriteContacts(mDeviceAddress, "123456")).thenReturn(favList);
        mPhoneServiceManager.notifyIpcDownloadedFavoriteDetails(mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyIpcDownloadedFavoriteDetails with mIpcPhoneServiceManager null.
     */
    @Test
    public void test_notifyIpcDownloadedFavoriteDetails_withIpcPhoneServiceManagernull() throws Exception {
        setPrivateField("mVehicleModel", "Tipo");
        List<FavoriteContactData> favList = new ArrayList<>();
        FavoriteContactData favItem = mock(FavoriteContactData.class);
        favList.add(favItem);
        FavoriteContactManager mFavoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        setPrivateField("mIpcPhoneServiceManager", null);
        when(mFavoriteContactManager.getFavoriteContacts(mDeviceAddress, "123456")).thenReturn(favList);
        mPhoneServiceManager.notifyIpcDownloadedFavoriteDetails(mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyIpcDownloadedFavoriteDetails with favList size > 10
     */
    @Test
    public void test_notifyIpcDownloadedFavoriteDetails_withFavListSize() throws Exception {
        setPrivateField("mVehicleModel", "Tipo");
        List<FavoriteContactData> favList = mock(List.class);
        FavoriteContactData favItem = mock(FavoriteContactData.class);
        favList.add(favItem);
        when(favList.size()).thenReturn(11);
        FavoriteContactManager mFavoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        when(mFavoriteContactManager.getFavoriteContacts(mDeviceAddress, "123456")).thenReturn(favList);
        mPhoneServiceManager.notifyIpcDownloadedFavoriteDetails(mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyIpcDownloadedFavoriteDetails with favList null.
     */
    @Test
    public void test_notifyIpcDownloadedFavoriteDetails_withFavListnull() throws Exception {
        setPrivateField("mVehicleModel", "Tipo");
        FavoriteContactManager mFavoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        when(mFavoriteContactManager.getFavoriteContacts(mDeviceAddress, "123456")).thenReturn(null);
        mPhoneServiceManager.notifyIpcDownloadedFavoriteDetails(mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyIpcDownloadedFavoriteDetails with favList null and ipcmngr null.
     */
    @Test
    public void test_notifyIpcDownloadedFavoriteDetails_withFavListIpcmngrnull() throws Exception {
        setPrivateField("mVehicleModel", "Tipo");
        FavoriteContactManager mFavoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        setPrivateField("mIpcPhoneServiceManager", null);
        when(mFavoriteContactManager.getFavoriteContacts(mDeviceAddress, "123456")).thenReturn(null);
        mPhoneServiceManager.notifyIpcDownloadedFavoriteDetails(mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyIpcDownloadedFavoriteDetails with mVehicleModel other.
     */
    @Test
    public void test_notifyIpcDownloadedFavoriteDetails_withOtherVehicleModel() throws Exception {
        setPrivateField("mVehicleModel", "AA");
        mPhoneServiceManager.notifyIpcDownloadedFavoriteDetails(mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyDisplayInfo
     */
    @Test
    public void test_notifyDisplayInfo() throws Exception {
        setPrivateField("mVehicleModel", "Tipo");
        DisplayInformation displayInformation = mock(DisplayInformation.class);
        when(displayInformation.getList()).thenReturn(2);
        mPhoneServiceManager.notifyDisplayInfo(displayInformation);
    }

    /**
     * @brief Testcase to run notifyDisplayInfo with displayInformation list 4
     */
    @Test
    public void test_notifyDisplayInfo_withDisplayInformation() throws Exception {
        setPrivateField("mVehicleModel", "Tipo");
        DisplayInformation displayInformation = mock(DisplayInformation.class);
        when(displayInformation.getList()).thenReturn(4);
        mPhoneServiceManager.notifyDisplayInfo(displayInformation);
    }

    /**
     * @brief Testcase to run notifyDisplayInfo with displayInformation list other
     */
    @Test
    public void test_notifyDisplayInfo_withDisplayInformationOther() throws Exception {
        setPrivateField("mVehicleModel", "Tipo");
        DisplayInformation displayInformation = mock(DisplayInformation.class);
        when(displayInformation.getList()).thenReturn(3);
        mPhoneServiceManager.notifyDisplayInfo(displayInformation);
    }

    /**
     * @brief Testcase to run notifyDisplayInfo with mVehicleModel other.
     */
    @Test
    public void test_notifyDisplayInfo_withOtherVehicleModel() throws Exception {
        setPrivateField("mVehicleModel", "AA");
        DisplayInformation displayInformation = mock(DisplayInformation.class);
        mPhoneServiceManager.notifyDisplayInfo(displayInformation);
    }

    /**
     * @brief Testcase to run bindDeviceService
     */
    @Test
    public void test_bindDeviceService() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "bindDeviceService");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run startVoiceRecognition
     */
    @Test
    public void test_startVoiceRecognition() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "startVoiceRecognition");
        privateMethd.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        when(mCallStateManager.activeCallAvailableCount()).thenReturn((long) -1);
        when(mDeviceService.getActivePhone()).thenReturn("AAA");
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run startVoiceRecognition with bluetoothDevice not null.
     */
    @Test
    public void test_startVoiceRecognition_withBluetoothDevice() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "startVoiceRecognition");
        privateMethd.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        when(mCallStateManager.activeCallAvailableCount()).thenReturn((long) -1);
        when(mDeviceService.getActivePhone()).thenReturn("AAA");
        BluetoothAdapter bluetoothAdapter = mock(BluetoothAdapter.class);
        when(BluetoothAdapter.getDefaultAdapter()).thenReturn(bluetoothAdapter);
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(bluetoothAdapter.getRemoteDevice("AAA")).thenReturn(device);
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run startVoiceRecognition
     */
    @Test
    public void test_startVoiceRecognition_withDeviceIdnull() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "startVoiceRecognition");
        privateMethd.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        when(mCallStateManager.activeCallAvailableCount()).thenReturn((long) -1);
        setPrivateField("mDeviceService", null);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run getSiriStatus
     */
    @Test
    public void test_getSiriStatus() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getSiriStatus", String.class);
        privateMethd.setAccessible(true);
        int result = (int) privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run getSiriStatus with deviceData null.
     */
    @Test
    public void test_getSiriStatus_withDeviceDatanull() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getSiriStatus", String.class);
        privateMethd.setAccessible(true);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        when(mPairedDeviceListMap.get(mDeviceAddress)).thenReturn(null);
        int result = (int) privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run getSiriStatus with mPairedDeviceListMap null.
     */
    @Test
    public void test_getSiriStatus_withPairedDeviceListMapnull() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getSiriStatus", String.class);
        privateMethd.setAccessible(true);
        setPrivateField("mPairedDeviceListMap", null);
        int result = (int) privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run getDeviceId
     */
    @Test
    public void test_getDeviceId() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getDeviceId");
        privateMethd.setAccessible(true);
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getActivePhone()).thenReturn("AAA");
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run getDeviceId with mDeviceService null.
     */
    @Test
    public void test_getDeviceId_withDeviceServicenull() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getDeviceId");
        privateMethd.setAccessible(true);
        setPrivateField("mDeviceService", null);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run sendBroadcastAsUserTomTom
     */
    @Test
    public void test_sendBroadcastAsUserTomTom() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendBroadcastAsUserTomTom", int.class, boolean.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager,
                PhoneServiceConstants.SIRI_STATUS_TRUE, true);
    }

    /**
     * @brief Testcase to run sendBroadcastAsUserTomTom with siriStatus 2
     */
    @Test
    public void test_sendBroadcastAsUserTomTom_withSiriStatus() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendBroadcastAsUserTomTom", int.class, boolean.class);
        privateMethd.setAccessible(true);
        setPrivateField("mContext", mContext);
        setPrivateField("mCarPlayConnectionMap", null);
        privateMethd.invoke(mPhoneServiceManager,
                2, false);
    }

    /**
     * @brief Testcase to run sendBroadcastToShowPU0540Popup
     */
    @Test
    public void test_sendBroadcastToShowPU0540Popup() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendBroadcastToShowPU0540Popup");
        privateMethd.setAccessible(true);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run checkTowingEnabledStatus
     */
    @Test
    public void test_checkTowingEnabledStatus() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "checkTowingEnabledStatus");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run checkTowingEnabledStatus with mEmergencyNumbers not null.
     */
    @Test
    public void test_checkTowingEnabledStatus_withEmergencyNumbers() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "checkTowingEnabledStatus");
        privateMethd.setAccessible(true);
        setPrivateField("mEmergencyNumbers", mEmergencyNumbers);
        when(mEmergencyNumbers.get(PhoneServiceConstants
                .TOWING_NUMBER_INDEX)).thenReturn("AAA");
        when(mEmergencyNumbers.get(PhoneServiceConstants.TOWING_NUMBER_INDEX)).thenReturn("");
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run setCallTabShowStatus
     */
    @Test
    public void test_setCallTabShowStatus() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "setCallTabShowStatus", int.class, Bundle.class);
        privateMethd.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        privateMethd.invoke(mPhoneServiceManager, 36, bundle);
    }

    /**
     * @brief Testcase to run launchPhoneActivity
     */
    @Test
    public void test_launchPhoneActivity() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "launchPhoneActivity");
        privateMethd.setAccessible(true);
        setPrivateField("mContext", mContext);
        PackageManager value = mock(PackageManager.class);
        Context context = mock(Context.class);
        when(mContext.getPackageManager()).thenReturn(value);
        when(mContext.getApplicationContext()).thenReturn(context);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run launchPhoneActivity with last package not Phone.
     */
    @Test
    public void test_launchPhoneActivity_withLastPackageNotPhone() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "launchPhoneActivity");
        privateMethd.setAccessible(true);
        setPrivateField("mContext", mContext);
        PackageManager value = mock(PackageManager.class);
        Context context = mock(Context.class);
        when(mContext.getPackageManager()).thenReturn(value);
        when(mContext.getApplicationContext()).thenReturn(context);
        setPrivateField("mLastActivePackageName", "AAA");
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run setVehicleConfigReaderService
     */
    @Test
    public void test_setVehicleConfigReaderService() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        mPhoneServiceManager.setVehicleConfigReaderService(iBinder);
    }

    /**
     * @brief Testcase to run isAnyProjectionActive
     */
    @Test
    public void test_isAnyProjectionActive() throws Exception {
        mPhoneServiceManager.isAnyProjectionActive();
    }

    /**
     * @brief Testcase to run populateCarlifeList
     */
    @Test
    public void test_populateCarlifeList() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "populateCarlifeList");
        privateMethd.setAccessible(true);
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        ConcurrentHashMap<String, Long> mCarLifeConnectionMap = mock(ConcurrentHashMap.class);
        DeviceData deviceData = new DeviceData();
        setPrivateField("mDeviceService", mDeviceService);
        setPrivateField("mCarLifeConnectionMap", mCarLifeConnectionMap);
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        connectedDeviceList.add(deviceData);
        when(mCarLifeConnectionMap.isEmpty()).thenReturn(false);
        when(mDeviceService.getConnectedDeviceList(6)).thenReturn(connectedDeviceList);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run broadcastRemoveShortcutsOnDeviceDeletion
     */
    @Test
    public void test_broadcastRemoveShortcutsOnDeviceDeletion() throws Exception {
        ArrayList<String> shortcutIds = new ArrayList<>();
        shortcutIds.add("RecentsId");
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "broadcastRemoveShortcutsOnDeviceDeletion", ArrayList.class);
        privateMethd.setAccessible(true);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethd.invoke(mPhoneServiceManager, shortcutIds);
    }

    /**
     * @brief Testcase to run notifyConnectAudio
     */
    @Test
    public void test_notifyConnectAudio() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyConnectAudio", String.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyConnectAudio with mDeviceService null
     */
    @Test
    public void test_notifyConnectAudio_deviceServiceNull() throws Exception {
        setPrivateField("mDeviceService", null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyConnectAudio", String.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyDisconnectAudio
     */
    @Test
    public void test_notifyDisconnectAudio() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyDisconnectAudio", String.class);
        privateMethd.setAccessible(true);
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyDisconnectAudio with mDeviceService null
     */
    @Test
    public void test_notifyDisconnectAudio_deviceServiceNull() throws Exception {
        setPrivateField("mDeviceService", null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyDisconnectAudio", String.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run clearUserConnectedDevices
     */
    @Test
    public void test_clearUserConnectedDevices() throws Exception {
        setPrivateField("mUserSelectedDevices", mUserSelectedDevices);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "clearUserConnectedDevices");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run clearUserConnectedDevices with UserSelectedDevices null
     */
    @Test
    public void test_clearUserConnectedDevices_userSelectedDevicesNull() throws Exception {
        setPrivateField("mUserSelectedDevices", null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "clearUserConnectedDevices");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run notifySetUserConnectedDevices
     */
    @Test
    public void test_notifySetUserConnectedDevices() throws Exception {
        CopyOnWriteArrayList<String> userSelectedDevices = new CopyOnWriteArrayList<>();
        userSelectedDevices.add(mDeviceAddress);
        setPrivateField("mUserSelectedDevices", userSelectedDevices);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifySetUserConnectedDevices", String.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifySetUserConnectedDevices with UserSelectedDevices null
     */
    @Test
    public void test_notifySetUserConnectedDevices_userSelectedDevicesNull() throws Exception {
        setPrivateField("mUserSelectedDevices", null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifySetUserConnectedDevices", String.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyDeleteRecentData
     */
    @Test
    public void test_notifyDeleteRecentData() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyDeleteRecentData", String.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyDeleteContactData
     */
    @Test
    public void test_notifyDeleteContactData() throws Exception {
       // setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyDeleteContactData", String.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyRequestSearch
     */
    @Test
    public void test_notifyRequestSearch() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyRequestSearch", String.class, String.class, int.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress, "search text", 1);
    }

    /**
     * @brief Testcase to run notifyResetEmergencyNumber with emergencyNumbers list null.
     */
    @Test
    public void test_notifyResetEmergencyNumber_emergencyNumbersNull() throws Exception {
        setPrivateField("mEmergencyNumbers", null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyResetEmergencyNumber", int.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, PhoneConstants.TOWING_NUMBER_INDEX);
    }

    /**
     * @brief Testcase to run notifySetEmergencyNumber
     */
    @Test
    public void test_notifySetEmergencyNumber() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifySetEmergencyNumber", int.class, String.class);
        privateMethd.setAccessible(true);
        setPrivateField("mEmergencyNumbers", mEmergencyNumbers);
        privateMethd.invoke(mPhoneServiceManager, PhoneConstants.EMERGENCY_NUMBER_INDEX,
                "9985484628");
    }

    /**
     * @brief Testcase to run notifySetEmergencyNumber with type TOWING_NUMBER_INDEX.
     */
    @Test
    public void test_notifySetEmergencyNumber_typeTowingNumberIndex() throws Exception {
        //setPrivateField("mPersonalAccountManager", mPersonalAccountManager);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifySetEmergencyNumber", int.class, String.class);
        privateMethd.setAccessible(true);
        setPrivateField("mEmergencyNumbers", mEmergencyNumbers);
        privateMethd.invoke(mPhoneServiceManager, PhoneConstants.TOWING_NUMBER_INDEX, "9985484628");
    }

    /**
     * @brief Testcase to run notifySetEmergencyNumber with emergencyNumbers null.
     */
    @Test
    public void test_notifySetEmergencyNumber_emergencyNumbersNull() throws Exception {
        setPrivateField("mEmergencyNumbers", null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifySetEmergencyNumber", int.class, String.class);
        privateMethd.setAccessible(true);
        setPrivateField("mEmergencyNumbers", mEmergencyNumbers);
        privateMethd.invoke(mPhoneServiceManager, PhoneConstants.TOWING_NUMBER_INDEX, "9985484628");
    }

    /**
     * @brief Testcase to run notifyVehicleBroadcasts
     */
    @Test
    public void test_notifyVehicleBroadcasts() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyVehicleBroadcasts", int.class);
        privateMethd.setAccessible(true);
        RemoteCallbackList<INotifyVehicle> mVehicleCallbacks = mock(RemoteCallbackList.class);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        setPrivateField("mVehicleCallbacks", mVehicleCallbacks);
        when(mVehicleCallbacks.beginBroadcast()).thenReturn(1);
        when(mCallStateManager.threeWayCallAvailability()).thenReturn(true);
        INotifyVehicle value = mock(INotifyVehicle.class);
        when(mVehicleCallbacks.getBroadcastItem(0)).thenReturn(value);
        privateMethd.invoke(mPhoneServiceManager, 19);
    }

    /**
     * @brief Testcase to run notifyVehicleBroadcasts with other notification type.
     */
    @Test
    public void test_notifyVehicleBroadcasts_withOtherType() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyVehicleBroadcasts", int.class);
        privateMethd.setAccessible(true);
        RemoteCallbackList<INotifyVehicle> mVehicleCallbacks = mock(RemoteCallbackList.class);
        setPrivateField("mVehicleCallbacks", mVehicleCallbacks);
        when(mVehicleCallbacks.beginBroadcast()).thenReturn(3);
        privateMethd.invoke(mPhoneServiceManager, 9);
    }

    /**
     * @brief Testcase to run sendRingtoneMuteStatusToHmi.
     */
    @Test
    public void test_sendRingtoneMuteStatusToHmi() throws Exception {
        PackageManager pm = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(pm);
        Bundle bundle = mock(Bundle.class);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendRingtoneMuteStatusToHmi", Bundle.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, bundle);
    }

    /**
     * @brief Testcase to run refreshCalllistAndNotifyToHmi
     */
    @Test
    public void test_refreshCalllistAndNotifyToHmi() throws Exception {
        setPrivateField("mContext", null);
        Bundle bundle = mock(Bundle.class);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "refreshCalllistAndNotifyToHmi", String.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
    }


    /**
     * @brief Testcase to run getEmergencyNumbersForCountryCode.
     */
    @Test
    public void test_getEmergencyNumbersForCountryCode() throws Exception {
        //setPrivateField("mPersonalAccountManager", mPersonalAccountManager);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getEmergencyNumbersForCountryCode", int.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, 14);
    }

    /**
     * @brief Testcase to run getEmergencyNumbersForCountryCode with emergencyNumbers not null.
     */
    @Test
    public void test_getEmergencyNumbersForCountryCode_emergencyNumbersNotNull() throws Exception {
        List<String> emergencyNumbers = new ArrayList<>();
        emergencyNumbers.add("4346");
       // setPrivateField("mPersonalAccountManager", mPersonalAccountManager);
      //  when(mPersonalAccountManager.getEmergencyNumbers()).thenReturn(emergencyNumbers);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getEmergencyNumbersForCountryCode", int.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, 14);
    }

    /**
     * @brief Testcase to run setCallStatusToExternalInputKey
     */
    @Test
    public void test_setCallStatusToExternalInputKey() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(2);
        callDataList.add(callData);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "setCallStatusToExternalInputKey", List.class);
        privateMethd.setAccessible(true);
        BluetoothHeadsetManager bluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", bluetoothHeadsetManager);
        setPrivateField("mVehicleModel", "G.Cherokee");
        when(bluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        privateMethd.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase to run setCallStatusToExternalInputKey with vrStatus false.
     */
    @Test
    public void test_setCallStatusToExternalInputKey_withVrStatusFalse() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "setCallStatusToExternalInputKey", List.class);
        privateMethd.setAccessible(true);
        BluetoothHeadsetManager bluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", bluetoothHeadsetManager);
        when(bluetoothHeadsetManager.getVrStatus()).thenReturn(false);
        setPrivateField("mVehicleModel", "598");
        privateMethd.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase to run setCallStatusToExternalInputKey with incoming call.
     */
    @Test
    public void test_setCallStatusToExternalInputKey_withIncomingCall() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(4);
        callDataList.add(callData);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "setCallStatusToExternalInputKey", List.class);
        privateMethd.setAccessible(true);
        BluetoothHeadsetManager bluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", bluetoothHeadsetManager);
        setPrivateField("mVehicleModel", "G.Cherokee");
        when(bluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        privateMethd.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase to run setCallStatusToExternalInputKey with incoming call and DUV model.
     */
    @Test
    public void test_setCallStatusToExternalInputKey_withIncomingCallDuv() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(4);
        callDataList.add(callData);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "setCallStatusToExternalInputKey", List.class);
        privateMethd.setAccessible(true);
        BluetoothHeadsetManager bluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", bluetoothHeadsetManager);
        setPrivateField("mVehicleModel", "598");
        when(bluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        privateMethd.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase to run setCallStatusToExternalInputKey with DUV model.
     */
    @Test
    public void test_setCallStatusToExternalInputKey_withDuv() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(2);
        callDataList.add(callData);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "setCallStatusToExternalInputKey", List.class);
        privateMethd.setAccessible(true);
        BluetoothHeadsetManager bluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", bluetoothHeadsetManager);
        setPrivateField("mVehicleModel", "598");
        when(bluetoothHeadsetManager.getVrStatus()).thenReturn(true);
        privateMethd.invoke(mPhoneServiceManager, callDataList);
    }

    /**
     * @brief Testcase for test notifyBondBondedToHmi method
     */
    @Test
    public void test_notifyBondBondedToHmi() throws Exception {
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyBondBondedToHmi", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceAddress);
    }

    /**
     * @brief Testcase for test notifyHeadUnitName method
     */
    @Test
    public void test_notifyHeadUnitName() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyHeadUnitName", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, "AAA");
    }

    /**
     * @brief Testcase for test notifyMenuBarHighlight method
     */
    @Test
    public void test_notifyMenuBarHighlight() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyMenuBarHighlight", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, "AAA");
    }

    /**
     * @brief Testcase for test notifyGlobalDndUponPerDeviceChange method
     */
    @Test
    public void test_notifyGlobalDndUponPerDeviceChange() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyGlobalDndUponPerDeviceChange");
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener);
    }

    /**
     * @brief Testcase for test notifyActiveCallInProgress method
     */
    @Test
    public void test_notifyActiveCallInProgress() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyActiveCallInProgress");
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener);
    }

    /**
     * @brief Testcase for test notifyActiveCallInProgress method with CallStateManager null
     */
    @Test
    public void test_notifyActiveCallInProgress_callStateManagerNull() throws Exception {
        setPrivateField("mCallStateManager", null);
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyActiveCallInProgress");
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener);
    }

    /**
     * @brief Testcase for test notifyCarLifeConnectingScreenShowing
     */
    @Test
    public void test_notifyCarLifeConnectingScreenShowing() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyCarLifeConnectingScreenShowing", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, true);
    }

    /**
     * @brief Testcase for test notifySiriStatusChange
     */
    @Test
    public void test_notifySiriStatusChange() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifySiriStatusChange", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, true);
    }

    /**
     * @brief Testcase for test notifyProjectionScreenShowing
     */
    @Test
    public void test_notifyProjectionScreenShowing() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyProjectionScreenShowing", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, true);
    }

    /**
     * @brief Testcase for test notifyDevicePhoneNumber
     */
    @Test
    public void test_notifyDevicePhoneNumber() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyDevicePhoneNumber", String.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceAddress, "7867372828");
    }

    /**
     * @brief Testcase for test notifySiriStatusChange
     */
    @Test
    public void test_notifyOnAppStopStatus() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyOnAppStopStatus", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, true);
    }


    /**
     * @brief Testcase for test notifyAddDeviceButtonStateChanged
     */
    @Test
    public void test_notifyAddDeviceButtonStateChanged() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyAddDeviceButtonStateChanged", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, true);
    }


    /**
     * @brief Testcase for test notifyBtDeviceCapabilitiesChanged
     */
    @Test
    public void test_notifyBtDeviceCapabilitiesChanged() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyBtDeviceCapabilitiesChanged", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, "Packagen name");
    }


    /**
     * @brief Testcase for test notifyTbmCallStateChanged
     */
    @Test
    public void test_notifyTbmCallStateChanged() throws Exception {
        Object deviceTbmCallStateEventListener = createInnerClassobject("DeviceTbmCallStateEventListener");
        Method privateMethod = null;
        privateMethod = deviceTbmCallStateEventListener.getClass().getDeclaredMethod(
                "notifyTbmCallStateChanged", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceTbmCallStateEventListener, 12);
    }

    /**
     * @brief Testcase for test onProjectionDeviceStatusChanged
     */
    @Test
    public void test_onProjectionDeviceStatusChanged() throws Exception {

        Object deviceServiceProjectionEventListener = createInnerClassobject(
                "DeviceServiceProjectionEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceProjectionEventListener.getClass().getDeclaredMethod(
                "onProjectionDeviceStatusChanged", DeviceData.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceProjectionEventListener, mDeviceData, 12);
    }

    /**
     * @brief Testcase for test onProjectionDeviceChanged
     */
    @Test
    public void test_onProjectionDeviceChanged() throws Exception {

        Object deviceServiceProjectionEventListener = createInnerClassobject(
                "DeviceServiceProjectionEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceProjectionEventListener.getClass().getDeclaredMethod(
                "onProjectionDeviceChanged", DeviceData.class, DeviceData.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Long> mCarPlayConnectionMap = new ConcurrentHashMap<>();
        setPrivateField("mCarPlayConnectionMap", mCarPlayConnectionMap);
        privateMethod.invoke(deviceServiceProjectionEventListener, mDeviceData, mDeviceData);
    }

    /**
     * @brief Testcase for test notifyInformationNotAvailable
     */
    @Test
    public void test_notifyInformationNotAvailable() throws Exception {
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod(
                "notifyInformationNotAvailable", String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        ContactsManager mContactsManager = mock(ContactsManager.class);
        setPrivateField("mContactsManager", mContactsManager);
        when(mDeviceService.getHfpConnectionStatus(mDeviceAddress)).thenReturn(2);
        when(mContactsManager.checkCachedContactAvailability(mDeviceAddress)).thenReturn(false);
        privateMethod.invoke(deviceServiceMediaEventListener, mDeviceAddress);
    }

    /**
     * @brief Testcase for test notifyInformationNotAvailable with mIpcPhoneServiceManager not null.
     */
    @Test
    public void test_notifyInformationNotAvailable_withIpcPhoneServiceManager() throws Exception {
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod(
                "notifyInformationNotAvailable", String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        ContactsManager mContactsManager = mock(ContactsManager.class);
        setPrivateField("mContactsManager", mContactsManager);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        when(mDeviceService.getHfpConnectionStatus(mDeviceAddress)).thenReturn(2);
        when(mContactsManager.checkCachedContactAvailability(mDeviceAddress)).thenReturn(false);
        privateMethod.invoke(deviceServiceMediaEventListener, mDeviceAddress);
    }

    /**
     * @brief Testcase for test notifyDeviceDetails method
     */
    @Test
    public void test_notifyDeviceDetails() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyDeviceDetails", String.class, DeviceData.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        mDeviceData.setDeviceId("AAA");
        mDeviceData.setBatteryLevel(2);
        ConcurrentHashMap<String, DeviceData> mIpcPreviousDeviceDataMap = mock(ConcurrentHashMap.class);
        setPrivateField("mIpcPreviousDeviceDataMap", mIpcPreviousDeviceDataMap);
        when(mIpcPreviousDeviceDataMap.containsKey("AAA")).thenReturn(true);
        DeviceData previousData = new DeviceData();
        previousData.setBatteryLevel(1);
        when(mIpcPreviousDeviceDataMap.get("AAA")).thenReturn(previousData);
        privateMethod.invoke(deviceServiceEventListener, mDeviceAddress, mDeviceData, 12);
    }

    /**
     * @brief Testcase for test notifyDeviceDetails method with DeviceData null.
     */
    @Test
    public void test_notifyDeviceDetails_withDeviceDatanull() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyDeviceDetails", String.class, DeviceData.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        privateMethod.invoke(deviceServiceEventListener, mDeviceAddress, null, 12);
    }


    /**
     * @brief Testcase for test pairingStatus method
     */
    @Test
    public void test_pairingStatus() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "pairingStatus", int.class, DeviceData.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        privateMethod.invoke(deviceServiceEventListener, 12, mDeviceData);
    }

    /**
     * @brief Testcase for test bluetoothConnectivityStatus method
     */
    @Test
    public void test_bluetoothConnectivityStatus() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "bluetoothConnectivityStatus", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, 12, 1);
    }

    /**
     * @brief Testcase to run isCallAvailable
     */
    @Test
    public void test_isCallAvailable() throws Exception {
        mPhoneServiceManager.isCallAvailable();
    }

    /**
     * @brief Testcase to run setFeatureSetServiceBondedStatus
     */
    @Test
    public void test_setFeatureSetServiceBondedStatus() throws Exception {
        mPhoneServiceManager.setFeatureSetServiceBondedStatus();
    }

    /**
     * @brief Testcase to run notifyMissedCallsMessageStatus
     */
    @Test
    public void test_notifyMissedCallsMessageStatus() throws Exception {
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        mPhoneServiceManager.notifyMissedCallsMessageStatus(true);
    }

    /**
     * @brief Testcase to run notifySystemSettingsStateChanged
     */
    @Test
    public void test_notifySystemSettingsStateChanged() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getActivePhone()).thenReturn("AAA");
        mPhoneServiceManager.notifySystemSettingsStateChanged();
    }

    /**
     * @brief Testcase to run onPhoneBookDbDecryptionCompleted
     */
    @Test
    public void test_onPhoneBookDbDecryptionCompleted() throws Exception {
        FavoriteContactManager favoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", favoriteContactManager);
        setPrivateField("mIsFeatureSetServiceBonded", true);
        setPrivateField("mPhoneFeatureSetServiceManager", mPhoneFeatureSetServiceManager);
        int marketType = 1;
        setPrivateField("mMarketType", marketType);
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        List<DeviceData> list = new ArrayList<>();
        DeviceData deviceData = new DeviceData();
        HashMap<Integer, Integer> v = new HashMap<>();
        v.put(0, 1);
        v.put(1,0);
        deviceData.setProfileMap(v);
        deviceData.setDeviceId("AAA");
        list.add(deviceData);
        ContactsManager mContactsManager = mock(ContactsManager.class);
        setPrivateField("mContactsManager", mContactsManager);
        when(mContactsManager.checkCachedContactAvailability("AAA")).thenReturn(true);
        when(mDeviceService.getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(list);
        when(mPhoneFeatureSetServiceManager.getMarketArea()).thenReturn(marketType);
        mPhoneServiceManager.onPhoneBookDbDecryptionCompleted();
    }

    /**
     * @brief Testcase to run onPhoneBookDbDecryptionCompleted with list null.
     */
    @Test
    public void test_onPhoneBookDbDecryptionCompleted_withListnull() throws Exception {
        setPrivateField("mFavoriteContactManager", null);
        setPrivateField("mIsFeatureSetServiceBonded", true);
        setPrivateField("mPhoneFeatureSetServiceManager", mPhoneFeatureSetServiceManager);
        int marketType = 1;
        setPrivateField("mMarketType", marketType);
        setPrivateField("mDeviceService", mDeviceService);
        when(mPhoneFeatureSetServiceManager.getMarketArea()).thenReturn(marketType);
        mPhoneServiceManager.onPhoneBookDbDecryptionCompleted();
    }


    /**
     * @brief Testcase to run onPhoneBookDbDecryptionCompleted with mDeviceService null.
     */
    @Test
    public void test_onPhoneBookDbDecryptionCompleted_withDeviceServicenull() throws Exception {
        setPrivateField("mIsFeatureSetServiceBonded", true);
        setPrivateField("mPhoneFeatureSetServiceManager", mPhoneFeatureSetServiceManager);
        int marketType = 1;
        setPrivateField("mMarketType", marketType);
        setPrivateField("mDeviceService", null);
        when(mPhoneFeatureSetServiceManager.getMarketArea()).thenReturn(marketType);
        mPhoneServiceManager.onPhoneBookDbDecryptionCompleted();
    }

    /**
     * @brief Testcase to run showNoPhoneConnectedPopup
     */
    @Test
    public void test_showNoPhoneConnectedPopup() throws Exception {
        PhoneServiceUtilities mPhoneServiceUtilities = mock(PhoneServiceUtilities.class);
        setPrivateField("mPhoneServiceUtilities", mPhoneServiceUtilities);
        mPhoneServiceManager.showNoPhoneConnectedPopup(true);
    }

    /**
     * @brief Testcase to run getTbmConnectionStatus
     */
    @Test
    public void test_getTbmConnectionStatus() throws Exception {
        int result = mPhoneServiceManager.getTbmConnectionStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase to run getTbmConnectionStatus with mTbmStatus not null
     */
    @Test
    public void test_getTbmConnectionStatus_withTbmStatus() throws Exception {
        setPrivateField("mTbmStatus", 1);
        int result = mPhoneServiceManager.getTbmConnectionStatus();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Testcase to run getTbmConnectionStatus with mPhoneFeatureSetServiceManager null
     */
    @Test
    public void test_getTbmConnectionStatus_withPhoneFeatureSetServiceManagernull() throws Exception {
        setPrivateField("mTbmStatus", null);
        setPrivateField("mPhoneFeatureSetServiceManager", null);
        int result = mPhoneServiceManager.getTbmConnectionStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase to run getTbmConnectionStatus with mPhoneFeatureSetServiceManager null
     */
    @Test
    public void test_getTbmConnectionStatus_with() throws Exception {
        setPrivateField("mTbmStatus", null);
        setPrivateField("mPhoneFeatureSetServiceManager", mPhoneFeatureSetServiceManager);
        when(mPhoneFeatureSetServiceManager.getProxyTbmPresenceStatus()).thenReturn(true);
        int result = mPhoneServiceManager.getTbmConnectionStatus();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Testcase to run removeAllShortcuts
     */
    @Test
    public void test_removeAllShortcuts() throws Exception {
        FavoriteContactManager favoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", favoriteContactManager);
        mPhoneServiceManager.removeAllShortcuts();
    }

    /**
     * @brief Testcase to run isValidShortcut
     */
    @Test
    public void test_isValidShortcut() throws Exception {
        FavoriteContactManager favoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", favoriteContactManager);
        mPhoneServiceManager.isValidShortcut("AAA", 1);
    }

    /**
     * @brief Testcase to run holdCarPlayCall
     */
    @Test
    public void test_holdCarPlayCall() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", null);
        mPhoneServiceManager.holdCarPlayCall(mCallData, 12);
    }

    /**
     * @brief Testcase to run holdCarPlayCall with DeviceMirroringServiceManager not null
     */
    @Test
    public void test_holdCarPlayCall_deviceMirroringServiceManagerNotNull() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        mPhoneServiceManager.holdCarPlayCall(mCallData, 12);
    }

    /**
     * @brief Testcase to run setIsIncomingCallOpen
     */
    @Test
    public void test_setIsIncomingCallOpen() throws Exception {
        mPhoneServiceManager.setIsIncomingCallOpen(true);
    }

    /**
     * @brief Testcase to run getSystemSettingsValue
     */
    @Test
    public void test_getSystemSettingsValue() throws Exception {
        setPrivateField("mSystemSettingsInterfaceManager", null);
        mPhoneServiceManager.getSystemSettingsValue(12);
    }

    /**
     * @brief Testcase to run getSystemSettingsValue with SystemSettingsInterfaceManager not null
     */
    @Test
    public void test_getSystemSettingsValue_withSystemSettingsInterfaceManagerNotNull() throws Exception {
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager = mock(SystemSettingsInterfaceManager.class);
        setPrivateField("mSystemSettingsInterfaceManager", mSystemSettingsInterfaceManager);
        when(mSystemSettingsInterfaceManager.getSystemStatus(12)).thenReturn(true);
        mPhoneServiceManager.getSystemSettingsValue(12);
    }

    /**
     * @brief Testcase to run unHoldCarPlayCall with DeviceMirroringServiceManager null.
     */
    @Test
    public void test_unHoldCarPlayCall() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", null);
        mPhoneServiceManager.unHoldCarPlayCall(mCallData, 12);
    }

    /**
     * @brief Testcase to run unHoldCarPlayCall with DeviceMirroringServiceManager not null
     */
    @Test
    public void test_unHoldCarPlayCall_deviceMirroringServiceManagerNotNull() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        mPhoneServiceManager.unHoldCarPlayCall(mCallData, 12);
    }

    /**
     * @brief Testcase to run getVehicleModelVariant.
     */
    @Test
    public void test_getVehicleModelVariant() throws Exception {
        String [] vehicleCode = { "500BEV", "G.Cherokee", "Toro", "Strada", "Toro MCA", "Compass",
                "Renegade", "Unknown" };
        for (int i=0; i < 8; i++) {
            setPrivateField("mVehicleModel", vehicleCode[i]);
            mPhoneServiceManager.getVehicleModelVariant();
        }
    }

    /**
     * @brief Testcase for test getVehicleVariant
     */
    @Test
    public void test_getVehicleVariant() throws Exception {
        setPrivateField("mVehicleModel", "DT");
        int result = mPhoneServiceManager.getVehicleVariant();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Testcase for test getVehicleVariant with vehicle model NonNafta.
     */
    @Test
    public void test_getVehicleVariant_withNonNafta() throws Exception {
        setPrivateField("mVehicleModel", null);
        int result = mPhoneServiceManager.getVehicleVariant();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase to run muteCarPlayCall
     */
    @Test
    public void test_muteCarPlayCall() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        mPhoneServiceManager.muteCarPlayCall(12);
    }

    /**
     * @brief Testcase to run terminateCarPlayCall
     */
    @Test
    public void test_terminateCarPlayCalll() throws Exception {
        setPrivateField("mDeviceMirroringServiceManager", mDeviceMirroringServiceManager);
        mPhoneServiceManager.terminateCarPlayCall(12);
    }

    /**
     * @brief Testcase to run isEcallInProgress
     */
    @Test
    public void test_isEcallInProgress() throws Exception {
        boolean result = mPhoneServiceManager.isEcallInProgress();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase to run isDialFeatureAvailable
     */
    @Test
    public void test_isDialFeatureAvailable() throws Exception {
        boolean result = mPhoneServiceManager.isDialFeatureAvailable();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase to run setListenerForMicMuteStateChange
     */
    @Test
    public void test_setListenerForMicMuteStateChange() throws Exception {
        mPhoneServiceManager.setListenerForMicMuteStateChange();
    }

    /**
     * @brief Testcase to run setListenerForMicMuteStateChange with CallStateManager null
     */
    @Test
    public void test_setListenerForMicMuteStateChange_callStateManagerNull() throws Exception {
        setPrivateField("mCallStateManager", null);
        mPhoneServiceManager.setListenerForMicMuteStateChange();
    }

    /**
     * @brief Testcase to run sendBroadcastForPhoneBgListener
     */
    @Test
    public void test_sendBroadcastForPhoneBgListener() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendBroadcastForPhoneBgListener");
        privateMethd.setAccessible(true);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        when(context.getPackageManager()).thenReturn(pm);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run setCurrentHmiScreen
     */
    @Test
    public void test_setCurrentHmiScreen() throws Exception {
        mPhoneServiceManager.setCurrentHmiScreen(1);
    }

    /**
     * @brief Testcase to run getCurrentHmiScreen
     */
    @Test
    public void test_getCurrentHmiScreen() throws Exception {
        int result = mPhoneServiceManager.getCurrentHmiScreen();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Testcase to run getPbapConnectionStatus
     */
    @Test
    public void test_getPbapConnectionStatus() throws Exception {
        Boolean result = mPhoneServiceManager.getPbapConnectionStatus(mDeviceAddress);
        assertEquals(false, result);
    }

    /**
     * @brief Testcase to run getDownloadedPhoneBooksSize
     */
    @Test
    public void test_getDownloadedPhoneBooksSize() throws Exception {
        PhoneDbHandler mPhoneDbHandler = mock(PhoneDbHandler.class);
        setPrivateField("mPhoneDbHandler", mPhoneDbHandler);
        int[] downLoadedPhoneBookSize = new int[2];
        when(mPhoneDbHandler.getPhoneBookCountFromDb()).thenReturn(downLoadedPhoneBookSize);
        int result[] = mPhoneServiceManager.getDownloadedPhoneBooksSize();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run notifyOnUserConnectAction
     */
    @Test
    public void test_notifyOnUserConnectAction() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyOnUserConnectAction", String.class, boolean.class);
        privateMethd.setAccessible(true);
        CopyOnWriteArrayList<String> mUserSelectedDevices = new CopyOnWriteArrayList<>();
        setPrivateField("mUserSelectedDevices", mUserSelectedDevices);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress, true);
    }

    /**
     * @brief Testcase to run notifyOnUserConnectAction with status false
     */
    @Test
    public void test_notifyOnUserConnectAction_statusFalse() throws Exception {
        CopyOnWriteArrayList<String> mUserSelectedDevices = new CopyOnWriteArrayList<>();
        setPrivateField("mUserSelectedDevices", mUserSelectedDevices);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyOnUserConnectAction", String.class, boolean.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, mDeviceAddress, false);
    }

    /**
     * @brief Testcase for method getActivePhone with DeviceService null
     */
    @Test
    public void test_getActivePhone_deviceServiceNull() throws Exception {
        setPrivateField("mDeviceService", null);
        Method privateMethod = mPhoneServiceManager.getClass()
                .getDeclaredMethod("getActivePhone");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test notifyGlobalDndStatusChanged
     */
    @Test
    public void test_notifyGlobalDndStatusChanged() throws Exception {

        Object deviceServiceVehicleEventListener = createInnerClassobject("DeviceServiceVehicleEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceVehicleEventListener.getClass().getDeclaredMethod(
                "notifyGlobalDndStatusChanged", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceVehicleEventListener, true);
    }

    /**
     * @brief Testcase for test notifyActivePhoneDndStatusChanged
     */
    @Test
    public void test_notifyActivePhoneDndStatusChanged() throws Exception {

        Object deviceServiceVehicleEventListener = createInnerClassobject("DeviceServiceVehicleEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceVehicleEventListener.getClass().getDeclaredMethod(
                "notifyActivePhoneDndStatusChanged", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceVehicleEventListener, true);
    }

    /**
     * @brief Testcase for test notifyMultiPhoneSupportChanged
     */
    @Test
    public void test_notifyMultiPhoneSupportChanged() throws Exception {

        Object deviceServiceVehicleEventListener = createInnerClassobject("DeviceServiceVehicleEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceVehicleEventListener.getClass().getDeclaredMethod(
                "notifyMultiPhoneSupportChanged", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceVehicleEventListener, true);
    }

    /**
     * @brief Testcase for test onServiceDisconnected of inner class DeviceManagerServiceConnection
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        ComponentName componentName = mock(ComponentName.class);
        Object deviceManagerServiceConnection = createInnerClassobject("DeviceManagerServiceConnection");
        Method privateMethod = null;
        privateMethod = deviceManagerServiceConnection.getClass().getDeclaredMethod(
                "onServiceDisconnected", ComponentName.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        privateMethod.invoke(deviceManagerServiceConnection, componentName);
    }

    /**
     * @brief Testcase to run populateCarplayList
     */
    @Test
    public void test_populateCarplayList() throws Exception {
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "populateCarplayList");
        privateMethd.setAccessible(true);
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        ConcurrentHashMap<String, Long> mCarPlayConnectionMap = mock(ConcurrentHashMap.class);
        DeviceData deviceData = new DeviceData();
        setPrivateField("mDeviceService", mDeviceService);
        setPrivateField("mCarPlayConnectionMap", mCarPlayConnectionMap);
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        connectedDeviceList.add(deviceData);
        when(mCarPlayConnectionMap.isEmpty()).thenReturn(false);
        when(mDeviceService.getConnectedDeviceList(5)).thenReturn(connectedDeviceList);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test isProjectionScreenOnTop
     */
    @Test
    public void testIsProjectionScreenOnTop() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("isProjectionScreenOnTop");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

     /*
     * @brief Testcase to run reNotifyBroadcastCallback.
     */
    @Test
    public void test_reNotifyBroadcastCallback() throws Exception {
        Bundle bundle = Mockito.mock(Bundle.class);
        Map<Integer, Bundle> pendingBroadcastMap = new ConcurrentHashMap<>();
        pendingBroadcastMap.put(22, bundle);
        PackageManager pm = Mockito.mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        setPrivateField("mPendingBroadcastMap", pendingBroadcastMap);
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "reNotifyBroadcastCallback", boolean.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, false);
    }

    /**
     * @brief Testcase to run getFavoriteDeviceList
     */
    @Test
    public void test_getFavoriteDeviceList() throws Exception {
        setPrivateField("mDeviceService", mDeviceService);
        ArrayList<String> mIpcLastAvailableFavorite = mock(ArrayList.class);
        setPrivateField("mIpcLastAvailableFavorite", mIpcLastAvailableFavorite);
        List<String> favDeviceList = mock(List.class);
        when(mDeviceService.getFavoriteList()).thenReturn(favDeviceList);
        mIpcLastAvailableFavorite.addAll(favDeviceList);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getFavoriteDeviceList");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run getFavoriteDeviceList with mDeviceService null.
     */
    @Test
    public void test_getFavoriteDeviceList_withDeviceServicenull() throws Exception {
        setPrivateField("mDeviceService", null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getFavoriteDeviceList");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run registerHardKeys
     */
    @Test
    public void test_registerHardKeys() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        setPrivateField("mVehicleModel", "363");
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "registerHardKeys");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run registerHardKeys with vehicle model other.
     */
    @Test
    public void test_registerHardKeys_withVehicleModelOther() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        setPrivateField("mVehicleModel", "Other");
        List<DeviceData> list = mock(List.class);
        when(list.isEmpty()).thenReturn(false);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(list);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "registerHardKeys");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run registerHardKeys with vehicle model other and connected list empty.
     */
    @Test
    public void test_registerHardKeys_withVehicleModelOtherListEmpty() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        setPrivateField("mPhoneExternalInputKeyManager", mPhoneExternalInputKeyManager);
        setPrivateField("mVehicleModel", "Other");
        List<DeviceData> list = mock(List.class);
        when(list.isEmpty()).thenReturn(true);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(list);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "registerHardKeys");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run registerHardKeys with mDeviceService null.
     */
    @Test
    public void test_registerHardKeys_withDeviceServicenull() throws Exception {
        setPrivateField("mDeviceService", null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "registerHardKeys");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run notifyConnectionStatusToIpc.
     */
    @Test
    public void test_notifyConnectionStatusToIpc() throws Exception {

       // when(mCallStateManager.connectedDeviceListSize()).thenReturn(2);
        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethd = deviceServiceMediaEventListener.getClass().getDeclaredMethod(
                "notifyConnectionStatusToIpc", int.class, int.class, String.class);
        privateMethd.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        privateMethd.invoke(deviceServiceMediaEventListener, 1, BluetoothProfile.STATE_CONNECTED,
                mDeviceAddress);
    }

    /**
     * @brief Testcase to run notifyConnectionStatusToIpc with status connecting.
     */
    @Test
    public void test_notifyConnectionStatusToIpc_statusConnecting() throws Exception {

        Object deviceServiceMediaEventListener = createInnerClassobject("DeviceServiceMediaEventListener");
        Method privateMethd = deviceServiceMediaEventListener.getClass().getDeclaredMethod(
                "notifyConnectionStatusToIpc", int.class, int.class, String.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(deviceServiceMediaEventListener, 1, BluetoothProfile.STATE_CONNECTING,
                mDeviceAddress);
    }

    /**
     * @brief Testcase to run updateConnectedDeviceMap.
     */
    @Test
    public void test_updateConnectedDeviceMap() throws Exception {

        mConnectedDeviceListMap = new HashMap<>();
        mConnectedDeviceListMap.put(mDeviceAddress, 0);
        setPrivateField("mConnectedDeviceListMap", mConnectedDeviceListMap);
        Object deviceServiceMediaEventListener = createInnerClassobject(
                "DeviceServiceMediaEventListener");
        Method privateMethd = deviceServiceMediaEventListener.getClass().getDeclaredMethod(
                "updateConnectedDeviceMap", String.class, int.class, int.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(deviceServiceMediaEventListener, mDeviceAddress,
                BluetoothProfile.STATE_CONNECTED, 1);
    }

    /**
     * @brief Testcase to run updateConnectedDeviceMap with state disconnected.
     */
    @Test
    public void test_updateConnectedDeviceMap_stateDisconnected() throws Exception {

        mConnectedDeviceListMap = new HashMap<>();
        mConnectedDeviceListMap.put(mDeviceAddress, 0);
        Map<String, Integer> connectedDeviceListMap = new ConcurrentHashMap<>();
        connectedDeviceListMap.put(mDeviceAddress, 1);
        setPrivateField("mConnectedDeviceListMap", mConnectedDeviceListMap);
        setPrivateField("mDeviceProfileMap", connectedDeviceListMap);
        Object deviceServiceMediaEventListener = createInnerClassobject(
                "DeviceServiceMediaEventListener");
        Method privateMethd = deviceServiceMediaEventListener.getClass().getDeclaredMethod(
                "updateConnectedDeviceMap", String.class, int.class, int.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(deviceServiceMediaEventListener, mDeviceAddress,
                BluetoothProfile.STATE_DISCONNECTED, 1);
    }

    /**
     * @brief Testcase to run updateConnectedDeviceMap with connectedDeviceListMap null.
     */
    @Test
    public void test_updateConnectedDeviceMap_connectedDeviceListMapNull() throws Exception {

        setPrivateField("mConnectedDeviceListMap", null);
        Object deviceServiceMediaEventListener = createInnerClassobject(
                "DeviceServiceMediaEventListener");
        Method privateMethd = deviceServiceMediaEventListener.getClass().getDeclaredMethod(
                "updateConnectedDeviceMap", String.class, int.class, int.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(deviceServiceMediaEventListener, mDeviceAddress,
                BluetoothProfile.STATE_CONNECTED, 1);
    }

    /**
     * @brief Testcase to run updateConnectedDeviceMap with deviceId null.
     */
    @Test
    public void test_updateConnectedDeviceMap_deviceIdNull() throws Exception {

        Object deviceServiceMediaEventListener = createInnerClassobject(
                "DeviceServiceMediaEventListener");
        Method privateMethd = deviceServiceMediaEventListener.getClass().getDeclaredMethod(
                "updateConnectedDeviceMap", String.class, int.class, int.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(deviceServiceMediaEventListener, null,
                BluetoothProfile.STATE_CONNECTED, 1);
    }

    /**
     * @brief Testcase to run clearPhoneNumberOnDisconnection.
     */
    @Test
    public void test_clearPhoneNumberOnDisconnection() throws Exception {
        ConcurrentHashMap<String, String> hashMapNumber = new ConcurrentHashMap<>();
        hashMapNumber.put(mDeviceAddress, "connectionState");
        setPrivateField("mHashMapNumber", hashMapNumber);

        Object deviceServiceMediaEventListener = createInnerClassobject(
                "DeviceServiceMediaEventListener");
        Method privateMethod = deviceServiceMediaEventListener.getClass().getDeclaredMethod(
                "clearPhoneNumberOnDisconnection", String.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceMediaEventListener, mDeviceAddress,
                BluetoothProfile.STATE_DISCONNECTED);
    }

    /**
     * @brief Testcase for notifyVoiceRecognitionStatusToMedia
     */
    @Test
    public void test_notifyVoiceRecognitionStatusToMedia_intentNull() throws Exception {
        mPhoneServiceManager.notifyVoiceRecognitionStatusToMedia(null, 1);
    }

    /**
     * @brief Testcase to run isProjectionRequestOngoing
     */
    @Test
    public void test_isProjectionRequestOngoing() throws Exception {
        setPrivateField("mDeviceService", mDeviceService);
        boolean result = mPhoneServiceManager.isProjectionRequestOngoing(mDeviceAddress);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase for test createIntentForPhoneBgListener method with package manager instance
     * not null.
     */
    @Test
    public void test_createIntentForPhoneBgListener_packageManagerNotNull() throws Exception {

        PackageManager pm = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(pm);
        Method privateMethod = null;
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "createIntentForPhoneBgListener", Intent.class, Bundle.class);
        privateMethod.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        Intent intent = mock(Intent.class);
        privateMethod.invoke(mPhoneServiceManager, intent, bundle);
    }

    /**
     * @brief Testcase for test sendMissedCallNotificationToHmi.
     */
    @Test
    public void test_sendMissedCallNotificationToHmi() throws Exception {

        PackageManager pm = Mockito.mock(PackageManager.class);
        Bundle bundle = mock(Bundle.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(pm);
        Method privateMethod = null;
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendMissedCallNotificationToHmi", Bundle.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, bundle);
    }

    /**
     * @brief Testcase for test sendMissedCallNotificationToHmi with parameter null.
     */
    @Test
    public void test_sendMissedCallNotificationToHmi_bundleNull() throws Exception {

        PackageManager pm = Mockito.mock(PackageManager.class);
        Bundle bundle = null;
        Mockito.when(mContext.getPackageManager()).thenReturn(pm);
        Method privateMethod = null;
        privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendMissedCallNotificationToHmi", Bundle.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, bundle);
    }

    /**
     * @brief Testcase to run sendRingtoneMuteStatusToHmi with context null.
     */
    @Test
    public void test_sendRingtoneMuteStatusToHmi_contextNull() throws Exception {
        setPrivateField("mContext", null);
        Bundle bundle = mock(Bundle.class);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendRingtoneMuteStatusToHmi", Bundle.class);
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager, bundle);
    }

    /**
     * @brief Testcase to run updateConnectionMapBasedPairedDevices.
     */
    @Test
    public void test_updateConnectionMapBasedPairedDevices() throws Exception {
        setPrivateField("mPairedDeviceListMap", null);
        mPhoneServiceManager.updateConnectionMapBasedPairedDevices();

    }

    /**
     * @brief Testcase to run projectionConnectionStatusChanged.
     */
    @Test
    public void test_projectionConnectionStatusChanged() throws Exception {
        ConcurrentHashMap<String, Long> mCarPlayConnectionMap = mock(ConcurrentHashMap.class);
        setPrivateField("mCarPlayConnectionMap", mCarPlayConnectionMap);
        when(mCarPlayConnectionMap.toString()).thenReturn("AAA");
        mPhoneServiceManager.projectionConnectionStatusChanged(4, "AAAA",
                1 );
    }

    /**
     * @brief Testcase to run projectionConnectionStatusChanged with ProjectionProfileType 5.
     */
    @Test
    public void test_projectionConnectionStatusChanged_withProjectionProfileType() throws Exception {
        ConcurrentHashMap<String, Long> mCarPlayConnectionMap = mock(ConcurrentHashMap.class);
        setPrivateField("mCarPlayConnectionMap", mCarPlayConnectionMap);
        when(mCarPlayConnectionMap.toString()).thenReturn("AAA");
        mPhoneServiceManager.projectionConnectionStatusChanged(5, "AAAA",
                1 );
    }

    /**
     * @brief Testcase to run projectionConnectionStatusChanged with deviceId null.
     */
    @Test
    public void test_projectionConnectionStatusChanged_withDeviceIdnull() throws Exception {
        mPhoneServiceManager.projectionConnectionStatusChanged(5, null,
                1 );
    }

    /**
     * @brief Testcase to run broadCastVrStatus with call status terminated.
     */
    @Test
    public void test_broadCastVrStatus_callStatusTerminated() throws Exception {
        Call call = Mockito.mock(Call.class);
       // when(mCallStateManager.getCallStatusForCallData(call.getState()))
         //       .thenReturn(CallData.CALL_STATE_TERMINATED);
        mPhoneServiceManager.broadCastVrStatus(call);
    }

    /**
     * @brief Testcase to run broadCastVrStatus with call status incoming.
     */
    @Test
    public void test_broadCastVrStatus_callStatusIncoming() throws Exception {
        Call call = Mockito.mock(Call.class);
      //  when(mCallStateManager.getCallStatusForCallData(call.getState()))
        //        .thenReturn(CallData.CALL_STATE_INCOMING);
        mPhoneServiceManager.broadCastVrStatus(call);
    }

    /**
     * @brief Testcase for test notifyBluetoothDiscoveryFinished method.
     */
    @Test
    public void test_notifyBluetoothDiscoveryFinished() throws Exception {
        List<DeviceData> foundDeviceList = new ArrayList<>();
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyBluetoothDiscoveryFinished", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, foundDeviceList);
    }

    /**
     * @brief Testcase for test notifyBluetoothDeviceFound method.
     */
    @Test
    public void test_notifyBluetoothDeviceFound() throws Exception {
        List<DeviceData> foundDeviceList = new ArrayList<>();
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyBluetoothDeviceFound", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, foundDeviceList);
    }

    /**
     * @brief Testcase for test notifySupportedProfilesChanged method
     */
    @Test
    public void test_notifySupportedProfilesChanged() throws Exception {
        DeviceData deviceDetails = new DeviceData();
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass()
                .getDeclaredMethod("notifySupportedProfilesChanged",
                DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, deviceDetails);
    }

    /**
     * @brief Testcase for test notifyUsbDeviceDetached method
     */
    @Test
    public void test_notifyUsbDeviceDetached() throws Exception {
        DeviceData deviceDetails = new DeviceData();
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass()
                .getDeclaredMethod("notifyUsbDeviceDetached",
                        DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, deviceDetails);
    }

    /**
     * @brief Testcase for test notifyUsbDeviceAttached method
     */
    @Test
    public void test_notifyUsbDeviceAttached() throws Exception {
        DeviceData deviceDetails = new DeviceData();
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass()
                .getDeclaredMethod("notifyUsbDeviceAttached",
                        DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, deviceDetails);
    }

    /**
     * @brief Testcase for test test_notifyFavoriteDeviceListChanged method with mIpcLastAvailableFavorite null.
     */
    @Test
    public void test_notifyFavoriteDeviceListChanged_withIpcLastAvailableFavoritenull() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        List<String> favoriteListIds = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifyFavoriteDeviceListChanged",
                List.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIpcLastAvailableFavorite", null);
        privateMethod.invoke(deviceServiceEventListener, favoriteListIds);
    }

    /**
     * @brief Testcase for test notifySortedDeviceListChanged method
     */
    @Test
    public void test_notifySortedDeviceListChanged() throws Exception {
        List<String> allDeviceList = new ArrayList<>();
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod(
                "notifySortedDeviceListChanged", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, allDeviceList);
    }

    /**
     * @brief Testcase for test getPairedListFromService method
     */
    @Test
    public void test_getPairedListFromService() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mDeviceService.getAllDeviceList()).thenReturn(null);
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("getPairedListFromService");
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener);
    }

    /**
     * @brief Testcase for test getPairedListFromService method with deviceService null.
     */
    @Test
    public void test_getPairedListFromService_deviceServiceNull() throws Exception {
        setPrivateField("mDeviceService", null);
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("getPairedListFromService");
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener);
    }

    /**
     * @brief Testcase for test notifyDeviceDetailsChange method with parameter null.
     */
    @Test
    public void test_notifyDeviceDetailsChange_withParameterNull() throws Exception {
        mDeviceData = null;
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass().getDeclaredMethod("notifyDeviceDetailsChange", DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData);
    }

    /**
     * @brief Testcase for test updateDeviceListMap.
     */
    @Test
    public void test_updateDeviceListMap() throws Exception {
        setPrivateField("mPairedDeviceListMap", null);
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass()
                .getDeclaredMethod("updateDeviceListMap", DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData);
    }

    /**
     * @brief Testcase for test updateDeviceListMap with mPairedDeviceListMap not null.
     */
    @Test
    public void test_updateDeviceListMap_withPairedDeviceListMap() throws Exception {
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass()
                .getDeclaredMethod("updateDeviceListMap", DeviceData.class);
        privateMethod.setAccessible(true);
        mDeviceData.setDeviceId("AAA");
        when(mPairedDeviceListMap.containsKey("AAA")).thenReturn(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData);
    }

    /**
     * @brief Testcase for test updateDeviceListMap method with parameter null.
     */
    @Test
    public void test_updateDeviceListMap_withParameterNull() throws Exception {
        mDeviceData = null;
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass()
                .getDeclaredMethod("updateDeviceListMap", DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener, mDeviceData);
    }

    /**
     * @brief Testcase for test pairRequest method.
     */
    @Test
    public void test_pairRequest() throws Exception {
        Object deviceServiceEventListener = createInnerClassobject("DeviceServiceEventListener");
        Method privateMethod = null;
        privateMethod = deviceServiceEventListener.getClass()
                .getDeclaredMethod("pairRequest",int.class, DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(deviceServiceEventListener,2, mDeviceData);
    }

    /**
     * @brief Testcase for test audioStateChangeListener with audio mode On.
     */
    @Test
    public void test_audioStateChangeListener_audioModeOn() throws Exception {
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager phoneAudioManager = Mockito.mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(phoneAudioManager);
        mPhoneServiceManager.audioStateChangeListener(EAudioMode.On);
    }

    /**
     * @brief Testcase for test getContactNameForNumber
     */
    @Test
    public void test_getContactNameForNumber() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getContactNameForNumber", CallData.class);
        privateMethod.setAccessible(true);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        CallData mCallData = mock(CallData.class);
        when(mCallData.getIsConference()).thenReturn(false);
        when(mCallData.getIsCarPlayCall()).thenReturn(false);
        when(mCallData.getDeviceId()).thenReturn("BB");
        when(mCallData.getCallNumber()).thenReturn("1234567");
        ContactEntry contactEntry = mock(ContactEntry.class);
        ContactName name = mock(ContactName.class);
        when(contactEntry.getContactName()).thenReturn(name);
        when(name.getDisplayName()).thenReturn("CCC");
        ContactsManager mContactsManager = mock(ContactsManager.class);
        setPrivateField("mContactsManager", mContactsManager);
        when(mContactsManager.getContactDataFromNumber("BB", "1234567", false)).thenReturn(contactEntry);
        when(mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX)).thenReturn("1234567");
        Resources value = mock(Resources.class);
        when(context.getResources()).thenReturn(value);
        when(value.getIdentifier(PhoneServiceConstants.CONTACT_NAME_EMERGENCY_NUMBER, "string",
                "hmi.common.resources")).thenReturn(1);
        privateMethod.invoke(mPhoneServiceManager, mCallData);
    }

    /**
     * @brief Testcase for test getContactNameForNumber with towingNumber not null.
     */
    @Test
    public void test_getContactNameForNumber_withTowingNumber() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getContactNameForNumber", CallData.class);
        privateMethod.setAccessible(true);
        setPrivateField("mContext", mContext);
        CallData mCallData = mock(CallData.class);
        when(mCallData.getIsConference()).thenReturn(false);
        when(mCallData.getCallNumber()).thenReturn("AAA");
        when(mEmergencyNumbers.size()).thenReturn(2);
        when(mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX)).thenReturn("AAA");
        privateMethod.invoke(mPhoneServiceManager, mCallData);
    }

    /**
     * @brief Testcase for test getContactNameForNumber with parameter null.
     */
    @Test
    public void test_getContactNameForNumber_parameterNull() throws Exception {

        mCallData = null;
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getContactNameForNumber", CallData.class);
        privateMethod.setAccessible(true);
        String result = (String) privateMethod.invoke(mPhoneServiceManager, mCallData);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run getPhoneBrowsingStatus
     */
    @Test
    public void test_getPhoneBrowsingStatus() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        List<String> favoriteListIds = mock(List.class);
        when(favoriteListIds.contains(mDeviceAddress)).thenReturn(true);
        when(mDeviceService.getFavoriteList()).thenReturn(favoriteListIds);
        when(mDeviceService.getConnectedDeviceDetails(mDeviceAddress)).thenReturn(mDeviceData);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getPhoneBrowsingStatus", String.class);
        privateMethd.setAccessible(true);
        PhoneStatus result = (PhoneStatus) privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run getPhoneBrowsingStatus with deviceService null.
     */
    @Test
    public void test_getPhoneBrowsingStatus_deviceServiceNull() throws Exception {
        setPrivateField("mDeviceService", null);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getPhoneBrowsingStatus", String.class);
        privateMethod.setAccessible(true);
        PhoneStatus result = (PhoneStatus) privateMethod.invoke(mPhoneServiceManager, mDeviceAddress);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run getPhoneBrowsingStatus with deviceId null.
     */
    @Test
    public void test_getPhoneBrowsingStatus_withdeviceIdull() throws Exception {
        setPrivateField("mDeviceService", mDeviceService);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getPhoneBrowsingStatus", String.class);
        privateMethod.setAccessible(true);
        String deviceId = null;
        PhoneStatus result = (PhoneStatus) privateMethod.invoke(mPhoneServiceManager, deviceId);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase to run getPhoneBrowsingStatus with deviceData null.
     */
    @Test
    public void test_getPhoneBrowsingStatus_withDeviceDatanull() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        List<String> favoriteListIds = mock(List.class);
        when(mDeviceService.getFavoriteList()).thenReturn(favoriteListIds);
        when(mDeviceService.getConnectedDeviceDetails(mDeviceAddress)).thenReturn(null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getPhoneBrowsingStatus", String.class);
        privateMethd.setAccessible(true);
        PhoneStatus result = (PhoneStatus) privateMethd.invoke(mPhoneServiceManager, mDeviceAddress);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase for test notifyIpcPhoneConnectionStatus with IpcPhoneServiceManager null.
     */
    @Test
    public void test_notifyIpcPhoneConnectionStatus_ipcPhoneServiceManagerNull() throws Exception {
        setPrivateField("mIpcPhoneServiceManager", null);
        mPhoneServiceManager.notifyIpcPhoneConnectionStatus(0, 2, "deviceId");
    }

    /**
     * @brief Testcase for test notifyIpcChangedFavoriteDetails method with IpcPhoneServiceManager
     * null.
     */
    @Test
    public void test_notifyIpcChangedFavoriteDetails_ipcPhoneServiceManagerNull() throws Exception {
        ArrayList<FavoriteContactData> favoriteContactData = new ArrayList<>();
        favoriteContactData.add(mFavoriteContactData);
        setPrivateField("mIpcPhoneServiceManager", null);
        mPhoneServiceManager.notifyIpcChangedFavoriteDetails("deviceId", favoriteContactData);
    }

    /**
     * @brief Testcase for test notifyIpcChangedFavoriteDetails method with parameter
     * favoriteContactData and IpcPhoneServiceManager null.
     */
    @Test
    public void test_notifyIpcChangedFavoriteDetails_favoriteContactDataNull() throws Exception {
        ArrayList<FavoriteContactData> favoriteContactData = null;
        setPrivateField("mIpcPhoneServiceManager", null);
        mPhoneServiceManager.notifyIpcChangedFavoriteDetails("deviceId", favoriteContactData);
    }

    /**
     * @brief Testcase for test notifyIpcCallStatus with mIpcPhoneServiceManager null.
     */
    @Test
    public void test_notifyIpcCallStatus_ipcPhoneServiceManagerNull() throws Exception {
        setPrivateField("mIpcPhoneServiceManager", null);
        mPhoneServiceManager.notifyIpcCallStatus(Arrays.<CallData>asList(mCallData));
    }

    /**
     * @brief Testcase for test checkToShowPU0540Popup method.
     */
    @Test
    public void test_checkToShowPU0540Popup() throws Exception {
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(mDeviceData);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "checkToShowPU0540Popup", List.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        boolean result = (boolean) privateMethod.invoke(mPhoneServiceManager, deviceDataList);
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Testcase for test checkToShowPU0540Popup method with connectedDeviceList empty.
     */
    @Test
    public void test_checkToShowPU0540Popup_withconnectedDeviceListEmpty() throws Exception {
        List<DeviceData> deviceDataList = new ArrayList<>();
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "checkToShowPU0540Popup", List.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        boolean result = (boolean) privateMethod.invoke(mPhoneServiceManager, deviceDataList);
        Assert.assertEquals(result, true);
    }

    /**
     * @brief Testcase for test checkToShowPU0540Popup method with connectedDeviceList empty and projection.
     */
    @Test
    public void test_checkToShowPU0540Popup_withProjection() throws Exception {
        List<DeviceData> deviceDataList = new ArrayList<>();
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "checkToShowPU0540Popup", List.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        ConcurrentHashMap<String, Long> mCarPlayConnectionMap = mock(ConcurrentHashMap.class);
        when(mCarPlayConnectionMap.size()).thenReturn(1);
        setPrivateField("mCarPlayConnectionMap", mCarPlayConnectionMap);
        boolean result = (boolean) privateMethod.invoke(mPhoneServiceManager, deviceDataList);
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Testcase for test isBtsaProfileConnected.
     */
    @Test
    public void test_isBtsaProfileConnected() throws Exception {
        setPrivateField("mDeviceService", mDeviceService);
        List<DeviceData> pairedDeviceList = mock(List.class);
        when(mDeviceService
                .getPairedDeviceList()).thenReturn(pairedDeviceList);
        when(pairedDeviceList.size()).thenReturn(1);
        List<DeviceData> carPlayConnectedDevices = mock(List.class);
        when(mDeviceService.getConnectedDeviceList(DeviceConstants.PROFILE_CAR_PLAY)).thenReturn(carPlayConnectedDevices);
        when(carPlayConnectedDevices.size()).thenReturn(1);
        mPhoneServiceManager.isBtsaProfileConnected();
    }

    /**
     * @brief Testcase for test isBtsaProfileConnected with a2dpConnectedDevices.
     */
    @Test
    public void test_isBtsaProfileConnected_withA2dpConnectedDevices() throws Exception {
        setPrivateField("mDeviceService", mDeviceService);
        List<DeviceData> pairedDeviceList = mock(List.class);
        when(mDeviceService
                .getPairedDeviceList()).thenReturn(pairedDeviceList);
        when(pairedDeviceList.size()).thenReturn(1);
        List<DeviceData> a2dpConnectedDevices = mock(List.class);
        when(mDeviceService.getConnectedDeviceList(DeviceConstants.PROFILE_A2DP)).thenReturn(a2dpConnectedDevices);
        when(a2dpConnectedDevices.size()).thenReturn(1);
        mPhoneServiceManager.isBtsaProfileConnected();
    }

    /**
     * @brief Testcase for test steeringWheelButtonClick
     */
    @Test
    public void test_steeringWheelButtonClick() throws Exception {
        setPrivateField("mDeviceService", mDeviceService);
        List<DeviceData> pairedDeviceList = mock(List.class);
        when(mDeviceService
                .getPairedDeviceList()).thenReturn(pairedDeviceList);
        when(pairedDeviceList.size()).thenReturn(1);
        List<DeviceData> a2dpConnectedDevices = mock(List.class);
        when(mDeviceService.getConnectedDeviceList(DeviceConstants.PROFILE_A2DP)).thenReturn(a2dpConnectedDevices);
        when(a2dpConnectedDevices.size()).thenReturn(1);
        mPhoneServiceManager.isBtsaProfileConnected();
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "steeringWheelButtonClick");
        privateMethod.setAccessible(true);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test systemPowerStateChanged method.
     */
    @Test
    public void test_systemPowerStateChanged() throws Exception {
       setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
       setPrivateField("mVehicleModel", "Tipo");
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        List<CallData> list = mock(List.class);
       when(mCallStateManager.getNotifiedCallList()).thenReturn(list);
       mPhoneServiceManager.systemPowerStateChanged(ESystemState.FULL);
    }

    /**
     * @brief Testcase for test systemPowerStateChanged method with ESystemState sleep.
     */
    @Test
    public void test_systemPowerStateChanged_withSystemStateSleep() throws Exception {
        setPrivateField("mIpcPhoneServiceManager", mIpcPhoneServiceManager);
        mPhoneServiceManager.systemPowerStateChanged(ESystemState.SLEEP);
    }

    /**
     * @brief Testcase for test getAvailableCharactersList method.
     */
    @Test
    public void test_getAvailableCharactersList() throws Exception {
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "getAvailableCharactersList", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, mDeviceAddress);
    }

    /**
     * @brief Testcase for test notifyCpFavoriteListChanged method.
     */
    @Test
    public void test_notifyCpFavoriteListChanged() throws Exception {
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        mPhoneServiceManager.notifyCpFavoriteListChanged();
    }

    /**
     * @brief Testcase for test notifyCpRecentListChanged method.
     */
    @Test
    public void test_notifyCpRecentListChanged() throws Exception {
        setPrivateField("mPhoneServiceManagerEventHandler", mPhoneServiceManagerEventHandler);
        mPhoneServiceManager.notifyCpRecentListChanged();
    }

    /**
     * @brief Testcase for test notifyIpcLastRowEntry method with parameter null.
     */
    @Test
    public void test_notifyIpcLastRowEntry_paramterNull() throws Exception {
        String deviceId = null;
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyIpcLastRowEntry", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, deviceId);
    }

    /**
     * @brief Test for notifyDialNumberFromFavorite when type is favorite with ConnectedDeviceList null.
     */
    @Test
    public void test_notifyDialNumberFromFavorite_connectedDeviceListNull() throws Exception {
        setPrivateField("mConnectedDeviceListMap", null);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyDialNumberFromFavorite", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, 1, 1);
    }

    /**
     * @brief Test for notifyDialNumberFromFavorite
     */
    @Test
    public void test_notifyDialNumberFromFavorite() throws Exception {
        Map<String, Integer> mConnectedDeviceListMap = mock(Map.class);
        setPrivateField("mConnectedDeviceListMap", mConnectedDeviceListMap);
        when(mConnectedDeviceListMap.size()).thenReturn(1);
        when(mConnectedDeviceListMap.containsValue(1)).thenReturn(true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyDialNumberFromFavorite", int.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        privateMethod.invoke(mPhoneServiceManager, 1, 1);
    }

    /**
     * @brief Test for notifyDialNumberFromFavorite with with mFavoriteContactManager not null
     */
    @Test
    public void test_notifyDialNumberFromFavorite_withFavoriteContactManager() throws Exception {
        Map<String, Integer> mConnectedDeviceListMap = mock(Map.class);
        setPrivateField("mConnectedDeviceListMap", mConnectedDeviceListMap);
        when(mConnectedDeviceListMap.size()).thenReturn(1);
        when(mConnectedDeviceListMap.containsValue(1)).thenReturn(true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyDialNumberFromFavorite", int.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        setPrivateField("mActivePhone", "BBB");
        FavoriteContactManager mFavoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        privateMethod.invoke(mPhoneServiceManager, 1, 1);
    }

    /**
     * @brief Test for notifyDialNumberFromFavorite with with FavoritecContacts
     */
    @Test
    public void test_notifyDialNumberFromFavorite_withFavoriteContacts() throws Exception {
        Map<String, Integer> mConnectedDeviceListMap = mock(Map.class);
        setPrivateField("mConnectedDeviceListMap", mConnectedDeviceListMap);
        when(mConnectedDeviceListMap.size()).thenReturn(1);
        when(mConnectedDeviceListMap.containsValue(1)).thenReturn(true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyDialNumberFromFavorite", int.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        setPrivateField("mActivePhone", "BBB");
        FavoriteContactManager mFavoriteContactManager = mock(FavoriteContactManager.class);
        setPrivateField("mFavoriteContactManager", mFavoriteContactManager);
        List<FavoriteContactData> favoriteContacts = mock(List.class);
        when(mFavoriteContactManager.getFavoriteContacts("BBB", "123456")).thenReturn(favoriteContacts);
        when(favoriteContacts.size()).thenReturn(3);
        FavoriteContactData value = mock(FavoriteContactData.class);
        when(favoriteContacts.get(1)).thenReturn(value);
        when(favoriteContacts.get(1).getContactNumber()).thenReturn("11111111");
        privateMethod.invoke(mPhoneServiceManager, 1, 1);
    }

    /**
     * @brief Test for notifyDialNumberFromFavorite with mFavoriteContactManager null
     */
    @Test
    public void test_notifyDialNumberFromFavorite_withFavoriteContactManagernull() throws Exception {
        Map<String, Integer> mConnectedDeviceListMap = mock(Map.class);
        setPrivateField("mConnectedDeviceListMap", mConnectedDeviceListMap);
        when(mConnectedDeviceListMap.size()).thenReturn(1);
        when(mConnectedDeviceListMap.containsValue(1)).thenReturn(true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyDialNumberFromFavorite", int.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        setPrivateField("mFavoriteContactManager", null);
        privateMethod.invoke(mPhoneServiceManager, 1, 1);
    }

    /**
     * @brief Test for notifyDialNumberFromRecent when type is favorite with ConnectedDeviceList null.
     */
    @Test
    public void test_notifyDialNumberFromRecent_connectedDeviceListNull() throws Exception {
        setPrivateField("mConnectedDeviceListMap", null);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyDialNumberFromRecent", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, 1, 1);
    }

    /**
     * @brief Test for notifyDialNumberFromRecent
     */
    @Test
    public void test_notifyDialNumberFromRecent() throws Exception {
        Map<String, Integer> mConnectedDeviceListMap = mock(Map.class);
        setPrivateField("mConnectedDeviceListMap", mConnectedDeviceListMap);
        when(mConnectedDeviceListMap.size()).thenReturn(1);
        when(mConnectedDeviceListMap.containsValue(1)).thenReturn(true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyDialNumberFromRecent", int.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        privateMethod.invoke(mPhoneServiceManager, 1, 1);
    }

    /**
     * @brief Test for notifyDialNumberFromRecent with with RecentsManager not null
     */
    @Test
    public void test_notifyDialNumberFromRecent_withRecentsManager() throws Exception {
        Map<String, Integer> mConnectedDeviceListMap = mock(Map.class);
        setPrivateField("mConnectedDeviceListMap", mConnectedDeviceListMap);
        when(mConnectedDeviceListMap.size()).thenReturn(1);
        when(mConnectedDeviceListMap.containsValue(1)).thenReturn(true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyDialNumberFromRecent", int.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        setPrivateField("mActivePhone", "BBB");
        RecentCallsManager mRecentsManager = mock(RecentCallsManager.class);
        setPrivateField("mRecentsManager", mRecentsManager);
        List<RecentData> callListItems = mock(List.class);
        when(mRecentsManager.getRecentsList("BBB",
                0, 10)).thenReturn(callListItems);
        when(callListItems.size()).thenReturn(3);
        RecentData recentData = new RecentData();
        recentData.setRecentContactNumber("CCC");
        when(callListItems.get(1)).thenReturn(recentData);
        when(callListItems.get(1).getRecentContactNumber()).thenReturn("CCC");
        privateMethod.invoke(mPhoneServiceManager, 1, 1);
    }

    /**
     * @brief Test for notifyDialNumberFromRecent with mRecentsManager null
     */
    @Test
    public void test_notifyDialNumberFromRecent_withRecentsManagernull() throws Exception {
        Map<String, Integer> mConnectedDeviceListMap = mock(Map.class);
        setPrivateField("mConnectedDeviceListMap", mConnectedDeviceListMap);
        when(mConnectedDeviceListMap.size()).thenReturn(1);
        when(mConnectedDeviceListMap.containsValue(1)).thenReturn(true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod(
                "notifyDialNumberFromRecent", int.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mVehicleModel", "Tipo");
        setPrivateField("mRecentsManager", null);
        privateMethod.invoke(mPhoneServiceManager, 1, 1);
    }

    /**
     * @brief Testcase for test getMultiPhoneSupportEnabledStatus with mDeviceService not null.
     */
    @Test
    public void test_getMultiPhoneSupportEnabledStatus_DeviceServiceNotNull() throws Exception {
        setPrivateField("mDeviceService", mDeviceService);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("getMultiPhoneSupportEnabledStatus");
        privateMethod.setAccessible(true);
        when(mDeviceService.isMultiPhoneSupportEnabled()).thenReturn(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test getMultiPhoneSupportEnabledStatus with mDeviceService null.
     */
    @Test
    public void test_getMultiPhoneSupportEnabledStatus_DeviceServiceNull() throws Exception {
        setPrivateField("mDeviceService", null);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("getMultiPhoneSupportEnabledStatus");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test getMultiPhoneSupport return true
     */
    @Test
    public void test_getMultiPhoneSupport_True() throws Exception {
        setPrivateField("mIsMultiPhoneSupportEnabled", true);
        Assert.assertTrue(mPhoneServiceManager.getMultiPhoneSupport());
    }

    /**
     * @brief Testcase for test getMultiPhoneSupport return false
     */
    @Test
    public void test_getMultiPhoneSupport_False() throws Exception {
        setPrivateField("mIsMultiPhoneSupportEnabled", false);
        Assert.assertFalse(mPhoneServiceManager.getMultiPhoneSupport());
    }

    /**
     * @brief Testcase for test isDialCallAvailable
     */
    @Test
    public void test_isDialCallAvailable() throws Exception {
       mPhoneServiceManager.isDialCallAvailable();
    }


    /**
     * @brief Testcase for test onPhoneHardKeyPressed method when phone is paired and connected.
     */
    @Test
    public void test_onPhoneHardKeyPressed() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onPhoneHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onPhoneHardKeyPressed method with connectedDeviceList not null.
     */
    @Test
    public void test_onPhoneHardKeyPressed_withConnectedDeviceList() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onPhoneHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onPhoneHardKeyPressed method with callList not null.
     */
    @Test
    public void test_onPhoneHardKeyPressed_withCallList() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onPhoneHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        CallData callData = mock(CallData.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        field.set(mCallStateManager, mCallDataList);
        when(callData.getCallStatus()).thenReturn(0);
        mCallDataList.add(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(mCallDataList);
        setPrivateField("mAudioState", 2);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onPhoneHardKeyPressed method with callList not null and call dialing.
     */
    @Test
    public void test_onPhoneHardKeyPressed_withCallListDialing() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onPhoneHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        CallData callData = mock(CallData.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        field.set(mCallStateManager, mCallDataList);
        when(callData.getCallStatus()).thenReturn(2);
        mCallDataList.add(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(mCallDataList);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onPhoneHardKeyPressed method with callList not null and call incoming.
     */
    @Test
    public void test_onPhoneHardKeyPressed_withCallListIncoming() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onPhoneHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        CallData callData = mock(CallData.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        field.set(mCallStateManager, mCallDataList);
        when(callData.getCallStatus()).thenReturn(4);
        mCallDataList.add(callData);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(mCallDataList);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onPhoneHardKeyPressed method with callList size > 1.
     */
    @Test
    public void test_onPhoneHardKeyPressed_withTwoCall() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onPhoneHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        CallData callData = mock(CallData.class);
        CallData callData1 = mock(CallData.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        field.set(mCallStateManager, mCallDataList);
        when(callData.getCallStatus()).thenReturn(0);
        mCallDataList.add(callData);
        when(callData1.getCallStatus()).thenReturn(0);
        mCallDataList.add(callData1);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(mCallDataList);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onPhoneHardKeyPressed method with callList size > 1 and deviceId not null.
     */
    @Test
    public void test_onPhoneHardKeyPressed_withTwoCallAndDeviceId() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onPhoneHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        CallData callData = mock(CallData.class);
        CallData callData1 = mock(CallData.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        field.set(mCallStateManager, mCallDataList);
        when(callData.getCallStatus()).thenReturn(0);
        when(callData.getDeviceId()).thenReturn("DDD");
        mCallDataList.add(callData);
        when(callData1.getCallStatus()).thenReturn(0);
        mCallDataList.add(callData1);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(mCallDataList);
        setPrivateField("mAudioState", 2);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test onPhoneHardKeyPressed method with callList size > 1 and no audio.
     */
    @Test
    public void test_onPhoneHardKeyPressed_withTwoCallNoAudio() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onPhoneHardKeyPressed", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceService", mDeviceService);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Intent intent = mock(Intent.class);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        when(context.getPackageManager()).thenReturn(pm);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService
                .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        CallData callData = mock(CallData.class);
        CallData callData1 = mock(CallData.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        field.set(mCallStateManager, mCallDataList);
        when(callData.getCallStatus()).thenReturn(0);
        when(callData.getDeviceId()).thenReturn("DDD");
        mCallDataList.add(callData);
        when(callData1.getCallStatus()).thenReturn(0);
        mCallDataList.add(callData1);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(mCallDataList);
        setPrivateField("mAudioState", 0);
        privateMethod.invoke(mPhoneServiceManager, EKeyAction.SHORT_PRESS);
    }

    /**
     * @brief Testcase for test getCallDataStatus method.
     */
    @Test
    public void test_getCallDataStatus() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("getCallDataStatus", List.class, int.class);
        privateMethod.setAccessible(true);
        List<CallData> callDataList = new ArrayList<>();
        CallData callData  = mock(CallData.class);
        callData.setCallStatus(0);
        callDataList.add(callData);
        privateMethod.invoke(mPhoneServiceManager, callDataList, 0);
    }

    /**
     * @brief Testcase for test sendBroadCastToAcceptIncomingCall method.
     */
    @Test
    public void test_sendBroadCastToAcceptIncomingCall() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("sendBroadCastToAcceptIncomingCall");
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test sendBroadCastToAcceptIncomingCall method with mCallStateManager null.
     */
    @Test
    public void test_sendBroadCastToAcceptIncomingCall_withCsmObjectnull() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("sendBroadCastToAcceptIncomingCall");
        privateMethod.setAccessible(true);
        setPrivateField("mCallStateManager", null);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test onVrHardKeyPressforDuvAndMx method.
     */
    @Test
    public void test_onVrHardKeyPressforDuvAndMx() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onVrHardKeyPressforDuvAndMx", int.class, boolean.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        List<CallData> callDataList = new ArrayList<>();
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        privateMethod.invoke(mPhoneServiceManager, 1, true);
    }

    /**
     * @brief Testcase for test onVrHardKeyPressforDuvAndMx method with long press.
     */
    @Test
    public void test_onVrHardKeyPressforDuvAndMx_withLongPress() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("onVrHardKeyPressforDuvAndMx", int.class, boolean.class);
        privateMethod.setAccessible(true);
        CallStateManager mCallStateManager = mock(CallStateManager.class);
        setPrivateField("mCallStateManager", mCallStateManager);
        setPrivateField("mAudioSourceIdForTomTomVr", 105);
        List<CallData> callDataList = mock(List.class);
        when(mCallStateManager.getNotifiedCallList()).thenReturn(callDataList);
        when(callDataList.size()).thenReturn(0);
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        when(mDeviceService.getConnectedDeviceList(0)).thenReturn(connectedDeviceList);
        privateMethod.invoke(mPhoneServiceManager, 3, true);
    }

    /**
     * @brief Testcase for test setCallStatusToExternalInputKey
     */
    @Test
    public void test_setCallStatusToExternalInputKeyNotNull() throws Exception {
        BluetoothHeadsetManager bluetoothHeadsetManager = Mockito
                .mock(BluetoothHeadsetManager.class);
        Field field = mPhoneServiceManager.getClass().getDeclaredField("mBluetoothHeadsetManager");
        field.setAccessible(true);
        field.set(mPhoneServiceManager, bluetoothHeadsetManager);
    }

    /**
     * @brief Testcase for test getConnectedDeviceId return non null
     */
    @Test
    public void test_getConnectedDeviceId_NotNull() throws Exception {
      //  when(mCallStateManager.getConnectedDeviceId()).thenReturn("AA:33:hh:33");
        mPhoneServiceManager.getConnectedDeviceId();
    }

    /**
     * @brief Testcase for test getConnectedDeviceId return null
     */
    @Test
    public void test_getConnectedDeviceId_Null() throws Exception {
      //  when(mCallStateManager.getConnectedDeviceId()).thenReturn(null);
        Assert.assertNull(mPhoneServiceManager.getConnectedDeviceId());
    }

    /**
     * @brief Testcase for test checkForVehicleModelYear
     */
    @Test
    public void test_checkForVehicleModel() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("checkForVehicleModel", String.class);
        privateMethod.setAccessible(true);
        VCByte modelYear = new VCByte();
        when(VehicleConfigManager.getInstance()
                .getByte(PhoneServiceConstants.PROXI_MODEL_YEAR, modelYear)).thenReturn(-1);
        privateMethod.invoke(mPhoneServiceManager, "Renegade");
        assertNotNull(privateMethod.invoke(mPhoneServiceManager, "Renegade"));
    }

    /**
     * @brief Testcase for test checkForVehicleModelYear with VehicleConfigManager instance null.
     */
    @Test
    public void test_checkForVehicleModel_withVehicleConfigManagerInstancenull() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("checkForVehicleModel", String.class);
        privateMethod.setAccessible(true);
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        privateMethod.invoke(mPhoneServiceManager, "Renegade");
        assertNotNull(privateMethod.invoke(mPhoneServiceManager, "Renegade"));
    }
    /**
     * @brief Testcase for test checkForVehicleModelYear for DT25
     */
    @Test
    public void test_checkForVehicleModel_DT25() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("checkForVehicleModel", String.class);
        privateMethod.setAccessible(true);
        VCByte modelYear = new VCByte();
        when(VehicleConfigManager.getInstance()
                .getByte(PhoneServiceConstants.PROXI_MODEL_YEAR, modelYear)).thenReturn(-1);
        privateMethod.invoke(mPhoneServiceManager, "DT");
        assertNotNull(privateMethod.invoke(mPhoneServiceManager, "DT"));
    }

    /**
     * @brief Testcase for test checkForVehicleModelYear with VehicleConfigManager instance null.
     */
    @Test
    public void test_checkForVehicleModel_withVehicleConfigManagerInstancenullDT() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("checkForVehicleModel", String.class);
        privateMethod.setAccessible(true);
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        privateMethod.invoke(mPhoneServiceManager, "DT");
        assertNotNull(privateMethod.invoke(mPhoneServiceManager, "DT"));
    }

    /*
     * @brief Testcase for test showNoPhoneConnectedPopupOnPickupCall method.
     */
    @Test
    public void test_showNoPhoneConnectedPopupOnPickupCall() throws Exception {
        Field field = mPhoneServiceManager.getClass().getDeclaredField("mDriverDistractionSate");
        field.setAccessible(true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("showNoPhoneConnectedPopupOnPickupCall", boolean.class);
        privateMethod.setAccessible(true);
        field.set(mPhoneServiceManager, PhoneConstants.JudgmentState.NOT_RESTRICTED);
        privateMethod.invoke(mPhoneServiceManager, true);
    }

    /*
     * @brief Testcase for test showNoPhoneConnectedPopupOnPickupCall method with DriverDistraction restricted.
     */
    @Test
    public void test_showNoPhoneConnectedPopupOnPickupCall_withDriverDistraction() throws Exception {
        Field field = mPhoneServiceManager.getClass().getDeclaredField("mDriverDistractionSate");
        field.setAccessible(true);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("showNoPhoneConnectedPopupOnPickupCall", boolean.class);
        privateMethod.setAccessible(true);
        field.set(mPhoneServiceManager, PhoneConstants.JudgmentState.RESTRICTED);
        privateMethod.invoke(mPhoneServiceManager, true);
    }

    /*
     * @brief Testcase for test sendBroadcastToTomTomNavi method.
     */
    @Test
    public void test_sendBroadcastToTomTomNavi() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("sendBroadcastToTomTomNavi");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneFeatureSetServiceManager", mPhoneFeatureSetServiceManager);
        setPrivateField("mIsFeatureSetServiceBonded", true);
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        when(mPhoneFeatureSetServiceManager.isProxiNaviPresenceEnabled()).thenReturn(true);
        when(mDeviceService.getActivePhone()).thenReturn("AAA");
        privateMethod.invoke(mPhoneServiceManager);
    }

    /*
     * @brief Testcase for test sendBroadcastToTomTomNavi method with proxyNavPresenceStatus false.
     */
    @Test
    public void test_sendBroadcastToTomTomNavi_withProxyNavPresenceStatus() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("sendBroadcastToTomTomNavi");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneFeatureSetServiceManager", mPhoneFeatureSetServiceManager);
        setPrivateField("mIsFeatureSetServiceBonded", true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /*
     * @brief Testcase for test sendBroadcastToTomTomNavi method with mIsFeatureSetServiceBonded false.
     */
    @Test
    public void test_sendBroadcastToTomTomNavi_withIsFeatureSetServiceBonded() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("sendBroadcastToTomTomNavi");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneFeatureSetServiceManager", mPhoneFeatureSetServiceManager);
        setPrivateField("mIsFeatureSetServiceBonded", false);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /*
     * @brief Testcase for test sendBroadcastToTomTomNavi method with mPhoneFeatureSetServiceManager null.
     */
    @Test
    public void test_sendBroadcastToTomTomNavi_withPhoneFeatureSetServiceManagernull() throws Exception {
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("sendBroadcastToTomTomNavi");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneFeatureSetServiceManager", null);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test showDriverDistractionPopup method.
     */
    @Test
    public void test_ShowDriverDistractionPopup() throws Exception {
       // setPrivateField("mPhoneServiceUtilities", mPhoneServiceUtilities);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("showDriverDistractionPopup");
        privateMethod.setAccessible(true);
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        when(context.getPackageManager()).thenReturn(pm);
        privateMethod.invoke(mPhoneServiceManager);
    }
    /**
     * @brief Testcase for test isAndroidAutoOrCarlifeActive method.
     */
    @Test
    public void test_IsAndroidAutoOrCarlifeActive() throws Exception {
        ConcurrentHashMap<String, Long> androidAutoConnectionMap = mock(ConcurrentHashMap.class);
        setPrivateField("mAndroidAutoConnectionMap", androidAutoConnectionMap);
        when(androidAutoConnectionMap.size()).thenReturn(1);
        Method privateMethod = PhoneServiceManager.class.getDeclaredMethod("isAndroidAutoOrCarlifeActive");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase for test getHfpConnectedDeviceList method.
     */
    @Test
    public void test_getHfpConnectedDeviceList() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        List<DeviceData> connectedDeviceList = mock(List.class);
        when(mDeviceService.getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE)).thenReturn(connectedDeviceList);
        mPhoneServiceManager.getHfpConnectedDeviceList();
    }

    /**
     * @brief Testcase for test getHfpConnectedDeviceList method with mDeviceService null.
     */
    @Test
    public void test_getHfpConnectedDeviceList_withDeviceServicenull() throws Exception {
        setPrivateField("mDeviceService", null);
        mPhoneServiceManager.getHfpConnectedDeviceList();
    }

    /**
     * @brief Testcase for test getPairedList method.
     */
    @Test
    public void test_getPairedList() throws Exception {
        IDeviceManagerService mDeviceService = mock(IDeviceManagerService.class);
        setPrivateField("mDeviceService", mDeviceService);
        List<DeviceData> pairedDeviceList = mock(List.class);
        when(mDeviceService.getPairedDeviceList()).thenReturn(pairedDeviceList);
        mPhoneServiceManager.getPairedList();
    }

    /**
     * @brief Testcase for test getPairedList method with mDeviceService null.
     */
    @Test
    public void test_getPairedList_withDeviceServicenull() throws Exception {
        setPrivateField("mDeviceService", null);
        mPhoneServiceManager.getPairedList();
    }

    /**
     * @brief Testcase to run notifyVehicleInfo for first time.
     */
    @Test
    public void test_notifyVehicleInfo_FirstTime() throws Exception {
        setPrivateField("mVehicleModel", null);
        VCString vcString = new VCString();
        vcString.value = "Compass";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        Assert.assertNotNull(mPhoneServiceManager.notifyVehicleInfo());
    }

    /**
     * @brief Testcase to run notifyVehicleInfo when vehicle details already fetched from VCS.
     */
    @Test
    public void test_notifyVehicleInfo_RepeatedCall() throws Exception {
        String vehicleModel = "Compass";
        setPrivateField("mVehicleModel", vehicleModel);
        VCString vcString = new VCString();
        vcString.value = vehicleModel;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        Assert.assertNotNull(mPhoneServiceManager.notifyVehicleInfo());
    }

    /**
     * @brief Testcase to run createExplicitIntent
     */
    @Test
    public void test_createExplicitIntentForBroadcast() throws Exception {
        PackageManager pm = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(pm);
        Method privateMethod = mPhoneServiceManager.getClass().getDeclaredMethod(
                "createExplicitIntentForBroadcast", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneServiceManager, "AAAA");
    }

    /**
     * @brief Testcase to run sendBroadcastToAlexa
     */
    @Test
    public void test_sendBroadcastToCloseAlexaSession() throws Exception {
        PackageManager pm = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(pm);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendBroadcastToCloseAlexaSession");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run sendBroadcastToAlexa with context null.
     */
    @Test
    public void test_sendBroadcastToCloseAlexaSession_withContextnull() throws Exception {
        setPrivateField("mContext", null);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendBroadcastToCloseAlexaSession");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }

    /**
     * @brief Testcase to run sendBroadcastToDmm
     */
    @Test
    public void test_sendBroadcastToDmm() throws Exception {
        PackageManager pm = Mockito.mock(PackageManager.class);
        setPrivateField("mContext", mContext);
        Mockito.when(mContext.getPackageManager()).thenReturn(pm);
        Method privateMethd = mPhoneServiceManager.getClass().getDeclaredMethod(
                "sendBroadcastToDmm");
        privateMethd.setAccessible(true);
        privateMethd.invoke(mPhoneServiceManager);
    }
}
