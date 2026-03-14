/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.integrationtest;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.HwBinder;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.util.Log;
import com.google.android.collect.Lists;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmDaemon;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerServiceImpl;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.EndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkEventHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.IUpdateRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.EpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.lib.epm.EFwVersionRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.FwVersionResponse;
import com.mitsubishielectric.ahu.appservice.lib.epm.IEndPointManagerService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.IAudioModeManagerService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.lang.reflect.Field;
import java.util.UUID;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;

@SuppressStaticInitializationFor({"android.os.HwBinder", "android.os.Binder"})
@PrepareForTest({
    HwBinder.class,
    IEpmDaemon.class,
    Binder.class,
    Bundle.class,
    Log.class,
    VehicleConfigManager.class,
    VehiclePowerServiceManager.class,
    ExtNetworkManager.class,
    ExtSrvManager.class,
    ServiceLog.class,
    EpmdCallback.class,
    EndPointManagerService.class,
    EndPointManagerServiceImpl.class,
    IEpmdCallback.Stub.class,
    IUpdateRequestHandler.class,
    EpmsStateMachine.class,
    Entity.class,
    PackageManager.class,
    EpmdCallback.class,
    LinkEventHandler.class
})
public class EpmsTestEnvironment {
    private static final int CALL_TIMEOUT = 10000;
    static final ParcelUuid PARCEL_UUID = new ParcelUuid(new UUID(1, 1));
    private IEpmDaemon mEpmDaemonMock;
    private ExtNetworkManager mExtNetworkManager;
    private IAudioModeManagerService mAudioModeManagerService;
    private AudioModeManager.OnEndPointStreamChangeListener mAmmListener;
    private VehicleConfigManager mVehicleConfigManager;
    private EndPointManagerService mEpmSerice;
    private VehiclePowerServiceManager mVpm;
    private IBinder mEsmBinder;
    private IVehiclePowerServiceListener mVpsListener;
    private ILinkEventListener mEnsListener;
    private IEpmdCallback mEpmdCallback;
    private IUpdateRequestHandler mUpdateRequestHandler;
    private EndPointManagerServiceImpl mEndPointManagerServiceImpl;
    private EpmsStateMachine mEpmsStateMachine;
    private Context mContext;
    private EpmDaemonAdapter mEpmDaemonAdapter;
    private EndPointStatusHolder mEndPointStatusHolder;
    private IExtNetworkPlugin mEnsPlugin;
    private IExtNetworkControllerBinder mExtNetworkControllerBinderMock;

    public EpmsTestEnvironment prepare() throws Exception {
        mContext = mock(Context.class);
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(anyInt())).thenReturn("Integration test Caller");
        PowerMockito.suppress(PowerMockito.method(Binder.class, "getNativeBBinderHolder"));
        PowerMockito.suppress(PowerMockito.method(Binder.class, "getNativeFinalizer"));
        PowerMockito.suppress(PowerMockito.method(Binder.class, "getCallingUid"));
        PowerMockito.suppress(PowerMockito.method(Binder.class, "getCallingPid"));
        mEndPointManagerServiceImpl = spy(new EndPointManagerServiceImpl(mContext));
        PowerMockito.when(mEndPointManagerServiceImpl, "getCallerInfo").thenReturn("");
        whenNew(EndPointManagerServiceImpl.class)
                .withAnyArguments()
                .thenReturn(mEndPointManagerServiceImpl);

        PowerMockito.mockStatic(IEpmDaemon.class);
        PowerMockito.mockStatic(ExtNetworkManager.class);

        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(ServiceLog.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(Service.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(IEndPointManagerService.Stub.class));

        mEndPointStatusHolder = spy(new EndPointStatusHolder());
        whenNew(EndPointStatusHolder.class).withAnyArguments().thenReturn(mEndPointStatusHolder);

        mEpmDaemonMock = mock(IEpmDaemon.class);

        // ENS service
        mExtNetworkManager = mock(ExtNetworkManager.class);
        when(ExtNetworkManager.getInstance()).thenReturn(mExtNetworkManager);
        when(mExtNetworkManager.registerLinkEventListener(
                        any(ILinkEventListener.class), any(EntityQuery.class)))
                .thenReturn(ResultCode.RC_OK.getCode());

        Entity entity = Mockito.mock(Entity.class);
        when(entity.getId()).thenReturn(PARCEL_UUID);
        when(entity.getExtraData(anyString())).thenReturn("usb0");
        when(entity.isAvailable()).thenReturn(true);
        when(mExtNetworkManager.getEntitiesByQuery(any(EntityQuery.class)))
                .thenReturn(Lists.newArrayList(entity));

        // AMM
        Field field = AudioModeManager.class.getDeclaredField("sInstance");
        field.setAccessible(true);
        field.set(null, null);
        mAudioModeManagerService = mock(IAudioModeManagerService.class);
        System.out.println("mAudioModeManagerService : " + mAudioModeManagerService);

        // EpmDaemon
        when(IEpmDaemon.getService()).thenReturn(mEpmDaemonMock);
        when(mEpmDaemonMock.connect(anyString(), any(IEpmdCallback.class))).thenReturn(true);

        // VC
        mVehicleConfigManager = prepareVehicleConfigManager();

        // ESM
        prepareEsm();

        // VPS
        // clear static variable sInstance
        field = VehiclePowerServiceManager.class.getDeclaredField("sInstance");
        field.setAccessible(true);
        field.set(null, null);
        mVpm = Mockito.mock(VehiclePowerServiceManager.class);
        whenNew(VehiclePowerServiceManager.class).withAnyArguments().thenReturn(mVpm);

        mEpmSerice = new EndPointManagerService();
        return this;
    }

