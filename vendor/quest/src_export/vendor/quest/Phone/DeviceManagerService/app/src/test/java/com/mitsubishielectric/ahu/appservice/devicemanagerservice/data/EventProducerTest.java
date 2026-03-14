/**
 * @file EventProducerTest.java
 * @brief This file is for JUNIT testcases of EventProducer
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jaison Peter
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerConnectionCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerVehicleCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IProjectionDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.ITbmDeviceManagerCallBacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowResolveInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

/**
 * @brief This class is for JUNIT testcases of EventProducer
 */
@RunWith(RobolectricTestRunner.class)
public class EventProducerTest {
    @Mock
    LogUtility sLogUtility;
    @Mock
    Context mContext;
    @Mock
    Handler mDeviceManagerCallBackEventHandler;
    @Mock
    RemoteCallbackList<IDeviceManagerCallbacks> mCallbacks;
    @Mock
    RemoteCallbackList<IDeviceManagerMediaCallbacks> mMediaCallbacks;
    @Mock
    RemoteCallbackList<IDeviceManagerVehicleCallbacks> mVehicleCallbacks;
    @Mock
    RemoteCallbackList<IProjectionDeviceManagerCallbacks> mProjectionCallbacks;
    @Mock
    RemoteCallbackList<IDeviceManagerConnectionCallbacks> mConnectionCallbacks;
    /**
     * Instance of  ConnectionPolicyManager
     */
    @Mock
    ConnectionPolicyManager mConnectionPolicyManager;
    /**
     * Instance of EventProducer
     */
    @InjectMocks
    EventProducer mEventProducer;


    /**
     * Instance of IDeviceManagerConnectionCallbacks
     */
    IDeviceManagerConnectionCallbacks mIDeviceManagerConnectionCallbacks;

    /**
     * @brief Method to set value to private fields in {@link ConnectionPolicyManager}
     * @param fieldName: Name of the field
     * @param value: Value for the field
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mEventProducer.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mEventProducer, value);
    }

    @Before
    public void setUp() {

        MockitoAnnotations.initMocks(this);

        //IDeviceManagerMediaCallbacks mMediaCallbacks;
//        RemoteCallbackList<IDeviceManagerMediaCallbacks> mMediaCallbacks = mock(RemoteCallbackList<IDeviceManagerMediaCallbacks>);
    }

    @Test
    public void test_notifyBroadCastCallbacks() throws Exception {
        mEventProducer.notifyBroadCastCallbacks(0, null);
        mEventProducer.notifyBroadCastCallbacks(20, null);
    }

    @Test
    public void test_notifyOnBluetoothDeviceCapabilitiesChanged() throws Exception {
        mEventProducer.notifyOnBluetoothDeviceCapabilitiesChanged("deviceId");
    }

    @Test
    public void test_notifyOnBluetoothDeviceCapabilitiesChangedNull() throws Exception {
        mEventProducer.notifyOnBluetoothDeviceCapabilitiesChanged(null);
    }

    @Test
    public void test_notifyUsbDeviceDetached() throws Exception {
        mEventProducer.notifyUsbDeviceDetached(new DeviceData(null, null, Arrays.<String>asList(
                "String")));
    }

    @Test
    public void test_notifyOnAppStop() throws Exception {
        mEventProducer.notifyOnAppStop();
    }

    @Test
    public void test_notifyBluetoothDeviceFound() throws Exception {
        mEventProducer.notifyBluetoothDeviceFound(new ArrayList<DeviceData>(Arrays.asList(new DeviceData(null, null, Arrays.<String>asList("String")))));
    }

    @Test
    public void test_notifyBluetoothDiscoveryFinished() throws Exception {
        PowerMockito.suppress(methodsDeclaredIn(DeviceData.class));
        mEventProducer.notifyBluetoothDiscoveryFinished(new ArrayList<DeviceData>(Arrays.asList(new DeviceData())));
    }

    @Test
    public void test_notifyProfileStatusChanged() throws Exception {
        mEventProducer.notifyProfileStatusChanged("deviceId", 0, 0);
        mEventProducer.notifyProfileStatusChanged(null, 0, 0);
    }

    @Test
    public void test_notifyDeviceDetailsChange() throws Exception {
        mEventProducer.notifyDeviceDetailsChange(new DeviceData("deviceName", "deviceId", Arrays.<String>asList(
                "String")));
    }

    @Test
    public void test_notifyUsbDeviceAttached() throws Exception {
        mEventProducer.notifyUsbDeviceAttached(new DeviceData("deviceId", "deviceId", Arrays.<String>asList(
                "String")));
    }

    @Test
    public void test_notifyOnProjectionProfileStatusChanged() throws Exception {
        mEventProducer.notifyOnProjectionProfileStatusChanged(new DeviceData("deviceName",
                "deviceId", Arrays.<String>asList("String")), 1);
    }

    @Test
    public void test_notifyProjectionDeviceChanged() throws Exception {
        mEventProducer.notifyProjectionDeviceChanged(new DeviceData("deviceName", "deviceId",
                Arrays.<String>asList("String")), new DeviceData("deviceName", "deviceId",
                Arrays.<String>asList("String")));
    }

    @Test
    public void test_notifyProjectionDeviceChangedNull() throws Exception {
        mEventProducer.notifyProjectionDeviceChanged(null, null);
    }

    @Test
    public void test_notifyMultiPhoneSupportStatusChange() throws Exception {
        mEventProducer.notifyMultiPhoneSupportStatusChange(false);
    }

    @Test
    public void test_notifyDownloadStateChanged() throws Exception {
        mEventProducer.notifyDownloadStateChanged("deviceId", 0);
    }

    @Test
    public void test_notifyDevicePhoneNumber() throws Exception {
        mEventProducer.notifyDevicePhoneNumber("deviceId", "phoneNumber");
    }

    /**
     * @brief Testcase for test NotifyDownloadPhoneBookSize
     */
    @Test
    public void test_notifyDownloadPhoneBookSize() throws Exception {
        mEventProducer.notifyDownloadPhoneBookSize("5C:F7:E6:A4:8C:D6", "SIM/telecom/pb.vcf",6);
    }

