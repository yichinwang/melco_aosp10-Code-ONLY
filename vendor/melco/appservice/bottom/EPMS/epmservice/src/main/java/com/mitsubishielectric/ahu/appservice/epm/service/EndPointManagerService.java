/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service;

import static com.mitsubishielectric.ahu.appservice.epm.service.ens.Const.AVB_LINK_QUERY;
import static com.mitsubishielectric.ahu.appservice.epm.service.ens.Const.EXTERNAL_AVB_LINK_QUERY;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_ESM_BROADCAST_RECEIVED_FAILED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_ESM_BROADCAST_RECEIVED_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_ESM_SERVICE_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_ESM_SERVICE_NOT_NULL;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_INTENT_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_INTENT_NOT_NULL;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_ON_BIND;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_ON_CREATE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_ON_DESTROY;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMSERVICE_ON_START_COMMAND;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmDaemon;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.AmmRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.AmmSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.StartStopResultNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.diag.SavedFwVersionHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.EndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.AvbInterfaceEntityProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.AvbInterfaceInfoProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.EnsSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceEntityProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceLinkStatusProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceNameProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkEventHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkStatusNotificator;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.UsbConnectionTimeoutNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.esm.EfwServiceRestartBroadcastReceiver;
import com.mitsubishielectric.ahu.appservice.epm.service.esm.EsmAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.FotaCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.UpdateRequestChecker;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.UpdateRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog;
import com.mitsubishielectric.ahu.appservice.epm.service.singlethreadexecutor.SingleThreadExecutor;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.EpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.EpmsStateFactory;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.EpmsStateFactoryConfig;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.EpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.StartStopRequestHandlerUsbDisconnected;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.CheckCarline;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm.AmmTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm.StartStopTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens.EnsEventTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.EpmdEventTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.fota.FotaTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps.IVpsTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps.VpsTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.timer.ITimer;
import com.mitsubishielectric.ahu.appservice.epm.service.timer.Timer;
import com.mitsubishielectric.ahu.appservice.epm.service.vc.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsEventDecorator;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsEventHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.IVehiclePowerServiceListenerLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.ArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class EndPointManagerService extends Service {
    private static final String CLASS_NAME = EndPointManagerService.class.getCanonicalName();
    private final ServiceLog mServiceLog = new ServiceLog(EPMS_FUNCTION_ID, CLASS_NAME);

    /** Single thread executor to handle all external event in EPMS */
    private final Executor mExecutor = new SingleThreadExecutor();

    /** Single thread executor to handle notify results to AMM */
    private final Executor mStartStopExecutor = new SingleThreadExecutor();

    /** FSM context. Keeps the state between state transitions */
    private final IEpmsFsmContext mFsmContext = new EpmsFsmContext();

    /** State factory */
    private final EpmsStateFactory mEpmsStateFactory = new EpmsStateFactory();

    /** Default StartStopRequestHandler for audio stream */
    private IStartStopRequestHandler mStartStopRequestHandlerUsbDisconnected;

    /** End Point status */
    private EndPointStatusHolder mEndPointStatusHolder = new EndPointStatusHolder();

    /** EPMS state machine */
    private EpmsStateMachine mEpmsStateMachine;

    /** EPMD sw unit */
    private EpmdEventTaskCreator mEpmdEventTaskCreator;

    private EpmdCallback mEpmdCallback;
    private EpmDaemonAdapter mEpmDaemonAdapter;

    /** ENS sw unit */
    private EnsSubscriptionControl mEnsAdapter;

    private IAvbInterfaceNameProvider mAvbInterfaceNameProvider;
    private IAvbInterfaceLinkStatusProvider mAvbInterfaceLinkStatusProvider;
    private LinkStatusNotificator mLinkStatusNotificator;

    /** ESM sw unit */
    private EsmAdapter mEsmAdapter;

    private final EfwServiceRestartBroadcastReceiver mEfwServiceRestartBroadcastReceiver =
            new EfwServiceRestartBroadcastReceiver(new ArrayList<>());

    /** VPS sw unit */
    private VehiclePowerServiceManager mVehiclePowerServiceManager = null;

    private VpsAdapter mVpsAdapter = null;
    private IVpsTaskCreator mVpsTaskCreator = null;
    private VpsEventHandler mVpsEventHandler = null;
    private VpsSubscriptionControl mVpsSubscriptionControl = null;

    /** VC sw unit */
    private VehicleDataProvider mVehicleDataProvider;

    /** AMM sw unit */
    private AmmTaskCreator mAmmTaskCreator;

    private StartStopTaskCreator mStartStopTaskCreator;
    private AmmSubscriptionControl mAmmSubscriptionControl;
    private AmmRequestHandler mAmmRequestHandler;
    private StartStopResultNotifier mStartStopResultNotifier;

    /** FOTA sw unit */
    private UpdateRequestHandler mUpdateRequestHandler;

    private UpdateRequestChecker mUpdateRequestChecker;
    private IUpdateResultCallback mUpdateResultCallback;
    private FotaTaskCreator mFotaTaskCreator;
    private FotaCallback mFotaCallback;

    /** DIAG sw unit */
    private SavedFwVersionHolder mSavedFwVersionHolder;

    /** TIMER sw unit */
    private ITimer mUsbConnectionTimer;

    private ScheduledExecutorService mUsbConnectionTimerExecutor;

    private final IVehiclePowerServiceListenerLog mVehiclePowerServiceListenerLog =
            new IVehiclePowerServiceListenerLog(EPMS_FUNCTION_ID, CLASS_NAME);

    private final EndPointManagerServiceImpl mServiceImpl = new EndPointManagerServiceImpl(this);

    private boolean mEsmDisconnect = true;

    private IEpmDaemon mEpmDaemon = null;

    @Override
    public void onCreate() {
        super.onCreate();

        EndPointServiceLog.initialize();
        MLog.i(EPMS_FUNCTION_ID, EPMSERVICE_ON_CREATE);
        mServiceLog.logOnCreate();

        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);

        IntentFilter fwIntentFilter = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(
                mEfwServiceRestartBroadcastReceiver,
                fwIntentFilter,
                Const.ACCESS_MELCO_SERVICES,
                null);
    }

    @Override
    public void onDestroy() {
        MLog.i(EPMS_FUNCTION_ID, EPMSERVICE_ON_DESTROY);
        mServiceLog.logOnDestroy();

        unregisterReceiver(mEsmBroadcastReceiver);
        unregisterReceiver(mEfwServiceRestartBroadcastReceiver);
        mEsmDisconnect = true;
        EndPointServiceLog.terminate();
        if (mUsbConnectionTimerExecutor != null) {
            mUsbConnectionTimerExecutor.shutdownNow();
        }
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(EPMS_FUNCTION_ID, EPMSERVICE_ON_START_COMMAND);
        mServiceLog.logOnStartCommand();
        super.onStartCommand(intent, flags, startId);
        connectToEsm(intent);
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(EPMS_FUNCTION_ID, EPMSERVICE_ON_BIND);
        mServiceLog.logOnBind();
        connectToEsm(null);
        return mServiceImpl.asBinder();
    }

    private final ServiceConnection mEsmServiceConnection =
            new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    MLog.w(
                            EPMS_FUNCTION_ID,
                            EndPointServiceLog.LogID.EPMS_DEBUG,
                            "onServiceConnected is called for ESM");
                    initService(service);
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                    MLog.w(
                            EPMS_FUNCTION_ID,
                            EndPointServiceLog.LogID.EPMS_DEBUG,
                            "onServiceDisconnected is called for ESM");
                    mEsmDisconnect = true;
                }
            };

    private synchronized void connectToEsm(Intent intent) {
        MLog.w(
                EPMS_FUNCTION_ID,
                EndPointServiceLog.LogID.EPMS_DEBUG,
                "mEsmDisconnect : " + mEsmDisconnect);
        if (mEsmDisconnect) {
            if (intent == null) {
                Intent esmIntent = new Intent();
                esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
                bindService(esmIntent, mEsmServiceConnection, Context.BIND_AUTO_CREATE);
            } else {
                MLog.w(
                        EPMS_FUNCTION_ID,
                        EndPointServiceLog.LogID.EPMS_DEBUG,
                        "mEsmDisconnect : " + mEsmDisconnect);
                initService(intent.getExtras().getBinder(Const.ESM_SERVICE));
            }
            mEsmDisconnect = false;
        }
    }

    private void initService(IBinder esmBinder) {
        // ESM sw unit initialization
        ExtSrvManager.setBinder(esmBinder);
        mEsmAdapter = new EsmAdapter(ExtSrvManager.getInstance());
        // EsmAdapter MUST be the first subscriber, because it updates rebooted service binder
        mEfwServiceRestartBroadcastReceiver.subscribe(mEsmAdapter);

        // StartStopResultNotifier initialization
        final AudioModeManager audioModeManager = mEsmAdapter.getAudioModeManager();
        mStartStopTaskCreator = new StartStopTaskCreator(audioModeManager);
        mStartStopResultNotifier =
                new StartStopResultNotifier(mStartStopExecutor, mStartStopTaskCreator);

        // Default StartStopRequestHandler for audio stream initialization
        mStartStopRequestHandlerUsbDisconnected =
                new StartStopRequestHandlerUsbDisconnected(mStartStopResultNotifier);

        // EPMS state machine initialization
        mEpmsStateMachine =
                new EpmsStateMachine(
                        mEpmsStateFactory, mFsmContext, mStartStopRequestHandlerUsbDisconnected);

        // ENS sw unit initialization
        final ExtNetworkManager extNetworkManager = mEsmAdapter.getExtNetworkManager();
        final IAvbInterfaceEntityProvider avbInterfaceEntityProvider =
                new AvbInterfaceEntityProvider(extNetworkManager, AVB_LINK_QUERY);
        final AvbInterfaceInfoProvider avbInterfaceInfoProvider =
                new AvbInterfaceInfoProvider(avbInterfaceEntityProvider);
        mAvbInterfaceLinkStatusProvider = avbInterfaceInfoProvider;
        mAvbInterfaceNameProvider = avbInterfaceInfoProvider;

        // AMM sw unit initialization
        mAmmTaskCreator = new AmmTaskCreator(mEpmsStateMachine);
        mAmmRequestHandler =
                new AmmRequestHandler(
                        avbInterfaceInfoProvider,
                        mStartStopResultNotifier,
                        mExecutor,
                        mAmmTaskCreator);
        mAmmSubscriptionControl = new AmmSubscriptionControl(audioModeManager, mAmmRequestHandler);
        mEfwServiceRestartBroadcastReceiver.subscribe(mAmmSubscriptionControl);

        // ENS sw unit initialization (second part)
        final EnsEventTaskCreator ensEventTaskCreator =
                new EnsEventTaskCreator(mEpmsStateMachine, mEpmsStateMachine);
        final LinkEventHandler linkEventHandler =
                new LinkEventHandler(
                        ensEventTaskCreator,
                        mExecutor,
                        avbInterfaceInfoProvider,
                        avbInterfaceInfoProvider);
        mEnsAdapter =
                new EnsSubscriptionControl(mEsmAdapter.getExtNetworkManager(), linkEventHandler);
        mEfwServiceRestartBroadcastReceiver.subscribe(mEnsAdapter);
        final IAvbInterfaceEntityProvider externalAvbLinkEntityProvider =
                new AvbInterfaceEntityProvider(extNetworkManager, EXTERNAL_AVB_LINK_QUERY);
        mLinkStatusNotificator =
                new LinkStatusNotificator(
                        externalAvbLinkEntityProvider, mEsmAdapter.getExtNetworkManager());
        mEfwServiceRestartBroadcastReceiver.subscribe(mLinkStatusNotificator);

        // VPS sw unit initialization
        mVehiclePowerServiceManager = mEsmAdapter.getVehiclePowerServiceManager();
        mVpsAdapter = new VpsAdapter(mVehiclePowerServiceManager);
        VpsEventDecorator vpsEventDecorator = new VpsEventDecorator(mEpmsStateMachine, mVpsAdapter);
        mVpsTaskCreator = new VpsTaskCreator(vpsEventDecorator);
        mVpsEventHandler = new VpsEventHandler(mExecutor, mVpsTaskCreator);
        mVpsSubscriptionControl =
                new VpsSubscriptionControl(mVehiclePowerServiceManager, mVpsEventHandler);

        // EPMD sw unit initialization
        mEpmdEventTaskCreator = new EpmdEventTaskCreator(mEpmsStateMachine, mLinkStatusNotificator);
        mEpmdCallback = new EpmdCallback(mExecutor, mEpmdEventTaskCreator);
        mEpmDaemonAdapter = new EpmDaemonAdapter(mEpmdCallback);

        // VC sw unit initialization
        mVehicleDataProvider = new VehicleDataProvider(mEsmAdapter.getVehicleConfigManager());

        // End Point status holder
        mServiceImpl.setEndPointStatusHolder(mEndPointStatusHolder);

        // FOTA sw unit initialization
        mFotaTaskCreator = new FotaTaskCreator(mEpmsStateMachine);
        mUpdateResultCallback = new IUpdateResultCallback.Default();
        mUpdateRequestChecker =
                new UpdateRequestChecker(mAvbInterfaceLinkStatusProvider, mEndPointStatusHolder);
        mFotaCallback = new FotaCallback(mUpdateResultCallback);
        mUpdateRequestHandler =
                new UpdateRequestHandler(
                        mUpdateRequestChecker, mFotaCallback, mExecutor, mFotaTaskCreator);

        // DIAG sw unit initialization
        mSavedFwVersionHolder = new SavedFwVersionHolder();

        mServiceImpl.setUpdateRequestHandler(mUpdateRequestHandler);
        mServiceImpl.setSavedFwVersionGetter(mSavedFwVersionHolder);

        // TIMER sw unit initialization
        UsbConnectionTimeoutNotifier usbConnectionTimeoutNotifier =
                new UsbConnectionTimeoutNotifier(ensEventTaskCreator, mExecutor);
        mUsbConnectionTimerExecutor = new ScheduledThreadPoolExecutor(1);
        mUsbConnectionTimer =
                new Timer(
                        5,
                        TimeUnit.SECONDS,
                        mUsbConnectionTimerExecutor,
                        usbConnectionTimeoutNotifier);

        // StateMachine sw unit
        EpmsStateFactoryConfig factoryConfig =
                new EpmsStateFactoryConfig(
                        mEpmsStateFactory, mStartStopRequestHandlerUsbDisconnected);
        factoryConfig
                .use(mVpsSubscriptionControl)
                .use(mVpsAdapter)
                .use(mAvbInterfaceNameProvider)
                .use(mAvbInterfaceLinkStatusProvider)
                .use(mEnsAdapter)
                .use(mAmmSubscriptionControl)
                .use(mVehicleDataProvider)
                .use(mEpmDaemonAdapter)
                .use(mStartStopResultNotifier)
                .use(mEndPointStatusHolder)
                .use(mFotaCallback)
                .use(mSavedFwVersionHolder)
                .use(mUsbConnectionTimer)
                .use(mLinkStatusNotificator);

        factoryConfig.doCondig();

        mEpmsStateMachine.transitionTo(CheckCarline.class);
    }

    private final BroadcastReceiver mEsmBroadcastReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    MLog.w(
                            EPMS_FUNCTION_ID,
                            EndPointServiceLog.LogID.EPMS_DEBUG,
                            "ESM reboot broadcast is received");
                    if (intent == null) {
                        MLog.w(EPMS_FUNCTION_ID, EPMSERVICE_INTENT_IS_NULL);
                        return;
                    } else {
                        MLog.i(EPMS_FUNCTION_ID, EPMSERVICE_INTENT_NOT_NULL);
                    }

                    if (intent.hasExtra(Const.ESM_SERVICE)) {
                        MLog.i(EPMS_FUNCTION_ID, EPMSERVICE_ESM_SERVICE_NOT_NULL);
                        if (intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                            MLog.i(
                                    EPMS_FUNCTION_ID,
                                    EPMSERVICE_ESM_BROADCAST_RECEIVED_SUCCESS,
                                    intent.getExtras().getBinder(Const.ESM_SERVICE).toString());
                            ExtSrvManager.setBinder(
                                    intent.getExtras().getBinder(Const.ESM_SERVICE));
                        } else {
                            MLog.w(
                                    EPMS_FUNCTION_ID,
                                    EPMSERVICE_ESM_BROADCAST_RECEIVED_FAILED,
                                    intent.getExtras().getBinder(Const.ESM_SERVICE));
                        }
                    } else {
                        MLog.w(EPMS_FUNCTION_ID, EPMSERVICE_ESM_SERVICE_IS_NULL);
                    }
                }
            };
}
