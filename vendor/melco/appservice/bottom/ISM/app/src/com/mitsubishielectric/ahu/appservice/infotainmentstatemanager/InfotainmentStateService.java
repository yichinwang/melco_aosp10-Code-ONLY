/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMS_CONNECT_TO_LCDSTATUSDAEMON_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMS_CONNECT_TO_LCDSTATUSDAEMON_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE_UNAVAILABLE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_BIND_TO_ESM;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_CONN_TO_ESM;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_ESM_BINDER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_ESM_DISCONNECT;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_ON_CREATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_ON_DESTROY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_ON_START_CMD;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_PERF_VCPU_SUBSCR;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_SET_PROPERTY_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISS_SUBSCR_INIT;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.MESSAGES;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter.ExtendedServiceManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.notifiers.AllServicesStartedNotifier;
import com.mitsubishielectric.ahu.appservice.lcdstatus.daemon.V1_0.ILcdStatusDaemon;
import com.mitsubishielectric.ahu.appservice.lcdstatus.daemon.V1_0.ILcdStatusListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * InfotainmentStateService
 *
 * <p>Android Service which provides interface of Infotainment State service functions by AIDL for
 * Melco Apps/Services.
 */
public class InfotainmentStateService extends Service {

    private static final String TAG = "ISM.Service";

    private Builder mBuilder = new Builder();

    private InfotainmentStateServiceImpl mISMServiceImpl = new InfotainmentStateServiceImpl(this);

    private AllServicesStartedNotifier mAllServicesStartedNotifier;
    private ExtendedServiceManagerAdapter mExtendedServiceManagerAdapter;

    private ILcdStatusDaemon mLcdStatusDaemon = null;

    private void afterConnectionToEsm(IBinder iBinder) {
        // Initialize ExtSrvManager
        ExtSrvManager.setBinder(iBinder);
        mExtendedServiceManagerAdapter =
                new ExtendedServiceManagerAdapter(ExtSrvManager.getInstance());
        mBuilder.setExtendedServiceManagerAdapter(mExtendedServiceManagerAdapter);

        mAllServicesStartedNotifier =
                new AllServicesStartedNotifier(
                        mExtendedServiceManagerAdapter.getVehiclePowerServiceManager(),
                        this::onNormalFwServicesStarted,
                        this::onNormalAppServicesStarted);

        mAllServicesStartedNotifier.startAllServicesStartedWaiting();
    }

    private void onNormalFwServicesStarted() {
        mBuilder.build(getApplicationContext());
        connectToLcdStatusDaemon();
        subscribeToLcdStatusUpdate(mBuilder.getLcdErrorListener());
        mBuilder.getIsmLockProcessorVpsListener().setIsmImpl(mISMServiceImpl);
        mISMServiceImpl.setHmiEventReceiver(mBuilder.getHmiEventReceiver());
        mISMServiceImpl.setDeviceMirroringStateProcessor(
                mBuilder.getDeviceMirroringRunningStateProcessor());
        mISMServiceImpl.setFotaUpdateProcessor(mBuilder.getFotaUpdateStateProcessor());
        mISMServiceImpl.setVcpuUpdateProcessor(mBuilder.getVcpuUpdateStateProcessor());
        mISMServiceImpl.setOtaLockProcessor(mBuilder.getOtaLockStateProcessor());
        mISMServiceImpl.setPhoneCallProcessor(mBuilder.getPhoneCallStateProcessor());
        mISMServiceImpl.setPhoneDisplayProcessor(mBuilder.getPhoneDisplayStateProcessor());
        mISMServiceImpl.setSwitchOffDoorStateProcessor(mBuilder.getSwitchOffDoorStateProcessor());
        mISMServiceImpl.setAutoSwitchOnSettingReqStateProcessor(
                mBuilder.getAutoSwitchOnSettingReqStateProcessor());
        mISMServiceImpl.setSwitchOffTimeoutSettingProcessor(
                mBuilder.getSwitchOffTimeoutSettingProcessor());
        mISMServiceImpl.setSystemPowerOffPopupProcessor(
                mBuilder.getmSystemPowerOffPopupProcessor());
        mISMServiceImpl.setRearCameraProcessor(mBuilder.getRearCameraDisplayStateProcessor());
        mISMServiceImpl.setECallStatusProcessor(mBuilder.getECallStatusProcessor());
        mISMServiceImpl.setACallStatusProcessor(mBuilder.getACallStatusProcessor());
        cpuCommRegistration();
        mBuilder.subscribeToVps();
        mISMServiceImpl.setBlackScreenReceiver(mBuilder.getBlackScreenReceiver());
        mISMServiceImpl.setECallErrorStatusProcessor(mBuilder.getECallErrorStatusProcessor());
        mISMServiceImpl.setSecondAppPopupStatusProcessor(
                mBuilder.getSecondAppPopupStatusProcessor());
        mISMServiceImpl.setShutDownTimerRequestStatusProcessor(
                mBuilder.getShutDownTimerRequestSatusProcessor());
        mISMServiceImpl.setUsbMapStatusRequestProcessor(mBuilder.getUsbMapStatusRequestProcessor());
        mISMServiceImpl.setTbmFotaUpdateStatusProcessor(mBuilder.getTbmFotaUpdateProcessor());
        mISMServiceImpl.setTbmFotaPopupStatusProcessor(mBuilder.getTbmFotaPopupStatusProcessor());
        mISMServiceImpl.setMotaStatusProcessor(mBuilder.getMotaStatusProcessor());
        mISMServiceImpl.setLoggingFeasibilityProcessor(mBuilder.getLoggingFeasibilityProcessor());
        mISMServiceImpl.setGeolocationPopupStatusProcessor(
                mBuilder.getGeolocationPopupStatusProcessor());
        mISMServiceImpl.setHvacPopupStatusProcessor(mBuilder.getHvacPopupStatusProcessor());
    }

