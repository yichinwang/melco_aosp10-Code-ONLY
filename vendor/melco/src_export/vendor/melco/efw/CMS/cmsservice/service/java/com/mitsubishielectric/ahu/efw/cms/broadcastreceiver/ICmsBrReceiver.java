/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.broadcastreceiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.service.CmsComponent;

/** Interface of CmsBroadcastReceiver component */
public interface ICmsBrReceiver extends CmsComponent {

    /**
     * Handles system intents
     *
     * @see BroadcastReceiver#onReceive(Context, Intent)
     */
    void handle(@NonNull Context ctx, @NonNull Intent intent);

    /** Provides itself as BroadcastReceiver instance */
    @NonNull
    BroadcastReceiver asReceiver();
}
