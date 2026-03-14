/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.environment;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_OK;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif.NativeIFPlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.io.File;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;

@PrepareForTest({
    ExtnetdClient.class,
    ExtNetworkService.class,
})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
public class EnsEnvironmentExt extends EnsEnvironment {

    protected NetworkDeviceInformation mEthInfo;
    protected NativeIFPlugin mPlugin;
    protected ExtNetworkService mService;
    protected ExtnetdClient mExtnetdClient;
    protected ExtNetworkServiceBinder mServiceBinder;

    private String mNativeConfigPath = "integrationtest/res/xml/def_native_test_config.xml";
    private String mVlanConfigPath = "integrationtest/res/xml/def_vlan_config.xml";
    private int mStartupEntitiesCount = 4;

    // Base configuration to start ENS with ETH entities registration
    // Set native and vlan config path before calling this method. Otherwise default configs will be
    // used
    protected void init() throws Exception {
        super.before();
        Build.setBuildTypeDebug();

        // TODO add interfaces fro ENS mocks

        mEthInfo = mock(NetworkDeviceInformation.class);
        when(mEthInfo.getVendorId()).thenReturn(0x0424);
        when(mEthInfo.getDeviceId()).thenReturn(0x9360);
        when(mEthInfo.getIfname()).thenReturn("usb0");

        mExtnetdClient = mock(ExtnetdClient.class);
        when(mExtnetdClient.getAllNetworkDeviceInformation())
                .thenReturn(Collections.singletonList(mEthInfo));
        PowerMockito.whenNew(ExtnetdClient.class).withAnyArguments().thenReturn(mExtnetdClient);

        doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(1);
                            // there is an issue in android.net.LinkProperties.toString
                            // so updateLinkProperties call is disabled by this step
                            callback.onFinish(ResultCode.RC_ERROR.getCode(), "");
                            return null;
                        })
                .when(mExtnetdClient)
                .setLinkProperties(any(), any());

        doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(2);
                            callback.onFinish(RC_OK.getCode(), "");
                            return null;
                        })
                .when(mExtnetdClient)
                .setMacAddress(anyString(), anyString(), any());

        doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(2);
                            callback.onFinish(RC_OK.getCode(), "");
                            return null;
                        })
                .when(mExtnetdClient)
                .setMtu(anyString(), anyInt(), any());

        Context context = spy(new Context());

        mPlugin = spy(new NativeIFPlugin(context));
        PowerMockito.whenNew(NativeIFPlugin.class).withAnyArguments().thenReturn(mPlugin);

        mService = spy(new ExtNetworkService());
        Resources resources = spy(new Resources());
        doReturn(resources).when(context).getResources();

        assertTrue("Config file does not exist", new File(mNativeConfigPath).exists());
        assertTrue("Config file does not exist", new File(mVlanConfigPath).exists());
        Properties.set(Constants.PROP_NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH, mNativeConfigPath);
        Properties.set(Constants.PROP_VLAN_PLUGIN_DEBUG_CONFIG_PATH, mVlanConfigPath);

        mService.attach(context, null, null, null, null, null);
    }

    // Config additional mocks that are needed before service start before calling this method
    protected void startService() {
        mService.onCreate();
        mService.onStartCommand(null, 0, 0);

        try {
            mServiceBinder = (ExtNetworkServiceBinder) getField(mService, "mBinder");
        } catch (IllegalAccessException | NoSuchFieldException e) {
            fail("Reflection access failed");
        }
        ExtNetworkManager.setBinder(mServiceBinder);

        // Check that NativeIf plugin onRegister sequence is finished
        verify(mPlugin, timeout(5000L).times(1)).registerCapabilityResolver();
        // Check startup entities registration (ETH chain)
        Awaitility.await()
                .atMost(5000, TimeUnit.MILLISECONDS)
                .with()
                .pollDelay(100, TimeUnit.MILLISECONDS)
                .until(registeredAmountOfEntities(mStartupEntitiesCount));
    }

    protected void setNativeConfigPath(String path) {
        // No check for null here. Null may be needed for some cases;
        mNativeConfigPath = path;
    }

    protected void setVlanConfigPath(String path) {
        // No check for null here. Null may be needed for some cases;
        mVlanConfigPath = path;
    }

    // Set number of entities that should be registered after startup
    // This value is needed to check that ENS service statrup was successful
    protected void setStartupEntitiesCount(int count) {
        mStartupEntitiesCount = count;
    }

    protected Callable<Boolean> registeredAmountOfEntities(int size) {
        return () ->
                ExtNetworkManager.getInstance().getEntitiesByQuery(new EntityQuery()).size()
                        == size;
    }

    protected Object getField(Object obj, String fieldName)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }
}
