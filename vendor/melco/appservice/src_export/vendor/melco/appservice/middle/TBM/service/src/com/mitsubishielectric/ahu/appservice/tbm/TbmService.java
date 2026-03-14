/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.MESSAGES;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_CONN_TO_ESM;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_CONN_TO_IPC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_CONN_TO_ISM;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_DEFAULT_ADAPTER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_ESM_BINDER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_ESM_BINDING_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_ESM_DISCONNECT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_FAILED_TO_BIND_IPC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_FAILED_TO_BIND_ISM;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_IPC_BINDER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_IPC_BINDING_DIED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_IPC_BIND_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_IPC_BIND_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_IPC_DISCONNECT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_ISM_BINDER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_ISM_BINDING_DIED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_ISM_BIND_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_ISM_BIND_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_ISM_DISCONNECT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_ON_CREATE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_TELEPHONY_MGR_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_UNSUPPORTED_CAN_ARCHITECTURE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_UNSUPPORTED_VEHICLE_MODEL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.os.IBinder;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol.AudioModeManagerAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol.AudioModeManagerControllerFactory;
import com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol.IAudioModeManagerController;
import com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol.IAudioModeManagerControllerFactory;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ACallEnableControl;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.AssistCallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.AtlHiCallFinalizer;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.CallFinalizer;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.CallHandlerFactory;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IAssistCallCanceller;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IAssistCallHandlerFactory;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IAssistCallMaker;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IAssistCallStarter;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IAssistCallTerminator;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ICallFinalizer;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IECallCanceller;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IECallMaker;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IECallTerminator;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IIVACallCanceler;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IIVACallHandlerFactory;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IIVACallMaker;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IIVACallStarter;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IIVACallTerminator;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IVACallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.NoCallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.ConfigInteraction;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IMarketAreaProvider;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.CpuComInteraction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.CpuNotificationSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.IWiFiCommandSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.WiFiCommandSenderFactory;
import com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.INetworkBindingProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmExtNetworkManagerUnitCreator;
import com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmNetworkBindingProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.fssadapter.FssAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.fssadapter.FssConnector;
import com.mitsubishielectric.ahu.appservice.tbm.fwrestart.FwServiceRestartBroadcastReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.hmiinteraction.PhoneIconSwitcher;
import com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler.ExtInputKeyInterceptorBuilder;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IpcManagerAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IsmAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IsmInteraction;
import com.mitsubishielectric.ahu.appservice.tbm.palsadapter.PersonalAccountListener;
import com.mitsubishielectric.ahu.appservice.tbm.palsadapter.PersonalAccountListenerServiceConnector;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.BacklightController;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.CallStatePopupProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.DisabledIconClickHandler;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.EDisplayType;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.IBacklightController;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.IPopupContainer;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.IPopupDataStorage;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.LegislativeECallPopupHandler;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.PopupContainer;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.PopupDataBuilder;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.PopupNotificator;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.SequenceNumberGenerator;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupManager;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.UserStatus;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.Subscriptions;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.TbmNotificationHandler;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.CallStateSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.ProvisioningSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.CallProvisioningStatusTimerStartHandler;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.ECallStateDialingTimerStartHandler;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.ECallStateTimerStopHandler;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.SendSnaAction;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.TimerController;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.TimerProperties;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IStartupListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IVpsNotification;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.VpsNotification;
import com.mitsubishielectric.ahu.appservice.tbm.wifienablecontrol.IWifiControlFactory;
import com.mitsubishielectric.ahu.appservice.tbm.wifienablecontrol.WifiControlFactory;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.IWiFiPasswordChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.WiFiPasswordChangeDisabledListener;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.WiFiPasswordHandling;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.WiFiSsidGettingRequest;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.PNetResumeWiFiStateController;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;

public class TbmService extends Service {

    private static final String ISM_PACKAGE =
            "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";
    private static final String ISM_SERVICE = ISM_PACKAGE + ".InfotainmentStateService";

    private TbmServiceDecorator mTbmServiceDecorator;

    private ConfigInteraction mConfigInteraction;
    private TbmNotificationHandler mTbmNotificationHandler;
    private TimerController mTimerController;
    private Subscriptions mSubscriptions;
    private CpuComInteraction mCpuComInteraction;
    private CpuNotificationSender mCpuNotificationSender;
    private CallProvisioningStatusTimerStartHandler mCallProvisioningStatusTimerStartHandler;
    private ECallStateDialingTimerStartHandler mECallStateDialingTimerStartHandler;
    private ECallStateTimerStopHandler mECallStateTimerStopHandler;

