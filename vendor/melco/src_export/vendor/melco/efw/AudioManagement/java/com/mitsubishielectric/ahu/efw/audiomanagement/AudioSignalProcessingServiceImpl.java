/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_SIGNAL_PROCESSING_SERVICE;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.media.AudioManager;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemClock;
import android.support.annotation.IntRange;
import android.support.annotation.VisibleForTesting;

import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.CanMuteChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InCallMuteHwKeyPressNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Implements Audio Management (signal processing)
 * Android PF Design 6.3.3 Audio signal processing
 * Functions:
 * - Setting volume/Getting volume
 * - Setting mute of Microphone
 * - Starting up/Stopping the audio signal processing
 * - Setting the mode of HF
 * - Setting/Getting the data of configuration
 * - Setting the debug data
 */
public final class AudioSignalProcessingServiceImpl extends Service {

    private DLog mDLog;

    private AtomicBoolean mReverseMuteOn = new AtomicBoolean(false);

    private static final long  WAIT_MIC_PERIOD_MS = 1000;

    /**
     * Instance of Android AudioManager
     */
    private AudioManager mAudioManager;

    private final RemoteCallbackList<IAudioSignalProcessingMicMuteChangedCallback>
            mMicMuteChangedCallbacks = new RemoteCallbackList<>();

    /**
     * Instance of Android VehicleConfigManager
     */
    private VehicleConfigManager mVehicleConfigManager;

    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START =
            "AUDIO_SIGNAL_PROCESSING_START";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START_TRUE =
            "AUDIO_SIGNAL_PROCESSING_START=true";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_ENABLE =
            "AUDIO_SIGNAL_PROCESSING_ENABLE";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CONF =
            "AUDIO_SIGNAL_PROCESSING_CONF";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_GAIN =
            "AUDIO_SIGNAL_PROCESSING_MIC_GAIN";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE =
            "AUDIO_SIGNAL_PROCESSING_MIC_MUTE";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_RATE =
            "AUDIO_SIGNAL_PROCESSING_RATE";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_USE_CASE =
            "AUDIO_SIGNAL_PROCESSING_USE_CASE";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CREATE_SCD_CACHE =
            "AUDIO_SIGNAL_PROCESSING_CREATE_SCD_CACHE";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE =
            "AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE";
    private static final String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE =
            "AUDIO_SIGNAL_PROCESSING_STARTED_MODE";

    private static final String VEHICLE_MODEL_CONFIG_KEY = "VEHICLE_MODEL";
    private static final String DRIVER_SIDE_CONFIG_KEY = "PROXI_DRIVER_SIDE";

    private static final String STRING_TRUE = "=true";
    private static final String STRING_FALSE = "=false";
    private static final String AUDIO_SYSTEM_TYPE_CONFIG_KEY = "PROXI_AUDIO_SYSTEM_TYPE";
    private static final byte PROXI_AUDIO_SYSTEM_TYPE_BASE = 0x00;
    private static final byte PROXI_AUDIO_SYSTEM_TYPE_FIAT_BOOSTER = 0x01;
    private static final byte PROXI_AUDIO_SYSTEM_TYPE_PREMIUM_CAN = 0x02;
    private static final byte PROXI_AUDIO_SYSTEM_TYPE_BEATS = 0x03;

    private static final String CAN_ARCHI_CONFIG_KEY = "CAN_ARCHI";
    private static final byte CAN_ARCHI_ATLHI = (byte) 0x02;
    private static final byte CAN_ARCHI_PNET = (byte) 0x03;

    private static final String ME_VEHICLE_LINE_CONFIGURATION_KEY = "ME_VEHICLE_LINE_CONFIGURATION";
    private static final byte HDCC25_ME_VEHICLE_LINE_CONFIG = (byte) 0x82;

    private static final String PNET_PROXI_CABIN_EQUALIZATION_CURVE_NUMBER =
            "PNET_PROXI_CABIN_EQUALIZATION_CURVE_NUMBER";
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_RU = 0x33;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_STANDARD_CAB_BASE = 0x51;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_QUAD_CAB_BASE = 0x52;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_BASE = 0x54;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_MEGA_CAB_BASE = 0x55;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_STD_CAB_PREMIUM_1 = 0x56;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_QUAD_CAB_PREMIUM_2 = 0x57;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_PREMIUM_2 = 0x58;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_MEGA_CAB_PREMIUM_2 = 0x59;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_PREMIUM_3 = 0x5B;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_MEGA_CAB_PREMIUM_3 = 0x5C;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_QUAD_CAB_BASE_ANC = 0x5D;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_BASE_ANC  = 0x5E;
    private static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_MEGA_CAB_BASE_ANC  = 0x5F;

