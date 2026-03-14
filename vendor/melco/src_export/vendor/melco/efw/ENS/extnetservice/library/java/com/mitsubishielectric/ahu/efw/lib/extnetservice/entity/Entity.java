/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNonNull;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.net.NetworkPolicyRule;
import android.os.Parcel;
import android.os.ParcelUuid;
import android.os.Parcelable;
import android.util.ArrayMap;
import android.util.ArraySet;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Change entity's available state event descriptor. Instance is created and sent by
 * ExtNetworkService to IEntityEventListeners.
 */
public final class Entity implements Parcelable {

    /** Bit mask to set and check entity's availability. */
    private static final int AVAILABLE_FLAG = 1;

    /** Storage for entity's string type extra data records. */
    private final ArrayMap<String, String> mExtraData = new ArrayMap<>();

    /** Storage for entity's typed extra data records. */
    private final ArrayMap<Class<? extends Parcelable>, List<Parcelable>> mMultiData =
            new ArrayMap<>();

    /** Only these types are allowed to be stored to the ExtraData */
    private final Class<?>[] mAllowedExtraDataTypes = {
        LinuxRoute.class,
        LinkProperties.class,
        NetFilterCommand.class,
        NetworkPolicyRule.class,
        ArpEntry.class
    };
    /** Storage for entity's flags. */
    private final ArraySet<String> mFlags = new ArraySet<>();
    /**
     * Entity's type.
     *
     * @see EntityType
     */
    private final EntityType mType;

    /** Entity's id. Never should be <code>null</code> */
    private ParcelUuid mUuid;

    /** Entity's name */
    private String mName;

    /** Bitmask for boolean flags of entity. e.g. {@link #AVAILABLE_FLAG} */
    private int mInnerFlags;

    /**
     * Initialize new Entity with required type. Entity id is auto generated and in case of any
     * collisions should be renew with {@link #renewId()}
     *
     * @param type is an entity's type {@link EntityType}
     * @throws IllegalArgumentException is thrown if parameter type is null
     */
    public Entity(@NonNull EntityType type) {
        if (isNonNull(type)) {
            mType = type;
            mUuid = new ParcelUuid(UUID.randomUUID());
        } else {
            throw new IllegalArgumentException("Parameter 'type' can not be null");
        }
    }

    /**
     * Create new Entity with specified type and copy all extra data and flags from passed parent
     * Entity.
     *
     * @param entity is an entity which should be copied except its type, name and id
     * @param type is a new entity's type {@link EntityType}
     */
    public Entity(@NonNull Entity entity, @NonNull EntityType type) {
        this(type);
        copyExtraDataFrom(entity);
        mFlags.addAll(entity.mFlags);
        mInnerFlags = entity.mInnerFlags;
    }

    /**
     * Make full copy of passed entity including id.
     *
     * @param entity is an entity which should be copied. Argument should not be null because there
     *     is no checks for null object.
     */
    public Entity(@NonNull Entity entity) {
        this(entity, entity.getType());
        mUuid = entity.mUuid;
        mName = entity.mName;
    }

    /** @return id of entity */
    public ParcelUuid getId() {
        return mUuid;
    }

    /**
     * Update id of entity. Should be used in case of any collisions of ids.
     *
     * @return renewed id of entity.
     */
    @NonNull
    public ParcelUuid renewId() {
        mUuid = new ParcelUuid(UUID.randomUUID());
        return mUuid;
    }

    /** @return type of entity. */
    @NonNull
    public EntityType getType() {
        return mType;
    }

    /**
     * @return name of entity. If name is not set then collapsed id of entity will be returned, e.g.
     *     1a2b...3c4d
     */
    @NonNull
    public String getName() {
        String result = mName;
        if (result == null) {
            result = Utils.shortenUuid(mUuid);
        }
        return result;
    }

    /**
     * Set new name for entity.
     *
     * @param name is a new name value. Argument can be null but in this case {@link #getName()}
     *     will return default value.
     */
    public void setName(@Nullable String name) {
        mName = name;
    }

