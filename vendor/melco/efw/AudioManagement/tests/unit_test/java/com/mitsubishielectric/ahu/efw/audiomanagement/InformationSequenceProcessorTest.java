/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InfoControl;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Matchers;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.invocation.InvocationOnMock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.LinkedList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(PowerMockRunner.class)
@PrepareForTest({InformationSequenceProcessor.class,
        AudioSourceIdUtil.class, RequestObject.class, ResponseSynchronousQueue.class})
public class InformationSequenceProcessorTest {

    CpuComManager mCpuComManagerMock = Mockito.mock(CpuComManager.class);

    @Spy
    private InformationSequenceProcessor mInformationSequenceProcessor
            = new InformationSequenceProcessor(mCpuComManagerMock);

    @Before
    public void init() {
    }

    @Test
    public void MRL_2508_UT_001_test_interrupt_priority_type_ecall() throws RemoteException {
        int result = 0;
        try {
            result = Whitebox.invokeMethod(mInformationSequenceProcessor,
                    TestConstants.INTERRUPT_PRIORITY_TYPE_FOR_ID,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
        } catch (Exception e) {
            throw new RemoteException();
        }
        assertEquals(result, InfoControl.PRIORITY_TYPE_ECALL);
    }

    @Test
    public void MRL_2508_UT_002_test_interrupt_priority_type_app_tts() throws RemoteException {
        int result = 0;
        try {
            result = Whitebox.invokeMethod(mInformationSequenceProcessor,
                    TestConstants.INTERRUPT_PRIORITY_TYPE_FOR_ID,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS);
        } catch (Exception e) {
            throw new RemoteException();
        }
        assertEquals(result, InfoControl.PRIORITY_TYPE_APP_TTS);
    }

    @Test
    public void MRL_2508_UT_003_test_interrupt_priority_type_hfp_call_rcall()
            throws RemoteException {
        int result = 0;
        try {
            result = Whitebox.invokeMethod(mInformationSequenceProcessor,
                    TestConstants.INTERRUPT_PRIORITY_TYPE_FOR_ID,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT);
        } catch (Exception e) {
            throw new RemoteException();
        }
        assertEquals(result, InfoControl.PRIORITY_TYPE_HFP_CALL_RCALL);
    }

    @Test
    public void MRL_2508_UT_004_test_interrupt_priority_type_vr() throws RemoteException {
        int result = 0;
        try {
            result = Whitebox.invokeMethod(mInformationSequenceProcessor,
                    TestConstants.INTERRUPT_PRIORITY_TYPE_FOR_ID,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE);
        } catch (Exception e) {
            throw new RemoteException();
        }
        assertEquals(result, InfoControl.PRIORITY_TYPE_VR);
    }

    @Test
    public void MRL_2508_UT_005_test_interrupt_priority_types() throws Exception {
        int priorityType = Whitebox.invokeMethod(mInformationSequenceProcessor,
                TestConstants.INTERRUPT_PRIORITY_TYPE_FOR_ID,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD);
        assertEquals(InfoControl.PRIORITY_TYPE_ENTERTAINMENT, priorityType);

        priorityType = Whitebox.invokeMethod(mInformationSequenceProcessor,
                TestConstants.INTERRUPT_PRIORITY_TYPE_FOR_ID,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT);
        assertEquals(InfoControl.PRIORITY_TYPE_NAV, priorityType);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_interruptPriorityTypeForIdException()
            throws IllegalArgumentException {
        PowerMockito.mockStatic(AudioSourceIdUtil.class);
        when(AudioSourceIdUtil.getPriorityTypeForId(anyInt())).thenReturn(
                TestConstants.ILLEGAL_VALUE_1);
        try {
            Whitebox.invokeMethod(mInformationSequenceProcessor,
                    TestConstants.INTERRUPT_PRIORITY_TYPE_FOR_ID, TestConstants.ILLEGAL_VALUE_2);
        } catch (Exception e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_004_test_process() {
        final int NOT_INVOKED = 0;
        final int INVOKED = 1;

        RequestObject requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, TestConstants.CLIENT_ID_1);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_START);
        LinkedList<RequestObject> requestObjects = new LinkedList<>();
        requestObjects.add(requestObject);

        ResponseSynchronousQueue<InformationInterruptResponse> queue =
                PowerMockito.spy(new ResponseSynchronousQueue<>(true));
        try {
            Mockito.doReturn(null).when(queue).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.INFORMATION_INTERRUPT_RESPONSES, queue);

        mInformationSequenceProcessor.process(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                requestObjects);

        Mockito.verify(queue, Mockito.times(NOT_INVOKED)).offer(Matchers.any());
        try {
            Mockito.verify(queue, Mockito.times(INVOKED)).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
    }

    @Test
    public void MRL_2547_UT_002_test_processSwitchOutputInfo2() {
        final int NOT_INVOKED = 0;
        final int INVOKED = 1;

        mockStatic(AudioSourceIdUtil.class);
        when(AudioSourceIdUtil.getMcpuOutputForAudioSourceId(anyInt()))
                .thenReturn(AudioSourceIdUtil.OUTPUT_INFO2);

        ResponseSynchronousQueue<InformationInterruptResponse> queue =
                PowerMockito.spy(new ResponseSynchronousQueue<>(true));
        try {
            Mockito.doReturn(null).when(queue).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.INFORMATION_INTERRUPT_RESPONSES, queue);


        RequestObject requestObject = spy(
                new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                        TestConstants.CLIENT_ID_1));
        requestObject.setCurrentStatus(AudioModeManager.ACTION_STOP);

        LinkedList<RequestObject> requestObjects = new LinkedList<>();
        requestObjects.add(requestObject);
        mInformationSequenceProcessor.process(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                requestObjects);

        Mockito.verify(queue, Mockito.times(NOT_INVOKED)).offer(Matchers.any());
        try {
            Mockito.verify(queue, Mockito.times(INVOKED)).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
    }

    @Test
    public void MRL_2547_UT_003_test_processException() throws InterruptedException {
        ResponseSynchronousQueue<InformationInterruptResponse> synchronousQueue = spy(
                new ResponseSynchronousQueue<>());
        RequestObject requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                TestConstants.CLIENT_ID_1);
        requestObject.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_START);
        LinkedList<RequestObject> requestObjects = new LinkedList<>();
        requestObjects.add(requestObject);
        PowerMockito.doThrow(new InterruptedException()).
                when(synchronousQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS,
                TimeUnit.SECONDS);
        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.INFORMATION_INTERRUPT_RESPONSES,
                synchronousQueue);
        mInformationSequenceProcessor.process(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                requestObjects);
    }

