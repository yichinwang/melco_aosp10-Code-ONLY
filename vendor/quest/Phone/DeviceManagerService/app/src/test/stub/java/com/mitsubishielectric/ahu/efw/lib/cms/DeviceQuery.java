package com.mitsubishielectric.ahu.efw.lib.cms;

import android.util.Log;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DeviceQuery {

    public DeviceQuery() {
        Log.i("","DeviceQuery");
    }

    public DeviceQuery isConnected(String value) {
        return new DeviceQuery();
    }
    public DeviceQuery notDisactCapability(String value) {
        return new DeviceQuery();
    }
    public DeviceQuery actCapability(String value) {
        return new DeviceQuery();
    }
    public DeviceQuery and(DeviceQuery q) {
        return new DeviceQuery();
    }
    public DeviceQuery hasCapability(String value) {
        return new DeviceQuery();
    }
    public DeviceQuery or(Consumer<DeviceQuery> q) {
        return new DeviceQuery();
    }
    public DeviceQuery or(DeviceQuery query) throws IllegalArgumentException {
        return new DeviceQuery();
    }


}
