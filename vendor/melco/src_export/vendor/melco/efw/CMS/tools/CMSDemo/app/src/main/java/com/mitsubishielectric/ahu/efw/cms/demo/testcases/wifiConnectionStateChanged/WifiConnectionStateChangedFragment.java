/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiConnectionStateChanged;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

public class WifiConnectionStateChangedFragment extends Fragment {

    TestListener mListener = new TestListener();
    TextView mLog;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.wifi_connection_state_changed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ConnectionManagementServiceManager.getInstance().registerListener(mListener);
        view.findViewById(R.id.clear_log_btn).setOnClickListener(view1 -> {
            mLog.append('\n' + "clear");
            mLog.setText(null);
        });
        mLog = view.findViewById(R.id.log_btn);
    }


    private class TestListener extends CmsListenerAdapter {

        @Override
        public void notifyWifiApClientConnected(String mac, String txMac) {
            mLog.append('\n' + "device[mac: " + mac + "] connected. (txMac:" + txMac + ")");
        }

        @Override
        public void notifyWifiApClientDisconnected(String mac, String txMac, int reason) {
            mLog.append('\n' + "device[mac: " + mac + "] disconnected. (txMac: "
                    + txMac + ", reason: " + getReason(reason) + ")");
        }


        private String getReason(int i) {
            String result = "";
            switch (i) {
                case Constants.DISCONNECT_REASON_OOR:
                    result = "OOR " + String.valueOf(i);
                    break;
                case Constants.DISCONNECT_REASON_DISASSOCIATION:
                    result = "DISASSOCIATION " + String.valueOf(i);
                    break;
                default:
                    result = "UNKNOWN: " + String.valueOf(i);
                    break;
            }

            return result;
        }
    }
}
