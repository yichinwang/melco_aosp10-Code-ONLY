/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isA;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioSystem;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AudioMicService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioMicService;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IAudioMicService.Stub.class, ExtSrvManager.class,
        VehiclePowerServiceManager.class, AudioSystem.class, DLog.class})
public class AudioMicManagerIntegrationTests {
    IBinder mIBinderMock;
    IBinder mIBinderMockESM;
    IBinder mIBinderMockVPS;
    private AudioMicService mAudioMicService;
    private IAudioMicService.Stub mIAudioMicServiceStub;
    private IVehiclePowerServiceListener mVehiclePowerServiceListener;

    @Mock
    private DLog mLogMock;

    //Startup services
    private VehiclePowerServiceManager mVehiclePowerServiceManager;
    private ExtSrvManager mExtSrvManager;

    private void clearAll() {
        mIBinderMock = null;
        mIBinderMockESM = null;
        mIBinderMockVPS = null;
        mAudioMicService = null;
        mIAudioMicServiceStub = null;
        mVehiclePowerServiceListener = null;
        mVehiclePowerServiceManager = null;
        mExtSrvManager = null;
    }

    /**
     * For useful testing, we simulate working of AudioMicService For this we mocked all services
     */
    private void startAudioMicService() {
        try {
            mockStartupServices();
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        Intent mockedIntent = PowerMockito.mock(Intent.class);
        Bundle mockedBundle = PowerMockito.mock(Bundle.class);
        PowerMockito.when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        PowerMockito.when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);

        mAudioMicService = new AudioMicService();
        mAudioMicService.onCreate();
        mAudioMicService.onStartCommand(mockedIntent, 0, 0);

    }

    /**
     * Here we mocked all services and added implementation for methods of these services
     *
     * @throws RemoteException
     */
    private void mockStartupServices() throws RemoteException {
        mockStatic(ExtSrvManager.class);
        mockStatic(VehiclePowerServiceManager.class);
        mIBinderMockESM = PowerMockito.mock(IBinder.class);
        mIBinderMockVPS = PowerMockito.mock(IBinder.class);
        mExtSrvManager = PowerMockito.mock(ExtSrvManager.class);
        mVehiclePowerServiceManager = PowerMockito.mock(VehiclePowerServiceManager.class);

        mockExtServMng();
        mockVhcPwrServMng();
    }