    private IpcManagerAdapter mIpcManagerAdapter;
    private IWiFiCommandSender mWiFiCommandSender;
    private IWifiControlFactory mWifiControlFactory;
    private WiFiPasswordHandling mWiFiPasswordHandling;

    private ACallEnableControl mACallEnableControl;
    private CallHandlerFactory mCallHandlerFactory;
    private AssistCallHandler mACallHandler;
    private ECallHandler mECallHandler;
    private IVACallHandler mIVACallHandler;

    private ITbmService mTbmService;
    private IVpsNotification mVpsNotification;

    private TbmExtNetworkManagerUnitCreator mTbmExtNetworkManagerUnitCreator;
    private IAudioModeManagerControllerFactory mAudioModeManagerControllerFactory;
    private IAudioModeManagerController mAudioModeManagerController;

    private UserStatus mUserStatus;
    private IsmInteraction mIsmInteraction;
    private IBacklightController mBacklightController;
    private IPopupDataStorage mPopupDataStorage;
    private IPopupContainer mPopupContainer;
    private TbmPopupManager mTbmPopupManager;
    private CallStateSubscriptionControl mCallStateSubscriptionControl;
    private ProvisioningSubscriptionControl mProvisioningSubscriptionControl;

    private AtomicBoolean mBoundToEsm;
    private AtomicBoolean mBoundToIsm;
    private AtomicBoolean mBoundToIpc;

    private EsmAdapter mEsmAdapter;
    private FwServiceRestartBroadcastReceiver mFwServiceRestartBroadcastReceiver;
    private ExtInputKeyInterceptorBuilder mExtInputKeyInterceptorBuilder;
    private AudioModeManagerAdapter mAudioModeManagerAdapter;
    private PhoneIconSwitcher mPhoneIconSwitcher;
    private FssAdapter mFssAdapter;
    private NoCallHandler mNoCallHandler;
    private PersonalAccountListenerServiceConnector mPersonalAccountListenerServiceConnector;
    private LegislativeECallPopupHandler mLegislativeECallPopupHandler;

    private Context mContext;
    private TelephonyManager mTelephonyManager;

    private final IStartupListener mStartupListener = new IStartupListener() {
        @Override
        public void onStartUp() {
            mConfigInteraction = new ConfigInteraction(mEsmAdapter.getVehicleConfigReaderManager());
            EArchitectureType architectureType = mConfigInteraction
                    .getArchitectureProvider().getArchitecture();
            EVehicleModel vehicleLine = mConfigInteraction
                    .getVehicleModelProvider().getVehicleModel();
            if (isArchitectureSupported(architectureType)
                    && isVehicleModelSupported(vehicleLine)) {
                initializeFunctionalUnits();
                registerFwRestartIntentFilter(false);
                mWiFiPasswordHandling.getWiFiPasswordHandler().getPassword();
                bindToAppServices();
            } else {
                MLog.w(TBM_FUNCTION_ID, TBMS_DEFAULT_ADAPTER);
                mTbmService = new DefaultTbmAdapter();
                mTbmServiceDecorator.setTbmService(mTbmService);
                registerFwRestartIntentFilter(true);
            }
            registerEsmRestartIntentFilter();
        }
    };

    @Override
    public void onCreate() {
        MLog.initialize(TBM_FUNCTION_ID, MESSAGES);
        MLog.i(TBM_FUNCTION_ID, TBMS_ON_CREATE);
        mContext = getApplicationContext();
        mTbmServiceDecorator = new TbmServiceDecorator(mContext);
        mSubscriptions = new Subscriptions();
        mTbmServiceDecorator.setTbmService(new DefaultTbmAdapter(mSubscriptions));
        mBoundToEsm = new AtomicBoolean(false);
        mBoundToIsm = new AtomicBoolean(false);
        mBoundToIpc = new AtomicBoolean(false);
    }

