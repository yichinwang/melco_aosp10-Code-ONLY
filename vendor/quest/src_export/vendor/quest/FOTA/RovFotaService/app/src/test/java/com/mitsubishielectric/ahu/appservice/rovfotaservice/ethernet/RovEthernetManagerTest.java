package com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.ROVFotaService;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.IRovFotaCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuComManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RovEthernetManager.class,IRovFotaCpuComServiceListener.class,LogUtility.class, ConnectivityManager.class})
public class RovEthernetManagerTest {

    /**
     * instance of RovEthernetManager
     */
//    @Mock
    RovEthernetManager mRovEthernetManager;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    IRovEthernet iRovEthernet;

    @Mock
    Context context = mock(Context.class);


    public Object getInnerClass(String fieldName) throws Exception{
        Field field = RovEthernetManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mRovEthernetManager);
    }

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = RovEthernetManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mRovEthernetManager, value);
    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.suppress(constructor(RovEthernetManager.class));
//        PowerMockito.mockStatic(RovEthernetManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);

        mRovEthernetManager = mock(RovEthernetManager.class);
        mRovEthernetManager = mRovEthernetManager.getInstance(context);
        setPrivateField("MY_LOGGER_INSTANCE",mLoggerInstance);
        setPrivateField("mConnectivityManager",mock(ConnectivityManager.class));
    }

    /**
     * @brief method to test registerToSgwNetwork()
     */
    @Test
    public void registerToSgwNetwork() throws Exception {
        mRovEthernetManager.registerToSgwNetwork();
    }

    /**
     * @brief method to test unRegisterFromSgwNetwork()
     * mConnectivityManager - null, mCallback - null
     */
    @Test
    public void unRegisterFromSgwNetwork_else() throws Exception{
        mRovEthernetManager.unRegisterFromSgwNetwork();
    }

    /**
     * @brief method to test openUdpSocketCommunication()
     * mRovUdpSocketConnectionThread - null
     */
    @Test
    public void openUdpSocketCommunication_if() throws Exception{
        setPrivateField("mRovUdpSocketConnectionThread",null);
        mRovEthernetManager.openUdpSocketCommunication();
    }

    /**
     * @brief method to test openUdpSocketCommunication()
     * mRovUdpSocketConnectionThread -not null
     */
    @Test
    public void openUdpSocketCommunication_else() throws Exception{
        setPrivateField("mRovUdpSocketConnectionThread", mock(RovUdpSocketConnectionThread.class));
        mRovEthernetManager.openUdpSocketCommunication();
    }

    /**
     * @brief method to test closeUdpSocketCommunication()
     * mRovUdpSocketConnectionThread -not null
     */
    @Test
    public void closeUdpSocketCommunication_if() {
        mRovEthernetManager.closeUdpSocketCommunication();
    }

    /**
     * @brief method to test closeUdpSocketCommunication()
     * mRovUdpSocketConnectionThread -not null
     */
    @Test
    public void closeUdpSocketCommunication_else() throws Exception{
        setPrivateField("mRovUdpSocketConnectionThread",null);
        mRovEthernetManager.closeUdpSocketCommunication();
    }

    /**
     * @brief method to test openTcpSocketCommunication()
     */
    @Test
    public void openTcpSocketCommunication() {
        mRovEthernetManager.openTcpSocketCommunication();
    }

    /**
     * @brief method to test onUdpPacketReceived()
     * mRovFotaCpuComServiceListener -  null
     */
    @Test
    public void onUdpPacketReceived() {
        int per = 80;
        int remTime = 10000;
        int estTime = 5000;
        mRovEthernetManager.onUdpPacketReceived(per, remTime, estTime);
    }

    /**
     * @brief method to test onUdpPacketReceived()
     * mRovFotaCpuComServiceListener - not null
     */
    @Test
    public void onUdpPacketReceived_if() throws Exception{
        int per = 80;
        int remTime = 10000;
        int estTime = 5000;
        setPrivateField("mRovFotaCpuComServiceListener", mock(IRovFotaCpuComServiceListener.class));
        mRovEthernetManager.onUdpPacketReceived(per, remTime, estTime);
    }

    /**
     * @brief method to test onTcpPacketReceived()
     * mRovFotaCpuComServiceListener -  null
     */
    @Test
    public void onTcpPacketReceived() throws Exception{
        setPrivateField("mRovTcpSocketConnectionThread",mock(RovTcpSocketConnectionThread.class));
        mRovEthernetManager.onTcpPacketReceived("",true);
    }

    /**
     * @brief method to test onTcpPacketReceived()
     * mRovFotaCpuComServiceListener -  not null
     */
    @Test
    public void onTcpPacketReceived_if() throws Exception{
        setPrivateField("mRovTcpSocketConnectionThread",mock(RovTcpSocketConnectionThread.class));
        setPrivateField("mRovFotaCpuComServiceListener", mock(IRovFotaCpuComServiceListener.class));
        mRovEthernetManager.onTcpPacketReceived("",true);
    }

    /**
     * @brief method to test saveUpdateStatusInPreference()
     * mSharedPreferences -  not null
     */
    @Test
    public void saveUpdateStatusInPreference_if() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        setPrivateField("mSharedPreferences", sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        mRovEthernetManager.saveUpdateStatusInPreference();
    }

    /**
     * @brief method to test saveUpdateStatusInPreference()
     * mSharedPreferences -   null
     */
    @Test
    public void saveUpdateStatusInPreference_else() throws Exception{
        setPrivateField("mSharedPreferences", null);
        mRovEthernetManager.saveUpdateStatusInPreference();
    }

    /**
     * @brief method to test getUpdateStatusFromPreference()
     * mSharedPreferences -  not null,
     * mSharedPreferences.contains - true
     */
    @Test
    public void getUpdateStatusFromPreference_ifIf() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        setPrivateField("mSharedPreferences", sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        when(sharedPreferences.contains(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS)).thenReturn(true);
        mRovEthernetManager.getUpdateStatusFromPreference();
    }

    /**
     * @brief method to test getUpdateStatusFromPreference()
     * mSharedPreferences -  not null,
     * mSharedPreferences.contains - false
     */
    @Test
    public void getUpdateStatusFromPreference_ifElse() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        setPrivateField("mSharedPreferences", sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        when(sharedPreferences.contains(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS)).thenReturn(false);
        mRovEthernetManager.getUpdateStatusFromPreference();
    }

    /**
     * @brief method to test getUpdateStatusFromPreference()
     * mSharedPreferences -  null
     */
    @Test
    public void getUpdateStatusFromPreference_else() throws Exception{
        setPrivateField("mSharedPreferences", null);
        mRovEthernetManager.getUpdateStatusFromPreference();
    }

    /**
     * @brief method to test clearSharedPreference()
     * mSharedPreferences - not null
     */
    @Test
    public void clearSharedPreference_if() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        setPrivateField("mSharedPreferences", sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        mRovEthernetManager.clearSharedPreference();
    }

    /**
     * @brief method to test clearSharedPreference()
     * mSharedPreferences -  null
     */
    @Test
    public void clearSharedPreference_else() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        setPrivateField("mSharedPreferences", sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        mRovEthernetManager.clearSharedPreference();
    }

    /**
     * @brief method to test initSgwConfig()
     * connectionManager - not null, callback - not null
     */
    @Test
    public void testInitSgwConfig_if() throws Exception{
        Method method = mRovEthernetManager.getClass().getDeclaredMethod("initSgwConfig", ConnectivityManager.class, ConnectivityManager.NetworkCallback.class);
        method.setAccessible(true);
        method.invoke(mRovEthernetManager, mock(ConnectivityManager.class),mock(ConnectivityManager.NetworkCallback.class));
    }

    /**
     * @brief method to test initSgwConfig()
     * connectionManager - not null, callback - not null
     */
    @Test
    public void testInitSgwConfig_else() throws Exception{
        Method method = mRovEthernetManager.getClass().getDeclaredMethod("initSgwConfig", ConnectivityManager.class, ConnectivityManager.NetworkCallback.class);
        method.setAccessible(true);
        method.invoke(mRovEthernetManager, null,null);
    }

