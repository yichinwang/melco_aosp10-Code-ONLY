package com.mitsubishielectric.ahu.efw.cms;

import static org.junit.Assert.assertEquals;

import android.content.Intent;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Objects;

@RunWith(AndroidJUnit4.class)
public class MethodGetUsbConnectedDevicesTest extends MethodBaseTest {

    @Test
    public void testValidJsonParameters() {
        String request = "{'method':'getUsbConnectedDevices','params':{},'id':14}";
        String expectedResponse = "{'result':{'usbConnectedDevices':[{'name':'name','vendorId':0,"
                + "'productId':0,'class':0,'subClass':0,'protocol':0,"
                + "'manufacturerName':'manufacturerName','productName':'productName',"
                + "'version':'version','serialNumber':'serialNumber'},{'name':'name','vendorId':0,"
                + "'productId':0,'class':0,'subClass':0,'protocol':0,"
                + "'manufacturerName':'manufacturerName','productName':'productName',"
                + "'version':'version','serialNumber':'serialNumber'}]},'error':{'code':0,"
                + "'message':''},'id':14}";

        Intent responseIntent = mReceiver.handleRequest(getRequestIntent(request));

        String response = Objects.requireNonNull(responseIntent
                .getStringExtra("responseJson"))
                .replaceAll("\"", "'");

        assertEquals(expectedResponse, response);
    }
}
