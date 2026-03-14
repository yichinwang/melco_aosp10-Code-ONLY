/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.environment;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.telephony.TelephonyManager;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.tbm.DefaultTbmAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;
import com.mitsubishielectric.ahu.appservice.tbm.Properties;
import com.mitsubishielectric.ahu.appservice.tbm.TbmService;
import com.mitsubishielectric.ahu.appservice.tbm.TbmServiceDecorator;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.hmiinteraction.PhoneIconSwitcher;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.Subscriptions;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.VpsAdapter;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioMicService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComService;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyService;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupService;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.IVehicleConfigServiceReader;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EVpsState;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerService;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MenuBarSupport.class, ApplicationSupport.class, PopupManager.class})
public abstract class TbmEnvironment {

    private static final String CAN_ARCHI = "CAN_ARCHI";
    private static final String VEHICLE_MODEL = "VEHICLE_MODEL";
    private static final String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";
    private static final String PNET_PROXI_MODEL_YEAR = "PNET_PROXI_MODEL_YEAR";

    private static final String FSS_INTERFACE =
            "com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService";
    private static final String PAL_INTERFACE =
            "com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService";

    private TbmService mTbmService;
    private IipcMangerServiceListener mServiceListener;

    @Mock private PackageManager mPackageManager;
    @Mock private Intent mIntent;
    @Mock private Bundle mBundle;
    @Mock private Configuration mConfiguration;
    @Mock protected Context mContext;
    @Mock protected Resources mResources;

    @Mock protected IBinder mEsmBinder;
    @Mock protected IBinder mVehicleConfBinder;
    @Mock protected IBinder mCpuComBinder;
    @Mock protected IBinder mVpsBinder;
    @Mock protected IBinder mEnsBinder;
    @Mock protected IBinder mAudioModeBinder;
    @Mock protected IBinder mAudioMicBinder;
    @Mock protected IBinder mAudioSignalProcBinder;
    @Mock protected IBinder mPopupBinder;
    @Mock protected IBinder mEikBinder;
    @Mock protected IBinder mIpcBinder;
    @Mock protected IBinder mIsmBinder;
    @Mock protected IBinder mGenericBinder;

    @Mock protected IExtSrvMngService mExtSrvMngService;
    @Mock protected IVehicleConfigServiceReader mVehicleConfigServiceReader;
    @Mock protected ICpuComService mCpuComService;
    @Mock protected IVehiclePowerService mVehiclePowerService;
    @Mock protected IExtNetworkServiceBinder mExtNetworkService;
    @Mock protected IAudioModeService mAudioModeService;
    @Mock protected IAudioMicService mAudioMicService;
    @Mock protected IAudioSignalProcessingService mAudioSignalProcessingService;
    @Mock protected IPopupService mPopupService;
    @Mock protected IExternalInputKeyService mExternalInputKeyService;
    @Mock protected Iipcmanagerserviceinterface mIpcService;
    @Mock protected IInfotainmentStateManagerService mIsmService;
    @Mock protected IFeatureSetService mFeatureSetService;
    @Mock protected IPersonalAccountListenerService mPersonalAccountListenerService;

    @Mock protected IipcManagerTelematicRequestInterface mTelematicRequestInterface;
    @Mock protected ConnectivityManager mConnectivityManager;
    @Mock protected TelephonyManager mTelephonyManager;
    @Mock protected PopupManager mPopupManager;
    @Mock protected MenuBarSupport mMenuBarSupport;
    @Mock protected ApplicationSupport mApplicationSupport;

    protected ICpuComServiceListener mTbmNotificationHandler;

    protected VpsAdapter mVpsAdapter;

    @Before
    public void setUp() {
        Properties.set(Properties.PROR_WIFI_PASSWORD_REQUEST_TIMEOUT, 50);
        Properties.set(Properties.PROR_WIFI_PASSWORD_RESPONSE_TIMEOUT, 100);
        try {
            setExternalInteractions();
            runTbmService();
        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail();
        }
    }

    /**
     * This method is intended to set up all required external interactions or mock
     * external components behavior for the particular integration test.
     *
     * By default just imitates onAppStart() notification for service startup.
     */
    public void setExternalInteractions() throws Exception {
        Mockito.when(mVehiclePowerService.getNotifiedEvent())
                .thenReturn(EVpsState.APP_START_COLDBOOT);
        Mockito.doAnswer(invocation -> {
            IVehiclePowerServiceListener vpsListener = invocation.getArgument(0);
            vpsListener.onAppStart();
            return null;
        }).when(mVehiclePowerService).subscribeApp(
                Mockito.any(IVehiclePowerServiceListener.class),
                eq(TbmService.class.getCanonicalName()));
    }

