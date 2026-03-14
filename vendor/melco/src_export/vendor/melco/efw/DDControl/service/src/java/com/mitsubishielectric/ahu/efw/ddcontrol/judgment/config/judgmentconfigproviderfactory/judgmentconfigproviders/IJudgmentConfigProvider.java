/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerException;

/**
 * IJudgmentConfigProvider interface serve to give VehicleConfig parameters according to external
 * dependencies such as CAN bus architecture.
 */
public interface IJudgmentConfigProvider {
    ECanArchitecture getCanArchitecture();

    boolean getGearBoxType() throws VehicleConfigManagerException;

    int getType2MaxSpeed() throws VehicleConfigManagerException;

    int getType2MinTimeThreshold() throws VehicleConfigManagerException;

    int getType3MinTimeThreshold() throws VehicleConfigManagerException;

    int getType4MaxSpeed() throws VehicleConfigManagerException;

    int getType4CancelSpeed() throws VehicleConfigManagerException;

    int getType5MaxSpeed() throws VehicleConfigManagerException;

    int getType5CancelSpeed() throws VehicleConfigManagerException;

    int getType6MaxSpeed() throws VehicleConfigManagerException;

    int getType6CancelSpeed() throws VehicleConfigManagerException;

    int getType7MaxSpeed() throws VehicleConfigManagerException;

    int getType7CancelSpeed() throws VehicleConfigManagerException;
}
