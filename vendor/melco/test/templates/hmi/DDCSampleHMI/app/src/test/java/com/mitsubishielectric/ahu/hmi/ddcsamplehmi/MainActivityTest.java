/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ActivityLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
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
import org.powermock.reflect.Whitebox;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        ActivityLog.class,
        LogdogCyclic.class,
        MainActivity.class,

})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic",
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class MainActivityTest {

    private static final String ACTIVITY_LOG="mActivityLog";

    @Mock
    private ActivityLog mockActivityLog;

    @Mock
    private Bundle mockBundle;

    @Mock
    private Fragment mockFragment;

    @Mock
    private FragmentManager mockFragmentManager;

    @Mock
    private FragmentTransaction mockFragmentTransaction;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    private MainActivity testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        try {
            whenNew(ActivityLog.class).withAnyArguments().thenReturn(mockActivityLog);
        } catch (Exception exception) {
            Log.e("DDCSampleApp","Caught "+exception.toString());
        }
        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);
        testClass = PowerMockito.spy(new MainActivity());
    }

    @Test
    public void onCreate1() {
        // firstHmiFragment == null
        doReturn(mockFragmentTransaction).when(mockFragmentManager).beginTransaction();
        doReturn(mockFragmentManager).when(testClass).getFragmentManager();
        // call tested API
        testClass.onCreate(mockBundle);
        // verify test result
        verify(testClass).setContentView(anyInt());
        verify(mockFragmentTransaction,times(2)).commit();
    }

    @Test
    public void onCreate2() {
        // firstHmiFragment == null
        doReturn(null).when(mockFragmentManager).findFragmentById(R.id.main_frame);
        doReturn(mockFragmentTransaction).when(mockFragmentManager).beginTransaction();
        doReturn(mockFragmentManager).when(testClass).getFragmentManager();
        // call tested API
        testClass.onCreate(mockBundle);
        // verify test result
        verify(testClass).setContentView(anyInt());
        verify(mockFragmentTransaction,times(2)).commit();
    }

    @Test
    public void addFragmentToActivity() throws Exception {
        doReturn(mockFragmentTransaction).when(mockFragmentManager).beginTransaction();
        // call tested API
        Whitebox.invokeMethod(testClass, "addFragmentToActivity", mockFragmentManager, mockFragment, 0);
        // verify test result
        verify(mockFragmentTransaction).commit();
    }

    @Test
    public void onResume() {
        Whitebox.setInternalState(testClass, ACTIVITY_LOG, mockActivityLog);
        // call tested API
        testClass.onResume();
        // verify test result
        ActivityLog mActivityLog = Whitebox.getInternalState(testClass, ACTIVITY_LOG);
        verify(mActivityLog).logOnResume();
    }

    @Test
    public void onPause() {
        Whitebox.setInternalState(testClass, ACTIVITY_LOG, mockActivityLog);
        // call tested API
        testClass.onPause();
        // verify test result
        ActivityLog mActivityLog = Whitebox.getInternalState(testClass, ACTIVITY_LOG);
        verify(mActivityLog).logOnPause();
    }
}