package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiapconfig;

import android.net.wifi.WifiConfiguration;

import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;

import java.lang.reflect.Field;
import java.util.LinkedList;
import java.util.List;

public class WifiApInfoListener extends CmsListenerAdapter {
    private LinkedList<WifiApInfo> mNotifications = new LinkedList<>();
    private List<DataChangeListener> mListeners = new LinkedList<>();

    @Override
    public void notifyWifiApInfo(WifiConfiguration wifiConfiguration, int status) {
        mNotifications.addFirst(new WifiApInfo(wifiConfiguration, status));
        mListeners.forEach(DataChangeListener::onDataUpdate);
    }

    public void addListener(DataChangeListener l) {
        mListeners.add(l);
    }

    public void removeListener(DataChangeListener l) {
        mListeners.remove(l);
    }

    public List<WifiApInfo> getNotifications() {
        return mNotifications;
    }

    public interface DataChangeListener {
        void onDataUpdate();
    }

    public static class WifiApInfo {
        public final WifiConfiguration config;
        public final int status;

        public WifiApInfo(WifiConfiguration config, int status) {
            this.config = config;
            this.status = status;
        }

        @Override
        public String toString() {
            Object channelVal = null;
            try {
                Field channel = WifiConfiguration.class.getField("apChannel");
                channelVal = channel.get(config);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return "WifiApInfo[N: " + config.SSID + ", P: " + config.preSharedKey + ", C: " + channelVal + ", " + getWifiInfoStatus(status) + "]";
        }

        private String getWifiInfoStatus(int status) {
            String result;
            switch (status) {
                case Constants.WIFI_AP_STATE_DISABLED:
                    result = "DISABLED";
                    break;
                case Constants.WIFI_AP_STATE_ENABLED:
                    result = "ENABLED";
                    break;
                case Constants.WIFI_AP_STATE_FAILED:
                    result = "FAILED";
                    break;
                default:
                    result = "WAITING";
                    break;
            }
            return result;
        }

    }
}
