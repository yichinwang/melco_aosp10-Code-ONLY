package com.mitsubishielectric.ahu.efw.cms;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class MethodGetBluetoothOobInfoTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'getBluetoothOobInfo','params':{},'id':1}";
        String expectedResponse = "{'result':{'name':'name','macAddress':'macAddress','deviceClass':0},"
                + "'error':{'code':0,'message':''},'id':1}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
