package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor;

import static org.junit.Assert.*;
import static org.powermock.api.mockito.PowerMockito.mock;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.PriorityDataHandler;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestQueueManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcServiceCpuComManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationInfo;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationManagerForGen3Models;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
@RunWith(PowerMockRunner.class)
@PrepareForTest({Util.class, CpuComManager.class})
public class MessageProcessorForGen3Test {

    MessageProcessorForGen3 mMessageProcessorForGen3;

    @Mock
    NavigationManagerForGen3Models mNavigationManagerForGen3;

    @Mock
    IpcRequestData mIpcRequestData;

    @Mock
    RequestQueueManager mRequestQueueManager;

    @Mock
    AbstractCommand mRequest;

    @Mock
    TelematicInfoMessage mTelematicInfoMessage;

    @Mock
    Util mUtil;

    @Mock
    MessageProcessor mMessageProcessor;

    @Mock
    CpuComManager mCpuComManager;

    @Mock
    IpcServiceCpuComManager mIpcServiceCpuComManager;;

    @Mock
    IpcCpuComServiceListener mIpcCpuComListener;

    @Mock
    NavigationInfo mNavigationInfo;

    @Mock
    PriorityDataHandler mPriorityDataHandler;

    @Mock
    IpcRequestData mCurrentProcessingItem;

    @Mock
    IpcRequestData mProcessingPriorityAudioItem;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        PowerMockito.when(Util.getInstance()).thenReturn(mUtil);
        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.when(CpuComManager.getInstance()).thenReturn(mCpuComManager);
        PowerMockito.when(mUtil.isVehicleDjD2()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleDt()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleDs()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleRu()).thenReturn(true);

