package com.mitsubishielectric.ahu.efw.cms;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class MethodGetDevicesTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'getDevices','params':{},'id':18}";
        String expectedResponse = "{'result':{'deviceInfoList':[{'deviceId':0,'deviceType':0,"
                + "'deviceName':'deviceName','currentState':'currentState',"
                + "'capabilities':['capability_1','capability_2'],'capState':{'1':1,'2':2},"
                + "'extraData':{'1':'1','2':'2'},'connected':['device_1','device_2']},{'deviceId':0,"
                + "'deviceType':0,'deviceName':'deviceName','currentState':'currentState',"
                + "'capabilities':['capability_1','capability_2'],'capState':{'1':1,'2':2},"
                + "'extraData':{'1':'1','2':'2'},'connected':['device_1','device_2']}]},"
                + "'error':{'code':0,'message':''},'id':18}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
