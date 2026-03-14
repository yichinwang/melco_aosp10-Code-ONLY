/**
 * @file        PhoneAudioManagerTest.java
 * @brief       Test class for PhoneAudioManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Binder;
import android.os.IBinder;
import android.os.ParcelUuid;
import androidx.annotation.StringDef;
import android.telecom.Call;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneExternalInputKeyManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.TAG;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief   Class used to test PhoneAudioManager
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({AudioSignalProcessingService.class,
        BluetoothAdapter.class, PhoneExternalInputKeyManager.class,
        ExternalInputKeyManager.class, PhoneServiceUtilities.class, PhoneServiceManager.class,
        AudioModeManager.class, AudioMicManager.class, LogUtility.class})
public class PhoneAudioManagerTest {

    /**
     * PhoneAudioManager instance
     */
    @InjectMocks
    private PhoneAudioManager mPhoneAudioManager;

    /**
     * AudioModeManager instance
     */
    @Mock
    private AudioModeManager mAudioModeManager;

    /**
     * Instance of PhoneServiceManager
     */
    @Mock
    private PhoneServiceManager mPhoneServiceManager;

    /**
     * AudioMicManager instance
     */
    @Mock
    private AudioMicManager mAudioMicManager;

    /**
     * AudioMicManager instance
     */
    @Mock
    private AudioSignalProcessingService mAudioSignalProcessingService;

    /**
     * Context instance
     */
    @Mock
    private Context mContext;

    /**
     * ReasonInfo instance
     */
    @Mock
    private AudioModeManager.ReasonInfo mReasonInfo ;

    /**
     * IAudioManagerInterface instance
     */
    @Mock
    private IAudioManagerInterface mIAudioManagerInterface;

    /**
     * Instance of the ExternalInputKeyManager
     */
    @Mock
    ExternalInputKeyManager mInstance;

    /**
     * Instance of the PhoneExternalInputKeyManager
     */
    @InjectMocks
    PhoneExternalInputKeyManager phoneExternalInputKeyManager;

    /**
     * Object of the PhoneHardkeyState
     */
    Object mPhoneHardkeyState;

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception{
        PowerMockito.mockStatic(AudioModeManager.class);
        PowerMockito.mockStatic(AudioMicManager.class);
        PowerMockito.mockStatic(PhoneServiceManager.class);
        PowerMockito.mockStatic(AudioSignalProcessingService.class);
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        Constructor<PhoneAudioManager> constructor = PhoneAudioManager.class.getDeclaredConstructor();
        Assert.assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        PowerMockito.when(AudioModeManager.getInstance()).thenReturn(mAudioModeManager);

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data." +
                "PhoneExternalInputKeyManager$ExternalInputKeyListener");
        Constructor<?> constructor1 = innerClass.getDeclaredConstructor(PhoneExternalInputKeyManager.class);
        constructor1.setAccessible(true);
        PowerMockito.whenNew(innerClass).withNoArguments().thenReturn(null);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.when(ExternalInputKeyManager.getInstance()).thenReturn(mInstance);
        PowerMockito.whenNew(ExternalInputKeyManager.class).withAnyArguments().thenReturn(mInstance);
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        phoneExternalInputKeyManager = PhoneExternalInputKeyManager.getInstance(mContext);
       // mPhoneHardkeyState = createInnerClassobject("PhoneHardkeyState");
        mInstance = PowerMockito.mock(ExternalInputKeyManager.class);
        Field instance = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        instance.setAccessible(true);
        instance.set(phoneExternalInputKeyManager, mInstance);


       // when(AudioModeManager.getInstance()).thenReturn(mAudioModeManager);
        when(AudioMicManager.getInstance()).thenReturn(mAudioMicManager);
        when(PhoneServiceManager.getInstance(mContext)).thenReturn(mPhoneServiceManager);
        when(AudioSignalProcessingService.getInstance()).thenReturn(mAudioSignalProcessingService);
        mPhoneAudioManager = constructor.newInstance();
        Whitebox.setInternalState(PhoneAudioManager.class, "sPhoneAudioManager", mPhoneAudioManager);
      //  when(AudioModeManager.getInstance()).thenReturn(null);

    }

    /**
     * @brief Private Method used to initialize the data members in PhoneAudioManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mPhoneAudioManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPhoneAudioManager, value);
    }

    /**
     * @brief  test case to run constructor with null parameters
     */
    @Test
    public void test_constructor_withParameterNull() throws Exception {
        mPhoneAudioManager = PhoneAudioManager.getInstance(null);
    }

    /**
     * @brief  test case to run getInstance with PhoneAudioManager instance null
     */
    @Test
    public void test_getInstance_withPhoneAudioManagerInstancenull() throws Exception {
        Binder binder = mock(Binder.class);
        Field field =  mPhoneAudioManager.getClass().getDeclaredField("sPhoneAudioManager");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, null);
        mPhoneAudioManager = PhoneAudioManager.getInstance(binder);
        Assert.assertEquals(PhoneAudioManager.getInstance(binder), mPhoneAudioManager);
    }

    /**
     * @brief  test case to run constructor with normal parameters
     */
    @Test
    public void test_constructor() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException {
        Constructor<PhoneAudioManager> constructor = PhoneAudioManager.class.getDeclaredConstructor();
        Assert.assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        when(AudioModeManager.getInstance()).thenReturn(mAudioModeManager);
        when(AudioMicManager.getInstance()).thenReturn(mAudioMicManager);
        //when(AudioSignalProcessingService.getInstance()).thenReturn(mAudioSignalProcessingService);
        mPhoneAudioManager = constructor.newInstance();
        mPhoneAudioManager.setMuteStatus(true);
        Whitebox.setInternalState(PhoneAudioManager.class, "sPhoneAudioManager", mPhoneAudioManager);
    }

    /**
     * @brief  test case to run switchAudioFocus
     */
    @Test
    public void test_switchAudioFocus() throws Exception {
        Field privateField  = PhoneAudioManager.class.getDeclaredField("mLastInterruptedSourceId");
        privateField.setAccessible(true);
        privateField.set(mPhoneAudioManager, 1);
        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("switchAudioFocus", int.class);
        privateMethod.setAccessible(true);
        Field field2 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field2.setAccessible(true);
        AudioModeManager mAudioModeManager = mock(AudioModeManager.class);
        field2.set(mPhoneAudioManager, mAudioModeManager);
        Field field1 = PhoneAudioManager.class.getDeclaredField("mPhoneServiceManager");
        field1.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field1.set(mPhoneAudioManager, phoneServiceManager);
        when(phoneServiceManager.isEcallInProgress()).thenReturn(false);
        privateMethod.invoke(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
    }

    /**
     * @brief  test case to run switchAudioFocus with mAudioMicManager not null
     */
    @Test
    public void test_switchAudioFocus_withAudioMicManager() throws Exception {
        Field privateField  = PhoneAudioManager.class.getDeclaredField("mLastInterruptedSourceId");
        privateField.setAccessible(true);
        privateField.set(mPhoneAudioManager, 1);
        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("switchAudioFocus", int.class);
        privateMethod.setAccessible(true);
        Field field2 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field2.setAccessible(true);
        AudioModeManager mAudioModeManager = mock(AudioModeManager.class);
        field2.set(mPhoneAudioManager, mAudioModeManager);
        Field field3 = mPhoneAudioManager.getClass().getDeclaredField("mAudioMicManager");
        field3.setAccessible(true);
        AudioMicManager mAudioMicManager = mock(AudioMicManager.class);
        field3.set(mPhoneAudioManager, mAudioMicManager);
        Field field4 = mPhoneAudioManager.getClass().getDeclaredField("mMicManagerEventState");
        field4.setAccessible(true);
        int mMicManagerEventState =2;
        field4.set(mPhoneAudioManager, mMicManagerEventState);
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mTimerStarted");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, true);
        Field field1 = PhoneAudioManager.class.getDeclaredField("mPhoneServiceManager");
        field1.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field1.set(mPhoneAudioManager, phoneServiceManager);
        when(phoneServiceManager.isEcallInProgress()).thenReturn(false);
        privateMethod.invoke(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
    }

    /**
     * @brief  test case to run checkAndStopActiveVr
     */
    @Test
    public void test_checkAndStopActiveVr() throws Exception {
        Field privateField  = PhoneAudioManager.class.getDeclaredField("mLastRequestedId");
        privateField.setAccessible(true);
        privateField.set(mPhoneAudioManager, 108);
        Field field  = PhoneAudioManager.class.getDeclaredField("mVrStatus");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, 1);
        Field field1 = PhoneAudioManager.class.getDeclaredField("mPhoneServiceManager");
        field1.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field1.set(mPhoneAudioManager, phoneServiceManager);
        mPhoneAudioManager.checkAndStopActiveVr();
    }

    /**
     * @brief  test case to run abandonAudioRequest
     */
    @Test
    public void test_abandonAudioRequest() throws Exception {
        Field lastInterruptedSourceId  = PhoneAudioManager.class.getDeclaredField("mLastInterruptedSourceId");
        lastInterruptedSourceId.setAccessible(true);
        lastInterruptedSourceId.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
        Field field3 = mPhoneAudioManager.getClass().getDeclaredField("mAudioMicManager");
        field3.setAccessible(true);
        AudioMicManager mAudioMicManager = mock(AudioMicManager.class);
        field3.set(mPhoneAudioManager, mAudioMicManager);

        Field field4 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field4.setAccessible(true);
        AudioModeManager audioModeManager = mock(AudioModeManager.class);
        field4.set(mPhoneAudioManager, audioModeManager);

        Field mLastRequestedId  = PhoneAudioManager.class.getDeclaredField("mLastRequestedId");
        mLastRequestedId.setAccessible(true);
        mLastRequestedId.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);

        Field latestInterruptSourceId  = PhoneAudioManager.class.getDeclaredField("mLatestInterruptSourceId");
        latestInterruptSourceId.setAccessible(true);
        latestInterruptSourceId.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);

        Field micManagerEventState  = PhoneAudioManager.class.getDeclaredField("mMicManagerEventState");
        micManagerEventState.setAccessible(true);
        micManagerEventState.set(mPhoneAudioManager, AudioMicManager.EVENT_GRANTED);

        Field field = mPhoneAudioManager.getClass().getDeclaredField("mTimerStarted");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, true);
        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("abandonAudioRequest");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case to run abandonAudioRequest with MicManagerEventState 2
     */
    @Test
    public void test_abandonAudioRequest_withMicManagerEventState() throws Exception {
        Field lastInterruptedSourceId  = PhoneAudioManager.class.getDeclaredField("mLastInterruptedSourceId");
        lastInterruptedSourceId.setAccessible(true);
        lastInterruptedSourceId.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
        Field field3 = mPhoneAudioManager.getClass().getDeclaredField("mAudioMicManager");
        field3.setAccessible(true);
        AudioMicManager mAudioMicManager = mock(AudioMicManager.class);
        field3.set(mPhoneAudioManager, mAudioMicManager);
        Field mLastRequestedId  = PhoneAudioManager.class.getDeclaredField("mLastRequestedId");
        mLastRequestedId.setAccessible(true);
        mLastRequestedId.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);

        Field latestInterruptSourceId  = PhoneAudioManager.class.getDeclaredField("mLatestInterruptSourceId");
        latestInterruptSourceId.setAccessible(true);
        latestInterruptSourceId.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);

        Field micManagerEventState  = PhoneAudioManager.class.getDeclaredField("mMicManagerEventState");
        micManagerEventState.setAccessible(true);
        micManagerEventState.set(mPhoneAudioManager, 2);

        Field field = mPhoneAudioManager.getClass().getDeclaredField("mTimerStarted");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, true);
        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("abandonAudioRequest");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case to run abandonAudioRequest with MicManagerEventState 0
     */
    @Test
    public void test_abandonAudioRequest_withMicManagerEventStateZero() throws Exception {
        Field lastInterruptedSourceId  = PhoneAudioManager.class.getDeclaredField("mLastInterruptedSourceId");
        lastInterruptedSourceId.setAccessible(true);
        lastInterruptedSourceId.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
        Field field3 = mPhoneAudioManager.getClass().getDeclaredField("mAudioMicManager");
        field3.setAccessible(true);
        AudioMicManager mAudioMicManager = mock(AudioMicManager.class);
        field3.set(mPhoneAudioManager, mAudioMicManager);
        Field mLastRequestedId  = PhoneAudioManager.class.getDeclaredField("mLastRequestedId");
        mLastRequestedId.setAccessible(true);
        mLastRequestedId.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);

        Field latestInterruptSourceId  = PhoneAudioManager.class.getDeclaredField("mLatestInterruptSourceId");
        latestInterruptSourceId.setAccessible(true);
        latestInterruptSourceId.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);

        Field micManagerEventState  = PhoneAudioManager.class.getDeclaredField("mMicManagerEventState");
        micManagerEventState.setAccessible(true);
        micManagerEventState.set(mPhoneAudioManager, 0);

        Field field = mPhoneAudioManager.getClass().getDeclaredField("mTimerStarted");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, true);
        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("abandonAudioRequest");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case to run abandonAudioRequest with mLastInterruptedSourceId 70
     */
    @Test
    public void test_abandonAudioRequest_withLastInterruptedSourceId() throws Exception {
        Field lastInterruptedSourceId  = PhoneAudioManager.class.getDeclaredField("mLastInterruptedSourceId");
        lastInterruptedSourceId.setAccessible(true);
        lastInterruptedSourceId.set(mPhoneAudioManager, 70);
        Field field3 = mPhoneAudioManager.getClass().getDeclaredField("mAudioMicManager");
        field3.setAccessible(true);
        AudioMicManager mAudioMicManager = mock(AudioMicManager.class);
        field3.set(mPhoneAudioManager, mAudioMicManager);
        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("abandonAudioRequest");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case to run abandonAudioRequest with mLastInterruptedSourceId 70 and mMicManagerEventState 1
     */
    @Test
    public void test_abandonAudioRequest_withMicManagerEventStateOne() throws Exception {
        Field lastInterruptedSourceId  = PhoneAudioManager.class.getDeclaredField("mLastInterruptedSourceId");
        lastInterruptedSourceId.setAccessible(true);
        lastInterruptedSourceId.set(mPhoneAudioManager, 70);
        Field field3 = mPhoneAudioManager.getClass().getDeclaredField("mAudioMicManager");
        field3.setAccessible(true);
        AudioMicManager mAudioMicManager = mock(AudioMicManager.class);
        field3.set(mPhoneAudioManager, mAudioMicManager);
        Field lastRequestMicId  = PhoneAudioManager.class.getDeclaredField("mLastRequestMicId");
        lastRequestMicId.setAccessible(true);
        lastRequestMicId.set(mPhoneAudioManager, 108);

        Field vrStatus  = PhoneAudioManager.class.getDeclaredField("mVrStatus");
        vrStatus.setAccessible(true);
        vrStatus.set(mPhoneAudioManager, 0);

        Field micManagerEventState  = PhoneAudioManager.class.getDeclaredField("mMicManagerEventState");
        micManagerEventState.setAccessible(true);
        micManagerEventState.set(mPhoneAudioManager, AudioMicManager.EVENT_GRANTED);

        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("abandonAudioRequest");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case to run abandonAudioRequest with mAudioMicManager null
     */
    @Test
    public void test_abandonAudioRequest_withAudioMicManagernull() throws Exception {
        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("abandonAudioRequest");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case to run abandonAudioOnCallTransferred
     */
    @Test
    public void test_abandonAudioOnCallTransferred() throws Exception {
        Field field4 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field4.setAccessible(true);
        AudioModeManager audioModeManager = mock(AudioModeManager.class);
        field4.set(mPhoneAudioManager, audioModeManager);
        Field lastInterruptedSourceId  = PhoneAudioManager.class.getDeclaredField("mLastInterruptedSourceId");
        lastInterruptedSourceId.setAccessible(true);
        lastInterruptedSourceId.set(mPhoneAudioManager, 70);
        Field lastRequestedId  = PhoneAudioManager.class.getDeclaredField("mLastRequestedId");
        lastRequestedId.setAccessible(true);
        lastRequestedId.set(mPhoneAudioManager, 70);
        Field latestInterruptSourceId  = PhoneAudioManager.class.getDeclaredField("mLatestInterruptSourceId");
        latestInterruptSourceId.setAccessible(true);
        latestInterruptSourceId.set(mPhoneAudioManager, 70);
       mPhoneAudioManager.abandonAudioOnCallTransferred();
    }

    /**
     * @brief  test case to run abandonAudioOnCallTransferred with mLastInterruptedSourceId invalid
     */
    @Test
    public void test_abandonAudioOnCallTransferred_withLastInterruptedSourceId() throws Exception {
        Field lastRequestedId  = PhoneAudioManager.class.getDeclaredField("mLastRequestedId");
        lastRequestedId.setAccessible(true);
        lastRequestedId.set(mPhoneAudioManager, 70);
        mPhoneAudioManager.abandonAudioOnCallTransferred();
    }

    /**
     * @brief  test case to run releaseMic with mMicManagerEventState not 1
     */
    @Test
    public void test_releaseMic_withMicManagerEventState() throws Exception {
        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("releaseMic");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case to run setMuteStatus
     */
    @Test
    public void test_setMuteStatus() throws Exception {
        mPhoneAudioManager.setMuteStatus(true);
    }

    /**
     * @brief  test case to run setMuteStatus with mAudioModeManager not null
     */
    @Test
    public void test_setMuteStatus_withmAudioModeManagerNotnull() throws Exception {
        Field field4 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field4.setAccessible(true);
        AudioModeManager audioModeManager = mock(AudioModeManager.class);
        field4.set(mPhoneAudioManager, audioModeManager);
        mPhoneAudioManager.setMuteStatus(true);
    }

    /**
     * @brief  test case to run getInstance
     */

    @Test
    public void test_getInstance() throws Exception {
        PhoneAudioManager result = PhoneAudioManager.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief  test case to run getMuteStatus
     */
    @Test
    public void test_getMuteStatus() throws Exception {
        boolean result = mPhoneAudioManager.getMuteStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief  test case to run playBonkTone
     */
    @Test
    public void test_playBonkTone() throws Exception {
        Field field4 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field4.setAccessible(true);
        AudioModeManager audioModeManager = mock(AudioModeManager.class);
        field4.set(mPhoneAudioManager, audioModeManager);
        mPhoneAudioManager.playBonkTone();
    }

    /**
     * @brief  test case to run playRejectionTone
     */
    @Test
    public void test_playRejectionTone() throws Exception {
        Field field4 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field4.setAccessible(true);
        AudioModeManager audioModeManager = mock(AudioModeManager.class);
        field4.set(mPhoneAudioManager, audioModeManager);
        mPhoneAudioManager.playRejectionTone();
    }

    /**
     * @brief  test case to run PlayRejectionTone with PhoneAudioManager instance null
     */
    @Test
    public void test_playRejectionTone_withPhoneAudioManagerInstancenull() throws Exception {
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, null);
        mPhoneAudioManager.playRejectionTone();
    }

    /**
     * @brief  test case for getAudioAttributesForRingtone
     */
    @Test
    public void test_getAudioAttributesForRingtone() throws Exception {
        Field field4 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field4.setAccessible(true);
        AudioModeManager audioModeManager = mock(AudioModeManager.class);
        field4.set(mPhoneAudioManager, audioModeManager);
        mPhoneAudioManager.getAudioAttributesForRingtone(1);
    }

    /**
     * @brief  test case for getLastInterruptSourceId
     */
    @Test
    public void test_getLastInterruptSourceId() throws Exception {
        mPhoneAudioManager.getLastInterruptSourceId();
    }

    /**
     * @brief  test case for getLastInterruptSourceId
     */
    @Test
    public void test_setLastInterruptSourceId() throws Exception {
        mPhoneAudioManager.setLastInterruptSourceId(1);
    }

    /**
     * @brief  test case for setMicMuteStatus
     */
    @Test
    public void test_setMicMuteStatus() throws Exception {
        mPhoneAudioManager.setMicMuteStatus(1);
    }

    /**
     * @brief  test case for onMicEvent in a subclass-MicChangeCallBack
     */
    @Test
    public void test_onMicEvent_inMicChangeCallBack() throws Exception {
        mPhoneAudioManager.getAudioAttributesForRingtone(1);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$MicChangeCallBack");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("onMicEvent",int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj,1);
    }

    /**
     * @brief  test case for onMicEvent in a subclass-MicChangeCallBack
     */
    @Test
    public void test_onMicEvent() throws Exception {
        mPhoneAudioManager.getAudioAttributesForRingtone(1);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$MicChangeCallBack");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("onMicEvent",int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj,0);
    }

    /**
     * @brief  test case for onMicEvent in a subclass-MicChangeCallBack with mMicRequestRetryInProgress not null
     */
    @Test
    public void test_onMicEvent_withMicRequestRetryInProgress() throws Exception {
        mPhoneAudioManager.getAudioAttributesForRingtone(1);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$MicChangeCallBack");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Field field = PhoneAudioManager.class.getDeclaredField("mMicRequestRetryInProgress");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, true);
        Method privateMethod = obj.getClass().getDeclaredMethod("onMicEvent",int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj,0);
    }

    /**
     * @brief  test case for onMicEvent in a subclass-MicChangeCallBack with mMicManagerEventState 2
     */
    @Test
    public void test_onMicEvent_withMicManagerEventStateTwo() throws Exception {
        mPhoneAudioManager.getAudioAttributesForRingtone(1);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$MicChangeCallBack");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("onMicEvent",int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj,2);
    }

    /**
     * @brief  test case for onMicEvent in a subclass-MicChangeCallBack with mPrevMicManagerEventState 1
     */
    @Test
    public void test_onMicEvent_withPrevMicManagerEventStateOne() throws Exception {
        mPhoneAudioManager.getAudioAttributesForRingtone(1);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$MicChangeCallBack");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Field field = PhoneAudioManager.class.getDeclaredField("mPrevMicManagerEventState");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, 1);
        Field field1 = PhoneAudioManager.class.getDeclaredField("mIsCheckMicReleased");
        field1.setAccessible(true);
        field1.set(mPhoneAudioManager, false);
        Method privateMethod = obj.getClass().getDeclaredMethod("onMicEvent",int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj,2);
    }

    /**
     * @brief  test case for onMicEvent in a subclass-MicChangeCallBack with mMicManagerEventState 3
     */
    @Test
    public void test_onMicEvent_withMicManagerEventStateThree() throws Exception {
        mPhoneAudioManager.getAudioAttributesForRingtone(1);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$MicChangeCallBack");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("onMicEvent",int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj,3);
    }

    /**
     * @brief  test case for setRingtoneMicMuteListener
     */
    @Test
    public void test_setRingtoneMicMuteListener() throws Exception {
        mPhoneAudioManager.setRingtoneMicMuteListener(mIAudioManagerInterface);
    }

    /**
     * @brief  test case for requestAudioSwitch.
     */
    @Test
    public void test_requestAudioSwitch() throws Exception {
        int[] arr = {PhoneServiceConstants.AudioInterruptRequest.START,
                PhoneServiceConstants.AudioInterruptRequest.STOP, -1};
        for (int value : arr) {
            mPhoneAudioManager.requestAudioSwitch(value, 0);
        }
    }

    /**
     * @brief  test case for getLatestInterruptSourceId.
     */
    @Test
    public void get_latestInterruptSourceId() throws Exception {
        int result = mPhoneAudioManager.getLatestInterruptSourceId();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief  test case for setLatestInterruptSourceId.
     */
    @Test
    public void test_setLatestInterruptSourceId() throws Exception {
        mPhoneAudioManager.setLatestInterruptSourceId(0);
    }

    /**
     * @brief  test case for setCallAudioMapValueAvailable.
     */
    @Test
    public void test_setCallAudioMapValueAvailable() throws Exception {
        mPhoneAudioManager.setCallAudioMapValueAvailable(true);
    }

    /**
     * @brief  test case for manageVrAudio.
     */
    @Test
    public void test_manageVrAudio() throws Exception {
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mLastInterruptedSourceId");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR);
        mPhoneAudioManager.manageVrAudio(PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR);
    }

    /**
     * @brief  test case for manageVrAudio with request start.
     */
    @Test
    public void test_manageVrAudio_withRequestStart() throws Exception {
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mLastInterruptedSourceId");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT);
        mPhoneAudioManager.manageVrAudio(PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR);
    }

    /**
     * @brief  test case for manageVrAudio with request stop.
     */
    @Test
    public void test_manageVrAudio_withRequestStop() throws Exception {
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mLastInterruptedSourceId");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT);
        mPhoneAudioManager.manageVrAudio(-1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR);
    }

    /**
     * @brief Private method to create Object for  InnerClass of PhoneAudioManager.
     */
    private Object createInnerClassobject(String innerClassName) throws Exception
    {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$"
                + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPhoneAudioManager);
    }

    /**
     * @brief  test case for onAudioSourceStateChanged with audioSourceIdReceived is 108.
     */
    @Test
    public void test_onAudioSourceStateChanged() throws Exception {
        Object audioSourceStateCallback = createInnerClassobject("AudioSourceStateCallback");
        List<AudioModeManager.AudioSourceStateInfo> mList = new ArrayList<>();
        Method privateMethod = audioSourceStateCallback.getClass().getDeclaredMethod("onAudioSourceStateChanged",
                List.class);
        privateMethod.setAccessible(true);
        AudioModeManager.AudioSourceStateInfo audioSourceStateInfo = mock(AudioModeManager.AudioSourceStateInfo.class);
        audioSourceStateInfo.audioSourceId = 113;
        audioSourceStateInfo.audioSourceState = 0;
        mList.add(audioSourceStateInfo);
        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(audioSourceStateCallback, mList);
    }

    /**
     * @brief  test case for onAudioSourceStateChanged with audioSourceId is 113.
     */
    @Test
    public void test_onAudioSourceStateChanged_withAudioSourceIdAlexaVr() throws Exception {
        Object audioSourceStateCallback = createInnerClassobject("AudioSourceStateCallback");
        List<AudioModeManager.AudioSourceStateInfo> mList = new ArrayList<>();
        Method privateMethod = audioSourceStateCallback.getClass().getDeclaredMethod("onAudioSourceStateChanged",
                List.class);
        privateMethod.setAccessible(true);
        AudioModeManager.AudioSourceStateInfo audioSourceStateInfo = mock(AudioModeManager.AudioSourceStateInfo.class);
        audioSourceStateInfo.audioSourceId = 113;
        audioSourceStateInfo.audioSourceState = 3;
        mList.add(audioSourceStateInfo);
        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(audioSourceStateCallback, mList);
    }

    /**
     * @brief  test case for onAudioSourceStateChanged with audioSourceId is 105.
     */
    @Test
    public void test_onAudioSourceStateChanged_withAudioSourceIdTomtomVr() throws Exception {
        Object audioSourceStateCallback = createInnerClassobject("AudioSourceStateCallback");
        List<AudioModeManager.AudioSourceStateInfo> mList = new ArrayList<>();
        Method privateMethod = audioSourceStateCallback.getClass().getDeclaredMethod("onAudioSourceStateChanged",
                List.class);
        privateMethod.setAccessible(true);
        AudioModeManager.AudioSourceStateInfo audioSourceStateInfo = mock(AudioModeManager.AudioSourceStateInfo.class);
        audioSourceStateInfo.audioSourceId = 105;
        audioSourceStateInfo.audioSourceState = 3;
        mList.add(audioSourceStateInfo);
        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(audioSourceStateCallback, mList);
    }

    /**
     * @brief  test case for onAudioSourceStateChanged with audio  state is 0 and audioSourceId is 105.
     */
    @Test
    public void test_onAudioSourceStateChanged_withAudioSourceIdTomtomVrAudioZero() throws Exception {
        Object audioSourceStateCallback = createInnerClassobject("AudioSourceStateCallback");
        List<AudioModeManager.AudioSourceStateInfo> mList = new ArrayList<>();
        Method privateMethod = audioSourceStateCallback.getClass().getDeclaredMethod("onAudioSourceStateChanged",
                List.class);
        privateMethod.setAccessible(true);
        AudioModeManager.AudioSourceStateInfo audioSourceStateInfo = mock(AudioModeManager.AudioSourceStateInfo.class);
        audioSourceStateInfo.audioSourceId = 105;
        audioSourceStateInfo.audioSourceState = 0;
        mList.add(audioSourceStateInfo);
        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(audioSourceStateCallback, mList);
    }

    /**
     * @brief  test case for onRequestInformationAction when action is 1 and audioSourceIdReceived is 108.
     */
    @Test
    public void test_onRequestInformationAction_withActionOne() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("onRequestInformationAction",
                int.class, int.class, AudioModeManager.ReasonInfo.class);
        privateMethod.setAccessible(true);
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mFakeCallAudioSource");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, 1);
        AudioModeManager.ReasonInfo mReasonInfo = mock(AudioModeManager.ReasonInfo.class);
        privateMethod.invoke(interruptCallback, 108, 1, mReasonInfo);
    }

    /**
     * @brief  test case for onRequestInformationAction when action is 3 and audioSourceIdReceived is 108.
     */
    @Test
    public void test_onRequestInformationAction_withActionThree() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("onRequestInformationAction",
                int.class, int.class, AudioModeManager.ReasonInfo.class);
        privateMethod.setAccessible(true);
        Field field1 = mPhoneAudioManager.getClass().getDeclaredField("mIsCallAudioMapAvailable");
        field1.setAccessible(true);
        field1.set(mPhoneAudioManager, true);
        Field field2 = mPhoneAudioManager.getClass().getDeclaredField("mIsStopInterruptRequested");
        field2.setAccessible(true);
        field2.set(mPhoneAudioManager, false);
        Field field3 = mPhoneAudioManager.getClass().getDeclaredField("mAudioMicManager");
        field3.setAccessible(true);
        AudioMicManager mAudioMicManager = mock(AudioMicManager.class);
        field3.set(mPhoneAudioManager, mAudioMicManager);
        AudioModeManager.ReasonInfo mReasonInfo = mock(AudioModeManager.ReasonInfo.class);
        privateMethod.invoke(interruptCallback, 108, 3, mReasonInfo);
    }

    /**
     * @brief  test case for onRequestInformationAction when action is 0 and audioSourceIdReceived is 108.
     */
    @Test
    public void test_onRequestInformationAction_withActionZero() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("onRequestInformationAction",
                int.class, int.class, AudioModeManager.ReasonInfo.class);
        privateMethod.setAccessible(true);
        AudioModeManager.ReasonInfo mReasonInfo = mock(AudioModeManager.ReasonInfo.class);
        privateMethod.invoke(interruptCallback, 108, 0, mReasonInfo);
    }

    /**
     * @brief  test case for onRequestInformationAction when action is 1 and mAudioSourceIdList null.
     */
    @Test
    public void test_onRequestInformationAction_withActionOneAndAudioSourceIdList() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("onRequestInformationAction",
                int.class, int.class, AudioModeManager.ReasonInfo.class);
        privateMethod.setAccessible(true);
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mFakeCallAudioSource");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, 1);
        AudioModeManager.ReasonInfo mReasonInfo = mock(AudioModeManager.ReasonInfo.class);
        privateMethod.invoke(interruptCallback, 108, 5, mReasonInfo);
    }

    /**
     * @brief  test case for onRequestInformationAction when action is 1 and audioSourceIdReceived is 70.
     */
    @Test
    public void test_onRequestInformationAction_withAudioSourceIdReceived() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("onRequestInformationAction",
                int.class, int.class, AudioModeManager.ReasonInfo.class);
        privateMethod.setAccessible(true);
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mFakeCallAudioSource");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, 1);
        AudioModeManager.ReasonInfo mReasonInfo = mock(AudioModeManager.ReasonInfo.class);
        privateMethod.invoke(interruptCallback, 70, 1, mReasonInfo);
    }

    /**
     * @brief  test case for onRequestInformationAction when list to store Audio SourceIds is null.
     */
    @Test
    public void test_onRequestInformation_withAudioSourceIdListnull() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("onRequestInformationAction",
                int.class, int.class, AudioModeManager.ReasonInfo.class);
        privateMethod.setAccessible(true);
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mAudioSourceIdList");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, null);
        AudioModeManager.ReasonInfo mReasonInfo = mock(AudioModeManager.ReasonInfo.class);
        privateMethod.invoke(interruptCallback, 108, 1, mReasonInfo);
    }

    /**
     * @brief  test case for setMicMute.
     */
    @Test
    public void test_setMicMute() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");
        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("setMicMute");
        privateMethod.setAccessible(true);
        privateMethod.invoke(interruptCallback);
    }

    /**
     * @brief  test case for setMicMute with phoneServiceManager not null.
     */
    @Test
    public void test_setMicMute_withPsm() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");
        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("setMicMute");
        privateMethod.setAccessible(true);
        Field field1 = PhoneAudioManager.class.getDeclaredField("mPhoneServiceManager");
        field1.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field1.set(mPhoneAudioManager, phoneServiceManager);
        Field field = PhoneAudioManager.class.getDeclaredField("mMicMuteStatus");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, true);
        privateMethod.invoke(interruptCallback);
    }

    /**
     * @brief  test case for onRequestInformationAction when action is 0 and audioSourceIdReceived is 70.
     */
    @Test
    public void test_onRequestInformationAction_actionZero() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("onRequestInformationAction",
                int.class, int.class, AudioModeManager.ReasonInfo.class);
        privateMethod.setAccessible(true);
        AudioModeManager.ReasonInfo mReasonInfo = mock(AudioModeManager.ReasonInfo.class);
        mReasonInfo.reason = 1;
        mReasonInfo.activeEntertainment = 1;
        privateMethod.invoke(interruptCallback, 70, 0, mReasonInfo);
    }

    /**
     * @brief  test case for manageInbandSupport with action equals 0.
     */
    @Test
    public void test_manageInbandSupport_withActionZero() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");
        InbandSupportManager inbandSupportManager = mock(InbandSupportManager.class);
        Field inbandSupportManagerField = mPhoneAudioManager.getClass().getDeclaredField("mInbandSupportManager");
        inbandSupportManagerField.setAccessible(true);
        inbandSupportManagerField.set(mPhoneAudioManager, inbandSupportManager);
        AudioAttributes audioAttributes = mock(AudioAttributes.class);
        Field field4 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field4.setAccessible(true);
        AudioModeManager audioModeManager = mock(AudioModeManager.class);
        field4.set(mPhoneAudioManager, audioModeManager);
        when(audioModeManager.getAudioAttributes(AudioSourceIdConstants
                .AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU)).thenReturn(audioAttributes);
        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("manageInbandSupport", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(interruptCallback, AudioModeManager.ACTION_START);
    }

    /**
     * @brief  test case for manageInbandSupport with audioAttributes is null.
     */
    @Test
    public void test_manageInbandSupport_audioAttributesnull() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");
        InbandSupportManager inbandSupportManager = mock(InbandSupportManager.class);
        Field inbandSupportManagerField = mPhoneAudioManager.getClass().getDeclaredField("mInbandSupportManager");
        inbandSupportManagerField.setAccessible(true);
        inbandSupportManagerField.set(mPhoneAudioManager, inbandSupportManager);
        Field field4 = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        field4.setAccessible(true);
        AudioModeManager audioModeManager = mock(AudioModeManager.class);
        field4.set(mPhoneAudioManager, audioModeManager);
        when(audioModeManager.getAudioAttributes(AudioSourceIdConstants
                .AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU)).thenReturn(null);
        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("manageInbandSupport", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(interruptCallback, AudioModeManager.ACTION_START);
    }

    /**
     * @brief  test case for manageInbandSupport with action equals 1.
     */
    @Test
    public void test_manageInbandSupport_withActionOne() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");
        InbandSupportManager inbandSupportManager = mock(InbandSupportManager.class);
        Field inbandSupportManagerField = mPhoneAudioManager.getClass().getDeclaredField("mInbandSupportManager");
        inbandSupportManagerField.setAccessible(true);
        inbandSupportManagerField.set(mPhoneAudioManager, inbandSupportManager);
        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("manageInbandSupport", int.class);
        privateMethod.setAccessible(true);
        when(inbandSupportManager.isRingtonePlaying()).thenReturn(true);
        privateMethod.invoke(interruptCallback, AudioModeManager.ACTION_STOP);
    }

    /**
     * @brief  test case for manageInbandSupport with InbandSupportManager instance null.
     */
    @Test
    public void test_manageInbandSupport_withInbandSupportManagerInstancenull() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");
        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("manageInbandSupport", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(interruptCallback, AudioModeManager.ACTION_START);
    }

    /**
     * @brief  test case for recallAbandonAudioRequest.
     */
    @Test
    public void test_recallAbandonAudioRequest() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("recallAbandonAudioRequest");
        privateMethod.setAccessible(true);
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mStopRequestedId");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, 1);
        privateMethod.invoke(interruptCallback);
    }

    /**
     * @brief  test case for recallAbandonAudioRequest when PhoneAudioManager instance not null.
     */
    @Test
    public void test_recallAbandonAudioRequest_withPhoneAudioManagerNotnull() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("recallAbandonAudioRequest");
        privateMethod.setAccessible(true);
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mStopRequestedId");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, 1);
        Field audioModeManagerField = mPhoneAudioManager.getClass().getDeclaredField("mAudioModeManager");
        audioModeManagerField.setAccessible(true);
        AudioModeManager audioModeManager = mock(AudioModeManager.class);
        audioModeManagerField.set(mPhoneAudioManager, audioModeManager);
        Field lastInterruptedSourceIdField = mPhoneAudioManager.getClass().getDeclaredField("mLastInterruptedSourceId");
        lastInterruptedSourceIdField.setAccessible(true);
        lastInterruptedSourceIdField.set(mPhoneAudioManager, 1);
        privateMethod.invoke(interruptCallback);
    }

    /**
     * @brief  test case for recallAbandonAudioRequest with mStopRequestedId invalid.
     */
    @Test
    public void test_recallAbandonAudioRequest_withStopRequestedIdInvalid() throws Exception {
        Object interruptCallback = createInnerClassobject("InterruptCallback");

        Method privateMethod = interruptCallback.getClass().getDeclaredMethod("recallAbandonAudioRequest");
        privateMethod.setAccessible(true);
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mStopRequestedId");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, -1);
        privateMethod.invoke(interruptCallback);
    }

    /**
     * @brief  test case for checkForRecallSwitchAudioFocus.
     */
    @Test
    public void test_checkForRecallSwitchAudioFocus() throws Exception {
        Field uhandledInterruptedSourceId = mPhoneAudioManager.getClass().getDeclaredField("mUnhandledInterruptedSourceId");
        uhandledInterruptedSourceId.setAccessible(true);
        uhandledInterruptedSourceId.set(mPhoneAudioManager, 1);
        Field field1 = PhoneAudioManager.class.getDeclaredField("mPhoneServiceManager");
        field1.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field1.set(mPhoneAudioManager, phoneServiceManager);
        mPhoneAudioManager.checkForRecallSwitchAudioFocus();
    }

    /**
     * @brief  test case for checkForRecallSwitchAudioFocus with unhandledInterruptedSourceId equals -1.
     */
    @Test
    public void test_checkForRecallSwitchAudioFocus_withUnhandledInterruptedSourceId() throws Exception {
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mCallList");
        field.setAccessible(true);
        List<CallData> callList = mock(List.class);
        field.set(mPhoneAudioManager, callList);
        Field uhandledInterruptedSourceId = mPhoneAudioManager.getClass().getDeclaredField("mUnhandledInterruptedSourceId");
        uhandledInterruptedSourceId.setAccessible(true);
        uhandledInterruptedSourceId.set(mPhoneAudioManager, -1);
        mPhoneAudioManager.checkForRecallSwitchAudioFocus();
    }

    /**
     * @brief  test case for checkForRecallSwitchAudioFocus with unhandledInterruptedSourceId equals 1.
     */
    @Test
    public void test_checkForRecallSwitchAudioFocus_withUnhandledInterruptedSourceIdOne() throws Exception {
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mCallList");
        field.setAccessible(true);
        List<CallData> callList = mock(List.class);
        field.set(mPhoneAudioManager, callList);
        Field uhandledInterruptedSourceId = mPhoneAudioManager.getClass().getDeclaredField("mUnhandledInterruptedSourceId");
        uhandledInterruptedSourceId.setAccessible(true);
        uhandledInterruptedSourceId.set(mPhoneAudioManager, 1);
        mPhoneAudioManager.checkForRecallSwitchAudioFocus();
    }

    /**
     * @brief  test case for checkAndResetStopRequestedId.
     */
    @Test
    public void test_checkAndResetStopRequestedId() throws Exception {
        Field stopRequestedId = mPhoneAudioManager.getClass().getDeclaredField("mStopRequestedId");
        stopRequestedId.setAccessible(true);
        stopRequestedId.set(mPhoneAudioManager, 72);
        Method privateMethod = PhoneAudioManager.class.getDeclaredMethod("checkAndResetStopRequestedId", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
    }

   /**
     * @brief  test case for isAppleDevice.
     */
    @Test
    public void test_isAppleDevice() throws Exception {
        mPhoneAudioManager.isAppleDevice("deviceId");
    }

    /**
     * @brief  test case for onMuteStateRingtoneChanged.
     */
    @Test
    public void test_onMuteStateRingtoneChanged() throws Exception {
        Object ringtoneMuteCallback = createInnerClassobject("RingtoneMuteCallback");

        Method privateMethod = ringtoneMuteCallback.getClass().getDeclaredMethod("onMuteStateRingtoneChanged", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ringtoneMuteCallback, 1);
    }

    /**
     * @brief  test case for run in a subclass-RetryTimerTask
     */
    @Test
    public void test_run_inRetryTimerTask() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$RetryTimerTask");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief  test case for run in a subclass-RetryTimerTask with mAudioMicManager not null.
     */
    @Test
    public void test_run_withAudioMicManager() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$RetryTimerTask");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Field field3 = mPhoneAudioManager.getClass().getDeclaredField("mAudioMicManager");
        field3.setAccessible(true);
        AudioMicManager mAudioMicManager = mock(AudioMicManager.class);
        field3.set(mPhoneAudioManager, mAudioMicManager);
        Field field = mPhoneAudioManager.getClass().getDeclaredField("mMicManagerEventState");
        field.setAccessible(true);
        field.set(mPhoneAudioManager, 2);
        Field field1 = mPhoneAudioManager.getClass().getDeclaredField("mIsCallAudioMapAvailable");
        field1.setAccessible(true);
        field1.set(mPhoneAudioManager, true);
        Field field2 = mPhoneAudioManager.getClass().getDeclaredField("mLastRequestMicId");
        field2.setAccessible(true);
        field2.set(mPhoneAudioManager, 72);
        Method privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief  test case for cancel in a subclass-RetryTimerTask
     */
    @Test
    public void test_cancel_inRetryTimerTask() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$RetryTimerTask");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("cancel");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief  test case for startMicRetryTimer.
     */
    @Test
    public void test_startMicRetryTimer() throws Exception {
        Method privateMethod = mPhoneAudioManager.getClass().getDeclaredMethod("startMicRetryTimer");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case for startMicRetryTimer with mPhoneServiceManager not null
     */
    @Test
    public void test_startMicRetryTimer_withPsmNotnull() throws Exception {
        Method privateMethod = mPhoneAudioManager.getClass().getDeclaredMethod("startMicRetryTimer");
        privateMethod.setAccessible(true);
        Field field1 = PhoneAudioManager.class.getDeclaredField("mPhoneServiceManager");
        field1.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field1.set(mPhoneAudioManager, phoneServiceManager);
        when(phoneServiceManager.getActiveProjectionProfile()).thenReturn(6);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case for startMicRetryTimer with timerStarted true.
     */
    @Test
    public void test_startMicRetryTimer_timerStartedFalse() throws Exception {
        setPrivateField("mTimerStarted", true );
        Method privateMethod = mPhoneAudioManager.getClass().getDeclaredMethod("startMicRetryTimer");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneAudioManager);
    }

    /**
     * @brief  test case for onMicEvent with timerStarted true.
     */
    @Test
    public void test_onMicEvent_() throws Exception {
        setPrivateField("mTimerStarted", true);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager$MicChangeCallBack");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneAudioManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mPhoneAudioManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("onMicEvent",int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj,1);
    }

    /**
     * @brief  test case for onMuteStateRingtoneChanged with instance of iAudioManagerInterface not null.
     */
    @Test
    public void test_onMuteStateRingtoneChanged_iAudioManagerInterfaceNotNull() throws Exception {
        setPrivateField("mIAudioManagerInterface", mIAudioManagerInterface);
        Object ringtoneMuteCallback = createInnerClassobject("RingtoneMuteCallback");
        Method privateMethod = ringtoneMuteCallback.getClass().getDeclaredMethod("onMuteStateRingtoneChanged", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ringtoneMuteCallback, 1);
    }

}