    public EpmsTestEnvironment startEpms() throws Exception {
        startService()
                .waitForEnsPluginRegistration()
                .waitForVpsListener()
                .notifyAppStart()
                .waitForStartComplete()
                .waitForEnsListener()
                .notifyUsbStatus(true) // Notify USB_CONNECTED from ENS to EPMS
                .waitForEpmdListener()
                .notifyCheckStartupResult((byte) 0, true)
                .waitForRequestVersion()
                .notifyOnVersionRequestResult(new FwVersion());

        InOrder inOrder = inOrder(mEpmDaemonMock, mAudioModeManagerService);

        // Wait for startHealthCheck request to EpmDaemon
        inOrder.verify(mEpmDaemonMock, timeout(CALL_TIMEOUT)).startHealthCheck();

        // Wait for startDiagRead request to EpmDaemon
        inOrder.verify(mEpmDaemonMock, timeout(CALL_TIMEOUT)).startDiagRead();

        waitForAmmListener();
        waitForFotaUpdateRequestHandler();
        return this;
    }

    public EpmsTestEnvironment startService() throws Exception {
        // Call onCreate
        mEpmSerice.onCreate();

        // Call onStartCommand
        mEpmSerice.onStartCommand(null, 0, 0);

        // Call onServiceConnected
        ServiceConnection esmServiceConnection =
                Whitebox.getInternalState(mEpmSerice, "mEsmServiceConnection");
        ComponentName cn = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        Whitebox.invokeMethod(esmServiceConnection, "onServiceConnected", cn, mEsmBinder);
        return this;
    }

    public EpmsTestEnvironment waitForVpsListener() throws RemoteException {
        // Wait for subscribe to VPS
        ArgumentCaptor<IVehiclePowerServiceListener> vpsListenerCaptor =
                ArgumentCaptor.forClass(IVehiclePowerServiceListener.class);

        verify(mVpm, timeout(CALL_TIMEOUT)).subscribeApp(vpsListenerCaptor.capture(), anyString());
        mVpsListener = vpsListenerCaptor.getValue();
        return this;
    }

