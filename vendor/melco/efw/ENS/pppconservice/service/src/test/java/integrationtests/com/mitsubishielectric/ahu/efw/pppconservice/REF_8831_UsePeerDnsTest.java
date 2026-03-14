/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.DNS_SERVERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_DEFAULT_CHAT_SCRIPT_PATH;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_ESTABLISHMENT_TIMEOUT_MS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.net.LinkAddress;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.FileUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.pppconservice.environment.PppEnvironment;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppEntityController;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest(FileUtils.class)
@RunWith(PowerMockRunner.class)
public class REF_8831_UsePeerDnsTest extends PppEnvironment {

    @Mock private LinkAddress mLinkAddress;

    private Entity mEntity;

    @Before
    public void setUp() {
        super.setUp();
        Properties.set(PROP_PPP_ESTABLISHMENT_TIMEOUT_MS, 50);

        mEntity = spy(new Entity(Entity.EntityType.LINK));
        mEntity.setAvailable(false);
        mEntity.setExtraData(PPPD_TTY_DEVICE_PATH, "/dev/ttyACM0");
        mEntity.setExtraData(IFNAME, "ppp0");
        mEntity.setExtraData(Constants.ExtraData.PPPD_ARGS, "debug nodetach");

        IExtNetworkServiceBinder serviceBinder = spy(new ExtNetworkServiceBinderAdapter());
        ExtNetworkManager.setBinder(serviceBinder.asBinder());
        try {
            when(serviceBinder.getEntity(mEntity.getId())).thenReturn(mEntity);
        } catch (RemoteException e) {
            // nop
        }
        try {
            doAnswer(
                            invocation -> {
                                ILinkEventListener listener = invocation.getArgument(0);
                                Thread.sleep(25);
                                listener.onChangeLinkState(mEntity.getId(), true);
                                listener.onIpAddrAttach(mEntity.getId(), mLinkAddress);
                                return ResultCode.RC_OK.getCode();
                            })
                    .when(serviceBinder)
                    .registerLinkEventListener(any(), any());
        } catch (RemoteException e) {
            // nop
        }

        when(mPppConfigurationHelper.getDefaultConfigFromFile(
                        Properties.getStringProp(PROP_DEFAULT_CHAT_SCRIPT_PATH)))
                .thenReturn("chit chat");

        PowerMockito.mockStatic(FileUtils.class);
        PowerMockito.when(FileUtils.readFile("/data/vendor/ppp/ppp0-resolv.conf"))
                .thenReturn(Collections.singletonList("8.8.8.8 1.1.1.1"));

        PppEntityController entityController =
                new PppEntityController(mActionWrapper, mPppConfigurationHelper);
        mControllerBinder.setTargetEntity(mEntity);
        mControllerBinder.setTargetEntityController(entityController);
    }

    @Test
    @DiagramReference("REF-8828")
    public void testPeerDnsUsage() {
        assertNull(mEntity.getExtraData(DNS_SERVERS));

        ExtNetworkControllerManager ctrlManager = ExtNetworkControllerManager.getInstance();
        ctrlManager.setAvailable(mEntity.getId(), true, mCallback);

        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets-ttyACM0 "
                        + "debug nodetach connect "
                        + "\"/vendor/odm/bin/chat chit chat\" &",
                mActionWrapper.getConnectionCommand().getPppCommand(true));
        assertEquals("8.8.8.8 1.1.1.1", mEntity.getExtraData(DNS_SERVERS));
    }
}
