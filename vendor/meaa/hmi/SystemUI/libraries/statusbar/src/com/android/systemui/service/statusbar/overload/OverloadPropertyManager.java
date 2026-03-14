/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */

package com.android.systemui.service.statusbar.overload;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 *
 * This manager is intended for overloading some properties of the arbitrary object.
 * A property could be some member variable, some parameter of a member object etc.
 *
 * @param <T> A class whose properties will be overloaded.
 */
public abstract class OverloadPropertyManager<T> {
    private final List<PropertyOverloadObserver<T>> mPropertyOverloadObservers = new ArrayList<>();
    private final Map<String, OverloadedProperty<T, ?>> mOverloadedPropertyMap = new HashMap<>();
    private final List<T> mOverloadedData = new ArrayList<>();

    /**
     * Adds {@link OverloadedProperty} The entry which knows how to overload correspondent property
     *
     * @param propertyName The property unique name.
     * @param property     The property {@link OverloadedProperty}.
     */
    protected final void addProperty(@NonNull String propertyName, OverloadedProperty<T, ?> property) {
        Objects.requireNonNull(propertyName);
        mOverloadedPropertyMap.put(propertyName, property);
    }

    /**
     * Removes {@link OverloadedProperty} property previously added to the manager.
     *
     * @param propertyName The property unique name.
     */
    protected final void removeProperty(@NonNull String propertyName) {
        mOverloadedPropertyMap.remove(propertyName);
    }

    /**
     * Adds {@link List list} of Objects whose properties will be overloaded.
     */
    public final void addOverloadedData(@NonNull List<T> overloadedData) {
        mOverloadedData.addAll(overloadedData);
    }

    /**
     * Returns {@link List list} of Objects whose properties will be overloaded.
     */
    public final List<T> getOverloadedData() {
        return mOverloadedData;
    }

    /**
     * Clears {@link List list} of Objects whose properties will be overloaded.
     */
    public final void clearData() {
        mOverloadedData.clear();
    }

    /**
     * Adds observer {@link List PropertyOverloadObserver} to be notified when some property was overloaded
     */
    public final void addPropertyOverloadObserver(PropertyOverloadObserver<T> propertyOverloadObserver) {
        final boolean isContains = mPropertyOverloadObservers.contains(propertyOverloadObserver);
        if (!isContains) {
            mPropertyOverloadObservers.add(propertyOverloadObserver);
        }
    }

    /**
     * Removes corresponding {@link List PropertyOverloadObserver} observer
     */
    public final void removePropertyOverloadObserver(PropertyOverloadObserver<T> propertyOverloadObserver) {
        mPropertyOverloadObservers.remove(propertyOverloadObserver);
    }

    /**
     * Does the same as {@link #applyOverload(OverloadInfo, boolean)}, but uses the list
     * of {@link OverloadInfo}.
     */
    public boolean applyOverload(List<OverloadInfo> overloadInfoList, boolean notifyOnOverload) {
        boolean result = false;
        for (OverloadInfo info : overloadInfoList) {
            boolean isOverload = applyOverload(info, notifyOnOverload);
            if (isOverload && !result) {
                result = true;
            }
        }

        return result;
    }

    /**
     * Overloads property of the object previously added by {@link #addOverloadedData(List)}
     * which matches with info defined in {@link OverloadInfo overloadInfo}.
     *
     * @param overloadInfo {@link OverloadInfo} contains information about overload, namely
     *                     what property we want to overload and in which object.
     * @param notifyOnOverload indicates whether the manager should notify observers when the
     *                         property was overloaded in the process of applying.
     * @return true if the property was overloaded, false otherwise.
     */
    public boolean applyOverload(OverloadInfo<?> overloadInfo, boolean notifyOnOverload) {
        boolean isOverloaded = false;

        final String attributeName = overloadInfo.getAttributeName();
        final String targetId = overloadInfo.getTargetId();
        final Object attribute = overloadInfo.getOverloadedAttribute();

        final T target = getTarget(targetId);
        final OverloadedProperty overloadedProperty = mOverloadedPropertyMap
                .get(attributeName);
        if (overloadedProperty != null && target != null) {
            if (attribute.getClass().equals(overloadedProperty.getType())) {
                isOverloaded = overloadedProperty.overload(target, attribute);
                if (notifyOnOverload && isOverloaded) {
                    notifyObservers(target, overloadInfo);
                }
            }
        }

        return isOverloaded;
    }

    private void notifyObservers(T target, OverloadInfo overloadInfo) {
        if (!mPropertyOverloadObservers.isEmpty()) {
            for (PropertyOverloadObserver<T> propertyOverloadObserver : mPropertyOverloadObservers) {
                propertyOverloadObserver.onPropertyOverloaded(target, overloadInfo);
            }
        }
    }

    /**
     * Returns particular target object defined by its unique id.
     * @param targetId The unique id tied into a some object whose property we want to overload.
     * @return Target object.
     */
    public abstract T getTarget(String targetId);

    /**
     * Observes changes occurred when some property overloads on the target object.
     */
    public interface PropertyOverloadObserver<Target> {
        /**
         * Called when property on target was overloaded.
         * @param target whose property was changed.
         * @param overloadInfo {@link OverloadInfo} which initiated the overload.
         */
       void onPropertyOverloaded(Target target, OverloadInfo<?> overloadInfo);
    }

    public interface OverloadedProperty<O, P> {
        boolean overload(O object, P property);
        String getName();
        Class<P> getType();
    }

    public static final class OverloadInfo<A> {
        private A mOverloadedAttribute;
        private String mAttributeName;
        private String mTargetId;

        public OverloadInfo(@Nullable A overloadedAttribute, @NonNull String attributeName,
                            @NonNull String objectId) {
            mOverloadedAttribute = overloadedAttribute;
            Objects.requireNonNull(attributeName);
            Objects.requireNonNull(objectId);
            mAttributeName = attributeName;
            mTargetId = objectId;
        }

        public A getOverloadedAttribute() {
            return mOverloadedAttribute;
        }

        public String getAttributeName() {
            return mAttributeName;
        }

        public String getTargetId() {
            return mTargetId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            OverloadInfo<?> that = (OverloadInfo<?>) o;
            return Objects.equals(mOverloadedAttribute, that.mOverloadedAttribute) &&
                    Objects.equals(mAttributeName, that.mAttributeName) &&
                    Objects.equals(mTargetId, that.mTargetId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(mOverloadedAttribute, mAttributeName, mTargetId);
        }

        @Override
        public String toString() {
            return "OverloadInfo{" +
                    "mOverloadedAttribute=" + mOverloadedAttribute +
                    ", mAttributeName='" + mAttributeName + '\'' +
                    ", mTargetId='" + mTargetId + '\'' +
                    '}';
        }
    }
}
