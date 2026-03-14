/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(MLog.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class CpaPropertyValueTest {

    // create json String for casting to the JSONObject
    private static final String JSON_OBJECT = "{\"someTestKey\":\"someTestValue\"}";

    // create json String for casting to the JSONArray
    private static final String JSON_ARRAY = "[{\"someTestKey\":\"someTestValue\"},"
            + "{\"someTestKey2\":\"someTestValue2\"}]";

    // create json String for casting to the String
    private static final String VALUE_STRING = "someTestString";

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_29591_UT_001_cpaPropertyValueTest_jsonObjectStringCastingToJSONObject() {
        CpaPropertyValue<JSONObject> cpaPropertyValue = new CpaPropertyValue<>(JSON_OBJECT,
                JSONObject.class);
        assertEquals(JSON_OBJECT, cpaPropertyValue.getValue().toString());
    }

    @Test
    public void REF_29591_UT_002_cpaPropertyValueTest_jsonArrayStringCastingToJSONObject() {
        CpaPropertyValue<JSONObject> cpaPropertyValue = new CpaPropertyValue<>(JSON_ARRAY,
                JSONObject.class);
        assertNull(cpaPropertyValue.getValue());
    }

    @Test
    public void REF_29591_UT_003_cpaPropertyValueTest_stringCastingToJSONObject() {
        CpaPropertyValue<JSONObject> cpaPropertyValue = new CpaPropertyValue<>(VALUE_STRING,
                JSONObject.class);
        assertNull(cpaPropertyValue.getValue());
    }

    @Test
    public void REF_29591_UT_004_cpaPropertyValueTest_jsonObjectStringCastingToJSONArray() {
        CpaPropertyValue<JSONArray> cpaPropertyValue = new CpaPropertyValue<>(JSON_OBJECT,
                JSONArray.class);
        assertNull(cpaPropertyValue.getValue());
    }

    @Test
    public void REF_29591_UT_005_cpaPropertyValueTest_jsonArrayStringCastingToJSONArray() {
        CpaPropertyValue<JSONArray> cpaPropertyValue = new CpaPropertyValue<>(JSON_ARRAY,
                JSONArray.class);
        assertEquals(JSON_ARRAY, cpaPropertyValue.getValue().toString());
    }

    @Test
    public void REF_29591_UT_006_cpaPropertyValueTest_stringCastingToJSONArray() {
        CpaPropertyValue<JSONArray> cpaPropertyValue = new CpaPropertyValue<>(VALUE_STRING,
                JSONArray.class);
        assertNull(cpaPropertyValue.getValue());
    }

    @Test
    public void REF_29591_UT_007_cpaPropertyValueTest_jsonObjectStringCastingToString() {
        CpaPropertyValue<String> cpaPropertyValue = new CpaPropertyValue<>(JSON_OBJECT,
                String.class);
        assertEquals(JSON_OBJECT, cpaPropertyValue.getValue());
    }

    @Test
    public void REF_29591_UT_008_cpaPropertyValueTest_jsonArrayStringCastingToString() {
        CpaPropertyValue<String> cpaPropertyValue = new CpaPropertyValue<>(JSON_ARRAY,
                String.class);
        assertEquals(JSON_ARRAY, cpaPropertyValue.getValue().toString());
    }

    @Test
    public void REF_29591_UT_009_cpaPropertyValueTest_stringCastingToString() {
        CpaPropertyValue<String> cpaPropertyValue = new CpaPropertyValue<>(VALUE_STRING,
                String.class);
        assertEquals(VALUE_STRING, cpaPropertyValue.getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void REF_29591_UT_010_cpaPropertyValueTest_jsonObjectStringCastingToInteger() {
        CpaPropertyValue<Integer> cpaPropertyValue = new CpaPropertyValue<>(JSON_OBJECT,
                Integer.class);
        assertNull(cpaPropertyValue.getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void REF_29591_UT_011_cpaPropertyValueTest_jsonArrayStringCastingToInteger() {
        CpaPropertyValue<Integer> cpaPropertyValue = new CpaPropertyValue<>(JSON_ARRAY,
                Integer.class);
        assertNull(cpaPropertyValue.getValue().toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void REF_29591_UT_012_cpaPropertyValueTest_stringCastingToInteger() {
        CpaPropertyValue<Integer> cpaPropertyValue = new CpaPropertyValue<>(VALUE_STRING,
                Integer.class);
        assertNull(cpaPropertyValue.getValue());
    }
}
