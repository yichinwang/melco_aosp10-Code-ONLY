package com.mitsubishielectric.ahu.efw.cms.representation.melco;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.cms.representation.IRepresentation;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import java.util.HashMap;
import java.util.Map;

public class ExtSrvManagerRepr implements IRepresentation<ExtSrvManager> {
    private final Map<String, IBinder> mServices = new HashMap<>();

    public void addService(String name, IBinder service) {
        mServices.put(name, service);
    }

    public IBinder getService(String name) {
        return mServices.get(name);
    }

    @Override
    public ExtSrvManager initMock() {
        ExtSrvManager mock = mock(ExtSrvManager.class);

        doAnswer(i -> getService(i.getArgument(0))).when(mock).getService(anyString());

        doAnswer(i -> {
            addService(i.getArgument(0), i.getArgument(1));
            return null;
        }).when(mock).addService(anyString(), any());

        return mock;
    }
}
