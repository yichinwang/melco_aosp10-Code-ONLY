/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import android.os.RemoteException;
import android.util.Pair;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PC_ADD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PC_ADD_EXISTS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PC_REMOVE_BY_POPUP_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PC_REMOVE_BY_SEQUENCE_NUMBER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PC_REMOVE_BY_SEQUENCE_NUMBER_KEY_NOT_FOUND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PC_REMOVE_FROM_CONTAINER_POPUP_MANAGER_CANCEL_RESULT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PC_REMOVE_FROM_CONTAINER_POPUP_MANAGER_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PC_REMOVE_BY_POPUP_ID_KEY_NOT_FOUND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * This class implements behaviour for show and hide popup
 */
public final class PopupContainer implements IPopupContainer {

    /**
     * {
     *     [PopupId, SequenceNumber] : backLight
     * }
     */
    private final Map<Pair<Integer, Integer>, Boolean> mPopupContainer = new HashMap<>();
    private final IBacklightController mBackLightController;
    private final PopupManager mPopupManager;

    public PopupContainer(IBacklightController backLightController, PopupManager popupManager) {
        mBackLightController = Objects.requireNonNull(backLightController,
                "TBM.PopupContainer: BackLightController should be not null");
        mPopupManager = Objects.requireNonNull(popupManager,
                "TBM.PopupContainer: PopupManager should be not null");
    }

    @Override
    public void add(int id, int sequenceNumber, boolean backLightOff) {
        Pair<Integer, Integer> popupKey = new Pair<>(id, sequenceNumber);

        if (mPopupContainer.containsKey(popupKey)) {
            MLog.w(TBM_FUNCTION_ID, PC_ADD_EXISTS, id, sequenceNumber, String.valueOf(backLightOff));
        } else {
            MLog.i(TBM_FUNCTION_ID, PC_ADD, id, sequenceNumber, String.valueOf(backLightOff));
        }

        mPopupContainer.put(popupKey, backLightOff);
    }


    /**
     * This method return key from {@link PopupContainer#mPopupContainer} by "@param id" that
     * {@link PopupManager} return when method
     * {@link PopupManager#show(ExtPopupReqInfo, ExtPopupNotificationListener)} was called
     * @param id - popupId {@link PopupManager#show(ExtPopupReqInfo, ExtPopupNotificationListener)}
     * @return null if key was not found.
     */
    private Pair<Integer, Integer> getContainerKeyByPopupId(int id) {
        Pair<Integer, Integer> popupContainerId = null;
        for (Pair<Integer, Integer> key : mPopupContainer.keySet()) {
            if (key.first == id) {
                popupContainerId = key;
                break;
            }
        }

        return popupContainerId;
    }

    /**
     * This method return key from {@link PopupContainer#mPopupContainer} by "@param sequenceID"
     * that was set to intent for close button.
     * @param sequenceId - value from intent.
     * @return null if key was not found.
     */
    private Pair<Integer, Integer> getContainerKeyByPopupSequenceId(int sequenceId) {
        Pair<Integer, Integer> popupContainerId = null;
        for (Pair<Integer, Integer> key : mPopupContainer.keySet()) {
            if (key.second == sequenceId) {
                popupContainerId = key;
                break;
            }
        }

        return popupContainerId;
    }

    /**
     * Remove item from container. If request comes from "close button" then
     * {@link PopupManager#cancel(int, boolean)} should be called.
     */
    private boolean removeFromContainer(Pair<Integer, Integer> key, boolean cancelInPopupManager) {
        boolean result = false;
        Boolean turnOffBackLight = mPopupContainer.get(key);
        mPopupContainer.remove(key);
        // turn off back light only if this popup was single with request to turn on back light
        if (turnOffBackLight && !mPopupContainer.containsValue(true)) {
            mBackLightController.turnOff();
        }
        if (cancelInPopupManager) {
            try {
                boolean cancelResult = mPopupManager.cancel(key.first, true);
                result = true;
                MLog.i(TBM_FUNCTION_ID, PC_REMOVE_FROM_CONTAINER_POPUP_MANAGER_CANCEL_RESULT,
                        "" + cancelResult);
            } catch (RemoteException e) {
                logException(PC_REMOVE_FROM_CONTAINER_POPUP_MANAGER_EXCEPTION, e);
            }
        } else {
            result = true;
        }
        return result;
    }

    @Override
    public boolean removeByPopupId(int id) {
        MLog.i(TBM_FUNCTION_ID, PC_REMOVE_BY_POPUP_ID, id);
        boolean result;
        Pair<Integer, Integer> popupContainerId = getContainerKeyByPopupId(id);
        if (popupContainerId != null) {
            result = removeFromContainer(popupContainerId, false);
        } else {
            result = false;
            MLog.i(TBM_FUNCTION_ID, PC_REMOVE_BY_POPUP_ID_KEY_NOT_FOUND, id);
        }
        return result;
    }

    @Override
    public boolean removeBySequenceId(int sequenceId) {
        MLog.i(TBM_FUNCTION_ID, PC_REMOVE_BY_SEQUENCE_NUMBER, sequenceId);
        boolean result;
        Pair<Integer, Integer> popupContainerId = getContainerKeyByPopupSequenceId(sequenceId);
        if (popupContainerId != null) {
            result = removeFromContainer(popupContainerId, true);
        } else {
            result = false;
            MLog.i(TBM_FUNCTION_ID, PC_REMOVE_BY_SEQUENCE_NUMBER_KEY_NOT_FOUND, sequenceId);
        }
        return result;
    }

    @Override
    public void clear(boolean isShutdown) {
        List<Integer> sequenceIds = new ArrayList<>();
        if (isShutdown) {
            mPopupContainer.keySet()
                    .forEach(k -> sequenceIds.add(k.second));
        } else {
            mPopupContainer.entrySet().forEach(entry -> {
                if (entry.getValue()) {
                    sequenceIds.add(entry.getKey().second);
                }
            });
        }
        sequenceIds.forEach(this::removeBySequenceId);
    }
}
