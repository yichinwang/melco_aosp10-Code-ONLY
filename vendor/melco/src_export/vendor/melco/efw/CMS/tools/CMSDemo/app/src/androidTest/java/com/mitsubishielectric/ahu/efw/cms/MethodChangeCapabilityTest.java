package com.mitsubishielectric.ahu.efw.cms;

import static org.junit.Assert.assertEquals;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

@RunWith(AndroidJUnit4.class)
public class MethodChangeCapabilityTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'changeCapability','params':{'deviceInfoId':0,"
                + "'setCap':'setCap','unsetCap':'unsetCap'},'id':12}";
        String expectedResponse = "{'result':{},'error':{'code':0,'message':''},'id':12}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
