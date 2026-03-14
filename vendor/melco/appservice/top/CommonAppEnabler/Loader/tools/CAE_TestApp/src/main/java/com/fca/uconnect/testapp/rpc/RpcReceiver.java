/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.rpc;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.fca.uconnect.testapp.MainService;
import com.fca.uconnect.testapp.ResponsePrinter;

public class RpcReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // bind to already existing MainService in order to redirect rpc request
        MainService.MainServiceBinder srvBinder = (MainService.MainServiceBinder)
                peekService(context, new Intent(context, MainService.class));

        if (srvBinder == null) {
            ResponsePrinter.print(context,ResponsePrinter.RPC_DEF_ID,
                    "Service has not been started." +
                    "Please launch MainActivity before requesting BroadcastReceiver",
                    Log.ERROR);
            return;
        }

        srvBinder.processCliRequest(intent.getStringExtra("data"));
    }
}