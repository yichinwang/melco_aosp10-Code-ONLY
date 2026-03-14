package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import android.provider.ContactsContract;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.CherokeeTelematicRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.ClusterButtonTelematicRequest;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({DjD2DtTelematicPhoneRequest.class})
public class DjD2DtTelematicPhoneRequestTest {

    /**
     * Variable to store mock object of DjD2DtTelematicPhoneRequest
     */

    DjD2DtTelematicPhoneRequest.Builder builder =  DjD2DtTelematicPhoneRequest.Builder.newInstance();


    @Mock
    PhoneData phoneData;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        builder =  DjD2DtTelematicPhoneRequest.Builder.newInstance();
    }

    @Test
    public void test_Builder() {
        builder.build();
    }

    @Test
    public void test_setCmd() {
        int cmd = 8580;
        builder.setCmd(cmd);
    }

    @Test
    public void test_setSubCmd() {
        int cmd = 80;
        builder.setSubCmd(cmd);
    }


    @Test
    public void test_setInfoCode() {
        byte info = 1;
        builder.setInfoCode(info);
    }

    @Test
    public void test_setFirstMessage() {
        builder.setFirstMessage(phoneData);
    }

    @Test
    public void test_setSecondMessage() {
        builder.setSecondMessage(phoneData);
    }

    @Test
    public void test_setThirdMessage() {
        builder.setThirdMessage(phoneData);
    }

}

