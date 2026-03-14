/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.WHEN_ADD;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.ENTITY_READY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginLibUtils.executeTransactCommand;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.WHEN_ADD_DETECTED;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeFlagEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.EntityEventListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.TransactCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddEntityCommand;
import java.util.List;

class LowerEntitiesHandler extends EntityEventListenerAdapter {

    private final Logger mLogger =
            new Logger(LowerEntitiesHandler.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private final ExtNetworkManager mService = ExtNetworkManager.getInstance();
    private final ExtNetworkControllerManager mController =
            ExtNetworkControllerManager.getInstance();

    private final Entity mEntity;
    private final IEntityController mEntityController;
    private final List<ParcelUuid> mLowers;
    private final int mExpectedLowersNumber;
    private final IResultCallback mCallback;
    private boolean mWasRegistered;

    LowerEntitiesHandler(
            Entity entity,
            IEntityController controller,
            List<ParcelUuid> currentLowers,
            IResultCallback callback,
            int expectedAmountOfLowers) {
        mEntity = entity;
        mEntityController = controller;
        mLowers = currentLowers;
        mCallback = callback;
        mExpectedLowersNumber = expectedAmountOfLowers;
        mWasRegistered = mLowers.size() == mExpectedLowersNumber;
    }

    @Override
    public synchronized void onAdd(ParcelUuid uuid) {
        mLogger.d("onAdd(uuid=" + shortenUuid(uuid) + ")");
        Entity targetLower = mService.getEntity(uuid);
        if (targetLower != null) {
            if (!mLowers.contains(uuid)) {
                mLowers.add(uuid);
                if (targetLower.hasFlag(ENTITY_READY)) {
                    String ifname = targetLower.getExtraData(Constants.ExtraData.IFNAME);
                    mEntity.setExtraData(Constants.ExtraData.IFNAME, ifname);
                    mEntity.setFlag(ENTITY_READY, true);
                }
            }
            if (mExpectedLowersNumber == mLowers.size() && !mWasRegistered) {
                TransactCommand command = new TransactCommand();
                command.addCmd(new AddEntityCommand(mEntity, mLowers, mEntityController));
                int execResult = executeTransactCommand(command, mCallback);
                if (execResult == ResultCode.RC_OK.getCode()) {
                    mWasRegistered = true;
                    if (mEntity.hasFlag(ENTITY_READY)) {
                        selfDestructIfNeeded();
                    }
                }
            }
        }
    }

    @Override
    public synchronized void onFlagChange(ParcelUuid uuid, ChangeFlagEvent event) {
        mLogger.d("onFlagChange(" + "uuid=" + shortenUuid(uuid) + " event=" + event);
        Entity targetLower = mService.getEntity(uuid);
        if (targetLower != null) {
            if (!mLowers.contains(uuid)) {
                onAdd(uuid);
            }
            if (ENTITY_READY.equals(event.getFlag()) && event.isAdded()) {
                String ifname = targetLower.getExtraData(Constants.ExtraData.IFNAME);
                if (mWasRegistered) {
                    int resultCode =
                            mController.setExtraDataWithoutRequest(
                                    mEntity.getId(), Constants.ExtraData.IFNAME, ifname);
                    if (resultCode == ResultCode.RC_OK.getCode()) {
                        mController.setFlagWithoutRequest(mEntity.getId(), ENTITY_READY, true);
                        selfDestructIfNeeded();
                    }
                } else {
                    mEntity.setExtraData(Constants.ExtraData.IFNAME, ifname);
                    mEntity.setFlag(ENTITY_READY, true);
                }
            }
        }
    }

    @Override
    public synchronized void onRemove(ParcelUuid uuid) {
        if (mLowers.remove(uuid)) {
            mLogger.d("onRemove(uuid=" + shortenUuid(uuid) + ")");
            mWasRegistered = false;
            selfDestructIfNeeded();
        }
    }

    private void selfDestructIfNeeded() {
        if (WHEN_ADD_DETECTED.equals(mEntity.getExtraData(WHEN_ADD))) {
            mLogger.d("We are done now, unregistering..");
            mService.unregisterEntityEventListener(this);
        }
    }
}
