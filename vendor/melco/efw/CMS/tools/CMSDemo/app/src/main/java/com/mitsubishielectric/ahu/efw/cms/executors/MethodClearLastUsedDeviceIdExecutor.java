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

public final class MethodClearLastUsedDeviceIdExecutor extends MethodBaseExecutor
        <MethodClearLastUsedDeviceIdExecutor.MethodParams,
                MethodClearLastUsedDeviceIdExecutor.MethodResult> {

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
        if (data != null) {
            String capability = data.getCapability();

            iCms.clearLastUsedDeviceId(capability);
        }

        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        return new Status<>(null, NO_ERROR);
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
    }
}
