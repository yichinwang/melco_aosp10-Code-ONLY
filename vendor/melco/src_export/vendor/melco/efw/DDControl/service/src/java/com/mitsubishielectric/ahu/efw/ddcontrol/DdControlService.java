/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.NUMBER_OF_THREADS;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.TIMER_PERIOD_MS;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_TRY_REST;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.ESM_BINDER_NULL;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.REGISTER_IN_ESM_MESSAGE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.SERVICE_NOT_BINDABLE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.DRIVER_DISTRACTION_CONTROL_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuCommSubscription;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuCommandAbstractHandler;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuCommandHandlerBuilder;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.FactoryReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.IFactoryReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.EsmServiceConnection;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.ExtendedServiceManagerAdapter;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.IEsmConnectionSubscriber;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.IEsmRestartSubscriber;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver.ExtSrvMgnBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver.FwServiceRestartBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentBuilder;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentManager;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentSubscription;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentConfig;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.IJudgmentConfigProviderFactory;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.JudgmentConfigProviderFactory;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.CommonJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.IJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.PNetJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger.JudgmentDecisionLogger;
import com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor.DdControlPeriodicTaskExecutor;
import com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor.DdControlTimerTask;
import com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask.VpsTaskCreator;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehiclepowermanager.VehiclePowerManagerListener;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IDdControlService;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;

