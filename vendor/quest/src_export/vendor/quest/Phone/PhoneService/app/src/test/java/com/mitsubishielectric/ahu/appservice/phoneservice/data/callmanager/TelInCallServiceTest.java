/**
 * @file        TelInCallServiceTest.java
 * @brief       Test class for TelInCallService
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.content.Intent;
import android.os.IBinder;
import android.telecom.Call;
import android.telecom.CallAudioState;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief   Class used to test TelInCallService
 */
@RunWith(PowerMockRunner.class)
public class TelInCallServiceTest {

    /**
     * TelInCallService instance
     */
    @Mock
    private TelInCallService mTelInCallService;
    /**
     * CallAudioState instance
     */
    @Mock
    private CallAudioState mCallAudioState;
    /**
     * Call instance
     */
    @Mock
    private Call mCall;
    /**
     * Intent instance
     */
    @Mock
    private Intent mIntent;
    /**
     * Call TelInCallServiceCallback
     */
    @Mock
    TelInCallService.TelInCallServiceCallback mCallback;

    /**
     * Mock object for TelInCallServiceCallback class
     */
    @Mock
    private TelInCallService.TelInCallServiceCallback mTelInCallServiceCallback;


    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        mIntent = new Intent();
        mTelInCallService = new TelInCallService();
        mCallAudioState = Mockito.mock(CallAudioState.class);
        mCall = Mockito.mock(Call.class);
        mTelInCallService.registerCallback(mCallback);
    }

    /**
     * @brief  test case to run onCallAudioStateChanged
     * @throws  Exception
     */
    @Test
    public void test_onCallAudioStateChanged() throws Exception {
        mTelInCallService.onCallAudioStateChanged(mCallAudioState);
    }

    /**
     * @brief  test case to run onCallAudioStateChanged with null parameters
     * @throws  Exception
     */
    @Test
    public void test_onCallAudioStateChanged_withNull() throws Exception {
        mTelInCallService.onCallAudioStateChanged(null);
    }

    /**
     * @brief  test case to run onBringToForeground with true
     * @throws  Exception
     */
    @Test
    public void test_onBringToForeground_withTrue() throws Exception {
        mTelInCallService.onBringToForeground(true);
    }

    /**
     * @brief  test case to run onBringToForeground with false
     * @throws  Exception
     */
    @Test
    public void test_onBringToForeground_withFalse() throws Exception {
        mTelInCallService.onBringToForeground(false);
    }

    /**
     * @brief  test case to run onCallAdded
     * @throws  Exception
     */
    @Test
    public void test_onCallAdded() throws Exception {
        mTelInCallService.onCallAdded(mCall);
    }

    /**
     * @brief  test case to run onCallAdded with null parameters
     * @throws  Exception
     */
    @Test
    public void test_onCallAdded_withNull() throws Exception {
        mTelInCallService.onCallAdded(null);
    }

    /**
     * @brief  test case to run onCallAdded
     * @throws  Exception
     */
    @Test
    public void test_onCallAdded_withCallbackNull() throws Exception {
        Field field = mTelInCallService.getClass().getDeclaredField("mCallback");
        field.setAccessible(true);
        field.set(mTelInCallService, null);
        mTelInCallService.onCallAdded(null);
    }

    /**
     * @brief  test case to run onCallRemoved
     * @throws  Exception
     */
    @Test
    public void test_onCallRemoved() throws Exception {
        mTelInCallService.onCallRemoved(mCall);
    }

    /**
     * @brief  test case to run onCallRemoved with null parameters
     * @throws  Exception
     */
    @Test
    public void test_onCallRemoved_withParameterNull() throws Exception {
        mTelInCallService.onCallRemoved(null);
    }

    /**
     * @brief  test case to run onCallRemoved with Callback null
     * @throws  Exception
     */
    @Test
    public void test_onCallRemoved_withCallbackNull() throws Exception {
        Field field = mTelInCallService.getClass().getDeclaredField("mCallback");
        field.setAccessible(true);
        field.set(mTelInCallService, null);
        mTelInCallService.onCallRemoved(null);
    }

    /**
     * @brief  test case to run onCanAddCallChanged with true
     * @throws  Exception
     */
    @Test
    public void test_onCanAddCallChanged_withTrue() throws Exception {
        mTelInCallService.onCanAddCallChanged(true);
    }

    /**
     * @brief  test case to run onCanAddCallChanged with false
     * @throws  Exception
     */
    @Test
    public void test_onCanAddCallChanged_withFalse() throws Exception {
        mTelInCallService.onCanAddCallChanged(false);
    }

    /**
     * @brief  test case to run onSilenceRinger
     * @throws  Exception
     */
    @Test
    public void test_onSilenceRinger() throws Exception {
        mTelInCallService.onSilenceRinger();
    }

    /**
     * @brief  test case to run registerCallback
     * @throws  Exception
     */
    @Test
    public void test_registerCallback() throws Exception {
        mTelInCallService.registerCallback(mTelInCallServiceCallback);
    }

    /**
     * @brief  test case to run registerCallback with null parameters
     * @throws  Exception
     */
    @Test
    public void test_registerCallback_withNull() throws Exception {
        mTelInCallService.registerCallback(null);
    }

    /**
     * @brief  test case to run unregisterCallback
     * @throws  Exception
     */
    @Test
    public void test_unregisterCallback() throws Exception {
        mTelInCallService.unregisterCallback();
    }
    /**
     * @brief  test case to run OnBind
     * @throws  Exception
     */
    @Test
    public void test_onBind() throws Exception {
        IBinder result = mTelInCallService.onBind(mIntent);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief  test case to run OnUnbind
     * @throws  Exception
     */
    @Test
    public void test_onUnbind() throws Exception {
        boolean result = mTelInCallService.onUnbind(mIntent);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief  test case to run OnBringToForeground
     * @throws  Exception
     */
    @Test
    public void test_onBringToForeground() throws Exception {
        mTelInCallService.onBringToForeground(true);
    }

    /**
     * @brief  test case to run OnCanAddCallChanged
     * @throws  Exception
     */
    @Test
    public void test_onCanAddCallChanged() throws Exception {
        mTelInCallService.onCanAddCallChanged(true);
    }


    /**
     * @brief  test case to run getService
     * @throws  Exception
     */
    @Test
    public void test_getService() throws Exception {
        Object obj = createInnerClassObject();
        Method privateMethod = obj.getClass().getDeclaredMethod("getService");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief Private method to create innerclass object
     */
    public Object createInnerClassObject() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.TelInCallService$LocalBinder");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(TelInCallService.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mTelInCallService);
    }
}