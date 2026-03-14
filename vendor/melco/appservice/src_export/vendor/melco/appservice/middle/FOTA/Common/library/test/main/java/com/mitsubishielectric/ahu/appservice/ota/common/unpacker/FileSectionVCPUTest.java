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

public class FileSectionVCPUTest {

    @Test
    public void parse() {
        JSONObject object = mock(JSONObject.class);
        FileSectionVCPU instance = new FileSectionVCPU();
        try {
            when(object.getJSONArray("Package_member")).thenReturn(new JSONArray());
            when(object.getJSONArray("Security_Section")).thenReturn(new JSONArray());
            when(object.has("Security_Section")).thenReturn(true);
            instance.parse(object);
            verify(object, times(1)).getJSONArray("Package_member");
            verify(object, times(1)).getJSONArray("Security_Section");
            verify(object, times(1)).getString("Software_PN_VCPU");
        } catch (JSONException e) {
            fail("JSONException");
        }

    }
}