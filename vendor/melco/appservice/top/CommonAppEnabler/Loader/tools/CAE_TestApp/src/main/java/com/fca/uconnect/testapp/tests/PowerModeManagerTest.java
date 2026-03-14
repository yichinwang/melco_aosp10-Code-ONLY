/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.managers.IPowerModeManager;
import com.fca.uconnect.testapp.FcaCallback;

import org.json.JSONArray;
import org.json.JSONException;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class PowerModeManagerTest extends ManagerTest {

    private static final String ON_STATE_CHANGE_LOG_PREFIX =
            "PowerModeManager:FCAPowerStateCallback:onStateChange(): ";

    private static final String SET_ON_STATE_CHANGE_RETURN_DELAY_METHOD =
            "setOnStateChangeReturnDelay";

    private static final Map<Integer, String> STATES_MAP = new HashMap<Integer, String>() {{
        put(IPowerModeManager.STATE_SHUTDOWN_CANCELED, "STATE_SHUTDOWN_CANCELED");
        put(IPowerModeManager.STATE_PREPARE_SHUTDOWN, "STATE_PREPARE_SHUTDOWN");
        put(IPowerModeManager.STATE_PREPARE_SUSPEND, "STATE_PREPARE_SUSPEND");
        put(IPowerModeManager.STATE_RESUME, "STATE_RESUME");
    }};

    /* Holds a delay value used to wait in onStateChange before returning (units is seconds). */
    private static long sDelay = 0;
    private static final class PowerModeManagerCallback extends FcaCallback
            implements IPowerModeManager.FCAPowerStateCallback {

        @Override
        public void onStateChange(int state) {
            printCallbackResult(ON_STATE_CHANGE_LOG_PREFIX + "state = " +
                    STATES_MAP.get(state) + " (" + state + ")");

            if (state == IPowerModeManager.STATE_PREPARE_SUSPEND
                    || state == IPowerModeManager.STATE_PREPARE_SHUTDOWN) {
                if (sDelay > 0) {
                    try {
                        printCallbackResult(ON_STATE_CHANGE_LOG_PREFIX +
                                "Sleeping for " + sDelay + "s");
                        Thread.sleep(sDelay * 1000);
                    } catch (InterruptedException ex) {
                        printCallbackResult(ON_STATE_CHANGE_LOG_PREFIX +
                                "InterruptedException was occured: " + ex.getMessage());
                    }
                }
            }
        }
    }

    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static PowerModeManagerCallback sCallback = new PowerModeManagerCallback();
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
                    case "FCAPowerStateCallback":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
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

    @Override
    public boolean invokeInternalMethodIfRequested(String name, JSONArray array) {
        boolean result = false;
        try {
            if (name.equals(SET_ON_STATE_CHANGE_RETURN_DELAY_METHOD)) {
                // get the delay value converting it to milliseconds
                sDelay = Integer.valueOf(array.getInt(0));
                result = true;

                mInfoMsg = SET_ON_STATE_CHANGE_RETURN_DELAY_METHOD +
                        "(): delay set to " + sDelay + "s";
            }
        } catch (JSONException ex) {
            mErrorMsg = "The delay parameter cannot be parsed. Exception message: "
                    + ex.getMessage();
        }
        return result;
    }

}
