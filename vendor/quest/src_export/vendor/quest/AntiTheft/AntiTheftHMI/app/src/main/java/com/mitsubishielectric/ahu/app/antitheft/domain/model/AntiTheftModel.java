/**
 * @file      AntiTheftModel.java
 * @brief     AntiTheftModel class provides interface to connect with
 *            AntiTheft service extending AntitheftPresenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan & Kavya B
 */

package com.mitsubishielectric.ahu.app.antitheft.domain.model;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.antitheft.AntiTheftService;
import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftManager;
import com.mitsubishielectric.ahu.app.antitheft.presentation.presenter.IAntiTheftPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief AntiTheftModel class provides interface to connect with
 *        AntiTheft service extending AntitheftPresenter.
 */
public class AntiTheftModel implements IAntiTheftModel, ServiceConnection {

    /**
     * Instance of AntiTheftService.
     */
    private AntiTheftService mAntiTheftService;

    /**
     * Instance of AntiTheftPresenter
     */
    private IAntiTheftPresenter mAntiTheftPresenter = null;

    /**
     * Instance of AntiTheftManager
     */
    private AntiTheftManager mAntiTheftManager;

    /**
     * @brief Method to check if entered anti-theft code is correct or not.
     * @param id : result id passed
     * @param enteredCode : entered antitheft code
     */

    /**
     * Instance of Application context
     */
    private Context mContext;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor to initialize the instance
     */
    public AntiTheftModel() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
    }

    @Override
    public void checkAntiTheftCode(int id, String enteredCode) {
        entryLog();

        if (mAntiTheftService != null) {
            mAntiTheftService.checkEnteredCode(id, enteredCode);
        } else {
            mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_MODEL_CHECKANTITHEFTCODE_SERVICE_NULL,
                    "AntiTheft Service is null");
        }
        exitLog();
    }

    /**
     * @brief Method to launch app drawer.
     */
    @Override
    public void launchAppDrawer() {
        entryLog();
        if (mAntiTheftManager != null) {
            mAntiTheftManager.launchAppDrawer();
        } else {
            mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMODEL_LAUNCHAPPDRAWER_MANAGERISNULL,
                    "AntiTheft Manager is null in AntiTheftModel");
        }
        exitLog();
    }

    /**
     * @brief Method to attach AntiTheftPresenter class
     * @param antiTheftPresenter : Reference of AntiTheftPresenter.
     */
    @Override
    public void addAntiTheftPresenter(IAntiTheftPresenter antiTheftPresenter) {
        mAntiTheftPresenter = antiTheftPresenter;
    }

    /**
     * @brief Starting the anti theft bound service using the intent
     * @param context : Reference to the Context.
     */
    @Override
    public void initializeService(Context context) {
        entryLog();
        mContext = context;
        mAntiTheftManager = AntiTheftManager.getInstance();
        Intent intent = new Intent(context, AntiTheftService.class);
        context.bindService(intent, this, Context.BIND_AUTO_CREATE);
        mAntiTheftManager.setAntiTheftStateListener(this);
        exitLog();
    }

    /**
     * @brief Unbinding the anti theft bound service
     */
    @Override
    public void unbindAntiTheftService() {
        entryLog();
        mContext.unbindService(this);
        mAntiTheftManager.setAntiTheftStateListener(null);
        exitLog();
    }

    /**
     * @brief Method to notify AntiTheft state off.
     */
    @Override
    public void notifyAntiTheftStateOff() {
        mAntiTheftPresenter.notifyAntiTheftStateOff();
    }

    /**
     * @brief Method re-initiate UI
     */
    @Override
    public void reInitiateUiComponents() {
        mAntiTheftPresenter.reInitiateUiComponents();
    }

    /**
     * @brief : Called when a connection to the Service has been established,
     *          with the IBinder of the communication channel to the Service.
     * @param name : The concrete component name of the service that has been connected.
     * @param service : The IBinder of the Service's communication channel,
     *                  which you can now make calls on.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        entryLog();
        if (service != null) {
            AntiTheftService.AntiTheftBinder myBinder = (AntiTheftService.AntiTheftBinder) service;
            mAntiTheftService = myBinder.getService();
        } else {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMODEL_SERVICE_IS_NULL,
                    "Antitheft Service connection failed.");
        }
        exitLog();
    }

    /**
     * @brief Method called when service gets disconnected.
     * @param name : component name
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        entryLog();
        exitLog();
    }

}

