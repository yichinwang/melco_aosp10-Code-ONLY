/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyObject;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ComponentName;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Build;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFotaUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu.EcuList;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu.EcusTable;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration.MarketConfiguration;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaFOTAStateChange;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.FcaVariantInfoService;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.FcaVariantInfoServiceLog;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EClusterDisplayType;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EEcuPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EGpsPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ENavPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ESwUpdateStatus;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ETbmPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnect.managers.IVariantInfo;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.FileInputStream;
import java.lang.Runtime;
import java.lang.Process;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.os.Binder",
        "android.content.ContextWrapper",
        "android.content.ComponentName",
        "android.util.DisplayMetrics",
        "android.view.Display",
        "android.view.WindowManager",
        "android.os.Build*",
        "java.lang.Runtime",
        "java.util.concurrent.CountDownLatch",
        "com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager",
        "com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager",
        "com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager",
        "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState",
        "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFotaUpdateStateListener",
        "com.mitsubishielectric.ahu.appservice.fcavariantinfoservice*",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.*"})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.FcaVariantInfoService",
        "android.os.Build$VERSION",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter",
        "android.util.DisplayMetrics"})
public class FcaVariantInfoServiceTest {

    private final String SOME_STRING = "SomeString";
    private final String EMPTY_STRING = "";
    private final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";
    private final String SAM_STATUS_FIELD_NAME = "mSamStatus";
    private final String CONTEXT_FIELD_NAME = "mContext";
    private final String RANDOM_VIN_ARRAY_STRING_INTERPRETATION = "@ABCDEFGHIJKLMNOP";
    private final String SW_UPDATE_STATUS = "SW_UPDATE_STATUS";
    private final String PHONE_SERVICE_FIELD_NAME = "mPhoneService";
    private final String NAFTA = "NAFTA";
    private final String DATA_FORMAT = "yyMMdd";
    private final String SW_VERSION_RESULT = "R27812";
    private final String BUILD_DATE_PROP_FIELD_NAME = "mBuildDateProp";
    private final String HEX_INTERPRETATION_UPDATE_PKG_VERSION_BYTES = "00116C01000000FF";
    private final String SYSTEM_STATE_ATOMIC_FIELD = "mSystemStateAtomic";
    private final String VIN_RECEIVED_ATOMIC_FIELD = "mVINReceivedAtomic";
    private final String VIN_CPU_REQ_COUNT_LATCH_FIELD = "mGetVINCpuReqCountLatch";
    private final String FOTA_UPDATE_CALLBACK_LIST_FIELD = "mFOTAUpdateCallbackList";
    private final String VIN_FIELD = "mVIN";
    private final String NO_DISPLAY = "No Display Available";
    private final String BASE_DISPLAY = "Base Display";
    private final String HIGH_DISPLAY = "High Display";
    private final String TFT_B_W_DISPLAY = "TFT B/W Display";
    private final String TFT_COLOR_DISPLAY = "TFT Color display";
    private final String MEDIUM_DISPLAY = "Medium Display";
    private final String PLATFORM_VERSION_STRING_FORMAT = "MEL.R1L.%s.%s";
    private final String PROPERTY_FILE_PATH =
            "VariantInfo/test/service/java/com/mitsubishielectric/ahu/appservice/prop.txt";
    private final String PROPERTY_WITHOUT_BUILD_DATE_FILE_PATH =
            "VariantInfo/test/service/java/com/mitsubishielectric/ahu/appservice/prop_without_build_date.txt";

    private final static String TFT_COLOR_DISPLAY_7 = "TFT Color display 7\"";
    private final static String TFT_COLOR_DISPLAY_8_4 = "TFT Color display 8.4\"";
    private final static String TFT_COLOR_DISPLAY_10_1_P = "TFT Color display 10.1P\"";
    private final static String TFT_COLOR_DISPLAY_10_1 = "TFT Color display 10.1\"";
    private final static String TFT_COLOR_DISPLAY_10_25 = "TFT Color display 10.25\"";

    private final int SOME_INT = 4;
    private final int ISM_SC_CAPTOR_POSITION = 1;
    private final int PHONE_SC_CAPTOR_POSITION = 0;

    private final byte[] DEFAULT_VIN_ARRAY = {(byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0xFF};
    private final byte[] RANDOM_VIN_ARRAY = {0x40, 0x41, 0x42, 0x43, 0x44, 0x45, 0x46, 0x47, 0x48,
            0x49, 0x4a, 0x4b, 0x4c, 0x4d, 0x4e, 0x4f, 0x50};
    private final byte[] UPDATE_PKG_VERSION_BITE_ARRAY =
            {0x00, (byte)0x11, (byte)0x6C, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};

    @Mock private Intent mIntentMock;
    @Mock private Context mContextMock;
    @Mock private ESMServiceConnector mESMServiceConnectorMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private Binder mBinderMock;
    @Mock private IInfotainmentStateManagerService mIInfotainmentStateManagerServiceMock;
    @Mock private IPhoneService mIPhoneServiceMock;
    @Mock private CpuCommand mCpuCommandMock;
    @Mock private CpuComManager mCpuComManagerMock;
    @Mock private EFotaUpdateState mEFotaUpdateStateMock;
    @Mock private VehicleConfigManager mVehicleConfigManagerMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private IFcaFOTAStateChange mIFcaFOTAStateChangeMock;
    @Mock private EcuList.EcuItem mEcuItemMock;
    @Mock private EcuList.EcuItemSourceProxi mEcuItemSourceProxiMock;
    @Mock private MarketConfiguration mMarketConfigurationMock;
    @Mock private Runtime mRuntimeMock;
    @Mock private Process mProcessMock;
    @Mock private AtomicBoolean mAtomicBooleanMock;
    @Mock private AtomicReference mAtomicReferenceMock;
    @Mock private CountDownLatch mCountDownLatchMock;
    @Mock private AudioModeManager mAudioModeManagerMock;
    @Mock private VehicleConfigManagerAdapter mVehicleConfigManagerAdapterMock;
    @Mock private CompletableResponse<EVehicleLine> mCompletableResponseEVehicleLineMock;
    @Mock private CompletableResponse<ECanArchi> mCompletableResponseECanArchiMock;
    @Mock private CompletableResponse<EWifiPresence> mCompletableResponseEWifiPresenceMock;
    @Mock private CompletableResponse<EEcuPresence> mCompletableResponseEEcuPresenceMock;
    @Mock
    private CompletableResponse<EClusterDisplayType> mCompletableResponseEClusterDisplayTypeMock;
    @Mock private CompletableResponse<ESwUpdateStatus> mCompletableResponseESwUpdateStatusMock;
    @Mock private CompletableResponse<Integer> mCompletableResponseIntegerMock;
    @Mock private CompletableResponse<String> mCompletableResponseStringMock;
    @Mock private CompletableResponse<byte[]> mCompletableResponseByteArrayMock;
    @Mock private CompletableResponse<ETbmPresence> mCompletableResponseETbmPresenceMock;
    @Mock private CompletableResponse<EGpsPresence> mCompletableResponseEGpsPresenceMock;
    @Mock private CompletableResponse<ENavPresence> mCompletableResponseENavPresenceMock;
    @Mock private Display mDisplayMock;
    @Mock private WindowManager mWindowManagerMock;
    @Mock private DisplayMetrics mDisplayMetricsMock;

    @Captor private ArgumentCaptor<ServiceConnection> mServiceConnectionCaptor;
    @Captor private ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;
    @Captor private ArgumentCaptor<ICpuComServiceListener> mICpuComServiceListenerCaptor;
    @Captor private ArgumentCaptor<IFotaUpdateStateListener> mIFotaUpdateStateListenerCaptor;
    @Captor private ArgumentCaptor<ISystemStateListener> mISystemStateListenerCaptor;

    private FcaVariantInfoService mFcaVariantInfoServiceSpy;
    private FcaVariantInfoService mFcaVariantInfoService;
    private IFcaVariantInfoService.Stub mBinder;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(ContextWrapper.class));