/*    @Test
    public void testOnAvailable_mCallback() throws Exception{
        Object object = getInnerClass("mCallback");
        Method method = object.getClass().getDeclaredMethod("onAvailable", Network.class);
        method.setAccessible(true);
        method.invoke(object, mock(Network.class));
    }*/

    @Test
    public void test_clearSharedPreference() throws Exception{
        mRovEthernetManager.clearSharedPreference();
    }



    @Test
    public void test_isSocketThreadNotAlive() throws Exception{
        mRovEthernetManager.isSocketThreadNotAlive();
    }

    @Test
    public void test_getWhatsNewMessageFromPreference_ifIF() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(sharedPreferences.contains(RovFotaServiceConstants.ROV_FOTA_SERVICE_WHATS_NEW_MESSAGE)).thenReturn(true);
        Whitebox.setInternalState(mRovEthernetManager,"mSharedPreferences",sharedPreferences);
        mRovEthernetManager.getWhatsNewMessageFromPreference();
    }

    @Test
    public void test_getWhatsNewMessageFromPreference_ifElse() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(sharedPreferences.contains(RovFotaServiceConstants.ROV_FOTA_SERVICE_WHATS_NEW_MESSAGE)).thenReturn(false);
        Whitebox.setInternalState(mRovEthernetManager,"mSharedPreferences",sharedPreferences);
        mRovEthernetManager.getWhatsNewMessageFromPreference();
    }

    @Test
    public void test_getWhatsNewMessageFromPreference_else() throws Exception{
        Whitebox.setInternalState(mRovEthernetManager,"mSharedPreferences", (Object[]) null);
        mRovEthernetManager.getWhatsNewMessageFromPreference();
    }

    @Test
    public void test_saveWhatsNewMessageInPreference_ifIf() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        Whitebox.setInternalState(mRovEthernetManager,"mSharedPreferences",sharedPreferences);
        mRovEthernetManager.saveWhatsNewMessageInPreference("test",true);
    }

    @Test
    public void test_saveWhatsNewMessageInPreference_else() throws Exception{
        Whitebox.setInternalState(mRovEthernetManager,"mSharedPreferences", (Object[]) null);
        mRovEthernetManager.saveWhatsNewMessageInPreference("test",true);
    }
}