/*
 * COPYRIGHT (C) 2018, 2019, 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapterBase;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;

public class EngModeSmmAdapter extends SmmAdapterBase {

    private IServerResolveListener mIServerResolveListener;

    public EngModeSmmAdapter(Context context) {
        super(context);
    }

    public void setIServerResolveListener(IServerResolveListener listener) {
        mIServerResolveListener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String eventName = null;

        if (intent != null) {
            eventName = intent.getStringExtra("event_name");
            OtaLog.d(OtaWifiRBUpdateLog.LogID.ENG_MODE_ADAPTER_GOT_EVENT, eventName);

            switch (eventName) {
                case "B2D_TREE_NODE_GET_RESULT":
                    String server = intent.getStringExtra("DMA_VAR_RESULT");
                    if (mIServerResolveListener != null) {
                        mIServerResolveListener.onServerResolved(server);
                    }
                    break;
                default:
                    break;
            }
        }
    }
}
