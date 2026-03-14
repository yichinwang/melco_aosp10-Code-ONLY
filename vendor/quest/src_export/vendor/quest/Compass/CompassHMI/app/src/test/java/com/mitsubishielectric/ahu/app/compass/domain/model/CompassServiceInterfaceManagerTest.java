/**
 * @file       CompassServiceInterfaceManager.java
 * @brief      This file contains test implementation of CompassServiceInterfaceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.compassserviceinterface.CompassDetailsItem;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceCallback;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for CompassServiceInterfaceManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({CompassServiceInterfaceManager.class,
        ComponentName.class,
        CompassModel.class,
        ICompassServiceCallback.class,
        Intent.class, ICompassServiceListener.class})
public class CompassServiceInterfaceManagerTest {

    /**
     * Variable to hold day.
     */
    private static final String DAY = "Friday, 19";


    /**
     * Variable to hold date.
     */
    private static final String DATE = "October, 2019";

    /**
     * Variable to hold direction.
     */
    private static final String DIRECTION = "NW";

    /**
     * Variable to hold degree.
     */
    private static final int DEGREE = 46;

    /**
     * Variable to hold latitude.
     */
    private static final double LATITUDE = 29.5;

    /**
     * Variable to hold longitude.
     */
    private static final double LONGITUDE = -39.8;

    /**
     * Variable to store object of CompassServiceInterfaceManager
     */
    CompassServiceInterfaceManager mCompassServiceInterfaceManager;

    /**
     * Variable to store mock object of CompassModel
     */
    @Mock
    CompassModel mCompassModel;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of IBinder
     */
    @Mock
    IBinder mIBinder;

    /**
     * Variable to hold Componenetnamet object
     */
    @Mock
    ComponentName mComponentName;

    /**
     * Variable to hold LogUtility object
     */
    @Mock
    private static LogUtility sLogUtility;

    /**
     * Variable to hold ICompassServiceCallback object
     */
    @Mock
    private ICompassServiceCallback mCompassServiceCallback;

    /**
     * Variable to hold CompassDetailsItem object
     */
    @Mock
    private CompassDetailsItem mCompassDetailsItem;

    @Mock
    IBinder mBinder;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {

        MockitoAnnotations.initMocks(this);

    }

    /**
     * Method to test bind service.
     */
    @Test
    public void test_bindService() {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        mCompassServiceInterfaceManager = new CompassServiceInterfaceManager();
        PowerMockito.mockStatic(TraceLog.class);
        PowerMockito.suppress(MemberMatcher.method(Intent.class, "putExtra", java.lang.String.class, int.class));
        mCompassServiceInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Method to test unbindService()
     */
    @Test
    public void test_unbindService() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        mCompassServiceInterfaceManager = new CompassServiceInterfaceManager();
        try {
            Field field1 = mCompassServiceInterfaceManager.getClass().getDeclaredField("mCompassServiceCallback");
            field1.setAccessible(true);
            field1.set(mCompassServiceInterfaceManager, mCompassServiceCallback);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        ICompassServiceListener iCompassServiceListener = mock(ICompassServiceListener.class);
        doThrow(RemoteException.class).when(mCompassServiceCallback).unsubscribe(iCompassServiceListener);
        mCompassServiceInterfaceManager.unbindService(mContext);
    }

    /**
     * Method to test add Main Model Notify Listener.
     */
    @Test
    public void test_addMainModelNotifyListener() {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        mCompassServiceInterfaceManager = new CompassServiceInterfaceManager();
        try {
            mCompassServiceInterfaceManager.addMainModelNotifyListener(mCompassModel);
            Field field = CompassServiceInterfaceManager.class
                    .getDeclaredField("mCompassModel");
            field.setAccessible(true);
            Object value = field.get(mCompassServiceInterfaceManager);
            Assert.assertEquals(mCompassModel, (CompassModel) value);
        } catch (NoSuchFieldException exception) {
            exception.printStackTrace();
        } catch (IllegalAccessException exception){
            exception.printStackTrace();
        }
    }

    /**
     * Method to verify getInstance
     */
    @Test
    public void test_getInstance() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        CompassServiceInterfaceManager compassServiceInterfaceManager = CompassServiceInterfaceManager.getInstance();
        Assert.assertNotNull(compassServiceInterfaceManager);

    }

    /**
     * Method to verify getCompassDetail
     */
    @Test
    public void test_getCompassDetail() {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        mCompassServiceInterfaceManager = new CompassServiceInterfaceManager();
        CompassDetailsItem actualItem = mCompassServiceInterfaceManager.getCompassDetails();
        Assert.assertEquals(null, actualItem);
    }

    /**
     * Method to verify onServiceConnected
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        mCompassServiceInterfaceManager = new CompassServiceInterfaceManager();
        when(mCompassServiceCallback.getCompassDetails()).thenReturn(mCompassDetailsItem);

        ICompassServiceListener iCompassServiceListener = mock(ICompassServiceListener.class);
        doThrow(RemoteException.class).when(mCompassServiceCallback).subscribe(iCompassServiceListener);

        mCompassServiceInterfaceManager.onServiceConnected(mComponentName, mBinder);
    }

    /**
     * Method to verify onServiceDisconnected
     */
    @Test
    public void test_onServiceDisconnect() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        mCompassServiceInterfaceManager = new CompassServiceInterfaceManager();

        Field field1 = mCompassServiceInterfaceManager.getClass().getDeclaredField("mCompassServiceCallback");
        field1.setAccessible(true);
        field1.set(mCompassServiceInterfaceManager, mCompassServiceCallback);

        ICompassServiceListener iCompassServiceListener = mock(ICompassServiceListener.class);
        doThrow(RemoteException.class).when(mCompassServiceCallback).unsubscribe(iCompassServiceListener);
        mCompassServiceInterfaceManager.onServiceDisconnected(mComponentName);
    }

    /**
     * Method to test updateDirectionChange.
     */
    @Test
    public void test_notifyStatus() {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        mCompassServiceInterfaceManager = new CompassServiceInterfaceManager();
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "entryLog"));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "exitLog"));
        try {
            Field field = mCompassServiceInterfaceManager.getClass().getDeclaredField("mCompassModel");
            field.setAccessible(true);
            field.set(mCompassServiceInterfaceManager, mCompassModel);
            Field field1 = mCompassServiceInterfaceManager.getClass().getDeclaredField("sLogUtility");
            field1.setAccessible(true);
            field1.set(mCompassServiceInterfaceManager, sLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        mCompassServiceInterfaceManager.notifyStatus(DIRECTION, DEGREE, LATITUDE, LONGITUDE,true);
        verify(mCompassModel, times(1)).notifyStatus(DIRECTION, DEGREE, LATITUDE, LONGITUDE);
    }

    /**
     * Method to test notifyDate.
     */
    @Test
    public void test_notifyDate() {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        mCompassServiceInterfaceManager = new CompassServiceInterfaceManager();
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "entryLog"));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "exitLog"));

        try {
            Field field = mCompassServiceInterfaceManager.getClass().getDeclaredField("mCompassModel");
            field.setAccessible(true);
            field.set(mCompassServiceInterfaceManager, mCompassModel);
            Field field1 = mCompassServiceInterfaceManager.getClass().getDeclaredField("sLogUtility");
            field1.setAccessible(true);
            field1.set(mCompassServiceInterfaceManager, sLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mCompassServiceInterfaceManager.notifyDate(DAY, DATE);
        verify(mCompassModel, times(1)).updateDate(DAY, DATE);

    }
}