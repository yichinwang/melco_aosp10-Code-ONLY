/**
 * @file ScreenConfig.java
 * @brief ScreenConfig class provides constant value for the app.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.common.constant;

import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.components.temperature.TemperatureView;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class the screen size details and the vehicle model.
 */
public class ScreenConfig implements DefaultConfig {

    /**
     * Static reference of the class.
     */
    private static  final ScreenConfig SCREEN_CONFIG = new ScreenConfig();

    /**
     * Instance of the model name.
     */
    private int mVehicleModelId;

    /**
     * Instance of the climate widget.
     */
    private boolean mClimateWidgetVisible = false;

    /**
     * Instnace of the screen size.
     */
    private int mScreenSize;

    /**
     * Instnace of the can architecture.
     */
    private int mCanArchtr;

    /**
     * Instance of Driver side
     */
    private int mDriverSide;

    /**
     * Instance of Util.
     */
    private IUtil mUtil = Util.getInstance();

    /**
     * Variable to set LogUtility object
     */
    private LogUtility mLogUtility;

    /**
     * Default constructor.
     */
    private ScreenConfig() {
        mVehicleModelId = DEFAULT_MODEL_ID;
        mScreenSize = SCREEN_SIZE;
        mCanArchtr = CAN_ARCHTR;
        mDriverSide = Constants.DEFAULT_INDEX_VALUE;
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @breif Method to get instance of the constant class.
     * @return Current single instance of the object.
     */
    public static ScreenConfig getInstance() {
        return SCREEN_CONFIG;
    }

    /**
     * @breif Method to get driver side
     * @return Driver side
     */
    public int getDriverSide() {
        return mDriverSide;
    }

    /**
     * @breif Setting the driver side
     * @param driverSide Driver side
     */
    public void setDriverSide(int driverSide) {
        this.mDriverSide = driverSide;
    }

    /**
     * @breif Setting the vehicle model
     * @param modelId current model id.
     */
    public void setVehicleModel(int modelId) {
        this.mVehicleModelId = modelId;
    }

    /**
     * @breif Instance of the screen seze.
     * @param size current screen size.
     */
    public void setScreenSize(int size) {
        this.mScreenSize = size;
    }

    /**
     * @breif Instance of the CAN architecture.
     * @param canArchtr current screen size.
     */
    public void setCanArchitectureId(int canArchtr) {
        this.mCanArchtr = canArchtr;
    }


    /**
     * @breif Screen size
     * @return current screen size.
     */
    public int getCurrentScreenSize() {
        return this.mScreenSize;
    }

    /**
     * @breif Instance of the vehicle model
     * @return Name of the model.
     */
    public int getCurrentVehicleModelId() {
        return this.mVehicleModelId;
    }

    /**
     * @breif Instance of the vehicle model
     * @return Name of the model.
     */
    public boolean isSevenInch() {
        return this.mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH;
    }

    /**
     * @breif Instance of the vehicle model
     * @return Name of the model.
     */
    public boolean isEightPointFour() {
        return this.mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR;
    }

    /**
     * @breif Instance of the vehicle model
     * @return Name of the model.
     */
    public boolean isTenPointOne() {
        return this.mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE;
    }

    /**
     * @breif Instance of the vehicle model
     * @return Name of the model.
     */
    public boolean isTenPointTwoFive() {
        return this.mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH;
    }

    /**
     * @breif Instance of the vehicle model
     * @return Name of the model.
     */
    public boolean isTenPointOneP() {
        return this.mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isToroVehicle() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.TORO;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isStradaVehicle() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.STRADA;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isBevVehicle() {
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_IS_BEV_VEHICLE);
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.BEV;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isGChreokeeVehicle() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.G_CHEROKEE;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isCompassVehicle() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.COMPASS;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isToroMcaVehicle() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.TORO_MCA;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isRenegadeVehicle() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.RENEGADE;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isDucatoVehicle() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.DUCATO;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isTipoVehicle() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.TIPO;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isDuvVehicle() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.D_UV;
    }

    /**
     * Constants for Back Hard Key
     */
    public boolean isBackHkAllowed() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return isDsVehicle() && isEightPointFour();
    }

