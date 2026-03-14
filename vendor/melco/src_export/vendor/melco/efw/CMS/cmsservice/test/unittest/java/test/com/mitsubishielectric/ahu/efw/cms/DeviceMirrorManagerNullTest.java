package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;

import android.os.Binder;
import android.os.Handler;

import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.mockito.Mockito;

public class DeviceMirrorManagerNullTest extends BaseLogCompareTest {

    private Handler mHandler = Mockito.spy(Handler.class);

    @Override
    protected Handler createHandler() {
        return mHandler;
    }

    @Override
    protected void registerDeviceMirrorManager(Binder binder) {
        // drop registering DMM
    }

    public void testStopWithoutDmm() {
        ConnectionManagementServiceImpl service = getService();
        service.stop();
        Mockito.verify(mHandler, Mockito.times(1)).removeCallbacksAndMessages(any());
    }

    public void testRequestProjectionInternal() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        LockableCmsCallback cb = new LockableCmsCallback();

        service.requestProjectionInternal(device.getId(), TransitionEvent.EV_STOP_CARPLAY_FORCE.getEvent(), cb);
        assertEquals(Constants.FAILURE_STATUS, cb.getResult(1000));
    }
}
