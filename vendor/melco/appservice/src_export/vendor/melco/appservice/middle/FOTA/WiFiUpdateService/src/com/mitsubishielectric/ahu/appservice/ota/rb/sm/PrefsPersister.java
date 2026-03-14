package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;

import java.util.HashMap;

public class PrefsPersister implements IPersistable {
    private static final String PERSIST_STATE_KEY = "state_machine_persist_state";
    private PersistentStore mPersisterStore;
    private HashMap<String, AbstractState> mStatesByName = new HashMap<>();

    public PrefsPersister(@NonNull PersistentStore persistentStore) {
        mPersisterStore = persistentStore;
    }

    public void addState(final AbstractState state) {
        mStatesByName.putIfAbsent(state.getClass().getSimpleName(), state);
    }

    public AbstractState getStateByName(final String stateName) {
        return mStatesByName.get(stateName);
    }

    @Override
    public AbstractState restoreOrDefault(final AbstractState defaultState) {
        String stateName = mPersisterStore.readString(PERSIST_STATE_KEY, null);
        return mStatesByName.getOrDefault(stateName, defaultState);
    }

    @Override
    public void persist(final AbstractState state) {
        addState(state);
        mPersisterStore.writeString(PERSIST_STATE_KEY, state.getName());
    }

    @Override
    public void reset() {
        mPersisterStore.remove(PERSIST_STATE_KEY);
    }
}
