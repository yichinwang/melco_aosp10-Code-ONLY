/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IUserDataManager;
import com.fca.uconnect.managers.IUserDataManager.USBPortUsage;
import com.fca.uconnect.managers.IUserDataManager.BTProfile;
import com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus;

import com.fca.uconnect.testapp.IResultObjectParsingFunction;
import com.fca.uconnect.testapp.FcaCallback;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.lang.reflect.Method;

import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

public class UserDataManagerTest extends ManagerTest {

    private static IResultObjectParsingFunction mConvertionFoo_getUSBPowerLoadStatus = (obj_) -> {
        HashMap<String,Float> input = (HashMap<String,Float>) obj_;
        JSONObject res = new JSONObject();

        try {
            for (Map.Entry<String, Float> entry : input.entrySet()) {
                res.put(entry.getKey(), entry.getValue());
            }
        } catch (JSONException e) {
        }
        return res.toString();
    };

    private static IResultObjectParsingFunction mConvertionFoo_getUSBPortUsage = (obj_) -> {
        HashMap<String,USBPortUsage> input = (HashMap<String,USBPortUsage>) obj_;
        JSONObject res = new JSONObject();

        try {
            for (Map.Entry<String, USBPortUsage> entry : input.entrySet()) {
                res.put(entry.getKey(), entry.getValue().name());
            }
        } catch (JSONException e) {
        }
        return res.toString();
    };

    private static IResultObjectParsingFunction mConvertionFoo_getConnectedDevices = (obj_) -> {
        HashMap<String,BTProfile> input = (HashMap<String,BTProfile>) obj_;
        JSONObject res = new JSONObject();

        try {
            for (Map.Entry<String, BTProfile> entry : input.entrySet()) {
                res.put(entry.getKey(), entry.getValue().name());
            }
        } catch (JSONException e) {
        }
        return res.toString();
    };

    private static IResultObjectParsingFunction mConvertionFoo_getDevicePhoneCallStatus =
            (obj_) -> {
        HashMap<String,PhoneCallStatus> input = (HashMap<String,PhoneCallStatus>) obj_;
        JSONObject res = new JSONObject();

        try {
            for (Map.Entry<String, PhoneCallStatus> entry : input.entrySet()) {
                res.put(entry.getKey(), entry.getValue().name());
            }
        } catch (JSONException e) {
        }
        return res.toString();
    };

    private static final class UserDataManagerCallback extends FcaCallback
            implements IUserDataManager.FCAIUserDataCallback {

        @Override
        public void onProjectionStatusChange(boolean isProjectionActive) {
            printCallbackResult("UserDataManager:FCAIUserDataCallback:onProjectionStatusChange: "
                    + "isProjectionActive = " + isProjectionActive);
        }

        @Override
        public void onPowerPlugLoadChange(String plugID, float loadValue) {
            printCallbackResult("UserDataManager:FCAIUserDataCallback:onPowerPlugLoadChange: "
                    + "plugID = " + plugID + "; loadValue = " + loadValue);
        }

        @Override
        public void onUSBPortUsageChange(String usbID, USBPortUsage usage) {
            printCallbackResult("UserDataManager:FCAIUserDataCallback:onUSBPortUsageChange: "
                    + "usbID = " + usbID + "; usage = " + usage.name());
        }

        @Override
        public void onBTDeviceStatusChange(String deviceID,
                BTProfile btProfile, boolean isConnected) {
            printCallbackResult("UserDataManager:FCAIUserDataCallback:onBTDeviceStatusChange: "
                    + "deviceID = " + deviceID + "; btProfile = " + btProfile.name()
                    + "; isConnected = " + isConnected);
        }

        @Override
        public void onPhoneCallStatusChange(String deviceID, PhoneCallStatus phoneCallStatus) {
            printCallbackResult("UserDataManager:FCAIUserDataCallback:onPhoneCallStatusChange: "
                    + "deviceID = " + deviceID + "; phoneCallStatus = " + phoneCallStatus.name());
        }
    }

    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static UserDataManagerCallback sCallback = new UserDataManagerCallback();
    private boolean isFcaCallbackInteractedWith = false;

    @Override
    public IResultObjectParsingFunction getParsingFunctionByMethod(Method method) {
        IResultObjectParsingFunction res = null;

        switch (method.getName()) {
            case "getUSBPowerLoadStatus":
                res = mConvertionFoo_getUSBPowerLoadStatus;
                break;
            case "getUSBPortUsage":
                res = mConvertionFoo_getUSBPortUsage;
                break;
            case "getConnectedDevices":
                res = mConvertionFoo_getConnectedDevices;
                break;
            case "getDevicePhoneCallStatus":
                res = mConvertionFoo_getDevicePhoneCallStatus;
                break;
            default :
                break;
        }

        return res;
    }

    @Override
    public FcaCallback getFcaCallback() {
        if (!isFcaCallbackInteractedWith) {
            return null;
        } else {
            return sCallback;
        }
    }

    // "null" is allowed to be passed as a value of the "jsonArguments" parameter
    // only if a value of the "isDefArgsRequested" parameter is "true".
    @Override
    protected Object[] parseArguments(Method method, JSONArray jsonArguments,
            boolean isDefArgsRequested) {
        Class<?>[] paramsTypes = method.getParameterTypes();
        ArrayList<Object> arguments = new ArrayList<>();
        int i = 0;

        isFcaCallbackInteractedWith = false;

        stopParsing:
        for (i = 0; i < method.getParameterCount(); ++i) {
            switch (paramsTypes[i].getSimpleName()) {
                case "FCAIUserDataCallback":
                    arguments.add(i, sCallback);
                    isFcaCallbackInteractedWith = true;
                    break;
                default:
                    mErrorMsg = "ManagerTest does not support arguments with " +
                            paramsTypes[i].getSimpleName() + " type.";
                    break stopParsing;
            }
        }

        if (arguments.size() != method.getParameterCount()) {
            // some arguments have not been parsed and input is considered invalid
            return null;
        } else {
            return arguments.toArray();
        }
    }
}