    @Test
    public void test_notifySortedDeviceListChanged() throws Exception {
        mEventProducer.notifySortedDeviceListChanged(new ArrayList<String>(Arrays.asList("String")));
    }

    @Test
    public void test_notifySortedDeviceListChangedNull() throws Exception {
        mEventProducer.notifySortedDeviceListChanged(null);
    }

    @Test
    public void test_notifyPairingStatus() throws Exception {
        mEventProducer.notifyPairingStatus(0, new DeviceData(null, null, Arrays.<String>asList(
                "String")));
    }

    @Test
    public void test_notifyPairedDeviceListChanged() throws Exception {
        mEventProducer.notifyPairedDeviceListChanged();
    }

    @Test
    public void test_notifyDeviceDataStatus() throws Exception {
        mEventProducer.notifyDeviceDataStatus(new DeviceData());
    }

    @Test
    public void test_notifySupportedProfilesChanged() throws Exception {
        mEventProducer.notifySupportedProfilesChanged(new DeviceData());
    }

    @Test
    public void test_notifyFavoriteDeviceListChanged() throws Exception {
        List<String> list=new ArrayList<String>();
        //Adding elements in the List
        list.add("Mango");
        list.add("Apple");
        list.add("Banana");
        list.add("Grapes");
        mEventProducer.notifyFavoriteDeviceListChanged(list);
    }

    @Test
    public void test_notifyHfpConnectionStateChanged() throws Exception {
        mEventProducer.notifyHfpConnectionStateChanged(mock(BluetoothDevice.class), 0);
    }

    @Test
    public void test_notifyA2dpConnectionStateChanged() throws Exception {
        mEventProducer.notifyA2dpConnectionStateChanged(mock(BluetoothDevice.class), 0);
    }

    @Test
    public void test_notifyAvrcpConnectionStateChanged() throws Exception {
        mEventProducer.notifyAvrcpConnectionStateChanged(mock(BluetoothDevice.class), 0);
    }

    @Test
    public void test_notifyPbapConnectionStateChanged() throws Exception {
        mEventProducer.notifyPbapConnectionStateChanged(mock(BluetoothDevice.class), 0);
    }

