/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.installconditions;

import android.annotation.NonNull;

import java.util.HashSet;
import java.util.Set;

/**
 * Encapsulates a single condition attribute that is used during the InstallConditions check.
 * This attribute consists of the name of a LID and its acceptable values.
 */
final class Condition {
    public static enum EType {
        LONG,
        FLOAT
    }

    private String mName = new String();
    private EType mType;
    private Set<Number> mAcceptableValues;

    // determines whether mAcceptableValues contains values that are NOT acceptable for condition
    private boolean mIsInverted;

    private Condition() {
        mAcceptableValues = new HashSet<>();
    }

    private Condition(Condition other) {
        this.mName = other.mName;
        this.mType = other.mType;
        this.mIsInverted = other.mIsInverted;
        this.mAcceptableValues = other.getAcceptableValues();
    }

    public String getName() {
        return mName;
    }

    public EType getType() {
        return mType;
    }

    public Set<Number> getAcceptableValues() {
        return new HashSet<>(mAcceptableValues);
    }

    public boolean isInverted() {
        return mIsInverted;
    }

    public static Builder newBuilder() {
        return new Condition().new Builder();
    }

    @Override
    public int hashCode() {
        return mName.hashCode();  // only mName (String) field is important
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }

        if ((other == null) || (this.getClass() != other.getClass())) {
            return false;
        }

        final Condition otherConverted = (Condition) other;
        return this.mName.equals(otherConverted.mName);
    }

    public class Builder {
        private Builder() {}

        public Builder setName(@NonNull String name) {
            Condition.this.mName = name;
            return this;
        }

        public Builder setType(@NonNull EType type) {
            Condition.this.mType = type;
            return this;
        }

        public Builder addAcceptableValue(@NonNull Number val) {
            Condition.this.mAcceptableValues.add(val);
            return this;
        }

        public Builder setInverted(boolean invertedStatus) {
            Condition.this.mIsInverted = invertedStatus;
            return this;
        }

        public Condition build() {
            return new Condition(Condition.this);
        }
    }
}
