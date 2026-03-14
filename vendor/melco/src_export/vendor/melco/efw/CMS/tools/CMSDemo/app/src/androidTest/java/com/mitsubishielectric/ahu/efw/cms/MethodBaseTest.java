package com.mitsubishielectric.ahu.efw.cms;

import android.content.Intent;

public class MethodBaseTest {

    protected Receiver mReceiver = new Receiver(new ConnectionManagementService());

    protected Intent getRequestIntent(String requestJson) {
        Intent requestIntent = new Intent();
        requestIntent.setAction("com.mitsubishielectric.ahu.efw.lib.cms.intent.action.TEST");
        requestIntent.putExtra("data", requestJson);

        return requestIntent;
    }
}
