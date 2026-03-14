/**
 * @file      TbmUpdatePopupModelTest.java
 * @brief     Test class for TbmFotaUpdatePopupModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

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
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief test class for TbmFotaUpdatePopupModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class,ExtSrvManager.class, LogUtility.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class TbmUpdatePopupModelTest {

    /**
     * Instance of Context.
     */
    Context  context = mock(Context.class);

    @Mock
    PopupManager popupManager;
    /**
     *List of Popups Status.
     */
    HashMap<Integer, Integer> mPopupStatusList = new HashMap<>();

    List<TbmFotaUpdateData> mPendingPopupList = new ArrayList<>();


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
    /*   @InjectMocks*/
    TbmFotaUpdatePopupModel softwareUpdatePopupModel;

    @Mock
    TbmFotaUpdateData tbmFotaUpdateData ;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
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
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.when(PopupManager.getInstance()).thenReturn(popupManager);

        softwareUpdatePopupModel = new TbmFotaUpdatePopupModel();
        tbmFotaUpdateData = new TbmFotaUpdateData();

        mPopupStatusList.put(1,1);

    }

    /**
     * @brief Test Method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        softwareUpdatePopupModel.initialize(context);
    }

    /**
     * @brief Test Method used to show popup.
     */
    @Test
    public void testShowPopup_if() throws Exception {
        setPrivateField("mContext", context);
        int result = softwareUpdatePopupModel.showPopup(0, null, null);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testShowPopup_else() throws Exception {
        setPrivateField("mBindStatus", true);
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
    public void testDismissPopup_try() throws Exception {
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
        int result = softwareUpdatePopupModel.getReceiptNumber(4);
        Assert.assertNotEquals(0, result);
    }

    /**
     * @brief Test Method used to dismiss all popups.
     */
    @Test
    public void testDismissAllPopup() throws Exception {
        softwareUpdatePopupModel.dismissAllPopup();
    }

    @Test
    public void testDismissAllPopup_while() throws Exception{
        setPrivateField("mPopupStatusList",mPopupStatusList);
        softwareUpdatePopupModel.dismissAllPopup();
    }

    /**
     * @brief Test method for private method "show"
     */
    @Test
    public void test_show() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method showMethod = TbmFotaUpdatePopupModel.class.getDeclaredMethod("show",int.class,
                ExtPopupReqInfo.class, ExtPopupNotificationListener.class);
        showMethod.setAccessible(true);
        int result = (int) showMethod.invoke(softwareUpdatePopupModel, 0,null, null);
        Assert.assertEquals(0,result);
    }
    /**
     * @brief Test Method used ti register intents for receiver.
     */
    @Test
    public void testRegisterIntent() throws Exception {
        //Commented code gives NullPointerException, so added some real intents
        List<Intent> intentList= new ArrayList<>();
        intentList.add(Intent.getIntent(Intent.ACTION_AIRPLANE_MODE_CHANGED));
        intentList.add(Intent.getIntent(Intent.ACTION_ALL_APPS));
//        softwareUpdatePopupModel.registerIntent(Arrays.<Intent>asList(null), 1);
        softwareUpdatePopupModel.registerIntent(intentList,2);
    }



    /**
     * @brief Private method to create Object for  InnerClass of PhonePowerManager
     */

    private Object createInnerClassobject(String innerClassName) throws Exception
    {
        TbmFotaUpdatePopupModel.PopupServiceConnection popupServiceConnection=softwareUpdatePopupModel.new PopupServiceConnection();

        return popupServiceConnection;
    }

    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test
    public void testonServiceConnected() throws Exception {
        mPendingPopupList.add(tbmFotaUpdateData);

        setPrivateField("mPendingPopupList",mPendingPopupList);
        IBinder binder=mock(IBinder.class);
        TbmFotaUpdatePopupModel.PopupServiceConnection popupServiceConnection=softwareUpdatePopupModel.new PopupServiceConnection();
        when(mExtSrvManager.getService(anyString())).thenReturn(null);
        popupServiceConnection.onServiceConnected(null,binder);
    }

    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test
    public void testOnServiceDisConnected() throws Exception {
        TbmFotaUpdatePopupModel.PopupServiceConnection popupServiceConnection=softwareUpdatePopupModel.new PopupServiceConnection();
        ComponentName componentName=mock(ComponentName.class);
        popupServiceConnection.onServiceDisconnected(componentName);
    }

    @Test(expected = ConcurrentModificationException.class)
    public void testSetPopupBinder_if() throws Exception{
        mPendingPopupList.clear();
        TbmFotaUpdateData tbmUpdateData = new TbmFotaUpdateData(1,mock(ExtPopupReqInfo.class),mock(ExtPopupNotificationListener.class));

        List<TbmFotaUpdateData> pendingPopupList = new ArrayList<>();
        pendingPopupList.add(null);
        pendingPopupList.add(tbmUpdateData);
        setPrivateField("mPendingPopupList",pendingPopupList);


        setPrivateField("mContext", context);
//        Whitebox.setInternalState(softwareUpdatePopupModel,"mPendingPopupList",pendingPopupList);
        IBinder binder=mock(IBinder.class);
        when(mExtSrvManager.getService(Const.POPUP_SERVICE)).thenReturn(binder);
        softwareUpdatePopupModel.setPopUpBinder(binder);
    }

    @Test
    public void testBindEsmService() throws Exception{
        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        Method method = TbmFotaUpdatePopupModel.class.getDeclaredMethod("bindEsmService", Context.class);
        method.setAccessible(true);
        method.invoke(softwareUpdatePopupModel, context);
    }
}