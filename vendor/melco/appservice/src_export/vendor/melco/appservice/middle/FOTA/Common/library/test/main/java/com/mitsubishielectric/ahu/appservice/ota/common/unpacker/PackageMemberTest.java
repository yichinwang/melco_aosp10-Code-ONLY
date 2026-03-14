package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PackageMemberTest {

    @Test
    public void parse() {
        JSONArray array = mock(JSONArray.class);
        JSONObject object = mock(JSONObject.class);
        PackageMember instance = new PackageMember();
        try {
            when(array.length()).thenReturn(1);
            when(array.getJSONObject(0)).thenReturn(object);
            instance.parse(array);
            verify(array, times(2)).length();
            verify(array, times(1)).getJSONObject(0);
            verify(object, times(1)).getString("name");
            verify(object, times(1)).getInt("size");
        } catch (JSONException e) {
            fail("JSONException");
        }
    }
}