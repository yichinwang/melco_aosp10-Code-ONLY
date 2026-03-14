/**
 * @file        RestoreStatusListenerTest.java
 * Class used to test RestoreStatusListener.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import com.fca.uconnectservice.IRestoreStatusCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Class used to test RestoreStatusListener.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, IRestoreStatusCallback.class,
        IRestoreStatusCallback.Stub.class})
public class RestoreStatusListenerTest {

    /**
     * Variable to store the instance of AppRestoreManager.
     */
    @Mock
    private AppRestoreManager.IRestoreCallback mCallback;

    /**
     * Variable to store the instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the instance of RestoreStatusListener.
     */
    private RestoreStatusListener mRestoreStatusListener;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(IRestoreStatusCallback.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(IRestoreStatusCallback.Stub.class);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(IRestoreStatusCallback.class));
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(IRestoreStatusCallback.Stub.class));
        AlexaAdapterLog logUtility = mock(AlexaAdapterLog.class);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                logUtility);
        mRestoreStatusListener = new RestoreStatusListener(mCallback);
        Whitebox.setInternalState(mRestoreStatusListener, "mLogUtility",
                logUtility);
    }

    /**
     * Method to test restore complete.
     */
    @Test
    public void test_restoreComplete() throws PackageManager.NameNotFoundException {
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        PackageInfo packageInfo = mock(PackageInfo.class);
        when(packageManager.getPackageInfo(AlexaAdapterManager.TEST_APP_PACKAGE_NAME, 0))
                .thenReturn(packageInfo);
        mRestoreStatusListener.restoreComplete(true);
        verify(mCallback).onAppManagerRestoreComplete(true);
    }

    /**
     * Method to test restore complete false.
     */
    @Test
    public void test_restoreComplete_false() {
        mRestoreStatusListener.restoreComplete(false);
        verify(mCallback).onAppManagerRestoreComplete(false);
    }

    /**
     * Method to test restore complete status false.
     */
    @Test
    public void test_restoreComplete_statusFalse() {
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        mRestoreStatusListener.restoreComplete(false);
        verify(mCallback).onAppManagerRestoreComplete(false);
    }
}