    @FunctionalInterface
    public interface IRestartRoutine {
        void accept();
    }

    @FunctionalInterface
    public interface ISupplier <T> {
        T run() throws Exception;
    }

    public void restartTbmService(IRestartRoutine restartRoutine) {
        restartRoutine.accept();
        launchServiceByOnStartCommand();
    }

    public final void setVehicleParameters(
            EArchitectureType architectureType, EVehicleModel vehicleModel) throws RemoteException {
        Mockito.doAnswer(invocation -> {
            VCByte vcByte = invocation.getArgument(1);
            vcByte.value = (byte) architectureType.ordinal();
            return null;
        }).when(mVehicleConfigServiceReader).getByte(
                eq(CAN_ARCHI),
                Mockito.any(VCByte.class));

        Mockito.doAnswer(invocation -> {
            VCString vcString = invocation.getArgument(1);
            vcString.value = vehicleModel.getVehicleModelName();
            return null;
        }).when(mVehicleConfigServiceReader).getString(
                eq(VEHICLE_MODEL),
                Mockito.any(VCString.class));

        setModelYear((byte) 0x16);
    }

    public void setVehicle(EArchitectureType architecture, EVehicleModel vehicle) {
        try {
            setVehicleParameters(architecture, vehicle);
        } catch (RemoteException e) {
            Assert.fail();
        }
    }

    public void setModelYear(byte modelYear) throws RemoteException {
        Mockito.doAnswer(invocation -> {
            VCByte vcByte = invocation.getArgument(1);
            vcByte.value = modelYear;
            return null;
        }).when(mVehicleConfigServiceReader).getByte(
                eq(PROXI_MODEL_YEAR),
                Mockito.any(VCByte.class));

        Mockito.doAnswer(invocation -> {
            VCByte vcByte = invocation.getArgument(1);
            vcByte.value = modelYear;
            return null;
        }).when(mVehicleConfigServiceReader).getByte(
                eq(PNET_PROXI_MODEL_YEAR),
                Mockito.any(VCByte.class));
    }

    public final void notifyAppStartWithDelay(long delay) throws RemoteException {
        Mockito.when(mVehiclePowerService.getNotifiedEvent())
                .thenReturn(EVpsState.APP_START_COLDBOOT);
        Mockito.doAnswer(invocation -> {
            IVehiclePowerServiceListener vpsListener = invocation.getArgument(0);
            if (vpsListener instanceof VpsAdapter) {
                mVpsAdapter = (VpsAdapter) vpsListener;
            }
            TimerTask timerTask = new TimerTask() {
                @Override
                public void run() {
                    try {
                        vpsListener.onAppStart();
                    } catch (RemoteException e) {
                        // nop;
                    }
                }
            };
            Timer timer = new Timer();
            timer.schedule(timerTask, delay);
            return null;
        }).when(mVehiclePowerService).subscribeApp(
                Mockito.any(IVehiclePowerServiceListener.class),
                eq(TbmService.class.getCanonicalName()));
    }