    public EpmsTestEnvironment waitForStartComplete() throws RemoteException {
        // Wait for startComplete to VPS
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mVpm, timeout(CALL_TIMEOUT)).startComplete(captor.capture());
        assertTrue(captor.getAllValues().contains(EndPointManagerService.class.getCanonicalName()));
        return this;
    }

    public EpmsTestEnvironment waitForEnsListener() {
        // Wait for subscribe to ENS
        ArgumentCaptor<ILinkEventListener> ensListenerCaptor =
                ArgumentCaptor.forClass(ILinkEventListener.class);
        verify(mExtNetworkManager)
                .registerLinkEventListener(ensListenerCaptor.capture(), any(EntityQuery.class));
        mEnsListener = spy(ensListenerCaptor.getValue());
        return this;
    }

    public EpmsTestEnvironment waitForEnsPluginRegistration() throws RemoteException {
        // Wait for subscribe to ENS
        ArgumentCaptor<IExtNetworkPlugin> ensPluginCaptor =
                ArgumentCaptor.forClass(IExtNetworkPlugin.class);
        verify(mExtNetworkManager, timeout(CALL_TIMEOUT)).registerPlugin(ensPluginCaptor.capture());
        mEnsPlugin = ensPluginCaptor.getValue();
        mExtNetworkControllerBinderMock = mock(IExtNetworkControllerBinder.class);
        mEnsPlugin.onRegister(mExtNetworkControllerBinderMock);
        return this;
    }

    public EpmsTestEnvironment waitForEpmdListener() throws RemoteException {
        // Waiting connect call and capture EPMD listener
        ArgumentCaptor<IEpmdCallback> listenerCaptor = ArgumentCaptor.forClass(IEpmdCallback.class);
        verify(mEpmDaemonMock, timeout(CALL_TIMEOUT))
                .connect(anyString(), listenerCaptor.capture());
        mEpmdCallback = spy(listenerCaptor.getValue());
        return this;
    }

    public void waitForFotaUpdateRequestHandler() throws Exception {
        ArgumentCaptor<IUpdateRequestHandler> listenerCaptor =
                ArgumentCaptor.forClass(IUpdateRequestHandler.class);
        verify(mEndPointManagerServiceImpl, timeout(CALL_TIMEOUT))
                .setUpdateRequestHandler(listenerCaptor.capture());
        mUpdateRequestHandler = listenerCaptor.getValue();
    }

    public EpmsTestEnvironment waitForRequestVersion() throws RemoteException {
        // Wait for requestVersion request to EpmDaemon
        verify(mEpmDaemonMock, timeout(CALL_TIMEOUT)).requestVersion();
        return this;
    }

    public EpmsTestEnvironment waitForAmmListener() {
        // Wait for registerOnEndPointStreamChangeListener
        ArgumentCaptor<AudioModeManager.OnEndPointStreamChangeListener> audioListenerCaptor =
                ArgumentCaptor.forClass(AudioModeManager.OnEndPointStreamChangeListener.class);
        verify(mAudioModeManagerService)
                .registerOnEndPointStreamChangeListener(audioListenerCaptor.capture());
        mAmmListener = audioListenerCaptor.getValue();
        return this;
    }

    public EpmsTestEnvironment notifyAppStart() throws RemoteException {
        mVpsListener.onAppStart();
        return this;
    }

    public EpmsTestEnvironment notifyOnAppStop() throws RemoteException {
        mVpsListener.onAppStop();
        return this;
    }

    public EpmsTestEnvironment notifyOnAppResume() throws RemoteException {
        mVpsListener.onAppResume();
        return this;
    }

    public EpmsTestEnvironment notifyOnAppRestart() throws RemoteException {
        mVpsListener.onAppRestart();
        return this;
    }

    public EpmsTestEnvironment notifyUsbStatus(boolean status) throws RemoteException {
        // Notify USB_CONNECTED from ENS to EPMS
        mEnsListener.onChangeLinkState(PARCEL_UUID, status);
        return this;
    }

    public EpmsTestEnvironment notifyCheckStartupResult(byte result, boolean isGetStatusSupported)
            throws RemoteException {
        // Send onCheckStartupResult(NO_ERROR,true) notification from EpmDaemon
        mEpmdCallback.onCheckStartupResult(result, isGetStatusSupported);
        return this;
    }

    public EpmsTestEnvironment notifyOnVersionRequestResult(FwVersion version)
            throws RemoteException {
        // Send onVersionRequestResult from EpmDaemon
        FwVersion fwVersion = new FwVersion();
        mEpmdCallback.onVersionRequestResult(fwVersion);
        return this;
    }

    public EFwVersionRequestResult getFwVersion() {
        return mEndPointManagerServiceImpl.getFirmwareVersion(mock(FwVersionResponse.class));
    }

    public EndPointManagerService getEmps() {
        return mEpmSerice;
    }

    public IEpmDaemon getEpmDaemonMock() {
        return mEpmDaemonMock;
    }

    public ExtNetworkManager getExtNetworkManager() {
        return mExtNetworkManager;
    }

    public IAudioModeManagerService getAudioModeManagerService() {
        return mAudioModeManagerService;
    }

    public VehicleConfigManager getVehicleConfigManager() {
        return mVehicleConfigManager;
    }

    public AudioModeManager.OnEndPointStreamChangeListener getAmmListener() {
        return mAmmListener;
    }

    public VehiclePowerServiceManager getVpm() {
        return mVpm;
    }

    public IVehiclePowerServiceListener getVpsListener() {
        return mVpsListener;
    }

    public IUpdateRequestHandler getUpdateRequestHandler() {
        return mUpdateRequestHandler;
    }

    public IEpmDaemonAdapter getEpmDaemonAdapter() {
        return mEpmDaemonAdapter;
    }

    public EndPointStatusHolder getEndPointStatusHolder() {
        return mEndPointStatusHolder;
    }

    public IEpmdCallback getEpmdCallback() {
        return mEpmdCallback;
    }

    public ILinkEventListener getEnsListener() {
        return mEnsListener;
    }

    public IExtNetworkControllerBinder getEnsControllerBinder() {
        return mExtNetworkControllerBinderMock;
    }

    private VehicleConfigManager prepareVehicleConfigManager() throws Exception {
        // VC reader service
        VehicleConfigManager vehicleConfigManager = Mockito.mock(VehicleConfigManager.class);
        whenNew(VehicleConfigManager.class).withAnyArguments().thenReturn(vehicleConfigManager);
        final String key = "VEHICLE_MODEL";
        final String val = "G.Cherokee";

        doAnswer(
                        new Answer() {
                            public Object answer(InvocationOnMock invocation) {
                                Object[] args = invocation.getArguments();
                                ((VCString) args[1]).value = val;
                                return 0;
                            }
                        })
                .when(vehicleConfigManager)
                .getString(eq(key), any(VCString.class));
        return vehicleConfigManager;
    }

    private EpmsTestEnvironment prepareEsm() throws Exception {
        Field field = ExtSrvManager.class.getDeclaredField("sInstance");
        field.setAccessible(true);
        field.set(null, null);
        mEsmBinder = Mockito.mock(IBinder.class);
        ExtSrvManager esmManager = Mockito.mock(ExtSrvManager.class);
        whenNew(ExtSrvManager.class).withAnyArguments().thenReturn(esmManager);
        when(esmManager.getService(Const.AUDIO_MODE_SERVICE)).thenReturn(mAudioModeManagerService);
        return this;
    }
}
