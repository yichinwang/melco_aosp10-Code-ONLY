/**
 * @file        PersonalAccountVehicleConfigManager.java
 * @brief       This class interacts with vehicle configuration reader service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODEL_YEAR_DT25;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class interacts with vehicle configuration reader service.
 */
public class PersonalAccountVehicleConfigManager {

    /**
     * Member variable to store static instance of PersonalAccountVehicleConfigManager.
     */
    private static PersonalAccountVehicleConfigManager sPersonalAccountVehicleConfigManager = null;

    /**
     * Constant to denote vehicle line configuration proxi
     */
    private static final String PROXI_VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";

    /**
     * Constant to denote vehicle model proxi
     */
    private static final String PROXI_VEHICLE_MODEL = "VEHICLE_MODEL";

    /**
     * Constant to denote vehicle line configuration proxi
     */
    private static final String PROXI_COUNTRY_CODE = "PROXI_COUNTRY_CODE";

    /**
    * Constant to denote pnet vehicle line configuration proxi
    */
    private static final String PNET_PROXI_COUNTRY_CODE = "PNET_PROXI_COUNTRY_CODE";

    /**
     * Constant to denote pnet vehicle line destination proxi
     */
    private static final String PNET_PROXI_DESTINATION = "PNET_PROXI_DESTINATION";

    /**
     * Constant to denote Atlantis vehicle line for memory set & recall
     */
    private static final String PROXI_SET_RECALL = "PROXI_MEMORY_SYSTEM";

    /**
     * Constant to denote pnet vehicle line for memory set & recall
     */
    private static final String PNET_PROXI_SET_RECALL = "PNET_PROXI_MSM";

    /**
     * Constant to denote CAN NODE 35
     */
    private static final String PROXI_CAN_NODE_35 = "PROXI_CAN_NODE_35";

    /**
     * Constant to denote to Model year
     */
    private static final String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief Default constructor
     */
    private PersonalAccountVehicleConfigManager() {
    }

    /**
     * @brief Method to get instance of PersonalAccountVehicleConfigManager class.
     *
     * @return PersonalAccountVehicleConfigManager : Instance of PersonalAccountVehicleConfigManager class.
     */
    public static PersonalAccountVehicleConfigManager getInstance() {
        if (sPersonalAccountVehicleConfigManager == null) {
            sPersonalAccountVehicleConfigManager = new PersonalAccountVehicleConfigManager();
        } else {
            TraceLog.log(Log.INFO, TAG, "sPersonalAccountVehicleConfigManager is not null");
        }
        return sPersonalAccountVehicleConfigManager;
    }

