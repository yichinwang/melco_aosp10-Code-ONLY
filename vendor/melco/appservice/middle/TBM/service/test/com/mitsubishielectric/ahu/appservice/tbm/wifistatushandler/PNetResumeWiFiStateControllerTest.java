/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetResumeWiFiStateControllerTest {

    @Mock
    private IWiFiStatusHandler mWiFiStatusHandler;

    @Test
    public void testResumingFromStr() {
        PNetResumeWiFiStateController controller =
                new PNetResumeWiFiStateController(mWiFiStatusHandler);

        WiFiReqStorage.setWiFiReq(false);
        controller.onAppResume();
        Mockito.verifyZeroInteractions(mWiFiStatusHandler);

        WiFiReqStorage.setWiFiReq(true);
        controller.onAppResume();
        Mockito.verify(mWiFiStatusHandler).setWiFiOnOff(true);
    }
}
