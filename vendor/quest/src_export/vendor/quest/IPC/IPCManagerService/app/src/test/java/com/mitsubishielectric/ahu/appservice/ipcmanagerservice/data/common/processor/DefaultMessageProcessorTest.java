package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor;


import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NavigationTbt.VALUE_ONE;

import android.os.IBinder;
import android.os.Looper;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing.BrowsingInfoReqDataManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.ITimerCallBack;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.PriorityDataHandler;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestQueueManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcServiceCpuComManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationInfo;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.TurnByTurnInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessageManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.MetaDataInfoManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneDisplayManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoMessageForCherokeeAndMx;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneStatusMessageManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IpcCpuComServiceListener.class, ICpuComServiceListener.Stub.class, DefaultMessageProcessor.class, Util.class,
        CpuComManager.class, PhoneStatusMessageManager.class, BrowsingInfoReqDataManager.class, Looper.class})
public class DefaultMessageProcessorTest {

    @Mock
    DefaultMessageProcessor mDefaultMessageProcessor;

    @Mock
    MessageProcessor mMessageProcessor;

    @Mock
    IpcServiceCpuComManager mIpcServiceCpuComManager;

    @Mock
    IpcRequestData mIpcRequestData;

    @Mock
    IpcRequestData mCurrentProcessingItem;

    @Mock
    IpcRequestData mProcessingPriorityAudioItem;

    @Mock
    IpcRequestData mProcessingAudioItem;

    @Mock
    AbstractCommand mRequest;

    @Mock
    AbstractCommand mCurrentProcessingTbtCmd;

    @Mock
    AbstractCommand mNavigationCmd;

    @Mock
    AbstractCommand mCurrentProcessingCmd;

    @Mock
    TelematicInfoMessage mTelematicInfoMessage;

    @Mock
    MetaDataInfoManager mMetaDataInfoManager;

    @Mock
    BrowsingInfoReqDataManager mBrowsingDataManager;

    @Mock
    PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessageForCherokeeAndMx;

    @Mock
    PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage;

    @Mock
    TurnByTurnInfoMessage mTurnByTurnInfoMessage;

    @Mock
    PhoneDisplayManager mPhoneDisplayManager;

    @Mock
    VehiclePwrManager mVehiclePwrManager;

    @Mock
    IpcCpuComServiceListener mIpcCpuComServiceListener;


    @Mock
    LogUtility mLogUtility;

    @Mock
    Util mUtil;

    @Mock
    RequestQueueManager mRequestQueueManager;

    @Mock
    NavigationManager mNavigationManager;

    @Mock
    NavigationInfo mNavigationInfo;

    @Mock
    TelematicInfoMessageManager mTelematicInfoMsgManager;

    @Mock
    PriorityDataHandler mPriorityDataHandler;

    @Mock
    PhoneStatusMessageManager mPhoneStatusMessageManager;


    @Mock
    Looper mLooper;

    @Mock
    IBinder mIBinder;

    @Mock
    ITimerCallBack mTimerCallBack;

    @Mock
    IpcCpuComServiceListener mIpcCpuComListener;

    @Mock
    CpuComManager mCpuComManager;