    @Test
    public void MRL_2547_UT_004_test_processSwitchEntFalse() throws InterruptedException {
        mockStatic(AudioSourceIdUtil.class);
        when(AudioSourceIdUtil.getMcpuOutputForAudioSourceId(anyInt()))
                .thenReturn(AudioSourceIdUtil.OUTPUT_ENT);

        RequestObject requestObject = spy(
                new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, TestConstants.CLIENT_ID_1));
        doAnswer(invocation -> false).when(requestObject).isStartOrResume();
        requestObject.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_START);
        LinkedList<RequestObject> requestObjects = new LinkedList<>();
        requestObjects.add(requestObject);

        ResponseSynchronousQueue<InformationInterruptResponse> queueMock =
                mock(ResponseSynchronousQueue.class);
        when(queueMock.poll(anyInt(), any(TimeUnit.class))).thenReturn(null);
        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.INFORMATION_INTERRUPT_RESPONSES, queueMock);

        mInformationSequenceProcessor.process(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                requestObjects);
    }

    @Test
    public void MRL_2508_UT_005_test_process() throws InterruptedException {
        RequestObject requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
                TestConstants.CLIENT_ID_1);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_START);
        LinkedList<RequestObject> requestObjects = new LinkedList<>();
        requestObjects.add(requestObject);

        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);


        ResponseSynchronousQueue<InformationInterruptResponse> queue =
                PowerMockito.spy(new ResponseSynchronousQueue<>(true));
        Mockito.doReturn(informationInterruptResponse).when(queue).poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.INFORMATION_INTERRUPT_RESPONSES, queue);

        assertTrue(mInformationSequenceProcessor.process(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                requestObjects));
    }

    @Test
    public void MRL_5645_UT_test_01_process() throws RemoteException {
        RequestObject requestObject = mock(RequestObject.class);
        Mockito.doReturn(true).when(requestObject).isStartOrResume();
        Mockito.doReturn(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL).when(
                requestObject).getAudioSourceId();

        LinkedList<RequestObject> list = new LinkedList<>();
        list.add(requestObject);

        ResponseSynchronousQueue<InformationInterruptResponse> queue = spy(
                new ResponseSynchronousQueue<>(true));
        try {
            Mockito.doReturn(null).when(
                    queue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            Whitebox.setInternalState(mInformationSequenceProcessor,
                    TestConstants.INFORMATION_INTERRUPT_RESPONSES, queue);
            Whitebox.invokeMethod(mInformationSequenceProcessor, TestConstants.PROCESS,
                    TestConstants.STANDARD_SEQUENCE_NUMBER_1, list);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_5645_UT_test_02_process() throws RemoteException {
        RequestObject requestObject = mock(RequestObject.class);
        Mockito.doReturn(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE).when(
                requestObject).getAudioSourceId();

        LinkedList<RequestObject> list = new LinkedList<>();
        list.add(requestObject);

        ResponseSynchronousQueue<InformationInterruptResponse> queue = spy(
                new ResponseSynchronousQueue<>(true));
        try {
            Mockito.doReturn(null).when(
                    queue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            Whitebox.setInternalState(mInformationSequenceProcessor,
                    TestConstants.INFORMATION_INTERRUPT_RESPONSES, queue);
            Whitebox.invokeMethod(mInformationSequenceProcessor, TestConstants.PROCESS,
                    TestConstants.STANDARD_SEQUENCE_NUMBER_1, list);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_5645_UT_test_03_onReceiveNullBranch() throws RemoteException {
        ICpuComServiceListener testCpuComServiceListener = Whitebox.getInternalState(
                mInformationSequenceProcessor, "mCpuComServiceListener");
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION;
        cpuCommand.data = new byte[]{0, 1};
        testCpuComServiceListener.onReceiveCmd(cpuCommand);
    }

    @Test
    public void MRL_5645_UT_test_04_onReceive() throws RemoteException {
        ICpuComServiceListener testCpuComServiceListener = Whitebox.getInternalState(
                mInformationSequenceProcessor, "mCpuComServiceListener");
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE;
        cpuCommand.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                0b01010101,

                0b01010101,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1,
                InfoControl.PRIORITY_TYPE_NAV,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                InfoControl.VOLUME_GROUP_NAVIGATION,

                0b00,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_HFP_CALL_RCALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                InfoControl.VOLUME_GROUP_TEL,

                0b00,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_NAV,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
                InfoControl.VOLUME_GROUP_NAVIGATION,
        };
        testCpuComServiceListener.onReceiveCmd(cpuCommand);
    }

    @Test
    public void MRL_9608_UT_test_01_interrupt() {
        /* test interrupt() call */
        AtomicBoolean isInterrupted = Whitebox.getInternalState(mInformationSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertFalse(isInterrupted.get());

        mInformationSequenceProcessor.interrupt();

        isInterrupted = Whitebox.getInternalState(mInformationSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertTrue(isInterrupted.get());
    }

    @Test
    public void MRL_9608_UT_test_02_interrupt() throws InterruptedException {
        /* test first mIsInterrupted check */
        RequestObject mockedObject = mock(RequestObject.class);
        doAnswer((InvocationOnMock invocation) -> {
            mInformationSequenceProcessor.interrupt();
            return null;
        }).when(mockedObject).getAudioSourceId();

        LinkedList<RequestObject> list = new LinkedList<>();
        list.add(mockedObject);

        assertFalse(mInformationSequenceProcessor.process(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                list));
        Mockito.verify(mCpuComManagerMock,
                Mockito.timeout(1000)).sendCmd(Mockito.any());
        AtomicBoolean isInterrupted = Whitebox.getInternalState(mInformationSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertFalse(isInterrupted.get());
    }

    @Test
    public void MRL_9608_UT_test_03_interrupt() throws InterruptedException {
        /* test second mIsInterrupted check */
        LinkedList<RequestObject> list = new LinkedList<>();
        list.add(new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS, ""));

        ResponseSynchronousQueue<InformationInterruptResponse> queue = spy(
                new ResponseSynchronousQueue<>());
        doAnswer((InvocationOnMock invocation) -> {
            mInformationSequenceProcessor.interrupt();
            return null;
        }).when(queue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.INFORMATION_INTERRUPT_RESPONSES, queue);

        assertFalse(mInformationSequenceProcessor.process(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                list));
        Mockito.verify(mCpuComManagerMock,
                Mockito.timeout(1000)).sendCmd(Mockito.any());
        AtomicBoolean isInterrupted = Whitebox.getInternalState(mInformationSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertFalse(isInterrupted.get());
    }

    /**
     * Covers following case: Entertainment-Speaker mute state of sources (HFP or VR) other than
     * NAVI is used if sources marked as o(*1) are played concurrently.
     * <p>
     * case1 : current source : AudioSourceID:66 new request : AudioSourceID:69
     * Entertainment-Speaker mute state of AudioSourceID:66 is used.
     */
    @Test
    public void MRL_16967_UT_test_01_process() throws InterruptedException {
        RequestObject requestObjectVR = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION, "");
        requestObjectVR.setCurrentStatus(AudioModeManager.ACTION_START);
        requestObjectVR.setSourceChanged(false);

        RequestObject requestObjectAlt = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK, "");
        requestObjectAlt.setCurrentStatus(AudioModeManager.ACTION_START);
        requestObjectAlt.setSourceChanged(true);

        LinkedList<RequestObject> list = new LinkedList<>();
        list.add(requestObjectVR);
        list.add(requestObjectAlt);

        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);

        ResponseSynchronousQueue<InformationInterruptResponse> queue =
                PowerMockito.spy(new ResponseSynchronousQueue<>(true));
        Mockito.doReturn(informationInterruptResponse).when(queue).poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.INFORMATION_INTERRUPT_RESPONSES, queue);

        CpuComManager cpuComManager = Whitebox.getInternalState(mInformationSequenceProcessor,
                TestConstants.CPU_COM_MANAGER);

        doAnswer((InvocationOnMock invocation) -> {
            InformationInterruptRequest informationInterruptRequest =
                    (InformationInterruptRequest) invocation.getArguments()[0];

            assertEquals(informationInterruptRequest.getSubCmdValue(),
                    VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_REQUEST);

            InfoControl infoControlTel = informationInterruptRequest.getTelControl();
            InfoControl infoControlAlt = informationInterruptRequest.getAlternateControl();

            assertEquals(TestConstants.ENT_SPEAKER_MUTED,
                    informationInterruptRequest.getEntertainmentOutputs());
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
                    infoControlAlt.getAudioSourceId());
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION,
                    infoControlTel.getAudioSourceId());
            return null;
        }).when(cpuComManager).sendCmd(any());

        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.CPU_COM_MANAGER, cpuComManager);

        mInformationSequenceProcessor.process(TestConstants.STANDARD_SEQUENCE_NUMBER_3, list);
    }

    /**
     * Covers following case: Entertainment-Speaker mute state of sources (HFP or VR) other than
     * NAVI is used if sources marked as o(*1) are played concurrently.
     * <p>
     * case3 : current source : AudioSourceID:97 new request : AudioSourceID:69
     * Entertainment-Speaker mute state of AudioSourceID:97 is used.
     */
    @Test
    public void MRL_16967_UT_test_02_process() throws InterruptedException {
        RequestObject requestObjectAlt = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK, "");
        requestObjectAlt.setCurrentStatus(AudioModeManager.ACTION_START);
        requestObjectAlt.setSourceChanged(true);

        RequestObject requestObjectTel = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB, "");
        requestObjectTel.setCurrentStatus(AudioModeManager.ACTION_START);
        requestObjectTel.setSourceChanged(false);

        LinkedList<RequestObject> list = new LinkedList<>();
        list.add(requestObjectTel);
        list.add(requestObjectAlt);

        InformationInterruptResponse informationInterruptResponse =
                new InformationInterruptResponse();
        informationInterruptResponse.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);

        ResponseSynchronousQueue<InformationInterruptResponse> queue =
                PowerMockito.spy(new ResponseSynchronousQueue<>(true));
        Mockito.doReturn(informationInterruptResponse).when(queue).poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.INFORMATION_INTERRUPT_RESPONSES, queue);

        CpuComManager cpuComManager = Whitebox.getInternalState(mInformationSequenceProcessor,
                TestConstants.CPU_COM_MANAGER);

        doAnswer((InvocationOnMock invocation) -> {
            InformationInterruptRequest informationInterruptRequest =
                    (InformationInterruptRequest) invocation.getArguments()[0];

            assertEquals(informationInterruptRequest.getSubCmdValue(),
                    VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_REQUEST);

            InfoControl infoControlTel = informationInterruptRequest.getTelControl();
            InfoControl infoControlAlt = informationInterruptRequest.getAlternateControl();

            assertEquals(TestConstants.ENT_SPEAKER_MUTED,
                    informationInterruptRequest.getEntertainmentOutputs());
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
                    infoControlAlt.getAudioSourceId());
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB,
                    infoControlTel.getAudioSourceId());
            return null;
        }).when(cpuComManager).sendCmd(any());

        Whitebox.setInternalState(mInformationSequenceProcessor,
                TestConstants.CPU_COM_MANAGER, cpuComManager);

        mInformationSequenceProcessor.process(TestConstants.STANDARD_SEQUENCE_NUMBER_3, list);
    }

    @Test
    public void MRL_14735_UT_001_test_resubscribeToCpuComManager() {
        CpuComManager mCpuComManager = mock(CpuComManager.class);

        Whitebox.setInternalState(mInformationSequenceProcessor, TestConstants.CPU_COM_MANAGER,
                mCpuComManager);
        mInformationSequenceProcessor.resubscribeToCpuComManager();

        Mockito.verify(mCpuComManager,
                Mockito.times(1)).subscribeCB(Mockito.any(), Mockito.any());

    }
}