    public final void waitNotifyStartComplete() {
        Semaphore semaphore = new Semaphore(1);
        semaphore.acquireUninterruptibly();
        handleStartCompleteEvent(semaphore);
        try {
            if (!semaphore.tryAcquire(5000, TimeUnit.MILLISECONDS)) {
                Assert.fail("==TIMEOUT==");
            } else {
                // Bind AppServices
                setIsmBinding();
                setIpcManagerBinding();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public ITbmService getTbmService() {
        Intent intent = Mockito.mock(Intent.class);
        return (ITbmService) mTbmService.onBind(intent);
    }

    public void setInterCpuNotification(List<CpuCommand> cpuCommands) {
        try {
            Mockito.doAnswer(invocation -> {
                ICpuComServiceListener listener = invocation.getArgument(1);
                for (CpuCommand cmd : cpuCommands) {
                    listener.onReceiveCmd(cmd);
                }
                return null;
            }).when(mCpuComService).subscribeListCB(anyList(), any(ICpuComServiceListener.class));
        } catch (RemoteException e) {
            e.printStackTrace();
            Assert.fail();
        }
    }

    private void setIpcManagerBinding() {
        if (mTbmService != null) {
            ServiceConnection conn =
                    (ServiceConnection) getFieldValue(mTbmService, "mIpcServiceConnection");
            ComponentName componentName = new ComponentName(
                    IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                    IpcManagerConstants.ServiceInfo.CLASS_NAME);
            conn.onServiceConnected(componentName, mIpcBinder);
        }
    }

    private void setIsmBinding() {
        if (mTbmService != null) {
            ServiceConnection conn =
                    (ServiceConnection) getFieldValue(mTbmService, "mIsmServiceConnection");
            ComponentName componentName = new ComponentName(
                    Const.ISM_PACKAGE, Const.ISM_SERVICE);
            conn.onServiceConnected(componentName, mIsmBinder);
        }
    }

    private void handleStartCompleteEvent(Semaphore semaphore) {
        try {
            Mockito.doAnswer(invocation -> {
                semaphore.release();
                return null;
            }).when(mVehiclePowerService).startComplete(TbmService.class.getCanonicalName());
        } catch (RemoteException e) {
            semaphore.release();
            Assert.fail();
        }
    }

    private void setUpEfwDependencies() throws Exception {
        Mockito.when(mIntent.getExtras()).thenReturn(mBundle);
        Mockito.when(mBundle.getBinder(Const.ESM_SERVICE)).thenReturn(mEsmBinder);

        Mockito.when(mEsmBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mExtSrvMngService);
        Mockito.when(mVehicleConfBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mVehicleConfigServiceReader);
        Mockito.when(mCpuComBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mCpuComService);
        Mockito.when(mVpsBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mVehiclePowerService);
        Mockito.when(mEnsBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mExtNetworkService);
        Mockito.when(mAudioModeBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mAudioModeService);
        Mockito.when(mAudioMicBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mAudioMicService);
        Mockito.when(mAudioSignalProcBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mAudioSignalProcessingService);
        Mockito.when(mPopupBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mPopupService);
        Mockito.when(mEikBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mExternalInputKeyService);

        Mockito.when(mExtSrvMngService.getService(Const.VEHICLE_CONFIG_READER_SERVICE))
                .thenReturn(mVehicleConfBinder);
        Mockito.when(mExtSrvMngService.getService(Const.CPU_COM_SERVICE))
                .thenReturn(mCpuComBinder);
        Mockito.when(mExtSrvMngService.getService(Const.VEHICLE_POWER_SERVICE))
                .thenReturn(mVpsBinder);
        Mockito.when(mExtSrvMngService.getService(Const.EXTNETWORK_SERVICE))
                .thenReturn(mEnsBinder);
        Mockito.when(mExtSrvMngService.getService(Const.AUDIO_MODE_SERVICE))
                .thenReturn(mAudioModeBinder);
        Mockito.when(mExtSrvMngService.getService(Const.AUDIO_MIC_SERVICE))
                .thenReturn(mAudioMicBinder);
        Mockito.when(mExtSrvMngService.getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE))
                .thenReturn(mAudioSignalProcBinder);
        Mockito.when(mExtSrvMngService.getService(Const.POPUP_SERVICE)).thenReturn(mPopupBinder);
        Mockito.when(mExtSrvMngService.getService(Const.EXTERNAL_INPUT_KEY_SERVICE))
                .thenReturn(mEikBinder);
    }

    private void setUpAppServiceDependencies() throws RemoteException {
        // IPCManagerService set-up
        Mockito.when(mIpcBinder.queryLocalInterface(Mockito.anyString())).thenReturn(mIpcService);
        Mockito.when(mIpcService.getBinderForTelematicRequest())
                .thenReturn(mTelematicRequestInterface);
        Mockito.doAnswer(invocation -> {
            mServiceListener = invocation.getArgument(0);
            return null;
        }).when(mTelematicRequestInterface).subscribe(any(IipcMangerServiceListener.class));
        Mockito.doAnswer(invocation -> {
            if (mServiceListener != null) {
                mServiceListener.notifyStatus(
                        invocation.getArgument(0),
                        invocation.getArgument(1));
            }
            return null;
        }).when(mTelematicRequestInterface).setStatus(anyInt(), anyInt());

        // ISM set-up
        Mockito.when(mIsmBinder.queryLocalInterface(Mockito.anyString())).thenReturn(mIsmService);

        // FSS set-up
        Mockito.when(mGenericBinder.queryLocalInterface(FSS_INTERFACE))
                .thenReturn(mFeatureSetService);

        // PAL set-up
        Mockito.when(mGenericBinder.queryLocalInterface(PAL_INTERFACE))
                .thenReturn(mPersonalAccountListenerService);
    }

    private void setUpHmiDependencies() throws Exception {
        PowerMockito.mockStatic(MenuBarSupport.class);
        PowerMockito.doAnswer(invocation -> null).when(MenuBarSupport.class, "init", any());
        PowerMockito.doAnswer(invocation -> {
            MenuBarSupport.OnInitializedListener listener = invocation.getArgument(0);
            listener.onReady(mMenuBarSupport);
            return null;
        }).when(MenuBarSupport.class, "getInstance",
                any(PhoneIconSwitcher.class));

        PowerMockito.mockStatic(ApplicationSupport.class);
        PowerMockito.doAnswer(invocation -> null).when(ApplicationSupport.class, "init", any());
        PowerMockito.doAnswer(invocation -> {
            ApplicationSupport.OnInitializedListener listener = invocation.getArgument(0);
            listener.onReady(mApplicationSupport);
            return null;
        }).when(ApplicationSupport.class, "getInstance",
                any(PhoneIconSwitcher.class));

        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.when(PopupManager.class, "getInstance").thenReturn(mPopupManager);
    }

    private void setUpConnectivityManagerDependencies() {
        final int capInternet = 12;
        final int capTcu = 61;

        Network tbmNetwork = Mockito.mock(Network.class);
        NetworkCapabilities networkCapabilities = Mockito.mock(NetworkCapabilities.class);

        Mockito.when(mConnectivityManager.bindProcessToNetwork(tbmNetwork)).thenReturn(true);
        Mockito.when(mConnectivityManager.bindProcessToNetwork(null)).thenReturn(true);
        Mockito.when(mConnectivityManager.getNetworkCapabilities(tbmNetwork))
                .thenReturn(networkCapabilities);
        Mockito.when(mConnectivityManager.getAllNetworks()).thenReturn(new Network[] {tbmNetwork});
        Mockito.when(networkCapabilities.hasCapability(capTcu)).thenReturn(true);
        Mockito.when(networkCapabilities.hasCapability(capInternet)).thenReturn(false);
    }

    private void runTbmService() throws Exception {
        setUpEfwDependencies();
        setUpAppServiceDependencies();
        setUpHmiDependencies();
        setUpConnectivityManagerDependencies();
        launchServiceByOnStartCommand();
    }

    private void launchServiceByOnStartCommand() {
        mTbmService = new TbmService();
        mTbmService.onCreate();
        setServiceInternalState();
        mTbmService.onStartCommand(mIntent, 0, 0);
    }

    private void setServiceInternalState() {
        Mockito.doAnswer(invocation -> {
            ServiceConnection connection = invocation.getArgument(1);
            connection.onServiceConnected(Mockito.mock(ComponentName.class), mGenericBinder);
            return true;
        }).when(mContext).bindService(any(), any(), anyInt());

        Mockito.when(mContext.getResources()).thenReturn(mResources);
        Mockito.when(mResources.getConfiguration()).thenReturn(mConfiguration);
        Mockito.when(mContext.getPackageManager()).thenReturn(mPackageManager);
        Mockito.when(mPackageManager.getNameForUid(anyInt())).thenReturn("Int_Tests");
        Mockito.when(mContext.getSystemService(Context.CONNECTIVITY_SERVICE))
                .thenReturn(mConnectivityManager);
        Mockito.when(mContext.getSystemService(Context.TELEPHONY_SERVICE))
                .thenReturn(mTelephonyManager);

        try {
            Field contextField = mTbmService.getClass().getDeclaredField("mContext");
            contextField.setAccessible(true);
            mConfiguration.screenWidthDp = 1077;
            mConfiguration.screenHeightDp = 596;
            contextField.set(mTbmService, mContext);

            TbmServiceDecorator decorator = new TbmServiceDecorator(mContext);
            Subscriptions subscriptions = new Subscriptions();
            decorator.setTbmService(new DefaultTbmAdapter(subscriptions));

            Field decoratorField = mTbmService.getClass().getDeclaredField("mTbmServiceDecorator");
            decoratorField.setAccessible(true);
            decoratorField.set(mTbmService, decorator);

            Field subscriptionsField = mTbmService.getClass().getDeclaredField("mSubscriptions");
            subscriptionsField.setAccessible(true);
            subscriptionsField.set(mTbmService, subscriptions);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            Assert.fail();
        }
    }

    protected static Object getFieldValue(Object object, String name) {
        Object value = null;
        try {
            Field field = object.getClass().getDeclaredField(name);
            field.setAccessible(true);
            value = field.get(object);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            Assert.fail();
        }
        return value;
    }

    protected void setUpNotificationHandler() {
        try {
            Mockito.doAnswer(invocation -> {
                mTbmNotificationHandler = invocation.getArgument(1);
                return null;
            }).when(mCpuComService).subscribeListCB(anyList(), any(ICpuComServiceListener.class));
        } catch (RemoteException e) {
            e.printStackTrace();
            Assert.fail();
        }
    }

    protected void enablePNetWifi() {
        try {
            Mockito.when(mVehicleConfigServiceReader.getByte(
                    eq("PNET_PROXI_USB_CONNECTION_PRESENCE"), any()))
                    .thenAnswer(invocation -> {
                        VCByte result = invocation.getArgument(1);
                        result.value = 1;
                        return ERR_SUCCESS;
                    });
        } catch (RemoteException e) {
            e.printStackTrace();
            Assert.fail();
        }
    }
}
