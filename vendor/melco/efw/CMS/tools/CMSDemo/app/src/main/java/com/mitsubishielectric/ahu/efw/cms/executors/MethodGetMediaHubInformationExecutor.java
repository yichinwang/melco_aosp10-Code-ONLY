package com.mitsubishielectric.ahu.efw.cms.executors;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.Error;
import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.WRAPPING_RESPONSE_ERROR;

public final class MethodGetMediaHubInformationExecutor extends MethodBaseExecutor
        <MethodGetMediaHubInformationExecutor.MethodParams,
                MethodGetMediaHubInformationExecutor.MethodResult> {
    @Override
    protected Status<MethodGetMediaHubInformationExecutor.MethodParams> parse(@NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    public Status<MethodGetMediaHubInformationExecutor.MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodGetMediaHubInformationExecutor.MethodParams data
    ) {
        MethodGetMediaHubInformationExecutor.MethodResult methodResult = null;


        Map<String, Object> info = iCms.getMediaHubInformation();
        methodResult = new MethodGetMediaHubInformationExecutor.MethodResult(info);


        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodGetMediaHubInformationExecutor.MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        if (data != null) {
            try {
                Map<String, Object> mediaHubInfo = data.getMediaHubInformation();
                List<Map<String, Object>> groups = (List)mediaHubInfo.get("groups");
                JSONArray groupsJson = new JSONArray();
                for (Map<String, Object> group : groups) {
                    JSONObject groupJson = new JSONObject();

                    List<Map<String, Object>> ports = (List) group.get("ports");
                    JSONArray portsJson = new JSONArray();
                    for (Map<String, Object> port : ports) {
                        JSONObject portJson = new JSONObject();
                        portJson.put("portNumber", (int) port.get("portNumber"));
                        portJson.put("actual", port.get("actual"));
                        portJson.put("expected", port.get("expected"));
                        portJson.put("location", port.get("location"));

                        portsJson.put(portJson);
                    }
                    groupJson.put("groupNumber", (int) group.get("groupNumber"));
                    groupJson.put("ports", portsJson);

                    groupsJson.put(groupJson);
                }
                result.put("vendorId", (int) mediaHubInfo.get("vendorId"));
                result.put("productId", (int) mediaHubInfo.get("productId"));
                result.put("expVendorId", (int) mediaHubInfo.get("expVendorId"));
                result.put("expProductId", (int) mediaHubInfo.get("expProductId"));
                result.put("error", mediaHubInfo.get("error"));
                result.put("groups", groupsJson);
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
    }

    class MethodResult {
        private final Map<String, Object> mediaHubInformation;

        public MethodResult(Map<String, Object> devices) {
            this.mediaHubInformation = devices;
        }

        public Map<String, Object> getMediaHubInformation() { return mediaHubInformation; }
    }
}
