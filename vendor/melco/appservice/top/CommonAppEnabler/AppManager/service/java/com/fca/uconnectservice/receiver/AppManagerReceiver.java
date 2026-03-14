/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;

abstract class AppManagerReceiver extends BroadcastReceiver {

    public abstract void initDebugReceivers(Context context);
    public abstract void initReceivers(Context context);
    public abstract void termReceivers(Context context);
}
