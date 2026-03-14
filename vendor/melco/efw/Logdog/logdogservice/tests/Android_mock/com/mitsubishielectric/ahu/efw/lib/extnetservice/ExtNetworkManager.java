/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import android.os.IBinder;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;

public class ExtNetworkManager {
    private static ExtNetworkManager sInstance = null;

    private ExtNetworkManager() {
    }

    public static synchronized ExtNetworkManager getInstance() {
        if (sInstance == null) {
            sInstance = new ExtNetworkManager();
        }
        return sInstance;
    }

    public static void setBinder(IBinder iBinder) {
    }

    public List<Entity> getEntitiesByQuery(EntityQuery query) {
        if (query.mName != null && query.mName.equals("usb_link")) {
            List<Entity> result = Arrays.asList(new Entity("usb0"));
        }
        return Collections.emptyList();
    }
}
