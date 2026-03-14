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

public final class MethodGetLastUsedDeviceIdExecutor extends MethodBaseExecutor
        <MethodGetLastUsedDeviceIdExecutor.MethodParams,
                MethodGetLastUsedDeviceIdExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            String capability = params.getString("capability");

            methodParams = new MethodParams(capability);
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
            String capability = data.getCapability();

            int deviceId = iCms.getLastUsedDeviceId(capability);
            methodResult = new MethodResult(deviceId);
        }

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        if (data != null) {
            try {
                result.put("deviceId", data.getDeviceId());
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final String capability;

        public MethodParams(String capability) {
            this.capability = capability;
        }

        public String getCapability() {
            return capability;
        }
    }

    class MethodResult {
        private final int deviceId;

        public MethodResult(int deviceId) {
            this.deviceId = deviceId;
        }

        public int getDeviceId() {
            return deviceId;
        }
    }
}
