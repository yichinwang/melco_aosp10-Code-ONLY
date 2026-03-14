/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.net.INetworkManagementEventObserver;
import android.net.LinkAddress;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentExt;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtnetdClient.class, ExtNetworkService.class})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
public class REF_4630_LinkStateHandlingTest extends EnsEnvironmentExt {

    private INetworkManagementEventObserver mLinkMonitor;
    private ILinkEventListener mListner;
    private EntityManager mEntityManager;
    private final String ETH2_IFACE_NAME = "eth2";
    private Entity mEth2Entity;

    @Before
    public void setUp() throws Exception {
        setNativeConfigPath("integrationtest/res/xml/ref_4630_test_config.xml");
        init();
        startService();

        try {
            mEntityManager = (EntityManager) getField(mServiceBinder, "mEntityManager");

        } catch (IllegalAccessException | NoSuchFieldException e) {
            fail("Reflection access failed");
        }

        mListner = Mockito.mock(ILinkEventListener.class);
        when(mListner.asBinder()).thenReturn(mock(IBinder.class));
        EntityQuery entityQuery = new EntityQuery();
        mServiceBinder.registerLinkEventListener(mListner, entityQuery);

        AndroidOsCumulativeMock aospMock = getMock(AndroidOsCumulativeMock.class);
        mLinkMonitor = aospMock.getLinkMonitor();

        mEth2Entity = new Entity(Entity.EntityType.LINK);
        mEth2Entity.setExtraData(IFNAME, ETH2_IFACE_NAME);
        mEntityManager.addEntity(mEth2Entity, null);
    }

    @Test
    public void testOnAddLinkMonitoringTarget() throws RemoteException {
        ParcelUuid uuid = mEth2Entity.getId();
        ((LinkMonitor) mLinkMonitor).addLinkMonitoringTarget(uuid);

        mLinkMonitor.interfaceAdded("eth2");

        verify(mListner, times(1)).onAddMonitoringTarget(uuid);
    }

    @Test
    public void testOnAddUnknownInterface() throws RemoteException {
        String unknowInterfaceName = "UnkIfaceNm";

        try {
            mLinkMonitor.interfaceAdded(unknowInterfaceName);
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        verify(mListner, times(1)).onAddUnknownInterface(unknowInterfaceName);
    }

    @Test
    public void testOnChangeLinkStateUnknownInterface() throws RemoteException {
        String unknowInterfaceName = "UnkIfaceNm";

        try {
            mLinkMonitor.interfaceStatusChanged(unknowInterfaceName, false);
            mLinkMonitor.interfaceStatusChanged("eth_link", false);

        } catch (RemoteException e) {
            e.printStackTrace();
        }

        verify(mListner, times(1)).onChangeLinkStateUnknownInterface(unknowInterfaceName, false);
    }

    @Test
    public void testOnIpAddrAttachUnknownInterface() throws RemoteException {
        LinkAddress linkAddress = Mockito.mock(LinkAddress.class);
        String ifacename = "eth3";

        try {
            mLinkMonitor.addressUpdated(ifacename, linkAddress);

        } catch (RemoteException e) {
            e.printStackTrace();
        }
        verify(mListner, times(1)).onIpAddrAttachUnknownInterface(ifacename, linkAddress);
    }

    @Test
    public void testOnIpAddrDetachUnknownInterface() throws RemoteException {
        LinkAddress linkAddress = Mockito.mock(LinkAddress.class);
        String ifacename = "eth3";

        try {
            mLinkMonitor.addressRemoved(ifacename, linkAddress);

        } catch (RemoteException e) {
            e.printStackTrace();
        }

        verify(mListner, times(1)).onIpAddrDetachUnknownInterface(ifacename, linkAddress);
    }

    @Test
    public void testOnChangeLinkState() throws RemoteException {
        ParcelUuid uuid = mEth2Entity.getId();

        try {
            ((LinkMonitor) mLinkMonitor).addLinkMonitoringTarget(uuid);
            mLinkMonitor.interfaceStatusChanged(ETH2_IFACE_NAME, false);

        } catch (RemoteException e) {
            e.printStackTrace();
        }

        verify(mListner, times(1)).onChangeLinkState(uuid, false);
    }

    @Test
    public void testOnIpAddrAttach() throws RemoteException {
        ParcelUuid uuid = mEth2Entity.getId();
        LinkAddress linkAddress = Mockito.mock(LinkAddress.class);

        try {
            ((LinkMonitor) mLinkMonitor).addLinkMonitoringTarget(uuid);
            mLinkMonitor.addressUpdated(ETH2_IFACE_NAME, linkAddress);

        } catch (RemoteException e) {
            e.printStackTrace();
        }

        verify(mListner, times(1)).onIpAddrAttach(uuid, linkAddress);
    }

    @Test
    public void testOnIpAddrDetach() throws RemoteException {
        ParcelUuid uuid = mEth2Entity.getId();
        LinkAddress linkAddress = Mockito.mock(LinkAddress.class);

        try {
            ((LinkMonitor) mLinkMonitor).addLinkMonitoringTarget(uuid);
            mLinkMonitor.addressRemoved(ETH2_IFACE_NAME, linkAddress);

        } catch (RemoteException e) {
            e.printStackTrace();
        }

        verify(mListner, times(1)).onIpAddrDetach(uuid, linkAddress);
    }

    @Test
    public void testOnRemoveLinkMonitoringTarget() throws RemoteException {
        ParcelUuid uuid = mEth2Entity.getId();

        ((LinkMonitor) mLinkMonitor).addLinkMonitoringTarget(uuid);
        ((LinkMonitor) mLinkMonitor).removeLinkMonitoringTarget(uuid);

        verify(mListner, times(1)).onRemoveLinkMonitoringTarget(uuid);
    }

    @Test
    public void testOnRemoveUnknownInterface() throws RemoteException {
        final String ifaceName = "eth3";

        try {
            mLinkMonitor.interfaceRemoved(ifaceName);
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        verify(mListner, times(1)).onRemoveUnknownInterface(ifaceName);
    }
}
