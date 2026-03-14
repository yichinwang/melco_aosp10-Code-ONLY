package com.fca.appmanagertestapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.util.Log;

import com.fca.appmanagertestapp.testclasses.Launcher;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import static com.fca.appmanagertestapp.JsonUtils.printError;

public class IntentReceiver extends BroadcastReceiver {

    public static enum EClipDataType {
        NULLED,
        EMPTY,
        WITH_ITEMS,
    }

    public static enum ERequestContent {
        DEFAULT,
        EMPTY,
        NULLED,
    }

    final String tag = "AppManagerTestAppCli";

    public static String savedData;
    private static int requestId = -1;

    private static final String JSON_KEY_PARAMS = "params";
    private static final String JSON_KEY_CLIP_DATA_TYPE = "clipDataType";
    private static final String JSON_VAL_CLIP_DATA_TYPE_NULLED = "clipDataTypeNulled";
    private static final String JSON_VAL_CLIP_DATA_TYPE_EMPTY = "clipDataTypeEmpty";

    private static final String JSON_KEY_REQ_CONTENT = "requestContent";
    private static final String JSON_VAL_REQ_CONTENT_DEFAULT = "default";
    private static final String JSON_VAL_REQ_CONTENT_EMPTY = "empty";
    private static final String JSON_VAL_REQ_CONTENT_NULLED = "nulled";

    private static final String JSON_KEY_TERM_ON_RQST = "term_on_rqst";

    @Override
    public void onReceive(Context context, Intent intent) {
        String data = intent.getStringExtra("data");

        savedData = data;

        Log.i(tag, "Request data: " + data);

        MainActivity activity = (MainActivity) MainActivity.getContext();

        try {
            JSONObject requestJson = new JSONObject(data);

            requestId = requestJson.getInt("id");
            activity.setRequestId(requestId);
            if (!requestJson.has("method")) {
                printError(Errors.METHOD_NOT_SPECIFIED, "\"method\" key should be used to specify needed action. Supported values: " + getSupportedActions(), requestId);
                return;
            }
            String action = requestJson.getString("method");

            switch (action) {
                case "install":
                case "uninstall":
                    if (requestJson.has(JSON_KEY_PARAMS)) {
                        sendInstallUninstallRequest(activity, requestJson, action);
                    } else {
                        printError(Errors.NO_APPS_LISTED, "Please specify applications list to install/uninstall in \"params\" json using \"apps\" key", requestId);
                    }
                    break;
                case "app_rtn":
                    activity.sendAPP_RTN();
                    break;
                case "clear_personal_data_rtn":
                    activity.sendCLEAR_PERSONAL_DATA_RTN();
                    break;
                case "check_last_reset":
                    activity.sendCHECK_LAST_RESET();
                    break;
                case "hmi_rtn":
                    activity.sendHMI_RTN();
                    break;
                case "check_availability":
                    Launcher.sendCheckAvailability(extractStringParameter(requestJson));
                    break;
                case "shutdown_timer_request_off":
                    activity.sendSDTROFF();
                    break;
                case "get_drm":
                    activity.getDRM(extractStringParameter(requestJson));
                    break;
                case "new_drm":
                    activity.newDRM();
                    break;
                case "verify_drm":
                    activity.verifyDRM(extractStringParameter(requestJson));
                    break;
                case "register_2nd_party_sts":
                    String app = requestJson.getString(JSON_KEY_PARAMS);
                    activity.setCheckingApp(app);
                    activity.register2ndPartyStsListener();
                    break;
                case "unregister_2nd_party_sts":
                    activity.unregister2ndPartyStsListener();
                    break;
                case "enable_uninstall": {
                    JSONObject requestParamsJson = requestJson.getJSONObject(JSON_KEY_PARAMS);
                    ArrayList<String> apps = getApps(requestParamsJson);
                    for (String a : apps) {
                        boolean success = activity.enableUninstall(a);
                        if (!success)
                            printError(Errors.NO_ADMIN_RIGHTS, "Make request_admin request first!", requestId);
                    }
                    break;
                }
                case "disable_uninstall": {
                    JSONObject requestParamsJson = requestJson.getJSONObject(JSON_KEY_PARAMS);
                    ArrayList<String> apps = getApps(requestParamsJson);
                    for (String a : apps) {
                        boolean success = activity.disableUninstall(a);
                        if (!success)
                            printError(Errors.NO_ADMIN_RIGHTS, "Make request_admin request first!", requestId);
                    }
                    break;
                }
                case "register_restore": {
                    activity.registerRestoreListener();
                    break;
                }
                case "unregister_restore": {
                    activity.unregisterRestoreListener();
                    break;
                }
                case "register_mrd": {
                    activity.registerMrdListener();
                    break;
                }
                case "unregister_mrd": {
                    activity.unregisterMrdListener();
                    break;
                }
                case "request_sam": {
                    activity.sendSamStatusRequest();
                    break;
                }
                case "term_on_rqst": {
                    MainActivity.setTerminateAfterMessengerSent(
                            requestJson.getBoolean(JSON_KEY_PARAMS));
                    break;
                }
                default:
                    printError(Errors.METHOD_NOT_SUPPORTED, "Method \"" + action + "\" not supported. Supported values: " + getSupportedActions(), requestId);
                    break;
            }
        } catch (JSONException e) {
            printError(Errors.UNKNOWN, "Error: " + e.getMessage(), requestId);
            e.printStackTrace();
        }
    }

