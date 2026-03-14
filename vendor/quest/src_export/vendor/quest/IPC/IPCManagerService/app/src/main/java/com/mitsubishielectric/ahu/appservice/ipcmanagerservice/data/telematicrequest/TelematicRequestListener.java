/**
 * @file      TelematicRequestListener.java
 * @brief     TelematicRequestListener contains functionality to listen
 *            telematic request from different modules.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.permission.PermissionChecker;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief This class listen telematic request from different modules .
 */
public class TelematicRequestListener extends IipcManagerTelematicRequestInterface.Stub {

    /**
     * Instance of TelematicRequestListener class.
     */
    private static TelematicRequestListener sTelematicRequestListener;

    /**
     * Variable contains reference of EtServiceManager.
     */
    private IpcTelematicReqManager mIpcManger = null;

    /**
     * Variable to hold PermissionChecker object.
     */
    private final PermissionChecker mPermissionChecker;

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor of the TelematicRequestListener class.
     */
    private TelematicRequestListener() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        mIpcManger = IpcTelematicReqManager.getInstance();
        mPermissionChecker = PermissionChecker.getInstance();
    }

    /**
     * @brief Method to provide instance of TelematicRequestListener class.
     * @return Instance of current class.
     */
    public static synchronized TelematicRequestListener getInstance() {
        if (sTelematicRequestListener == null) {
            sTelematicRequestListener = new TelematicRequestListener();
        }
        return sTelematicRequestListener;
    }

    /**
     * @brief  This method provides value of the particular kind.
     * @param  kind : Kind constant of SettingsService.
     * @return int : Value of the kind.
     */
    @Override
    public int getStatus(int kind) throws RemoteException {
        entryLog();
        int value = mIpcManger.getStatus(kind);
        exitLog();
        return value;
    }

    /**
     * @brief This method uses to set status of setting
     * @param kind : setting type
     * @param value : setting value
     */
    @Override
    public void setStatus(int kind, int value) throws RemoteException {
        entryLog();
        mIpcManger.setStatus(kind, value);
        exitLog();
    }

    /**
     * @brief  This method subscribes the listener of IipcMangerServiceListener.
     * @param  listener : Instance of IipcMangerServiceListener.
     */
    @Override
    public void subscribe(IipcMangerServiceListener listener) throws RemoteException {
        entryLog();
        mIpcManger.subscribeServiceListener(listener);
        exitLog();
    }

    /**
     * @brief  This method subscribes the listener of IipcMangerServiceListener.
     * @param  listener : Instance of IipcMangerServiceListener.
     */
    @Override
    public void unsubscribe(IipcMangerServiceListener listener) throws RemoteException {
        entryLog();
        mIpcManger.unsubscribeServiceListener(listener);
        exitLog();
    }

    /**
     * @brief  This method subscribes the listener of IipcMangerServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  ipcMangerServiceListener : Instance of IipcMangerServiceListener.
     */
    @Override
    public void subscribeIpcServiceListener(int propertyKind, IipcMangerServiceListener
            ipcMangerServiceListener) throws RemoteException {
        entryLog();
        mIpcManger.subscribeIpcServiceListener(propertyKind, ipcMangerServiceListener);
        exitLog();

    }

    /**
     * @brief  This interface unsubscribes the listener of IipcMangerServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  ipcMangerServiceListener : Instance of IipcMangerServiceListener.
     */

    @Override
    public void unsubscribeIpcServiceListener(int propertyKind, IipcMangerServiceListener
            ipcMangerServiceListener) throws RemoteException {
        entryLog();
        mIpcManger.unsubscribeIpcServiceListener(propertyKind, ipcMangerServiceListener);
        exitLog();
    }

    /**
     * @brief This interface uses to set status of setting
     * @param  telematicsSettingRequest : Instance of TelematicSettingRequest.
     */
    @Override
    public void setTelematicSettingStatusRequest(TelematicSettingRequest
                                                 telematicsSettingRequest) throws RemoteException {
        entryLog();
        mIpcManger.setTelematicSettingStatusRequest(telematicsSettingRequest);
        exitLog();
    }

    /**
     * @param signalType               : Represents the signal name/feature name (Eg.: Time&Date).
     * @param telematicsSettingRequest : Telematic Setup data.
     * @throws RemoteException throws if any exception occurs
     */
    public void setTelematicSettingStatusByteRequest(int signalType, TelematicSettingRequest
            telematicsSettingRequest) throws RemoteException {
        entryLog();
        if (mPermissionChecker.getIsTimeAndDatePermissionAvailable(getCallingUid())) {
            mIpcManger.setTelematicSettingStatusByteRequest(signalType, telematicsSettingRequest);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.PERMISSION_DENIED_NOTIFY_FROM_UNKNOWN_APP,
                    "setTelematicSettingStatusByteRequest() stopped..");
        }
        exitLog();
    }

}
