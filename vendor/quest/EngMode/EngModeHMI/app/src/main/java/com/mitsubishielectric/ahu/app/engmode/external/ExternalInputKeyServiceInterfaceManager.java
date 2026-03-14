/**
 * @file ExternalInputKeyServiceInterfaceManager.java
 * @brief ExternalInputKeyServiceInterfaceManager This class creates a connection with Extended
 * service class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.engmode.external;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModePropertyPool;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief ExternalInputKeyServiceInterfaceManager class creates a connection with
 *        Extended Service class.
 */
public class ExternalInputKeyServiceInterfaceManager extends
        IExternalInputKeyServiceListener.Stub  {

    /**
     * Instance variable for ExternalInputKeyServiceInterfaceManager.
     */
    private static ExternalInputKeyServiceInterfaceManager sInstance;

    /**
     * Instance of LogDog
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Instance of EngModePropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private EngModeProperty mChangedEngModeId;


    /**
     * variable for storing  whether tune knob is subscribed or not.
     */
    private boolean mTuneKnobSubscribed = false;

    /**
     * Member variable to hold the instance of application context.
     */
    private Context mContext;


    /**
     * @brief Constructor of ExternalInputKeyServiceInterfaceManager class.
     */
    private ExternalInputKeyServiceInterfaceManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogUtility.info(EngModeLogIds
                    .EX_SERVICE_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of ExternalInputKeyServiceInterfaceManager.
     * @return Instance of ExternalInputKeyServiceInterfaceManager.
     */
    public static synchronized ExternalInputKeyServiceInterfaceManager getInstance() {
        if (sInstance == null) {
            sInstance = new ExternalInputKeyServiceInterfaceManager();
        }
        return sInstance;
    }

    /**
     * @brief Method to set application context.
     * @param context : instance of Context
     */
    public void setContext(Context context) {
        this.mContext = context;
    }


    /**
     * @brief Method to Subscribe with External Key Press.
     */
    public void subscribeExternalKeyPress() {
        entryLog();

        String mVehicleModelName = getVehicleModelName();
        int screenSize = getScreenSize();
        mLogUtility.debug(EngModeLogIds.ENG_MODE_MAIN_MODEL_INITIALIZE_SCREEN_SIZE,
                " ScreenSize " + screenSize + " mVehicleModelName " + mVehicleModelName);
        if (mVehicleModelName
                .equals(EngModeHmiConstants.VehicleModel.VEHICLE_DS)
                && screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            if (!mTuneKnobSubscribed) {
                final KeyPriorityPair backKey = new KeyPriorityPair();
                backKey.setKeyCode(EKey.BACK);
                backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);
                mExtKeyManager = ExternalInputKeyManager.getInstance();
                // Registering all the key events to external input key library.
                if (mExtKeyManager != null) {
                    mLogUtility.info(EngModeLogIds.ENG_MODE_SUBSCRIBE_EXT_KEY_SRV_CONNECTED,
                            "subscribeExternalKeyPress: EXTERNAL_KEY", "Back Subscribed");
                    mTuneKnobSubscribed = true;
                    int result = mExtKeyManager.subscribeKeyPress(backKey,
                            ExternalInputKeyServiceInterfaceManager.this);
                    mLogUtility.info(EngModeLogIds.ENG_MODE_SUBSCRIBE_EXT_KEY_RESULT,
                            "Back Button sub result" + result);
                } else {
                    mLogUtility.warn(EngModeLogIds.ENG_MODE_SUBSCRIBE_EXT_KEY_MNGR_NULL);
                }
            } else {
                mLogUtility.info(EngModeLogIds.ENG_MODE_SUBSCRIBE_EXT_KEY_DONE);
            }
        }


        exitLog();
    }


    /**
     * @brief Method to Un Subscribe with External Key Press.
     */
    public void unSubscribeExternalKeyPress() {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            mTuneKnobSubscribed = false;
            mLogUtility.info(EngModeLogIds.ENG_MODE_UNSUBSCRIBE_EXT_KEY_SRV_CONNECTED,
                    "unSubscribeExternalKeyPress: EXTERNAL_KEY", "BackButton unSubscribed");
            mExtKeyManager.unsubscribeKeyPress(EKey.BACK, this);
        } else {
            mLogUtility.warn(EngModeLogIds.ENG_MODE_UNSUBSCRIBE_EXT_KEY_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onKeyCB(int key, int value, int priority) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(EngModeLogIds.ENG_MODE_EXT_KEY_DATA,
                new Integer[]{key, value, priority});
        if (key == EKey.BACK && (value == EKeyAction.SHORT_PRESS || value == EKeyAction.LONG_PRESS)) {
            mChangedEngModeId.setPropertyData(EngModeHmiConstants.BACK_KEY_PRESS);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onKeyLongPressCB(int i) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    @Override
    public void onKeyShortPressCB(int i) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the screen resolution
     */
    private int getScreenSize() {
        int screenSize;
        ScreenResolution screenResolution = ScreenResolution.getInstance(mContext);
        screenSize = screenResolution.getScreenSize();
        return screenSize;
    }

    /**
     * @brief Method to get vehicle model name
     * @return
     */
    private String getVehicleModelName() {
        VCString vehicleModel = new VCString();
        VehicleCfgManager.getInstance().getString(EngModeHmiConstants.VehicleProxy.VEHICLE_MODEL,
                vehicleModel);
        mLogUtility.info(EngModeLogIds.ENG_MODE_VEHICLE_MODEL,
                vehicleModel.value + "vehicle model");
        return vehicleModel.value;
    }
}
