/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TNBP_BIND_FAILED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TNBP_BIND_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TNBP_CONNECTIVITY_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TNBP_NETWORK_NOT_FOUND;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.NET_CAPABILITY_TCU;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TNBP_UNBIND;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class TbmNetworkBindingProcessor implements INetworkBindingProcessor {

    private final ConnectivityManager mConnectivityManager;
    private boolean mNetworkBound;

    public TbmNetworkBindingProcessor(ConnectivityManager connectivityManager) {
        mConnectivityManager = connectivityManager;
    }

    @Override
    public void updateBindingStatus(boolean bindingStatus) {
        if (bindingStatus) {
            if (!mNetworkBound) {
                bindProcessToTbmNetwork();
            }
        } else {
            mConnectivityManager.bindProcessToNetwork(null);
            mNetworkBound = false;
            MLog.i(TBM_FUNCTION_ID, TNBP_UNBIND);
        }
    }

    private void bindProcessToTbmNetwork() {
        boolean bindingStatus = false;
        if (mConnectivityManager != null) {
            Network tbmNetwork = getTbmNetwork(mConnectivityManager);
            if (tbmNetwork != null) {
                bindingStatus = mConnectivityManager.bindProcessToNetwork(tbmNetwork);
            } else {
                MLog.w(TBM_FUNCTION_ID, TNBP_NETWORK_NOT_FOUND);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, TNBP_CONNECTIVITY_IS_NULL);
        }
        if (bindingStatus) {
            MLog.i(TBM_FUNCTION_ID, TNBP_BIND_SUCCESS);
            mNetworkBound = true;
        } else {
            MLog.w(TBM_FUNCTION_ID, TNBP_BIND_FAILED);
        }
    }

    private Network getTbmNetwork(ConnectivityManager connectivityManager) {
        Network[] networks = connectivityManager.getAllNetworks();
        Network tbmNetwork = null;
        for (Network network : networks) {
            NetworkCapabilities caps = connectivityManager.getNetworkCapabilities(network);
            if (caps.hasCapability(NET_CAPABILITY_TCU)
                    && !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                tbmNetwork = network;
                break;
            }
        }
        return tbmNetwork;
    }
}
