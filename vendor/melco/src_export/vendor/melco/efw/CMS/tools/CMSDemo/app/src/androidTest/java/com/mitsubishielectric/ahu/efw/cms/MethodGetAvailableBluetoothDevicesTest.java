package com.mitsubishielectric.ahu.efw.cms;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class MethodGetAvailableBluetoothDevicesTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'getAvailableBluetoothDevices','params':{},'id':17}";
        String expectedResponse = "{'result':{'btHfpDevices':[{'device':{'mac':'mac','name':'name'},"
                + "'hfpConnected':false,'a2dpConnected':false,'rfcommConnected':false},"
                + "{'device':{'mac':'mac','name':'name'},'hfpConnected':false,"
                + "'a2dpConnected':false,'rfcommConnected':false}]},'error':{'code':0,"
                + "'message':''},'id':17}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
