/**
 * @file EngModePropertyKindType.java
 * @brief EngModePropertyKindType contains all the engmode kind and the property value is accessed from
 *        EngMode Service
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.common.components;

import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief EngModePropertyKindType contains all the engmode kind and the property value is accessed
 *        from EngMode Service.
 */
public class EngModePropertyKindType {

    /**
     * Default Constructor
     */
    public EngModePropertyKindType() {
        //Default Constructor
    }

    /**
     * @breif This method provide status of kind, belongs to EngModeServic.
     * @param kind : Kind Constant Type.
     * @return boolean : Is EngModeService Kind status.
     */
    public boolean isEngModeToggleKind(int kind) {
        TraceLog.entryLog();
        boolean isEngModeToggleProperty;
        switch (kind) {
            case EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_LOG :
            case EngModeServiceInterfaceConstants.EngModeKindId.CYCLIC_LOG :
            case EngModeServiceInterfaceConstants.EngModeKindId.LOG_CAT :
            case EngModeServiceInterfaceConstants.EngModeKindId.KMSG :
            case EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_SPEED_LOCKOUT :
                isEngModeToggleProperty = true;
                break;
            default:
                isEngModeToggleProperty = false;
                break;
        }
        TraceLog.exitLog();
        return isEngModeToggleProperty;
    }

    /**
     * @breif This method provide status of kind, belongs to EngModeServic.
     * @param kind : Kind Constant Type.
     * @return boolean : Is EngModeService Kind status.
     */
    public boolean isEngModePropertyKind(int kind) {
        TraceLog.entryLog();
        boolean isEngModeToggleProperty;
        switch (kind) {
            case EngModeServiceInterfaceConstants.EngModeKindId.HW_PART_NUMBER :
            case EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_NUMBER :
            case EngModeServiceInterfaceConstants.EngModeKindId.HW_PRODUCTION_DATE :
            case EngModeServiceInterfaceConstants.EngModeKindId.HW_RELEASE_NUMBER :
            case EngModeServiceInterfaceConstants.EngModeKindId.ECU_VOLTAGE_BYTE :
            case EngModeServiceInterfaceConstants.EngModeKindId.MIC_1_STATUS_BYTE :
            case EngModeServiceInterfaceConstants.EngModeKindId.MIC_2_STATUS_BYTE :
            case EngModeServiceInterfaceConstants.EngModeKindId.FL_SPEAKER_STATUS :
            case EngModeServiceInterfaceConstants.EngModeKindId.FR_SPEAKER_STATUS :
            case EngModeServiceInterfaceConstants.EngModeKindId.RR_SPEAKER_STATUS :
            case EngModeServiceInterfaceConstants.EngModeKindId.RL_SPEAKER_STATUS :
            case EngModeServiceInterfaceConstants.EngModeKindId.WIFI_CONNECTION_STATUS :
            case EngModeServiceInterfaceConstants.EngModeKindId.GPS_CONNECTION_STATUS :
            case EngModeServiceInterfaceConstants.EngModeKindId.GPS_SIGNAL_STRENGTH :
            case EngModeServiceInterfaceConstants.EngModeKindId.EQ_VERSION :
                isEngModeToggleProperty = true;
                break;
            default:
                isEngModeToggleProperty = false;
                break;
        }
        TraceLog.exitLog();
        return isEngModeToggleProperty;
    }
}
