package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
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

public final class MethodGetDevicesExecutor extends MethodBaseExecutor
        <MethodGetDevicesExecutor.MethodParams,
                MethodGetDevicesExecutor.MethodResult> {
    @Override
    protected Status<MethodGetDevicesExecutor.MethodParams> parse(@NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    public Status<MethodGetDevicesExecutor.MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodGetDevicesExecutor.MethodParams data
    ) {
        MethodGetDevicesExecutor.MethodResult methodResult;

        List<Map<String, Object>> devices = iCms.getDevices();
        methodResult = new MethodGetDevicesExecutor.MethodResult(devices);


        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodGetDevicesExecutor.MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        JSONArray devicesJson = new JSONArray();

        if (data != null) {
            try {
                for (Map<String, Object> device : data.getDevices()) {
                    JSONObject deviceJson = new JSONObject();

                    JSONArray capabilitiesJson = new JSONArray();
                    List<String> capabilities = (List) device.get("capabilities");
                    capabilities.forEach(capabilitiesJson::put);

                    JSONObject capStateJson = new JSONObject();
                    Map<String, Integer> capState = (Map) device.get("capState");
                    for (Map.Entry<String, Integer> entry : capState.entrySet()) {
                        capStateJson.put(entry.getKey(), (int) entry.getValue());
                    }

                    JSONObject extraDataJson = new JSONObject();
                    Map<String, String> extraData = (Map) device.get("extraData");
                    for (Map.Entry<String, String> entry : extraData.entrySet()) {
                        extraDataJson.put(entry.getKey(), entry.getValue());
                    }

                    JSONArray connectedJson = new JSONArray();
                    List<String> connected = (List) device.get("connected");
                    connected.forEach(connectedJson::put);

                    deviceJson.put("deviceId", (int) device.get("deviceId"));
                    deviceJson.put("deviceType", (int) device.get("deviceType"));
                    deviceJson.put("deviceName", device.get("deviceName").toString());
                    deviceJson.put("currentState", device.get("currentState").toString());
                    deviceJson.put("capabilities", capabilitiesJson);
                    deviceJson.put("capState", capStateJson);
                    deviceJson.put("extraData", extraDataJson);
                    deviceJson.put("connected", connectedJson);

                    devicesJson.put(deviceJson);
                }
                result.put("deviceInfoList", devicesJson);
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
    }

    class MethodResult {
        private final List<Map<String, Object>> devices;

        public MethodResult(List<Map<String, Object>> devices) {
            this.devices = devices;
        }

        public List<Map<String, Object>> getDevices() {
            return devices;
        }
    }
}
