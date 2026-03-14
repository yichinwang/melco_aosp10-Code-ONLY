/**
 * @file      InfotainmentStateManager.java
 * @brief     InfotainmentStateManager This class creates a connection with Extended
 *            service class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy
 */

package com.mitsubishielectric.ahu.app.antitheft.domain.model;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief InfotainmentStateManager class creates a connection with
 *        Extended Service class.
 */
public final class InfotainmentStateManager extends
        ISStateChangeListener.Stub implements ServiceConnection {

    /**
     * Instance variable for InfotainmentStateManager.
     */
    private static InfotainmentStateManager sInstance = new InfotainmentStateManager();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of AntiTheftManager.
     */
    private AntiTheftManager mAntiTheftManager;

    /**
     * Variable to store object of Context.
     */
    private Context mContext;

    /**
     * @brief Constructor of InfotainmentStateManager class.
     */
    private InfotainmentStateManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of InfotainmentStateManager.
     * @return Instance of InfotainmentStateManager.
     */
    public static InfotainmentStateManager getInstance() {
        return sInstance;
    }

    /**
     * @brief Method to set context.
     * @param context : Application context.
     */
    public void setContext(Context context) {
        entryLog();
        mContext = context;
        exitLog();
    }

    /**
     * @brief Method to Bind with Extended service through intent.
     */
    public void bindIsmSerivce() {
        entryLog();
        Intent intentInfoService = new Intent(AntiTheftConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(AntiTheftConstants.ISM_PACKAGE_NAME, AntiTheftConstants.ISM_SERVICE_NAME);
        if (mContext.bindService(intentInfoService, this, Context.BIND_AUTO_CREATE)) {
            mLoggerInstance.info(AntiTheftLogIds.ANTITHEFT_SERVICE_ISM_BINDING_SUCCESSFUL,
                    "Infotainment Service binding successful");
        } else {
            mLoggerInstance.error(AntiTheftLogIds.ANTITHEFT_SERVICE_ISM_BINDING_FAILED,
                    "Infotainment Service binding failed");
        }
        exitLog();
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
        if (mInfotainmentStateManagerService != null) {
            try {
                mAntiTheftManager = AntiTheftManager.getInstance();
                mLoggerInstance.info(AntiTheftLogIds.ANTITHEFT_SERVICE_ISMSERVICE_CONNECTED,
                        "Infotainment service Connected");
                mInfotainmentStateManagerService.subscribeSMState(this);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(AntiTheftConstants.TAG, exception);
            }
        } else {
            mLoggerInstance.error(AntiTheftLogIds.ANTITHEFT_SERVICE_ISMSERVICE_NULL,
                    "IISMService instance is null");
        }
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mLoggerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_ISMSERVICE_DISCONNECTED,
                "Infotainment service Disconnected");
        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeSMState(this);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(AntiTheftConstants.TAG, exception);
            }
        } else {
            mLoggerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_ISMSERVICE_DISCONNECTED,
                    "IInfotainmentStateManagerService instance is null");
        }
    }

    /**
     * @brief Method to unbind service
     */
    public void unBindIsmService() {
        entryLog();
        mLoggerInstance.info(AntiTheftLogIds.ANTITHEFT_SERVICE_ISMSERVICE_DISCONNECTED,
                "Infotainment service unBindIsmService() is called");
        mContext.unbindService(this);
        exitLog();
    }

    /**
     * @brief Method to unbind service.
     * @param eisState : Current infotainment state.
     */
    @Override
    public void onISStateChange(EISState eisState) throws RemoteException {
        mLoggerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_ONISSTATECHANGE,
                "Infotainment service SMS State " + eisState.name());
        updateMenubar(eisState);
    }

    /**
     * @brief This method is called to get the current antitheft state.
     * @param eisState : Current infotainment state.
     */
    private void updateMenubar(EISState eisState) {
        entryLog();
        if (eisState == EISState.AntiTheft) {
            mLoggerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_UPDATEMENUBAR,
                    "AntiTheftService disable menubar is called");
            mAntiTheftManager.disableMenubar();
        } else {
            mLoggerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_UPDATEMENUBAR,
                    "enable menubar is called");
            mAntiTheftManager.notifyAntiTheftState();
            mAntiTheftManager.enableMenubar();
        }
        exitLog();
    }

    /**
     * @brief Method to get current infotainment state.
     * @return Current infotainment state.
     */
    public EISState getSmsState() {
        entryLog();
        EISState eisState = null;
        if (mInfotainmentStateManagerService != null) {
            try {
                eisState = mInfotainmentStateManagerService.getSMState();
            } catch (RemoteException exception) {
                mLoggerInstance.debug(AntiTheftLogIds.ANTITHEFT_ISMMANAGER_GETSTATE_EXCEPTION,
                        "Infotainment service getSmsState() exception occured");
                TraceLog.exceptionLog(AntiTheftConstants.TAG, exception);
            }
        }

        exitLog();
        return eisState;
    }
}


