/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

class CpaPropertyValue<T> {
    private T value;

    public CpaPropertyValue(String value, Class<T> tClass) {
        if (JSONObject.class.isAssignableFrom(tClass)) {
            try {
                this.value = tClass.cast(new JSONObject(value));
            } catch (JSONException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION,
                        Utils.getLastMethodFromThrowable(e));
            }
        } else if (JSONArray.class.isAssignableFrom(tClass)) {
            try {
                this.value = tClass.cast(new JSONArray(value));
            } catch (JSONException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION,
                        Utils.getLastMethodFromThrowable(e));
            }
        } else if (String.class.isAssignableFrom(tClass)) {
            this.value = tClass.cast(value);
        } else {
            // It is dev-stage case and we could throw it unhadled
            throw new IllegalArgumentException(
                    "Cannot instantiate CpaPropertyValue cls. The only supported types: " +
                            "String, JSONObject, JSONArray");
        }
    }

    public T getValue() {
        return value;
    }
}
