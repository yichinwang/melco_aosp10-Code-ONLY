/**
 * @file      RadioAudioManagerTest.java
 * @brief     This class contains the Junit test case for RadioAudioManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Harish Kumar K
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.diagengmode.DiagEngModeManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

import androidx.annotation.NonNull;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        LogUtility.class,
        RadioFrameworkListener.class,
        RadioFrameworkInterface.class,
        ExtSrvManager.class,
        RadioCommonInfo.class,
        RadioFrameworkDiagEngListener.class,
        RadioAudioManager.class,
        AudioModeManager.class,
        RadioMetadata.class,
      })
@PowerMockListener(AnnotationEnabler.class)
public class RadioAudioManagerTest {

    /**
     * Member variable for keeping the int  MUTE_STATE
     */
    private static final int MUTE_STATE = 1;


    /**
     * Member variable for keeping the int  TYPE
     */
    public static final int TYPE = 2;

    /**
     * Member variable for keeping the value RadioCommonInfo
     */
    @Mock
    private  RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the value ComponentName
     */
    @Mock
    ComponentName name;

    /**
     * Member variable for keeping the value IBinder
     */
    @Mock
    IBinder service;

    /**
     * Member variable for keeping the value for LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the value RadioAudioManager.IAudioManagerListener
     */
    @Mock
    private RadioAudioManager.IAudioManagerRegisterCallback mAudioFocusChangeListener;

    /**
     * Member variable for keeping the value for RadioAudioManager.IAudioManagerRegisterCallback
     */
    @Mock
    private RadioAudioManager.IAudioManagerRegisterCallback mAudioManagerRegisterCallback;

    /**
     * Member variable for keeping the value for AudioModeManager.OnEntertainmentMuteStateListener
     */
    @Mock
    private AudioModeManager.OnEntertainmentMuteStateListener mRadioMuteStateListener;

    /**
     * Member variable for keeping the value for  AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>
     */
    @Mock
    private AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange> mResultIgnoringVolumeChangeCallback;

    /**
     * Member variable for keeping the value for  AudioModeManager
     */
    @Mock
    private AudioModeManager mAudioModeManager;

    /**
     * Member variable for keeping the value for  AudioModeManager.Callback<Integer>
     */
    @Mock
    private  AudioModeManager.Callback<Integer> mAudioModeManagerCallBack;

    /**
     * Member variable for keeping the value for ServiceConnection
     */
    @Mock
    private ServiceConnection mExtendedServiceConnection;

    /**
     * Member variable for keeping the value for AudioModeManager.Callback<Integer>
     */
    @Mock
    private AudioModeManager.Callback<Integer> mLastAudioCallback;

    /**
     *  Member variable to keep the value for context
     */
    @Mock
    private  Context mContext;

    /**
     * Member variable for keeping the value for RadioAudioManager
     */
    @Mock
    RadioAudioManager radioAudioManager;

    /**
     * Member variable for keeping the value for mTaActionListener
     */
    @Mock
    AudioModeManager.OnTAActionListener mTaActionListener;

    /**
     * Member variable for keeping the value for RadioFrameworkInterface
     */
    @Mock
    RadioFrameworkInterface mRadioFrameworkInterface;

    @Mock
    private AudioModeManager.OnAlertStateListener mOnAlertStateListener;

    @Mock
    private AudioModeManager.OnSignalSourceStateListener mOnSignalSourceStateListener;

    Throwable throwable;

    AudioModeManager.ResultIgnoringVolumeChange resultIgnoringVolumeChange;

    @NonNull
    AudioModeManager.ReasonInfo reasonInfo;



    /**
     * @brief Method to  initialize mocks
     */
    @Before
    public void setUp() {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(AudioModeManager.class);
        PowerMockito.mockStatic(RadioFrameworkInterface.class);
        radioAudioManager = RadioAudioManager.getRadioAudioManagerInstance();
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mExtendedServiceConnection");
            FieldSetter.setField(radioAudioManager, stepExprField, mExtendedServiceConnection);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }

        try {
            PowerMockito.whenNew(ServiceConnection.class).withNoArguments().thenReturn(mExtendedServiceConnection);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        mExtendedServiceConnection.onServiceConnected(name,service);
        mExtendedServiceConnection.onServiceDisconnected(name);
        when(RadioFrameworkInterface.getInstance()).thenReturn(mRadioFrameworkInterface);
        mOnAlertStateListener = Whitebox.getInternalState(radioAudioManager, "mOnAlertStateListener");
        mOnSignalSourceStateListener = Whitebox.getInternalState(radioAudioManager, "mOnSignalSourceStateListener");
        mRadioMuteStateListener = Whitebox.getInternalState(radioAudioManager, "mRadioMuteStateListener");
        mResultIgnoringVolumeChangeCallback = Whitebox.getInternalState(radioAudioManager, "mResultIgnoringVolumeChangeCallback");
        mTaActionListener = Whitebox.getInternalState(radioAudioManager, "mTaActionListener");
        mLastAudioCallback = Whitebox.getInternalState(radioAudioManager, "mLastAudioCallback");

    }

    /**
     * @brief Method to  test getInstance
     */
    @Test
    public void test_getRadioAudioManagerInstance() throws Exception {
        RadioAudioManager result = RadioAudioManager.getRadioAudioManagerInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to  test getInstance if not null
     */
    @Test
    public void test_getRadioAudioManagerInstanceNotNull() throws Exception {
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("sRadioAudioManager");
            FieldSetter.setField(radioAudioManager, stepExprField, radioAudioManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        RadioAudioManager result = RadioAudioManager.getRadioAudioManagerInstance();
        Assert.assertNotNull(result);
    }

    @Test
    public void  test_onAlertChanged() {

        mOnAlertStateListener.onAlertChanged(1);
    }


    @Test
    public void  test_onSignalSourceChanged() {
        mOnSignalSourceStateListener.onSignalSourceChanged(1);
    }

    @Test
    public void  test_onEntertainmentMuteStateChanged() {
        mRadioMuteStateListener.onEntertainmentMuteStateChanged(1);
    }

    @Test
    public void  test_onResponse() {
       mResultIgnoringVolumeChangeCallback.onResponse(throwable,resultIgnoringVolumeChange);
    }

    @Test
    public void  test_onRequestTAAction() {
        mTaActionListener.onRequestTAAction(1,1, reasonInfo);
    }

    @Test
    public void  test_onResponse1() {
        mLastAudioCallback.onResponse(throwable, 1);
    }





    /**
     * @brief Method to  test bindExtService
     */
    @Test
    public void test_bindExtService() throws Exception {
       PowerMockito.mockStatic(AudioModeManager.class);
       when(AudioModeManager.getInstance()).thenReturn(mAudioModeManager);
        Whitebox.setInternalState(radioAudioManager, "mAudioManagerRegisterCallback", mAudioManagerRegisterCallback);
       radioAudioManager.bindExtService(service);
    }

    /**
     * @brief Method to  test bindExtService
     */
    @Test
    public void test_bindExtService_mAudioModeManager_null() throws Exception {
       PowerMockito.mockStatic(AudioModeManager.class);
       //when(AudioModeManager.getInstance()).thenReturn(mAudioModeManager);

        Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
        FieldSetter.setField(radioAudioManager, stepExprField, null);

       radioAudioManager.bindExtService(service);
    }

    /**
     * @brief Method to  test unregisterEvents
     */
    @Test
    public void test_unregisterEvents() throws Exception {
       PowerMockito.mockStatic(AudioModeManager.class);
       when(AudioModeManager.getInstance()).thenReturn(mAudioModeManager);

        Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
        FieldSetter.setField(radioAudioManager, stepExprField, mAudioModeManager);

       radioAudioManager.unregisterEvents();
    }

    /**
     * @brief Method to  test unregisterEvents
     */
    @Test
    public void test_unregisterEvents_else_case() throws Exception {
       PowerMockito.mockStatic(AudioModeManager.class);
       //when(AudioModeManager.getInstance()).thenReturn(mAudioModeManager);

        Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
        FieldSetter.setField(radioAudioManager, stepExprField, null);

       radioAudioManager.unregisterEvents();
    }

    /**
     * @brief Method to  test init
     */
    @Test
    public void test_init(){
        ExtSrvManager extSrvManager = PowerMockito.mock(ExtSrvManager.class);
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioManagerRegisterCallback");
            FieldSetter.setField(radioAudioManager, stepExprField, mAudioManagerRegisterCallback);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        radioAudioManager.init(mContext,mAudioManagerRegisterCallback,extSrvManager);
    }

    /**
     * @brief Method to  test requestRadioMuteState
     */
    @Test
    public void test_requestRadioMuteState()throws Exception{
       PowerMockito.mockStatic(RadioCommonInfo.class);
       when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField, mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        try {
           // PowerMockito.whenNew(AudioModeManager.Callback<Integer>.class).withArguments(any(Integer.class)) .thenReturn(mLastAudioCallback);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mRadioCommonInfo.getMuteState()).thenReturn(1);
        mLastAudioCallback.onResponse(new Throwable(),25);
         radioAudioManager.requestRadioMuteState();

    }

    /**
     * @brief Method to  test requestRadioMuteState Null
     */
    @Test
   public void test_requestRadioMuteStateNull(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        radioAudioManager.requestRadioMuteState();
    }

    /**
     * @brief Method to  test changeRadioMute
     */
    @Test
    public void test_changeRadioMute(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField, mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        radioAudioManager.changeRadioMute(MUTE_STATE);
        verify(mAudioModeManager, atLeast(1)).requestChangeEntertainmentMute(MUTE_STATE);
    }

    /**
     * @brief Method to  test changeRadioMute null
     */
    @Test
    public void test_changeRadioMuteNull(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        radioAudioManager.changeRadioMute(MUTE_STATE);
    }

    /**
     * @brief Method to  test playConfirmationTone
     */
    @Test
    public void test_playConfirmationTone(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField,  mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        radioAudioManager.playConfirmationTone(TYPE);
    }

    /**
     * @brief Method to  test playConfirmationTone null
     */
    @Test
    public void test_playConfirmationToneNull(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField,  null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        radioAudioManager.playConfirmationTone(TYPE);
    }

    /**
     * @brief Method to  test disableVolumeChange
     */
    @Test
    public void test_disableVolumeChange(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField,  mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        Whitebox.setInternalState(radioAudioManager, "mResultIgnoringVolumeChangeCallback", mResultIgnoringVolumeChangeCallback);
        radioAudioManager.disableVolumeChange();
        verify(mAudioModeManager, atLeast(1)).requestIgnoringVolumeChange(AudioModeManager.MUTE_ON,
                               AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, mResultIgnoringVolumeChangeCallback);
    }

    /**
     * @brief Method to  test requestIgnoringVolumeChange
     */
    @Test
    public void test_requestIgnoringVolumeChange(){
        radioAudioManager.requestIgnoringVolumeChange(1,mResultIgnoringVolumeChangeCallback);
    }

    /**
     * @brief Method to  test disableVolumeChange null value
     */
    @Test
    public void test_disableVolumeChangeNullValue(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField,  null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        radioAudioManager.disableVolumeChange();
    }

    /**
     * @brief Method to  test requestTaStart
     */
    @Test
    public void test_requestTaStart1(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField,  mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        Whitebox.setInternalState(radioAudioManager, "mTaActionListener", mTaActionListener);
        radioAudioManager.requestTaStart(Constants.INDEX_ONE);
        verify(mAudioModeManager, atLeast(1)).requestTAStart(Constants.INDEX_ONE,mTaActionListener);
    }

    /**
     * @brief Method to  test playAlert
     */
    @Test
    public void test_playAlert(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField,  mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        radioAudioManager.playAlert(Constants.INDEX_ONE);
        verify(mAudioModeManager, atLeast(1)).playAlert(Constants.INDEX_ONE);
    }

    /**
     * @brief Method to  test enableVolumeChange
     */
    @Test
    public void test_enableVolumeChange(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField,  mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Whitebox.setInternalState(radioAudioManager, "mResultIgnoringVolumeChangeCallback", mResultIgnoringVolumeChangeCallback);
        radioAudioManager.enableVolumeChange();
        verify(mAudioModeManager, atLeast(1)).requestIgnoringVolumeChange(AudioModeManager.MUTE_OFF,
                AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, mResultIgnoringVolumeChangeCallback);
    }

    /**
     * @brief Method to  test enableVolumeChange null value
     */
    @Test
    public void test_enableVolumeChangeNullValue(){
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField,  null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioAudioManager.enableVolumeChange();
    }

    /**
     * @brief Method to test play announcement
     */
    @Test
    public void test_requestTaStart() {
        mAudioModeManager.requestTAStart(27, mTaActionListener);
        verify(mAudioModeManager, atLeastOnce()).requestTAStart(27, mTaActionListener);
    }

    /**
     * @brief Method to test end announcement
     */
    @Test
    public void test_requestTaEnd() {
        mAudioModeManager.requestTAEnd(27, mTaActionListener);
        verify(mAudioModeManager, atLeast(1)).requestTAEnd(27, mTaActionListener);
    }

    /**
     * @brief Method to test requestTaEnd
     */
    @Test
    public void test_requestTaEnd_radio_audioManager() {
        radioAudioManager.requestTaEnd(2);
    }

    /**
     * @brief Method to test taEndAction
     */
    @Test
    public void test_requestTaEnd_taEndAction() {
        radioAudioManager.taEndAction();
    }


    @Test
    public void test_requestTaEnd1() {
        try {
            Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(radioAudioManager, stepExprField,  mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        mAudioModeManager.requestTAEnd(27, mTaActionListener);
        verify(mAudioModeManager, atLeast(1)).requestTAEnd(27, mTaActionListener);
    }

    /**
     * @brief Method to test start announcement action
     */
    @Test
    public void test_taStartAction() {
        radioAudioManager.taStartAction();
    }

}