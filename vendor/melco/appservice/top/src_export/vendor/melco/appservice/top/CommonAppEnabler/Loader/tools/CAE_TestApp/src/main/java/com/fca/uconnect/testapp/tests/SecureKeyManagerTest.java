/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.ISecureKeyManager;

import com.fca.uconnect.testapp.IResultObjectParsingFunction;

import org.json.JSONArray;
import org.json.JSONException;

import java.lang.reflect.Method;

import java.util.ArrayList;

public class SecureKeyManagerTest extends ManagerTest {
    // "null" is allowed to be passed as a value of the "jsonArguments" parameter
    // only if a value of the "isDefArgsRequested" parameter is "true".
    @Override
    protected Object[] parseArguments(Method method, JSONArray jsonArguments,
            boolean isDefArgsRequested) {
        Class<?>[] paramsTypes = method.getParameterTypes();
        ArrayList<Object> arguments = new ArrayList<>();
        int i = 0;

        stopParsing:
        for (i = 0; i < method.getParameterCount(); ++i) {
            switch (paramsTypes[i].getSimpleName()) {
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
