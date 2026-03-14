package com.mitsubishielectric.ahu.efw.cms;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class MethodAddBtDeviceTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'addBtDevice','params':{'name':'name','mac':'mac'},"
                + "'id':21}";
        String expectedResponse = "{'result':{'deviceId':0,'result':0},'error':{'code':0,'message':''},"
                + "'id':21}";
        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
