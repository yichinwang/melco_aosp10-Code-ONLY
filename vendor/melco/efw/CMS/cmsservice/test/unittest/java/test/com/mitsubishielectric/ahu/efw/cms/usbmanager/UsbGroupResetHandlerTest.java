package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_WIFI;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.HW_USB_PORT_NUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode.NORMAL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode.RESET_WHEN_PROJ_FINISHED;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Usb.USB1;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Usb.USB2;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.content.SharedPreferences;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;

import junit.framework.TestCase;

import org.mockito.Mockito;

public class UsbGroupResetHandlerTest extends TestCase {

    private UsbGroupResetHandler mHandler;
    private CmsContext mContext;
    private DeviceInformationManager mDeviceManager;
    private static final int REASONABLE_THREAD_SWITCH_DELAY = 10;

    public void testUsbGroupResetCorrect() {
        DeviceInformation info = mDeviceManager.createDevice();

        info.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        info.setExtraData(USB_GROUP, USB1.getGroup());
        info.setConnected(CONN_USB);
        info.setExtraData(HW_USB_PORT_NUM, "1");

        DeviceInformation infoGroupUsb1 = mDeviceManager.createDevice();

        infoGroupUsb1.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        infoGroupUsb1.setExtraData(USB_GROUP, USB1.getGroup());
        infoGroupUsb1.setConnected(CONN_USB);
        infoGroupUsb1.setExtraData(HW_USB_PORT_NUM, "2");

        mHandler.resetUsbGroup(info.getId());

        verify(mContext, times(2)).setSystemProperty(eq("sys.usb.port.device"),
                eq(infoGroupUsb1.getExtraData(HW_USB_PORT_NUM)));
        verify(mContext, times(1)).setSystemProperty(eq("sys.otg.port.power"), eq("enable"));
        verify(mContext, times(1)).setSystemProperty(eq("sys.otg.port.power"), eq("disable"));
    }

    public void testUsbGroupResetNoMorePortsInGroup() {
        DeviceInformation info = mDeviceManager.createDevice();

        info.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        info.setExtraData(USB_GROUP, USB1.getGroup());
        info.setConnected(CONN_USB);
        info.setExtraData(HW_USB_PORT_NUM, "1");

        DeviceInformation infoGroupUsb2 = mDeviceManager.createDevice();

        infoGroupUsb2.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        infoGroupUsb2.setExtraData(USB_GROUP, USB2.getGroup());
        infoGroupUsb2.setConnected(CONN_USB);
        infoGroupUsb2.setExtraData(HW_USB_PORT_NUM, "3");

        mHandler.resetUsbGroup(info.getId());
        verify(mContext, times(0)).setSystemProperty(anyString(),
                anyString());
    }

    public void testUsbGroupResetDoubleResetForSameId() {
        DeviceInformation info = mDeviceManager.createDevice();

        info.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        info.setExtraData(USB_GROUP, USB1.getGroup());
        info.setConnected(CONN_USB);
        info.setExtraData(HW_USB_PORT_NUM, "1");

        DeviceInformation infoGroupUsb1 = mDeviceManager.createDevice();

        infoGroupUsb1.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        infoGroupUsb1.setExtraData(USB_GROUP, USB1.getGroup());
        infoGroupUsb1.setConnected(CONN_USB);
        infoGroupUsb1.setExtraData(HW_USB_PORT_NUM, "2");

        mHandler.resetUsbGroup(info.getId());
        mHandler.resetUsbGroup(info.getId());

        verify(mContext, times(4)).setSystemProperty(eq("sys.usb.port.device"),
                eq(infoGroupUsb1.getExtraData(HW_USB_PORT_NUM)));
        verify(mContext, times(2)).setSystemProperty(eq("sys.otg.port.power"), eq("enable"));
        verify(mContext, times(2)).setSystemProperty(eq("sys.otg.port.power"), eq("disable"));
    }

    public void testUsbGroupResetDoubleResetForSameIdDifferentGroup() {
        DeviceInformation info = mDeviceManager.createDevice();

        info.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        info.setExtraData(USB_GROUP, USB1.getGroup());
        info.setConnected(CONN_USB);
        info.setExtraData(HW_USB_PORT_NUM, "1");

        DeviceInformation infoGroupUsb1 = mDeviceManager.createDevice();

        infoGroupUsb1.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        infoGroupUsb1.setExtraData(USB_GROUP, USB1.getGroup());
        infoGroupUsb1.setConnected(CONN_USB);
        infoGroupUsb1.setExtraData(HW_USB_PORT_NUM, "2");

        mHandler.resetUsbGroup(info.getId());

        info.setExtraData(USB_GROUP, USB2.getGroup());
        mHandler.resetUsbGroup(info.getId());

        verify(mContext, times(2)).setSystemProperty(eq("sys.usb.port.device"),
                eq(infoGroupUsb1.getExtraData(HW_USB_PORT_NUM)));
        verify(mContext, times(1)).setSystemProperty(eq("sys.otg.port.power"), eq("enable"));
        verify(mContext, times(1)).setSystemProperty(eq("sys.otg.port.power"), eq("disable"));
    }

