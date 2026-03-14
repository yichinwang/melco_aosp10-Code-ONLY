/**
 * @file        DiagInterface.java
 * @brief       Stub class for Diag interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDiagInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief SStub class for Diag interfaces.
 */
public class DiagInterface extends IDiagInterface.Stub {

    /**
     * Logger instance for logging logdog
     */
    private LogUtility mLogUtility;

    /**
     * @brief default constructor.
     */
    DiagInterface() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to send Diag command
     * @param command : Diag command
     * @return byte : response of sending diag command
     */
    @Override
    public byte[] sendDiagCommand(byte[] command) {
        byte[] bytes = null;
        try {
            if (NormalRvcAppServiceManager.getNormalRvcAppServiceManager()
                    .getNormalRvcService() != null) {
                bytes = NormalRvcAppServiceManager.getNormalRvcAppServiceManager()
                        .getNormalRvcService().getDiagnostic().sendDiagCommand(command);
            } else {
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("sendDiagCommand", e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        return bytes;
    }
}