    /**
     * Get current available state of entity.
     *
     * @return <code>true</code> if entity is available.
     */
    public boolean isAvailable() {
        return (mInnerFlags & AVAILABLE_FLAG) != 0;
    }

    /**
     * Set current available state of entity.
     *
     * @param available is a new state.
     */
    public void setAvailable(boolean available) {
        if (available) {
            mInnerFlags |= AVAILABLE_FLAG;
        } else {
            mInnerFlags &= ~AVAILABLE_FLAG;
        }
    }

    /**
     * Setup or drop string type extra data to the entity.
     *
     * @param key is a key value of extra data. Should never be null.
     * @param value is an extra data which should be set. If value is <code>null</code> than data
     *     will be dropped at all from storage.
     */
    public void setExtraData(@NonNull String key, String value) {
        if (value == null) {
            mExtraData.remove(key);
        } else {
            mExtraData.put(key, value);
        }
    }

    /**
     * Adds typed extra data to the entity. The type of the extra data object should be allowed to
     * be stored explicitly. Allowed types: {@link LinuxRoute},{@link LinkProperties}
     *
     * @param type is a type of the extra data. Should never be null.
     * @param value is an extra data object value which should be set. If value is <code>null</code>
     *     data will be dropped at all from storage.
     * @throws IllegalArgumentException in the case of incompatible key type
     */
    public <T extends Parcelable> void setExtraData(@NonNull Class<T> type, T value) {
        if (value == null) {
            mMultiData.remove(type);
        } else if (Arrays.asList(mAllowedExtraDataTypes).contains(type)) {
            mMultiData.computeIfAbsent(type, v -> new ArrayList<>()).add(value);
        } else {
            final String list =
                    Arrays.stream(mAllowedExtraDataTypes)
                            .map(Class::getSimpleName)
                            .reduce("", (result, elem) -> result + elem + " ");
            throw new IllegalArgumentException("Incompatible class type, allowed only: " + list);
        }
    }

    /**
     * Remove typed extra data entry of the entity.
     *
     * @param type is a type of the extra data. Should never be null.
     * @param value is an extra data object value which should be removed.
     * @return true if success, false if absent
     */
    public <T extends Parcelable> boolean removeExtraData(@NonNull Class<T> type, T value) {
        boolean result = false;
        List<Parcelable> l = mMultiData.get(type);
        if (l != null) {
            l.remove(value);
            if (l.isEmpty()) {
                mMultiData.remove(type);
            }
            result = true;
        }
        return result;
    }

    /**
     * Copy all ExtraData from another Entity
     *
     * @param entity ExtraData source. Should never be null.
     */
    public void copyExtraDataFrom(@NonNull Entity entity) {
        mExtraData.putAll(entity.mExtraData);
        mMultiData.putAll(entity.mMultiData);
    }

    /**
     * Get extra data by key {@link
     * com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData}
     *
     * @param key is an extra data key.
     * @return stored value. <code>null</code> is returned if there is no stored data for given key.
     */
    public String getExtraData(@NonNull String key) {
        return mExtraData.get(key);
    }

    /**
     * Get extra data by key.
     *
     * @param typeKey is an extra data key.
     * @return stored value. Collections.emptyList is returned if there is no stored data for given
     *     key.
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getExtraData(@NonNull Class<T> typeKey) {
        return (List<T>) mMultiData.getOrDefault(typeKey, Collections.emptyList());
    }

    /**
     * Check if any extra data is stored by given key
     *
     * @param key is an extra data key.
     * @return <code>true</code> if data is stored and non <code>null</code>.
     */
    public boolean hasExtraData(String key) {
        return mExtraData.containsKey(key);
    }

    /**
     * Check if any extra data is stored by given key
     *
     * @param key is an extra data key.
     * @return <code>true</code> if data is stored and non <code>null</code>.
     */
    public <T extends Parcelable> boolean hasExtraData(@NonNull Class<T> key) {
        return mMultiData.containsKey(key);
    }

