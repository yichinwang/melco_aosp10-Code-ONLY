package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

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
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class, ExtSrvManager.class, LogUtility.class, PopupManager.class})
public class WifiClientPopupModelTest {

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    @Mock
    PopupManager popupManager;
    /**
     * Instance of PopupServiceConnection.
     */
    @Mock
    WifiClientPopupModel.PopupServiceConnection mPopupServiceConnection;

    /**
     * List of Popups Status.
     */
    @Mock
    ConcurrentHashMap<Integer, Integer> mPopupStatusList;

    /**
     * List of Popups.
     */
    @Mock
    List<WifiClientData> mPendingPopupList;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    ExtSrvManager mExtSrvManager;

    @Mock
    ExtPopupReqInfo extPopupReqInfo;

    @Mock
    ExtPopupNotificationListener extPopupNotificationListener;

    /**
     * Instance of wifiClientPopupModel.
     */
    @Mock
    WifiClientPopupModel wifiClientPopupModel;

    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = wifiClientPopupModel.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(wifiClientPopupModel, value);
    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(PopupManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        wifiClientPopupModel = new WifiClientPopupModel();
        setPrivateField("mContext", mock(Context.class));
    }

    /**
     * @brief Test Method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        wifiClientPopupModel.initialize(mContext);
    }

    /**
     * @brief Test Method used to show popup.
     */
    @Test
    public void testShowPopup_if() throws Exception {
        int result = wifiClientPopupModel.showPopup(0, extPopupReqInfo, extPopupNotificationListener);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testShowPopup_else() throws Exception {
        setPrivateField("mBindStatus", true);
        int result = wifiClientPopupModel.showPopup(0, extPopupReqInfo, extPopupNotificationListener);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test Method used to dismiss current showing popup.
     */
    @Test
    public void testDismissPopup_ifIfIf() throws Exception {
        setPrivateField("mPopupStatusList", mPopupStatusList);
        when(mPopupStatusList.get(0)).thenReturn(0);
        when(mPopupStatusList.containsKey(0)).thenReturn(true);
        when(PopupManager.getInstance().cancel(0, true)).thenReturn(true);
        boolean result = wifiClientPopupModel.dismissPopup(0);
        Assert.assertEquals(true, result);
    }

    @Test
    public void testDismissPopup_ifIfElse() throws Exception {
        setPrivateField("mPopupStatusList", mPopupStatusList);
        when(mPopupStatusList.get(0)).thenReturn(0);
        when(mPopupStatusList.containsKey(0)).thenReturn(true);
        when(PopupManager.getInstance().cancel(0, true)).thenReturn(false);
        boolean result = wifiClientPopupModel.dismissPopup(0);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testDismissPopup_ifElse() throws Exception {
        setPrivateField("mPopupStatusList", mPopupStatusList);
        when(mPopupStatusList.get(0)).thenReturn(0);
        when(mPopupStatusList.containsKey(0)).thenReturn(false);
        when(PopupManager.getInstance().cancel(0, true)).thenReturn(false);
        boolean result = wifiClientPopupModel.dismissPopup(0);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testDismissPopup_else() throws Exception {
        setPrivateField("mPopupStatusList", null);
        boolean result = wifiClientPopupModel.dismissPopup(0);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testDismissPopup_exception() throws Exception {
        setPrivateField("mPopupStatusList", mPopupStatusList);
        when(mPopupStatusList.get(0)).thenReturn(0);
        when(mPopupStatusList.containsKey(0)).thenReturn(true);
        when(PopupManager.getInstance().cancel(0, true)).thenReturn(true);
        doThrow(RemoteException.class).when(popupManager).cancel(0,true);

        boolean result = wifiClientPopupModel.dismissPopup(0);
    }


    /**
     * @brief Test Method used to dismiss all popups.
     */
    @Test
    public void testDismissAllPopup_if() throws Exception {
        ConcurrentHashMap<Integer, Integer> mPendingPopupList = new ConcurrentHashMap<>();
        mPendingPopupList.put(1, 100);
        mPendingPopupList.put(2, 200);
        mPendingPopupList.put(3, 300);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.cancel(100,true)).thenReturn(true);
        setPrivateField("mPopupStatusList", mPendingPopupList);
        wifiClientPopupModel.dismissAllPopup();
    }
    @Test
    public void testDismissAllPopup_exception() throws Exception {
        ConcurrentHashMap<Integer, Integer> mPendingPopupList = new ConcurrentHashMap<>();
        mPendingPopupList.put(1, 100);
        mPendingPopupList.put(2, 200);
        mPendingPopupList.put(3, 300);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.cancel(100,true)).thenReturn(true);
        setPrivateField("mPopupStatusList", mPendingPopupList);
        doThrow(RemoteException.class).when(popupManager).cancel(100,true);
        wifiClientPopupModel.dismissAllPopup();
    }

    /**
     * @brief Test Method used ti register intents for receiver.
     */
    @Test
    public void testRegisterIntent() throws Exception {
        List<Intent> intentList = new ArrayList<>();
        intentList.add(Intent.getIntent(Intent.ACTION_AIRPLANE_MODE_CHANGED));
        intentList.add(Intent.getIntent(Intent.ACTION_ALL_APPS));
        wifiClientPopupModel.registerIntent(intentList, 0);
    }

    /**
     * @brief Private method to create Object for  InnerClass of PhonePowerManager
     */
    private Object createInnerClassobject(String innerClassName) throws Exception {
        WifiClientPopupModel.PopupServiceConnection popupServiceConnection = wifiClientPopupModel.new PopupServiceConnection();
        return popupServiceConnection;
    }
    /**
     * @brief Testcase for test onServiceConnect  method
     */
/*    @Test
    public void testonServiceConnected() throws Exception {
        List<WifiClientData> mPendingPopupList = new ArrayList<>();
        WifiClientData wifiClientData=mock(WifiClientData.class);
        mPendingPopupList.add(wifiClientData);
        Field pendingList=wifiClientPopupModel.getClass().getDeclaredField("mPendingPopupList");
        pendingList.setAccessible(true);
        pendingList.set(wifiClientPopupModel,mPendingPopupList);
        IBinder binder=mock(IBinder.class);
        PopupManager popupManager=mock(PopupManager.class);
        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        WifiClientPopupModel.PopupServiceConnection popupServiceConnection=wifiClientPopupModel.new PopupServiceConnection();
        when(mExtSrvManager.getService(anyString())).thenReturn(null);
        popupServiceConnection.onServiceConnected(null,binder);
        when(mExtSrvManager.getService(anyString())).thenReturn(binder);
        popupServiceConnection.onServiceConnected(null,binder);
    }*/

    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test
    public void testOnServiceDisConnected() throws Exception {
        WifiClientPopupModel.PopupServiceConnection popupServiceConnection = wifiClientPopupModel.new PopupServiceConnection();
        IBinder binder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        popupServiceConnection.onServiceDisconnected(componentName);
    }

    @Test
    public void testBindPopupService() throws Exception {
        Method method = wifiClientPopupModel.getClass().getDeclaredMethod("bindPopupService", Context.class);
        method.setAccessible(true);
//        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
//        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        WifiClientPopupModel.PopupServiceConnection popupServiceConnection = mock(WifiClientPopupModel.PopupServiceConnection.class);
        when(mContext.bindService(null, popupServiceConnection, Context.BIND_AUTO_CREATE)).thenReturn(true);
        setPrivateField("mPopupServiceConnection", popupServiceConnection);

        method.invoke(wifiClientPopupModel, mContext);
    }

    @Test
    public void testIsShowing() throws Exception {
        boolean result = wifiClientPopupModel.isShowing(0);
        Assert.assertEquals(false, result);

    }

    @Test
    public void testGetReceiptNumber() throws Exception {
        HashMap<Integer, Integer> popupStatusList = new HashMap<>();
        popupStatusList.put(1,2);
        int result = wifiClientPopupModel.getReceiptNumber(1);
    }

    @Test
    public void testShow() throws Exception {
        Method method = wifiClientPopupModel.getClass().getDeclaredMethod("show", int.class, ExtPopupReqInfo.class, ExtPopupNotificationListener.class);
        method.setAccessible(true);
        int result = (int) method.invoke(wifiClientPopupModel, 0, mock(ExtPopupReqInfo.class), mock(ExtPopupNotificationListener.class));
        Assert.assertEquals(0, result);
    }

    @Test
    public void testShow_exception() throws Exception {
        Method method = wifiClientPopupModel.getClass().getDeclaredMethod("show", int.class, ExtPopupReqInfo.class, ExtPopupNotificationListener.class);
        method.setAccessible(true);
        doThrow(RemoteException.class).when(popupManager).show(Mockito.any(),Mockito.any());
        int result = (int) method.invoke(wifiClientPopupModel, 0, mock(ExtPopupReqInfo.class), mock(ExtPopupNotificationListener.class));
        Assert.assertEquals(0, result);
    }

    @Test
    public void testUnBindPopupService() throws Exception {
        setPrivateField("mBindStatus", true);
        wifiClientPopupModel.unbindPopupService(mContext);
    }

    @Test
    public void testRemovePopupFromList() throws Exception {
        wifiClientPopupModel.removePopupFromList(1);
    }

    @Test
    public void testOnServiceConnected_if() throws Exception {
        WifiClientData wifiClientData = new WifiClientData();
        WifiClientPopupModel.PopupServiceConnection popupServiceConnection = wifiClientPopupModel.new PopupServiceConnection();
        IBinder binder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        when(mExtSrvManager.getService(Const.POPUP_SERVICE)).thenReturn(binder);
        ConcurrentHashMap<Integer, WifiClientData> mPendingPopupList = new ConcurrentHashMap<>();
//        setPrivateField("mPendingPopupList", mPendingPopupList);
        mPendingPopupList.put(1, wifiClientData);
        mPendingPopupList.put(2, wifiClientData);
        setPrivateField("mPendingPopupList",mPendingPopupList);
        popupServiceConnection.onServiceConnected(componentName, binder);
    }

    @Test
    public void testOnServiceConnected_exception() throws Exception {
        WifiClientData wifiClientData = new WifiClientData();
        WifiClientPopupModel.PopupServiceConnection popupServiceConnection = wifiClientPopupModel.new PopupServiceConnection();
        IBinder binder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        when(mExtSrvManager.getService(Const.POPUP_SERVICE)).thenReturn(binder);
        ConcurrentHashMap<Integer, WifiClientData> mPendingPopupList = new ConcurrentHashMap<>();
//        setPrivateField("mPendingPopupList", mPendingPopupList);
        mPendingPopupList.put(1, wifiClientData);
        mPendingPopupList.put(2, wifiClientData);
        setPrivateField("mPendingPopupList",mPendingPopupList);
        doThrow(NullPointerException.class).when(mExtSrvManager).getService(Const.POPUP_SERVICE);
        popupServiceConnection.onServiceConnected(componentName, binder);
    }

    @Test
    public void testOnServiceConnected_else() throws Exception {
        WifiClientPopupModel.PopupServiceConnection popupServiceConnection = wifiClientPopupModel.new PopupServiceConnection();
        IBinder binder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        when(mExtSrvManager.getService(Const.POPUP_SERVICE)).thenReturn(null);
        ConcurrentHashMap<Integer, Integer> mPendingPopupList = new ConcurrentHashMap<>();


//        setPrivateField("mPendingPopupList", mPendingPopupList);
        Whitebox.setInternalState(wifiClientPopupModel,"mPendingPopupList",mPendingPopupList);
//        when(mPendingPopupList.entrySet().iterator()).thenReturn(mock(Iterator.class));
/*        Set<Map.Entry<Integer, Integer>> ss = new HashSet<>();
        when(mPendingPopupList.entrySet()).thenReturn(ss);
        when(ss.iterator()).thenReturn(ss.iterator());
        when(ss.iterator().hasNext()).thenReturn(true);*/


        popupServiceConnection.onServiceConnected(componentName, binder);
    }

    @Test
    public void test_removeAllPopup_ifIf() throws Exception{
        HashSet<Integer> mRemovePopupList = new HashSet<>();
        mRemovePopupList.add(1);
        setPrivateField("mRemovePopupList",mRemovePopupList);
        wifiClientPopupModel.removeAllPopup();
    }

    @Test
    public void test_removeAllPopup() throws Exception{
        HashSet<Integer> mRemovePopupList = new HashSet<>();
        setPrivateField("mRemovePopupList",mRemovePopupList);
        wifiClientPopupModel.removeAllPopup();
    }

    @Test
    public void test_removeAllPopup_exception() throws Exception{
        HashSet<Integer> mRemovePopupList = new HashSet<>();
        mRemovePopupList.add(1);
        setPrivateField("mRemovePopupList",mRemovePopupList);
        doThrow(RemoteException.class).when(popupManager).cancel(anyInt(),anyBoolean());
        wifiClientPopupModel.removeAllPopup();
    }
}
