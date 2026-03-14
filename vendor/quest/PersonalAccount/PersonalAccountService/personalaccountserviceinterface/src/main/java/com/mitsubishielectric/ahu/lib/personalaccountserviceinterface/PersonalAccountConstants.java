/**
 * @file        PersonalAccountConstants.java
 * @brief       PersonalAccountConstants class is defines profile property values.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.lib.personalaccountserviceinterface;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * PersonalAccountConstants Class is defines account property values.
 */
public final class PersonalAccountConstants {

    /**
     * Constant to indicate account is valet mode
     */
    public static final int VALET_ACCOUNT = 2;

    /**
     * Constant to indicate account is default account
     */
    public static final int DEFAULT_ACCOUNT = 1;

    /**
     * Constant to indicate account is custom account
     */
    public static final int CUSTOM_ACCOUNT = 0;

    /**
     * Constant to indicate tutorial status not completed
     */
    public static final int TUTORIAL_NOT_COMPLETED = 0;

    /**
     * Constant to indicate tutorial status completed
     */
    public static final int TUTORIAL_COMPLETED = 1;

    /**
     * Constant to denote valet mode is active
     */
    public static final int VALET_MODE_ACTIVE = 1;

    /**
     * Constant to denote valet mode is not active
     */
    public static final int VALET_MODE_NOT_ACTIVE = 0;

    /**
     * Constant to denote ACCOUNT_SWITCH_NOT_COMPLETED
     */
    public static final int ACCOUNT_SWITCH_NOT_COMPLETED = 0;

    /**
     * Constant to denote ACCOUNT_SWITCH_COMPLETED
     */
    public static final int ACCOUNT_SWITCH_COMPLETED = 1;

    /**
     * Constant country code Hong Kong
     */
    public static final int COUNTRY_CODE_HONG_KONG = 91;


    /**
     * Constant to denote invalid vehicle model
     */
    public static final int INVALID_VEHICLE_CONFIGURATION = 0;

    /**
     * Constant to indicate cloud account connected.
     */
    public static final int EVENT_CPA_CONNECTED = 2;

    /**
     * Constant to indicate connected account status.
     */
    public static final int CONNECTED_ACCOUNT = 1;

    /**
     * Constant to indicate local account.
     */
    public static final int LOCAL_ACCOUNT = 0;

    /**
     * Constant to non WL_Devices
     */
    public static final int NON_WL_DEVICES_FOR_TELEMATICS = 9;

    /**
     * Constant to denote invalid vehicle model
     */
    public static final int DEFAULT_COUNTRY_CODE = 0;
    public static final String PERSONAL_ACCOUNT_PERMISSIONS = "com.mitsubishielectric.ahu.efw.common"
            +".permission.ACCESS_MELCO_APPS";

    /**
     * The projection activity name.
     */
    public static final String PROJECTION_ACTIVITY_NAME = "com.mitsubishielectric.ahu.appservice.showprojection";

    /**
     * Constant to denote timer running status
     */
    public static final int TIMER_STOPPED = 0;
    public static final int TIMER_RUNNNING = 1;

    /**
     * Constant to denote tutorial completion status
     */
    public static final int EVENT_TUTORIALS_COMPLETE = 1;

    /**
     * Constant indicates the default value of proxi value 0.
     */
    public static final int DEFAULT_PROXI_VALUE = 0;

    /**
     * Constant indicates the cpa may be later.
     */
    public static final String CPA_MAYBE_LATER = "CAE.action.CPA_MAYBE_LATER";

    /**
     * Constant indicates the cpa cancel request.
     */
    public static final String CPA_CANCEL_REQUEST = "CAE.action.CPA_CANCEL_REQUEST";

    /**
     * Instance to denote default account name
     */
    public static final String DEFAULT_NAME = "";
    /**
     * Constant to denote default second name
     */
    public static final String DEFAULT_SECOND_NAME = " ";

    /**
     * Constant to denote invalid Proxi value for Memory seat set/Recall
     */
    public static final int DEFAULT_MEMORY_SEAT_PROXI_VALUE = 0;

