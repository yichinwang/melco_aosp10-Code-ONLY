/**
 * @file      AntiTheftConstants.java
 * @brief     AntiTheftConstants class defines the constant variables used in AntiTheft HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan & Kavya B
 */

package com.mitsubishielectric.ahu.app.antitheft.common.constant;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief AntiTheftConstants class defines the constant variables used in AntiTheft HMI.
 */
public final class AntiTheftConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "ANTITHEFT_HMI";

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;

    /**
     * Constant for default value for cancel status value.
     */
    public static final int DEFAULT_CANCEL_STATUS_VALUE = 0;

    /**
     * Constant to denote binder type.
     */
    public static final String ANTITHEFT_BINDER_TYPE = "binderType";

    /**
     * Constant for default int value.
     */
    public static final int INVALID_RECEIPT_NUMBER = -1;

    /**
     * Constant to denote full screen popup height
     */
    public static final int POPUP_HEIGHT = 500;

    /**
     * Constant to denote full screen popup width
     */
    public static final int POPUP_WIDTH = 1500;

    /**
     * Constant to denote length of entered pin
     */
    public static final int ANTITHEFT_PIN_LENGHTH = 4;

    /**
     * Constant for max number of running task
     */
    public static final int RUNNING_TASK_BASE_INDEX = 0;

    /**
     * Constant for key name to start antitheft
     */
    public static final String ANTI_THEFT_MODE_CALLED_KEY = "Antitheft_Mode_Called";

    /**
     * Constant defining EMPTY_TEXT used in view.
     */
    public static final String EMPTY_TEXT = "";

    /**
     * Constant for Default Byte Value
     */
    public static final byte DEFAULT_BYTE_VALUE = 0;
    public static final byte DEFAULT_BYTE_VALUE1 = 1;
    public static final byte DEFAULT_BYTE_VALUE2 = 2;
    public static final byte DEFAULT_RESULT_SIZE = 3;
    public static final byte DEFAULT_STATUS_SIZE = 9;

    /**
     * Constant for AntiTheft Status
     */
    public static final int NOT_STARTED = 0;
    public static final int VIN_EVALUATION_KEY_OFF = 1;
    public static final int VIN_EVALUATION_KEY_ACC = 2;
    public static final int VIN_EVALUATION_KEY_ON = 3;
    public static final int RECEIVED_VIN_STORE = 4;
    public static final int TLM_BLOCKED_MANUAL_CODE = 5;
    public static final int TLM_BLOCKED_MANUAL_CODE_NG = 6;
    public static final int TLM_BLOCKED = 7;
    public static final int TLM_OPERATIVE = 8;
    public static final int VIN_EVALUATION_TIME_OUT = 9;

    /**
     * Constant for AntiTheft results
     */
    public static final int IN_PROGRESS = 0;
    public static final int NOT_SUCCESSFULLY = 1;
    public static final int SUCCESSFULLY = 2;

    /**
     * Constant for pop up close button request code.
     */
    public static final int CLOSE_BUTTON_REQUEST_CODE = 1001;

    /**
     * Constant for pop up ok button request code.
     */
    public static final int OK_BUTTON_REQUEST_CODE = 1002;

    /**
     * Constant for default priority.
     */
    public static final int POPUP_PRIORITY = 6;

    /**
     * Constant for pop up timout.
     */
    public static final int POPUP_TIMEOUT = 0;

    /**
     * Constant for pop up dispose status.
     */
    public static final int DISPLAY_STATUS_DISPOSE = 2;

    /**
     * Constant for pop up display status.
     */
    public static final int DISPLAY_STATUS_SHOW = 0;

    /**
     * Constant for keeping count of cancel popup.
     */
    public static final int CANCEL_POPUP_COUNT = 1;

    /**
     * Constant for pop up timout of blocked attempt wait.
     */
    public static final int POPUP_TIMEOUT_BLOCKED_ATTEMPT_WAIT = 30 * 60 * 1000;

    /**
     * Constant for keeping the Antitheft package name.
     */
    public static final String ANTITHEFT_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.antitheft";

    /**
     * Constant for keeping the vehicle package name.
     */
    public static final String VEHICLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";

    /**
     * Constant for keeping the climate package name.
     */
    public static final String CLIMATE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.climate";

    /**
     * Constant for keeping the NormalRVC package name.
     */
    public static final String NORMAL_RVC_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.normalrvc";

    /**
     * Constant for keeping the Electric Pages (BEV) package name.
     */
    public static final String BEV_PAGES_PACKAGE_NAME = "com.fca.uconnect.batteryvehicle";

    /**
     * Constant for keeping the Hybrid Electric Pages (PHEV) package name.
     */
    public static final String HYBRID_PAGES_PACKAGE_NAME = "com.fca.uconnect.phev";

    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService";

    /**
     * Constant for keeping the AppDrawer package name.
     */
    public static final String APP_DRAWER_PACKAGE_NAME = "com.mitsubishielectric.ahu.appdrawer";

    /**
     * Constant to indicate display x coordinate position
     */
    public static final int X_POSITION = 0;

    /**
     * Constant to indicate display y coordinate position
     */
    public static final int Y_POSITION = 0;

    /**
     * Constant to indicate display clear image
     */
    public static final int ANTITHEFT_MIN_PIN_LENGHTH = 1;

    /**
     * Constant to default value for screen resolution
     */
    public static final int DEFAULT_VALUE_SCREEN = 0;


    /**
     * Id for AntiTheftManualId.
     */
    @IntDef({
            AntiTheftManualId.ZERO_ID,
            AntiTheftManualId.ONE_ID,
            AntiTheftManualId.TWO_ID,
            AntiTheftManualId.THREE_ID,
            AntiTheftManualId.FOUR_ID,
            AntiTheftManualId.FIVE_ID,
            AntiTheftManualId.SIX_ID,
            AntiTheftManualId.SEVEN_ID,
            AntiTheftManualId.EIGHT_ID,
            AntiTheftManualId.NINE_ID
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AntiTheftManualId {
        int ZERO_ID = 0;
        int ONE_ID = 1;
        int TWO_ID = 2;
        int THREE_ID = 3;
        int FOUR_ID = 4;
        int FIVE_ID = 5;
        int SIX_ID = 6;
        int SEVEN_ID = 7;
        int EIGHT_ID = 8;
        int NINE_ID = 9;

    }

    /**
     * Id for AntiTheftManual.
     */
    @IntDef({
            AntiTheftManual.ZERO,
            AntiTheftManual.ONE,
            AntiTheftManual.TWO,
            AntiTheftManual.THREE,
            AntiTheftManual.FOUR,
            AntiTheftManual.FIVE,
            AntiTheftManual.SIX,
            AntiTheftManual.SEVEN,
            AntiTheftManual.EIGHT,
            AntiTheftManual.NINE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AntiTheftManual {
        byte ZERO = (byte) 0x30;
        byte ONE = (byte) 0x31;
        byte TWO = (byte) 0x32;
        byte THREE = (byte) 0x33;
        byte FOUR = (byte) 0x34;
        byte FIVE = (byte) 0x35;
        byte SIX = (byte) 0x36;
        byte SEVEN = (byte) 0x37;
        byte EIGHT = (byte) 0x38;
        byte NINE = (byte) 0x39;

    }

    /**
     * Id for AntiTheft Result Id.
     */
    @IntDef({
            ResultId.MANUAL_CODE_INPUT_ID,
            ResultId.OK_ID

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ResultId {
        int MANUAL_CODE_INPUT_ID = 1;
        int OK_ID = 2;
    }

    /**
     * Id for AntiTheft manualRequest Id.
     */
    @IntDef({
            Result.MANUAL_CODE_INPUT,
            Result.OK

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Result {
        byte MANUAL_CODE_INPUT = (byte) 0X01;
        byte OK = (byte) 0X02;
    }

    /**
     * @brief Constant for VehicleConfigProxy
     */
    public @interface VehicleConfigProxy {
        String VEHICLE_LINE_CONFIGURATION = "PROXI_BRAND_CONFIGURATION_2";
    }

    /**
     * Constants values for Build Configuration proxy parameter.
     */
    @IntDef({
            BuildConfiguration2Type.UNBRANDED,
            BuildConfiguration2Type.FIAT,
            BuildConfiguration2Type.LANCIA,
            BuildConfiguration2Type.ALFA_ROMEO,
            BuildConfiguration2Type.FIAT_PROFESSIONAL,
            BuildConfiguration2Type.ABARTH,
            BuildConfiguration2Type.MASERATI,
            BuildConfiguration2Type.FERRARI,
            BuildConfiguration2Type.CHRYSLER,
            BuildConfiguration2Type.DODGE,
            BuildConfiguration2Type.JEEP,
            BuildConfiguration2Type.RAM,
            BuildConfiguration2Type.SRT,
            BuildConfiguration2Type.PSA_CITROGEN,
            BuildConfiguration2Type.PSA_PEUGEOT,
            BuildConfiguration2Type.FORD,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BuildConfiguration2Type {
        int UNBRANDED = 0;
        int FIAT = 1;
        int LANCIA = 2;
        int ALFA_ROMEO = 3;
        int FIAT_PROFESSIONAL = 4;
        int ABARTH = 5;
        int MASERATI = 6;
        int FERRARI = 7;
        int CHRYSLER = 8;
        int DODGE = 9;
        int JEEP = 10;
        int RAM = 11;
        int SRT = 12;
        int PSA_CITROGEN = 13;
        int PSA_PEUGEOT = 14;
        int FORD = 15;
    }


    /**
     * @brief Constructor for the class
     */
    private AntiTheftConstants() {
    }
}
