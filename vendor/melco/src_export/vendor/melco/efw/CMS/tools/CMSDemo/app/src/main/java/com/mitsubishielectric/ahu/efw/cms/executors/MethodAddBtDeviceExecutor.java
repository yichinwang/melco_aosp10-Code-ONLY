package com.mitsubishielectric.ahu.efw.cms.executors;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.Error;
import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.PARSING_REQUEST_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.WRAPPING_RESPONSE_ERROR;

public final class MethodAddBtDeviceExecutor extends MethodBaseExecutor
        <MethodAddBtDeviceExecutor.MethodParams,
                MethodAddBtDeviceExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            String name = params.getString("name");
            String mac = params.getString("mac");

            methodParams = new MethodParams(name, mac);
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
        MethodAddBtDeviceExecutor.MethodResult methodResult = null;

        if (data != null) {
            String name = data.getName();
            String mac = data.getMac();

            Map<String, Object> addBtDeviceResult = (Map)iCms.addBtDevice(name, mac);

            int deviceId = (int) addBtDeviceResult.get("deviceId");
            int result = (int) addBtDeviceResult.get("result");
            methodResult = new MethodAddBtDeviceExecutor.MethodResult(deviceId, result);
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
                result.put("result", data.getResult());
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final String name;
        private final String mac;

        public MethodParams(String name, String mac) {
            this.name = name;
            this.mac = mac;
        }

        public String getName() {
            return name;
        }

        public String getMac() {
            return mac;
        }
    }

    class MethodResult {
        private final int deviceId;
        private final int result;

        public MethodResult(int deviceId, int result) {
            this.deviceId = deviceId;
            this.result = result;
        }

        public int getDeviceId() {
            return deviceId;
        }

        public int getResult() {
            return result;
        }
    }
}