    /**
     * Audio Signal Processing is stopped
     */
    @VisibleForTesting
    static final String KEY_MUTE_STATE_NONE = "NONE";
    /**
     * Mic mute state changed to ON state
     */
    @VisibleForTesting
    static final String KEY_MUTE_STATE_ON = "ON";
    /**
     * Mic mute state changed to OFF state
     */
    @VisibleForTesting
    static final String KEY_MUTE_STATE_OFF = "OFF";
    /**
     * Mic mute state should be toggled on the app side
     */
    @VisibleForTesting
    static final String KEY_MUTE_STATE_TOGGLE = "TOGGLE";

    /**
     * This BroadcastReceiver is used for receive message from Extended Service Manager
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3001);
            if (intent != null && intent.getExtras() != null
                    && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                registerToExtendedServiceManager(intent.getExtras().getBinder(Const.ESM_SERVICE));
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3038);
            }
        }
    };

    /**
     * This BroadcastReceiver is used for receive message about reboot of FW service
     */
    private final BroadcastReceiver mFwServiceRebootBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getExtras() != null &&
                    intent.getExtras().getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null) {
                IBinder binder = intent.getExtras().getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                VehicleConfigManager.setReaderBinder(binder);
                mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3039);
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3040);
            }
        }
    };

    /**
     * Classes with private fields should have a constructor
     */
    public AudioSignalProcessingServiceImpl() {
        mDLog = DLog.getInstanceForSigProcSrv();
    }

    /**
     * OnCreate implementation
     * Initialization of logdog instance {@link DLog}
     * Creates intentFilter for Extended Service Manager Broadcast Receiver
     * Registers Extended Service Manager Broadcast Receiver
     * {@link AudioSignalProcessingServiceImpl#mExtSrvMgnBroadcastReceiver}
     * And initializes {@link AudioManager}
     */
    @Override
    public void onCreate() {
        mDLog.logOnCreate(AudioSignalProcessingServiceImpl.class.getSimpleName());

        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter,
                Const.ACCESS_MELCO_SERVICES, null);

        intentFilter = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwServiceRebootBroadcastReceiver, intentFilter,
                Const.ACCESS_MELCO_SERVICES, null);

        mAudioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
    }

    /**
     * onDestroy implementation
     * Destroys service, terminates logdog {@link AudioSignalProcessingServiceImpl#mDLog}
     */
    @Override
    public void onDestroy() {
        mDLog.logOnDestroy(AudioSignalProcessingServiceImpl.class.getSimpleName());
        mDLog.terminate();
    }

    /**
     * OnStartCommand implementation
     * Starts logdog {@link DLog#logOnStartCommand(java.lang.String)}
     * Registers to Extended Service manager
     * {@link AudioSignalProcessingServiceImpl#registerToExtendedServiceManager(IBinder)}
     * Connects and subscribes to Vehicle Power Service
     * {@link AudioSignalProcessingServiceImpl#connectToVehiclePowerService()}
     *
     * @param intent  Extended Service Manager intent
     * @param flags   Additional data about this start request.
     * @param startId A unique integer representing this specific request to start.
     * @return {@link Service#START_REDELIVER_INTENT}
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mDLog.logOnStartCommand(AudioSignalProcessingServiceImpl.class.getSimpleName());
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            // Add our IBinder instance to Extended Service Manager
            registerToExtendedServiceManager(intent.getExtras().getBinder(Const.ESM_SERVICE));
            connectToVehiclePowerService();
            connectToCpuComService();
            if (connectToVehicleConfigService()) {
                selectScdParametersAccordingToCarModel();
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3041);
            }
        } else {
            mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3034);

            ServiceConnection connection = new ServiceConnection() {
                public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                    registerToExtendedServiceManager(esmBinder);
                    connectToVehiclePowerService();
                    connectToCpuComService();
                    if (connectToVehicleConfigService()) {
                        selectScdParametersAccordingToCarModel();
                    } else {
                        mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3041);
                    }
                }

                public void onServiceDisconnected(ComponentName name) {
                }
            };
            Intent esmIntent = new Intent();
            esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            bindService(esmIntent, connection, BIND_AUTO_CREATE);
        }
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Connect to VehicleConfigManager and get Car model, pass name of model to AudioHAL
     */
    private void selectScdParametersAccordingToCarModel() {

        boolean isUseDefault = false;
        String subFolder = "";
        VCByte meVehicleLineConfig = new VCByte();
        VCString vehicleModelVcString = new VCString();

        int status = mVehicleConfigManager.getByte(ME_VEHICLE_LINE_CONFIGURATION_KEY,
                meVehicleLineConfig);

        // In case of HDCC25, we need to use ME_VEHICLE_LINE_CONFIGURATION
        // instead of VEHICLE_MODEL
        if (status == Error.ERR_SUCCESS
                && meVehicleLineConfig.value == HDCC25_ME_VEHICLE_LINE_CONFIG) {
            vehicleModelVcString.value = "HDCC";
        } else {
            if (status == Error.ERR_FAILED)
                mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3061, status);

            status = mVehicleConfigManager.getString(VEHICLE_MODEL_CONFIG_KEY,
                    vehicleModelVcString);
        }

        if (status == Error.ERR_SUCCESS) {
            VCByte CANarch = new VCByte();
            status = mVehicleConfigManager.getByte(CAN_ARCHI_CONFIG_KEY, CANarch);

            if (status == Error.ERR_SUCCESS) {
                if (CANarch.value == CAN_ARCHI_PNET) {
                    VCByte cabinEqualizationPNetVcByte = new VCByte();
                    status = mVehicleConfigManager.getByte(
                            PNET_PROXI_CABIN_EQUALIZATION_CURVE_NUMBER,
                            cabinEqualizationPNetVcByte);

                    if (status == Error.ERR_SUCCESS) {
                        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3050,
                                (int) cabinEqualizationPNetVcByte.value);
                        switch (cabinEqualizationPNetVcByte.value) {
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_RU:
                                subFolder = "";
                                break;
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_STANDARD_CAB_BASE:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_QUAD_CAB_BASE:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_BASE:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_QUAD_CAB_BASE_ANC:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_BASE_ANC:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_MEGA_CAB_BASE_ANC:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_MEGA_CAB_BASE:
                                subFolder = "/0";
                                break;
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_STD_CAB_PREMIUM_1:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_QUAD_CAB_PREMIUM_2:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_PREMIUM_2:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_MEGA_CAB_PREMIUM_2:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_PREMIUM_3:
                            case PNET_PROXI_CABIN_EQUALIZATION_CURVE_MEGA_CAB_PREMIUM_3:
                                subFolder = "/1";
                                break;
                            default:
                                mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3051);
                                isUseDefault = true;
                        }
                    } else {
                        mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3052, status);
                        isUseDefault = true;
                    }

                } else if (CANarch.value == CAN_ARCHI_ATLHI) {
                    VCByte audioSystemTypeVcByte = new VCByte();
                    status = mVehicleConfigManager.getByte(AUDIO_SYSTEM_TYPE_CONFIG_KEY,
                            audioSystemTypeVcByte);

                    if (status == Error.ERR_SUCCESS) {
                        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305E,
                                (int) audioSystemTypeVcByte.value);

                        switch (audioSystemTypeVcByte.value) {
                            case PROXI_AUDIO_SYSTEM_TYPE_BASE:
                                subFolder = "/0";
                                break;
                            case PROXI_AUDIO_SYSTEM_TYPE_FIAT_BOOSTER:
                            case PROXI_AUDIO_SYSTEM_TYPE_PREMIUM_CAN:
                            case PROXI_AUDIO_SYSTEM_TYPE_BEATS:
                                subFolder = "/1";
                                break;
                            default:
                                mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305F);
                                isUseDefault = true;
                        }
                    } else {
                        mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3060, status);
                        isUseDefault = true;
                    }

                } else {
                    isUseDefault = true;
                }
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3053, status, CANarch.value);
                isUseDefault = true;
            }
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3037, status);
            isUseDefault = true;
        }

        if (isUseDefault) {
            // Default value: DT internal amp
            vehicleModelVcString.value = "DT";
            subFolder = "/0";
        }

        subFolder = vehicleModelVcString.value.replace("DJ/D2", "HDCC") + subFolder;

        if (mAudioManager != null) {
            mAudioManager.setParameters(
                    AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CREATE_SCD_CACHE +
                            "=" + subFolder);
            mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3054, subFolder);
        } else {
            mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3035);
        }
    }

    /**
     * Connect to VehicleConfigService
     * Set binder for Reader VehicleConfigManager
     */
    private boolean connectToVehicleConfigService() {
        IBinder vehicleConfigBinder =
                ExtSrvManager.getInstance().getService(Const.VEHICLE_CONFIG_READER_SERVICE);

        if (vehicleConfigBinder == null) {
            mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3036);
            return false;
        }
        VehicleConfigManager.setReaderBinder(vehicleConfigBinder);
        mVehicleConfigManager = VehicleConfigManager.getInstance();
        return true;
    }


    /**
     * Connect to VehiclePowerService
     * Subscribes to message from this service
     *
     * @see AudioSignalProcessingServiceImpl#mVehiclePowerServiceListener
     */
    private void connectToVehiclePowerService() {
        mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3011);
        IBinder vehiclePowerService = ExtSrvManager.getInstance().getService(
                Const.VEHICLE_POWER_SERVICE);
        if (vehiclePowerService == null) {
            mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3012);
            return;
        }

        VehiclePowerServiceManager.setBinder(vehiclePowerService);

        try {
            VehiclePowerServiceManager.getInstance().subscribeFWService(
                    mVehiclePowerServiceListener,
                    AudioSignalProcessingServiceImpl.class.getCanonicalName());
        } catch (RemoteException e) {
            mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3013, e);
        }
    }

    /**
     * Connect to CpuComService.
     */
    private void connectToCpuComService() {
        mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304A);
        IBinder cpuComService = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        List<CpuCommand> cpuCommands = new ArrayList<>();
        cpuCommands.add(new CanMuteChangeNotification());
        cpuCommands.add(new InCallMuteHwKeyPressNotification());

        if (cpuComService == null) {
            mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304B);
            return;
        }
        CpuComManager.setBinder(cpuComService);

        CpuComManager.getInstance().subscribeListCB(cpuCommands, mCpuComServiceListener);
    }

    /**
     * onBind implementation
     * Disallow bind to Melco Services
     *
     * @param intent The Intent that was used to bind to this service
     * @return null
     */
    @Override
    public IBinder onBind(Intent intent) {
        /* Android PF Design 3.4.1 Disallow bind to Melco Services */
        mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3014);
        return null;
    }

    /**
     * Adds our service to Extended Service Manager
     * {@link AudioSignalProcessingService} bind to Service over ExtSrvManager
     *
     * @param esmBinder Extended Service Manager binder
     */
    private void registerToExtendedServiceManager(IBinder esmBinder) {
        mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3015);
        ExtSrvManager.setBinder(esmBinder);
        ExtSrvManager.getInstance().addService(AUDIO_SIGNAL_PROCESSING_SERVICE, mBinder);
    }

    /**
     * Parse parameters to get bool value from getParameters method return<br>
     * e.g. "AUDIO_SIGNAL_PROCESSING_MIC_MUTE=true"
     *
     * @param parameter getParameters method return value
     * @param key       Key string of parameter e.g. AUDIO_SIGNAL_PROCESSING_MIC_MUTE
     * @return the boolean represented by the parameter value argument
     * @see AudioManager#getParameters(String)
     */
    @VisibleForTesting
    boolean isParameterTrue(final String parameter, final String key) {
        String[] resultArray = parameter.split("=");
        if (resultArray.length == 2 && resultArray[0].equals(key)) {
            return Boolean.parseBoolean(resultArray[1]);
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304F, parameter);
        }
        return false;
    }

    /**
     * Serve HW key pressed V-CPU command from CpuComManager and send
     * toggle mic mute command to audio HAL by using getParameters method<br>
     *
     * If getParameters method returned true value - mic mute status was changed and need to notify
     * all mic mute state listeners
     */
    private void serveMuteKeyNotification() {
        final String result = mAudioManager.getParameters(
                AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE);
        String[] resultArray = result.split("=");
        if (resultArray.length == 2 && resultArray[0].equals(
                AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE)) {
            switch (resultArray[1]) {
                case KEY_MUTE_STATE_OFF:
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3048,
                            AudioSignalProcessingService.MIC_MUTE_STATE_OFF);
                    notifyMicMuteListeners(AudioSignalProcessingService.MIC_MUTE_STATE_OFF);
                    break;
                case KEY_MUTE_STATE_ON:
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3048,
                            AudioSignalProcessingService.MIC_MUTE_STATE_ON);
                    notifyMicMuteListeners(AudioSignalProcessingService.MIC_MUTE_STATE_ON);
                    break;
                case KEY_MUTE_STATE_TOGGLE:
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3048,
                            AudioSignalProcessingService.MIC_MUTE_STATE_TOGGLE);
                    notifyMicMuteListeners(AudioSignalProcessingService.MIC_MUTE_STATE_TOGGLE);
                    break;
                case KEY_MUTE_STATE_NONE:
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3047);
                    break;
                default:
                    mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304E);
                    break;
            }
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304F, result);
        }
    }

    /**
     * Notifies all listeners about mic mute state change
     */
    private void notifyMicMuteListeners(@AudioSignalProcessingService.MicInMuteState int state) {
        synchronized (mMicMuteChangedCallbacks) {
            final int numOfCallbacks = mMicMuteChangedCallbacks.beginBroadcast();
            for (int i = 0; i < numOfCallbacks; i++) {
                try {
                    mMicMuteChangedCallbacks.getBroadcastItem(i).onMicMuteStateChanged(state);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3046, e);
                }
            }
            mMicMuteChangedCallbacks.finishBroadcast();
        }
    }

    /**
     * Receives notifications from vehicle power service.
     * Called on a background thread.
     */
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3017);
                    try {
                        VehiclePowerServiceManager.getInstance().startComplete(
                                AudioSignalProcessingServiceImpl.class.getCanonicalName());
                    } catch (RemoteException e) {
                        mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3020, e);
                    }
                }

                @Override
                public void onAppRestart() {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3018);
                    try {
                        VehiclePowerServiceManager.getInstance().restartCompleteEfw(
                                AudioSignalProcessingServiceImpl.class.getCanonicalName());
                    } catch (RemoteException e) {
                        mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3020, e);
                    }
                }

                @Override
                public void onAppStop() {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3019);
                    try {
                        VehiclePowerServiceManager.getInstance().stopCompleteEfw(
                                AudioSignalProcessingServiceImpl.class.getCanonicalName());
                    } catch (RemoteException e) {
                        mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3020, e);
                    }
                }

                @Override
                public void onAppResume() {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3021);
                    try {
                        VehiclePowerServiceManager.getInstance().resumeCompleteEfw(
                                AudioSignalProcessingServiceImpl.class.getCanonicalName());
                    } catch (RemoteException e) {
                        mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3020, e);
                    }
                }
            };

    /**
     * Receives V-CPU commands from CpuComService.
     * Called on a background thread.
     */
    private final ICpuComServiceListener mCpuComServiceListener =
            new ICpuComServiceListener.Stub() {
                @Override
                public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3049,
                            cpuCommand.cmd,
                            cpuCommand.subCmd, Arrays.toString(cpuCommand.data));
                    if (cpuCommand.cmd != VCpuCommands.CMD_AUDIO) {
                        return;
                    }
                    if (cpuCommand.subCmd
                            == VCpuCommands.SUBCMD_AUDIO_IN_CALL_MUTE_HW_KEY_PRESS_NOTIFICATION) {
                        serveMuteKeyNotification();
                    }
                    if (cpuCommand.subCmd
                            == VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION) {
                        CanMuteChangeNotification notification = new CanMuteChangeNotification(
                                cpuCommand);
                        if (notification.getCanSignalType()
                                == CanMuteChangeNotification.CAN_SIGNAL_TYPE_REVERSE_MUTE) {
                            mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3056,
                                    notification.getMuteStatus());
                            mReverseMuteOn.set(
                                    notification.getMuteStatus()
                                            == CanMuteChangeNotification.MUTE_STATE_ON);
                        }
                    }
                }
            };

    private boolean shouldIgnoreRequestInReverseMute(int useCase) {
        return (useCase == AudioSignalProcessingService.USECASE_MIC_ONLY) && mReverseMuteOn.get();
    }

    private boolean shouldPrepareAudioSignalProcessingForEcall(int useCase) {
        return (useCase == AudioSignalProcessingService.USECASE_ECALL_EAVB ||
                useCase == AudioSignalProcessingService.USECASE_ECALL_USB);
    }

    private int getCurrentUseCaseFromHal() {
        int useCase = -1;
        String mode = mAudioManager.getParameters(
                AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE);
        String[] resultArray = mode.split("=");
        if (resultArray.length == 2 && AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE.equals(
                resultArray[0])) {
            try {
                useCase = Integer.parseInt(resultArray[1]);
            } catch (NumberFormatException e) {
                mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305B, resultArray[1]);
            }
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305A, mode);
        }
        return useCase;
    }

    /**
     * IAudioSignalProcessingService AIDL interface implementation
     * Methods managed AudioSignalProcessing using
     * {@link AudioManager#setParameters(java.lang.String)}
     */
    private final IAudioSignalProcessingService.Stub mBinder =
            new IAudioSignalProcessingService.Stub() {

                /**
                 * Start signal processing
                 * @param useCase - Usecase for audio signal processing
                 * @see AudioSignalProcessingService#USECASE_BLUETOOTH
                 * @see AudioSignalProcessingService#USECASE_CARPLAY
                 * @see AudioSignalProcessingService#USECASE_MIC_ONLY
                 * @param samplingRate - Sample rate for audio signal processing
                 * @see AudioSignalProcessingService#SAMPLING_8000
                 * @see AudioSignalProcessingService#SAMPLING_16000
                 * @see AudioSignalProcessingService#SAMPLING_24000
                 * @see AudioSignalProcessingService#SAMPLING_32000
                 * @see AudioSignalProcessingService#SAMPLING_48000
                 * @param id - Config data for audio signal processing.
                 *           Id list: SSE_AA_VR.scd, SSE_BT_HF_WB.scd, SSE_CP_FT.scd,
                 *           SSE_CP_FT_32k.scd, SSE_CP_FT_48k.scd, SSE_CP_Siri.scd,
                 *           SSE_CP_Tel_NB.scd, SSE_CP_Tel_NB_16k.scd, SSE_CP_Tel_NB_24k.scd,
                 *           SSE_CP_Tel_NB_32k.scd, SSE_CP_Tel_NB_48k.scd, SSE_CP_Tel_WB.scd,
                 *           SSE_CP_Tel_WB_24k.scd, SSE_CP_Tel_WB_32k.scd, SSE_CP_Tel_WB_48k.scd,
                 *           SSE_CP_Tel_SWB.scd, SSE_CP_Tel_SWB_48k.scd, SSE_CP_Tel_FB.scd,
                 *           SSE_NV_VR.scd, SSE_ECALL_16K.scd
                 */
                @Override
                public void start(int useCase, int samplingRate, String id) {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3022);
                    if (!shouldIgnoreRequestInReverseMute(useCase)) {
                        if (shouldPrepareAudioSignalProcessingForEcall(useCase)) {
                            prepareAudioSignalProcessingForEcall(useCase);
                        }
                        mAudioManager.setParameters(
                                String.format(Locale.US, "%s=%d;%s=%d;%s=%s;%s=%s",
                                        AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_RATE, samplingRate,
                                        AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_USE_CASE, useCase,
                                        AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CONF, id,
                                        AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START, "true"));
                    } else {
                        mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3055);
                    }
                }

                /**
                 * Stop signal processing
                 */
                public void stop(int useCase) {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3023, useCase);
                    mAudioManager.setParameters(String.format(Locale.US, "%s=%d;%s=%s",
                            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_USE_CASE, useCase,
                            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START, "false"));
                }

                /**
                 * Enable signal processing
                 */
                public void enable() {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3024);
                    mAudioManager.setParameters(
                            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_ENABLE + STRING_TRUE);
                }

                /**
                 * Disable signal processing (pass-through mode)
                 */
                @Override
                public void disable() {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3025);
                    mAudioManager.setParameters(
                            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_ENABLE + STRING_FALSE);
                }

                public void startAudioSignalProcessingDebugService() {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3027);
                }

                public void stopAudioSignalProcessingDebugService() {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3028);
                }

                /**
                 * Set Mic Mute
                 *
                 * @param muteState Mute state on/off
                 */
                public void setMicMute(boolean muteState) {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3029, muteState);
                    String value = muteState ? STRING_TRUE : STRING_FALSE;
                    String result = mAudioManager.getParameters(
                            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE + value);
                    // audio signal processing is not disabled in audio HAL
                    if (!result.isEmpty()) {
                        final int newState = isParameterTrue(result,
                                AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE)
                                ? AudioSignalProcessingService.MIC_MUTE_STATE_ON
                                : AudioSignalProcessingService.MIC_MUTE_STATE_OFF;
                        notifyMicMuteListeners(newState);
                    }
                }

                /**
                 * Get Mic Mute State
                 *
                 * @return boolean Mic Mute State
                 */
                public boolean getMicMute() {
                    String result = mAudioManager.getParameters(
                            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE);
                    boolean isMute = isParameterTrue(result,
                            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE);
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3030, isMute);
                    return isMute;
                }

                /**
                 * Set Mic Gain
                 *
                 * @param gainValue range -20..20, default is 0
                 */
                public void setMicGain(@IntRange(from = -20, to = 20) int gainValue) {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3031, gainValue);
                    mAudioManager.setParameters(
                            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_GAIN + "=" + gainValue);
                }

                /**
                 * Get Mic Gain
                 *
                 * @return currentMicGain range -20..20, default is 0
                 */
                @IntRange(from = -20, to = 20)
                public int getMicGain() {
                    String result = mAudioManager.getParameters(
                            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_GAIN);
                    String[] resultArray = result.split("=");
                    int currentMicGain = 0;
                    if (resultArray[0].equals(AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_GAIN)) {
                        currentMicGain = Integer.parseInt(resultArray[1]);
                    }
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3032, currentMicGain);
                    return currentMicGain;
                }

                /**
                 * Register mic mute state listener from AudioSignalProcessingService manager
                 * @param callback will be called when mic mute state is changed
                 */
                @Override
                public void registerOnMicMuteStateListener(
                        IAudioSignalProcessingMicMuteChangedCallback callback) {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304C);
                    synchronized (mMicMuteChangedCallbacks) {
                        mMicMuteChangedCallbacks.register(callback);
                    }
                }

                /**
                 * Unregister mic mute state listener from AudioSignalProcessingService manager
                 * @param callback listener that will be unregistered
                 */
                @Override
                public void unregisterOnMicMuteStateListener(
                        IAudioSignalProcessingMicMuteChangedCallback callback) {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304D);
                    synchronized (mMicMuteChangedCallbacks) {
                        mMicMuteChangedCallbacks.unregister(callback);
                    }
                }

                /**
                 * If during eCall AudioSignalProcessing is active try to stop
                 * AudioSignalProcessing for current useCase
                 * @param requestedUseCase one of the eCall cases
                 */
                private void prepareAudioSignalProcessingForEcall(int requestedUseCase) {
                    int currentUseCase = getCurrentUseCaseFromHal();
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3058, requestedUseCase,
                            currentUseCase);
                    switch (currentUseCase) {
                        case AudioSignalProcessingService.USECASE_BLUETOOTH:
                            mAudioManager.setParameters("hfp_start=false");
                            break;
                        case AudioSignalProcessingService.USECASE_CARPLAY:
                        case AudioSignalProcessingService.USECASE_MIC_ONLY:
                            stop(currentUseCase);
                            break;
                        default:
                            mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305C,
                                    currentUseCase);
                            return;
                    }

                    long timeout = SystemClock.elapsedRealtime() + WAIT_MIC_PERIOD_MS;
                    boolean isStarted = true;

                    while (SystemClock.elapsedRealtime() < timeout && isStarted) {
                        try {
                            Thread.sleep(20);
                        } catch (InterruptedException e) {
                            mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305D);
                            // Restore interrupted state...
                            Thread.currentThread().interrupt();
                            break;
                        }
                        isStarted = AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START_TRUE.equals(
                                mAudioManager.getParameters(
                                        AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START));
                    }
                    if (isStarted) {
                        mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3059, currentUseCase);
                    }
                }
            };
}
