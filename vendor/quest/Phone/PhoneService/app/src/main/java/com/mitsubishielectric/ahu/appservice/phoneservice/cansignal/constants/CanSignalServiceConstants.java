/**
 * @file      CanSignalServiceConstants.java
 * @brief     This class provides constants for CANSignalService  .
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jeena Paulson
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.constants;

/**
 * @brief This class used for setting Constant values for  CAN signal (CALL/VR).
 */
public final class CanSignalServiceConstants {

    /**
     *  String constants for log TAG_CAN_SIGNAL_SERVICE.
     */
    public static final String TAG_CAN_HMI = "CANSIGNAL";

    /**
     * Constant defining TAG_CAN_SERVICE used in Logger.
     */
    public static final String TAG_CAN_SIGNAL_SERVICE = "CANSIGNALSERVICE";

    /**
     * Constant to denote binder type.
     */
    public static final String CANSIGNAL_BINDER_TYPE = "binderType";

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;

    /**
     * Constant to indicate service class name
     */
    public static final String SERVICE_CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.CANSignalService";

    /**
     * Constant used for Category type to receiving update actions from HMI
     */
    public static final String CATEGORY_HMI_UPDATE_ACTION_NOTIFICATION
            = "category_hmi_update_action_notification";

    /**
     * Constant used for Action for CAN update notification action from HMI
     */
    public static final String ACTION_CAN_UPDATE =
            "com.mitsubishielectric.ahu.appservice.phoneservice.constants.ACTION_CAN_UPDATE";

    /**
     * Constant used for saving data for CALL status update notification action.
     */
    public static final String EXTRA_CAN_UPDATE_ACTION_CALL
            = "com.mitsubishielectric.ahu.appservice.phoneservice.constants.CAN_UPDATE_ACTION_CALL";

    /**
     * Constant used for saving data for VR status update notification action.
     */
    public static final String EXTRA_CAN_UPDATE_ACTION_VR
            = "com.mitsubishielectric.ahu.appservice.phoneservice.constants.CAN_UPDATE_ACTION_VR";


    /**
     * Constant for ESM package and service
     */
    public static final String ESM_PACKAGE = "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager";
    public static final String ESM_SERVICE
            = "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService";

    /**
     * Default constructor of CanSignalServiceConstants.
     */
    private CanSignalServiceConstants() {

    }



}
