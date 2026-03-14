package com.mitsubishielectric.ahu.efw.cms;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

@RunWith(AndroidJUnit4.class)
public class JsonTest extends MethodBaseTest {

    @Test
    public void testCheckRequestJsonNull() {
        String expectedResponse = "{'result':{},'error':{'code':5,"
                + "'message':'Request JSON is null.'},'id':0}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(null));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }

    @Test
    public void testCheckRequestJsonEmpty() {
        String expectedResponse = "{'result':{},'error':{'code':6,"
                + "'message':'Request JSON is empty.'},'id':0}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(""));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }

    @Test
    public void testCheckRequestJsonInvalid() {
        String request = "{'method''changeCapability','params':{'deviceInfoId':0,"
                + "'setCap':'setCap','unsetCap':'unsetCap'},'id':12}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String responseJson = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        try {
            JSONObject response = new JSONObject(responseJson);
            JSONObject error = response.getJSONObject("error");

            int code = error.getInt("code");
            String message = error.getString("message");

            assertEquals(6, code);
            assertTrue(message.startsWith("An error while parsing the request JSON."));
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testCheckMethodInvalid() {
        String request = "{'method':'method','params':{},'id':0}";
        String expectedResponse = "{'result':{},'error':{'code':3,'message':'An error due to wrong "
                + "method in request JSON.'},'id':0}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
