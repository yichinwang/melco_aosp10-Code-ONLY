package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.bluetooth.IBluetoothManager;
import android.os.IBinder;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.efw.cms.CallbackManager;
import com.mitsubishielectric.ahu.efw.cms.CmsActionBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceImpl;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

public class MockCmsImpl extends ConnectionManagementServiceImpl {

    private DeviceMirrorManager mDeviceMirrorManager;
    private boolean mMultithreadedTest = false;

    public MockCmsImpl(ConnectionManagementService context,
                       CallbackManager cbMng,
                       CmsActionBroadcastReceiver actionBroadcastReceiver,
                       DeviceInformationManager deviceInfoMng,
                       DeviceMirrorManager dmManager) {
        super(context, cbMng, actionBroadcastReceiver,deviceInfoMng);
        mDeviceMirrorManager = dmManager;
    }

    public void setMultithreadedTest(boolean multithreadedTest) {
        mMultithreadedTest = multithreadedTest;
    }

    @NonNull
    @Override
    protected DeviceMirrorManager getDeviceMirrorManagerFromBinder(IBinder binder) {
        return mDeviceMirrorManager;
    }

    @NonNull
    @Override
    protected IDeviceManagerService getIDeviceManagerFromBinder(@NonNull IBinder binder) {
        return (IDeviceManagerService) binder;
    }

    @NonNull
    @Override
    protected IBluetoothManager getIBluetoothManagerFromBinder(@NonNull IBinder btBinder) {
        return (IBluetoothManager)btBinder;
    }

    @Override
    public void queueAction(@NonNull Runnable action) {
        if (mMultithreadedTest) {
            super.queueAction(action);
        } else {
            action.run();
        }
    }

    @Override
    public void updateCapabilityStates(@NonNull DeviceMirrorManager manager) {
        super.updateCapabilityStates(manager);
    }

    @Override
    public void forceResetProjectionCallback() {
        super.forceResetProjectionCallback();
    }

    @Override
    public void resetCms(boolean onlyProjection) {
        super.resetCms(onlyProjection);
    }
}
