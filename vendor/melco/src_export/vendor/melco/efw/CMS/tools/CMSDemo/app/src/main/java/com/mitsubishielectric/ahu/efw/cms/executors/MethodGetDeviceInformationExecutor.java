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

import java.util.List;
import java.util.Map;

public final class MethodGetDeviceInformationExecutor extends MethodBaseExecutor
        <MethodGetDeviceInformationExecutor.MethodParams,
                MethodGetDeviceInformationExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            int deviceId = params.getInt("deviceId");

            methodParams = new MethodParams(deviceId);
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
            int deviceId = data.getDeviceId();

            Map<String, Object> deviceInformation = iCms.getDeviceInformation(deviceId);
            methodResult = new MethodResult(deviceInformation);
        }

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        JSONObject deviceInfo = new JSONObject();

        try {
            if (data != null) {
                Map<String, Object> deviceInformation = data.getDeviceInformation();

                JSONArray capabilitiesJson = new JSONArray();
                List<String> capabilities = (List) deviceInformation.get("capabilities");
                capabilities.forEach(capabilitiesJson::put);

                JSONObject capStateJson = new JSONObject();
                Map<String, Integer> capState = (Map) deviceInformation.get("capState");
                for (Map.Entry<String, Integer> entry : capState.entrySet()) {
                    capStateJson.put(entry.getKey(), entry.getValue());
                }

                JSONObject extraDataJson = new JSONObject();
                Map<String, String> extraData = (Map) deviceInformation.get("extraData");
                for (Map.Entry<String, String> entry : extraData.entrySet()) {
                    extraDataJson.put(entry.getKey(), entry.getValue());
                }

                JSONArray connectedJson = new JSONArray();
                List<String> connected = (List) deviceInformation.get("connected");
                connected.forEach(connectedJson::put);

                deviceInfo.put("deviceId", (int) deviceInformation.get("deviceId"));
                deviceInfo.put("deviceType", (int) deviceInformation.get("deviceType"));
                deviceInfo.put("deviceName", deviceInformation.get("deviceName").toString());
                deviceInfo.put("currentState", deviceInformation.get("currentState").toString());
                deviceInfo.put("capabilities", capabilitiesJson);
                deviceInfo.put("capState", capStateJson);
                deviceInfo.put("extraData", extraDataJson);
                deviceInfo.put("connected", connectedJson);
            }
            result.put("deviceInfo", deviceInfo);
        } catch (JSONException e) {
            error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final int deviceId;

        public MethodParams(int deviceId) {
            this.deviceId = deviceId;
        }

        public int getDeviceId() {
            return deviceId;
        }
    }

    class MethodResult {
        private final Map<String, Object> deviceInformation;

        public MethodResult(Map<String, Object> deviceInformation) {
            this.deviceInformation = deviceInformation;
        }

        public Map<String, Object> getDeviceInformation() {
            return deviceInformation;
        }
    }
}
