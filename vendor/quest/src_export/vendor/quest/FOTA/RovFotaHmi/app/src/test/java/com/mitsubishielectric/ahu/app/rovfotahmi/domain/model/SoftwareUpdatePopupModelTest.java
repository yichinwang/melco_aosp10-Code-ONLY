/**
 * @file      SoftwareUpdatePopupModelTest.java
 * @brief     Test class for RovSoftwareUpdatePopupModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Krishnendhu
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief test class for RovSoftwareUpdatePopupModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ISoftwareUpdatePopupModel.class,LogUtility.class,PopupManager.class, RovSoftwareUpdatePopupModel.class, ExtSrvManager.class})
public class SoftwareUpdatePopupModelTest {

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of PopupServiceConnection.
     */
    @Mock
    RovSoftwareUpdatePopupModel.PopupServiceConnection mPopupServiceConnection;


    /**
     *List of Popups Status.
     */
    HashMap<Integer, Integer> mPopupStatusList = new HashMap<>();



    @Mock
    PopupManager popupManager;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;
    @Mock
    ExtSrvManager mExtSrvManager;
    /**
     * Instance of softwareUpdatePopupModel.
     */
    @Mock
    RovSoftwareUpdatePopupModel softwareUpdatePopupModel;

    @Mock
    ISoftwareUpdatePopupModel iSoftwareUpdatePopupModel;


    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = RovSoftwareUpdatePopupModel.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(softwareUpdatePopupModel, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws IllegalAccessException, InstantiationException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(PopupManager.class);

        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.when(PopupManager.getInstance()).thenReturn(popupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        softwareUpdatePopupModel = new RovSoftwareUpdatePopupModel();
        iSoftwareUpdatePopupModel = softwareUpdatePopupModel.getClass().newInstance();
//        SoftwareUpdateData softwareUpdateData1 = new SoftwareUpdateData(1,mock(ExtPopupReqInfo.class),mock(ExtPopupNotificationListener.class));
//        SoftwareUpdateData softwareUpdateData2 = new SoftwareUpdateData(1,mock(ExtPopupReqInfo.class),mock(ExtPopupNotificationListener.class));
//
//        mPendingPopupList.add(softwareUpdateData1);
//        mPendingPopupList.add(softwareUpdateData2);


    }

    /**
     * @brief Test Method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        softwareUpdatePopupModel.initialize(mContext);
        Field fieldContext = softwareUpdatePopupModel.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(softwareUpdatePopupModel,mLogUtility);
    }

    /**
     * @brief Test Method used to show popup.
     */
    @Test
    public void testShowPopup_if() throws Exception {
        ExtPopupReqInfo extPopupReqInfo = mock(ExtPopupReqInfo.class);
        ExtPopupNotificationListener extPopupNotificationListener = mock(ExtPopupNotificationListener.class);
        mContext = mock(Context.class);
        setPrivateField("mContext", mContext);
        int result = softwareUpdatePopupModel.showPopup(0, extPopupReqInfo, extPopupNotificationListener);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test Method used to show popup.
     */
    @Test
    public void testShowPopup_else() throws Exception {
        ExtPopupReqInfo extPopupReqInfo = mock(ExtPopupReqInfo.class);
        ExtPopupNotificationListener extPopupNotificationListener = mock(ExtPopupNotificationListener.class);
        mContext = mock(Context.class);
        setPrivateField("mContext", mContext);
        setPrivateField("mBindStatus", true);
        int result = softwareUpdatePopupModel.showPopup(0, extPopupReqInfo, extPopupNotificationListener);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test Method used to update popup.
     */
    @Test
    public void testUpdatePopup() throws Exception {
        boolean result = softwareUpdatePopupModel.updatePopup(0, null);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test Method used to dismiss current showing popup.
     */
    @Test
    public void testDismissPopup_if() throws Exception {
        mPopupStatusList.put(0,0);
        setPrivateField("mPopupStatusList",mPopupStatusList);
        boolean result = softwareUpdatePopupModel.dismissPopup(0);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method used to dismiss current showing popup.
     */
    @Test
    public void testDismissPopup_else() throws Exception {
        boolean result = softwareUpdatePopupModel.dismissPopup(0);
//        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method used to check whether a particular type of popup is already showing.
     */
    @Test
    public void testIsShowing() throws Exception {
        boolean result = softwareUpdatePopupModel.isShowing(0);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method used to get receipt number of a particular type of popup.
     */
    @Test
    public void testGetReceiptNumber() throws Exception {
        RovSoftwareUpdatePopupModel rovSoftwareUpdatePopupModel = new RovSoftwareUpdatePopupModel();
        int result = rovSoftwareUpdatePopupModel.getReceiptNumber(0);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test Method used to dismiss all popups.
     */
    @Test
    public void testDismissAllPopup() throws Exception {
        mPopupStatusList.put(0,0);
        setPrivateField("mPopupStatusList",mPopupStatusList);
        softwareUpdatePopupModel.dismissAllPopup();
    }

    /**
     * @brief Test Method used ti register intents for receiver.
     */
    @Test
    public void testRegisterIntent() throws Exception {

        List<Intent> intentList= new ArrayList<>();
        intentList.add(Intent.getIntent(Intent.ACTION_AIRPLANE_MODE_CHANGED));
        intentList.add(Intent.getIntent(Intent.ACTION_ALL_APPS));
        softwareUpdatePopupModel.registerIntent(intentList, 0);
    }



    /**
     * @brief Private method to create Object for  InnerClass of PhonePowerManager
     */

    private Object createInnerClassobject(String innerClassName) throws Exception
    {
//        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.RovSoftwareUpdatePopupModel"+innerClassName);
//        Constructor<?> constructor = innerClass.getDeclaredConstructor(RovSoftwareUpdatePopupModel.class);
//        constructor.setAccessible(true);
//        return constructor.newInstance(softwareUpdatePopupModel);

        RovSoftwareUpdatePopupModel.PopupServiceConnection popupServiceConnection=softwareUpdatePopupModel.new PopupServiceConnection();

        return popupServiceConnection;
    }

    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test
    public void testonServiceConnected() throws Exception {
        List<SoftwareUpdateData> mPendingPopupList = new ArrayList<>();

        setPrivateField("mPendingPopupList", mPendingPopupList);
        IBinder binder=mock(IBinder.class);

        PopupManager popupManager=mock(PopupManager.class);
        PowerMockito.mockStatic(PopupManager.class);
       when(PopupManager.getInstance()).thenReturn(popupManager);

        RovSoftwareUpdatePopupModel.PopupServiceConnection popupServiceConnection=softwareUpdatePopupModel.new PopupServiceConnection();
        when(mExtSrvManager.getService(anyString())).thenReturn(null);
        popupServiceConnection.onServiceConnected(null,binder);

    }

    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test
    public void testOnServiceDisConnected() throws Exception {

        RovSoftwareUpdatePopupModel.PopupServiceConnection popupServiceConnection=softwareUpdatePopupModel.new PopupServiceConnection();

        IBinder binder=mock(IBinder.class);
        ComponentName componentName=mock(ComponentName.class);
        popupServiceConnection.onServiceDisconnected(componentName);



    }

    @Test
    public void test_show() throws Exception{
        Method showMethod = RovSoftwareUpdatePopupModel.class.getDeclaredMethod("show", int.class, ExtPopupReqInfo.class, ExtPopupNotificationListener.class);
        showMethod.setAccessible(true);
        int result = (int) showMethod.invoke(softwareUpdatePopupModel,0, null, null);
        Assert.assertEquals(0,result);
    }

    @Test
    public void testBindEsmService() throws Exception{
        Method method = RovSoftwareUpdatePopupModel.class.getDeclaredMethod("bindEsmService", Context.class);
        method.setAccessible(true);
        method.invoke(softwareUpdatePopupModel,mContext);
    }

    @Test
    public void testSetPopupBinder() throws Exception{
        List<SoftwareUpdateData> pendingPopupList = new ArrayList<>();

        setPrivateField("mContext", mContext);
        pendingPopupList.add(null);

        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mExtSrvManager.getService(Const.POPUP_SERVICE)).thenReturn(mock(IBinder.class));
        IBinder binder=mock(IBinder.class);
        setPrivateField("mPendingPopupList",pendingPopupList);

        softwareUpdatePopupModel.setPopUpBinder(binder);
    }

    @Test
    public void testSetServiceCallback() throws Exception{
        softwareUpdatePopupModel.setServiceCallback(null);
    }

    @Test
    public void testSetSystemState() throws Exception{
        softwareUpdatePopupModel.setSystemState(true);
    }

    @Test
    public void testStartUserInteractionTimer() throws Exception{
        setPrivateField("sIsTimedState",true);
        softwareUpdatePopupModel.startUserInteractionTimer();
        softwareUpdatePopupModel.startUserInteractionTimer();
    }

    @Test
    public void testRescheduleInteractionTimer() throws Exception{
        softwareUpdatePopupModel.startUserInteractionTimer();
    }

    @Test
    public void testCancelUserInteractionThread_if() throws Exception{
        setPrivateField("sIsTimedState", true);
        setPrivateField("mIsUserInteractionTimerRunning", true);
        softwareUpdatePopupModel.startUserInteractionTimer();
        softwareUpdatePopupModel.cancelUserInteractionThread();
    }
    @Test
    public void testCancelUserInteractionThread_else() throws Exception{
        softwareUpdatePopupModel.cancelUserInteractionThread();
    }

    @Test
    public void testRescheduleUserInteractionTimer_if() throws Exception{
        setPrivateField("sIsTimedState", true);
        setPrivateField("mIsUserInteractionTimerRunning", true);
        softwareUpdatePopupModel.startUserInteractionTimer();
        softwareUpdatePopupModel.rescheduleUserInteractionTimer();
    }

    @Test
    public void testRescheduleUserInteractionTimer_else() throws Exception{
        softwareUpdatePopupModel.rescheduleUserInteractionTimer();
    }

    /**
     * @brief Testcase for test run() inside UserInteractionTimeOutThread
     */

    @Test
    public void testRun_UserInteractionTimeOutThread_if() throws Exception{

        Field field = softwareUpdatePopupModel.getClass().getDeclaredField("mUserInteractionTimeOutThread");;
        field.setAccessible(true);
        setPrivateField("sIsTimedState", true);
        setPrivateField("mIRoVServiceCallback", mock(IRoVServiceCallback.class));
        softwareUpdatePopupModel.startUserInteractionTimer();
        Object object = field.get(softwareUpdatePopupModel);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Testcase for test run() inside UserInteractionTimeOutThread
     */

    @Test
    public void testRun_UserInteractionTimeOutThread_else() throws Exception{

        Field field = softwareUpdatePopupModel.getClass().getDeclaredField("mUserInteractionTimeOutThread");;
        field.setAccessible(true);
        setPrivateField("sIsTimedState", true);
        setPrivateField("mIRoVServiceCallback", null);

        softwareUpdatePopupModel.startUserInteractionTimer();
        Object object = field.get(softwareUpdatePopupModel);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }
}

