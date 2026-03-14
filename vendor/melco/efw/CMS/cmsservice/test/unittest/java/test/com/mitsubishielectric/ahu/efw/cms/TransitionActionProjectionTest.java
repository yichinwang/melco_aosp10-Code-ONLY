package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_USB_IPOD;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;

import android.os.Message;

import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionAction;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;

import static org.mockito.ArgumentMatchers.eq;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class TransitionActionProjectionTest extends BaseLogCompareTest {

    private SmActionProvider mSmActionProvider;

    private ConnectionManagementServiceImplTest.Ref<DeviceMirrorDevice> mConnectResult;
    private Semaphore mLock = new Semaphore(1);

    public void testStartCarPlay() throws InterruptedException {
        setupEnvironment(CAP_CARPLAY);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).connect(Mockito.any(DeviceMirrorDevice.class), Mockito.anyInt());

        startNewThread( TransitionAction.ACT_START_CARPLAY);
        sleepThread();
        checkResult();
    }

    public void testStartCarPlayAuto() throws InterruptedException  {
        setupEnvironment(CAP_CARPLAY);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).connect(Mockito.any(DeviceMirrorDevice.class), Mockito.anyInt());

        startNewThread( TransitionAction.ACT_START_CARPLAY_AUTO);
        sleepThread();
        checkResult();
    }

    public void testStopCarPlayAuto() throws InterruptedException  {
        setupEnvironment(CAP_CARPLAY);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
           setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).disconnect(Mockito.any(DeviceMirrorDevice.class));

        startNewThread( TransitionAction.ACT_STOP_CARPLAY);
        sleepThread();
        checkResult();
        checkState(CAP_CARPLAY);
    }

    public void testStartWifiCarPlay() throws InterruptedException  {
        setupEnvironment(CAP_WIFI_CARPLAY);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager())
                .listenForWirelessDevice(Mockito.any(DeviceMirrorDevice.class),
                        Mockito.anyInt(),
                        eq(DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA));

        startNewThread(TransitionAction.ACT_START_WIFI_CARPLAY);
        sleepThread();
        checkResult();
    }

    public void testStartWifiCarPlayAuto() throws InterruptedException  {
        setupEnvironment(CAP_WIFI_CARPLAY);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager())
                .listenForWirelessDevice(Mockito.any(DeviceMirrorDevice.class),
                        Mockito.anyInt(),
                        eq(DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA));

        startNewThread(TransitionAction.ACT_START_WIFI_CARPLAY_AUTO);
        sleepThread();
        checkResult();
    }

    public void testStopWifiCarPlay() throws InterruptedException  {
        setupEnvironment(CAP_WIFI_CARPLAY);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).disconnect(Mockito.any(DeviceMirrorDevice.class));

        startNewThread(TransitionAction.ACT_STOP_WIFI_CARPLAY);
        sleepThread();
        checkResult();
        checkState(CAP_WIFI_CARPLAY);
    }

    public void testStartCarLife() throws InterruptedException {
        getService().createDevice();
        getService().createDevice();
        getService().setCapability(0, CAP_CARLIFE);
        assertTrue(getService().getDeviceInformation(0).getCapabilities().contains(CAP_CARLIFE));
        assertFalse(getService().getDeviceInformation(1).getCapabilities().contains(CAP_CARLIFE));

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).connect(Mockito.any(DeviceMirrorDevice.class), Mockito.anyInt());

        Message message = new Message();
        message.arg1 = 0;
        mLock.acquire(1);
        new Thread(() -> TransitionAction.ACT_START_CARLIFE
                .getActionConsumer(0)
                .run(mSmActionProvider, message)).start();
        sleepThread();

        DeviceMirrorDevice deviceMirrorDevice = mConnectResult.get();
        assertNotNull(deviceMirrorDevice);
        assertEquals(0, deviceMirrorDevice.getDeviceId());
    }

    public void testStartCarLifeAuto() throws InterruptedException {
        setupEnvironment(CAP_CARLIFE);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).connect(Mockito.any(DeviceMirrorDevice.class), Mockito.anyInt());

        startNewThread(TransitionAction.ACT_START_CARLIFE_AUTO);
        sleepThread();
        checkResult();
    }

    public void testStopCarLifeAuto() throws InterruptedException {
        setupEnvironment(CAP_CARLIFE);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).disconnect(Mockito.any(DeviceMirrorDevice.class));

        startNewThread(TransitionAction.ACT_STOP_CARLIFE);
        sleepThread();
        checkResult();
        checkState(CAP_CARLIFE);
    }

    public void testStartAndroidAutoAuto() throws InterruptedException  {
        setupEnvironment(CAP_ANDROIDAUTO);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).connect(Mockito.any(DeviceMirrorDevice.class), Mockito.anyInt());

        startNewThread(TransitionAction.ACT_START_ANDROID_AUTO_AUTO);
        sleepThread();
        checkResult();
    }

    public void testStartWifiAndroidAuto() throws InterruptedException  {
        setupEnvironment(CAP_WIFI_ANDROIDAUTO);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager())
                .listenForWirelessDevice(Mockito.any(DeviceMirrorDevice.class),
                        Mockito.anyInt(),
                        eq(DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA));

        startNewThread(TransitionAction.ACT_START_WIFI_ANDROID_AUTO);

        sleepThread();
        checkResult();
    }

    public void testStartWifiAndroidAutoAuto() throws InterruptedException  {
        setupEnvironment(CAP_WIFI_ANDROIDAUTO);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager())
                .listenForWirelessDevice(Mockito.any(DeviceMirrorDevice.class),
                        Mockito.anyInt(),
                        eq(DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA));

        startNewThread(TransitionAction.ACT_START_WIFI_ANDROID_AUTO_AUTO);

        sleepThread();
        checkResult();
    }

    public void testStopWifiAndroidAuto() throws InterruptedException  {
        setupEnvironment(CAP_WIFI_ANDROIDAUTO);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).disconnect(Mockito.any(DeviceMirrorDevice.class));

        startNewThread(TransitionAction.ACT_STOP_WIFI_ANDROID_AUTO);

        sleepThread();
        checkResult();
        checkState(CAP_WIFI_ANDROIDAUTO);
    }

    public void testStartIPod() throws InterruptedException {
        setupEnvironment(CAP_USB_IPOD);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).connect(Mockito.any(DeviceMirrorDevice.class), Mockito.anyInt());

        startNewThread(TransitionAction.ACT_START_IPOD);
        sleepThread();
        checkResult();
    }

    public void testStopIPod() throws InterruptedException  {
        setupEnvironment(CAP_USB_IPOD);

        Mockito.when(getContext().getFirewall()).then(i -> Mockito.mock(FirewallWrapper.class));
        Mockito.doAnswer(i -> {
            setBehavior(i);
            return true;
        }).when(getDeviceMirrorManager()).disconnect(Mockito.any(DeviceMirrorDevice.class));

        startNewThread(TransitionAction.ACT_STOP_IPOD);
        sleepThread();
        checkResult();
        checkState(CAP_USB_IPOD);
    }

    public void testDeferAction() {
        assertNull(TransitionAction.ACT_DEFER.getActionConsumer(1));
        assertNull(TransitionAction.ACT_DEFER.getActionConsumer(0));
        assertNull(TransitionAction.ACT_DEFER.getActionConsumer(-1));
        assertNull(TransitionAction.ACT_DEFER.getActionConsumer(Integer.MAX_VALUE));
        assertNull(TransitionAction.ACT_DEFER.getActionConsumer(Integer.MIN_VALUE));
    }

    private void checkResult() {
        DeviceMirrorDevice deviceMirrorDevice = mConnectResult.get();
        assertNotNull(deviceMirrorDevice);
        assertEquals(1, deviceMirrorDevice.getDeviceId());
    }

    private void checkState(String capability) {
        assertEquals(DISACTIVE,
                getService()
                        .getDeviceInformation(1)
                        .getCapabilityState(capability));
    }

    private void setBehavior(InvocationOnMock i) {
        DeviceMirrorDevice dmd = (DeviceMirrorDevice) i.getArguments()[0];
        mConnectResult.set(dmd);
        getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd, 5 ,0);
        mLock.release(1);
    }

    private void setupEnvironment(String capability) throws InterruptedException {
        getService().createDevice();
        getService().createDevice();
        getService().setCapability(1, capability);
        getService().setDeviceExtraData(1, Constants.DeviceInfoKey.BT_ADDRESS, "C4:98:80:8D:B5:9A");
        assertTrue(getService().getDeviceInformation(1).getCapabilities().contains(capability));
        mLock.acquire(1);
    }

    private void startNewThread(TransitionAction action) {
        Message message = new Message();
        message.arg1 = 1;
        new Thread(() -> action
            .getActionConsumer(0)
            .run(mSmActionProvider, message)).start();
    }

    private void sleepThread() throws InterruptedException {
        assertTrue(mLock.tryAcquire(1, 3000, TimeUnit.MILLISECONDS));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mSmActionProvider = new SmActionProvider(getService(),
                getCallbackManager(),
                getContext());

        mConnectResult = new ConnectionManagementServiceImplTest.Ref<>();
    }
}
