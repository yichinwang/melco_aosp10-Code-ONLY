package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit test class for the MxAudioTelematicRequest.java  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({MxAudioTelematicRequest.class})
public class MxAudioTelematicRequestTest {

    /**
     * Variable to store mock object of MxAudioTelematicRequest
     */

    MxAudioTelematicRequest.Builder builder =  MxAudioTelematicRequest.Builder.newInstance();


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        builder =  MxAudioTelematicRequest.Builder.newInstance();
    }

    @Test
    public void test_Builder() {
        builder.build();
    }

    @Test
    public void test_setSubCommand() {
        int subCmd = 85;
        builder.setSubCommand(subCmd);
    }

    @Test
    public void test_setInfoCode() {
        byte  info = 1;
        builder.setInfoCode(info);
    }

    @Test
    public void test_setmFirstMessage() {
        String firstMessage = "msg";
        builder.setmFirstMessage(firstMessage);
    }

    @Test
    public void test_setmSecondMessage() {
        String secondMessage = "msg";
        builder.setmSecondMessage(secondMessage);
    }

    @Test
    public void test_setmThirdMessage() {
        String thirdMessage = "msg";
        builder.setmThirdMessage(thirdMessage);
    }

}

