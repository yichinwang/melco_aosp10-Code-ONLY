package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.os.Build;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironment;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif.NativeIFPlugin;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan.VlanEntityListener;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan.VlanPlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import java.io.File;
import java.util.List;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.sun.org.apache.xerces.*",
    "javax.xml.*",
    "org.xml.*",
    "org.w3c.*",
})
public class REF_4360_VlanPluginTest extends EnsEnvironment {

    @Mock private static ExtNetworkServiceBinder mServiceBinder;
    @Mock private static IBinder mServiceIBinder;
    @Mock private static IExtNetworkControllerBinder mControllerBinder;
    @Mock private static IBinder mControllerIBinder;
    @Mock private static Context mPluginContext;

    private static EntityManager mEntityManager;

    @BeforeClass
    public static void setUpMocks() throws Exception {
        MockitoAnnotations.initMocks(new REF_4360_VlanPluginTest());

        setUpConfigs();
        setUpControllerBinder();
        setUpServiceBinder();
    }

    @Before
    public void setUp() {
        clearInvocations();

        NativeIFPlugin nativeIFPlugin = new NativeIFPlugin(mPluginContext);
        VlanPlugin vlanPlugin = new VlanPlugin(mPluginContext);
        mEntityManager = new EntityManager();

        nativeIFPlugin.onRegister(mControllerBinder);
        vlanPlugin.onRegister(mControllerBinder);
    }

    @Test
    public void testOnRegister() throws Exception {
        EntityQuery linkQuery = new EntityQuery().eqName("link_vlan");
        EntityQuery pathNodeQuery = new EntityQuery().eqName("pathnode_vlan");
        EntityQuery pathQuery = new EntityQuery().eqName("path_vlan");

        verify(mServiceBinder).registerEntityEventListener(any(VlanEntityListener.class), any());
        verify(mControllerBinder).addTopEntity(argThat(linkQuery::eval), any(), any(), any());
        verify(mControllerBinder).addTopEntity(argThat(pathNodeQuery::eval), any(), any(), any());
        verify(mControllerBinder).addTopEntity(argThat(pathQuery::eval), any(), any(), any());
    }

    @Test
    public void testOnAdd() throws RemoteException {
        Entity link = getEntity(new EntityQuery().eqName("link"));
        Entity link_vlan = getEntity(new EntityQuery().eqName("link_vlan"));
        assertNotNull(link);
        assertNotNull(link_vlan);

        String ifName = link.getExtraData(Constants.ExtraData.IFNAME);
        int vlan_id = Utils.getIntFromStr(link_vlan.getExtraData(Constants.ExtraData.VLANPLG_VID));
        assertNotEquals(vlan_id, Constants.INT_ERROR_VALUE);

        verify(mControllerBinder).addTopEntity(eq(link), any(), any(), any());
        verify(mControllerBinder).addVlan(eq(ifName), eq(vlan_id), any());
    }

    @Test
    public void testOnRemove() throws RemoteException {
        Entity link_vlan = getEntity(new EntityQuery().eqName("link_vlan"));
        assertNotNull(link_vlan);

        String ifName = link_vlan.getExtraData(Constants.ExtraData.IFNAME);

        mEntityManager.removeEntity(link_vlan.getId());
        verify(mControllerBinder).removeVlan(eq(ifName), any());
    }

    private static void setUpConfigs() {
        Build.setBuildTypeDebug();

        String vlanConfigPath = "integrationtest/res/xml/ref_4360_vlan_test_config.xml";
        assertTrue(new File(vlanConfigPath).exists());
        Properties.set(Constants.PROP_VLAN_PLUGIN_DEBUG_CONFIG_PATH, vlanConfigPath);

        String nativeConfigPath = "integrationtest/res/xml/ref_4360_native_test_config.xml";
        assertTrue(new File(nativeConfigPath).exists());
        Properties.set(Constants.PROP_NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH, nativeConfigPath);
    }

    private static void setUpServiceBinder() {
        when(mServiceBinder.asBinder()).thenReturn(mServiceIBinder);
        when(mServiceIBinder.queryLocalInterface(anyString())).thenReturn(mServiceBinder);
        when(mServiceBinder.registerEntityEventListener(any(VlanEntityListener.class), any()))
                .thenReturn(ResultCode.RC_OK.getCode());

        when(mServiceBinder.getEntitiesByQuery(any()))
                .thenAnswer(
                        invocation -> {
                            EntityQuery query = invocation.getArgument(0);
                            return mEntityManager.getEntitiesByQuery(query);
                        });

        when(mServiceBinder.registerEntityEventListener(any(), any()))
                .thenAnswer(
                        invocation -> {
                            IEntityEventListener listener = invocation.getArgument(0);
                            EntityQuery query = invocation.getArgument(1);

                            mEntityManager.registerListener(listener, query);
                            return null;
                        });
        when(mServiceBinder.getEntity(any()))
                .thenAnswer(
                        invocation -> {
                            ParcelUuid uuid = invocation.getArgument(0);
                            List<Entity> entities =
                                    mEntityManager.getEntitiesByQuery(new EntityQuery().eqId(uuid));
                            return entities.get(0);
                        });
    }

    private static void setUpControllerBinder() throws RemoteException {
        when(mControllerBinder.asBinder()).thenReturn(mControllerIBinder);
        when(mControllerIBinder.queryLocalInterface(anyString())).thenReturn(mControllerBinder);
        when(mControllerBinder.getService()).thenReturn(mServiceBinder);

        doAnswer(
                        invocation -> {
                            Entity entity = invocation.getArgument(0);
                            IEntityController controller = invocation.getArgument(1);
                            IResultCallback callback = invocation.getArgument(2);

                            ResultCode resultCode = mEntityManager.addEntity(entity, controller);
                            if (!resultCode.equals(ResultCode.RC_OK))
                                fail("Result code is not RC_OK");

                            callback.onFinish(resultCode.getCode(), "");
                            return null;
                        })
                .when(mControllerBinder)
                .addEntity(any(), any(), any());

        doAnswer(
                        invocation -> {
                            Entity entity = invocation.getArgument(0);
                            List<ParcelUuid> lowers = invocation.getArgument(1);
                            IEntityController controller = invocation.getArgument(2);
                            IResultCallback callback = invocation.getArgument(3);

                            ResultCode resultCode =
                                    mEntityManager.addTopEntity(entity, lowers, controller);

                            if (!resultCode.equals(ResultCode.RC_OK))
                                fail("Result code is not RC_OK");

                            callback.onFinish(resultCode.getCode(), "");
                            return null;
                        })
                .when(mControllerBinder)
                .addTopEntity(any(), any(), any(), any());

        doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(2);
                            callback.onFinish(ResultCode.RC_OK.getCode(), "");
                            return null;
                        })
                .when(mControllerBinder)
                .addVlan(anyString(), anyInt(), any());

        doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(1);
                            callback.onFinish(ResultCode.RC_OK.getCode(), "");
                            return null;
                        })
                .when(mControllerBinder)
                .removeVlan(anyString(), any());
    }

    private static void clearInvocations() {
        Mockito.clearInvocations(mServiceBinder);
        Mockito.clearInvocations(mServiceIBinder);
        Mockito.clearInvocations(mControllerBinder);
        Mockito.clearInvocations(mControllerIBinder);
        Mockito.clearInvocations(mPluginContext);
    }

    private static Entity getEntity(EntityQuery query) {
        return mEntityManager.getEntitiesByQuery(query).stream().findFirst().orElse(null);
    }
}
