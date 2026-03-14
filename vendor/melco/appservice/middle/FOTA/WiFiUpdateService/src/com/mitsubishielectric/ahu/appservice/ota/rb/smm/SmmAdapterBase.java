/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.redbend.app.Event;
import com.redbend.app.SmmClient;
import com.redbend.app.SmmService;
import com.redbend.client.ClientService;

import java.io.IOException;

/**
 * Base class for smm events receiver. It receives smm library events
 * but doesnt process it. Child classes must override onReceive() method
 */
public abstract class SmmAdapterBase extends BroadcastReceiver {

    public static final String PERMISSION = "com.redbend.permission.EVENT_INTENT";

    private Context mContext;
    private FOTAStateMachine mFOTAStateMachine;

    public SmmAdapterBase(Context context) {
        mContext = context;

        IntentFilter filter = new IntentFilter();
        filter.addAction("SwmcClient.SwmcDilEvent");
        filter.addCategory("com.redbend.client");
        mContext.registerReceiver(this, filter, PERMISSION, null);
    }

    public SmmAdapterBase(ISmmListener smmListener, Context context) {
        // This ctor doesnt work anymore
        // Keep it for back compatibility if need
    }

    /**
     * Send user initiated update session event to the RB SMM service.
     * That strange approach used for the RedBend framework notification
     * about user initiated session have been taken from the RedBend code
     */
    public void sendEventToSmmStartUpdateSession() {
        String eventName = "D2B_SESS_INITIATOR_USER_SCOMO";

        Intent intent = new Intent(mContext, ClientService.class);

        try {
            byte[] eventBuffer = new Event(eventName).toByteArray();
            intent.putExtra(SmmService.flowIdExtra, 1);
            intent.putExtra(SmmService.startServiceMsgExtra, eventBuffer);
            mContext.startService(intent);
            OtaLog.d(OtaWifiRBUpdateLog.LogID.D2B_S_INIT_USER_SCOMO_SENT);
        } catch (IOException e) {
            OtaLog.e(OtaWifiRBUpdateLog.LogID.D2B_S_INIT_USER_SCOMO_SENT_E, e.toString());
        }
    }

    /**
     * Send event to the RB SMM service.
     */
    public void sendEventToSmm(String eventName) {
        Event event = new Event(eventName);
        sendEventToSmm(event);
    }

    public void sendEventToSmm(Event event) {
        SmmClient.sendEventToSmmService(mContext, ClientService.class, event);
    }
}