    private void sendInstallUninstallRequest(MainActivity activity, JSONObject requestJson, String action) throws JSONException {
        JSONObject requestParamsJson = requestJson.getJSONObject(JSON_KEY_PARAMS);
        String continueOnFail = getContinueOnFailParam(requestParamsJson);
        boolean useClipdata = getClipdataParam(requestParamsJson);
        EClipDataType clipDataType = getClipDataTypeParam(requestParamsJson);

        ArrayList<String> apps = getApps(requestParamsJson);

        if (action.equals("install"))
            try {
                if (useClipdata) {
                    activity.sendInstallUsingClipdata(apps, continueOnFail, clipDataType);
                } else {
                    activity.sendInstallUsingUri(apps);
                }
            } catch (Resources.NotFoundException e) {
                printError(Errors.APP_NOT_FOUND, "Application not found", requestId);
            }
        else {
            activity.sendUninstall(apps, continueOnFail, useClipdata, clipDataType);
        }
    }

    private String getContinueOnFailParam(JSONObject params) {
        if (params.has("continueOnFail")) {
            try {
                return params.getString("continueOnFail");
            } catch (JSONException e) {
                e.printStackTrace();
                printError(Errors.WRONG_PARAM_TYPE, "Something wrong with continueOnFail should", requestId);
            }}
        return "";
    }

    private boolean getClipdataParam(JSONObject params) {
        if (params.has("clipdata")) {
            try {
                return params.getBoolean("clipdata");
            } catch (JSONException e) {
                e.printStackTrace();
                printError(Errors.WRONG_PARAM_TYPE, "continueOnFail should have value true of false", requestId);
            }
        }
        return false;
    }

    private String getSupportedActions() {
        String res = "";
        res += "install, " +
                "uninstall, " +
                "app_rtn, " +
                "clear_personal_data_rtn, " +
                "check_last_reset, " +
                "hmi_rtn, " +
                "check_availability, " +
                "shutdown_timer_request_off, " +
                "get_drm, " +
                "new_drm, " +
                "verify_drm, " +
                "register_2nd_party_sts, " +
                "unregister_2nd_party_sts, " +
                "register_mrd, " +
                "unregister_mrd, " +
                "request_sam, " +
                "term_on_rqst";
        return res;
    }

    private ArrayList<String> getApps(JSONObject requestJson) throws JSONException {
        JSONArray ja = requestJson.getJSONArray("apps");
        ArrayList<String> params = new ArrayList<>();
        for (int i = 0; i < ja.length(); i++) {
            params.add(ja.getString(i));
        }

        return params;
    }

    private EClipDataType getClipDataTypeParam(JSONObject json) {
        EClipDataType type;

        try {
            switch (json.getString(JSON_KEY_CLIP_DATA_TYPE)) {
                case JSON_VAL_CLIP_DATA_TYPE_NULLED:
                    type = EClipDataType.NULLED;
                    break;
                case JSON_VAL_CLIP_DATA_TYPE_EMPTY:
                    type = EClipDataType.EMPTY;
                    break;
                default:
                    type = EClipDataType.WITH_ITEMS;
            }
        } catch (JSONException e) {
            // there is no clip data type specified, return EClipDataType.WITH_ITEMS
            type = EClipDataType.WITH_ITEMS;
        }

        return type;
    }

    private ERequestContent resolveRequestContent(JSONObject requestJson) throws JSONException {
        ERequestContent result = ERequestContent.DEFAULT;

        if (requestJson.has(JSON_KEY_REQ_CONTENT)) {
            switch (requestJson.getString(JSON_KEY_REQ_CONTENT)) {
                case JSON_VAL_REQ_CONTENT_NULLED:
                    result = ERequestContent.NULLED;
                    break;

                case JSON_VAL_REQ_CONTENT_EMPTY:
                    result = ERequestContent.EMPTY;
                    break;

                case JSON_VAL_REQ_CONTENT_DEFAULT:
                default:
                    result = ERequestContent.DEFAULT;
                    break;
            }
        }

        return result;
    }

    private String extractStringParameter(JSONObject requestJson) throws JSONException {
        switch (resolveRequestContent(requestJson)) {
            case EMPTY:
                return "";

            case NULLED:
                return null;

            case DEFAULT:
            default:
                return requestJson.getString(JSON_KEY_PARAMS);
        }
    }

}
