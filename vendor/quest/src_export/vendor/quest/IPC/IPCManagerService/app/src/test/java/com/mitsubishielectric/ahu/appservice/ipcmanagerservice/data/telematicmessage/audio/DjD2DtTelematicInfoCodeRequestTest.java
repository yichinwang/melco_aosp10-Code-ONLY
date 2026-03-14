package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit test class for the DjD2DtTelematicAudioRequest.java  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({DjD2DtTelematicInfoCodeRequest.class})
public class DjD2DtTelematicInfoCodeRequestTest {

    /**
     * Variable to store mock object of DjD2DtTelematicInfoCodeRequestTest
     */

    DjD2DtTelematicInfoCodeRequest.Builder builder =  DjD2DtTelematicInfoCodeRequest.Builder.newInstance();


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        builder =  DjD2DtTelematicInfoCodeRequest.Builder.newInstance();
    }

    @Test
    public void test_Builder() {
        Whitebox.setInternalState(builder,"mAudioModeHighPri",(byte)1);
        Whitebox.setInternalState(builder,"mAudioMode",(byte)1);
        Whitebox.setInternalState(builder,"mPhonePopupSetting",(byte)2);
        builder.build();
    }

    @Test
    public void test_setPhonePopupSetting() {
        Byte phonePopupSetting = 1;
        builder.setPhonePopupSetting(phonePopupSetting);
    }

    @Test
    public void test_setAudioModeHighPriority() {
        Byte audioModeHighPri = 0;
        builder.setAudioModeHighPriority(audioModeHighPri);
    }

    @Test
    public void test_setAudioMode() {
        Byte audioMode = 1;
        builder.setAudioMode(audioMode);
    }
}

