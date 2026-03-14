/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

class ServerUrlManagerFactory {
    public static IServerUrlManager getInstance(
            FeatureSetServiceWrapper wrapper, IVinNumber vinNumber) {
        return new ServerUrlManager(wrapper);
    }
}
