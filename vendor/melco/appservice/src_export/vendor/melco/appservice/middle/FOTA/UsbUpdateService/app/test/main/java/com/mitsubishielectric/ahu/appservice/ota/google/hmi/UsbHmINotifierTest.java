package com.mitsubishielectric.ahu.appservice.ota.google.hmi;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.common.hmi.HMIAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.RegularUpdateHMINotifier;

import static org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        UsbHmINotifier.class
})
public class UsbHmINotifierTest {

    private UsbHmINotifier usbHmINotifier;

    @Mock private Context mockContext;
    @Mock private HMIAdapter mockHMIAdapter;
    @Mock private Intent mockIntent;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
        usbHmINotifier = new UsbHmINotifier(mockHMIAdapter);
    }

    @Test
    public void startUpdateProgress() throws Exception {
        PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
        usbHmINotifier.startUpdateProgress();
    }

    @Test
    public void progressMessageToHMI() throws Exception {
        PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
        usbHmINotifier.progressMessageToHMI(0, 0,0);
    }

    @Test
    public void progressMessageToHMI_ProgressBiggerThenZero() throws Exception {
        PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
        usbHmINotifier.progressMessageToHMI(1, 0,0);
    }

    @Test
    public void errorMessageToHMI() throws Exception {
        PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
        usbHmINotifier.errorMessageToHMI("message", 1);
    }
}