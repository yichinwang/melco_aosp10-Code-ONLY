package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.createNetworkCapabilities;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.refEq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.net.INetworkPolicyManagerExt;
import android.net.NetworkCapabilities;
import android.net.NetworkPolicyRule;
import android.net.NetworkPolicyType;
import android.os.Build;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironment;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif.NativeIFPlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtnetdClient.class, ExtNetworkService.class})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
public class REF_4725_ExtNetworkService_package_AID_blocking extends EnsEnvironment {

    protected static Object getField(Object obj, String fieldName)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }

    @Before
    public void setUp() {
        super.before();
    }

    @Test
    @DiagramReference("REF_4725")
    public void testCheckConditionExpression() throws Exception {
        Build.setBuildTypeDebug();

        NetworkDeviceInformation ethInfo = mock(NetworkDeviceInformation.class);
        when(ethInfo.getVendorId()).thenReturn(0x0b95);
        when(ethInfo.getDeviceId()).thenReturn(0x1780);
        when(ethInfo.getIfname()).thenReturn("usb0");

        ExtnetdClient extnetdClient = mock(ExtnetdClient.class);
        when(extnetdClient.getAllNetworkDeviceInformation()).thenReturn(Arrays.asList(ethInfo));
        PowerMockito.whenNew(ExtnetdClient.class).withAnyArguments().thenReturn(extnetdClient);

        ExtNetworkService service = spy(new ExtNetworkService());
        Context context = spy(new Context());
        Resources resources = spy(new Resources());
        doReturn(resources).when(context).getResources();

        service.attach(context, null, null, null, null, null);
        service.onCreate();

        ExtNetworkServiceBinder serviceBinder = null;
        try {
            serviceBinder = (ExtNetworkServiceBinder) getField(service, "mBinder");
        } catch (IllegalAccessException | NoSuchFieldException e) {
            fail("Reflection access failed");
        }
        ExtNetworkManager.setBinder(serviceBinder);

        String configPath = "integrationtest/res/xml/ref_4725_test_config.xml";
        assertTrue("Config file does not exist", new File(configPath).exists());

        Properties.set(Constants.PROP_NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH, configPath);
        NativeIFPlugin plugin = spy(new NativeIFPlugin(service));
        ExtNetworkManager.getInstance().registerPlugin(plugin);

        AndroidOsCumulativeMock aospMock = getMock(AndroidOsCumulativeMock.class);
        INetworkPolicyManagerExt networkPolicyManagerExt = aospMock.getNetworkPolicyManagerExt();

        NetworkCapabilities caps = createNetworkCapabilities("4611686018427392000", "8");
        List<NetworkPolicyRule> rules = new ArrayList<>();
        rules.add(new NetworkPolicyRule(NetworkPolicyType.PACKAGE_MATCHES, ".foo(.|$)", false));
        rules.add(
                new NetworkPolicyRule(
                        NetworkPolicyType.PACKAGE_BELONGS, "com.exact.package1", false));
        rules.add(new NetworkPolicyRule(NetworkPolicyType.AID, "10001", true));
        rules.add(new NetworkPolicyRule(NetworkPolicyType.AID, "10002", true));
        rules.add(
                new NetworkPolicyRule(
                        NetworkPolicyType.PACKAGE_BELONGS, "com.exact.package", true));

        verify(networkPolicyManagerExt).setDefaultPolicy(eq(9), refEq(caps), eq(true));
        verify(networkPolicyManagerExt).replacePolicies(eq(9), refEq(caps), refEq(rules));
    }
}
