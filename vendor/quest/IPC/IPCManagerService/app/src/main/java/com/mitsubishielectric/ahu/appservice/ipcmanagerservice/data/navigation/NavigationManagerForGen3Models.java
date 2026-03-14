/**
 * @file      NavigationManagerForGen3Models.java
 * @brief     NavigationManagerForGen3Models contains functionality to communicate
 *            between IpcManagerService service and other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class format NavigationManagerForGen3Models request object for V-CPU .
 */
public class NavigationManagerForGen3Models extends RequestManager {

    /**
     * Instance of NavigationManager
     */
    private static NavigationManagerForGen3Models sNavigationManager;

    /**
     * Member variable to hold the instance of  Abstract command.
     */
    private AbstractCommand mNavigationRequest;

    /**
     * @brief NavigationManagerForGen3Models default constructor
     */
    private NavigationManagerForGen3Models() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }


    /**
     * @brief get instance of NavigationManagerForGen3Models
     * @return instance of NavigationManagerForGen3Models
     */
    public static NavigationManagerForGen3Models getInstance() {
        synchronized (NavigationManagerForGen3Models.class) {
            if (sNavigationManager == null) {
                sNavigationManager = new NavigationManagerForGen3Models();
            }
        }
        return sNavigationManager;
    }

    /**
     * @brief Method to format message to CPU cum request Data.
     * @param message Request data to beformatted.
     * @return instance of AbstractCommand.
     */
    public AbstractCommand prepareNavigationMessage(IpcRequestData message) {
        entryLog();
        AbstractCommand navRequest;
        NavigationMessage navigationMessage = (NavigationMessage) message;
        Byte actualInfo = getActualInfoCode(navigationMessage.getmDirection());

        if (actualInfo != null) {
            if (IpcCpuComServiceListener.getInstance().getNavigationWorkingStatusForDjD2Dt()) {
                navRequest = new TelematicNavigationRequestForDjD2Dt(actualInfo);
            } else {
                navRequest = null;
                mNavigationRequest = new TelematicNavigationRequestForDjD2Dt(actualInfo);
            }
        } else {
            navRequest = null;
            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_MGR_GEN3_DATA_DISCARDED,
                    "info : " + actualInfo);
        }
        exitLog();

        return navRequest;
    }


    /**
     * @brief Method to get the actual info code data.
     * @param info String info code to be converted in actual byte data.
     * @return value of info code.
     */
    private Byte getActualInfoCode(String info) {
        Byte data;
        try {
            data = Util.getInstance().getDirectionIdList(info);
        } catch (DataInitializationError e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
            data = null;
        }
        return data;
    }

    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    @Override
    public void vehicleConfigServiceBinderReceived() {
        entryLog();
        exitLog();
    }

    /**
     * @brief Method to get navigation request object.
     * @return mNavigationOject : AbstractCommand object.
     */
    public AbstractCommand getNavigationRequest() {
        return mNavigationRequest;
    }

    /**
     * @brief Method to fill the data.
     * @param navigationOject : Telematic navigation request data.
     */
    public void setNavigationRequest(AbstractCommand navigationOject) {
        this.mNavigationRequest = navigationOject;
    }
}
