package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.NcmObserver.NCM_PRODUCT_ID;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.NcmObserver.NCM_VENDOR_ID;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.FirewallWrapper;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;

import junit.framework.TestCase;

import org.mockito.Mockito;

import java.io.IOException;

public class NcmObserverTest extends TestCase {

    private ICmsContext mContext;
    private NcmObserver mObserver;

    private DeviceInformationManager mDeviceManager;
    private FirewallWrapper mFirewallWrapper;
    private IVehicleInfoProvider mVehicleInfoProvider;

    @Override
    protected void setUp() throws IOException {
        mContext = Mockito.spy(ICmsContext.class);

        mDeviceManager = new DeviceInformationManager(new MockDeviceStorage(), mContext);
        Mockito.doAnswer(i -> mDeviceManager).when(mContext)
                .getLocalService(eq(IDeviceInfoManager.class));

        mVehicleInfoProvider = mock(IVehicleInfoProvider.class);
        Mockito.doAnswer(i -> mVehicleInfoProvider)
                .when(mContext)
                .getMelcoService(eq(IVehicleInfoProvider.class));

        mFirewallWrapper = mock(FirewallWrapper.class);
        doAnswer(i -> mFirewallWrapper).when(mContext).getMelcoService(eq(FirewallWrapper.class));

        mObserver = new NcmObserver(mContext);
    }

    public void testNcmAttachIncorrectCases() {
        IUsbManager usbManager = mock(IUsbManager.class);
        doAnswer(i -> usbManager).when(mContext).getLocalService(IUsbManager.class);
        doAnswer(i -> null).when(usbManager).getLastFrontPortDevice();
        doAnswer(i -> false).when(usbManager).isRoleSwitch(anyInt());

        InternalDevSetup dev = new InternalDevSetup();
        dev.mVid = -1;
        assertFalse(mObserver.handleNcmAttach(createInternalDevice(dev)));

        dev.mPid = -1;
        assertFalse(mObserver.handleNcmAttach(createInternalDevice(dev)));

        assertFalse(mObserver.handleNcmAttach(null));

        dev = new InternalDevSetup();
        doAnswer(i -> VehicleLine.DEFAULT).when(mVehicleInfoProvider).getVehicleLine();
        assertFalse(mObserver.handleNcmAttach(createInternalDevice(dev)));

        doAnswer(i -> new UsbDescriptor(-1)).when(usbManager).getLastFrontPortDevice();
        assertFalse(mObserver.handleNcmAttach(createInternalDevice(dev)));
    }

    public void testNcmAttachCorrectCaseForTIPO() {
        ICallbackManager callbackManager = mock(ICallbackManager.class);
        IUsbManager usbManager = mock(IUsbManager.class);
        IStateMachine cms = mock(IStateMachine.class);
        IVehicleInfoProvider vehInfoProvider = mock(IVehicleInfoProvider.class);
        doAnswer(i -> VehicleLine.FIAT_TIPO).when(vehInfoProvider).getVehicleLine();
        IDeviceInfoManager mDeviceManager = mock(IDeviceInfoManager.class);
        int id = 1;
        UsbDescriptor usbDescriptor = mock(UsbDescriptor.class);

        InternalDevSetup dev = new InternalDevSetup();

        doAnswer(i -> vehInfoProvider).when(mContext).getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> usbManager).when(mContext).getLocalService(IUsbManager.class);
        doAnswer(i -> callbackManager).when(mContext).getLocalService(ICallbackManager.class);
        doAnswer(i -> mDeviceManager).when(mContext).getLocalService(IDeviceInfoManager.class);
        doAnswer(i -> cms).when(mContext).getLocalService(IStateMachine.class);
        doAnswer(i -> usbDescriptor).when(usbManager).getLastFrontPortDevice();
        doAnswer(i -> true).when(usbManager).isRoleSwitch(eq(id));
        doAnswer(i -> id).when(usbDescriptor).getDeviceId();

        assertTrue(mObserver.handleNcmAttach(createInternalDevice(dev)));

