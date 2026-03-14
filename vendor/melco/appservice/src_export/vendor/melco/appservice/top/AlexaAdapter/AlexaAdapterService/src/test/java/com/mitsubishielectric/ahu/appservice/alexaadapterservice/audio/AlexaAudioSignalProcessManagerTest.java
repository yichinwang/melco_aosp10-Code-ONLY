/**
 * @file        AlexaAudioSignalProcessManagerTest.java
 * Class used to test audio signal process manager.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio;

import android.os.Handler;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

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

import static org.mockito.Mockito.*;

/**
 * Class used to test audio signal process manager.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, LogdogCyclicData.class, ExtSrvManager.class,
        AlexaAudioSignalProcessManager.class, AudioSignalProcessingService.class})
public class AlexaAudioSignalProcessManagerTest {

    /**
     * Variable to store the object of Handler.
     */
    @Mock
    private Handler mHandler;

    /**
     * Variable to store the object of AlexaAdapterLog.
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of Runnable.
     */
    @Mock
    private Runnable mCheckSignalProcessBinderAction;

    /**
     * Variable to store the object of AlexaAudioSignalProcessManager.
     */
    private AlexaAudioSignalProcessManager mAlexaAudioSignalProcessManager;

    /**
     * Variable to store the object of audio signal processing service.
     */
    @Mock
    private AudioSignalProcessingService mAudioSignalProcessingService;

    /**
     * Method to setup test app.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(AudioSignalProcessingService.class);
        mLogUtility = PowerMockito.mock(AlexaAdapterLog.class);
        MockitoAnnotations.openMocks(this);
        mAlexaAudioSignalProcessManager = AlexaAudioSignalProcessManager.getInstance();
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils", mLogUtility);
        Whitebox.setInternalState(mAlexaAudioSignalProcessManager,
                "mLogUtility", mLogUtility);
        mCheckSignalProcessBinderAction = Whitebox.getInternalState(mAlexaAudioSignalProcessManager,
                "mCheckSignalProcessBinderAction");
        Whitebox.setInternalState(mAlexaAudioSignalProcessManager,
                "mHandler", mHandler);
        Whitebox.setInternalState(mAlexaAudioSignalProcessManager, "mSignalProcessingService",
                mAudioSignalProcessingService);
        PowerMockito.when(AlexaAdapterLog.getLogInstance())
                .thenReturn(mLogUtility);
    }

    /**
     * Method to test the set the binder.
     */
    @Test
    public void test_setBinder() {
        IBinder iBinder = mock(IBinder.class);
        mAlexaAudioSignalProcessManager.setBinder(iBinder);
        verify(mHandler).removeCallbacks(mCheckSignalProcessBinderAction);
    }

    /**
     * method to test setBinder null.
     */
    @Test
    public void test_setBinder_null() {
        mAlexaAudioSignalProcessManager.setBinder(null);
        verify(mHandler).postDelayed(mCheckSignalProcessBinderAction,
                Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
    }

    /**
     * method to test setBinder nullHandler.
     */
    @Test
    public void test_setBinder_nullHandler() {
        Whitebox.setInternalState(mAlexaAudioSignalProcessManager, "mHandler", (Object) null);
        mAlexaAudioSignalProcessManager.setBinder(null);
        verify(mHandler, never()).postDelayed(mCheckSignalProcessBinderAction,
                Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
    }

    /**
     * method to test init.
     */
    @Test
    public void test_init() {
        Whitebox.setInternalState(mAlexaAudioSignalProcessManager, "mIsInitialized",
                false);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(extSrvManager);
        mAlexaAudioSignalProcessManager.init();
        verify(extSrvManager).getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
    }

    /**
     * method to test init extSrvMgrNull.
     */
    @Test
    public void test_init_extSrvMgrNull() {
        Whitebox.setInternalState(mAlexaAudioSignalProcessManager, "mIsInitialized",
                false);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(null);
        mAlexaAudioSignalProcessManager.init();
        verify(extSrvManager, never()).getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
    }

    /**
     * method to test init serviceInitialized.
     */
    @Test
    public void test_init_serviceInitialized() {
        Whitebox.setInternalState(mAlexaAudioSignalProcessManager, "mIsInitialized",
                true);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        mAlexaAudioSignalProcessManager.init();
        verify(extSrvManager, never()).getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
    }

    /**
     * Method to test startSignalProcessing.
     */
    @Test
    public void test_startWuW() {
        mAlexaAudioSignalProcessManager.startSignalProcessing();
        verify(mAudioSignalProcessingService).setMode(AudioSignalProcessingService.USECASE_ALEXA_VR,
                AudioSignalProcessingService.SAMPLING_16000);
        verify(mAudioSignalProcessingService).setConfigData(Constants.ALEXA_WUW_VR_CONFIG);
        verify(mAudioSignalProcessingService).start();
    }

    /**
     * Method to test startWuW_signalProcessingServiceNull.
     */
    @Test
    public void test_startWuW_signalProcessingServiceNull() {
        Whitebox.setInternalState(mAlexaAudioSignalProcessManager, "mSignalProcessingService",
                (Object) null);
        mAlexaAudioSignalProcessManager.startSignalProcessing();
        verify(mAudioSignalProcessingService, never()).setMode(AudioSignalProcessingService.USECASE_ALEXA_VR,
                AudioSignalProcessingService.SAMPLING_16000);
        verify(mAudioSignalProcessingService, never()).setConfigData(Constants.ALEXA_WUW_VR_CONFIG);
        verify(mAudioSignalProcessingService, never()).start();
    }

    /**
     * Method to test stopSignalProcessing.
     */
    @Test
    public void test_stopWuW() {
        mAlexaAudioSignalProcessManager.stopSignalProcessing();
        verify(mAudioSignalProcessingService).stop();
    }

    /**
     * Method to test stopWuW_signalProcessService.
     */
    @Test
    public void test_stopWuW_signalProcessService() {
        Whitebox.setInternalState(mAlexaAudioSignalProcessManager, "mSignalProcessingService",
                (Object) null);
        mAlexaAudioSignalProcessManager.stopSignalProcessing();
        verify(mAudioSignalProcessingService, never()).stop();
    }

    @Test
    public void test_checkSignalProcessBinderAction() {
        mCheckSignalProcessBinderAction = Whitebox.getInternalState(mAlexaAudioSignalProcessManager,
                "mCheckSignalProcessBinderAction");
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(extSrvManager);
        mCheckSignalProcessBinderAction.run();
        verify(extSrvManager).getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
    }

    @Test
    public void test_checkSignalProcessBinderAction_esmNull() {
        mCheckSignalProcessBinderAction = Whitebox.getInternalState(mAlexaAudioSignalProcessManager,
                "mCheckSignalProcessBinderAction");
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(null);
        mCheckSignalProcessBinderAction.run();
        verify(extSrvManager, never()).getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
    }
}