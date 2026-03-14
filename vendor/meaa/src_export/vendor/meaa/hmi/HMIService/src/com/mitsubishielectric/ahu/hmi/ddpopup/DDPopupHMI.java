/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.content.Intent;
import com.mitsubishielectric.ahu.hmi.MeaaHMI;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public final class DDPopupHMI extends MeaaHMI {
    @Override
    public void start() {
        Intent intent = new Intent(mContext, DDPopupService.class);
        mContext.startService(intent);
    }
}
