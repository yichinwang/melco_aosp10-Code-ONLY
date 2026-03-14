package com.siriusxm.emma.platform.antennastatus;

public interface IAntennaStatus {

    //void setListener(long nativePtr);
    enum AntennaState {
        /// Platform is in the process of establishing network
        /// connectivity to the internet
        CONNECTED,
        /// Platform currently has network connectivity to the internet and
        /// it is possible to establish connections and transfer data.
        DISCONNECTED,
        /// Platform is in the process of disconnecting from the internet
        SHORTED,
        /// Platform does NOT know the current status of network connectivity
        UNKNOWN
    }


    // region jni-called methods
    AntennaState getAntennaState();
    // endregion
}
