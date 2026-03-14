/**
 * @file        DdControlManager.java
 * @brief       This class interacts with DDService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.data.ddcontrols;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DDControlDiagnosticManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class interacts with DDService.
 */
public class DdControlManager implements  IDdControlManager {

    /**
     * Member variable to store static instance of DdControlManager.
     */
    private static final DdControlManager DD_CONTROL_MANAGER = new DdControlManager();

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor to initialize the instance
     */
    public DdControlManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get instance of DDControlManager class.
     * @return DDControlManager: Instance of DDControlManager class.
     */
    public static DdControlManager getInstance() {
        return DD_CONTROL_MANAGER;
    }


    /**
     * @brief Method to disable Vehicle Speed LockOut.
     */
    @Override
    public void disableVehicleSpeedLockOut() {
        TraceLog.entryLog();
        if (DDControlDiagnosticManager.getInstance() != null) {
            try {
                DDControlDiagnosticManager.getInstance().disable();
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DDCONTROLMANAGER_DISABLE_VEHICLESPEEDLOCKOUT_EXECUTED);
            } catch (RemoteException remoteException) {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_DDCONTROLMANAGER_DISABLE_VEHICLESPEEDLOCKOUT_REMOTE_EXCEPTION);
            }
        } else {
            mLogerInstance.debug(EngModeLogIds
                    .ENG_MODE_DDCONTROLMANAGER_DISABLE_VEHICLESPEEDLOCKOUT_DDCONTROLMANAGER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable Vehicle Speed LockOut.
     */
    @Override
    public void enableVehicleSpeedLockOut() {
        TraceLog.entryLog();
        if (DDControlDiagnosticManager.getInstance() != null) {
            try {
                DDControlDiagnosticManager.getInstance().enable();
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DDCONTROLMANAGER_ENABLE_VEHICLESPEEDLOCKOUT_EXECUTED);
            } catch (RemoteException remoteException) {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_DDCONTROLMANAGER_ENABLE_VEHICLESPEEDLOCKOUT_REMOTE_EXCEPTION);
            }
        } else {
            mLogerInstance.debug(EngModeLogIds
                    .ENG_MODE_DDCONTROLMANAGER_ENABLE_VEHICLESPEEDLOCKOUT_DDCONTROLMANAGER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set binder of DDService.
     * @param service : Binder instance of DDService.
     */
    @Override
    public void setDdBinder(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            DDControlDiagnosticManager.setBinder(service);
            DdControlServiceManager.setBinder(service);
        } else {
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_DDCONTROLMANAGER_SET_DDBINDERSERVICE_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set binder of DDService.
     * @return boolean : true if enabled else false.
     */
    @Override
    public boolean isDdControlEnabled() {
        TraceLog.entryLog();
        boolean isDdControlEnabled = false;
        if (DDControlDiagnosticManager.getInstance() != null) {
            try {
                isDdControlEnabled = DDControlDiagnosticManager.getInstance().isDdControlEnabled();
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DDCONTROLMANAGER_IS_DDCONTROLENABLED_VALUE, isDdControlEnabled);
            } catch (RemoteException remoteException) {
                mLogerInstance.warn(EngModeLogIds
                        .ENG_MODE_DDCONTROLMANAGER_IS_DDCONTROLENABLED_REMOTE_EXCEPTION);
            }
        } else {
            mLogerInstance.debug(EngModeLogIds
                    .ENG_MODE_DDCONTROLMANAGER_IS_DDCONTROLENABLED_DDCONTROLMANAGER_IS_NULL);
        }
        TraceLog.exitLog();
        return isDdControlEnabled;
    }
}
