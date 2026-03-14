package com.mitsubishielectric.ahu.efw.cms;

import static org.junit.Assert.assertEquals;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

@RunWith(AndroidJUnit4.class)
public class MethodGetPairedAndConnectedBtDevicesTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'getPairedAndConnectedBtDevices','params':{},'id':7}";
        String expectedResponse = "{'result':{'btHfpDevices':[{'device':{'mac':'mac',"
                + "'name':'name'},'hfpConnected':false,'a2dpConnected':false,"
                + "'rfcommConnected':false},{'device':{'mac':'mac','name':'name'},"
                + "'hfpConnected':false,'a2dpConnected':false,'rfcommConnected':false}]},"
                + "'error':{'code':0,'message':''},'id':7}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
