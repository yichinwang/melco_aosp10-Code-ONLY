package com.mitsubishielectric.ahu.efw.cms;

import static org.junit.Assert.assertEquals;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

@RunWith(AndroidJUnit4.class)
public class MethodSwitchBtModeTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'switchBtMode','params':{'mode':0,'auto':false},'id':34}";
        String expectedResponse = "{'result':{'isStateSwitched':false},'error':{'code':0,"
                + "'message':''},'id':34}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
