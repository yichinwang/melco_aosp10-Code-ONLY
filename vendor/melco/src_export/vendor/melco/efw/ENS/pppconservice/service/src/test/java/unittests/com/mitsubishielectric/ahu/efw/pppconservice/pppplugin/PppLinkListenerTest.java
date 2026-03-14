/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import android.net.LinkAddress;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PppLinkListenerTest {

    private static final String DEFAULT_PPP_IF = "ppp0";
    private final List<NetworkDeviceInformation> mNetworkList = new ArrayList<>();
    private Entity mEntity;
    private PppLinkListener mLinkListener;
    private Semaphore mSemaphoreMock;

    @Mock private LinkAddress mLinkAddress;

    @Before
    public void setUp() {
        ExtNetworkServiceBinderAdapter IExtNetworkServiceBinder =
                Mockito.mock(ExtNetworkServiceBinderAdapter.class);
        ExtNetworkManager.setBinder(IExtNetworkServiceBinder);
        when(IExtNetworkServiceBinder.getAllNetworksDeviceInformation()).thenReturn(mNetworkList);
        mSemaphoreMock = spy(new Semaphore(1));
        mEntity = mock(Entity.class);

        ExtNetworkControllerBinderAdapter controller = spy(new ExtNetworkControllerBinderAdapter());
        ExtNetworkControllerManager.setBinder(controller);
    }

    @Test
    public void testNotifyPppEstablished() {
        mLinkListener = new PppLinkListener(mEntity, true, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onChangeLinkState(mEntity.getId(), true);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onIpAddrAttach(mEntity.getId(), mLinkAddress);
        verify(mSemaphoreMock).release();
    }

    @Test
    public void testNotifyPppEstablishedIpAttachedAtFirst() {
        mLinkListener = new PppLinkListener(mEntity, true, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onIpAddrAttach(mEntity.getId(), mLinkAddress);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onChangeLinkState(mEntity.getId(), true);
        verify(mSemaphoreMock).release();
    }

    @Test
    public void testOnChangeLinkStateAndIpAttachWrongUuid() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        mLinkListener = new PppLinkListener(mEntity, true, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onChangeLinkState(uuid, true);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onIpAddrAttach(uuid, mLinkAddress);
        verifyZeroInteractions(mSemaphoreMock);
    }

    @Test
    public void testOnChangeLinkStateAndIpAttachPppDeactivation() {
        mLinkListener = new PppLinkListener(mEntity, false, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onChangeLinkState(mEntity.getId(), true);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onIpAddrAttach(mEntity.getId(), mLinkAddress);
        verifyZeroInteractions(mSemaphoreMock);
    }

    @Test
    public void testNotifyPppEstablishedUnknownInterface() {
        mLinkListener = new PppLinkListener(mEntity, true, mSemaphoreMock);
        setupNetwork(DEFAULT_PPP_IF);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onChangeLinkStateUnknownInterface(DEFAULT_PPP_IF, true);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onIpAddrAttachUnknownInterface(DEFAULT_PPP_IF, mLinkAddress);
        verify(mSemaphoreMock).release();
    }

    @Test
    public void testNotifyPppEstablishedUnknownInterfaceDeviceNotFound() {
        mLinkListener = new PppLinkListener(mEntity, true, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onChangeLinkStateUnknownInterface(DEFAULT_PPP_IF, true);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onIpAddrAttachUnknownInterface(DEFAULT_PPP_IF, mLinkAddress);
        verifyZeroInteractions(mSemaphoreMock);
    }

    @Test
    public void testNotifyPppEstablishedUnknownInterfaceDifferentInterfaces() {
        mLinkListener = new PppLinkListener(mEntity, true, mSemaphoreMock);
        setupNetwork("ppp1");
        addTestEntity("ppp\\d+");
        mLinkListener.onChangeLinkStateUnknownInterface(DEFAULT_PPP_IF, true);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onIpAddrAttachUnknownInterface(DEFAULT_PPP_IF, mLinkAddress);
        verifyZeroInteractions(mSemaphoreMock);
    }

    @Test
    public void testNotifyPppDisconnected() {
        mLinkListener = new PppLinkListener(mEntity, false, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onIpAddrAttach(mEntity.getId(), mLinkAddress);
        mLinkListener.onChangeLinkState(mEntity.getId(), false);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onIpAddrDetach(mEntity.getId(), mLinkAddress);
        verify(mSemaphoreMock).release();
    }

    @Test
    public void testOnIpAddressDetachWrongUuid() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        mLinkListener = new PppLinkListener(mEntity, false, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onIpAddrDetach(uuid, mLinkAddress);
        verifyZeroInteractions(mSemaphoreMock);
    }

    @Test
    public void testNotifyPppDisconnectedUnknownInterface() {
        mLinkListener = new PppLinkListener(mEntity, false, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onIpAddrAttach(mEntity.getId(), mLinkAddress);
        mLinkListener.onChangeLinkStateUnknownInterface(DEFAULT_PPP_IF, false);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onIpAddrDetachUnknownInterface("ppp1", mLinkAddress);
        verifyZeroInteractions(mSemaphoreMock);
        mLinkListener.onIpAddrDetachUnknownInterface(DEFAULT_PPP_IF, mLinkAddress);
        verify(mSemaphoreMock).release();
    }

    @Test
    public void testDisconnectOnRemoveLinkMonitoringTarget() {
        mLinkListener = new PppLinkListener(mEntity, false, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onRemoveLinkMonitoringTarget(mEntity.getId());
        verify(mSemaphoreMock).release();
    }

    @Test
    public void testDisconnectOnRemoveLinkMonitoringTargetWrongUuid() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        mLinkListener = new PppLinkListener(mEntity, false, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onRemoveLinkMonitoringTarget(uuid);
        verifyZeroInteractions(mSemaphoreMock);
    }

    @Test
    public void testConnectOnRemoveLinkMonitoringTarget() {
        mLinkListener = new PppLinkListener(mEntity, true, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onRemoveLinkMonitoringTarget(mEntity.getId());
        verifyZeroInteractions(mSemaphoreMock);
    }

    @Test
    public void testDisconnectOnRemoveUnknownInterface() {
        mLinkListener = new PppLinkListener(mEntity, false, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onRemoveUnknownInterface(DEFAULT_PPP_IF);
        verify(mSemaphoreMock).release();
    }

    @Test
    public void testDisconnectOnRemoveUnknownInterfaceWrongInterfaceName() {
        mLinkListener = new PppLinkListener(mEntity, false, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onRemoveUnknownInterface("ppp1");
        verifyZeroInteractions(mSemaphoreMock);
    }

    @Test
    public void testConnectOnRemoveUnknownInterface() {
        mLinkListener = new PppLinkListener(mEntity, true, mSemaphoreMock);
        addTestEntity(DEFAULT_PPP_IF);
        mLinkListener.onRemoveUnknownInterface(DEFAULT_PPP_IF);
        verifyZeroInteractions(mSemaphoreMock);
    }

    private void addTestEntity(String netRegexp) {
        ParcelUuid id = new ParcelUuid(UUID.randomUUID());
        when(mEntity.getId()).thenReturn(id);
        when(mEntity.getExtraData(eq(Constants.ExtraData.IFNAME))).thenReturn(netRegexp);
    }

    private void setupNetwork(String ifaceName) {
        NetworkDeviceInformation deviceInfo = Mockito.mock(NetworkDeviceInformation.class);
        Mockito.when(deviceInfo.getIfname()).thenReturn(ifaceName);
        mNetworkList.add(deviceInfo);
    }
}
