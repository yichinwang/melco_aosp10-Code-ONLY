/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_CHAP_SECRETS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_DEFAULT_CHAT_SCRIPT_PATH;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.pppconservice.environment.PppEnvironment;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppActionWrapper;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppEntityController;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class REF_4451_SynchronizeConnectionTest extends PppEnvironment {

    private static final String DEFAULT_CHAP_PATH = "/data/vendor/ppp/chap-secrets";

    private Entity mEntity;
    private IExtNetworkServiceBinder mServiceBinder;

    @Before
    public void setUp() {
        super.setUp();

        mEntity = spy(new Entity(Entity.EntityType.LINK));
        mEntity.setAvailable(false);
        mEntity.setExtraData(PPPD_TTY_DEVICE_PATH, "/dev/ttyACM0");
        mEntity.setExtraData(PPPD_CHAP_SECRETS, DEFAULT_CHAP_PATH);
        mEntity.setExtraData(Constants.ExtraData.PPPD_ARGS, "debug nodetach");

        mServiceBinder = spy(new ExtNetworkServiceBinderAdapter());
        ExtNetworkManager.setBinder(mServiceBinder.asBinder());
        try {
            when(mServiceBinder.getEntity(mEntity.getId())).thenReturn(mEntity);
        } catch (RemoteException e) {
            // nop
        }

        when(mPppConfigurationHelper.getFilesystemConfigPath(DEFAULT_CHAP_PATH))
                .thenReturn(DEFAULT_CHAP_PATH);
        when(mPppConfigurationHelper.getDefaultConfigFromFile(
                        Properties.getStringProp(PROP_DEFAULT_CHAT_SCRIPT_PATH)))
                .thenReturn("chit chat");

        PppActionWrapper actionWrapper = new PppActionWrapper();
        PppEntityController entityController =
                new PppEntityController(actionWrapper, mPppConfigurationHelper);
        mControllerBinder.setTargetEntity(mEntity);
        mControllerBinder.setTargetEntityController(entityController);

        Mockito.doAnswer(
                        invocation -> {
                            return ResultCode.RC_OK.getCode();
                        })
                .when(mControllerBinder)
                .addPpp(any(PppConnectionCommand.class), any(IResultCallback.class));
    }

    @Test
    @DiagramReference("REF-4449")
    public void testUseChapFromConfiguration() {
        ExtNetworkControllerManager ctrlManager = ExtNetworkControllerManager.getInstance();
        ctrlManager.setAvailable(mEntity.getId(), true, mCallback);
        verify(mControllerBinder, times(1))
                .addPpp(any(PppConnectionCommand.class), any(IResultCallback.class));
    }
}
