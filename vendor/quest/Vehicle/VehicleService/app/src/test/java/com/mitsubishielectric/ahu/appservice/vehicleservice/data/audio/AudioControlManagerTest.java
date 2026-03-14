package com.mitsubishielectric.ahu.appservice.vehicleservice.data.audio;


import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,AudioControlManager.class})
public class AudioControlManagerTest {

    AudioControlManager AUDIO_CONTROL_MANAGER;
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    IBinder binder;
    AudioModeManager audioModeManager;

    AudioControlManager audioControlManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
       PowerMockito.mockStatic(LogUtility.class);
       when(LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID)).thenReturn(mLoggerInstance);
        audioControlManager=AudioControlManager.getInstance();
    }

    @Test
    public void testPlayConfirmationTone() throws Exception {
        audioControlManager.playConfirmationTone(0);
    }

    @Test
    public void testSetAudioBinder() throws Exception {
        audioControlManager.setAudioBinder(null);
    }
}