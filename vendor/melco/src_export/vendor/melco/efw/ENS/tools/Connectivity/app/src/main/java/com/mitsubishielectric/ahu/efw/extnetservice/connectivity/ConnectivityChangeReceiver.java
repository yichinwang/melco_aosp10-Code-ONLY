package com.mitsubishielectric.ahu.efw.extnetservice.connectivity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ConnectionCallback;

public class ConnectivityChangeReceiver extends BroadcastReceiver {

    private ConnectionCallback mConnectionCallback;

    public ConnectivityChangeReceiver(ConnectionCallback connectionCallback) {
        mConnectionCallback = connectionCallback;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        mConnectionCallback.connectionChange();
    }
}
