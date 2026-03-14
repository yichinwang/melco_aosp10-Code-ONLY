/**
 * @file RovEthernetManager.java
 * @brief RovEthernetManager responsible for creating socket connection
 * via TCP protocol.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nidheesh
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.IRovFotaCpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief RovEthernetManager.java:
     RovEthernetManager responsible for creating TCP and UDP sockets.
 */

public class RovEthernetManager implements IRovEthernet {

    /**
     * Variable contains reference of LogUtility.
     */
    public static final LogUtility MY_LOGGER_INSTANCE =
            LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);

    /**
     * Static instance of {@link RovEthernetManager}
     */
    private static RovEthernetManager sRovEthernetManager;

    /**
     * Instance of Udp socket connection thread
     */
    private RovUdpSocketConnectionThread mRovUdpSocketConnectionThread;

    /**
     * Instance of Tcp socket connection thread
     */
    private RovTcpSocketConnectionThread mRovTcpSocketConnectionThread;

    /**
     * Instance of Tcp socket connection thread
     */
    private IRovFotaCpuComServiceListener mRovFotaCpuComServiceListener;

    /**
     * Variable to save the ConnectivityManager instance
     */
    private ConnectivityManager mConnectivityManager;

    /**
     * Variable to save the SharedPreferences instance
     */
    private SharedPreferences mSharedPreferences;

    /**
     * Instance of {@link android.net.ConnectivityManager.NetworkCallback} for getting
     * requested network status.
     */
    @TargetApi(23)
    private ConnectivityManager.NetworkCallback mCallback = new ConnectivityManager.NetworkCallback() {
        @Override
        public void onAvailable(Network network) {
            super.onAvailable(network);
            TraceLog.entryLog();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "requested Network is Available ");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_REQUESTED_NETWORK_AVAILABLE,
                    "network is available " + network);
            if (mConnectivityManager != null && network != null) {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "connectionManager not null so bindProcessToNetwork called");
                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_BIND_PROCESS_CALLED);

                boolean isNetworkBindSuccessful = mConnectivityManager.bindProcessToNetwork(network);
                if (isNetworkBindSuccessful) {
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "bindProcessToNetwork successful");
                    MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_BIND_PROCESS_TO_NETWORK_SUCCESSFUL);
                    openTcpSocketCommunication();
                    openUdpSocketCommunication();
                } else {
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "bindProcessToNetwork failed");
                    MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_BIND_PROCESS_TO_NETWORK_NOT_SUCCESSFUL);
                }
            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "connectionManager or network is null so bindProcessToNetwork not called "
                                + network);
                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_BIND_PROCESS_NOT_CALLED);
            }
            TraceLog.exitLog();
        }

        @Override
        public void onUnavailable() {
            super.onUnavailable();
            TraceLog.entryLog();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "requested Network is Unavailable ");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_REQUESTED_NETWORK_UNAVAILABLE,
                    "network is unavailable ");
            TraceLog.exitLog();
        }

        @Override
        public void onLost(Network network) {
            super.onLost(network);
            TraceLog.entryLog();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "requested Network is Lost " + network);
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_NETWORK_ON_LOST_CALLED,
                    "requested Network is Lost " + network);
            closeTcpSocketCommunication();
            closeUdpSocketCommunication();
            TraceLog.exitLog();
        }
    };

    /**
     * Constructor of {@link RovEthernetManager}
     *
     * @param context -> Instance of Context.
     */
    private RovEthernetManager(Context context) {
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovEthernetManager Constructor Called ");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ROVETHERNETMANAGER_CONSTRUCTOR,
                "RovEthernetManager Constructor Called");
        this.mRovFotaCpuComServiceListener = (IRovFotaCpuComServiceListener) context;
        mConnectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        mSharedPreferences = context.getSharedPreferences(RovFotaServiceConstants
                .ROV_FOTA_SERVICE_PREF, 0); // 0 - for private mode
    }

    /**
     * Singleton instance creating method.
     *
     * @param context -> Instance of Context
     * @return instance of {@link RovEthernetManager}
     */
    public static RovEthernetManager getInstance(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "RovEthernetManager getInstance");
        if (sRovEthernetManager == null) {
            synchronized (RovEthernetManager.class) {
                sRovEthernetManager = new RovEthernetManager(context);
            }
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "RovEthernetManager instance is not null");
        }
        TraceLog.exitLog();
        return sRovEthernetManager;
    }

    /**
     * Method for binding current process to SGW network.
     */
    @TargetApi(23)
    public void registerToSgwNetwork() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "requestSGWNetwork is called");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_REQUEST_SGW_NETWORK_CALLED,
                "requestSGWNetwork is called");

        initSgwConfig(mConnectivityManager, mCallback);

        TraceLog.exitLog();
    }

    /**
     * Method to unregister the already bound process from network.
     */
    @TargetApi(23)
    public void unRegisterFromSgwNetwork() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "unRegisterSGWNetwork called ");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UNREGISTER_NETWORK_CALLED,
                "unRegisterSGWNetwork is called");
        closeTcpSocketCommunication();
        closeUdpSocketCommunication();

        if (mConnectivityManager != null && mCallback != null) {
            try {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "mConnectivityManager and mCallback is not null ");
                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UNREGISTER_NETWORK_CONDTION_SUCCESS);
                mConnectivityManager.unregisterNetworkCallback(mCallback);
            } catch (IllegalArgumentException e) {
                TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "IllegalArgumentException occurred while unregister from network " + e);
                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId
                        .ROVFOTA_SERVICE_UNREGISTER_NETWORK_CONDITION_FAILED_ILLEGAL);
            }
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mConnectivityManager or mCallback is null ");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UNREGISTER_NETWORK_CONDTION_FAILED);
        }

        TraceLog.exitLog();
    }

    /**
     * Method for opening Udp socket connection.
     */
    public void openUdpSocketCommunication() {
        TraceLog.entryLog();

        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "openUdpSocketCommunication thread class ");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_OPEN_UDP_SOCKET_COMMUNICATION_THREAD,
                "openUdpSocketCommunication thread class");
        if (mRovUdpSocketConnectionThread == null) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mRovUdpSocketConnectionThread is null so creating new instance ");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_CONNECTION_THREAD_IS_NULL,
                    "mRovUdpSocketConnectionThread is null so creating new instance");
            mRovUdpSocketConnectionThread = new RovUdpSocketConnectionThread(this);
            mRovUdpSocketConnectionThread.openSocket();
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mRovUdpSocketConnectionThread is not null, so thread is already created ");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_CONNECTION_THREAD_IS_NOT_NULL,
                    "mRovUdpSocketConnectionThread is not null, so thread is already created");
        }

        TraceLog.exitLog();
    }

    /**
     * Method for closing already running udp socket
     */
    public void closeUdpSocketCommunication() {
        TraceLog.entryLog();

        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "closeUdpSocketCommunication");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_CLOSE_UDP_SOCKET_CONNECTION,
                "closeUdpSocketCommunication");
        if (mRovUdpSocketConnectionThread != null) {
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId
                            .ROVFOTA_SERVICE_CLOSE_UDP_SOCKET_CONNECTION_INSTANCE_IS_NOT_NULL,
                    "mRovUdpSocketConnectionThread is not null ");
            mRovUdpSocketConnectionThread.closeSocket();
            mRovUdpSocketConnectionThread = null;
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mRovUdpSocketConnectionThread is null");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_CLOSE_UDP_SOCKET_CONNECTION_INSTANCE_IS_NULL,
                    "mRovUdpSocketConnectionThread is null");
        }

        TraceLog.exitLog();
    }

    /**
     * Method for opening Tcp socket connection.
     */
    public void openTcpSocketCommunication() {
        TraceLog.entryLog();
        mRovTcpSocketConnectionThread = new RovTcpSocketConnectionThread(this);
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "openTcpSocketCommunication thread: " + mRovTcpSocketConnectionThread);
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_OPEN_TCP_SOCKET_COMMUNICATION_THREAD,
                "openTcpSocketCommunication thread: " + mRovTcpSocketConnectionThread);
        mRovTcpSocketConnectionThread.openSocket();
        TraceLog.exitLog();
    }

    /**
     * Callback method invoked when message received from UDP socket.
     *
     * @param per     -> value of percentage.
     * @param remTime -> value of remaining time.
     * @param estTime -> value of estimated time.
     */
    @Override
    public void onUdpPacketReceived(int per, int remTime, int estTime) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "onUdpPacketReceived from thread class");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_PACKET_RECEIVED_FROM_THREAD_CLASS,
                "onUdpPacketReceived from thread class");

        if (mRovFotaCpuComServiceListener != null) {
            mRovFotaCpuComServiceListener.notifyUdpSocketDataReceived(per, remTime, estTime);
        }
        TraceLog.exitLog();
    }

    /**
     * Callback method invoked when message received from TCP socket.
     *
     * @param message : -> value of WhatsNew popup text.
     * @param shouldCombineMessage : should add whats new message with the previous received message.
     */
    @Override
    public void onTcpPacketReceived(String message, boolean shouldCombineMessage) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "onTcpPacketReceived");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_MESSAGE_RECEIVED_IN_MANAGER_CLASS,
                "onTcpPacketReceived");
        if (mRovFotaCpuComServiceListener != null) {
            mRovFotaCpuComServiceListener.notifyTcpSocketDataReceived(message, shouldCombineMessage);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for closing already running tcp socket
     */
    public void closeTcpSocketCommunication() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "closeTcpSocketCommunication thread: " + mRovTcpSocketConnectionThread);
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_CLOSE_TCP_SOCKET_COMMUNICATION_THREAD,
                "closeTcpSocketCommunication thread: " + mRovTcpSocketConnectionThread);
        if (mRovTcpSocketConnectionThread != null) {
            mRovTcpSocketConnectionThread.closeSocket();
            mRovTcpSocketConnectionThread = null;
        }
        TraceLog.exitLog();
    }

    /**
     * This method is for saving rov update status in shared preference.
     */
    public void saveUpdateStatusInPreference() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "saveUpdateStatusInPreference");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SAVE_UPDATE_STATUS_IN_PREFERENCE);

        if (mSharedPreferences != null) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "mSharedPreferences is not null");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_NOT_NULL_WHILE_SAVING);

            SharedPreferences.Editor editor = mSharedPreferences.edit();
            editor.putBoolean(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS, true); // Storing boolean - true
            editor.apply();

        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "mSharedPreferences is null");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_IS_NULL_WHILE_SAVING);
        }
        TraceLog.exitLog();
    }

    /**
     * This method is for saving rov update message in shared preference.
     *
     * @param message               - Saved message
     * @param shouldCombineMessage : should add whats new message with the previous received message.
     */
    public void saveWhatsNewMessageInPreference(String message, boolean shouldCombineMessage) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "saveWhatsNewMessageInPreference");

        if (mSharedPreferences != null) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mSharedPreferences for message is not null");
            MY_LOGGER_INSTANCE
                    .info(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_NOT_NULL_WHILE_SAVING_MESSAGE);

            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (shouldCombineMessage) {
                String whatsNewText = mSharedPreferences.getString(
                        RovFotaServiceConstants.ROV_FOTA_SERVICE_WHATS_NEW_MESSAGE, "");
                message = whatsNewText + " " + message;
            }
            editor.putString(RovFotaServiceConstants.ROV_FOTA_SERVICE_WHATS_NEW_MESSAGE, message);
            editor.apply();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " WhatsNew text: " + message);
            MY_LOGGER_INSTANCE.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREF_WHATS_NEW_TEXT,
                    " WhatsNew text: " + message);
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "mSharedPreferences is null");
            MY_LOGGER_INSTANCE.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_IS_NULL_WHILE_SAVING_MESSAGE);
        }
        TraceLog.exitLog();
    }

    /**
     * Get TCP and UDP thread alive
     *
     * @return boolean: true if thread is alive else false
     */
    @Override
    public boolean isSocketThreadNotAlive() {
        return mRovUdpSocketConnectionThread == null && mRovTcpSocketConnectionThread == null;
    }

    /**
     * This method is for getting saved What's new message from shared preference.
     * return -> Saved message
     */
    public String getWhatsNewMessageFromPreference() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "getWhatsNewMessageFromPreference");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_GET_STATUS_FOR_MESSAGE_FROM_SHARED_PREFERENCE);
        String savedMessage = null;
        if (mSharedPreferences != null) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mSharedPreferences is not null while getting message");
            MY_LOGGER_INSTANCE
                    .info(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_IS_NOT_NULL_WHILE_GETTING_MESSAGE);

            if (mSharedPreferences.contains(RovFotaServiceConstants.ROV_FOTA_SERVICE_WHATS_NEW_MESSAGE)) {
                savedMessage = mSharedPreferences
                        .getString(RovFotaServiceConstants.ROV_FOTA_SERVICE_WHATS_NEW_MESSAGE, savedMessage);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "mSharedPreferences contains rov update message" + savedMessage);
                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_CONTAINS_UPDATE_MESSAGE,
                        " saved value " + savedMessage);
            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "mSharedPreferences not contains rov update message");
                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId
                        .ROVFOTA_SERVICE_SHARED_PREFERENCE_NOT_CONTAINS_UPDATE_MESSAGE);
            }
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mSharedPreferences is null while getting message");
            MY_LOGGER_INSTANCE
                    .warn(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_IS_NULL_WHILE_GETTING_MESSAGE);
        }
        TraceLog.exitLog();
        return savedMessage;
    }

    /**
     * This method is for getting rov update status from shared preference.
     */
    public boolean getUpdateStatusFromPreference() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "getUpdateStatusFromPreference");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_GET_STATUS_FROM_SHARED_PREFERENCE);

        boolean savedStatus = false;
        if (mSharedPreferences != null) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mSharedPreferences is not null while getting status");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_IS_NOT_NULL_WHILE_GETTING);

            if (mSharedPreferences.contains(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS)) {

                savedStatus = mSharedPreferences.getBoolean(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS,
                        false);

                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "mSharedPreferences contains rov update status" + savedStatus);
                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_CONTAINS_UPDATE_STATUS,
                        " saved value " + savedStatus);

            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "mSharedPreferences not contains rov update status");
                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId
                        .ROVFOTA_SERVICE_SHARED_PREFERENCE_NOT_CONTAINS_UPDATE_STATUS);

                savedStatus = false;
            }

        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mSharedPreferences is null while getting status");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERENCE_IS_NULL_WHILE_GETTING);
        }
        TraceLog.exitLog();
        return savedStatus;
    }

    /**
     * Method for clearing saved value form shared preference.
     */
    public void clearSharedPreference() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "clearSharedPreference called");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_CLEAR_SHARED_PREFERECNCE_CALLED);

        if (mSharedPreferences != null) {
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            editor.remove(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS);
            editor.remove(RovFotaServiceConstants.ROV_FOTA_SERVICE_WHATS_NEW_MESSAGE);
            editor.clear();
            editor.apply();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "cleared SharedPreferences");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_CLEARED_SHARED_PREFERECNCE);
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mSharedPreferences is null while clearing");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SHARED_PREFERECNCE_IS_NULL_WHILE_CLEARING);
        }

        TraceLog.exitLog();
    }

    /**
     * Method is responsible for binding current process to the requested network.
     *
     * @param connectionManager -> instance of {@link ConnectivityManager}
     * @param callback          -> instance of {@link android.net.ConnectivityManager.NetworkCallback}
     */
    @TargetApi(23)
    private void initSgwConfig(ConnectivityManager connectionManager, ConnectivityManager.NetworkCallback callback) {
        TraceLog.entryLog();
        if (connectionManager != null && callback != null) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "connectionManager not null");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_REQUEST_NETWORK_CALLED);
            NetworkRequest.Builder builder = new NetworkRequest.Builder();
            builder.addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            builder.addCapability(NetworkCapabilities.NET_CAPABILITY_TCU);
            NetworkRequest networkRequest = builder.build();
            connectionManager.requestNetwork(networkRequest, callback);
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "connectionManager is null in initSGWConfig");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_REQUEST_NETWORK_NOT_CALLED);
        }
        TraceLog.exitLog();
    }
}

