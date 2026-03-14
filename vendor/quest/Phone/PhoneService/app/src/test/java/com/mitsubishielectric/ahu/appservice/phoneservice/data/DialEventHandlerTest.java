/**
 * @file       DialEventHandlerTest.java
 * @brief      Test class for DialEventHandler.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Context;
import android.net.Uri;
import android.telecom.PhoneAccount;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Class used to test DialEventHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DialEventHandler.class, PhoneServiceManager.class})
public class DialEventHandlerTest {


    /**
     * instance of DialEventHandler
     */
    @InjectMocks
    DialEventHandler mDialEventHandler;

    /**
     * instance of Context
     */
    @Mock
    Context mContext;

    /**
     * @brief Method that run before @Test method
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PhoneServiceManager.class);
    }

    /**
     * @brief Testcase that test handleEvent method with parameter Null.
     */
    @Test
    public void test_handleEvent_withParameterNull() throws Exception {
        mDialEventHandler.handleEvent(null);
    }

    /**
     * @brief Testcase for method handleEvent .
     */
    @Test
    public void test_handleEvent() throws Exception {
        Field privateField = mDialEventHandler.getClass().getDeclaredField("mContext");
        privateField.setAccessible(true);
        privateField.set(mDialEventHandler, mContext);
        Uri uri = Mockito.mock(Uri.class);
        PhoneServiceManager phoneServiceManager = Mockito.mock(PhoneServiceManager.class);
        when(uri.getScheme()).thenReturn("abc");
        mDialEventHandler.handleEvent(uri);
    }

    /**
     * @brief Testcase for method handleEvent with uri scheme value tel.
     */
    @Test
    public void test_handleEvent_withUriTel() throws Exception {
        Field privateField = mDialEventHandler.getClass().getDeclaredField("mContext");
        privateField.setAccessible(true);
        privateField.set(mDialEventHandler, mContext);
        Uri uri = Mockito.mock(Uri.class);
        PhoneServiceManager phoneServiceManager = Mockito.mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(mContext)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.isDialFeatureAvailable()).thenReturn(false);
        when(uri.getScheme()).thenReturn("tel");
        mDialEventHandler.handleEvent(uri);
    }

    /**
     * @brief Testcase for method handleEvent with uri scheme value tel and no projection.
     */
    @Test
    public void test_handleEvent_withNoProjection() throws Exception {
        Field privateField = mDialEventHandler.getClass().getDeclaredField("mContext");
        privateField.setAccessible(true);
        privateField.set(mDialEventHandler, mContext);
        Uri uri = Mockito.mock(Uri.class);
        PhoneServiceManager phoneServiceManager = Mockito.mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(mContext)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.isDialFeatureAvailable()).thenReturn(true);
        when(uri.getScheme()).thenReturn("tel");
        mDialEventHandler.handleEvent(uri);
    }

    /**
     * @brief Testcase for method handleEvent with uri scheme value tel and dial feature available.
     */
    @Test
    public void test_handleEvent_withUriTelPsm() throws Exception {
        Field privateField = mDialEventHandler.getClass().getDeclaredField("mContext");
        privateField.setAccessible(true);
        privateField.set(mDialEventHandler, mContext);
        Uri uri = Mockito.mock(Uri.class);
        PhoneServiceManager phoneServiceManager = Mockito.mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(mContext)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.isDialFeatureAvailable()).thenReturn(true);
        when(phoneServiceManager.isEcallInProgress()).thenReturn(true);
        when(uri.getScheme()).thenReturn("tel");
        mDialEventHandler.handleEvent(uri);
    }

    /**
     * @brief Testcase for method handleEvent with uri scheme value tel and cp available.
     */
    @Test
    public void test_handleEvent_withCarPlay() throws Exception {
        Field privateField = mDialEventHandler.getClass().getDeclaredField("mContext");
        privateField.setAccessible(true);
        privateField.set(mDialEventHandler, mContext);
        Uri uri = Mockito.mock(Uri.class);
        PhoneServiceManager phoneServiceManager = Mockito.mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(mContext)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.isDialFeatureAvailable()).thenReturn(true);
        when(phoneServiceManager.isCarPlayProjectionActive()).thenReturn(true);
        when(uri.getScheme()).thenReturn("tel");
        mDialEventHandler.handleEvent(uri);
    }

    /**
     * @brief Testcase for method handleEvent with uri scheme value tel and carlife available.
     */
    @Test
    public void test_handleEvent_withCarLife() throws Exception {
        Field privateField = mDialEventHandler.getClass().getDeclaredField("mContext");
        privateField.setAccessible(true);
        privateField.set(mDialEventHandler, mContext);
        Uri uri = Mockito.mock(Uri.class);
        PhoneServiceManager phoneServiceManager = Mockito.mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(mContext)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.isDialFeatureAvailable()).thenReturn(true);
        when(phoneServiceManager.isCarLifeProjectionActive()).thenReturn(true);
        when(uri.getScheme()).thenReturn("tel");
        mDialEventHandler.handleEvent(uri);
    }

    /**
     * @brief Testcase for method handleEvent with uri scheme value tel and deviceList not empty.
     */
    @Test
    public void test_handleEvent_withDeviceList() throws Exception {
        Field privateField = mDialEventHandler.getClass().getDeclaredField("mContext");
        privateField.setAccessible(true);
        privateField.set(mDialEventHandler, mContext);
        Uri uri = Mockito.mock(Uri.class);
        PhoneServiceManager phoneServiceManager = Mockito.mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(mContext)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.isDialFeatureAvailable()).thenReturn(true);
        List<DeviceData> list = mock(List.class);
        when(phoneServiceManager.getConnectedDeviceList(DeviceConstants.PROFILE_HFP)).thenReturn(list);
        when(list.isEmpty()).thenReturn(false);
        when(uri.getScheme()).thenReturn("tel");
        mDialEventHandler.handleEvent(uri);
    }

}

