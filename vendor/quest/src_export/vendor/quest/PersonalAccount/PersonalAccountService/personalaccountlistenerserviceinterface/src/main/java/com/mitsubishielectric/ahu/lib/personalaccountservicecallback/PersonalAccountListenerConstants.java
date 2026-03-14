/**
 * @file        PersonalAccountListenerConstants.java
 * @brief       This constant class is defines account listener values for other modules.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Tony.
 */

package com.mitsubishielectric.ahu.lib.personalaccountservicecallback;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief PersonalAccountListenerConstants Class is defines account listener property values.
 */
public final class PersonalAccountListenerConstants {

    private PersonalAccountListenerConstants() {
    }

    /**
     *  Operation Status constants.
     */
    @IntDef({OperationStatus.ACCOUNT_CHANGING,
            OperationStatus.ACCOUNT_CHANGED_VIA_MEMORY_SEAT,
            OperationStatus.ACCOUNT_CHANGED_VIA_ACCOUNT_HMI,
            OperationStatus.ACCOUNT_CHANGED_VIA_DELETION,
            OperationStatus.ACCOUNT_DATA_LOADED,
            OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL,
            OperationStatus.ACCOUNT_CHANGED_VIA_RESET,
            OperationStatus.ACCOUNT_DELETING,
            OperationStatus.ACCOUNT_SWITCHING,
            OperationStatus.ACCOUNT_LOADED,
            OperationStatus.VALET_MODE_ACTIVATED,
            OperationStatus.VALET_MODE_DEACTIVATED,
            OperationStatus.LANGUAGE_SET_READY,
            OperationStatus.FCA_ACCOUNT_LOCAL_PROFILE_COMPLETE,
            OperationStatus.FCA_ACCOUNT_GET_STARTED_COMPLETE,
            OperationStatus.PROFILE_CREATION_COMPLETE,
            OperationStatus.FCA_ACCOUNT_EDIT_PROFILE,
            OperationStatus.TUTORIAL_REQUEST,
            OperationStatus.CLOUD_ACCOUNT_DATA_LOADED,})
    @Retention(RetentionPolicy.SOURCE)
    public @interface OperationStatus {
        int ACCOUNT_CHANGING = 1;
        int ACCOUNT_CHANGED_VIA_MEMORY_SEAT = 2;
        int ACCOUNT_CHANGED_VIA_ACCOUNT_HMI = 3;
        int ACCOUNT_CHANGED_VIA_DELETION = 4;
        int ACCOUNT_DATA_LOADED = 5;
        int ACCOUNT_CHANGED_VIA_DELETE_ALL = 6;
        int ACCOUNT_CHANGED_VIA_RESET = 7;
        int ACCOUNT_DELETING = 8;
        int ACCOUNT_SWITCHING = 9;
        int ACCOUNT_LOADED = 10;
        int VALET_MODE_ACTIVATED = 11;
        int VALET_MODE_DEACTIVATED = 12;
        int LANGUAGE_SET_READY = 13;
        int FCA_ACCOUNT_LOCAL_PROFILE_COMPLETE = 14;
        int FCA_ACCOUNT_GET_STARTED_COMPLETE = 15;
        int PROFILE_CREATION_COMPLETE = 16;
        int FCA_ACCOUNT_EDIT_PROFILE = 17;
        int TUTORIAL_REQUEST = 18;
        int CLOUD_ACCOUNT_DATA_LOADED = 21;
    }

    /**
     *  Operation Status constants.
     */
    @IntDef({ProfileChangePreference.ACCOUNT_KEEP_CURRENT,
            ProfileChangePreference.ACCOUNT_DEFAULT,
            ProfileChangePreference.ACCOUNT_CHANGED_VIA_OTHER_OPERATION
            })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProfileChangePreference {
        int ACCOUNT_KEEP_CURRENT = 1;
        int ACCOUNT_DEFAULT = 2;
        int ACCOUNT_CHANGED_VIA_OTHER_OPERATION = 0;
    }

