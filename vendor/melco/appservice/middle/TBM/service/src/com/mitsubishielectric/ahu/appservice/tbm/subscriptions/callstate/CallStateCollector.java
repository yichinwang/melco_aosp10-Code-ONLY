/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * This class is responsible to store ECallStatuses and ECallTypes
 * in wait list before sending to clients.
 */
public final class CallStateCollector {

    private static final int MAX_SET_SIZE = 2;

    private List<CallStateData> mWaitList = new ArrayList<>();
    private Set<ECallType> mCallTypeSet = new HashSet<>();
    private Set<ECallStatus> mCallStatusSet = new HashSet<>();

    /**
     * Save new values
     */
    public void addItem(ECallType callType, ECallStatus callStatus) {
        mWaitList.add(new CallStateData(callType, callStatus));

        mCallTypeSet.add(callType);
        mCallStatusSet.add(callStatus);
    }

    /**
     * This method should be called before start new collection iteration.
     * Clear data adb save init value.
     */
    public void initialize(ECallType callType, ECallStatus callStatus) {
        clearData();
        addItem(callType, callStatus);
    }

    /**
     * Return true if wait list could be sent to clients
     */
    public boolean finished() {
        return (mCallStatusSet.size() >= MAX_SET_SIZE) && (mCallTypeSet.size() >= MAX_SET_SIZE);
    }

    /**
     * Return wait list with statuses and types
     */
    public List<CallStateData> getWaitList() {
        return new ArrayList<>(mWaitList);
    }

    /**
     * Erase wait list
     */
    private void clearData() {
        mWaitList.clear();

        mCallTypeSet.clear();
        mCallStatusSet.clear();
    }
}
