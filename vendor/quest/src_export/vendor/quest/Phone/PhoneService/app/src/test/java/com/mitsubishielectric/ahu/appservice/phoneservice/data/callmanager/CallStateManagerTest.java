/**
 * @file CallStateManagerTest.java
 * @brief Test class for CallStateManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Alen John Abraham
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;
import android.Manifest;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.UriMatcher;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import android.telecom.Call;
import android.telecom.DisconnectCause;
import android.telecom.PhoneAccountHandle;
import android.telecom.TelecomManager;
import android.util.Log;
import android.util.Pair;
import android.util.SparseArray;
import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.CallDbHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.IPhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneExternalInputKeyManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneHandlerData;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import org.apache.tools.ant.taskdefs.Length;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.experimental.categories.Categories;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Any;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.CONST_THREE;
import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.TAG;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.notNull;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
/**
 * @brief Class used to test CallStateManager */

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({PhoneAudioManager.class,CallStateManager.class, MediaPlayer.class,PhoneAudioSignalProcessingManager.class, Call.class,
        PhoneExternalInputKeyManager.class, ExternalInputKeyManager.class, PhoneServiceUtilities.class, VehicleConfigManager.class})
public class CallStateManagerTest {
    private static Pair<CallData,Call> newPair;
    /**
     * PhoneHandlerData object
     */
    @Mock
    private PhoneHandlerData mPhoneHandlerData;
    /**
     * InbandSupportManager object
     */
    @Mock
    private InbandSupportManager mInbandSupportManager;
    /**
     * Instance of Calldata
     */
    @Mock
    private CallData mPreviousCallState;
    /**
     * Instance of Handler
     */
    @Mock
    private Handler mHandler;
    /**
     * Map object for AudioDataMap
     */
    private Map<String, Integer> mAudioDataMap=new ConcurrentHashMap<>() ;
    /**
     * SparseArray object to store the pair Call, CallData using call id
     */
    private SparseArray<Pair<CallData, Call>> mIdToCallMap = new SparseArray<>();
    /**
     * HashMap to store the CallData with Telecom Call id
     */
    private Map<String, CallData> mCallDataMap=new HashMap<>();
    /**
     * HashMap to store the null CallData with Telecom Call id
     */
    private Map<String, CallData> mCallDataMapNull = null;
    /**
     * String constants for device id
     */
    private static final String DEVICE_ID = "9C:5H:CR:5T";
    /**
     * Instance of IDeviceManagerServiceStatus
     */
    @Mock
    IDeviceManagerServiceStatus mDeviceServiceStatus;
    /**
     * IPhoneServiceManager object
     */
    @Mock
    IPhoneServiceManager mPhoneServiceManager;
    /**
     * IPhoneServiceManager object
     */
    @Mock
    PhoneAudioSignalProcessingManager mPhoneAudioSignalProcessingManager;
    /**
     * CallStateManager instance
     */
    @InjectMocks
    private CallStateManager mCallStateManager;
    /**
     * Context instance
     */
    @Mock
    private Context mContext;
    /**
     * PhoneHmiListener object instance
     */
    @Mock
    private RemoteCallbackList<INotifyHMI> mRemoteCallbackList;
    /**
     * CallData object instances
     */
    @Mock
    private CallData mCallData;
    /**
     * CallData null instance
     */
    @Mock
    private CallData mCallDataNull = null;
    /**
     * ComponentName instance
     */
    @Mock
    private ComponentName mComponentName;
    /**
     * IBinder instance
     */
    @Mock
    private IBinder mIbinder;

    /**
     *  List of CallData
     */
    private List<CallData> mCallDataList = new ArrayList<>();

    /**
     * Call instance
     */
    @Mock
    private Call mCall;
    /**
     * Call instance when call is null
     */
    @Mock
    private Call mCallNull = null;
    /**
     * Call.Details object
     */
    @Mock
    private Call.Details mDetails;
    /**
     * PhoneAccountHandle object
     */
    @Mock
    private PhoneAccountHandle mPhoneAccountHandle;
    /**
     * DeviceData object
     */
    @InjectMocks
    private DeviceData mDeviceData;
    /**
     * TelecomManager object
     */
    @Mock
    private TelecomManager mTelecomManager;
    /**
     * Intent object
     */
    @Mock
    private Intent mIntent;
    /**
     * Bundle object
     */
    @Mock
    private Bundle mBundle;
    /**
     * Bundle object
     */
    @Mock
    private PackageManager mPackageManager;
    /**
     * PhoneServiceManager object
     */
    @Mock
    private PhoneServiceManager mphoneServiceManager;
    /**
     * CallDbHandler object
     */
    @Mock
    private CallDbHandler mCallDbHandler;
    /**
     * PhoneAccountHandle list object
     */
    @Mock
    private List<PhoneAccountHandle> phoneAccounts;
    /**
     * Map object for storing Incoming Call Id and Device ID
     */
    @Mock
    private final Map<String, String> mDeviceMapOnIncoming = new ConcurrentHashMap<>();

    /**
     * BluetoothHeadsetManager instance
     */
    @Mock
    BluetoothHeadsetManager mBluetoothHeadsetManager;

    /**
     * Instance of the ExternalInputKeyManager
     */
    @Mock
    ExternalInputKeyManager mInstance;

    /**
     * Instance of the PhoneExternalInputKeyManager
     */
    @InjectMocks
    PhoneExternalInputKeyManager phoneExternalInputKeyManager;

