/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSet;
import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSetListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeDatabase;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.treexml.TreeXmlReplaceEvent;
import com.redbend.app.Event;
import com.redbend.app.EventVar;

import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.DM_SESSION_CHINA_DEV_SERVER;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.DM_SESSION_CHINA_RELEASE_SERVER;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.DM_SESSION_ROW_DEV_SERVER;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.DM_SESSION_ROW_RELEASE_SERVER;

public class ServerUrlResolver {

    private final EngModeDatabase mEngModeDatabase;
    private final SmmAdapter mSmmAdapter;

    public ServerUrlResolver(EngModeDatabase engModeDatabase, SmmAdapter smmAdapter) {
        mEngModeDatabase = engModeDatabase;
        mSmmAdapter = smmAdapter;
        FeatureSet.getInstance().addObserver(mServiceConnection);
    }

    /*
     * ServiceConnection to get notification when FeatureSet is ready to handle calls
     */
    private final FeatureSetListener mServiceConnection = new FeatureSetListener() {
        @Override
        public void onServiceConnected() {
            boolean result = mEngModeDatabase.getUseDevServer();
            String serverUrl = getServer(result, FeatureSet.getInstance().isRegionChina());

            OtaLog.d(OtaWifiRBUpdateLog.LogID.ServerUrlResolver, FeatureSet.getInstance().getGeographicalRegion()
                    + " Using server: " + result + " URL: " + serverUrl);
            mSmmAdapter.sendEventToSmm(createSetServerAddrEvent(serverUrl));
        }

        @Override
        public void onServiceDisconnected() {}
    };

    private String getServer(boolean useDevServer, boolean isChinaRegion) {
        String result;

        if (isChinaRegion) {
            result = useDevServer ? DM_SESSION_CHINA_DEV_SERVER : DM_SESSION_CHINA_RELEASE_SERVER;
        } else {
            result = useDevServer ? DM_SESSION_ROW_DEV_SERVER : DM_SESSION_ROW_RELEASE_SERVER;
        }

        return result;
    }

    private Event createSetServerAddrEvent(String serverURL) {
        return new TreeXmlReplaceEvent()
            .setNodeUri("./DMAcc/callup/AppAddr/APPSRV/Addr")
            .setNodeValue(serverURL)
            .setNodeFormat("chr");

    }
}
