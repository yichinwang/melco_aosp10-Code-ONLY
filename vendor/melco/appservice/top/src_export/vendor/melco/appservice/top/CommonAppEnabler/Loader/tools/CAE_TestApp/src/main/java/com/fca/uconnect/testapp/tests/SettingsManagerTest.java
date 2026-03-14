/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.managers.ISettingsManager;

import com.fca.uconnect.testapp.ResponsePrinter;
import com.fca.uconnect.testapp.FcaCallback;

import org.json.JSONArray;
import org.json.JSONException;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;


public class SettingsManagerTest extends ManagerTest {

    private static final class SettingsManagerCallback extends FcaCallback
            implements ISettingsManager.FcaISettingsManagerCallback {

    }

    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static SettingsManagerCallback sCallback = new SettingsManagerCallback();
    private boolean isFcaCallbackInteractedWith = false;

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

        stopParsing:
        for (i = 0; i < method.getParameterCount(); ++i) {
            switch (paramsTypes[i].getSimpleName()) {
                case "FcaISettingsManagerCallback":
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
