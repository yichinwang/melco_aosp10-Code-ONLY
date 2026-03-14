/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice;

import android.annotation.NonNull;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.location.LocationManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteCallbackList;

import com.fca.uconnect.managers.IAudioManager;
import com.fca.uconnectservice.AppManagerConstants;

import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AudioModeManagerAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.MediaServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.RadioServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.SiriusXMServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFCAIDataCaptureCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaAudioService;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;

import java.util.concurrent.atomic.AtomicBoolean;

public final class FcaAudioService extends Service implements IServiceConnectionHandler {

    private static final String FCA_PERMISSION_AUDIO_READ_LOW =
            "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW";

    private final RemoteCallbackList<IFcaIAudioCallback> mAidlAudioCallback =
            new RemoteCallbackList<>();
    private final static String AUDIO_CALLBACK_HANDLER_NAME = "AUDIO_CALLBACK_HANDLER_THREAD";
    private Handler mAidlAudioCallbackEventsHandler = null;

    private final ESMServiceConnector mEsmConnectorAudioMode = new ESMServiceConnector(this,
            FcaAudioService.class.getSimpleName(), this,
            new ComponentName("", Const.AUDIO_MODE_SERVICE));
    private final ServiceConnector mServiceConnectorMediaService = new ServiceConnector(this,
            FcaAudioService.class.getSimpleName(), this,
            new ComponentName(Constants.PACKAGE_NAME, Constants.CLASS_NAME));
    private final ServiceConnector mServiceConnectorRadioService = new ServiceConnector(this,
            FcaAudioService.class.getSimpleName(), this,
            new ComponentName(RadioConstants.RADIO_SERVICE_PACKAGE_NAME,
                    RadioConstants.RADIO_SERVICE_CLASS_NAME));
    private final ServiceConnector mServiceConnectorSiriusXMService = new ServiceConnector(this,
            FcaAudioService.class.getSimpleName(), this,
            new ComponentName(SiriusxmConstants.SIRIUSXM_SERVICE_PACKAGE_NAME,
                    SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME));


    private boolean updateBinder(@NonNull String className, IBinder binder) {
        boolean result = false;
        if (Const.AUDIO_MODE_SERVICE.equals(className)) {
            if (binder == null) {
                result = AudioModeManagerAdapter.getInstance().terminateConnection();
            } else {
                AudioModeManager.setBinder(binder);
                result = AudioModeManagerAdapter.getInstance().initializeConnection(
                        AudioModeManager.getInstance());
            }
        } else if (Constants.CLASS_NAME.equals(className)) {
            if (binder == null) {
                result = MediaServiceAdapter.getInstance().terminateConnection();
            } else {
                IMediaServiceCallback mediaSrvBinder =
                        IMediaServiceCallback.Stub.asInterface(binder);
                result = MediaServiceAdapter.getInstance().initializeConnection(mediaSrvBinder);
            }
        } else if (RadioConstants.RADIO_SERVICE_CLASS_NAME.equals(className)) {
            if (binder == null) {
                result = RadioServiceAdapter.getInstance().terminateConnection();
            } else {
                IRadioServiceInterface radioSrvBinder =
                        IRadioServiceInterface.Stub.asInterface(binder);
                result = RadioServiceAdapter.getInstance().initializeConnection(radioSrvBinder);
            }
        } else if (SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME.equals(className)) {
            if (binder == null) {
                result = SiriusXMServiceAdapter.getInstance().terminateConnection();
            } else {
                ISiriusxmServiceInterface binderSiriusXM =
                        ISiriusxmServiceInterface.Stub.asInterface(binder);
                result = SiriusXMServiceAdapter.getInstance().initializeConnection(binderSiriusXM);
            }
        } else {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME,
                    className);
        }

