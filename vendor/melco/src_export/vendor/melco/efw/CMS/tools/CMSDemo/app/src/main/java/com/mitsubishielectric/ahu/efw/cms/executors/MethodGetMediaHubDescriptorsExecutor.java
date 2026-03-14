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

public final class MethodGetMediaHubDescriptorsExecutor extends MethodBaseExecutor
        <MethodGetMediaHubDescriptorsExecutor.MethodParams,
                MethodGetMediaHubDescriptorsExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodParams data
    ) {
        List<Map<String, Object>> descriptors = iCms.getMediaHubDescriptors();
        MethodResult methodResult = new MethodResult(descriptors);

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        JSONArray descriptors = new JSONArray();

        try {
            if (data != null) {
                for (int i = 0; i < data.getDescriptors().size(); i++) {
                    Map<String, Object> descriptor = data.getDescriptors().get(i);
                    JSONObject descriptorJson = new JSONObject();
                    descriptorJson.put("pathEntryMatcher",
                            descriptor.get("pathEntryMatcher").toString());
                    descriptorJson.put("usb", (int) descriptor.get("usb"));
                    descriptorJson.put("location", descriptor.get("location").toString());
                    descriptorJson.put("groupMode", (int) descriptor.get("groupMode"));
                    descriptorJson.put("vid", (int) descriptor.get("vid"));
                    descriptorJson.put("pid", (int) descriptor.get("pid"));
                    descriptorJson.put("port", (int) descriptor.get("port"));

                    descriptors.put(i, descriptorJson);
                }
            }
            result.put("descriptors", descriptors);
        } catch (JSONException e) {
            error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
        }

        return new Status<>(result, error);
    }

    class MethodParams {
    }

    class MethodResult {
        private final List<Map<String, Object>> descriptors;

        public MethodResult(List<Map<String, Object>> descriptors) {
            this.descriptors = descriptors;
        }

        public List<Map<String, Object>> getDescriptors() {
            return descriptors;
        }
    }
}
