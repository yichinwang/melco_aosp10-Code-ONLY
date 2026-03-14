/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_PASSWORD;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_USERNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_CHAP_SECRETS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.USE_CHAP_AUTH;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_DEFAULT_CHAT_SCRIPT_PATH;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.pppconservice.environment.PppEnvironment;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppEntityController;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class REF_4450_ChapAuthenticationTest extends PppEnvironment {

    private static final String DEFAULT_CHAP_PATH = "/data/vendor/ppp/chap-secrets";

    private Entity mEntity;

    @Before
    public void setUp() {
        super.setUp();

        mEntity = spy(new Entity(Entity.EntityType.LINK));
        mEntity.setAvailable(false);
        mEntity.setExtraData(PPPD_TTY_DEVICE_PATH, "/dev/ttyACM0");
        mEntity.setExtraData(PPPD_CHAP_SECRETS, DEFAULT_CHAP_PATH);
        mEntity.setExtraData(Constants.ExtraData.PPPD_ARGS, "debug nodetach");

        IExtNetworkServiceBinder serviceBinder = spy(new ExtNetworkServiceBinderAdapter());
        ExtNetworkManager.setBinder(serviceBinder.asBinder());
        try {
            when(serviceBinder.getEntity(mEntity.getId())).thenReturn(mEntity);
        } catch (RemoteException e) {
            // nop
        }

        when(mPppConfigurationHelper.getFilesystemConfigPath(DEFAULT_CHAP_PATH))
                .thenReturn(DEFAULT_CHAP_PATH);
        when(mPppConfigurationHelper.getDefaultConfigFromFile(
                        Properties.getStringProp(PROP_DEFAULT_CHAT_SCRIPT_PATH)))
                .thenReturn("chit chat");

        PppEntityController entityController =
                new PppEntityController(mActionWrapper, mPppConfigurationHelper);
        mControllerBinder.setTargetEntity(mEntity);
        mControllerBinder.setTargetEntityController(entityController);
    }

    @Test
    @DiagramReference("REF-4312")
    public void testUseChapFromExtraData() {
        ExtNetworkControllerManager ctrlManager = ExtNetworkControllerManager.getInstance();
        ctrlManager.setFlag(mEntity.getId(), USE_CHAP_AUTH, true, mCallback);
        ctrlManager.setExtraData(mEntity.getId(), CHAP_PASSWORD, "somepass", mCallback);
        ctrlManager.setExtraData(mEntity.getId(), CHAP_USERNAME, "someuser", mCallback);
        ctrlManager.setAvailable(mEntity.getId(), true, mCallback);

        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets-ttyACM0 name "
                        + "someuser debug nodetach connect \"/vendor/odm/bin/chat chit chat\" &",
                mActionWrapper.getConnectionCommand().getPppCommand(true));
    }

    @Test
    @DiagramReference("REF-4316")
    public void testUseChapFromConfiguration() {
        ExtNetworkControllerManager ctrlManager = ExtNetworkControllerManager.getInstance();
        ctrlManager.setAvailable(mEntity.getId(), true, mCallback);

        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets debug nodetach connect "
                        + "\"/vendor/odm/bin/chat chit chat\" &",
                mActionWrapper.getConnectionCommand().getPppCommand(true));
    }
}
