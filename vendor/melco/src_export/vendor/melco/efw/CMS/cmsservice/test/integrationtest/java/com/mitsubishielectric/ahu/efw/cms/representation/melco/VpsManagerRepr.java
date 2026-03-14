package com.mitsubishielectric.ahu.efw.cms.representation.melco;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.IRepresentation;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import org.junit.Assert;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VpsManagerRepr implements IRepresentation<VehiclePowerServiceManager> {
    private final Map<String, IVehiclePowerServiceListener> mListeners = new HashMap<>();
    private final List<String> mAppResumeNotifications = new ArrayList<>();
    private final List<String> mAppRestartNotifications = new ArrayList<>();

    @Override
    public VehiclePowerServiceManager initMock() {
        VehiclePowerServiceManager mock = mock(VehiclePowerServiceManager.class);
        try {
            doAnswer(i -> {
                registerService(i.getArgument(0), i.getArgument(1));
                return null;
            }).when(mock).subscribeFWService(any(), anyString());
        } catch (RemoteException e) {
            Assert.fail("Unexpected error");
        }

        try {
            doAnswer(i -> {
                addAppResumeNotification(i.getArgument(0));
                return null;
            })
                    .when(mock)
                    .resumeCompleteEfw(anyString());
        } catch (RemoteException e) {
            Assert.fail("Unexpected error");
        }

        try {
            doAnswer(i -> {
                addAppRestartNotification(i.getArgument(0));
                return null;
            })
                    .when(mock)
                    .restartCompleteEfw(anyString());
        } catch (RemoteException e) {
            Assert.fail("Unexpected error");
        }

        return mock;
    }

    public void registerService(IVehiclePowerServiceListener listener, String name) {
        mListeners.put(name, listener);
    }

    public IVehiclePowerServiceListener getRegisteredService(String name) {
        return mListeners.get(name);
    }

    public void clearAppResumeNotifications() {
        mAppResumeNotifications.clear();
    }

    public void addAppResumeNotification(String efw) {
        mAppResumeNotifications.add(efw);
    }

    public List<String> getAppResumeNotifications() {
        return mAppResumeNotifications;
    }

    public void clearAppRestartNotifications() {
        mAppRestartNotifications.clear();
    }

    public void addAppRestartNotification(String efw) {
        mAppRestartNotifications.add(efw);
    }

    public List<String> getAppRestartNotifications() {
        return mAppRestartNotifications;
    }
}