    @Test
    public void test_updateAddDeviceButtonState() throws Exception {
        mEventProducer.updateAddDeviceButtonState(false);
    }

    @Test
    public void test_notifyPairRequest() throws Exception {
        mEventProducer.notifyPairRequest(0, new DeviceData(null, null, Arrays.<String>asList(
                "String")));
    }

    @Test
    public void test_notifyGlobalDndStatusChanged() throws Exception {
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        PackageManager packageManager = mock(PackageManager.class);
        ResolveInfo resolveInfo = ShadowResolveInfo.newResolveInfo("com.m ", "com.m ", "com.m ");
        resolveInfoList.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(any(), anyInt())).thenReturn(resolveInfoList);

        when(mContext.getPackageManager()).thenReturn(packageManager);

        mEventProducer.notifyGlobalDndStatusChanged(true,true);
    }

    @Test
    public void test_notifyDeviceDeletion() throws Exception {
        mEventProducer.notifyDeviceDeletion("deviceId", true, new DeviceData(null, null,
                Arrays.<String>asList("String")));
    }

    @Test
    public void test_broadCastDndProjectionStatusToHmi() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        Intent intent = mock(Intent.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        when(mock(Context.class).getPackageManager()).thenReturn(mock(PackageManager.class));
        mEventProducer.broadCastDndProjectionStatusToHmi(true, true);
    }

    @Test
    public void test_notifyProjectionProfileDisconnected() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.notifyProjectionProfileDisconnected(0, new DeviceData("deviceData", "deviceid",
                Arrays.<String>asList("String")));
