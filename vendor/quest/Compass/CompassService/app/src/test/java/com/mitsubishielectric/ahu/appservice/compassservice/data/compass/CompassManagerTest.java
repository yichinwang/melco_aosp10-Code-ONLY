/**
 * @file       CompassManagerTest.java
 * @brief      This file contains the Junit test cases for CompassManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddare
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.compass;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.location.Location;
import android.location.LocationManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.LocaleList;
import android.os.Message;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.compassservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.DirectionBitMaps;
import com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom.CompassCpuComManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.power.IVehiclePwrBinderReceiver;
import com.mitsubishielectric.ahu.appservice.compassservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/** 
 * @brief Class contains the JUnit test cases for CompassManager class.
 * All the test cases for methods in the CompassManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({CompassManager.class, CpuComManager.class,
        DateFormat.class,
        IVehiclePowerServiceListener.Stub.class,
        StatusBarSupport.class, Context.class,
        LogUtility.class, Handler.class, Message.class,
        ServiceConnection.class, LocationTracker.class, Location.class,
        LocationManager.class, VehicleCfgManager.class,
        IVehiclePwrBinderReceiver.class, VCByte.class,
        VCString.class, IVehiclePowerServiceListener.Stub.class,
        IpcManager.class, MenuBarSupport.class})
public class CompassManagerTest {

    /**
     * Default value of compass direction
     */
    private String mIpcDirection = CompassServiceConstants.DEFAULT_DIR_VAL;

    /**
     * variable for VehicleCfgManager
     */
    @Mock
    VehicleCfgManager mVehicleCfgManager;

    /**
     * Variable to store mocked object of CompassManager.
     */
    @InjectMocks
    private CompassManager mCompassManager;

    /**
     * Variable to store mocked object compassServiceIntent.
     */
    @Mock
    Intent mCompassServiceIntent;

    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store mocked object of ServiceConnection.
     */
    @Mock
    private ServiceConnection mServiceConnection;

    /**
     * Variable to store object of DateFormat
     */
    DateFormat mSimpleDateFormat;

    @Mock
    ICompassServiceListener mCompassServiceListener;

    /**
     * Variable to store mocked object of ICompassServiceListener.
     */
    @Mock
    private RemoteCallbackList<ICompassServiceListener> mCallbacks;

    /**
     * Variable to store mocked object of LocationTracker.
     */
    @Mock
    private LocationTracker mLocationTracker;

    @Mock
    private Location mLocation;

    /**
     * Variable to store mocked object of BitmapDirection.
     */
    @Mock
    private DirectionBitMaps mDirectionBitmap;

    /**
     * Variable to store mocked object of VehiclePwrManager.
     */
    @Mock
    private VehiclePwrManager mVehiclePwrManager;

    /**
     * Variable to store mocked object of IVehiclePwrBinderReceiver.
     */
    @Mock
    private IVehiclePwrBinderReceiver mVehicelPwrBinderReceiver;

    /**
     * Variable to store mocked object of IVehiclePowerServiceListener.
     */
    @Mock
    private IVehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Variable to store mocked object of Handler.
     */
    @Mock
    private Handler mHandler;

    @Mock
    private Message mMessage;

    @Mock
    private Bitmap mBitmap;

    @Mock
    private Bitmap mBitmapNavIcon;
    @Mock
    IBinder mBinder;

    @Mock
    ComponentName mComponentName;

    @Mock
    private LogUtility mLogUtility;


    @Mock
    private LocationManager mLocationManager;

    @Mock
    private FeatureSetServiceManager mFeatureSetServiceManager;
    @Mock
    VehiclePowerServiceManager mVehiclePowerServiceManager;


    @Mock
    Resources mResources;

    Object mVehiclePowerServiceListenerObject;
    Object mHandlerObject;

    Object mServiceConnectionObject;

    @Mock
    CpuComManager mCpuComManager;

    /**
     * Method to be calmVehiclePowerServiceListenerObjectled before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(VehicleCfgManager.class);
        mVehicleCfgManager = mock(VehicleCfgManager.class);
        mCompassManager = CompassManager.getInstance();

        PowerMockito.mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation -> mCpuComManager);
        PowerMockito.whenNew(VehiclePowerServiceManager.class).withNoArguments().thenReturn(mVehiclePowerServiceManager);

        mVehiclePowerServiceListenerObject = setField("mVehiclePowerServiceListener");
        mHandlerObject = setField("mHandler");
        mServiceConnectionObject = setField("mServiceConnection");


        when(mContext.getResources()).thenReturn(mResources);

        when(VehicleCfgManager.getInstance()).thenAnswer((Answer<VehicleCfgManager>) invocation -> mVehicleCfgManager);

        Whitebox.setInternalState(mCompassManager, "mLogUtility", mLogUtility);
        Whitebox.setInternalState(mCompassManager, "mCallbacks", mCallbacks);
        Whitebox.setInternalState(mCompassManager, "mHandler", mHandler);
        Whitebox.setInternalState(mCompassManager, "mContext", mContext);
        Whitebox.setInternalState(mCompassManager, "mDirectionBitMaps", mDirectionBitmap);
        Whitebox.setInternalState(mCompassManager, "mServiceConnection", mServiceConnection);
        Whitebox.setInternalState(mCompassManager, "mVehiclePwrManager", mVehiclePwrManager);


    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField(String field) throws Exception {
        Field privateField = mCompassManager.getClass().getDeclaredField(field);
        privateField.setAccessible(true);
        return privateField.get(mCompassManager);
    }


    /**
     * Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(mCompassManager);
    }

    /**
     * Method to test subscribe() method.
     */
    @Test
    public void test_subscribe() {
        try {
            Field field = mCompassManager.getClass().getDeclaredField("mCallbacks");
            field.setAccessible(true);
            field.set(mCompassManager, mCallbacks);
            Field field1 = mCompassManager.getClass().getDeclaredField("mHandler");
            field1.setAccessible(true);
            field1.set(mCompassManager, mHandler);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        when(mHandler.obtainMessage()).thenReturn(mMessage);
        mCompassManager.subscribe(mCompassServiceListener);
        verify(mCallbacks, times(1)).register(mCompassServiceListener);
    }

    @Test
    public void test_getCompassDetails() {

        mCompassManager.getCompassDetails();

    }

    /**
     * Method to test subscribe() method.
     */
    @Test
    public void test_subscribe_null() throws Exception {
        mCompassServiceListener = null;
        mCompassManager.subscribe(mCompassServiceListener);
        verify(mCallbacks, times(0)).register(mCompassServiceListener);
    }

    @Test
    public void test_onServiceConnected() throws Exception {
        Whitebox.invokeMethod(mServiceConnectionObject, "onServiceConnected", mComponentName, mBinder);
    }

    @Test
    public void test_onServiceDisconnected() throws Exception {
        Whitebox.invokeMethod(mServiceConnectionObject, "onServiceDisconnected", mComponentName);
    }

    @Test
    public void test_postDelay() {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));
        mCompassManager.postDelayOnResetDirection();
    }

    @Test
    public void test_updateMenuBar()  {
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));

        mCompassManager.updateMenuBarIcon("xyz");
    }

    @Test
    public void test_onAppStart() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "onAppStart");
    }

    @Test
    public void test_onAppRestart() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "onAppRestart");
    }

    @Test
    public void test_onAppStop() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "onAppStop");
    }
    @Test
    public void test_onAppResume() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "onAppResume");
    }

    /**
     * Method to test unsubscribe() method.
     */
    @Test
    public void test_unsubscribe() {
        mCompassManager.unsubscribe(mCompassServiceListener);
        verify(mCallbacks, times(1)).unregister(mCompassServiceListener);
    }

    /**
     * Method to test unsubscribe() method.
     */
    @Test
    public void test_unsubscribe_null() {
        mCompassServiceListener = null;
        mCompassManager.unsubscribe(mCompassServiceListener);
        verify(mCallbacks, times(0)).unregister(mCompassServiceListener);
    }

    /**
     * Method to test notifyStatus() method.
     */
    @Test
    public void test_notifyStatus() throws Exception {
        when(mCallbacks.beginBroadcast()).thenReturn(1);
        when(mCallbacks.getBroadcastItem(anyInt())).thenReturn(mCompassServiceListener);
        mCompassManager.notifyStatus("direction", 0, 0d, 0d, true);
        verify(mCallbacks, times(1)).finishBroadcast();
    }

    /**
     * Method to test notifyStatus() method.
     */
    @Test
    public void test_notifyStatus_invalid_index() throws Exception {
        when(mCallbacks.beginBroadcast()).thenReturn(-1);
        mCompassManager.notifyStatus("direction", 0, 0d, 0d, true);

    }

    /**
     * Method to test bindIpcService() method.
     */
    @Test
    public void test_bindIpcService() throws Exception {
        when(mContext.bindService(mCompassServiceIntent, mServiceConnection, Context.BIND_AUTO_CREATE)).thenReturn(true);
        mCompassManager.bindIpcService();
        boolean state = mContext.bindService(mCompassServiceIntent, mServiceConnection, Context.BIND_AUTO_CREATE);
        Assert.assertEquals(true, state);

    }

    /**
     * Method to test bindIpcService() method.
     */
    @Test
    public void test_bindIpcServiceFailCase() throws Exception {
        when(mContext.bindService(mCompassServiceIntent, mServiceConnection, Context.BIND_AUTO_CREATE)).thenReturn(false);
        mCompassManager.bindIpcService();
        boolean state = mContext.bindService(mCompassServiceIntent, mServiceConnection, Context.BIND_AUTO_CREATE);
        Assert.assertEquals(false, state);

    }


    /**
     * Method to test unBindIpcService() method.
     */
    @Test
    public void test_unBindIpcService() throws Exception {
        mCompassManager.unBindIpcService();
        verify(mContext, times(1)).unbindService(mServiceConnection);
    }

    /**
     * Method to test notifyDate() method.
     */
    @Test
    public void test_notifyDate() throws Exception {
        when(mCallbacks.beginBroadcast()).thenReturn(1);
        when(mCallbacks.getBroadcastItem(anyInt())).thenReturn(mCompassServiceListener);
        mCompassManager.notifyDate("day", "date");
        verify(mCallbacks, times(1)).finishBroadcast();
    }

    /**
     * Method to test notifyDate() method.
     */
    @Test
    public void test_notifyDate_invalid_broadcast_count() {
        when(mCallbacks.beginBroadcast()).thenReturn(-1);
        mCompassManager.notifyDate("day", "date");
    }

    /**
     * Method to test getDate() method.
     */
    @Test
    public void test_getDate() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        PowerMockito.mockStatic(DateFormat.class);
        mSimpleDateFormat = PowerMockito.mock(DateFormat.class);
        String previousDate = "today";
        DateFormat dateFormat = new SimpleDateFormat(CompassServiceConstants.DAY_NAME_FORMAT);
        DateFormat yearFormat = new SimpleDateFormat(CompassServiceConstants.YEAR_NAME_FORMAT);
        Field field = mCompassManager.getClass().getDeclaredField("mLocaionTracker");
        field.setAccessible(true);
        field.set(mCompassManager, mLocationTracker);
        Field field1 = mCompassManager.getClass().getDeclaredField("mSimpleDateFormat");
        field1.setAccessible(true);
        field1.set(mCompassManager, mSimpleDateFormat);
        Field field2 = mCompassManager.getClass().getDeclaredField("mLogUtility");
        field2.setAccessible(true);
        field2.set(mCompassManager, mLogUtility);
        Field field3 = mCompassManager.getClass().getDeclaredField("mCallbacks");
        field3.setAccessible(true);
        field3.set(mCompassManager, mCallbacks);
        Field field4 = mCompassManager.getClass().getDeclaredField("mPreviousDate");
        field4.setAccessible(true);
        field4.set(mCompassManager, previousDate);
        Field dtFormat = mCompassManager.getClass().getDeclaredField("mDateFormat");
        dtFormat.setAccessible(true);
        dtFormat.set(mCompassManager, dateFormat);
        Field yrFormat = mCompassManager.getClass().getDeclaredField("mYearFormat");
        yrFormat.setAccessible(true);
        yrFormat.set(mCompassManager, yearFormat);

        Calendar calendar = mock(Calendar.class);
        Date date = mock(Date.class);
        when(calendar.getTime()).thenReturn(date);
        when(mSimpleDateFormat.format(date)).thenReturn(previousDate);
        PowerMockito.mockStatic(SimpleDateFormat.class);
        SimpleDateFormat simpleDateFormat = mock(SimpleDateFormat.class);
        whenNew(SimpleDateFormat.class).withAnyArguments().thenReturn(simpleDateFormat);
        mCompassManager.getDate();
    }

    /**
     * Method to test setContext() method.
     */
    @Test
    public void test_setContext() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        Field field = mCompassManager.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mCompassManager, mContext);
        Locale locale = mock(Locale.class);
        Resources resources = mock(Resources.class);
        Configuration config = mock(Configuration.class);
        LocaleList list = mock(LocaleList.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getConfiguration()).thenReturn(config);
        when(config.getLocales()).thenReturn(list);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(MenuBarSupport.class));
        when(mContext.getResources().getConfiguration().getLocales().get(anyInt())).thenReturn(locale);
        when(mContext.getSystemService(anyString())).thenReturn(mLocationManager);
        PowerMockito.when(mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)).thenReturn(true);
        mCompassManager.setContext(mContext);
    }

    /**
     * Method to test getLocation() method.
     */
    @Test
    public void test_getLocationWithNullLocationTracker() throws Exception {

        Field field3 = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field3.setAccessible(true);
        field3.set(mCompassManager, mFeatureSetServiceManager);
        VCString mVehicleModel = mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModel.setAccessible(true);
        vehicleModel.set(mCompassManager, mVehicleModel);
        mCompassManager.getLocation();
    }

    /**
     * Method to test getLocation() method.
     */
    @Test
    public void test_getLocation() throws Exception {

        VCString mVehicleModel = mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModel.setAccessible(true);
        vehicleModel.set(mCompassManager, mVehicleModel);
        Field tracker = mCompassManager.getClass().getDeclaredField("mLocaionTracker");
        tracker.setAccessible(true);
        tracker.set(mCompassManager, mLocationTracker);
        Field field3 = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field3.setAccessible(true);
        field3.set(mCompassManager, mFeatureSetServiceManager);
        mCompassManager.getLocation();
        verify(mLocationTracker, times(1)).getLocationEnable();
        verify(mLocationTracker, times(1)).getExtra();

    }

    /**
     * Method to test onVehicleConfigServiceBinderReceived() method.
     */
    @Test
    public void test_onVehicleConfigServiceBinderReceived() throws Exception {
        mCompassManager.onVehicleConfigServiceBinderReceived();
    }

    /**
     * Method to test getDirection() method.
     */
    @Test
    public void test_getDirectionForN() throws Exception {

        String result = mCompassManager.getDirection(1D);
        Assert.assertEquals("N", result);
    }

    /**
     * Method to test getDirection() method.
     */
    @Test
    public void test_getDirectionForNE() throws Exception {

        String result = mCompassManager.getDirection(22.6);
        Assert.assertEquals("NE", result);
    }

    /**
     * Method to test getDirection() method.
     */
    @Test
    public void test_getDirectionForE() throws Exception {

        String result = mCompassManager.getDirection(67.6);
        Assert.assertEquals("E", result);
    }

    /**
     * Method to test getDirection() method.
     */
    @Test
    public void test_getDirectionForSE() throws Exception {

        String result = mCompassManager.getDirection(112.6);
        Assert.assertEquals("SE", result);
    }

    /**
     * Method to test getDirectionSouth() method.
     */
    @Test
    public void test_getDirectionSouth() throws Exception {

        String result = mCompassManager.getDirectionSouth(180D);
        Assert.assertEquals("S", result);
    }

    /**
     * Method to test getDirectionSouth() method.
     */
    @Test
    public void test_getDirectionSW() throws Exception {

        String result = mCompassManager.getDirectionSouth(202.6);
        Assert.assertEquals("SW", result);
    }

    /**
     * Method to test getDirectionSouth() method.
     */
    @Test
    public void test_getDirectionW() throws Exception {

        String result = mCompassManager.getDirectionSouth(247.6);
        Assert.assertEquals("W", result);
    }

    /**
     * Method to test getDirectionSouth() method.
     */
    @Test
    public void test_getDirectionNW() throws Exception {

        String result = mCompassManager.getDirectionSouth(292.6);
        Assert.assertEquals("NW", result);
    }

    /**
     * Method to test getDirectionSouth() method.
     */
    @Test
    public void test_getDirectionSna() throws Exception {

        String result = mCompassManager.getDirectionSouth(-1.00);
        Assert.assertEquals("SNA", result);
    }

    /**
     * Method to test getDirectionSouth() method for invalid degree.
     */
    @Test
    public void test_getDirectionInvalidDegree() throws Exception {

        String result = mCompassManager.getDirectionSouth(-3.00);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test onVehiclePwrManagerBinderReceived() method.
     */
    @Test
    public void test_onVehiclePwrManagerBinderReceived() throws Exception {
        mCompassManager.onVehiclePwrManagerBinderReceived();
    }

    /**
     * Method to test registerVehiclePwrManagerBinderReceiver() method.
     */
    @Test
    public void test_registerVehiclePwrManagerBinderReceiver() throws Exception {
        mCompassManager.registerVehiclePwrManagerBinderReceiver();
    }

    /**
     * Method to test subscribePowerListener() method.
     */
    @Test
    public void test_subscribePowerListener() {
        mCompassManager.subscribePowerListener();
    }


    /**
     * Method to test obtainMessageFromHandler() method.
     */
    @Test
    public void test_obtainMessageFromHandler() {
        Message result = mCompassManager.obtainMessageFromHandler();
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test sendMessageToHandler() method.
     */
    @Test
    public void test_sendMessageToHandler() throws Exception {

        Message message = new Message();
        mCompassManager.sendMessageToHandler(message);
        verify(mHandler, times(1)).sendMessage(message);
    }

    /**
     * Method to test unRegisterLocationListener() method.
     */
    @Test
    public void test_unRegisterLocationListener() throws Exception {

        try {
            Field field = mCompassManager.getClass().getDeclaredField("mLocaionTracker");
            field.setAccessible(true);
            field.set(mCompassManager, mLocationTracker);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        mCompassManager.unRegisterLocationListener();
        verify(mLocationTracker, times(1)).unRegisterLocationListener();
    }

    /**
     * Method to test unRegisterLocationListener() method.
     */
    @Test
    public void test_unRegisterLocationListener_null() throws Exception {

        mCompassManager.unRegisterLocationListener();
    }

    /**
     * Method to test setStatusBarIcon() method for wl having proxy value 1.
     */
    @Test
    public void test_setStatusBarIconForWlPresentProxy() throws Exception {

        VCString mVehicleModel = mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        try {
            Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
            vehicleModel.setAccessible(true);
            vehicleModel.set(mCompassManager, mVehicleModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.mockStatic(VehicleCfgManager.class);
        mVehicleCfgManager = mock(VehicleCfgManager.class);
        PowerMockito.suppress(PowerMockito.constructor(VehicleCfgManager.class));
        when(VehicleCfgManager.getInstance()).thenAnswer((Answer<VehicleCfgManager>) invocation -> mVehicleCfgManager);

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        vcByte.value = 1;

        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, vcByte)).thenReturn(1);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        Whitebox.invokeMethod(mCompassManager, "setStatusBarIcon", mContext, mBitmap, mBitmapNavIcon, true);
    }

    /**
     * Method to test setStatusBarIcon() method for wl having proxy value 0.
     */
    @Test
    public void test_setStatusBarIconForWlAbsentProxy() throws Exception {

        VCString mVehicleModel = mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        try {
            Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
            vehicleModel.setAccessible(true);
            vehicleModel.set(mCompassManager, mVehicleModel);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.mockStatic(VehicleCfgManager.class);
        mVehicleCfgManager = mock(VehicleCfgManager.class);
        PowerMockito.suppress(PowerMockito.constructor(VehicleCfgManager.class));
        when(VehicleCfgManager.getInstance()).thenAnswer((Answer<VehicleCfgManager>) invocation -> mVehicleCfgManager);

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        vcByte.value = 0;

        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, vcByte)).thenReturn(1);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        Whitebox.invokeMethod(mCompassManager, "setStatusBarIcon", mContext, mBitmap, mBitmapNavIcon, true);
    }

    /**
     * Method to test setStatusBarIcon() method for DT having proxy value 0.
     */
    @Test
    public void test_setStatusBarIconForDtAbsentProxy() throws Exception {

        VCString mVehicleModel = mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.DT;
        try {
            Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
            vehicleModel.setAccessible(true);
            vehicleModel.set(mCompassManager, mVehicleModel);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Field featureSet = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        featureSet.setAccessible(true);
        featureSet.set(mCompassManager, mFeatureSetServiceManager);
        Whitebox.invokeMethod(mCompassManager, "setStatusBarIcon", mContext, mBitmap, mBitmapNavIcon, true);
    }

    /**
     * Method to test setStatusBarIcon() method for DT having proxy value 1.
     */
    @Test
    public void test_setStatusBarIconForDtPresentProxy() throws Exception {

        VCString mVehicleModel = mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.DT;
        try {
            Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
            vehicleModel.setAccessible(true);
            vehicleModel.set(mCompassManager, mVehicleModel);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Field featureSet = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        featureSet.setAccessible(true);
        featureSet.set(mCompassManager, mFeatureSetServiceManager);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        Whitebox.invokeMethod(mCompassManager, "setStatusBarIcon", mContext, mBitmap, mBitmapNavIcon, true);
    }

    /**
     * Method to test setStatusBarIcon() method for BEV.
     */
    @Test
    public void test_setStatusBarIconForBEV() throws Exception {

        VCString mVehicleModel = mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.BEV;
        try {
            Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
            vehicleModel.setAccessible(true);
            vehicleModel.set(mCompassManager, mVehicleModel);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        Whitebox.invokeMethod(mCompassManager, "setStatusBarIcon", mContext, mBitmap, mBitmapNavIcon, true);
    }

    /**
     * Method to test resetDirections() method.
     */
    @Test
    public void test_resetDirections() {

        VCString mVehicleModel = mock(VCString.class);
        DateFormat dateFormat = new SimpleDateFormat(CompassServiceConstants.DAY_NAME_FORMAT);
        DateFormat yearFormat = new SimpleDateFormat(CompassServiceConstants.YEAR_NAME_FORMAT);
        try {

            Field field2 = mCompassManager.getClass().getDeclaredField("mIpcDirection");
            field2.setAccessible(true);
            field2.set(mCompassManager, mIpcDirection);

            Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
            vehicleModel.setAccessible(true);
            vehicleModel.set(mCompassManager, mVehicleModel);
            Field featureSet = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
            featureSet.setAccessible(true);
            featureSet.set(mCompassManager, mFeatureSetServiceManager);
            Field dtFormat = mCompassManager.getClass().getDeclaredField("mDateFormat");
            dtFormat.setAccessible(true);
            dtFormat.set(mCompassManager, dateFormat);
            Field yrFormat = mCompassManager.getClass().getDeclaredField("mYearFormat");
            yrFormat.setAccessible(true);
            yrFormat.set(mCompassManager, yearFormat);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Locale locale = mock(Locale.class);
        Resources resources = mock(Resources.class);
        Configuration config = mock(Configuration.class);
        LocaleList list = mock(LocaleList.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getConfiguration()).thenReturn(config);
        when(config.getLocales()).thenReturn(list);
        when(mContext.getResources().getConfiguration().getLocales().get(anyInt())).thenReturn(locale);

        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        mCompassManager.resetDirections();
        verify(mDirectionBitmap, Mockito.times(1)).clearAndAddNewDirections();
    }

    /**
     * Method to test getVehicleModelName() method.
     */
    @Test
    public void test_getVehicleModelName() throws Exception {

        VCString mVehicleModel = mock(VCString.class);
        try {
            Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
            field.setAccessible(true);
            field.set(mCompassManager, mVehicleModel);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        when(mVehicleCfgManager.getString("VEHICLE MODEL", mVehicleModel)).thenReturn(1);
        String result = mCompassManager.getVehicleModelName();
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test notifyDirectionDetailsForMx() method.
     */
    @Test
    public void test_notifyDirectionDetailsForWl() throws Exception {

        VCString mVehicleModel = mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        String currentDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
        Boolean isIgnStatus = false;
        Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mCompassManager, mVehicleModel);
        when(mResources.getString(hmi.common.resources.R.string.compass_textview_north)).thenReturn("N");
        RemoteCallbackList<ICompassServiceListener> callbacks = new
                RemoteCallbackList<>();

        Field cDirection = mCompassManager.getClass().getDeclaredField("mCurrentDirection");
        cDirection.setAccessible(true);
        cDirection.set(mCompassManager, currentDirection);
        Field ignStatus = mCompassManager.getClass().getDeclaredField("mIsIgnStatus");
        ignStatus.setAccessible(true);
        ignStatus.set(mCompassManager, isIgnStatus);
        Field directionBitMap = mCompassManager.getClass().getDeclaredField("mDirectionBitMaps");
        directionBitMap.setAccessible(true);
        directionBitMap.set(mCompassManager, mDirectionBitmap);
        Field field3 = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field3.setAccessible(true);
        field3.set(mCompassManager, mFeatureSetServiceManager);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));

        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, vcByte)).thenReturn(1);
        mCompassManager.notifyDirectionDetailsForWl("N", (double)5.00);
    }

    /**
     * Method to test notifyDirectionDetailsForMx() method for invalid case.
     * @throws Exception
     */
    @Test
    public void test_notifyDirectionDetailsForWlInvalidCase() throws NoSuchFieldException, IllegalAccessException {

        when(mResources.getString(hmi.common.resources.R.string.compass_textview_north)).thenReturn("N");
        RemoteCallbackList<ICompassServiceListener> callbacks = new
                RemoteCallbackList<>();
        VCString mVehicleModel = mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.MX;
        Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mCompassManager, mVehicleModel);
        mCompassManager.notifyDirectionDetailsForWl("N", (double) -2.00);
    }

    /**
     * Method to verify getDirectionAsperLocale method
     * @throws Exception
     */
    @Test
    public void test_getDirectionAsPerLocale() throws Exception {
        String[] directions = {CompassServiceConstants.NORTH,
                CompassServiceConstants.NORTH_EAST,
                CompassServiceConstants.NORTH_WEST,
                CompassServiceConstants.SOUTH,
                CompassServiceConstants.SOUTH_EAST,
                CompassServiceConstants.SOUTH_WEST,
                CompassServiceConstants.WEST,
                CompassServiceConstants.EAST,
                CompassServiceConstants.SNA_D,
                ""};
        for(String direction : directions)
            Whitebox.invokeMethod(mCompassManager, "getDirectionAsPerLocale", direction);
    }

        @Test
    public void test_getStringResource() {
        when(mResources.getString(1)).thenReturn("1");
        String data = mCompassManager.getStringResource(mContext, 1);
        Assert.assertEquals("1", data);
    }

    /**
     * Method to notify direction to IPC
     */
    @Test
    public void test_notifyDirectionToIpc() throws Exception {

        Whitebox.invokeMethod(mCompassManager, "notifyDirectionToIpc", "N");
    }

    /**
     * Method to verify notifyDirectionBasedOnVehicle for wl with ipc null
     */
    @Test
    public void test_notifyDirectionBasedOnVehicleForWlWithIpcNull() throws Exception {

        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mCompassManager, vehicleModel);

        Whitebox.invokeMethod(mCompassManager, "notifyDirectionBasedOnVehicle", 0.01);
    }

    /**
     * Method to verify notifyDirectionBasedOnVehicle for 598
     */
    @Test
    public void test_notifyDirectionBasedOnVehicleFor598() throws Exception {

        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.BEV;
        Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mCompassManager, vehicleModel);
        Resources resources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getString(hmi.common.resources.R.string.compass_textview_north)).thenReturn("N");
        String currentDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
        Field cDirection = mCompassManager.getClass().getDeclaredField("mCurrentDirection");
        cDirection.setAccessible(true);
        cDirection.set(mCompassManager, currentDirection);
        Boolean isIgnStatus = false;
        Field ignStatus = mCompassManager.getClass().getDeclaredField("mIsIgnStatus");
        ignStatus.setAccessible(true);
        ignStatus.set(mCompassManager, isIgnStatus);
        int initialdegree = 0;
        Field iDegree = mCompassManager.getClass().getDeclaredField("mInitialDegree");
        iDegree.setAccessible(true);
        iDegree.set(mCompassManager, initialdegree);
        int currentDegree = 0;
        Field cDegree = mCompassManager.getClass().getDeclaredField("mCurrentDegree");
        cDegree.setAccessible(true);
        cDegree.set(mCompassManager, currentDegree);
        Double currentLatitude = 0.0;
        Field cLatitude = mCompassManager.getClass().getDeclaredField("mCurrentLatitude");
        cLatitude.setAccessible(true);
        cLatitude.set(mCompassManager, currentLatitude);
        Double initialLatitude = 0.0;
        Field iLatitude = mCompassManager.getClass().getDeclaredField("mInitialLatitude");
        iLatitude.setAccessible(true);
        iLatitude.set(mCompassManager, initialLatitude);
        Double currentLongitude = 0.0;
        Field cLongitude = mCompassManager.getClass().getDeclaredField("mCurrentLongitude");
        cLongitude.setAccessible(true);
        cLongitude.set(mCompassManager, currentLongitude);
        Double initialLongitude = 0.0;
        Field iLongitude = mCompassManager.getClass().getDeclaredField("mInitialLongitude");
        iLongitude.setAccessible(true);
        iLongitude.set(mCompassManager, initialLongitude);
        RemoteCallbackList<ICompassServiceListener> callbacks = new
                RemoteCallbackList<>();
        Field callback = mCompassManager.getClass().getDeclaredField("mCallbacks");
        callback.setAccessible(true);
        callback.set(mCompassManager, callbacks);
        Field directionBitMap = mCompassManager.getClass().getDeclaredField("mDirectionBitMaps");
        directionBitMap.setAccessible(true);
        directionBitMap.set(mCompassManager, mDirectionBitmap);
        Field field4 = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field4.setAccessible(true);
        field4.set(mCompassManager, mFeatureSetServiceManager);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        PowerMockito.mockStatic(IpcManager.class);
        IpcManager ipcManager = mock(IpcManager.class);
        Field field2 = mCompassManager.getClass().getDeclaredField("mIpcManager");
        field2.setAccessible(true);
        field2.set(mCompassManager, ipcManager);
        String ipcDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
        Field ipcdirection = mCompassManager.getClass().getDeclaredField("mIpcDirection");
        ipcdirection.setAccessible(true);
        ipcdirection.set(mCompassManager, ipcDirection);
        PowerMockito.mockStatic(VehicleCfgManager.class);

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, vcByte)).thenReturn(0);
        Whitebox.invokeMethod(mCompassManager, "notifyDirectionBasedOnVehicle", 0.01);
    }

    /**
     * Method to verify notifyDirectionBasedOnVehicle for wl with ipc not null
     */
    @Test
    public void test_notifyDirectionBasedOnVehicleForWl() throws Exception {

        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mCompassManager, vehicleModel);
        PowerMockito.mockStatic(IpcManager.class);
        IpcManager ipcManager = mock(IpcManager.class);
        Field field2 = mCompassManager.getClass().getDeclaredField("mIpcManager");
        field2.setAccessible(true);
        field2.set(mCompassManager, ipcManager);
        String ipcDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
        Boolean isIgnStatus = false;
        Field cDirection = mCompassManager.getClass().getDeclaredField("mIpcDirection");
        cDirection.setAccessible(true);
        cDirection.set(mCompassManager, ipcDirection);
        Field ignStatus = mCompassManager.getClass().getDeclaredField("mIsIgnStatus");
        ignStatus.setAccessible(true);
        ignStatus.set(mCompassManager, isIgnStatus);

        Whitebox.invokeMethod(mCompassManager, "notifyDirectionBasedOnVehicle", 0.01);
    }

    /**
     * Method to verify notifyDirectionBasedOnVehicle for BEV with ipc null
     */
    @Test
    public void test_notifyDirectionBasedOnVehicleForBevWithIpcNull() throws Exception {

        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.BEV;
        Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mCompassManager, vehicleModel);

        Resources resources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getString(hmi.common.resources.R.string.compass_textview_north)).thenReturn("N");
        String currentDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
        Field cDirection = mCompassManager.getClass().getDeclaredField("mCurrentDirection");
        cDirection.setAccessible(true);
        cDirection.set(mCompassManager, currentDirection);
        Boolean isIgnStatus = false;
        Field ignStatus = mCompassManager.getClass().getDeclaredField("mIsIgnStatus");
        ignStatus.setAccessible(true);
        ignStatus.set(mCompassManager, isIgnStatus);
        int initialdegree = 0;
        Field iDegree = mCompassManager.getClass().getDeclaredField("mInitialDegree");
        iDegree.setAccessible(true);
        iDegree.set(mCompassManager, initialdegree);
        int currentDegree = 0;
        Field cDegree = mCompassManager.getClass().getDeclaredField("mCurrentDegree");
        cDegree.setAccessible(true);
        cDegree.set(mCompassManager, currentDegree);
        Double currentLatitude = 0.0;
        Field cLatitude = mCompassManager.getClass().getDeclaredField("mCurrentLatitude");
        cLatitude.setAccessible(true);
        cLatitude.set(mCompassManager, currentLatitude);
        Double initialLatitude = 0.0;
        Field iLatitude = mCompassManager.getClass().getDeclaredField("mInitialLatitude");
        iLatitude.setAccessible(true);
        iLatitude.set(mCompassManager, initialLatitude);
        Double currentLongitude = 0.0;
        Field cLongitude = mCompassManager.getClass().getDeclaredField("mCurrentLongitude");
        cLongitude.setAccessible(true);
        cLongitude.set(mCompassManager, currentLongitude);
        Double initialLongitude = 0.0;
        Field iLongitude = mCompassManager.getClass().getDeclaredField("mInitialLongitude");
        iLongitude.setAccessible(true);
        iLongitude.set(mCompassManager, initialLongitude);
        Field field4 = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field4.setAccessible(true);
        field4.set(mCompassManager, mFeatureSetServiceManager);
        RemoteCallbackList<ICompassServiceListener> callbacks = new
                RemoteCallbackList<>();
        Field callback = mCompassManager.getClass().getDeclaredField("mCallbacks");
        callback.setAccessible(true);
        callback.set(mCompassManager, callbacks);
        Field directionBitMap = mCompassManager.getClass().getDeclaredField("mDirectionBitMaps");
        directionBitMap.setAccessible(true);
        directionBitMap.set(mCompassManager, mDirectionBitmap);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        Whitebox.invokeMethod(mCompassManager, "notifyDirectionBasedOnVehicle", 0.01);
    }

    /**
     * Method to verify notifyDirectionBasedOnVehicle for BEV with ipc not null
     */
    @Test
    public void test_notifyDirectionBasedOnVehicleForBev() throws Exception {

        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.BEV;
        Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mCompassManager, vehicleModel);

        Resources resources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getString(hmi.common.resources.R.string.compass_textview_north)).thenReturn("N");
        String currentDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
        Field cDirection = mCompassManager.getClass().getDeclaredField("mCurrentDirection");
        cDirection.setAccessible(true);
        cDirection.set(mCompassManager, currentDirection);
        Boolean isIgnStatus = false;
        Field ignStatus = mCompassManager.getClass().getDeclaredField("mIsIgnStatus");
        ignStatus.setAccessible(true);
        ignStatus.set(mCompassManager, isIgnStatus);
        int initialdegree = 0;
        Field iDegree = mCompassManager.getClass().getDeclaredField("mInitialDegree");
        iDegree.setAccessible(true);
        iDegree.set(mCompassManager, initialdegree);
        int currentDegree = 0;
        Field cDegree = mCompassManager.getClass().getDeclaredField("mCurrentDegree");
        cDegree.setAccessible(true);
        cDegree.set(mCompassManager, currentDegree);
        Double currentLatitude = 0.0;
        Field cLatitude = mCompassManager.getClass().getDeclaredField("mCurrentLatitude");
        cLatitude.setAccessible(true);
        cLatitude.set(mCompassManager, currentLatitude);
        Double initialLatitude = 0.0;
        Field iLatitude = mCompassManager.getClass().getDeclaredField("mInitialLatitude");
        iLatitude.setAccessible(true);
        iLatitude.set(mCompassManager, initialLatitude);
        Double currentLongitude = 0.0;
        Field cLongitude = mCompassManager.getClass().getDeclaredField("mCurrentLongitude");
        cLongitude.setAccessible(true);
        cLongitude.set(mCompassManager, currentLongitude);
        Double initialLongitude = 0.0;
        Field iLongitude = mCompassManager.getClass().getDeclaredField("mInitialLongitude");
        iLongitude.setAccessible(true);
        iLongitude.set(mCompassManager, initialLongitude);
        RemoteCallbackList<ICompassServiceListener> callbacks = new
                RemoteCallbackList<>();
        Field callback = mCompassManager.getClass().getDeclaredField("mCallbacks");
        callback.setAccessible(true);
        callback.set(mCompassManager, callbacks);
        Field directionBitMap = mCompassManager.getClass().getDeclaredField("mDirectionBitMaps");
        directionBitMap.setAccessible(true);
        directionBitMap.set(mCompassManager, mDirectionBitmap);
        Field field4 = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field4.setAccessible(true);
        field4.set(mCompassManager, mFeatureSetServiceManager);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        PowerMockito.mockStatic(IpcManager.class);
        IpcManager ipcManager = mock(IpcManager.class);
        Field field2 = mCompassManager.getClass().getDeclaredField("mIpcManager");
        field2.setAccessible(true);
        field2.set(mCompassManager, ipcManager);
        String ipcDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
        Field ipcdirection = mCompassManager.getClass().getDeclaredField("mIpcDirection");
        ipcdirection.setAccessible(true);
        ipcdirection.set(mCompassManager, ipcDirection);

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, vcByte)).thenReturn(0);
        Whitebox.invokeMethod(mCompassManager, "notifyDirectionBasedOnVehicle", 0.01);
    }

    /**
     * Method to verify updateBasedOnCompassHeading with compass heading proxy 0
     */
    @Test
    public void test_updateBasedOnCompassHeadingIsAbsent() throws Exception {

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.DISPLAY_COMPASS_HEADING, vcByte)).thenReturn(0);
        Whitebox.invokeMethod(mCompassManager, "updateBasedOnCompassHeading", mContext, mBitmap, mBitmapNavIcon, true);
    }

    /**
     * Method to verify updateBasedOnCompassHeading with compass heading proxy 1
     */
    @Test
    public void test_updateBasedOnCompassHeadingIsPresent() throws Exception {

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.DISPLAY_COMPASS_HEADING, vcByte)).thenReturn(1);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        Whitebox.invokeMethod(mCompassManager, "updateBasedOnCompassHeading", mContext, mBitmap, mBitmapNavIcon, true);
    }

    /**
     * Method to verify updateBasedOnCompassDisplay with compass display proxy 0
     * @throws Exception : exception
     */
    @Test
    public void test_updateBasedOnCompassDisplayIsAbsent() throws Exception {

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, vcByte)).thenReturn(0);
        Whitebox.invokeMethod(mCompassManager, "updateBasedOnCompassDisplay", mContext, mBitmap, mBitmapNavIcon, true);
    }

    /**
     * Method to verify updateBasedOnCompassDisplay with compass display proxy 1
     * @throws Exception : exception
     */
    @Test
    public void test_updateBasedOnCompassDisplayIsPresent() throws Exception {

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, vcByte)).thenReturn(1);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        Whitebox.invokeMethod(mCompassManager, "updateBasedOnCompassDisplay", mContext, mBitmap, mBitmapNavIcon, true);
    }

    /**
     * Method to verify notifyDirectionDetails for direction other than SNA
     * @throws Exception : exception
     */
    @Test
    public void test_notifyDirectionDetails() throws Exception {

        RemoteCallbackList<ICompassServiceListener> callbacks = new
                RemoteCallbackList<>();
        String currentDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
        Boolean isIgnStatus = false;

        Field cDirection = mCompassManager.getClass().getDeclaredField("mCurrentDirection");
        cDirection.setAccessible(true);
        cDirection.set(mCompassManager, currentDirection);
        Field ignStatus = mCompassManager.getClass().getDeclaredField("mIsIgnStatus");
        ignStatus.setAccessible(true);
        ignStatus.set(mCompassManager, isIgnStatus);
        Field directionBitMap = mCompassManager.getClass().getDeclaredField("mDirectionBitMaps");
        directionBitMap.setAccessible(true);
        directionBitMap.set(mCompassManager, mDirectionBitmap);
        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mCompassManager, vehicleModel);

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, vcByte)).thenReturn(1);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        Field field3 = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field3.setAccessible(true);
        field3.set(mCompassManager, mFeatureSetServiceManager);
        Whitebox.invokeMethod(mCompassManager, "notifyDirectionDetails", 1D, "N");
    }

    /**
     * Method to verify notifyDirectionDetails for direction SNA
     * @throws Exception : exception
     */
    @Test
    public void test_notifyDirectionDetailsForSna() throws Exception {


        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        Field field = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mCompassManager, vehicleModel);
        Field featureSetService = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        featureSetService.setAccessible(true);
        featureSetService.set(mCompassManager, mFeatureSetServiceManager);

        PowerMockito.mockStatic(VCByte.class);
        VCByte vcByte = mock(VCByte.class);
        whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        when(mVehicleCfgManager.getByte(CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, vcByte)).thenReturn(1);
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(StatusBarSupport.class));
        Whitebox.invokeMethod(mCompassManager, "notifyDirectionDetails", 1D, "SNA");

    }

    /**
     * Method to verify setIgnStatus
     */
    @Test
    public void test_setIgnStatus() {

        mCompassManager.setIgnStatus(true);
    }

    @Test
    public void test_calculateDateNotify() throws Exception {

        Date date = mock(Date.class);

        Locale locale = mock(Locale.class);
        Field currentLocale = mCompassManager.getClass().getDeclaredField("mCurrentLocale");
        currentLocale.setAccessible(true);
        currentLocale.set(mCompassManager, locale);
        DateFormat dateFormat = mock(DateFormat.class);
        Field dateFormat1 = mCompassManager.getClass().getDeclaredField("mDateFormat");
        dateFormat1.setAccessible(true);
        dateFormat1.set(mCompassManager, dateFormat);
        Field yearFormat = mCompassManager.getClass().getDeclaredField("mYearFormat");
        yearFormat.setAccessible(true);
        yearFormat.set(mCompassManager, dateFormat);

        Field field3 = mCompassManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field3.setAccessible(true);
        field3.set(mCompassManager, mFeatureSetServiceManager);
        Whitebox.invokeMethod(mCompassManager, "calculateDateNotify", date);
    }

    /**
     * @brief Method to verify isGen3Vehicle
     * @throws Exception
     */
    @Test
    public void test_isGen3Vehicle_falseCase() throws Exception {

        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        Boolean result = mCompassManager.isGen3Vehicle(vehicleModel.value);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to verify isGen3Vehicle
     * @throws Exception
     */
    @Test
    public void test_isGen3Vehicle_trueCase() throws Exception {

        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.DJD2;
        Boolean result = mCompassManager.isGen3Vehicle(vehicleModel.value);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to verify isGen3Vehicle
     * @throws Exception
     */
    @Test
    public void test_isGen5Vehicle_trueCase() throws Exception {

        VCString vehicleModel = mock(VCString.class);
        vehicleModel.value = CompassServiceConstants.VehicleModel.DT25;
        Boolean result = mCompassManager.isGen5Vehicle(vehicleModel.value);
        Assert.assertEquals(true, result);
    }

    @Test
    public  void test_handleMessage() throws Exception {
        Whitebox.setInternalState(mCompassManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mHandlerObject, "handleMessage", mMessage);
    }
}

