/**
 * @file DeviceMirroringServiceManagerTest.java
 * @brief Test class for DeviceMirroringServiceManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Sumesh S S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.FavoriteListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.RecentListItem;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorPhoneStatusListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.internal.runners.statements.ExpectException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief This class includes JUNIT testcase for DeviceMirroringServiceManager
 *         and all its related methods
 */

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({PhoneServiceConstants.class, LogUtil.class})
public class DeviceMirroringServiceManagerTest {

    /**
     * instance of DeviceMirrorManager
     */
    @Mock
    DeviceMirrorManager mDeviceMirrorManager;

    /**
     * instance of IDeviceManagerServiceStatus
     */
    @Mock
    IDeviceManagerServiceStatus mDeviceServiceStatus;

    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * instance of CallData
     */
    @Mock
    CallData mCallData;

    /**
     * instance of Context
     */
    @Mock
    Context mContext;

    /**
     * instance of ServiceConnection
     */
    @Mock
    ServiceConnection mDeviceMirrorConnection;

    /**
     * instance of DeviceMirrorPhoneStatusListener
     */
    @Mock
    DeviceMirrorPhoneStatusListener mDeviceMirrorPhoneStatusListener;

    /**
     * instance of DeviceMirroringServiceManager
     */
    @InjectMocks
    DeviceMirroringServiceManager mDeviceMirroringServiceManager;

    /**
     * Device name for testing
     */
    private final String mDeviceName = "Melco Device";

    /**
     * Device address for testing
     */
    private final String mNumber= "123456789";

    LogUtil logUtil;

    /**
     * String constants for device id
     */
    private static final String DEVICE_ID = "9C:5H:CR:5T";

    /**
     * @brief Private Method used to initialize the data members in PhoneServiceManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mDeviceMirroringServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mDeviceMirroringServiceManager, value);

    }

    /**
     * @brief Method that run before @Test method
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mCallData=new CallData(20, mNumber, 2, DEVICE_ID, "telecomCallId", true, true, true, true);
        setPrivateField("mCallData",mCallData);
    }

    /**
     * @brief Testcase that test SetPhoneHookStatus method
     */
    @Test
    public void test_setPhoneHookStatus() throws Exception {
        mDeviceMirroringServiceManager.setPhoneHookStatus(0);
    }

    /**
     * @brief Testcase that test SetPhoneHookStatus method with DeviceMirrorManager instance not null
     */
    @Test
    public void test_setPhoneHookStatus_withDeviceMirrorManagerInstance() throws Exception {
        Field field = mDeviceMirroringServiceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        field.setAccessible(true);
        field.set(mDeviceMirroringServiceManager, mDeviceMirrorManager);
        mDeviceMirroringServiceManager.setPhoneHookStatus(0);
    }

    /**
     * @brief Testcase that test SetPhoneHoldStatus method
     */
    @Test
    public void test_setPhoneHoldStatus() throws Exception {
        mDeviceMirroringServiceManager.setPhoneHoldStatus(0,1);
    }

    /**
     * @brief Testcase that test SetPhoneHoldStatus method with DeviceMirrorManager instance not null
     */
    @Test
    public void test_setPhoneHoldStatus_withDeviceMirrorManagerInstance() throws Exception {
        Field field = mDeviceMirroringServiceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        field.setAccessible(true);
        field.set(mDeviceMirroringServiceManager, mDeviceMirrorManager);
        mDeviceMirroringServiceManager.setPhoneHoldStatus(0,1);
    }

    /**
     * @brief Testcase that test SetPhoneMuteStatus method
     */
    @Test
    public void test_setPhoneMuteStatus() throws Exception {
        mDeviceMirroringServiceManager.setPhoneMuteStatus(0,1);
    }

    /**
     * @brief Testcase that test SetPhoneMuteStatus method with DeviceMirrorManager instance not null
     */
    @Test
    public void test_setPhoneMuteStatus_withDeviceMirrorManager() throws Exception {
        Field field = mDeviceMirroringServiceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        field.setAccessible(true);
        field.set(mDeviceMirroringServiceManager, mDeviceMirrorManager);
        mDeviceMirroringServiceManager.setPhoneMuteStatus(0,1);
    }

    /**
     * @brief Testcase that test Dial method
     */
    @Test
    public void test_dial() throws Exception {
        mDeviceMirroringServiceManager.dial(mNumber);
    }

    /**
     * @brief Testcase that test Dial method with DeviceMirrorManager instance not null
     */
    @Test
    public void test_dial_withDeviceMirrorManager() throws Exception {
        Field field = mDeviceMirroringServiceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        field.setAccessible(true);
        field.set(mDeviceMirroringServiceManager, mDeviceMirrorManager);
        mDeviceMirroringServiceManager.dial(mNumber);
    }

