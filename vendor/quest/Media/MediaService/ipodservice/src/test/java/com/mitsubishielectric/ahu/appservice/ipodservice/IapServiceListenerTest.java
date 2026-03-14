/**
 * @file      IapServiceListenerTest.java
 * @brief     This file contains the Junit test cases for IapServiceListener class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodJumpIndexInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class contains the JUnit test cases for IapServiceListener class.
 * All the test cases for methods in the IapServiceListener is included in this class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class IapServiceListenerTest {

    /**
     * Member variable for keeping the instance of IapServiceListener
     */
    private IapServiceListener mIapServiceListener;

    /**
     * Member variable for keeping the instance of IpodDeviceManager
     */
    @Mock
    IpodDeviceManager mIpodDeviceManager;

    /**
     * Member variable to keep the instance for IpodDeviceManager.
     */
    @Mock
    private IpodPlayerManager mIpodPlayerManager;

    /**
     * Member variable to keep the instance for IpodDeviceManager.
     */
    @Mock
    private IpodBrowseManager mIpodBrowseManager;

    Object mIpodIapManagerProxyListener;

    /**
     * @param methodName : name of the method
     * @brief Private Method used to Invoke Private methods in IapServiceListener class
     */
    private void invokePrivateMethod( String methodName,int type ) throws Exception {
        Method privateMethod=null;
        if(type==1) {
            privateMethod  = mIpodIapManagerProxyListener.getClass().getDeclaredMethod(methodName, int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mIpodIapManagerProxyListener,1);
        } else if(type==2){
            privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod(methodName, int.class,int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mIpodIapManagerProxyListener,1,2);

        } else if(type==3){
            privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod(methodName, long.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mIpodIapManagerProxyListener,1);

        } else if(type==4){
            privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod(methodName, String.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mIpodIapManagerProxyListener,"sample");

        } else {
            privateMethod= mIpodIapManagerProxyListener.getClass().getDeclaredMethod(methodName);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mIpodIapManagerProxyListener);
        }
    }


    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mIapServiceListener = new IapServiceListener(mIpodDeviceManager,mIpodPlayerManager,mIpodBrowseManager);
        Field field=mIapServiceListener.getClass().getDeclaredField("mIpodIapManagerProxyListener");
        field.setAccessible(true);
        mIpodIapManagerProxyListener= field.get(mIapServiceListener);

    }

    /**
     * Method for testing getIpodListener.
     */
    @Test
    public void test_getIpodListener() {
        assertNotNull(mIapServiceListener.getIpodListener());
    }

    /**
     * Method for testing onIpodIapInitSuccessful.
     */
    @Test
    public void test_onIpodIapInitSuccessful() throws Exception {

        invokePrivateMethod("onIpodIapInitSuccessful",0);

    }

    /**
     * Method for testing onIpodIapInitError.
     */
    @Test
    public void test_onIpodIapInitError() throws Exception {

        invokePrivateMethod("onIpodIapInitError",0);

    }

    /**
     * Method for testing onTrackIndexChanged.
     */
    @Test
    public void test_onTrackIndexChanged() throws Exception {

        invokePrivateMethod("onTrackIndexChanged",0);

    }

    /**
     * Method for testing onPlayStatusChanged.
     */
    @Test
    public void test_onPlayStatusChanged() throws Exception {

        invokePrivateMethod("onPlayStatusChanged",1);

    }

    /**
     * Method for testing onA2dpConnectStatusChanged.
     */
    @Test
    public void test_onA2dpConnectStatusChanged() throws Exception {

        invokePrivateMethod("onA2dpConnectStatusChanged",2);

    }

    /**
     * Method for testing onMediaUpdateProgress.
     */
    @Test
    public void test_onMediaUpdateProgress() throws Exception {

        Method privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod("onMediaUpdateProgress",
                int.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mIpodIapManagerProxyListener, 1, 100, 100);

    }

    /**
     * Method for testing onIpodErrorNotification.
     */
    @Test
    public void test_onIpodErrorNotification() throws Exception {

        invokePrivateMethod("onIpodErrorNotification",1);

    }

    /**
     * Method for testing onRepeatModeChanged.
     */
    @Test
    public void test_onRepeatModeChanged() throws Exception {

        invokePrivateMethod("onRepeatModeChanged",1);

    }

    /**
     * Method for testing onShuffleModeChanged.
     */
    @Test
    public void test_onShuffleModeChanged() throws Exception {

        invokePrivateMethod("onShuffleModeChanged",1);

    }

    /**
     * Method for testing onElapsedTimeAvailable.
     */
    @Test
    public void test_onElapsedTimeAvailable() throws Exception {

        invokePrivateMethod("onElapsedTimeAvailable",1);

    }

    /**
     * Method for testing onTracksNumChanged.
     */
    @Test
    public void test_onTracksNumChanged() throws Exception {

        invokePrivateMethod("onTracksNumChanged",1);

    }

    /**
     * Method for testing onTrackMsDuration.
     */
    @Test
    public void test_onTrackMsDuration() throws Exception {

        invokePrivateMethod("onTrackMsDuration",3);

    }

    /**
     * Method for testing onTrackMsOffsetChanged.
     */
    @Test
    public void test_onTrackMsOffsetChanged() throws Exception {

        invokePrivateMethod("onTrackMsOffsetChanged",3);

    }

    /**
     * Method for testing onIpodArtworkChanged.
     */
    @Test
    public void test_onIpodArtworkChanged() throws Exception {

        invokePrivateMethod("onIpodArtworkChanged",4);

    }

    /**
     * Method for testing onGettingArtworkDataSuccess.
     */
    @Test
    public void test_onGettingArtworkDataSuccess() throws Exception {

        invokePrivateMethod("onGettingArtworkDataSuccess",4);

    }

    /**
     * Method for testing onConnectStatusChanged.
     */
    @Test
    public void test_onConnectStatusChanged() throws Exception {


        IpodDevice ipodDevice=mock(IpodDevice.class);
        UsbDevice usbDevice=mock(UsbDevice.class);
        when(ipodDevice.getUsbDevice()).thenReturn(usbDevice);

       Method privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod("onConnectStatusChanged", int.class, IpodDevice.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mIpodIapManagerProxyListener,1,null);
        privateMethod.invoke(mIpodIapManagerProxyListener,1,ipodDevice);

    }

    /**
     * Method for testing onGettingTrackInfoSuccess.
     */
    @Test
    public void test_onGettingTrackInfoSuccess() throws Exception {


        IpodId3Info ipodId3Info=mock(IpodId3Info.class);
//        UsbDevice usbDevice=mock(UsbDevice.class);
//        when(ipodDevice.getUsbDevice()).thenReturn(usbDevice);

        Method privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod("onGettingTrackInfoSuccess",IpodId3Info.class);
        privateMethod.setAccessible(true);
        //privateMethod.invoke(mIpodIapManagerProxyListener,null);
        privateMethod.invoke(mIpodIapManagerProxyListener,ipodId3Info);

    }

    /**
     * Method for testing onGettingSearchListSuccess.
     */
    @Test
    public void test_onGettingSearchListSuccess() throws Exception {


        IpodMediaInfo ipodMediaInfo=mock(IpodMediaInfo.class);


        Method privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod("onGettingSearchListSuccess", IpodMediaInfo.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mIpodIapManagerProxyListener,ipodMediaInfo);

    }

    /**
     * Method for testing onGettingSearchListSuccess.
     */
    @Test
    public void test_onIpodAppInfoChanged() throws Exception {

        Method privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod("onIpodAppInfoChanged", String.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mIpodIapManagerProxyListener, Constants.IpodAppName.PODCAST, Constants.IpodAppBundleId.PODCAST);

    }

    /**
     * Method for testing onIpodEvent.
     */
    @Test
    public void test_onIpodEvent() throws Exception {


        Method privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod("onIpodEvent", int.class,long.class,long.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mIpodIapManagerProxyListener,1,0,1);

    }

    /**
     * Method for testing onGettingIpodJumpSuccess.
     */
    @Test
    public void test_onGettingIpodJumpSuccess() throws Exception {
        List<IpodJumpIndexInfo> ipodJumpIndexInfoList=new ArrayList<>();
        IpodJumpIndexInfo ipodJumpIndexInfo=mock(IpodJumpIndexInfo.class);
        ipodJumpIndexInfoList.add(ipodJumpIndexInfo);

        Method privateMethod = mIpodIapManagerProxyListener.getClass().getDeclaredMethod("onGettingIpodJumpSuccess", List.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mIpodIapManagerProxyListener,ipodJumpIndexInfoList);

    }
}