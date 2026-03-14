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

public final class MethodMergeDevicesExecutor extends MethodBaseExecutor
        <MethodMergeDevicesExecutor.MethodParams, MethodMergeDevicesExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            String mac = params.getString("mac");
            int deviceId = params.getInt("deviceId");

            methodParams = new MethodParams(mac, deviceId);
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
            String mac = data.getMac();
            int deviceId = data.getDeviceId();

            boolean isMerged = iCms.mergeDevices(mac, deviceId);
            methodResult = new MethodResult(isMerged);
        }

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        if (data != null) {
            try {
                result.put("isMerged", data.isMerged());
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final String mac;
        private final int deviceId;

        public MethodParams(String mac, int deviceId) {
            this.mac = mac;
            this.deviceId = deviceId;
        }

        public String getMac() {
            return mac;
        }

        public int getDeviceId() {
            return deviceId;
        }
    }

    class MethodResult {
        private final boolean isMerged;

        public MethodResult(boolean isMerged) {
            this.isMerged = isMerged;
        }

        public boolean isMerged() {
            return isMerged;
        }
    }
}
