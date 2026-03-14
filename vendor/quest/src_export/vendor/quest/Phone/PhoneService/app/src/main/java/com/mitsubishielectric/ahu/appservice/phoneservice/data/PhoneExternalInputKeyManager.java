/**
 * @file        PhoneExternalInputKeyManager.java
 * @brief       This file contains the methods to interact with the external input key manager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Tony
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * This class is used to interact with the external input key service
 */
public class PhoneExternalInputKeyManager {

    /**
     * Constant to denote instance is null
     */
    private static final String INSTANCE_IS_NULL = "instance is null";

    /**
     * Constant value for Tracelog.
     */
    private static final String UNSUBSCRIBE_KEYPRESS = "unsubscribeKeyPress called for ";

    /**
     * Constant value for Tracelog.
     */
    private static final String LOG_UNSUBSCRIBE_KEYTYPE = "Unsubscribe called for keyType : ";

    /**
     * Singleton instance of PhoneExternalInputKeyManager
     */
    private static PhoneExternalInputKeyManager sInstance;

    /**
     * Instance of PhoneHardkeySubscribeManager.
     */
    public PhoneHardkeySubscribeManager mPhoneHardkeySubscribeManager;

    /**
     * Hash map to keep external key runnable for short press
     */
    HashMap<Integer, HardKeyData> mShortPressHardKeyRunableHashMap = new HashMap<>();

    /**
     * Hash map to keep external key runnable for long press
     */
    HashMap<Integer, HardKeyData> mLongPressHardKeyRunableHashMap = new HashMap<>();

    /**
     * variable to store Connected Device List
     */
    List<DeviceData> mConnectedDeviceList = new ArrayList<>();

    /**
     * Saves the Context.
     */
    private Context mContext = null;

    /**
     * Variable to keep instance of handler thread for registering external input keys
     */
    private HandlerThread mHardKeyHandlerThread;

    /**
     * Variable to keep instance of handler for registering external input keys
     */
    private Handler mHardKeyHandler;

    /**
     * instance of Cyclic Log
     */
    private  LogUtility mLogerInstance;

    /**
     * Instance of ExternalInputKeyListener for listening to the callbacks from external input key
     * service
     */
    private final ExternalInputKeyListener mKeyListener = new ExternalInputKeyListener();

    /**
     * Instance of IHardKeyListener for notify the key press events
     */
    private IHardKeyListener mListener;

    /**
     * Instance of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mInstance;

    /**
     * variable for storing  whether tune knob is subscribed or not.
     */
    private boolean mTuneKnobSubscribed = false;

    /**
     * Boolean variable to store projection status;
     */
    private boolean mIsAnyProjectionActive;

    /**
     * Integer variable to store priority of tune scroll;
     */
    private int mTuneKnobSubscribePriority;

    /**
     * String variable to store vehicle model
     */
    private String mVehicleModel;

    /**
     * variable to store proxy navi precence enabled status
     */
    private boolean mIsProxiNaviPresenceEnabled;

    /**
     * variable to store call/vr active status
     */
    private boolean mIsCallOrVrActive;

    /**
     * Default constructor of PhoneExternalInputKeyManager.
     */
    private PhoneExternalInputKeyManager(Context context) {
        if (context != null) {
            mContext = context;
        }
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mPhoneHardkeySubscribeManager = new PhoneHardkeyState();
        mInstance = ExternalInputKeyManager.getInstance();
        mVehicleModel = PhoneServiceUtilities.getVehicleInfo();
        /*CACAQ-13783:Handler thread is created to run subscribe process in background*/
        mHardKeyHandlerThread = new HandlerThread(PhoneServiceConstants.HANDLER_TAG,
                Process.THREAD_PRIORITY_BACKGROUND);
        mHardKeyHandlerThread.start();
        mHardKeyHandler = new Handler(mHardKeyHandlerThread.getLooper());
    }