        mockStatic(MLog.class);
        mockStatic(VehicleConfigManagerAdapter.class);

        whenNew(RemoteCallbackList.class).withNoArguments().thenReturn(mRemoteCallbackListMock);
        whenNew(ESMServiceConnector.class).withAnyArguments().thenReturn(mESMServiceConnectorMock);

        mFcaVariantInfoService = new FcaVariantInfoService();
        mFcaVariantInfoServiceSpy = spy(FcaVariantInfoService.class);
    }

    private void setupOnServiceConnectedTest() throws Exception {
        whenNew(IntentFilter.class).withArguments(anyString()).thenReturn(mIntentFilterMock);
        whenNew(ComponentName.class).withAnyArguments().thenReturn(mComponentNameMock);
        whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);

        when(mFcaVariantInfoServiceSpy.bindService(anyObject(), anyObject(), anyInt())).
                thenReturn(false);

        mFcaVariantInfoServiceSpy.onCreate();

        verify(mFcaVariantInfoServiceSpy, times(2)).bindService(eq(mIntentMock),
                mServiceConnectionCaptor.capture(), eq(Context.BIND_AUTO_CREATE));
    }

    private void setupOnReceiveTest() throws Exception {
        whenNew(IntentFilter.class).withArguments(anyString()).thenReturn(mIntentFilterMock);
        whenNew(ComponentName.class).withAnyArguments().thenReturn(mComponentNameMock);
        whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);

        when(mFcaVariantInfoServiceSpy.bindService(anyObject(), anyObject(), anyInt())).
                thenReturn(true);

        mFcaVariantInfoServiceSpy.onCreate();

        verify(mFcaVariantInfoServiceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                any(), any(), any());
    }

    private void setupOnReceiveCmdTest() throws Exception {
        mockStatic(CpuComManager.class);

        whenNew(CpuCommand.class).withNoArguments().thenReturn(mCpuCommandMock);

        when(CpuComManager.getInstance()).thenReturn(mCpuComManagerMock);
        when(mComponentNameMock.getClassName()).thenReturn(Const.CPU_COM_SERVICE);

        mFcaVariantInfoServiceSpy.initManager(mComponentNameMock, mBinderMock);

        verify(mCpuComManagerMock).subscribeCB(any(), mICpuComServiceListenerCaptor.capture());
    }

    private void setupOnFotaUpdateStateChangedTest() throws Exception {
        setupOnServiceConnectedTest();

        List<ServiceConnection> serviceConnections = mServiceConnectionCaptor.getAllValues();
        ServiceConnection mIsmServiceConnection = serviceConnections.get(ISM_SC_CAPTOR_POSITION);

        mockStatic(IInfotainmentStateManagerService.Stub.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(mBinderMock)).thenReturn(
                mIInfotainmentStateManagerServiceMock);
        when(mIInfotainmentStateManagerServiceMock.getSystemState()).thenReturn(
                ESystemState.STANDBY);

        mIsmServiceConnection.onServiceConnected(mComponentNameMock, mBinderMock);

        verify(mIInfotainmentStateManagerServiceMock).subscribeFotaUpdateState(
                mIFotaUpdateStateListenerCaptor.capture());
    }

    private void setupGetCANArchitectureType(ECanArchi getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getCanArchi()).
                thenReturn(mCompletableResponseECanArchiMock);
        when(mCompletableResponseECanArchiMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupReadFOTAUpdateState(ESwUpdateStatus getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getSwUpdateStatus()).
                thenReturn(mCompletableResponseESwUpdateStatusMock);
        when(mCompletableResponseESwUpdateStatusMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetDisplayVariantAtl(EClusterDisplayType getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getClusterDisplayType()).
                thenReturn(mCompletableResponseEClusterDisplayTypeMock);
        when(mCompletableResponseEClusterDisplayTypeMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetVehicleLine(EVehicleLine getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getVehicleLine()).
                thenReturn(mCompletableResponseEVehicleLineMock);
        when(mCompletableResponseEVehicleLineMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetCountryCode(Integer getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getCountryCode()).
                thenReturn(mCompletableResponseIntegerMock);
        when(mCompletableResponseIntegerMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetEcuPartNumber(String getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getEcuPartNumber(anyString())).
                thenReturn(mCompletableResponseStringMock);
        when(mCompletableResponseStringMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetHUSerialNumber(String getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getEcuSerialNumber()).
                thenReturn(mCompletableResponseStringMock);
        when(mCompletableResponseStringMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetPackageVersion(byte[] getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getPackageVersion()).
                thenReturn(mCompletableResponseByteArrayMock);
        when(mCompletableResponseByteArrayMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetTbmPresence(ETbmPresence getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getTbmPresence()).
                thenReturn(mCompletableResponseETbmPresenceMock);
        when(mCompletableResponseETbmPresenceMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetGpsPresence(EGpsPresence getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getGpsPresence()).
                thenReturn(mCompletableResponseEGpsPresenceMock);
        when(mCompletableResponseEGpsPresenceMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetNavPresence(ENavPresence getNowReturn) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getNavPresence()).
                thenReturn(mCompletableResponseENavPresenceMock);
        when(mCompletableResponseENavPresenceMock.getNow()).thenReturn(getNowReturn);
    }

    private void setupGetDisplayVariantPnet(int width, int height) throws Exception {
        when(mFcaVariantInfoServiceSpy.getSystemService(Context.WINDOW_SERVICE)).
                thenReturn(mWindowManagerMock);
        when(mWindowManagerMock.getDefaultDisplay()).thenReturn(mDisplayMock);

        whenNew(DisplayMetrics.class).withAnyArguments().thenReturn(mDisplayMetricsMock);

        mDisplayMetricsMock.widthPixels = width;
        mDisplayMetricsMock.heightPixels = height;
    }

    @Test
    public void REF_8406_UT_001_onBindServiceTest() throws Exception {
        Whitebox.setInternalState(mFcaVariantInfoServiceSpy, SAM_STATUS_RECEIVED_FIELD_NAME, false);
        Whitebox.setInternalState(mFcaVariantInfoServiceSpy, CONTEXT_FIELD_NAME, mContextMock);

        whenNew(Intent.class).withArguments(anyString()).thenReturn(mIntentMock);

        assertNotNull(mFcaVariantInfoServiceSpy.onBind(mIntentMock));
        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_8406_UT_002_onBindServiceTest_SAMStatusTrue() throws Exception {
        Whitebox.setInternalState(mFcaVariantInfoServiceSpy, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        Whitebox.setInternalState(mFcaVariantInfoServiceSpy, CONTEXT_FIELD_NAME, mContextMock);

        whenNew(Intent.class).withArguments(anyString()).thenReturn(mIntentMock);

        assertNotNull(mFcaVariantInfoServiceSpy.onBind(mIntentMock));
        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_8406_UT_003_onBindServiceTest_ContextNull() {
        Whitebox.setInternalState(mFcaVariantInfoServiceSpy, SAM_STATUS_RECEIVED_FIELD_NAME, false);
        Whitebox.setInternalState(mFcaVariantInfoServiceSpy, CONTEXT_FIELD_NAME, (Context)null);

        assertNotNull(mFcaVariantInfoServiceSpy.onBind(mIntentMock));
        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_8406_UT_004_onStartCommand() {
        assertEquals(mFcaVariantInfoServiceSpy.onStartCommand(mIntentMock,
                Service.START_FLAG_REDELIVERY, 0), Service.START_STICKY);

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_ON_START_COMMAND, Service.START_FLAG_REDELIVERY);
    }

    @Test
    public void REF_8406_UT_005_onCreate() throws Exception {
        whenNew(IntentFilter.class).withArguments(anyString()).thenReturn(mIntentFilterMock);
        whenNew(ComponentName.class).withAnyArguments().thenReturn(mComponentNameMock);
        whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);

        when(mFcaVariantInfoServiceSpy.bindService(anyObject(), anyObject(), anyInt())).
                thenReturn(true);

        mFcaVariantInfoServiceSpy.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_ON_CREATE);
        verifyStatic(MLog.class, never());
        MLog.e(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_PHONESERVICE_BIND_FAILED);
        verifyStatic(MLog.class, never());
        MLog.e(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_BIND_FAILED);
    }

    @Test
    public void REF_8406_UT_006_onCreate_errorBind() throws Exception {
        whenNew(IntentFilter.class).withArguments(anyString()).thenReturn(mIntentFilterMock);
        whenNew(ComponentName.class).withAnyArguments().thenReturn(mComponentNameMock);
        whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);

        when(mFcaVariantInfoServiceSpy.bindService(anyObject(), anyObject(), anyInt())).
                thenReturn(false);

        mFcaVariantInfoServiceSpy.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_ON_CREATE);
        verifyStatic(MLog.class);
        MLog.e(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_PHONESERVICE_BIND_FAILED);
        verifyStatic(MLog.class);
        MLog.e(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_BIND_FAILED);
    }

    @Test
    public void REF_8406_UT_007_onDestroy() {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        PowerMockito.suppress(MemberMatcher.method(Service.class, "onDestroy"));
        mFcaVariantInfoServiceSpy.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_ON_DESTROY);
    }

    @Test
    public void REF_8406_UT_008_onServiceConnected() throws Exception {
        setupOnServiceConnectedTest();

        List<ServiceConnection> serviceConnections = mServiceConnectionCaptor.getAllValues();
        ServiceConnection mPhoneServiceConnection = serviceConnections.get(0);
        ServiceConnection mIsmServiceConnection = serviceConnections.get(1);

        mockStatic(IInfotainmentStateManagerService.Stub.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(mBinderMock)).thenReturn(
                mIInfotainmentStateManagerServiceMock);
        when(mIInfotainmentStateManagerServiceMock.getSystemState()).thenReturn(
                ESystemState.STANDBY);

        mIsmServiceConnection.onServiceConnected(mComponentNameMock, mBinderMock);

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_CONNECTED);

        mockStatic(IPhoneService.Stub.class);
        when(IPhoneService.Stub.asInterface(mBinderMock)).thenReturn(mIPhoneServiceMock);

        mPhoneServiceConnection.onServiceConnected(mComponentNameMock, mBinderMock);

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_PHONESERVICE_CONNECTED);
    }

    @Test
    public void REF_8406_UT_009_onServiceConnected_nullBinders() throws Exception {
        setupOnServiceConnectedTest();

        List<ServiceConnection> serviceConnections = mServiceConnectionCaptor.getAllValues();
        ServiceConnection mPhoneServiceConnection = serviceConnections.get(
                PHONE_SC_CAPTOR_POSITION);
        ServiceConnection mIsmServiceConnection = serviceConnections.get(ISM_SC_CAPTOR_POSITION);

        mIsmServiceConnection.onServiceConnected(mComponentNameMock, null);

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_CONNECTED_NULL);

        mPhoneServiceConnection.onServiceConnected(mComponentNameMock, null);

        verifyStatic(MLog.class);
        MLog.e(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_PHONESERVICE_CONNECTED_NULL);
    }

    @Test
    public void REF_8406_UT_010_onServiceConnected_ISMThrowsException() throws Exception {
        setupOnServiceConnectedTest();

        List<ServiceConnection> serviceConnections = mServiceConnectionCaptor.getAllValues();
        ServiceConnection mIsmServiceConnection = serviceConnections.get(ISM_SC_CAPTOR_POSITION);

        mockStatic(IInfotainmentStateManagerService.Stub.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(mBinderMock)).thenReturn(
                mIInfotainmentStateManagerServiceMock);
        when(mIInfotainmentStateManagerServiceMock.getSystemState()).thenReturn(
                ESystemState.STANDBY);

        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock).
                subscribeSystemState(any());

        mIsmServiceConnection.onServiceConnected(mComponentNameMock, mBinderMock);

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_CONNECTED);
        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_CANNOT_SUBSCRIBE);
    }

    @Test
    public void REF_8406_UT_011_coverageOtherLifycycleMethodsOfServiceConnection()
            throws Exception {
        setupOnServiceConnectedTest();

        List<ServiceConnection> serviceConnections = mServiceConnectionCaptor.getAllValues();
        ServiceConnection mPhoneServiceConnection = serviceConnections.get(
                PHONE_SC_CAPTOR_POSITION);
        ServiceConnection mIsmServiceConnection = serviceConnections.get(ISM_SC_CAPTOR_POSITION);

        mIsmServiceConnection.onServiceDisconnected(mComponentNameMock);
        mIsmServiceConnection.onBindingDied(mComponentNameMock);

        mPhoneServiceConnection.onServiceDisconnected(mComponentNameMock);
    }

    @Test
    public void REF_8406_UT_012_initManager_vehicleConfigReaderService() {
        mockStatic(VehicleConfigManager.class);

        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManagerMock);

        assertTrue(mFcaVariantInfoServiceSpy.initManager(mComponentNameMock, mBinderMock));

        verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(any());
        verify(mVehicleConfigManagerAdapterMock).initializeConnection(mVehicleConfigManagerMock);
    }

    @Test
    public void REF_8406_UT_013_uninitManager_vehicleConfigReaderServiceBinder() {
        mockStatic(VehicleConfigManager.class);

        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);

        assertTrue(mFcaVariantInfoServiceSpy.uninitManager(mComponentNameMock));

        verifyStatic(VehicleConfigManager.class, never());
        VehicleConfigManager.setReaderBinder(any());
        verify(mVehicleConfigManagerAdapterMock).terminateConnection();
    }

    @Test
    public void REF_8406_UT_014_initManager_AudioModeService() {
        mockStatic(AudioModeManager.class);

        when(mComponentNameMock.getClassName()).thenReturn(Const.AUDIO_MODE_SERVICE);

        assertTrue(mFcaVariantInfoServiceSpy.initManager(mComponentNameMock, mBinderMock));

        verifyStatic(AudioModeManager.class);
        AudioModeManager.setBinder(any());
    }

    @Test
    public void REF_8406_UT_015_uninitManager_AudioModeServiceBinder() {
        mockStatic(AudioModeManager.class);

        when(mComponentNameMock.getClassName()).thenReturn(Const.AUDIO_MODE_SERVICE);

        assertTrue(mFcaVariantInfoServiceSpy.uninitManager(mComponentNameMock));

        verifyStatic(AudioModeManager.class, never());
        AudioModeManager.setBinder(any());
    }

    @Test
    public void REF_8406_UT_016_initManager_CpuComService() throws Exception {
        mockStatic(CpuComManager.class);

        whenNew(CpuCommand.class).withNoArguments().thenReturn(mCpuCommandMock);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManagerMock);
        when(mComponentNameMock.getClassName()).thenReturn(Const.CPU_COM_SERVICE);

        assertTrue(mFcaVariantInfoServiceSpy.initManager(mComponentNameMock, mBinderMock));

        verifyStatic(CpuComManager.class);
        CpuComManager.setBinder(any());
    }

    @Test
    public void REF_8406_UT_017_uninitManager_CpuComService() {
        mockStatic(CpuComManager.class);

        when(mComponentNameMock.getClassName()).thenReturn(Const.CPU_COM_SERVICE);

        assertTrue(mFcaVariantInfoServiceSpy.uninitManager(mComponentNameMock));

        verifyStatic(CpuComManager.class, never());
        CpuComManager.setBinder(any());
    }

    @Test
    public void REF_8406_UT_018_initManager_unknownClassName() {
        when(mComponentNameMock.getClassName()).thenReturn(SOME_STRING);

        assertFalse(mFcaVariantInfoServiceSpy.initManager(mComponentNameMock, mBinderMock));

        verifyStatic(MLog.class);
        MLog.w(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME, SOME_STRING);
    }

    @Test
    public void REF_8406_UT_019_onReceive_mSamStatusReceiver() throws Exception {
        setupOnReceiveTest();
        BroadcastReceiver broadcastReceiver = mBroadcastReceiverCaptor.getValue();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        broadcastReceiver.onReceive(mContextMock, mIntentMock);

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_SAM_ENABLED);
    }

    @Test
    public void REF_8406_UT_020_onReceive_mSamStatusReceiverSamDisabled() throws Exception {
        setupOnReceiveTest();
        BroadcastReceiver broadcastReceiver = mBroadcastReceiverCaptor.getValue();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        broadcastReceiver.onReceive(mContextMock, mIntentMock);

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_SAM_DISABLED);
    }

    @Test
    public void REF_8406_UT_021_onReceive_intentNull() throws Exception {
        setupOnReceiveTest();
        BroadcastReceiver broadcastReceiver = mBroadcastReceiverCaptor.getValue();

        // has no extra
        broadcastReceiver.onReceive(mContextMock, mIntentMock);
        // intent null
        broadcastReceiver.onReceive(mContextMock, null);

        verifyStatic(MLog.class, never());
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_SAM_DISABLED);
        verifyStatic(MLog.class, never());
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_SAM_ENABLED);
    }

    @Test
    public void REF_8406_UT_022_onReceiveCmd_defaultVIN() throws Exception {
        setupOnReceiveCmdTest();
        ICpuComServiceListener iCpuComServiceListener = mICpuComServiceListenerCaptor.getValue();

        mCpuCommandMock.data = DEFAULT_VIN_ARRAY;

        iCpuComServiceListener.onReceiveCmd(mCpuCommandMock);

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_DEFAULT_VIN_RECEIVED);
    }

    @Test
    public void REF_8406_UT_023_onReceiveCmd_defaultVIN() throws Exception {
        setupOnReceiveCmdTest();
        ICpuComServiceListener iCpuComServiceListener = mICpuComServiceListenerCaptor.getValue();

        mCpuCommandMock.data = RANDOM_VIN_ARRAY;

        iCpuComServiceListener.onReceiveCmd(mCpuCommandMock);

        verifyStatic(MLog.class);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_RECEIVED_VIN,
                RANDOM_VIN_ARRAY_STRING_INTERPRETATION);
    }

    @Test
    public void REF_8406_UT_024_onFotaUpdateStateChanged() throws Exception {
        setupOnFotaUpdateStateChangedTest();

        IFotaUpdateStateListener fotaUpdateStateListener =
                mIFotaUpdateStateListenerCaptor.getValue();

        setupReadFOTAUpdateState(ESwUpdateStatus.SUCCESSFUL);

        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(SOME_INT);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaFOTAStateChangeMock);

        fotaUpdateStateListener.onFotaUpdateStateChanged(mEFotaUpdateStateMock);

        verify(mRemoteCallbackListMock, times(SOME_INT)).getBroadcastItem(anyInt());
        verify(mIFcaFOTAStateChangeMock, times(SOME_INT)).
                onFOTAStateChanged(IVariantInfo.VALUE_FOTA_STATE_UPDATE_SUCCESSFUL);
    }

    @Test
    public void REF_8406_UT_025_onFotaUpdateStateChanged_throwException() throws Exception {
        setupOnFotaUpdateStateChangedTest();

        IFotaUpdateStateListener fotaUpdateStateListener =
                mIFotaUpdateStateListenerCaptor.getValue();

        setupReadFOTAUpdateState(ESwUpdateStatus.SUCCESSFUL);

        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaFOTAStateChangeMock);
        doThrow(RemoteException.class).when(mIFcaFOTAStateChangeMock).onFOTAStateChanged(anyInt());

        fotaUpdateStateListener.onFotaUpdateStateChanged(mEFotaUpdateStateMock);

        verify(mRemoteCallbackListMock, times(1)).getBroadcastItem(anyInt());
    }

    @Test
    public void REF_8406_UT_026_readFOTAUpdateState_StateUpdateSuccessful() {
        setupReadFOTAUpdateState(ESwUpdateStatus.SUCCESSFUL);

        assertEquals(mFcaVariantInfoServiceSpy.readFOTAUpdateState(),
                IVariantInfo.VALUE_FOTA_STATE_UPDATE_SUCCESSFUL);
    }

    @Test
    public void REF_8406_UT_027_readFOTAUpdateState_StateUpdateFailed() {
        setupReadFOTAUpdateState(ESwUpdateStatus.FAILED);

        assertEquals(mFcaVariantInfoServiceSpy.readFOTAUpdateState(),
                IVariantInfo.VALUE_FOTA_STATE_UPDATE_FAILED);
    }

    @Test
    public void REF_8406_UT_028_readFOTAUpdateState_StateUpdateRunning() {
        setupReadFOTAUpdateState(ESwUpdateStatus.RUNNING);

        assertEquals(mFcaVariantInfoServiceSpy.readFOTAUpdateState(),
                IVariantInfo.VALUE_FOTA_STATE_UPDATE_RUNNING);
    }

    @Test
    public void REF_8406_UT_029_readFOTAUpdateState_StateUpdateNull() {
        setupReadFOTAUpdateState(null);

        assertEquals(mFcaVariantInfoServiceSpy.readFOTAUpdateState(),
                IVariantInfo.VALUE_FOTA_STATE_UPDATE_SUCCESSFUL);
    }

    @Test
    public void REF_8406_UT_030_onSystemStateChange() throws Exception {
        setupOnServiceConnectedTest();

        List<ServiceConnection> serviceConnections = mServiceConnectionCaptor.getAllValues();
        ServiceConnection mIsmServiceConnection = serviceConnections.get(ISM_SC_CAPTOR_POSITION);

        mockStatic(IInfotainmentStateManagerService.Stub.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(mBinderMock)).thenReturn(
                mIInfotainmentStateManagerServiceMock);
        when(mIInfotainmentStateManagerServiceMock.getSystemState()).thenReturn(
                ESystemState.STANDBY);

        mIsmServiceConnection.onServiceConnected(mComponentNameMock, mBinderMock);

        verify(mIInfotainmentStateManagerServiceMock).subscribeSystemState(
                mISystemStateListenerCaptor.capture());

        ISystemStateListener iSystemStateListener = mISystemStateListenerCaptor.getValue();

        iSystemStateListener.onSystemStateChange(ESystemState.STANDBY);
    }

    @Test
    public void REF_8406_UT_031_getCANArchitectureType_MidArchiValue() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_M);

        assertEquals(mBinder.getCANArchitectureType(),
                IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_MID);
    }

    @Test
    public void REF_8406_UT_032_getCANArchitectureType_HighArchiValue() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);

        assertEquals(mBinder.getCANArchitectureType(),
                IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_HIGH);
    }

    @Test
    public void REF_8406_UT_033_getCANArchitectureType_Pnet2ArchiValue() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET2);

        assertEquals(mBinder.getCANArchitectureType(), IVariantInfo.VALUE_CAN_TYPE_CORE_PNET2);
    }

    @Test
    public void REF_8406_UT_034_getCANArchitectureType_PnetArchiValue() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);

        assertEquals(mBinder.getCANArchitectureType(), IVariantInfo.VALUE_CAN_TYPE_CORE_PNET);
    }

    @Test
    public void REF_8406_UT_035_getCANArchitectureType_unsupportedArchiValue() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.UNSUPPORTED);

        assertEquals(mBinder.getCANArchitectureType(), Integer.MAX_VALUE);
    }

    @Test
    public void REF_8406_UT_036_getCANArchitectureType_nullArchiValue() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(null);

        assertEquals(mBinder.getCANArchitectureType(), Integer.MAX_VALUE);
    }

    @Test
    public void REF_8406_UT_037_getDisplayVariant_midCanArchNoDisplay() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_M);
        setupGetDisplayVariantAtl(EClusterDisplayType.NO_AVAILABLE);

        assertEquals(mBinder.getDisplayVariant(), NO_DISPLAY);
    }

    @Test
    public void REF_8406_UT_038_getDisplayVariant_highCanArchBaseDisplay() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetDisplayVariantAtl(EClusterDisplayType.BASE);

        assertEquals(mBinder.getDisplayVariant(), BASE_DISPLAY);
    }

    @Test
    public void REF_8406_UT_039_getDisplayVariant_highCanArchHighDisplay() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetDisplayVariantAtl(EClusterDisplayType.HIGH);

        assertEquals(mBinder.getDisplayVariant(), HIGH_DISPLAY);
    }

    @Test
    public void REF_8406_UT_040_getDisplayVariant_highCanArchTFTBWDisplay() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetDisplayVariantAtl(EClusterDisplayType.TFT_B_W);

        assertEquals(mBinder.getDisplayVariant(), TFT_B_W_DISPLAY);
    }

    @Test
    public void REF_8406_UT_041_getDisplayVariant_highCanArchTFTColorDisplay() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetDisplayVariantAtl(EClusterDisplayType.TFT_COLOR);

        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY);
    }

    @Test
    public void REF_8406_UT_042_getDisplayVariant_highCanArchMediumDisplay() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetDisplayVariantAtl(EClusterDisplayType.MEDIUM);

        assertEquals(mBinder.getDisplayVariant(), MEDIUM_DISPLAY);
    }

    @Test
    public void REF_8406_UT_043_getDisplayVariant_highCanArchNullDisplay() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetDisplayVariantAtl(null);

        assertEquals(mBinder.getDisplayVariant(), EMPTY_STRING);
    }

    @Test
    public void REF_8406_UT_044_getECallPhoneNumber() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);
        Whitebox.setInternalState(
                mFcaVariantInfoService, PHONE_SERVICE_FIELD_NAME, mIPhoneServiceMock);

        List<String> res = Arrays.asList(new String[] {SOME_STRING, SAM_STATUS_FIELD_NAME});
        when(mIPhoneServiceMock.getEmergencyNumbers()).thenReturn(res);

        assertEquals(mBinder.getECallPhoneNumber(), SOME_STRING);
    }

    @Test
    public void REF_8406_UT_045_getECallPhoneNumber_emptyList() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);
        Whitebox.setInternalState(
                mFcaVariantInfoService, PHONE_SERVICE_FIELD_NAME, mIPhoneServiceMock);

        List<String> res = new ArrayList<>();
        when(mIPhoneServiceMock.getEmergencyNumbers()).thenReturn(res);

        assertEquals(mBinder.getECallPhoneNumber(), EMPTY_STRING);
    }

    @Test
    public void REF_8406_UT_046_getECallPhoneNumber_phoneServiceNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);
        Whitebox.setInternalState(
                mFcaVariantInfoService, PHONE_SERVICE_FIELD_NAME, (IPhoneService)null);

        assertEquals(mBinder.getECallPhoneNumber(), EMPTY_STRING);
    }

    @Test
    public void REF_8406_UT_047_getECallPhoneNumber_throwRemoteException() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);
        Whitebox.setInternalState(
                mFcaVariantInfoService, PHONE_SERVICE_FIELD_NAME, mIPhoneServiceMock);

        doThrow(RemoteException.class).when(mIPhoneServiceMock).getEmergencyNumbers();

        assertEquals(mBinder.getECallPhoneNumber(), EMPTY_STRING);
    }

    @Test
    public void REF_8406_UT_048_getHUPartNumber_getByCountryCodeSuccess() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_M);
        setupGetVehicleLine(EVehicleLine.DT25);
        setupGetCountryCode(SOME_INT);
        setupGetEcuPartNumber(SOME_STRING);

        mockStatic(MarketConfiguration.class);

        when(MarketConfiguration.getByCountryCode(anyInt())).thenReturn(mMarketConfigurationMock);
        when(MarketConfiguration.getByDestinationCode(anyInt())).
                thenReturn(mMarketConfigurationMock);
        when(mMarketConfigurationMock.getRegionName()).thenReturn(NAFTA);

        assertEquals(mBinder.getHUPartNumber(SOME_INT), SOME_STRING);

        verifyStatic(MarketConfiguration.class);
        MarketConfiguration.getByCountryCode(anyInt());
    }

    @Test
    public void REF_8406_UT_049_getHUPartNumber_getByDestinationCode_returnNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);
        setupGetVehicleLine(EVehicleLine.DT25);
        setupGetCountryCode(SOME_INT);
        setupGetEcuPartNumber(SOME_STRING);

        mockStatic(MarketConfiguration.class);

        when(MarketConfiguration.getByCountryCode(anyInt())).thenReturn(mMarketConfigurationMock);
        when(MarketConfiguration.getByDestinationCode(anyInt())).thenReturn(null);
        when(mMarketConfigurationMock.getRegionName()).thenReturn(NAFTA);

        assertEquals(mBinder.getHUPartNumber(SOME_INT), EMPTY_STRING);

        verifyStatic(MarketConfiguration.class);
        MarketConfiguration.getByDestinationCode(anyInt());
    }

    @Test
    public void REF_8406_UT_050_getHUPartNumber_archiUnsupported() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.UNSUPPORTED);
        setupGetVehicleLine(EVehicleLine.DT25);
        setupGetCountryCode(SOME_INT);

        mockStatic(MarketConfiguration.class);

        assertEquals(mBinder.getHUPartNumber(SOME_INT), EMPTY_STRING);

        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByDestinationCode(anyInt());
        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByCountryCode(anyInt());
    }

    @Test
    public void REF_8406_UT_051_getHUPartNumber_vehLineNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);
        setupGetVehicleLine(null);
        setupGetCountryCode(SOME_INT);

        mockStatic(MarketConfiguration.class);

        assertEquals(mBinder.getHUPartNumber(SOME_INT), EMPTY_STRING);

        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByDestinationCode(anyInt());
        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByCountryCode(anyInt());
    }

    @Test
    public void REF_8406_UT_052_getHUPartNumber_countryCodeNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);
        setupGetVehicleLine(EVehicleLine.DT25);
        setupGetCountryCode(null);

        mockStatic(MarketConfiguration.class);

        assertEquals(mBinder.getHUPartNumber(SOME_INT), EMPTY_STRING);

        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByDestinationCode(anyInt());
        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByCountryCode(anyInt());
    }

    @Test
    public void REF_8406_UT_053_getHUPartNumber_ecuPartNumberNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);
        setupGetVehicleLine(EVehicleLine.DT25);
        setupGetCountryCode(SOME_INT);
        setupGetEcuPartNumber(null);


        mockStatic(MarketConfiguration.class);

        when(MarketConfiguration.getByCountryCode(anyInt())).thenReturn(mMarketConfigurationMock);
        when(MarketConfiguration.getByDestinationCode(anyInt())).
                thenReturn(mMarketConfigurationMock);
        when(mMarketConfigurationMock.getRegionName()).thenReturn(NAFTA);

        assertEquals(mBinder.getHUPartNumber(SOME_INT), EMPTY_STRING);

        verifyStatic(MarketConfiguration.class);
        MarketConfiguration.getByDestinationCode(anyInt());
    }

    @Test
    public void REF_8406_UT_054_getHUSerialNumber_success() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetHUSerialNumber(SOME_STRING);

        assertEquals(mBinder.getHUSerialNumber(), SOME_STRING);
    }

    @Test
    public void REF_8406_UT_055_getHUSerialNumber_null() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetHUSerialNumber(null);

        assertEquals(mBinder.getHUSerialNumber(), EMPTY_STRING);
    }


    @Test
    public void REF_8406_UT_056_getOSVersion() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        PowerMockito.suppress(MemberMatcher.method(Build.class, "getString"));
        Whitebox.setInternalState(Build.VERSION.class, "RELEASE", "10");

        assertEquals(mBinder.getOSVersion(), "Android_10");
    }

    @Test
    public void REF_8406_UT_057_getPlatformVariant_success() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetVehicleLine(EVehicleLine.DJ);
        setupGetCountryCode(SOME_INT);

        mockStatic(MarketConfiguration.class);

        when(MarketConfiguration.getByCountryCode(anyInt())).thenReturn(mMarketConfigurationMock);
        when(mMarketConfigurationMock.getRegionName()).thenReturn("Kyiv");
        when(mMarketConfigurationMock.getCountryName()).thenReturn("Ukraine");

        assertEquals(mBinder.getPlatformVariant(), "Kyiv:Ukraine:R1L:MELCO");

        verifyStatic(MarketConfiguration.class);
        MarketConfiguration.getByCountryCode(anyInt());
    }

    @Test
    public void REF_8406_UT_058_getPlatformVariant_countryCodeNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetVehicleLine(EVehicleLine.DJ);
        setupGetCountryCode(null);

        mockStatic(MarketConfiguration.class);

        assertEquals(mBinder.getPlatformVariant(), EMPTY_STRING);

        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByCountryCode(anyInt());
        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByDestinationCode(anyInt());
    }

    @Test
    public void REF_8406_UT_059_getPlatformVariant_unsupportedCanArchi() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.UNSUPPORTED);
        setupGetVehicleLine(EVehicleLine.DJ);
        setupGetCountryCode(SOME_INT);

        mockStatic(MarketConfiguration.class);

        assertEquals(mBinder.getPlatformVariant(), EMPTY_STRING);

        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByCountryCode(anyInt());
        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByDestinationCode(anyInt());
    }

    @Test
    public void REF_8406_UT_060_getPlatformVariant_vehLineNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_M);
        setupGetVehicleLine(null);
        setupGetCountryCode(SOME_INT);

        mockStatic(MarketConfiguration.class);

        assertEquals(mBinder.getPlatformVariant(), EMPTY_STRING);

        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByCountryCode(anyInt());
        verifyStatic(MarketConfiguration.class, never());
        MarketConfiguration.getByDestinationCode(anyInt());
    }

    @Test
    public void REF_8406_UT_061_getPlatformVersion_propertyPresent() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        mockStatic(Runtime.class);

        setupGetPackageVersion(UPDATE_PKG_VERSION_BITE_ARRAY);

        when(Runtime.getRuntime()).thenReturn(mRuntimeMock);
        when(mRuntimeMock.exec(anyString())).thenReturn(mProcessMock);
        when(mProcessMock.getInputStream()).thenReturn(new FileInputStream(PROPERTY_FILE_PATH));

        DateFormat dateFormat = new SimpleDateFormat(DATA_FORMAT);
        // [ro.bootimage.build.date.utc]: [1666093820] from prop.txt
        Date buildDate = new Date(Long.parseLong("1666093820" + "000"));

        assertEquals(mBinder.getPlatformVersion(), String.format(PLATFORM_VERSION_STRING_FORMAT,
                SW_VERSION_RESULT, dateFormat.format(buildDate)));
    }

    @Test
    public void REF_8406_UT_062_getPlatformVersion_propertyNotPresent() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        mockStatic(Runtime.class);

        setupGetPackageVersion(UPDATE_PKG_VERSION_BITE_ARRAY);

        when(Runtime.getRuntime()).thenReturn(mRuntimeMock);
        when(mRuntimeMock.exec(anyString())).thenReturn(mProcessMock);
        when(mProcessMock.getInputStream()).thenReturn(
                new FileInputStream(PROPERTY_WITHOUT_BUILD_DATE_FILE_PATH));

        DateFormat dateFormat = new SimpleDateFormat(DATA_FORMAT);
        Date buildDate = new Date(Long.parseLong("0" + "000"));

        assertEquals(mBinder.getPlatformVersion(), String.format(PLATFORM_VERSION_STRING_FORMAT,
                SW_VERSION_RESULT, dateFormat.format(buildDate)));
    }

    @Test
    public void REF_8406_UT_063_getPlatformVersion_throwException() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        setupGetPackageVersion(UPDATE_PKG_VERSION_BITE_ARRAY);

        DateFormat dateFormat = new SimpleDateFormat(DATA_FORMAT);
        Date buildDate = new Date(Long.parseLong("0" + "000"));

        assertEquals(mBinder.getPlatformVersion(), String.format(PLATFORM_VERSION_STRING_FORMAT,
                SW_VERSION_RESULT, dateFormat.format(buildDate)));
    }

    @Test
    public void REF_8406_UT_064_getPlatformVersion_mBuildDatePropAlreadyInit() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        setupGetPackageVersion(UPDATE_PKG_VERSION_BITE_ARRAY);

        Whitebox.setInternalState(mFcaVariantInfoService, BUILD_DATE_PROP_FIELD_NAME, "0");

        DateFormat dateFormat = new SimpleDateFormat(DATA_FORMAT);
        Date buildDate = new Date(Long.parseLong("0" + "000"));

        assertEquals(mBinder.getPlatformVersion(), String.format(PLATFORM_VERSION_STRING_FORMAT,
                SW_VERSION_RESULT, dateFormat.format(buildDate)));
    }

    @Test
    public void REF_8406_UT_065_getPlatformVersion_packageVersionNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        setupGetPackageVersion(null);

        Whitebox.setInternalState(mFcaVariantInfoService, BUILD_DATE_PROP_FIELD_NAME, "0");

        assertEquals(mBinder.getPlatformVersion(), EMPTY_STRING);
    }

    @Test
    public void REF_8406_UT_066_getSWBranch_success() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        setupGetPackageVersion(UPDATE_PKG_VERSION_BITE_ARRAY);

        // since static initialization is suppress
        Whitebox.setInternalState(
                FcaVariantInfoService.class, "HEX_ARRAY", ("0123456789ABCDEF".toCharArray()));

        assertEquals(mBinder.getSWBranch(), HEX_INTERPRETATION_UPDATE_PKG_VERSION_BYTES);
    }

    @Test
    public void REF_8406_UT_067_getSWBranch_packageVersionNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetPackageVersion(null);

        assertEquals(mBinder.getSWBranch(), EMPTY_STRING);
    }

    @Test
    public void REF_8406_UT_068_getTBMPresent_stateOff() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetTbmPresence(ETbmPresence.OFF);

        assertEquals(mBinder.getTBMPresent(), IVariantInfo.VALUE_STATE_OFF);
    }

    @Test
    public void REF_8406_UT_069_getTBMPresent_stateOn() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetTbmPresence(ETbmPresence.ON);

        assertEquals(mBinder.getTBMPresent(), IVariantInfo.VALUE_STATE_ON);
    }

    @Test
    public void REF_8406_UT_070_getTBMPresent_stateSna() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetTbmPresence(null);

        assertEquals(mBinder.getTBMPresent(), IVariantInfo.VALUE_STATE_SNA);
    }

    @Test
    public void REF_8406_UT_071_getGPSPresent_stateOff() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetGpsPresence(EGpsPresence.OFF);

        assertEquals(mBinder.getGPSPresent(), IVariantInfo.VALUE_STATE_OFF);
    }

    @Test
    public void REF_8406_UT_072_getGPSPresent_stateOn() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetGpsPresence(EGpsPresence.ON);

        assertEquals(mBinder.getGPSPresent(), IVariantInfo.VALUE_STATE_ON);
    }

    @Test
    public void REF_8406_UT_073_getGPSPresent_stateSna() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetGpsPresence(null);

        assertEquals(mBinder.getGPSPresent(), IVariantInfo.VALUE_STATE_SNA);
    }

    @Test
    public void REF_8406_UT_074_getFOTAUpdateState() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupReadFOTAUpdateState(ESwUpdateStatus.SUCCESSFUL);

        assertEquals(mBinder.getFOTAUpdateState(),
                IVariantInfo.VALUE_FOTA_STATE_UPDATE_SUCCESSFUL);
    }

    @Test
    public void REF_8406_UT_075_isNavPresent_present_validCanArchi() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetNavPresence(ENavPresence.PRESENT);

        assertEquals(mBinder.isNavPresent(), true);
        verify(mVehicleConfigManagerAdapterMock).getNavPresence();
    }

    @Test
    public void REF_8406_UT_076_isNavPresent_notPresent_validCanArchi() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetNavPresence(ENavPresence.NOT_PRESENT);

        assertEquals(mBinder.isNavPresent(), false);
        verify(mVehicleConfigManagerAdapterMock).getNavPresence();
    }

    @Test
    public void REF_8406_UT_077_isNavPresent_null_validCanArchi() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetNavPresence(null);

        assertEquals(mBinder.isNavPresent(), false);
        verify(mVehicleConfigManagerAdapterMock).getNavPresence();
    }

    @Test
    public void REF_8406_UT_078_isNavPresent_notPresent_invalidCanArchi() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);

        assertEquals(mBinder.isNavPresent(), false);
        verify(mVehicleConfigManagerAdapterMock, never()).getNavPresence();
    }


    @Test
    public void REF_8406_UT_079_getVIN() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(mCountDownLatchMock.await(5L, TimeUnit.SECONDS)).thenReturn(true);

        AtomicReference<ESystemState> mSystemStateAtomic = new AtomicReference<>(ESystemState.FULL);
        AtomicBoolean mVINReceivedAtomic = new AtomicBoolean(false);

        Whitebox.setInternalState(mFcaVariantInfoService,
                SYSTEM_STATE_ATOMIC_FIELD, mSystemStateAtomic);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_RECEIVED_ATOMIC_FIELD, mVINReceivedAtomic);
        Whitebox.setInternalState(mFcaVariantInfoService, VIN_FIELD, RANDOM_VIN_ARRAY);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_CPU_REQ_COUNT_LATCH_FIELD, mCountDownLatchMock);

        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManagerMock);

        assertEquals(mBinder.getVIN(), RANDOM_VIN_ARRAY_STRING_INTERPRETATION);
    }

    @Test
    public void REF_8406_UT_080_getVIN_systemStateUnknown() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        AtomicReference<ESystemState> mSystemStateAtomic = new AtomicReference<>(
                ESystemState.UNKNOWN);
        AtomicBoolean mVINReceivedAtomic = new AtomicBoolean(false);

        Whitebox.setInternalState(mFcaVariantInfoService,
                SYSTEM_STATE_ATOMIC_FIELD, mSystemStateAtomic);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_RECEIVED_ATOMIC_FIELD, mVINReceivedAtomic);

        assertEquals(mBinder.getVIN(), null);
    }

    @Test
    public void REF_8406_UT_081_getVIN_vinReceivedTrue() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        AtomicReference<ESystemState> mSystemStateAtomic = new AtomicReference<>(ESystemState.FULL);
        AtomicBoolean mVINReceivedAtomic = new AtomicBoolean(true);

        Whitebox.setInternalState(mFcaVariantInfoService,
                SYSTEM_STATE_ATOMIC_FIELD, mSystemStateAtomic);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_RECEIVED_ATOMIC_FIELD, mVINReceivedAtomic);
        Whitebox.setInternalState(mFcaVariantInfoService, VIN_FIELD, RANDOM_VIN_ARRAY);

        assertEquals(mBinder.getVIN(), RANDOM_VIN_ARRAY_STRING_INTERPRETATION);
    }

    @Test
    public void REF_8406_UT_082_getVIN_systemStateStandby() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        AtomicReference<ESystemState> mSystemStateAtomic =
                new AtomicReference<>(ESystemState.STANDBY);
        AtomicBoolean mVINReceivedAtomic = new AtomicBoolean(false);

        Whitebox.setInternalState(mFcaVariantInfoService,
                SYSTEM_STATE_ATOMIC_FIELD, mSystemStateAtomic);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_RECEIVED_ATOMIC_FIELD, mVINReceivedAtomic);
        Whitebox.setInternalState(mFcaVariantInfoService, VIN_FIELD, RANDOM_VIN_ARRAY);

        assertEquals(mBinder.getVIN(), RANDOM_VIN_ARRAY_STRING_INTERPRETATION);
    }

    @Test
    public void REF_8406_UT_083_getVIN_vinReceivedTrueAfterUnblockedThread() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        AtomicReference<ESystemState> mSystemStateAtomic = new AtomicReference<>(ESystemState.FULL);

        when(mAtomicBooleanMock.get()).thenReturn(false, true);

        Whitebox.setInternalState(mFcaVariantInfoService,
                SYSTEM_STATE_ATOMIC_FIELD, mSystemStateAtomic);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_RECEIVED_ATOMIC_FIELD, mAtomicBooleanMock);
        Whitebox.setInternalState(mFcaVariantInfoService, VIN_FIELD, RANDOM_VIN_ARRAY);

        assertEquals(mBinder.getVIN(), RANDOM_VIN_ARRAY_STRING_INTERPRETATION);
    }

    @Test
    public void REF_8406_UT_084_getVIN_vinReceivedTrueAfterUnblockedThread() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        Whitebox.setInternalState(mFcaVariantInfoService,
                SYSTEM_STATE_ATOMIC_FIELD, mAtomicReferenceMock);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_RECEIVED_ATOMIC_FIELD, mAtomicBooleanMock);
        Whitebox.setInternalState(mFcaVariantInfoService, VIN_FIELD, RANDOM_VIN_ARRAY);

        when(mAtomicBooleanMock.get()).thenReturn(false, false);
        when(mAtomicReferenceMock.get()).thenReturn(
                ESystemState.FULL, ESystemState.FULL, ESystemState.STANDBY);

        assertEquals(mBinder.getVIN(), RANDOM_VIN_ARRAY_STRING_INTERPRETATION);
    }

    @Test
    public void REF_8406_UT_085_getVIN_CPUConnectionInvalid() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        mockStatic(VehicleConfigManager.class);

        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManagerMock);
        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(false);

        AtomicReference<ESystemState> mSystemStateAtomic = new AtomicReference<>(ESystemState.FULL);
        AtomicBoolean mVINReceivedAtomic = new AtomicBoolean(false);

        Whitebox.setInternalState(mFcaVariantInfoService,
                SYSTEM_STATE_ATOMIC_FIELD, mSystemStateAtomic);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_RECEIVED_ATOMIC_FIELD, mVINReceivedAtomic);
        Whitebox.setInternalState(mFcaVariantInfoService, VIN_FIELD, RANDOM_VIN_ARRAY);

        assertEquals(mBinder.getVIN(), RANDOM_VIN_ARRAY_STRING_INTERPRETATION);
    }

    @Test
    public void REF_8406_UT_086_getVIN_awaitFalse() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(mCountDownLatchMock.await(5L, TimeUnit.SECONDS)).thenReturn(false);

        AtomicReference<ESystemState> mSystemStateAtomic = new AtomicReference<>(ESystemState.FULL);
        AtomicBoolean mVINReceivedAtomic = new AtomicBoolean(false);

        Whitebox.setInternalState(mFcaVariantInfoService,
                SYSTEM_STATE_ATOMIC_FIELD, mSystemStateAtomic);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_RECEIVED_ATOMIC_FIELD, mVINReceivedAtomic);
        Whitebox.setInternalState(mFcaVariantInfoService, VIN_FIELD, RANDOM_VIN_ARRAY);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_CPU_REQ_COUNT_LATCH_FIELD, mCountDownLatchMock);

        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManagerMock);

        assertEquals(mBinder.getVIN(), RANDOM_VIN_ARRAY_STRING_INTERPRETATION);
    }

    @Test
    public void REF_8406_UT_087_getVIN_throwException() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        doThrow(InterruptedException.class).when(mCountDownLatchMock).await(5L, TimeUnit.SECONDS);

        AtomicReference<ESystemState> mSystemStateAtomic = new AtomicReference<>(ESystemState.FULL);
        AtomicBoolean mVINReceivedAtomic = new AtomicBoolean(false);

        Whitebox.setInternalState(mFcaVariantInfoService,
                SYSTEM_STATE_ATOMIC_FIELD, mSystemStateAtomic);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_RECEIVED_ATOMIC_FIELD, mVINReceivedAtomic);
        Whitebox.setInternalState(mFcaVariantInfoService, VIN_FIELD, (byte[])null);
        Whitebox.setInternalState(
                mFcaVariantInfoService, VIN_CPU_REQ_COUNT_LATCH_FIELD, mCountDownLatchMock);

        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManagerMock);

        assertEquals(mBinder.getVIN(), null);
    }

    @Test
    public void REF_8406_UT_088_playToneBEEP1() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        mockStatic(AudioModeManager.class);

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(AudioModeManager.getInstance()).thenReturn(mAudioModeManagerMock);

        assertEquals(mBinder.playTone(IVariantInfo.VALUE_TONE_SYSTEM_NORMAL), true);
    }

    @Test
    public void REF_8406_UT_089_playToneBEEP2() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        mockStatic(AudioModeManager.class);

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(AudioModeManager.getInstance()).thenReturn(mAudioModeManagerMock);

        assertEquals(mBinder.playTone(IVariantInfo.VALUE_TONE_SYSTEM_REJECTION), true);
    }

    @Test
    public void REF_8406_UT_090_playToneOther() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        mockStatic(AudioModeManager.class);

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(AudioModeManager.getInstance()).thenReturn(mAudioModeManagerMock);

        assertEquals(mBinder.playTone(SOME_INT), false);
    }

    @Test
    public void REF_8406_UT_091_playTone_AMConnectionInvalid() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(false);

        assertEquals(mBinder.playTone(IVariantInfo.VALUE_TONE_SYSTEM_REJECTION), false);
    }

    @Test
    public void REF_8406_UT_092_registerFOTAStateChange() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        Whitebox.setInternalState(
                mFcaVariantInfoService, FOTA_UPDATE_CALLBACK_LIST_FIELD, mRemoteCallbackListMock);

        when(mRemoteCallbackListMock.register(any())).thenReturn(true);

        assertEquals(mBinder.registerFOTAStateChange(mIFcaFOTAStateChangeMock), true);
    }

    @Test
    public void REF_8406_UT_093_unregisterFOTAStateChange() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoService.onBind(mIntentMock);

        Whitebox.setInternalState(mFcaVariantInfoService, SAM_STATUS_FIELD_NAME, true);
        Whitebox.setInternalState(
                mFcaVariantInfoService, FOTA_UPDATE_CALLBACK_LIST_FIELD, mRemoteCallbackListMock);

        when(mRemoteCallbackListMock.unregister(any())).thenReturn(true);

        assertEquals(mBinder.unregisterFOTAStateChange(mIFcaFOTAStateChangeMock), true);
    }

    @Test
    public void REF_8406_UT_094_getAvailableECUs_EcuItemSourceAlwaysAvailable() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetVehicleLine(EVehicleLine.D2);

        mockStatic(EcusTable.class);

        when(EcusTable.getCount()).thenReturn(SOME_INT);
        when(EcusTable.getItem(anyInt())).thenReturn(mEcuItemMock);
        when(mEcuItemMock.getEcuName()).thenReturn(
                IVariantInfo.VTM, IVariantInfo.DTV, IVariantInfo.RBC, IVariantInfo.PTCM);
        when(mEcuItemMock.getEcuSourceType()).thenReturn(
                EcuList.EcuItemSource.ECU_ITEM_SOURCE_ALWAYS_AVAILABLE);

        String[] expectedResult =
                {IVariantInfo.VTM, IVariantInfo.DTV, IVariantInfo.RBC, IVariantInfo.PTCM};

        assertEquals(mBinder.getAvailableECUs(), expectedResult);
    }

    @Test
    public void REF_8406_UT_095_getAvailableECUs_EcuItemSourceProxy() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetVehicleLine(EVehicleLine.D2);

        when(mVehicleConfigManagerAdapterMock.getEcuKeyPresence(anyString())).thenReturn(
                mCompletableResponseEEcuPresenceMock);
        when(mCompletableResponseEEcuPresenceMock.getNow()).thenReturn(EEcuPresence.NOT_PRESENT,
                EEcuPresence.PRESENT, null);

        mockStatic(EcusTable.class);
        when(EcusTable.getCount()).thenReturn(SOME_INT);
        when(EcusTable.getItem(anyInt())).thenReturn(mEcuItemMock);
        when(mEcuItemMock.getEcuName()).thenReturn(IVariantInfo.TTM);
        when(mEcuItemMock.getEcuSourceType()).thenReturn(
                EcuList.EcuItemSource.ECU_ITEM_SOURCE_PROXY);
        when(mEcuItemMock.getEcuSource()).thenReturn(mEcuItemSourceProxiMock);
        when(mEcuItemSourceProxiMock.getProxiKey()).thenReturn(SOME_STRING);

        String[] expectedResult = {IVariantInfo.TTM};

        assertEquals(mBinder.getAvailableECUs(), expectedResult);
    }

    @Test
    public void REF_8406_UT_096_getAvailableECUs_vehLineNull() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.ATL_H);
        setupGetVehicleLine(null);

        String[] expectedResult = new String[0];

        assertEquals(mBinder.getAvailableECUs(), expectedResult);
    }

    @Test
    public void REF_8406_UT_097_getAvailableECUs_canArchiUnsupported() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.UNSUPPORTED);
        setupGetVehicleLine(EVehicleLine.D2);

        String[] expectedResult = new String[0];

        assertEquals(mBinder.getAvailableECUs(), expectedResult);
    }

    @Test
    public void REF_8406_UT_098_getAvailableECUs_vehLine_and_canArchi_invalid() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.UNSUPPORTED);
        setupGetVehicleLine(null);

        String[] expectedResult = new String[0];

        assertEquals(mBinder.getAvailableECUs(), expectedResult);
    }

    @Test
    public void REF_8406_UT_099_getMarketByCanArchiAndCode_otherCase() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        MarketConfiguration res = Whitebox.invokeMethod(
                mBinder, "getMarketByCanArchiAndCode", 7, SOME_INT);

        assertNull(res);
    }

    @Test
    public void REF_8406_UT_100_getDisplayVariant_pnet_7_inch() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);
        setupGetDisplayVariantPnet(1280, 768);

        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY_7);
    }

    @Test
    public void REF_8406_UT_101_getDisplayVariant_pnet_8_4_inch() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);
        setupGetDisplayVariantPnet(1024, 768);

        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY_8_4);
    }

    @Test
    public void REF_8406_UT_102_getDisplayVariant_pnet_10_1P_inch() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);
        setupGetDisplayVariantPnet(1200, 1920);

        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY_10_1_P);
    }

    @Test
    public void REF_8406_UT_103_getDisplayVariant_pnet_10_1_inch() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);
        setupGetDisplayVariantPnet(1920, 1200);

        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY_10_1);
    }

    @Test
    public void REF_8406_UT_104_getDisplayVariant_pnet_10_25_inch() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);
        setupGetDisplayVariantPnet(1920, 720);

        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY_10_25);
    }

    @Test
    public void REF_8406_UT_105_getDisplayVariant_pnet_other_inch() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.PNET);

        setupGetDisplayVariantPnet(1280, SOME_INT);
        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY);

        setupGetDisplayVariantPnet(1024, SOME_INT);
        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY);

        setupGetDisplayVariantPnet(1920, SOME_INT);
        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY);

        setupGetDisplayVariantPnet(1200, SOME_INT);
        assertEquals(mBinder.getDisplayVariant(), TFT_COLOR_DISPLAY);
    }

    @Test
    public void REF_8406_UT_106_getDisplayVariant_unsupportedCanArchi() throws Exception {
        mBinder = (IFcaVariantInfoService.Stub)mFcaVariantInfoServiceSpy.onBind(mIntentMock);

        setupGetCANArchitectureType(ECanArchi.UNSUPPORTED);

        assertEquals(mBinder.getDisplayVariant(), EMPTY_STRING);
    }

}