public final class DdControlService extends Service
        implements IEsmRestartSubscriber, IEsmConnectionSubscriber {
    /**
     * mExtSrvMgnBroadcastReceiver is receiver for {@link
     * com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager} restart intent
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver =
            new ExtSrvMgnBroadcastReceiver(this);
    /**
     * mEsmServiceConnection is callback for established connection with {@link
     * com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager}
     */
    private final ServiceConnection mEsmServiceConnection = new EsmServiceConnection(this);

    private JudgmentConfig mJudgmentConfig;

    private IFactoryReceiver mFactoryReceiver;

    private CpuCommandAbstractHandler mCpuCommandHandler;
    private CpuCommSubscription mCpuCommSubscription;
    private CpuComServiceErrorListener mCpuComServiceErrorListener;

    private JudgmentSubscription mJudgmentSubscription;
    private JudgmentManager mJudgmentManager;
    private IDdControlService mDdControlService;
    private ScheduledThreadPoolExecutor mScheduledThreadPoolExecutor;
    private DdControlPeriodicTaskExecutor mPeriodicalTaskExecutor;
    private VehiclePowerManagerListener mVehiclePowerManager;
    private JudgmentDecisionLogger mJudgmentDecisionLogger = new JudgmentDecisionLogger();

    private ExtendedServiceManagerAdapter mEsmAdapter;
    private DdControlTimerTask mTimerTask;

    private FwServiceRestartBroadcastReceiver mFwServiceRestartBroadcastReceiver;

    private boolean isInstanceInitialized = false;

    @Override
    public void onCreate() {
        IntentFilter intentFilter = new IntentFilter(ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, ACCESS_MELCO_SERVICES, null);

        MLog.initialize(DDC_SRV_FUNCTION_ID, Log.logMessageFormats);
    }

    @Override
    public void onDestroy() {
        mCpuCommSubscription.unregisterCpuCommandCallbacks();
        mCpuCommSubscription.unregisterErrorCallback();
        unregisterReceiver(mExtSrvMgnBroadcastReceiver);

        MLog.terminate(DDC_SRV_FUNCTION_ID);

        mPeriodicalTaskExecutor.stop();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        MLog.w(DDC_SRV_FUNCTION_ID, SERVICE_NOT_BINDABLE);
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        bindToExtSrvManager(intent);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    private void bindToExtSrvManager(Intent startIntent) {
        if (startIntent != null) {
            IBinder esmBinder = startIntent.getExtras().getBinder(ESM_SERVICE);
            if (esmBinder != null) {
                onEsmConnection(esmBinder);
                return;
            } else {
                MLog.w(DDC_SRV_FUNCTION_ID, ESM_BINDER_NULL);
            }
        }
        MLog.i(DDC_SRV_FUNCTION_ID, DDC_TRY_REST);
        MLog.i(DDC_SRV_FUNCTION_ID, REGISTER_IN_ESM_MESSAGE, DRIVER_DISTRACTION_CONTROL_SERVICE);

        Intent intent = new Intent();
        ComponentName componentName = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        intent.setComponent(componentName);

        bindService(intent, mEsmServiceConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    public void onEsmConnection(IBinder esmBinder) {
        onEsmRestart(esmBinder);

        if (!isInstanceInitialized) {
            initDdControlService();
        }

        MLog.i(DDC_SRV_FUNCTION_ID, REGISTER_IN_ESM_MESSAGE, DRIVER_DISTRACTION_CONTROL_SERVICE);
    }

    private void registerFwRestartIntentFilter() {
        mFwServiceRestartBroadcastReceiver =
                new FwServiceRestartBroadcastReceiver(
                        Arrays.asList(mEsmAdapter, mCpuCommSubscription));
        IntentFilter intentFilter = new IntentFilter(ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwServiceRestartBroadcastReceiver, intentFilter);
    }

    @Override
    public void onEsmRestart(IBinder esmBinder) {
        ExtSrvManager.setBinder(esmBinder);

        if (mEsmAdapter == null) {
            mEsmAdapter = new ExtendedServiceManagerAdapter(ExtSrvManager.getInstance());
        } else {
            mEsmAdapter.registerDdcBinderInEsm(mDdControlService.asBinder());
        }
    }

    private void initDdControlService() {
        mScheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(NUMBER_OF_THREADS);
        initJudgmentConfig();
        initJudgment();
        initCpuComm();
        initDdControlAdapter();
        initVehiclePowerManager();
        initTimer();
        registerFwRestartIntentFilter();

        isInstanceInitialized = true;
    }

    private void initJudgmentConfig() {
        VehicleConfigManagerInterface vehicleConfigManagerAdapter =
                new VehicleConfigManagerAdapter(mEsmAdapter.getVehicleConfigManager());

        List<IJudgmentConfigProvider> judgmentConfigProviderList =
                Arrays.asList(
                        new CommonJudgmentConfigProvider(vehicleConfigManagerAdapter),
                        new PNetJudgmentConfigProvider(vehicleConfigManagerAdapter));

        IJudgmentConfigProviderFactory configProviderFactory =
                new JudgmentConfigProviderFactory(
                        vehicleConfigManagerAdapter, judgmentConfigProviderList);
        IJudgmentConfigProvider configProvider =
                configProviderFactory.createJudgmentConfigProvider();
        mJudgmentConfig = JudgmentConfig.constructJudgmentConfig(configProvider);
    }

    private void initJudgment() {
        mJudgmentSubscription = new JudgmentSubscription();
        mJudgmentManager =
                new JudgmentManager(
                        new JudgmentBuilder().build(mJudgmentConfig),
                        mJudgmentSubscription,
                        mJudgmentDecisionLogger,
                        mJudgmentDecisionLogger,
                        mScheduledThreadPoolExecutor);
    }

    private void initCpuComm() {
        mFactoryReceiver =
                new FactoryReceiver(mJudgmentManager, mJudgmentConfig.getCanArchitecture());
        mCpuCommandHandler =
                new CpuCommandHandlerBuilder().build(mFactoryReceiver, mJudgmentConfig);
        mCpuComServiceErrorListener = new CpuComServiceErrorListener();

        mCpuCommSubscription =
                new CpuCommSubscription(
                        mCpuCommandHandler,
                        mEsmAdapter.getCpuComManager(),
                        mCpuComServiceErrorListener);
        mCpuCommSubscription.registerCpuCommandCallbacks();
        mCpuCommSubscription.registerErrorCallback();
    }

    private void initDdControlAdapter() {
        mPeriodicalTaskExecutor = new DdControlPeriodicTaskExecutor(mScheduledThreadPoolExecutor);
        mDdControlService =
                new DdControlServiceAdapter(
                        mJudgmentSubscription,
                        mJudgmentManager,
                        mJudgmentManager,
                        this,
                        mScheduledThreadPoolExecutor);
        mEsmAdapter.registerDdcBinderInEsm(mDdControlService.asBinder());
    }

    private void initVehiclePowerManager() {
        final VehiclePowerServiceManager vehiclePowerServiceManager =
                mEsmAdapter.getVehiclePowerServiceManager();
        final VpsTaskCreator vpsTaskCreator =
                new VpsTaskCreator(vehiclePowerServiceManager, mJudgmentManager);
        mVehiclePowerManager =
                new VehiclePowerManagerListener(
                        vehiclePowerServiceManager, mScheduledThreadPoolExecutor, vpsTaskCreator);
    }

    private void initTimer() {
        mTimerTask = new DdControlTimerTask(mJudgmentManager);
        mPeriodicalTaskExecutor.start(mTimerTask, TIMER_PERIOD_MS);
    }
}