    /**
     * @brief Method is called to get vehicle model.
     * @return int : Returns vehicle model
     */
    public int getVehicleModel() {
        int vehicleModel = PersonalAccountConstants.INVALID_VEHICLE_CONFIGURATION;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE, vcByte.value);
            vehicleConfigManager.getByte(PROXI_VEHICLE_LINE_CONFIGURATION, vcByte);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER, vcByte.value);
            vehicleModel = vcByte.value;
            if (vehicleModel == PersonalAccountConstants.VehicleLineConfiguration.TORO) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_IS_TORO);
            } else if (vehicleModel == PersonalAccountConstants.VehicleLineConfiguration.STRADA) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_IS_STRADA);
            } else if (vehicleModel == PersonalAccountConstants.VehicleLineConfiguration.WL) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_IS_WL);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_INVALID);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_GETINSTANCE_NULL);
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL, vehicleModel);
        return vehicleModel;
    }

    /**
     * @brief Method is called to get vehicle model.
     * @return int : Returns vehicle model
     */
    public int getVehicleModelString() {
        int vehicleModel = PersonalAccountConstants.INVALID_VEHICLE_CONFIGURATION;
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_STRING_MODEL, vehicleModel);
        VCString vcString = new VCString();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE, vcString.value);
            try {
                vehicleConfigManager.getString(PROXI_VEHICLE_MODEL, vcString);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER, vcString.value);
                String vehicleModelString = vcString.value.replaceAll(PersonalAccountServiceConstants.KEY_WITH_SPACE,
                        PersonalAccountServiceConstants.KEY_WITHOUT_SPACE);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_STRING, vehicleModelString);
                switch (vehicleModelString) {
                    case PersonalAccountConstants.VehicleModelString.TORO:
                        vehicleModel = PersonalAccountConstants.VehicleModel.TORO;
                        break;
                    case PersonalAccountConstants.VehicleModelString.STRADA:
                        vehicleModel = PersonalAccountConstants.VehicleModel.STRADA;
                        break;
                    case PersonalAccountConstants.VehicleModelString.BEV:
                        vehicleModel = PersonalAccountConstants.VehicleModel.BEV;
                        break;
                    case PersonalAccountConstants.VehicleModelString.COMPASS:
                        vehicleModel = PersonalAccountConstants.VehicleModel.COMPASS;
                        break;
                    case PersonalAccountConstants.VehicleModelString.RENEGADE:
                        vehicleModel = PersonalAccountConstants.VehicleModel.RENEGADE;
                        break;
                    case PersonalAccountConstants.VehicleModelString.TORO_MCA:
                        vehicleModel = PersonalAccountConstants.VehicleModel.TORO_MCA;
                        break;
                    /*case PersonalAccountConstants.VehicleModelString.DUV:
                        vehicleModel = PersonalAccountConstants.VehicleModel.DUV;
                        break;*/
                    case PersonalAccountConstants.VehicleModelString.DUCATO_MCA:
                        vehicleModel = PersonalAccountConstants.VehicleModel.DUCATO_MCA;
                        break;
                    case PersonalAccountConstants.VehicleModelString.ARGOX:
                        vehicleModel = PersonalAccountConstants.VehicleModel.ARGOX;
                        break;
                    case PersonalAccountConstants.VehicleModelString.FASTBACK:
                        vehicleModel = PersonalAccountConstants.VehicleModel.FASTBACK;
                        break;
                    case PersonalAccountConstants.VehicleModelString.DT:
                        if (getModelYearProxy() >= MODEL_YEAR_DT25) {
                            vehicleModel = PersonalAccountConstants.VehicleModel.DT25;
                        } else {
                            vehicleModel = PersonalAccountConstants.VehicleModel.DT;
                        }
                        break;
                    case PersonalAccountConstants.VehicleModelString.DS:
                        vehicleModel = PersonalAccountConstants.VehicleModel.DS;
                        break;
                    case PersonalAccountConstants.VehicleModelString.DJ_D2:
                        vehicleModel = PersonalAccountConstants.VehicleModel.DJ_D2;
                        break;
                    case PersonalAccountConstants.VehicleModelString.RU:
                        vehicleModel = PersonalAccountConstants.VehicleModel.RU;
                        break;
                    case PersonalAccountConstants.VehicleModelString.PRO_MASTER:
                        vehicleModel = PersonalAccountConstants.VehicleModel.PRO_MASTER;
                        break;
                    case PersonalAccountConstants.VehicleModelString.G_CHEROKEE:
                        vehicleModel = PersonalAccountConstants.VehicleModel.G_CHEROKEE;
                        break;
                    default:
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_STRING_INVALID);
                }
            } catch (NullPointerException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_STRING_NULLPOINTER_EXCEPTION);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_STRING_INSTANCE_NULL);
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL, vehicleModel);
        return vehicleModel;
    }

    /**
     * @brief Method is called to get country code.
     * @return int : Returns country code
     */
    public int getCountryCode() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_VEHICLE_CONFIG_MANAGER_GET_COUNTRY_CODE_ENTRY);
        int countryCode = PersonalAccountConstants.DEFAULT_COUNTRY_CODE;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            if (isPNetArchitecture()) {
                VehicleConfigManager.getInstance().getByte(PNET_PROXI_DESTINATION, vcByte);
            } else {
                VehicleConfigManager.getInstance().getByte(PROXI_COUNTRY_CODE, vcByte);
            }
            countryCode = (vcByte.value & 0xFF);

        } else {
            mLogUtility.info(
                    PersonalAccountLogUtilityConstants.PA_VEHICLE_CONFIG_MANAGER_GET_COUNTRY_CODE_INSTANCE_NULL);
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_VEHICLE_CONFIG_MANAGER_GET_COUNTRY_CODE,
                countryCode);
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_VEHICLE_CONFIG_MANAGER_GET_COUNTRY_CODE_EXIT);
        return countryCode;
    }

    /**
     * @brief Method is called to get memory seat proxi value for Memory Set-Recall
     * @return int : Returns memory seat proxi value
     */
    public int getMemorySetRecallProxi() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_VEHICLE_CONFIG_MANAGER_GET_MEMORY_SEAT_SET_RECALL_ENTRY);
        int memorySeatProxiValue = PersonalAccountConstants.DEFAULT_MEMORY_SEAT_PROXI_VALUE;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            if (isPNetArchitecture()) {
                VehicleConfigManager.getInstance().getByte(PNET_PROXI_SET_RECALL, vcByte);
            } else {
                VehicleConfigManager.getInstance().getByte(PROXI_SET_RECALL, vcByte);
            }
            memorySeatProxiValue = (vcByte.value & 0xFF);

        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_MEMORY_SET_RECALL_INSTANCE_NULL);
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_VEHICLE_CONFIG_MANAGER_GET_MEMORY_SEAT_SET_RECALL, memorySeatProxiValue);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_VEHICLE_CONFIG_MANAGER_GET_MEMORY_SEAT_SET_RECALL_EXIT);
        return memorySeatProxiValue;
    }

    /**
     * @brief Method to check architecture is P_Net or not
     * @return boolean: True -PNet , false otherwise
     */
    public boolean isPNetArchitecture() {
        return (getCanArchitecture() == PersonalAccountConstants.CanArchitecture.P_NET);
    }

    /**
     * @brief Method to get CAN Architecture
     * @return int: CAN Architecture
     */
    private int getCanArchitecture() {
        VCByte canArchitecture = new VCByte();
        int status = VehicleConfigManager.getInstance()
                .getByte(PersonalAccountConstants.PNetVehicleProxy.CAN_ARCHITECTURE,
                        canArchitecture);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_VEHICLE_CONFIG_MNGR_GET_CAN_ARCHITEC_STATUS, status);
        return canArchitecture.value;
    }

    /**
     * @brief Method to get the proxi configuration value
     * @param proxiKey : Proxi configuration key
     * @return int : Proxi configuration value.
     */
    public int getProxiValue(String proxiKey) {
        int proxiValue = PersonalAccountConstants.DEFAULT_PROXI_VALUE;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            VehicleConfigManager.getInstance().getByte(proxiKey, vcByte);
            proxiValue = (vcByte.value & 0xFF);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_PROXY_VALUE, proxiValue);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_PROXY_VALUE_INSTANCE_NULL);
        }
        return proxiValue;
    }

    /**
     * @brief Method to get the ModelYear proxy configuration value
     * @return int : Proxy configuration value.
     */
    public int getModelYearProxy() {
        TraceLog.entryLog();
        int proxiValue = PersonalAccountConstants.DEFAULT_PROXI_VALUE;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            VehicleConfigManager.getInstance().getByte(PROXI_MODEL_YEAR, vcByte);
            proxiValue = (vcByte.value & 0xFF);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_MODEL_YEAR, proxiValue);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_VEHICLE_CONFIG_MANAGER_GET_MODEL_YEAR_NULL);
        }
        return proxiValue;
    }

    /**
     * @brief Method to get the proxi configuration value
     * @return int : Proxi configuration value
     */
    public int getCanNode35() {
        int proxiValue = PersonalAccountConstants.DEFAULT_PROXI_VALUE;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            VehicleConfigManager.getInstance().getByte(PROXI_CAN_NODE_35, vcByte);
            proxiValue = (vcByte.value & 0xFF);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_VEHICLE_CONFIG_MNGR_NULL);
        }
        return proxiValue;
    }
}
