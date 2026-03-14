///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    VehicleInfo.java
/// @brief   The class of VehicleInfo.
/// @details The class of VehicleInfo.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-11
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-11                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleFuelType;

/**
 * The class of VehicleInfo.
 */

public class VehicleInfo {

    /**
     * The vehicle manufacturer.
     */
    private String mManufacturer;

    /**
     * The vehicle model.
     */
    private String mMode;

    /**
     * The vehicle model Name.
     */
    private String mModeName;

    /**
     * The vehicle cp model.
     */
    private String mCpMode;

    /**
     * The model year.
     */
    private String mYear;

    /**
     * The drive position.
     */
    private int mDriverPosition;

    /**
     * The HU maker.
     */
    private String mHuMake;

    /**
     * The Hu mode.
     */
    private String mHuMode;

    /**
     * The HU software build.
     */
    private String mHuSoftwareBuild;

    /**
     * The HU software version.
     */
    private String mHuSoftwareVersion;

    /**
     * The serial number.
     */
    private String mSerialNumber = "00000000";

    /**
     * The display name.
     */
    private String mDisplayName;

    /**
     * The HU hardware version.
     */
    private String mHuHardwareVersion;

    /**
     * The fuel type.
     */
    private VehicleFuelType mFuelType = VehicleFuelType.FUEL_TYPE_OTHER;

    /**
     * The fuel type.
     */
    private int mGearBoxType;

    /**
     * The Vendor ID.
     */
    private int mVendorId;

    /**
     * The Product ID.
     */
    private int mProductId;

    private String mAccessoryName = "Uconnect";

     /**
     * The vehicle year of 2022.
     */
    private int VEHICLE_YEAR_2022 = 2022;

    /**
     * The PROXI_UNIQUE_CORE_STEERING_WHEEL value.
     */
    private int mUniqueCoreSteeringWheel;

    /**
     * Set manufacturer.
     */
    public void setManufacturer(String manufacturer) {
        this.mManufacturer = manufacturer;
    }

    /**
     * Get manufacturer.
     */
    public String getManufacturer() {
        return this.mManufacturer;
    }

    /**
     * Set mode.
     */
    public void setMode(String mode) {
        this.mMode = mode;
    }

    /**
     * Get mode.
     */
    public String getMode() {
        return this.mMode;
    }

    /**
     * Set mode Name.
     */
    public void setModeName(String modeName) {
        this.mModeName = modeName;
    }

    /**
     * Get mode Name.
     */
    public String getModeName() {
        return this.mModeName;
    }

    /**
     * Set cp mode.
     */
    public void setCpMode(String mode) {
        if ((this.mYear != null) && (Integer.valueOf(this.mYear) >= VEHICLE_YEAR_2022)) {
            if (mode.equals(VehicleConst.VEHICLE_LINE_MODE_NAME_521)) {
                this.mCpMode = VehicleConst.VEHICLE_LINE_MODE_NAME_521_22_YEAR;
            } else if (mode.equals(VehicleConst.VEHICLE_LINE_MODE_DT25)) {
                //iap model name is DT.
                this.mCpMode = "DT";
            } else {
                this.mCpMode = mode;
            }
        } else {
            this.mCpMode = mode;
        }
    }

    /**
     * Get cp mode.
     */
    public String getCpMode() {
        return this.mCpMode;
    }

    /**
     * Set year.
     */
    public void setYear(String year) {
        this.mYear = year;
    }

    /**
     * Get year.
     */
    public String getYear() {
        return this.mYear;
    }

    /**
     * Set drive position.
     */
    public void setDriverPosition(int position) {
        this.mDriverPosition = position;
    }

    /**
     * Get drive position.
     */
    public int getDriverPosition() {
        return this.mDriverPosition;
    }

    /**
     * Set HU make.
     */
    public void setHuMake(String huMake) {
        this.mHuMake = huMake;
    }

    /**
     * Get HU make.
     */
    public String getHuMake() {
        return this.mHuMake;
    }

    /**
     * Set HU mode.
     */
    public void setHuMode(String huMode) {
        this.mHuMode = huMode;
    }

    /**
     * Get HU mode.
     */
    public String getHuMode() {
        return this.mHuMode;
    }

    /**
     * Set HU software build.
     */
    public void setHuSoftwareBuild(String build) {
        this.mHuSoftwareBuild = build;
    }

    /**
     * Get HU software build.
     */
    public String getHuSoftwareBuild() {
        return this.mHuSoftwareBuild;
    }

    /**
     * Set HU software version.
     */
    public void setHuSoftwareVersion(String version) {
        this.mHuSoftwareVersion = version;
    }

    /**
     * Get HU software version.
     */
    public String getHuSoftwareVersion() {
        return this.mHuSoftwareVersion;
    }

    /**
     * Set serial number.
     */
    public void setSerialNumber(String id) {
        this.mSerialNumber = id;
    }

    /**
     * Get serial number.
     */
    public String getSerialNumber() {
        return this.mSerialNumber;
    }

    /**
     * Set display name.
     */
    public void setDisplayName(String name) {
        this.mDisplayName = name;
    }

    /**
     * Get display name.
     */
    public String getDisPlayName() {
        return this.mDisplayName;
    }

    /**
     * Set HU hardware version.
     */
    public void setHuHardwareVersion(String version) {
        this.mHuHardwareVersion = version;
    }

    /**
     * Get HU hardware version.
     */
    public String getHuHardwareVersion() {
        return this.mHuHardwareVersion;
    }

    /**
     * Set fuel type.
     */
    public void setFuelType(VehicleFuelType type) {
        this.mFuelType = type;
    }

    /**
     * Get fuel type.
     */
    public VehicleFuelType getFuelType() {
        return this.mFuelType;
    }

    /**
     * Set gear box type.
     */
    public void setGearBoxType(int type) {
        this.mGearBoxType = type;
    }

    /**
     * Get gear box type.
     */
    public int getGearBoxType() {
        return this.mGearBoxType;
    }

    /**
     * Get Vendor ID.
     */
    public int getVendorId() {
        return this.mVendorId;
    }

    /**
     * Set Vendor ID.
     */
    public void setVendorId(int id) {
        this.mVendorId = id;
    }

    /**
     * Get Product ID.
     */
    public int getProductId() {
        return this.mProductId;
    }

    /**
     * Set Product ID.
     */
    public void setProductId(int id) {
        this.mProductId = id;
    }

    /**
     * Get accessory name.
     */
    public String getAccessoryName() {
        return this.mAccessoryName;
    }

    /**
     * Set accessory name.
     */
    public void setAccessoryName(String accessoryName) {
        if (accessoryName != null) {
            this.mAccessoryName = accessoryName;
        }
    }

    /**
     * Set UniqueCoreSteeringWheel is Absent or Present.
     */
    public void setUniqueCoreSteeringWheel(int uniqueCoreSteeringWheel) {
        this.mUniqueCoreSteeringWheel = uniqueCoreSteeringWheel;
    }

    /**
     * Get UniqueCoreSteeringWheel is Absent or Present.
     */
    public int getUniqueCoreSteeringWheel() {
        return this.mUniqueCoreSteeringWheel;
    }
}
