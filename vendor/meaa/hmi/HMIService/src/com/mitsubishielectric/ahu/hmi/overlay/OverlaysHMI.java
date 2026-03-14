/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.overlay;

import android.content.Intent;

import com.mitsubishielectric.ahu.hmi.MeaaHMI;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public final class OverlaysHMI extends MeaaHMI {

    @Override
    public void start() {
        Intent intent = new Intent(mContext, OverlayService.class);
        mContext.startService(intent);
    }
}
