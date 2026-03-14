/**
 * @file      SoftwareUpdatePopupModelTest.java
 * @brief     Test class for SoftwareUpdatePopupModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.fotahmi.domain.model.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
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
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
//import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief test class for SoftwareUpdatePopupModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class,ExtSrvManager.class, LogUtility.class})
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
    SoftwareUpdatePopupModel.PopupServiceConnection mPopupServiceConnection;


    /**
     *List of Popups Status.
     */
    @Mock
    HashMap<Integer, Integer> mPopupStatusList;


    /**
     *List of Popups.
     */
    @Mock
    List<SoftwareUpdateData> mPendingPopupList;


    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;
    @Mock
    ExtSrvManager mExtSrvManager;
    @Mock
    PopupManager popupManager;

    ESystemState eSystemState;
    /**
     * Instance of softwareUpdatePopupModel.
     */
    @Mock
    SoftwareUpdatePopupModel softwareUpdatePopupModel;

    @Mock
    IBinder iBinder;

    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = softwareUpdatePopupModel.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(softwareUpdatePopupModel, value);
    }


    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        PowerMockito.when(PopupManager.getInstance()).thenReturn(popupManager);
        PowerMockito.when(ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE)).thenReturn(iBinder);
        softwareUpdatePopupModel = new SoftwareUpdatePopupModel();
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
    public void testShowPopup() throws Exception {
        Field field = softwareUpdatePopupModel.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(softwareUpdatePopupModel,mock(Context.class));

        int result = softwareUpdatePopupModel.showPopup(0, null, null);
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
    public void testDismissPopup() throws Exception {
        boolean result = softwareUpdatePopupModel.dismissPopup(0);
        Assert.assertNotEquals(true, result);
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
        int result = softwareUpdatePopupModel.getReceiptNumber(0);
        Assert.assertNotEquals(0, result);
    }

    /**
     * @brief Test Method used to dismiss all popups.
     */
    @Test
    public void testDismissAllPopup() throws Exception {
        HashMap<Integer, Integer> mPendingPopupList = new HashMap<>();
        setPrivateField("mPopupStatusList",mPendingPopupList);
        mPendingPopupList.put(1, 100);
        mPendingPopupList.put(2,200);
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
//        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdatePopupModel"+innerClassName);
//        Constructor<?> constructor = innerClass.getDeclaredConstructor(SoftwareUpdatePopupModel.class);
//        constructor.setAccessible(true);
//        return constructor.newInstance(softwareUpdatePopupModel);

        SoftwareUpdatePopupModel.PopupServiceConnection popupServiceConnection=softwareUpdatePopupModel.new PopupServiceConnection();

        return popupServiceConnection;
    }

    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test(expected = IllegalArgumentException.class)
    public void testonServiceConnected() throws Exception {

        List<SoftwareUpdateData> mPendingPopupList = new ArrayList<>();

        SoftwareUpdateData softwareUpdateData=mock(SoftwareUpdateData.class);
        mPendingPopupList.add(softwareUpdateData);
        setPrivateField("mPendingPopupList",mPendingPopupList);

        IBinder binder=mock(IBinder.class);

        PopupManager popupManager=mock(PopupManager.class);
        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);

        SoftwareUpdatePopupModel.PopupServiceConnection popupServiceConnection=softwareUpdatePopupModel.new PopupServiceConnection();

        when(mExtSrvManager.getService(anyString())).thenReturn(null);

        popupServiceConnection.onServiceConnected(null,binder);

        when(mExtSrvManager.getService(anyString())).thenReturn(binder);

        popupServiceConnection.onServiceConnected(null,binder);

    }

    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test
    public void testOnServiceDisConnected() throws Exception {

        SoftwareUpdatePopupModel.PopupServiceConnection popupServiceConnection=softwareUpdatePopupModel.new PopupServiceConnection();

        IBinder binder=mock(IBinder.class);
        ComponentName componentName=mock(ComponentName.class);
        popupServiceConnection.onServiceDisconnected(componentName);



    }

    @Test
    public void testShow() throws Exception{
        Method method = SoftwareUpdatePopupModel.class.getDeclaredMethod("show", int.class, ExtPopupReqInfo.class, ExtPopupNotificationListener.class);
        method.setAccessible(true);
        method.invoke(softwareUpdatePopupModel,0, mock(ExtPopupReqInfo.class),mock(ExtPopupNotificationListener.class));
    }

    @Test
    public void testShow_throw() throws Exception{
        Method method = SoftwareUpdatePopupModel.class.getDeclaredMethod("show", int.class, ExtPopupReqInfo.class, ExtPopupNotificationListener.class);
        method.setAccessible(true);
        int result = (int) method.invoke(softwareUpdatePopupModel,0, mock(ExtPopupReqInfo.class),null);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testBindEsmService() throws Exception{

        Method method = SoftwareUpdatePopupModel.class.getDeclaredMethod("bindEsmService", Context.class);
        method.setAccessible(true);

        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        when(mContext.bindService(intentExtService,mock(SoftwareUpdatePopupModel.PopupServiceConnection.class),Context.BIND_AUTO_CREATE)).thenReturn(true);
        method.invoke(softwareUpdatePopupModel,mContext);
    }

    @Test
    public void testSetPopupBinder() throws Exception{
        softwareUpdatePopupModel.setPopUpBinder(mock(IBinder.class));
    }

    @Test
    public void testStartUserInteractionTimer() throws Exception{
        softwareUpdatePopupModel.startUserInteractionTimer();
    }

    @Test
    public void testRescheduleUserInteraction() throws Exception{
        setPrivateField("mIsUserInteractionTimerRunning",true);
        setPrivateField("mUserInteractionTimeOutThread",null);
        softwareUpdatePopupModel.rescheduleUserInteractionTimer();

    }

    @Test
    public void testCancelUserInteractionThread() throws Exception{
        softwareUpdatePopupModel.cancelUserInteractionThread();
    }

    @Test
    public void testSendUserInActiveIntentToServices() throws Exception{
        softwareUpdatePopupModel.sendUserInActiveIntentToService();
    }


}