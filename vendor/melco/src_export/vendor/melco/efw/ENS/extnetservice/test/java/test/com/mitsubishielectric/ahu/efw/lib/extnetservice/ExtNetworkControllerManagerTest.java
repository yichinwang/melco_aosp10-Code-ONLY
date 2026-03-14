package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.spy;

import android.net.NetworkCapabilities;
import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ExtNetworkControllerManagerTest {

    private final TestCallback cb = new TestCallback();

    @Mock private MockBinder mIExtNetworkControllerBinder;
    private ExtNetworkControllerManager mExtNetworkControllerManager;

    @Test
    public void testAddEntity() throws RemoteException {
        Entity mockEntity = Mockito.mock(Entity.class);
        IEntityController mockController = Mockito.mock(IEntityController.class);

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(2))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addEntity(mockEntity, mockController, cb);

        mExtNetworkControllerManager.addEntity(mockEntity, mockController, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addEntity(null, mockController, cb);
                });

        mExtNetworkControllerManager.addEntity(mockEntity, null, cb);
        assertEquals(ResultCode.RC_OK.getCode(), (int) cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addEntity(null, null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addEntity(mockEntity, mockController, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addEntity(null, null, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.addEntity(mockEntity, mockController, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testAddLinkMonitoringTarget() throws RemoteException {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addLinkMonitoringTarget(mockUuid, cb);

        mExtNetworkControllerManager.addLinkMonitoringTarget(mockUuid, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addLinkMonitoringTarget(null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addLinkMonitoringTarget(mockUuid, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addLinkMonitoringTarget(null, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.addLinkMonitoringTarget(mockUuid, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testRemoveLinkMonitoringTarget() throws RemoteException {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removeLinkMonitoringTarget(mockUuid, cb);

        mExtNetworkControllerManager.removeLinkMonitoringTarget(mockUuid, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeLinkMonitoringTarget(null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeLinkMonitoringTarget(null, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeLinkMonitoringTarget(mockUuid, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.removeLinkMonitoringTarget(mockUuid, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testAddTopEntity() throws RemoteException {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);
        Entity mockTop = Mockito.mock(Entity.class);
        List<ParcelUuid> mockList = new ArrayList<>();
        mockList.add(Mockito.mock(ParcelUuid.class));
        mockList.add(Mockito.mock(ParcelUuid.class));
        IEntityController mockController = Mockito.mock(IEntityController.class);

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(3))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addTopEntity(mockTop, mockList, mockController, cb);

        mExtNetworkControllerManager.addTopEntity(mockTop, mockList, mockController, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addTopEntity(null, mockList, mockController, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addTopEntity(mockTop, null, mockController, cb);
                });

        mExtNetworkControllerManager.addTopEntity(mockTop, mockList, null, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addTopEntity(null, null, null, cb);
                });

        mockList.clear();

        mExtNetworkControllerManager.addTopEntity(mockTop, mockList, mockController, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addTopEntity(
                            mockTop, mockList, mockController, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addTopEntity(null, null, null, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.addTopEntity(mockTop, mockList, mockController, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testGetService() throws RemoteException {
        IExtNetworkServiceBinder mock = Mockito.mock(IExtNetworkServiceBinder.class);
        Mockito.doAnswer(t -> mock).when(mIExtNetworkControllerBinder).getService();

        assertSame(mock, mExtNetworkControllerManager.getService());

        ExtNetworkControllerManager.setBinder(null);
        assertNull(mExtNetworkControllerManager.getService());
    }

    @Test
    public void testGetServiceWithException() throws RemoteException {
        Mockito.doThrow(new RemoteException()).when(mIExtNetworkControllerBinder).getService();
        assertNull(mExtNetworkControllerManager.getService());
    }

    @Test
    public void testRemoveEntity() throws RemoteException {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removeEntity(mockUuid, cb);

        mExtNetworkControllerManager.removeEntity(mockUuid, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeEntity(null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeEntity(null, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeEntity(mockUuid, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.removeEntity(mockUuid, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testSetAvailable() throws RemoteException {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(2))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .setAvailable(mockUuid, true, cb);

        mExtNetworkControllerManager.setAvailable(mockUuid, true, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        mExtNetworkControllerManager.setAvailable(mockUuid, false, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setAvailable(null, false, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setAvailable(mockUuid, false, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setAvailable(null, false, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.setAvailable(mockUuid, false, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testSetAvailableWithoutRequest() {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);

        int result = mExtNetworkControllerManager.setAvailableWithoutRequest(mockUuid, true);
        assertEquals(ResultCode.RC_OK.getCode(), result);

        result = mExtNetworkControllerManager.setAvailableWithoutRequest(mockUuid, false);
        assertEquals(ResultCode.RC_OK.getCode(), result);

        result = mExtNetworkControllerManager.setAvailableWithoutRequest(null, false);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);
    }

    @Test
    public void testSetExtraData() throws RemoteException {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);
        String testKey = "testKey";
        String testValue = "testValue";

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(3))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .setExtraData(mockUuid, testKey, testValue, cb);

        mExtNetworkControllerManager.setExtraData(mockUuid, testKey, testValue, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        mExtNetworkControllerManager.setExtraData(mockUuid, "", "", cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setExtraData(null, testKey, testValue, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setExtraData(null, null, testValue, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setExtraData(mockUuid, null, testValue, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setExtraData(null, null, null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setExtraData(mockUuid, testKey, testValue, null);
                });

        mExtNetworkControllerManager.setExtraData(mockUuid, testKey, null, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.setAvailable(mockUuid, true, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testSetExtraDataWithoutRequest() {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);
        String testKey = "testKey";
        String testValue = "testValue";

        int result =
                mExtNetworkControllerManager.setExtraDataWithoutRequest(
                        mockUuid, testKey, testValue);
        assertEquals(ResultCode.RC_OK.getCode(), result);

        result = mExtNetworkControllerManager.setExtraDataWithoutRequest(mockUuid, "", "");
        assertEquals(ResultCode.RC_OK.getCode(), result);

        result = mExtNetworkControllerManager.setExtraDataWithoutRequest(null, testKey, testValue);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);

        result = mExtNetworkControllerManager.setExtraDataWithoutRequest(null, null, testValue);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);

        result = mExtNetworkControllerManager.setExtraDataWithoutRequest(mockUuid, null, testValue);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);

        mExtNetworkControllerManager.setExtraDataWithoutRequest(null, null, null);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);
    }

    @Test
    public void testSetFlag() throws RemoteException {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);
        String testKey = "testKey";

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(3))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .setFlag(mockUuid, testKey, true, cb);

        mExtNetworkControllerManager.setFlag(mockUuid, testKey, true, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        mExtNetworkControllerManager.setFlag(mockUuid, testKey, false, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setFlag(null, testKey, false, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setFlag(null, null, false, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setFlag(mockUuid, null, false, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setFlag(mockUuid, testKey, false, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.setFlag(mockUuid, testKey, false, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testSetFlagWithoutRequest() {
        ParcelUuid mockUuid = Mockito.mock(ParcelUuid.class);
        String testKey = "testKey";

        int result = mExtNetworkControllerManager.setFlagWithoutRequest(mockUuid, testKey, true);
        assertEquals(ResultCode.RC_OK.getCode(), result);

        result = mExtNetworkControllerManager.setFlagWithoutRequest(mockUuid, testKey, false);
        assertEquals(ResultCode.RC_OK.getCode(), result);

        result = mExtNetworkControllerManager.setFlagWithoutRequest(null, testKey, false);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);

        result = mExtNetworkControllerManager.setFlagWithoutRequest(null, null, false);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);

        result = mExtNetworkControllerManager.setFlagWithoutRequest(mockUuid, null, false);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);
    }

    @Test
    public void testAddRoute() throws RemoteException {
        String testIpPrefix = "192.168.99.0/24";
        String testGateway = "192.168.99.30";
        String testIface = "testIface";
        String testProto = "testProto";
        String testScope = "";
        String testTable = "local";
        String testSrc = "192.168.99.1";
        LinuxRoute linuxRoute =
                spy(
                        new LinuxRoute(
                                testIpPrefix,
                                testGateway,
                                testIface,
                                testProto,
                                testScope,
                                testTable,
                                testSrc));

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addRoute(eq(linuxRoute), eq(cb));

        mExtNetworkControllerManager.addRoute(linuxRoute, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.addRoute(linuxRoute, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testAddRouteWithNull() throws RemoteException {
        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addRoute(null, cb);
                });
    }

    @Test
    public void testAddIpRule() throws RemoteException {
        String testIpPrefix = "192.168.99.0/24";
        String testIface = "testIface";
        String testTable = "main";
        LinuxIpRule linuxIpRule = spy(new LinuxIpRule(testIface, testIpPrefix, testTable));

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addIpRule(eq(linuxIpRule), eq(cb));

        mExtNetworkControllerManager.addIpRule(linuxIpRule, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.addIpRule(linuxIpRule, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addIpRule(null, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addIpRule(linuxIpRule, null);
                });
    }

    @Test
    public void testAddIpRuleWithNull() throws RemoteException {
        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addIpRule(null, cb);
                });
    }

    @Test
    public void testAddVlan() throws RemoteException {
        String testIface = "textIface";
        int testVlanId = 1;

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(2))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addVlan(testIface, testVlanId, cb);

        mExtNetworkControllerManager.addVlan(testIface, testVlanId, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addVlan(null, testVlanId, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addVlan(testIface, testVlanId, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.addVlan(testIface, testVlanId, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testRequestChangeIpFilter() throws RemoteException {
        NetFilterCommand mockCommand = Mockito.mock(NetFilterCommand.class);

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addIpFilter(mockCommand, cb);

        mExtNetworkControllerManager.addIpFilter(mockCommand, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addIpFilter(null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addIpFilter(mockCommand, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.addIpFilter(null, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.addIpFilter(mockCommand, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testRemoveRoute() throws RemoteException {
        String testIpPrefix = "192.168.99.0/24";
        String testGateway = "192.168.99.30";
        String testIface = "testIface";
        String testProto = "testProto";
        String testScope = "";
        String testTable = "local";
        String testSrc = "192.168.99.1";
        LinuxRoute linuxRoute =
                spy(
                        new LinuxRoute(
                                testIpPrefix,
                                testGateway,
                                testIface,
                                testProto,
                                testScope,
                                testTable,
                                testSrc));

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removeRoute(linuxRoute, cb);

        mExtNetworkControllerManager.removeRoute(linuxRoute, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeRoute(null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeRoute(linuxRoute, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.removeRoute(linuxRoute, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testRemoveIpRule() throws RemoteException {
        String testIpPrefix = "192.168.99.0/24";
        String testIface = "testIface";
        String testTable = "main";
        LinuxIpRule linuxIpRule = spy(new LinuxIpRule(testIface, testIpPrefix, testTable));

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removeIpRule(linuxIpRule, cb);

        mExtNetworkControllerManager.removeIpRule(linuxIpRule, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeIpRule(null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeIpRule(linuxIpRule, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.removeIpRule(linuxIpRule, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testRemoveVlan() throws RemoteException {
        String testIface = "testIface";

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removeVlan(testIface, cb);

        mExtNetworkControllerManager.removeVlan(testIface, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeVlan(null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeVlan(testIface, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.removeVlan(null, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.removeVlan(testIface, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testSetLinkProperties() throws RemoteException {
        LinkProperties mockProp = Mockito.mock(LinkProperties.class);

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .setLinkProperties(mockProp, cb);

        mExtNetworkControllerManager.setLinkProperties(mockProp, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setLinkProperties(null, cb);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setLinkProperties(null, null);
                });

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setLinkProperties(mockProp, null);
                });

        ExtNetworkControllerManager.setBinder(null);
        mExtNetworkControllerManager.setLinkProperties(mockProp, cb);
        assertEquals(ResultCode.RC_BINDER_IS_NULL.getCode(), cb.getResult());
    }

    @Test
    public void testAsBinder() {
        assertEquals(mIExtNetworkControllerBinder, mExtNetworkControllerManager.asBinder());
        assertNotNull(mExtNetworkControllerManager.asBinder());
    }

    @Test
    public void testCallbackBinderWithRemoteException() throws RemoteException {
        LinkProperties mockProp = Mockito.mock(LinkProperties.class);

        Mockito.doThrow(new RemoteException())
                .when(mIExtNetworkControllerBinder)
                .setLinkProperties(mockProp, cb);

        mExtNetworkControllerManager.setLinkProperties(mockProp, cb);
        assertEquals(ResultCode.RC_REMOTE_EXCEPTION.getCode(), cb.getResult());
    }

    @Test
    public void testCallbackBinderWithDeadObjectException() throws RemoteException {
        LinkProperties mockProp = Mockito.mock(LinkProperties.class);

        Mockito.doThrow(new DeadObjectException())
                .when(mIExtNetworkControllerBinder)
                .setLinkProperties(mockProp, cb);

        mExtNetworkControllerManager.setLinkProperties(mockProp, cb);
        assertEquals(ResultCode.RC_BINDER_IS_DEAD.getCode(), cb.getResult());
    }

    @Test
    public void testNotifyCallbackIfExceptionCatchedWithRemoteException() throws RemoteException {
        LinkProperties mockProp = Mockito.mock(LinkProperties.class);
        TestCallback callback =
                new TestCallback() {
                    @Override
                    public void onFinish(int i, String s) throws RemoteException {
                        super.mResult = i;
                        throw new RemoteException();
                    }
                };
        Mockito.doThrow(new DeadObjectException())
                .when(mIExtNetworkControllerBinder)
                .setLinkProperties(mockProp, callback);

        mExtNetworkControllerManager.setLinkProperties(mockProp, callback);
        assertEquals(ResultCode.RC_BINDER_IS_DEAD.getCode(), callback.getResult());
    }

    @Test
    public void testAddPpp() throws RemoteException {
        PppConnectionCommand pppConnectionCommand =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/dev/tty/ACM1",
                        "/path/to/chatscript",
                        "/path/to/options/file",
                        null,
                        null,
                        null);

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addPpp(pppConnectionCommand, cb);

        mExtNetworkControllerManager.addPpp(pppConnectionCommand, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
    }

    @Test
    public void testRemovePpp() throws RemoteException {
        int testPppId = 404;

        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removePpp(testPppId, cb);

        mExtNetworkControllerManager.removePpp(testPppId, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
    }

    @Test
    public void testSetInterfaceStatus() throws RemoteException {
        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(2))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .setInterfaceStatus("testIface", true, cb);

        mExtNetworkControllerManager.setInterfaceStatus("testIface", true, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());

        assertIllegalArgumentException(
                t -> {
                    mExtNetworkControllerManager.setInterfaceStatus(null, true, cb);
                });
    }

    @Test
    public void testSetDefaultPolicy() throws RemoteException {
        int type = 9;
        NetworkCapabilities capabilities = new NetworkCapabilities();
        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(3))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .setDefaultPolicy(type, capabilities, true, cb);

        mExtNetworkControllerManager.setDefaultPolicy(type, capabilities, true, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
    }

    @Test
    public void testReplacePolicies() throws RemoteException {
        int type = 9;
        NetworkCapabilities capabilities = new NetworkCapabilities();
        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(3))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .replacePolicies(type, capabilities, Collections.emptyList(), cb);

        mExtNetworkControllerManager.replacePolicies(
                type, capabilities, Collections.emptyList(), cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
    }

    @Test
    public void testChangeModemControlFlag() throws RemoteException {
        String devicePath = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.MODEM_CTL_RTS;
        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(3))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .changeModemControlFlag(devicePath, flag, true, cb);

        mExtNetworkControllerManager.changeModemControlFlag(devicePath, flag, true, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
    }

    @Test
    public void testGetModemControlFlags() throws RemoteException {
        String devicePath = "/dev/ttyACM0";
        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .getModemControlFlags(devicePath, cb);

        mExtNetworkControllerManager.getModemControlFlags(devicePath, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
    }

    @Test
    public void testAddArpEntry() throws RemoteException {
        ArpEntry arpEntry = new ArpEntry();
        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addArpEntry(arpEntry, cb);

        mExtNetworkControllerManager.addArpEntry(arpEntry, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
    }

    @Test
    public void testRemoveArpEntry() throws RemoteException {
        ArpEntry arpEntry = new ArpEntry();
        Mockito.doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "method is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removeArpEntry(arpEntry, cb);

        mExtNetworkControllerManager.removeArpEntry(arpEntry, cb);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
    }

    @Before
    public void setUp() throws Exception {
        ExtNetworkControllerManager.setBinder(mIExtNetworkControllerBinder);
        mExtNetworkControllerManager = ExtNetworkControllerManager.getInstance();
    }

    private abstract static class MockBinder extends IExtNetworkControllerBinder.Stub {}

    public void assertIllegalArgumentException(BinderInvoker b) throws RemoteException {
        try {
            b.invoke(mIExtNetworkControllerBinder);
            fail("IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            // The correct execution path
        }
    }

    private static class TestCallback implements IResultCallback {

        private int mResult = -1;

        @Override
        public void onFinish(int i, String s) throws RemoteException {
            mResult = i;
        }

        public int getResult() {
            return mResult;
        }

        @Override
        public IBinder asBinder() {
            return null;
        }
    }

    private interface BinderInvoker {
        void invoke(IExtNetworkControllerBinder binder) throws RemoteException;
    }
}
