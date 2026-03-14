/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IPersistFileManager;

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
import java.io.File;


public class PersistFileManagerTest extends ManagerTest {

    private static final String FILES_SEPARATOR_SPECIAL_SYMBOLS = "&%";

    private static IResultObjectParsingFunction mConvertionFoo_getPersistFilesList = (obj_) -> {
        String[] input = (String[]) obj_;
        JSONArray res = new JSONArray();

        for (String str : input) {
            res.put(str);
        }

        return res.toString();
    };

    @Override
    public IResultObjectParsingFunction getParsingFunctionByMethod(Method method) {
        IResultObjectParsingFunction res = null;

        switch (method.getName()) {
            case "getPersistFilesList":
                res = mConvertionFoo_getPersistFilesList;
                break;
            default :
                break;
        }

        return res;
    }

    @Override
    public FcaCallback getFcaCallback() {
        return null;
    }

    // "null" is allowed to be passed as a value of the "jsonArguments" parameter
    // only if a value of the "isDefArgsRequested" parameter is "true".
    protected Object[] parseArguments(Method method, JSONArray jsonArguments,
            boolean isDefArgsRequested) {
        Class<?>[] paramsTypes = method.getParameterTypes();
        ArrayList<Object> arguments = new ArrayList<>();
        int i = 0;

        try {
            stopParsing:
            for (i = 0; i < method.getParameterCount(); ++i) {
                switch (paramsTypes[i].getSimpleName()) {
                    case "String[]":
                        if (isDefArgsRequested)
                            arguments.add(i, new String[0]);
                        else
                            arguments.add(i, parseStrArrayFromJsonArray(
                                    jsonArguments.getJSONArray(i)));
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

    private String[] parseStrArrayFromJsonArray(JSONArray jsonArray) throws JSONException {
        final int itemsCount = jsonArray.length();
        ArrayList<String> res = new ArrayList();

        for (int i = 0; i < itemsCount; ++i) {
            String path = jsonArray.getString(i);
            /**
             * Cconvert special symbols to system's files separator.
             * Special symbol is passes instead of system's files separator
             * because data that is passed over "adb shell" is getting
             * escaped (system's files separators especially) that causes
             * inability of parsing JSON request.
             */
             path = path.replace(FILES_SEPARATOR_SPECIAL_SYMBOLS, File.separator);

            res.add(path);
        }

        return res.toArray(new String[itemsCount]);
    }
}