        verify(callbackManager, never()).onUsbDeviceAttach(id,
                usbDescriptor.getUsbDevice(),
                true,
                usbDescriptor.getHubPort());
        verify(usbManager, never()).setConfigured(id);
        verify(usbManager, never()).unsetSwitchModeFlag(id);
        verify(mFirewallWrapper, never()).firewallAct(id, true);
    }

    public void testNcmAttachCorrectCaseForDucato() {
        ICallbackManager callbackManager = mock(ICallbackManager.class);
        IUsbManager usbManager = mock(IUsbManager.class);
        IStateMachine cms = mock(IStateMachine.class);
        IVehicleInfoProvider vehInfoProvider = mock(IVehicleInfoProvider.class);
        doAnswer(i -> VehicleLine.FIAT_DUCATO).when(vehInfoProvider).getVehicleLine();
        IDeviceInfoManager mDeviceManager = mock(IDeviceInfoManager.class);
        int id = 1;
        UsbDescriptor usbDescriptor = mock(UsbDescriptor.class);

        InternalDevSetup dev = new InternalDevSetup();

        doAnswer(i -> vehInfoProvider).when(mContext).getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> usbManager).when(mContext).getLocalService(IUsbManager.class);
        doAnswer(i -> callbackManager).when(mContext).getLocalService(ICallbackManager.class);
        doAnswer(i -> mDeviceManager).when(mContext).getLocalService(IDeviceInfoManager.class);
        doAnswer(i -> cms).when(mContext).getLocalService(IStateMachine.class);
        doAnswer(i -> usbDescriptor).when(usbManager).getLastFrontPortDevice();
        doAnswer(i -> true).when(usbManager).isRoleSwitch(eq(id));
        doAnswer(i -> id).when(usbDescriptor).getDeviceId();

        assertTrue(mObserver.handleNcmAttach(createInternalDevice(dev)));

        verify(callbackManager, never()).onUsbDeviceAttach(id,
                usbDescriptor.getUsbDevice(),
                true,
                usbDescriptor.getHubPort());
        verify(usbManager, never()).setConfigured(id);
        verify(usbManager, never()).unsetSwitchModeFlag(id);
        verify(mFirewallWrapper, never()).firewallAct(id, true);
    }

    public void testNcmAttachCorrectCaseForWl() {
        ICallbackManager callbackManager = mock(ICallbackManager.class);
        IUsbManager usbManager = mock(IUsbManager.class);
        IStateMachine cms = mock(IStateMachine.class);
        IVehicleInfoProvider vehInfoProvider = mock(IVehicleInfoProvider.class);
        doAnswer(i -> VehicleLine.JEEP_GRAND_CHEROKEE).when(vehInfoProvider).getVehicleLine();
        IDeviceInfoManager mDeviceManager = mock(IDeviceInfoManager.class);
        int id = 1;
        UsbDescriptor usbDescriptor = mock(UsbDescriptor.class);

        InternalDevSetup dev = new InternalDevSetup();

        doAnswer(i -> vehInfoProvider).when(mContext).getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> usbManager).when(mContext).getLocalService(IUsbManager.class);
        doAnswer(i -> callbackManager).when(mContext).getLocalService(ICallbackManager.class);
        doAnswer(i -> mDeviceManager).when(mContext).getLocalService(IDeviceInfoManager.class);
        doAnswer(i -> cms).when(mContext).getLocalService(IStateMachine.class);
        doAnswer(i -> usbDescriptor).when(usbManager).getLastFrontPortDevice();
        doAnswer(i -> true).when(usbManager).isRoleSwitch(eq(id));
        doAnswer(i -> id).when(usbDescriptor).getDeviceId();

        assertTrue(mObserver.handleNcmAttach(createInternalDevice(dev)));

        verify(callbackManager, never()).onUsbDeviceAttach(id,
                usbDescriptor.getUsbDevice(),
                true,
                usbDescriptor.getHubPort());
        verify(usbManager, never()).setConfigured(id);
        verify(usbManager, never()).unsetSwitchModeFlag(id);
        verify(mFirewallWrapper, never()).firewallAct(id, true);
    }

    public void testNcmAttachCorrectCaseFor500Bev() {
        ICallbackManager callbackManager = mock(ICallbackManager.class);
        IUsbManager usbManager = mock(IUsbManager.class);
        IStateMachine cms = mock(IStateMachine.class);
        IVehicleInfoProvider vehInfoProvider = mock(IVehicleInfoProvider.class);
        doAnswer(i -> VehicleLine.FIAT_500BEV).when(vehInfoProvider).getVehicleLine();
        IDeviceInfoManager mDeviceManager = mock(IDeviceInfoManager.class);
        int id = 1;
        UsbDescriptor usbDescriptor = mock(UsbDescriptor.class);

        InternalDevSetup dev = new InternalDevSetup();

        doAnswer(i -> vehInfoProvider).when(mContext).getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> usbManager).when(mContext).getLocalService(IUsbManager.class);
        doAnswer(i -> callbackManager).when(mContext).getLocalService(ICallbackManager.class);
        doAnswer(i -> mDeviceManager).when(mContext).getLocalService(IDeviceInfoManager.class);
        doAnswer(i -> cms).when(mContext).getLocalService(IStateMachine.class);
        doAnswer(i -> usbDescriptor).when(usbManager).getLastFrontPortDevice();
        doAnswer(i -> true).when(usbManager).isRoleSwitch(eq(id));
        doAnswer(i -> id).when(usbDescriptor).getDeviceId();

        assertTrue(mObserver.handleNcmAttach(createInternalDevice(dev)));

        verify(callbackManager, never()).onUsbDeviceAttach(id,
                usbDescriptor.getUsbDevice(),
                true,
                usbDescriptor.getHubPort());
        verify(usbManager, never()).setConfigured(id);
        verify(usbManager, never()).unsetSwitchModeFlag(id);
        verify(mFirewallWrapper, never()).firewallAct(id, true);
    }

    public void testHandleNcmDetachIncorrectCases() {
        InternalDevSetup dev = new InternalDevSetup();
        dev.mVid = -1;
        assertFalse(mObserver.handleNcmDetach(createDevice(dev)));

        dev.mPid = -1;
        assertFalse(mObserver.handleNcmDetach(createDevice(dev)));

        assertFalse(mObserver.handleNcmDetach(null));
    }

    public void testHandleNcmDetach() {
        ICallbackManager callbackManager = mock(ICallbackManager.class);
        IUsbManager usbManager = mock(IUsbManager.class);
        IStateMachine cms = mock(IStateMachine.class);
        IDeviceInfoManager mDeviceManager = mock(IDeviceInfoManager.class);
        int id = 1;
        UsbDescriptor usbDescriptor = mock(UsbDescriptor.class);

        InternalDevSetup dev = new InternalDevSetup();

        doAnswer(i -> usbManager).when(mContext).getLocalService(IUsbManager.class);
        doAnswer(i -> callbackManager).when(mContext).getLocalService(ICallbackManager.class);
        doAnswer(i -> mDeviceManager).when(mContext).getLocalService(IDeviceInfoManager.class);
        doAnswer(i -> cms).when(mContext).getLocalService(IStateMachine.class);
        doAnswer(i -> usbDescriptor).when(usbManager).getLastFrontPortDevice();
        doAnswer(i -> id).when(usbDescriptor).getDeviceId();

        assertTrue(mObserver.handleNcmDetach(createDevice(dev)));

        verify(mDeviceManager, times(1)).setConnected(id,
                Constants.ConnectionMethodKey.CONN_USB,
                false);
        verify(cms, times(1)).requestAction(id,
                TransitionEvent.EV_DISCONNECT_USB,
                null);
        verify(callbackManager, times(1)).onUsbDeviceDetach(id,
                usbDescriptor.getUsbDevice(),
                false,
                usbDescriptor.getHubPort());
        verify(usbManager, times(1)).setConfigured(INVALID_DEVICE_ID);
    }

    public void testHandleNcmDetachWithoutDescriptor() {
        IUsbManager usbManager = mock(IUsbManager.class);

        InternalDevSetup dev = new InternalDevSetup();
        doAnswer(i -> usbManager).when(mContext).getLocalService(IUsbManager.class);
        doAnswer(i -> null).when(usbManager).getLastFrontPortDevice();

        assertFalse(mObserver.handleNcmDetach(createDevice(dev)));
    }

    public void testGetNcmInterface() {
        doAnswer(i -> VehicleLine.FIAT_500BEV).when(mVehicleInfoProvider).getVehicleLine();

        InternalDevSetup dev = new InternalDevSetup();
        dev.mNcmIface = null;
        assertTrue(mObserver.handleNcmAttach(createInternalDevice(dev)));
        assertEquals("0:usb0", mObserver.getNcmInterface());

        dev.mNcmIface = "23:usb39";
        assertTrue(mObserver.handleNcmAttach(createInternalDevice(dev)));
        assertEquals("23:usb39", mObserver.getNcmInterface());
    }

    private static UsbDevice createDevice(InternalDevSetup setup) {
        UsbDevice device = Mockito.mock(UsbDevice.class);
        Mockito.doAnswer(i -> setup.mSerial).when(device).getSerialNumber();
        Mockito.doAnswer(i -> setup.mVid).when(device).getVendorId();
        Mockito.doAnswer(i -> setup.mPid).when(device).getProductId();
        return device;
    }

    private static InternalUsbDevice createInternalDevice(InternalDevSetup setup) {
        InternalUsbDevice device = Mockito.mock(InternalUsbDevice.class);
        Mockito.doAnswer(i -> setup.mSerial).when(device).getSerialNumber();
        Mockito.doAnswer(i -> setup.mVid).when(device).getVendorId();
        Mockito.doAnswer(i -> setup.mPid).when(device).getProductId();
        Mockito.doAnswer(i -> setup.mPathEntry).when(device).getPathEntry();
        Mockito.doAnswer(i -> setup.mHubPortNum).when(device).getPortnum();
        Mockito.doAnswer(i -> setup.mNcmIface).when(device).getNcmIface();
        return device;
    }

    private static class InternalDevSetup {
        public String mSerial = "FAKE_SERIAL";
        public int mVid = NCM_VENDOR_ID;
        public int mPid = NCM_PRODUCT_ID;
        public String mPathEntry = "3-1.5";
        public int mHubPortNum = 5;
        public String mNcmIface = "0:usb0";
    }

}
