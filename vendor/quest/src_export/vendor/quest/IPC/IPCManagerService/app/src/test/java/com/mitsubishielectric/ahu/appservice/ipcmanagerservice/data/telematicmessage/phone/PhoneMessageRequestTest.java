package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit test class for the PhoneMessageRequest.class  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneMessageRequest.class})
public class PhoneMessageRequestTest {

    /**
     * Variable to store mock object of MxPhoneTelematicRequestData
     * */
    PhoneMessageRequest.Builder builder =  PhoneMessageRequest.Builder.newInstance();

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        builder =  PhoneMessageRequest.Builder.newInstance();
    }

    @Test
    public void test_Builder() {
        Whitebox.setInternalState(builder,"mIsDataSet",true);
        builder.build();
    }

    @Test
    public void test_setCmd() {
        int cmd = 85;
        builder.setCmd(cmd);
    }

    @Test
    public void test_setBatteryLevel() {
        int level = 1;
        builder.setBatteryLevel(level);
    }

    @Test
    public void test_setConnectedPhoneId() {
        int phoneId = 123;
        builder.setConnectedPhoneId(phoneId);
    }

    @Test
    public void test_setIsFavorite() {
        int isFavorite = 1;
        builder.setIsFavorite(isFavorite);
    }

    @Test
    public void test_setNetworkId() {
        int networkId = 01;
        builder.setNetworkId(networkId);
    }

    @Test
    public void test_setPowerSignal() {
        int powerSignal = 10;
        builder.setPowerSignal(powerSignal);
    }

    @Test
    public void test_setSubCmd() {
        int cmd = 80;
        builder.setSubCmd(cmd);
    }

}
