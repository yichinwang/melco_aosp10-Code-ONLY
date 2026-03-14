/**
 * @file       MessageProcessorTest.java
 * @brief      Test class for MessageProcessor.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.MessageProcessor;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcServiceCpuComManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationInfo;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneDisplayManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 *@brief Junit test class for the MessageProcessor class , Class to check and verify the message and
 *       send message to respective manager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MessageTimer.class, MessageProcessor.class,
        ICpuComServiceListener.Stub.class,
        PhoneDisplayManager.class,
        IVehiclePowerServiceListener.Stub.class})
public class MessageProcessorTest {

    /**
     * Variable to store mock object of MessageProcessor
     */
   @Mock
    MessageProcessor mMessageProcessor;

    /**
     * Variable to store mock object of IpcRequestData
     */
    @Mock
    IpcRequestData mRequestData;

    /**
     * Variable to store mock object of IpcRequestData
     */
    @Mock
    IpcRequestData mCurrentProcessingItem;

    /**
     * Variable to store mock object of TelematicInfoMessage
     */
    @Mock
    TelematicInfoMessage mMsgRequest;

    /**
     * Variable to store mock object of AbstractCommand
     */
    @Mock
    AbstractCommand mRequest;

    /**
     * Variable to store mock object of AbstractCommand
     */
    @Mock
    RequestQueueManager mRequestQueueManager;

    /**
     * Variable to store mock object of MessageTimer
     */
    @Mock
    MessageTimer mMessageTimer;

    /**
     * Variable to store mock object of IpcServiceCpuComManager
     */
    @Mock
    IpcServiceCpuComManager mIpcServiceCpuComManager;

    /**
     * Variable to store mock object of IpcServiceCpuComManager
     */
    @Mock
    NavigationInfo mNavigationInfo;


    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        ICpuComServiceListener.Stub iCpuComServiceListener
                = PowerMockito.mock(ICpuComServiceListener.Stub.class);
        PowerMockito.whenNew(ICpuComServiceListener.Stub.class)
                .withNoArguments()
                .thenReturn(iCpuComServiceListener);
        PowerMockito.mockStatic(PhoneDisplayManager.class);
        PowerMockito.mockStatic(MessageTimer.class);
        PowerMockito.when(MessageTimer.getInstance()).thenReturn(mMessageTimer);
        PowerMockito.mockStatic(MessageProcessor.class);

    }

    /**
     * @brief Method to check mock for MessageProcessor class.
     */
    @Test
    public void test_MessageProcessor()  {
        PowerMockito.mock(MessageProcessor.class, Mockito.CALLS_REAL_METHODS);
    }

    /**
     * @brief Method to clear the communication of sending command to VCPU by reset.
     */
    @Test
    public void test_clear() {
        mMessageProcessor.clearVcpuCommunication();
    }

    /**
     * @brief Method to test method initiateMessageSending.
     */
    @Test
    public void test_initiateMessageSending() {
        Whitebox.setInternalState(mMessageProcessor, "mIsProcessing", false);
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(true);
        mMessageProcessor.initiateMessageSending(true);
        mMessageProcessor.initiateMessageSending(false);
    }

    /**
     * @brief Method to test method startResendingQuedMessage.
     */
    @Test
    public void test_startResendingQuedMessage() {
        mMessageProcessor.startResendingQuedMessage(true);
    }

    /**
     * @brief Method to test method onCpuComServiceBinderReceived.
     */
    @Test
    public void test_onCpuComServiceBinderReceived() {
        mMessageProcessor.onCpuComServiceBinderReceived();
    }

    /**
     * @brief Method to test method getWorkingStatus.
     */
    @Test
    public void test_getWorkingStatus() {
        mMessageProcessor.getWorkingStatus();
    }

    /**
     * @brief Method to test method getProcessingStatus.
     */
    @Test
    public void test_getProcessingStatus() {
        mMessageProcessor.getProcessingStatus();
    }

    /**
     * @brief Method to test method getProcessingStatus.
     */
    @Test
    public void test_getTimerStatusForWlOrMx() {
        mMessageProcessor.getTimerStatusForWlOrMx();
    }

    /**
     * @brief Method to test method isSeeking.
     */
    @Test
    public void test_isSeeking() {
        PowerMockito.when(mRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_AUDIO);
        PowerMockito.when(mMsgRequest.getInfoCode()).thenReturn(IpcManagerConstants.MediaInfoCode.SEEKING);
        mMessageProcessor.isSeeking(mRequestData);
    }

    /**
     * @brief Method to test method clearVcpuCommunication.
     */
    @Test
    public void test_clearVcpuCommunication() {
        mMessageProcessor.clearVcpuCommunication();
    }

    /**
     * @brief Method to test method startVcpuCommunication.
     */
    @Test
    public void test_startVcpuCommunication() {
        Whitebox.setInternalState(mMessageProcessor, "mIsVcpuCommunicationStopped", true);
        mMessageProcessor.startVcpuCommunication();
    }

    /**
     * @brief Method to test method stopVcpuCommunication.
     */
    @Test
    public void test_stopVcpuCommunication() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "stopVcpuCommunication");
    }

    /**
     * @brief Method to test method getTimerStatusForVcpu.
     */
    @Test
    public void test_getTimerStatusForVcpu() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "getTimerStatusForVcpu");
    }

    /**
     * @brief Method to test method processNext.
     */
    @Test
    public void test_processNext() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "processNext", true);
    }

    /**
     * @brief Method to test method handleNavigationMsgIfAvailable.
     */
    @Test
    public void test_handleNavigationMsgIfAvailable() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "handleNavigationMsgIfAvailable");
    }

    /**
     * @brief Method to test method processMessage.
     */
    @Test
    public void test_processMessage() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "processMessage", mRequestData);
    }

    /**
     * @brief Method to test method startTimerforVcpuResponse.
     */
    @Test
    public void test_startTimerforVcpuResponse() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "startTimerforVcpuResponse");
    }

    /**
     * @brief Method to test method unsubscribeVcpuListener.
     */
    @Test
    public void test_unsubscribeVcpuListener() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "unsubscribeVcpuListener");
    }

    /**
     * @brief Method to test method isNextRequestAudioType.
     */
    @Test
    public void test_isNextRequestAudioType() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "isNextRequestAudioType");
    }

    /**
     * @brief Method to test method isCallOngoing.
     */
    @Test
    public void test_isCallOngoing() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "isCallOngoing");
    }

    /**
     * @brief Method to test method hasCallEnded.
     */
    @Test
    public void test_hasCallEnded() throws Exception{
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PHONE_FOR_MX);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PHONE_TYPE2);
        Whitebox.invokeMethod(mMessageProcessor, "hasCallEnded");
    }

    /**
     * @brief Method to test method sendDirectCpuMessage.
     */
    @Test
    public void test_sendDirectCpuMessage() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "sendDirectCpuMessage", mRequest);
    }

    /**
     * @brief Method to test method resetToDefault.
     */
    @Test
    public void test_resetToDefault() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "resetToDefault");
    }

    /**
     * @brief Method to test method sendPriorityRequest.
     */
    @Test
    public void test_sendPriorityRequest() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "sendPriorityRequest");
    }

    /**
     * @brief Method to test method initiateNavigationCpuMessage.
     */
    @Test
    public void test_initiateNavigationCpuMessage() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "initiateNavigationCpuMessage", mRequest);
    }

    /**
     * @brief Method to test method initiateNavigationCpuMessage.
     */
    @Test
    public void test_initiateNavigationCpuMessage_nullCommand() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "initiateNavigationCpuMessage", (Object) null);
    }

    /**
     * @brief Method to test method initiateNavigationCpuMessage.
     */
    @Test
    public void test_initiateNavigationCpuMessage_null() throws Exception{
        Whitebox.setInternalState(mMessageProcessor, "mIpcServiceCpuComManager", (Object[]) null);
        Whitebox.invokeMethod(mMessageProcessor, "initiateNavigationCpuMessage", mRequest);
    }


    /**
     * @brief Method to test method cancelTimerforVcpu.
     */
    @Test
    public void test_cancelTimerforVcpu() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "cancelTimerforVcpu");
    }


    /**
     * @brief Method to test method cancelTimer.
     */
    @Test
    public void test_cancelTimer() throws Exception{
        Whitebox.invokeMethod(mMessageProcessor, "cancelTimer");
    }

}