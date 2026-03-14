package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ipcmanager;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*","org.robolectric.*","android.*"})
@PrepareForTest({ LogUtility.class})
public class IpcInterfaceManagerTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();

    /**
     * Variable to store object of IIpcInterfaceManagerListener.
     */
    @Mock
    IIpcInterfaceManagerListener mIIpcInterfaceManagerListener;
    /**
     * Variable to store object of TelematicSettingRequest.
     */
    @Mock
    TelematicSettingRequest mTelematicSettingRequest;

    /**
     * Variable to store object of IipcMangerServiceListener.Stub.
     */
    @Mock
    IipcMangerServiceListener.Stub mIipcMangerServiceListener;
    /**
     * Variable to store object of Context.
     */
    @Mock
    Context mContext;
    /**
     * Member variable to keep mock instance of ServiceConnection
     */
    @Mock
    private ServiceConnection mServiceConnection;
    /**
     * Member variable to keep mock instance of IipcManagerTelematicRequestInterface
     */
    @Mock
    IipcManagerTelematicRequestInterface mIipcManagerTelematicRequestInterface;

    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    IBinder iBinder;

    /**
     * Variable to store mocked object of Iipcmanagerserviceinterface.
     */
    @Mock
    Iipcmanagerserviceinterface.Stub mIipcmanagerserviceinterface;

    /**
     * Variable to store object of IpcInterfaceManager.
     */
    IpcInterfaceManager mIpcInterfaceManager;

    /**
     * @brief Private Method used to initialize the data members in IpcInterfaceManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */

    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mIpcInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mIpcInterfaceManager, value);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name : Name of method to be used reflection
     * @param parameterTypes : Types of parameter in the method
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mIpcInterfaceManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
    }
    /**
     * Method to test getInstance
     */
    @Test
    public void test_getInstance() {
        IpcInterfaceManager result = IpcInterfaceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test getInstance_IipcMangerServiceListener
     */
    @Test
    public void test_getInstance_IipcMangerServiceListener() {
        mIipcMangerServiceListener = new IipcMangerServiceListener.Stub() {
            @Override
            public void notifyStatus(int kind, int value) throws RemoteException {

            }

            @Override
            public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) throws RemoteException {

            }

            @Override
            public void notifyStatusWithRequestRes(int kind, int value, int requestResult) throws RemoteException {

            }
        };
        Assert.assertNotNull(mIipcMangerServiceListener);
    }

    /**
     * Method to test subscribeIpcListener
     */
    @Test
    public void test_subscribeIpcListener() {
        mIpcInterfaceManager.subscribeIpcListener(mIIpcInterfaceManagerListener);
    }

    /**
     * Method to test notifyAllStatus
     */
    @Test
    public void test_notifyAllStatus() throws Exception {
        mIipcMangerServiceListener.notifyAllStatus(mTelematicSettingRequest);
    }
    /**
     * Method to test notifyStatus
     */
    @Test
    public void test_notifyStatus() throws Exception {
        mIipcMangerServiceListener.notifyStatus(0,0);
    }

    /**
     * Method to test notifyStatus
     */
    @Test
    public void test_bindIpcManagerService() throws Exception {
        setPrivateField("mIpcServiceCallback",null);
        //Intent ipcServiceIntent = new Intent();
        //setPrivateField("ipcServiceIntent",ipcServiceIntent);
        mIpcInterfaceManager.bindIpcManagerService(mContext);
    }

    /**
     * Method to test setStatus
     */
    @Test
    public void test_setStatus() throws Exception {
        setPrivateField("mIpcServiceCallback",mIipcManagerTelematicRequestInterface);
        mIpcInterfaceManager.setStatus(1,0);
    }

    /**
     * Method to test getStatus
     */
    @Test
    public void test_getStatus() throws Exception {
//        setPrivateField("mIpcServiceCallback",mIipcManagerTelematicRequestInterface);
        mIpcInterfaceManager.getStatus(0);
        mIpcInterfaceManager.getStatus(1);
    }
    @Test
    public void test_getStatus_else() throws Exception {
        setPrivateField("mIpcServiceCallback",null);
        mIpcInterfaceManager.getStatus(0);
        mIpcInterfaceManager.getStatus(1);
    }

    /**
     * @brief Method to test onServiceConnected method.
     */
    @Test
    public void test_onServiceConnected() throws Exception{
        when(Iipcmanagerserviceinterface.Stub.asInterface(iBinder)).thenReturn(mIipcmanagerserviceinterface);
        when(mIipcmanagerserviceinterface.getBinderForTelematicRequest()).thenReturn(mIipcManagerTelematicRequestInterface);
        mIpcInterfaceManager.onServiceConnected(null,iBinder);
    }

    /**
     * @brief Method to test onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception{
        setPrivateField("mIpcServiceCallback",mIipcManagerTelematicRequestInterface);
        mIpcInterfaceManager.onServiceDisconnected(null);

    }
    /**
     * Method to test setTelematicSettingStatusRequest
     */
    @Test
    public void test_setTelematicSettingStatusRequest() throws Exception {
        Util util = mock(Util.class);
        setPrivateField("mUtil",util);
        setPrivateField("mRequestResult",1);
        when(util.isDT25()).thenReturn(true);
        setPrivateField("mIpcServiceCallback",mIipcManagerTelematicRequestInterface);
        byte[] telematicData = new byte[2];
        telematicData[0] = 0;
        telematicData[1] = 1;
        mIpcInterfaceManager.setTelematicSettingStatusRequest(0,telematicData);
    }

    /**
     * Method to test setTelematicSettingStatusRequest_else
     */
    @Test
    public void test_setTelematicSettingStatusRequest_else() throws Exception {
        Util util = mock(Util.class);
        setPrivateField("mUtil",util);
        setPrivateField("mRequestResult",1);
        when(util.isDT25()).thenReturn(true);
        setPrivateField("mIpcServiceCallback",null);
        byte[] telematicData = new byte[2];
        telematicData[0] = 0;
        telematicData[1] = 1;
        mIpcInterfaceManager.setTelematicSettingStatusRequest(0,telematicData);
    }

    /**
     * @brief Method to test getProximityWakeUpValue method.
     */
    @Test
    public void test_getGeoLocationConstantValue() throws Exception{
        setPrivateMethod("getProximityWakeUpValue").invoke(mIpcInterfaceManager);

    }

    /**
     * @brief Method to test getWorkingStausForIpc method.
     */
    @Test
    public void test_getWorkingStausForIpc() throws Exception{
        setPrivateMethod("getWorkingStausForIpc").invoke(mIpcInterfaceManager);
    }
    /**
     * @brief Method to test switchtoDefalutLanguage method.
     */
    @Test
    public void test_setWorkingStatusForIpc() throws Exception{
        mIpcInterfaceManager.setWorkingStatusForIpc(0);
    }
    /**
     * Method to test setTelematicSettingStatusByteRequest
     */
    @Test
    public void test_setTelematicSettingStatusByteRequest() throws Exception {
        setPrivateField("mIpcServiceCallback",mIipcManagerTelematicRequestInterface);
        byte[] telematicData = new byte[2];
        telematicData[0] = 0;
        telematicData[1] = 1;
        mIpcInterfaceManager.setTelematicSettingStatusByteRequest(2604,5,telematicData);
    }
    /**
     * @brief Method to test switchtoDefalutLanguage method.
     */
    @Test
    public void test_notifyStatusWithRequestRes() throws Exception{
        mIipcMangerServiceListener.notifyStatusWithRequestRes(100,2,3);
    }

    /**
     * @brief Method to test switchtoDefalutLanguage method.
     */
    @Test
    public void test_switchtoDefalutLanguage() throws Exception{
        setPrivateField("mIpcServiceCallback",mIipcManagerTelematicRequestInterface);
        mIpcInterfaceManager.switchtoDefalutLanguage(0);
    }
    @Test
    public void test_switchtoDefalutLanguage_else() throws Exception{
        setPrivateField("mIpcServiceCallback",mIipcManagerTelematicRequestInterface);
        setPrivateField("mRequestResult",-1);
        mIpcInterfaceManager.switchtoDefalutLanguage(0);
    }
    @Test
    public void test_switchtoDefalutLanguage1() throws Exception{
        setPrivateField("mIpcServiceCallback",null);
        setPrivateField("mRequestResult",-1);
        mIpcInterfaceManager.switchtoDefalutLanguage(0);
    }
}