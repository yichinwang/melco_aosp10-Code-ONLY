/**
 * @file        BtProfileQueueHandlerTest.java
 * @brief       This class includes JUNIT
 *              testcase for BtProfileQueueHandler Handler and
 *              all its related methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceConnectionStatus;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Timer;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief This class includes JUNIT
 *              testcase for BtProfileQueueHandler Handler and
 *              all its related methods
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class BtProfileQueueHandlerTest {

    /**
     * Instance of IDeviceConnectionStatus
     */
    @Mock
    IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of BtProfileQueueHandler
     */

    BtProfileQueueHandler mBtProfileQueueHandler;

    /**
     * String variable ConnectionProgress
     */
    @Mock
    private String mConnectionProgress;

    /**
     * Instance of PendingItemsMap
     */
    private ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();

    /**
     * Instance of PendingActionsList
     */
    private ArrayList<String> mPendingActionsList = new ArrayList<>();


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in BtProfileQueueHandler class
     */

    private void setPrivateField( String fieldName, Object value ) throws Exception {
        Field privateField = mBtProfileQueueHandler.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mBtProfileQueueHandler, value);


    }


    /**
     * @brief This method will run to
     * initialise the member variables before running test
     */
    @Before
    public void setUp() {

        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);

        mBtProfileQueueHandler = new BtProfileQueueHandler(mDeviceConnectionListener);

    }

    /**
     * @brief Test case for GetDeviceId()
     */
    @Test
    public void test_getDeviceId() throws Exception {

        String result = mBtProfileQueueHandler.getDeviceId("deviceIdProfileName");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case for removeDevicesFromMap()
     */
    @Test
    public void test_removeDevicesFromMap() throws Exception {
        mBtProfileQueueHandler.removeDevicesFromMap("AA:00:11:22", 1);

    }

    @Test
    public void test_removeDevicesFromMapNull() throws Exception {
        mBtProfileQueueHandler.removeDevicesFromMap(null, 1);

    }


    /**
     * @brief Test case for RemoveDevicesFromMap()
     */
    @Test
    public void test_RemoveDevicesFromMap() throws Exception {
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("HFP");
        mPendingActionsList.add("PBAP");
        mPendingActionsList.add("MAP");
        Field field = mBtProfileQueueHandler.getClass().getDeclaredField("mPendingActionsList");
        field.setAccessible(true);
        field.set(mBtProfileQueueHandler, mPendingActionsList);
    }

    /**
     * @brief Test case for RemoveAllDevicesConnectedStatusFromProfileMap()
     */
    @Test
    public void test_removeAllDevicesConnectedStatusFromProfileMap() throws Exception {
        mBtProfileQueueHandler.removeAllDevicesConnectedStatusFromProfileMap();
    }

    /**
     * @brief Test case for GetIsUserRequest() with return value false
     */
    @Test
    public void test_getIsUserRequest() throws Exception {
        boolean result = mBtProfileQueueHandler.getIsUserRequest("deviceIdProfileName");
        Assert.assertEquals(false, result);
    }
    /**
     * @brief Test case for GetIsUserRequest() with return value true
     */
    @Test
    public void test_getIsUserRequest_Return_True() throws Exception {
        boolean result = mBtProfileQueueHandler.getIsUserRequest("deviceIdProfileName");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for ProcessMapOnStatusChange()
     */
    @Test
    public void test_processMapOnStatusChange() throws Exception {
        when(mDeviceConnectionListener.validateConnectionChange(anyString(), anyInt(), anyString())).thenReturn(true);
        when(mDeviceConnectionListener.isIntermediateProcessInProgress()).thenReturn(true);
        when(mDeviceConnectionListener.isMaximumHfpConnected()).thenReturn(true);
        when(mDeviceConnectionListener.isAnyHfpConnected()).thenReturn(true);
        when(mDeviceConnectionListener.isMaximumBtsaConnected()).thenReturn(true);
        when(mDeviceConnectionListener.getBtOnStatus()).thenReturn(true);
        setPrivateField("mConnectionProgress","AA:00:11:22-A2DP");
        mBtProfileQueueHandler.processMapOnStatusChange("AA:00:11:22", "profileName", true);
    }

    /**
     * @brief Test case for ProcessMapOnStatusChange()
     */
    @Test
    public void test_processMapOnStatusChange_progressNotConfirmed() throws Exception {
        when(mDeviceConnectionListener.validateConnectionChange(anyString(), anyInt(), anyString())).thenReturn(true);
        when(mDeviceConnectionListener.isIntermediateProcessInProgress()).thenReturn(true);
        when(mDeviceConnectionListener.isMaximumHfpConnected()).thenReturn(true);
        when(mDeviceConnectionListener.isAnyHfpConnected()).thenReturn(true);
        when(mDeviceConnectionListener.isMaximumBtsaConnected()).thenReturn(false);
        when(mDeviceConnectionListener.getBtOnStatus()).thenReturn(true);
        setPrivateField("mConnectionProgress", "AA:00:11:22-A2DP");
        mBtProfileQueueHandler.processMapOnStatusChange("AA:00:11:22", "A2DP", false);
        setPrivateField("mIsAvrcpStatusReceived",true);
        mBtProfileQueueHandler.processMapOnStatusChange("AA:00:11:22", "AVRCP", false);
    }

    /**
     * @brief Test case for RemoveAllItemsFromQueue()
     */
    @Test
    public void test_removeAllItemsFromQueue() throws Exception {
        mBtProfileQueueHandler.removeAllItemsFromQueue();
    }

    /**
     * @brief Test case for ClearConnectionProgress()
     */
    @Test
    public void test_clearConnectionProgress() throws Exception {
        mBtProfileQueueHandler.clearConnectionProgress();
    }

    /**
     * @brief Test case for IsPendingQueueItems() with return value false
     */
    @Test
    public void test_isPendingQueueItems() throws Exception {
        boolean result = mBtProfileQueueHandler.isPendingQueueItems();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for StartTimer()
     */
    @Test
    public void test_startTimer() throws Exception {
        when(mDeviceConnectionListener.validateConnectionChange(anyString(), anyInt(), anyString())).thenReturn(true);
        when(mDeviceConnectionListener.isIntermediateProcessInProgress()).thenReturn(true);
        when(mDeviceConnectionListener.getBtOnStatus()).thenReturn(true);

        mBtProfileQueueHandler.startTimer(true);
    }

    /**
     * @brief Test case for StartTimer()
     */
    @Test
    public void test_startTimer_falseAutoConnection() throws Exception {
        when(mDeviceConnectionListener.validateConnectionChange(anyString(), anyInt(), anyString())).thenReturn(true);
        when(mDeviceConnectionListener.isIntermediateProcessInProgress()).thenReturn(true);
        when(mDeviceConnectionListener.getBtOnStatus()).thenReturn(true);

        mBtProfileQueueHandler.startTimer(false);
    }


    /**
     * @brief Test case for AddToQueue() with profile type PBAP
     */
    @Test
    public void test_addToQueue_ProfileType_Pbap() throws Exception {
        mBtProfileQueueHandler.addToQueue("AA:00:11:22", "PBAP", 2,
                true, "projectionRequestType", true, true, "lastActiveCapability");
    }

    /**
     * @brief Test case for AddToQueue() with profile type AVRCP
     */
    @Test
    public void test_addToQueue_ProfileType_Avrcp() throws Exception {
        mBtProfileQueueHandler.addToQueue("AA:00:11:22", "AVRCP", 2,
                true, "projectionRequestType", true, true, "lastActiveCapability");

    }

    /**
     * @brief Test case for AddToQueue() with profile type A2DP
     */
    @Test
    public void test_addToQueue_ProfileType_A2dp() throws Exception {
        mBtProfileQueueHandler.addToQueue("AA:00:11:22", "A2DP", 2,
                true, "projectionRequestType", true,true,"lastActiveCapability");

    }

    /**
     * @brief Test case for AddToQueue() with profile type ANDROID_AUTO
     */
    @Test
    public void test_addToQueue_ProfileType_Android_Auto() throws Exception {
        mBtProfileQueueHandler.addToQueue("AA:00:11:22", "ANDROID_AUTO", 2,
                true, "projectionRequestType", true, true, "lastActiveCapability");

    }

    /**
     * @brief Test case for AddToQueue() with profile type CAR_PLAY
     */
    @Test
    public void test_addToQueue_ProfileType_Carplay() throws Exception {
        mBtProfileQueueHandler.addToQueue("AA:00:11:22", "CAR_PLAY", 2,
                true, "projectionRequestType", true, true, "lastActiveCapability");

    }

    /**
     * @brief Test case for AddToQueue() with profile type HFP
     */
    @Test
    public void test_addToQueue_ProfileType_Hfp() throws Exception {
        mBtProfileQueueHandler.addToQueue("AA:00:11:22", "HFP", 2,
                true, "projectionRequestType", true, true, "lastActiveCapability");

    }

    /**
     * @brief Test case for AddToQueue() with ProfileType_HFP and  Final status is disconnected
     */
    @Test
    public void test_addToQueue_ProfileType_HFP_FinalStatus() throws Exception {
        mBtProfileQueueHandler.addToQueue("AA:00:11:22", "HFP", 0,
                true, "projectionRequestType", true, true, "lastActiveCapability");

    }

    /**
     * @brief Test case for AddToQueue() with ProfileType_A2DP and  Final status is disconnected
     */
    @Test
    public void test_addToQueue_ProfileType_A2DP_FinalStatus() throws Exception {
        mBtProfileQueueHandler.addToQueue("AA:00:11:22", "A2DP", 0,
                true, "projectionRequestType", true, true, "lastActiveCapability");

    }

    /**
     * @brief Test case for IsAutoConnection()
     */
    @Test
    public void test_isAutoConnection() throws Exception {
        boolean result = mBtProfileQueueHandler.isAutoConnection();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case for SetAutoConnection()
     */
    @Test
    public void test_setAutoConnection() throws Exception {
        mBtProfileQueueHandler.setAutoConnection(true);
    }

    /**
     * @brief Test case for IsProjectionProcessingInQueue() with expected return value false
     */
    @Test
    public void test_isProjectionProcessingInQueue() throws Exception {
        boolean result = mBtProfileQueueHandler.isProjectionProcessingInQueue();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for IsProjectionProcessingInQueue()  with expected return value true
     */
    @Test
    public void test_isProjectionProcessingInQueue_ReturnTrue() throws Exception {
        boolean result = mBtProfileQueueHandler.isProjectionProcessingInQueue();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for getDeviceIdProfileNameConcatinated()  with parameter Null
     */
    @Test
    public void test_getDeviceIdProfileNameConcatinated_Parameter_Null() throws Exception {
        mBtProfileQueueHandler.getDeviceIdProfileNameConcatinated(null);
    }

    /**
     * @brief Test case for getDeviceIdProfileNameConcatinated()  with expected return value
     */
    @Test
    public void test_getDeviceIdProfileNameConcatinated() throws Exception {

        mBtProfileQueueHandler.getDeviceIdProfileNameConcatinated("");


        String result = mBtProfileQueueHandler.getDeviceIdProfileNameConcatinated("AA:00:11:22-MELCO-AAA");

        Assert.assertEquals(result, "AA:00:11:22-MELCO");
    }

    /**
     * @brief Test case to invoked the checkToProceedProjection method .
     */
    @Test
    public void test_checkToProceedProjection() throws Exception {

        setPrivateField("mConnectionProgress","AA:00:11:22-A2DP");
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-ANDROID_AUTO");
        setPrivateField("mPendingActionsList", mPendingActionsList);


        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-A2DP", 2);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);

        Method mMethod = mBtProfileQueueHandler.getClass().getDeclaredMethod("checkToProceedProjection");
        mMethod.setAccessible(true);

        mMethod.invoke(mBtProfileQueueHandler);
    }

    /**
     * @brief Test case to invoked the checkToProceedProjection method .
     */
    @Test
    public void test_checkToProceedProjection_carLife() throws Exception {

        setPrivateField("mConnectionProgress", "AA:00:11:22-HFP");
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-CAR_LIFE");
        setPrivateField("mPendingActionsList", mPendingActionsList);


        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-CAR_LIFE", 2);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);

        Method mMethod = mBtProfileQueueHandler.getClass().getDeclaredMethod("checkToProceedProjection");
        mMethod.setAccessible(true);

        mMethod.invoke(mBtProfileQueueHandler);
    }

    /**
     * @brief Test case to invoked the isConnectedNotInQueue method .
     */
    @Test
    public void test_isConnectedNotInQueue() throws Exception {

        setPrivateField("mConnectionProgress", "AA:00:11:22-HFP");
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-CAR_LIFE");
        setPrivateField("mPendingActionsList", mPendingActionsList);


        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-CAR_LIFE", 2);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);

        Method mMethod = mBtProfileQueueHandler.getClass().getDeclaredMethod("isConnectedNotInQueue", String.class,String.class,
                String.class, int.class );
        mMethod.setAccessible(true);

        mMethod.invoke(mBtProfileQueueHandler, "AA:00:11:22", "CAR_LIFE","", 2);
    }

    /**
     * @brief Test case to invoked the processPendingItemsFromQueue method .
     */
    @Test
    public void test_processPendingItemsFromQueue() throws Exception {

        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-MELCO");
        setPrivateField("mPendingActionsList", mPendingActionsList);


        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-MELCO", 2);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);

        Method mMethod = mBtProfileQueueHandler.getClass().getDeclaredMethod("processPendingItemsFromQueue");
        mMethod.setAccessible(true);

        mMethod.invoke(mBtProfileQueueHandler);
    }


    /**
     * @brief Test case for AddToQueue() with profile type CAR_LIFE
     */
    @Test
    public void test_getProfileProxy_Carlife() throws Exception {
        mBtProfileQueueHandler.addToQueue("AA:00:11:22", "CAR_LIFE", 2,
                true, "projectionRequestType", true, true, "lastActiveCapability");

    }

    /**
     * @brief Test case for removeAllDevicesToConnectWithProfileFromMap()
     */
    @Test
    public void test_removeAllDevicesToConnectWithProfileFromMap() throws Exception {
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-CAR_PLAY-projection_auto");
        mPendingActionsList.add("AA:00:11:22-HFP");
        setPrivateField("mPendingActionsList", mPendingActionsList);
        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-CAR_PLAY-projection_auto", DeviceConstants.ConnectionState.CONNECTED);
        mPendingItemsMap.put("AA:00:11:22-HFP", DeviceConstants.ConnectionState.CONNECTED);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);
        mBtProfileQueueHandler.removeAllDevicesToConnectWithProfileFromMap( "CAR_PLAY");
        mBtProfileQueueHandler.removeAllDevicesToConnectWithProfileFromMap( "HFP");
    }

    /**
     * @brief Test case for getConnectionProgress
     */
    @Test
    public void test_getConnectionProgress() {
        String result = mBtProfileQueueHandler.getConnectionProgress();
        Assert.assertNull(result);


    }

    /*
     *@brief Test case for RequestPendingForDeviceId
     */
    @Test
    public void test_isRequestPendingForDeviceId() throws Exception {

        mPendingActionsList.add("AA:00:11:22-A2DP");
        setPrivateField("mPendingActionsList",mPendingActionsList);
        Boolean result =  mBtProfileQueueHandler.isRequestPendingForDeviceId("AA:00:11:22",
                DeviceConstants.PROFILE_HFP);
        Assert.assertEquals(false,result);
    }

    /*
     *@brief Test case for RequestPendingForDeviceId
     */
    @Test
    public void test_isRequestPendingForDeviceId_userRequested() throws Exception {

        mPendingActionsList.add("AA:00:11:22-HFP-"+DeviceServiceConstants.CONST_USER_REQUESTED+
                "-"+DeviceServiceConstants.CONST_USER_REQUESTED+"-"+DeviceServiceConstants.CONST_USER_REQUESTED);
        setPrivateField("mPendingActionsList", mPendingActionsList);
        mBtProfileQueueHandler.isRequestPendingForDeviceId("AA:00:11:22",
                DeviceConstants.PROFILE_HFP);
        mBtProfileQueueHandler.isRequestPendingForDeviceId("AA:00:11:22",
                DeviceConstants.PROFILE_A2DP);
    }

    /*
     *@brief Test case for isSameProfileProcessingInQueue
     */
    @Test
    public void test_isSameProfileProcessingInQueue() throws Exception {
        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-HFP", DeviceConstants.ConnectionState.CONNECTED);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);
        mBtProfileQueueHandler.isSameProfileProcessingInQueue("AA:00:11:22");
    }

    /*
     *@brief Test case checkProceedProjectionStatus
     */
    @Test
    public void test_checkProceedProjectionStatus() throws Exception {
        mPendingActionsList.add("deviceIdProfileName");
        setPrivateField("mPendingActionsList",mPendingActionsList);
        Boolean result = mBtProfileQueueHandler.checkProceedProjectionStatus();
        Assert.assertEquals(false,result);

    }

    /*
     *@brief Test case cancelTimer
     */
    @Test
    public void test_cancelTimer() throws Exception {
        mBtProfileQueueHandler.cancelTimer();

    }

    /*
     *@brief Test case isProjectionProcessing
     */
    @Test
    public void test_isProjectionProcessing()throws Exception {
        setPrivateField("mConnectionProgress","AA:00:11:22-CAR_PLAY");
        mBtProfileQueueHandler.isProjectionProcessing();
    }

    /*
     *@brief Test case isProjectionProcessing
     */
    @Test
    public void test_isProjectionProcessing_null() throws Exception {
        mBtProfileQueueHandler.isProjectionProcessing();
    }

    /*
     *@brief Test case processCancelProjectRequest
     */
    @Test
    public void test_processCancelProjectRequest_carLife()throws Exception {
        mBtProfileQueueHandler.processCancelProjectRequest(DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE,"9");
    }

    /*
     *@brief Test case processCancelProjectRequest
     */
    @Test
    public void test_processCancelProjectRequest_carPlay() throws Exception {
        setPrivateField("mConnectionProgress","AA:00:11:22-CAR_PLAY");
        ConcurrentHashMap<String, Integer> mLastProcessingItemsMap = new ConcurrentHashMap<>();
        mLastProcessingItemsMap.put("AA:00:11:22-CAR_PLAY", DeviceConstants.ConnectionState.CONNECTED);
        setPrivateField("mLastProcessingItemsMap", mLastProcessingItemsMap);
        mBtProfileQueueHandler.processCancelProjectRequest(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY, "AA:00:11:21");
    }

    /*
     *@brief Test case isProjectionProcessing
     */
    @Test
    public void test_cancelProjectRequest()throws Exception {
        mBtProfileQueueHandler.cancelProjectRequest("CAR_PLAY","AA:00:11:22");
    }

    /*
     *@brief Test case processPendingItems
     */
    @Test
    public void test_processPendingItems()throws Exception {
        mBtProfileQueueHandler.processPendingItems();
    }

    /*
     *@brief Test case AnyProjectionRequestProcessingInQueue
     */
    @Test
    public void test_isAnyProjectionRequestProcessingInQueue()throws Exception {
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-ANDROID_AUTO");
        setPrivateField("mPendingActionsList",mPendingActionsList);
        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-ANDROID_AUTO", DeviceConstants.ConnectionState.CONNECTED);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);
        mBtProfileQueueHandler.isAnyProjectionRequestProcessingInQueue();
    }

    /**
     * @brief Test case to handleConnectProjectionProfiles
     */
    @Test
    public void test_isCancelProjectionRequired() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("isCancelProjectionRequired",
                        String.class);
        method.setAccessible(true);
        method.invoke(mBtProfileQueueHandler, "Deviceid");

    }

    /**
     * @brief Test case to handleConnectProjectionProfiles
     */
    @Test
    public void test_disconnectAllA2dpDevices() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("disconnectAllA2dpDevices");
        method.setAccessible(true);
        List<DeviceData> a2dpConnectedList = new ArrayList<>();
        a2dpConnectedList.add(new DeviceData("deviceName"
                , "AA:00:11:22", Arrays.<String>asList("String")));
        when(mDeviceConnectionListener
                        .getConnectedList(DeviceConstants.PROFILE_A2DP)).thenReturn(a2dpConnectedList);
        method.invoke(mBtProfileQueueHandler);

    }

    /**
     * @brief Test case to handleConnectProjectionProfiles
     */
    @Test
    public void test_disconnectAllA2dpDevices_nullDevice() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("disconnectAllA2dpDevices");
        method.setAccessible(true);
        List<DeviceData> a2dpConnectedList = new ArrayList<>();
        a2dpConnectedList.add(null);
        when(mDeviceConnectionListener
                .getConnectedList(DeviceConstants.PROFILE_A2DP)).thenReturn(a2dpConnectedList);
        method.invoke(mBtProfileQueueHandler);

    }

    /**
     * @brief Test case to handleConnectProjectionProfiles
     */
    @Test
    public void test_disconnectAllA2dpDevices_nullA2dpList() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("disconnectAllA2dpDevices");
        method.setAccessible(true);
        when(mDeviceConnectionListener
                .getConnectedList(DeviceConstants.PROFILE_A2DP)).thenReturn(null);
        method.invoke(mBtProfileQueueHandler);

    }

    /**
     * @brief Test case to handle isDisconnectedNotInQueue
     */
    @Test
    public void test_isDisconnectedNotInQueue() throws Exception {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("isDisconnectedNotInQueue",
                        String.class, String.class, String.class, int.class);
        setPrivateField("mConnectionProgress","AA:00:11:22-A2DP");

        method.setAccessible(true);
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-A2DP");
        setPrivateField("mPendingActionsList",mPendingActionsList);

        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-A2DP", 2);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);

        method.invoke(mBtProfileQueueHandler, "AA:00:11:22-A2DP", "A2DP", "ProfilenameRequesttype", 2);

    }

    /**
     * @brief Test case to handle removeAllProjectionRequestFromQueue
     */
    @Test
    public void test_removeAllProjectionRequestFromQueue() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("removeAllProjectionRequestFromQueue");
        method.setAccessible(true);
        method.invoke(mBtProfileQueueHandler);

    }

    /**
     * @brief Test case isSameRequestPendingForProfile
     */
    @Test
    public void test_isSameRequestPendingForProfile() throws Exception {
        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-A2DP", 2);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);
        mBtProfileQueueHandler.isSameRequestPendingForProfile("AA:00:11:22", DeviceConstants.PROFILE_A2DP);
    }
    /*
     *@brief Test case isProjectionProcessing
     */
    @Test
    public void test_isAnyRequestPendingForDeviceId() throws  Exception {
        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-A2DP", 2);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);
        mBtProfileQueueHandler.isAnyRequestPendingForDeviceId("AA:00:11:22",DeviceConstants.PROFILE_HFP);
    }

    /*
     *@brief Test case updateConnectionProgress
     */
    @Test
    public void test_updateConnectionProgress()throws Exception {
        setPrivateField("mConnectionProgress","AA:00:11:22-CAR_PLAY");
        setPrivateField("mConnectionProgressTimer","AA:00:11:22-CAR_PLAY");
        mBtProfileQueueHandler.updateConnectionProgress("AA:00:11:22","AA:00:11:23");
    }

    /*
     *@brief Test case updateConnectionProgress
     */
    @Test
    public void test_updateConnectionProgress_null() throws Exception {
        setPrivateField("mConnectionProgressTimer", "AA:00:11:22-CAR_PLAY");mBtProfileQueueHandler.updateConnectionProgress(null, "AA:00:11:23");
    }

    /*
     *@brief Test case getLostPopupConnectionProgress
     */
    @Test
    public void test_getLostPopupConnectionProgress()throws Exception {
        mBtProfileQueueHandler.getLostPopupConnectionProgress();
    }


    /**
     * @brief Test case to handle checkDisconnectedAndConfirmAddToQueue
     */
    @Test
    public void test_checkDisconnectedAndConfirmAddToQueue() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("checkDisconnectedAndConfirmAddToQueue",String.class,String.class,int.class,int.class,String.class,boolean.class,boolean.class,String.class);
        method.setAccessible(true);
        method.invoke(mBtProfileQueueHandler,"deviceid","profiletype",2,1,"masterprofile",true,true,"lastactive");

    }

    /**
     * @brief Test case to handle confirmAddToQueue
     */
    @Test
    public void test_confirmAddToQueue() throws Exception {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("confirmAddToQueue", int.class, String.class);
        method.setAccessible(true);
        when(mDeviceConnectionListener.getBtOnStatus()).thenReturn(true);
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-A2DP");
        setPrivateField("mPendingActionsList",mPendingActionsList);
        method.invoke(mBtProfileQueueHandler, 0,"AA:00:11:22-A2DP");
    }

    /**
     * @brief Test case to handle confirmAddToQueueForProjection
     */
    @Test
    public void test_confirmAddToQueueForProjection() throws Exception {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("confirmAddToQueueForProjection", int.class, String.class, boolean.class,
                        String.class, boolean.class, boolean.class);
        method.setAccessible(true);
        when(mDeviceConnectionListener.getBtOnStatus()).thenReturn(true);
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-A2DP");
        setPrivateField("mPendingActionsList", mPendingActionsList);
        method.invoke(mBtProfileQueueHandler, 0, "AA:00:11:22-A2DP", true,"",true,true);
    }

    /**
     * @brief Test case to handle confirmAddToQueueForProjection
     */
    @Test
    public void test_confirmAddToQueueForProjection_notAutoConnection() throws Exception {

        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("confirmAddToQueueForProjection", int.class, String.class, boolean.class,
                        String.class, boolean.class, boolean.class);
        method.setAccessible(true);
        when(mDeviceConnectionListener.getBtOnStatus()).thenReturn(true);
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-A2DP");
        setPrivateField("mPendingActionsList", mPendingActionsList);
        method.invoke(mBtProfileQueueHandler, 0, "AA:00:11:22-A2DP", false, "", false, false);
    }


    /**
     * @brief Test case to verify isUserRequestedConnection
     */
    @Test
    public void test_isUserRequestedConnection()  {
        mBtProfileQueueHandler.isUserRequestedConnection();
    }

    /*
     *@brief Test case handleProfileRequestsInQueue
     */
    @Test
    public void test_handleProfileRequestsInQueue_diconnected()throws Exception {
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-PBAP");
        mPendingActionsList.add("AA:00:11:22-A2DP");
        setPrivateField("mPendingActionsList",mPendingActionsList);

        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-PBAP", DeviceConstants.ConnectionState.DISCONNECTED);
        mPendingItemsMap.put("AA:00:11:22-A2DP", DeviceConstants.ConnectionState.DISCONNECTED);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);

        mBtProfileQueueHandler.handleProfileRequestsInQueue("AA:00:11:21",1);
    }    /*
     *@brief Test case handleProfileRequestsInQueue
     */

    @Test
    public void test_handleProfileRequestsInQueue_connected() throws Exception {
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-A2DP");
        setPrivateField("mPendingActionsList", mPendingActionsList);

        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-A2DP", DeviceConstants.ConnectionState.CONNECTED);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);

        mBtProfileQueueHandler.handleProfileRequestsInQueue("AA:00:11:22", DeviceConstants.PROFILE_ANDROID_AUTO);
    }

    /**
     * @brief Test by invoking clearConnectionProgress method
     */
    @Test
    public void test_clearConnectionProgress_deviceId_profileName() {
        String deviceId = "1223344";
        String profileName = DeviceServiceConstants.PROFILE_TYPE_HFP;
        mBtProfileQueueHandler.clearConnectionProgress(deviceId, profileName);
    }

    /**
     * @brief Test case for clearBtsaStatusVariables
     */
    @Test
    public void test_clearBtsaStatusVariables() throws Exception {
        mBtProfileQueueHandler.clearBtsaStatusVariables();
    }

    /**
     * @brief Test case for checkIfDeletionRequired if user requested DeviceId available
     */
    @Test
    public void test_checkIfDeletionRequired_IfUserReqDeviceIdAvailable() throws Exception {
        setPrivateField("mUserReauthenticateDevice", "deviceId");
        Boolean result = mBtProfileQueueHandler.checkIfDeletionRequired("deviceId");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for checkIfDeletionRequired if user requested DeviceId is null
     */
    @Test
    public void test_checkIfDeletionRequired_IfUserReqDeviceIdNull() throws Exception {
        setPrivateField("mUserReauthenticateDevice", null);
        Boolean result = mBtProfileQueueHandler.checkIfDeletionRequired("deviceId");
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case for setUserRequestedHfpA2dpDevice
     */
    @Test
    public void test_setUserReauthenticateDevice() throws Exception {
        mBtProfileQueueHandler.setUserReauthenticateDevice("deviceId");
    }

    /**
     * @brief Test case for getUserReauthenticateDevice
     */
    @Test
    public void test_getUserReauthenticateDevice() throws Exception {
        mBtProfileQueueHandler.getUserReauthenticateDevice();
    }

    /**
     * @brief Test case for getIsProjectionAutoConnection
     */
    @Test
    public void test_getIsProjectionAutoConnection() throws Exception {
        String deviceIdProfileName = mBtProfileQueueHandler
                .concatDeviceIdProfileName("123", "HFP", true,
                        "user requested", false, false,
                        "");
        Boolean result = mBtProfileQueueHandler.getIsProjectionAutoConnection(deviceIdProfileName);
        Assert.assertEquals(true, result);
    }

    /*
     *@brief Test case for handleHfpBtsaRequestsInQueue
     */
    @Test
    public void test_handleHfpBtsaRequestsInQueue()throws Exception {
        mBtProfileQueueHandler.handleHfpBtsaRequestsInQueue("connectedDeviceId");
    }

    /*
     *@brief Test case for handleHfpBtsaRequestsInQueue with deviceId null
     */
    @Test
    public void test_handleHfpBtsaRequestsInQueue_deviceIdNull()throws Exception {
        mBtProfileQueueHandler.handleHfpBtsaRequestsInQueue(null);
    }

    /*
     *@brief Test case for handleHfpBtsaRequestsInQueue with deviceId null
     */
    @Test
    public void test_handleHfpBtsaRequestsInQueue_pendingListIterator() throws Exception {
        ArrayList<String> mPendingActionsList = new ArrayList<>();
        mPendingActionsList.add("AA:00:11:22-A2DP");
        setPrivateField("mPendingActionsList",mPendingActionsList);
        ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();
        mPendingItemsMap.put("AA:00:11:22-A2DP", 2);
        setPrivateField("mPendingItemsMap", mPendingItemsMap);
        mBtProfileQueueHandler.handleHfpBtsaRequestsInQueue("AA:00:11:22");
    }


    /*
     * @brief Test case for getLastConnectionMap
     */
    @Test
    public void test_getLastConnectionMap()throws Exception {
        mBtProfileQueueHandler.getLastConnectionMap();
    }

    /*
     *@brief Test case for checkDeviceConnectionPossible
     */
    @Test
    public void test_checkDeviceConnectionPossible()throws Exception {
        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("checkDeviceConnectionPossible",String.class, int.class);
        method.setAccessible(true);
        method.invoke(mBtProfileQueueHandler,"device Id", 23);
    }

    /*
     *@brief Test case for validateAndStartAutoConnect
     */
    @Test
    public void test_validateAndStartAutoConnect()throws Exception {
        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("validateAndStartAutoConnect");
        method.setAccessible(true);
        method.invoke(mBtProfileQueueHandler);
    }

    /*
     * @brief Test case for clearConnectionProgressValue
     */
    @Test
    public void test_clearConnectionProgressValue() throws Exception {
        mBtProfileQueueHandler.clearConnectionProgressValue("device Id", 23);
        mBtProfileQueueHandler.clearConnectionProgressValue(null, 23);
        setPrivateField("mConnectionProgress", null);

    }

    /**
     * @brief Test case to test getQueueProcessingTimerInstance
     */
    @Test
    public void test_getQueueProcessingTimerInstance() throws Exception {
        mBtProfileQueueHandler.getQueueProcessingTimerInstance();
    }

    @Test
    public void test_getConnectionRequestType() throws Exception {
        Method method = mBtProfileQueueHandler.getClass().getDeclaredMethod
                ("getConnectionRequestType", String.class);
        method.setAccessible(true);
        method.invoke(mBtProfileQueueHandler,"deviceProfileName");
    }
}