    /**
     * Extended Service Manager stores binder of AMicService. We receive AMicService binder with
     * implementation and store here into mIAudioModeServiceStub. This binder is used into
     * AudioMicManager.
     */
    private void mockExtServMng() {

        when(mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(mIBinderMockVPS);

        Mockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        //For "implement" mocked methods we use doAnswer. We define when this code has been invoked.
        //(InvocationOnMock invocation) is array of arguments, which were passed to the calling
        // method. Using spy() we can check object state and all methods which were called

        doAnswer((InvocationOnMock invocation) -> {
            mIAudioMicServiceStub = spy((IAudioMicService.Stub) invocation.getArguments()[1]);
            return null;
        }).when(mExtSrvManager).addService(eq(Const.AUDIO_MIC_SERVICE),
                isA(IAudioMicService.Stub.class));
    }

    /**
     * Vehicle Power Service Manager is used for notification AMM about changes of power mode. This
     * manager Starts, Stops, Restarts, Resumes AMicService. We get implementation of listener for
     * this service and store here.
     *
     * @throws RemoteException
     */
    private void mockVhcPwrServMng() throws RemoteException {
        Mockito.when(
                VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        doAnswer((InvocationOnMock invocation) -> {
            mVehiclePowerServiceListener =
                    (IVehiclePowerServiceListener.Stub) invocation.getArguments()[0];
            mVehiclePowerServiceListener.onAppStart();
            return null;
        }).when(mVehiclePowerServiceManager).subscribeFWService(
                notNull(IVehiclePowerServiceListener.class),
                anyString());
    }

    @Before
    public void preconditions() {
        mIBinderMock = mock(IBinder.class);

        mockStatic(DLog.class);
        when(DLog.getInstanceForAudMicMgr()).thenReturn(mLogMock);
        when(DLog.getInstanceForAudMicSrv()).thenReturn(mLogMock);

        startAudioMicService();

        mockStatic(IAudioMicService.Stub.class);
        Mockito.when(IAudioMicService.Stub.asInterface(mIBinderMock)).thenReturn(
                mIAudioMicServiceStub);
    }

    @After
    public void stopAll() {
        try {
            mVehiclePowerServiceListener.onAppStop();
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        mAudioMicService.onDestroy();
        clearAll();
    }

    @Test
    public void REF_873_IT_AudioMicService_startup() {
        Intent mockedIntent = PowerMockito.mock(Intent.class);
        Bundle mockedBundle = PowerMockito.mock(Bundle.class);
        PowerMockito.when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        PowerMockito.when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());

        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);

        AudioMicService audioMicService = new AudioMicService();
        BroadcastReceiver receiver = Whitebox.getInternalState(audioMicService,
                "mExtSrvMgnBroadcastReceiver");

        audioMicService.onCreate();
        Assert.assertNotNull(Context.getBroadcast(receiver));

        Assert.assertEquals(mAudioMicService.onStartCommand(mockedIntent, 0, 0),
                Service.START_STICKY);

        verify(mExtSrvManager, times(1)).addService(eq(Const.AUDIO_MIC_SERVICE),
                isA(IAudioMicService.Stub.class));
    }

    @Test
    public void REF_875_IT_AudioMicServie_shutdown() {
        try {
            mVehiclePowerServiceListener.onAppStop();
            verify(mVehiclePowerServiceManager, times(1)).stopCompleteEfw(
                    AudioMicService.class.getCanonicalName());
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void REF_869_IT_requestMic_low_priority_granted() {
        final int LOW_PRIORITY_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME;

        AudioMicManager.setBinder(mIBinderMock);
        AudioMicManager audioMicManager = AudioMicManager.getInstance();

        AudioMicManager.OnMicEventListener onMicEventListenerLow = mock(
                AudioMicManager.OnMicEventListener.class);

        audioMicManager.requestMic(LOW_PRIORITY_ID, onMicEventListenerLow);
        verify(onMicEventListenerLow, times(1)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, LOW_PRIORITY_ID);

    }

    @Test
    public void REF_868_IT_requestMic_high_while_low_priority_granted() {
        final int HIGH_PRIORITY_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
        final int LOW_PRIORITY_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME;

        AudioMicManager.setBinder(mIBinderMock);
        AudioMicManager audioMicManager = AudioMicManager.getInstance();

        AudioMicManager.OnMicEventListener onMicEventListenerLow = mock(
                AudioMicManager.OnMicEventListener.class);
        AudioMicManager.OnMicEventListener onMicEventListenerHigh = mock(
                AudioMicManager.OnMicEventListener.class);

        audioMicManager.requestMic(LOW_PRIORITY_ID, onMicEventListenerLow);
        verify(onMicEventListenerLow, times(1))
                .onMicEvent(AudioMicManager.EVENT_GRANTED, LOW_PRIORITY_ID);

        audioMicManager.requestMic(HIGH_PRIORITY_ID, onMicEventListenerHigh);
        verify(onMicEventListenerLow, times(1)).onMicEvent(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, HIGH_PRIORITY_ID);

        verify(onMicEventListenerHigh, times(1))
                .onMicEvent(AudioMicManager.EVENT_GRANTED, HIGH_PRIORITY_ID);
    }

    @Test
    public void REF_872_IT_requestMic_low_while_high_priority_not_granted() {
        final int HIGH_PRIORITY_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
        final int LOW_PRIORITY_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME;

        AudioMicManager.setBinder(mIBinderMock);
        AudioMicManager audioMicManager = AudioMicManager.getInstance();

        AudioMicManager.OnMicEventListener onMicEventListenerLow = mock(
                AudioMicManager.OnMicEventListener.class);
        AudioMicManager.OnMicEventListener onMicEventListenerHigh = mock(
                AudioMicManager.OnMicEventListener.class);

        audioMicManager.requestMic(HIGH_PRIORITY_ID, onMicEventListenerHigh);
        verify(onMicEventListenerHigh, times(1)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, HIGH_PRIORITY_ID);

        audioMicManager.requestMic(LOW_PRIORITY_ID, onMicEventListenerLow);
        verify(onMicEventListenerLow, times(1)).onMicEvent(
                AudioMicManager.EVENT_NOT_GRANTED, LOW_PRIORITY_ID);
    }


    @Test
    public void REF_871_IT_Carplay() {
        final int LOW_PRIORITY_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME;

        AudioMicManager.setBinder(mIBinderMock);
        AudioMicManager audioMicManager = AudioMicManager.getInstance();

        AudioMicManager.OnMicEventListener onMicEventListener = mock(
                AudioMicManager.OnMicEventListener.class);

        audioMicManager.requestMic(LOW_PRIORITY_ID, onMicEventListener);
        verify(onMicEventListener, times(1)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, LOW_PRIORITY_ID);
    }

    @Test
    public void REF_25525_IT_Alexa_Wakeup_Word_to_Alexa_VR() {
        final int ALEXA_WAKEUP_WORD_ID =
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD;
        final int ALEXA_VR_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;

        AudioMicManager.setBinder(mIBinderMock);
        AudioMicManager audioMicManager = AudioMicManager.getInstance();

        AudioMicManager.OnMicEventListener onMicEventListenerAlexaAdapter = mock(
                AudioMicManager.OnMicEventListener.class);

        audioMicManager.setTransient(ALEXA_WAKEUP_WORD_ID, true);
        audioMicManager.requestMic(ALEXA_WAKEUP_WORD_ID, onMicEventListenerAlexaAdapter);
        audioMicManager.requestMic(ALEXA_VR_ID, onMicEventListenerAlexaAdapter);
        audioMicManager.releaseMic(ALEXA_WAKEUP_WORD_ID, onMicEventListenerAlexaAdapter);
        audioMicManager.releaseMic(ALEXA_VR_ID, onMicEventListenerAlexaAdapter);

        verify(onMicEventListenerAlexaAdapter, times(2)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, ALEXA_WAKEUP_WORD_ID);
        verify(onMicEventListenerAlexaAdapter, times(1)).onMicEvent(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, ALEXA_VR_ID);
        verify(onMicEventListenerAlexaAdapter, times(1)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, ALEXA_VR_ID);
    }

    @Test
    public void REF_25525_IT_Alexa_Wakeup_Word_to_Carplay_Tel() {
        final int ALEXA_WAKEUP_WORD_ID =
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD;
        final int CARPLAY_TEL_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY;

        AudioMicManager.setBinder(mIBinderMock);
        AudioMicManager audioMicManager = AudioMicManager.getInstance();

        AudioMicManager.OnMicEventListener onMicEventListenerWakeupWord = mock(
                AudioMicManager.OnMicEventListener.class);
        AudioMicManager.OnMicEventListener onMicEventListenerCarplayTel = mock(
                AudioMicManager.OnMicEventListener.class);

        audioMicManager.setTransient(ALEXA_WAKEUP_WORD_ID, true);

        audioMicManager.requestMic(ALEXA_WAKEUP_WORD_ID, onMicEventListenerWakeupWord);

        audioMicManager.requestMic(CARPLAY_TEL_ID, onMicEventListenerCarplayTel);

        audioMicManager.releaseMic(ALEXA_WAKEUP_WORD_ID, onMicEventListenerWakeupWord);

        audioMicManager.releaseMic(CARPLAY_TEL_ID, onMicEventListenerCarplayTel);


        verify(onMicEventListenerWakeupWord, times(2)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, ALEXA_WAKEUP_WORD_ID);

        verify(onMicEventListenerWakeupWord, times(1)).onMicEvent(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, CARPLAY_TEL_ID);

        verify(onMicEventListenerCarplayTel, times(1)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, CARPLAY_TEL_ID);
    }

    @Test
    public void REF_25525_IT_Alexa_Wakeup_Word_to_Alexa_VR_to_Other_App() {
        final int WUW = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD;
        final int VR = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        final int AA = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE;

        AudioMicManager.setBinder(mIBinderMock);
        AudioMicManager alexaApp = AudioMicManager.getInstance();
        AudioMicManager androidAuto = AudioMicManager.getInstance();

        AudioMicManager.OnMicEventListener onMicEventListenerWUW = mock(
                AudioMicManager.OnMicEventListener.class);
        AudioMicManager.OnMicEventListener onMicEventListenerVR = mock(
                AudioMicManager.OnMicEventListener.class);
        AudioMicManager.OnMicEventListener onMicEventListenerAA = mock(
                AudioMicManager.OnMicEventListener.class);

        //Setting up Wakeup Word for transient mic
        alexaApp.setTransient(WUW, true);
        alexaApp.requestMic(WUW, onMicEventListenerWUW);
        alexaApp.requestMic(VR, onMicEventListenerVR);
        alexaApp.releaseMic(WUW, onMicEventListenerWUW);
        //Wakeup Word regains after VR release
        alexaApp.releaseMic(VR, onMicEventListenerVR);

        verify(onMicEventListenerWUW, times(2)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, WUW);
        verify(onMicEventListenerWUW, times(1)).onMicEvent(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, VR);
        verify(onMicEventListenerVR, times(1)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, VR);
        reset(onMicEventListenerWUW);
        reset(onMicEventListenerVR);

        //Other app request and release causes regain
        androidAuto.requestMic(AA, onMicEventListenerAA);
        alexaApp.releaseMic(WUW, onMicEventListenerWUW);
        androidAuto.releaseMic(AA, onMicEventListenerAA);

        verify(onMicEventListenerWUW, times(1)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, WUW);
        verify(onMicEventListenerWUW, times(1)).onMicEvent(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, AA);
        verify(onMicEventListenerAA, times(1)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, AA);
        reset(onMicEventListenerWUW);
        reset(onMicEventListenerAA);

        //Wakeup Word releases itself
        alexaApp.releaseMic(WUW, onMicEventListenerWUW);
        //Other app request and release must not cause regain
        androidAuto.requestMic(AA, onMicEventListenerAA);
        androidAuto.releaseMic(AA, onMicEventListenerAA);

        verify(onMicEventListenerWUW, never()).onMicEvent(AudioMicManager.EVENT_GRANTED, WUW);
        verify(onMicEventListenerWUW, never()).onMicEvent(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, AA);
        verify(onMicEventListenerAA, times(1)).onMicEvent(
                AudioMicManager.EVENT_GRANTED, AA);
        reset(onMicEventListenerWUW);
        reset(onMicEventListenerAA);
    }
}
