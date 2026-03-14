/**
 * @file        PhoneAudioSignalProcessingManagerTest.java
 * @brief       Test class for PhoneAudioManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Chinchu Jose A
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;


import android.telecom.Call;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.CallDbHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.IpcPhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
/**
 * @brief   Class used to test PhoneAudioSignalProcessingManagerTest
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioSignalProcessingService.class, PhoneAudioSignalProcessingManager.class, PhoneAudioManager.class})
public class PhoneAudioSignalProcessingManagerTest {
    /**
     * PhoneAudioSignalProcessingManager instance
     */
    private PhoneAudioSignalProcessingManager mPhoneAudioSignalProcessingManager;
    /**
     * AudioSignalProcessingService instance
     */
    @Mock
    private AudioSignalProcessingService mAudioSignalProcessingService;

    /**
     * AudioSignalProcessingService instance
     */
    @Mock
    private PhoneAudioManager mPhoneAudioManager;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(AudioSignalProcessingService.class);
        PowerMockito.when(AudioSignalProcessingService.getInstance()).thenReturn(mAudioSignalProcessingService);
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PowerMockito.when(PhoneAudioManager.getInstance()).thenReturn(mPhoneAudioManager);
        mPhoneAudioSignalProcessingManager = PhoneAudioSignalProcessingManager.createInstance();
        PhoneAudioSignalProcessingManager.IMicMuteStateChangeInterface muteStateChangeInterface =
                mock(PhoneAudioSignalProcessingManager.IMicMuteStateChangeInterface.class);
        mPhoneAudioSignalProcessingManager.setListenerForMicMuteStateChange(muteStateChangeInterface);
    }

    /**
     * @brief  test case to SetMicMute
     * @throws Exception
     */
    @Test
    public void test_setMicMute() throws Exception {
        mPhoneAudioSignalProcessingManager.setMicMute(true);
    }

    /**
     * @brief  test case to SetMicMute with AudioSignalProcessingService null
     * @throws Exception
     */
    @Test
    public void test_setMicMute_audioSignalProcessingServiceNull() throws Exception {
        Field privateField = mPhoneAudioSignalProcessingManager.getClass()
                .getDeclaredField("mAudioSignalProcessingService");
        privateField.setAccessible(true);
        privateField.set(mPhoneAudioSignalProcessingManager, null);
        mPhoneAudioSignalProcessingManager.setMicMute(true);
    }

    /**
     * @brief  test case to run GetMicMute
     * @throws Exception
     */
    @Test
    public void test_getMicMute() throws Exception {
        mPhoneAudioSignalProcessingManager.getMicMute();
    }

    /**
     * @brief  test case to run getMicMuteFromAmm
     * @throws Exception
     */
    @Test
    public void test_getMicMuteFromAmm() throws Exception {
        Field privateField = mPhoneAudioSignalProcessingManager.getClass()
                .getDeclaredField("mAudioSignalProcessingService");
        privateField.setAccessible(true);
        privateField.set(mPhoneAudioSignalProcessingManager, mAudioSignalProcessingService);
        boolean result = mPhoneAudioSignalProcessingManager.getMicMuteFromAmm();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test for setMuteStatus
     */
    @Test
    public void test_setMuteStatus() throws Exception {
        Field privateField = mPhoneAudioSignalProcessingManager.getClass()
                .getDeclaredField("mAudioSignalProcessingService");
        Method privateMethod = privateField.getDeclaringClass().getMethod("setMuteStatus");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioSignalProcessingManager);

    }

    /**
     * @brief Test for getMuteStatus
     */
    @Test
    public void test_getMuteStatus() throws Exception {
        Field privateField = mPhoneAudioSignalProcessingManager.getClass()
                .getDeclaredField("mAudioSignalProcessingService");
        privateField.setAccessible(true);
        privateField.set(mPhoneAudioSignalProcessingManager, mAudioSignalProcessingService);
        mPhoneAudioSignalProcessingManager.getMuteStatus();
    }

    /**
     * @brief  test case to run getMicMuteFromAmm with AudioSignalProcessingService null.
     * @throws Exception
     */
    @Test
    public void test_getMicMuteFromAmm_audioSignalProcessingServiceNull() throws Exception {
        Field privateField = mPhoneAudioSignalProcessingManager.getClass()
                .getDeclaredField("mAudioSignalProcessingService");
        privateField.setAccessible(true);
        privateField.set(mPhoneAudioSignalProcessingManager, null);
        boolean result = mPhoneAudioSignalProcessingManager.getMicMuteFromAmm();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief  test case to run getInstance
     * @throws Exception
     */
    @Test
    public void test_getInstance() throws Exception {
        PhoneAudioSignalProcessingManager result = PhoneAudioSignalProcessingManager.createInstance();
        Assert.assertEquals(result, mPhoneAudioSignalProcessingManager.getInstance());
    }

    /**
     * @brief  test case to run onMicMuteStateChanged
     * @throws Exception
     */
    @Test
    public void test_onMicMuteStateChanged() throws Exception {
        Object obj = createInnerClassObject();
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onMicMuteStateChanged", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, 1);
    }


    /**
     * @brief Private method to create innerclass object
     */
    public Object createInnerClassObject() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioSignalProcessingManager$MicMuteEventListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioSignalProcessingManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPhoneAudioSignalProcessingManager);
    }

}