        return result;
    }

    @Override
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder binder) {
        final String className = service.getClassName();
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_INIT_MANAGER, className);
        return updateBinder(className, binder);
    }

    @Override
    public boolean uninitManager(@NonNull ComponentName service) {
        final String className = service.getClassName();
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_UNINIT_MANAGER, className);
        return updateBinder(className, null);
    }

    /**********************************************************************************************
     * SAM status acquisition and FCA permissions checking
     */
    private AtomicBoolean mSamStatusAtomic = new AtomicBoolean(false);
    private AtomicBoolean mSamStatusReceivedAtomic = new AtomicBoolean(false);

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_SAM_ONRECEIVE);
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatusAtomic.set(
                            intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false));
                    mSamStatusReceivedAtomic.set(true);

                    MLog.i(FcaAudioServiceLog.FUNC_ID,
                            mSamStatusAtomic.get() ? FcaAudioServiceLog.LOG_ID_SAM_ENABLED
                                    : FcaAudioServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver,
                new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                        AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_IN_REQUEST_SAM_STATUS);
        if (!mSamStatusReceivedAtomic.get()) {
                Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
                intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
                intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, this.getPackageName());
                this.sendBroadcast(intent);
                MLog.i(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_SAM_REQUEST_SENT);
        }
    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatusAtomic.get()) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
            enforceCallingPermission(permission, message);
        }
    }

    /**********************************************************************************************
     * FcaAudioService binder implementation
     */

    private IFcaAudioService.Stub mBinder = new IFcaAudioService.Stub() {

        @Override
        public ParcelAudioPlaybackInfo getAudioPlaybackStatus() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getAudioPlaybackStatus");

            checkPermission(FCA_PERMISSION_AUDIO_READ_LOW,
                "getAudioPlaybackStatus()");

            return MediaServiceAdapter.getInstance().getAudioPlaybackStatus();
        }

        @Override
        public ParcelAudioSettings getCurrentAudioSettings() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getCurrentAudioSettings");

            checkPermission(FCA_PERMISSION_AUDIO_READ_LOW,
                "getCurrentAudioSettings()");

            return AudioModeManagerAdapter.getInstance().getCurrentAudioSettings();
        }

        @Override
        public double getMindBValue() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getMindBValue");
            return 0.0;
        }

        @Override
        public double getMaxdBValue() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getMaxdBValue");
            return 0.0;
        }

        @Override
        public double getLeftAudioChanneldBLevel() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getLeftAudioChanneldBLevel");
            return 0.0;
        }

        @Override
        public ParcelRadioDataSystem getCurrentRadioDataStation() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getCurrentRadioDataStation");

            checkPermission(FCA_PERMISSION_AUDIO_READ_LOW,
                "getCurrentRadioDataStation()");

            ParcelRadioDataSystem radioDataParcel = null;
            String currentAudioSource =
                    AudioModeManagerAdapter.getInstance().getCurrentConnectedAudioSource();

            /**
             * Initialize radioDataParcel with data from either RadioService or SiriusXMService
             * in accordance with the current audio source.
             * If the current audio source is other than FM/AM/DAB/SXM, then null is returned.
             */
            if (currentAudioSource != null) {
                MLog.i(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_RDS_REQUEST_CURRENT_AUDIO_SOURCE,
                        currentAudioSource);

                switch (currentAudioSource) {
                    case IAudioManager.VALUE_AUDIOSOURCE_AM:
                    case IAudioManager.VALUE_AUDIOSOURCE_FM:
                    case IAudioManager.VALUE_AUDIOSOURCE_DAB:
                        radioDataParcel = RadioServiceAdapter.getInstance()
                                .getCurrentRadioDataStation(currentAudioSource);
                        break;
                    case IAudioManager.VALUE_AUDIOSOURCE_SXM:
                        radioDataParcel = SiriusXMServiceAdapter.getInstance()
                                .getCurrentRadioDataStation();
                        break;
                    default:
                        // unused case
                }
            } else {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_FETCHED_ON_GET_CURRENT_AUDIO_SOURCE_IS_NULL);
            }

            return radioDataParcel;
        }

        @Override
        public double getRightAudioChanneldBLevel() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getRightAudioChanneldBLevel");
            return 0.0;
        }

        @Override
        public void release() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "release");
        }

        @Override
        public int setEnabled(boolean enabled) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "setEnabled");
            return 0;
        }

        @Override
        public boolean getEnabled() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getEnabled");
            return false;
        }

        @Override
        public int[] getCaptureSizeRange() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getCaptureSizeRange");
            return null;
        }

        @Override
        public int getMaxCaptureRate() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getMaxCaptureRate");
            return 0;
        }

        @Override
        public int setCaptureSize(int size) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "setCaptureSize");
            return 0;
        }

        @Override
        public int getCaptureSize() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getCaptureSize");
            return 0;
        }

        @Override
        public int getSamplingRate() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getSamplingRate");
            return 0;
        }

        @Override
        public String[] getConnectedAudioSources() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getConnectedAudioSources");

            checkPermission(FCA_PERMISSION_AUDIO_READ_LOW,
                "getConnectedAudioSources()");

            return MediaServiceAdapter.getInstance().getConnectedAudioSources();
        }

        @Override
        public String getCurrentConnectedAudioSource() {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "getCurrentConnectedAudioSource");

            checkPermission(FCA_PERMISSION_AUDIO_READ_LOW,
                "getCurrentConnectedAudioSource()");

            return AudioModeManagerAdapter.getInstance().getCurrentConnectedAudioSource();
        }

        @Override
        public void setConnectedAudioSource(String audioSourceName) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "setConnectedAudioSource");
        }

        @Override
        public boolean registerAudioCallback(IFcaIAudioCallback callBack) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "registerAudioCallback");

            checkPermission(FCA_PERMISSION_AUDIO_READ_LOW,
                "registerAudioCallback()");

            if (callBack == null ) {
                return false;
            }

            // RemoteCallbacksList.register() returns true
            // even if it already contains the passed callback
            return mAidlAudioCallback.register(callBack);
        }

        @Override
        public boolean unregisterAudioCallback(IFcaIAudioCallback callBack) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "unregisterAudioCallback");

            checkPermission(FCA_PERMISSION_AUDIO_READ_LOW,
                "unregisterAudioCallback()");

            if (callBack == null ) {
                return false;
            }

            return mAidlAudioCallback.unregister(callBack);
        }

        @Override
        public boolean registerDataCaptureCallback(IFCAIDataCaptureCallback callBack, int rate) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "registerDataCaptureCallback");
            return false;
        }

        @Override
        public boolean unregisterDataCaptureCallback(IFCAIDataCaptureCallback callBack) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_API_CALLED, "unregisterDataCaptureCallback");
            return false;
        }

    };

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent mIntent) {
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_ON_BIND);

        requestSamStatus();
        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return        value indicates what semantics the system should use for the service's
     *                current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent mIntent, int flags, int startId) {
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_ON_START_COMMAND,
                flags);
        super.onStartCommand(mIntent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.logMessageFormats);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_ON_CREATE);

        /**
         * Start a separate thread and create a single-thread pool
         * to manage incoming events for audio callback.
         */
        HandlerThread handlerThread = new HandlerThread(AUDIO_CALLBACK_HANDLER_NAME);
        handlerThread.start();
        mAidlAudioCallbackEventsHandler = new Handler(handlerThread.getLooper());

        // initialize utility managers of FcaAudioManagerService
        AudioModeManagerAdapter.getInstance().initializeCallback(mAidlAudioCallback,
                mAidlAudioCallbackEventsHandler);
        MediaServiceAdapter.getInstance().initializeCallback(mAidlAudioCallback,
                mAidlAudioCallbackEventsHandler);

        LocationManager locationManager = (LocationManager)
                getSystemService(Context.LOCATION_SERVICE);
        AospAdapter.getInstance().initializeConnection(locationManager);

        RadioServiceAdapter.getInstance().initializeCallback(mAidlAudioCallback,
                mAidlAudioCallbackEventsHandler);

        SiriusXMServiceAdapter.getInstance().initializeCallback(mAidlAudioCallback,
                mAidlAudioCallbackEventsHandler);

        // connect to external dependencies
        registerIntentReceiver();
        mEsmConnectorAudioMode.connectToService();
        mServiceConnectorMediaService.connectToService();
        mServiceConnectorRadioService.connectToService();
        mServiceConnectorSiriusXMService.connectToService();

        super.onCreate();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaAudioServiceLog.FUNC_ID);

        this.unregisterReceiver(mSamStatusReceiver);
        super.onDestroy();

        AudioModeManagerAdapter.getInstance().terminateConnection();
        MediaServiceAdapter.getInstance().terminateConnection();
        AospAdapter.getInstance().terminateConnection();
        RadioServiceAdapter.getInstance().terminateConnection();
        SiriusXMServiceAdapter.getInstance().terminateConnection();

        mServiceConnectorSiriusXMService.disconnectFromService();
        mServiceConnectorRadioService.disconnectFromService();
        mServiceConnectorMediaService.disconnectFromService();
        mEsmConnectorAudioMode.disconnectFromService();

        mAidlAudioCallbackEventsHandler.getLooper().quit();
    }
}
