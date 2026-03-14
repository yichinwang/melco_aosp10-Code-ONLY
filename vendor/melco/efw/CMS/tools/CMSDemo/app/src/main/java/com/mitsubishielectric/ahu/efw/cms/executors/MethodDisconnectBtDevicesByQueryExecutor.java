package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.PARSING_REQUEST_ERROR;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.DeviceQueryParser;
import com.mitsubishielectric.ahu.efw.cms.Error;
import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class MethodDisconnectBtDevicesByQueryExecutor extends MethodBaseExecutor
        <MethodDisconnectBtDevicesByQueryExecutor.MethodParams,
                MethodDisconnectBtDevicesByQueryExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            JSONArray deviceQueryJsonArray = params.getJSONArray("deviceQuery");
            DeviceQuery deviceQuery = new DeviceQueryParser().getDeviceQuery(deviceQueryJsonArray);

            int profile = params.getInt("profile");

            methodParams = new MethodParams(deviceQuery, profile);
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
            DeviceQuery deviceQuery = data.getDeviceQuery();
            int profile = data.getProfile();

            iCms.disconnectBtDevicesByQuery(deviceQuery, profile);
        }

        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        return new Status<>(null, NO_ERROR);
    }

    class MethodParams {
        private final DeviceQuery deviceQuery;
        private final int profile;

        public MethodParams(DeviceQuery deviceQuery, int profile) {
            this.deviceQuery = deviceQuery;
            this.profile = profile;
        }

        public DeviceQuery getDeviceQuery() {
            return deviceQuery;
        }

        public int getProfile() {
            return profile;
        }
    }

    class MethodResult {
    }
}
