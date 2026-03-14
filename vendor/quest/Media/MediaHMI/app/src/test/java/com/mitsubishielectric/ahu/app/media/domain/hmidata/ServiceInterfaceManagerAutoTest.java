/**
 * @file       ServiceInterfaceManagerAutoTest.java
 * @brief      This file contains test implementation of ServiceInterfaceManager class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioEventListener;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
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
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class, LogUtility.class})
/**
 * @brief Test for ServiceInterfaceManager class
 */

public class ServiceInterfaceManagerAutoTest extends MediaBaseTest {
    /**
    * Variable to store mock object of ServiceInterfaceManager
    */
    @Mock
    ServiceInterfaceManager sServiceInterfaceManager;
    /**
    * Variable to store mock object of Object
    */
    @Mock
    Object MUTEX;
    /**
    * Variable to store mock object of IMediaServiceCallback
    */
    @Mock
    IMediaServiceCallback mMediaServiceCallback;
    /**
    * Variable to store mock object of IMediaSettingsListener
    */
    @Mock
    IMediaSettingsListener mMediaSettingsListener;
    /**
    * Variable to store mock object of IMediaListener
    */
    @Mock
    IMediaListener mMediaListener;
    /**
    * Variable to store mock object of IRadioServiceCallback
    */
    @Mock
    IRadioServiceCallback mRadioServiceCallback;
    /**
    * Variable to store mock object of IRadioServiceInterface
    */
    @Mock
    IRadioServiceInterface mRadioServiceInterface;
    /**
    * Variable to store mock object of MediaHmiServiceInterface
    */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
    * Variable to store mock object of MediaHmiSettingsServiceInterface
    */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;
    /**
    * Variable to store mock object of RadioHmiServiceInterface
    */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
    * Variable to store mock object of ServiceEventManager
    */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
    * Variable to store mock object of ServiceEventListener
    */
    @Mock
    ServiceEventListener mServiceEventListener;
    /**
    * Variable to store mock object of RadioEventListener
    */
    @Mock
    RadioEventListener mRadioEventListener;
    /**
    * Variable to store mock object of SettingsServiceEventListener
    */
    @Mock
    SettingsServiceEventListener mSettingsEventListener;
    /**
    * Variable to store mock object of ServiceEventHandler
    */
    @Mock
    ServiceEventHandler mServiceEventHandler;
    /**
    * Variable to store mock object of MediaHmiData
    */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
    * Variable to store mock object of RadioHmiData
    */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
    * Variable to store mock object of IExternalInputKeyCallback
    */
    @Mock
    IExternalInputKeyCallback mIExternalInputKeyCallback;
    /**
    * Variable to store mock object of ServiceExternalKeyListener
    */
    @Mock
    ServiceExternalKeyListener mServiceExternalKeyListener;
    /**
    * Variable to store mock object of ServiceConnection
    */
    @Mock
    ServiceConnection mMediaSyncConnection;
    /**
    * Variable to store mock object of ServiceConnection
    */
    @Mock
    ServiceConnection mRadioSyncConnection;
    /**
    * Variable to store mock object of ServiceConnection
    */
    @Mock
    ServiceConnection mSiriusxmSyncConnection;
    /**
    * Variable to store mock object of ServiceInterfaceManager
    */
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
    * Variable to store mock object of Context
    */
    @Mock
    Context mContext;
    /**
     * Mock variable to store the object of ComponentName
     **/
    @Mock
    private ComponentName mComponentName;
    /**
     * Mock variable to store the object of IBinder
     **/
    @Mock
    private IBinder mIBinder;
    private LogUtility logUtility;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        super.setUp();
        MockitoAnnotations.initMocks(this);
//        mServiceInterfaceManager = getServiceInterfaceManager();
        mServiceInterfaceManager = ServiceInterfaceManager.getInstance();
    }

    @Test
    public void testGetInstance() throws Exception {
        ServiceInterfaceManager result = ServiceInterfaceManager.getInstance();
        Assert.assertEquals(mServiceInterfaceManager, result);
    }

    @Test
    public void testServiceConnection() {
        /*try {
            ServiceInterfaceManager serviceManager = new ServiceInterfaceManager();
            Field privateFiled = serviceManager.getClass().getDeclaredField("mMediaSyncConnection");
            privateFiled.setAccessible(true);

            try {
                Object fieldValue = privateFiled.get(serviceManager);

                Class[] cArg = new Class[2];
                cArg[0] = ComponentName.class;
                cArg[1] = IBinder.class;

                Method myMethod =fieldValue.getClass().getDeclaredMethod("onServiceConnected", cArg);
                myMethod.invoke(fieldValue, mComponentName, mIBinder);

                Class[] cArg1 = new Class[1];
                cArg1[0] = ComponentName.class;

                Method myMethod1 = fieldValue.getClass().getDeclaredMethod("onServiceDisconnected", cArg1);
                myMethod1.invoke(fieldValue, mComponentName);

            } catch (Exception e) {
                e.printStackTrace();
            }

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }*/
    }




}