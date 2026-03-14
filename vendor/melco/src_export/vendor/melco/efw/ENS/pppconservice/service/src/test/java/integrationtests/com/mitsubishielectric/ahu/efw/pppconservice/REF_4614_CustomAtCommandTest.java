/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_CUSTOM_AT_COMMAND;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.USE_CUSTOM_AT_COMMAND;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.pppconservice.environment.PppEnvironment;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppEntityController;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class REF_4614_CustomAtCommandTest extends PppEnvironment {

    private static final String CUSTOM_AT_CMD =
            "ABORT 'BUSY'\n"
                    + "ABORT 'NO CARRIER'\n"
                    + "ABORT 'NO DIALTONE'\n"
                    + "ABORT 'ERROR'\n"
                    + "'' 'AT+CGDCONT=1,\"IP\"'\n"
                    + "'OK' 'ATD*99***1#'\n"
                    + "'CONNECT' ''\n";

    private Entity mEntity;

    @Before
    public void setUp() {
        super.setUp();

        mEntity = spy(new Entity(Entity.EntityType.LINK));
        mEntity.setAvailable(false);
        mEntity.setExtraData(Constants.ExtraData.PPPD_TTY_DEVICE_PATH, "/dev/ttyACM0");
        mEntity.setExtraData(Constants.ExtraData.PPPD_ARGS, "debug nodetach");

        IExtNetworkServiceBinder serviceBinder = spy(new ExtNetworkServiceBinderAdapter());
        ExtNetworkManager.setBinder(serviceBinder.asBinder());
        try {
            when(serviceBinder.getEntity(mEntity.getId())).thenReturn(mEntity);
        } catch (RemoteException e) {
            // nop
        }

        when(mPppConfigurationHelper.getDefaultConfigFromFile(anyString())).thenReturn(null);
        PppEntityController entityController =
                new PppEntityController(mActionWrapper, mPppConfigurationHelper);

        mControllerBinder.setTargetEntity(mEntity);
        mControllerBinder.setTargetEntityController(entityController);
    }

    @Test
    @DiagramReference("REF-4346")
    public void testCustomAtCommandUsageForPppConnection() {
        ExtNetworkControllerManager ctrlManager = ExtNetworkControllerManager.getInstance();
        ctrlManager.setFlag(mEntity.getId(), USE_CUSTOM_AT_COMMAND, true, mCallback);
        ctrlManager.setExtraData(mEntity.getId(), PPPD_CUSTOM_AT_COMMAND, CUSTOM_AT_CMD, mCallback);
        ctrlManager.setAvailable(mEntity.getId(), true, mCallback);
        PppConnectionCommand command = mActionWrapper.getConnectionCommand();

        verify(mEntity).getExtraData(PPPD_CUSTOM_AT_COMMAND);
        assertNotNull(command);
        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets-ttyACM0 debug "
                        + "nodetach connect \"/vendor/odm/bin/chat "
                        + "ABORT 'BUSY' ABORT 'NO CARRIER' ABORT "
                        + "'NO DIALTONE' ABORT 'ERROR' "
                        + "'' 'AT+CGDCONT=1,\\\"IP\\\"' 'OK' 'ATD*99***1#' "
                        + "'CONNECT' '' \" &",
                command.getPppCommand(true));
    }
}