    Object mTimerCallBackObject;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Looper.class);
        PowerMockito.when(Looper.getMainLooper()).thenReturn(mLooper);

        PowerMockito.mockStatic(Util.class);
        PowerMockito.when(Util.getInstance()).thenReturn(mUtil);

        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.when(CpuComManager.getInstance()).thenReturn(mCpuComManager);

        PowerMockito.mockStatic(PhoneStatusMessageManager.class);
        PowerMockito.when(PhoneStatusMessageManager.getInstance()).thenReturn(mPhoneStatusMessageManager);

        PowerMockito.mockStatic(BrowsingInfoReqDataManager.class);
        PowerMockito.when(BrowsingInfoReqDataManager.getInstance()).thenReturn(mBrowsingDataManager);

        PowerMockito.when(mPhoneStatusMessageManager.preparePhoneBrowsingDetailRequest(mIpcRequestData))
                .thenReturn(mRequest);

        mDefaultMessageProcessor = new DefaultMessageProcessor();
        Field privateField = mDefaultMessageProcessor.getClass().getDeclaredField("mTimerCallBack");
        privateField.setAccessible(true);
        mTimerCallBackObject = privateField.get(mDefaultMessageProcessor);


        PowerMockito.when(mRequestQueueManager.getRequestData(0)).thenReturn(mIpcRequestData);
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(false);

        PowerMockito.when(mUtil.getMessageProcessorInstance()).thenReturn(mMessageProcessor);
        PowerMockito.when(mMessageProcessor.getWorkingStatus()).thenReturn(true);

        PowerMockito.when(mUtil.isVehicleRenegade()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleToroMca()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleBev()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleDucato()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleTipo()).thenReturn(true);
        PowerMockito.when(mUtil.isVehiclePromaster()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleCherokee()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleDt25()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleMx()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicleDuv()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicle363()).thenReturn(true);
        PowerMockito.when(mUtil.isVehicle376()).thenReturn(true);



        Whitebox.setInternalState(mDefaultMessageProcessor, "mLogUtility", mLogUtility);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mUtil", mUtil);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mCurrentProcessingItem", mCurrentProcessingItem);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIpcCpuComListener", mIpcCpuComListener);
    }

    @Test
    public void test_onTick() throws Exception {
        long milliSeconds = 100;
        Whitebox.invokeMethod(mTimerCallBackObject, "onTick", milliSeconds);
    }

    @Test
    public void test_onFinish() throws Exception {
        PowerMockito.when(mUtil.getMetaDataProcessingStatus()).thenReturn(true);
        PowerMockito.when(mIpcCpuComListener.getNavigationWorkingStatusForCherokee()).thenReturn(true);
        PowerMockito.when(mNavigationManager.getNavigationRequest()).thenReturn(mRequest);
        PowerMockito.when(mNavigationInfo.getNavigationMsg()).thenReturn(mRequest);
        PowerMockito.when(mNavigationInfo.isValid()).thenReturn(true);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(false);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mCurrentProcessingItem", mCurrentProcessingItem);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants.ReceiveStatus.RECEIVED);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants.EXECUTE_PRIORITY_REQ);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants.TIMER_STATUS_FOR_MX);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants.TIMER_STATUS_FOR_CHEROKEE);

    }


    @Test
    public void test_onFinish_notRecieved() throws Exception {
        PowerMockito.when(mUtil.isVehicleMx()).thenReturn(false);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants.ReceiveStatus.NOT_RECEIVED);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants.TIMER_STATUS_FOR_VCPU);

    }

    @Test
    public void test_onFinish_cherokke() throws Exception {
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.CHEROKEE);

        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mCurrentProcessingItem", mCurrentProcessingItem);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants.TIMER_STATUS_FOR_CHEROKEE);

    }

    @Test
    public void test_onFinish_cherokke_requestExist() throws Exception {
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(true);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.CHEROKEE);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants.TIMER_STATUS_FOR_CHEROKEE);

    }

    @Test
    public void test_onFinish_mx() throws Exception {
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.MX);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants.TIMER_STATUS_FOR_MX);

    }

    @Test
    public void test_onFinish_() throws Exception {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsEaCallNotified", true);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants
                .TIMER_STATUS_FOR_MX);
    }

    @Test
    public void test_onFinish_EaCall_() throws Exception {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsEaCallNotified", true);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants
                .TIMER_STATUS_FOR_MX);
    }

    @Test
    public void test_onFinish_priorityRequest_() throws Exception {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsEaCallNotified", true);
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(false);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants
                .EXECUTE_PRIORITY_REQ);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(false);
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants
                .EXECUTE_PRIORITY_REQ);
    }

    @Test
    public void test_onFinish_notValid_() throws Exception {
        Whitebox.invokeMethod(mTimerCallBackObject, "onFinish", IpcServiceManagerConstants
                .INVALID_RECEIPT_NUMBER);
    }

    @Test
    public void test_processNext_true() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processNext", true);
    }

    @Test
    public void test_processNext() throws Exception {
        PowerMockito.when(mIpcCpuComListener.getNavigationWorkingStatusForCherokee()).thenReturn(true);
        PowerMockito.when(mIpcCpuComListener.getWorkingModeStatus()).thenReturn(true);
        PowerMockito.when(mNavigationManager.getNavigationRequest()).thenReturn(mRequest);
        PowerMockito.when(mNavigationInfo.isValid()).thenReturn(true);
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(true);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mNavigationManager", mNavigationManager);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processNext", false);
    }

    @Test
    public void test_processNext_false() throws Exception {
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processNext", false);
    }

    @Test
    public void test_processNext_null() throws Exception {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mCurrentProcessingItem", (Object[]) null);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processNext", false);
    }

    @Test
    public void test_processMessageNext_telematic_audio() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessageNext", mIpcRequestData);
    }

    @Test
    public void test_processMessageNext_telematic_phone_for_cherokee() throws Exception {

        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessageNext", mIpcRequestData);
    }

    @Test
    public void test_processMessageNext_duv() throws Exception {

        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessageNext", mIpcRequestData);
    }

    @Test
    public void test_processMessageNext_telematic_phone_for_mx() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessageNext", mIpcRequestData);
    }

    @Test
    public void test_processMessageNext_telematic_meta_data() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessageNext", mIpcRequestData);
    }

    @Test
    public void test_processMessageNext_telematic_curr_time_meta_data() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_CURR_TIME_META_DATA);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.DUCATO);
        PowerMockito.when(mMetaDataInfoManager.isSupportedDisplayTypeForTipo()).thenReturn(true);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mProcessingAudioItem", mProcessingAudioItem);
        PowerMockito.when(mProcessingAudioItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessageNext", mIpcRequestData);
    }

    @Test
    public void test_processMessageNext_telematic_curr_time_meta_data_tipo() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_CURR_TIME_META_DATA);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.TIPO);
        PowerMockito.when(mMetaDataInfoManager.isSupportedDisplayTypeForTipo()).thenReturn(false);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessageNext", mIpcRequestData);
    }

    @Test
    public void test_processMessageNext_telematic_announcement_meta_data() throws Exception {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.DUCATO);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_TRAFFIC_ANNOUNCEMENT_META_DATA);
        PowerMockito.when(mMetaDataInfoManager.isSupportedDisplayTypeForTipo()).thenReturn(true);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessageNext", mIpcRequestData);
    }


    @Test
    public void test_processMessage_cancelTimer() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
        PowerMockito.when(mNavigationManager.prepareNavigationMessage(mIpcRequestData)).thenReturn(mRequest);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage_navigation() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
        PowerMockito.when(mNavigationManager.prepareNavigationMessage(mIpcRequestData)).thenReturn(mRequest);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage_navigationturn() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN);
        PowerMockito.when(mIpcCpuComListener.getSystemState()).thenReturn(true);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
        PowerMockito.when(mIpcCpuComListener.getSystemState()).thenReturn(false);
        PowerMockito.when(mNavigationManager.prepareNavigationInformationNotification(mIpcRequestData, false)).thenReturn(mRequest);
        PowerMockito.when(mTurnByTurnInfoMessage.getTurnComplete()).thenReturn(VALUE_ONE);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage_navigationturn_notDuvMX() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN);
        PowerMockito.when(mUtil.isVehicleDuv()).thenReturn(false);
        PowerMockito.when(mUtil.isVehicleMx()).thenReturn(false);
        PowerMockito.when(mNavigationManager.prepareNavigationMessageForTurnByTurn(mIpcRequestData, true)).thenReturn(mRequest);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
        PowerMockito.when(mNavigationManager.prepareNavigationMessageForTurnByTurn(mIpcRequestData, true)).thenReturn(null);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage_guidence() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE);
        PowerMockito.when(mIpcCpuComListener.getSystemState()).thenReturn(true);
        PowerMockito.when(mUtil.getNavRepetitionStatus()).thenReturn(true);
        PowerMockito.when(mUtil.isNavRepetition()).thenReturn(true);
        PowerMockito.when(mNavigationManager.prepareTelematicsInformationRequestForLaneGuidance(mIpcRequestData)).thenReturn(mRequest);
        PowerMockito.when(mMessageProcessor.getTimerStatusForWlOrMx()).thenReturn(false);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage_guidence_null() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE);
        PowerMockito.when(mIpcCpuComListener.getSystemState()).thenReturn(true);
        PowerMockito.when(mUtil.getNavRepetitionStatus()).thenReturn(true);
        PowerMockito.when(mUtil.isNavRepetition()).thenReturn(true);
        PowerMockito.when(mNavigationManager.prepareTelematicsInformationRequestForLaneGuidance(mIpcRequestData)).thenReturn(null);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage_guidence_notDuvMX() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE);
        PowerMockito.when(mUtil.isVehicleDuv()).thenReturn(false);
        PowerMockito.when(mUtil.isVehicleMx()).thenReturn(false);
        PowerMockito.when(mNavigationManager.prepareNavigationMessageForTurnByTurn(mIpcRequestData, true)).thenReturn(mRequest);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
        PowerMockito.when(mNavigationManager.prepareNavigationMessageForTurnByTurn(mIpcRequestData, true)).thenReturn(null);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage_phoneBrowser() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER);
        PowerMockito.when(mBrowsingDataManager.preparePhoneBrowsingData(mIpcRequestData)).thenReturn(mRequest);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage_phoneDetails() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS);
        PowerMockito.when(mPhoneStatusMessageManager.preparePhoneDetailRequest(mIpcRequestData)).thenReturn(mRequest);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_processMessage_phoneDetailsBrowser() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS_BROWSER);
        PowerMockito.when(mPhoneStatusMessageManager.preparePhoneDetailRequest(mIpcRequestData)).thenReturn(mRequest);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMessage", mIpcRequestData);
    }

    @Test
    public void test_updateLastSentAudioMetaData() throws Exception {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mProcessingAudioItem", mProcessingAudioItem);
        PowerMockito.when(mProcessingAudioItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "updateLastSentAudioMetaData", mIpcRequestData);
    }

    @Test
    public void test_processAndSendTelematicData() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_AUDIO);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processAndSendTelematicData", mIpcRequestData);
    }

    @Test
    public void test_processMsgForPhoneDetails() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMsgForPhoneDetails", mIpcRequestData);
    }

    @Test
    public void test_processMsgForPhoneDetailsBrowsing() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMsgForPhoneDetailsBrowsing", mIpcRequestData);
    }

    @Test
    public void test_processMetaDataMsg() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processMetaDataMsg", mIpcRequestData);
    }

    @Test
    public void test_processPhoneMsgForCherokee() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processPhoneMsgForCherokee", mIpcRequestData);
    }

    @Test
    public void test_processAndSendAudioMsg() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processAndSendAudioMsg", mIpcRequestData, true);
    }

    @Test
    public void test_sendDirectCpuMessage() throws Exception {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIpcServiceCpuComManager", mIpcServiceCpuComManager);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "sendDirectCpuMessage", mRequest);
    }

    @Test
    public void test_sendDirectCpuMessage_nul() throws Exception {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIpcServiceCpuComManager", (Object[]) null);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "sendDirectCpuMessage", mRequest);
    }

    @Test
    public void test_sendTelematicCpuMessage() throws Exception {
        PowerMockito.when(mUtil.isVehicleDt()).thenReturn(false);
        PowerMockito.when(mUtil.isVehicleCherokee()).thenReturn(false);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "sendTelematicCpuMessage", mRequest, true);
    }

    @Test
    public void test_sendTelematicCpuMessage_null() throws Exception {
        PowerMockito.when(mUtil.isVehicleDt()).thenReturn(false);
        PowerMockito.when(mUtil.isVehicleCherokee()).thenReturn(false);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIpcServiceCpuComManager", (Object[]) null);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "sendTelematicCpuMessage", mRequest, true);
    }

    @Test
    public void test_resetTbtToDefault() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "resetTbtToDefault");
    }

    @Test
    public void test_isNavigationRequest() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isNavigationRequest");
    }

    @Test
    public void test_isNextReqAudioType() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_CURR_TIME_META_DATA);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isNextReqAudioType");
    }

    @Test
    public void test_isNextReqPhoneType() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isNextReqPhoneType");
    }

    @Test
    public void test_isNextReqNavigationType() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isNextReqNavigationType");
    }

    @Test
    public void test_isNextReqPhoneTypeForMx() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isNextReqPhoneTypeForMx");
    }

    @Test
    public void test_isNextReqPhoneTypeForCherokee() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isNextReqPhoneTypeForCherokee");
    }

    @Test
    public void test_isNextReqPhoneBrowserType() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS_BROWSER);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isNextReqPhoneBrowserType");
    }

    @Test
    public void test_isNextReqLaneGuidanceType() throws Exception {
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isNextReqLaneGuidanceType");
    }

    @Test
    public void test_notifyStatusToPhoneService() throws Exception {
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS_BROWSER);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "notifyStatusToPhoneService");
    }

    @Test
    public void test_prepareProcessingEaCallRequest() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "prepareProcessingEaCallRequest");
    }

    @Test
    public void test_prepareAndSendTelematicRequest() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "prepareAndSendTelematicRequest", mTelematicInfoMessage);
    }

    @Test
    public void test_prepareAndSendTelematicRequest_checkRequest() throws Exception {
        PowerMockito.when(mRequestQueueManager.checkRequestExist()).thenReturn(true);
        PowerMockito.when(mRequestQueueManager.isNonPriorityReqAvailableInQueue()).thenReturn(true);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "prepareAndSendTelematicRequest", (Object) null);
    }

    @Test
    public void test_prepareAndSendTelematicRequest_null() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "prepareAndSendTelematicRequest", (Object) null);
    }

    @Test
    public void test_isVehicleRenegadeOrToroMca() throws Exception {
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isVehicleRenegadeOrToroMca");
    }

    @Test
    public void test_handleNavigationMsgIfAvailable() throws Exception {
        PowerMockito.when(mNavigationManager.getNavigationRequest()).thenReturn(mRequest);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "handleNavigationMsgIfAvailable");
    }

    @Test
    public void test_handleNavigationMsgIfAvailable_navigationInfo() throws Exception {
        PowerMockito.when(mNavigationInfo.getNavigationMsg()).thenReturn(mRequest);
        PowerMockito.when(mNavigationInfo.isValid()).thenReturn(true);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "handleNavigationMsgIfAvailable");
    }

    @Test
    public void test_processNextMsg() throws Exception {
        PowerMockito.when(mRequestQueueManager.isNavItemAvailable()).thenReturn(true);
        PowerMockito.when(mRequestQueueManager.getRequestData(0)).thenReturn(mIpcRequestData);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
        PowerMockito.when(mIpcRequestData.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processNextMsg");
    }

    @Test
    public void test_processNextMsg_false() throws Exception {
        PowerMockito.when(mRequestQueueManager.isNavItemAvailable()).thenReturn(false);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processNextMsg");
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(false);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "processNextMsg");
    }

    @Test
    public void test_isVehicleDucato() throws Exception {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.DUCATO);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isVehicleDucato");
    }

    @Test
    public void test_isVehicleTipo() throws Exception {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.TIPO);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isVehicleTipo");
    }

    @Test
    public void test_isVehicleDucatoOrTipo() throws Exception {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.DUCATO);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.TIPO);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.PROMASTER);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "isVehicleDucatoOrTipo");
    }

    @Test
    public void test_initiateNavigationCpuMessage_null() throws Exception {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIpcServiceCpuComManager", (Object[]) null);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "initiateNavigationCpuMessage", mRequest);
        Whitebox.invokeMethod(mDefaultMessageProcessor, "initiateNavigationCpuMessage", null);
    }

    @Test
    public void test_getSystemState() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIpcCpuComListener", mIpcCpuComListener);
        mDefaultMessageProcessor.getSystemState();
    }

    @Test
    public void test_notifyBlockedState() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessing", false);
        mDefaultMessageProcessor.notifyBlockedState(mTelematicInfoMessage, true);
    }

    @Test
    public void test_notifyBlockedState_notBEV() {
        PowerMockito.when(mUtil.isVehicleBev()).thenReturn(false);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessing", false);
        mDefaultMessageProcessor.notifyBlockedState(mTelematicInfoMessage, true);
    }

    @Test
    public void test_notifyBlockedState_notBEV_false() {
        PowerMockito.when(mUtil.isVehicleBev()).thenReturn(false);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessing", false);
        mDefaultMessageProcessor.notifyBlockedState(mTelematicInfoMessage, false);
    }

    @Test
    public void test_notifyBlockedState_notProcessing() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessing", true);
        mDefaultMessageProcessor.notifyBlockedState(mTelematicInfoMessage, true);
    }

    @Test
    public void test_notifyUnBlockedState() {
        PowerMockito.when(mUtil.isVehicleRenegadeMca()).thenReturn(true);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessing", true);
        PowerMockito.when(mRequestQueueManager.checkAudioRequestExist()).thenReturn(true);
        mDefaultMessageProcessor.notifyUnBlockedState(true);
    }

    @Test
    public void test_notifyUnBlockedState_notProcessing() {
        PowerMockito.when(mRequestQueueManager.checkAudioRequestExist()).thenReturn(true);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessing", false);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mProcessingAudioItem", mProcessingAudioItem);
        PowerMockito.when(mRequestQueueManager.isNextReqAvailableAudioOnly()).thenReturn(false);
        mDefaultMessageProcessor.notifyUnBlockedState(true);
    }

    @Test
    public void test_notifyUnBlockedState_processing() {
        PowerMockito.when(mRequestQueueManager.checkAudioRequestExist()).thenReturn(true);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessing", true);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mProcessingAudioItem", mProcessingAudioItem);
        PowerMockito.when(mRequestQueueManager.isNextReqAvailableAudioOnly()).thenReturn(false);
        mDefaultMessageProcessor.notifyUnBlockedState(true);
    }

    @Test
    public void test_notifyUnBlockedState_processingNextAudio() {
        PowerMockito.when(mRequestQueueManager.checkAudioRequestExist()).thenReturn(true);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessing", true);
        PowerMockito.when(mRequestQueueManager.isNextReqAvailableAudioOnly()).thenReturn(true);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mProcessingAudioItem", (Object[]) null);

        mDefaultMessageProcessor.notifyUnBlockedState(true);
    }

    @Test
    public void test_notifyUnBlockedState_true() {
        PowerMockito.when(mUtil.isVehicleRenegadeMca()).thenReturn(false);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        PowerMockito.when(mRequestQueueManager.isNextReqAvailableAudioOnly()).thenReturn(false);
        mDefaultMessageProcessor.notifyUnBlockedState(true);
    }

    @Test
    public void test_notifyUnBlockedState_false() {
        mDefaultMessageProcessor.notifyUnBlockedState(false);
    }

    @Test
    public void test_notifyEaCallState() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessingTimerRunning", true);
        mDefaultMessageProcessor.notifyEaCallState();
    }


    @Test
    public void test_notifyEaCallState_else() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessingTimerRunning", false);
        mDefaultMessageProcessor.notifyEaCallState();
    }

    @Test
    public void test_notifyNonEaCallState() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsProcessingTimerRunning", true);
        mDefaultMessageProcessor.notifyNonEaCallState();
    }

    @Test
    public void test_sendPriorityRequest() {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.RENEGADE);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.TORO_MCA);
        mDefaultMessageProcessor.sendPriorityRequest();
    }


    @Test
    public void test_sendPriorityRequest_priority() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mProcessingPriorityAudioItem", mProcessingPriorityAudioItem);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mCurrentProcessingItem", mCurrentProcessingItem);
        PowerMockito.when(mProcessingPriorityAudioItem.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PRIORITY_AUDIO);

        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PHONE_FOR_MX);

        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        mDefaultMessageProcessor.sendPriorityRequest();
    }

    @Test
    public void test_isPhonePopupEnabled() {
        mDefaultMessageProcessor.isPhonePopupEnabled();
    }

    @Test
    public void test_hasCallEnded() {
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).thenReturn(IpcServiceManagerConstants.MessageDataType
                .TELEMATIC_PHONE_FOR_MX);
        mDefaultMessageProcessor.hasCallEnded();
    }

    @Test
    public void test_notifyStatus() {

        Whitebox.setInternalState(mDefaultMessageProcessor, "mCurrentProcessingCmd", mCurrentProcessingCmd);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mCurrentProcessingTbtCmd", mCurrentProcessingTbtCmd);
        mDefaultMessageProcessor.notifyStatus(0);
    }

    @Test
    public void test_notifyStatus_null() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mCurrentProcessingCmd", (Object[]) null);
        mDefaultMessageProcessor.notifyStatus(0);
    }

    @Test
    public void test_notifyWorkingStatus() {
        mDefaultMessageProcessor.notifyWorkingStatus(true);
        mDefaultMessageProcessor.notifyWorkingStatus(false);
    }

    @Test
    public void test_notifyNavigationStatus() {
        mDefaultMessageProcessor.notifyNavigationStatus(false);
    }

    @Test
    public void test_notifyAllData() {
        int kind = 0;
        byte[] data = {};
        mDefaultMessageProcessor.notifyAllData(kind, data);
    }

    @Test
    public void test_notifyDisplayInfo() {
        byte[] data = {1, 1, 1, 1, 1};
        mDefaultMessageProcessor.notifyDisplayInfo(data);
    }

    @Test
    public void test_subscribeCmdListener_cherokee_dt() {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.CHEROKEE);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25);
        mDefaultMessageProcessor.subscribeCmdListener();
    }

    @Test
    public void test_subscribeCmdListener_mx_duv() {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.MX);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.DUV598);
        mDefaultMessageProcessor.subscribeCmdListener();
    }

    @Test
    public void test_subscribeCmdListener_null() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIpcServiceCpuComManager", (Object[]) null);
        mDefaultMessageProcessor.subscribeCmdListener();
    }

    @Test
    public void test_startTimer() {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.MX);
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.DUV598);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(false);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsEaCallNotified", true);
        mDefaultMessageProcessor.startTimer();
    }

    @Test
    public void test_startTimer_telematic_phone_cherokee() {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.CHEROKEE);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).
                thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mCurrentProcessingItem", mCurrentProcessingItem);
        mDefaultMessageProcessor.startTimer();
    }

    @Test
    public void test_startTimer_telematic_phone_mx() {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.MX);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).
                thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX);
        mDefaultMessageProcessor.startTimer();
    }

    @Test
    public void test_startTimer_telematic_audio() {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.MX);
        PowerMockito.when(mCurrentProcessingItem.getRequestType()).
                thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO);
        mDefaultMessageProcessor.startTimer();
    }

    @Test
    public void test_startTimer_telematic_priority_audio() {
        Whitebox.setInternalState(mDefaultMessageProcessor, "mProcessingPriorityAudioItem", mProcessingPriorityAudioItem);
        PowerMockito.when(mProcessingPriorityAudioItem.getRequestType())
                .thenReturn(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO);
        mDefaultMessageProcessor.startTimer();
    }


    @Test
    public void test_startTimer_telematic_executive_request() {
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mProcessingPriorityAudioItem", mProcessingPriorityAudioItem);
        mDefaultMessageProcessor.startTimer();
    }

    @Test
    public void test_startTimer_default() {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.CHEROKEE);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        mDefaultMessageProcessor.startTimer();
    }


    @Test
    public void test_startTimer_false() {
        PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.MX);
        Whitebox.setInternalState(mDefaultMessageProcessor, "mIsEaCallNotified", false);
        PowerMockito.when(mPriorityDataHandler.isActive()).thenReturn(true);
        mDefaultMessageProcessor.startTimer();
    }

    @Test
    public void test_getSubscribeCmdList() {
        String[] vehicleModels = {IpcServiceManagerConstants.VehicleModel.BEV,
                IpcServiceManagerConstants.VehicleModel.DUCATO,
                IpcServiceManagerConstants.VehicleModel.TIPO,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_363,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_376,
                IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA,
                IpcServiceManagerConstants.VehicleModel.TORO_MCA,
                IpcServiceManagerConstants.VehicleModel.RENEGADE,
                IpcServiceManagerConstants.VehicleModel.CHEROKEE,
                IpcServiceManagerConstants.VehicleModel.MX,
                IpcServiceManagerConstants.VehicleModel.DUV598,
                IpcServiceManagerConstants.VehicleModel.PROMASTER,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25,
                IpcServiceManagerConstants.VehicleModel.INVALID,
        };
        for (String vehicleModel : vehicleModels) {
            PowerMockito.when(mUtil.getVehicleModelName()).thenReturn(vehicleModel);
            mDefaultMessageProcessor.getSubscribeCmdList();

        }
    }
}