package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.EntityEventListenerAdapter;

public class TestEntityListener extends EntityEventListenerAdapter {

    private TestPluginController mController;
    private ExtNetworkManager mManager;

    public TestEntityListener(TestPluginController controller, ExtNetworkManager manager) {
        mController = controller;
        mManager = manager;
    }

    @Override
    public void onAdd(ParcelUuid parcelUuid) {
        mController.addVlanByEntity(mManager.getEntity(parcelUuid));
    }
}
