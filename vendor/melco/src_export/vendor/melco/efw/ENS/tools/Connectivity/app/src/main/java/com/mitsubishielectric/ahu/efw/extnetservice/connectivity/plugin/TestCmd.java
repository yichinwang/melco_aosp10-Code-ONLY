package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;

public class TestCmd implements ICommand {

    public static final String TAG = Utils.getTag(TestCmd.class.getSimpleName());
    private String mIface;
    private int mVlanId;

    public TestCmd(@NonNull String iface, int vlanId) {
        mIface = iface;
        mVlanId = vlanId;
    }

    @Override
    public int execute(ExtNetworkControllerManager extNetworkControllerManager) {
        PluginCallback callback = new PluginCallback();
        extNetworkControllerManager.addVlan(mIface, mVlanId, callback);
        return callback.getResultCode();
    }

    @Override
    public int rollback(ExtNetworkControllerManager extNetworkControllerManager) {
        return 0;
    }
}
