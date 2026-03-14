/**
 * @file        MediaPhoneServiceManagerTest.java
 * @brief       This file contains the Junit test cases for MediaPhoneServiceManagerTest class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa.AlexaAdapterListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod.IpodManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod.MediaIpodListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceCallBacks;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceCallBacks;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Implementation for MediaPhoneServiceManagerTest class.
 *          All the test cases for methods in the MediaPhoneServiceManagerTest is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IPhoneService.Stub.class, LogUtility.class})
public class MediaPhoneServiceManagerTest {

    /**
     * Variable to store mock object of MediaPhoneServiceManager.
     */
    @Mock
    private MediaPhoneServiceManager sInstance;

    /**
     * Variable to store mock object of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store mock object of IPhoneService.
     */
    @Mock
    private IPhoneService mPhoneServiceInterface;

    /**
     * Variable to store mock object of ServiceConnection.
     */
    @Mock
    private ServiceConnection mPhoneServiceConnection;

    /**
     * Variable to store mock object of HashMap.
     */
    @Mock
    private HashMap<String, String> mSiriSessionStatusMap;

    /**
     * Variable to store mock object of NotifySiriStatusListener.
     */
    @Mock
    private MediaPhoneServiceManager.NotifySiriStatusListener mINotifyMediaCallBack;

    /**
     * Variable to store mock object of Handler.
     */
    @Mock
    private Handler mSiriSessionHandler;

    /**
     * Variable to store mock object of NotifyMediaListener.
     */
    @Mock
    private NotifyMediaListener mMediaListener;

    /**
     * Variable to store mock object of MediaPhoneServiceManager.
     */
    private MediaPhoneServiceManager mMediaPhoneServiceManager;

    /**
     * Variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IPhoneService.Stub.class);
        mMediaPhoneServiceManager = MediaPhoneServiceManager.getInstance();
        Whitebox.setInternalState(mMediaPhoneServiceManager, "mPhoneServiceInterface", mPhoneServiceInterface);
        Whitebox.setInternalState(mMediaPhoneServiceManager, "mINotifyMediaCallBack", mINotifyMediaCallBack);
    }

    /**
     * @brief Test methotestGetInstanced to test  Method.
     */
    @Test
    public void testGetInstance() throws Exception {
        MediaPhoneServiceManager result = MediaPhoneServiceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief TestestInitt method to test  Method.
     */
    @Test
    public void testInit() throws Exception {
        mMediaPhoneServiceManager.init(mContext);
        Whitebox.setInternalState(mMediaPhoneServiceManager, "mPhoneServiceInterface", (Object) null);
        mMediaPhoneServiceManager.init(mContext);
    }

    /**
     * @brief Test method to tetestUnBindPhoneServicest  Method.
     */
    @Test
    public void testUnBindPhoneService() throws Exception {
        mMediaPhoneServiceManager.unBindPhoneService();
    }

    /**
     * @brief Test method to test onNotifySiriStatus Method.
     */
    @Test
    public void test_onNotifySiriStatus() throws Exception {
        mINotifyMediaCallBack.onNotifySiriStatus(PhoneConstants.SIRI_STARTED, "123");
    }

    /**
     * @brief Test method to test testIsSiriActivatedForDevice Method.
     */
    @Test
    public void testIsSiriActivatedForDevice() throws Exception {
        mMediaPhoneServiceManager.isSiriActivatedForDevice(4, "");
        mMediaPhoneServiceManager.isSiriActivatedForDevice(2, "");
        mMediaPhoneServiceManager.isSiriActivatedForDevice(1, "");
        mMediaPhoneServiceManager.isSiriActivatedForDevice(3, "");
    }

    /**
     * @brief Test method to test testIsSiriActivatedForDevice2 Method.
     */
    @Test
    public void testIsSiriActivatedForDevice2() throws Exception {
        mMediaPhoneServiceManager.isSiriActivatedForDevice(1);
    }

    /**
     * @brief Method to test OnServiceConnected method
     */
    @Test
    public void testOnServiceConnected() throws Exception {
        Field mPhoneServiceConnection = mMediaPhoneServiceManager.getClass().getDeclaredField("mPhoneServiceConnection");
        mPhoneServiceConnection.setAccessible(true);
        Object obj = mPhoneServiceConnection.get(mMediaPhoneServiceManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder = Mockito.mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        IPhoneService mPhoneServiceInterface = Mockito.mock(IPhoneService.class);
        when(IPhoneService.Stub.asInterface(iBinder)).thenReturn(mPhoneServiceInterface);
        try {
            onServiceConnected.invoke(obj, null, iBinder);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to test OnServiceDisconnected method
     */
    @Test
    public void testOnServiceDisconnected() throws Exception {
        Field mPhoneServiceConnection = mMediaPhoneServiceManager.getClass().getDeclaredField("mPhoneServiceConnection");
        mPhoneServiceConnection.setAccessible(true);
        Object obj = mPhoneServiceConnection.get(mMediaPhoneServiceManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        onServiceConnected.setAccessible(true);
        setPrivateField("mPhoneServiceInterface", mPhoneServiceInterface);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }


    /**
     * @brief Private Method used to initialize the data members in DatabaseManager class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mMediaPhoneServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMediaPhoneServiceManager, value);
    }

}