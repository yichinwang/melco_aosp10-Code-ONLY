/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.managers.IFcaSecureTimeManager;

import com.fca.uconnect.testapp.ResponsePrinter;

import org.json.JSONArray;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;


public class FcaSecureTimeManagerTest extends ManagerTest {

    // "null" is allowed to be passed as a value of the "jsonArguments" parameter
    // only if a value of the "isDefArgsRequested" parameter is "true".
    protected Object[] parseArguments(Method method, JSONArray jsonArguments,
            boolean isDefArgsRequested) {
        Class<?>[] paramsTypes = method.getParameterTypes();
        ArrayList<Object> arguments = new ArrayList<>();
        int i = 0;

        for (i = 0; i < method.getParameterCount(); ++i) {
            mErrorMsg = "ManagerTest does not support arguments with " +
                    paramsTypes[i].getSimpleName() + " type.";
        }

        if (arguments.size() != method.getParameterCount()) {
            // some arguments have not been parsed and input is considered invalid
            return null;
        } else {
            return arguments.toArray();
        }
    }
}
