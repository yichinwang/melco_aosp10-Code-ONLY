package com.mitsubishielectric.ahu.efw.cms;

import static org.junit.Assert.assertEquals;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

@RunWith(AndroidJUnit4.class)
public class MethodGetMediaHubDescriptorsTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'getMediaHubDescriptors','params':{},'id':37}";
        String expectedResponse = "{'result':{'descriptors':[{'pathEntryMatcher':'pathEntryMatcher'"
                + ",'usb':0,'location':'location','groupMode':0,'vid':0,'pid':0,'port':0},"
                + "{'pathEntryMatcher':'pathEntryMatcher','usb':0,'location':'location',"
                + "'groupMode':0,'vid':0,'pid':0,'port':0}]},'error':{'code':0,"
                + "'message':''},'id':37}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
