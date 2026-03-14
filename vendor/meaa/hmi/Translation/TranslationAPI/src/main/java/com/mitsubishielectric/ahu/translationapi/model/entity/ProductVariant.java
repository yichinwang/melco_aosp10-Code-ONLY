/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.entity;

import java.util.Objects;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public final class ProductVariant implements Persistent {

    public interface Keys {
        String ID = "id";
        String NAME = "name";
    }

    private final int mId;
    private final String mName;

    public ProductVariant(int id, String name) {
        mId = id;
        mName = name;
    }

    public ProductVariant(String name) {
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
        final ProductVariant that = (ProductVariant) o;
        return mId == that.mId &&
                Objects.equals(mName, that.mName);
    }

    @Override
    public int hashCode() {

        return Objects.hash(mId, mName);
    }

    @Override
    public String toString() {
        return "ProductVariant{" +
                "mId=" + mId +
                ", mName='" + mName + '\'' +
                '}';
    }
}
