package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_CAR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_CTL_DTR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_CTL_RTS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_DSR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_DTR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_RTS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.SYNC_MODEM_FLAGS;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.pppconservice.environment.PppEnvironment;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppEntityController;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Before;
import org.junit.Test;

public class REF_4607_4609_SerialModemControlFlags extends PppEnvironment {
    private Entity mEntity;

    @Before
    public void setUp() {
        super.setUp();

        mEntity = spy(new Entity(Entity.EntityType.LINK));
        mEntity.setExtraData(PPPD_TTY_DEVICE_PATH, "/dev/ttyACM0");

        IExtNetworkServiceBinder serviceBinder = spy(new ExtNetworkServiceBinderAdapter());
        ExtNetworkManager.setBinder(serviceBinder.asBinder());
        try {
            when(serviceBinder.getEntity(mEntity.getId())).thenReturn(mEntity);
        } catch (RemoteException e) {
            // nop
        }

        PppEntityController entityController =
                new PppEntityController(mActionWrapper, mPppConfigurationHelper);
        mControllerBinder.setTargetEntity(mEntity);
        mControllerBinder.setTargetEntityController(entityController);
    }

    @Test
    @DiagramReference("REF-4343")
    public void testSetModemControlFlag() {
        AtomicBoolean result = new AtomicBoolean(false);
        IResultCallback callback =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        if (ResultCode.RC_OK.getCode() == i) {
                            result.set(true);
                        }
                    }
                };
        ExtNetworkControllerManager ctrlManager = ExtNetworkControllerManager.getInstance();

        ctrlManager.setFlag(mEntity.getId(), MODEM_CTL_DTR, true, callback);
        assertTrue(result.get());
        result.set(false);
        ctrlManager.setFlag(mEntity.getId(), MODEM_CTL_RTS, true, callback);
        assertTrue(result.get());

        assertTrue(mEntity.hasFlag(MODEM_CTL_DTR));
        assertTrue(mEntity.hasFlag(MODEM_CTL_RTS));
    }

    @Test
    @DiagramReference("REF-4337")
    public void testGetModemControlFlag() {
        AtomicBoolean result = new AtomicBoolean(false);
        IResultCallback callback =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        if (ResultCode.RC_OK.getCode() == i) {
                            result.set(true);
                        }
                    }
                };

        ExtNetworkControllerManager ctrlManager = ExtNetworkControllerManager.getInstance();

        ctrlManager.setFlag(mEntity.getId(), SYNC_MODEM_FLAGS, true, callback);
        try {
            Thread.sleep(100); // Sleep for FlagNotifier that is running in another thread
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        assertTrue(result.get());
        assertTrue(mEntity.hasFlag(MODEM_DTR));
        assertTrue(mEntity.hasFlag(MODEM_RTS));
        assertTrue(mEntity.hasFlag(MODEM_CAR));
        assertTrue(mEntity.hasFlag(MODEM_DSR));
    }
}
