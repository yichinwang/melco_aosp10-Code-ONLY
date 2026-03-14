package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_A2DP;
import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_HFP;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief Test for BtServiceInterfaceManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ComponentName.class, IDeviceManagerService.Stub.class, BtServiceInterfaceManager.class})
public class BtServiceInterfaceManagerTest {

    /**
     * variable to store object of BtServiceInterfaceManager
     */
    BtServiceInterfaceManager mBtServiceInterfaceManager;

    /**
     * Instance of DeviceManagerService.
     */
    @Mock
    IDeviceManagerService mDeviceManagerService;
    /**
     * instance of IBinder
     */
    @Mock
    IBinder mIBinder;
    /**
     * instance of ServiceConnection
     */
    @Mock
    ServiceConnection mBTServiceConnection;
    /**
     * instance of ComponentName
     */
    @Mock
    ComponentName mComponentName;
    /**
     * variable to store mock object of Context
     */
    @Mock
    Context mContext;
    /**
     * Instance of IDeviceManagerCallbacks.
     */
    @Mock
    private IDeviceManagerCallbacks mDeviceManagerCallbacks;

    /**
     * Method to setPrivateMethod.
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mBtServiceInterfaceManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to setPrivateField.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mBtServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mBtServiceInterfaceManager, value);
    }

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */

    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IDeviceManagerService.Stub.class));
        mBtServiceInterfaceManager = BtServiceInterfaceManager.getInstance();
        setPrivateField("mDeviceManagerService", mDeviceManagerService);
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mDeviceManagerService = null;
        mDeviceManagerService = null;
        mDeviceManagerCallbacks = null;
        mIBinder = null;
        mBTServiceConnection = null;
        mComponentName = null;
    }


    /**
     * @brief Test case to check getInstance() method
     */
    @Test
    public void test_getInstance() {
        mBtServiceInterfaceManager = BtServiceInterfaceManager.getInstance();
        // Assert.assertNotNull(mBtServiceInterfaceManager);
    }

    /**
     * Method to test bind service.
     */
    @Test
    public void test_bindService() throws Exception {
        Intent in = PowerMockito.mock(Intent.class);
        whenNew(Intent.class).withNoArguments().thenReturn(in);
        Field privateField = mBtServiceInterfaceManager.getClass().getDeclaredField("mDeviceManagerService");
        privateField.setAccessible(true);
        privateField.set(mBtServiceInterfaceManager, null);
        mBtServiceInterfaceManager.bindService(mContext);
    }

    @Test
    public void test_bindService_else() throws Exception {
        IDeviceManagerService iDeviceManagerService = mock(IDeviceManagerService.class);
        Field privateField = mBtServiceInterfaceManager.getClass().getDeclaredField("mDeviceManagerService");
        privateField.setAccessible(true);
        privateField.set(mBtServiceInterfaceManager, iDeviceManagerService);
        mBtServiceInterfaceManager.bindService(mContext);
    }

    /**
     * Method to test getBtDeviceList.
     */
    @Test
    public void test_getBtConnectedDeviceList() throws Exception {
        mBtServiceInterfaceManager.getBtConnectedDeviceList();
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).getConnectedDeviceList(PROFILE_HFP);
        mBtServiceInterfaceManager.getBtConnectedDeviceList();
    }

    /**
     * Method to test getBtAudioStreamingDeviceList.
     */
    @Test
    public void test_getBtAudioStreamingConnectedDeviceList() throws Exception {
        mBtServiceInterfaceManager.getBtAudioStreamingConnectedDeviceList();
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).getConnectedDeviceList(PROFILE_A2DP);
        mBtServiceInterfaceManager.getBtAudioStreamingConnectedDeviceList();
    }

    /**
     * Method to connect to Service.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        when(IDeviceManagerService.Stub.asInterface(mIBinder)).thenReturn(mDeviceManagerService);
        mBtServiceInterfaceManager.onServiceConnected(mComponentName, mIBinder);
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).registerMediaCallbacks(any(IDeviceManagerMediaCallbacks.class));
        mBtServiceInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Test case to check onServiceDisconnected()
     */
    @Test
    public void test_onServiceDisconnected() {
        mBtServiceInterfaceManager.onServiceDisconnected(mComponentName);
    }

    /**
     * @brief Test case to check addMainModelNotifyListener method
     */
    @Test
    public void test_addMainModelNotifyListener() {
        mBtServiceInterfaceManager.addMainModelNotifyListener(null);
    }

    /**
     * Method to test getBtPairedDeviceList.
     */
    @Test
    public void test_getBtPairedDeviceList() throws Exception {
        mBtServiceInterfaceManager.getBtPairedDeviceList();
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).geSupportedDeviceList(PROFILE_HFP);
        mBtServiceInterfaceManager.getBtPairedDeviceList();
    }

    /**
     * Method to test getBtPairedDeviceList with invalid value.
     */
    @Test
    public void test_getBtPairedDeviceList_invalid() throws Exception {
        mBtServiceInterfaceManager.getBtPairedDeviceList();
        verify(mDeviceManagerService, times(0)).geSupportedDeviceList(20);
    }

    /**
     * Method to test getBtAudioStreamingPairedDeviceList.
     */
    @Test
    public void test_getBtAudioStreamingPairedDeviceList() throws Exception {
        mBtServiceInterfaceManager.getBtAudioStreamingPairedDeviceList();
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).geSupportedDeviceList(PROFILE_A2DP);
        mBtServiceInterfaceManager.getBtAudioStreamingPairedDeviceList();

    }

    /**
     * Method to test getBtAudioStreamingPairedDeviceList with invalid value.
     */
    @Test
    public void test_getBtAudioStreamingPairedDeviceList_invalid() throws Exception {
        mBtServiceInterfaceManager.getBtAudioStreamingPairedDeviceList();
        verify(mDeviceManagerService, times(0)).geSupportedDeviceList(20);

    }

    /**
     * Method to test unbindService.
     */
    @Test
    public void test_unbindService() throws Exception {
        Context context = Mockito.spy(Context.class);
        mBtServiceInterfaceManager.unbindService(context);
        verify(context, times(1)).unbindService(mBtServiceInterfaceManager);
        mBtServiceInterfaceManager.unbindService(context);
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).unregisterMediaCallbacks(any(IDeviceManagerMediaCallbacks.class));
        mBtServiceInterfaceManager.unbindService(context);
    }

    /**
     * Method to test unbindService.
     */
    @Test
    public void test_unbindService_catch() throws Exception {
        Context context = mock(Context.class);
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).unregisterMediaCallbacks(any(IDeviceManagerMediaCallbacks.class));
        mBtServiceInterfaceManager.unbindService(context);
    }

    /**
     * Method to test getBtConnectedDeviceStrength.
     */
    @Test
    public void test_getBtConnectedDeviceStrength() throws Exception {
        mBtServiceInterfaceManager.getBtConnectedDeviceStrength("RU");
        Mockito.doThrow(RemoteException.class).when(mDeviceManagerService).getConnectedDeviceDetails("RU");
        mBtServiceInterfaceManager.getBtConnectedDeviceStrength("RU");
    }


}