/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests.nonuconnect;

import android.annotation.NonNull;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.CanConfig;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidMatchCheckResult;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;

import com.fca.uconnect.testapp.IResultObjectParsingFunction;
import com.fca.uconnect.testapp.ResponsePrinter;
import com.fca.uconnect.testapp.tests.ManagerTest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.lang.reflect.Array;
import java.lang.reflect.Method;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;
import java.util.stream.Collectors;

public class LidDataProviderServiceTest extends ManagerTest {

    private static IResultObjectParsingFunction mConvertionFoo_getLidValue = (obj_) -> {
        return convertLidValue((LidValue) obj_);
    };

    private static IResultObjectParsingFunction mConvertionFoo_getLidValueList = (obj_) -> {
        List<LidValue> lidValueList = (List<LidValue>) obj_;
        List<String> convertedLidValueList =
                lidValueList.stream().map(lidValue -> convertLidValue(lidValue))
                        .collect(Collectors.toList());
        return new JSONArray(convertedLidValueList).toString();
    };

    private static IResultObjectParsingFunction mConvertionFoo_checkLidValue = (obj_) -> {
        return convertLidMatchCheckResult((LidMatchCheckResult) obj_);
    };

    private static IResultObjectParsingFunction mConvertionFoo_checkLidValueMap = (obj_) -> {
        List<LidMatchCheckResult> lidMatchCheckResultList = (List<LidMatchCheckResult>) obj_;
        List<String> convertedLidMatchCheckResultList =
                lidMatchCheckResultList.stream()
                        .map(lidMatchCheckRes -> convertLidMatchCheckResult(lidMatchCheckRes))
                        .collect(Collectors.toList());
        return new JSONArray(convertedLidMatchCheckResultList).toString();
    };

    private static IResultObjectParsingFunction mConvertionFoo_getCanConfig = (obj_) -> {
        return convertCanConfig((CanConfig) obj_);
    };

    private static String convertLidValue(LidValue lidValue) {
        JSONObject res = new JSONObject();

        try {
            res.put("lidName", lidValue.getName());

            if (lidValue.isError()) {
                res.put("lidErrorStatus", lidValue.getError().name());
            } else {
                res.put("Type", lidValue.getType().name());

                switch (lidValue.getType()) {
                    case VAL_INT:
                        res.put("Value", lidValue.getValue().intValue());
                        break;
                    case VAL_FLOAT:
                        res.put("Value", lidValue.getValue().floatValue());
                        break;
                    case VAL_LONG:
                        res.put("Value", lidValue.getValue().longValue());
                        break;
                    default:
                        res.put("Value", "Undefined Value");
                }
            }
        } catch (JSONException e) {

        }

        return res.toString();
    }

    private static String convertLidMatchCheckResult(LidMatchCheckResult lidMatchCheckResult) {
        JSONObject res = new JSONObject();

        try {
            res.put("lidName", lidMatchCheckResult.getName());

            if (lidMatchCheckResult.isError()) {
                res.put("lidErrorStatus", lidMatchCheckResult.getError().name());
            } else {
                res.put("Result", lidMatchCheckResult.getResult());
            }
        } catch (JSONException e) {

        }

        return res.toString();
    }

    private static String convertCanConfig(@NonNull CanConfig canConfig) {
        JSONObject res = new JSONObject();

        try {
            final ECanArchi canArchi = canConfig.getCanArchiValue();
            final EVehicleLine vehLine = canConfig.getVehLineValue();

            res.put("CanArchi", canArchi == null ? "null" : canArchi.name());
            res.put("VehLine", vehLine == null ? "null" : vehLine.name());
        } catch (JSONException e) {
            ResponsePrinter.printToLogCat(
                    "Can`t convert CanConfig, Json Exception occurred: " +
                    e.getMessage(),
                    Log.WARN);
        }

        return res.toString();
    }

    @Override
    public IResultObjectParsingFunction getParsingFunctionByMethod(Method method) {
        IResultObjectParsingFunction res = null;

        switch (method.getName()) {
            case "getLidValue":
                res = mConvertionFoo_getLidValue;
                break;
            case "getLidValueList":
                res = mConvertionFoo_getLidValueList;
                break;
            case "checkLidValue":
                res = mConvertionFoo_checkLidValue;
                break;
            case "checkLidValueMap":
                res = mConvertionFoo_checkLidValueMap;
                break;
            case "getCanConfig":
                res = mConvertionFoo_getCanConfig;
                break;
            default :
                break;
        }

        return res;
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
                    case "String":
                        if (isDefArgsRequested)
                            arguments.add(i, "Dummy string");
                        else
                            arguments.add(i, jsonArguments.getString(i));
                        break;
                    case "Map":
                        if (isDefArgsRequested)
                            arguments.add(i, null);
                        else
                            arguments.add(i, parseMapFromJsonObj(jsonArguments.getJSONObject(i)));
                        break;
                    case "List":
                        if (isDefArgsRequested)
                            arguments.add(i, null);
                        else
                            arguments.add(i, parseListFromJsonArray(jsonArguments.getJSONArray(i)));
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

    private Map<String,String> parseMapFromJsonObj(JSONObject jsonObj) throws JSONException {
        Map<String, String> res = new HashMap<>();

        Iterator<String> keysIterator = jsonObj.keys();
        while (keysIterator.hasNext()) {
            String key = keysIterator.next();
            res.put(key, jsonObj.getString(key));
        }

        return res;
    }

    private List<String> parseListFromJsonArray(JSONArray jsonArr) throws JSONException {
        List<String> res = new ArrayList<>();

        for (int i = 0; i < jsonArr.length(); ++i) {
            res.add(jsonArr.getString(i));
        }

        return res;
    }
}
