/**
 * @file ExternalInputKeyServiceInterfaceManager.java
 * @brief ExternalInputKeyServiceInterfaceManager This class creates a connection with Extended
 * service class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.external;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.components.Util;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModePropertyPool;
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
     * Instance of DealerModePropertyPool.
     */
    private DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Instance of DealerModeProperty.
     */
    private DealerModeProperty mChangedDealerModeId;

    /**
     * variable for storing  whether tune knob is subscribed or not.
     */
    private boolean mTuneKnobSubscribed = false;

    /**
     * Member variable to hold the instance of application context.
     */
    private Context mContext;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * @brief Constructor of ExternalInputKeyServiceInterfaceManager class.
     */
    private ExternalInputKeyServiceInterfaceManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        mDealerModePropertyPool = DealerModePropertyPool.getInstance();

        //Get all observable properties for DealerMode front
        if (mDealerModePropertyPool != null) {
            mChangedDealerModeId = mDealerModePropertyPool.getObservable(DealerModeHmiConstants
                    .DealerModePropertyId.DEALER_MODE_CHANGED_ID);
        } else {
            mLogUtility.info(DealerModeLogIds
                    .NAV_INFO_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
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

        String mVehicleModelName = mUtil.getVehicleModelName();
        int screenSize = getScreenSize();
        mLogUtility.debug(DealerModeLogIds.DEALER_MODE_MAIN_MODEL_INITIALIZE_SCREEN_SIZE,
                " ScreenSize " + screenSize + " mVehicleModelName " + mVehicleModelName);
        if (mVehicleModelName
                .equals(DealerModeServiceConstants.VehicleModel.VEHICLE_DS)
                && screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            if (!mTuneKnobSubscribed) {
                final KeyPriorityPair backKey = new KeyPriorityPair();
                backKey.setKeyCode(EKey.BACK);
                backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);
                mExtKeyManager = ExternalInputKeyManager.getInstance();
                // Registering all the key events to external input key library.
                if (mExtKeyManager != null) {
                    mLogUtility.info(DealerModeLogIds.DEALER_MODE_SUBSCRIBE_EXT_KEY_SRV_CONNECTED,
                            "subscribeExternalKeyPress: EXTERNAL_KEY", "Back Subscribed");
                    mTuneKnobSubscribed = true;
                    int result = mExtKeyManager.subscribeKeyPress(backKey,
                            ExternalInputKeyServiceInterfaceManager.this);
                    mLogUtility.info(DealerModeLogIds.DEALER_MODE_SUBSCRIBE_EXT_KEY_RESULT,
                            "Back Button sub result" + result);
                } else {
                    mLogUtility.warn(DealerModeLogIds.DEALER_MODE_SUBSCRIBE_EXT_KEY_MNGR_NULL);
                }
            } else {
                mLogUtility.info(DealerModeLogIds.DEALER_MODE_SUBSCRIBE_EXT_KEY_DONE);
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
            mLogUtility.info(DealerModeLogIds.DEALER_MODE_UNSUBSCRIBE_EXT_KEY_SRV_CONNECTED,
                    "unSubscribeExternalKeyPress: EXTERNAL_KEY", "Back Button unSubscribed");
            mExtKeyManager.unsubscribeKeyPress(EKey.BACK, this);

        } else {
            mLogUtility.warn(DealerModeLogIds.DEALER_MODE_UNSUBSCRIBE_EXT_KEY_MNGR_NULL);
        }
        TraceLog.exitLog();
    }




    @Override
    public void onKeyCB(int key, int value, int priority) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(DealerModeLogIds.DEALER_MODE_EXT_KEY_DATA,
                new Integer[]{key, value, priority});
        if (key == EKey.BACK && (value == EKeyAction.SHORT_PRESS || value == EKeyAction.LONG_PRESS)) {
            mChangedDealerModeId.setPropertyData(DealerModeHmiConstants.BACK_KEY_PRESS);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onKeyLongPressCB(int i) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief     Listener method for getting external input short key press notifications.
     * @param     key : Pressed key name.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyShortPressCB(int key) throws RemoteException {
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

}