    /**
     * @brief Testcase that test EndPhone method
     */
    @Test
    public void test_endPhone() throws Exception {
        mDeviceMirroringServiceManager.endPhone(0);
    }

    /**
     * @brief Testcase that test EndPhone method with DeviceMirrorManager instance not null
     */
    @Test
    public void test_endPhone_withDeviceMirrorManager() throws Exception {
        Field field = mDeviceMirroringServiceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        field.setAccessible(true);
        field.set(mDeviceMirroringServiceManager, mDeviceMirrorManager);
        mDeviceMirroringServiceManager.endPhone(0);
    }

    /**
     * @brief Testcase that test notifyCpCall method
     */
    @Test
    public void test_notifyCpCall() throws Exception {
        mDeviceMirroringServiceManager.notifyCpCall();
    }

    /**
     * @brief Testcase that test notifyCpCall method with callDataListCp not null
     */
    @Test
    public void test_notifyCpCall_withCallDataListCp() throws Exception {
        setPrivateField("mCallStatus", 1);
        setPrivateField("mCallData", mCallData);
        mDeviceMirroringServiceManager.notifyCpCall();
    }

    /**
     * @brief Testcase that test SendCallBacksToHmi method
     */
    @Test
    public void test_sendCallBacksToHmi() throws Exception {
        mDeviceMirroringServiceManager.sendCallBacksToHmi();
    }