    private void onNormalAppServicesStarted() {
        mBuilder.getNormalAppServicesStartListener().onNormalAppServicesStarted();
        mBuilder.setConnectionManagerServiceManager(
                mExtendedServiceManagerAdapter.getConnectionManagementServiceManager());
        try {
            mBuilder.getMelcoStartupPropControl().setMelcoStartupComplete();
        } catch (RuntimeException e) {
            logException(ISS_SET_PROPERTY_FAIL, e);
        }
    }

    private final ServiceConnection mServiceConnection =
            new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                    MLog.i(ISM_FUNCTION_ID, ISS_CONN_TO_ESM);

                    if (iBinder == null) {
                        MLog.e(ISM_FUNCTION_ID, ISS_ESM_BINDER_NULL);
                        return;
                    }

                    afterConnectionToEsm(iBinder);
                }

                @Override
                public void onServiceDisconnected(ComponentName componentName) {
                    MLog.i(ISM_FUNCTION_ID, ISS_ESM_DISCONNECT);
                }
            };

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(ISM_FUNCTION_ID, ISS_ON_START_CMD);

        bindToExtSrvManager(intent);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        MLog.initialize(ISM_FUNCTION_ID, MESSAGES);
        MLog.i(ISM_FUNCTION_ID, ISS_ON_CREATE);

        buildSubscriptions();

        super.onCreate();
    }

    @Override
    public void onDestroy() {
        MLog.i(ISM_FUNCTION_ID, ISS_ON_DESTROY);
        MLog.terminate(ISM_FUNCTION_ID);

        CpuCommSubscription cpuCommSubscription = mBuilder.getCpuCommSubscription();

        if (cpuCommSubscription != null) {
            cpuCommSubscription.unregisterCpuCommandCallbacks();
            cpuCommSubscription.unregisterErrorListener();
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mISMServiceImpl.asBinder();
    }

    private void bindToExtSrvManager(Intent startIntent) {
        try {
            if (startIntent != null) {
                IBinder esmBinder = startIntent.getExtras().getBinder(ESM_SERVICE);
                if (esmBinder != null) {
                    afterConnectionToEsm(esmBinder);
                    return;
                }
            }
        } catch (NullPointerException e) {
            // Do nothing
        }

        MLog.i(ISM_FUNCTION_ID, ISS_BIND_TO_ESM);

        Intent intent = new Intent();
        ComponentName componentName = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        intent.setComponent(componentName);

        bindService(intent, mServiceConnection, Context.BIND_AUTO_CREATE);
    }

    private void cpuCommRegistration() {
        MLog.i(ISM_FUNCTION_ID, ISS_PERF_VCPU_SUBSCR);

        CpuCommSubscription cpuCommSubscription = mBuilder.getCpuCommSubscription();

        cpuCommSubscription.registerListeners();
        cpuCommSubscription.registerCommands();
        cpuCommSubscription.registerErrorListener();
    }

    private void connectToLcdStatusDaemon() {
        try {
            mLcdStatusDaemon = ILcdStatusDaemon.getService();
        } catch (RemoteException e) {
            logException(ISMS_CONNECT_TO_LCDSTATUSDAEMON_REMOTE_EXCEPTION, e);
        }

        if (mLcdStatusDaemon != null) {
            MLog.i(ISM_FUNCTION_ID, ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUCCESS);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISMS_CONNECT_TO_LCDSTATUSDAEMON_NULL);
        }
    }

    private void subscribeToLcdStatusUpdate(ILcdStatusListener listener) {
        if (mLcdStatusDaemon == null) {
            MLog.w(ISM_FUNCTION_ID, ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE_UNAVAILABLE);
        } else {
            try {
                MLog.i(ISM_FUNCTION_ID, ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE);
                mLcdStatusDaemon.subscribeLcdStatusListener(listener);
            } catch (RemoteException e) {
                logException(ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE_REMOTE_EXCEPTION, e);
            }
        }
    }

    private void buildSubscriptions() {
        mISMServiceImpl.setHmiLastModeReadySubscription(mBuilder.getHmiLastModeReadySubscription());
        mISMServiceImpl.setAudioModeSubscription(mBuilder.getAudioModeSubscription());
        mISMServiceImpl.setRadioOffDelaySubscription(mBuilder.getRadioOffDelaySubscription());
        mISMServiceImpl.setAvailabilityStateSubscription(
                mBuilder.getAvailabilityStateSubscription());
        mISMServiceImpl.setInfotainmentStateSubscription(
                mBuilder.getInfotainmentStateSubscription());
        mISMServiceImpl.setSystemStateSubscription(mBuilder.getSystemStateSubscription());
        mISMServiceImpl.setFotaUpdateSubscription(mBuilder.getFotaUpdateSubscription());
        mISMServiceImpl.setVcpuUpdateSubscription(mBuilder.getVcpuUpdateSubscription());
        mISMServiceImpl.setOtaLockSubscription(mBuilder.getOtaLockSubscription());
        mISMServiceImpl.setPhoneCallSubscription(mBuilder.getPhoneCallSubscription());
        mISMServiceImpl.setPhoneDisplaySubscription(mBuilder.getPhoneDisplaySubscription());
        mISMServiceImpl.setRearCameraSubscription(mBuilder.getRearCameraSubscription());
        mISMServiceImpl.setSystemPowerOffStateSubscription(
                mBuilder.getSystemPowerOffStateSubscription());
        mISMServiceImpl.setECallStatusSubscription(mBuilder.getECallStatusSubscription());
        mISMServiceImpl.setACallStatusSubscription(mBuilder.getACallStatusSubscription());
        mISMServiceImpl.setECallErrorStatusSubscription(mBuilder.getECallErrorStatusSubscription());
        mISMServiceImpl.setSystemUiWindowsSubscription(mBuilder.getSystemUiWindowsSubscription());
        mISMServiceImpl.setAbnormalDisplayTempPopupSubscription(
                mBuilder.getAbnormalDisplayTemSubscription());
        mISMServiceImpl.setSecondAppPopupStatusSubscription(
                mBuilder.getSecondAppPopupStatusSubscription());
        mISMServiceImpl.setShutDownTimerRequestStatusSubscription(
                mBuilder.getShutDownTimerRequestStatusSubscription());
        mISMServiceImpl.setUsbMapUpdateStatusSubscription(
                mBuilder.getUsbMapUpdateStatusSubscription());
        mISMServiceImpl.setTbmFotaUpdateSubscription(mBuilder.getTbmFotaUpdateStatusSubscription());
        mISMServiceImpl.setTbmFotaPopupStatusSubscription(
                mBuilder.getTbmFotaPopupStatusSubscription());
        mISMServiceImpl.setMotaUpdateSubscription(mBuilder.getMotaUpdateSubscription());
        mISMServiceImpl.setFullHmiDisplaySubscription(
                mBuilder.getFullHmiDisplayStatusSubscription());
        mISMServiceImpl.setSystemStateTransitionFotaUpdateSubscription(
                mBuilder.getSystemStateTransitionFotaUpdateSubscription());
        mISMServiceImpl.setSystemStateTransitionTbmFotaUpdateSubscription(
                mBuilder.getSystemStateTransitionTbmFotaUpdateSubscription());
        mISMServiceImpl.setSystemStateTransitionUsbMapUpdateSubscription(
                mBuilder.getSystemStateTransitionUsbMapUpdateSubscription());
        mISMServiceImpl.setEmergencyAudioStatusSubscription(
                mBuilder.getEmergencyAudioSubscription());
        mISMServiceImpl.setSystemStateTransitionSecondAppPopupRequestSubscription(
                mBuilder.getSystemStateTransitionSecondAppPopupRequestSubscription());
        mISMServiceImpl.setIsmAvailabilitySubscription(mBuilder.getIsmAvailabilitySubscription());
        MLog.i(ISM_FUNCTION_ID, ISS_SUBSCR_INIT);
    }
}
