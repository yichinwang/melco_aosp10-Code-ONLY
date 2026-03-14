/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class StatePriorityTable {

    private final TransitionState[][] mStatePriorityTable;
    private final List<TransitionState> mRowMap;
    private final List<TransitionState> mColumnMap;

    public StatePriorityTable(
            @NonNull TransitionState[][] statePriorityTable,
            @NonNull List<TransitionState> rowMap,
            @NonNull List<TransitionState> columnMap) {
        mStatePriorityTable = statePriorityTable.clone();
        mRowMap = new ArrayList<>(rowMap);
        mColumnMap = new ArrayList<>(columnMap);
    }

    @NonNull
    public String getPriorState(@Nullable String state1, @Nullable String state2)
            throws IllegalArgumentException {
        TransitionState transitionState1 = TransitionState.findStateByName(state1);
        TransitionState transitionState2 = TransitionState.findStateByName(state2);

        if (transitionState1 == null) {
            transitionState1 = TransitionState.DISCONNECTED_ALL;
        }
        if (transitionState2 == null) {
            transitionState2 = TransitionState.DISCONNECTED_ALL;
        }

        int row = mRowMap.indexOf(transitionState1);
        int column = mColumnMap.indexOf(transitionState2);

        TransitionState result;
        if (row != -1 && column != -1) {
            result = mStatePriorityTable[row][column];
        } else {
            throw new IllegalArgumentException(
                    "Unknown states for merge. state1: " + state1 + ", state2: " + state2);
        }

        return result.name();
    }
}
