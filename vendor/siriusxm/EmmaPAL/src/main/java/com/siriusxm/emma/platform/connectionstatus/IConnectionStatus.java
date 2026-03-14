package com.siriusxm.emma.platform.connectionstatus;

public interface IConnectionStatus {

    enum ConnectivityState {
        /// Platform is in the process of establishing network
        /// connectivity to the internet
        CONNECTING,
        /// Platform currently has network connectivity to the internet and
        /// it is possible to establish connections and transfer data.
        CONNECTED,
        /// Platform is in the process of disconnecting from the internet
        DISCONNECTING,
        /// Platform does NOT have network connectivity to the internet
        DISCONNECTED,
        /// Platform does NOT know the current status of network connectivity
        UNKNOWN
    }

    enum DisconnectedReason {
        /// setting when current connectivity state is not DISCONNECTED
        INVALID,
        /// there is no network access device currently available (e.g. no tethered phone attached)
        NO_NETWORK_ACCESS_DEVICE_PRESENT,
        /// platform is specifically in Airplane Mode
        AIRPLANE_MODE_ENABLED,
        /// other than Airplane mode, platform is currently configured to disable use of network access devices
        NETWORK_ACCESS_DISABLED_CONFIG,
        NO_AUTHORIZED_NETWORK,
        NO_SIGNAL,
        /// Disconnected due to some other reason that's not enumerated
        OTHER,
        /// network disconnected, but platform does not know why.
        UNKNOWN
    }

    enum NetworkType {
        /// Bluetooth network or Bluetooth tethering
        BLUETOOTH,
        /// Cellular type network
        CELLULAR,
        /// Wired Ethernet type network
        ETHERNET,
        /// Virtual network - tunnelling
        VPN,
        /// WIFI type network
        WIFI,
        /// Unknown
        UNKNOWN
    }

    enum SignalStrength {
        NONE,
        POOR,
        MODERATE,
        GOOD,
        GREAT,
        UNKNOWN
    }

    // region jni-called methods
    ConnectivityState getConnectionState();
    DisconnectedReason getDisconnectedReason();
    NetworkType getNetworkType();
    SignalStrength getSignalStrength();
    // endregion
}
