/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doAnswer;

import android.net.INetworkManagementEventObserver;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentExt;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtnetdClient.class, ExtNetworkService.class})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
public class REF_4595_4733_DeviceHardwareDescriptorTest extends EnsEnvironmentExt {
    private Entity mLink = null;

    @Before
    public void setUp() throws Exception {
        setNativeConfigPath("integrationtest/res/xml/ref_4733_test_config.xml");
        setStartupEntitiesCount(0);
        init();
        startService();

        doAnswer(
                        invocation -> {
                            IResultCallback cb = invocation.getArgument(2);
                            cb.onFinish(ResultCode.RC_OK.getCode(), "test");
                            return null;
                        })
                .when(mExtnetdClient)
                .setInterfaceStatus(eq("usb0"), eq(false), any());

        NetworkDeviceInformation ndInfo = mock(NetworkDeviceInformation.class);
        when(ndInfo.getVendorId()).thenReturn(0x0424);
        when(ndInfo.getDeviceId()).thenReturn(0x9360);
        when(ndInfo.getIfname()).thenReturn("test_ifname");
        when(ndInfo.getBusType()).thenReturn("usb");
        when(ndInfo.getInterfaceSubType()).thenReturn("ncm");
        when(ndInfo.getSerialNumber()).thenReturn("0x1135");
        when(ndInfo.getModAlias()).thenReturn("testModalias");
        when(ndInfo.getBus()).thenReturn(5);
        when(ndInfo.getPortNumber()).thenReturn(3);

        when(mExtnetdClient.getAllNetworkDeviceInformation())
                .thenReturn(Arrays.asList(mEthInfo, ndInfo));

        AndroidOsCumulativeMock aospMock = getMock(AndroidOsCumulativeMock.class);
        INetworkManagementEventObserver linkMonitor = aospMock.getLinkMonitor();
        linkMonitor.interfaceAdded(ndInfo.getIfname());

        mLink = getEntityByName("eth_link");
    }

    @Test
    public void testExtraData() {
        assertNotNull(mLink);

        assertEquals("test_ifname", mLink.getExtraData(Constants.ExtraData.IFNAME));
        assertEquals("usb", mLink.getExtraData(Constants.ExtraData.BUS_TYPE));
        assertEquals("ncm", mLink.getExtraData(Constants.ExtraData.BUS_SUBTYPE));
        assertEquals("0x0424", mLink.getExtraData(Constants.ExtraData.VENDOR_ID));
        assertEquals("0x9360", mLink.getExtraData(Constants.ExtraData.PRODUCT_ID));
        assertEquals("3", mLink.getExtraData(Constants.ExtraData.PORT_NUMBER));
        assertEquals("0x1135", mLink.getExtraData(Constants.ExtraData.SERIAL_NUMBER));
        assertEquals("testModalias", mLink.getExtraData(Constants.ExtraData.MODALIAS));
        assertEquals("5", mLink.getExtraData(Constants.ExtraData.BUS_NUMBER));
    }

    @Test
    public void testExtraDataSotredInNativeIfPlugin() {
        assertNotNull(mLink);
        assertEquals("5", mLink.getExtraData(Constants.ExtraData.NIFPLG_USB_BUS_NUMBER));
        assertEquals("3", mLink.getExtraData(Constants.ExtraData.NIFPLG_USB_PORT_NUMBER));
        assertEquals("0x1135", mLink.getExtraData(Constants.ExtraData.NIFPLG_USB_SERIAL_NUMBER));
        assertEquals(
                0x9360,
                Integer.parseInt(mLink.getExtraData(Constants.ExtraData.NIFPLG_USB_PRODUCT_ID)));
        assertEquals(
                0x0424,
                Integer.parseInt(mLink.getExtraData(Constants.ExtraData.NIFPLG_USB_VENDOR_ID)));
        assertEquals("testModalias", mLink.getExtraData(Constants.ExtraData.NIFPLG_MODALIAS));
        assertEquals("test_ifname", mLink.getExtraData(Constants.ExtraData.NIFPLG_IFNAME));
    }

    Entity getEntityByName(String name) {
        List<Entity> entities =
                ExtNetworkManager.getInstance().getEntitiesByQuery(new EntityQuery().eqName(name));

        assertFalse(entities.isEmpty());
        return entities.get(0);
    }
}
