/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.os.Message;
import android.support.annotation.NonNull;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * State transition table descriptor. Contains and provides actions for each state and event. Also
 * contains event and state map to appropriate index in loaded transition table.
 */
public class StateTransitionTable implements Serializable {

    /** Value is used as invalid index in state transition table. */
    public static final int INVALID_INDEX = -1;

    /** Transition table actions. [state][event][action entry][action and data] */
    private int[][][][] mTransitionActions;

    /** Event headers in transition table. */
    private final List<TransitionEvent> mEvents;

    /** State headers in transition table. */
    private final List<TransitionState> mStates;

    private static final long serialVersionUID = 1;

    /**
     * @param actionTable is an integer array with [state][event][action entry][action and data]
     *     dimensions
     * @param eventMap is an order of events described in actionTable
     * @param stateList is an order of state described in actionTable
     */
    public StateTransitionTable(
            @NonNull int[][][][] actionTable,
            @NonNull List<TransitionEvent> eventMap,
            @NonNull List<TransitionState> stateList) {
        mTransitionActions = actionTable.clone();
        mEvents = new ArrayList<>(eventMap);
        mStates = new ArrayList<>(stateList);
    }

    /**
     * Get action for appropriate state and event.
     *
     * @param state is an ordinal of TransitionState.
     * @param event is an ordinal of TransitionEvent.
     * @return ActionConsumer according to state and event transition table or <code>null</code> if
     *     passed parameters is not applicable for current table.
     */
    @NonNull
    public ActionConsumer getAction(int state, int event) {
        int eventIndex = getEventIndex(event);
        int stateIndex = getStateIndex(state);

        int[][] result = null;
        if (stateIndex == INVALID_INDEX) {
            throw new IllegalArgumentException("State cannot be found for ordinal: " + state);
        } else if (eventIndex == INVALID_INDEX) {
            throw new IllegalArgumentException("Event cannot be found for ordinal: " + event);
        } else {
            result = mTransitionActions[stateIndex][eventIndex];
        }

        if (result == null) {
            throw new IllegalArgumentException("All actions must be defined");
        }

        List<ActionConsumer> l = new ArrayList<>();
        for (int[] actions : result) {
            l.add(new Actions(actions, 0));
        }

        return new CompositeTransitionAction(l).reduce();
    }

    /**
     * Find corresponding index in transition table for event.
     *
     * @param event
     * @return {@link #INVALID_INDEX} if table doesn't contain required event.
     */
    public int getEventIndex(int event) {
        TransitionEvent transitionEvent = TransitionEvent.findEventByOrdinal(event);
        return transitionEvent == null ? INVALID_INDEX : getEvents().indexOf(transitionEvent);
    }

    /**
     * Find corresponding index in transition table for state.
     *
     * @param state
     * @return {@link #INVALID_INDEX} if table doesn't contain required state.
     */
    public int getStateIndex(int state) {
        TransitionState transitionState = TransitionState.findStateByOrdinal(state);
        return transitionState == null ? INVALID_INDEX : getStates().indexOf(transitionState);
    }

    @NonNull
    public List<TransitionEvent> getEvents() {
        return mEvents;
    }

    @NonNull
    public List<TransitionState> getStates() {
        return mStates;
    }

    public int[][][][] getTable() {
        return mTransitionActions;
    }

    private static class Actions implements ActionConsumer {
        private final int[] mActions;
        private int mCurrent;

        private Actions(@NonNull int[] actions, int startFrom) {
            mActions = actions;
            mCurrent = startFrom;
        }

        // Warnings cannot be logged from static private class
        @SuppressWarnings("squid:S1166")
        @Override
        public boolean run(@NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            boolean result;
            int currentPos = mCurrent;
            int action = mActions[currentPos];
            currentPos++;
            TransitionAction transitionAction = TransitionAction.values()[action];
            if (transitionAction == TransitionAction.ACT_IF) {
                TransitionIfCondition ifCond =
                        TransitionIfCondition.findByOrdinal(mActions[currentPos]);
                if (ifCond == null) {
                    throw new IllegalArgumentException(
                            "Couldn't find value in TransitionIfCondition by ordinal!");
                }

                currentPos++;
                if (ifCond.checkCondition(actionProvider, msg)) {
                    Actions subAction = new Actions(mActions, currentPos);
                    result = subAction.run(actionProvider, msg);
                } else {
                    result = true;
                }
            } else if (transitionAction == TransitionAction.ACT_UNLESS) {
                TransitionIfCondition ifCond =
                        TransitionIfCondition.findByOrdinal(mActions[currentPos]);
                if (ifCond == null) {
                    throw new IllegalArgumentException(
                            "Couldn't find value in TransitionIfCondition by ordinal!");
                }

                currentPos++;
                if (!ifCond.checkCondition(actionProvider, msg)) {
                    Actions subAction = new Actions(mActions, currentPos);
                    result = subAction.run(actionProvider, msg);
                } else {
                    result = true;
                }
            } else if (transitionAction == TransitionAction.ACT_DEFER) {
                // NOP
                result = true;
            } else {
                try {
                    ActionConsumer actionConsumer =
                            transitionAction.getActionConsumer(mActions[currentPos]);
                    if (actionConsumer != null) {
                        result = actionConsumer.run(actionProvider, msg);
                    } else {
                        throw new IllegalArgumentException("ActionConsumer is null!");
                    }
                } catch (Exception e) {
                    result = false;
                }
            }
            return result;
        }

        // Warnings cannot be logged from static private class
        @SuppressWarnings("squid:S1166")
        @Override
        public boolean revert(@NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            boolean result;
            int currentPos = mCurrent;
            int action = mActions[currentPos];
            currentPos++;
            TransitionAction transitionAction = TransitionAction.values()[action];
            if (transitionAction == TransitionAction.ACT_IF) {
                TransitionIfCondition ifCond =
                        TransitionIfCondition.findByOrdinal(mActions[currentPos]);
                if (ifCond == null) {
                    throw new IllegalArgumentException(
                            "Couldn't find value in TransitionIfCondition by ordinal!");
                }

                currentPos++;
                if (ifCond.checkCondition(actionProvider, msg)) {
                    Actions subAction = new Actions(mActions, currentPos);
                    result = subAction.revert(actionProvider, msg);
                } else {
                    result = true;
                }
            } else if (transitionAction == TransitionAction.ACT_UNLESS) {
                TransitionIfCondition ifCond =
                        TransitionIfCondition.findByOrdinal(mActions[currentPos]);
                if (ifCond == null) {
                    throw new IllegalArgumentException(
                            "Couldn't find value in TransitionIfCondition by ordinal!");
                }

                currentPos++;
                if (!ifCond.checkCondition(actionProvider, msg)) {
                    Actions subAction = new Actions(mActions, currentPos);
                    result = subAction.revert(actionProvider, msg);
                } else {
                    result = true;
                }
            } else if (transitionAction == TransitionAction.ACT_DEFER) {
                currentPos++;
                Actions subAction = new Actions(mActions, currentPos);
                result = subAction.run(actionProvider, msg);
            } else {
                try {
                    ActionConsumer actionConsumer =
                            transitionAction.getActionConsumer(mActions[currentPos]);
                    if (actionConsumer != null) {
                        result = actionConsumer.revert(actionProvider, msg);
                    } else {
                        throw new IllegalArgumentException("ActionConsumer is null!");
                    }
                } catch (Exception e) {
                    result = false;
                }
            }
            return result;
        }
    }
}