    /**
     * Constants for HDCC Vehicle Model.
     */
    public boolean isHdccVehicle() {
        return mVehicleModelId == ComfortSeatInterfaceConstants.VehicleModel.HDCC;
    }

    /**
     * Constants for DT Vehicle Model.
     */
    public boolean isDtVehicle() {
        return mVehicleModelId == ComfortSeatInterfaceConstants.VehicleModel.DT;
    }

    /**
     * Constants for DS Vehicle Model.
     */
    public boolean isDsVehicle() {
        return mVehicleModelId == ComfortSeatInterfaceConstants.VehicleModel.DS;
    }

    /**
     * Constants for RU Vehicle Model.
     */
    public boolean isRuVehicle() {
        return mVehicleModelId == ComfortSeatInterfaceConstants.VehicleModel.RU;
    }

    /**
     * Constants for Promaster Vehicle Model.
     */
    public boolean isPromasterVehicle() {
        return mVehicleModelId == ComfortSeatInterfaceConstants.VehicleModel.PROMASTER;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isArgox() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.B_UV;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isFastback() {
        return mVehicleModelId == HvacServiceInterfaceConstants.VehicleModel.FASTBACK;
    }

    /**
     * @brief Method to provide the current view id for the climate front
     *        HVAC control page.
     * @return Return the respective view id.
     */
    public int getFrontHvacControlViewId() {
        TraceLog.entryLog();
        TemperatureView.Type type;
        type = getFrontTemperatureType();
        TraceLog.log(Log.INFO, Constants.TAG, "getFrontHvacControlViewId" + type);
        int id;
        if (isSevenInch() && (isRenegadeVehicle() || isToroMcaVehicle())) {
            id = R.layout.fragment_front_hvac_control_renegade;
        } else if (isSevenInch() && Util.getInstance().getDriverSide()
                == HvacServiceInterfaceConstants.DriverSide.RIGHT) {
            if (isSevenInch() && mUtil.isPnetArchitecture()) {
                if (type == TemperatureView.Type.AUTOMATIC) {
                    id = R.layout.fragment_front_hvac_control_renegade;
                    TraceLog.log(Log.INFO, Constants.TAG, "Auto_right");
                    mLogUtility.info(Constants.LOG_CLIMATE_HMI_FRONT_HAVC_CONTROL_AUTO_RIGHT);
                } else {
                    id = R.layout.fragment_front_hvac_control_renegade_manual;
                    TraceLog.log(Log.INFO, Constants.TAG, "manual_right");
                    mLogUtility.info(Constants.LOG_CLIMATE_HMI_FRONT_HAVC_CONTROL_MANUAL_RIGHT);
                }
            } else {
                id = R.layout.fragment_front_hvac_control_right_side;
            }
        } else if (isSevenInch() || isTenPointTwoFive()) {
            if (isSevenInch() && mUtil.isPnetArchitecture()) {
                TraceLog.log(Log.INFO, Constants.TAG, "RU vehicle model");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_RU_VEHICLE_MODELS);
                if (type == TemperatureView.Type.AUTOMATIC) {
                    id = R.layout.fragment_front_hvac_control_renegade;
                    TraceLog.log(Log.INFO, Constants.TAG, "Auto_left");
                } else {
                    id = R.layout.fragment_front_hvac_control_renegade_manual;
                    TraceLog.log(Log.INFO, Constants.TAG, "manual_left");
                    mLogUtility.info(Constants.LOG_CLIMATE_HMI_FRONT_HAVC_CONTROL_MANUAL_LEFT);
                }
            } else {
                TraceLog.log(Log.INFO, Constants.TAG, "Not RU vehicle model");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_NOT_RU_VEHICLE_MODELS);
                id = R.layout.fragment_front_hvac_control;
            }
        } else if (isTriModeAvailable()) {
            id = R.layout.fragment_front_hvac_control_trimode;
        } else {
            id = R.layout.fragment_front_hvac_control;
        }
        TraceLog.exitLog();
        return id;
    }

    /**
     * @brief Method to provide the current view id for the climate driver
     *        seats page.
     * @return Return the respective view id.
     */
    public int getPassengerFragmentViewId() {
        TraceLog.entryLog();
        int id;
        if (!isSeatTabAvailable()) {
            id = R.layout.fragment_climate_passenger_wl;
        } else {
            id = R.layout.fragment_climate_passenger;
        }
        TraceLog.exitLog();
        return id;
    }

    /**
     * @breif Instance of the CAN architecture.
     * @return  Return the respective architecture.
     */
    public int getCanArchitectureId() {
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_CANARCH, this.mCanArchtr);
        return this.mCanArchtr;
    }

    /**
     * @brief Method to provide the current view id for the climate driver
     *        seats page.
     * @return Return the respective view id.
     */
    public int getDriverFragmentViewId() {
        TraceLog.entryLog();
        int id;
        if (!isSeatTabAvailable()) {
            id = R.layout.fragment_climate_driver_wl;
        } else {
            id = R.layout.fragment_climate_driver;
        }
        TraceLog.exitLog();
        return id;
    }

    /**
     * @brief Method to provide the current view id for the climate front
     *        HVAC control page.
     * @return Return the respective view id.
     */
    public int getClimateMaxWidgetViewId() {
        int id;
        if (isWidgetAirflowView()) {
            if (!mUtil.isPnetArchitecture()) {
                id = R.layout.fragment_climate_widget_airflow_details;
            } else {
                id = R.layout.fragment_climate_pnet_widget_airflow_details;
            }
        } else {
            id = R.layout.fragment_climate_widget_details;
        }
        return id;
    }

    /**
     * @brief Method to set climate widget visibility.
     */
    public void setWidgetVisible(boolean visible) {
        this.mClimateWidgetVisible = visible;
    }

    /**
     * @brief Method to get climate widget visibility.
     * @return Return the visible.
     */
    public boolean getWidgetVisible() {
        return mClimateWidgetVisible;
    }

    /**
     * @brief Method to provide the current view id for the climate front
     *        HVAC off control page.
     * @return Return the respective view id.
     */
    public int getFrontHvacControlOffViewId() {
        return R.layout.fragment_front_off_hvac_control;
    }

    /**
     * @brief Method to provide the current view id for the climate front
     *        HVAC control page.
     * @return Return the respective view id.
     */
    public int getFrontAutoHvacControlViewId() {
        int id;
        if (isTriModeAvailable() && !isAlternateTriModeAvailable()) {
            id = R.layout.fragment_frontauto_on_trimode;
        } else {
            id = R.layout.fragment_frontauto_on_airflow617;
        }
        return id;
    }

    /**
     * @brief Method to provide the current view id for the climate front
     *        HVAC off control page.
     * @return Return the respective view id.
     */
    public int getFrontAutoHvacControlOffViewId() {
        return R.layout.fragment_frontauto_off;
    }

    /**
     * @breif Method to check the rear tabe is available.
     * @return Available or not.
     */
    public boolean isAutoSeatTabAvailable() {
        return false;
    }

    /**
     * @breif Method to check the rear tabe is available.
     * @return Available or not.
     */
    public boolean isSeatTabAvailable() {
        boolean isAlternate = isAlternateTriModeAvailable();
        boolean isTenPointTwoFive = ScreenConfig.getInstance().isTenPointTwoFive();
        boolean seatTabStatus;
        if (isAlternate) {
            seatTabStatus = !isTenPointTwoFive;
        } else {
            boolean isTriMode = isTriModeAvailable();
            boolean airFlowMode = isAirflowModeAvailable();
            seatTabStatus = !isTriMode && airFlowMode && !isTenPointTwoFive;
            mLogUtility.info(Constants.LOG_CLIMATE_IS_AIRFLOW_AVAILABLE, airFlowMode);
            mLogUtility.info(Constants.LOG_CLIMATE_IS_TRIMODE_AVAILABLE, isTriModeAvailable());
        }
        TraceLog.log(Constants.TAG, "7-Flag 10.25 status" + isTenPointTwoFive);
        TraceLog.log(Constants.TAG, "7-Flag status" + isAlternate + " : " + seatTabStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_IS_ALTERNATIVE, isAlternate);
        return seatTabStatus;
    }


    /**
     * @breif Method to check the
     * @return Airflow mode available
     */
    public boolean isAirflowModeAvailable() {
        return ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE)
                .getAvailability();
    }

    /**
     * @breif Method to check the
     * @return Tri mode available
     */
    public boolean isTriModeAvailable() {
        return ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE).getAvailability();
    }

    /**
     * @breif Method to check the
     * @return Alternate tri mode available
     */
    public boolean isAlternateTriModeAvailable() {
        return ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants
                        .FeatureKind.FEATURE_ALTERNATE_TRI_MODE).getAvailability();
    }

    /**
     * @breif Method to update the type of the temperature.
     * @return Type
     */
    public TemperatureView.Type getFrontTemperatureType() {
        TemperatureView.Type type;
        if (Util.getInstance().isFrontAutoTempStateType()) {
            type = TemperatureView.Type.AUTOMATIC;
        } else {
            type = TemperatureView.Type.MANUAl;
        }

        /*
         * For compass and G- Chreokee has only manual in both case*/
        if (isTenPointOne() || isEightPointFour()) {
            type = TemperatureView.Type.MANUAl;
        }
        return type;
    }


    /**
     * @breif Method to check whether we need to show Temp text.
     * @return boolean
     */
    public boolean isTemperatureTextRequired() {
        boolean isRequired = false;
        if (Util.getInstance().isFrontAutoTempStateType()) {
            isRequired = true;
        }

        return isRequired;
    }

    /**
     * @breif Method to check whether we need to show rear Temp text.
     * @return boolean
     */
    public boolean isRearTemperatureTextRequired() {
        boolean isRequired = false;
        if (Util.getInstance().isRearAutoTempStateType()) {
            isRequired = true;
        }
        TraceLog.log(Constants.TAG, "isRearTemp text " + isRequired);
        return isRequired;
    }


    /**
     * @breif Method to update the type of the temperature.
     * @return Type
     */
    public TemperatureView.Type getRearTemperatureType() {
        TemperatureView.Type type;
        if (Util.getInstance().isRearAutoTempStateType()) {
            type = TemperatureView.Type.AUTOMATIC;
        } else {
            type = TemperatureView.Type.MANUAl;
        }

        /*
         * For compass and G- Chreokee has only manual in both case*/
        if (isTenPointOne() || isEightPointFour()) {
            type = TemperatureView.Type.MANUAl;
        }
        return type;
    }

    /**
     * @breif Method to check widget is having airflow view or not.
     * @return available or not
     */
    public boolean isWidgetAirflowView() {
        boolean status = isAirflowModeAvailable();
        mLogUtility.info(Constants.LOG_CLIMATE_ISAIRFLOWAVAILABLE, status);
        TraceLog.log(Log.INFO, Constants.TAG, "isWidgetAirflowView status : " + status);
        return status;
    }

    /**
     * @brief  Method to provide the current view id for the climate rear page.
     * @return Return the respective view id.
     */
    public int getRearViewId() {
        TraceLog.entryLog();
        TemperatureView.Type type;
        int id;
        if (isSevenInch() && mUtil.isPnetArchitecture()) {
            type = getRearTemperatureType();
            TraceLog.log(Log.INFO, Constants.TAG, "getRearViewId" + type);
            if (type == TemperatureView.Type.AUTOMATIC) {
                id = R.layout.fragment_climate_rear_auto;
            } else {
                id = R.layout.fragment_climate_rear;
            }
        } else {
            id = R.layout.fragment_climate_rear;
        }
        TraceLog.exitLog();
        return id;
    }
}