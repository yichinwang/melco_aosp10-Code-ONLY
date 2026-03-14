/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_OK;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.os.Build;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentRealBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif.NativeIFPlugin;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan.VlanEntityController;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan.VlanPlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
@PrepareForTest(VlanPlugin.class)
public class REF_4588_SynchronizePluginSetAvailable extends EnsEnvironmentRealBinder {

    private Context mContext;
    private ExtNetworkServiceBinder mServiceBinder;
    private ExtNetworkControllerBinder mControllerBinder;
    private IExtnetdClient mExtnetdClient;

    @Before
    public void setUpBinders() {
        mExtnetdClient = getExtnetdClient();

        Map<Class<?>, Object> objectMap =
                setUpRealBinders(
                        Map.of(
                                IExtnetdClient.class,
                                mExtnetdClient,
                                LinkMonitor.class,
                                getLinkMonitor()),
                        ExtNetworkServiceBinder.class,
                        ExtNetworkControllerBinder.class);

        mServiceBinder = (ExtNetworkServiceBinder) objectMap.get(ExtNetworkServiceBinder.class);
        mControllerBinder =
                (ExtNetworkControllerBinder) objectMap.get(ExtNetworkControllerBinder.class);
        mContext = (Context) objectMap.get(Context.class);

        ExtNetworkManager.setBinder(mServiceBinder);
        ExtNetworkControllerManager.setBinder(mControllerBinder);
    }

    @Before
    public void setUpEnvironment() {
        Build.setBuildTypeDebug();
        Properties.set(
                Constants.PROP_NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH,
                "integrationtest/res/xml/ref_4588_native_test_config.xml");
        Properties.set(
                Constants.PROP_VLAN_PLUGIN_DEBUG_CONFIG_PATH,
                "integrationtest/res/xml/ref_4588_vlan_test_config.xml");
    }

    @Test
    public void testNativeIfPlugin() throws RemoteException {
        registerNativeIFPlugin();
        Entity link = getLinkByName("link");
        String ifname = link.getExtraData(Constants.ExtraData.IFNAME);
        setAvailable(link);
        verify(mExtnetdClient).setInterfaceStatus(eq(ifname), eq(true), any());
    }

    @Test
    public void testVlanPlugin() throws Exception {
        VlanEntityController controller = spy(new VlanEntityController());
        when(controller.requestSetAvailable(any(), anyBoolean())).thenReturn(true);
        PowerMockito.whenNew(VlanEntityController.class).withAnyArguments().thenReturn(controller);

        registerNativeIFPlugin();
        registerVlanPlugin();
        Entity link = getLinkByName("link_vlan");
        setAvailable(link);
        verify(controller).requestSetAvailable(link.getId(), true);
    }

    private IExtnetdClient getExtnetdClient() {
        IExtnetdClient client = mock(IExtnetdClient.class);
        when(client.getNetworkInterfaces()).thenReturn(Map.of("ifname", false));
        doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(2);
                            callback.onFinish(RC_OK.getCode(), "");
                            return null;
                        })
                .when(client)
                .setInterfaceStatus(anyString(), anyBoolean(), any());
        return client;
    }

    private LinkMonitor getLinkMonitor() {
        LinkMonitor monitor = mock(LinkMonitor.class);
        when(monitor.addLinkMonitoringTarget(any())).thenReturn(RC_OK);
        return monitor;
    }

    private void registerNativeIFPlugin() {
        NativeIFPlugin plugin = new NativeIFPlugin(mContext);
        plugin.onRegister(mControllerBinder);
    }

    private void registerVlanPlugin() {
        VlanPlugin plugin = new VlanPlugin(mContext);
        plugin.onRegister(mControllerBinder);
    }

    private Entity getLinkByName(String name) {
        EntityQuery query = new EntityQuery().isLink().eqName(name);
        Entity link = mServiceBinder.getEntitiesByQuery(query).stream().findFirst().orElse(null);
        assertNotNull("Failed to find link: " + name, link);
        return link;
    }

    private void setAvailable(Entity link) throws RemoteException {
        IResultCallback callback = mock(IResultCallback.class);
        mControllerBinder.setAvailable(link.getId(), true, callback);
        verify(callback, timeout(1000)).onFinish(eq(RC_OK.getCode()), any());
    }
}
