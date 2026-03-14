/**
 * @file      ExternalInputKeyServiceManager.java
 * @brief     Media HMI bind to this class for communicating with the external input key services.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.TAG;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.IExtendedServiceNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class contains the implementations for registering IExternalInputKeyCallbacks.
 */
public class ExternalInputKeyServiceManager implements IExtendedServiceNotifications {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);


    /**
     * Member variable for keeping the instance of String  Preset list is empty
     */
    private static final String LOG_CONSTANT_PRESET_LIST_EMPTY = " Preset list is empty";

    /**
     * Member variable for keeping the instance of String  Preset not added.
     */
    private static final String LOG_CONSTANT_PRESET_NOT_ADDED = "Presets are not added";

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private static ExternalInputKeyServiceManager sExternalInputKeyServiceManager;

    /**
     * Member variable for keeping array of external input key callback listeners.
     */
    private final RemoteCallbackList<IExternalInputKeyCallback> mExternalInputKeyCallbackList
            = new RemoteCallbackList<>();

    /**
     * Member variable for keeping the broadcast connection status.
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the broadcast count.
     */
    private int mBroadCastCount;

    /**
     * Variable to store object of IExternalInputKeyServiceListener.
     */
    private IExternalInputKeyServiceListener mExtRadioInputKeyServiceListener;

    /**
     * Variable to store object of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Member variable for keeping the instance of RadioBandManager
     */
    private RadioBandManager mRadioBandManager;

    /**
     * Member variable for keeping the instance of RadioAudioManager
     */
    private RadioAudioManager mRadioAudioManager;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Member variable to store object of Context.
     */
    private Context mContext;

    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of Handler
     */
    private Handler mKeyHandler;

    /**
     *@brief This is the default constructor for ExternalInputKeyServiceManager.
     */
    private ExternalInputKeyServiceManager() {
        TraceLog.entryLog();
        mKeyHandler = new Handler(Looper.getMainLooper());
        // To get the instance of AmManager
        mRadioBandManager = RadioBandManager.getInstance();
        // To get the instance of RadioAudioManager
        mRadioAudioManager = RadioAudioManager.getRadioAudioManagerInstance();
        // To get the instance of DatabaseManager
        ExternalInputKeyServiceHandler externalInputKeyServiceHandler = new ExternalInputKeyServiceHandler(this);
        // Initializing ExternalInputKeyEventListener.
        ExternalInputKeyEventListener keyListenerRadio =
                new ExternalInputKeyEventListener(externalInputKeyServiceHandler, this);
        // Getting the instance of radio IExternalInputKeyServiceListener
        mExtRadioInputKeyServiceListener = keyListenerRadio.getExtInputKeyServiceListener();
        // Getting the instance of radio IAvailabilityChangeListener
        mAvailabilityChangeListener = keyListenerRadio.getInfotainmentServiceListener();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the ExternalInputKeyServiceManager instance.
     * @return ExternalInputKeyServiceManager : return the ExternalInputKeyServiceManager instance.
     */
    public static synchronized ExternalInputKeyServiceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getInstance :");

        if (sExternalInputKeyServiceManager == null) {
            synchronized (RadioServiceManager.class) {
                if (sExternalInputKeyServiceManager == null) {
                    sExternalInputKeyServiceManager = new ExternalInputKeyServiceManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioServiceManager instance is not null");
        }
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_GET_INSTANCE);
        TraceLog.exitLog();
        return sExternalInputKeyServiceManager;
    }

    /**
     * @brief This method is called when the extended service connected.
     * @param extSrvManager : passing the instance of ExtSrvManager.
     */
    @Override
    public void onExtendedServiceConnected(ExtSrvManager extSrvManager) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "Extended service is connected");
        sLogUtility.info(RadioServiceLogIds.EXT_INPUT_KEY_SERVICE_MNGR_EXTND_SRV_CONNECTED);
        // Creating external input key service manager binding.
        IBinder externalKeyInputServiceBinder = extSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
        setExternalInputKeyServiceBinder(externalKeyInputServiceBinder);
        RadioInfotainmentStateManager.getInstance()
                .init(mContext, new RadioInfotainmentStateManager.IRadioInfotainmentStateManagerListener() {
                    /**
                     * @brief Service connected callback.
                     */
                    @Override
                    public void onConnected() {
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioInfotainmentStateManager onConnected");
                        RadioInfotainmentStateManager.getInstance()
                                .subscribeAvailability(mAvailabilityChangeListener);
                    }
                });
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the extended service disconnected.
     */
    @Override
    public void onExtendedServiceDisConnected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "Extended service is disconnected");
        sLogUtility.info(RadioServiceLogIds.EXT_INPUT_KEY_SERVICE_MNGR_EXTND_SRV_DISCONNECTED);
        // Unregister radio external input key.
        unRegisterRadioExtKeyInputService();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get extended service notification.
     */
    public IExtendedServiceNotifications getIExtendedServiceNotifications() {
        return this;
    }

    /**
     *@brief This method using for setting the context.
     *@param context : passing the context of service.
     */
    public void setContext(Context context) {
        TraceLog.entryLog();
        mContext = context;
        if (mContext != null) {
            mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to connect with external input key service of radio service.
     */
    public void registerRadioExtKeyInputService() {
        TraceLog.entryLog();

        // Registering seek up key press with background priority.
        KeyPriorityPair seekUp = new KeyPriorityPair();
        seekUp.setKeyCode(EKey.SEEK_UP);
        seekUp.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering seek down key press with background priority.
        KeyPriorityPair seekDown = new KeyPriorityPair();
        seekDown.setKeyCode(EKey.SEEK_DOWN);
        seekDown.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering preset advance key press with background priority.
        KeyPriorityPair presetAdvance = new KeyPriorityPair();
        presetAdvance.setKeyCode(EKey.PRESET);
        presetAdvance.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering left key press with background priority.
        KeyPriorityPair presetLeft = new KeyPriorityPair();
        presetLeft.setKeyCode(EKey.LEFT);
        presetLeft.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering right key press with background priority.
        KeyPriorityPair presetRight = new KeyPriorityPair();
        presetRight.setKeyCode(EKey.RIGHT);
        presetRight.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering turn knob rotation with background priority.
        KeyPriorityPair scrollKey = new KeyPriorityPair();
        scrollKey.setKeyCode(EKey.TUNE_SCROLL);
        scrollKey.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering all the key events to external input key library.
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Radio external input key service connected");
            sLogUtility.info(RadioServiceLogIds
                    .EXT_INPUT_KEY_SERVICE_MNGR_RADIO_EXT_KEY_SERVICE_CONNECTED);
            //Left or right SWC keys are supported only for WL/MX/D-UV.
            if (isLeftRightKeySupported()) {
                mKeyHandler.post(new KeyRetryAction(presetLeft));
                mKeyHandler.post(new KeyRetryAction(presetRight));
            } else {
                sLogUtility.info(RadioServiceLogIds.EXT_INPUT_KEY_SERVICE_MNGR_LEFT_RIGHT_NOT_SUPPORTED);
            }
            mKeyHandler.post(new KeyRetryAction(seekUp));
            mKeyHandler.post(new KeyRetryAction(seekDown));
            mKeyHandler.post(new KeyRetryAction(presetAdvance));
            mKeyHandler.post(new KeyRetryAction(EKey.SEEK_UP));
            mKeyHandler.post(new KeyRetryAction(EKey.SEEK_DOWN));
            mKeyHandler.post(new KeyRetryAction(scrollKey));
        } else {

            sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Radio external input key service not connected");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method is using to unregister with external input key service of radio service.
     */
    public void unRegisterRadioExtKeyInputService() {
        if (mKeyHandler != null) {
            mKeyHandler.removeCallbacksAndMessages(null);
        }
        // Unregister all the key events to external input key library.
        if (mExtKeyManager != null) {
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "Radio external input key service disconnected");
            sLogUtility.info(RadioServiceLogIds
                    .EXT_INPUT_KEY_SERVICE_MNGR_RADIO_EXT_KEY_SERVICE_DISCONNECTED);
            //Left or right SWC keys are supported only for WL/MX/D-UV.
            if (isLeftRightKeySupported()) {
                mExtKeyManager.unsubscribeKeyPress(EKey.LEFT, mExtRadioInputKeyServiceListener);
                mExtKeyManager.unsubscribeKeyPress(EKey.RIGHT, mExtRadioInputKeyServiceListener);
            } else {
                sLogUtility.info(RadioServiceLogIds.EXT_INPUT_KEY_SERVICE_MNGR_LEFT_RIGHT_NOT_SUPPORTED);
            }
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_UP, mExtRadioInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_DOWN, mExtRadioInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.PRESET, mExtRadioInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyLongPress(EKey.SEEK_UP, mExtRadioInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyLongPress(EKey.SEEK_DOWN, mExtRadioInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mExtRadioInputKeyServiceListener);
        } else {
            sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                    "Radio external input key service not disconnected");
        }
    }

    /**
     * @brief  Method to identify whether left/right SWC key supported or not.
     * @return boolean : Returns true if SWC key supported else false.
     */
    private boolean isLeftRightKeySupported() {
        TraceLog.entryLog();
        boolean isKeySupported = false;
        int vehicleModel = RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel();
        sLogUtility.info(RadioServiceLogIds.EXT_INPUT_KEY_VEHICLE_MODEL, vehicleModel);
        if (vehicleModel == RadioConstants.VehicleLineConfiguration.WL
                || vehicleModel == RadioConstants.VehicleLineConfiguration.DUV
                || vehicleModel == RadioConstants.VehicleLineConfiguration.COMPASS_M1
                || vehicleModel == RadioConstants.VehicleLineConfiguration.COMPASS_MV
                || vehicleModel == RadioConstants.VehicleLineConfiguration.COMPASS_MP
                || vehicleModel == RadioConstants.VehicleLineConfiguration.COMPASS_M4
                || vehicleModel == RadioConstants.VehicleLineConfiguration.COMPASS_M6
                || (RadioCommonInfo.getInstance().isVehicleDT25())) {
            isKeySupported = true;
        }
        TraceLog.exitLog();
        return isKeySupported;
    }

    /**
     * @brief  This method is called for registering the callback listener.
     * @param  keyCallback : instance of IExternalInputKeyCallback.
     */
    public void registerAsyncExternalInputKeyCallBack(IExternalInputKeyCallback keyCallback) {
        mExternalInputKeyCallbackList.register(keyCallback);
    }

    /**
     * @brief  This method is called for unregister the callback listener.
     * @param  keyCallback : instance of IExternalInputKeyCallback.
     */
    public void unregisterAsyncExternalInputKeyCallBack(IExternalInputKeyCallback keyCallback) {
        TraceLog.entryLog();
        if (keyCallback != null) {
            mExternalInputKeyCallbackList.unregister(keyCallback);
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "AIDL param is not null");
        } else {
            mExternalInputKeyCallbackList.kill();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "keyCallback");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method called for begin broadcast.
     * @return int : returns registered broadcast count.
     */
    int beginBroadcast() {
        TraceLog.entryLog();
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mExternalInputKeyCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief This method called on finish broadcast.
     */
    void finishBroadcast() {
        TraceLog.entryLog();
        if (mBroadCastConnection) {
            mExternalInputKeyCallbackList.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method returns HMI callback list.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IExternalInputKeyCallback> getExternalInputKeyCallbackList() {
        return mExternalInputKeyCallbackList;
    }

    /**
     * @brief  This method will return the status of radio seeking.
     * @return boolean : it will return the status of radio seeking.
     */
    boolean isRadioSeeking() {
        return RadioCommonInfo.getInstance().getSeekProgress();
    }

    /**
     * @brief This method will call cancel seek.
     */
    void cancelSeek() {
        mRadioBandManager.cancelSeek();
    }

    /**
     * @brief This method will call stop seek.
     */
    void stopSeek() {
        mRadioBandManager.stopSeek();
    }

    /**
     * @brief  This method will return the status of radio fast seek.
     * @return boolean : status of radio fast seek progress.
     */
    boolean isRadioFastSeeking() {
        return RadioCommonInfo.getInstance().getFastSeekProgress();
    }

    /**
     * @brief This method will call cancel fast seek.
     */
    void cancelTuneScan() {
        mRadioBandManager.cancelTuneScan();
    }

    /**
     * @brief This method will stop fast seek.
     */
    void stopTuneScan() {
        mRadioBandManager.stopTuneScan();
    }

    /**
     * @brief This method will call when tune knob scroll right button pressed.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onTuneKnobScrollRight(int stepSize) {
        sLogUtility.info(RadioServiceLogIds
                .EXT_INPUT_KEY_SERVICE_MNGR_TUNE_KNOB_SCROLL_RIGHT, stepSize);
        boolean isServiceLink = RadioCommonInfo.getInstance().isServiceLink();
        sLogUtility.info(RadioServiceLogIds
                .EXT_INPUT_KEY_SERVICE_MNGR_TUNE_KNOB_SCROLL_RIGHT_IS_SERVICE_LINK, isServiceLink);
        if (isServiceLink) {
            RadioManager.ProgramInfo programInfo = RadioFrameworkInterface.getInstance().getLinkProgramInformation();
            StationInfo stationInfo  = RadioObjectConverter.getInstance().convertToStationInfo(programInfo);
            if (stationInfo != null && stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB) {
                int position = RadioCommonInfo.getInstance()
                        .getCurrentStationIndex(stationInfo, RadioConstants.TUNE_NOBE);
                RadioServiceManager.getRadioServiceManagerInstance()
                        .skipStation(RadioConstants.Direction.DIRECTION_UP, position, stepSize);
            } else if (stationInfo != null && stationInfo.getBandMode() == RadioConstants.Band.BAND_FM) {
                mRadioBandManager.step(RadioConstants.Direction.DIRECTION_UP, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        stationInfo.getFrequency(), stepSize);
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "stationInfo  is null");
                TraceLog.log(Log.INFO, TAG, "stationInfo is null");
            }
        } else if (RadioCommonInfo.getInstance().getBandMode() == RadioConstants.Band.BAND_DAB) {
            int position = RadioCommonInfo.getInstance().getCurrentStationIndex(RadioCommonInfo.getInstance()
                            .getCurrentStationInfo(), RadioConstants.TUNE_NOBE);
            RadioServiceManager.getRadioServiceManagerInstance()
                    .skipStation(RadioConstants.Direction.DIRECTION_UP, position, stepSize);
        } else {
            mRadioBandManager.step(RadioConstants.Direction.DIRECTION_UP, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                    mRadioBandManager.getCurrentStationInfo().getFrequency(), stepSize);

        }
    }

    /**
     * @brief This method will call when tune knob scroll left button pressed.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onTuneKnobScrollLeft(int stepSize) {
        sLogUtility.info(RadioServiceLogIds
                .EXT_INPUT_KEY_SERVICE_MNGR_TUNE_KNOB_SCROLL_LEFT, stepSize);
        boolean isServiceLink = RadioCommonInfo.getInstance().isServiceLink();
        sLogUtility.info(RadioServiceLogIds
                .EXT_INPUT_KEY_SERVICE_MNGR_TUNE_KNOB_SCROLL_LEFT_IS_SERVICE_LINK, isServiceLink);
        if (isServiceLink) {
            RadioManager.ProgramInfo programInfo  = RadioFrameworkInterface.getInstance().getLinkProgramInformation();
            StationInfo stationInfo  = RadioObjectConverter.getInstance().convertToStationInfo(programInfo);
            if (stationInfo != null && stationInfo.getBandMode()
                    == RadioConstants.Band.BAND_DAB) {
                int position = RadioCommonInfo.getInstance()
                        .getCurrentStationIndex(stationInfo, RadioConstants.TUNE_NOBE);
                RadioServiceManager.getRadioServiceManagerInstance()
                        .skipStation(RadioConstants.Direction.DIRECTION_DOWN, position, stepSize);
            } else if (stationInfo != null && stationInfo.getBandMode() == RadioConstants.Band.BAND_FM) {
                mRadioBandManager.step(RadioConstants.Direction.DIRECTION_DOWN,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        stationInfo.getFrequency(), stepSize);
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "stationInfo is null");
                TraceLog.log(Log.INFO, TAG, "stationInfo is null");
            }
        } else if (RadioCommonInfo.getInstance().getBandMode() == RadioConstants.Band.BAND_DAB) {
            int position = RadioCommonInfo.getInstance().getCurrentStationIndex(RadioCommonInfo.getInstance()
                            .getCurrentStationInfo(), RadioConstants.TUNE_NOBE);
            RadioServiceManager.getRadioServiceManagerInstance()
                    .skipStation(RadioConstants.Direction.DIRECTION_DOWN, position, stepSize);
        } else {
            mRadioBandManager.step(RadioConstants.Direction.DIRECTION_DOWN, RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                    mRadioBandManager.getCurrentStationInfo().getFrequency(), stepSize);
        }
    }

    /**
     * @brief This method will call when seek up button pressed.
     */
    void onSeekUpPressed() {
        TraceLog.entryLog();
        RadioManager.ProgramInfo programInfo = RadioFrameworkInterface.getInstance().getLinkProgramInformation();
        int sourceType = RadioCommonInfo.getInstance().getSourceType();
        sLogUtility.info(RadioServiceDabLogIds.DAB_SEEK_UP_SOURCE_TYPE_ID, sourceType);
        sLogUtility.info(RadioServiceDabLogIds.DAB_SEEK_UP_FM_LINK_STATUS,
                RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink());
        sLogUtility.info(RadioServiceDabLogIds.DAB_SEEK_UP_DAB_LINK_STATUS,
                RadioCommonInfo.getInstance().getCurrentStationInfo().isDabLink());
        if (sourceType == RadioConstants.Band.BAND_DAB) {

            if (RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink()) {

                int position = RadioCommonInfo.getInstance().getCurrentStationIndex(RadioObjectConverter.getInstance()
                                .convertToStationInfo(programInfo),
                        RadioConstants.SEEK_UP);
                RadioServiceManager.getRadioServiceManagerInstance()
                        .skipStation(RadioConstants.Direction.DIRECTION_UP, position, RadioConstants.ONE_VALUE);

            } else {
                int position = RadioCommonInfo.getInstance().getCurrentStationIndex(RadioCommonInfo.getInstance()
                                .getCurrentStationInfo(),
                        RadioConstants.SEEK_UP);
                RadioServiceManager.getRadioServiceManagerInstance()
                        .skipStation(RadioConstants.Direction.DIRECTION_UP, position, RadioConstants.ONE_VALUE);
            }
        } else if ((sourceType == RadioConstants.Band.BAND_FM) || (sourceType == RadioConstants.Band.BAND_AM)) {
            RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                    .ActiveButtonAction.SWC_SEEK);
            mRadioBandManager.seek(RadioConstants.Direction.DIRECTION_UP, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        } else {
            sLogUtility.warn(RadioServiceLogIds.EXT_INPUT_KEY_SERVICE_MNGR_SEEK_UP_INVALID_SOURCE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will call when seek down button pressed.
     */
    void onSeekDownPressed() {
        TraceLog.entryLog();
        RadioManager.ProgramInfo programInfo = RadioFrameworkInterface.getInstance().getLinkProgramInformation();
        int sourceType = RadioCommonInfo.getInstance().getSourceType();
        sLogUtility.info(RadioServiceDabLogIds.DAB_SEEK_DOWN_SOURCE_TYPE_ID, sourceType);
        sLogUtility.info(RadioServiceDabLogIds.DAB_SEEK_DOWN_FM_LINK_STATUS,
                RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink());
        sLogUtility.info(RadioServiceDabLogIds.DAB_SEEK_DOWN_DAB_LINK_STATUS,
                RadioCommonInfo.getInstance().getCurrentStationInfo().isDabLink());
        if (sourceType == RadioConstants.Band.BAND_DAB) {

            if (RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink()) {

                int position = RadioCommonInfo.getInstance().getCurrentStationIndex(RadioObjectConverter.getInstance()
                                .convertToStationInfo(programInfo),
                        RadioConstants.SEEK_DOWN);
                RadioServiceManager.getRadioServiceManagerInstance()
                        .skipStation(RadioConstants.Direction.DIRECTION_DOWN, position, RadioConstants.ONE_VALUE);

            } else {
                int position = RadioCommonInfo.getInstance().getCurrentStationIndex(RadioCommonInfo.getInstance()
                                .getCurrentStationInfo(),
                        RadioConstants.SEEK_DOWN);
                RadioServiceManager.getRadioServiceManagerInstance()
                        .skipStation(RadioConstants.Direction.DIRECTION_DOWN, position, RadioConstants.ONE_VALUE);
            }
        } else if ((sourceType == RadioConstants.Band.BAND_FM) || (sourceType == RadioConstants.Band.BAND_AM)) {
            RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                    .ActiveButtonAction.SWC_SEEK);
            mRadioBandManager.seek(RadioConstants.Direction.DIRECTION_DOWN, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        } else {
            sLogUtility.warn(RadioServiceLogIds.EXT_INPUT_KEY_SERVICE_MNGR_SEEK_DOWN_INVALID_SOURCE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will call when seek up long button pressed.
     */
    void onSeekUpLongPressed() {
        mRadioBandManager.tuneScan(RadioConstants.Direction.DIRECTION_UP,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, false);
    }

    /**
     * @brief This method will call when seek down long button pressed.
     */
    void onSeekDownLongPressed() {
        mRadioBandManager.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, false);
    }

    /**
     * @brief This method is called to cancel radio station scan.
     */
    void cancelRequestScanStationList() {
        TraceLog.entryLog();
        RadioServiceManager.getRadioServiceManagerInstance().cancelRequestScanStationList();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to set sourceNotifications
     * @param  sourceNotifications : instance of SourceNotifications
     */
    public void setSourceNotifications(SourceNotifications sourceNotifications) {
        mSourceNotifications = sourceNotifications;
    }

    /**
     * @brief This method to call unmute the audio while tune frequency.
     */
    public void unMuteAudio() {
        if (mRadioAudioManager.requestRadioMuteState()
                == RadioConstants.RadioMuteState.MUTE_ON) {
            mRadioAudioManager.changeRadioMute(RadioConstants.RadioMuteState.MUTE_OFF);
        }
    }

    /**
     * @brief This method will call to show key sense popup.
     * @param keySenseStatus : Variable which indicate seat belt is buckled while driving.
     */
    public void  notifyKeySensePopupStatus(int keySenseStatus) {
        mRadioBandManager.notifyKeySensePopupStatus(keySenseStatus);
    }



    /**
     * @brief Method to set Binder of External input key service.
     * @param externalInputBinder IBinder service
     */
    public void setExternalInputKeyServiceBinder(IBinder externalInputBinder) {
        TraceLog.entryLog();
        ExternalInputKeyManager.setBinder(externalInputBinder);
        mExtKeyManager = ExternalInputKeyManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Class for handling runnable method.
     */
    private class KeyRetryAction implements Runnable {

        /**
         * Member variable for keeping the KeyPriorityPair instance.
         */
        private KeyPriorityPair mKeyPriorityPair;

        /**
         * Member variable for keeping the Key.
         */
        private int mKey;

        /**
         * Member variable for keeping the retry count.
         */
        private int mRetryCount;

        /**
         * Member variable for keeping the delay time.
         */
        private int mDelay = 100;

        /**
         * @brief This is the default constructor for KeyRetryAction.
         */
        public KeyRetryAction(KeyPriorityPair keyPriorityPair) {
            mKey = RadioConstants.INVALID_VALUE;
            mKeyPriorityPair = keyPriorityPair;
            mRetryCount = RadioConstants.ZERO_VALUE;
        }

        /**
         * @brief This is the default constructor for KeyRetryAction.
         */
        public KeyRetryAction(int key) {
            mKeyPriorityPair = null;
            mKey = key;
            mRetryCount = RadioConstants.ZERO_VALUE;
        }



        /**
         * @brief This method is called when the handler is started.
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            int result;

            if (mKeyPriorityPair != null) {
                result = mExtKeyManager.subscribeKeyPress(mKeyPriorityPair, mExtRadioInputKeyServiceListener);
            } else if (mKey != RadioConstants.INVALID_VALUE) {
                result = mExtKeyManager.subscribeKeyLongPress(mKey, mExtRadioInputKeyServiceListener);
            } else {
                result = RadioConstants.ZERO_VALUE;
            }

            sLogUtility.info(RadioServiceDabLogIds.RADIO_EIK_KEY_SUB_RESULT, result);

            if (result != RadioConstants.ZERO_VALUE && mRetryCount < RadioConstants.EIK_RETRY_COUNT) {
                mKeyHandler.postDelayed(KeyRetryAction.this, mDelay);
                mRetryCount++;
                sLogUtility.info(RadioServiceDabLogIds.RADIO_EIK_KEY_SUB_RETRY, mRetryCount);
            } else {
                if (mKeyPriorityPair != null) {
                    sLogUtility.info(RadioServiceDabLogIds.RADIO_EIK_KEY_SUB, mKeyPriorityPair.getKeyCode());
                } else {
                    sLogUtility.info(RadioServiceDabLogIds.RADIO_EIK_KEY_LONG_SUB, mKey);
                }
            }
            TraceLog.exitLog();
        }
    }
}
