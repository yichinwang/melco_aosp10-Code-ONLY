/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import android.content.Context;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.NetworkPolicyHelper;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.extnetservice.networkprovider.NetworkAgentProvider;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.PluginUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginsHelper;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class REF_14713_ArpTableModificationTest {

    private static final String CONFIG_PATH = "integrationtest/res/xml/ref_14713_test_config.xml";

    @Mock private ExtNetworkServiceBinder mBinder;
    @Mock private EntityManager mEntityManager;
    @Mock private LinkMonitor mLinkMonitor;
    @Mock private IExtnetdClient mExtnetdClient;
    @Mock private NetworkAgentProvider mAgentProvider;
    @Mock private Context mContext;
    @Mock private ThreadPoolExecutor mExecutor;
    @Mock private NetworkPolicyHelper mPolicyHelper;

    private IReader mPluginConfig;

    @Test
    public void testAddArpEntriesOnPluginRegistration() {
        mPluginConfig = new Reader(CONFIG_PATH);
        IExtNetworkControllerBinder controllerBinder =
                new ExtNetworkControllerBinder(
                        mBinder,
                        mEntityManager,
                        mLinkMonitor,
                        mExtnetdClient,
                        mAgentProvider,
                        mContext,
                        mExecutor,
                        mPolicyHelper);
        IExtNetworkServiceBinder serviceBinder = new MockServiceBinder(controllerBinder);
        ExtNetworkManager.setBinder(serviceBinder.asBinder());

        TestPlugin plugin = new TestPlugin();
        ExtNetworkManager.getInstance().registerPlugin(plugin);
        Mockito.verify(mExtnetdClient, Mockito.times(2))
                .addArpEntry(Mockito.any(ArpEntry.class), Mockito.any(IResultCallback.class));
    }

    private static class MockServiceBinder extends ExtNetworkServiceBinderAdapter {

        private final IExtNetworkControllerBinder mControllerBinder;

        MockServiceBinder(IExtNetworkControllerBinder controllerBinder) {
            mControllerBinder = controllerBinder;
        }

        @Override
        public int registerPlugin(IExtNetworkPlugin iExtNetworkPlugin) {
            try {
                iExtNetworkPlugin.onRegister(mControllerBinder);
            } catch (RemoteException e) {
                // nop
            }
            return ResultCode.RC_OK.getCode();
        }
    }

    private class TestPlugin extends IExtNetworkPlugin.Stub {

        @Override
        public void onRegister(IExtNetworkControllerBinder controllerBinder) {
            ExtNetworkControllerManager.setBinder(controllerBinder.asBinder());
            PluginsHelper pluginsHelper = new PluginsHelper(controllerBinder);
            List<Entity> links =
                    pluginsHelper.getEntities(mPluginConfig, new EntityQuery().isLink());
            Entity link = links.iterator().next();
            if (link != null) {
                PluginUtils.configureLinkByEntity(link);
            }
        }
    }
}
