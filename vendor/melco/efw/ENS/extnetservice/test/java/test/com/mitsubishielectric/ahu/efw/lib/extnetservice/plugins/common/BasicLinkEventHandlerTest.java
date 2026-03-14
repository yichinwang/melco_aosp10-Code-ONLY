/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class BasicLinkEventHandlerTest {

    private final DefaultController mEntityController = new DefaultController();

    @Spy private ExtNetworkServiceBinderAdapter mService = new ExtNetworkServiceBinderAdapter();

    @Spy
    private ExtNetworkControllerBinderAdapter mController = new ExtNetworkControllerBinderAdapter();

    @Spy private EntityRegistrar mEntityRegistrar = new EntityRegistrar(mController);

    @Before
    public void setUp() {
        ExtNetworkManager.setBinder(mService);
        ExtNetworkControllerManager.setBinder(mController);
    }

    @Test
    public void testOnAddUnknownInterfaceDeviceIsNotFound() {
        Entity link = new Entity(Entity.EntityType.LINK);
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onAddUnknownInterface("usb0");
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnAddUnknownInterfaceIfnameDoesNotMatch() {
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);

        link.setExtraData(Constants.ExtraData.IFNAME, "usb\\d+");
        NetworkDeviceInformation device = Mockito.mock(NetworkDeviceInformation.class);
        Mockito.when(device.getIfname()).thenReturn("usb1");
        Mockito.when(mService.getAllNetworksDeviceInformation())
                .thenReturn(Collections.singletonList(device));
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onAddUnknownInterface("eth0");
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnAddUnknownInterfaceSuccessful() {
        Entity link = new Entity(Entity.EntityType.LINK);
        //        link.setExtraData(Constants.ExtraData.IFNAME, "usb\\d+");
        link.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        link.setExtraData(Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        NetworkDeviceInformation device = Mockito.mock(NetworkDeviceInformation.class);
        Mockito.when(device.getIfname()).thenReturn("usb0");
        Mockito.when(device.getVendorId()).thenReturn(123);
        Mockito.when(mService.getAllNetworksDeviceInformation())
                .thenReturn(Collections.singletonList(device));
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onAddUnknownInterface("usb0");
        //        Mockito.verify(mController, times(1))
        //                .addTopEntity(
        //                        eq(link), eq(Collections.emptyList()),
        //                        eq(mEntityController), any(IResultCallback.class));
        Mockito.verify(mController, times(1))
                .addLinkMonitoringTarget(eq(link.getId()), any(IResultCallback.class));
        Mockito.verify(mController, times(1))
                .setFlagWithoutRequest(link.getId(), Constants.ExtraDataFlags.ENTITY_READY, true);
        Mockito.verifyNoMoreInteractions(mController);
    }

    @Test
    public void testOnAddUnknownInterfaceStartupSuccessful() {
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(Constants.ExtraData.IFNAME, "usb\\d+");
        link.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        link.setExtraData(Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        NetworkDeviceInformation device = Mockito.mock(NetworkDeviceInformation.class);
        Mockito.when(device.getIfname()).thenReturn("usb0");
        Mockito.when(device.getVendorId()).thenReturn(123);
        Mockito.when(mService.getAllNetworksDeviceInformation())
                .thenReturn(Collections.singletonList(device));
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onAddUnknownInterface("usb0");
        Mockito.verify(mController, Mockito.never())
                .addTopEntity(
                        eq(link), eq(Collections.emptyList()),
                        eq(mEntityController), any(IResultCallback.class));
        Mockito.verify(mController, times(1))
                .addLinkMonitoringTarget(eq(link.getId()), any(IResultCallback.class));
        Mockito.verify(mController, times(1))
                .setFlagWithoutRequest(link.getId(), Constants.ExtraDataFlags.ENTITY_READY, true);
        Mockito.verifyNoMoreInteractions(mController);
    }

    //    @Test
    //    public void testOnAddFailedToExecuteTransactCommand() {
    //        Entity link = new Entity(Entity.EntityType.LINK);
    //        //        link.setExtraData(Constants.ExtraData.IFNAME, "usb\\d+");
    //        link.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
    //        link.setExtraData(Constants.ExtraData.WHEN_ADD,
    // XmlConfigurationConstants.WHEN_ADD_STARTUP);
    //        NetworkDeviceInformation device = Mockito.mock(NetworkDeviceInformation.class);
    //        Mockito.when(device.getIfname()).thenReturn("usb0");
    //        Mockito.when(device.getVendorId()).thenReturn(123);
    //        Mockito.when(mService.getAllNetworksDeviceInformation())
    //                .thenReturn(Collections.singletonList(device));
    //
    //        MockControllerBinder localBinder = Mockito.spy(new MockControllerBinder());
    //        ExtNetworkControllerManager.setBinder(localBinder);
    //        BasicLinkEventHandler handler =
    //                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
    //        handler.onAddUnknownInterface("usb0");
    //        //        Mockito.verify(localBinder, times(1))
    //        //                .addTopEntity(
    //        //                        eq(link), eq(Collections.emptyList()),
    //        //                        eq(mEntityController), any(IResultCallback.class));
    //        Mockito.verify(localBinder, times(1))
    //                .addLinkMonitoringTarget(eq(link.getId()), any(IResultCallback.class));
    //        Mockito.verify(localBinder, times(1))
    //                .removeEntity(eq(link.getId()), any(IResultCallback.class));
    //        Mockito.verifyNoMoreInteractions(mController);
    //    }

    @Test
    public void testOnChangeLinkStateUuidIsWrong() {
        Entity link = new Entity(Entity.EntityType.LINK);
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        Entity anotherLink = new Entity(Entity.EntityType.LINK);
        handler.onChangeLinkState(anotherLink.getId(), true);
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnChangeLinkStateLinkDownCase() {
        Entity link = new Entity(Entity.EntityType.LINK);
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onChangeLinkState(link.getId(), false);
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnChangeLinkStateEntityNotFound() {
        Entity link = new Entity(Entity.EntityType.LINK);
        Mockito.when(mService.getEntity(link.getId())).thenReturn(null);
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onChangeLinkState(link.getId(), true);
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnChangeLinkStateEntityIsNotReady() {
        Entity link = new Entity(Entity.EntityType.LINK);
        Mockito.when(mService.getEntity(link.getId())).thenReturn(link);
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onChangeLinkState(link.getId(), true);
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnChangeLinkStateSuccessful() {
        Entity link = new Entity(Entity.EntityType.LINK);
        LinuxRoute routeWithTable = Mockito.mock(LinuxRoute.class);
        Mockito.when(routeWithTable.getTable()).thenReturn("main");
        LinuxRoute routeWithoutTable = Mockito.mock(LinuxRoute.class);
        Mockito.when(routeWithoutTable.getTable()).thenReturn("");

        link.setExtraData(LinuxRoute.class, routeWithTable);
        link.setExtraData(LinuxRoute.class, routeWithoutTable);
        link.setFlag(Constants.ExtraDataFlags.ENTITY_READY, true);
        Mockito.when(mService.getEntity(link.getId())).thenReturn(link);

        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onChangeLinkState(link.getId(), true);
        Mockito.verify(mController, times(1))
                .addRoute(eq(routeWithTable), any(IResultCallback.class));
        Mockito.verifyNoMoreInteractions(mController);
    }

    @Test
    public void testOnRemoveLinkMonitoringTargetUuidIsWrong() {
        Entity link = new Entity(Entity.EntityType.LINK);
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        Entity anotherLink = new Entity(Entity.EntityType.LINK);
        handler.onRemoveLinkMonitoringTarget(anotherLink.getId());
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnRemoveLinkMonitoringTargetSuccessful() {
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        link.setExtraData(NetFilterCommand.class, getNetFilterCommand());
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onRemoveLinkMonitoringTarget(link.getId());
        Mockito.verify(mController, times(1))
                .removeIpFilter(any(NetFilterCommand.class), any(IResultCallback.class));
    }

    private NetFilterCommand getNetFilterCommand() {
        NetFilterCommand command = new NetFilterCommand();
        command.setTemplate("-o eth0")
                .setAction(NetFilterCommand.Action.INSERT)
                .setTarget(NetFilterCommand.Target.ACCEPT)
                .setChain(NetFilterCommand.Chain.OUTPUT);
        return command;
    }

    @Test
    public void testOnRemoveLinkMonitoringTargetSuccessfulNonStart() {
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_DETECTED);
        BasicLinkEventHandler handler =
                new BasicLinkEventHandler(mEntityRegistrar, link, mEntityController);
        handler.onRemoveLinkMonitoringTarget(link.getId());
        Mockito.verifyNoMoreInteractions(mController);
    }

    private static class MockControllerBinder extends ExtNetworkControllerBinderAdapter {

        @Override
        public void removeEntity(ParcelUuid parcelUuid, IResultCallback iResultCallback) {
            Utils.onFinish(iResultCallback, ResultCode.RC_ERROR, null);
        }

        @Override
        public void addLinkMonitoringTarget(
                ParcelUuid parcelUuid, IResultCallback iResultCallback) {
            Utils.onFinish(iResultCallback, ResultCode.RC_ERROR, null);
        }

        @Override
        public int setAvailableWithoutRequest(ParcelUuid parcelUuid, boolean b) {
            return ResultCode.RC_ERROR.getCode();
        }
    }
}
