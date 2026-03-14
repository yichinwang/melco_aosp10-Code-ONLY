package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.PARSING_REQUEST_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.WRAPPING_RESPONSE_ERROR;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.Error;
import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class MethodGetSupportedWiFiChannelsExecutor extends MethodBaseExecutor
        <MethodGetSupportedWiFiChannelsExecutor.MethodParams,
                MethodGetSupportedWiFiChannelsExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            int wifiMode = params.getInt("wifiMode");
            boolean isListFiltered = params.getBoolean("isListFiltered");

            methodParams = new MethodParams(wifiMode, isListFiltered);
        } catch (JSONException e) {
            error = PARSING_REQUEST_ERROR.setMessage(e.getMessage());
        }

        return new Status<>(methodParams, error);
    }

    @Override
    protected Status<MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodParams data
    ) {
        MethodResult methodResult = null;

        if (data != null) {
            int wifiMode = data.getWifiMode();
            boolean isListFiltered = data.isListFiltered();

            int[] bandList = iCms.getSupportedWiFiChannels(wifiMode, isListFiltered);
            methodResult = new MethodResult(bandList);
        }

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        JSONArray bandList = new JSONArray();

        try {
            if (data != null) {
                for (int band : data.getBandList()) {
                    bandList.put(band);
                }
            }

            result.put("bandList", bandList);
        } catch (JSONException e) {
            error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final int wifiMode;
        private final boolean isListFiltered;

        public MethodParams(int wifiMode, boolean isListFiltered) {
            this.wifiMode = wifiMode;
            this.isListFiltered = isListFiltered;
        }

        public int getWifiMode() {
            return wifiMode;
        }

        public boolean isListFiltered() {
            return isListFiltered;
        }
    }

    class MethodResult {
        private final int[] bandList;

        public MethodResult(int[] bandList) {
            this.bandList = bandList;
        }

        public int[] getBandList() {
            return bandList;
        }
    }
}
