/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IProfilesManager;

import com.fca.uconnect.testapp.IResultObjectParsingFunction;
import com.fca.uconnect.testapp.ResponsePrinter;
import com.fca.uconnect.testapp.FcaCallback;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.lang.reflect.Array;
import java.lang.reflect.Method;

import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;
import java.util.stream.Collectors;


public class ProfilesManagerTest extends ManagerTest {

    // represents a default type for cpa properties
    private static final Class<String> DEFAULT_KEY_TYPE = String.class;
    // stores logical keys that have type that differs from DEFAULT_KEY_TYPE
    private static final Map<String,Class<?>> sKeyTypesMap = new HashMap<>();
    static {
        // Preset
        sKeyTypesMap.put("Preset_01_to_Preset_50", JSONObject.class);
        // Balance Fade
        sKeyTypesMap.put("Balance_Fade", JSONObject.class);
    }

    private static IResultObjectParsingFunction mConvertionFoo_getConnectedProfileData = (obj_) -> {
        Map<String,String> input = (HashMap<String,String>) obj_;

        Map<String,CpaPropertyValue<?>> resMap = input.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> new CpaPropertyValue<>(
                            entry.getValue(),
                            sKeyTypesMap.getOrDefault(entry.getKey(), DEFAULT_KEY_TYPE))));

        // convert Map to JSONObject
        JSONObject res = new JSONObject();
        resMap.entrySet().forEach(entry -> {
            try {
                res.put(entry.getKey(), entry.getValue().getValue());
            } catch (JSONException e) {

            }
        });

        return res.toString();
    };

    private static String convertProfileData(IProfilesManager.FCAProfile profile) {
        JSONObject res = new JSONObject();

        try {
            res.put("ProfileID", profile.getProfileID());
            res.put("Username", profile.getUsername());
            res.put("AvatarURI", profile.getAvatarURI().toString());
        } catch (PropertyNotSupported | JSONException e) {

        }

        return res.toString();
    }

    private static IResultObjectParsingFunction mConvertionFoo_getProfile = (obj_) -> {
        return convertProfileData((IProfilesManager.FCAProfile) obj_);
    };

    private static IResultObjectParsingFunction mConvertionFoo_getProfileList = (obj_) -> {

        IProfilesManager.FCAProfile[] obj = (IProfilesManager.FCAProfile[]) obj_;
        JSONObject res = new JSONObject();
        int length = Array.getLength(obj);

        try {
            for (int i = 0; i < length; i++) {
                res.put(String.valueOf(i), convertProfileData(obj[i]));
            }
        } catch (JSONException e) {

        }

        return res.toString();
    };

    private static final class ProfilesManagerCallback extends FcaCallback
            implements IProfilesManager.FcaFailCallback, IProfilesManager.FcaProfileChangeCallback,
                    IProfilesManager.FcaSyncTypeCallback {

        @Override
        public void onUploadSyncTypeFailed() {
            printCallbackResult("ProfilesManager:FcaFailCallback:onUploadSyncTypeFailed\n");
        }

        @Override
        public void onDownloadSyncTypeFail() {
            printCallbackResult("ProfilesManager:FcaFailCallback:onDownloadSyncTypeFail\n");
        }

        @Override
        public void onSetConnectedProfileDataFailed() {
            printCallbackResult("ProfilesManager:FcaFailCallback:onSetConnectedProfileDataFailed\n");
        }

        @Override
        public void onCurrentProfileChange(IProfilesManager.FCAProfile currentProfile) {
            printCallbackResult("ProfilesManager:FcaProfileChangeCallback:onCurrentProfileChange.\n"
                    + convertProfileData(currentProfile) + "\n");
        }

        @Override
        public void onProfileListChange(IProfilesManager.FCAProfile[] updatedProfiles) {

            JSONObject res = new JSONObject();

            try {
                for (int i = 0; i < updatedProfiles.length; i++) {
                    res.put(String.valueOf(i), convertProfileData(updatedProfiles[i]));
                }
            } catch (JSONException e) {

            }

            printCallbackResult("ProfilesManager:FcaProfileChangeCallback:onProfileListChange.\n"
                    + res.toString());
        }

        @Override
        public void onProfileDataChange() {
            printCallbackResult("ProfilesManager:FcaProfileChangeCallback:onProfileDataChange");
        }

        @Override
        public void onUploadSyncTypeChange(int newSyncType) {
            printCallbackResult("ProfilesManager:FcaSyncTypeCallback:onUploadSyncTypeChange. newSyncType = " + newSyncType);
        }

        @Override
        public void onDownloadSyncTypeChange(int newSyncType) {
            printCallbackResult("ProfilesManager:FcaSyncTypeCallback:onDownloadSyncTypeChange. newSyncType = " + newSyncType);
        }
    }

    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static ProfilesManagerCallback sCallback = new ProfilesManagerCallback();
    private boolean isFcaCallbackInteractedWith = false;

    @Override
    public IResultObjectParsingFunction getParsingFunctionByMethod(Method method) {
        IResultObjectParsingFunction res = null;

        switch (method.getName()) {
            case "getConnectedProfileData":
                res = mConvertionFoo_getConnectedProfileData;
                break;
            case "getProfileList":
                res = mConvertionFoo_getProfileList;
                break;
            case "getCurrentProfile":
                res = mConvertionFoo_getProfile;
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
    protected Object[] parseArguments(Method method, JSONArray jsonArguments,
            boolean isDefArgsRequested) {
        Class<?>[] paramsTypes = method.getParameterTypes();
        ArrayList<Object> arguments = new ArrayList<>();
        int i = 0;

        isFcaCallbackInteractedWith = false;

        try {
            stopParsing:
            for (i = 0; i < method.getParameterCount(); ++i) {
                switch (paramsTypes[i].getSimpleName()) {
                    case "int":
                        if (isDefArgsRequested)
                            arguments.add(i, 0);
                        else
                            arguments.add(i, Integer.valueOf(jsonArguments.getInt(i)));
                        break;
                    case "String":
                        if (isDefArgsRequested)
                            arguments.add(i, "Dummy string");
                        else
                            arguments.add(i, jsonArguments.getString(i));
                        break;
                    case "FcaFailCallback":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
                        break;
                    case "FcaProfileChangeCallback":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
                        break;
                    case "FcaSyncTypeCallback":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
                        break;
                    case "HashMap":
                        if (isDefArgsRequested)
                            arguments.add(i, null);
                        else
                            arguments.add(i, parseMapFromJsonObj(jsonArguments.getJSONObject(i)));
                        break;
                    default:
                        mErrorMsg = "ManagerTest does not support arguments with " +
                                paramsTypes[i].getSimpleName() + " type.";
                        break stopParsing;
                }
            }
        }
        catch (NumberFormatException | JSONException e) {
            mErrorMsg = "The " + i + " parameter cannot be parsed. Expected type is " +
                    paramsTypes[i].getSimpleName() +
                    " Exception message: " + e.getMessage();
        }

        if (arguments.size() != method.getParameterCount()) {
            // some arguments have not been parsed and input is considered invalid
            return null;
        } else {
            return arguments.toArray();
        }
    }

    private HashMap<String,String> parseMapFromJsonObj(JSONObject jsonObj) throws JSONException {
        HashMap<String, String> res = new HashMap<>();
        Iterator<String> keysIterator = jsonObj.keys();

        while (keysIterator.hasNext()) {
            String key = keysIterator.next();
            res.put(key, jsonObj.getString(key));
        }

        return res;
    }

    private static class CpaPropertyValue<T> {
        private T value;
        public CpaPropertyValue(String value, Class<T> tClass) {
            if (JSONObject.class.isAssignableFrom(tClass)) {
                try {
                    this.value = tClass.cast(new JSONObject(value));
                } catch (JSONException e) {

                }
            } else if (JSONArray.class.isAssignableFrom(tClass)) {
                try {
                    this.value = tClass.cast(new JSONArray(value));
                } catch (JSONException e) {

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
}