        mMessageProcessorForGen3 = new MessageProcessorForGen3();
        PowerMockito.when(mRequestQueueManager.getRequestData(0)).thenReturn(mIpcRequestData);
        PowerMockito.when(mUtil.getMessageProcessorInstance()).thenReturn(mMessageProcessor);
        PowerMockito.when(mMessageProcessor.getWorkingStatus()).thenReturn(true);
    }

    @Test
    public void test_subscribeCmdListener() {

        String[] vehicleModels = {IpcServiceManagerConstants.VehicleModel.VEHICLE_DJD2,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DT,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DS,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_RU,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DJD2,
        };



        for ( String vehicleModel: vehicleModels) {
            PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(vehicleModel);
            mMessageProcessorForGen3.subscribeCmdListener();
        }

        PowerMockito.when(mUtil.isVehicleDjD2()).thenReturn(false);
        PowerMockito.when(mUtil.isVehicleDt()).thenReturn(false);
        PowerMockito.when(mUtil.isVehicleDs()).thenReturn(false);
        PowerMockito.when(mUtil.isVehicleRu()).thenReturn(false);

        for ( String vehicleModel: vehicleModels) {
            PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(vehicleModel);
            mMessageProcessorForGen3.subscribeCmdListener();
        }
    }

    @Test
    public void test_subscribeCmdListener_null() {
        Whitebox.setInternalState(mMessageProcessorForGen3, "mIpcServiceCpuComManager", (Object[]) null);
        mMessageProcessorForGen3.subscribeCmdListener();
    }


    @Test
    public void test_processNext() {

        PowerMockito.when(mMessageProcessor.getWorkingStatus()).thenReturn(true);
        PowerMockito.when(mIpcCpuComListener.getNavigationWorkingStatusForDjD2Dt()).thenReturn(true);

        PowerMockito.when(mNavigationManagerForGen3.getNavigationRequest()).thenReturn(mRequest);
        PowerMockito.when(mNavigationInfo.getNavigationMsg()).thenReturn(mRequest);
        PowerMockito.when(mNavigationInfo.isValid()).thenReturn(true);
        PowerMockito.when(mIpcCpuComListener.getWorkingModeStatus()).thenReturn(true);

        PowerMockito.when(mRequestQueueManager.getRequestData(0)).thenReturn(mIpcRequestData);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);
        Whitebox.setInternalState(mMessageProcessorForGen3, "mPriorityDataHandler", mPriorityDataHandler);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);

        PowerMockito.when(mPriorityDataHandler.getClusterPriorityRequest()).thenReturn(mTelematicInfoMessage);
        Whitebox.setInternalState(mMessageProcessorForGen3, "mProcessingPriorityAudioItem", mProcessingPriorityAudioItem);
        PowerMockito.when(mRequestQueueManager.isNonPriorityReqAvailableInQueue()).thenReturn(false);
        PowerMockito.when(mRequestQueueManager.dequeNonPriorityRequestFromQueue()).thenReturn(mIpcRequestData);


        mMessageProcessorForGen3.processNext(true);
    }

    @Test
    public void test_processNext_else(){
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);

        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2);
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(false);
        mMessageProcessorForGen3.processNext(true);
    }

    @Test
    public void test_processNext_requestExists(){
        PowerMockito.when(mMessageProcessor.getWorkingStatus()).thenReturn(true);
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(true);
        mMessageProcessorForGen3.processNext(true);
    }

    @Test
    public void test_processNext_default(){
        mMessageProcessorForGen3.processNext(true);
    }

    @Test
    public void test_isNextReqPhoneType() throws Exception {
        Whitebox.invokeMethod(mMessageProcessorForGen3, "isNextReqPhoneType");
    }

    @Test
    public void test_processMessage_navigation() {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
        PowerMockito.when(mNavigationManagerForGen3.prepareNavigationMessage(mIpcRequestData)).thenReturn(mRequest);
        mMessageProcessorForGen3.processMessage(mIpcRequestData);
    }

    @Test
    public void test_processMessage_audio() {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);
        PowerMockito.when(((TelematicInfoMessage)mIpcRequestData).getInfoCode()).thenReturn(IpcManagerConstants.MediaInfoCode.SEEKING);

        mMessageProcessorForGen3.processMessage(mIpcRequestData);
    }

    @Test
    public void test_processMessage_phone2() {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2);
        Whitebox.setInternalState(mMessageProcessorForGen3, "mPhonePopupSetting", IpcServiceManagerConstants.PHONE_POPUP_SETTING_ENABLE_VALUE);
        PowerMockito.when(mNavigationManagerForGen3.prepareNavigationMessage(mIpcRequestData)).thenReturn(mRequest);
        mMessageProcessorForGen3.processMessage(mIpcRequestData);
    }

    @Test
    public void test_processMessage_popup() {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_POPUP_SETTING);
        mMessageProcessorForGen3.processMessage(mIpcRequestData);
    }

    @Test
    public void test_processMessage_default() {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.DEFAULT);
        mMessageProcessorForGen3.processMessage(mIpcRequestData);
    }

    @Test
    public void test_processMessage_null() {
        mMessageProcessorForGen3.processMessage(null);
    }

    @Test
    public void test_startTimerforVcpuResponse() {
        mMessageProcessorForGen3.startTimerforVcpuResponse();
    }

    @Test
    public void test_sendDirectCpuMessage() {
        mMessageProcessorForGen3.sendDirectCpuMessage(mRequest);
    }

    @Test
    public void test_sendDirectCpuMessage_null() {
        Whitebox.setInternalState(mMessageProcessorForGen3, mIpcServiceCpuComManager,  (Object[])null);
        mMessageProcessorForGen3.sendDirectCpuMessage(mRequest);
    }

    @Test
    public void test_resetToDefault() {
        mMessageProcessorForGen3.resetToDefault();
    }

    @Test
    public void test_sendPriorityRequest() {
        mMessageProcessorForGen3.sendPriorityRequest();
    }

    @Test
    public void test_notifyStatus() {
        mMessageProcessorForGen3.notifyStatus(0);
    }

    @Test
    public void test_notifyWorkingStatus() {
        mMessageProcessorForGen3.notifyWorkingStatus(true);
    }

    @Test
    public void test_notifyAllData() {
        int kind = 0;
        byte[] data = {0,0,0};
        mMessageProcessorForGen3.notifyAllData(kind, data);
    }

    @Test
    public void test_notifyDisplayInfo() {
        byte[] data = {0,0,0};
        mMessageProcessorForGen3.notifyDisplayInfo(data);
    }

    @Test
    public void test_startTimer() {
        mMessageProcessorForGen3.startTimer();
    }

    @Test
    public void test_notifyNavigationStatus() {
        mMessageProcessorForGen3.notifyNavigationStatus(false);
    }

    @Test
    public void test_notifyBlockedState() {
        PowerMockito.when(mMessageProcessor.getWorkingStatus()).thenReturn(true);
        Whitebox.setInternalState(mMessageProcessorForGen3, "mIsProcessing", false);
        PowerMockito.when(mMessageProcessor.isSeeking(mIpcRequestData)).thenReturn(false);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PRIORITY_AUDIO);
        mMessageProcessorForGen3.notifyBlockedState(mTelematicInfoMessage, true);
    }

    @Test
    public void test_notifyUnBlockedState() {
        PowerMockito.when(mMessageProcessor.getWorkingStatus()).thenReturn(true);
        Whitebox.setInternalState(mMessageProcessorForGen3, "mIsProcessingTimerRunning", true);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);

        mMessageProcessorForGen3.notifyUnBlockedState(true);
    }

    @Test
    public void test_notifyUnBlockedState_Audio() {
        PowerMockito.when(mMessageProcessor.getWorkingStatus()).thenReturn(true);
        Whitebox.setInternalState(mMessageProcessorForGen3, "mIsProcessingTimerRunning", true);
        PowerMockito.when(mRequestQueueManager.isNextReqAvailableAudioOnly()).thenReturn(true);
        mMessageProcessorForGen3.notifyUnBlockedState(true);
    }

    @Test
    public void test_notifyUnBlockedState_requestExists() {
        PowerMockito.when(mMessageProcessor.getWorkingStatus()).thenReturn(true);

        Whitebox.setInternalState(mMessageProcessorForGen3, "mIsProcessingTimerRunning", true);
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(true);
        PowerMockito.when(mMessageProcessor.isCallOngoing()).thenReturn(true);
        mMessageProcessorForGen3.notifyUnBlockedState(true);
    }

    @Test
    public void test_onTick() {
        long milliSeconds = 100;
        mMessageProcessorForGen3.onTick(milliSeconds);
    }

    @Test
    public void test_onFinish() {
        mMessageProcessorForGen3.onFinish(IpcServiceManagerConstants.TimerCallbackStatus.TIMER_STATUS_FOR_D2DJDT);
    }

    @Test
    public void test_isPhonePopupEnabled() {
        mMessageProcessorForGen3.isPhonePopupEnabled();
    }

    @Test
    public void test_handleNavigationMsgIfAvailable() {
       Whitebox.setInternalState(mIpcCpuComListener, "mRunningStatus", true);
        PowerMockito.when(mIpcCpuComListener.getNavigationWorkingStatusForDjD2Dt()).thenReturn(true);
        PowerMockito.when(mNavigationManagerForGen3.getNavigationRequest()).thenReturn(mRequest);
        mMessageProcessorForGen3.handleNavigationMsgIfAvailable();
    }

    @Test
    public void test_handleNavigationMsgIfAvailable_msgs() {
        PowerMockito.when(mIpcCpuComListener.getNavigationWorkingStatusForDjD2Dt()).thenReturn(true);
        PowerMockito.when(mNavigationInfo.getNavigationMsg()).thenReturn(mRequest);
        PowerMockito.when(mNavigationInfo.isValid()).thenReturn(true);

        mMessageProcessorForGen3.handleNavigationMsgIfAvailable();
    }

    @Test
    public void test_handleNavigationMsgIfAvailable_null() {
        PowerMockito.when(mIpcCpuComListener.getNavigationWorkingStatusForDjD2Dt()).thenReturn(true);
        PowerMockito.when(mNavigationInfo.getNavigationMsg()).thenReturn(null);
        mMessageProcessorForGen3.handleNavigationMsgIfAvailable();
    }
}