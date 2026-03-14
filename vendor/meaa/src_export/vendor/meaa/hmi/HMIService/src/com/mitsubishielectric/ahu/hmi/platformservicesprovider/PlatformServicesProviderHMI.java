/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.platformservicesprovider;

import android.content.Intent;

import com.mitsubishielectric.ahu.hmi.MeaaHMI;

/**
 * Created by artur.menchenko@globallogic.com on 5/27/19.
 */
public class PlatformServicesProviderHMI extends MeaaHMI {
    @Override
    public void start() {
        Intent intent = new Intent(mContext, PlatformServicesProviderService.class);
        mContext.startService(intent);
    }
}