    /**
     * @brief To get the instance of PhoneExternalInputKeyManager
     * @return PhoneExternalInputKeyManager : PhoneAudioManager instance
     */
    public static synchronized PhoneExternalInputKeyManager getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PhoneExternalInputKeyManager(context);
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Function to set the IHardKeyListener implemented class instance
     * @param listener : IHardKeyListener instance
     */
    public void setHardKeyListener(IHardKeyListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register  hard key listeners when hfp is connected.
     */
    public void registerHardKeyInputs() {
        TraceLog.entryLog();
        if (mInstance != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "registring hard keys");
            mPhoneHardkeySubscribeManager.subscribe(PhoneServiceConstants.KEY_TYPE_TEL,
                    PhoneServiceConstants.PRIORITY_WHEN_BT_CONNECTED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "vehiclemodel " + notifyVehicleInfo());
            mLogerInstance.info(PhoneServiceLogIds.REGISTER_HARD_KEYS_VEHICLE_MODEL, notifyVehicleInfo());
            if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.HDCC)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)) {
                mPhoneHardkeySubscribeManager.subscribe(PhoneServiceConstants.KEY_TYPE_PHONE,
                            PhoneServiceConstants.PRIORITY_WHEN_BT_CONNECTED);
            }
            //VR is subscribed only if vehicle model is not WL
            if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                    || (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                    && mIsProxiNaviPresenceEnabled)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.ARGOX)
                    || PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "registerHardkeyInput DUV COMPASS Navi VR subscribe");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "registerHardKeyInputs_subscribeSharedKey_vr_hybridKeyDefault");
                //CACSS-14069 :Subscription of Hybrid key for alexa installed, when key type is VR
                subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR,
                        PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT);
                mLogerInstance.info(PhoneServiceLogIds.PS_REGISTER_HARD_KEY_DUV_VR_SUBSCRIBE,
                        "DUV registerHardkey VR subscribed");
            } else if (!notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.WL)
                    && !PhoneServiceUtilities.isDtOrHdccVariant(mContext)
                    && !PhoneServiceUtilities.isDt25Variant(mContext)) {
                mPhoneHardkeySubscribeManager.subscribe(PhoneServiceConstants.KEY_TYPE_VR,
                        PhoneServiceConstants.PRIORITY_WHEN_BT_CONNECTED);
            } else if (PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                    || PhoneServiceUtilities.isDt25AlexaVariant(mContext)) {
                //Logic for Hybrid
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "registerHardKeyInputs_subscribeSharedKey_tel_hybridKeyDefault");
                subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_TEL,
                        PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PEIKM_NO_VR_SUBCRIBE);
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INSTANCE_NULL,
                    "PhoneExternalInputKeyManager registerHardKeyInputs " + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register  vr long press for ToroMCA/Renegade.
     */
    private void registerVrLongPress() {
        TraceLog.entryLog();
        if (mInstance != null) {
            if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                    || (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                    && mIsProxiNaviPresenceEnabled)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.ARGOX)
                    || (PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext))) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DUV registerVrLongPress VR sub");
                mLogerInstance.info(PhoneServiceLogIds.PS_REGISTER_VR_LONG_PRESS_DUV_SUBSCRIBE,
                        "DUV registerVrLongPress VR sub");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "registerVrLongPress_subscribeSharedKey_vr_hybridKeyDefault");
                subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR,
                        PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT);
            } else if (PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                    || PhoneServiceUtilities.isDt25AlexaVariant(mContext)) {
                //Logic for Hybrid
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "registerVrLongPress_subscribeSharedKey_tel_hybridKeyDefault");
                subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_TEL,
                        PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PS_NO_VR_SUBCRIBE_FOR_WL);
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INSTANCE_NULL,
                    "PhoneExternalInputKeyManager registerHardKeyInputs " + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, INSTANCE_IS_NULL);
        }

        TraceLog.exitLog();

    }

    /**
     * @brief Function to subscribe media swc keys while in call/VR.
     */
    public void subscribeMediaSwcKeys() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "subscribeMediaSwcKeys");
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REGISTER_MEDIA_SWC_KEYS,
                "subscribeMediaSwcKeys");
        mPhoneHardkeySubscribeManager.subscribe(PhoneServiceConstants.KEY_TYPE_MEDIA_SWC,
                EKeyPriority.PRIORITY_INTERRUPT);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to subscribe phone swc keys while in call/VR.
     */
    public void subscribePhoneVrKeys() {
        TraceLog.entryLog();
        if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                || (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                && mIsProxiNaviPresenceEnabled)
                || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.ARGOX)
                || (PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext))) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "subscribePhoneVrKeys VR");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "subscribePhoneVrKeys_subscribeSharedKey_vr_vrKeyPressed");
            subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR,
                    PhoneServiceConstants.PRIORITY_WHEN_VR_KEY_PRESSED);
            mLogerInstance.info(PhoneServiceLogIds.PS_PHONE_VR_KEYS_SUBSCRIBE_DUV,
                    "subscribePhoneVrKeys VR");
        } else if (PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                || PhoneServiceUtilities.isDt25AlexaVariant(mContext)) {
            //Logic for Hybrid
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "subscribePhoneVrKeys_subscribeSharedKey_tel_callActive");
            subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_TEL,
                    PhoneServiceConstants.PRIORITY_WHEN_CALL_ACTIVE);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PEIKM_SUBSCRIBE_VR_SHORT_PRESS_NOT_DUV_ARGOX_RENEGADE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unsubscribe media swc keys while in call/VR.
     */
    public void unsubscribeMediaSwcKeys() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribeMediaSwcKeys");
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UNREGISTER_MEDIA_SWC_KEYS,
                "unsubscribeMediaSwcKeys");
        mPhoneHardkeySubscribeManager.unsubscribe(PhoneServiceConstants.KEY_TYPE_MEDIA_SWC);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unsubscribe phone swc keys while in call/VR.
     */
    public void unsubscribePhoneVrKeys() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribePhoneVrKeys");
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UNREGISTER_PHONE_VR_KEYS,
                "unsubscribePhoneVRKeys");
        //Unsubscribe of current key and subscribe for new key is handled inside this method.
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "unsubscribePhoneVrKeys_subscribeSharedKey_vr_hybridKeyDefault");
        subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR,
                PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unsubscribe phone swc keys while in call/VR.
     */
    public void unsubscribePhonePickUpKeys() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribePhoneVrKeys");
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UNREGISTER_PHONE_PICKUP_KEYS,
                "unsubscribePhoneVRKeys");
        //Unsubscribe of current key and subscribe for new key is handled inside this method.
        boolean isCallActive = PhoneServiceManager.getInstance(mContext).isCallAvailable();
        if ((PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                || PhoneServiceUtilities.isDt25AlexaVariant(mContext)) && !isCallActive) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "unsubscribePhonePickUpKeys_subscribeSharedKey_tel_hybridKeyDefault");
            subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_TEL,
                    PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register media hard key listeners when call is connected.
     */
    public void registerMediaHardKeyInputs() {
        TraceLog.entryLog();
        if (mInstance != null) {
            mPhoneHardkeySubscribeManager.subscribe(PhoneServiceConstants.KEY_TYPE_MEDIA,
                    EKeyPriority.PRIORITY_FOREGROUND);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INSTANCE_NULL,
                    "PhoneExternalInputKeyManager registerMediaHardKeyInputs " + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister hard key listeners
     */
    public void unregisterHardKeyInputs() {
        TraceLog.entryLog();
        if (mInstance != null) {
            String vehicleInfo = notifyVehicleInfo();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Vehicle Model " + vehicleInfo);
            if (!(vehicleInfo.equals(PhoneServiceConstants.VehicleModel.DUV)
                    || vehicleInfo.equals(PhoneServiceConstants.VehicleModel.COMPASS)
                    || vehicleInfo.equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA))) {
                //Need to unsubscribe if vehicle model is not DUV/MX.
                //HDCC/DT will satisfy here. Needed for Hangup
                mPhoneHardkeySubscribeManager.unsubscribe(PhoneServiceConstants.KEY_TYPE_TEL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribe KEY_TYPE TEL");
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Vehicle is not DUV or COMPASS");
            }
            if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.HDCC)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)) {
                mPhoneHardkeySubscribeManager.unsubscribe(PhoneServiceConstants.KEY_TYPE_PHONE);
            }
            //VR is unsubscribed from PEIKM::unsubcribe() only if vehicle model is not WL & DT/HDCC
            // & DT25 & DT/HDCC/RU alexa variant & DT/HDCC hybrid alexa variant & DT25 alexa variant
            if (!(vehicleInfo.equals(PhoneServiceConstants.VehicleModel.WL))
                    && !(PhoneServiceUtilities.isDtOrHdccVariant(mContext))
                    && !(PhoneServiceUtilities.isDt25Variant(mContext))
                    && !PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext)
                    && !PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                    && !PhoneServiceUtilities.isDt25AlexaVariant(mContext)) {
                mPhoneHardkeySubscribeManager.unsubscribe(PhoneServiceConstants.KEY_TYPE_VR);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "UNSUBSCRIBE NEW VR ");
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_PEIKM_UNREGISTER_HARDKEY_INSTANCE_NULL,
                    "PhoneExternalInputKeyManager unregisterHardKeyInputs" + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used update vr long press subscription for ToroMCA/Renegade
     */
    public void updateVrLongPressSubscription() {
        TraceLog.entryLog();
        if (mIsAnyProjectionActive) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  "Projection is active - unsubscribing vr long press");
            unregisterVrLongPress();
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  "Projection is not active - subscribing vr long press");
            registerVrLongPress();
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Function to unregister  vr long press for ToroMCA/Renegade.
     */
    private void unregisterVrLongPress() {
        TraceLog.entryLog();
        if (mInstance != null) {
            if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                    || (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                    && mIsProxiNaviPresenceEnabled)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.ARGOX)
                    || (PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext))) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  "unregisterVrLongPress1");
                mLogerInstance.info(PhoneServiceLogIds.PS_UNREGISTER_PHONE_VR_LONG_PRESS,
                        "unregisterVrLongPress1");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "unregisterVrLongPress_unsubscribeSharedKey_vr");
                unsubscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR);
            } else if (PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                    || PhoneServiceUtilities.isDt25AlexaVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "unregisterVrLongPress_unsubscribeSharedKey_tel");
                unsubscribeSharedKey(PhoneServiceConstants.KEY_TYPE_TEL);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PEIKM_UNREGISTER_VR_LONG_PRESS_NOT_DUV_ARGOX_RENEGADE);
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_PEIKM_UNREGISTER_HARDKEY_INSTANCE_NULL,
                    "PhoneExternalInputKeyManager unregisterHardKeyInputs" + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  INSTANCE_IS_NULL);

        }

        TraceLog.exitLog();
    }


    /**
     * @brief Function to unregister media hard key listeners
     */
    public void unregisterMediaHardKeyInputs() {
        TraceLog.entryLog();
        if (mInstance != null) {
            mPhoneHardkeySubscribeManager.unsubscribe(PhoneServiceConstants.KEY_TYPE_MEDIA);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_PEIKM_UNREGISTER_HARDKEY_INSTANCE_NULL,
                    "PhoneExternalInputKeyManager unregisterMediaHardKeyInputs" + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister hard key listeners
     */
    public void unregisterTelKeyInputs() {
        TraceLog.entryLog();
        mInstance = ExternalInputKeyManager.getInstance();
        if (mInstance != null) {
            mInstance.unsubscribeAllKeys();
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_PEIKM_UNREGISTER_TELKEY_INPUTS_INSTANCE_NULL,
                    "unregisterTelKeyInputs" + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register back hard key button
     */
    public void subscribeBackButtonHk() {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_PEIKM_SUBSCRIBE_BACK_HARD_KEY);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "subscribeBackButtonHk");
        if (mInstance != null) {
            mPhoneHardkeySubscribeManager.subscribe(PhoneServiceConstants.KEY_TYPE_BACK_HK,
                    EKeyPriority.PRIORITY_FOREGROUND);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_PEIKM_SUBSCRIBE_BACK_HARDKEY_INSTANCE_NULL,
                    "subscribeBackButtonHk" + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to un subscribe back hard key button
     */
    public void unSubscribeButtonHk() {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_PEIKM_UNSUBSCRIBE_BACK_HARD_KEY);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unSubscribeButtonHk");
        if (mInstance != null) {
            mPhoneHardkeySubscribeManager.unsubscribe(PhoneServiceConstants.KEY_TYPE_BACK_HK);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_PEIKM_UNSUBSCRIBE_BACK_HARDKEY_INSTANCE_NULL,
                    "unSubscribeButtonHk" + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set caller VR active status
     * @param status : vr active status when in call
     */
    public void setCallVrActiveStatus(boolean status) {
        TraceLog.entryLog();
        mIsCallOrVrActive = status;
        mLogerInstance.info(PhoneServiceLogIds.PS_CALL_VR_STATUS, mIsCallOrVrActive);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call VR active status "
                + mIsCallOrVrActive);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register tune knob scroll listeners
     * @param priority : Priority for tune scroll
     */
    public void registerTuneKnobScroll(int priority) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_TUNE_SCROLL, EKey.TUNE_SCROLL,
                "TUNE_SCROLL " + EKey.TUNE_SCROLL);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "TUNE_SCROLL "
                + EKey.TUNE_SCROLL);
        //Subscribe Tune scroll when call is active at 50 or 64 , when no call
        if (getTuneSubscriptionPriority() == PhoneServiceConstants.INVALID_PRIORITY
                || getTuneSubscriptionPriority() != PhoneServiceConstants.TUNE_KNOB_PHONE_PRIORITY) {
            setTuneSubscriptionPriority(priority);
            KeyPriorityPair tuneScroll = new KeyPriorityPair();
            tuneScroll.setKeyCode(EKey.TUNE_SCROLL);
            tuneScroll.setKeyPrio(priority);
            KeyPriorityPair browseEnter = new KeyPriorityPair();
            browseEnter.setKeyCode(EKey.BROWSE_ENTER);
            browseEnter.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);
            //CACDF-33371 : request subscribe until success is gained.
            mTuneKnobSubscribed = true;
            Thread subscribeTuneKnobThread = new Thread(new Runnable() {

                /**
                 * @brief Overridden method to request tune knob subscription.
                 */
                @Override
                public void run() {
                    int result = PhoneServiceConstants.COUNT_ZERO;
                    do {
                        if (mInstance != null) {
                            result = mInstance.subscribeKeyPress(tuneScroll, mKeyListener);
                            //Browse Enter works with HMI in foreground
                            if (priority != PhoneServiceConstants.TUNE_KNOB_CALL_PRIORITY) {
                                mInstance.subscribeKeyPress(browseEnter, mKeyListener);
                            }
                        } else {
                            mLogerInstance.warn(PhoneServiceLogIds.PS_PEIKM_REGISTER_TUNE_KNOB_SCROLL_INSTANCE_NULL,
                                    "registerTuneKnobScroll" + INSTANCE_IS_NULL);
                            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,  INSTANCE_IS_NULL);
                        }
                    } while (result != PhoneServiceConstants.COUNT_ZERO && mTuneKnobSubscribed);
                    mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REGISTER_THREAD_COMPLETE, result);
                }
            });
            subscribeTuneKnobThread.start();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister tune knob scroll listeners
     * @param priority : Priority for tune scroll
     */
    public void unregisterTuneKnobScroll(int priority) {
        TraceLog.entryLog();
        mTuneKnobSubscribed = false;
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UN_REGISTER_TUNE_SCROLL);
        mLogerInstance.info(PhoneServiceLogIds.PS_TUNE_SCROLL_CALL_OR_VR_ACTIVE, mIsCallOrVrActive);
        if (mInstance != null) {
            //Unsubscribe tune scroll when moving to other module
            if (priority == PhoneServiceConstants.TUNE_KNOB_PHONE_PRIORITY
                    || (priority == PhoneServiceConstants.TUNE_KNOB_CALL_PRIORITY
                    && getTuneSubscriptionPriority() != PhoneServiceConstants.TUNE_KNOB_PHONE_PRIORITY)) {
                setTuneSubscriptionPriority(PhoneServiceConstants.INVALID_VALUE);
                mInstance.unsubscribeKeyPress(EKey.TUNE_SCROLL, mKeyListener);
                if (mIsCallOrVrActive) {
                    registerTuneKnobScroll(PhoneServiceConstants.TUNE_KNOB_CALL_PRIORITY);
                }
            } else {
                mLogerInstance.info(PhoneServiceLogIds.PS_TUNE_SCROLL_NOT_UNSUBSCRIBED);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Tune scroll Not Subscribed" + priority);
            }
            //unsubscribe browse enter when moving to other module, if not in call priority
            if (priority != PhoneServiceConstants.TUNE_KNOB_CALL_PRIORITY) {
                mInstance.unsubscribeKeyPress(EKey.BROWSE_ENTER, mKeyListener);
            } else {
                //do nothing
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_PEIKM_UNREGISTER_TUNE_KNOB_SCROLL_INSTANCE_NULL,
                    "unregisterTuneKnobScroll" + INSTANCE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set active projection status
     * @param anyProjectionActive : projection status
     */
    public void setActiveProjectionStatus(boolean anyProjectionActive) {
        TraceLog.entryLog();
        mIsAnyProjectionActive = anyProjectionActive;
        mLogerInstance.info(PhoneServiceLogIds.PHONE_ANY_PROJECTION_ACTIVE_STATUS,
                "mIsAnyProjectionActive " + mIsAnyProjectionActive);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mIsAnyProjectionActive " + mIsAnyProjectionActive);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set setTuneSubscriptionPriority
     * @param priority : Priority for tune scroll
     */
    public void setTuneSubscriptionPriority(int priority) {
        TraceLog.entryLog();
        mTuneKnobSubscribePriority = priority;
        mLogerInstance.info(PhoneServiceLogIds.PS_TUNE_SCROLL_SET_PRIORITY,
                "mTuneKnobSubscribePriority " + mTuneKnobSubscribePriority);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mTuneKnobSubscribePriority " + mTuneKnobSubscribePriority);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set getTuneSubscriptionPriority
     * @return int : subscription priority for tune knob.
     */
    public int getTuneSubscriptionPriority() {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_TUNE_SCROLL_GET_PRIORITY,
                "mTuneKnobSubscribePriority " + mTuneKnobSubscribePriority);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mTuneKnobSubscribePriority " + mTuneKnobSubscribePriority);
        TraceLog.exitLog();
        return mTuneKnobSubscribePriority;
    }

    /**
     * @brief Function used to unSubscribe VrKey
     */
    public void unSubscribeVrKey() {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PEIKM: unSubscribeVrKey");
        removeShortHardKeyPressRunnable(EKey.VOICE_RECOGNITION);
        mInstance.unsubscribeKeyPress(EKey.VOICE_RECOGNITION, mKeyListener);
        mPhoneHardkeySubscribeManager.setVrSubscriptionPriority(PhoneServiceConstants.INVALID_PRIORITY);
    }

    /**
     * @brief Function used to unSubscribe PickUpKey
     */
    public void unSubscribePickUpKey() {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PEIKM: unSubscribePickUpKey");
        removeShortHardKeyPressRunnable(EKey.PHONE_ANSWER);
        mInstance.unsubscribeKeyPress(EKey.PHONE_ANSWER, mKeyListener);
        mPhoneHardkeySubscribeManager.setPickUpHybridSubscriptionPriority(PhoneServiceConstants.INVALID_PRIORITY);
    }

    /**
     * Implementation of IExternalInputKeyServiceListener.stub
     */
    private class ExternalInputKeyListener extends IExternalInputKeyServiceListener.Stub {

        /**
         * @brief Function invoked when a hard key is pressed
         * @param key      : key pressed
         * @param action   : value
         * @param priority : Priority of the key
         */
        @Override
        public void onKeyCB(int key, int action, int priority) {
            TraceLog.entryLog();
            mLogerInstance.info(PhoneServiceLogIds.PS_PEIKM_ON_KEY_CB, new Integer[]{key, action, priority});
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "key " + key + " action " + action
                    + " priority " + priority);
            if (mListener != null) {
                switch (key) {
                    case EKey.PHONE_ANSWER:
                    case EKey.PHONE_HANGUP:
                    case EKey.VOICE_RECOGNITION:
                    case EKey.OK:
                    case EKey.BACK:
                    case EKey.PHONE:
                        mListener.onHardKeyPress(key, action, true);
                        break;

                    case EKey.TUNE_SCROLL:
                        mListener.onTuneKnobScroll(key, action);
                        break;

                    case EKey.BROWSE_ENTER:
                        if (action == EKeyAction.PRESS) {
                            mListener.onTuneKnobBrowseEnter(key);
                        }
                        break;
                    default:
                        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_INVALID_KEY,
                                "PhoneExternalInputKeyManager onKeyCB Invalid key");
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Invalid key");
                        break;
                }
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_MLISTENER_IS_NULL,
                        "PhoneExternalInputKeyManager onKeyCB  mListener is NULL");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mListener is NULL");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Function invoked when a hard key is pressed
         * @param key : key pressed
         */
        @Override
        public void onKeyLongPressCB(int key) {
            TraceLog.entryLog();
            mLogerInstance.info(PhoneServiceLogIds.PS_PEIKM_ON_KEY_LONG_PRESS_KEY, key,
                    "key " + key);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "PEIKM_onKeyLongPressCB_key:" + key);
            int action = EKeyAction.LONG_PRESS;
            if (mListener != null) {
                mListener.onHardKeyPress(key, action, false);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PS_PEIKM_ON_KEY_LONG_PRESS_MLISTENER_IS_NULL,
                        "PhoneExternalInputKeyManager onKeyLongPressCB mListener is NULL");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mListener is NULL");
            }
            TraceLog.exitLog();
        }

        @Override
        public void onKeyShortPressCB(int key) {

        }
    }

    /**
     * Listener interface to be implemented for key press notifications
     */
    public interface IHardKeyListener {

        /**
         * @brief Function is invoked when a hard key is pressed
         * @param key : key pressed
         * @param action : action performed.
         * @param isShortPressSubscribed : true if shortpress subscribed else false
         */
        void onHardKeyPress(int key, int action, boolean isShortPressSubscribed);

        /**
         * @brief Function invoked on scrolling a tune knob.
         * @param key   : key pressed
         * @param value : value
         */
        void onTuneKnobScroll(int key, int value);

        /**
         * @brief Function invoked on pressing a tune knob browse enter key.
         * @param key   : key pressed
         */
        void onTuneKnobBrowseEnter(int key);
    }

    /**
     * This class is used to set subscription priority for VR and Tel keys.
     */
    class PhoneHardkeyState extends PhoneHardkeySubscribeManager {

        /**
         * Method to get Phone subscription priority.
         */
        @Override
        int getPhoneSubscriptionPriority() {
            return PhoneHardkeySubscribeManager.sPhoneSubscriptionPriority;
        }

        /**
         * @brief Method to set Phone subscription priority.
         * @param phoneSubscriptionPriority : Subscription Priority
         */
        @Override
        void setPhoneSubscriptionPriority(int phoneSubscriptionPriority) {
            PhoneHardkeySubscribeManager.sPhoneSubscriptionPriority = phoneSubscriptionPriority;
        }

        /**
         * @brief Method to get VR subscription priority.
         */
        @Override
        int getVrSubscriptionPriority() {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "PEIKM_getVrSubscriptionPriority "
                            + PhoneHardkeySubscribeManager.sVrSubscriptionPriority);
            return PhoneHardkeySubscribeManager.sVrSubscriptionPriority;
        }

        /**
         * @brief Method to set VR subscription priority.
         */
        @Override
        void setVrSubscriptionPriority(int isVrPrioritySubscribed) {
            PhoneHardkeySubscribeManager.sVrSubscriptionPriority = isVrPrioritySubscribed;
        }

        /**
         * @brief Method to get Tel subscription priority.
         */
        @Override
        int getTelSubscriptionPriority() {
            return sTelSubscriptionPriority;
        }

        /**
         * @brief Method to set Tel subscription priority.
         */
        @Override
        void setTelSubscriptionPriority(int isTelPrioritySubscribed) {
            mLogerInstance.info(PhoneServiceLogIds.PEIKM_SET_TEL_SUBSCRIPTION_PRIORITY, isTelPrioritySubscribed);
            sTelSubscriptionPriority = isTelPrioritySubscribed;
        }

        /**
         * @brief Method to get Tel subscription priority.
         * @return int : subscription priority for Hybrid Pickup key.
         */
        @Override
        int getPickUpHybridSubscriptionPriority() {
            return sPickUpSubscriptionPriority;
        }

        /**
         * @brief Method to set Tel subscription priority.
         * @param pickUpHybridSubscriptionPriority : subscription priority for tel.
         */
        @Override
        void setPickUpHybridSubscriptionPriority(int pickUpHybridSubscriptionPriority) {
            mLogerInstance.info(PhoneServiceLogIds.PEIKM_SET_TEL_HYBRID_SUBSCRIPTION_PRIORITY,
                    pickUpHybridSubscriptionPriority);
            sPickUpSubscriptionPriority = pickUpHybridSubscriptionPriority;
        }

        /**
         * @brief Method to get media subscription priority.
         * @return int : subscription priority for left,right,ok keys.
         */
        @Override
        int getMediaKeySubscriptionPriority() {
            return sMediaSubscriptionPriority;
        }

        /**
         * @brief Method to set media subscription priority.
         * @param isMediaPrioritySubscribed : subscription priority for left,right,ok keys.
         */
        @Override
        void setMediaKeySubscriptionPriority(int isMediaPrioritySubscribed) {
            sMediaSubscriptionPriority = isMediaPrioritySubscribed;
        }

        /**
         * @brief Method to subscribe keys with priority.
         */
        @Override
        void subscribe(int keyType, int priority) {
            mLogerInstance.info(PhoneServiceLogIds.PS_PH_EXT_IP_KEY_MANAGER_SUBSCRIBE,
                    new Integer[]{keyType, priority});
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "keyType : " + keyType
                    + " priority : " + priority);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "subscribing");
            if (keyType == PhoneServiceConstants.KEY_TYPE_TEL) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "TelSubscription_Subscribe " + mPhoneHardkeySubscribeManager.getTelSubscriptionPriority());
                if (priority != mPhoneHardkeySubscribeManager.getTelSubscriptionPriority()) {
                    if (mPhoneHardkeySubscribeManager.getTelSubscriptionPriority()
                            != PhoneServiceConstants.INVALID_PRIORITY) {
                        mLogerInstance.info(PhoneServiceLogIds.PS_PH_EXT_IP_KM_SUB_UNSUB_CALLED_FOR,
                                keyType);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                LOG_UNSUBSCRIBE_KEYTYPE + keyType);
                        unsubscribe(keyType);
                    }
                    if (!(notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                            || PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                            || PhoneServiceUtilities.isDt25AlexaVariant(mContext))) {
                        KeyPriorityPair answerKey = new KeyPriorityPair();
                        answerKey.setKeyCode(EKey.PHONE_ANSWER);
                        answerKey.setKeyPrio(priority);
                        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PHONE_ANSWER, answerKey.getKeyPrio());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PHONE_ANSWER "
                                + EKey.PHONE_ANSWER + answerKey.getKeyPrio());
                        mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.PHONE_ANSWER,
                                new HardkeyRetryAction(EKey.PHONE_ANSWER, answerKey),
                                PhoneServiceConstants.TASK_SUBSCRIBE)));
                    }
                    // Registering hangup key with priority 100 when atleast one device is connected.
                    KeyPriorityPair hangupKey = new KeyPriorityPair();
                    hangupKey.setKeyCode(EKey.PHONE_HANGUP);
                    hangupKey.setKeyPrio(priority);

                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_SUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_START);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "subscribeKeyPress called for answerKey and hangupKey - Start");
                    /*CACAQ-13783:subscribe process is called in background and map updated*/
                    mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.PHONE_HANGUP,
                            new HardkeyRetryAction(EKey.PHONE_HANGUP, hangupKey),
                            PhoneServiceConstants.TASK_SUBSCRIBE)));
                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_SUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_END);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "subscribeKeyPress called for answerKey and hangupKey - End");

                    mPhoneHardkeySubscribeManager.setTelSubscriptionPriority(priority);

                } else {
                    mLogerInstance.warn(PhoneServiceLogIds.PEIKM_PHS_SUBSCRIBE_IGNORED_PRIORITY_ALREADY_USED);
                }
            } else if (keyType == PhoneServiceConstants.KEY_TYPE_VR) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "key type vr");
                if (priority != mPhoneHardkeySubscribeManager.getVrSubscriptionPriority()) {
                    if (mPhoneHardkeySubscribeManager.getVrSubscriptionPriority()
                            != PhoneServiceConstants.INVALID_PRIORITY) {
                        mLogerInstance.info(PhoneServiceLogIds.PS_PH_EXT_IP_KM_SUB_UNSUB_CALLED_FOR,
                                keyType);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                LOG_UNSUBSCRIBE_KEYTYPE + keyType);
                        unsubscribe(keyType);
                    }
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Subscribing VR key for All");
                    // Registering voice key with priority 100 when atleast one device is connected.
                    KeyPriorityPair voiceRecognition = new KeyPriorityPair();
                    voiceRecognition.setKeyCode(EKey.VOICE_RECOGNITION);
                    voiceRecognition.setKeyPrio(priority);
                    mLogerInstance.info(PhoneServiceLogIds
                            .PHONE_SERVICE_VOICE_RECOGNIZATION, EKey.VOICE_RECOGNITION);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VOICE_RECOGNITION SUBSCRIBED"
                            + " FOR KEY " + EKey.VOICE_RECOGNITION + " WITH PRIORITY "
                            + voiceRecognition.getKeyPrio());
                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_SUBSCRIBE_SUB_KEY_PRESS_CALLED_FOR_VR_START);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "subscribeKeyPress called for VR - Start");
                    mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.VOICE_RECOGNITION,
                            new HardkeyRetryAction(EKey.VOICE_RECOGNITION, voiceRecognition),
                            PhoneServiceConstants.TASK_SUBSCRIBE)));
                    mPhoneHardkeySubscribeManager.setVrSubscriptionPriority(priority);


                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_SUBSCRIBE_SUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_END);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "subscribeKeyPress called for VR - End");

                }
            } else if (keyType == PhoneServiceConstants.KEY_TYPE_MEDIA) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "subscribeKeyPress called for OK -RIGHT and LEFT");
                if (priority != mPhoneHardkeySubscribeManager.getMediaKeySubscriptionPriority()) {
                    if (mPhoneHardkeySubscribeManager.getMediaKeySubscriptionPriority()
                            != PhoneServiceConstants.INVALID_PRIORITY) {
                        unsubscribe(keyType);
                        mLogerInstance.info(PhoneServiceLogIds.PS_PH_EXT_IP_KM_SUB_UNSUB_CALLED_FOR,
                                keyType);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                LOG_UNSUBSCRIBE_KEYTYPE + keyType);
                    }

                    //Registering the left key with priority FOREGROUND.
                    KeyPriorityPair leftKey = new KeyPriorityPair();
                    leftKey.setKeyCode(EKey.LEFT);
                    leftKey.setKeyPrio(priority);

                    //Registering the right key with priority FOREGROUND.
                    KeyPriorityPair rightKey = new KeyPriorityPair();
                    rightKey.setKeyCode(EKey.RIGHT);
                    rightKey.setKeyPrio(priority);

                    //Registering the ok key with priority FOREGROUND.
                    KeyPriorityPair okKey = new KeyPriorityPair();
                    okKey.setKeyCode(EKey.OK);
                    okKey.setKeyPrio(priority);

                    mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.LEFT,
                            new HardkeyRetryAction(EKey.LEFT, leftKey), PhoneServiceConstants.TASK_SUBSCRIBE)));
                    mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.RIGHT,
                            new HardkeyRetryAction(EKey.RIGHT, rightKey), PhoneServiceConstants.TASK_SUBSCRIBE)));
                    mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.OK, new
                            HardkeyRetryAction(EKey.OK, okKey), PhoneServiceConstants.TASK_SUBSCRIBE)));

                    mPhoneHardkeySubscribeManager.setMediaKeySubscriptionPriority(priority);

                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_SUBSCRIBE_KEY_PRESS_CALLED_FOR_MEDIA_KEYS);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "subscribeKeyPress called for LEFT,RIGHT and OK key");
                }
            } else if (keyType == PhoneServiceConstants.KEY_TYPE_MEDIA_SWC) {
                //Registering the SEEK_UP key with priority INTERRUPT.
                KeyPriorityPair seekUp = new KeyPriorityPair();
                seekUp.setKeyCode(EKey.SEEK_UP);
                seekUp.setKeyPrio(priority);

                //Registering the SEEK_DOWN key with priority INTERRUPT.
                KeyPriorityPair seekDown = new KeyPriorityPair();
                seekDown.setKeyCode(EKey.SEEK_DOWN);
                seekDown.setKeyPrio(priority);

                //Registering the PRESET key with priority INTERRUPT.
                KeyPriorityPair preset = new KeyPriorityPair();
                preset.setKeyCode(EKey.PRESET);
                preset.setKeyPrio(priority);

                //Registering the MODE key with priority INTERRUPT.
                KeyPriorityPair mode = new KeyPriorityPair();
                mode.setKeyCode(EKey.MODE_ADVANCE);
                mode.setKeyPrio(priority);

                mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.SEEK_UP,
                        new HardkeyRetryAction(EKey.SEEK_UP, seekUp), PhoneServiceConstants.TASK_SUBSCRIBE)));
                mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.SEEK_DOWN,
                        new HardkeyRetryAction(EKey.SEEK_DOWN, seekDown), PhoneServiceConstants.TASK_SUBSCRIBE)));
                mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.PRESET,
                        new HardkeyRetryAction(EKey.PRESET, preset), PhoneServiceConstants.TASK_SUBSCRIBE)));
                mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.MODE_ADVANCE,
                        new HardkeyRetryAction(EKey.MODE_ADVANCE, mode), PhoneServiceConstants.TASK_SUBSCRIBE)));

                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SUBSCRIBE_MEDIA_SWC_KEYS,
                        "subscribeKeyPress called for seekUp,seekDown,preset and mode key");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "subscribeKeyPress called for seekUp,seekDown,preset and mode key");
            } else if (keyType == PhoneServiceConstants.KEY_TYPE_BACK_HK) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "subscribeKeyPress called for Back Button");
                mLogerInstance.info(PhoneServiceLogIds.PS_PH_EXT_IP_KM_SUB_BACK_HARD_KEY);
                KeyPriorityPair backKey = new KeyPriorityPair();
                backKey.setKeyCode(EKey.BACK);
                backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);
                mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.BACK,
                        new HardkeyRetryAction(EKey.BACK, backKey), PhoneServiceConstants.TASK_SUBSCRIBE)));

            } else if (keyType == PhoneServiceConstants.KEY_TYPE_PHONE) {
                /*phone key is only avaialable for HDCC & DS variants*/
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.HDCC)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)) {
                    int phoneSubscriptionPriority = mPhoneHardkeySubscribeManager.getPhoneSubscriptionPriority();
                    if (priority != phoneSubscriptionPriority) {
                        /*Unsusbrcibe phone key if it is already subscribed another priority*/
                        if (phoneSubscriptionPriority != PhoneServiceConstants.INVALID_PRIORITY) {
                            mLogerInstance.info(PhoneServiceLogIds.PS_PH_EXT_PHONE_UNSUB_CALLED);
                            unsubscribe(keyType);
                        }

                        KeyPriorityPair phoneKeyPriorityPair = new KeyPriorityPair();
                        phoneKeyPriorityPair.setKeyCode(EKey.PHONE);
                        phoneKeyPriorityPair.setKeyPrio(priority);

                        mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.PHONE,
                                new HardkeyRetryAction(EKey.PHONE, phoneKeyPriorityPair),
                                PhoneServiceConstants.TASK_SUBSCRIBE)));
                        mPhoneHardkeySubscribeManager.setPhoneSubscriptionPriority(priority);
                    }
                } else {
                    mLogerInstance.info(PhoneServiceLogIds.PS_PH_EXT_PHONE_SUB_HDCC_DS_ELSE);
                }
            } else {
                //Do nothing.
            }
        }

        /**
         * @brief Method to unsubscribe keys with priority.
         */
        @Override
        void unsubscribe(int keyType) {
            mLogerInstance.info(PhoneServiceLogIds.PS_PH_EXT_IP_KEY_MANAGER_UNSUBSCRIBE, keyType);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "keyType : " + keyType);
            if (keyType == PhoneServiceConstants.KEY_TYPE_TEL) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "TelSubscriptionpriority " + mPhoneHardkeySubscribeManager.getTelSubscriptionPriority());
                if (mPhoneHardkeySubscribeManager.getTelSubscriptionPriority()
                        != PhoneServiceConstants.INVALID_PRIORITY) {
                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_UNSUB_UNSUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_START);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "unsubscribeKeyPress called for answerKey and hangupKey - Start");
                    if (!(notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                            || PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                            || PhoneServiceUtilities.isDt25AlexaVariant(mContext))) {
                        removeShortHardKeyPressRunnable(EKey.PHONE_ANSWER);
                        mLogerInstance.info(PhoneServiceLogIds.UNSUBSCRIBE_PHONE_ANSWER);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "unsubscribeKeyPress answerKey");
                        mInstance.unsubscribeKeyPress(EKey.PHONE_ANSWER, mKeyListener);
                    }
                    removeShortHardKeyPressRunnable(EKey.PHONE_HANGUP);
                    mInstance.unsubscribeKeyPress(EKey.PHONE_HANGUP, mKeyListener);
                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_UNSUB_UNSUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_END);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "unsubscribeKeyPress called for answerKey and hangupKey - End");
                    mPhoneHardkeySubscribeManager.setTelSubscriptionPriority(
                            PhoneServiceConstants.INVALID_PRIORITY);
                }
                //check if any connected device available
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "connectedDeviceList size :" + getConnectedDeviceList().size());
                mLogerInstance.info(PhoneServiceLogIds.CONN_DEV_SIZE, getConnectedDeviceList().size());
                //This will be called on boot up time or when there is no connected device.
                if (getConnectedDeviceList().isEmpty()
                        && !notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                        && !notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                        && !notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                        && !(PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext))
                        && !(PhoneServiceUtilities.isDt25AlexaVariant(mContext))) {
                    subscribeKey(EKey.PHONE_ANSWER, PhoneServiceConstants.PRIORITY_WHEN_BT_NOT_CONNECTED);
                }
            } else if (keyType == PhoneServiceConstants.KEY_TYPE_VR) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "VTSubscriptionpriority " + mPhoneHardkeySubscribeManager.getVrSubscriptionPriority());
                mLogerInstance.info(PhoneServiceLogIds.UNSUBSCRIBE_GET_VR_PRIORITY,
                        mPhoneHardkeySubscribeManager.getVrSubscriptionPriority());
                if (mPhoneHardkeySubscribeManager.getVrSubscriptionPriority()
                        != PhoneServiceConstants.INVALID_PRIORITY) {
                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_UNSUB_KEY_PRESS_CALLED_FOR_VR_START);
                    if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.HDCC)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)) {
                        /// VR LONG AND SHORT PRESS IS UNSUBSCRIBED HERE FOR HDCC & DS MODELS
                        removeShortHardKeyPressRunnable(EKey.VOICE_RECOGNITION);
                        mInstance.unsubscribeKeyPress(EKey.VOICE_RECOGNITION, mKeyListener);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "BTVR after unsubscribe VOICE_RECOGNITION");
                        removeShortHardKeyPressRunnable(EKey.VOICE_RECOGNITION);
                        mInstance.unsubscribeKeyPress(EKey.VOICE_RECOGNITION, mKeyListener);
                    }

                }
                if (getConnectedDeviceList().isEmpty()) {
                    /*If vehicle model is Renegade or Toro MCA if there is no phone available
                      if no projection available we have to subscribe VR long press
                     */
                    /*HDCC and DT will be set to 90 here*/
                    KeyPriorityPair voiceRecognition = new KeyPriorityPair();
                    voiceRecognition.setKeyCode(EKey.VOICE_RECOGNITION);
                    voiceRecognition.setKeyPrio(PhoneServiceConstants.PRIORITY_WHEN_BT_NOT_CONNECTED);
                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_UNSUB_SUB_KEY_PRESS_CALLED_FOR_VR_START);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            UNSUBSCRIBE_KEYPRESS
                                    + "VR key - Start");
                    mInstance.subscribeKeyPress(voiceRecognition, mKeyListener);
                    mLogerInstance.info(PhoneServiceLogIds
                            .PS_PH_EXT_IP_KM_UNSUB_SUB_KEY_PRESS_CALLED_FOR_VR_END);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            UNSUBSCRIBE_KEYPRESS + "VR key - End");

                }
                mPhoneHardkeySubscribeManager.setVrSubscriptionPriority(
                        PhoneServiceConstants.PRIORITY_WHEN_BT_NOT_CONNECTED);
                mLogerInstance.info(PhoneServiceLogIds.PS_PEIKM_UNSUBSCRIBE_VOICE_RECOGNIZATION,
                        getVrSubscriptionPriority());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " UNSUBSCRIBED VOICE_RECOGNITION "
                        + "FOR KEY: " + EKey.VOICE_RECOGNITION + "WITH PRIORITY"
                        + getVrSubscriptionPriority());
            } else if ((keyType == PhoneServiceConstants.KEY_TYPE_MEDIA)
                    && (mPhoneHardkeySubscribeManager.getMediaKeySubscriptionPriority()
                    != PhoneServiceConstants.INVALID_PRIORITY)) {
                removeShortHardKeyPressRunnable(EKey.LEFT);
                removeShortHardKeyPressRunnable(EKey.RIGHT);
                removeShortHardKeyPressRunnable(EKey.OK);
                mInstance.unsubscribeKeyPress(EKey.LEFT, mKeyListener);
                mInstance.unsubscribeKeyPress(EKey.RIGHT, mKeyListener);
                mInstance.unsubscribeKeyPress(EKey.OK, mKeyListener);
                mPhoneHardkeySubscribeManager.setMediaKeySubscriptionPriority(
                        PhoneServiceConstants.INVALID_PRIORITY);
                mLogerInstance.info(PhoneServiceLogIds
                        .PS_PH_EXT_IP_KM_UNSUBSCRIBE_KEY_PRESS_CALLED_FOR_MEDIA_KEYS);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "unsubscribeKeyPress called for LEFT,RIGHT and OK key");
            } else if (keyType == PhoneServiceConstants.KEY_TYPE_MEDIA_SWC) {
                removeShortHardKeyPressRunnable(EKey.SEEK_UP);
                removeShortHardKeyPressRunnable(EKey.SEEK_DOWN);
                removeShortHardKeyPressRunnable(EKey.PRESET);
                removeShortHardKeyPressRunnable(EKey.MODE_ADVANCE);
                mInstance.unsubscribeKeyPress(EKey.SEEK_UP, mKeyListener);
                mInstance.unsubscribeKeyPress(EKey.SEEK_DOWN, mKeyListener);
                mInstance.unsubscribeKeyPress(EKey.PRESET, mKeyListener);
                mInstance.unsubscribeKeyPress(EKey.MODE_ADVANCE, mKeyListener);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "unsubscribeKeyPress called for seekUp,seekDown,preset and mode key");
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UNSUBSCRIBE_MEDIA_SWC_KEYS,
                        "unsubscribeKeyPress called for seekUp,seekDown,preset and mode key");
            } else if (keyType == PhoneServiceConstants.KEY_TYPE_BACK_HK) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "UnSubscribeKeyPress called for Back Button");
                mLogerInstance.info(PhoneServiceLogIds.PS_PH_EXT_IP_KM_UNSUB_BACK_HARD_KEY);
                removeShortHardKeyPressRunnable(EKey.BACK);
                mInstance.unsubscribeKeyPress(EKey.BACK, mKeyListener);

            } else if (keyType == PhoneServiceConstants.KEY_TYPE_PHONE) {
                /*CACSS-6448 - Phone button hardkey implementation for HDCC & DS variants*/
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.HDCC)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)) {
                    int phoneSubscriptionPriority = mPhoneHardkeySubscribeManager
                            .getPhoneSubscriptionPriority();
                    if (phoneSubscriptionPriority != PhoneServiceConstants.INVALID_PRIORITY) {
                        //Need to confirm and add code here
                        removeShortHardKeyPressRunnable(EKey.PHONE);
                        mInstance.unsubscribeKeyPress(EKey.PHONE, mKeyListener);

                    }
                    /*To subscribe with priority 90 when no phone is connected with HFP*/
                    if (getConnectedDeviceList().isEmpty()) {
                        KeyPriorityPair phoneKey = new KeyPriorityPair();
                        phoneKey.setKeyCode(EKey.PHONE);
                        phoneKey.setKeyPrio(PhoneServiceConstants.PRIORITY_WHEN_BT_NOT_CONNECTED);
                        mInstance.subscribeKeyPress(phoneKey, mKeyListener);
                        mPhoneHardkeySubscribeManager.setPhoneSubscriptionPriority(
                                PhoneServiceConstants.PRIORITY_WHEN_BT_NOT_CONNECTED);
                    }
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "phoneSubsPriority: "
                            + phoneSubscriptionPriority);
                    mLogerInstance.info(PhoneServiceLogIds.UNSUBSCRIBE_GET_PHONE_PRIORITY,
                            phoneSubscriptionPriority);

                } else {
                    mLogerInstance.info(PhoneServiceLogIds.UNSUBSCRIBE_PHONE_NOT_HDCC_DS);
                }

            } else {
                //Do nothing.
            }
        }
    }


    /**
     * @brief Method to subscribe keys with priority.
     * @param key : key to be subscribed.
     * @param priority : priority with which the key have to be subscribed.
     */
    public void subscribeKey(int key, int priority) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "key " + key
                + " priority " + priority);
        mLogerInstance.info(PhoneServiceLogIds.SUBSCRIBE_KEY_PRIORITY,
                new Integer[]{key, priority});
        KeyPriorityPair answerKey = new KeyPriorityPair();
        answerKey.setKeyCode(key);
        answerKey.setKeyPrio(priority);
        mInstance.subscribeKeyPress(answerKey, mKeyListener);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "subscribeKey " + mPhoneHardkeySubscribeManager.getTelSubscriptionPriority());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to subscribe phone swc keys for DUV while in call/VR.
     * @param key      : key to be subscribed.
     * @param priority : priority with which the key have to be subscribed.
     */
    public void subscribeSharedKey(int key, int priority) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PEIKM_subscribeSharedKey_key:" + key);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PEIKM_subscribeSharedKey_priority:" + priority);
        if (key == PhoneServiceConstants.KEY_TYPE_VR) {
            /*
        GEN2 models: Hybrid key(Key 8 is handled here)
        GEN4 models:For HDCC/DT with UniqueValue=0, Voice key is subscribed through this function. Key=8
        For HDCC/DT with UniqueValue=1, Hybrid key=5 is not handled here
        */
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "key type vr");
            mLogerInstance.info(PhoneServiceLogIds.PS_SUBSCRIBE_KEY_PRIORITY,
                    new Integer[]{key, priority});
            if (priority != mPhoneHardkeySubscribeManager.getVrSubscriptionPriority()) {
                if (mPhoneHardkeySubscribeManager.getVrSubscriptionPriority()
                        != PhoneServiceConstants.INVALID_PRIORITY) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribeforDUV 1");
                    mLogerInstance.info(PhoneServiceLogIds.PS_PEIKM_UNSUBSCRIBE_DUV);
                    // Unsubscribe for DUV if already subscribed
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "subscribeSharedKey_unsubscribeSharedKey_vr");
                    unsubscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR);
                }
                // Subscribe for DUV if priority is not 120 or 80
                if (!(priority == PhoneServiceConstants.PRIORITY_WHEN_CALL_INCOMING
                        || priority == PhoneServiceConstants.PRIORITY_WHEN_VR_KEY_PRESSED)) {
                    if (!mIsAnyProjectionActive) {
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                "Subscribing VR key for DUV");
                        mHardKeyHandler.post(setLongPressHardKeyPressRunnable(new HardKeyData(
                                EKey.VOICE_RECOGNITION, new HardkeyRetryAction(EKey.VOICE_RECOGNITION,
                                EKey.VOICE_RECOGNITION), PhoneServiceConstants.TASK_SUBSCRIBE)));
                        mLogerInstance.info(PhoneServiceLogIds.SUBSCRIBE_VR_LONG_PRESS);
                        mPhoneHardkeySubscribeManager.setVrSubscriptionPriority(priority);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "projection is active for DUV");
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Subscribing VR key for All");
                    mLogerInstance.info(PhoneServiceLogIds.PS_PEIKM_SUBSCRIBE_VR_FOR_ALL);
                    // Registering voice key with priority 100 when atleast one device is connected.
                    KeyPriorityPair voiceRecognition = new KeyPriorityPair();
                    voiceRecognition.setKeyCode(EKey.VOICE_RECOGNITION);
                    voiceRecognition.setKeyPrio(priority);
                    mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.VOICE_RECOGNITION,
                            new HardkeyRetryAction(EKey.VOICE_RECOGNITION, voiceRecognition),
                            PhoneServiceConstants.TASK_SUBSCRIBE)));
                    mPhoneHardkeySubscribeManager.setVrSubscriptionPriority(priority);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "priority is equal");
                mLogerInstance.warn(PhoneServiceLogIds.SUBSCRIBE_FOR_DUV_PRIORITY_NOT_EQUAL);
            }
        } else if (key == PhoneServiceConstants.KEY_TYPE_TEL) {
            /*
            For HDCC/DT with UniqueValue=1 and Alexa installed Hybrid key=5 is handled here
        */
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "key type voice/pickup hybrid key 5");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "subscribeSharedKey_key type voice/pickup hybrid key 5");
            mLogerInstance.info(PhoneServiceLogIds.PEIKM_SUBSCRIBE_HYBRID_KEY_PRIORITY,
                    new Integer[]{key, priority});
            if (priority != mPhoneHardkeySubscribeManager.getPickUpHybridSubscriptionPriority()) {
                if (mPhoneHardkeySubscribeManager.getPickUpHybridSubscriptionPriority()
                        != PhoneServiceConstants.INVALID_PRIORITY) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribeSharedKey_for_hybrid_key");
                    mLogerInstance.info(PhoneServiceLogIds.PS_PEIKM_UNSUBSCRIBE_HYBRID_KEY);
                    // Unsubscribe for hybrid key if already subscribed
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "subscribeSharedKey_unsubscribeSharedKey_tel");
                    unsubscribeSharedKey(PhoneServiceConstants.KEY_TYPE_TEL);
                }
                // Subscribe for hybrid key if priority is not 120 or 80
                if (!(priority == PhoneServiceConstants.PRIORITY_WHEN_CALL_INCOMING
                        || priority == PhoneServiceConstants.PRIORITY_WHEN_CALL_ACTIVE)) {
                    if (!mIsAnyProjectionActive) {
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                "Subscribing VR key for DT/RU/HDCC alexa model");
                        mHardKeyHandler.post(setLongPressHardKeyPressRunnable(new HardKeyData(
                                EKey.PHONE_ANSWER, new HardkeyRetryAction(EKey.PHONE_ANSWER,
                                EKey.PHONE_ANSWER), PhoneServiceConstants.TASK_SUBSCRIBE)));
                        mLogerInstance.info(PhoneServiceLogIds. PEIKM_HYBRID_SUBSCRIBE_VR_LONG_PRESS);
                        mPhoneHardkeySubscribeManager.setPickUpHybridSubscriptionPriority(priority);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "projection is active for DT/RU/HDCC alexa model");
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Subscribing voice/off-hook hybrid key for All");
                    mLogerInstance.info(PhoneServiceLogIds.PS_PEIKM_SUBSCRIBE_VR_FOR_ALL);
                    // Registering voice/off-hook hybrid key with priority 100 when atleast one device is connected.
                    KeyPriorityPair pickUp = new KeyPriorityPair();
                    pickUp.setKeyCode(EKey.PHONE_ANSWER);
                    pickUp.setKeyPrio(priority);
                    mHardKeyHandler.post(setShortHardKeyPressRunnable(new HardKeyData(EKey.PHONE_ANSWER,
                            new HardkeyRetryAction(EKey.PHONE_ANSWER, pickUp),
                            PhoneServiceConstants.TASK_SUBSCRIBE)));
                    mPhoneHardkeySubscribeManager.setPickUpHybridSubscriptionPriority(priority);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "priority is not equal");
                mLogerInstance.warn(PhoneServiceLogIds.SUBSCRIBE_FOR_DT_HDCC_RU_PRIORITY_NOT_EQUAL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "KEY TYPE for different Function");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unsubscribe phone swc keys for DUV while in call/VR.
     */
    public void unsubscribeSharedKey(int key) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PEIKM_unsubscribeSharedKey_key:" + key);
        if (key == PhoneServiceConstants.KEY_TYPE_VR) {
            if (mPhoneHardkeySubscribeManager.getVrSubscriptionPriority()
                    != PhoneServiceConstants.INVALID_PRIORITY) {
                // Subscribe DT/HDCC/RU for VR long press if priority is 100
                // otherwise unsubscribe for VR long press
                if (mPhoneHardkeySubscribeManager.getVrSubscriptionPriority()
                        == PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribefor DT/HDCC/RU");
                    removeLongPressHardKeyRetry(EKey.VOICE_RECOGNITION);
                    mInstance.unsubscribeKeyLongPress(EKey.VOICE_RECOGNITION, mKeyListener);
                    mLogerInstance.info(PhoneServiceLogIds.UNSUBSCRIBE_VR_LONG_PRESS);
                    mPhoneHardkeySubscribeManager.setVrSubscriptionPriority(PhoneServiceConstants.INVALID_PRIORITY);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribeforDT/HDCC/RU");
                    removeShortHardKeyPressRunnable(EKey.VOICE_RECOGNITION);
                    mInstance.unsubscribeKeyPress(EKey.VOICE_RECOGNITION, mKeyListener);
                    mPhoneHardkeySubscribeManager.setVrSubscriptionPriority(PhoneServiceConstants.INVALID_PRIORITY);
                }

            }
        } else if (key == PhoneServiceConstants.KEY_TYPE_TEL) {
            if (mPhoneHardkeySubscribeManager.getPickUpHybridSubscriptionPriority()
                    != PhoneServiceConstants.INVALID_PRIORITY) {
                // Subscribe DT/HDCC/RU for off-hook long press if priority is 100
                // otherwise unsubscribe for off-hook long press
                if (mPhoneHardkeySubscribeManager.getPickUpHybridSubscriptionPriority()
                        == PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribeforDT/HDCC/RU");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "unsubscribeSharedKey_unsubscribeforDT/HDCC/RU");
                    removeLongPressHardKeyRetry(EKey.PHONE_ANSWER);
                    mInstance.unsubscribeKeyLongPress(EKey.PHONE_ANSWER, mKeyListener);
                    mLogerInstance.info(PhoneServiceLogIds.UNSUBSCRIBE_OFF_HOOK_LONG_PRESS);
                    mPhoneHardkeySubscribeManager.setPickUpHybridSubscriptionPriority(
                            PhoneServiceConstants.INVALID_PRIORITY);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unsubscribeforDT/HDCC/RU");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "unsubscribeSharedKey_unsubscribeforDT/HDCC/RU");
                    removeShortHardKeyPressRunnable(EKey.PHONE_ANSWER);
                    mInstance.unsubscribeKeyPress(EKey.PHONE_ANSWER, mKeyListener);
                    mPhoneHardkeySubscribeManager.setPickUpHybridSubscriptionPriority(
                            PhoneServiceConstants.INVALID_PRIORITY);
                }

            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "KEY TYPE for different Function");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe pickup key
     * @param key : key to be unsubscribed.
     */
    public void unsubscribeKey(int key) {
        TraceLog.entryLog();
        mInstance.unsubscribeKeyPress(key, mKeyListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store connected device to a list.
     * @param deviceList : list of connected device.
     */
    public void setConnectedDeviceList(List<DeviceData> deviceList) {
        TraceLog.entryLog();
        mConnectedDeviceList = deviceList;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store isProxiNaviPresenceEnabled
     * @param isProxiNaviPresenceEnabled : isProxiNaviPresenceEnabled
     */
    public void setProxiNaviPresenceEnabled(boolean isProxiNaviPresenceEnabled) {
        TraceLog.entryLog();
        mIsProxiNaviPresenceEnabled = isProxiNaviPresenceEnabled;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "SetProxiNaviPresenceEnabled : " + mIsProxiNaviPresenceEnabled);
        mLogerInstance.info(PhoneServiceLogIds.PEIKM_PROXY_NAVI_PRESENCE_ENABLED, mIsProxiNaviPresenceEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Proxi Navi Presence Enabled
     * @return boolean : true if proxy navi presence
     */
    public boolean isProxiNaviPresenceEnabled() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "isProxiNaviPresenceEnabled proxy navi presence status : " + mIsProxiNaviPresenceEnabled);
        mLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_PROXY_NAVI_PRESENCE_STATUS, mIsProxiNaviPresenceEnabled);
        TraceLog.exitLog();
        return mIsProxiNaviPresenceEnabled;
    }

    /**
     * @brief Method to get connected device list.
     * @return connectedDeviceList : list of connected device.
     */
    private List<DeviceData> getConnectedDeviceList() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "connected device size " + mConnectedDeviceList.size());
        TraceLog.exitLog();
        return mConnectedDeviceList;
    }

    /**
     * @brief Function to get vehicle model
     * @return String : Vehicle code
     */
    public String notifyVehicleInfo() {
        TraceLog.entryLog();
        String vehicleModelInfo = PhoneServiceConstants.EMPTY_STRING;
        VCString vehicleModelValue = new VCString();
        int status = VehicleConfigManager.getInstance().getString(PhoneServiceConstants.PROXY_VEHICLE_MODEL,
                vehicleModelValue);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PhoneExternalnput  Error Status" + status);
        if (vehicleModelValue.value != null) {
            vehicleModelInfo = vehicleModelValue.value;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "notifyVehicleInfo vehicleModelInfo = " + vehicleModelInfo);
        mLogerInstance.info(PhoneServiceLogIds.PHONE_EXTERNAL_MANAGER_VEHICLE_INFO, vehicleModelInfo);
        TraceLog.exitLog();
        return vehicleModelInfo;
    }


    /**
     * This class is used to perform hardkey subscribe retry process
     */
    private class HardkeyRetryAction implements Runnable {

        /**
         * Variable to keep key priority pair
         */
        private KeyPriorityPair mKeyPriorityPair = null;

        /**
         * Variabel to store key of long press hard key
         */
        private int mKeyLongPressHardkey = PhoneServiceConstants.INVALID_LONGPRESS_KEY;

        /**
         * Variable to keep retry count
         */
        private int mRetryCount;

        /**
         * integer variable to subscribe success an failure status
         */
        private int mSusbcribeStatus;

        /**
         * integer variable to store key of hardkey
         */
        private int mKey;

        /**
         * @brief constructor of class HardkeyRetryAction for short press hard key.
         * @param key : key of hardkey.
         * @param keyPriorityPair :object of KeyPriorityPair.
         */
        public HardkeyRetryAction(int key, KeyPriorityPair keyPriorityPair) {
            this.mKeyPriorityPair = keyPriorityPair;
            this.mKey = key;
            mRetryCount = PhoneServiceConstants.COUNT_ZERO;
        }

        /**
         * @brief constructor of class HardkeyRetryAction for long press hard keys.
         * @param key : key of hardkey.
         * @param keyLongPressHardkey : key of long press hard key.
         */
        public HardkeyRetryAction(int key, int keyLongPressHardkey) {
            this.mKeyLongPressHardkey = keyLongPressHardkey;
            this.mKey = key;
            mRetryCount = PhoneServiceConstants.COUNT_ZERO;
        }

        /**
         * @brief Method to run subcribe process.
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            /*Short press key subscription is handled here*/
            if (mKeyPriorityPair != null) {
                if (mShortPressHardKeyRunableHashMap != null && !mShortPressHardKeyRunableHashMap.isEmpty()) {
                    if (mShortPressHardKeyRunableHashMap.get(mKey) != null) {
                        HardKeyData hardKeyData = mShortPressHardKeyRunableHashMap.get(mKey);
                        if (hardKeyData != null) {
                            if (hardKeyData.getTask() == PhoneServiceConstants.TASK_SUBSCRIBE) {
                                mSusbcribeStatus = mInstance.subscribeKeyPress(mKeyPriorityPair, mKeyListener);
                                mLogerInstance.info(PhoneServiceLogIds
                                        .PHN_EXT_KEY_MANAGER_SHORT_KEY_RETRY_SUBSCRIBE_STATUS, mSusbcribeStatus);
                                if (hardKeyData.getKey() == EKey.VOICE_RECOGNITION) {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                            "BTVR VR key SusbcribeStatus:" + mSusbcribeStatus);
                                }
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "BTVR SWC Subscription key:" + mSusbcribeStatus);
                            }
                        } else {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "run short click hardKeyData null");
                            mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_SHORT_ACTION_DATA_NULL);
                        }
                    }
                }
            } else if (mKeyLongPressHardkey != PhoneServiceConstants.INVALID_LONGPRESS_KEY) {
                /*Long press key subscription is handled here*/
                if (mLongPressHardKeyRunableHashMap != null && !mLongPressHardKeyRunableHashMap.isEmpty()) {
                    if (mLongPressHardKeyRunableHashMap.get(mKey) != null) {
                        HardKeyData hardKeyData = mLongPressHardKeyRunableHashMap.get(mKey);
                        if (hardKeyData != null) {
                            if (hardKeyData.getTask() == PhoneServiceConstants.TASK_SUBSCRIBE) {
                                mSusbcribeStatus = mInstance.subscribeKeyLongPress(mKeyLongPressHardkey, mKeyListener);
                                mLogerInstance.info(PhoneServiceLogIds
                                        .PHN_EXT_KEY_MANAGER_LONG_KEY_RETRY_SUBSCRIBE_STATUS, mSusbcribeStatus);
                            }
                        } else {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "run long click hardKeyData null");
                            mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_LONG_ACTION_KEY_DATA_NULL);
                        }
                    }
                }
            } else {
                //Do Nothing.
            }

            /* subscribe status is falied,retry subscribe of the same hardkey after 100 milliseconds of time */
            if ((mSusbcribeStatus != PhoneServiceConstants.SUBSCRIBE_SUCCESS)
                    && (mRetryCount < PhoneServiceConstants.MAX_RETRY_COUNT)) {
                mHardKeyHandler.postDelayed(this::run, PhoneServiceConstants.RETRY_DELAY);
                mRetryCount++;
            } else {
                /*Removing short key runnable from hashmap and handler if suscribe is success/max retry count reached*/
                Runnable runnable;
                if (mKeyPriorityPair != null) {
                    if (mShortPressHardKeyRunableHashMap != null && !mShortPressHardKeyRunableHashMap.isEmpty()) {
                        if (mShortPressHardKeyRunableHashMap.get(mKey) != null
                                && mShortPressHardKeyRunableHashMap.get(mKey).getRunnable() != null) {
                            runnable = mShortPressHardKeyRunableHashMap.get(mKey).getRunnable();
                            mHardKeyHandler.removeCallbacks(runnable);
                            mShortPressHardKeyRunableHashMap.remove(mKey);

                        }
                    }
                } else if (mKeyLongPressHardkey != PhoneServiceConstants.INVALID_LONGPRESS_KEY) {
                    /*Removing long key runnable from hashmap and handler*/
                    if (mLongPressHardKeyRunableHashMap != null &&  !mLongPressHardKeyRunableHashMap.isEmpty()) {
                        if (mLongPressHardKeyRunableHashMap.get(mKey) != null
                                && mLongPressHardKeyRunableHashMap.get(mKey).getRunnable() != null) {
                            runnable = mLongPressHardKeyRunableHashMap.get(mKey).getRunnable();
                            mHardKeyHandler.removeCallbacks(runnable);
                            mLongPressHardKeyRunableHashMap.remove(mKey);
                        }
                    }
                } else {
                    //Do nothing.
                }
            }

            mLogerInstance.info(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_STATUS_AND_RETRY_COUNT,
                    new Integer[]{mSusbcribeStatus, mRetryCount});

            TraceLog.exitLog();
        }

    }

    /**
     * @brief Function to store short press external key runnable
     * @param hardKeyData : instance to store runnable,key and subscibe task type.
     * @return : stored instance of runnable
     */
    private Runnable setShortHardKeyPressRunnable(HardKeyData hardKeyData) {
        TraceLog.entryLog();
        Runnable runnable = null;
        if (hardKeyData != null) {
            int key = hardKeyData.getKey();
            runnable = hardKeyData.getRunnable();
            if (runnable != null) {
                mShortPressHardKeyRunableHashMap.put(key, hardKeyData);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_SET_RUNNABLE_EMPTY);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Empty runnable set short press hard key");
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Runnable add short retry key id =" + key);
            mLogerInstance.info(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_RUNNABLE_KEY, key);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_SET_SHORTKEY_DATA_NULL);
        }
        TraceLog.exitLog();
        return runnable;
    }


    /**
     * @brief Function to remove short press external key runnable
     * @param key : external key value
     */
    private void removeShortHardKeyPressRunnable(int key) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_RUNNABLE_REMOVE_KEY, key);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Runnable remove short retry key id =" + key);
        HardKeyData hardKeyData = mShortPressHardKeyRunableHashMap.get(key);
        if (hardKeyData != null) {
            Runnable runnable = hardKeyData.getRunnable();
            hardKeyData.setTask(PhoneServiceConstants.TASK_UNSUBSCRIBE);
            mShortPressHardKeyRunableHashMap.put(key, hardKeyData);
            if (runnable != null) {
                mHardKeyHandler.removeCallbacks(runnable);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_REMOVE_RUNNABLE_EMPTY);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Empty runnable remove short press hard key");
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_REMOVE_SHORTKEY_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to store long press external key runnable
     * @param hardKeyData : instance to store runnable,key and subscibe task type.
     * @return : stored instance of runnable
     */
    private Runnable setLongPressHardKeyPressRunnable(HardKeyData hardKeyData) {
        TraceLog.entryLog();
        Runnable runnable = null;
        if (hardKeyData != null) {
            int key = hardKeyData.getKey();
            runnable = hardKeyData.getRunnable();
            if (runnable != null) {
                mLongPressHardKeyRunableHashMap.put(key, hardKeyData);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_ADD_LONG_PRESS_RUNNABLE_EMPTY);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Empty runnable add long press hard key");
            }
            mLogerInstance.info(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_RUNNABLE_REMOVE_KEY, key);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Runnable add long press retry key id =" + key);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "setLongPressHardKeyPressRunnable HardKeyData null");
            mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_LONGPRESS_DATA_NULL);
        }

        TraceLog.exitLog();
        return runnable;
    }

    /**
     * @brief Method to remove hard key long press external key runnable.
     * @param key : external key value
     */
    private void removeLongPressHardKeyRetry(int key) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_RUNNABLE_REMOVE_LONGKEY_KEY, key);
        HardKeyData hardKeyData = mLongPressHardKeyRunableHashMap.get(key);
        if (hardKeyData != null) {
            Runnable runnable = hardKeyData.getRunnable();
            hardKeyData.setTask(PhoneServiceConstants.TASK_UNSUBSCRIBE);
            if (runnable != null) {
                mLongPressHardKeyRunableHashMap.put(key, hardKeyData);
                mHardKeyHandler.removeCallbacks(runnable);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_LONG_PRESS_REMOVE_RUNNABLE_EMPTY);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Empty runnable remove long press hard key");
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHN_EXT_KEY_MANAGER_REMOVE_HARDKEY_DATA_NULL);
        }
        TraceLog.exitLog();
    }
}

