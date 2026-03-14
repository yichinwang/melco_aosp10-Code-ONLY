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

public final class MethodSetUsbGroupModeExecutor extends MethodBaseExecutor
        <MethodSetUsbGroupModeExecutor.MethodParams, MethodSetUsbGroupModeExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            int groupNum = params.getInt("groupNum");
            int groupMode = params.getInt("groupMode");

            methodParams = new MethodParams(groupNum, groupMode);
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
            int groupNum = data.getGroupNum();
            int groupMode = data.getGroupMode();

            iCms.setUsbGroupMode(groupNum, groupMode);
        }

        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        return new Status<>(null, NO_ERROR);
    }

    class MethodParams {
        private final int groupNum;
        private final int groupMode;

        public MethodParams(int groupNum, int groupMode) {
            this.groupNum = groupNum;
            this.groupMode = groupMode;
        }

        public int getGroupNum() {
            return groupNum;
        }

        public int getGroupMode() {
            return groupMode;
        }
    }

    class MethodResult {
    }
}
