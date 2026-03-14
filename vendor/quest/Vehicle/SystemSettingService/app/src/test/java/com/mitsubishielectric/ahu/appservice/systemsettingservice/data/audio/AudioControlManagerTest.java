/**
 * @file       AudioControlManagerTest.java
 * @brief      This file contains the Junit test cases for AudioControlManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.audio;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockSettings;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for AudioControlManager class.
 *        All the test cases for methods in the AudioControlManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ AudioControlManager.class,LogUtility.class, IBinder.class})
@PowerMockIgnore("org.mockito.*")
public class AudioControlManagerTest {

    /**
     * Variable to store mocked object of VehicleConfigManager.
     */
    @Mock
    private AudioControlManager audioControlManager;


    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    private IBinder binder;

    @Mock
    LogUtility mLogUtility;

    @Mock
    IAudioControlManager iAudioControlManager;


    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException, InstantiationException {
        MockitoAnnotations.initMocks(this);

        audioControlManager = AudioControlManager.getInstance();
    }

    /**
     * Method to test getInstance
     */
    @Test
    public void test_getInstance() {
        AudioControlManager result = AudioControlManager.getInstance();
        Assert.assertNotNull(result);
    }
    /**
     * Method to test playConfirmationTone.
     */
    @Test
    public void testPlayConfirmationTone() {
        audioControlManager.playConfirmationTone(0);
    }

    /**
     * Method to test setAudioBinder.
     */
    @Test
    public void testSetAudioBinder() {
        audioControlManager.setAudioBinder(binder);
    }

    /**
     * Method to test setAudioBinder with null data.
     */
    @Test
    public void testSetAudioBinder_null() {
        audioControlManager.setAudioBinder(null);
    }
}