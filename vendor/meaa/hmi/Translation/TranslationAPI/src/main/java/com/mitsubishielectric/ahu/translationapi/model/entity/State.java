/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.entity;

import java.util.Objects;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public final class State implements Persistent {

    public interface Keys {
        String ID = "id";
        String NAME = "name";
    }

    private final int mId;
    private final String mName;

    public State(int id, String name) {
        mId = id;
        mName = name;
    }

    public State(String name) {
        this(0, name);
    }

    @Override
    public int getId() {
        return mId;
    }

    public String getName() {
        return mName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final State state = (State) o;
        return mId == state.mId &&
                Objects.equals(mName, state.mName);
    }

    @Override
    public int hashCode() {

        return Objects.hash(mId, mName);
    }

    @Override
    public String toString() {
        return "State{" +
                "mId=" + mId +
                ", mName='" + mName + '\'' +
                '}';
    }
}
