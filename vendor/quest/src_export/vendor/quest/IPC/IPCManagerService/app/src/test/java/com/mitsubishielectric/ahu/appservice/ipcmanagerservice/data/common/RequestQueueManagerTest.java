/**
 * @file RequestQueueManagerTest.java
 * @brief Test class for RequestQueueManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.ToroInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.DefaultMessageProcessor;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.MessageProcessor;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IIpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneDisplayManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoMessageForCherokeeAndMx;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Junit test class for the RequestQueueManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RequestQueueManager.class, MessageProcessor.class, IpcCpuComServiceListener.class,
        PhoneDisplayManager.class, VehiclePwrManager.class, PriorityDataHandler.class, Util.class})
public class RequestQueueManagerTest {

    /**
     * Member variable to hold the instance of RequestQueueManager
     */
    RequestQueueManager mRequestQueueManager;

    /**
     * Member variable to hold the instance of  List<IpcRequestData>
     */
    List<IpcRequestData> tempRequestQueue = new ArrayList<>();

    /**
     * Member variable to hold the instance of IpcRequestData
     */
    IpcRequestData ipcRequestData = new IpcRequestData();

    /**
     * Member variable to hold the instance of Util
     */
    @Mock
    Util util;

    /**
     * Member variable to hold the instance of MessageProcessor
     */
    @Mock
    MessageProcessor messageProcessor;

    /**
     * Member variable to hold the instance of IpcCpuComServiceListener
     */
    @Mock
    IpcCpuComServiceListener ipcCpuComServiceListener;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(util);
        PowerMockito.mockStatic(IpcCpuComServiceListener.class);
        when(IpcCpuComServiceListener.getInstance()).thenReturn(ipcCpuComServiceListener);
        when(util.getMessageProcessorInstance()).thenReturn(messageProcessor);
        mRequestQueueManager = RequestQueueManager.getInstance();

    }

    /**
     * @brief Method to check tearDown.
     */
    @After
    public void tearDown() {
        ipcRequestData = null;
        tempRequestQueue.clear();
        Whitebox.setInternalState(mRequestQueueManager, "mRequestQueue", tempRequestQueue);

    }

    /**
     * @brief Method to check getInstance.
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(mRequestQueueManager);
    }

    /**
     * @brief Method to check enqueueRequest.
     */
    @Test
    public void test_enqueueRequest() {
        ipcRequestData = new IpcRequestData();
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        when(ipcCpuComServiceListener.getWorkingStatusOfPhoneForCherokee()).thenReturn(true);
        when(messageProcessor.getProcessingStatus()).thenReturn(false);
        mRequestQueueManager.enqueueRequest(ipcRequestData);
    }

    /**
     * @brief Method to check enqueueRequest.
     */
    @Test
    public void test_enqueueRequest_phone() {
        PhoneData phoneData = mock(PhoneData.class);
        when(phoneData.getInfoCode()).thenReturn(IpcManagerConstants.PhoneInfoCodeForCherokee.PHONE_NAME);
        when(phoneData.getTextData()).thenReturn(null);
        ipcRequestData = new PhoneInfoMessageForCherokeeAndMx(phoneData, null, null);
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2);
        when(ipcCpuComServiceListener.getWorkingStatusOfPhoneForCherokee()).thenReturn(true);
        when(messageProcessor.getProcessingStatus()).thenReturn(true);
        when(messageProcessor.isPhonePopupEnabled()).thenReturn(false);
        when(util.isPnetArcVehicle()).thenReturn(true);
        when(messageProcessor.getWorkingStatus()).thenReturn(true);
        mRequestQueueManager.enqueueRequest(ipcRequestData);
    }

    /**
     * @brief Method to check enqueueRequest.
     */
    @Test
    public void test_enqueueRequest_navigation() {
        ipcRequestData = new IpcRequestData();
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
        when(ipcCpuComServiceListener.getWorkingStatusOfPhoneForCherokee()).thenReturn(true);
        when(messageProcessor.getProcessingStatus()).thenReturn(true);
        when(util.isPnetArcVehicle()).thenReturn(false);
        when(messageProcessor.getWorkingStatus()).thenReturn(true);
        when(messageProcessor.getTimerStatusForWlOrMx()).thenReturn(true);
        mRequestQueueManager.enqueueRequest(ipcRequestData);
    }

    /**
     * @brief Method to check enqueueRequest.
     */
    @Test
    public void test_enqueueRequest_else() {
        ipcRequestData = new IpcRequestData();
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE);
        when(ipcCpuComServiceListener.getWorkingStatusOfPhoneForCherokee()).thenReturn(false);
        when(messageProcessor.getProcessingStatus()).thenReturn(true);
        when(messageProcessor.getTimerStatusForWlOrMx()).thenReturn(false);
        mRequestQueueManager.enqueueRequest(ipcRequestData);
    }


    /**
     * @brief Method to check getRequestData.
     */
    @Test
    public void test_getRequestData() {

        ipcRequestData.setRequestType(IpcManagerConstants.PhoneInfoCode.ACTIVE_CALL);
        tempRequestQueue.add(ipcRequestData);
        Whitebox.setInternalState(mRequestQueueManager, "mRequestQueue", tempRequestQueue);
        IpcRequestData result = mRequestQueueManager.getRequestData(0);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check getRequestData for empty queue.
     */
    @Test
    public void test_getRequestData_emptyQueue() {
        IpcRequestData result = mRequestQueueManager.getRequestData(0);
        Assert.assertNull(result);
    }


    /**
     * @brief Method to check dequeueRequest from queue.
     */
    @Test
    public void test_dequeueRequest() {
        ipcRequestData.setRequestType(IpcManagerConstants.PhoneInfoCode.ACTIVE_CALL);
        tempRequestQueue.add(ipcRequestData);
        Whitebox.setInternalState(mRequestQueueManager, "mRequestQueue", tempRequestQueue);
        IpcRequestData tempIpcRequestData = mRequestQueueManager.dequeueRequest();
        Assert.assertNotNull(tempIpcRequestData);
    }

    /**
     * @brief Method to check dequeueRequest from empty queue.
     */
    @Test
    public void test_dequeueRequest_emptyQueue() {
        IpcRequestData tempIpcRequestData = mRequestQueueManager.dequeueRequest();
        Assert.assertNull(tempIpcRequestData);
    }

    @Test
    public void test_dequeueRequest_catch() {
        Whitebox.setInternalState(mRequestQueueManager, "mRequestQueue", tempRequestQueue);
        doThrow(NullPointerException.class).when(tempRequestQueue).remove(1);
        IpcRequestData tempIpcRequestData = mRequestQueueManager.dequeueRequest();
        Assert.assertNull(tempIpcRequestData);
    }


    /**
     * @brief Method to check dequeueLatestAudioRequest from queue.
     */
    @Test
    public void test_dequeueLatestAudioRequest() {
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);
        tempRequestQueue.add(ipcRequestData);
        Whitebox.setInternalState(mRequestQueueManager, "mRequestQueue", tempRequestQueue);
        IpcRequestData tempIpcRequestData = mRequestQueueManager.dequeueLatestAudioRequest();
        Assert.assertNotNull(tempIpcRequestData);
    }

    /**
     * @brief Method to check dequeueLatestAudioRequest from queue.
     */
    @Test
    public void test_dequeueLatestAudioRequest_metadata() {
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);
        tempRequestQueue.add(ipcRequestData);
        ipcRequestData = new IpcRequestData();
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA);
        tempRequestQueue.add(ipcRequestData);
        ipcRequestData = new IpcRequestData();
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE);
        tempRequestQueue.add(ipcRequestData);
        Whitebox.setInternalState(mRequestQueueManager, "mRequestQueue", tempRequestQueue);
        IpcRequestData tempIpcRequestData = mRequestQueueManager.dequeueLatestAudioRequest();
        Assert.assertNotNull(tempIpcRequestData);
        Assert.assertEquals(tempIpcRequestData.getRequestType(),
                IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA);
    }


    /**
     * @brief Method to check dequeueRequest from empty queue.
     */
    @Test
    public void test_dequeueLatestAudioRequest_emptyQueue() {
        RequestQueueManager requestQueueManager
                = RequestQueueManager.getInstance();
        IpcRequestData tempIpcRequestData = requestQueueManager.dequeueLatestAudioRequest();
        Assert.assertNull(tempIpcRequestData);
    }

    /**
     * @brief Method to check dequeueLatestPhoneRequestForMx from queue.
     */
    @Test
    public void test_dequeueLatestPhoneRequestForMx() {
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX);
        tempRequestQueue.add(ipcRequestData);

        Whitebox.setInternalState(mRequestQueueManager, "mRequestQueue", tempRequestQueue);

        IpcRequestData tempIpcRequestData = mRequestQueueManager.dequeueLatestPhoneRequestForMx();
        Assert.assertNotNull(tempIpcRequestData);
    }

    /**
     * @brief Method to check dequeueLatestPhoneRequestForMx from empty queue.
     */
    @Test
    public void test_dequeueLatestPhoneRequestForMx_emptyQueue() {

        IpcRequestData tempIpcRequestData = mRequestQueueManager.dequeueLatestPhoneRequestForMx();
        Assert.assertNull(tempIpcRequestData);
    }

    /**
     * @brief Method to check dequeueLatestPhoneRequest from queue.
     */
    @Test
    public void test_dequeueLatestPhoneRequest() {
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE);
        tempRequestQueue.add(ipcRequestData);
        Whitebox.setInternalState(mRequestQueueManager, "mRequestQueue", tempRequestQueue);
        IpcRequestData tempIpcRequestData = mRequestQueueManager.dequeueLatestPhoneRequest();
        Assert.assertNotNull(tempIpcRequestData);
    }

    /**
     * @brief Method to check dequeueLatestPhoneRequest from empty queue.
     */
    @Test
    public void test_dequeueLatestPhoneRequest_emptyQueue() {
        IpcRequestData tempIpcRequestData = mRequestQueueManager.dequeueLatestPhoneRequest();
        Assert.assertNull(tempIpcRequestData);
    }


    /**
     * @brief Method to check checkRequestExist.
     */
    @Test
    public void test_checkRequestExist() {
        boolean result = mRequestQueueManager.checkRequestExist();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to clear the queue.
     */
    @Test
    public void test_clearTheQueue() {
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);
        tempRequestQueue.add(ipcRequestData);
        Whitebox.setInternalState(mRequestQueueManager, "mRequestQueue", tempRequestQueue);
        mRequestQueueManager.clearTheQueue();
        Assert.assertEquals(mRequestQueueManager, RequestQueueManager.getInstance());
    }


    /**
     * @brief Method to clear the dequeueLatestLaneGuidance.
     */
    @Test
    public void test_dequeueLatestLaneGuidance() {
        mRequestQueueManager.dequeueLatestLaneGuidance();
    }

    /**
     * @brief Method to clear the rearrangeRequestQueueForPhoneCAll.
     */
    @Test
    public void test_rearrangeRequestQueueForPhoneCAll() {
        mRequestQueueManager.rearrangeRequestQueueForPhoneCAll();
    }

    /**
     * @brief Method to clear the isNavItemAvailable.
     */
    @Test
    public void test_isNavItemAvailable() {
        mRequestQueueManager.isNavItemAvailable();
    }

    /**
     * @brief Method to clear the dequeNonPriorityRequestFromQueue.
     */
    @Test
    public void test_dequeNonPriorityRequestFromQueue() {
        mRequestQueueManager.dequeNonPriorityRequestFromQueue();
    }

    /**
     * @brief Method to clear the isNonPriorityReqAvailableInQueue.
     */
    @Test
    public void test_isNonPriorityReqAvailableInQueue() {
        mRequestQueueManager.isNonPriorityReqAvailableInQueue();
    }

    /**
     * @brief Method to clear the rearrangeRequestQueueForPhonePopup.
     */
    @Test
    public void test_rearrangeRequestQueueForPhonePopup() {
        mRequestQueueManager.rearrangeRequestQueueForPhonePopup();
    }

    /**
     * @brief Method to clear the rearrangeRequestQueueForAudio.
     */
    @Test
    public void test_rearrangeRequestQueueForAudio() {
        mRequestQueueManager.rearrangeRequestQueueForAudio();
    }

    /**
     * @brief Method to clear the checkPhonePopupPresInQueue.
     */
    @Test
    public void test_checkPhonePopupPresInQueue() {
        mRequestQueueManager.checkPhonePopupPresInQueue();
    }

    /**
     * @brief Method to clear the removeAllPhoneData.
     */
    @Test
    public void test_removeAllPhoneData() {
        mRequestQueueManager.removeAllPhoneData();
    }

    /**
     * @brief Method to clear the checkPhoneDataPresInQueue.
     */
    @Test
    public void test_checkPhoneDataPresInQueue() throws Exception {
        mRequestQueueManager.checkPhoneDataPresInQueue();
    }
}