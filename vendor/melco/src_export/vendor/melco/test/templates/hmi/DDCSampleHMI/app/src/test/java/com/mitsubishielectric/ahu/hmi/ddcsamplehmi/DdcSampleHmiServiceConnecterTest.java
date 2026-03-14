/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi;

import android.content.Context;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.lib.efwutils.ServiceConnecter;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        DdControlServiceManager.class,
        ExtSrvManager.class,
        LogdogSerialExt.class,
        LogdogCyclic.class,
        DdcSampleHmiServiceConnecter.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic",
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class DdcSampleHmiServiceConnecterTest {

    @Mock
    private Context mockContext;

    @Mock
    private DdControlServiceManager mockDdControlServiceManager;

    @Mock
    private IBinder mockIBinder;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    private DdcSampleHmiServiceConnecter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(DdControlServiceManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.suppress(everythingDeclaredIn(ServiceConnecter.class));

        when(DdControlServiceManager.getInstance()).thenReturn(mockDdControlServiceManager);
        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);

        testClass = PowerMockito.spy(new DdcSampleHmiServiceConnecter(mockContext));
    }

    @Test
    public void onEsmConnected(){
        // call tested API
        testClass.onEsmConnected();
        // verify test result
        try {
            verifyPrivate(testClass).invoke("connectToExtendedFw", Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
        } catch (Exception exception) {
            Log.e("DDCSampleApp","Caught "+exception.toString());
        }
    }

    @Test
    public void onExtendedFwConnected1(){
        // serviceName == Const.DRIVER_DISTRACTION_CONTROL_SERVICE
        // call tested API
        testClass.onExtendedFwConnected(Const.DRIVER_DISTRACTION_CONTROL_SERVICE, mockIBinder);
        // verify test result
        verifyStatic(DdControlServiceManager.class);
        DdControlServiceManager.setBinder(mockIBinder);
    }

    @Test
    public void onExtendedFwConnected2() {
        // serviceName != Const.DRIVER_DISTRACTION_CONTROL_SERVICE
        // call tested API
        testClass.onExtendedFwConnected("Test", mockIBinder);
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), anyString());
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.w(anyInt(), anyString(), anyString());
    }
}