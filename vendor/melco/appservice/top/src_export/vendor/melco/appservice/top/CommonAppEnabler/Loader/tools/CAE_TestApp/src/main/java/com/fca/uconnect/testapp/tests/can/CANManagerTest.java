/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests.can;

import com.fca.uconnect.testapp.tests.ManagerTest;

import org.json.JSONArray;
import org.json.JSONException;

import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * This class is created for CAN Managers, whose methods have arguments that are either
 * primitives (int, long or float) or callbacks.
 * With this class procedure of arguments parsing is simplified, because inheritors
 * only need to manage callback's processing.
 */
public abstract class CANManagerTest extends ManagerTest {

    protected boolean isFcaCallbackInteractedWith = false;

    protected  Object[] parseArguments(Method method,
            JSONArray jsonArguments, boolean isDefArgsRequested) {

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
                    case "long":
                        if (isDefArgsRequested)
                            arguments.add(i, 0);
                        else
                            arguments.add(i, Long.valueOf(jsonArguments.getString(i)));
                        break;
                    case "float":
                        if (isDefArgsRequested)
                            arguments.add(i, 0.0);
                        else
                            arguments.add(i, Float.valueOf(jsonArguments.getString(i)));
                        break;
                    default:
                        Object cb = parseCallbackArgument(paramsTypes[i].getSimpleName());
                        if (cb != null) {
                            arguments.add(i, cb);
                            isFcaCallbackInteractedWith = true;
                        } else {
                            this.mErrorMsg = "ManagerTest does not support arguments with " +
                                    paramsTypes[i].getSimpleName() + " type.";
                        }
                        break stopParsing;
                }
            }
        }
        catch (NumberFormatException | JSONException e) {
            this.mErrorMsg = "The " + i + " parameter cannot be parsed. Expected type is " +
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

    /**
     * @param cbName - name of the callback or another value
     * @return instance of the callback if cbName is equal to Manager's callback's name
     * or null if not
     * Method could be used in pair with getFcaCallback()
     */
    protected abstract Object parseCallbackArgument(String cbName);
}
