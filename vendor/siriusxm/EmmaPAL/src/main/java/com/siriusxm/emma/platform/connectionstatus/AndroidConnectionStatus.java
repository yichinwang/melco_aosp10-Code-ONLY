package com.siriusxm.emma.platform.connectionstatus;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Settings;

import java.util.concurrent.atomic.AtomicBoolean;

public class AndroidConnectionStatus extends BroadcastReceiver implements IConnectionStatus {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context != null) {
            updateStatus(context);
        }
    }

    public void updateStatus(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();

            if (activeNetwork == null) {
                connectivityState = ConnectivityState.DISCONNECTED;
                networkType = NetworkType.UNKNOWN;
                disconnectedReason = DisconnectedReason.UNKNOWN;
            } else {
                if (activeNetwork.isConnected()) {
                    connectivityState = ConnectivityState.CONNECTED;
                } else if (activeNetwork.isConnectedOrConnecting()) {
                    connectivityState = ConnectivityState.CONNECTING;
                } else {
                    connectivityState = ConnectivityState.DISCONNECTED;
                }

                if (activeNetwork.getType() == ConnectivityManager.TYPE_BLUETOOTH) {
                    networkType = NetworkType.BLUETOOTH;
                } else if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI) {
                    networkType = NetworkType.WIFI;
                } else if (activeNetwork.getType() == ConnectivityManager.TYPE_ETHERNET) {
                    networkType = NetworkType.ETHERNET;
                } else if (activeNetwork.getType() == ConnectivityManager.TYPE_VPN) {
                    networkType = NetworkType.VPN;
                } else if (activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE) {
                    networkType = NetworkType.CELLULAR;
                }
            }
        } else {
            connectivityState = ConnectivityState.DISCONNECTED;
            networkType = NetworkType.UNKNOWN;
            disconnectedReason = DisconnectedReason.UNKNOWN;
        }

        if (isAirplaneMode(context)) {
            disconnectedReason = DisconnectedReason.AIRPLANE_MODE_ENABLED;
        }

        ConnectionStatus.INSTANCE.statusChanged();
    }

    @SuppressLint("NewApi")
    boolean isAirplaneMode(Context context) {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR1) {
            return Settings.System.getInt(context.getContentResolver(),
                    Settings.System.AIRPLANE_MODE_ON, 0) != 0;
        } else {
            return Settings.Global.getInt(context.getContentResolver(),
                    Settings.Global.AIRPLANE_MODE_ON, 0) != 0;
        }
    }

    private ConnectivityState connectivityState = ConnectivityState.UNKNOWN;
    private DisconnectedReason disconnectedReason = DisconnectedReason.UNKNOWN;
    private NetworkType networkType = NetworkType.UNKNOWN;
    private SignalStrength signalStrength = SignalStrength.UNKNOWN;

    // region Manual overrides for demos
    enum OverrideType {
        ConnectivityState,
        DisconnectedReason,
        NetworkType,
        SignalStrength
    }
    private AtomicBoolean useOverrideConnectivityState = new AtomicBoolean(false);
    private AtomicBoolean useOverrideDisconnectedReason = new AtomicBoolean(false);
    private AtomicBoolean useOverrideNetworkType = new AtomicBoolean(false);
    private AtomicBoolean useOverrideSignalStrength = new AtomicBoolean(false);
    private ConnectivityState overrideConnectivityState = ConnectivityState.UNKNOWN;
    private DisconnectedReason overrideDisconnectedReason = DisconnectedReason.UNKNOWN;
    private NetworkType overrideNetworkType = NetworkType.UNKNOWN;
    private SignalStrength overrideSignalStrength = SignalStrength.UNKNOWN;

    public void override(ConnectivityState connectivityState) {
        useOverrideConnectivityState.set(true);
        overrideConnectivityState = connectivityState;
        ConnectionStatus.INSTANCE.statusChanged();
    }

    public void override(DisconnectedReason disconnectedReason) {
        useOverrideDisconnectedReason.set(true);
        overrideDisconnectedReason = disconnectedReason;
        ConnectionStatus.INSTANCE.statusChanged();
    }

    public void override(NetworkType networkType) {
        useOverrideNetworkType.set(true);
        overrideNetworkType = networkType;
        ConnectionStatus.INSTANCE.statusChanged();
    }

    public void override(SignalStrength signalStrength) {
        useOverrideSignalStrength.set(true);
        overrideSignalStrength = signalStrength;
        ConnectionStatus.INSTANCE.statusChanged();
    }

    public void clearOverride(OverrideType overrideType) {
        switch (overrideType) {
            case ConnectivityState: {
                useOverrideConnectivityState.set(false);
                overrideConnectivityState = ConnectivityState.UNKNOWN;
                break;
            }
            case DisconnectedReason: {
                useOverrideDisconnectedReason.set(false);
                overrideDisconnectedReason = DisconnectedReason.UNKNOWN;
                break;
            }
            case NetworkType: {
                useOverrideNetworkType.set(false);
                overrideNetworkType = NetworkType.UNKNOWN;
                break;
            }
            case SignalStrength: {
                useOverrideSignalStrength.set(false);
                overrideSignalStrength = SignalStrength.UNKNOWN;
                break;
            }
        }
        ConnectionStatus.INSTANCE.statusChanged();
    }

    public void clearAllOverrides() {
        clearOverride(OverrideType.ConnectivityState);
        clearOverride(OverrideType.DisconnectedReason);
        clearOverride(OverrideType.NetworkType);
        clearOverride(OverrideType.SignalStrength);
    }
    // endregion


    @Override
    public ConnectivityState getConnectionState() {
        if(useOverrideConnectivityState.get()) {
            return overrideConnectivityState;
        }
        return connectivityState;
    }

    @Override
    public DisconnectedReason getDisconnectedReason() {
        if(useOverrideDisconnectedReason.get()) {
            return overrideDisconnectedReason;
        }
        return disconnectedReason;
    }

    @Override
    public NetworkType getNetworkType() {
        if(useOverrideNetworkType.get()) {
            return overrideNetworkType;
        }
        return networkType;
    }

    @Override
    public SignalStrength getSignalStrength() {
        if(useOverrideSignalStrength.get()) {
            return overrideSignalStrength;
        }
        return signalStrength;
    }
}
