package com.mitsubishielectric.ahu.efw.cms;

import static org.junit.Assert.assertEquals;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

@RunWith(AndroidJUnit4.class)
public class MethodMergeDevicesTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'mergeDevices','params':{'mac':'mac','deviceId':0},'id':22}";
        String expectedResponse = "{'result':{'isMerged':false},'error':{'code':0,'message':''},"
                + "'id':22}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
