/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.NOTIFY_CONNECTION_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

import android.annotation.NonNull;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiManager;
import android.os.Message;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListenerAdapter;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.statemachine.ActionConsumer;
import com.mitsubishielectric.ahu.efw.cms.statemachine.CompositeTransitionAction;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionAction;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionDeviceCapability;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class SmActionProviderTest extends BaseLogCompareTest {

    private SmActionProvider mSmActionProvider;

    public void testGetOpposite() {
        assertEquals(TransitionAction.ACT_NOP, TransitionAction.ACT_GOTO.getOpposite());
    }

    public void testFindActionByName() {
        assertNull(TransitionAction.findActionByName("test"));

    }

    public void testFindActionByNameIfValueIsNull() {
        assertNull(TransitionAction.findActionByName(null));
    }

    public void testDisactiveCapWithInvalidCapability() {
        assertFalse(TransitionAction
                .ACT_DISACTIVE_CAP
                .getActionConsumer(-1)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testActiveCap() {
        assertFalse(TransitionAction
                .ACT_ACTIVE_CAP
                .getActionConsumer(-1)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testActionIf() {
        assertNull(TransitionAction.ACT_IF.getActionConsumer(1));
        assertNull(TransitionAction.ACT_IF.getActionConsumer(0));
        assertNull(TransitionAction.ACT_IF.getActionConsumer(-1));
    }

    public void testActionUnless() {
        assertNull(TransitionAction.ACT_UNLESS.getActionConsumer(1));
        assertNull(TransitionAction.ACT_UNLESS.getActionConsumer(0));
        assertNull(TransitionAction.ACT_UNLESS.getActionConsumer(-1));
    }

    public void testWaitUsbDevice() throws Exception {
        DeviceInformation device = getService().createDevice();
        device.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        mSmActionProvider = new SmActionProvider(getService(), getCallbackManager(), getContext());

        ConnectionManagementServiceImplTest.Ref<Boolean> result =
                new ConnectionManagementServiceImplTest.Ref<>(false);
        Semaphore s = new Semaphore(1);
        s.acquire(1);
        new Thread(() -> {
            result.set(mSmActionProvider.waitForUsbAction(0));
            s.release(1);
        }).start();

        Intent usbAttach = new Intent(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        getActionReceiver().onReceive(getContext(), usbAttach);
        s.tryAcquire(3, TimeUnit.SECONDS);

        assertTrue(result.get());
    }

    public void testGenerationFail() {
        getService().createDevice();
        assertFalse(
                TransitionAction.ACT_FAIL
                        .getActionConsumer(0)
                        .run(mSmActionProvider, createMessage(0))
        );
    }

    public void testGenerationFailIfDeviceInfoIsNull() throws IOException {
        assertFalse(
                TransitionAction.ACT_FAIL
                        .getActionConsumer(0)
                        .run(mSmActionProvider, createMessage(0))
        );
    }

    public void testNotify() {
        getService().createDevice();
        assertTrue(
                TransitionAction
                        .ACT_NOTIFY.getActionConsumer(0)
                        .run(mSmActionProvider, createMessage(0)));
    }

    public void testNotifyIfDeviceInfoIsNull() {
        assertFalse(
                TransitionAction
                        .ACT_NOTIFY.getActionConsumer(0)
                        .run(mSmActionProvider, createMessage(0)));
    }

    public void testGoto() {
        getService().createDevice();
        assertTrue(TransitionAction
                .ACT_GOTO
                .getActionConsumer(
                        TransitionState
                                .STARTED_ANDROID_AUTO.ordinal()
                ).run(mSmActionProvider, createMessage(0)));
    }

    public void testGotoIfDeviceIsNull() {
        assertFalse(TransitionAction
                .ACT_GOTO
                .getActionConsumer(
                        TransitionState
                                .STARTED_ANDROID_AUTO.ordinal()
                ).run(mSmActionProvider, createMessage(0)));
    }

    public void testGotoIfStateInvalid() {
        getService().createDevice();
        assertFalse(TransitionAction
                .ACT_GOTO
                .getActionConsumer(-1).run(mSmActionProvider, createMessage(0)));
    }

    public void testNop() {
        DeviceInformation info = getService().createDevice();
        info.setName("testName");
        info.setExtraData(DeviceInfoKey.BT_ADDRESS, "00:00:00:01");
        info.setConnected(ConnectionMethodKey.CONN_USB);
        info.setState(TransitionState.CONNECTED_USB.toString());
        info.setCapabilityState(CAP_ANDROIDAUTO, DeviceInformation.DeviceCapabilityState.ACTIVE);

        assertTrue(TransitionAction
                .ACT_NOP.getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));

        assertEquals(0, info.getId());
        assertEquals("testName", info.getName());
        assertEquals("00:00:00:01", info.getExtraData(DeviceInfoKey.BT_ADDRESS));
        assertTrue(info.getConnected().contains(ConnectionMethodKey.CONN_USB));
        assertEquals(TransitionState.CONNECTED_USB.toString(), info.getState());
        assertEquals(DeviceInformation
                .DeviceCapabilityState
                .ACTIVE, info.getCapabilityState(CAP_ANDROIDAUTO));
    }

    public void testStopProjectionApReturnsFalse() {
        assertFalse(TransitionAction
                .ACT_STOP_PROJECTION_AP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testStopProjectionApIfWifiManagerIsNull() {
        Mockito.doAnswer(i -> null).when(getContext()).getSystemService(Context.WIFI_SERVICE);
        assertFalse(TransitionAction
                .ACT_STOP_PROJECTION_AP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testStopProjectionApReturnsTrue() {
        WifiManager wifiManager = mock(WifiManager.class);
        Mockito.when(wifiManager.stopSoftAp()).thenReturn(true);

        Mockito.doAnswer(i -> wifiManager).when(getContext()).getSystemService(
                Context.WIFI_SERVICE);
        assertTrue(TransitionAction
                .ACT_STOP_PROJECTION_AP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisableWifiClientModeReturnsFalse() {
        WifiManager wifiManager = mock(WifiManager.class);
        Mockito.when(wifiManager.setWifiEnabled(true)).thenReturn(true);
        Mockito.doAnswer(i -> wifiManager).when(getContext()).getSystemService(
                Context.WIFI_SERVICE);
        assertFalse(
                TransitionAction
                        .ACT_DISABLE_WIFI_CLIENT_MODE
                        .getActionConsumer(0)
                        .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisableWifiClientModeReturnsTrue() {
        WifiManager wifiManager = mock(WifiManager.class);
        Mockito.when(wifiManager.setWifiEnabled(false)).thenReturn(true);
        Mockito.doAnswer(i -> wifiManager).when(getContext()).getSystemService(
                Context.WIFI_SERVICE);
        assertTrue(
                TransitionAction
                        .ACT_DISABLE_WIFI_CLIENT_MODE
                        .getActionConsumer(0)
                        .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisableWifiClientModeIfWifiManagerIsNull() {
        Mockito.doAnswer(i -> null).when(getContext()).getSystemService(Context.WIFI_SERVICE);
        assertFalse(
                TransitionAction
                        .ACT_DISABLE_WIFI_CLIENT_MODE
                        .getActionConsumer(0)
                        .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisableWifiClientModeIfWifiManagerReturnsTrue() {
        WifiManager wifiManager = mock(WifiManager.class);
        Mockito.when(wifiManager.setWifiEnabled(false)).thenReturn(true);

        Mockito.doAnswer(i -> wifiManager).when(getContext()).getSystemService(
                Context.WIFI_SERVICE);
        assertTrue(
                TransitionAction
                        .ACT_DISABLE_WIFI_CLIENT_MODE
                        .getActionConsumer(0)
                        .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisconnectA2dpIfDeviceDoesNotContainBtMac() {
        getService().createDevice();
        TransitionAction.ACT_DISCONNECT_A2DP.getActionConsumer(0).run(mSmActionProvider,
                createMessage(0));
        assertFalse(TransitionAction
                .ACT_DISCONNECT_A2DP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisconnectA2dpIfDeviceIsNotConnected() {
        DeviceInformation info = getService().createDevice();
        info.setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "DE:ED:AD:01:55:AC");
        assertTrue(TransitionAction
                .ACT_DISCONNECT_A2DP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisconnectA2dpIfDeviceIsConnected() {
        BluetoothDevice device = new BluetoothDevice("DE:ED:AD:01:55:AC");
        setConnectedDevices(device, BluetoothProfile.A2DP_SINK, true);
        getService().addBtDevice(device.getName(), device.getAddress());

        assertTrue(TransitionAction
                .ACT_DISCONNECT_A2DP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisconnectA2dpIfDeviceInfoIsNull() {
        assertFalse(TransitionAction
                .ACT_DISCONNECT_A2DP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisconnectedA2dpIfMacAddressIsNotValid() {
        DeviceInformation info = getService().createDevice();
        info.setExtraData(DeviceInfoKey.BT_ADDRESS, "00:00:00:01");
        assertFalse(TransitionAction
                .ACT_DISCONNECT_A2DP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
        ;
    }

    public void testDisconnectHfp() {
        getService().createDevice();
        assertFalse(TransitionAction
                .ACT_DISCONNECT_HFP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisconnectHfpWithNotEmptyBtAddress() {
        DeviceInformation info = getService().createDevice();
        info.setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "DE:ED:AD:01:55:AC");
        assertTrue(TransitionAction
                .ACT_DISCONNECT_HFP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisconnectHfpWithNotEmptyBtAddressReturnsTrue() {
        BluetoothProfileListenerAdapter btProfileAdapter = getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter();
        btProfileAdapter.listenProfiles(getContext());
        BluetoothDevice device = new BluetoothDevice("DE:ED:AD:01:55:AC");
        setConnectedDevices(device, BluetoothProfile.HEADSET_CLIENT, true);
        getService().addBtDevice(device.getName(), device.getAddress());

        assertTrue(TransitionAction
                .ACT_DISCONNECT_HFP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisconnectHfpIfDeviceInfoIsNull() {
        assertFalse(TransitionAction
                .ACT_DISCONNECT_HFP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testDisconnectedHfpIfMacAddressIsNotValid() {
        DeviceInformation info = getService().createDevice();
        info.setExtraData(DeviceInfoKey.BT_ADDRESS, "00:00:00:01");
        assertFalse(TransitionAction
                .ACT_DISCONNECT_HFP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testActionConsumerRevertReturnsValueByDefault() {
        assertTrue(TransitionAction.ACT_NOP.getActionConsumer(0).revert(mSmActionProvider,
                createMessage(0)));
    }

    public void testCompositeTransitionActionRevertReturnsTrue() {
        DeviceInformation info = getService().createDevice();
        List<ActionConsumer> actions = new ArrayList<>();
        final int capabilityOrdinal = 9;
        actions.add(TransitionAction.ACT_ACTIVE_CAP.getActionConsumer(capabilityOrdinal));
        ActionConsumer compositeAction = new CompositeTransitionAction(actions);
        assertTrue(compositeAction.run(mSmActionProvider, createMessage(info.getId())));
        String capability = TransitionDeviceCapability.findByOrdinal(
                capabilityOrdinal).getRepresentation();
        assertEquals(DeviceInformation.DeviceCapabilityState.ACTIVE,
                info.getCapabilityState(capability));
        assertTrue(compositeAction.revert(mSmActionProvider, createMessage(info.getId())));
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability));
    }

    public void testCompositeTransitionActionRevertReturnsFalse() {
        DeviceInformation info = getService().createDevice();
        List<ActionConsumer> actions = new ArrayList<>();
        final int capabilityOrdinal = 9;
        actions.add(TransitionAction.ACT_ACTIVE_CAP.getActionConsumer(capabilityOrdinal));
        ActionConsumer compositeAction = new CompositeTransitionAction(actions);
        assertTrue(compositeAction.run(mSmActionProvider, createMessage(info.getId())));
        String capability = TransitionDeviceCapability.findByOrdinal(
                capabilityOrdinal).getRepresentation();
        assertEquals(DeviceInformation.DeviceCapabilityState.ACTIVE,
                info.getCapabilityState(capability));
        assertFalse(compositeAction.revert(mSmActionProvider, createMessage(INVALID_DEVICE_ID)));
        assertEquals(DeviceInformation.DeviceCapabilityState.ACTIVE,
                info.getCapabilityState(capability));
    }

    public void testTransitionDeviceCapabilityFindEventByOrdinalReturnsNull() {
        assertNull(TransitionDeviceCapability.findByOrdinal(-1));
        assertNull(TransitionDeviceCapability.findByOrdinal(
                TransitionDeviceCapability.values().length + 1));
    }

    public void testTransactionActionRejectA2DP() {
        getService().createDevice();
        assertTrue(TransitionAction
                .ACT_REJECT_A2DP
                .getActionConsumer(0)
                .run(mSmActionProvider, createMessage(0)));
    }

    public void testCheckUsbStateIfDeviceIsDetached() {
        DeviceInformation di = mock(DeviceInformation.class);

        DeviceInformationManager deviceManager = mock(DeviceInformationManager.class);
        doAnswer(i -> di).when(deviceManager).getDeviceInformation(eq(0));

        ConnectionManagementService ctx = mock(ConnectionManagementService.class);
        doAnswer(i -> deviceManager).when(ctx).getLocalService(IDeviceInfoManager.class);

        ConnectionManagementServiceImpl sm = mock(ConnectionManagementServiceImpl.class);
        doAnswer(i -> sm).when(ctx).getLocalService(IStateMachine.class);

        ICallbackManager cbm = mock(ICallbackManager.class);
        doAnswer(i -> cbm).when(ctx).getLocalService(eq(ICallbackManager.class));

        doAnswer(i -> {
            ((LocalCmsCallback) i.getArgument(2)).onFinish(SUCCESS_STATUS);
            return null;
        })
                .when(sm)
                .requestAction(anyInt(), any(), any());

        SmActionProvider smActionProvider = new SmActionProvider(sm,
                getCallbackManager(),
                ctx);
        ActionConsumer action = TransitionAction.ACT_CHECK_USB_STATE.getActionConsumer(0);

        assertFalse(action.run(smActionProvider, createMessage(0)));
        Mockito.verify(sm, ONCE)
                .requestAction(eq(0), eq(TransitionEvent.EV_DISCONNECT_USB), any());
        Mockito.verify(cbm, ONCE)
                .changedDeviceStatus(eq(0), eq(NOTIFY_CONNECTION_STATUS_CHANGED), any());
    }

    public void testCheckUsbStateIfDeviceIsAttached() {
        DeviceInformation di = mock(DeviceInformation.class);

        DeviceInformationManager deviceManager = mock(DeviceInformationManager.class);
        doAnswer(i -> di).when(deviceManager).getDeviceInformation(eq(0));

        ConnectionManagementService ctx = mock(ConnectionManagementService.class);
        doAnswer(i -> deviceManager).when(ctx).getLocalService(IDeviceInfoManager.class);

        ConnectionManagementServiceImpl sm = mock(ConnectionManagementServiceImpl.class);
        doAnswer(i -> sm).when(ctx).getLocalService(IStateMachine.class);

        doAnswer(i -> mock(UsbDevice.class)).when(sm).getUsbDeviceById(eq(0));

        SmActionProvider smActionProvider = new SmActionProvider(sm,
                getCallbackManager(),
                ctx);
        ActionConsumer action = TransitionAction.ACT_CHECK_USB_STATE.getActionConsumer(0);

        assertTrue(action.run(smActionProvider, createMessage(0)));
        Mockito.verify(sm, never())
                .requestAction(anyInt(), any(), any());
    }

    @NonNull
    private Message createMessage(int arg1) {
        Message message = new Message();
        message.arg1 = arg1;
        return message;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mSmActionProvider = new SmActionProvider(getService(),
                getCallbackManager(),
                getContext());
    }
}
