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

import org.json.JSONException;
import org.json.JSONObject;

public final class MethodSetupWifiApWithModeExecutor extends MethodBaseExecutor
        <MethodSetupWifiApWithModeExecutor.MethodParams,
                MethodSetupWifiApWithModeExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            int band = params.getInt("band");
            String capability = params.getString("capability");

            methodParams = new MethodParams(band, capability);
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
            int band = data.getBand();
            String capability = data.getCapability();

            int status = iCms.setupWifiApWithMode(band, capability);
            methodResult = new MethodResult(status);
        }

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        if (data != null) {
            try {
                result.put("status", data.getStatus());
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final int band;
        private final String capability;

        public MethodParams(int band, String capability) {
            this.band = band;
            this.capability = capability;
        }

        public int getBand() {
            return band;
        }

        public String getCapability() {
            return capability;
        }
    }

    class MethodResult {
        private final int status;

        public MethodResult(int status) {
            this.status = status;
        }

        public int getStatus() {
            return status;
        }
    }
}
