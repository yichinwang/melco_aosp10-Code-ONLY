/**
 * @file        PhoneFeatureSetServiceManagerTest.java
 * @brief       Manager class to bind with FeatureSetService to get MarketArea.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Midhun Mohan N
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.io.FileDescriptor;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.NoSuchElementException;

import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Class used to test PhoneFeatureSetServiceManager
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({IFeatureSetService.class})
public class PhoneFeatureSetServiceManagerTest {
    /**
     * Instance of PowerMockRule.
     */
    @Rule
    public PowerMockRule mRule = new PowerMockRule();
    /**
     * Context object
     */
    @Mock
    Context mContext;
    /**
     * PhoneFeatureSetServiceConnection object
     */
    @Mock
    PhoneFeatureSetServiceManager.PhoneFeatureSetServiceConnection mServiceConnection;
    /**
     * IFeatureSetService object
     */
    @Mock
    IFeatureSetService mFeatureSetService;
    /**
     * IFeatureSetServiceListener object.
     */
    @Mock
    PhoneFeatureSetServiceManager.IFeatureSetServiceListener mListener;
    /**
     * Object of PhoneFeatureSetServiceManager.
     */
    @Mock
    PhoneFeatureSetServiceManager mPhoneFeatureSetServiceManager;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        mContext = Mockito.mock(Context.class);
        mPhoneFeatureSetServiceManager = PhoneFeatureSetServiceManager.getInstance(mContext);
        IBinder service = mock(IBinder.class);
        when(IFeatureSetService.Stub.asInterface(service)).thenReturn(mFeatureSetService);
    }

    /**
     * @brief Private Method used to initialize the data members in mPhoneFeatureSetServiceManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mPhoneFeatureSetServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPhoneFeatureSetServiceManager, value);
    }

    /**
     * @brief test case to run setFeatureSetServiceListener method.
     */
    @Test
    public void test_setFeatureSetServiceListener() throws Exception {
        mPhoneFeatureSetServiceManager.setFeatureSetServiceListener(mListener);
    }

    /**
     * @brief test case to run getCallDataList method.
     */
    @Test
    public void test_getInstance() throws Exception {
        PhoneFeatureSetServiceManager result = PhoneFeatureSetServiceManager.getInstance(mContext);
        Assert.assertEquals(mPhoneFeatureSetServiceManager, result);
    }

    /**
     * @brief test case to run getMarketArea method.
     */
    @Test
    public void test_getMarketArea() throws Exception {
        mFeatureSetService = mock(IFeatureSetService.class);
        setPrivateField("mFeatureSetService",mFeatureSetService);
        mPhoneFeatureSetServiceManager.getMarketArea();
    }

    /**
     * @brief test case to run getUniqueCoreSteeringWheel method.
     */
    @Test
    public void test_getUniqueCoreSteeringWheel() throws Exception {
        mFeatureSetService = mock(IFeatureSetService.class);
        setPrivateField("mFeatureSetService",mFeatureSetService);
        mPhoneFeatureSetServiceManager.getUniqueCoreSteeringWheel();
    }

    /**
     * @brief test case to run getUniqueCoreSteeringWheel method with mFeatureSetService null.
     */
    @Test
    public void test_getUniqueCoreSteeringWheel_withFeatureSetServicenull() throws Exception {
        mFeatureSetService = mock(IFeatureSetService.class);
        setPrivateField("mFeatureSetService", null);
        mPhoneFeatureSetServiceManager.getUniqueCoreSteeringWheel();
    }

    /**
     * @brief test case to run getMarketArea method with FeatureSetService null.
     */
    @Test
    public void test_getMarketArea_withFeatureSetServiceNull() throws Exception {
        setPrivateField("mFeatureSetService",null);
        mPhoneFeatureSetServiceManager.getMarketArea();
    }

    /**
     * @brief test case to run getProxyPhoneInformationOnCluster method return Set.
     */
    @Test
    public void testGetProxyPhoneInformationOnClusterSet() throws Exception {
        mFeatureSetService = mock(IFeatureSetService.class);
        Field field = PhoneFeatureSetServiceManager.class.getDeclaredField("mFeatureSetService");
        field.setAccessible(true);
        field.set(mPhoneFeatureSetServiceManager, mFeatureSetService);
        int featureSetIdForProxy = FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId();
        when(mFeatureSetService.getIntFeature(featureSetIdForProxy)).thenReturn(1);
        Assert.assertEquals(1, mPhoneFeatureSetServiceManager.getProxyPhoneInformationOnCluster());
    }

    /**
     * @brief test case to run getProxyPhoneInformationOnCluster method return Not Set.
     */
    @Test
    public void testGetProxyPhoneInformationOnClusterNotSet() throws Exception {
        mFeatureSetService = mock(IFeatureSetService.class);
        Field field = PhoneFeatureSetServiceManager.class.getDeclaredField("mFeatureSetService");
        field.setAccessible(true);
        field.set(mPhoneFeatureSetServiceManager, mFeatureSetService);
        int featureSetIdForProxy = FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId();
        Assert.assertEquals(0, mPhoneFeatureSetServiceManager.getProxyPhoneInformationOnCluster());
    }

    /**
     * @brief test case to run getProxyPhoneInformationOnCluster method with incorrect feature id.
     */
    @Test
    public void testGetProxyPhoneInformationOnClusterIncorrectFeatureId() throws Exception {
        mFeatureSetService = mock(IFeatureSetService.class);
        Field field = PhoneFeatureSetServiceManager.class.getDeclaredField("mFeatureSetService");
        field.setAccessible(true);
        field.set(mPhoneFeatureSetServiceManager, mFeatureSetService);
        int featureSetIdForProxy = -1;
        mPhoneFeatureSetServiceManager.getProxyPhoneInformationOnCluster();
    }

    /**
     * @brief test case to run getProxyPhoneInformationOnCluster method with FeatureSetService null.
     */
    @Test
    public void testGetProxyPhoneInformationOnClusterWithFeatureSetServiceNull() throws Exception {
        Field field = PhoneFeatureSetServiceManager.class.getDeclaredField("mFeatureSetService");
        field.setAccessible(true);
        field.set(mPhoneFeatureSetServiceManager, null);
        int featureSetIdForProxy = FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId();
        mPhoneFeatureSetServiceManager.getProxyPhoneInformationOnCluster();
    }

    /**
     * @brief test case to run getProxyTbmPresenceStatusPresent method return  Set.
     */
    @Test
    public void testGetProxyTbmPresenceStatusPresent() throws Exception {
        mFeatureSetService = mock(IFeatureSetService.class);
        Field field = PhoneFeatureSetServiceManager.class.getDeclaredField("mFeatureSetService");
        field.setAccessible(true);
        field.set(mPhoneFeatureSetServiceManager, mFeatureSetService);
        int featureSetIdForProxy = FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId();
        when(mFeatureSetService.isAvailable(featureSetIdForProxy)).thenReturn(true);
        boolean result = mPhoneFeatureSetServiceManager.getProxyTbmPresenceStatus();
        Assert.assertFalse(result);
    }

    /**
     * @brief test case to run getProxyTbmPresenceStatus method with mFeatureSetService null.
     */
    @Test
    public void testGetProxyTbmPresenceStatus_withFeatureSetServicenull() throws Exception {
        mFeatureSetService = mock(IFeatureSetService.class);
        Field field = PhoneFeatureSetServiceManager.class.getDeclaredField("mFeatureSetService");
        field.setAccessible(true);
        field.set(mPhoneFeatureSetServiceManager, null);
        int featureSetIdForProxy = FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId();
        when(mFeatureSetService.isAvailable(featureSetIdForProxy)).thenReturn(true);
        boolean result = mPhoneFeatureSetServiceManager.getProxyTbmPresenceStatus();
        Assert.assertFalse(result);
    }

    /**
     * @brief test case to run getProxyTbmPresenceStatusPresent method return Not Set.
     */
    @Test
    public void testGetProxyTbmPresenceStatusNotPresent() throws Exception {
        mFeatureSetService = mock(IFeatureSetService.class);
        Field field = PhoneFeatureSetServiceManager.class.getDeclaredField("mFeatureSetService");
        field.setAccessible(true);
        field.set(mPhoneFeatureSetServiceManager, mFeatureSetService);
        int featureSetIdForProxy = FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId();
        when(mFeatureSetService.isAvailable(featureSetIdForProxy)).thenReturn(false);
        boolean result = mPhoneFeatureSetServiceManager.getProxyTbmPresenceStatus();
        Assert.assertFalse(result);
    }

    /**
     * @brief test case to run isProxiNaviPresenceEnabled method.
     */
    @Test
    public void test_isProxiNaviPresenceEnabled() throws Exception {
        Assert.assertEquals(false, mPhoneFeatureSetServiceManager.isProxiNaviPresenceEnabled());
    }

    /**
     * @brief test case to run onServiceConnected method of inner class PhoneFeatureSetServiceConnection.
     */
    @Test
    public void test_onServiceConnected_phoneFeatureSetServiceConnection() throws Exception {
        Class<?>innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneFeatureSetServiceManager$PhoneFeatureSetServiceConnection");
        Constructor<?>innerConstructor = innerClass.getDeclaredConstructor(PhoneFeatureSetServiceManager.class);
        innerConstructor.setAccessible(true);
        Object object = innerConstructor.newInstance(mPhoneFeatureSetServiceManager);
        ComponentName componentName=mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        PhoneFeatureSetServiceManager.IFeatureSetServiceListener featureSetServiceListener =
                Mockito.mock(PhoneFeatureSetServiceManager.IFeatureSetServiceListener.class);
        setPrivateField("mFeatureSetServiceListener",featureSetServiceListener);

        Method privateMethod = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, componentName, iBinder);

    }

    /**
     * @brief test case to run onServiceDisconnected method of inner class PhoneFeatureSetServiceConnection.
     */
    @Test
    public void test_onServiceDisconnected_phoneFeatureSetServiceConnection() throws Exception {
        Class<?>innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneFeatureSetServiceManager$PhoneFeatureSetServiceConnection");
        Constructor<?>innerConstructor = innerClass.getDeclaredConstructor(PhoneFeatureSetServiceManager.class);
        innerConstructor.setAccessible(true);
        Object object = innerConstructor.newInstance(mPhoneFeatureSetServiceManager);
        ComponentName componentName=mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        PhoneFeatureSetServiceManager.IFeatureSetServiceListener featureSetServiceListener =
                Mockito.mock(PhoneFeatureSetServiceManager.IFeatureSetServiceListener.class);
        setPrivateField("mFeatureSetServiceListener",featureSetServiceListener);

        Method privateMethod = object.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, componentName);
    }

    /**
     * @brief test case to run method onServiceConnected of inner class PhoneFeatureSetServiceConnection
     * with IBinder null.
     */
    @Test
    public void test_onServiceConnected_iBinderNull() throws Exception {
        Class<?>innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneFeatureSetServiceManager$PhoneFeatureSetServiceConnection");
        Constructor<?>innerConstructor = innerClass.getDeclaredConstructor(PhoneFeatureSetServiceManager.class);
        innerConstructor.setAccessible(true);
        Object object = innerConstructor.newInstance(mPhoneFeatureSetServiceManager);
        ComponentName componentName=mock(ComponentName.class);
        Method privateMethod = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, componentName, null);
    }

    /**
     * @brief test case to run bindFeatureSetService method with null context.
     */
    @Test
    public void test_bindFeatureSetService_nullContext() throws Exception {

        setPrivateField("mContext",null);
        Method privateMethod = mPhoneFeatureSetServiceManager.getClass()
                .getDeclaredMethod("bindFeatureSetService");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneFeatureSetServiceManager);
    }

    /**
     * @brief test case to run bindFeatureSetService method.
     */
    @Test
    public void test_bindFeatureSetService() throws Exception {
        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        setPrivateField("mContext",mContext);

        Method privateMethod = mPhoneFeatureSetServiceManager.getClass()
                .getDeclaredMethod("bindFeatureSetService");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneFeatureSetServiceManager);
    }

   /**
     * @brief test case to run bindFeatureSetService method with null FeatureSetService
     */
    @Test
    public void test_bindFeatureSetService_withNullFeatureSetService() throws Exception {

        setPrivateField("mFeatureSetService",null);

        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        setPrivateField("mContext",mContext);

        Method privateMethod = mPhoneFeatureSetServiceManager.getClass()
                .getDeclaredMethod("bindFeatureSetService");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneFeatureSetServiceManager);
    }


    /**
     * @brief test case to run bindFeatureSetService method with FeatureSetService not null
     */
    @Test
    public void test_bindFeatureSetService_featureSetServiceNotNull() throws Exception {

        IFeatureSetService featureSetService = Mockito.mock(IFeatureSetService.class);
        setPrivateField("mFeatureSetService",featureSetService);

        Method privateMethod = mPhoneFeatureSetServiceManager.getClass()
                .getDeclaredMethod("bindFeatureSetService");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneFeatureSetServiceManager);
    }

    /**
     * @brief test case to run isProxiNaviPresenceEnabled method FeatureSetService null.
     */
    @Test
    public void test_isProxiNaviPresenceEnabled_featureSetServiceNull() throws Exception {
        setPrivateField("mFeatureSetService",null);
        boolean result = mPhoneFeatureSetServiceManager.isProxiNaviPresenceEnabled();
        Assert.assertEquals(false, result);
    }

}

