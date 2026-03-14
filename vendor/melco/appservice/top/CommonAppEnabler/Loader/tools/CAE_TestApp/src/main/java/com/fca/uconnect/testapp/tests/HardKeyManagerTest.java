/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IHardKeyManager;

import com.fca.uconnect.testapp.IResultObjectParsingFunction;
import com.fca.uconnect.testapp.FcaCallback;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.lang.reflect.Method;

import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

public class HardKeyManagerTest extends ManagerTest {

    private static final class HardKeyManagerCallback extends FcaCallback
            implements IHardKeyManager.FCAIHardKeyCallback,
                    IHardKeyManager.FCAIScrollKnobCallback {

        @Override
        public void onKeyPress(int keyCode) {
            printCallbackResult("IHardKeyManager:FCAIHardKeyCallback:onKeyPress: " +
                    "keyCode = " + keyCode);
        }

        @Override
        public void onKeyUp(int keyCode) {
            printCallbackResult("IHardKeyManager:FCAIHardKeyCallback:onKeyUp: " +
                    "keyCode = " + keyCode);
        }

        @Override
        public void onSteps(int keyCode, int steps) {
            printCallbackResult("IHardKeyManager:FCAIScrollKnobCallback:onSteps: " +
                    "keyCode = " + keyCode + "; steps = " + steps);
        }
    }

    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static HardKeyManagerCallback sCallback = new HardKeyManagerCallback();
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
    @Override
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
                    case "FCAIHardKeyCallback":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
                        break;
                    case "FCAIScrollKnobCallback":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
                        break;
                    default:
                        mErrorMsg = "ManagerTest does not support arguments with " +
                                paramsTypes[i].getSimpleName() + " type.";
                        break stopParsing;
                }
            }
        } catch (NumberFormatException | JSONException e) {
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
}