    /**
     * Instance of VehicleConfigManager class.
     */
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Object of the PhoneHardkeyState
     */
    Object mPhoneHardkeyState;

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of MediaPlayer
     */
    @Mock
    MediaPlayer mMediaPlayer;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception{

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data." +
                "PhoneExternalInputKeyManager$ExternalInputKeyListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneExternalInputKeyManager.class);
        constructor.setAccessible(true);
        PowerMockito.whenNew(innerClass).withNoArguments().thenReturn(null);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.when(ExternalInputKeyManager.getInstance()).thenReturn(mInstance);
        PowerMockito.whenNew(ExternalInputKeyManager.class).withAnyArguments().thenReturn(mInstance);
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        phoneExternalInputKeyManager = PhoneExternalInputKeyManager.getInstance(mContext);
        //mPhoneHardkeyState = createInnerClassobject("PhoneHardkeyState");
        mInstance = PowerMockito.mock(ExternalInputKeyManager.class);
        Field instance = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        instance.setAccessible(true);
        instance.set(phoneExternalInputKeyManager, mInstance);

        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleConfigManager = PowerMockito.mock(VehicleConfigManager.class);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);






        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        mAudioDataMap.put("AAA", 2);
        mAudioDataMap.put("DeviceID", 3);
        audioDataMap.set(mCallStateManager, mAudioDataMap);
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        PowerMockito.when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        Call.Details details = mock(Call.Details.class);
       // when(mCall.getDetails()).thenReturn(details);
        // when(mCall.getDetails()).thenReturn(details);
        PhoneInfotainmentStateManager phoneInfotainmentStateManager=mock(PhoneInfotainmentStateManager.class);
        //when(mPhoneServiceManager.getIsmManager()).thenReturn(phoneInfotainmentStateManager);
        Field PhoneServiceManager = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        PhoneServiceManager.setAccessible(true);
        PhoneServiceManager.set(mCallStateManager, mPhoneServiceManager);
        PowerMockito.mockStatic(PhoneAudioSignalProcessingManager.class);
        when(PhoneAudioSignalProcessingManager.getInstance()).thenReturn(mPhoneAudioSignalProcessingManager);
        mPackageManager = mock(PackageManager.class);
//        when(mContext.getPackageManager()).thenReturn(mPackageManager);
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
        when(mPackageManager.queryBroadcastReceivers(anyObject(), anyInt())).thenReturn(resolveInfoList);
        Field deviceMapOnIncoming = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(mCallStateManager, mDeviceMapOnIncoming);
    }

    /**
     * @brief Private Method used to initialize the data members in CallStateManager class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mCallStateManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mCallStateManager, value);

    }

    /**
     * @brief test case to invoke constructor CallStateManager with context null
     */
    @Test
    public void test_CallStateManager_withNull() {
        mCallStateManager = new CallStateManager(null, mRemoteCallbackList,
                mDeviceServiceStatus, mphoneServiceManager);
    }

    /**
     * @brief test case to run onCallAdded method
     */
    @Test
    public void test_onCallAdded() throws Exception {
        String deviceId = "12345";
        int status = 2;
        Call call = mock(Call.class);
        Call.Details details = mock(Call.Details.class);
       /* when(call.getDetails()).thenReturn(mDetails);
        when(details.getAccountHandle()).thenReturn(mPhoneAccountHandle);
        when(mPhoneAccountHandle.getId()).thenReturn(deviceId);
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);*/
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        mCallStateManager.onCallAdded(call);
    }

    /**
     * @brief Test case to run checkDeviceDndStatus with DeviceData as null
     */
    @Test
    public void test_checkDeviceDndStatus_withDeviceDataNotNull() throws Exception {
        Field field = DeviceData.class.getDeclaredField("mAutoReplyStatus");
        DeviceData deviceData = new DeviceData();
        field.setAccessible(true);
        boolean value = false;
        field.set(deviceData, value);
        Call call = mock(Call.class);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        PhoneAccountHandle value1 = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value1);
        when(value1.getId()).thenReturn("AAAA");
        Field field2 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field2.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field2.set(mCallStateManager, mDeviceServiceStatus);
        when(mDeviceServiceStatus.getDeviceData("AAAA")).thenReturn(deviceData);
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_HOLD);
        data.setDeviceId("DeviceId");
        mCallDataMap.put("DeviceId",data);
        setPrivateField("mCallDataMap", mCallDataMap);
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("checkDeviceDndStatus", Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, call);
    }

    /**
     * @brief Test case to run checkDeviceDndStatus with DeviceData as null
     */
    @Test
    public void test_checkDeviceDndStatus_withDeviceDataNull() throws NoSuchMethodException,
            InvocationTargetException,
            IllegalAccessException,
            RemoteException, NoSuchFieldException {
        Call call = mock(Call.class);
        DeviceData deviceDataNull = null;
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        PhoneAccountHandle value1 = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value1);
        when(value1.getId()).thenReturn("AAAA");
        Field field2 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field2.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field2.set(mCallStateManager, mDeviceServiceStatus);
        when(mDeviceServiceStatus.getDeviceData("AAAA")).thenReturn(deviceDataNull);
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("checkDeviceDndStatus", Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, call);
    }

    /**
     * @brief Test case to run sendAutoReplyMessage with DeviceData as null
     */
    @Test
    public void test_sendAutoReplyMessage() throws NoSuchMethodException,
            InvocationTargetException,
            IllegalAccessException,
            RemoteException {
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("sendAutoReplyMessage", DeviceData.class, Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, null, null);
    }

    /**
     * @brief Test case to run checkDeviceAutoReplyStatus with AutoReplyStatus as true
     */
    @Test
    public void test_checkDeviceAutoReplyStatus_autoReplyStatusTrue() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("checkDeviceAutoReplyStatus", DeviceData.class, Call.class);
        method.setAccessible(true);
        mDeviceData = new DeviceData();
        mCall = mock(Call.class);
        mDeviceData.setAutoReplyStatus(true);
        for(int i= 1; i<=4; i++) {
            mDeviceData.setAutoReplyOption(i);
            method.invoke(mCallStateManager, mDeviceData, mCall);
        }
        //verify(mTelecomManager, times(0)).silenceRinger();
    }

    /**
     * @brief Test case to run checkDeviceAutoReplyStatus with AutoReplyStatus as true
     */
    @Test
    public void test_checkDeviceAutoReplyStatus_deviceDataNull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        mDeviceData = null;
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("checkDeviceAutoReplyStatus", DeviceData.class, Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, mDeviceData, mCall);
    }

    /**
     * @brief Test case to run checkDeviceAutoReplyStatus with AutoReplyStatus as false
     */
    @Test
    public void test_checkDeviceAutoReplyStatus_autoReplyStatusFalse() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("checkDeviceAutoReplyStatus", DeviceData.class, Call.class);
        method.setAccessible(true);
        Field field = DeviceData.class.getDeclaredField("mAutoReplyStatus");
        DeviceData deviceData = new DeviceData();
        field.setAccessible(true);
        boolean value = false;
        field.set(deviceData, value);
        Call call = mock(Call.class);
        //mDeviceData.setAutoReplyStatus(false);
        method.invoke(mCallStateManager, deviceData, call);
    }

    /**
     * @brief Test case to run getDeviceDataFromCall
     */
    @Test
    public void test_getDeviceDataFromCall() throws NoSuchMethodException,
            InvocationTargetException,
            IllegalAccessException, NoSuchFieldException, RemoteException {
        Call call = mock(Call.class);
        DeviceData deviceData = new DeviceData();
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value);
        when(value.getId()).thenReturn("AAAA");
        Field field2 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field2.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field2.set(mCallStateManager, mDeviceServiceStatus);
        when(mDeviceServiceStatus.getDeviceData("AAAA")).thenReturn(deviceData);
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("getDeviceDataFromCall", Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, call);
    }

    /**
     * @brief Test case to run getDeviceDataFromCall with deviceId null
     */
    @Test
    public void test_getDeviceDataFromCall_withDeviceIdnull() throws NoSuchMethodException,
            InvocationTargetException,
            IllegalAccessException, NoSuchFieldException, RemoteException {
        Call call = mock(Call.class);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value);
        when(value.getId()).thenReturn(null);
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("getDeviceDataFromCall", Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, call);
    }

    /**
     * @brief Method to run broadcastMessageIntent with null parameters
     */
    @Test
    public void test_broadcastMessageIntent_withDeviceIdNull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        String message = "message";
        String deviceId = "12345";
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("broadcastMessageIntent",
                        String.class, Call.class, String.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, deviceId, mCall, message);
    }

    /**
     * @brief Method to run broadcastMessageIntent with parameters not null
     */
    @Test
    public void test_broadcastMessageIntent_parametersNotNull() throws Exception {
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("broadcastMessageIntent",
                        String.class, Call.class, String.class);
        method.setAccessible(true);
        Call call = mock(Call.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        method.invoke(mCallStateManager, "AAAA", call, "BBBB");
    }

    /**
     * @brief test case to run isIncomingCallStatusChanged
     */
    @Test
    public void test_isIncomingCallStatusChanged() throws Exception {
        CallData callData = mock(CallData.class);
        Method method = mCallStateManager.getClass().getDeclaredMethod("isIncomingCallStatusChanged", CallData.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData);
        when(callData.getTelecomCallId()).thenReturn("AAAA");
        setPrivateField("mCallDataList", mCallDataList);
        method.invoke(mCallStateManager, callData);
    }

    /**
     * @brief test case to run switchAudioFocus
     */
    @Test
    public void test_switchAudioFocus() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        mCallStateManager.switchAudioFocus(70);
    }

    /**
     * @brief test case to run switchAudioFocus with sourceId 70.
     */
    @Test
    public void test_switchAudioFocus_withSourceId() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        PhoneInfotainmentStateManager phoneInfotainmentStateManager=mock(PhoneInfotainmentStateManager.class);
        when(phoneServiceManager.getIsmManager()).thenReturn(phoneInfotainmentStateManager);
        when(phoneInfotainmentStateManager.getAudioMode()).thenReturn(true);
        mCallStateManager.switchAudioFocus(70);
    }

    /**
     * @brief test case to run switchAudioFocus with AudioState connected.
     */
    @Test
    public void test_switchAudioFocus_withAudioState() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        PhoneInfotainmentStateManager phoneInfotainmentStateManager=mock(PhoneInfotainmentStateManager.class);
        when(phoneServiceManager.getIsmManager()).thenReturn(phoneInfotainmentStateManager);
        when(phoneInfotainmentStateManager.getAudioMode()).thenReturn(true);
        Field field1 = CallStateManager.class.getDeclaredField("mAudioState");
        field1.setAccessible(true);
        int mAudioState = 2;
        field1.set(mCallStateManager, mAudioState);
        mCallStateManager.switchAudioFocus(72);
    }

    /**
     * @brief test case to run switchAudioFocus with AudioMode false.
     */
    @Test
    public void test_switchAudioFocus_withAudioModeFalse() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        PhoneInfotainmentStateManager phoneInfotainmentStateManager=mock(PhoneInfotainmentStateManager.class);
        when(phoneServiceManager.getIsmManager()).thenReturn(phoneInfotainmentStateManager);
        when(phoneInfotainmentStateManager.getAudioMode()).thenReturn(false);
        mCallStateManager.switchAudioFocus(72);
    }

    /**
     * @brief test case to run onCallRemoved
     */
    @Test
    public void test_onCallRemoved() throws Exception {
        Call call = mock(Call.class);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        mCallStateManager.onCallRemoved(call);
    }

    /**
     * @brief test case to run terminateCall with callData
     */
    @Test
    public void test_terminateCall_withParameterNotNull() throws Exception {
        Call call = mock(Call.class);
        CallData callData = mock(CallData.class);
        setPrivateField("mIdToCallMap", mIdToCallMap);
        when(callData.getCallId()).thenReturn(1);
        Pair<CallData,Call> newPair1 = new Pair<>(callData,call);
        mIdToCallMap=mock(SparseArray.class);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        when(mIdToCallMap.get(1)).thenReturn(newPair1);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        mCallStateManager.terminateCall(callData);
    }

    /**
     * @brief test case to run terminateCall with call null
     */
    @Test
    public void test_terminateCall_withCallnull() throws Exception {
        CallData callData1 = mock(CallData.class);
        setPrivateField("mIdToCallMap", mIdToCallMap);
        when(callData1.getCallId()).thenReturn(1);
        mIdToCallMap=mock(SparseArray.class);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        mCallStateManager.terminateCall(callData1);
    }

    /**
     * @brief test case to run terminateCall with null params
     */
    @Test
    public void test_terminateCall_withNull() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        mCallStateManager.terminateCall(null);
    }

    /**
     * @brief test case to run acceptIncomingCall
     */
    @Test
    public void test_acceptIncomingCall() throws Exception {
        CallData callData1 = mock(CallData.class);
        mCallStateManager.acceptIncomingCall(callData1);
    }

    /**
     * @brief test case to run acceptIncomingCall with call
     */
    @Test
    public void test_acceptIncomingCall_withValidCall() throws Exception {
        CallData callData1 = mock(CallData.class);
        Call call1 = mock(Call.class);
        setPrivateField("mIdToCallMap", mIdToCallMap);
        when(callData1.getCallId()).thenReturn(1);
        Pair<CallData,Call> newPair1 = new Pair<>(callData1,call1);
        mIdToCallMap=mock(SparseArray.class);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        when(mIdToCallMap.get(1)).thenReturn(newPair1);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        mCallStateManager.acceptIncomingCall(callData1);
    }

    /**
     * @brief test case to run rejectIncomingCall
     */
    @Test
    public void test_rejectIncomingCall() throws Exception {
        CallData callData1 = mock(CallData.class);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        mCallStateManager.rejectIncomingCall(callData1);
    }

    /**
     * @brief test case to run rejectIncomingCall with parameter null.
     */
    @Test
    public void test_rejectIncomingCall_callDataNull() throws Exception {
        mCallStateManager.rejectIncomingCall(null);
    }

    /**
     * @brief test case to run acceptIncomingCall with null parameters
     */
    @Test
    public void test_acceptIncomingCall_withNull() throws Exception {
        mCallStateManager.acceptIncomingCall(null);
    }

    /**
     * @brief test case to run holdCall
     */
    @Test
    public void test_holdCall() throws Exception {
        CallData callData1 = mock(CallData.class);
        Call call1 = mock(Call.class);
        setPrivateField("mIdToCallMap", mIdToCallMap);
        when(callData1.getCallId()).thenReturn(1);
        Pair<CallData,Call> newPair1 = new Pair<>(callData1,call1);
        mIdToCallMap=mock(SparseArray.class);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        when(mIdToCallMap.get(1)).thenReturn(newPair1);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        mCallStateManager.holdCall(callData1);
    }

    /**
     * @brief test case to run holdCall with call null
     */
    @Test
    public void test_holdCall_withCallnull() throws Exception {
        CallData callData1 = mock(CallData.class);
        setPrivateField("mIdToCallMap", mIdToCallMap);
        when(callData1.getCallId()).thenReturn(1);
        mIdToCallMap=mock(SparseArray.class);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        mCallStateManager.holdCall(callData1);
    }

    /**
     * @brief test case to run holdCall with null parameters
     */
    @Test
    public void test_holdCall_withNull() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        mCallStateManager.holdCall(null);
    }

    /**
     * @brief test case to run unHoldCall
     */
    @Test
    public void test_unHoldCall() throws Exception {
        CallData callData1 = mock(CallData.class);
        Call call1 = mock(Call.class);
        setPrivateField("mIdToCallMap", mIdToCallMap);
        when(callData1.getCallId()).thenReturn(1);
        Pair<CallData,Call> newPair1 = new Pair<>(callData1,call1);
        mIdToCallMap=mock(SparseArray.class);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        when(mIdToCallMap.get(1)).thenReturn(newPair1);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        mCallStateManager.unHoldCall(callData1);
    }

    /**
     * @brief test case to run unHoldCall with call null
     */
    @Test
    public void test_unHoldCall_withCallnull() throws Exception {
        CallData callData1 = mock(CallData.class);
        setPrivateField("mIdToCallMap", mIdToCallMap);
        when(callData1.getCallId()).thenReturn(1);
        mIdToCallMap=mock(SparseArray.class);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        mCallStateManager.unHoldCall(callData1);
    }

    /**
     * @brief test case to run unHoldCall with null parameters
     */
    @Test
    public void test_unHoldCall_withNull() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        mCallStateManager.unHoldCall(null);
    }

    /**
     * @brief test case to run makeConference
     */
    @Test
    public void test_makeConference() throws Exception {
        CallData callData1 = mock(CallData.class);
        CallData callData2 = mock(CallData.class);
        mCallStateManager.makeConference(callData1, callData2);
    }

    /**
     * @brief test case to run makeConference with call
     */
    @Test
    public void test_makeConference_withValidCall() throws Exception {
        CallData callData1 = mock(CallData.class);
        CallData callData2 = mock(CallData.class);
        Call call1 = mock(Call.class);
        Call call2 = mock(Call.class);
        setPrivateField("mIdToCallMap", mIdToCallMap);
        when(callData1.getCallId()).thenReturn(1);
        when(callData2.getCallId()).thenReturn(2);
        Pair<CallData,Call> newPair1 = new Pair<>(callData1,call1);
        Pair<CallData,Call> newPair2 = new Pair<>(callData2,call2);
        mIdToCallMap=mock(SparseArray.class);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        when(mIdToCallMap.get(1)).thenReturn(newPair1);
        when(mIdToCallMap.get(2)).thenReturn(newPair2);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        mCallStateManager.makeConference(callData1, callData2);
    }

    /**
     * @brief test case to run makeConference with null parameters
     */
    @Test
    public void test_makeConference_withNull() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        mCallStateManager.makeConference(null, null);
    }

    /**
     * @brief test case to run setMuteStatus
     */
    @Test
    public void test_setMuteStatus() throws Exception {
        PhoneAudioSignalProcessingManager mPhoneAudioSignalProcessingManager = mock(PhoneAudioSignalProcessingManager.class);
        setPrivateField("mPhoneAudioSignalProcessingManager", mPhoneAudioSignalProcessingManager);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Field field1 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field1.setAccessible(true);
        field1.set(mCallStateManager, mDeviceServiceStatus);
        mCallStateManager.setMuteStatus(true);
    }

    /**
     * @brief test case to run getAudioState
     */
    @Test
    public void test_getAudioState() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
    }

    /**
     * @brief test case to run getAudioState with null parameters
     */
    @Test
    public void test_getAudioState_withNull() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
    }

    /**
     * @brief test case to run connectAudio
     */
    @Test
    public void test_connectAudio() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
    }
    /**
     * @brief test case to run connectAudio with null parameters
     */
    @Test
    public void test_connectAudio_withNull() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
    }

    /**
     *
     * @brief test case to run disconnectAudio
     */
    @Test
    public void test_disconnectAudio() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
    }

    /**
     * @brief test case to run disconnectAudio with null parameters
     */
    @Test
    public void test_disconnectAudio_withNull() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
    }
    /**
     * @brief test case to run dial method with empty params
     */
    @Test
    public void test_dial_withEmpty() throws Exception {
        String number = "";
        String deviceAddress = "";
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        mCallStateManager.dial(number, deviceAddress);
    }

    /**
     *
     * @brief test case to run dial method with all null params
     */
    @Test
    public void test_dial_withNull() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        mCallStateManager.dial(null, null);
    }

    /**
     * @brief test case to run dial method with device address is null.
     */
    @Test
    public void test_dial_withFirstNull() throws Exception {
        String number = "";
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        mCallStateManager.dial(number, null);
    }

    /**
     * @brief test case to run dial method with number param is null.
     */
    @Test
    public void test_dial_withSecondNull() throws Exception {
        String deviceAddress = "";
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        mCallStateManager.dial(null, deviceAddress);
    }
    /**
     *
     * @brief test case to run playDtmfTone method
     */
    @Test
    public void test_playDtmfTone() {
        CallData callData = mock(CallData.class);
        mCallStateManager.playDtmfTone(callData, '5');
    }

    /**
     *
     * @brief test case to run playDtmfTone method with call
     */
    @Test
    public void test_playDtmfTone_withCall() throws Exception {
        CallData callData = mock(CallData.class);
        Call call1 = mock(Call.class);
        setPrivateField("mIdToCallMap", mIdToCallMap);
        when(callData.getCallId()).thenReturn(1);
        Pair<CallData,Call> newPair1 = new Pair<>(callData, call1);
        mIdToCallMap=mock(SparseArray.class);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        when(mIdToCallMap.get(1)).thenReturn(newPair1);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        mCallStateManager.playDtmfTone(callData, '5');
    }

    /**
     *
     * @brief test case to run playDtmfTone method with callData null
     */
    @Test
    public void test_playDtmfTone_callDatanull() {
        mCallStateManager.playDtmfTone(null, '5');
    }

    /**
     * @brief test case to get list for hmi.
     */
    @Test
    public void test_getCallListForHmi() throws Exception {
        Map<String, String> mdeviceMapOnIncoming=mock(ConcurrentHashMap.class);
        Field deviceMapOnIncoming = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(mCallStateManager, mdeviceMapOnIncoming);
        CallData callData=mock(CallData.class);
        CallData callData1=mock(CallData.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(1);
        when(callData1.getIsConference()).thenReturn(true);
        when(callData.getCallId()).thenReturn(2);
        when(callData.getIsConference()).thenReturn(true);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(3);
        mCallDataMap=mock(HashMap.class);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData1);
        mCallDataList.add(callData);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        when(callData1.getIsConference()).thenReturn(true);
        //when(mCallStateManager.isCallAvailableOnBothPhones(mCallDataList, false)).thenReturn(Boolean.valueOf("true"));
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallListForHmi");
        method.setAccessible(true);
        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        mAudioDataMap.put("AAAA", 2);
        mAudioDataMap.put("DDDD", 3);
        audioDataMap.set(mCallStateManager, mAudioDataMap);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case to get list for hmi with call status terminated.
     */
    @Test
    public void test_getCallListForHmi_withCallStatusTerminated() throws Exception {
        Map<String, String> mdeviceMapOnIncoming=mock(ConcurrentHashMap.class);
        Field deviceMapOnIncoming = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(mCallStateManager, mdeviceMapOnIncoming);
        CallData callData=mock(CallData.class);
        CallData callData1=mock(CallData.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(1);
        when(callData1.getIsConference()).thenReturn(true);
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_TERMINATED);
        when(callData.getCallId()).thenReturn(2);
        when(callData.getIsConference()).thenReturn(true);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(3);
        mCallDataMap=mock(HashMap.class);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData1);
        mCallDataList.add(callData);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        when(callData1.getIsConference()).thenReturn(true);
        //when(mCallStateManager.isCallAvailableOnBothPhones(mCallDataList, false)).thenReturn(Boolean.valueOf("true"));
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallListForHmi");
        method.setAccessible(true);
        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        mAudioDataMap.put("AAAA", 2);
        mAudioDataMap.put("DDDD", 3);
        audioDataMap.set(mCallStateManager, mAudioDataMap);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case to get list for hmi with both call incoming
     */
    @Test
    public void test_getCallListForHmi_withBothIncomingCall() throws Exception {
        Map<String, String> mdeviceMapOnIncoming=mock(ConcurrentHashMap.class);
        Field deviceMapOnIncoming = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(mCallStateManager, mdeviceMapOnIncoming);
        CallData callData=mock(CallData.class);
        CallData callData1=mock(CallData.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(1);
        when(callData1.getIsConference()).thenReturn(true);
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        when(callData.getCallId()).thenReturn(2);
        when(callData.getIsConference()).thenReturn(true);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        mCallDataMap=mock(HashMap.class);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData1);
        mCallDataList.add(callData);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        when(callData1.getIsConference()).thenReturn(true);
        //when(mCallStateManager.isCallAvailableOnBothPhones(mCallDataList, false)).thenReturn(Boolean.valueOf("true"));
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallListForHmi");
        method.setAccessible(true);
        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        mAudioDataMap.put("AAAA", 2);
        mAudioDataMap.put("DDDD", 3);
        audioDataMap.set(mCallStateManager, mAudioDataMap);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case to get list for hmi with both call incoming and device connected
     */
    @Test
    public void test_getCallListForHmi_withBothIncomingCallAndDeviceConnected() throws Exception {
        Map<String, String> mdeviceMapOnIncoming=mock(ConcurrentHashMap.class);
        Field deviceMapOnIncoming = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(mCallStateManager, mdeviceMapOnIncoming);
        CallData callData=mock(CallData.class);
        CallData callData1=mock(CallData.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(1);
        when(callData1.getIsConference()).thenReturn(true);
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        when(callData.getCallId()).thenReturn(2);
        when(callData.getIsConference()).thenReturn(true);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getTelecomCallId()).thenReturn("AA");
        when(callData.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        mCallDataMap=mock(HashMap.class);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData1);
        mCallDataList.add(callData);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        when(callData1.getIsConference()).thenReturn(true);
        //when(mCallStateManager.isCallAvailableOnBothPhones(mCallDataList, false)).thenReturn(Boolean.valueOf("true"));
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallListForHmi");
        method.setAccessible(true);
        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        mAudioDataMap.put("AAAA", 2);
        mAudioDataMap.put("DDDD", 3);
        audioDataMap.set(mCallStateManager, mAudioDataMap);
        Field field = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        field.setAccessible(true);
        HashMap<String, Long> mDeviceConnectionMap = mock(HashMap.class);
        field.set(mCallStateManager, mDeviceConnectionMap);
        when(mDeviceConnectionMap.containsKey("AAAA")).thenReturn(true);
        Field field1 = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        field1.setAccessible(true);
        Map<String, CallData> mNotifiedCallList = mock(Map.class);
        field1.set(mCallStateManager, mNotifiedCallList);
        when(mNotifiedCallList.containsKey("AA")).thenReturn(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case to get list for hmi with no call in one device
     */
    @Test
    public void test_getCallListForHmi_withNoCall() throws Exception {
        Map<String, String> mdeviceMapOnIncoming=mock(ConcurrentHashMap.class);
        Field deviceMapOnIncoming = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(mCallStateManager, mdeviceMapOnIncoming);
        CallData callData=mock(CallData.class);
        CallData callData1=mock(CallData.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(1);
        when(callData1.getIsConference()).thenReturn(true);
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        when(callData.getCallId()).thenReturn(2);
        when(callData.getIsConference()).thenReturn(true);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(CallData.CALL_STATE_TERMINATED);
        mCallDataMap=mock(HashMap.class);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData1);
        mCallDataList.add(callData);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        when(callData1.getIsConference()).thenReturn(true);
        //when(mCallStateManager.isCallAvailableOnBothPhones(mCallDataList, false)).thenReturn(Boolean.valueOf("true"));
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallListForHmi");
        method.setAccessible(true);
        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        mAudioDataMap.put("AAAA", 2);
        mAudioDataMap.put("DDDD", 3);
        audioDataMap.set(mCallStateManager, mAudioDataMap);

        Field field = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        field.setAccessible(true);
        HashMap<String, Long> mDeviceConnectionMap = mock(HashMap.class);
        field.set(mCallStateManager, mDeviceConnectionMap);
        when(mDeviceConnectionMap.containsKey("AAAA")).thenReturn(true);
        Field field1 = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        field1.setAccessible(true);
        Map<String, CallData> mNotifiedCallList = mock(Map.class);
        field1.set(mCallStateManager, mNotifiedCallList);
        when(mNotifiedCallList.containsKey("AA")).thenReturn(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case to run updateCallStatusMap method
     */
    @Test
    public void test_updateCallStatusMap() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("updateCallStatusMap", List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        mCallDataList.add(data);
        method.invoke(mCallStateManager, mCallDataList);
    }
    /**
     * @brief test case to run updateCallStatusMap method when PhoneServiceManager object is not empty
     */
    @Test
    public void test_updateCallStatusMap_withPhoneServiceManager() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("updateCallStatusMap", List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        mCallDataList.add(data);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        method.invoke(mCallStateManager, mCallDataList);
    }
    /**
     * @brief test case to run getCallDataStatus method
     */
    @Test
    public void test_getCallDataStatusMap() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallDataStatus", List.class, int.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        data.setCallStatus(0);
        mCallDataList.add(data);
        method.invoke(mCallStateManager, mCallDataList, 0);
    }

    /**
     * @brief test case to run getCallDataStatus method with deviceId null
     */
    @Test
    public void test_getCallDataStatus_deviceIdNull() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallDataStatus", List.class, int.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        data.setCallStatus(CallData.CALL_STATE_ACTIVE);
        mCallDataList.add(data);
        method.invoke(mCallStateManager, mCallDataList, CallData.CALL_STATE_ACTIVE);
    }

    /**
     * @brief test case to run getCallDataStatus method with CallStatus Incoming
     */
    @Test
    public void test_getCallDataStatusMap_withCallStatusIncoming() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallDataStatusMap", String.class, List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();

        CallData callData1=mock(CallData.class);
        CallData callData2=mock(CallData.class);
        callData1.setDeviceId("DDDD");
        callData2.setDeviceId("DDDD");
        callData1.setCallStatus(CallData.CALL_STATE_INCOMING);
        callData2.setCallStatus(CallData.CALL_STATE_ACTIVE);

        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        when(callData2.getDeviceId()).thenReturn("DDDD");
        when(callData2.getCallStatus()).thenReturn(CallData.CALL_STATE_ACTIVE);
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        method.invoke(mCallStateManager, "DDDD", mCallDataList);
    }

    /**
     * @brief test case to run getCallDataStatus method with CallStatus Dialing
     */
    @Test
    public void test_getCallDataStatusMap_withCallStatusDialing() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallDataStatusMap", String.class, List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();

        CallData callData1=mock(CallData.class);
        CallData callData2=mock(CallData.class);
        callData1.setDeviceId("DDDD");
        callData2.setDeviceId("DDDD");
        callData1.setCallStatus(CallData.CALL_STATE_DIALING);
        callData2.setCallStatus(CallData.CALL_STATE_ACTIVE);

        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_DIALING);
        when(callData2.getDeviceId()).thenReturn("DDDD");
        when(callData2.getCallStatus()).thenReturn(CallData.CALL_STATE_ACTIVE);
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        method.invoke(mCallStateManager, "DDDD", mCallDataList);
    }

    /**
     * @brief test case to run getCallDataStatus method with CallStatus Hold
     */
    @Test
    public void test_getCallDataStatusMap_withCallStatusHold() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallDataStatusMap", String.class, List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();

        CallData callData1=mock(CallData.class);
        CallData callData2=mock(CallData.class);
        callData1.setDeviceId("DDDD");
        callData2.setDeviceId("DDDD");
        callData1.setCallStatus(CallData.CALL_STATE_HOLD);
        callData2.setCallStatus(CallData.CALL_STATE_ACTIVE);

        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_HOLD);
        when(callData2.getDeviceId()).thenReturn("DDDD");
        when(callData2.getCallStatus()).thenReturn(CallData.CALL_STATE_ACTIVE);
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        method.invoke(mCallStateManager, "DDDD", mCallDataList);
    }

    /**
     * @brief test case to run getCallDataStatus method with no call
     */
    @Test
    public void test_getCallDataStatusMap_withNoCall() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallDataStatusMap", String.class, List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();

        CallData callData1=mock(CallData.class);
        CallData callData2=mock(CallData.class);
        callData1.setDeviceId("DDDD");
        callData2.setDeviceId("DDDD");

        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData2.getDeviceId()).thenReturn("DDDD");
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        method.invoke(mCallStateManager, "DDDD", mCallDataList);
    }

    /**
     * @brief test case to run getCallDataStatus method with call Status empty
     */
    @Test
    public void test_getCallDataStatusMap_withCallStatusEmpty() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallDataStatusMap", String.class, List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData2=mock(CallData.class);
        mCallDataList.add(callData2);
        method.invoke(mCallStateManager, "DDDD", mCallDataList);
    }

    /**
     * @brief test case to run getCallDataStatus method with deviceId null
     */
    @Test
    public void test_getCallDataStatusMap_withDeviceIdnull() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallDataStatusMap", String.class, List.class);
        method.setAccessible(true);
        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData2=mock(CallData.class);
        mCallDataList.add(callData2);
        method.invoke(mCallStateManager, null, mCallDataList);
    }

    /**
     * @brief test case to run getHfpConnectedDeviceIdList method
     */
    @Test
    public void test_getHfpConnectedDeviceIdList() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getHfpConnectedDeviceIdList");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }
    /**
     * @brief test case to run getCallStatus method
     */
    @Test
    public void test_convertCallStatusToString() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("convertCallStatusToString", int.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, 2);
    }

    /**
     * @brief test case to run getCallStatus method with active call
     */
    @Test
    public void test_convertCallStatusToString_withActiveCall() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("convertCallStatusToString", int.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, 0);
    }

    /**
     * @brief test case to run getCallStatus method with incoming call
     */
    @Test
    public void test_convertCallStatusToString_withIncomingCall() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("convertCallStatusToString", int.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, 4);
    }

    /**
     * @brief test case to run getCallStatus method with hold call
     */
    @Test
    public void test_convertCallStatusToString_withHoldCall() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("convertCallStatusToString", int.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, 8);
    }

    /**
     * @brief test case to run getCallStatus method with no call
     */
    @Test
    public void test_convertCallStatusToString_withNoCall() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("convertCallStatusToString", int.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, 1);
    }

    /**
     * @brief test case to run isValid method with callData empty
     */
    @Test
    public void test_isValid_withCallDataEmpty() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("isValid", CallData.class);
        method.setAccessible(true);
        CallData callData2=mock(CallData.class);
        method.invoke(mCallStateManager, callData2);
    }

    /**
     * @brief test case to run isValid method
     */
    @Test
    public void test_isValid() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("isValid", CallData.class);
        method.setAccessible(true);
        CallData callData2=mock(CallData.class);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataMap=mock(HashMap.class);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        callData2.setDeviceId("DDDD");
        mCallDataList.add(callData2);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        when(callData2.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        method.invoke(mCallStateManager, callData2);
    }

    /**
     * @brief test case to run isValid method with incoming call count two
     */
    @Test
    public void test_isValid_withTwoIncomingCall() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("isValid", CallData.class);
        method.setAccessible(true);
        CallData callData2=mock(CallData.class);
        CallData callData1=mock(CallData.class);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataMap=mock(HashMap.class);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        callData2.setDeviceId("DDDD");
        callData2.setDeviceId("DDDD");
        mCallDataList.add(callData2);
        mCallDataList.add(callData1);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        when(callData2.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        method.invoke(mCallStateManager, callData2);
    }

    /**
     * @brief test case to run isValid method with no incoming call
     */
    @Test
    public void test_isValid_withNoIncomingCall() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("isValid", CallData.class);
        method.setAccessible(true);
        CallData callData2=mock(CallData.class);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataMap=mock(HashMap.class);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        callData2.setDeviceId("DDDD");
        mCallDataList.add(callData2);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        //when(callData2.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        method.invoke(mCallStateManager, callData2);
    }

    /**
     * @brief test case to run isAudioChangedForValidDevice method with callData empty
     */
    @Test
    public void test_isAudioChangedForValidDevice() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("isAudioChangedForValidDevice", List.class, String.class);
        method.setAccessible(true);
        CallData callData2=mock(CallData.class);
        callData2.setDeviceId("DDDD");
        callData2.setCallStatus(CallData.CALL_STATE_ACTIVE);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData2);
        when(callData2.getCallStatus()).thenReturn(CallData.CALL_STATE_ACTIVE);
        when(callData2.getDeviceId()).thenReturn("DDDD");
        method.invoke(mCallStateManager, mCallDataList, "DDDD");
    }

    /**
     * @brief test case to run isAudioChangedForValidDevice method with call terminated.
     */
    @Test
    public void test_isAudioChangedForValidDevice_withCallTerminated() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("isAudioChangedForValidDevice", List.class, String.class);
        method.setAccessible(true);
        CallData callData2=mock(CallData.class);
        callData2.setDeviceId("DDDD");
        callData2.setCallStatus(CallData.CALL_STATE_TERMINATED);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData2);
        when(callData2.getCallStatus()).thenReturn(CallData.CALL_STATE_TERMINATED);
        when(callData2.getDeviceId()).thenReturn("DDDD");
        method.invoke(mCallStateManager, mCallDataList, "DDDD");
    }

    /**
     * @brief test case to run isAudioChangedForValidDevice method with callDataList null.
     */
    @Test
    public void test_isAudioChangedForValidDevice_withCallDataListNull() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("isAudioChangedForValidDevice", List.class, String.class);
        method.setAccessible(true);
        //CallData callData2=mock(CallData.class);
        List<CallData> mCallDataList = new ArrayList<>();
        //mCallDataList.add(callData2);
        method.invoke(mCallStateManager, null, "DDDD");
    }

    /**
     * @brief test case to run abandonAudioRequest method
     */
    @Test
    public void test_abandonAudioRequest() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("abandonAudioRequest", int.class, int.class);
        method.setAccessible(true);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        method.invoke(mCallStateManager, 1, 1);
    }

    /**
     * @brief test case to run abandonAudioRequest method with LatestInterruptId Invalid
     */
    @Test
    public void test_abandonAudioRequest_withLatestInterruptIdInvalid() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("abandonAudioRequest", int.class, int.class);
        method.setAccessible(true);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        method.invoke(mCallStateManager, 1, -1);
    }

    /**
     * @brief test case to run abandonAudioRequest method with both InterruptId Invalid
     */
    @Test
    public void test_abandonAudioRequest_withBothInterruptIdInvalid() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("abandonAudioRequest", int.class, int.class);
        method.setAccessible(true);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        method.invoke(mCallStateManager, -1, -1);
    }

    /**
     * @brief test case to run abandonAudioRequest method with mPhoneAudioManager null
     */
    @Test
    public void test_abandonAudioRequest_withAudioManagerNull() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("abandonAudioRequest", int.class, int.class);
        method.setAccessible(true);
        when(PhoneAudioManager.getInstance()).thenReturn(null);
        method.invoke(mCallStateManager, 1, 1);
    }

    /**
     * @brief test case for createConferenceCallMap method.
     */
    @Test
    public void test_createConferenceCallMap() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_ACTIVE);
        data.setDeviceId("AAA");
        data.setHasParent(true);
        data.setIsConference(true);
        mCallDataMap.put("AAA",data);
        Field field = mCallStateManager.getClass().getDeclaredField("mCallDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataMap);

        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("createConferenceCallMap");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case for createConferenceCallMap method with no conference call.
     */
    @Test
    public void test_createConferenceCallMap_withNoConferenceCall() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_ACTIVE);
        data.setDeviceId("AAA");
        mCallDataMap.put("AAA",data);
        Field field = mCallStateManager.getClass().getDeclaredField("mCallDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataMap);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("createConferenceCallMap");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for getConfCallData method.
     */
    @Test
    public void test_getConfCallData() throws NoSuchMethodException
            , InvocationTargetException, IllegalAccessException {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("getConfCallData");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for getNumberFromCallObject method.
     */
    @Test
    public void test_getNumberFromCallObject() throws NoSuchMethodException,
            InvocationTargetException
            , IllegalAccessException {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("getNumberFromCallObject", Call.class);
        method.setAccessible(true);
        Call call = mock(Call.class);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        Assert.assertNotNull(method.invoke(mCallStateManager, call));
    }

    /**
     * @brief testcase for getNumberFromCallObject method with call details null.
     */
    @Test
    public void test_getNumberFromCallObject_withCallDetailsNull() throws NoSuchMethodException,
            InvocationTargetException
            , IllegalAccessException {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("getNumberFromCallObject", Call.class);
        method.setAccessible(true);
        Call call = mock(Call.class);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(null);
        Assert.assertNotNull(method.invoke(mCallStateManager, call));
    }

    /**
     * @brief testcase for getCallObjectFromCallData method.
     */
    @Test
    public void test_getCallObjectFromCallData() throws NoSuchMethodException,
            InvocationTargetException
            , IllegalAccessException {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("getCallObjectFromCallData", CallData
                        .class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, mCallData);
    }
    /**
     *
     * @brief testcase for getCallStatusForCallData method.
     */
    @Test
    public void test_getCallStatusForCallData() throws NoSuchMethodException,
            InvocationTargetException
            , IllegalAccessException {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("getCallStatusForCallData", int
                        .class);
        method.setAccessible(true);
        for (int i = 0; i < 12; i++)
            Assert.assertNotNull(method.invoke(mCallStateManager, i));
    }
    /**
     * @brief testcase for broadcastCallStatusChanged method.
     */
    @Test
    public void test_broadcastCallStatusChanged() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("broadcastCallStatusChanged");
        method.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        setPrivateField("mDeviceServiceStatus", mDeviceServiceStatus);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for isDialFeatureAvailable method.
     */
    @Test
    public void test_isDialFeatureAvailable() throws Exception {
        Assert.assertEquals(true, mCallStateManager.isDialFeatureAvailable());
    }

    /**
     * @brief testcase for isDialFeatureAvailable method with call available.
     */
    @Test
    public void test_isDialFeatureAvailable_withCall() throws Exception {
        CallData callData=mock(CallData.class);
        CallData callData1=mock(CallData.class);
        HashMap<String, Long> deviceConnectionMap=mock(HashMap.class);
        Map<String, String> deviceMapOnIncoming=mock(HashMap.class);
        Map<String, Integer> audioDataMap = mock(Map.class);
        Field field3 = CallStateManager.class.getDeclaredField("mAudioDataMap");
        field3.setAccessible(true);
        field3.set(mCallStateManager, audioDataMap);
        Field field = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        field.setAccessible(true);
        field.set(mCallStateManager, deviceMapOnIncoming);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        List<CallData> mCallDataList = new ArrayList<>();
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        when(callDataMap.size()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(1);
        when(callData1.getIsConference()).thenReturn(true);
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        when(callData.getDeviceId()).thenReturn("AAAA");
        mCallDataList.add(callData);
        mCallDataList.add(callData1);
        when(audioDataMap.get("AAAA")).thenReturn(1);
        when(callData1.getIsConference()).thenReturn(true);
        when(callDataMap.values()).thenReturn(mCallDataList);
        when(deviceConnectionMap.containsKey("DDDD")).thenReturn(true);
        when(deviceMapOnIncoming.get("DDDD")).thenReturn("AA");
        mCallStateManager.isDialFeatureAvailable();
    }

    /**
     * @brief testcase for isDialFeatureAvailable method with callDataList empty.
     */
    @Test
    public void test_isDialFeatureAvailable_withCallDataListEmpty() throws Exception {
        CallData callData=mock(CallData.class);
        List<CallData> mCallDataList = new ArrayList<>();
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        when(callDataMap.size()).thenReturn(2);
        when(callData.getDeviceId()).thenReturn("AAAA");
        mCallDataList.add(callData);
        when(callDataMap.values()).thenReturn(mCallDataList);
        mCallStateManager.isDialFeatureAvailable();
    }

    /**
     * @brief testcase for checkDefaultRingtonePlay method.
     */
    @Test
    public void test_checkDefaultRingtonePlay() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("checkDefaultRingtonePlay");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for checkDefaultRingtonePlay method with mInbandSupportManager not null.
     */
    @Test
    public void test_checkDefaultRingtonePlay_withInbandSupportManager() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("checkDefaultRingtonePlay");
        method.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mInbandSupportManager");
        field.setAccessible(true);
        InbandSupportManager inbandSupportManager = mock(InbandSupportManager.class);
        field.set(mCallStateManager, inbandSupportManager);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for checkDefaultRingtonePlay method with ringtone playing.
     */
    @Test
    public void test_checkDefaultRingtonePlay_withRingtone() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("checkDefaultRingtonePlay");
        method.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mInbandSupportManager");
        field.setAccessible(true);
        InbandSupportManager inbandSupportManager = mock(InbandSupportManager.class);
        field.set(mCallStateManager, inbandSupportManager);
        when(inbandSupportManager.isRingtonePlaying()).thenReturn(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageMuteInDialState method.
     */
    @Test
    public void test_manageMuteInDialState() throws Exception {
        CallData callData = mock(CallData.class);
        callData.setDeviceId("deviceID");
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataList);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageMuteInDialState");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageMuteInDialState method with callDataList null.
     */
    @Test
    public void test_manageMuteInDialState_withCallDataListnull() throws Exception {
        List<CallData> mCallDataList = null;
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataList);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageMuteInDialState");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageMuteInDialState method with call dialing state.
     */
    @Test
    public void test_manageMuteInDialState_withCallDialing() throws Exception {
        CallData callData = mock(CallData.class);
        callData.setDeviceId("deviceID");
        when(callData.getCallId()).thenReturn(2);
        when(callData.getCallStatus()).thenReturn(2);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataList);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageMuteInDialState");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageMuteInDialState method with DeviceServiceStatus not null.
     */
    @Test
    public void test_manageMuteInDialState_withDeviceServiceStatusNotnull() throws Exception {
        CallData callData = mock(CallData.class);
        callData.setDeviceId("deviceID");
        when(callData.getCallId()).thenReturn(2);
        when(callData.getCallStatus()).thenReturn(2);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData);
        Field field = CallStateManager.class.getDeclaredField("mCallDataList");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataList);
        Field field1 = CallStateManager.class.getDeclaredField("mPhoneAudioSignalProcessingManager");
        field1.setAccessible(true);
        PhoneAudioSignalProcessingManager phoneAudioSignalProcessingManager = mock(PhoneAudioSignalProcessingManager.class);
        field1.set(mCallStateManager, phoneAudioSignalProcessingManager);
        Field field2 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field2.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field2.set(mCallStateManager, mDeviceServiceStatus);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageMuteInDialState");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageCallDuration method.
     */
    @Test
    public void test_manageCallDuration() throws Exception {
        mCallDataList.add(mCallData);
        setPrivateField("mCallDataList", mCallDataList);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageCallDuration");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageCallDuration method with callList null.
     */
    @Test
    public void test_manageCallDuration_withCallListnull() throws Exception {
        CallData callData = mock(CallData.class);
        mCallDataList.add(callData);
        mCallDataList.add(mCallData);
        setPrivateField("mCallDataList", mCallDataList);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageCallDuration");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageCallDuration method with active call.
     */
    @Test
    public void test_manageCallDuration_withActiveCall() throws Exception {
        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(0);
        mCallDataList.add(callData);
        setPrivateField("mCallDataList", mCallDataList);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageCallDuration");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageCallDuration method with call terminated.
     */
    @Test
    public void test_manageCallDuration_withCallEnd() throws Exception {
        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(7);
        mCallDataList.add(callData);
        setPrivateField("mCallDataList", mCallDataList);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageCallDuration");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for notifyCallStateToDmm method with call terminated.
     */
    @Test
    public void test_notifyCallStateToDmm() throws Exception {
        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(7);
        mCallDataList.add(callData);
        setPrivateField("mCallDataList", mCallDataList);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("notifyCallStateToDmm");
        method.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for notifyCallStateToDmm method with active call.
     */
    @Test
    public void test_notifyCallStateToDmm_withActiveCall() throws Exception {
        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallStatus()).thenReturn(0);
        mCallDataList.add(callData);
        setPrivateField("mCallDataList", mCallDataList);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("notifyCallStateToDmm");
        method.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageCallAudio method.
     */
    @Test
    public void test_manageCallAudio() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        PowerMockito.when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("DDDD");
        when(callData.getCallId()).thenReturn(1);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageCallAudio");
        method.setAccessible(true);
        callDataList.add(callData);
        Map<String, Long> deviceConnectionMap=mock(HashMap.class);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        when(deviceConnectionMap.containsKey("DDDD")).thenReturn(true);
        when(callDataMap.values()).thenReturn(callDataList);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageCallAudio method with PhoneAudioManager null.
     */
    @Test
    public void test_manageCallAudio_withPhoneAudioManagerObjectnull() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageCallAudio");
        method.setAccessible(true);
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PowerMockito.when(PhoneAudioManager.getInstance()).thenReturn(null);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageCallAudio method with audioDataMap not null.
     */
    @Test
    public void test_manageCallAudio_withAudioDataMap() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Map<String, Integer> audioDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        PowerMockito.when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("DDDD");
        when(callData.getCallId()).thenReturn(1);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageCallAudio");
        method.setAccessible(true);
        callDataList.add(callData);
        Map<String, Long> deviceConnectionMap=mock(HashMap.class);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        when(deviceConnectionMap.containsKey("DDDD")).thenReturn(true);
        when(callDataMap.values()).thenReturn(callDataList);
        Field field = CallStateManager.class.getDeclaredField("mAudioDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, audioDataMap);
        when(audioDataMap.get("DDDD")).thenReturn(1);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageCallAudio method with callList size more than one.
     */
    @Test
    public void test_manageCallAudio_withCallList() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        PowerMockito.when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("DDDD");
        when(callData.getCallId()).thenReturn(1);
        CallData callData1 = mock(CallData.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(2);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageCallAudio");
        method.setAccessible(true);
        callDataList.add(callData);
        callDataList.add(callData1);
        Map<String, Long> deviceConnectionMap=mock(HashMap.class);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        when(deviceConnectionMap.containsKey("DDDD")).thenReturn(true);
        when(callDataMap.values()).thenReturn(callDataList);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        field.set(mCallStateManager, phoneServiceManager);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for manageCallAudio method with incoming call.
     */
    @Test
    public void test_manageCallAudio_withIncomingCall() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Map<String, String> deviceMapOnIncoming=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager mPhoneAudioManager = PowerMockito.mock(PhoneAudioManager.class);
        PowerMockito.when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("DDDD");
        when(callData.getCallId()).thenReturn(1);
        when(callData.getCallStatus()).thenReturn(4);
        when(callData.getTelecomCallId()).thenReturn("DD");
        CallData callData1 = mock(CallData.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(2);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("manageCallAudio");
        method.setAccessible(true);
        callDataList.add(callData);
        callDataList.add(callData1);
        Map<String, Long> deviceConnectionMap=mock(HashMap.class);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        when(deviceConnectionMap.containsKey("DDDD")).thenReturn(true);
        when(callDataMap.values()).thenReturn(callDataList);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        field.set(mCallStateManager, phoneServiceManager);
        Field field1 = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        field1.setAccessible(true);
        field1.set(mCallStateManager, deviceMapOnIncoming);
        when(deviceMapOnIncoming.get("DD")).thenReturn("DDD");
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for startInterruptDelayTimer method.
     */
    @Test
    public void test_startInterruptDelayTimer() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("startInterruptDelayTimer");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for isNoCallAvailable method.
     */
    @Test
    public void test_isNoCallAvailable() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("isNoCallAvailable");
        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        callData.setCallStatus(CallData.CALL_STATE_ACTIVE);
        callData.setCallId(3);
        callDataList.add(callData);
        when(callDataMap.values()).thenReturn(callDataList);
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }


    /**
     * @brief testcase for switchAudioBasedOnAudioConnection method.
     */
    @Test
    public void test_switchAudioBasedOnAudioConnection() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("switchAudioBasedOnAudioConnection", CallData.class);
        method.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAA");
        Map<String, Integer> mAudioDataMap = mock(Map.class);
        setPrivateField("mAudioDataMap", mAudioDataMap);
        setPrivateField("mAudioState", 1);
        when(mAudioDataMap.get("AAA")).thenReturn(1);
        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        method.invoke(mCallStateManager, callData);
    }

    /**
     *
     * @brief testcase for startCallDurationTimer method.
     */
    @Test
    public void test_startCallDurationTimer() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("startCallDurationTimer");
        method.setAccessible(true);
        int callDurationRunningCallId = 1;
        int currentActiveCallId = 2;
        Field field = CallStateManager.class.getDeclaredField("mCallDurationRunningCallId");
        field.setAccessible(true);
        field.set(mCallStateManager, callDurationRunningCallId);
        Field field1 = CallStateManager.class.getDeclaredField("mCurrentActiveCallId");
        field1.setAccessible(true);
        field1.set(mCallStateManager, currentActiveCallId);
        method.invoke(mCallStateManager);
    }

    /**
     *
     * @brief testcase for startCallDurationTimer method with IdToCallMap not null.
     */
    @Test
    public void test_startCallDurationTimer_withIdToCallMapNotnull() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("startCallDurationTimer");
        method.setAccessible(true);
        int callDurationRunningCallId = 1;
        int currentActiveCallId = 2;
        SparseArray<Pair<CallData, Call>> idToCallMap = mock(SparseArray.class);
        Pair<CallData, Call> pair = mock(Pair.class);
        Field field = CallStateManager.class.getDeclaredField("mCallDurationRunningCallId");
        field.setAccessible(true);
        field.set(mCallStateManager, callDurationRunningCallId);
        Field field1 = CallStateManager.class.getDeclaredField("mCurrentActiveCallId");
        field1.setAccessible(true);
        field1.set(mCallStateManager, currentActiveCallId);
        Field field2 = CallStateManager.class.getDeclaredField("mIdToCallMap");
        field2.setAccessible(true);
        field2.set(mCallStateManager, idToCallMap);
        when(idToCallMap.get(2)).thenReturn(pair);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for stopCallDurationTimer method.
     */
    @Test
    public void test_stopCallDurationTimer() throws NoSuchMethodException, InvocationTargetException
            , IllegalAccessException {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("stopCallDurationTimer");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for stopCallDurationTimer method with Handler not null.
     */
    @Test
    public void test_stopCallDurationTimer_handlerNotNull() throws Exception {
        Handler handler = mock(Handler.class);
        setPrivateField("mHandler", handler);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("stopCallDurationTimer");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief testcase for getTelecomCallId method.
     */
    @Test
    public void test_getTelecomCallId() throws NoSuchMethodException, InvocationTargetException
            , IllegalAccessException {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("getTelecomCallId", Call.class);
        method.setAccessible(true);
        try {
            method.invoke(mCallStateManager, mCall);
        } catch (Exception ex) {
            TraceLog.exceptionLog("Exception in getTelecomCallId method", ex);
        }
    }

    /**
     * @brief testcase for Dial method.
     */
    @Test
    public void test_dial() throws Exception {
        phoneAccounts = new ArrayList<PhoneAccountHandle>();
        PhoneAccountHandle mPhoneAccountHandle = mock(PhoneAccountHandle.class);
        phoneAccounts.add(mPhoneAccountHandle);
        Field telecomManager = CallStateManager.class.getDeclaredField("mTelecomManager");
        telecomManager.setAccessible(true);
        TelecomManager mTelecomManager = mock(TelecomManager.class);
        telecomManager.set(mCallStateManager, mTelecomManager);
        when(mPhoneAccountHandle.getId()).thenReturn("deviceAddress");
        when(mTelecomManager.getCallCapablePhoneAccounts()).thenReturn(phoneAccounts);
        Field field = CallStateManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        Context mContext = mock(Context.class);
        field.set(mCallStateManager, mContext);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        when(ActivityCompat.checkSelfPermission(mContext, Manifest.permission.READ_PHONE_STATE)).thenReturn(0);
        mCallStateManager.dial("number", "deviceAddress");
    }

    /**
     * @brief testcase for Dial method without read phone state permission.
     */
    @Test
    public void test_dial_withoutPermission() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        Context mContext = mock(Context.class);
        field.set(mCallStateManager, mContext);
        when(ActivityCompat.checkSelfPermission(mContext, Manifest.permission.READ_PHONE_STATE)).thenReturn(1);
        mCallStateManager.dial("number", "deviceAddress");
    }

    /**
     * @brief testcase for TerminateCall method.
     */
    @Test
    public void test_terminateCall() throws Exception {
        mCallData = mock(CallData.class);
        when(mCallData.getCallNumber()).thenReturn("getCallNumberResponse");
        when(mCallData.getCallId()).thenReturn(0);
        mCallStateManager.terminateCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true));
    }

    /**
     * @brief testcase for GetCallDataListToNotify method with carplay projection.
     */
    @Test
    public void test_getCallDataListToNotify_withCarplay() throws Exception {
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.isCarPlayProjectionActive()).thenReturn(true);
        mCallStateManager.getCallDataListToNotify();
    }

    /**
     * @brief testcase for GetCallDataListToNotify method without carplay projection.
     */
    @Test
    public void test_getCallDataListToNotify_withoutCarplay() throws Exception {
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.isCarPlayProjectionActive()).thenReturn(false);
        CopyOnWriteArrayList<String> value = mock(CopyOnWriteArrayList.class);
        when(phoneServiceManager.getUserConnectedDevices()).thenReturn(value);
        when(phoneServiceManager.getUserConnectedDevices().toString()).thenReturn("AAA");
        mCallStateManager.getCallDataListToNotify();
    }

    /**
     * @brief testcase for GetCallDataListToNotify method.
     */
    @Test
    public void test_getCallDataListToNotify() throws Exception {
        CallData callData = mock(CallData.class);
        ArrayList<CallData> list = new ArrayList<CallData>();
        when(callData.getDeviceId()).thenReturn("DDDD");
        list.add(callData);
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        when(callDataMap.values()).thenReturn(list);
        Map<String, Long> deviceConnectionMap=mock(HashMap.class);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        when(deviceConnectionMap.containsKey("DDDD")).thenReturn(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.isCarPlayProjectionActive()).thenReturn(true);
        Map notifiedCallList1=mock(Map.class);
        Field notifiedCallList = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        notifiedCallList.setAccessible(true);
        notifiedCallList.set(mCallStateManager, notifiedCallList1);
        mCallStateManager.getCallDataListToNotify();
    }

    /**
     * @brief testcase for GetCallDataListToNotify method with call end.
     */
    @Test
    public void test_getCallDataListToNotify_withCallEnded() throws Exception {
        CallData callData = mock(CallData.class);
        ArrayList<CallData> list = new ArrayList<CallData>();
        when(callData.getDeviceId()).thenReturn("DDDD");
        when(callData.getCallStatus()).thenReturn(7);
        list.add(callData);
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        when(callDataMap.values()).thenReturn(list);
        Map<String, Long> deviceConnectionMap=mock(HashMap.class);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        when(deviceConnectionMap.containsKey("DDDD")).thenReturn(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.isCarPlayProjectionActive()).thenReturn(true);
        Map notifiedCallList1=mock(Map.class);
        Field notifiedCallList = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        notifiedCallList.setAccessible(true);
        notifiedCallList.set(mCallStateManager, notifiedCallList1);
        mCallStateManager.getCallDataListToNotify();
    }

    /**
     * @brief testcase for GetMuteStatus method.
     */
    @Test
    public void test_getMuteStatus() throws Exception {
        boolean result = mCallStateManager.getMuteStatus();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief testcase for GetMuteStatus method with PhoneAudioSignalProcessingManager object not null.
     */
    @Test
    public void test_getMuteStatus_withAudioSignalProcessingManager() throws Exception {
        PhoneAudioSignalProcessingManager mPhoneAudioSignalProcessingManager = mock(PhoneAudioSignalProcessingManager.class);
        setPrivateField("mPhoneAudioSignalProcessingManager", mPhoneAudioSignalProcessingManager);
        boolean result = mCallStateManager.getMuteStatus();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief testcase for ConnectionStateChanged method.
     */
    @Test
    public void test_connectionStateChanged() throws Exception {
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        mCallStateManager.connectionStateChanged("deviceId",
                BluetoothProfile.STATE_DISCONNECTED);
    }

    /**
     * @brief testcase for isCheckIncomingCallOpen method.
     */
    @Test
    public void test_isCheckIncomingCallOpen() throws Exception {
        boolean mIsIncomingCallOpenStatus = true;
        setPrivateField("mIsIncomingCallOpenStatus", mIsIncomingCallOpenStatus);
        CallData data = new CallData();
        List<CallData> list = new ArrayList<>();
        list.add(data);
        mCallStateManager.isCheckIncomingCallOpen(list);
    }

    /**
     * @brief testcase for isCheckIncomingCallOpen method.
     */
    @Test
    public void test_isCheckIncomingCallOpen_() throws Exception {
        CallData data = new CallData();
        List<CallData> list = new ArrayList<>();
        list.add(data);
        mCallStateManager.isCheckIncomingCallOpen(list);
    }

    /**
     * @brief testcase for ConnectionStateChanged method with PhoneServiceManager object not null.
     */
    @Test
    public void test_connectionStateChanged_withPhoneServiceManager() throws Exception {
        BluetoothHeadsetManager mBluetoothHeadsetManager = mock(BluetoothHeadsetManager.class);
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        CallData data = new CallData();
        Map<String, String> deviceMapOnIncoming=mock(HashMap.class);
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("deviceId");
        mCallDataMap.put("deviceId",data);
        setPrivateField("mCallDataMap",mCallDataMap);
        Field field = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        field.setAccessible(true);
        field.set(mCallStateManager, deviceMapOnIncoming);
        when(deviceMapOnIncoming.get("AAAA")).thenReturn("AA");
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Field field1 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field1.setAccessible(true);
        field1.set(mCallStateManager, mDeviceServiceStatus);
        mCallStateManager.connectionStateChanged("deviceId",
                BluetoothProfile.STATE_DISCONNECTED);
    }

    /**
     * @brief testcase for ConnectionStateChanged method with connectionState equals 2.
     */
    @Test
    public void test_connectionStateChanged_connectionStateTwo() throws Exception {
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Field field1 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field1.setAccessible(true);
        field1.set(mCallStateManager, mDeviceServiceStatus);
        mCallStateManager.connectionStateChanged("deviceId", 2);
    }

    /**
     * @brief testcase for ConnectionStateChanged method with connectionState equals 1.
     */
    @Test
    public void test_connectionStateChanged_connectionStateOne() throws Exception {
        mCallStateManager.connectionStateChanged("deviceId", 1);
    }

    /**
     * @brief testcase for getCurrentActiveCallId method .
     */
    @Test
    public void test_getCurrentActiveCallId() throws Exception {
        Assert.assertEquals(-1, mCallStateManager.getCurrentActiveCallId());
    }

    /**
     * @brief testcase for getCallDuration method .
     */
    @Test
    public void test_getCallDuration() throws Exception {
        Assert.assertEquals(0, mCallStateManager.getCallDuration());
    }

    /**
     * @brief testcase for getCallDuration method .
     */
    @Test
    public void test_setCallContactNameForPbapDevice() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("pbapDeviceId");
        mCallDataMap.put("pbapDeviceId",data);
        setPrivateField("mCallDataMap",mCallDataMap);
        Assert.assertEquals(true, mCallStateManager.setCallContactNameForPbapDevice("pbapDeviceId"));
    }

    /**
     * @brief testcase for getCallDuration method with pbapdeviceid not equal for Calldeviceid .
     */
    @Test
    public void test_setCallContactNameForPbapDevice_withDeviceIdNotEqual() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("DeviceId");
        mCallDataMap.put("DeviceId",data);
        setPrivateField("mCallDataMap",mCallDataMap);
        Assert.assertEquals(false, mCallStateManager.setCallContactNameForPbapDevice("pbapDeviceId"));
    }

    /**
     *
     * @brief testcase for ExplicitFromImplicitIntentForPU0047 method.
     *
     */
    @Test
    public void test_createExplicitFromImplicitIntentForPU0047() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        Context context = mock(Context.class);
        field.set(mCallStateManager, context);
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        mCallStateManager.createExplicitFromImplicitIntentForPU0047(intent, bundle);
    }

    /**
     * @brief testcase for createExplicitFromImplicitIntentForPU0047 method with PackageManager not null.
     * @throws Exception
     */
    @Test
    public void test_createExplicitFromImplicitIntentForPU0047_withPackageManager() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        Context context = mock(Context.class);
        field.set(mCallStateManager, context);
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        PackageManager value = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(value);
        mCallStateManager.createExplicitFromImplicitIntentForPU0047(intent, bundle);
    }

    /**
     * @brief testcase for createExplicitFromImplicitIntentForCloseIncoming method.
     * @throws Exception
     */
    @Test
    public void test_createExplicitFromImplicitIntentForCloseIncoming() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        Context context = mock(Context.class);
        field.set(mCallStateManager, context);
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        mCallStateManager.createExplicitFromImplicitIntentForCloseIncoming(intent, bundle);
    }

    /**
     * @brief testcase for createExplicitFromImplicitIntentForCloseIncoming method with PackageManager not null.
     * @throws Exception
     */
    @Test
    public void test_createExplicitFromImplicitIntentForCloseIncoming_withPackageManager() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        Context context = mock(Context.class);
        field.set(mCallStateManager, context);
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        PackageManager value = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(value);
        mCallStateManager.createExplicitFromImplicitIntentForCloseIncoming(intent, bundle);
    }

    /**
     * @brief testcase for createExplicitFromImplicitIntent method.
     * @throws Exception
     */
    @Test
    public void test_createExplicitFromImplicitIntent() throws Exception {
        Context mContext = mock(Context.class);
        setPrivateField("mContext", mContext);
        PackageManager value = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(value);
        mCallStateManager.createExplicitFromImplicitIntent(null, null);
    }

    /**
     * @brief testcase for createExplicitFromImplicitIntent method with resolveInfoList not null.
     * @throws Exception
     */
    @Test
    public void test_createExplicitFromImplicitIntent_withResolveInfoList() throws Exception {
        Context mContext = mock(Context.class);
        Intent implicitIntent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        setPrivateField("mContext", mContext);
        PackageManager value = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(value);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        when(value.queryBroadcastReceivers(implicitIntent,
                PhoneConstants.PopupFlags.FLAG_ZERO)).thenReturn(resolveInfoList);
        mCallStateManager.createExplicitFromImplicitIntent(implicitIntent, bundle);
    }


    /**
     * @brief testcase for AudioStateChanged method.
     * @throws Exception
     */
    @Test
    public void test_audioStateChanged() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mPhoneAudioSignalProcessingManager");
        field.setAccessible(true);
        PhoneAudioSignalProcessingManager phoneAudioSignalProcessingManager = mock(PhoneAudioSignalProcessingManager.class);
        field.set(mCallStateManager, phoneAudioSignalProcessingManager);
        when(phoneAudioSignalProcessingManager.getMuteStatus()).thenReturn(true);
        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        when(callData.getCallStatus()).thenReturn(CallData.CALL_STATE_ACTIVE);
        when(callData.getDeviceId()).thenReturn("DDDD");
        callDataList.add(callData);
        mCallStateManager.audioStateChanged("DDDD", 0);
    }

    /**
     * @brief testcase for AudioStateChanged method with PhoneAudioManager null.
     * @throws Exception
     */
    @Test
    public void test_audioStateChanged_withPhoneAudioManagernull() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mPhoneAudioSignalProcessingManager");
        field.setAccessible(true);
        PhoneAudioSignalProcessingManager phoneAudioSignalProcessingManager = mock(PhoneAudioSignalProcessingManager.class);
        field.set(mCallStateManager, phoneAudioSignalProcessingManager);
        when(phoneAudioSignalProcessingManager.getMuteStatus()).thenReturn(true);
        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        when(callData.getCallStatus()).thenReturn(CallData.CALL_STATE_ACTIVE);
        when(callData.getDeviceId()).thenReturn("DDDD");
        callDataList.add(callData);
        PhoneAudioManager phoneAudioManager = null;
        when(PhoneAudioManager.getInstance()).thenReturn(phoneAudioManager);
        mCallStateManager.audioStateChanged("DDDD", 0);
    }

    /**
     * @brief testcase for ThreeWayCallAvailability method.
     * @throws Exception
     */
    @Test
    public void test_threeWayCallAvailability() throws Exception {
        Assert.assertEquals(false, mCallStateManager.threeWayCallAvailability());
    }

    /**
     * @brief testcase for isCallAvailableOnBothPhones method.
     * @throws Exception
     */
    @Test
    public void test_isCallAvailableOnBothPhones() throws Exception {
        CallData callData=mock(CallData.class);
        CallData callData1=mock(CallData.class);
        Map callDataMap=mock(HashMap.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(1);
        when(callData1.getIsConference()).thenReturn(true);
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        when(callData.getCallId()).thenReturn(2);
        when(callData.getIsConference()).thenReturn(true);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getTelecomCallId()).thenReturn("AA");
        when(callData.getCallStatus()).thenReturn(CallData.CALL_STATE_INCOMING);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData1);
        mCallDataList.add(callData);
        Field field = CallStateManager.class.getDeclaredField("mCallDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, callDataMap);
        when(callDataMap.values()).thenReturn(mCallDataList);
        mCallStateManager.isCallAvailableOnBothPhones(mCallDataList, true);
    }

    /**
     * @brief testcase for connectedDeviceListSize method.
     * @throws Exception
     */
    @Test
    public void test_connectedDeviceListSize() throws Exception {
        Assert.assertEquals(0, mCallStateManager.connectedDeviceListSize());
    }

    /**
     * @brief testcase for broadCastVrStatus method.
     * @throws Exception
     */
    @Test
    public void test_broadCastVrStatus() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("broadCastVrStatus", Call.class, boolean.class);
        method.setAccessible(true);
        Call call = mock(Call.class);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        method.invoke(mCallStateManager, call, true);
    }

    /**
     * @brief testcase for broadCastVrStatus method with callAdded status false.
     * @throws Exception
     */
    @Test
    public void test_broadCastVrStatus_withCallAddedFalse() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("broadCastVrStatus", Call.class, boolean.class);
        method.setAccessible(true);
        Call call = mock(Call.class);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        method.invoke(mCallStateManager, call, false);
    }


    /**
     * @brief testcase for manageFakeCallAudio method.
     * @throws Exception
     */
    @Test
    public void test_manageFakeCallAudio() throws Exception {
        mCallStateManager.manageFakeCallAudio(1);
    }

    /**
     * @brief testcase for onMicMuteStateChanged method.
     * @throws Exception
     */
    @Test
    public void test_onMicMuteStateChanged() throws Exception {
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Field field = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        field.set(mCallStateManager, mDeviceServiceStatus);
        mCallStateManager.onMicMuteStateChanged(1);
    }

    /**
     * @brief testcase for notifySiriNotAvailablePopUp method.
     * @throws Exception
     */
    @Test
    public void test_notifySiriNotAvailablePopUp() throws Exception {
        mCallStateManager.notifySiriNotAvailablePopUp();
    }

    /**
     * @brief testcase for activeCallAvailableCount method.
     * @throws Exception
     */
    @Test
    public void test_activeCallAvailableCount() throws Exception {
        mCallStateManager.activeCallAvailableCount();
    }

    /**
     * @brief testcase for checkNotifyCallStatus method.
     * @throws Exception
     */
    @Test
    public void test_checkNotifyCallStatus() throws Exception {
        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getTelecomCallId()).thenReturn("AA");
        callDataList.add(callData);
        mCallDataMap=mock(HashMap.class);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(mCallDataMap.values()).thenReturn(callDataList);
        Field field = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        field.setAccessible(true);
        HashMap<String, Long> mDeviceConnectionMap = mock(HashMap.class);
        field.set(mCallStateManager, mDeviceConnectionMap);
        when(mDeviceConnectionMap.containsKey("AAAA")).thenReturn(true);
        Field field1 = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        field1.setAccessible(true);
        Map<String, CallData> mNotifiedCallList = mock(Map.class);
        field1.set(mCallStateManager, mNotifiedCallList);
        when(mNotifiedCallList.containsKey("AA")).thenReturn(true);
        when(mNotifiedCallList.size()).thenReturn(1);
        Assert.assertEquals(true, mCallStateManager.checkNotifyCallStatus());
    }

    /**
     * @brief testcase for checkNotifyCallStatus method with mNotifiedCallList not contains TelecomId.
     * @throws Exception
     */
    @Test
    public void test_checkNotifyCallStatus_withoutNotifiedCallList() throws Exception {
        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        when(callData.getDeviceId()).thenReturn("AAAA");
        callDataList.add(callData);
        mCallDataMap=mock(HashMap.class);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(mCallDataMap.values()).thenReturn(callDataList);
        Field field = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        field.setAccessible(true);
        HashMap<String, Long> mDeviceConnectionMap = mock(HashMap.class);
        field.set(mCallStateManager, mDeviceConnectionMap);
        when(mDeviceConnectionMap.containsKey("AAAA")).thenReturn(true);
        Field field1 = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        field1.setAccessible(true);
        Map<String, CallData> mNotifiedCallList = mock(Map.class);
        field1.set(mCallStateManager, mNotifiedCallList);
        when(mNotifiedCallList.containsKey("AA")).thenReturn(true);
        when(mNotifiedCallList.size()).thenReturn(1);
        Assert.assertEquals(true, mCallStateManager.checkNotifyCallStatus());
    }

    /**
     * @brief Private method to create Object for  InnerClass of CallStateManager.
     */
    private Object createInnerClassobject(String innerClassName) throws Exception
    {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager$"
                + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallStateManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mCallStateManager);
    }

    /**
     * @brief test case for checkNoCallAvailable
     *
     */
    @Test
    public void test_checkNoCallAvailable() throws Exception {
        mCallStateManager = new CallStateManager(mContext, mRemoteCallbackList,
                mDeviceServiceStatus, null);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("checkNoCallAvailable");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager);
    }
    /**
     * @brief test case for notifyOnCallCounterUpdate
     */
    @Test
    public void test_notifyOnCallCounterUpdate() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mCallDbHandler");
        field.setAccessible(true);
        CallDbHandler callDbHandler = mock(CallDbHandler.class);
        field.set(mCallStateManager, callDbHandler);
        when(callDbHandler.getCallCount()).thenReturn(3);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyOnCallCounterUpdate");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for notifyOnCallRemoved
     *
     */
    @Test
    public void test_notifyOnCallRemoved() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyOnCallRemoved", Call.class);
        privateMethod.setAccessible(true);
        Method privateMethod1 = CallStateManager.class.getDeclaredMethod("getTelecomCallId", Call.class);
        privateMethod1.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCall);
        CallData callData1 = mock(CallData.class);
        mCallDataMap=mock(HashMap.class);
        when(mCallDataMap.remove("")).thenReturn(mCallData);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(callData1.getCallId()).thenReturn(1);
        newPair= new Pair<>(mCallData,mCall);
        CallData callData=newPair.first;
        mIdToCallMap=mock(SparseArray.class);
        when(mIdToCallMap.get(1)).thenReturn(newPair);
        Field idToCallMap = CallStateManager.class.getDeclaredField("mIdToCallMap");
        idToCallMap.setAccessible(true);
        idToCallMap.set(mCallStateManager, mIdToCallMap);
        privateMethod.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief test case for notifyOnCallRemoved method with valid call.
     *
     */
    @Test
    public void test_notifyOnCallRemoved_withValidCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyOnCallRemoved", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for notifyOnCallRemoved method with callData not null.
     *
     */
    @Test
    public void test_notifyOnCallRemoved_withCallData() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyOnCallRemoved", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        CallData callData= mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getIsConference()).thenReturn(true);
        CallData acceptedCallData= mock(CallData.class);
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        when(callDataMap.remove("")).thenReturn(callData);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        Field field = CallStateManager.class.getDeclaredField("mAcceptedCallData");
        field.setAccessible(true);
        field.set(mCallStateManager, acceptedCallData);
        when(acceptedCallData.getCallId()).thenReturn(1);
        Field field3 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field3.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field3.set(mCallStateManager, mDeviceServiceStatus);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for notifyOnCallRemoved method with mIdToCallMap not null.
     *
     */
    @Test
    public void test_notifyOnCallRemoved_withIdToCallMap() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyOnCallRemoved", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        CallData callData= mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getIsConference()).thenReturn(true);
        CallData acceptedCallData= mock(CallData.class);
        Map<String, CallData> callDataMap=mock(HashMap.class);
        Field callDataMap1 = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap1.setAccessible(true);
        callDataMap1.set(mCallStateManager, callDataMap);
        when(callDataMap.remove("")).thenReturn(callData);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        Field field = CallStateManager.class.getDeclaredField("mAcceptedCallData");
        field.setAccessible(true);
        field.set(mCallStateManager, acceptedCallData);
        when(acceptedCallData.getCallId()).thenReturn(1);
        Field field1 = CallStateManager.class.getDeclaredField("mIdToCallMap");
        field1.setAccessible(true);
        mIdToCallMap=mock(SparseArray.class);
        field1.set(mCallStateManager, mIdToCallMap);
        newPair= new Pair<>(callData,call);
        when(mIdToCallMap.get(1)).thenReturn(newPair);
        Field field2 = CallStateManager.class.getDeclaredField("mDefaultHandler");
        field2.setAccessible(true);
        Handler mDefaultHandler = new Handler();
        field2.set(mCallStateManager, mDefaultHandler);
        Field field3 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field3.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field3.set(mCallStateManager, mDeviceServiceStatus);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for checkMultipleIncomingCall
     */
    @Test
    public void test_checkMultipleIncomingCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("checkMultipleIncomingCall", Call.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief test case for checkMultipleIncomingCall method with deviceData not null.
     */
    @Test
    public void test_checkMultipleIncomingCall_withDeviceData() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("checkMultipleIncomingCall", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        DeviceData deviceData = new DeviceData();
        Call.Details details = mock(Call.Details.class);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value);
        when(value.getId()).thenReturn("AAAA");
        when(call.getDetails()).thenReturn(details);
        when(details.getAccountHandle().getId()).thenReturn("AA");
        Field field2 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field2.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field2.set(mCallStateManager, mDeviceServiceStatus);
        when(mDeviceServiceStatus.getDeviceData("AA")).thenReturn(deviceData);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for notifyOnCallAdded
     */
    @Test
    public void test_notifyOnCallAdded() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyOnCallAdded", Call.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief test case for notifyOnCallAdded with call
     */
    @Test
    public void test_notifyOnCallAdded_withValidCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyOnCallAdded", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        CallStateManagerEventHandler mCallStateManagerEventHandler = mock(CallStateManagerEventHandler.class);
        setPrivateField("mCallStateManagerEventHandler", mCallStateManagerEventHandler);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for notifyCallStateHandler with all possible inputs
     *
     */
    @Test
    public void test_notifyCallStateHandler() throws Exception {
        //Hashmap:Null
        mCallStateManager.notifyCallStateHandler(2, null);
        HashMap hm = new HashMap();
        int i = 2;
        while (i < 12) {
            try {
                mCallStateManager.notifyCallStateHandler(i, hm);
            } catch (Exception ex) {
            }
            finally {
                i++;
            }
        }
    }

    /**
     * @brief test case for notifyDial
     *
     */
    @Test
    public void test_notifyDial() throws Exception {
        Uri uri = mock(Uri.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        TelecomManager telecomManager1 = mock(TelecomManager.class);
        setPrivateField("mTelecomManager", telecomManager1);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyDial", Uri.class, Bundle.class);
        privateMethod.setAccessible(true);
        Mockito.mock(ActivityCompat.class);
        when(ActivityCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)).thenReturn(0);
        Bundle bundle = mock(Bundle.class);
        privateMethod.invoke(mCallStateManager, uri, bundle);
    }

    /**
     * @brief test case for notifyDial
     *
     */
    @Test
    public void test_notifyDial_with() throws Exception {
        Uri uri = mock(Uri.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        TelecomManager telecomManager1 = mock(TelecomManager.class);
        setPrivateField("mTelecomManager", telecomManager1);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyDial", Uri.class, Bundle.class);
        privateMethod.setAccessible(true);
        Mockito.mock(ActivityCompat.class);
        when(ActivityCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)).thenReturn(1);
        Bundle bundle = mock(Bundle.class);
        privateMethod.invoke(mCallStateManager, uri, bundle);
    }

    /**
     * @brief test case for notifyAcceptIncomingCall
     */
    @Test
    public void test_notifyAcceptIncomingCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyAcceptIncomingCall", Call.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCall, 1);
        privateMethod.invoke(mCallStateManager, null, 1);
    }

    /**
     * @brief test case for notifyAcceptIncomingCall method with valid call.
     */
    @Test
    public void test_notifyAcceptIncomingCall_withCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyAcceptIncomingCall", Call.class, int.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        privateMethod.invoke(mCallStateManager, call, 1);
    }

    /**
     * @brief test case for notifyRejectCallCall method.
     */
    @Test
    public void test_notifyRejectCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyRejectCall", Call.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief test case for notifyRejectCallCall method with valid call.
     */
    @Test
    public void test_notifyRejectCall_withCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyRejectCall", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for notifyConferenceCall
     */
    @Test
    public void test_notifyConferenceCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyConferenceCall", Call.class, Call.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCall, mCall);
        privateMethod.invoke(mCallStateManager, null, mCall);
    }

    /**
     * @brief test case for notifyConferenceCall method with valid call.
     */
    @Test
    public void test_notifyConferenceCall_withCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyConferenceCall", Call.class, Call.class);
        privateMethod.setAccessible(true);
        Call call1 = mock(Call.class);
        Call call2 = mock(Call.class);
        privateMethod.invoke(mCallStateManager, call1, call2);
    }

    /**
     * @brief test case for skipCallDetails
     */
    @Test
    public void test_skipCallDetails() throws Exception {
        CallData calldata=mock(CallData.class);
        CallData calldata1=mock(CallData.class);
        when(calldata.getTelecomCallId()).thenReturn("AAA");
        Method privateMethod = CallStateManager.class.getDeclaredMethod("skipCallDetails", CallData.class, String.class,CallData.class);
        privateMethod.setAccessible(true);
        when(calldata1.getCallStatus()).thenReturn(CallData.CALL_STATE_DIALING);
        when(calldata1.getDeviceId()).thenReturn("AAA");

        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        audioDataMap.set(mCallStateManager, mAudioDataMap);
        when(calldata1.getCallStatus()).thenReturn(CallData.CALL_STATE_ACTIVE);
        privateMethod.invoke(mCallStateManager, calldata1, "DDDD",calldata);
    }

    /**
     * @brief test case for skipCallDetails with call terminated
     */
    @Test
    public void test_skipCallDetails_withCallTerminated() throws Exception {
        CallData calldata1=mock(CallData.class);
        CallData calldata=mock(CallData.class);
        CallData calldata2=mock(CallData.class);
        Map audioDataMap1=mock(Map.class);
        Map notifiedCallList1=mock(Map.class);
        when(calldata1.getTelecomCallId()).thenReturn("AAA");
        Method privateMethod = CallStateManager.class.getDeclaredMethod("skipCallDetails", CallData.class, String.class,CallData.class);
        privateMethod.setAccessible(true);
        when(calldata.getCallStatus()).thenReturn(CallData.CALL_STATE_DIALING);
        when(calldata.getDeviceId()).thenReturn("AAA");
        when(calldata.getTelecomCallId()).thenReturn("CC");
        when(calldata2.getDeviceId()).thenReturn("AAA");
        Field field = CallStateManager.class.getDeclaredField("mAcceptedCallData");
        field.setAccessible(true);
        field.set(mCallStateManager, calldata2);

        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        audioDataMap.set(mCallStateManager, audioDataMap1);
        when(audioDataMap1.get("AAA")).thenReturn(1);
        when(calldata.getCallStatus()).thenReturn(CallData.CALL_STATE_TERMINATED);
        Field notifiedCallList = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        notifiedCallList.setAccessible(true);
        notifiedCallList.set(mCallStateManager, notifiedCallList1);
        when(notifiedCallList1.containsKey("CC")).thenReturn(true);
        privateMethod.invoke(mCallStateManager, calldata, "ABA",calldata1);
    }

    /**
     * @brief test case for skipCallDetails with callData null
     */
    @Test
    public void test_skipCallDetails_callDatanull() throws Exception {
        CallData calldata=mock(CallData.class);
        when(calldata.getTelecomCallId()).thenReturn("AAA");
        Method privateMethod = CallStateManager.class.getDeclaredMethod("skipCallDetails", CallData.class, String.class,CallData.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals(false, privateMethod.invoke(mCallStateManager, null, "DDDD",calldata));
    }

    /**
     * @brief test case for ShowPopUpOnNewCallAdded
     */
    @Test
    public void test_showPopUpOnNewCallAdded() throws Exception {
        CallData callData1=mock(CallData.class);
        CallData callData2=mock(CallData.class);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("showPopUpOnNewCallAdded", CallData.class, List.class);
        privateMethod.setAccessible(true);
        ArrayList<CallData> list = new ArrayList<CallData>();
        Field acceptedCallData = CallStateManager.class.getDeclaredField("mAcceptedCallData");
        acceptedCallData.setAccessible(true);
        acceptedCallData.set(mCallStateManager, callData2);
        list.add(callData1);
        when(callData2.getDeviceId()).thenReturn("DDDD");
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData2.getCallId()).thenReturn(1);
        when(callData1.getCallId()).thenReturn(2);
        privateMethod.invoke(mCallStateManager, callData2, list);
    }

    /**
     * @brief test case for ShowPopUpOnNewCallAdded with same deviceId
     */
    @Test
    public void test_showPopUpOnNewCallAdded_withSameDeviceId() throws Exception {
        CallData callData1=mock(CallData.class);
        CallData callData2=mock(CallData.class);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("showPopUpOnNewCallAdded", CallData.class, List.class);
        privateMethod.setAccessible(true);
        ArrayList<CallData> list = new ArrayList<CallData>();
        when(callData2.getDeviceId()).thenReturn("DDDD");
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData2.getCallId()).thenReturn(1);
        when(callData1.getCallId()).thenReturn(2);
        list.add(callData1);
        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(mCallStateManager, callData2, list);
    }

    /**
     * @brief test case for ShowPopUpOnNewCallAdded with same callId
     */
    @Test
    public void test_showPopUpOnNewCallAdded_withSameCallId() throws Exception {
        CallData callData1=mock(CallData.class);
        CallData callData2=mock(CallData.class);
        CallData lastBroadcastCallData=mock(CallData.class);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("showPopUpOnNewCallAdded", CallData.class, List.class);
        privateMethod.setAccessible(true);
        ArrayList<CallData> list = new ArrayList<CallData>();
        when(callData2.getDeviceId()).thenReturn("DDDD");
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData2.getCallId()).thenReturn(1);
        when(callData1.getCallId()).thenReturn(2);
        list.add(callData1);
        Field field = CallStateManager.class.getDeclaredField("mLastBroadcastCallData");
        field.setAccessible(true);
        field.set(mCallStateManager, lastBroadcastCallData);
        when(lastBroadcastCallData.getCallId()).thenReturn(1);
        privateMethod.invoke(mCallStateManager, callData2, list);
    }

    /**
     * @brief test case for ShowPopUpOnNewCallAdded with call not active
     */
    @Test
    public void test_showPopUpOnNewCallAdded_withCallNotActive() throws Exception {
        CallData callData1=mock(CallData.class);
        CallData callData2=mock(CallData.class);
        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("showPopUpOnNewCallAdded", CallData.class, List.class);
        privateMethod.setAccessible(true);
        ArrayList<CallData> list = new ArrayList<CallData>();
        when(callData2.getDeviceId()).thenReturn("DDDD");
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_HOLD);
        when(callData2.getCallId()).thenReturn(1);
        when(callData1.getCallId()).thenReturn(2);
        list.add(callData1);
        when(mPhoneServiceManager
                .isProjectionActive("DDDD")).thenReturn(true);
        privateMethod.invoke(mCallStateManager, callData2, list);
    }

    /**
     * @brief test case for ShowPopUpOnNewCallAdded with call not active and same callId
     */
    @Test
    public void test_showPopUpOnNewCallAdded_withCallHoldAndSameCallId() throws Exception {
        CallData callData1=mock(CallData.class);
        CallData callData2=mock(CallData.class);
        CallData lastBroadcastCallData=mock(CallData.class);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("showPopUpOnNewCallAdded", CallData.class, List.class);
        privateMethod.setAccessible(true);
        ArrayList<CallData> list = new ArrayList<CallData>();
        when(callData2.getDeviceId()).thenReturn("DDDD");
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_HOLD);
        when(callData2.getCallId()).thenReturn(1);
        when(callData1.getCallId()).thenReturn(2);
        list.add(callData1);
        Field field = CallStateManager.class.getDeclaredField("mLastBroadcastCallData");
        field.setAccessible(true);
        field.set(mCallStateManager, lastBroadcastCallData);
        when(lastBroadcastCallData.getCallId()).thenReturn(1);
        privateMethod.invoke(mCallStateManager, callData2, list);
    }

    /**
     * @brief test case for ShowPopUpOnNewCallAdded with callData null
     */
    @Test
    public void test_showPopUpOnNewCallAdded_callDatanull() throws Exception {
        CallData callData1=mock(CallData.class);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("showPopUpOnNewCallAdded", CallData.class, List.class);
        privateMethod.setAccessible(true);
        ArrayList<CallData> list = new ArrayList<CallData>();
        Field acceptedCallData = CallStateManager.class.getDeclaredField("mAcceptedCallData");
        acceptedCallData.setAccessible(true);
        acceptedCallData.set(mCallStateManager, mCallData);
        list.add(callData1);
        privateMethod.invoke(mCallStateManager, null, list);
    }

    /**
     * @brief test case for CheckAndNotifyMissCall when call state is STATE_RINGING
     */
    @Test
    public void test_checkAndNotifyMissCall() throws Exception {
        Call call = mock(Call.class);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        when(call.getState()).thenReturn(2);
        Method method = CallStateManager.class.getDeclaredMethod("checkAndNotifyMissCall", Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for CheckAndNotifyMissCall when call is null
     */
    @Test
    public void test_checkAndNotifyMissCall_withCallNull() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("checkAndNotifyMissCall", Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, mCallNull);
    }

    /**
     * @brief test case for CheckAndNotifyMissCall when Call state is STATE_DISCONNECTED
     */
    @Test
    public void test_checkAndNotifyMissCall_withCallDisconnected() throws Exception {
        Call call = mock(Call.class);
        String currentCallId = "AAAA";
        Map mMissedCallDataMap = mock(Map.class);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        when(call.getState()).thenReturn(7);
        Method method = CallStateManager.class.getDeclaredMethod("checkAndNotifyMissCall", Call.class);
        method.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mMissedCallDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mMissedCallDataMap);
        when(mMissedCallDataMap.containsKey(currentCallId)).thenReturn(true);
        when(mMissedCallDataMap.get(currentCallId)).thenReturn(2);
        method.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for isDeviceConnected with callDataNull null.
     *
     */
    @Test
    public void test_isDeviceConnected_callDataNull() throws Exception {
        mCallData = null;
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isDeviceConnected", CallData.class);
        privateMethod.setAccessible(true);
        Boolean result = (Boolean) privateMethod.invoke(mCallStateManager, mCallData);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief test case for NotifyDeviceDeletion
     */
    @Test
    public void test_notifyDeviceDeletion() throws Exception {
        mCallStateManager.notifyDeviceDeletion("AAAA");
    }
    /**
     * @brief test case for setVrState
     */
    @Test
    public void test_setVrState() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        mCallStateManager.setVrState(1);
    }
    /**
     * @brief test case for broadcastMissCall method
     */
    @Test
    public void test_broadcastMissCall() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("broadcastMissCall", Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief test case for broadcastMissCall method with valid call
     */
    @Test
    public void test_broadcastMissCall_withCall() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("broadcastMissCall", Call.class);
        method.setAccessible(true);
        Call call = mock(Call.class);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value);
        Field field2 = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field2.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field2.set(mCallStateManager, mDeviceServiceStatus);
        method.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for sendIncomingCallBroadcast
     */
    @Test
    public void test_sendIncomingCallBroadcast() throws Exception {
        int callId = 2;
        Method privateMethod = CallStateManager.class.getDeclaredMethod("sendIncomingCallBroadcast");
        privateMethod.setAccessible(true);
        HashMap mCallList = mock(HashMap.class);
        mCallList.put("AAA", mCallData);
        Field notifiedCallList = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        notifiedCallList.setAccessible(true);
        notifiedCallList.set(mCallStateManager, mCallList);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(4);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        when(mCallList.values()).thenReturn(callDataList);
        Field field = CallStateManager.class.getDeclaredField("mLastIncomingCallId");
        field.setAccessible(true);
        field.set(mCallStateManager, callId);
        PackageManager value = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        when(context.getPackageManager()).thenReturn(value);
        Intent implicitIntent = mock(Intent.class);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        when(value.queryBroadcastReceivers(implicitIntent,
                PhoneConstants.PopupFlags.FLAG_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for sendIncomingCallBroadcast with Incoming call in same device
     */
    @Test
    public void test_sendIncomingCallBroadcast_withIncomingInSameDevice() throws Exception {
        int callId = 2;
        Method privateMethod = CallStateManager.class.getDeclaredMethod("sendIncomingCallBroadcast");
        privateMethod.setAccessible(true);
        HashMap mCallList = mock(HashMap.class);
        HashMap mCallList1 = mock(HashMap.class);
        mCallList.put("AAA", mCallData);
        Field notifiedCallList = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        notifiedCallList.setAccessible(true);
        notifiedCallList.set(mCallStateManager, mCallList);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(4);
        CallData callData1 = mock(CallData.class);
        when(callData1.getCallId()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(0);
        CallData callData2 = mock(CallData.class);
        when(callData2.getCallId()).thenReturn(3);
        when(callData2.getDeviceId()).thenReturn("AAAA");
        when(callData2.getCallStatus()).thenReturn(2);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        callDataList.add(callData1);
        callDataList.add(callData2);
        when(mCallList.values()).thenReturn(callDataList);
        Field field = CallStateManager.class.getDeclaredField("mLastIncomingCallId");
        field.setAccessible(true);
        field.set(mCallStateManager, callId);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallList1);
        when(mCallList1.values()).thenReturn(callDataList);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for sendIncomingCallBroadcast with mNotifiedCallList empty
     */
    @Test
    public void test_sendIncomingCallBroadcast_withCallListEmpty() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("sendIncomingCallBroadcast");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for sendBroadCastOnPhoneKeyAcceptIncomingCall
     */
    @Test
    public void test_sendBroadCastOnPhoneKeyAcceptIncomingCall() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        when(context.getPackageManager()).thenReturn(pm);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        mCallStateManager.sendBroadCastOnPhoneKeyAcceptIncomingCall();
    }

    /**
     * @brief test case for sendBroadcastForPU0047Popup with callData null
     *
     */
    @Test
    public void test_sendBroadcastForPU0047Popup_callDatanull() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("sendBroadcastForPU0047Popup", CallData.class, boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, null, false);
    }

    /**
     * @brief test case for closeBroadcastForPU0047Popup with callData null
     *
     */
    @Test
    public void test_closeBroadcastForPU0047Popup_callDatanull() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("closePU0047Popup");
        privateMethod.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mIsBroadcastSend");
        field.setAccessible(true);
        field.set(mCallStateManager, true);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for closeBroadcastForPU0047Popup
     *
     */
    @Test
    public void test_closeBroadcastForPU0047Popup() throws Exception {
        int callId = 1;
        mCallDataMap=mock(HashMap.class);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("closePU0047Popup");
        privateMethod.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mIsBroadcastSend");
        field.setAccessible(true);
        field.set(mCallStateManager, true);
        Field field1 = CallStateManager.class.getDeclaredField("mLastPU0047CallId");
        field1.setAccessible(true);
        field1.set(mCallStateManager, callId);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(callId);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(7);
        CallData callData1=mock(CallData.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(1);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        callDataList.add(callData1);
        when(mCallDataMap.values()).thenReturn(callDataList);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for updateIncomingCallsInfo
     *
     */
    @Test
    public void test_updateIncomingCallsInfo() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("updateIncomingCallsInfo", List.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(1);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        privateMethod.invoke(mCallStateManager, callDataList);
    }

    /**
     * @brief test case for updateIncomingCallsInfo with incoming call
     *
     */
    @Test
    public void test_updateIncomingCallsInfo_withIncomingCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("updateIncomingCallsInfo", List.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(4);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        privateMethod.invoke(mCallStateManager, callDataList);
    }

    /**
     * @brief test case for updateIncomingCallsInfo with no active call
     *
     */
    @Test
    public void test_updateIncomingCallsInfo_withCallEnded() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("updateIncomingCallsInfo", List.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(7);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        privateMethod.invoke(mCallStateManager, callDataList);
    }

    /**
     * @brief test case for updateIncomingCallsInfo with callDataList null
     *
     */
    @Test
    public void test_updateIncomingCallsInfo_withCallDataListNull() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("updateIncomingCallsInfo", List.class);
        privateMethod.setAccessible(true);
        List<CallData> callDataList = null;
        privateMethod.invoke(mCallStateManager, callDataList);
    }

    /**
     * @brief Testcase for test closePopup.
     */
    @Test
    public void test_closePopup() throws Exception {
        PackageManager pm = Mockito.mock(PackageManager.class);
        Bundle bundle = new Bundle();
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Mockito.when(context.getPackageManager()).thenReturn(pm);
        Method privateMethod = mCallStateManager.getClass().getDeclaredMethod(
                "closePopup", Bundle.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, bundle);
    }

    /**
     * @brief test case for sendBroadcastOnOkPress
     *
     */
    @Test
    public void test_sendBroadcastOnOkPress() throws Exception {
        List<CallData> callDataList = new ArrayList<>(2);
        Field callDataList1 = CallStateManager.class.getDeclaredField("mCallDataList");
        callDataList1.setAccessible(true);
        callDataList1.set(mCallStateManager, callDataList);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(0);
        CallData callData1 = mock(CallData.class);
        when(callData1.getCallId()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(0);
        callDataList.add(callData);
        callDataList.add(callData1);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.getAudioState("AAAA")).thenReturn(3);
        mCallStateManager.sendBroadcastOnOkPress();
    }

    /**
     * @brief test case for sendBroadcastOnOkPress with phoneServiceManager null
     *
     */
    @Test
    public void test_sendBroadcastOnOkPress_withPsmObjectNull() throws Exception {
        List<CallData> callDataList = new ArrayList<>(2);
        Field callDataList1 = CallStateManager.class.getDeclaredField("mCallDataList");
        callDataList1.setAccessible(true);
        callDataList1.set(mCallStateManager, callDataList);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(0);
        CallData callData1 = mock(CallData.class);
        when(callData1.getCallId()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(0);
        callDataList.add(callData);
        callDataList.add(callData1);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, null);
        when(phoneServiceManager.getAudioState("AAAA")).thenReturn(3);
        mCallStateManager.sendBroadcastOnOkPress();
    }

    /**
     * @brief test case for sendBroadcastOnOkPress with audio state connecting
     *
     */
    @Test
    public void test_sendBroadcastOnOkPress_withAudioConnecting() throws Exception {
        List<CallData> callDataList = new ArrayList<>(2);
        Field callDataList1 = CallStateManager.class.getDeclaredField("mCallDataList");
        callDataList1.setAccessible(true);
        callDataList1.set(mCallStateManager, callDataList);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(0);
        CallData callData1 = mock(CallData.class);
        when(callData1.getCallId()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(0);
        callDataList.add(callData);
        callDataList.add(callData1);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.getAudioState("AAAA")).thenReturn(1);
        mCallStateManager.sendBroadcastOnOkPress();
    }

    /**
     * @brief test case for sendBroadcastOnOkPress with audio state disconnected
     *
     */
    @Test
    public void test_sendBroadcastOnOkPress_withAudioDisConnected() throws Exception {
        List<CallData> callDataList = new ArrayList<>(2);
        Field callDataList1 = CallStateManager.class.getDeclaredField("mCallDataList");
        callDataList1.setAccessible(true);
        callDataList1.set(mCallStateManager, callDataList);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(0);
        CallData callData1 = mock(CallData.class);
        when(callData1.getCallId()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(0);
        callDataList.add(callData);
        callDataList.add(callData1);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.getAudioState("AAAA")).thenReturn(0);
        mCallStateManager.sendBroadcastOnOkPress();
    }

    /**
     * @brief test case for sendBroadcastOnOkPress with audio state disconnected
     *
     */
    @Test
    public void test_sendBroadcastOnOkPress_withAudioConnected() throws Exception {
        List<CallData> callDataList = new ArrayList<>(2);
        Field callDataList1 = CallStateManager.class.getDeclaredField("mCallDataList");
        callDataList1.setAccessible(true);
        callDataList1.set(mCallStateManager, callDataList);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(0);
        CallData callData1 = mock(CallData.class);
        when(callData1.getCallId()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(0);
        callDataList.add(callData);
        callDataList.add(callData1);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.getAudioState("AAAA")).thenReturn(2);
        mCallStateManager.sendBroadcastOnOkPress();
    }

    /**
     * @brief test case for sendBroadcastOnOkPress with incoming call
     *
     */
    @Test
    public void test_sendBroadcastOnOkPress_withIncomingCall() throws Exception {
        List<CallData> callDataList = new ArrayList<>(2);
        Field callDataList1 = CallStateManager.class.getDeclaredField("mCallDataList");
        callDataList1.setAccessible(true);
        callDataList1.set(mCallStateManager, callDataList);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(4);
        CallData callData1 = mock(CallData.class);
        when(callData1.getCallId()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(7);
        callDataList.add(callData);
        callDataList.add(callData1);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        PackageManager value = mock(PackageManager.class);
        Intent intent = new Intent();
        Bundle bundle = new Bundle();
        intent.putExtras(bundle);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        when(context.getPackageManager()).thenReturn(value);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        when(value.queryBroadcastReceivers(intent,
                PhoneConstants.PopupFlags.FLAG_ZERO)).thenReturn(resolveInfoList);
        mCallStateManager.sendBroadcastOnOkPress();
    }

    /**
     * @brief test case for sendBroadcastOnOkPress with incoming call and phoneServiceManager null
     *
     */
    @Test
    public void test_sendBroadcastOnOkPress_withIncomingCallAndPsmObjectNull() throws Exception {
        List<CallData> callDataList = new ArrayList<>(2);
        Field callDataList1 = CallStateManager.class.getDeclaredField("mCallDataList");
        callDataList1.setAccessible(true);
        callDataList1.set(mCallStateManager, callDataList);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(4);
        CallData callData1 = mock(CallData.class);
        when(callData1.getCallId()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("AAAA");
        when(callData1.getCallStatus()).thenReturn(7);
        callDataList.add(callData);
        callDataList.add(callData1);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, null);
        mCallStateManager.sendBroadcastOnOkPress();
    }

    /**
     * @brief test case for isIncomingCallOnBothPhones with callDataList null
     *
     */
    @Test
    public void test_isIncomingCallOnBothPhones_withCallDataListNull() throws Exception {
        List<CallData> callDataList = null;
        mCallStateManager.isIncomingCallOnBothPhones(callDataList, true);
    }

    /**
     * @brief test case for isIncomingCallOnBothPhones with callData null
     *
     */
    @Test
    public void test_isIncomingCallOnBothPhones_withCallDataNull() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        callData=null;
        callDataList.add(callData);
        mCallStateManager.isIncomingCallOnBothPhones(callDataList, true);
    }

    /**
     * @brief test case for isIncomingCallOnBothPhones with callData null
     */
    @Test
    public void test_isIncomingCallInDifferentDevice() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("device1");
        when(callData.getCallStatus()).thenReturn(0);
        CallData callData1 = mock(CallData.class);
        when(callData1.getCallId()).thenReturn(2);
        when(callData1.getDeviceId()).thenReturn("device2");
        when(callData1.getCallStatus()).thenReturn(4);
        callDataList.add(callData);
        callDataList.add(callData1);
        Method method = CallStateManager.class.getDeclaredMethod(
                "isIncomingCallInDifferentDevice", List.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, callDataList);
    }

    /**
     * @brief test case for isAnyDeviceConnected
     *
     */
    @Test
    public void test_isAnyDeviceConnected() throws Exception {
        Assert.assertEquals(false, mCallStateManager.isAnyDeviceConnected());
    }

    /**
     * @brief test case for removeFromConferenceMap
     *
     */
    @Test
    public void test_removeFromConferenceMap() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("removeFromConferenceMap", String.class, String.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, "deviceId", "telecomId");
    }

    /**
     * @brief test case for removeFromConferenceMap with mConfCallsMap contains deviceId
     *
     */
    @Test
    public void test_removeFromConferenceMap_withMapContainsDeviceId() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("removeFromConferenceMap", String.class, String.class);
        method.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mConfCallsMap");
        field.setAccessible(true);
        Map<String, Map<String, CallData>> mConfCallsMap = mock(Map.class);
        Map<String, CallData> value = mock(Map.class);
        field.set(mCallStateManager, mConfCallsMap);
        when(mConfCallsMap.containsKey("deviceId")).thenReturn(true);
        when(mConfCallsMap.get("deviceId")).thenReturn(value);
        method.invoke(mCallStateManager, "deviceId", "telecomId");
    }

    /**
     * @brief test case for removeFromConferenceMap with deviceId null
     *
     */
    @Test
    public void test_removeFromConferenceMap_withDeviceIdNull() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("removeFromConferenceMap", String.class, String.class);
        method.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mConfCallsMap");
        field.setAccessible(true);
        Map mConfCallsMap = mock(Map.class);
        field.set(mCallStateManager, mConfCallsMap);
        when(mConfCallsMap.containsKey("deviceId")).thenReturn(true);
        method.invoke(mCallStateManager, "deviceId", "telecomId");
    }

    /**
     * @brief test case for updateExistingCallData
     *
     */
    @Test
    public void test_updateExistingCallData() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("updateExistingCallData", Call.class, CallData.class);
        method.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        method.invoke(mCallStateManager, mCall, callData);
    }

    /**
     * @brief test case for updateExistingCallData with create callData from call success
     *
     */
    @Test
    public void test_updateExistingCallData_withCallDataFromCallSuccess() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("updateExistingCallData", Call.class, CallData.class);
        method.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Call.Details details = mock(Call.Details.class);
        Call call = mock(Call.class);
        when(call.getDetails()).thenReturn(details);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value);
        method.invoke(mCallStateManager, call, callData);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with Parameter
     *
     */
    @Test
    public void test_isCheckAutoConnectedDevice() throws Exception {
        List<CallData> list = Arrays.<CallData>asList(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true,
                true, true));
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isCheckAutoConnectedDevice", List.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        CopyOnWriteArrayList<String> lst = new CopyOnWriteArrayList<String>();
        lst.add("deviceId");
        Field phoneServiceManager = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        phoneServiceManager.setAccessible(true);
        mphoneServiceManager=PhoneServiceManager.getInstance(null);
        phoneServiceManager.set(mCallStateManager, mphoneServiceManager);
        privateMethod.invoke(mCallStateManager, list);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with Parameter with call status terminated
     *
     */
    @Test
    public void test_isCheckAutoConnectedDevice_withCallEnd() throws Exception {
        List<CallData> list = Arrays.<CallData>asList(new CallData(7, "callNumber", 0, "deviceId",
                "telecomCallId", true, true,
                true, true));
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isCheckAutoConnectedDevice", List.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        CopyOnWriteArrayList<String> lst = new CopyOnWriteArrayList<String>();
        lst.add("deviceId");
        Field phoneServiceManager = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        phoneServiceManager.setAccessible(true);
        mphoneServiceManager=PhoneServiceManager.getInstance(null);
        phoneServiceManager.set(mCallStateManager, mphoneServiceManager);
        privateMethod.invoke(mCallStateManager, list);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with auto connection false
     *
     */
    @Test
    public void test_isCheckAutoConnectedDevice_withNoAutoConnect() throws Exception {
        List<CallData> list = Arrays.<CallData>asList(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true,
                true, true));
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isCheckAutoConnectedDevice", List.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        CopyOnWriteArrayList<String> lst = new CopyOnWriteArrayList<String>();
        lst.add("deviceId");
        Field phoneServiceManager = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        phoneServiceManager.setAccessible(true);
        mphoneServiceManager=PhoneServiceManager.getInstance(null);
        phoneServiceManager.set(mCallStateManager, mphoneServiceManager);
        String pairInProgressDeviceId = "abc";
        Field field1 = CallStateManager.class.getDeclaredField("mPairInProgressDeviceId");
        field1.setAccessible(true);
        field1.set(mCallStateManager, pairInProgressDeviceId);
        privateMethod.invoke(mCallStateManager, list);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with valid call
     *
     */
    @Test
    public void test_isCheckAutoConnectedDevice_withCall() throws Exception {
        List<CallData> list = Arrays.<CallData>asList(new CallData(0, "callNumber", 1, "AAAA",
                "telecomCallId", true, true,
                true, true));
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isCheckAutoConnectedDevice", List.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        Call call = mock(Call.class);
        HashMap<Integer, Boolean> deviceDataMap=mock(HashMap.class);
        HashMap<String, Long> deviceConnectionMap=mock(HashMap.class);
        Map<String, DeviceData> pairedDeviceListMap = mock(Map.class);
        newPair= new Pair<>(callData,call);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallId()).thenReturn(1);
        CopyOnWriteArrayList<String> lst = new CopyOnWriteArrayList<String>();
        lst.add("deviceId");
        Field phoneServiceManager = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        phoneServiceManager.setAccessible(true);
        mphoneServiceManager=PhoneServiceManager.getInstance(null);
        phoneServiceManager.set(mCallStateManager, mphoneServiceManager);
        mIdToCallMap=mock(SparseArray.class);
        mDetails = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(mDetails);
        Field field = CallStateManager.class.getDeclaredField("mIdToCallMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mIdToCallMap);
        when(mIdToCallMap.get(1)).thenReturn(newPair);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        when(deviceConnectionMap.containsKey(callData.getDeviceId())).thenReturn(true);
        long value = 1000;
        when(deviceConnectionMap.get("AAAA")).thenReturn(value);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AAAA");
        privateMethod.invoke(mCallStateManager, list);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with same callId
     *
     */
    @Test
    public void test_isCheckAutoConnectedDevice_withSameCallId() throws Exception {
        List<CallData> list = Arrays.<CallData>asList(new CallData(0, "callNumber", 1, "AAAA",
                "telecomCallId", true, true,
                true, true));
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isCheckAutoConnectedDevice", List.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        CallData acceptedCallData = mock(CallData.class);
        Call call = mock(Call.class);
        HashMap<Integer, Boolean> deviceDataMap=mock(HashMap.class);
        HashMap<String, Long> deviceConnectionMap=mock(HashMap.class);
        Map<String, DeviceData> pairedDeviceListMap = mock(Map.class);
        newPair= new Pair<>(callData,call);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallId()).thenReturn(1);
        CopyOnWriteArrayList<String> lst = new CopyOnWriteArrayList<String>();
        lst.add("deviceId");
        Field phoneServiceManager = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        phoneServiceManager.setAccessible(true);
        mphoneServiceManager=PhoneServiceManager.getInstance(null);
        phoneServiceManager.set(mCallStateManager, mphoneServiceManager);
        mIdToCallMap=mock(SparseArray.class);
        mDetails = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(mDetails);
        Field field = CallStateManager.class.getDeclaredField("mIdToCallMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mIdToCallMap);
        when(mIdToCallMap.get(1)).thenReturn(newPair);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        when(deviceConnectionMap.containsKey(callData.getDeviceId())).thenReturn(true);
        long value = 1000;
        when(deviceConnectionMap.get("AAAA")).thenReturn(value);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AAAA");
        Field field1 = CallStateManager.class.getDeclaredField("mAcceptedCallData");
        field1.setAccessible(true);
        field1.set(mCallStateManager,acceptedCallData);
        when(acceptedCallData.getCallId()).thenReturn(1);
        privateMethod.invoke(mCallStateManager, list);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with deviceconnection map empty
     *
     */
    @Test
    public void test_isCheckAutoConnectedDevice_withDeviceConnectionMapEmpty() throws Exception {
        List<CallData> list = Arrays.<CallData>asList(new CallData(0, "callNumber", 1, "AAAA",
                "telecomCallId", true, true,
                true, true));
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isCheckAutoConnectedDevice", List.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        Call call = mock(Call.class);
        HashMap<String, Long> deviceConnectionMap=mock(HashMap.class);
        newPair= new Pair<>(callData,call);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallId()).thenReturn(1);
        CopyOnWriteArrayList<String> lst = new CopyOnWriteArrayList<String>();
        lst.add("deviceId");
        Field phoneServiceManager = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        phoneServiceManager.setAccessible(true);
        mphoneServiceManager=PhoneServiceManager.getInstance(null);
        phoneServiceManager.set(mCallStateManager, mphoneServiceManager);
        mIdToCallMap=mock(SparseArray.class);
        mDetails = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(mDetails);
        Field field = CallStateManager.class.getDeclaredField("mIdToCallMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mIdToCallMap);
        when(mIdToCallMap.get(1)).thenReturn(newPair);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        privateMethod.invoke(mCallStateManager, list);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with Parameter
     *
     */
    @Test
    public void test_checkAudioConnect() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("checkAudioConnect", CallData.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        privateMethod.invoke(mCallStateManager, callData);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with audio connected
     *
     */
    @Test
    public void test_checkAudioConnect_withAudioConnected() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("checkAudioConnect", CallData.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        Map<String, Integer> audioDataMap = mock(Map.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Field field = CallStateManager.class.getDeclaredField("mAudioDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, audioDataMap);
        when(audioDataMap.get("AAAA")).thenReturn(2);
        privateMethod.invoke(mCallStateManager, callData);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with audio disconnected
     *
     */
    @Test
    public void test_checkAudioConnect_withAudioDisConnected() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("checkAudioConnect", CallData.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        Map<String, Integer> audioDataMap = mock(Map.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Field field = CallStateManager.class.getDeclaredField("mAudioDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, audioDataMap);
        when(audioDataMap.get("AAAA")).thenReturn(0);
        privateMethod.invoke(mCallStateManager, callData);
    }

    /**
     * @brief test case for isCheckAutoConnectedDevice with audio connectind
     *
     */
    @Test
    public void test_checkAudioConnect_withAudioConnecting() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("checkAudioConnect", CallData.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        Map<String, Integer> audioDataMap = mock(Map.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Field field = CallStateManager.class.getDeclaredField("mAudioDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, audioDataMap);
        when(audioDataMap.get("AAAA")).thenReturn(1);
        privateMethod.invoke(mCallStateManager, callData);
    }

    /**
     * @brief test case for newCallData method
     *
     */
    @Test
    public void test_newCallData() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("newCallData", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for updateExistingCallData with create callData from call success
     *
     */
    @Test
    public void test_newCallData_withCallDataFromCallSuccess() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("newCallData", Call.class);
        method.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Call.Details details = mock(Call.Details.class);
        Call call = mock(Call.class);
        when(call.getDetails()).thenReturn(details);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value);
        method.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for updateExistingCallData with create callData from call success and valid call
     *
     */
    @Test
    public void test_newCallData_withCallNotEnd() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("newCallData", Call.class);
        method.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(2);
        Call.Details details = mock(Call.Details.class);
        Call call = mock(Call.class);
        when(call.getDetails()).thenReturn(details);
        when(call.getState()).thenReturn(1);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        when(details.getAccountHandle()).thenReturn(value);
        method.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for init method
     *
     */
    @Test
    public void test_init() throws Exception {
        Method method = CallStateManager.class.getDeclaredMethod("init");
        method.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field.set(mCallStateManager, mDeviceServiceStatus);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief Testcase for test update MicMuteOnConnect when audio disconnected
     */
    @Test
    public void test_updateMicMuteOnDisConnect_AudioDisconnect() throws Exception {
        int audioState = PhoneServiceConstants.STATE_AUDIO_DISCONNECTED;
        Method privateMethod = CallStateManager.class.getDeclaredMethod("updateMicMuteOnDisConnect", int.class);
        privateMethod.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mPhoneAudioSignalProcessingManager");
        field.setAccessible(true);
        PhoneAudioSignalProcessingManager phoneAudioSignalProcessingManager = mock(PhoneAudioSignalProcessingManager.class);
        field.set(mCallStateManager, phoneAudioSignalProcessingManager);
        when(phoneAudioSignalProcessingManager.getMuteStatus()).thenReturn(true);
        privateMethod.invoke(mCallStateManager, audioState);
    }

    /**
     * @brief test case for IsAudioConnectedInHeadUnit with Parameter
     */
    @Test
    public void test_isAudioConnectedInHeadUnit() throws Exception {
        ArrayList<String> audiomapvalues = new ArrayList<String>();
        audiomapvalues.add("AAA");
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isAudioConnectedInHeadUnit", List.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals(true, privateMethod.invoke(mCallStateManager, audiomapvalues));
    }
    /**
     * @brief test case for IsAudioConnectedInHeadUnit withoutparameter Parameter
     */
    @Test
    public void test_isAudioConnectedInHeadUnit_withoutParameter() throws Exception {
        ArrayList<String> audiomapvalues = new ArrayList<String>();
        audiomapvalues.add("AAA");
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isAudioConnectedInHeadUnit");
        privateMethod.setAccessible(true);
        Assert.assertEquals(true, privateMethod.invoke(mCallStateManager));
    }
    /**
     * @brief Private method to create innerclass object
     */
    public Object CallCallback_Constructor() throws Exception
    {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager$CallCallback");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallStateManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mCallStateManager);
    }
    /**
     * @brief test case for a onParentChanged in a sub class- CallCallback
     *
     */
    @Test
    public void test_onParentChanged_callCallback() throws Exception {
        Object obj = CallCallback_Constructor();
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onParentChanged", Call.class, Call.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, mCall, mCall);
    }
    /**
     * @brief test case for a onDetailsChanged in a sub class- CallCallback
     */
    @Test
    public void test_onDetailsChanged_callCallback() throws Exception {
        Object obj = CallCallback_Constructor();
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onDetailsChanged", Call.class, Call.Details.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, mCall, mDetails);
    }

    /**
     * @brief test case for a onDetailsChanged in a sub class- CallCallback
     */
    @Test
    public void test_onDetailsChanged() throws Exception {
        Call call = mock(Call.class);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        when(call.getDetails().getAccountHandle()).thenReturn(value);
        when(call.getDetails().getAccountHandle().getId()).thenReturn("AAAA");
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.getOwnPhoneNumber(call)).thenReturn(true);
        Object obj = CallCallback_Constructor();
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onDetailsChanged", Call.class, Call.Details.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, call, details);
    }

    /**
     * @brief test case for a onStateChanged in a sub class- CallCallback
     *
     */
    @Test
    public void test_onStateChanged_callCallback() throws Exception {
        Object obj = CallCallback_Constructor();
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onStateChanged", Call.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, mCall, 2);
    }

    /**
     * @brief test case for run method in a sub class DurationRunnable
     */
    @Test
    public void test_run_durationRunnable() throws Exception {
        setPrivateField("mDefaultCallDuration", 5);
        setPrivateField("mHandler", mHandler);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager$DurationRunnable");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallStateManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mCallStateManager);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field.set(mCallStateManager, mDeviceServiceStatus);
        privateMethod.invoke(obj);
    }

    /**
     * @brief test case for run method in a sub class DurationRunnable with call duration less -2.
     */
    @Test
    public void test_run_withCallduration() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mDefaultCallDuration");
        field.setAccessible(true);
        long defaultCallDuration = -2;
        field.set(mCallStateManager, defaultCallDuration);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager$DurationRunnable");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallStateManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mCallStateManager);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief test case for run method in a sub class DefaultDurationRunnable
     *
     */
    @Test
    public void test_run_defaultDurationRunnable() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager$DefaultDurationRunnable");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallStateManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mCallStateManager);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief test case for run method in a sub class DefaultDurationRunnable with
     * DefaultHandler not null.
     */
    @Test
    public void test_run_defaultHandlerNotNull() throws Exception {
        setPrivateField("mDefaultHandler", mHandler);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager$DefaultDurationRunnable");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallStateManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mCallStateManager);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief test case for a inBandSupported method
     */
    @Test
    public void test_inBandSupported() throws Exception {
        Method privateMethod = null;
        privateMethod = mCallStateManager.getClass().getDeclaredMethod("inBandSupported", CallData.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        privateMethod.invoke(mCallStateManager, callData);
    }

    /**
     * @brief test case for run method in a sub class EndLessPairingTimeOut
     */
    @Test
    public void test_EndLessPairingTimeOut() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager$EndLessPairingTimeOut");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallStateManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mCallStateManager);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief Method to clear paired device id
     */
    @Test
    public void test_clearPairedDeviceId() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("clearPairedDeviceId");
        privateMethod.setAccessible(true);
        Field field = CallStateManager.class.getDeclaredField("mEndlessProgressTimeHandler");
        field.setAccessible(true);
        Handler mEndlessProgressTimeHandler = mock(Handler.class);
        field.set(mCallStateManager, mEndlessProgressTimeHandler);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for run method populateConnectionMap
     */
    @Test
    public void test_populateConnectionMap() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("populateConnectionMap");
        privateMethod.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        setPrivateField("mDeviceServiceStatus", mDeviceServiceStatus);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief Method to manageScoForValidCallAndAudioInHu
     */
    @Test
    public void test_manageScoForValidCallAndAudioInHu() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("manageScoForValidCallAndAudioInHu");
        privateMethod.setAccessible(true);
        PhoneAudioManager mPhoneAudioManager = mock(PhoneAudioManager.class);
        setPrivateField("mPhoneAudioManager", mPhoneAudioManager);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for a inBandSupported method with audio disconnected.
     */
    @Test
    public void test_inBandSupported_withAudioDisconnected() throws Exception {
        Method privateMethod = null;
        privateMethod = mCallStateManager.getClass().getDeclaredMethod("inBandSupported", CallData.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Map<String, Integer> audioDataMap = mock(Map.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Field field = CallStateManager.class.getDeclaredField("mAudioDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, audioDataMap);
        when(audioDataMap.get("AAAA")).thenReturn(1);
        privateMethod.invoke(mCallStateManager, callData);
    }

    /**
     * @brief test case for a inBandSupported method with audio connected.
     */
    @Test
    public void test_inBandSupported_withAudioConnected() throws Exception {
        Method privateMethod = null;
        privateMethod = mCallStateManager.getClass().getDeclaredMethod("inBandSupported", CallData.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Map<String, Integer> audioDataMap = mock(Map.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Field field = CallStateManager.class.getDeclaredField("mAudioDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, audioDataMap);
        when(audioDataMap.get("AAAA")).thenReturn(2);
        privateMethod.invoke(mCallStateManager, callData);
    }


    /**
     * @brief test case for a ringtonePlay method
     */
    @Test
    public void test_ringtonePlay() throws Exception {
        PhoneInfotainmentStateManager phoneInfotainmentStateManager=mock(PhoneInfotainmentStateManager.class);
        mPhoneServiceManager = mock(PhoneServiceManager.class);
        when(mPhoneServiceManager.getIsmManager()).thenReturn(phoneInfotainmentStateManager);
        Method privateMethod = null;
        privateMethod = mCallStateManager.getClass().getDeclaredMethod("ringtonePlay", CallData.class);
        privateMethod.setAccessible(true);
        Field inbandSupportManager = CallStateManager.class.getDeclaredField("mInbandSupportManager");
        inbandSupportManager.setAccessible(true);
        InbandSupportManager mInbandSupportManager = mock(InbandSupportManager.class);
        inbandSupportManager.set(mCallStateManager, mInbandSupportManager);
        when(mInbandSupportManager.isRingtonePlaying()).thenReturn(true);
        Field PhoneServiceManager = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        PhoneServiceManager.setAccessible(true);
        PhoneServiceManager.set(mCallStateManager, mPhoneServiceManager);
        Field field = CallStateManager.class.getDeclaredField("mCountDownTimer");
        field.setAccessible(true);
        CountDownTimer mCountDownTimer = mock(CountDownTimer.class);
        field.set(mCallStateManager, mCountDownTimer);
        mCallData = mock(CallData.class);
        when(mCallData.getDeviceId()).thenReturn("AAA");
        privateMethod.invoke(mCallStateManager, mCallData);
    }

    /**
     * @brief test case for a setIsIncomingCallOpen method
     * @throws Exception
     */
    @Test
    public void test_setIsIncomingCallOpen() throws Exception{
        Method privateMethod = CallStateManager.class.getDeclaredMethod("setIsIncomingCallOpen", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, true);
    }

    /**
     * @brief test case for a setListenerForMicMuteStateChange method
     * @throws Exception
     */
    @Test
    public void test_setListenerForMicMuteStateChange() throws Exception {
        mCallStateManager.setListenerForMicMuteStateChange();
    }

    /**
     * @brief test case for a setListenerForMicMuteStateChange method with PhoneAudioSignalProcessingManager object not null
     * @throws Exception
     */
    @Test
    public void test_setListenerForMicMuteStateChange_withPhoneAudioSignalProcessingManager() throws Exception {
        Field field = CallStateManager.class.getDeclaredField("mPhoneAudioSignalProcessingManager");
        field.setAccessible(true);
        PhoneAudioSignalProcessingManager phoneAudioSignalProcessingManager = mock(PhoneAudioSignalProcessingManager.class);
        field.set(mCallStateManager, phoneAudioSignalProcessingManager);
        when(PhoneAudioSignalProcessingManager.getInstance()).thenReturn(phoneAudioSignalProcessingManager);
        mCallStateManager.setListenerForMicMuteStateChange();
    }

    /**
     * @brief test case for a setPairingStatus method
     * @throws Exception
     */
    @Test
    public void test_setPairingStatus() throws Exception {
        mDeviceData = new DeviceData();
        mCallStateManager.setPairingStatus(1, mDeviceData);
    }

    /**
     * @brief test case for a setPairingStatus method with Status Success
     * @throws Exception
     */
    @Test
    public void test_setPairingStatus_withStatusSuccess() throws Exception {
        mDeviceData = new DeviceData();
        Field field = CallStateManager.class.getDeclaredField("mPairInProgressDeviceId");
        field.setAccessible(true);
        String mPairInProgressDeviceId ="";
        field.set(mCallStateManager, mPairInProgressDeviceId);
        Field field1 = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field1.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field1.set(mCallStateManager, phoneServiceManager);
        mCallStateManager.setPairingStatus(2, mDeviceData);
    }

    /**
     * @brief test case for a setPairingStatus method with Status not Progress or Success
     * @throws Exception
     */
    @Test
    public void test_setPairingStatus_withStatusElse() throws Exception {
        mDeviceData = new DeviceData();
        mCallStateManager.setPairingStatus(0, mDeviceData);
    }

    /**
     * @brief test case for a checkScoConnection method.
     * @throws Exception
     */
    @Test
    public void test_checkScoConnection() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("checkScoConnection");
        method.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("deviceId");
        deviceDataList.add(deviceData);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        setPrivateField("mDeviceServiceStatus", mDeviceServiceStatus);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case for a checkScoConnectionForRing method.
     * @throws Exception
     */
    @Test
    public void test_checkScoConnectionForRing() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("checkScoConnectionForRing", CallData.class);
        method.setAccessible(true);
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        PhoneInfotainmentStateManager phoneInfotainmentStateManager=mock(PhoneInfotainmentStateManager.class);
        when(phoneServiceManager.getIsmManager()).thenReturn(phoneInfotainmentStateManager);
        method.invoke(mCallStateManager, data);
    }

    /**
     * @brief test case for a checkScoConnectionForRing method with Apple device.
     * @throws Exception
     */
    @Test
    public void test_checkScoConnectionForRing_withAppleDevice() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("checkScoConnectionForRing", CallData.class);
        method.setAccessible(true);
        CallData data = mock(CallData.class);
        when(data.getDeviceId()).thenReturn("AAAA");
        Map<String, Integer> audioDataMap = mock(Map.class);
        Field field3 = CallStateManager.class.getDeclaredField("mAudioDataMap");
        field3.setAccessible(true);
        field3.set(mCallStateManager, audioDataMap);
        when(audioDataMap.get("AAAA")).thenReturn(1);
        PhoneAudioManager mPhoneAudioManager = mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        when(mPhoneAudioManager.isAppleDevice("AAAA")).thenReturn(true);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        PhoneInfotainmentStateManager phoneInfotainmentStateManager=mock(PhoneInfotainmentStateManager.class);
        when(phoneServiceManager.getIsmManager()).thenReturn(phoneInfotainmentStateManager);
        method.invoke(mCallStateManager, data);
    }

    /**
     * @brief test case for a checkScoConnectionForRing method.
     * @throws Exception
     */
    @Test
    public void test_checkScoConnectionForRing_null() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("checkScoConnectionForRing", CallData.class);
        method.setAccessible(true);
        CallData data = null;

        method.invoke(mCallStateManager, data);
    }

    /**
     * @brief test case for a startRingTimer method.
     * @throws Exception
     */
    @Test
    public void test_startRingTimer() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("startRingTimer", CallData.class);
        method.setAccessible(true);
        CallData data = new CallData();

        method.invoke(mCallStateManager, data);
    }

    /**
     * @brief test case for a availableInConfMap method.
     * @throws Exception
     */
    @Test
    public void test_availableInConfMap() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("availableInConfMap", CallData.class);
        method.setAccessible(true);
        CallData callData=mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Field field = CallStateManager.class.getDeclaredField("mConfCallsMap");
        field.setAccessible(true);
        Map confCallsMap = mock(Map.class);
        field.set(mCallStateManager, confCallsMap);
        when(confCallsMap.containsKey("AAAA")).thenReturn(true);
        method.invoke(mCallStateManager, callData);
    }

    /**
     * @brief test case for a availableInConfMap method with mConfCallsMap get deviceId not null.
     * @throws Exception
     */
    @Test
    public void test_availableInConfMap_withConfCallsMap() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("availableInConfMap", CallData.class);
        method.setAccessible(true);
        CallData callData=mock(CallData.class);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Field field = CallStateManager.class.getDeclaredField("mConfCallsMap");
        field.setAccessible(true);
        Map confCallsMap = mock(Map.class);
        field.set(mCallStateManager, confCallsMap);
        when(confCallsMap.get("AAAA")).thenReturn("AAAA");
        method.invoke(mCallStateManager, callData);
    }

    /**
     * @brief test case for a availableInConfMap method with callData null.
     * @throws Exception
     */
    @Test
    public void test_availableInConfMap_withCallDataNull() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("availableInConfMap", CallData.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, mCallData);
    }

    /**
     * @brief test case for a closeIncomingCallPopup method.
     * @throws Exception
     */
    @Test
    public void test_closeIncomingCallPopup() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("closeIncomingCallPopup", List.class);
        method.setAccessible(true);
        List<CallData> list = new ArrayList<>();
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        list.add(data);
        method.invoke(mCallStateManager, list);
    }

    /**
     * @brief test case for a isLastIncomingCallStatusChanged method.
     * @throws Exception
     */
    @Test
    public void test_isLastIncomingCallStatusChanged() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("isLastIncomingCallStatusChanged", List.class);
        method.setAccessible(true);
        List<CallData> list = new ArrayList<>();
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        list.add(data);
        method.invoke(mCallStateManager, list);
    }

    /**
     * @brief test case for a isCheckIncomingCallAvailable method.
     * @throws Exception
     */
    @Test
    public void test_isCheckIncomingCallAvailable() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("isCheckIncomingCallAvailable", List.class);
        method.setAccessible(true);
        List<CallData> list = new ArrayList<>();
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        list.add(data);
        method.invoke(mCallStateManager, list);
    }

    /**
     * @brief test case for a isAllNotifiedCallsEnded method.
     * @throws Exception
     */
    @Test
    public void test_isAllNotifiedCallsEnded() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("isAllNotifiedCallsEnded", CallData.class);
        method.setAccessible(true);
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        Assert.assertEquals(false, method.invoke(mCallStateManager, data));
    }

    /**
     * @brief test case for a isNotifiedIncomingEndedWithPrivateMode method.
     * @throws Exception
     */
    @Test
    public void test_isNotifiedIncomingEndedWithPrivateMode() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("isNotifiedIncomingEndedWithPrivateMode", CallData.class);
        method.setAccessible(true);
        CallData data = new CallData();
        data.setDeviceId("deviceId");
        Assert.assertEquals(false, method.invoke(mCallStateManager, data));
    }

    /**
     * @brief test case for a removeCallDataOfDisconnectedDevice method.
     * @throws Exception
     */
    @Test
    public void test_removeCallDataOfDisconnectedDevice() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("deviceId");
        mCallDataMap.put("deviceId",data);
        setPrivateField("mCallDataMap",mCallDataMap);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("removeCallDataOfDisconnectedDevice", String.class);
        method.setAccessible(true);
        Assert.assertEquals(true, method.invoke(mCallStateManager, "deviceId"));
    }

    /**
     * @brief test case for a notifiedIncomingData method.
     * @throws Exception
     */
    @Test
    public void test_notifiedIncomingData() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("notifiedIncomingData");
        method.setAccessible(true);
        Field notifiedCallList = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        notifiedCallList.setAccessible(true);
        Map<String, CallData> callList = mock(Map.class);
        notifiedCallList.set(mCallStateManager, callList);
        CallData data1 = mock(CallData.class);
        data1.setCallStatus(CallData.CALL_STATE_INCOMING);
        data1.setDeviceId("deviceId");
        data1.setCallId(2);
        when(data1.getCallStatus()).thenReturn(4);
        when(data1.getDeviceId()).thenReturn("deviceId");
        when(data1.getCallId()).thenReturn(1);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(data1);
        when(callList.values()).thenReturn(callDataList);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case for a notifiedIncomingData method with incomingData null.
     * @throws Exception
     */
    @Test
    public void test_notifiedIncomingData_withIncomingDatanull() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("notifiedIncomingData");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case for a notifiedCallDataContainsOnlyIncoming method with incomingData null.
     * @throws Exception
     */
    @Test
    public void test_notifiedCallDataContainsOnlyIncoming_withIncomingDatanull() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("notifiedCallDataContainsOnlyIncoming", CallData.class);
        method.setAccessible(true);
        CallData data = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(data);
        method.invoke(mCallStateManager, data);
    }

    /**
     * @brief test case for a notifiedCallDataContainsOnlyIncoming method.
     * @throws Exception
     */
    @Test
    public void test_notifiedCallDataContainsOnlyIncoming() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("notifiedCallDataContainsOnlyIncoming", CallData.class);
        method.setAccessible(true);
        CallData data = mock(CallData.class);
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("deviceId");
        data.setCallId(2);
        when(data.getDeviceId()).thenReturn("deviceId");
        when(data.getCallId()).thenReturn(1);
        CallData data1 = mock(CallData.class);
        data1.setCallStatus(CallData.CALL_STATE_INCOMING);
        data1.setDeviceId("deviceId");
        data1.setCallId(2);
        when(data1.getCallStatus()).thenReturn(4);
        when(data1.getDeviceId()).thenReturn("deviceId");
        when(data1.getCallId()).thenReturn(1);
        Map<String, CallData> callList = mock(Map.class);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(data1);
        Field notifiedCallList = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        notifiedCallList.setAccessible(true);
        notifiedCallList.set(mCallStateManager, callList);
        when(callList.values()).thenReturn(callDataList);
        method.invoke(mCallStateManager, data);
    }

    /**
     * @brief test case for a isNonIncomingCallInPrivate method.
     * @throws Exception
     */
    @Test
    public void test_isNonIncomingCallInPrivate() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("isNonIncomingCallInPrivate");
        method.setAccessible(true);
        CallData data = mock(CallData.class);
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("deviceId");
        data.setCallId(2);
        when(data.getDeviceId()).thenReturn("deviceId");
        when(data.getCallStatus()).thenReturn(4);
        Map<String, CallData> callList = mock(Map.class);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(data);
        Field notifiedCallList = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        notifiedCallList.setAccessible(true);
        notifiedCallList.set(mCallStateManager, callList);
        when(callList.values()).thenReturn(callDataList);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case for a isNonIncomingCallInPrivate method with incomingData null.
     * @throws Exception
     */
    @Test
    public void test_isNonIncomingCallInPrivate_withIncomingDatanull() throws Exception {
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("isNonIncomingCallInPrivate");
        method.setAccessible(true);
        CallData data = new CallData();
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(data);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief test case for isIncomingInSameDevice method.
     * @throws Exception
     */
    @Test
    public void test_isIncomingInSameDevice() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("AAA");
        mCallDataMap.put("AAA",data);
        Field field = mCallStateManager.getClass().getDeclaredField("mCallDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataMap);
        mCallStateManager.isIncomingInSameDevice();
    }

    /**
     * @brief test case for holdActiveCallIfAvailable method.
     * @throws Exception
     */
    @Test
    public void test_holdActiveCallIfAvailable() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("AAA");
        mCallDataMap.put("AAA",data);
        Field field = mCallStateManager.getClass().getDeclaredField("mCallDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataMap);
        mCallStateManager.holdActiveCallIfAvailable();
    }

    /**
     * @brief test case for holdActiveCallIfAvailable method with call available on both phones
     * @throws Exception
     */
    @Test
    public void test_holdActiveCallIfAvailable_callAvailableOnBothPhones() throws Exception {

        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_HOLD);
        data.setDeviceId("AAA");
        mCallDataMap.put("AAA",data);
        data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_ACTIVE);
        data.setDeviceId("BBB");
        mCallDataMap.put("BBB",data);
        setPrivateField("mCallDataMap", mCallDataMap);
        System.out.print("Result :"+ mCallDataMap);
        mCallStateManager.holdActiveCallIfAvailable();
    }

    /**
     * @brief test case for holdActiveCallIfAvailable method with call not available on both phones
     * @throws Exception
     */
    @Test
    public void test_holdActiveCallIfAvailable_callNotAvailableOnBothPhones() throws Exception {

        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_HOLD);
        data.setDeviceId("AAA");
        mCallDataMap.put("AAA",data);
        setPrivateField("mCallDataMap", mCallDataMap);
        setPrivateField("mNotifiedCallList", mCallDataMap);
        mCallStateManager.holdActiveCallIfAvailable();
    }

    /**
     * @brief test case for holdActiveCallIfAvailable method with mNotifiedCallList null
     * @throws Exception
     */
    @Test
    public void test_holdActiveCallIfAvailable_withNotifiedCallListnull() throws Exception {

        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_HOLD);
        data.setDeviceId("AAA");
        mCallDataMap.put("AAA",data);
        setPrivateField("mCallDataMap", mCallDataMap);
        Field field = CallStateManager.class.getDeclaredField("mNotifiedCallList");
        field.setAccessible(true);
        field.set(mCallStateManager, null);
        mCallStateManager.holdActiveCallIfAvailable();
    }

    /**
     * @brief test case for holdActiveCallIfAvailable method with callDataList empty
     * @throws Exception
     */
    @Test
    public void test_holdActiveCallIfAvailable_withNoCall() throws Exception {
        mCallStateManager.holdActiveCallIfAvailable();
    }

    /**
     * @brief test case for getCallDataListFromMap method
     * @throws Exception
     */
    @Test
    public void test_getCallDataListFromMap() throws Exception {
        mCallStateManager.getCallDataListFromMap();
    }

    /**
     * @brief test case for activeCallDataList for incomingCall method.
     * @throws Exception
     */
    @Test
    public void test_activeCallDataList_incomingCall() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("AAA");
        mCallDataMap.put("AAA",data);
        Field field = mCallStateManager.getClass().getDeclaredField("mCallDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataMap);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("activeCallDataList", Map.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCallDataMap);
    }

    /**
     * @brief test case for activeCallDataList for incomingCall method with callDataMap null.
     * @throws Exception
     */
    @Test
    public void test_activeCallDataList_incomingCallCallDataMapnull() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("activeCallDataList", Map.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCallDataMapNull);
    }

    /**
     * @brief test case for activeCallDataList for activeCall method.
     * @throws Exception
     */
    @Test
    public void test_activeCallDataList_activeCall() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_ACTIVE);
        data.setDeviceId("AAA");
        mCallDataMap.put("AAA",data);
        Field field = mCallStateManager.getClass().getDeclaredField("mCallDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataMap);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("activeCallDataList", Map.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCallDataMap);
    }

    /**
     * @brief test case for holdActiveCallInPhone method with call data list size up to three.
     * @throws Exception
     */
    @Test
    public void test_holdActiveCallInPhone() throws Exception {

        CallData data;
        for (int i = 1; i<= 3; i++) {
            data = new CallData();
            ArrayList<CallData> callDataList;
            data.setCallStatus(CallData.CALL_STATE_ACTIVE);
            data.setDeviceId("A" + i);
            mCallDataMap.put("A" + i, data);
            setPrivateField("mCallDataMap", mCallDataMap);
            callDataList = new ArrayList<>(mCallDataMap.values());

            Method privateMethod = CallStateManager.class
                    .getDeclaredMethod("holdActiveCallInPhone", ArrayList.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mCallStateManager, callDataList);
        }
    }


    /**
     * @brief test case for holdActiveCall method.
     * @throws Exception
     */
    @Test
    public void test_holdActiveCall() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_ACTIVE);
        data.setDeviceId("AAA");
        mCallDataMap.put("AAA",data);
        Field field = mCallStateManager.getClass().getDeclaredField("mCallDataMap");
        field.setAccessible(true);
        field.set(mCallStateManager, mCallDataMap);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("holdActiveCall", CallData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, data);
    }

    /**
     * @brief test case for getHfpEnableStatus method.
     * @throws Exception
     */
    @Test
    public void test_getHfpEnableStatus() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("getHfpEnableStatus", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, "deviceId");
    }

    /**
     * @brief test case for notifyCallUnHold method.
     * @throws Exception
     */
    @Test
    public void test_notifyCallUnHold() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyCallUnHold", Call.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief test case for notifyCallUnHold method with valid call.
     * @throws Exception
     */
    @Test
    public void test_notifyCallUnHold_withCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyCallUnHold", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for notifyCallHold method.
     * @throws Exception
     */
    @Test
    public void test_notifyCallHold() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyCallHold", Call.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief test case for notifyCallHold method with valid call.
     * @throws Exception
     */
    @Test
    public void test_notifyCallHold_withCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyCallHold", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for notifyTerminateCall method.
     * @throws Exception
     */
    @Test
    public void test_notifyTerminateCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyTerminateCall", Call.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief test case for notifyTerminateCall method with valid call.
     * @throws Exception
     */
    @Test
    public void test_notifyTerminateCall_withCall() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("notifyTerminateCall", Call.class);
        privateMethod.setAccessible(true);
        Call call = mock(Call.class);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for isCallFromOwnNumber method with parameter null.
     * @throws Exception
     */
    @Test
    public void test_isCallFromOwnNumber_parameterNull() throws Exception {
        mCall =  null;
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isCallFromOwnNumber", Call.class);
        privateMethod.setAccessible(true);
        Boolean result = (Boolean) privateMethod.invoke(mCallStateManager, mCall);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief test case for isCallFromOwnNumber method.
     * @throws Exception
     */
    @Test
    public void test_isCallFromOwnNumber() throws Exception {
        Call call = mock(Call.class);
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("isCallFromOwnNumber", Call.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, call);
    }

    /**
     * @brief test case for getDeviceIdOnIncoming method.
     * @throws Exception
     */
    @Test
    public void test_getDeviceIdOnIncoming() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_HOLD);
        data.setDeviceId("DeviceId");
        mCallDataMap.put("DeviceId",data);
        setPrivateField("mCallDataMap", mCallDataMap);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("getDeviceIdOnIncoming");
        privateMethod.setAccessible(true);
        Assert.assertNotNull(privateMethod.invoke(mCallStateManager));
    }

    /**
     * @brief test case for getDeviceIdOnIncoming method with call state incoming.
     * @throws Exception
     */
    @Test
    public void test_getDeviceIdOnIncoming_callStateIncoming() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_INCOMING);
        data.setDeviceId("DeviceId");
        mCallDataMap.put("DeviceId",data);
        setPrivateField("mCallDataMap", mCallDataMap);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("getDeviceIdOnIncoming");
        privateMethod.setAccessible(true);
        Assert.assertNotNull(privateMethod.invoke(mCallStateManager));
    }

    /**
     * @brief test case for getDeviceIdOnIncoming method with call state incoming.
     * @throws Exception
     */
    @Test
    public void test_getCallId() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod("getCallId");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for populateHfpList method.
     * @throws Exception
     */
    @Test
    public void test_populateHfpList() throws Exception {
        setPrivateField("mDeviceConnectionMap", null);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("populateHfpList");
        privateMethod.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("deviceId");
        deviceDataList.add(deviceData);
        Field field = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field.set(mCallStateManager, mDeviceServiceStatus);
        when(mDeviceServiceStatus
                .getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE)).thenReturn(deviceDataList);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for populateHfpList method with deviceConnectionMap.
     * @throws Exception
     */
    @Test
    public void test_populateHfpList_withDeviceConnectionMap() throws Exception {
        setPrivateField("mDeviceConnectionMap", null);
        Method privateMethod = CallStateManager.class.getDeclaredMethod("populateHfpList");
        privateMethod.setAccessible(true);
        List<DeviceData> deviceDataList = new ArrayList<>();
        HashMap<String, Long> deviceConnectionMap=mock(HashMap.class);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("deviceId");
        deviceDataList.add(deviceData);
        Field field = CallStateManager.class.getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        field.set(mCallStateManager, mDeviceServiceStatus);
        when(mDeviceServiceStatus
                .getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE)).thenReturn(deviceDataList);
        Field field1 = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        field1.setAccessible(true);
        field1.set(mCallStateManager, deviceConnectionMap);
        privateMethod.invoke(mCallStateManager);
    }

    /**
     * @brief test case for a ringtonePlay method with callData null.
     */
    @Test
    public void test_ringtonePlay_callDataNull() throws Exception {
        Method privateMethod = null;
        mCallData = null;
        privateMethod = mCallStateManager.getClass().getDeclaredMethod("ringtonePlay", CallData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCallData);
    }

    /**
     *
     * @brief testcase for ExplicitFromImplicitIntentForPU0047 method with context null.
     *
     */
    @Test
    public void test_createExplicitFromImplicitIntentForPU0047_contextNull() throws Exception {
        setPrivateField("mContext", null);
        mCallStateManager.createExplicitFromImplicitIntentForPU0047(null, null);
    }

    /**
     * @brief testcase for createExplicitFromImplicitIntentForCloseIncoming method with context null.
     * @throws Exception
     */
    @Test
    public void test_createExplicitFromImplicitIntentForCloseIncoming_contextNull() throws Exception {
        setPrivateField("mContext", null);
        mCallStateManager.createExplicitFromImplicitIntentForCloseIncoming(null, null);
    }

    /**
     * @brief Test case to run checkDeviceDndStatus with parameter null.
     */
    @Test
    public void test_checkDeviceDndStatus_parameterNull() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        mCall = null;
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("checkDeviceDndStatus", Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief Test case to run getDeviceDataFromCall with parameter null.
     */
    @Test
    public void test_getDeviceDataFromCall_parameterNull() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        mCall = null;
        Method method = mCallStateManager
                .getClass()
                .getDeclaredMethod("getDeviceDataFromCall", Call.class);
        method.setAccessible(true);
        mDeviceData = new DeviceData();
        mDeviceData.setAutoReplyStatus(true);
        method.invoke(mCallStateManager, mCall);
    }

    /**
     * @brief testcase for setCallContactNameForPbapDevice method with call data null.
     */
    @Test
    public void test_setCallContactNameForPbapDevice_callDataNull() throws Exception {
        Assert.assertEquals(false, mCallStateManager
                .setCallContactNameForPbapDevice("pbapDeviceId"));
    }

    /**
     * @brief testcase for getNotifiedCallList method with callDataList null.
     */
    @Test
    public void test_getNotifiedCallList_callDataListNull() throws Exception {
        setPrivateField("mCallDataList", null);
        Assert.assertNull(mCallStateManager.getNotifiedCallList());
    }

    /**
     * @brief test case for a availableInConfMap method with parameter null.
     * @throws Exception
     */
    @Test
    public void test_availableInConfMap_parameterNull() throws Exception {
        mCallData = null;
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("availableInConfMap", CallData.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, mCallData);
    }

    /**
     * @brief test case for getHfpEnableStatus method with parameter null.
     * @throws Exception
     */
    @Test
    public void test_getHfpEnableStatus_parameterNull() throws Exception {
        String deviceId = null;
        Method privateMethod = CallStateManager.class.getDeclaredMethod("getHfpEnableStatus", String.class);
        privateMethod.setAccessible(true);
        Boolean result = (Boolean) privateMethod.invoke(mCallStateManager, deviceId);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief test case for sendBroadCastToCloseIncomingCallPopup method with parameter null.
     * @throws Exception
     */
    @Test
    public void test_sendBroadCastToCloseIncomingCallPopup_parameterNull() throws Exception {
        mCallData = null;
        Method privateMethod = CallStateManager.class.getDeclaredMethod
                ("sendBroadCastToCloseIncomingCallPopup", CallData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, mCallData);
    }

    /**
     * @brief test case for updateCallList method with parameter null.
     * @throws Exception
     */
    @Test
    public void test_updateCallList_parameterNull() throws Exception {
        List<Call> callList = null;
        Method privateMethod = CallStateManager.class.getDeclaredMethod
                ("updateCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mCallStateManager, callList);
    }

    /**
     * @brief test case for checkAndRemoveDisconnectedDevice method.
     * @throws Exception
     */
    @Test
    public void test_checkAndRemoveDisconnectedDevice() throws Exception {
        Method privateMethod = CallStateManager.class.getDeclaredMethod
                ("checkAndRemoveDisconnectedDevice", String.class);
        privateMethod.setAccessible(true);
        CallData callData = mock(CallData.class);
        CallData callData1 = mock(CallData.class);
        mCallDataMap=mock(HashMap.class);
        Map<String, String> deviceMapOnIncoming=mock(HashMap.class);
        List<CallData> mCallDataList = new ArrayList<>();
        when(callData.getCallStatus()).thenReturn(0);
        when(callData.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallStatus()).thenReturn(4);
        when(callData1.getTelecomCallId()).thenReturn("BB");
        mCallDataList.add(callData);
        mCallDataList.add(callData1);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        when(mCallDataMap.get("AAAA")).thenReturn(callData);
        Field field = CallStateManager.class.getDeclaredField("mDeviceMapOnIncoming");
        field.setAccessible(true);
        field.set(mCallStateManager, deviceMapOnIncoming);
        when(deviceMapOnIncoming.get("AAAA")).thenReturn("AA");
        when(deviceMapOnIncoming.get("BB")).thenReturn("BBB");
        privateMethod.invoke(mCallStateManager, "AAAA");
    }

    /**
     * @brief testcase for checkNotifyCallStatus method.
     * @throws Exception
     */
    @Test
    public void test_checkNotifyCallStatus_callDataListNotEmpty() throws Exception {
        CallData data = new CallData();
        data.setCallStatus(CallData.CALL_STATE_ACTIVE);
        mCallDataMap.put("B", data);
        setPrivateField("mNotifiedCallList", mCallDataMap);
        Assert.assertEquals(true, mCallStateManager.checkNotifyCallStatus());
    }

    /**
     * @brief testcase for getCallObjectFromCallData method with parameter null.
     */
    @Test
    public void test_getCallObjectFromCallData_parameterNull() throws
            InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        mCallData = null;
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("getCallObjectFromCallData", CallData.class);
        method.setAccessible(true);
        Assert.assertNull(method.invoke(mCallStateManager, mCallData));
    }

    /**
     * @brief testcase for createCallDataObjectFromCall method with parameter callData null.
     */
    @Test
    public void test_createCallDataObjectFromCall_parameterCalldataNull() throws
            InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        mCallData = null;
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("createCallDataObjectFromCall", CallData.class, Call.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mCallStateManager, mCallData, mCall));
    }

    /**
     * @brief testcase for createCallDataObjectFromCall method.
     */
    @Test
    public void test_createCallDataObjectFromCall() throws
            InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Call call = mock(Call.class);
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        Call.Details details = mock(Call.Details.class);
        when(call.getDetails()).thenReturn(details);
        when(call.getState()).thenReturn(7);
        PhoneAccountHandle value = mock(PhoneAccountHandle.class);
        DisconnectCause values = mock(DisconnectCause.class);
        when(details.getAccountHandle()).thenReturn(value);
        when(details.getDisconnectCause()).thenReturn(values);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("createCallDataObjectFromCall", CallData.class, Call.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, callData, call);
    }

    /**
     * @brief testcase for setContactNameAndContactId method with parameter callData null.
     */
    @Test
    public void test_setContactNameAndContactId_parameterCalldataNull() throws
            InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        mCallData = null;
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("setContactNameAndContactId", CallData.class);
        method.setAccessible(true);
        Assert.assertNull(method.invoke(mCallStateManager, mCallData));
    }

    /**
     * @brief testcase for setContactNameAndContactId method.
     */
    @Test
    public void test_setContactNameAndContactId() throws Exception{
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("setContactNameAndContactId", CallData.class);
        method.setAccessible(true);
        Assert.assertNull(method.invoke(mCallStateManager, callData));
    }

    /**
     * @brief testcase for setContactNameAndContactId method with phoneServiceManager not null.
     */
    @Test
    public void test_setContactNameAndContactId_withPsmObjectNotnull() throws Exception{
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallNumber()).thenReturn("9876543234");
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.getPbapConnectionStatus(("AAAA"))).thenReturn(true);
        ContactEntry value = mock(ContactEntry.class);
        when(phoneServiceManager.getContactDataFromNumber("AAAA", "9876543234")).thenReturn(value);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("setContactNameAndContactId", CallData.class);
        method.setAccessible(true);
        Assert.assertNull(method.invoke(mCallStateManager, callData));
    }

    /**
     * @brief testcase for setContactNameAndContactId method with Contact Name not null.
     */
    @Test
    public void test_setContactNameAndContactId_withContactName() throws Exception{
        CallData callData = mock(CallData.class);
        when(callData.getCallId()).thenReturn(1);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallNumber()).thenReturn("9876543234");
        Field field = CallStateManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mCallStateManager, phoneServiceManager);
        when(phoneServiceManager.getPbapConnectionStatus(("AAAA"))).thenReturn(true);
        ContactEntry value = mock(ContactEntry.class);
        when(phoneServiceManager.getContactDataFromNumber("AAAA", "9876543234")).thenReturn(value);
        ContactName value1 = mock(ContactName.class);
        when(value.getContactName()).thenReturn(value1);
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("setContactNameAndContactId", CallData.class);
        method.setAccessible(true);
        Assert.assertNull(method.invoke(mCallStateManager, callData));
    }

    /**
     * @brief testcase for getTelecomCallId method with parameter null.
     */
    @Test
    public void test_getTelecomCallId_withParameterNull() throws Exception {
        mCall = null;
        Method method = mCallStateManager.getClass()
                .getDeclaredMethod("getTelecomCallId", Call.class);
        method.setAccessible(true);
        String result = (String) method.invoke(mCallStateManager, mCall);
        Assert.assertNotNull(result);
    }

    /**
     * @brief testcase for onMicMuteStateChanged method with DeviceServiceStatus null.
     * @throws Exception
     */
    @Test
    public void test_onMicMuteStateChanged_deviceServiceStatusNull() throws Exception {
        setPrivateField("mDeviceServiceStatus", null);
        mCallStateManager.onMicMuteStateChanged(1);
    }

    /**
     * @brief Test case to run long press actions of of handlePickUpActions single call
     */
    @Test
    public void test_handlePickUp() throws Exception {
        int[] callState = {CallData.CALL_STATE_INCOMING,CallData.CALL_STATE_ACTIVE,
                CallData.CALL_STATE_DIALING, CallData.CALL_STATE_HOLD};
        setPrivateField("mBluetoothHeadsetManager", mBluetoothHeadsetManager);
        // when(mBluetoothHeadsetManager.getVrStatus()).thenReturn(false);
        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        mAudioDataMap.put("58:CB:52:5C:9F:FC", PhoneServiceConstants.STATE_AUDIO_CONNECTED);
        audioDataMap.set(mCallStateManager, mAudioDataMap);
        CallData callData = mock(CallData.class);
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        callData.setCallId(3);
        List<CallData> mCallDataList = new ArrayList<>();
        for (int value : callState) {
            callData.setCallStatus(value);
            mCallDataList.add(callData);
            setPrivateField("mCallDataList", mCallDataList);
            Method method = mCallStateManager
                    .getClass()
                    .getDeclaredMethod("handlePickUpActions", int.class);
            method.setAccessible(true);
            method.invoke(mCallStateManager, EKeyAction.SHORT_PRESS);
            method.invoke(mCallStateManager, EKeyAction.LONG_PRESS);
        }
    }

    /**
     * @brief Test case to run short press actions of handlePickUpActions with more than one call
     */
    @Test
    public void test_handlePickUpActionsShortPress() throws Exception {
        int[] callStatus = {CallData.CALL_STATE_INCOMING, CallData.CALL_STATE_ACTIVE,
                CallData.CALL_STATE_DIALING, CallData.CALL_STATE_HOLD};
        CallData callData = mock(CallData.class);
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        callData.setCallId(3);
        CallData callData2 = mock(CallData.class);
        callData2.setDeviceId("58:CB:52:5C:9F:FA");
        callData2.setCallStatus(CallData.CALL_STATE_INCOMING);
        callData2.setCallId(1);
        Field audioDataMap = CallStateManager.class.getDeclaredField("mAudioDataMap");
        audioDataMap.setAccessible(true);
        mAudioDataMap.put("58:CB:52:5C:9F:FC", PhoneServiceConstants.STATE_AUDIO_CONNECTED);
        audioDataMap.set(mCallStateManager, mAudioDataMap);
        List<CallData> mCallDataList = new ArrayList<>();
        for (int i = 0; i<callStatus.length; i++) {
            callData.setCallStatus(callStatus[i]);
            mCallDataList.add(callData);
            mCallDataList.add(callData2);
            setPrivateField("mCallDataList", mCallDataList);
            Method method = mCallStateManager
                    .getClass()
                    .getDeclaredMethod("handlePickUpActions", int.class);
            method.setAccessible(true);
            method.invoke(mCallStateManager, EKeyAction.SHORT_PRESS);
        }
    }

    /**
     * @brief Test case to run getCallDataStatus method
     */
    @Test
    public void test_getCallDataStatus() throws Exception {
        CallData callData = new CallData();
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        callData.setCallStatus(CallData.CALL_STATE_INCOMING);
        callData.setCallId(3);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData);
        setPrivateField("mCallDataList", mCallDataList);
        Method method = mCallStateManager.getClass().getDeclaredMethod("getCallDataStatus", List.class, int.class);
        method.setAccessible(true);
        CallData callData1 = (CallData) method.invoke(mCallStateManager, mCallDataList, CallData.CALL_STATE_INCOMING);
        //Assert.assertEquals(callData1, callData);
    }

    /**
     * @brief Test case to run isIncomingCallOnSecondDevice method
     */
    @Test
    public void test_IsIncomingCallOnSecondDevice() throws InvocationTargetException, IllegalAccessException,
            NoSuchMethodException {
        CallData callData = new CallData();
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        callData.setCallStatus(CallData.CALL_STATE_INCOMING);
        callData.setCallId(3);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData);
        Method method = mCallStateManager.getClass().getDeclaredMethod("isIncomingCallOnSecondDevice",
                List.class, String.class);
        method.setAccessible(true);
        boolean status = (boolean)method.invoke(mCallStateManager, mCallDataList, "5C:9F:FC:58:CB:52");
        Assert.assertTrue(status);

    }

    /**
     * @brief Test case to run isIncomingCallOnSecondDevice method
     */
    @Test
    public void test_setPickUpActionCallData() throws Exception {
        CallData callData = mock(CallData.class);
        setPrivateField("mPickUpActionCallData", callData);
        Method method = mCallStateManager.getClass().getDeclaredMethod("setPickUpActionCallData",
                CallData.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, callData);
    }

    /**
     * @brief Test case to run getPickUpActionCallData method.
     */
    @Test
    public void test_getPickUpActionCallData() throws Exception {
        CallData callData = mock(CallData.class);
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        setPrivateField("mPickUpActionCallData", callData);
        Method method = mCallStateManager.getClass().getDeclaredMethod("getPickUpActionCallData");
        method.setAccessible(true);
        CallData result = (CallData) method.invoke(mCallStateManager);
        Assert.assertEquals(result, callData);
    }

    /**
     * @brief Test case to run getActiveAudioState method
     */
    @Test
    public void test_getActiveAudioState() throws Exception {
        mAudioDataMap.put("58:CB:52:5C:9F:FC", PhoneServiceConstants.STATE_AUDIO_CONNECTED);
        setPrivateField("mAudioDataMap", mAudioDataMap);
        Method method = mCallStateManager.getClass().getDeclaredMethod("getActiveAudioState", String.class);
        method.setAccessible(true);
        int audioState = (int) method.invoke(mCallStateManager, "58:CB:52:5C:9F:FC");
        Assert.assertEquals(PhoneServiceConstants.STATE_AUDIO_CONNECTED, audioState);
    }

    /**
     * @brief Test case to run getActiveAudioState method with audio map get deviceId null
     */
    @Test
    public void test_getActiveAudioState_withAudioMapGetNull() throws Exception {
        Map mAudioDataMap = mock(Map.class);
        mAudioDataMap.put("58:CB:52:5C:9F:FC", PhoneServiceConstants.STATE_AUDIO_CONNECTED);
        setPrivateField("mAudioDataMap", mAudioDataMap);
        int deviceId = 1;
        when(mAudioDataMap.get("58:CB:52:5C:9F:FC")).thenReturn(null);
        Method method = mCallStateManager.getClass().getDeclaredMethod("getActiveAudioState", String.class);
        method.setAccessible(true);
        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        int audioState = (int) method.invoke(mCallStateManager, "58:CB:52:5C:9F:FC");
        Assert.assertEquals(0, audioState);
    }

    /**
     * @brief Test case to run getActiveAudioState method with null deviceId
     */
    @Test
    public void test_getActiveAudioState_withDeviceIdNull() throws Exception {
        Method method = mCallStateManager.getClass().getDeclaredMethod("getActiveAudioState", String.class);
        method.setAccessible(true);
        String deviceId = null;
        method.invoke(mCallStateManager, deviceId);
    }


    /**
     * @brief Test case to run getActiveCallData method
     */
    @Test
    public void test_getActiveCallData() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        CallData callData = mock(CallData.class);
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        callData.setCallStatus(CallData.CALL_STATE_ACTIVE);
        List<CallData>callList = new ArrayList<>();
        callList.add(callData);
        Method method = mCallStateManager.getClass().getDeclaredMethod("getActiveCallData", List.class);
        method.setAccessible(true);
        CallData result = (CallData) method.invoke(mCallStateManager, callList);
        Assert.assertEquals(result, callData);

    }

    /**
     * @brief Test case to run createCallList method
     */
    @Test
    public void test_createCallList() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        CallData callData = mock(CallData.class);
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        callData.setCallStatus(CallData.CALL_STATE_ACTIVE);
        List<CallData>callList = new ArrayList<>();
        callList.add(callData);
        Method method = mCallStateManager.getClass().getDeclaredMethod("createCallList", List.class);
        method.setAccessible(true);
        method.invoke(mCallStateManager, callList);

    }

    /**
     * @brief Test case to run getActiveCallListWithoutTerminatedCall method.
     */
    @Test
    public void test_getActiveCallListWithoutTerminatedCall() throws Exception {
        CallData callData = mock(CallData.class);
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        callData.setCallStatus(CallData.CALL_STATE_ACTIVE);
        callData.setCallId(3);
        mCallDataList.add(callData);
        setPrivateField("mCallDataList", mCallDataList);
        Method method = mCallStateManager.getClass().getDeclaredMethod("getActiveCallListWithoutTerminatedCall");
        method.setAccessible(true);
        method.invoke(mCallStateManager);
    }

    /**
     * @brief Testcase for getConnectedDeviceId return not null.
     * @throws Exception
     */
    @Test
    public void test_getConnectedDeviceIdNotNull() throws Exception {
        HashMap<String, Long> deviceConnectionMap = new HashMap<>();
        deviceConnectionMap.put("AA:33:11:SS", System.currentTimeMillis());
        setPrivateField("mDeviceConnectionMap", deviceConnectionMap);
        Assert.assertNotNull(mCallStateManager.getConnectedDeviceId());
    }

    /**
     * @brief Testcase for getConnectedDeviceId return null.
     * @throws Exception
     */
    @Test
    public void test_getConnectedDeviceIdNull() throws Exception {
        setPrivateField("mDeviceConnectionMap", null);
        Assert.assertNull(mCallStateManager.getConnectedDeviceId());
    }

    /**
     * @brief Test case for checkAndGetDialCallList method.
     */
    @Test
    public void test_checkAndGetDialCallList() throws Exception {
        CallData callData=mock(CallData.class);
        CallData callData1=mock(CallData.class);
        HashMap<String, Long> deviceConnectionMap=mock(HashMap.class);
        when(callData1.getDeviceId()).thenReturn("DDDD");
        when(callData1.getCallId()).thenReturn(1);
        when(callData1.getIsConference()).thenReturn(true);
        when(callData1.getCallStatus()).thenReturn(CallData.CALL_STATE_HOLD);
        when(callData.getCallId()).thenReturn(2);
        when(callData.getIsConference()).thenReturn(true);
        when(callData.getDeviceId()).thenReturn("AAAA");
        when(callData.getCallStatus()).thenReturn(CallData.CALL_STATE_DIALING);
        mCallDataMap=mock(HashMap.class);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData1);
        mCallDataList.add(callData);
        Field callDataMap = CallStateManager.class.getDeclaredField("mCallDataMap");
        callDataMap.setAccessible(true);
        callDataMap.set(mCallStateManager, mCallDataMap);
        when(mCallDataMap.values()).thenReturn(mCallDataList);
        when(callData1.getIsConference()).thenReturn(true);
        Field deviceConnectionMapField = CallStateManager.class.getDeclaredField("mDeviceConnectionMap");
        deviceConnectionMapField.setAccessible(true);
        deviceConnectionMapField.set(mCallStateManager, deviceConnectionMap);
        when(deviceConnectionMap.containsKey("DDDD")).thenReturn(true);
        mCallStateManager.checkAndGetDialCallList();
    }
}
