/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayVehicleConfigData.java
/// @brief    CarPlayVehicleConfigData.
/// @details  CarPlayVehicleConfigData.
/// @version 1.0
/// @author  xiongalong
/// @date    2018-09-01
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-01               xiongalong      Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager;

import android.content.Context;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * CarPlayVehicleConfigData module of CarPlay.
 */
public class CarPlayVehicleConfigData {
    private static CarPlayVehicleConfigData mInstance = null;
    private static final String TAG = "CarPlayVehicleConfigData";

    private String model;
    private String fwRevision;
    private String hwRevision;
    private String manufacturer;
    private String serialNo;
    private String mAccessoryBtAddr;

    private VehicleDataProvider mVehicleDataProvider = null;

    public CarPlayVehicleConfigData(Context context) {
        mInstance = this;
        mVehicleDataProvider = VehicleDataProvider.getInstance(context);
    }

    /**
     * get instance.
     * @return [description]
     */
    public static CarPlayVehicleConfigData getInstance() {
        if (mInstance == null) {
            throw new IllegalStateException(
                "Attempted to retrieve a CarPlayVehicleConfigData before constructor was called.");
        }

        return mInstance;
    }


    /**
     * [getModel description].
     * @return [description]
     */
    public String getModel() {
        if (model == null) {
            model = mVehicleDataProvider.getHuMode();
        }
        LogUtil.info(TAG,"model = " + model);
        return model;
    }

    /**
     * [getModel description].
     * @return [description]
     */
    public String getCpModel() {
        if (model == null) {
            model = mVehicleDataProvider.getCpMode();
        }
        LogUtil.info(TAG,"cp model = " + model);
        return model;
    }

    /**
     * [getFwRevision description].
     * @return [description]
     */
    public String getFwRevision() {
        if (fwRevision == null) {
            fwRevision = mVehicleDataProvider.getHuSoftwareVersion();
        }
        LogUtil.info(TAG,"fwRevision = " + fwRevision);
        return fwRevision;
    }

    /**
     * [getHwRevision description].
     * @return [description]
     */
    public String getHwRevision() {
        if (hwRevision == null) {
            hwRevision = mVehicleDataProvider.getHuHardwareVersion();
        }
        LogUtil.info(TAG,"hwRevision = " + hwRevision);
        return hwRevision;
    }

    /**
     * [getManufacturer description].
     * @return [description]
     */
    public String getManufacturer() {
        if (manufacturer == null) {
            manufacturer = mVehicleDataProvider.getHuMake();
        }
        LogUtil.info(TAG,"manufacturer = " + manufacturer);
        return manufacturer;
    }

    /**
     * [getSerialNo description].
     * @return [description]
     */
    public String getSerialNo() {
        if (serialNo == null) {
            serialNo = mVehicleDataProvider.getSerialNumber();
        }
        LogUtil.info(TAG,"serialNo = " + serialNo);
        return serialNo;
    }

    // CACDF-109103, getVehicleBrand to set OEM Icon
    public String getVehicleBrand() {
        return mVehicleDataProvider.getVehicleBrand();
    }
}