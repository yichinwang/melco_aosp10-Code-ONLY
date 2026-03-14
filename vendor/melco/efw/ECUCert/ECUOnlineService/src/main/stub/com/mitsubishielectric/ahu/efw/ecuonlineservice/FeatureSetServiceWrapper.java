/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import android.os.IBinder;

class FeatureSetServiceWrapper {

    int getMarketArea() {
        return 1;
    }

    int getGeographicalRegion() {
        return 0;
    }

    boolean setFeatureSetServiceBinder(IBinder binder) {
        return true;
    }
}
