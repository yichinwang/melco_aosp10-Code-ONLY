/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi;


import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        DdcSampleHmiServiceConnecter.class,
        DdcSampleHmiApplication.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class DdcSampleHmiApplicationTest {

    @Mock
    private DdcSampleHmiServiceConnecter mockDdcSampleHmiServiceConnecter;

    private DdcSampleHmiApplication testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(DdcSampleHmiServiceConnecter.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        try {
            whenNew(DdcSampleHmiServiceConnecter.class).withAnyArguments().thenReturn(mockDdcSampleHmiServiceConnecter);
        } catch (Exception exception) {
            Log.e("DDCSampleApp","Caught "+exception.toString());
        }
        testClass = PowerMockito.spy(new DdcSampleHmiApplication());
    }

    @Test
    public void onCreate() {
        // call tested API
        testClass.onCreate();
        // verify test result
        verify(mockDdcSampleHmiServiceConnecter).connectToEsm();
    }
}