    /**
     *  Operation Status constants for clear personal data.
     */
    @IntDef({RequestType.REQUEST_TYPE_HMI,
            RequestType.REQUEST_TYPE_REMOTE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RequestType {
        int REQUEST_TYPE_HMI = 0;
        int REQUEST_TYPE_REMOTE = 1;
    }


    public static final String BINDER_TYPE = "binderType";
    public static final int BINDER_PERSONAL_ACCOUNT_HMI_TYPE = 2;
    public static final int BINDER_DEFAULT_TYPE = 0;
    public static final String SERVICE_BIND_ACTION = "com.mitsubishielectric.ahu.BIND_ACTION_OTHER_APP";
    public static final String PROFILE_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice."
            + "personalaccountservice";
    public static final String PROFILE_SERVICE_CLASS_NAME = ".PersonalAccountService";


    /**
     * Constants related to URI's exposed to other modules
     */
    public static final String PA_PROVIDER_NAME = "com.mitsubishielectric.ahu"
            + ".appservice.personalaccountservice.data.database.PersonalAccountProvider";
    public static final String PATH_ACCOUNT = "account";
    public static final String PATH_MEDIA = "media";
    public static final String PATH_PHONE = "phone";
    public static final String PATH_RADIO = "radio";
    public static final String PATH_VEHICLE = "vehicle";
    public static final String PATH_ANTI_THEFT = "anti_theft";
    public static final String PATH_CAMERA = "camera";
    public static final String PATH_COMPASS = "compass";
    public static final String PATH_SW_UPDATE = "sw_update";
    public static final String PATH_ENG_MODE = "eng_mode";
    public static final String PATH_DEAL_MODE = "deal_mode";
    public static final String PATH_LAUNCHER = "launcher";
    public static final String PATH_MENU_BAR = "menu_bar";
    public static final String PATH_APP_DRAWER = "app_drawer";
    public static final String PATH_STATUS_BAR = "status_bar";
    public static final String PATH_NAVIGATION = "navigation";
    public static final String PATH_CLOUD = "cloud";

    /**
     * Constant to indicate data key column in account data table
     */
    public static final String COLUMN_DATA_KEY = "data_key";

    /**
     * Constant to indicate data value in account data table
     */
    public static final String COLUMN_DATA_VALUE = "data_value";

    /**
     * Constant to indicate account id column.
     */
    public static final String COLUMN_ACCOUNT_ID = "account_id";

    /**
     * Constant to indicate account name column.
     */
    public static final String COLUMN_ACCOUNT_NAME = "account_name";

    /**
     * Constant to indicate memory seat position.
     */
    public static final String COLUMN_MEMORY_SEAT_POSITION = "memory_seat_position";

    /**
     * Constant to indicate first resource id column.
     */
    public static final String COLUMN_FIRST_RESOURCE_ID = "first_resource_id";

    /**
     * Constant to indicate second resource id column.
     */
    public static final String COLUMN_SECOND_RESOURCE_ID = "second_resource_id";

    /**
     * Constant to indicate category type column.
     */
    public static final String COLUMN_CATEGORY_TYPE = "category_type";

    /**
     * Constant to indicate category type column.
     */
    public static final String COLUMN_CATEGORY_NAME = "category_name";

    /**
     * Constant to indicate category type column.
     */
    public static final String VALUE_TEXT_ICON = "TextIcon";

    /**
     * Constant to indicate restore account to default status success.
     */
    public static final int RESTORE_ACCOUNT_TO_DEFAULT_STATUS_SUCCESS = 0;

    /**
     * Constant to indicate restore account to default status failure.
     */
    public static final int RESTORE_ACCOUNT_TO_DEFAULT_STATUS_FAILURE = 1;

    /**
     * Constant to indicate clear personal account data status success.
     */
    public static final int CLEAR_PERSONAL_ACCOUNT_DATA_SUCCESS = 0;

    /**
     * Constant to indicate clear personal account data status success.
     */
    public static final int CLEAR_PERSONAL_ACCOUNT_DATA_FAILURE = 1;

}