    /**
     * Instance to denote default account name
     */
    public static final String DEFAULT_DRIVER = "Driver 1";
    /**
     * Constant to denote default second name
     */
    public static final String DEFAULT_SECOND_DRIVER = "Driver 2";

    /**
     * Default private constructor
     */
    private PersonalAccountConstants() {
    }

    /**
     *  Operation Status constants.
     */
    @IntDef({OperationStatus.SUCCESS,
            OperationStatus.FAILURE,
            OperationStatus.FAILURE_MAX_REACHED,
            OperationStatus.SUCCESS_SAME_NAME,
            OperationStatus.FAILURE_ACCOUNT_NOT_FOUND,
            OperationStatus.FAILURE_PROFILE_FOUND,
            OperationStatus.ACCOUNT_ALREADY_EXIST,
            OperationStatus.SUCCESS_DRIVER_DISTRACTION_RESTRICTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface OperationStatus {
        int ADD_PROFILE_FAILURE_MAX_REACHED = -2;
        int ADD_PROFILE_FAILED = -1;
        int SUCCESS = 0;
        int FAILURE = 1;
        int FAILURE_MAX_REACHED = 2;
        int SUCCESS_SAME_NAME = 3;
        int FAILURE_ACCOUNT_NOT_FOUND = 4;
        int FAILURE_PROFILE_FOUND = 5;
        int ACCOUNT_ALREADY_EXIST = 6;
        int SUCCESS_DRIVER_DISTRACTION_RESTRICTED = 7;
    }

    /**
     * All property type constants will be added here.
     */
    @IntDef({Property.PROFILE_SERVICE_CONNECTION,
            Property.DRIVER_DISTRACTION,
            Property.DRIVER_DISTRACTION_SERVICE,
            Property.TUNE_KNOB_BROWSE_ENTER,
            Property.TUNE_KNOB_SCROLL_LEFT,
            Property.TUNE_KNOB_SCROLL_RIGHT,
            Property.SCREEN_OFF,
            Property.ACCOUNT_DELETING,
            Property.ACCOUNT_SWITCHING,
            Property.ACCOUNT_ADDING,
            Property.ACCOUNT_SWITCH_COMPLETED,
            Property.VALET_MODE_STATUS_CHANGES,
            Property.RVC_STATE_CHANGED,
            Property.TAB_RESTRICTION_STATE_CHANGE,
            Property.CLEAR_PERSONAL_DATA,
            Property.INITIATED_MEMORY_RECALL_UI_CHANGE,
            Property.FINISH_PROFILE_HMI,
            Property.CANCEL_PROFILE_SETUP,
            Property.BACK_BUTTON,
            Property.ACTION_CLEAR_POPUP,
            Property.EVENT_CPA,
            Property.MAYBE_LATER,
            Property.UPDATE_HMI,
            Property.BLACK_SCREEN
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Property {
        //  Property Constant defining service connection.
        int PROFILE_SERVICE_CONNECTION = 1;
        //  Property Constant defining driver distraction.
        int DRIVER_DISTRACTION = 2;
        //  Property Constant defining service connection.
        int DRIVER_DISTRACTION_SERVICE = 3;
        //  Property Constant defining knob browse enter.
        int TUNE_KNOB_BROWSE_ENTER = 4;
        //  Property Constant defining knob scroll left.
        int TUNE_KNOB_SCROLL_LEFT = 5;
        //  Property Constant defining knob scroll right.
        int TUNE_KNOB_SCROLL_RIGHT = 6;
        // Property Constant defining Screen off event.
        int SCREEN_OFF = 7;
        //  Property Constant defining an account deleting.
        int ACCOUNT_DELETING = 8;
        //  Property Constant defining switching account.
        int ACCOUNT_SWITCHING = 9;
        //  Property Constant defining switching completed.
        int ACCOUNT_SWITCH_COMPLETED = 10;
        //  Property Constant defining a new account adding.
        int ACCOUNT_ADDING = 11;
        // int Property Constant defining valet mode status
        int VALET_MODE_STATUS_CHANGES = 12;
        // int Property Constant defining rvc state change
        int RVC_STATE_CHANGED = 13;
        // int Property Constant defining tab restriction status change
        int TAB_RESTRICTION_STATE_CHANGE = 14;
        // int Property Constant defining clear personal data occur
        int CLEAR_PERSONAL_DATA = 15;
        // int Property Constant defining initiated memory recall ui change
        int INITIATED_MEMORY_RECALL_UI_CHANGE = 16;
        // int Property Constant defining hmi finishing
        int FINISH_PROFILE_HMI = 17;
        // int Property Constant defining cancel profile set up
        int CANCEL_PROFILE_SETUP = 18;
        //  Property Constant defining back button.
        int BACK_BUTTON = 19;
        // int Property Constant defining clear all popup
        int ACTION_CLEAR_POPUP = 20;
        // int Property Constant defining event for cloud connect
        int EVENT_CPA = 21;
        // int Property Constant defining may be later
        int MAYBE_LATER = 22;
        // int Property Constant defining update hmi
        int UPDATE_HMI = 23;
        // int Property Constant defining black screen
        int BLACK_SCREEN = 24;
    }

    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    @IntDef({JudgmentState.RESTRICTED,
            JudgmentState.NOT_RESTRICTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentState {
        int NOT_RESTRICTED = 0;
        int RESTRICTED = 1;
    }

    /**
     * All Driver Distraction JudgmentType constants will be added here.
     */
    @IntDef({JudgmentType.TYPE_1,
            JudgmentType.TYPE_2,
            JudgmentType.TYPE_3,
            JudgmentType.TYPE_4,
            JudgmentType.TYPE_5,
            JudgmentType.TYPE_6})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentType {
        int TYPE_1 = 1;
        int TYPE_2 = 2;
        int TYPE_3 = 3;
        int TYPE_4 = 4;
        int TYPE_5 = 5;
        int TYPE_6 = 6;
    }

    /**
     * Constants for vehicle configuration
     */
    @IntDef({
            VehicleLineConfiguration.TORO,
            VehicleLineConfiguration.STRADA,
            VehicleLineConfiguration.WL,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleLineConfiguration {
        int TORO  = 53;
        int STRADA = 102;
        int WL = 101;
    }

    /**
     * Constants for vehicle configuration
     */
    @StringDef({
            VehicleModelString.TORO,
            VehicleModelString.STRADA,
            VehicleModelString.G_CHEROKEE,
            VehicleModelString.BEV,
            VehicleModelString.COMPASS,
            VehicleModelString.RENEGADE,
            VehicleModelString.TORO_MCA,
            VehicleModelString.DUV,
            VehicleModelString.DUCATO_MCA,
            VehicleModelString.ARGOX,
            VehicleModelString.FASTBACK,
            VehicleModelString.DT,
            VehicleModelString.DS,
            VehicleModelString.DJ_D2,
            VehicleModelString.RU,
            VehicleModelString.PRO_MASTER,
            VehicleModelString.DT25,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModelString {
        String TORO  = "Toro";
        String STRADA = "Strada";
        String G_CHEROKEE = "G.Cherokee";
        String BEV = "500BEV";
        String COMPASS = "Compass";
        String RENEGADE = "Renegade";
        String TORO_MCA = "ToroMCA";
        String DUV = "598";
        String DUCATO_MCA = "250";
        String ARGOX = "363";
        String FASTBACK = "376";
        String DT = "DT";
        String DS = "DS";
        String DJ_D2 = "DJ/D2";
        String RU = "RU";
        String PRO_MASTER = "637MCA";
        String DT25 = "DT25";
    }

    /**
     * Constants for Vehicle Model.
     * G_CHEROKEE is WL device
     */
    @IntDef({
            VehicleModel.TORO,
            VehicleModel.STRADA,
            VehicleModel.BEV,
            VehicleModel.G_CHEROKEE,
            VehicleModel.COMPASS,
            VehicleModel.RENEGADE,
            VehicleModel.TORO_MCA,
            VehicleModel.DUV,
            VehicleModel.DUCATO_MCA,
            VehicleModel.ARGOX,
            VehicleModel.FASTBACK,
            VehicleModel.DT,
            VehicleModel.DS,
            VehicleModel.DJ_D2,
            VehicleModel.RU,
            VehicleModel.PRO_MASTER,
            VehicleModel.DT25,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        int TORO = 0;
        int STRADA = 1;
        int BEV = 2;
        int G_CHEROKEE = 3;
        int COMPASS = 4;
        int RENEGADE = 5;
        int TORO_MCA = 6;
        int DUV = 7;
        int DUCATO_MCA = 8;
        int ARGOX = 9;
        int FASTBACK = 10;
        int DT = 11;
        int DS = 12;
        int DJ_D2 = 13;
        int RU = 14;
        int PRO_MASTER = 15;
        int DT25 = 16;
    }

    /**
     * Sting Constants for Can Architecture.
     */
    @StringDef({
            CanArchitectureString.P_NET
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CanArchitectureString {
        String P_NET = "PNet";
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface CanArchitecture {
        int P_NET = 3;
    }

    /**
     * All Vehicle Configs for feature set.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PNetVehicleProxy {
        String CAN_ARCHITECTURE = "CAN_ARCHI";
    }

    /**
     * Constants for swap memory seat preferences from edit profile screen
     */
    @IntDef({
            SwapMemorySeatPreference.MEMORY_SEAT_NONE,
            SwapMemorySeatPreference.MEMORY_SEAT_ONE,
            SwapMemorySeatPreference.MEMORY_SEAT_TWO,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SwapMemorySeatPreference {
        int MEMORY_SEAT_NONE  = 0;
        int MEMORY_SEAT_ONE = 1;
        int MEMORY_SEAT_TWO = 2;
    }

    /**
     * Constants for setting module info from which fn
     */
    @StringDef({
            SaveModuleValues.FROM_PROVIDER,
            SaveModuleValues.BULK_INSERT,
            SaveModuleValues.FROM_ADD_ACCOUNT,
            SaveModuleValues.MANAGER_CLASS,
            SaveModuleValues.FROM_CLOUD,
            SaveModuleValues.FROM_PROVIDER_UPDATE,
            SaveModuleValues.SET_ALL_PROFILE_DATA_FROM_SECOND_PARTY_APP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SaveModuleValues {
        String FROM_PROVIDER  = "from_provider";
        String BULK_INSERT  = "bulk_insert";
        String FROM_ADD_ACCOUNT  = "from_add_account";
        String MANAGER_CLASS= "manager_class";
        String FOR_DEALER_MODE = "for_dealer_mode";
        String FROM_CLOUD = "from_cloud";
        String FROM_PROVIDER_UPDATE = "from_provider_update";
        String SET_ALL_PROFILE_DATA_FROM_SECOND_PARTY_APP = "set_all_profile_data_from_second_party_app";

    }

    /**
     * Constants for app event type
     */
    @IntDef({
            AppEventType.GET_STARTED_COMPLETE,
            AppEventType.FCA_BUTTON_PRESS,
            AppEventType.LOCAL_PROFILE_CREATION_COMPLETE,
            AppEventType.TUTORIAL_REQUEST
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AppEventType {
        int GET_STARTED_COMPLETE  = 0;
        int FCA_BUTTON_PRESS = 1;
        int LOCAL_PROFILE_CREATION_COMPLETE = 2;
        int TUTORIAL_REQUEST = 3;
    }

    /**
     * Constants for additional language proxy code
     */
    @IntDef({
            AdditionalLanguageProxiCode.ARABIC,
            AdditionalLanguageProxiCode.CZECH,
            AdditionalLanguageProxiCode.SLOVAK,
            AdditionalLanguageProxiCode.HUNGARIAN
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AdditionalLanguageProxiCode {
        int ARABIC = 4;
        int CZECH = 32;
        int SLOVAK = 64;
        int HUNGARIAN = 128;
    }
}
