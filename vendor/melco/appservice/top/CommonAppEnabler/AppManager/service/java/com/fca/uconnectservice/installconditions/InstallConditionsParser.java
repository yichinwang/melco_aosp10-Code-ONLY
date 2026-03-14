/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.installconditions;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Retrieves attributes (conditions) for the specified CAN architecture from the meta-data.
 * These attributes represent LIDs and their acceptable values that will be
 * considered during the InstallConditions check.
 */
class InstallConditionsParser {
    private static final String INVERSION_PREFIX = "!";

    // it is used to detect cases when regular and inverted syntaxes are mixed up.
    private static ThreadLocal<Boolean> sFirstFoundValInversionStatus = new ThreadLocal<>();
    // it is used to detect cases when defined acceptable values have different data types.
    private static ThreadLocal<Condition.EType> sFirstFoundValType = new ThreadLocal<>();

    /**
     * Retrieves the set of CAN architectures that are defined in the meta-data.
     * @return null can be returned if an error has occured while parsing json data
     */
    @Nullable
    static Set<String> getDefinedCanArchiKeys(@NonNull String json) {
        Set<String> res = new HashSet<>();

        try {
            JSONObject jsonObj = new JSONObject(json);
            JSONArray canArchiNames = jsonObj.names() != null ? jsonObj.names() : new JSONArray();

            for (int i = 0; i < canArchiNames.length(); ++i) {
                res.add(canArchiNames.getString(i));
            }
        } catch (JSONException e) {
            MLog.i(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_EXCEPTION_JSON, Objects.toString(e.getMessage()));
            res = null;
        }

        return res;
    }

    /**
     * Retrieves install conditions from the meta-data considering the current CAN architecture.
     * @return null can be returned if (conditions cannot be checked - do NOT install app):
     *             1) an error has occurred while parsing json data;
     *             2) CAN architecture mapping does not exist (invalid canArchi parameter passed)
     *             3) no attributes defined for the current CAN architecture;
     *             4) some syntax error occurred (invalid type of val, mixing inverted and regular).
     */
    @Nullable
    static Set<Condition> parseMetaData(@NonNull String json, @NonNull String canArchi) {
        Set<Condition> res = null;

        try {
            JSONObject jsonObj = new JSONObject(json);
            JSONArray attributes = jsonObj.getJSONArray(canArchi);

            // if there are no attributes for the defined current CAN architecture,
            // then consider that InstallConditions check has failed.
            if (attributes.length() > 0) {
                res = parseConditionAttributes(attributes);
            } else {
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_IC_ZERO_LENGTH_ATTRIBUTES);
            }
        } catch (JSONException e) {
            MLog.i(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_EXCEPTION_JSON, Objects.toString(e.getMessage()));
        }

        return res;
    }

    /** throws JSONException if an object cannot be created (due to parsing or logical error) */
    @NonNull
    private static Set<Condition> parseConditionAttributes(@NonNull JSONArray attributes)
            throws JSONException {
        Set<Condition> res = new HashSet<>();

        for (int i = 0; i < attributes.length(); ++i) {
            JSONObject condition = attributes.getJSONObject(i);

            // according to the syntax, there can be only single condition in the JSONObject
            if (condition.length() != 1) {
                throw new JSONException(
                    "Invalid syntax is used: only single condition in the JSONObject is allowed");
            } else {
                String conditionName = condition.names().getString(0);
                Object conditionValues = condition.get(conditionName);
                res.add(composeConditionObject(conditionName, conditionValues));
            }
        }

        return res;
    }

    /** throws JSONException if an object cannot be created (due to parsing or logical error) */
    @NonNull
    private static Condition composeConditionObject(@NonNull String name, @NonNull Object values)
            throws JSONException {
        Condition.Builder conditionBuilder = Condition.newBuilder();

        sFirstFoundValInversionStatus.set(null);
        sFirstFoundValType.set(null);

        // acceptable values can be represented as a single numeric or string value or an array.
        if (values instanceof JSONArray) {
            JSONArray valuesArr = (JSONArray) values;
            if (valuesArr.length() == 0) {
                throw new JSONException(
                    "Invalid syntax is used: acceptable values can be represented as a non-empty JSONArray");
            }

            for (int i = 0; i < valuesArr.length(); ++i) {
                addAcceptableValueToCondition(conditionBuilder, valuesArr.getString(i));
            }
        } else if (values instanceof String || values instanceof Number) {
            addAcceptableValueToCondition(conditionBuilder, values.toString());
        } else {
            throw new JSONException(
                "Invalid syntax is used: acceptable values can be represented as a single value or an JSONArray");
        }

        Condition res = conditionBuilder.setName(name).build();

        if (res.isInverted() && AppManagerConstants.TBM_PRESENT.equals(res.getName())) {
            throw new JSONException(
                "The \"inverted\" syntax is not supported for TBM_PRESENT condition");
        } else {
            return res;
        }
    }

    /** throws JSONException if an object cannot be created (due to parsing or logical error) */
    private static void addAcceptableValueToCondition(
            @NonNull Condition.Builder conditionBuilder,
            @NonNull String value) throws JSONException {
        value = value.trim();

        // process special syntax - inverted values
        boolean isInvertedVal = false;
        if (value.startsWith(INVERSION_PREFIX)) {
            isInvertedVal = true;
            value = value.substring(1);
        }

        // ensure that regular and inverted syntaxes are not mixed
        if (sFirstFoundValInversionStatus.get() == null) {
            if (isInvertedVal) {
                conditionBuilder.setInverted(true);
            }
            sFirstFoundValInversionStatus.set(Boolean.valueOf(isInvertedVal));
        } else if (sFirstFoundValInversionStatus.get().booleanValue() != isInvertedVal) {
            throw new JSONException("Invalid syntax is used: regular and inverted syntaxes cannot be mixed");
        } else {
            // default. No need to consider.
        }

        // determine type of the condition (only numbers are allowed)
        Long valLong = parseLong(value);
        Float valFloat = parseFloat(value);
        Condition.EType valType;

        if (valLong != null) {
            conditionBuilder.addAcceptableValue(valLong);
            valType = Condition.EType.LONG;
        } else if (valFloat != null) {
            conditionBuilder.addAcceptableValue(valFloat);
            valType = Condition.EType.FLOAT;
        } else {
            throw new JSONException("Invalid syntax is used: the defined acceptable value is not a number");
        }

        // ensure that all acceptable values of the condition have the same data type
        if (sFirstFoundValType.get() == null) {
            conditionBuilder.setType(valType);
            sFirstFoundValType.set(valType);
        } else if (sFirstFoundValType.get() != valType) {
            throw new JSONException("Invalid syntax is used: defined acceptable values have different data types");
        } else {
            // default. No need to consider.
        }
    }

    /** returns null if the input string cannot be parsed to float */
    @Nullable
    private static Float parseFloat(@NonNull String str) {
        try {
            return Float.valueOf(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** returns null if the input string cannot be parsed to long */
    @Nullable
    private static Long parseLong(@NonNull String str) {
        try {
            return Long.valueOf(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
