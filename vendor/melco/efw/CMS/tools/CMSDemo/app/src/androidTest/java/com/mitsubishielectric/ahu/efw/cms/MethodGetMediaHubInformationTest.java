package com.mitsubishielectric.ahu.efw.cms;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class MethodGetMediaHubInformationTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'getMediaHubInformation','params':{},'id':40}";
        String expectedResponse = "{'result':{'vendorId':0,'productId':0,'expVendorId':0,"
                + "'expProductId':0,'groups':[{'groupNumber':0,'ports':[{'portNumber':0,"
                + "'actual':false,'expected':false,'location':'location'},{'portNumber':0,"
                + "'actual':false,'expected':false,'location':'location'}]},{'groupNumber':0,"
                + "'ports':[{'portNumber':0,'actual':false,'expected':false,"
                + "'location':'location'},{'portNumber':0,'actual':false,'expected':false,"
                + "'location':'location'}]}]},'error':{'code':0,"
                + "'message':''},'id':40}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