//        mEventProducer.notifyProjectionProfileDisconnected(0, null);
    }

    @Test
    public void test_sendPreviousConnectionLostPopup() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.sendPreviousConnectionLostPopup("deviceName","deviceid",
                "disName");
    }

    @Test
    public void test_sendTechnicalErrorPopUp() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.sendTechnicalErrorPopUp("deviceName", "deviceId");
    }

    @Test
    public void test_handleBroadCastCallbacks() throws Exception {

        Method privateMethod = null;
        privateMethod = EventProducer.class.getDeclaredMethod("handleBroadCastCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);

        Bundle mBundle= mock(Bundle.class);

        setPrivateField("mCallbacks",mCallbacks);



        when(mCallbacks.beginBroadcast()).thenReturn(2);

//        mCallbacks.getBroadcastItem(1);
        when(mCallbacks.getBroadcastItem(anyInt())).thenReturn(mock(IDeviceManagerCallbacks.class));
        for (int i = 0; i < 41; i++) {
            try {
                privateMethod.invoke(mEventProducer, i, mBundle);
                mEventProducer.handleBroadCastCallbacks(0, mBundle);
            }
            catch (Exception ex){

            }}


        privateMethod.invoke(mEventProducer, 2, mBundle);

//        mEventProducer.handleBroadCastCallbacks(1, mBundle);

    }

    @Test
    public void test_handleBroadCastMediaCallbacks() throws Exception {

        Method privateMethod = null;
        privateMethod = EventProducer.class.getDeclaredMethod("handleBroadCastMediaCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);

        Bundle mBundle= mock(Bundle.class);

        setPrivateField("mMediaCallbacks",mMediaCallbacks);
        when(mMediaCallbacks.beginBroadcast()).thenReturn(2);

        mMediaCallbacks.getBroadcastItem(1);
//       PowerMockito.doNothing().when(mMediaCallbacks)
//               .getBroadcastItem(anyInt()).notifyProfileStatusChanged(anyString(),anyInt(), anyInt());


        for (int i = 0; i < 21; i++) {
            try {
                privateMethod.invoke(mEventProducer, i, mBundle);
                mEventProducer.handleBroadCastMediaCallbacks(0, mBundle);
            }
            catch (Exception ex){

            }
        }
        mEventProducer.handleBroadCastMediaCallbacks(0, null);
    }

    @Test
    public void test_handleShortcutDeviceConnectionCallbacks_null() throws Exception {

        Method privateMethod = null;
        privateMethod = EventProducer.class.getDeclaredMethod("handleShortcutDeviceConnectionCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        when(mConnectionCallbacks.beginBroadcast()).thenReturn(1);
        setPrivateField("mConnectionCallbacks",mConnectionCallbacks);
        Bundle bundle = new Bundle();
        bundle.putParcelable(DeviceServiceConstants.KEY_USB_DETACHED, new DeviceData(null, null, Arrays.<String>asList(
                "String")));        IDeviceManagerConnectionCallbacks deviceManagerConnectionCallbacks=mock(IDeviceManagerConnectionCallbacks.class);
        when(mConnectionCallbacks.getBroadcastItem(anyInt())).thenReturn(deviceManagerConnectionCallbacks);
        mEventProducer.handleShortcutDeviceConnectionCallbacks(0, null);
        mEventProducer.handleShortcutDeviceConnectionCallbacks(7, bundle);
        mEventProducer.handleShortcutDeviceConnectionCallbacks(13, bundle);
        mEventProducer.handleShortcutDeviceConnectionCallbacks(14, bundle);
        mEventProducer.handleShortcutDeviceConnectionCallbacks(15, bundle);
        mEventProducer.handleShortcutDeviceConnectionCallbacks(20, bundle);


        for ( int i = 0; i < 21; i++) {
            mEventProducer.handleShortcutDeviceConnectionCallbacks(i, bundle);

        }

    }



    public void test_handleShortcutDeviceConnectionCallbacksbundle_notnull() throws Exception {

        Method privateMethod = null;
        privateMethod = EventProducer.class.getDeclaredMethod("handleShortcutDeviceConnectionCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        when(mConnectionCallbacks.beginBroadcast()).thenReturn(1);
        setPrivateField("mConnectionCallbacks",mConnectionCallbacks);
        Bundle bundle=mock(Bundle.class);
        IDeviceManagerConnectionCallbacks deviceManagerConnectionCallbacks=mock(IDeviceManagerConnectionCallbacks.class);
        when(mConnectionCallbacks.getBroadcastItem(anyInt())).thenReturn(deviceManagerConnectionCallbacks);
        for (int i = 7; i < 20; i++) {
            try {
                privateMethod.invoke(mEventProducer, i, bundle);
            }
            catch (Exception ex){

            }
        }
    }

    @Test
    public void test_handleBroadCastVehicleCallbacks() throws Exception {

        Method privateMethod = null;
        privateMethod = EventProducer.class.getDeclaredMethod("handleBroadCastVehicleCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        when(mVehicleCallbacks.beginBroadcast()).thenReturn(1);
        setPrivateField("mVehicleCallbacks",mVehicleCallbacks);
//        Bundle bundle=mock(Bundle.class);
        IDeviceManagerVehicleCallbacks deviceManagerVehicleCallbacks=mock(IDeviceManagerVehicleCallbacks.class);
        when(mVehicleCallbacks.getBroadcastItem(anyInt())).thenReturn(deviceManagerVehicleCallbacks);
        Bundle bundle = new Bundle();
        bundle.putParcelable(DeviceServiceConstants.KEY_USB_DETACHED, new DeviceData(null, null, Arrays.<String>asList(
                "String")));

        for (int i = 0; i < 12; i++) {
            mEventProducer.handleBroadCastVehicleCallbacks(i, bundle);

        }


    }

    @Test
    public void test_handleBroadCastTbmCallbacks() throws Exception {
//        RemoteCallbackList<ITbmDeviceManagerCallBacks> mTbmCallbacks
//                = new RemoteCallbackList<>();
//        when(mTbmCallbacks.beginBroadcast()).thenReturn(1);
        mEventProducer.handleBroadCastTbmCallbacks(0, null);
    }

    @Test
    public void test_registerCallbacks() throws Exception {
        RemoteCallbackList<ITbmDeviceManagerCallBacks> mTbmCallbacks
                =  mock(RemoteCallbackList.class);
        setPrivateField("mCallbacks", mTbmCallbacks);
        mEventProducer.registerCallbacks(null);
    }

    @Test
    public void test_unregisterCallbacks() throws Exception {
        mEventProducer.unregisterCallbacks(mock(IDeviceManagerCallbacks.class));
    }

    @Test
    public void test_registerMediaCallbacks() throws Exception {
        RemoteCallbackList<IDeviceManagerMediaCallbacks> mMediaCallbacks
                = mock(RemoteCallbackList.class);
        setPrivateField("mMediaCallbacks",mMediaCallbacks);
        mEventProducer.registerMediaCallbacks(mock(IDeviceManagerMediaCallbacks.class));
    }

    @Test
    public void test_unregisterMediaCallbacks() throws Exception {

        mEventProducer.unregisterMediaCallbacks(mock(IDeviceManagerMediaCallbacks.class));
    }

    @Test
    public void test_registerVehicleCallbacks() throws Exception {
        setPrivateField("mVehicleCallbacks", mVehicleCallbacks);
        mEventProducer.registerVehicleCallbacks(mock(IDeviceManagerVehicleCallbacks.class));
    }

    @Test
    public void test_unregisterVehicleCallbacks() throws Exception {
        mEventProducer.unregisterVehicleCallbacks(mock(IDeviceManagerVehicleCallbacks.class));
    }

    @Test
    public void test_registerDeviceConnectionCallbacks() throws Exception {
        IDeviceManagerConnectionCallbacks iDCC;
        iDCC = Mockito.mock(IDeviceManagerConnectionCallbacks.class);


        setPrivateField("mConnectionCallbacks", mConnectionCallbacks);
//        when(mConnectionCallbacks.register(iDCC)).getMock();
        mEventProducer.registerDeviceConnectionCallbacks(null);
    }

    @Test
    public void test_unregisterDeviceConnectionCallbacks() throws Exception {
        mEventProducer.unregisterDeviceConnectionCallbacks(mock(IDeviceManagerConnectionCallbacks.class));
    }

    @Test
    public void test_registerProjectionCallbacks() throws Exception {
        setPrivateField("mProjectionCallbacks", mProjectionCallbacks);
        mEventProducer.registerProjectionCallbacks(mock(IProjectionDeviceManagerCallbacks.class));
    }

    @Test
    public void test_unregisterProjectionCallbacks() throws Exception {
        mEventProducer.unregisterProjectionCallbacks(mock(IProjectionDeviceManagerCallbacks.class));
    }

    @Test
    public void test_registerTbmDeviceManagerCallbacks() throws Exception {
        RemoteCallbackList<ITbmDeviceManagerCallBacks> mTbmCallbacks
                =  mock(RemoteCallbackList.class);
        setPrivateField("mTbmCallbacks", mTbmCallbacks);
//        mTbmCallbacks.register(mock(ITbmDeviceManagerCallBacks.class));;

        mEventProducer.registerTbmDeviceManagerCallbacks(mock(ITbmDeviceManagerCallBacks.class));
    }

    @Test
    public void test_unregisterTbmDeviceManagerCallbacks() throws Exception {
        mEventProducer.unregisterTbmDeviceManagerCallbacks(mock(ITbmDeviceManagerCallBacks.class));
    }

    @Test
    public void test_notifyProjectionScreenShowing() throws Exception {
        mEventProducer.notifyProjectionScreenShowing(true);
    }

    @Test
    public void test_notifyCarLifeConnectingScreenShowing() throws Exception {
        mEventProducer.notifyCarLifeConnectingScreenShowing(true);
    }

    @Test
    public void test_notifyActivePhoneChanged() throws Exception {
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        PackageManager packageManager = mock(PackageManager.class);
        ResolveInfo resolveInfo = ShadowResolveInfo.newResolveInfo("com.m ", "com.m ", "com.m ");
        resolveInfoList.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(any(), anyInt())).thenReturn(resolveInfoList);

        when(mContext.getPackageManager()).thenReturn(packageManager);

        mEventProducer.notifyActivePhoneChanged("activePhone");
    }

    @Test
    public void test_notifyActivePhoneChangedToAlexa() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.notifyActivePhoneChangeToAlexa("activePhone");
    }

    @Test
    public void test_notifyActivePhoneChangedToAlexaWithID() throws Exception {
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        PackageManager packageManager = mock(PackageManager.class);
        ResolveInfo resolveInfo = ShadowResolveInfo.newResolveInfo("com.m ", "com.m ", "com.m ");
        resolveInfoList.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(any(), anyInt())).thenReturn(resolveInfoList);

        when(mContext.getPackageManager()).thenReturn(packageManager);
        mEventProducer.notifyActivePhoneChangeToAlexa(mConnectionPolicyManager.getActivePhone());
    }

    @Test
    public void test_notifyDeviceUnAvailablePopup() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.notifyDeviceUnAvailablePopup();
    }

    @Test
    public void test_notifyTbmCallStatusChanged() throws Exception {
        mEventProducer.notifyTbmCallStatusChanged(0);
    }

    @Test
    public void test_sendBroadcastToHmi() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.sendBroadcastToHmi();
    }

    @Test
    public void test_notifyTbmFunctionNotAvailablePopup() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.notifyTbmFunctionNotAvailablePopup(1,2);
        mEventProducer.notifyTbmFunctionNotAvailablePopup(2,2);
        mEventProducer.notifyTbmFunctionNotAvailablePopup(91,2);
    }

    /**
     * @brief Test case for NotifyCarLifeRequestStatusToHmi
     */
    @Test
    public void test_notifyCarLifeRequestStatusToHmi() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.notifyCarLifeRequestStatusToHmi();
    }

    /**
     * @brief Test case for notifySiriSatusChange
     */
    @Test
    public void test_notifySiriSatusChange()throws Exception{
        mEventProducer.notifySiriSatusChange(true);

    }

    /**
     * @brief Test case for notifyActiveCallInProgress
     */
    @Test
    public void test_notifyActiveCallInProgress()throws Exception{
        mEventProducer.notifyActiveCallInProgress();

    }

    /**
     * @brief Test case for sendMaxPairedDevicePopup
     */
    @Test
    public void test_sendMaxPairedDevicePopup()throws Exception{
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.sendMaxPairedDevicePopup("devicename","lused","newdiceid",true);

    }

    /**
     * @brief Test case for checkAndSendConnectingBroadcastToHmi
     */
    @Test
    public void test_checkAndSendConnectingBroadcastToHmi()throws Exception{
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.checkAndSendConnectingBroadcastToHmi(3,"deviid");
    }

    /**
     * @brief Test case to test broadCastMenuBarHighlight
     */
    @Test
    public void test_broadCastMenuBarHighlight() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.broadCastMenuBarHighlight("com.mea.meaa.launcher");
    }

    /**
     * @brief Test case to test notifyMenuBarHighlight
     */
    @Test
    public void test_notifyMenuBarHighlight() throws Exception {
        mEventProducer.notifyMenuBarHighlight("com.mea.meaa.launcher");
    }

    /**
     * @brief Test case to test updateGlobalDndUponPerDevice
     */
    @Test
    public void test_updateGlobalDndUponPerDevice() throws Exception {
        mEventProducer.updateGlobalDndUponPerDevice();
    }

    /**
     * @brief Test case to test broadcastPackageNameToHmi
     */
    @Test
    public void test_broadcastPackageNameToHmi() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        mEventProducer.broadcastPackageNameToHmi("topActivity");
    }

    /**
     * @brief Test case to test notifyHeadUnitName
     */
    @Test
    public void test_notifyHeadUnitName() throws Exception {
        mEventProducer.notifyHeadUnitName("huName");
    }

    /**
     * @brief Test case to test notifyPackageNameOnTopActivityChange
     */
    @Test
    public void test_notifyPackageNameOnTopActivityChange() throws Exception {
        mEventProducer.notifyPackageNameOnTopActivityChange("packageName");
    }

    /**
     * @brief Test case to test notifyBondBondedToHmi
     */
    @Test
    public void test_notifyBondBondedToHmi() throws Exception {
        mEventProducer.notifyBondBondedToHmi("deviceId");
    }

    @Test
    public void test_broadCastProjectionCallbacks() throws Exception{
        RemoteCallbackList<IDeviceManagerMediaCallbacks> mMediaCallbacks
                = mock(RemoteCallbackList.class);
        mMediaCallbacks.register(mock(IDeviceManagerMediaCallbacks.class));
        setPrivateField("mMediaCallbacks", mMediaCallbacks);

        mEventProducer = new EventProducer(mock(Context.class), mock(Handler.class));
        mEventProducer.handleBroadCastMediaCallbacks(1, mock(Bundle.class));
    }
}