    @Override
    public void onDestroy() {
        MLog.terminate(TBM_FUNCTION_ID);

        if (mBoundToIpc.get()) {
            unbindService(mIpcServiceConnection);
        }

        if (mBoundToIsm.get()) {
            unbindService(mIsmServiceConnection);
        }

        if (mBoundToEsm.get()) {
            unbindService(mEsmServiceConnection);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mTbmServiceDecorator.asBinder();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        init(intent);
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    private synchronized void initService(Intent intent) {
        if (!bindToEsm(intent)) {
            throw new RuntimeException("Binding to ESM failed!");
        }
    }

    private synchronized void subscribeVps() {
        if (mVpsNotification == null) {
            mVpsNotification = new VpsNotification(mEsmAdapter.getVpsManger(), mStartupListener);
        }
    }

    private boolean isArchitectureSupported(EArchitectureType architectureType) {
        boolean result = false;
        switch (architectureType) {
            case ATL_MI:
            case ATL_HI:
            case PNET:
                result = true;
                break;
            default:
                MLog.w(TBM_FUNCTION_ID, TBMS_UNSUPPORTED_CAN_ARCHITECTURE,
                        architectureType.ordinal());
                break;
        }
        return result;
    }

    private boolean isVehicleModelSupported(EVehicleModel vehicleModel) {
        boolean result = false;
        if (vehicleModel != EVehicleModel.INVALID && vehicleModel != EVehicleModel.R1L_TIPO) {
            result = true;
        } else {
            MLog.w(TBM_FUNCTION_ID, TBMS_UNSUPPORTED_VEHICLE_MODEL,
                    vehicleModel.getVehicleModelName());
        }
        return result;
    }

    private void initializeFunctionalUnits() {
        mTbmNotificationHandler =
                new TbmNotificationHandler(mConfigInteraction.getArchitectureProvider());

        mCpuComInteraction = new CpuComInteraction(
                mEsmAdapter.getCpuComManager(), mTbmNotificationHandler.getCpuReceivers());
        mCpuNotificationSender = new CpuNotificationSender(
                mConfigInteraction.getArchitectureProvider().getArchitecture(),
                mConfigInteraction.getTbmConfigurationProvider().getACallButtonConfig(),
                mCpuComInteraction.getCpuComSender());
        mVpsNotification.subscribeAppStart(mCpuComInteraction);
        mVpsNotification.subscribeAppStop(mCpuComInteraction);
        mVpsNotification.subscribeAppResume(mCpuComInteraction);
        mVpsNotification.subscribeAppRestart(mCpuComInteraction);

        mTimerController = createTimerControllerInstance();

        mTbmNotificationHandler.subscribeLteStatus(mSubscriptions.getSignalStatusSubscription());
        mTbmNotificationHandler.subscribeSignalStrength(
                mSubscriptions.getSignalStatusSubscription());
        mTbmNotificationHandler.subscribeWiFiFail(mSubscriptions.getErrorStatusSubscription());
        mTbmNotificationHandler.subscribeBubFail(mSubscriptions.getErrorStatusSubscription());
        mTbmNotificationHandler.subscribeGpsFail(mSubscriptions.getErrorStatusSubscription());
        mTbmNotificationHandler.subscribeSosFail(mSubscriptions.getErrorStatusSubscription());
        mTbmNotificationHandler.subscribeSystemFail(mSubscriptions.getErrorStatusSubscription());
        mTbmNotificationHandler.subscribeSosCallState(mSubscriptions.getSosCallStateSubscription());

        mCallStateSubscriptionControl =
                new CallStateSubscriptionControl(mSubscriptions.getCallStateControl());
        mTbmNotificationHandler.subscribeCallState(mCallStateSubscriptionControl);

        mProvisioningSubscriptionControl =
                new ProvisioningSubscriptionControl(mSubscriptions.getProvisioningControl());
        mTbmNotificationHandler.subscribeProvisioning(mProvisioningSubscriptionControl);

        mCallProvisioningStatusTimerStartHandler =
                new CallProvisioningStatusTimerStartHandler(mTimerController);
        mTbmNotificationHandler.subscribeProvisioning(mCallProvisioningStatusTimerStartHandler);

        mECallStateDialingTimerStartHandler =
                new ECallStateDialingTimerStartHandler(mTimerController);
        mTbmNotificationHandler.subscribeCallState(mECallStateDialingTimerStartHandler);

        mECallStateTimerStopHandler = new ECallStateTimerStopHandler(mTimerController);
        mTbmNotificationHandler.subscribeCallState(mECallStateTimerStopHandler);

        mCpuComInteraction.getCpuComSender()
                .sendCommand(WiFiSsidGettingRequest.getWiFiSSIDGetCommand());

        mIpcManagerAdapter = new IpcManagerAdapter();

        mWiFiCommandSender = createWiFiCommandSender();

        boolean isWiFiEnabled = mConfigInteraction
                .getTbmConfigurationProvider()
                .getUsbConnectionPresent();
        if (isWiFiEnabled) {
            mTbmNotificationHandler.subscribeWifiSsid(
                    mSubscriptions.getWiFiStateSubscription());
            mTbmNotificationHandler.subscribeWiFiDeviceListChange(
                    mSubscriptions.getWiFiConnectedDeviceListSubscription());
            mTbmNotificationHandler.subscribeWifiStatus(
                    mSubscriptions.getWiFiStateSubscription());
        }

        mWifiControlFactory = new WifiControlFactory(
                mConfigInteraction.getTbmConfigurationProvider().getUsbConnectionPresent(),
                mCpuComInteraction.getCpuComSender(),
                mWiFiCommandSender,
                mConfigInteraction.getArchitectureProvider().getArchitecture());
        mTbmNotificationHandler.subscribeWifiSsid(
                mWifiControlFactory.createWiFiSsidChangeListener());
        mTbmNotificationHandler.subscribeWifiStatus(
                mWifiControlFactory.createWiFiStatusProcessorListener());

        mTelephonyManager = (TelephonyManager) mContext.getSystemService(TELEPHONY_SERVICE);
        ConnectivityManager connectivityManager =
                (ConnectivityManager) mContext.getSystemService(CONNECTIVITY_SERVICE);
        INetworkBindingProcessor networkBindingProcessor =
                new TbmNetworkBindingProcessor(connectivityManager);

        IWiFiPasswordChangeListener wiFiPasswordChangeListener = isWiFiEnabled
                ? mSubscriptions.getWiFiStateSubscription()
                : new WiFiPasswordChangeDisabledListener();
        mWiFiPasswordHandling = new WiFiPasswordHandling(
                wiFiPasswordChangeListener,
                mConfigInteraction.getTbmConfigurationProvider().getUsbConnectionPresent(),
                mConfigInteraction.getArchitectureProvider().getArchitecture(),
                networkBindingProcessor);

        mPhoneIconSwitcher = new PhoneIconSwitcher(mContext,
                mConfigInteraction.getECallButtonVariantProvider().getECallButtonVariant());
        MenuBarSupport.init(this);
        MenuBarSupport.getInstance(mPhoneIconSwitcher);
        ApplicationSupport.init(this);
        ApplicationSupport.getInstance(mPhoneIconSwitcher);

        mACallEnableControl =
                new ACallEnableControl(mConfigInteraction.getTbmConfigurationProvider());
        mCallHandlerFactory = new CallHandlerFactory(mConfigInteraction.getArchitectureProvider(),
                mIpcManagerAdapter, mCpuNotificationSender.getCallRequestSender());
        ICallFinalizer callFinalizer = createCallFinalizer();
        mACallHandler = createAssistCallHandler();
        mECallHandler = createECallHandler();
        mIVACallHandler = createIVACallHandler();
        mNoCallHandler = new NoCallHandler(callFinalizer);

        initWiFiStateResuming();
        mTbmService = new TbmServiceAdapter(
                mSubscriptions,
                mACallHandler,
                mECallHandler,
                mWifiControlFactory.createWiFiSsidControl(),
                mWiFiPasswordHandling.getWiFiPasswordHandler(),
                mWifiControlFactory.createWiFiStatusHandler(),
                mIVACallHandler);
        mTbmServiceDecorator.setTbmService(mTbmService);

        FssConnector fssConnector = new FssConnector(mContext);
        mFssAdapter = new FssAdapter(fssConnector);

        PersonalAccountListener personalAccountListener =
                new PersonalAccountListener(mWiFiPasswordHandling.getWiFiPasswordHandler());
        mPersonalAccountListenerServiceConnector =
                new PersonalAccountListenerServiceConnector(mContext, personalAccountListener);

        mExtInputKeyInterceptorBuilder = new ExtInputKeyInterceptorBuilder(
                mEsmAdapter.getExternalInputKeyManager(),
                mFssAdapter,
                mConfigInteraction.getVehicleModelProvider().getVehicleModel());
        mTbmNotificationHandler.subscribeCallState(
                mExtInputKeyInterceptorBuilder.getCallStateProcessorListener());
        mTbmNotificationHandler.subscribeCallState(mACallHandler);
        mTbmNotificationHandler.subscribeCallState(mECallHandler);
        mTbmNotificationHandler.subscribeCallState(mIVACallHandler);
        mTbmNotificationHandler.subscribeCallState(mPhoneIconSwitcher);

        mTbmExtNetworkManagerUnitCreator = new TbmExtNetworkManagerUnitCreator(
                mEsmAdapter.getExtNetworkManager(), mVpsNotification, mTbmNotificationHandler,
                mConfigInteraction.getArchitectureProvider().getArchitecture(),
                networkBindingProcessor);

        mAudioModeManagerAdapter = new AudioModeManagerAdapter(
                mEsmAdapter.getAudioModeManager(),
                mEsmAdapter.getAudioMicManager(),
                mEsmAdapter.getAudioSignalProcessingService(),
                mConfigInteraction.getArchitectureProvider().getArchitecture(),
                getMarketAreaProvider().getMarketArea());

        mAudioModeManagerControllerFactory = createAudioModeManagerFactory();
        mAudioModeManagerController = mAudioModeManagerControllerFactory.create();

        mSubscriptions.subscribeAmmNotificator(mAudioModeManagerController);
        mTbmNotificationHandler.subscribeAudioRequest(mAudioModeManagerController);
    }

    private IMarketAreaProvider getMarketAreaProvider() {
        return mFssAdapter;
    }

    private TimerController createTimerControllerInstance() {
        // TimerProperties provisioningTrueTimer = new TimerProperties(10, TimeUnit.SECONDS);
        TimerProperties provisioningTrueTimer = null;
        // TimerProperties callActionStartTimer = new TimerProperties(10, TimeUnit.SECONDS);
        TimerProperties callActionStartTimer = null;
        // TimerProperties callActionCancelTimer = new TimerProperties(10, TimeUnit.SECONDS);
        TimerProperties callActionCancelTimer = null;
        // TimerProperties callActionDialingTimer = new TimerProperties(3, TimeUnit.MINUTES);
        TimerProperties callActionDialingTimer = null;
        // TimerProperties callActionTerminateTimer = new TimerProperties(10, TimeUnit.SECONDS);
        TimerProperties callActionTerminateTimer = null;
        // TimerProperties callActionMakeTimer = new TimerProperties(10, TimeUnit.SECONDS);
        TimerProperties callActionMakeTimer = null;

        final int THREAD_POOL_SIZE = 5;

        return new TimerController(
                new ScheduledThreadPoolExecutor(THREAD_POOL_SIZE),
                new SendSnaAction(mTbmNotificationHandler.getCallStateProcessor()),
                provisioningTrueTimer, callActionStartTimer, callActionCancelTimer,
                callActionDialingTimer, callActionTerminateTimer, callActionMakeTimer);
    }

    private synchronized void init(Intent intent) {
        if (!tryBindToEsm(intent)) {
            new Thread(() -> initService(intent)).start();
        }
    }

    public void initEsmAdapter(IBinder binder) {
        ExtSrvManager.setBinder(binder);
        if (mEsmAdapter == null) {
            mEsmAdapter = new EsmAdapter(ExtSrvManager.getInstance());
        }
    }

    private void bindToAppServices() {
        if (!mBoundToIsm.get()) {
            if (!bindToIsm()) {
                MLog.w(TBM_FUNCTION_ID, TBMS_FAILED_TO_BIND_ISM);
            }
        }

        if (!mBoundToIpc.get()) {
            if (!bindToIpc()) {
                MLog.w(TBM_FUNCTION_ID, TBMS_FAILED_TO_BIND_IPC);
            }
        }
    }

    private boolean tryBindToEsm(Intent intent) {
        boolean result = false;
        if (!mBoundToEsm.get()) {
            if ((intent != null) && (intent.getExtras() != null)) {
                IBinder esmBinder = intent.getExtras().getBinder(ESM_SERVICE);
                if (esmBinder != null) {
                    MLog.i(TBM_FUNCTION_ID, TBMS_CONN_TO_ESM, "ESM binder is " + esmBinder);
                    initEsmAdapter(esmBinder);
                    mBoundToEsm.set(true);
                    result = true;
                    subscribeVps();
                }
            }
        } else {
            result = true;
        }
        return result;
    }

    private boolean bindToEsm(Intent intent) {
        if (mBoundToEsm.get()) {
            MLog.i(TBM_FUNCTION_ID, TBMS_CONN_TO_ESM, "ESM is already bound.");
            return true;
        }

        if (tryBindToEsm(intent)) { return true; }

        final ComponentName componentName = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        final Intent newIntent = new Intent();
        newIntent.setComponent(componentName);

        final boolean bound = bindService(
                newIntent, mEsmServiceConnection, Context.BIND_AUTO_CREATE);
        if (!bound) {
            MLog.w(TBM_FUNCTION_ID, TBMS_ESM_BINDING_ERROR);
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMS_CONN_TO_ESM, "ESM is successfully bound");
        }

        return bound;
    }

    private final ServiceConnection mEsmServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            MLog.i(TBM_FUNCTION_ID, TBMS_CONN_TO_ESM, "onServiceConnected(): ESM binder is "
                   + (iBinder != null ? iBinder.toString() : "null"));

            if (iBinder == null) {
                MLog.e(TBM_FUNCTION_ID, TBMS_ESM_BINDER_NULL);
                return;
            }

            initEsmAdapter(iBinder);
            mBoundToEsm.set(true);
            MLog.i(TBM_FUNCTION_ID, TBMS_CONN_TO_ESM, "successfully bound via ServiceConnection.");
            subscribeVps();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            MLog.i(TBM_FUNCTION_ID, TBMS_ESM_DISCONNECT);
            mBoundToEsm.set(false);
        }
    };

    private boolean bindToIsm() {
        boolean isOk = false;
        ComponentName componentName = new ComponentName(ISM_PACKAGE, ISM_SERVICE);
        Intent ismIntent = new Intent();
        ismIntent.setComponent(componentName);
        boolean result = bindService(ismIntent, mIsmServiceConnection, BIND_AUTO_CREATE);
        if (result) {
            MLog.i(TBM_FUNCTION_ID, TBMS_ISM_BIND_SUCCESS);
            isOk = true;
        } else {
            MLog.w(TBM_FUNCTION_ID, TBMS_ISM_BIND_FAIL);
        }
        return isOk;
    }

    private final ServiceConnection mIsmServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            MLog.i(TBM_FUNCTION_ID, TBMS_CONN_TO_ISM);

            if (iBinder == null) {
                MLog.i(TBM_FUNCTION_ID, TBMS_ISM_BINDER_NULL);
                return;
            }

            mUserStatus = new UserStatus();
            mIsmInteraction = new IsmInteraction(
                    mTbmNotificationHandler,
                    Arrays.asList(mACallEnableControl, mAudioModeManagerController),
                    Arrays.asList(
                            mCallStateSubscriptionControl,
                            mProvisioningSubscriptionControl,
                            mAudioModeManagerController),
                    Collections.singletonList(mAudioModeManagerController),
                    iBinder,
                    mUserStatus,
                    mConfigInteraction.getArchitectureProvider().getArchitecture(),
                    mNoCallHandler);
            mVpsNotification.subscribeAppStart(mIsmInteraction);
            mVpsNotification.subscribeAppRestart(mIsmInteraction);
            mVpsNotification.subscribeAppResume(mIsmInteraction);
            mBoundToIsm.set(true);
            initPopup(mIsmInteraction.getIsmAdapter());
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            MLog.i(TBM_FUNCTION_ID, TBMS_ISM_DISCONNECT);
            mBoundToIsm.set(false);
            if (mTelephonyManager != null) {
                if (mLegislativeECallPopupHandler != null) {
                    mTelephonyManager.listen(
                            mLegislativeECallPopupHandler, PhoneStateListener.LISTEN_NONE);
                }
            } else {
                MLog.w(TBM_FUNCTION_ID, TBMS_TELEPHONY_MGR_IS_NULL);
            }
        }

        @Override
        public void onBindingDied(ComponentName name) {
            MLog.i(TBM_FUNCTION_ID, TBMS_ISM_BINDING_DIED);
            unbindService(mIsmServiceConnection);
            mBoundToIsm.set(false);
            bindToIsm();
        }
    };

    private boolean bindToIpc() {
        boolean isBindingSuccessful = false;
        ComponentName componentName = new ComponentName(
                IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                IpcManagerConstants.ServiceInfo.CLASS_NAME);
        Intent ipcIntent = new Intent();
        ipcIntent.setComponent(componentName);
        final boolean result = bindService(ipcIntent, mIpcServiceConnection, BIND_AUTO_CREATE);
        if (result) {
            MLog.i(TBM_FUNCTION_ID, TBMS_IPC_BIND_SUCCESS);
            isBindingSuccessful = true;
        } else {
            MLog.w(TBM_FUNCTION_ID, TBMS_IPC_BIND_FAIL);
        }
        return isBindingSuccessful;
    }

    private final ServiceConnection mIpcServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            MLog.i(TBM_FUNCTION_ID, TBMS_CONN_TO_IPC);

            if (iBinder == null) {
                MLog.i(TBM_FUNCTION_ID, TBMS_IPC_BINDER_NULL);
                return;
            }

            mIpcManagerAdapter.setIpcManager(Iipcmanagerserviceinterface.Stub.asInterface(iBinder));
            mBoundToIpc.set(true);
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            MLog.i(TBM_FUNCTION_ID, TBMS_IPC_DISCONNECT);
            mBoundToIpc.set(false);
        }

        @Override
        public void onBindingDied(ComponentName name) {
            MLog.i(TBM_FUNCTION_ID, TBMS_IPC_BINDING_DIED);
            unbindService(mIpcServiceConnection);
            mBoundToIpc.set(false);
            bindToIpc();
        }
    };

    private void initPopup(IsmAdapter ismAdapter) {
        mBacklightController = new BacklightController(ismAdapter);
        Configuration configuration = mContext.getResources().getConfiguration();
        mPopupDataStorage = new PopupDataBuilder(mContext,
                EDisplayType.fromSystemConfig(configuration),
                mConfigInteraction.getECallButtonVariantProvider().getECallButtonVariant(),
                getMarketAreaProvider().getMarketArea());

        mPopupContainer = new PopupContainer(mBacklightController, mEsmAdapter.getPopupManager());

        mTbmPopupManager = new TbmPopupManager(mBacklightController, mEsmAdapter.getPopupManager(),
                mUserStatus, mPopupDataStorage, mPopupContainer, new SequenceNumberGenerator(0),
                mContext);
        ISystemStateListener systemStateHandler = mTbmPopupManager.getSystemStateListener();
        ismAdapter.subscribeSystemState(systemStateHandler);

        DisabledIconClickHandler disabledIconClickHandler
                = new DisabledIconClickHandler(mTbmPopupManager);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(TbmPopupConstants.ICON_DISABLED_BROADCAST_ACTION);
        this.registerReceiver(disabledIconClickHandler, intentFilter);

        if (mTelephonyManager != null) {
            int currentHfpState = mTelephonyManager.getCallState();
            mLegislativeECallPopupHandler =
                    new LegislativeECallPopupHandler(currentHfpState, mTbmPopupManager);
            mTelephonyManager.listen(
                    mLegislativeECallPopupHandler, PhoneStateListener.LISTEN_CALL_STATE);
            mTbmNotificationHandler.subscribeCallState(mLegislativeECallPopupHandler);
            mTbmNotificationHandler.subscribeSosCallState(mLegislativeECallPopupHandler);
        } else {
            MLog.w(TBM_FUNCTION_ID, TBMS_TELEPHONY_MGR_IS_NULL);
        }

        PopupNotificator popupNotificator = new PopupNotificator(
                mTbmPopupManager, mConfigInteraction.getArchitectureProvider().getArchitecture());
        IMarketAreaProvider marketAreaProvider = getMarketAreaProvider();
        CallStatePopupProcessor callStatePopupProcessor = new CallStatePopupProcessor(
                mTbmPopupManager, marketAreaProvider.getMarketArea());

        mTbmNotificationHandler.subscribeBubFail(popupNotificator);
        mTbmNotificationHandler.subscribeSosFail(popupNotificator);
        mTbmNotificationHandler.subscribeSystemFail(popupNotificator);
        mTbmNotificationHandler.subscribeWiFiFail(popupNotificator);
        mTbmNotificationHandler.subscribeGpsFail(popupNotificator);
        mVpsNotification.subscribeAppStop(popupNotificator);

        mTbmNotificationHandler.subscribeCallState(callStatePopupProcessor);
        mTbmNotificationHandler.subscribeProvisioning(callStatePopupProcessor);
        mTbmNotificationHandler.subscribeSosFail(callStatePopupProcessor);
    }

    private ICallFinalizer createCallFinalizer() {
        EArchitectureType architectureType =
                mConfigInteraction.getArchitectureProvider().getArchitecture();
        ICallFinalizer callFinalizer = null;
        switch (architectureType) {
            case ATL_MI:
            case PNET:
                callFinalizer = new CallFinalizer(mCpuNotificationSender.getCallRequestSender());
                break;
            case ATL_HI:
                callFinalizer = new AtlHiCallFinalizer(mIpcManagerAdapter);
                break;
            default:
                break;
        }
        return callFinalizer;
    }

    private AssistCallHandler createAssistCallHandler() {
        IAssistCallHandlerFactory aCallFactory = mCallHandlerFactory.getAssistCallHandlerFactory();

        IAssistCallMaker assistCallMaker = aCallFactory.createCallMaker();
        IAssistCallStarter assistCallStarter = aCallFactory.createCallStarter();
        IAssistCallCanceller assistCallCanceller = aCallFactory.createCallCanceller();
        IAssistCallTerminator assistCallTerminator = aCallFactory.createCallTerminator();

        return new AssistCallHandler(assistCallMaker, assistCallStarter, assistCallCanceller,
                assistCallTerminator, mACallEnableControl,
                mConfigInteraction.getArchitectureProvider().getArchitecture());
    }

    private ECallHandler createECallHandler() {
        IECallMaker eCallMaker = mCallHandlerFactory.getECallHandlerFactory().createCallMaker();
        IECallCanceller eCallCanceller = mCallHandlerFactory.getECallHandlerFactory().createCallCanceller();
        IECallTerminator eCallTerminator = mCallHandlerFactory.getECallHandlerFactory().createCallTerminator();

        return new ECallHandler(eCallMaker, eCallCanceller,
                eCallTerminator, mTimerController,
                mConfigInteraction.getTbmConfigurationProvider().isTBMPresent(),
                mPhoneIconSwitcher);
    }

    private IWiFiCommandSender createWiFiCommandSender() {
        return WiFiCommandSenderFactory
                .createWifiCommandSender(mCpuComInteraction.getCpuComSender(),
                        mIpcManagerAdapter,
                        mConfigInteraction.getArchitectureProvider().getArchitecture());
    }

    private IVACallHandler createIVACallHandler() {
        IIVACallHandlerFactory ivaCallHandlerFactory = mCallHandlerFactory.getIVACallHandlerFactory();
        IIVACallMaker ivaCallMaker = ivaCallHandlerFactory.createCallMaker();
        IIVACallStarter ivaCallStarter = ivaCallHandlerFactory.createCallStarter();
        IIVACallCanceler ivaCallCanceler = ivaCallHandlerFactory.createCallCanceller();
        IIVACallTerminator ivaCallTerminator = ivaCallHandlerFactory.createCallTerminator();

        return new IVACallHandler(ivaCallMaker, ivaCallStarter, ivaCallCanceler, ivaCallTerminator);
    }

    private void registerFwRestartIntentFilter(boolean defaultAdapter) {
        if (defaultAdapter) {
            mFwServiceRestartBroadcastReceiver = new FwServiceRestartBroadcastReceiver(
                    Collections.singletonList(mEsmAdapter));
        } else {
            mFwServiceRestartBroadcastReceiver = new FwServiceRestartBroadcastReceiver(
                    Arrays.asList(mEsmAdapter, mExtInputKeyInterceptorBuilder,
                            mTbmExtNetworkManagerUnitCreator.getFwServiceRestartReceiver(),
                            mAudioModeManagerAdapter, mCpuComInteraction));
        }
        IntentFilter intentFilter = new IntentFilter(ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwServiceRestartBroadcastReceiver, intentFilter);
    }

    private void registerEsmRestartIntentFilter() {
        IntentFilter intentFilter = new IntentFilter(ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmAdapter, intentFilter, ACCESS_MELCO_SERVICES, null);
    }

    private AudioModeManagerControllerFactory createAudioModeManagerFactory() {
        return new AudioModeManagerControllerFactory(mAudioModeManagerAdapter,
                mConfigInteraction.getTbmConfigurationProvider());
    }

    private void initWiFiStateResuming() {
        if (mConfigInteraction.getArchitectureProvider().getArchitecture() == PNET) {
            PNetResumeWiFiStateController resumeWiFiController = new PNetResumeWiFiStateController(
                    mWifiControlFactory.createWiFiStatusHandler());
            mVpsNotification.subscribeAppRestart(resumeWiFiController);
            mVpsNotification.subscribeAppResume(resumeWiFiController);
        }
    }
}
