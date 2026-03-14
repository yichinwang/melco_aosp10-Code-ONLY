/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter;

import android.annotation.NonNull;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import java.util.ArrayList;
import java.util.List;

/**
 * Update Arbiter Service Manager
 */
public class ArbiterServiceManager {
    // For compatibility use only, TODO: fixme
    class Const {
        public static final String ARBITER_PACKAGE = "com.mitsubishielectric.ahu.appservice.ota.arbiter";
        public static final String ARBITER_SERVICE = ARBITER_PACKAGE + ".ArbiterService";
    }

    private Context mContext;
    private IBinder mService;
    private ComponentName mComponentName;
    private List<ServiceConnection> mClientServiceListeners;
    private IArbiterService mArbiterService;
    private boolean mIsConnectionPending;
    private static ArbiterServiceManager mArbiterManager;

    private ArbiterServiceManager(Context context) {
        mContext = context;
        mClientServiceListeners = new ArrayList<>();
        mIsConnectionPending = false;
        mArbiterService = null;
    }

    /**
     * Get instance of Arbiter Manager
     */
    public static synchronized ArbiterServiceManager getInstance(@NonNull Context context) {
        ArbiterServiceManager instance;

        if (mArbiterManager != null) {
            instance = mArbiterManager;
        } else {
            instance = new ArbiterServiceManager(context);
        }

        return instance;
    }

    /*
     * ServiceConnection to get instance of IArbiterService aidl interface
     */
    private ServiceConnection mArbiterServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            mArbiterService = IArbiterService.Stub.asInterface(service);
            mIsConnectionPending = false;
            mComponentName = className;
            mService = service;
            notifyAllConnectionEvent(className, service);
        }

        @Override
        public void onServiceDisconnected(ComponentName className) {
            notifyAllDisconnectionEvent(className);
            mComponentName = null;
            mService = null;
            mArbiterService = null;
        }
    };

    /**
     * Initiate async connection process to an Arbiter service from Manager object.
     *
     * Multiple clients are allowed to initiate multiple connections but only one connection
     * will be established which could satisfy all the clients.
     * {@link ServiceConnection#onServiceConnected} callback will be called for each client
     * once connection with Arbiter service is established
     *
     * @return <code>true</true> if connection request has been accepted,
     * <code>false</code> otherwise.
     */
    public synchronized boolean connect(@NonNull ServiceConnection serviceConnection) {
        boolean result;

        mClientServiceListeners.add(serviceConnection);

        // If connection with Arbiter is already established then notify new client
        // immediately using connection callback
        if (isConnectionEstablished()) {
            serviceConnection.onServiceConnected(mComponentName, mService);
            result = true;
        }
        // Check whether connection is pending right now
        else if (isConnectionPending()) {
            // Connection is pending right now.Do nothing
            result = true;
        } // If connection process never has started then initiate bind process to Arbiter service
        else if (isConnectionRequired()) {
            Intent intent = new Intent();
            intent.setClassName(Const.ARBITER_PACKAGE, Const.ARBITER_SERVICE);
            result = mContext.bindService(intent, mArbiterServiceConnection, Context.BIND_AUTO_CREATE);
            mIsConnectionPending = true;
        } else {
            result = false;
        }
        return result;
    }

    /**
     * Disconnect Client from Arbiter manager
     */
    public void disconnect() {
    }

    /**
     * Subscribe {@link IUSBListener} for system USB events notification:
     * USB device attached
     * USB device detached
     *
     * @param type {@link UPDATE_TYPE}
     * @param listener of {@link IUSBListener}
     */
    public void setUSBListener(UPDATE_TYPE type, IUSBListener listener) throws RemoteException {
        mArbiterService.setUSBListener(type, listener);
    }

    /**
     * Subscribe {@link IInstallationRequestApprovalListener} for installation approval result listening
     *
     * @param type {@link UPDATE_TYPE}
     * @param listener of {@link IInstallationRequestApprovalListener}
     * @return <code>true</code> if installation request was denied instantly <code>false</code> otherwise.
     *         {@link IInstallationRequestApprovalListener.onRequestDenied} method can be called
     *         by Arbiter service in any time if installation request with higher priority came
     */
    public boolean installationRequest(UPDATE_TYPE type, IInstallationRequestApprovalListener listener) throws RemoteException {
        return mArbiterService.installationRequest(type, listener);
    }

    /**
     * Notify ArbiterService about installation completion
     *
     * Clients must call {@link installationFinished} on installation process completion
     * whether installation was successful or failed
     *
     * @param type {@link UPDATE_TYPE}
     */
    public void installationFinished(UPDATE_TYPE type) throws RemoteException {
        mArbiterService.installationFinished(type);
    }

    /**
     * Notify previosly subscribed ISystemUpdateListener about system update started
     *
     * @param type {@link UPDATE_TYPE}
     */
    public void startSystemUpdate(UPDATE_TYPE type) throws RemoteException {
        mArbiterService.startSystemUpdate(type);
    }

    /**
     * Notify previosly subscribed ISystemUpdateListener about system update finished
     *
     * @param type {@link UPDATE_TYPE}
     */
    public void finishSystemUpdate(UPDATE_TYPE type) throws RemoteException {
        mArbiterService.finishSystemUpdate(type);
    }

    /**
     * Subscribe {@link ISystemUpdateListener} for notifying it
     * about system update USB_SYSTEM/OTA_SYSTEM started/finished
     *
     * @param listener of {@link ISystemUpdateListener}
     */
    public void addSystemUpdateListener(ISystemUpdateListener listener) throws RemoteException {
        mArbiterService.addSystemUpdateListener(listener);
    }

    /*
     * Notify all clients about service disconnection event
     */
    private void notifyAllDisconnectionEvent(ComponentName className) {
        for (ServiceConnection sc : mClientServiceListeners) {
            sc.onServiceDisconnected(className);
        }
    }

    /*
     * Notify all clients about service connection event
     */
    private void notifyAllConnectionEvent(ComponentName className, IBinder service) {
        for (ServiceConnection sc : mClientServiceListeners) {
            sc.onServiceConnected(className, service);
        }
    }

    /*
     * Check whether connection with Arbiter service need to be initiated.
     */
    private boolean isConnectionRequired() {
        return !isConnectionEstablished() && !isConnectionPending();
    }

    /*
     * Check whether connection with Arbiter service currently is pending
     */
    private boolean isConnectionPending() {
        return mIsConnectionPending;
    }
    /* Check whether connection with Arbiter already established
     */
    private boolean isConnectionEstablished() {
        return mArbiterService != null;
    }
}
