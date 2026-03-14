/**
 * @file        EngineeringModeManager.java
 * @brief       This class will handle all engineering mode related tasks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.engineeringmode;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

public class EngineeringModeManager {

    /**
     * Member variable to store {@link NormalRvcAppServiceManager} object.
     */
    private final NormalRvcAppServiceManager mNormalRvcAppServiceManager
            = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();

    /**
     * @brief Method to enable engineering mode
     * @return boolean : true/false
     * @throws RemoteException : remote exception
     */
    public boolean enableEngineeringMode() throws RemoteException {
        TraceLog.entryLog();
        INormalRVCService iNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
        boolean enableEngineeringMode = false;
        if (iNormalRvcService != null) {
            enableEngineeringMode = iNormalRvcService.enableEngineeringMode();
        }
        TraceLog.exitLog();
        return enableEngineeringMode;
    }

    /**
     * @brief Method to disable engineering mode
     * @return boolean : true/false
     * @throws RemoteException : remote exception
     */
    public boolean disableEngineeringMode() throws RemoteException {
        TraceLog.entryLog();
        INormalRVCService iNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
        boolean disableEngineeringMode = false;
        if (iNormalRvcService != null) {
            disableEngineeringMode = iNormalRvcService.disableEngineeringMode();
        }
        TraceLog.exitLog();
        return disableEngineeringMode;
    }

    /**
     * @brief Method to get engineering mode
     * @return IEngineeringMode : engineering mode
     * @throws RemoteException : remote exception
     */
    public IEngineeringMode getEngineeringMode() throws RemoteException {
        TraceLog.entryLog();
        INormalRVCService iNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
        IEngineeringMode iEngineeringMode = null;
        if (iNormalRvcService != null) {
            iEngineeringMode = iNormalRvcService.getEngineeringMode();
        }
        TraceLog.exitLog();
        return iEngineeringMode;
    }

    /**
     * @brief Method to check if it is engineering mode or not
     * @return boolean : true/false
     * @throws RemoteException : remote exception
     */
    public boolean isEngineeringMode() throws RemoteException {
        TraceLog.entryLog();
        INormalRVCService iNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
        boolean isEngineeringMode = false;
        if (iNormalRvcService != null) {
            isEngineeringMode = iNormalRvcService.isEngineeringMode();
        }
        TraceLog.exitLog();
        return isEngineeringMode;
    }
}
