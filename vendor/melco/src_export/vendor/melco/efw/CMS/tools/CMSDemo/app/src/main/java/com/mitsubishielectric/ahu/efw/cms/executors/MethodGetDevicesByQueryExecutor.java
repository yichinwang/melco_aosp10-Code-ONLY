package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.PARSING_REQUEST_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.WRAPPING_RESPONSE_ERROR;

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

import java.util.List;
import java.util.Map;

public class MethodGetDevicesByQueryExecutor extends MethodBaseExecutor
        <MethodGetDevicesByQueryExecutor.MethodParams,
                MethodGetDevicesByQueryExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            JSONArray deviceQueryJsonArray = params.getJSONArray("deviceQuery");
            DeviceQuery deviceQuery = new DeviceQueryParser().getDeviceQuery(deviceQueryJsonArray);

            methodParams = new MethodParams(deviceQuery);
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
            DeviceQuery deviceQuery = data.getDeviceQuery();

            List<Map<String, Object>> deviceInformationList = iCms.getDevicesByQuery(deviceQuery);
            methodResult = new MethodResult(deviceInformationList);
        }

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        JSONArray deviceInformationListJson = new JSONArray();

        try {
            if (data != null) {

                List<Map<String, Object>> deviceInformationList = data.getDeviceInformationList();

                for (int i = 0; i < deviceInformationList.size(); i++) {
                    Map<String, Object> deviceInformation = deviceInformationList.get(i);

                    JSONObject deviceInformationJson = new JSONObject();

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

                    deviceInformationJson.put("deviceId", (int) deviceInformation.get("deviceId"));
                    deviceInformationJson.put("deviceType", (int) deviceInformation.get("deviceType"));
                    deviceInformationJson.put("deviceName", deviceInformation.get("deviceName").toString());
                    deviceInformationJson.put("currentState", deviceInformation.get("currentState").toString());
                    deviceInformationJson.put("capabilities", capabilitiesJson);
                    deviceInformationJson.put("capState", capStateJson);
                    deviceInformationJson.put("extraData", extraDataJson);
                    deviceInformationJson.put("connected", connectedJson);

                    deviceInformationListJson.put(deviceInformationJson);
                }
            }
            result.put("deviceInformationList", deviceInformationListJson);
        } catch (JSONException e) {
            error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final DeviceQuery deviceQuery;

        public MethodParams(DeviceQuery deviceQuery) {
            this.deviceQuery = deviceQuery;
        }

        public DeviceQuery getDeviceQuery() {
            return deviceQuery;
        }
    }

    class MethodResult {
        private final List<Map<String, Object>> deviceInformationList;

        public MethodResult(
                List<Map<String, Object>> deviceInformationList) {
            this.deviceInformationList = deviceInformationList;
        }

        public List<Map<String, Object>> getDeviceInformationList() {
            return deviceInformationList;
        }
    }
}
