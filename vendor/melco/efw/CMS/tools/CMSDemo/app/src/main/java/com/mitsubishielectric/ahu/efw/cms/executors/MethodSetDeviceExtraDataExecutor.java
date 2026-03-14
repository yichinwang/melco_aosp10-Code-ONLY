package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.PARSING_REQUEST_ERROR;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.Error;
import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;

import org.json.JSONException;
import org.json.JSONObject;

public final class MethodSetDeviceExtraDataExecutor extends MethodBaseExecutor
        <MethodSetDeviceExtraDataExecutor.MethodParams,
                MethodSetDeviceExtraDataExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            int deviceId = params.getInt("deviceId");
            String key = params.getString("key");
            String value = params.getString("value");

            methodParams = new MethodParams(deviceId, key, value);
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
        if (data != null) {
            int deviceId = data.getDeviceId();
            String key = data.getKey();
            String value = data.getValue();

            iCms.setDeviceExtraData(deviceId, key, value);
        }

        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        return new Status<>(null, NO_ERROR);
    }

    class MethodParams {
        private final int deviceId;
        private final String key;
        private final String value;

        public MethodParams(int deviceId, String key, String value) {
            this.deviceId = deviceId;
            this.key = key;
            this.value = value;
        }

        public int getDeviceId() {
            return deviceId;
        }

        public String getKey() {
            return key;
        }

        public String getValue() {
            return value;
        }
    }

    class MethodResult {
    }
}
