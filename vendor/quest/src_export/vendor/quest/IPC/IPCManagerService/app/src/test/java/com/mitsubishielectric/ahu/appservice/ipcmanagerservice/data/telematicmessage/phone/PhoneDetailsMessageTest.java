package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the PhoneDetailsMessage.java .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneDetailsMessage.class})
public class PhoneDetailsMessageTest {

    /**
     * Variable to store mock object of DjD2DtTelematicPhoneRequest
     */
    PhoneDetailsMessage phoneDetailsMessage;

    @Mock
    PhoneStatus phoneStatus;

    int infoCode;

    String message;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        infoCode = 01;
        message ="msg";
        phoneDetailsMessage = new PhoneDetailsMessage(phoneStatus,infoCode,message);
    }

    @Test
    public void test_PhoneDetailsMessage(){
        infoCode = 01;
        message ="msg";
        phoneDetailsMessage = new PhoneDetailsMessage(phoneStatus,infoCode,message);
    }

    @Test
    public void test_getBatteryLevel(){
       int batteryLevel = phoneDetailsMessage.getBatteryLevel();
       Assert.assertNotNull(batteryLevel);
    }

    @Test
    public void test_getConnectedPhoneId(){
        int connectedPhoneId = phoneDetailsMessage.getConnectedPhoneId();
        Assert.assertNotNull(connectedPhoneId);
    }

    @Test
    public void test_getIsFavorite(){
        int isFavorite = phoneDetailsMessage.getIsFavorite();
        Assert.assertNotNull(isFavorite);
    }

    @Test
    public void test_getNetworkId(){
        int networkId = phoneDetailsMessage.getNetworkId();
        Assert.assertNotNull(networkId);
    }

    @Test
    public void test_getPowerSignal(){
        int powerSignal = phoneDetailsMessage.getPowerSignal();
        Assert.assertNotNull(powerSignal);
    }

    @Test
    public void test_getInfoCode(){
        int infoCode = phoneDetailsMessage.getInfoCode();
        Assert.assertNotNull(infoCode);
    }


    @Test
    public void test_getUtfData(){
        String utfData = phoneDetailsMessage.getUtfData();
        Assert.assertNotNull(utfData);
    }
}
