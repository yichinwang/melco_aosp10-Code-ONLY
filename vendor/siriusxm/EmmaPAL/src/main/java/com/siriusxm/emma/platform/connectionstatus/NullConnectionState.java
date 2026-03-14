package com.siriusxm.emma.platform.connectionstatus;

public class NullConnectionState implements IConnectionStatus {

    @Override
    public ConnectivityState getConnectionState() {
        return ConnectivityState.UNKNOWN;
    }

    @Override
    public DisconnectedReason getDisconnectedReason() {
        return DisconnectedReason.UNKNOWN;
    }

    @Override
    public NetworkType getNetworkType() {
        return NetworkType.UNKNOWN;
    }

    @Override
    public SignalStrength getSignalStrength() {
        return SignalStrength.UNKNOWN;
    }
}
