package com.mitsubishielectric.ahu.efw.cms;

import android.content.Intent;

import org.json.JSONObject;

public interface IMethodExecuteCommand {
    Intent execute(IConnectionManagementService iCms, JSONObject params, int id);
}
