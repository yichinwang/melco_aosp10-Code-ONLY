/**
 * @file        AlexaBroadcastReceiverTest.java
 * Class used to handle AlexaBroadcasts.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.alexaadapterservice;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;

import org.junit.After;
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

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Class used to handle AlexaBroadcasts.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, AlexaAdapterServiceManager.class
,PendingIntent.class})
public class AlexaBroadcastReceiverTest {

    /**
     * class used to handle AlexaAdapterServiceManager.
     */
    @Mock
    private AlexaAdapterServiceManager mAlexaServiceManager;

    /**
     * class used to handle AlexaBroadcastReceiver.
     */
    private AlexaBroadcastReceiver mAlexaBroadcastReceiver;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(PendingIntent.class);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterLog log = mock(AlexaAdapterLog.class);
        when(AlexaAdapterLog.getLogInstance())
                .thenReturn(log);
        Whitebox.setInternalState(AlexaAdapterLog.class,
                "sAlexaLogUtils", log);
        mAlexaBroadcastReceiver = new AlexaBroadcastReceiver();
        MockitoAnnotations.openMocks(this);
        Whitebox.setInternalState(mAlexaBroadcastReceiver, "mAlexaServiceManager",
                mAlexaServiceManager);
    }


    /**
     * Method to test testOnReceive_intentNull.
     */
    @Test
    public void test_onReceive_intentNull() {
        Context context = mock(Context.class);
        mAlexaBroadcastReceiver.onReceive(context, null);
        verify(mAlexaServiceManager, never()).onPrimaryPhoneChanged(anyString());
    }

    /**
     * Method to test onReceive_intentActionNull.
     */
    @Test
    public void test_onReceive_intentActionNull() {
        Context context = mock(Context.class);
        Intent intent = mock(Intent.class);
        String deviceId = "deviceId";
        when(intent.getStringExtra("KEY_DEVICE_ID"))
                .thenReturn(deviceId);
        mAlexaBroadcastReceiver.onReceive(context, intent);
        verify(mAlexaServiceManager, never()).onPrimaryPhoneChanged(anyString());
    }

    /**
     * Method to test onReceive_intentDeviceIdNull.
     */
    @Test
    public void test_onReceive_intentDeviceIdNull() {
        Context context = mock(Context.class);
        Intent intent = mock(Intent.class);
        when(intent.getAction())
                .thenReturn(Constants.ACTION_NOTIFY_ACTIVE_PHONE);
        when(intent.getStringExtra("KEY_DEVICE_ID"))
                .thenReturn(null);
        mAlexaBroadcastReceiver.onReceive(context, intent);
        verify(mAlexaServiceManager, never()).onPrimaryPhoneChanged(anyString());
    }

    /**
     * Method to test
     */
    @After
    public void onBefore() {
        Whitebox.setInternalState(mAlexaBroadcastReceiver, "mAlexaServiceManager",
                (Object) null);
        mAlexaBroadcastReceiver = null;
    }
}