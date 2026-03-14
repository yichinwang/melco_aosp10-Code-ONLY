package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.WRONG_METHOD_ERROR;

import android.content.Intent;

import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.IMethodExecuteCommand;
import com.mitsubishielectric.ahu.efw.cms.ResponseIntentProvider;

import org.json.JSONObject;

public final class MethodDefaultExecutor implements IMethodExecuteCommand {

    @Override
    public Intent execute(IConnectionManagementService iCms, JSONObject params, int id) {
        return new ResponseIntentProvider()
                .getResponseIntent(new JSONObject(), WRONG_METHOD_ERROR, id);
    }
}
