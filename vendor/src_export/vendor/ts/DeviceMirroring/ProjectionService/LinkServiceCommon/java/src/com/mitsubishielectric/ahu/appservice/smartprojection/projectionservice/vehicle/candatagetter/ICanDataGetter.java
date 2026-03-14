package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.candatagetter;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;

public interface ICanDataGetter {
    String getVehicleLineModeName();

    String getVehicleLineModel();

    int getDriverSide();

    VehicleConst.VehicleFuelType getFuelType();

    int getGearBoxType();

    int getProjectionMode();

    VehicleConst.ProjectionModeSelection getProjectionModeSelection();

    int getAudioRepetiton();

    int getCountryCode();

    int getNaviPresence();

    int getUniqueCoreSteeringWheel();

    byte getSteeringWheelCommandType();

    int getPhoneRepetition();

    int getBrowsingRepetiton();

    Boolean getIsIgnoreSpeedFailStatus();

    Boolean getIsIgnoreParkingBrakeStatus();

    int getModelYear();

    void setVehicleConfigManager(VehicleConfigManager vcm);

    String getVehicleLineValue();

    String getVehicleBrand();

}