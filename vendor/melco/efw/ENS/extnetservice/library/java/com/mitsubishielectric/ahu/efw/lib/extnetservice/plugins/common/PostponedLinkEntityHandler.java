/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginLibUtils.executeTransactCommand;

import android.os.ParcelUuid;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeExtraDataEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.EntityEventListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.TransactCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddLinkCommand;

class PostponedLinkEntityHandler extends EntityEventListenerAdapter {

    private final Logger mLogger =
            new Logger(
                    PostponedLinkEntityHandler.class.getSimpleName(),
                    Constants.PumlTags.TAG_CLIENT);
    private final ExtNetworkManager mExtNetworkManager = ExtNetworkManager.getInstance();
    private boolean mWasInitialized;

    @Override
    public void onAdd(ParcelUuid uuid) {
        Entity targetLink = mExtNetworkManager.getEntity(uuid);
        mLogger.d("onAdd(uuid=" + shortenUuid(uuid) + "); targetLink=" + targetLink);
        if (targetLink != null && !mWasInitialized) {
            executeLinkCommand(targetLink);
        }
    }

    @Override
    public void onExtraDataChange(ParcelUuid uuid, ChangeExtraDataEvent event) {
        Entity targetLink = mExtNetworkManager.getEntity(uuid);
        mLogger.d(
                "onExtraDataChange(uuid="
                        + shortenUuid(uuid)
                        + " event="
                        + event
                        + "); targetLink="
                        + targetLink);
        if (targetLink != null
                && Constants.ExtraData.SYSFS_REAL_DEVICE.equals(event.getKey())
                && !TextUtils.isEmpty(event.getNewValue())) {
            executeLinkCommand(targetLink);
        }
    }

    private void executeLinkCommand(Entity targetLink) {
        // TODO: Get properties by USB device sysfs entry
        TransactCommand command = new TransactCommand();
        command.addCmd(new AddLinkCommand(targetLink));
        PluginCallback callback = new PluginCallback();
        int execResult = executeTransactCommand(command, callback);
        if (execResult == ResultCode.RC_OK.getCode()) {
            mWasInitialized = true;
        }
    }
}
