package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.DjD2DtTelematicPhoneRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhonePopupSettingMessage;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the DjD2DtTelematicAudioRequest.java  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({DjD2DtTelematicAudioRequest.class})
public class DjD2DtTelematicAudioRequestTest {

    /**
     * Variable to store mock object of DjD2DtTelematicPhoneRequest
     */

    DjD2DtTelematicAudioRequest.Builder builder =  DjD2DtTelematicAudioRequest.Builder.newInstance();

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        builder =  DjD2DtTelematicAudioRequest.Builder.newInstance();
    }

    @Test
    public void test_Builder() {
        builder.build();
    }

    @Test
    public void test_setFirstMessage() {
        String firstMessage = "msg";
        builder.setFirstMessage(firstMessage);
    }

    @Test
    public void test_setSecondMessage() {
        String secondMessage = "msg";
        builder.setSecondMessage(secondMessage);
    }

    @Test
    public void test_setThirdMessage() {
        String thirdMessage = "msg";
        builder.setThirdMessage(thirdMessage);
    }
}