    /**
     * @brief Testcase that test GetCallDataListToNotify method
     */
    @Test
    public void test_getCallDataListToNotify() throws Exception {

        setPrivateField("mCallStatus",20);
        List<CallData> callDataList=new ArrayList<>();
        callDataList.add(mCallData);
        List<CallData> result = mDeviceMirroringServiceManager.getCallDataListToNotify();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Testcase that test GetCurrentActiveCallId method
     */
    @Test
    public void test_getCurrentActiveCallId() throws Exception {
        int result = mDeviceMirroringServiceManager.getCurrentActiveCallId();
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Testcase that test GetCurrentActiveCallId method with CallData instance null
     */
    @Test
    public void test_getCurrentActiveCallId_withCallDataInstancenull() throws Exception {
        Field field = mDeviceMirroringServiceManager.getClass().getDeclaredField("mCallData");
        field.setAccessible(true);
        field.set(mDeviceMirroringServiceManager, null);
        int result = mDeviceMirroringServiceManager.getCurrentActiveCallId();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Testcase that test getCallDuration method
     */
    @Test
    public void test_getCallDuration() throws Exception {
        long result = mDeviceMirroringServiceManager.getCallDuration();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase that test getMuteStatus method
     */
    @Test
    public void test_getMuteStatus() throws Exception {
        boolean result = mDeviceMirroringServiceManager.getMuteStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase that test getCallListForHmi method
     */
    @Test
    public void test_getCallListForHmi() throws Exception {
        Method method = mDeviceMirroringServiceManager.getClass().getDeclaredMethod("getCallListForHmi");
        method.setAccessible(true);
        method.invoke(mDeviceMirroringServiceManager);
    }

    /**
     * @brief Testcase that test getCallListForHmi method with callData null.
     */
    @Test
    public void test_getCallListForHmi_withCallDatanull() throws Exception {
        Method method = mDeviceMirroringServiceManager.getClass().getDeclaredMethod("getCallListForHmi");
        method.setAccessible(true);
        setPrivateField("mCallStatus", 1);
        setPrivateField("mCallData", null);
        method.invoke(mDeviceMirroringServiceManager);
    }

    /**
     * @brief Testcase that test CreateCallData method
     */
    @Test
    public void test_createCallData() throws Exception {
        for (int i = 18; i< 21; i++) {
            mDeviceMirroringServiceManager.createCallData(i);
        }
    }

    /**
     * @brief Testcase that test ConvertCallStatusForHmi method
     */
    @Test
    public void test_convertCallStatusForHmi() throws Exception {
        int[] convertedstatus = new int[]{4, 2, 0, 8, 7};
        int j = 0;
        for (int i = 20; i < 25; i++) {
            int result = mDeviceMirroringServiceManager.convertCallStatusForHmi(i);
            Assert.assertEquals(convertedstatus[j++], result);
        }
    }

    /**
     * @brief Testcase that test GenerateRandomValue method
     */
    @Test
    public void test_generateRandomValue() throws Exception {
        mDeviceMirroringServiceManager.generateRandomValue();

    }

    /**
     * @brief Testcase that test SetPhoneName method
     */
    @Test
    public void test_setPhoneName() throws Exception {
        mDeviceMirroringServiceManager.setPhoneName(mDeviceName);
    }

    /**
     * @brief Testcase that test SetPhoneNumber method
     */
    @Test
    public void test_setPhoneNumber() throws Exception {
        mDeviceMirroringServiceManager.setPhoneNumber(mNumber);
    }

    /**
     * @brief Testcase that test ResetCallDetails method
     */
    @Test
    public void test_resetCallDetails() throws Exception {
        mDeviceMirroringServiceManager.resetCallDetails();
    }

    /**
     * @brief Testcase that test ResetCallDetails method with CallData instance null
     */
    @Test
    public void test_resetCallDetails_withCallDataInstancenull() throws Exception {
        Field field = mDeviceMirroringServiceManager.getClass().getDeclaredField("mCallData");
        field.setAccessible(true);
        field.set(mDeviceMirroringServiceManager, null);
        mDeviceMirroringServiceManager.resetCallDetails();
    }

    /**
     * @brief Testcase that test onPhoneStatusChanged method in DeviceMirrorPhoneStatusListener
     */
    @Test
    public void test_onPhoneStatusChanged() throws Exception {
        DeviceMirrorPhoneStatusListener listener = (DeviceMirrorPhoneStatusListener) setDeviceMirrorPhoneStatusListener();
        listener.onPhoneStatusChanged(0);
    }

    /**
     * @brief Testcase that test onNotifyPhoneName method in DeviceMirrorPhoneStatusListener
     */
    @Test
    public void test_onNotifyPhoneName() throws Exception {
        DeviceMirrorPhoneStatusListener listener = (DeviceMirrorPhoneStatusListener) setDeviceMirrorPhoneStatusListener();
        listener.onNotifyPhoneName("Samsung");
    }

    /**
     * @brief Testcase that test onNotifyPhoneNumber method in DeviceMirrorPhoneStatusListener
     */
    @Test
    public void test_onNotifyPhoneNumber() throws Exception {
        DeviceMirrorPhoneStatusListener listener = (DeviceMirrorPhoneStatusListener) setDeviceMirrorPhoneStatusListener();
        listener.onNotifyPhoneNumber("9895598959");
    }

    /**
     * @brief Testcase that test onNotifyPhoneCallTime method in DeviceMirrorPhoneStatusListener
     */
    @Test
    public void test_onNotifyPhoneCallTime() throws Exception {
        DeviceMirrorPhoneStatusListener listener = (DeviceMirrorPhoneStatusListener) setDeviceMirrorPhoneStatusListener();
        listener.onNotifyPhoneCallTime(1l);
    }

    /**
     * @brief Testcase that test onNotifyPhoneMuteStatus
     */
    @Test
    public void test_onNotifyPhoneMuteStatus() throws Exception {
        DeviceMirrorPhoneStatusListener listener = (DeviceMirrorPhoneStatusListener) setDeviceMirrorPhoneStatusListener();
        listener.onNotifyPhoneMuteStatus(1);
    }

    /**
     * @brief Testcase that test onNotifyPhoneMuteStatus with status value not 1
     */
    @Test
    public void test_onNotifyPhoneMuteStatus_statusTwo() throws Exception {
        DeviceMirrorPhoneStatusListener listener = (DeviceMirrorPhoneStatusListener) setDeviceMirrorPhoneStatusListener();
        listener.onNotifyPhoneMuteStatus(2);
    }

    /**
     * @brief Testcase that test bindDeviceMirroringService
     */
    @Test
    public void test_bindDeviceMirroringService() throws Exception {
        mDeviceMirroringServiceManager.bindDeviceMirroringService(mContext);
    }

    /**
     * @brief Method to access field mDeviceMirrorConnection
     * Object: Return the object of DeviceMirrorConnection
     */
    private Object getDeviceMirrorConnection() throws Exception {
        Field privateField = mDeviceMirroringServiceManager.getClass().getDeclaredField("mDeviceMirrorConnection");
        privateField.setAccessible(true);
        return privateField.get(mDeviceMirroringServiceManager);
    }

    /**
     * @brief Testcase that test onServiceDisConnected method in DeviceMirrorPhoneStatusListener
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        ServiceConnection serviceConnection = (ServiceConnection) getDeviceMirrorConnection();
        IBinder iBinder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        serviceConnection.onServiceDisconnected(componentName);
    }

    /**
     * @brief Testcase that test onServiceDisConnected method in DeviceMirrorPhoneStatusListener with DeviceMirrorManager instance not null
     */
    @Test
    public void test_onServiceDisConnected_withDeviceMirrorManagerInstance() throws Exception {
        Field field = mDeviceMirroringServiceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        field.setAccessible(true);
        field.set(mDeviceMirroringServiceManager, mDeviceMirrorManager);
        ServiceConnection serviceConnection = (ServiceConnection) getDeviceMirrorConnection();
        IBinder iBinder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        serviceConnection.onServiceDisconnected(componentName);
    }

    /**
     * @brief Method to access field mDeviceMirrorPhoneStatusListener
     * @return Object: Return the object of DeviceMirrorPhoneStatusListener
     */
    private Object setDeviceMirrorPhoneStatusListener() throws Exception {
        Field privateField = mDeviceMirroringServiceManager.getClass().getDeclaredField("mDeviceMirrorPhoneStatusListener");
        privateField.setAccessible(true);
        return  privateField.get(mDeviceMirroringServiceManager);
    }

    /**
     * @brief Test for getCpFavoriteList
     */
    @Test
    public void test_getCpFavoriteList() throws Exception {
        setPrivateField("mDeviceMirrorManager", mDeviceMirrorManager);
        List<FavoriteListItem> favoriteListItems = new ArrayList<>();
        FavoriteListItem favoriteItem = mock(FavoriteListItem.class);
        favoriteListItems.add(favoriteItem);
        when(mDeviceMirrorManager.getCpFavoriteList()).thenReturn(favoriteListItems);
        PackageManager value = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(value);
        mDeviceMirroringServiceManager.getCpFavoriteList();
    }

    /**
     * @brief Test for getCpFavoriteList with favoriteItem null.
     */
    @Test
    public void test_getCpFavoriteList_withFavoriteItemnull() throws Exception {
        setPrivateField("mDeviceMirrorManager", mDeviceMirrorManager);
        List<FavoriteListItem> favoriteListItems = new ArrayList<>();
        FavoriteListItem favoriteItem = null;
        favoriteListItems.add(favoriteItem);
        when(mDeviceMirrorManager.getCpFavoriteList()).thenReturn(favoriteListItems);
        PackageManager value = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(value);
        mDeviceMirroringServiceManager.getCpFavoriteList();
    }

    /**
     * @brief Test for getCpFavoriteList with favoriteListItems null.
     */
    @Test
    public void test_getCpFavoriteList_withFavoriteListItemsnull() throws Exception {
        setPrivateField("mDeviceMirrorManager", mDeviceMirrorManager);
        when(mDeviceMirrorManager.getCpFavoriteList()).thenReturn(null);
        PackageManager value = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(value);
        mDeviceMirroringServiceManager.getCpFavoriteList();
    }

    /**
     * @brief Test for getCpRecentList
     */
    @Test
    public void test_getCpRecentList() throws Exception {
        setPrivateField("mDeviceMirrorManager", mDeviceMirrorManager);
        List<RecentListItem> recentListItems = new ArrayList<>();
        RecentListItem recentListItem = mock(RecentListItem.class);
        recentListItems.add(recentListItem);
        when(mDeviceMirrorManager.getCpRecentList()).thenReturn(recentListItems);
        PackageManager value = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(value);
        mDeviceMirroringServiceManager.getCpRecentList();
    }

    /**
     * @brief Test for getCpRecentList with recentListItem null.
     */
    @Test
    public void test_getCpRecentList_withRecentListItemnull() throws Exception {
        setPrivateField("mDeviceMirrorManager", mDeviceMirrorManager);
        List<RecentListItem> recentListItems = new ArrayList<>();
        RecentListItem recentListItem = null;
        recentListItems.add(recentListItem);
        PackageManager value = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(value);
        when(mDeviceMirrorManager.getCpRecentList()).thenReturn(recentListItems);
        mDeviceMirroringServiceManager.getCpRecentList();
    }

    /**
     * @brief Test for getCpRecentList with recentListItems null.
     */
    @Test
    public void test_getCpRecentList_withrecentListItemsnull() throws Exception {
        setPrivateField("mDeviceMirrorManager", mDeviceMirrorManager);
        when(mDeviceMirrorManager.getCpRecentList()).thenReturn(null);
        PackageManager value = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(value);
        mDeviceMirroringServiceManager.getCpRecentList();
    }

    /**
     * @brief Test for startCpPhoneCallFromWidget
     */
    @Test
    public void test_startCpPhoneCallFromWidget() throws Exception {
        int type = 1;
        int row = 2;
        Field field = mDeviceMirroringServiceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        field.setAccessible(true);
        field.set(mDeviceMirroringServiceManager, mDeviceMirrorManager);
        mDeviceMirroringServiceManager.startCpPhoneCallFromWidget(type,row);
    }
}
