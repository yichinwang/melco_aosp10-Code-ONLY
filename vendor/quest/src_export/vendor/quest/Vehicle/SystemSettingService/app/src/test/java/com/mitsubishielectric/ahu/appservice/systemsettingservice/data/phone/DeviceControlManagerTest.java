/**
 * @file DeviceControlManagerTest.java
 * @brief This file contains the Junit test cases for DeviceControlManagerTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sarita
 */
package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.phone;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

/**
 * @brief This file contains the Junit test cases for DeviceControlManagerTest class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*","org.robolectric.*","android.*"})
@PrepareForTest({ LogUtility.class})
public class DeviceControlManagerTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * Variable to store mocked object of DeviceControlManager.
     */
    @InjectMocks
    DeviceControlManager mDeviceControlManager;

    /**
     * Variable to store mocked object of IDeviceManagerService.
     */
    @Mock
    IDeviceManagerService mDeviceManagerService;

    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    IBinder iBinder;


    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    Context mContext;

    /**
     * @brief Private Method used to initialize the data members in MediaSettingManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mDeviceControlManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mDeviceControlManager, value);

    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws  Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(LogUtility.class));
        suppress(methodsDeclaredIn(LogUtility.class));
        mDeviceControlManager = DeviceControlManager.getInstance();
        setPrivateField("mDeviceManagerService", mDeviceManagerService);

    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void testGetInstance() {
       mDeviceControlManager = DeviceControlManager.getInstance();
    }

    /**
     * Method to test Bind Service
     */
    @Test
    public void testBindService() {
        Whitebox.setInternalState(mDeviceControlManager,"mDeviceManagerService",mDeviceManagerService);
        mDeviceControlManager.bindService(mContext);
    }

    /**
     * Method to test Bind Service
     */
    @Test
    public void testBindService_else() {
        mDeviceManagerService = null;
        Whitebox.setInternalState(mDeviceControlManager,"mDeviceManagerService",mDeviceManagerService);
        mDeviceControlManager.bindService(mContext);
    }

    /**
     * Method to test DO_NOT_DISTURB_ALL
     */
    @Test
    public void testSetPropertyDoNotDistrubAll() throws Exception {
        mDeviceManagerService = null;
        Whitebox.setInternalState(mDeviceControlManager,"mDeviceManagerService",mDeviceManagerService);

        mDeviceControlManager.setProperty(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL, 1);
        when(mDeviceManagerService.getGlobalDndStatus()).thenReturn(true);
        int result = mDeviceControlManager.getProperty(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL);
        Assert.assertEquals(1, result);
    }
    @Test
    public void testSetPropertyDoNotDistrubAll_else() throws Exception {

        mDeviceControlManager.setProperty(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL, 1);
        when(mDeviceManagerService.getGlobalDndStatus()).thenReturn(true);
        int result = mDeviceControlManager.getProperty(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL);
        Assert.assertEquals(1, result);
    }


    /**
     * Method to test DO_NOT_DISTURB_MODE
     */
    @Test
    public void testSetPropertyDoNotDistrubMode() throws RemoteException {
        mDeviceControlManager.setProperty(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_MODE, 1);
        when(mDeviceManagerService.getActivePhoneDndStatus()).thenReturn(true);
        int result = mDeviceControlManager.getProperty(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_MODE);
        Assert.assertEquals(1, result);
    }

    /**
     * Method to test ENABLE_TWO_ACTIVE_PHONES
     */
    @Test
    public void testSetPropertyEnableTwoActivePhone() throws RemoteException {
        mDeviceControlManager.setProperty(VsmServiceInterfaceConstants.Kind.ENABLE_TWO_ACTIVE_PHONES, 1);
        when(mDeviceManagerService.isMultiPhoneSupportEnabled()).thenReturn(true);
        int result = mDeviceControlManager.getProperty(VsmServiceInterfaceConstants.Kind.ENABLE_TWO_ACTIVE_PHONES);
        Assert.assertEquals(1, result);
    }

    /**
     * Method to test SETTING_ECALL_NOT_AVAILABLE_POPUP
     */
    @Test
    public void testSetPropertySettingEcallNotAvailablePopup() throws RemoteException {
        mDeviceControlManager.setProperty(VsmServiceInterfaceConstants.Kind.SETTING_ECALL_NOT_AVAILABLE_POPUP, 1);
    }

    /**
     * Method to test DEVICE_MAMAGER
     */
    @Test
    public void testSetPropertyDeviceManager() throws RemoteException {
        mDeviceControlManager.setProperty(VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER, 1);
    }

    /**
     * Method to test onServiceConnected
     */
    @Test
    public void testOnServiceConnected() throws RemoteException {
        when(IDeviceManagerService.Stub.asInterface(iBinder)).thenReturn(mDeviceManagerService);
        mDeviceControlManager.onServiceConnected(null, iBinder);
    }

    /**
     * Method to test onServiceDisconnected
     */
    @Test
    public void testOnServiceDisconnected() throws RemoteException {
        when(IDeviceManagerService.Stub.asInterface(iBinder)).thenReturn(mDeviceManagerService);
        mDeviceControlManager.onServiceDisconnected(null);
    }



    /**
     *  Method to test notifyGlobalDndStatusChanged False value.
     */
    @Test
    public void testNotifyGlobalDndStatusChanged_False() throws RemoteException{
    mDeviceControlManager.notifyGlobalDndStatusChanged(false);
    }

    /**
     *  Method to test notifyMultiPhoneSupportChanged False value.
     */
    @Test
    public void testnotifyMultiPhoneSupportChanged_False() throws RemoteException {
    mDeviceControlManager.notifyMultiPhoneSupportChanged(false);
    }


    /**
     *  Method to test notifyActivePhoneDndStatusChanged False value.
     */
    @Test
    public void testnotifyActivePhoneDndStatusChanged_False() throws RemoteException{
    mDeviceControlManager.notifyActivePhoneDndStatusChanged(false);
    }


    /**
     * Method to test getECallStatus Method.
     */
    @Test
    public void testGetECallStatus() throws RemoteException {

        mDeviceManagerService = null;
        Whitebox.setInternalState(mDeviceControlManager,"mDeviceManagerService",mDeviceManagerService);
        mDeviceControlManager.getECallStatus();
    }

    /**
     * Method to test getECallStatus Method.
     */
    @Test
    public void testGetECallStatus_throw() throws RemoteException {
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).getECallStatus();
        mDeviceControlManager.getECallStatus();
    }

    @Test
    public void testGetECallStatus_catch() throws RemoteException {
        Mockito.doThrow(NullPointerException.class).when(mDeviceManagerService).getECallStatus();
        mDeviceControlManager.getECallStatus();
    }
    /**
     * Method to test showFunctionNotAvailablePopup method.
     *
     */
    @Test
    public void testShowFunctionNotAvailablePopup () throws RemoteException {
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).showFunctionNotAvailablePopup(DeviceConstants.ModuleType.VEHICLE);

        mDeviceManagerService = null;
        Whitebox.setInternalState(mDeviceControlManager,"mDeviceManagerService",mDeviceManagerService);
        mDeviceControlManager.showFunctionNotAvailablePopup();

    }

    @Test
    public void testShowFunctionNotAvailablePopup_catch() throws RemoteException {
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).showFunctionNotAvailablePopup(DeviceConstants.ModuleType.VEHICLE);

        mDeviceControlManager.showFunctionNotAvailablePopup();

    }
    @Test
    public void testShowFunctionNotAvailablePopup_throw() throws RemoteException {
        Mockito.doThrow(NullPointerException.class).when(mDeviceManagerService).showFunctionNotAvailablePopup(DeviceConstants.ModuleType.VEHICLE);

        mDeviceControlManager.showFunctionNotAvailablePopup();

    }

    /**
     * Method to test the Boolean Based On Integer 1
     */
    @Test
    public void testgetBooleanBasedOnInteger() {
    //TODO
    }

    /**
     * Method to test the Boolean Based On Integer 0
     */
    @Test
    public void testgetBooleanBasedOnIntegerFalse() {
    //TODO
    }

    /**
     * Method to test the Integer Based On Boolean true
     */
    @Test
    public void testgetIntegerBasedOnBooleanOn() {
    //TODO
    }

    /**
     * Method to test the Integer Based On Boolean false
     */
    @Test
    public void testgetIntegerBasedOnBooleanOff() {
    //TODO
    }

    /**
     * Method to test the Integer Based On Boolean false
     */
    @Test
    public void testLaunchDeviceManager() {
       mDeviceControlManager.launchDeviceManager();
    }



    @Test
    public void testLaunchDeviceManager_else() {
        mDeviceManagerService = null;
        Whitebox.setInternalState(mDeviceControlManager,"mDeviceManagerService",mDeviceManagerService);


        mDeviceControlManager.launchDeviceManager();
    }


    @Test
    public void testLaunchDeviceManager_throw() throws Exception {

        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).launchDeviceManager(SystemSettingServiceConstant.VEHICLE_PACKAGE_NAME);

        mDeviceControlManager.launchDeviceManager();
    }

    @Test
    public void testLaunchDeviceManager_catch() throws Exception {

        Mockito.doThrow(NullPointerException.class).when(mDeviceManagerService).launchDeviceManager(SystemSettingServiceConstant.VEHICLE_PACKAGE_NAME);

        mDeviceControlManager.launchDeviceManager();
    }
}