    public void testUsbGroupResetResetInProgress() {
        DeviceInformation info = mDeviceManager.createDevice();

        info.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        info.setExtraData(USB_GROUP, USB1.getGroup());
        info.setConnected(CONN_USB);
        info.setExtraData(HW_USB_PORT_NUM, "1");

        mHandler = new TestUsbGroupResetHandler(mContext);
        mHandler.resetUsbGroup(info.getId());

        verify(mContext, times(0)).setSystemProperty(eq("sys.usb.port.device"),
                eq(info.getExtraData(HW_USB_PORT_NUM)));
    }

    public void testUsbGroupResetIncorrectPortNum() {
        DeviceInformation info = mDeviceManager.createDevice();

        info.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        info.setExtraData(USB_GROUP, USB1.getGroup());
        info.setConnected(CONN_USB);
        info.setExtraData(HW_USB_PORT_NUM, "1");

        DeviceInformation infoGroupUsb2 = mDeviceManager.createDevice();

        infoGroupUsb2.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        infoGroupUsb2.setExtraData(USB_GROUP, USB1.getGroup());
        infoGroupUsb2.setConnected(CONN_USB);
        infoGroupUsb2.setExtraData(HW_USB_PORT_NUM, "-1");

        mHandler.resetUsbGroup(info.getId());
        verify(mContext, times(0)).setSystemProperty(anyString(),
                anyString());
    }

    public void testUsbGroupResetEmptyConnectedType() {
        DeviceInformation info = mDeviceManager.createDevice();

        info.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        info.setExtraData(USB_GROUP, USB1.getGroup());
        info.setConnected(CONN_USB);
        info.setExtraData(HW_USB_PORT_NUM, "1");

        DeviceInformation infoGroupUsb2 = mDeviceManager.createDevice();
        infoGroupUsb2.setExtraData(USB_GROUP_MODE, NORMAL.toString());
        infoGroupUsb2.setExtraData(USB_GROUP, USB2.getGroup());
        infoGroupUsb2.setConnected(CONN_WIFI);
        infoGroupUsb2.setExtraData(HW_USB_PORT_NUM, "4");

        mHandler.resetUsbGroup(info.getId());
        verify(mContext, times(0)).setSystemProperty(anyString(),
                anyString());
    }

    public void testUsbGroupResetGroupModeNull() {
        DeviceInformation info = mDeviceManager.createDevice();

        mHandler.resetUsbGroup(info.getId());
        verify(mContext, times(0)).setSystemProperty(anyString(),
                anyString());
    }

    public void testUsbGroupResetUsbDeviceNull() {
        mHandler.resetUsbGroup(-1);
        verify(mContext, times(0)).setSystemProperty(anyString(),
                anyString());
    }

    public void testUsbGroupResetWithActiveProjection() {
        DeviceInformation info1 = mDeviceManager.createDevice();
        DeviceInformation info2 = mDeviceManager.createDevice();

        info1.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        info1.setExtraData(USB_GROUP, USB1.getGroup());
        info1.setConnected(CONN_USB);
        info1.setExtraData(HW_USB_PORT_NUM, "1");

        info2.setExtraData(USB_GROUP_MODE, RESET_WHEN_PROJ_FINISHED.toString());
        info2.setExtraData(USB_GROUP, USB1.getGroup());
        info2.setConnected(CONN_USB);
        info2.setExtraData(HW_USB_PORT_NUM, "2");
        info2.setCapabilityState(DeviceCapability.CAP_CARLIFE, DeviceCapabilityState.ACTIVE);

        mHandler.resetUsbGroup(info1.getId());
        verify(mContext, never()).setSystemProperty(anyString(), anyString());
    }

    private String mLOtgPort;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        mContext = Mockito.spy(CmsContext.class);
        mDeviceManager = new DeviceInformationManager(new MockDeviceStorage(), mContext);
        doAnswer(i -> {
            if (TextUtils.equals("sys.usb.port.device", i.getArgument(0))) {
                mLOtgPort = i.getArgument(1);
            }

            if (TextUtils.equals("sys.otg.port.power", i.getArgument(0))
                    && TextUtils.equals("enable", i.getArgument(1))) {
                mDeviceManager.getDevices().stream()
                        .filter(d -> TextUtils.equals(d.getExtraData(HW_USB_PORT_NUM), mLOtgPort))
                        .findFirst()
                        .ifPresent(d -> d.setConnected(CONN_USB));
            }

            if (TextUtils.equals("sys.otg.port.power", i.getArgument(0))
                    && TextUtils.equals("disable", i.getArgument(1))) {
                mDeviceManager.getDevices().stream()
                        .filter(d -> TextUtils.equals(d.getExtraData(HW_USB_PORT_NUM), mLOtgPort))
                        .findFirst()
                        .ifPresent(d -> d.unsetConnected(CONN_USB));
            }
            return true;
        }).when(mContext).setSystemProperty(anyString(),anyString());
        SharedPreferences.Editor edit = mContext.getSharedPreferences().edit();

        edit.putInt("VBUS_DISABLE_DELAY", 1);
        edit.putInt("VBUS_ENABLE_DELAY", 1);
        edit.apply();

        doAnswer(i -> mDeviceManager).when(mContext)
                .getLocalService(eq(IDeviceInfoManager.class));

        mHandler = new UsbGroupResetHandler(mContext);
    }

    public class TestUsbGroupResetHandler extends UsbGroupResetHandler {
        private static final boolean RESET_STATE_IN_PROGRESS = true;

        public TestUsbGroupResetHandler(ICmsContext context) {
            super(context);
        }

        @Override
        protected boolean getResetState() {
            return RESET_STATE_IN_PROGRESS;
        }
    }
}
