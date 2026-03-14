/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_OK;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.net.ConnectivityManager;
import android.net.NetworkAgent;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentRealBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;

@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(Parameterized.class)
@PrepareForTest({ConnectivityManager.class, NetworkAgent.class})
@PowerMockIgnore({
    "com.sun.org.apache.xerces.*",
    "javax.xml.*",
    "org.xml.*",
    "org.w3c.*",
})
public class REF_4632_ConnectivityManagerInterfaceTest extends EnsEnvironmentRealBinder {
    private final Semaphore mAddEntitySemaphore = new Semaphore(1, true);
    private final IResultCallback mCallback =
            new IResultCallback.Stub() {
                @Override
                public void onFinish(int i, String s) {
                    mAddEntitySemaphore.release();
                }
            };

    private final Entity.EntityType mEntityType;
    private final boolean mIsPositive;

    public REF_4632_ConnectivityManagerInterfaceTest(
            Entity.EntityType entityType, boolean isPositive) {
        mEntityType = entityType;
        mIsPositive = isPositive;
    }

    @Parameterized.Parameters
    public static Collection<Object[]> parameters() {
        return List.of(
                new Object[] {Entity.EntityType.LINK, false},
                new Object[] {Entity.EntityType.PATHNODE, false},
                new Object[] {Entity.EntityType.PATH, true});
    }

    @Before
    public void setUp() throws Exception {
        setupBinder();
        setupConnectivityManager();
    }

    @Test
    public void testRegisterNetAgent() throws InterruptedException {
        ExtNetworkControllerManager controllerManager = ExtNetworkControllerManager.getInstance();
        ConnectivityManager connectivityManager = new ConnectivityManager();

        Entity path = new Entity(mEntityType);
        path.setAvailable(true);
        path.setExtraData(Constants.ExtraData.IFNAME, "ifname");
        path.setExtraData(Constants.ExtraData.NETWORK_TYPE, "9");

        mAddEntitySemaphore.acquire();
        controllerManager.addEntity(path, null, mCallback);
        mAddEntitySemaphore.acquire();
        assertEquals(mIsPositive, connectivityManager.getNetworkAgent() != null);
    }

    private void setupBinder() {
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
                        ExtNetworkControllerBinder.class);

        ExtNetworkServiceBinder serviceBinder =
                (ExtNetworkServiceBinder) objectMap.get(ExtNetworkServiceBinder.class);
        ExtNetworkControllerBinder controllerBinder =
                (ExtNetworkControllerBinder) objectMap.get(ExtNetworkControllerBinder.class);

        ExtNetworkManager.setBinder(serviceBinder);
        ExtNetworkControllerManager.setBinder(controllerBinder);
    }

    private void setupConnectivityManager() throws Exception {
        ConnectivityManager connectivityManager = new ConnectivityManager();
        PowerMockito.whenNew(ConnectivityManager.class)
                .withAnyArguments()
                .thenReturn(connectivityManager);
    }
}
