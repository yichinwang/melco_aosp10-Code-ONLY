/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_OK;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkAgent;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentRealBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.NetworkPolicyHelper;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.extnetservice.networkprovider.NetworkAgentProvider;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif.NativeIFPlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ConnectivityManager.class, NetworkAgent.class, NetworkDeviceInformation.class})
@PowerMockIgnore({
    "com.sun.org.apache.xerces.*",
    "javax.xml.*",
    "org.xml.*",
    "org.w3c.*",
})
public class REF_4734_NetworkCapabilitiesTest extends EnsEnvironmentRealBinder {

    private static final int TIMEOUT_SEC = 60;
    private static final int ENTITY_COUNT = 3;

    private AndroidOsCumulativeMock mAndroidMock = getMock(AndroidOsCumulativeMock.class);
    private ExtNetworkControllerBinder mControllerBinder;
    private NetworkAgentProvider mNetworkAgentProvider;

    private final Semaphore mEntitySemaphore = new Semaphore(ENTITY_COUNT, true);
    private final ConnectivityManager mConnectivityManager = new ConnectivityManager();

    private boolean mSetCapsCalled;

    @Before
    public void setUp() throws Exception {
        mAndroidMock = getMock(AndroidOsCumulativeMock.class);
        setUpConfigs();
        setUpBinders();
        setUpStaticMocks();
        registerPlugin();
    }

    @Test
    public void testRegisterNetworkAgent() {
        NetworkAgent networkAgent = mConnectivityManager.getNetworkAgent();
        assertNotNull(networkAgent);
        assertEquals("ifname", networkAgent.getLinkProperties().getInterfaceName());
    }

    @Test
    public void testSendCapsOnAvailableFalse() {
        ExtNetworkManager manager = ExtNetworkManager.getInstance();
        Entity path =
                manager.getEntitiesByQuery(new EntityQuery().isPath()).stream()
                        .findFirst()
                        .orElse(null);
        assertNotNull(path);
        ChangeAvailableEvent event = new ChangeAvailableEvent(false);
        mNetworkAgentProvider.onAvailableChange(path.getId(), event);

        assertTrue(mSetCapsCalled);
    }

    private static void setUpConfigs() {
        Build.setBuildTypeDebug();

        String nativeConfigPath = "integrationtest/res/xml/ref_4734_test_config.xml";
        assertTrue(new File(nativeConfigPath).exists());
        Properties.set(Constants.PROP_NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH, nativeConfigPath);
    }

    private class ExtNetCtrlBinderWithSemaphore extends ExtNetworkControllerBinder {
        public ExtNetCtrlBinderWithSemaphore(
                @NonNull ExtNetworkServiceBinder binder,
                @NonNull EntityManager entityManager,
                @NonNull LinkMonitor linkMonitor,
                @NonNull IExtnetdClient client,
                @NonNull NetworkAgentProvider provider,
                @NonNull Context context,
                @NonNull ThreadPoolExecutor executor,
                @NonNull NetworkPolicyHelper networkPolicyHelper) {
            super(
                    binder,
                    entityManager,
                    linkMonitor,
                    client,
                    provider,
                    context,
                    executor,
                    networkPolicyHelper);
        }

        @Override
        public void addTopEntity(
                @NonNull Entity entity,
                @NonNull List<ParcelUuid> lowers,
                @Nullable IEntityController controller,
                @NonNull IResultCallback cb) {

            IResultCallback callback =
                    new IResultCallback() {
                        @Override
                        public void onFinish(int i, String s) throws RemoteException {
                            cb.onFinish(i, s);
                            mEntitySemaphore.release();
                        }

                        @Override
                        public IBinder asBinder() {
                            return null;
                        }
                    };
            super.addTopEntity(entity, lowers, controller, callback);
        }
    }

    private void setUpBinders() throws Exception {
        IExtnetdClient extnetdClient = mock(IExtnetdClient.class);
        when(extnetdClient.getLinkProperties(anyString(), any()))
                .thenAnswer(
                        invocation -> {
                            String ifname = invocation.getArgument(0);
                            ILinkPropertiesCallback callback = invocation.getArgument(1);

                            LinkProperties properties = new LinkProperties();
                            properties.setInterfaceName(ifname);

                            callback.onLinkPropertiesRetrieve(properties);
                            return RC_OK.getCode();
                        });

        Map<Class<?>, Object> objectMap =
                setUpRealBinders(
                        Map.of(IExtnetdClient.class, extnetdClient),
                        ExtNetworkServiceBinder.class,
                        ExtNetCtrlBinderWithSemaphore.class);

        ExtNetworkServiceBinder serviceBinder =
                (ExtNetworkServiceBinder) objectMap.get(ExtNetworkServiceBinder.class);
        mControllerBinder =
                (ExtNetworkControllerBinder) objectMap.get(ExtNetworkControllerBinder.class);

        ExtNetworkManager.setBinder(serviceBinder);
        ExtNetworkControllerManager.setBinder(mControllerBinder);

        mNetworkAgentProvider = (NetworkAgentProvider) objectMap.get(NetworkAgentProvider.class);
        mEntitySemaphore.acquire(ENTITY_COUNT);
    }

    private void setUpStaticMocks() throws Exception {
        PowerMockito.whenNew(ConnectivityManager.class)
                .withAnyArguments()
                .thenReturn(mConnectivityManager);

        PowerMockito.mockStatic(NetworkDeviceInformation.class);
        PowerMockito.whenNew(NetworkDeviceInformation.class)
                .withAnyArguments()
                .thenAnswer(
                        invocation -> {
                            NetworkDeviceInformation information =
                                    mock(NetworkDeviceInformation.class);
                            when(information.getIfname()).thenReturn(invocation.getArgument(0));
                            return information;
                        });

        PowerMockito.spy(NetworkAgent.class);
        PowerMockito.when(NetworkAgent.class, "setCaps", any(NetworkCapabilities.class))
                .thenAnswer(
                        invocation -> {
                            mSetCapsCalled = true;
                            return invocation.callRealMethod();
                        });
    }

    private void registerPlugin() throws InterruptedException {
        NativeIFPlugin plugin = new NativeIFPlugin(mAndroidMock.getContext());
        plugin.onRegister(mControllerBinder);
        if (!mEntitySemaphore.tryAcquire(ENTITY_COUNT, TIMEOUT_SEC, TimeUnit.SECONDS)) {
            fail("Plugin registration timed out");
        }
    }
}