    /**
     * Setup or drop flag for entity.
     *
     * @param flag is an entity flag. Should be non <code>null</code>.
     * @param addNotRemove should <code>true</code> if flag should be added and otherwise if
     *     dropped.
     */
    public void setFlag(String flag, boolean addNotRemove) {
        if (addNotRemove) {
            mFlags.add(flag);
        } else {
            mFlags.remove(flag);
        }
    }

    /**
     * Check if flag is set for entity.
     *
     * @param flag which should be checked.
     * @return <code>true</code> if flag is set.
     */
    public boolean hasFlag(@NonNull String flag) {
        return mFlags.contains(flag);
    }

    /**
     * Initialize new Entity from Parcel object.
     *
     * @param in is an parcel object with serialized entity.
     */
    @SuppressWarnings("unchecked")
    private Entity(Parcel in) {
        this(EntityType.values()[in.readInt()]);
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        mUuid = in.readParcelable(classLoader);
        mName = in.readString();

        ArrayList<String> flags = new ArrayList<>();
        in.readList(flags, classLoader);
        mFlags.addAll(flags);

        mInnerFlags = in.readInt();
        in.readMap(mExtraData, classLoader);
        int multiMapSize = in.readInt();
        try {
            for (int i = 0; i < multiMapSize; ++i) {
                Class<? extends Parcelable> key =
                        (Class<? extends Parcelable>) Class.forName(in.readString());
                ArrayList<Parcelable> val = new ArrayList<>();
                in.readList(val, classLoader);
                mMultiData.put(key, val);
            }
        } catch (ClassNotFoundException e) {
            // Never enter here because the arguments has been checked at the input
            // throw new BadParcelableException("Bad ExtraData type for Entity " + mName);
        }
    }

    /** @see Parcelable#describeContents() */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Serialize entity to Parcel object
     *
     * @see Parcelable#writeToParcel(Parcel, int)
     */
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeInt(mType.ordinal());
        parcel.writeParcelable(mUuid, flags);
        parcel.writeString(mName);
        parcel.writeList(new ArrayList<>(mFlags));
        parcel.writeInt(mInnerFlags);
        parcel.writeMap(mExtraData);
        parcel.writeInt(mMultiData.size());
        mMultiData.forEach(
                (k, list) -> {
                    parcel.writeString(k.getName());
                    parcel.writeList(list);
                });
    }

    /** Is used by {@link android.os.Binder} object to deserialize Entity from Parcel. */
    public static final Creator<Entity> CREATOR =
            new Creator<Entity>() {
                @Override
                public Entity createFromParcel(Parcel in) {
                    return new Entity(in);
                }

                @Override
                public Entity[] newArray(int size) {
                    size = Math.max(0, size);
                    return new Entity[size];
                }
            };

    @Override
    public boolean equals(Object obj) {
        boolean result = false;
        if (obj instanceof Entity) {
            if (obj == this) {
                result = true;
            } else {
                Entity that = (Entity) obj;
                result = that.mUuid.equals(this.mUuid);
            }
        }

        return result;
    }

    @Override
    public int hashCode() {
        return mUuid.hashCode();
    }

    @Override
    public String toString() {
        return getType() + ":" + getName();
    }

    /** Enumeration of available entity types */
    public enum EntityType {
        /**
         * Top level entity type. Should be used if ExtNetworkService should register new
         * NetworkManager to the Connectivity.
         */
        PATH,
        /** Entity type to describe intermediate network elements */
        PATHNODE,
        /** Low level entity type which is used to describe network links of the current device. */
        LINK;

        /** @return short string representation of EntityType. Overridden for logdog. */
        @Override
        public String toString() {
            String result;
            switch (this) {
                case PATH:
                    result = "P";
                    break;

                case PATHNODE:
                    result = "PN";
                    break;

                case LINK:
                    result = "L";
                    break;

                default:
                    throw new IllegalStateException("Unknown entity type: " + super.toString());
            }
            return result;
        }
    }
}
