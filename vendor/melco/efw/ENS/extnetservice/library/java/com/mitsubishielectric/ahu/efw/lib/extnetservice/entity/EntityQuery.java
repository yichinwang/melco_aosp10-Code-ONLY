/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNonNull;

import android.annotation.IntDef;
import android.annotation.NonNull;
import android.os.Parcel;
import android.os.ParcelUuid;
import android.os.Parcelable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Parcelable query for Entities. It is flexible approach to get needed Entities by some criteria.
 *
 * <p>Example of usage: <code>
 * <br/><br/>
 * // default query and applied for all entities.
 * EntityQuery q = new EntityQuery();
 *
 * <br/><br/>
 * // query to check is entity is available.
 * EntityQuery q = new EntityQuery().isAvailable();
 *
 * <br/><br/>
 * // query to check is entity is available and type of entity is LINK.
 * EntityQuery q = new EntityQuery().isAvailable()
 * .and(new EntityQuery().eqType(EntityType.LINK);
 * <br/><br/>
 * // query to check is entity type is PATH or entity has flag ROAMING.
 * EntityQuery q = new EntityQuery().eqType(PATH)
 * .or(new EntityQuery().hasFlag("ROAMING");
 * </code>
 */
public final class EntityQuery implements Parcelable {

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({
        CMD_DEFAULT,
        CMD_EQ_ID,
        CMD_EQ_IDS,
        CMD_HAS_TYPE,
        CMD_AVAILABLE,
        CMD_UNAVAILABLE,
        CMD_HAS_FLAG,
        CMD_NOT_HAVE_FLAG,
        CMD_MATCH_EXTRA_DATA,
        CMD_NOT_MATCH_EXTRA_DATA,
        CMD_HAS_EXTRA_DATA,
        CMD_NOT_HAVE_EXTRA_DATA,
        CMD_AND,
        CMD_OR,
        CMD_XOR,
        CMD_EXCLUDE
    })
    private @interface QueryCommand {}

    private static final int CMD_DEFAULT = 0;
    private static final int CMD_EQ_ID = 1;
    private static final int CMD_EQ_IDS = 2;
    private static final int CMD_HAS_TYPE = 3;
    private static final int CMD_AVAILABLE = 4;
    private static final int CMD_UNAVAILABLE = 5;
    private static final int CMD_HAS_FLAG = 6;
    private static final int CMD_NOT_HAVE_FLAG = 7;
    private static final int CMD_MATCH_EXTRA_DATA = 8;
    private static final int CMD_NOT_MATCH_EXTRA_DATA = 9;
    private static final int CMD_HAS_EXTRA_DATA = 10;
    private static final int CMD_NOT_HAVE_EXTRA_DATA = 11;
    private static final int CMD_EQ_NAME = 12;

    private static final int CMD_AND = 20;
    private static final int CMD_OR = 21;
    private static final int CMD_XOR = 22;
    private static final int CMD_EXCLUDE = 23;

    private static final String ARGUMENT_IS_NULL_MESSAGE = "Argument must not be null";
    private static final String UNKNOWN_CMD_MESSAGE = "Unknown command: ";

    @QueryCommand private final int mCmd;

    private List<Object> mParameters = new ArrayList<>();

    /** Initialize default EntityQuery which is applied for all Entities. */
    public EntityQuery() {
        this(CMD_DEFAULT);
    }

    /**
     * Initialize specific EntityQuery
     *
     * @param cmd is a query descriptor.
     */
    private EntityQuery(@QueryCommand int cmd) {
        mCmd = cmd;
    }

    /**
     * Deserialize entity from Parcel object.
     *
     * @param parcel is an Parcel object.
     */
    private EntityQuery(Parcel parcel) {
        this(parcel.readInt());
        readFromParcel(parcel, mCmd);
    }

    /**
     * Apply current query for all passed entities.
     *
     * @param entities is input entities list for filtering. Parameter should not be null.
     * @return filtered list with entities which are satisfy query.
     */
    @NonNull
    public List<Entity> eval(@NonNull List<Entity> entities) {
        List<Entity> result = new ArrayList<>();
        Predicate<Entity> query = getQuery();

        for (Entity e : entities) {
            if (query.test(e)) {
                result.add(e);
            }
        }

        return result;
    }

    /**
     * Check is Entity is satisfy query.
     *
     * @param entity is en entity to be checked. Should not be null.
     * @return <code>true</code> entity is satisfy query.
     */
    public boolean eval(@NonNull Entity entity) {
        return getQuery().test(entity);
    }

    /**
     * Create a new EntityQuery result of which is Entity which has id that equals required Uuid.
     *
     * @param uuid is an id of the required Entity.
     * @return new specific query.
     * @throws IllegalArgumentException is uuid parameter is <code>null</code>.
     */
    @NonNull
    public EntityQuery eqId(@NonNull ParcelUuid uuid) {
        EntityQuery result = new EntityQuery(CMD_EQ_ID);
        if (isNonNull(uuid)) {
            result.putParam(uuid);
        } else {
            throw new IllegalArgumentException(ARGUMENT_IS_NULL_MESSAGE);
        }

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery result of which will be Entities which have id that equals one of
     * the required uuids.
     *
     * @param uuids is an ids of the required Entities.
     * @return new specific query.
     * @throws IllegalArgumentException if uuids parameter list is <code>null</code> or empty.
     */
    @NonNull
    public EntityQuery eqIds(@NonNull List<ParcelUuid> uuids) {
        EntityQuery result = new EntityQuery(CMD_EQ_IDS);
        if (isNonNull(uuids) && !uuids.isEmpty()) {
            result.putParam(uuids);
        } else {
            throw new IllegalArgumentException("Argument must not be null or empty");
        }

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery result of which will be list of Entities with required type.
     *
     * @param entityType is an required EntityType.
     * @return new specific query.
     * @throws IllegalArgumentException if entityType parameter is <code>null</code>.
     */
    @NonNull
    public EntityQuery eqType(@NonNull EntityType entityType) {
        EntityQuery result = new EntityQuery(CMD_HAS_TYPE);
        if (isNonNull(entityType)) {
            result.putParam(entityType);
        } else {
            throw new IllegalArgumentException(ARGUMENT_IS_NULL_MESSAGE);
        }

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery that corresponds to the Link entity type equals to
     * eqType(EntityType.LINK)
     *
     * @return new specific query
     * @throws IllegalArgumentException if entityType parameter is <code>null</code>
     */
    public EntityQuery isLink() {
        return eqType(EntityType.LINK);
    }

    /**
     * Create a new EntityQuery that corresponds to the PathNode entity type equals to
     * eqType(EntityType.PATHNODE)
     *
     * @return new specific query
     * @throws IllegalArgumentException if entityType parameter is <code>null</code>
     */
    public EntityQuery isPathNode() {
        return eqType(EntityType.PATHNODE);
    }

    /**
     * Create a new EntityQuery that corresponds to the Path entity type equals to
     * eqType(EntityType.PATH)
     *
     * @return new specific query
     * @throws IllegalArgumentException if entityType parameter is <code>null</code>
     */
    public EntityQuery isPath() {
        return eqType(EntityType.PATH);
    }

    /**
     * Create a new EntityQuery result of which is list with all Entities with required name.
     *
     * @param name is a required name of Entity.
     * @return new specific query.
     */
    @NonNull
    public EntityQuery eqName(@NonNull String name) {
        EntityQuery result = new EntityQuery(CMD_EQ_NAME);
        if (isNonNull(name)) {
            result.putParam(name);
        } else {
            throw new IllegalArgumentException(ARGUMENT_IS_NULL_MESSAGE);
        }

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery result of which is list with all available Entities.
     *
     * @return new specific query.
     */
    @NonNull
    public EntityQuery isAvailable() {
        return composeIfNotDefault(new EntityQuery(CMD_AVAILABLE));
    }

    /**
     * Create a new EntityQuery result of which is list with all unavailable Entities.
     *
     * @return new specific query.
     */
    @NonNull
    public EntityQuery isUnavailable() {
        return composeIfNotDefault(new EntityQuery(CMD_UNAVAILABLE));
    }

    /**
     * Create a new EntityQuery result of which is list with all Entities with required flag.
     *
     * @param flag is a required flag.
     * @return new specific query.
     * @throws IllegalArgumentException if flag parameter is <code>null</code> or empty.
     */
    @NonNull
    public EntityQuery hasFlag(@NonNull String flag) {
        checkEmptyString(flag, "flag");

        EntityQuery result = new EntityQuery(CMD_HAS_FLAG);
        result.putParam(flag);

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery result of which is list with all Entities without required flag.
     *
     * @param flag is a required flag.
     * @return new specific query.
     * @throws IllegalArgumentException if flag parameter is <code>null</code> or empty.
     */
    @NonNull
    public EntityQuery notHaveFlag(@NonNull String flag) {
        checkEmptyString(flag, "flag");

        EntityQuery result = new EntityQuery(CMD_NOT_HAVE_FLAG);
        result.putParam(flag);

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery result of which is list with all Entities with required extra data.
     *
     * @param key is an extra data key.
     * @param value is a required extra data value.
     * @return new specific query.
     * @throws IllegalArgumentException if key or value parameter is <code>null</code> or empty.
     */
    @NonNull
    public EntityQuery matchExtraData(@NonNull String key, @NonNull String value) {
        checkEmptyString(key, "key");
        checkEmptyString(value, "value");

        EntityQuery result = new EntityQuery(CMD_MATCH_EXTRA_DATA);
        result.putParam(key);
        result.putParam(value);

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery result of which is list with all Entities without required extra
     * data.
     *
     * @param key is an extra data key.
     * @param value is a required extra data value.
     * @return new specific query.
     * @throws IllegalArgumentException if key or value parameter is <code>null</code> or empty.
     */
    @NonNull
    public EntityQuery notMatchExtraData(@NonNull String key, @NonNull String value) {
        checkEmptyString(key, "key");
        checkEmptyString(value, "value");

        EntityQuery result = new EntityQuery(CMD_NOT_MATCH_EXTRA_DATA);
        result.putParam(key);
        result.putParam(value);

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery result of which is a list with all Entities with extra data with
     * required key is not <code>null</code>.
     *
     * @param key is an extra data key.
     * @return new specific query.
     * @throws IllegalArgumentException if key parameter is <code>null</code> or empty.
     */
    @NonNull
    public EntityQuery hasExtraData(@NonNull String key) {
        checkEmptyString(key, "key");

        EntityQuery result = new EntityQuery(CMD_HAS_EXTRA_DATA);
        result.putParam(key);

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery result of which is a list with all Entities with extra data with
     * required key is <code>null</code>.
     *
     * @param key is an extra data key.
     * @return new specific query.
     * @throws IllegalArgumentException if key parameter is <code>null</code> or empty.
     */
    @NonNull
    public EntityQuery notHaveExtraData(@NonNull String key) {
        checkEmptyString(key, "key");

        EntityQuery result = new EntityQuery(CMD_NOT_HAVE_EXTRA_DATA);
        result.putParam(key);

        return composeIfNotDefault(result);
    }

    /**
     * Create a new EntityQuery result of which will be intersection results of current and incoming
     * queries.
     *
     * <p>If result of current query is entities {A, B} and result of incoming query is entities
     * {B,C} then result of intersection query will be entity {B}.
     *
     * @param query is an incoming query with result which should be intersected with result of
     *     current query.
     * @return EntityQuery which will intersect results of the incoming from the current queries.
     * @throws IllegalArgumentException if query parameter is default query or <code>null</code>.
     */
    @NonNull
    public EntityQuery and(@NonNull EntityQuery query) {
        EntityQuery result;
        if (isNonNull(query) && query.getCmd() != CMD_DEFAULT) {
            if (this.getCmd() == CMD_DEFAULT) {
                result = query;
            } else {
                result = createLogicalQuery(CMD_AND, this, query);
            }
        } else {
            throw new IllegalArgumentException(
                    "Arguments must not be null or default query."
                            + " Passed query: "
                            + query
                            + ", Current query: "
                            + this);
        }
        return result;
    }

    /**
     * Create a new EntityQuery result of which will be union results of current and incoming
     * queries. If result of current query is entities {A, B} and result of incoming query is
     * entities {B, C} then result of union query will be entities {A, B, C}.
     *
     * @param query is an incoming query with result which should be intersected with result of
     *     current.
     * @return EntityQuery which will create union with results of the incoming from the current
     *     queries.
     * @throws IllegalArgumentException if query parameter is default query or <code>null</code>.
     */
    @NonNull
    public EntityQuery or(@NonNull EntityQuery query) {
        EntityQuery result;
        if (isNonNull(query) && query.getCmd() != CMD_DEFAULT) {
            if (this.getCmd() == CMD_DEFAULT) {
                result = query;
            } else {
                result = createLogicalQuery(CMD_OR, this, query);
            }
        } else {
            throw new IllegalArgumentException(
                    "Arguments must not be null or default query."
                            + " Passed query: "
                            + query
                            + ", Current query: "
                            + this);
        }
        return result;
    }

    /**
     * Create a new EntityQuery result of which will be symmetric difference between current and
     * incoming queries. If result of current query is entities {A, B} and result of incoming query
     * is entities {B, C} then result of symmetric difference query will be entities {A, C}.
     *
     * @param query is an incoming query with result which should be used to find symmetric
     *     difference with result of the current query.
     * @return EntityQuery which will apply symmetric difference to results of the incoming and the
     *     current queries.
     * @throws IllegalArgumentException if query parameter is default query or <code>null</code>.
     */
    @NonNull
    public EntityQuery xor(@NonNull EntityQuery query) {
        if (!isNonNull(query)) {
            throw new IllegalArgumentException(ARGUMENT_IS_NULL_MESSAGE);
        }

        return createLogicalQuery(CMD_XOR, this, query);
    }

    /**
     * Create a new EntityQuery result of which will be excluding result of incoming query from the
     * current one. If result of current query is entities {A, B, D, E} and result of incoming query
     * is entities {B, C} then result of symmetric difference query will be entities {A, D, E}
     *
     * @param query is an incoming query with result which should be excluded from the current one
     * @return EntityQuery which will exclude result of the incoming from the current one.
     * @throws IllegalArgumentException if query parameter is default query or <code>null</code>.
     */
    @NonNull
    public EntityQuery exclude(@NonNull EntityQuery query) {
        if (!isNonNull(query)) {
            throw new IllegalArgumentException(ARGUMENT_IS_NULL_MESSAGE);
        }
        return createLogicalQuery(CMD_EXCLUDE, this, query);
    }

    /** Create new query with two query parameters and specific command. */
    private EntityQuery createLogicalQuery(
            int cmd, @NonNull EntityQuery q1, @NonNull EntityQuery q2) {
        EntityQuery result = new EntityQuery(cmd);
        result.putParam(q1);
        result.putParam(q2);
        return result;
    }

    /**
     * If this query is default then newQuery will be returned. If this query is not default then
     * this query will be conjuncted with newQuery.
     */
    @NonNull
    private EntityQuery composeIfNotDefault(@NonNull EntityQuery newQuery) {
        EntityQuery result = newQuery;
        if (this.getCmd() != CMD_DEFAULT) {
            result = this.and(result);
        }
        return result;
    }

    /** Put parameter for query. Wrap direct interaction with parameters collection. */
    private void putParam(Object param) {
        mParameters.add(param);
    }

    /** Get query command. */
    @QueryCommand
    private int getCmd() {
        return mCmd;
    }

    /**
     * Transform entity command and parameters to {@link Predicate} object with can be applied for
     * entities filtering.
     */
    private Predicate<Entity> getQuery() {
        Iterator it = mParameters.iterator();
        Predicate<Entity> query;
        switch (getCmd()) {
            case CMD_DEFAULT:
                query = e -> true;
                break;

            case CMD_EQ_ID:
                ParcelUuid uuid = (ParcelUuid) it.next();
                query = e -> uuid.equals(e.getId());
                break;

            case CMD_EQ_IDS:
                List<ParcelUuid> uuids = (List<ParcelUuid>) it.next();
                query = e -> uuids.contains(e.getId());
                break;

            case CMD_HAS_TYPE:
                EntityType type = (EntityType) it.next();
                query = e -> type == e.getType();
                break;

            case CMD_AVAILABLE:
                query = Entity::isAvailable;
                break;

            case CMD_UNAVAILABLE:
                query = e -> !e.isAvailable();
                break;

            case CMD_HAS_FLAG:
                String includeFlag = (String) it.next();
                query = e -> e.hasFlag(includeFlag);
                break;

            case CMD_NOT_HAVE_FLAG:
                String excludeFlag = (String) it.next();
                query = e -> !e.hasFlag(excludeFlag);
                break;

            case CMD_MATCH_EXTRA_DATA:
                String matchKey = (String) it.next();
                String matchData = (String) it.next();
                query = e -> matchData.equals(e.getExtraData(matchKey));
                break;

            case CMD_NOT_MATCH_EXTRA_DATA:
                String notMatchKey = (String) it.next();
                String notMatchData = (String) it.next();
                query = e -> !notMatchData.equals(e.getExtraData(notMatchKey));
                break;

            case CMD_HAS_EXTRA_DATA:
                String hasKey = (String) it.next();
                query = e -> e.hasExtraData(hasKey);
                break;

            case CMD_NOT_HAVE_EXTRA_DATA:
                String notHaveKey = (String) it.next();
                query = e -> !e.hasExtraData(notHaveKey);
                break;

            case CMD_EQ_NAME:
                String entityName = (String) it.next();
                query = e -> TextUtils.equals(entityName, e.getName());
                break;

            case CMD_AND:
                EntityQuery qAnd1 = (EntityQuery) it.next();
                EntityQuery qAnd2 = (EntityQuery) it.next();
                query = e -> qAnd1.getQuery().test(e) && qAnd2.getQuery().test(e);
                break;

            case CMD_OR:
                EntityQuery qOr1 = (EntityQuery) it.next();
                EntityQuery qOr2 = (EntityQuery) it.next();
                query = e -> qOr1.getQuery().test(e) || qOr2.getQuery().test(e);

                break;

            case CMD_XOR:
                EntityQuery qXor1 = (EntityQuery) it.next();
                EntityQuery qXor2 = (EntityQuery) it.next();
                query =
                        entity -> {
                            boolean q1Result = qXor1.getQuery().test(entity);
                            boolean q2Result = qXor2.getQuery().test(entity);
                            return q1Result && !q2Result || !q1Result && q2Result;
                        };
                break;

            case CMD_EXCLUDE:
                EntityQuery qBase = (EntityQuery) it.next();
                EntityQuery queryToExclude = (EntityQuery) it.next();
                query =
                        entity ->
                                qBase.getQuery().test(entity)
                                        && !queryToExclude.getQuery().test(entity);
                break;
            default:
                throw new IllegalStateException(
                        "Command cannot be converted to query. CMD: " + getCmd());
        }
        return query;
    }

    /** Is used by {@link android.os.Binder} object to deserialize Entity from Parcel. */
    public static final Creator<EntityQuery> CREATOR =
            new Creator<EntityQuery>() {
                @Override
                public EntityQuery createFromParcel(Parcel in) {
                    return new EntityQuery(in);
                }

                @Override
                public EntityQuery[] newArray(int size) {
                    size = Math.max(0, size);
                    return new EntityQuery[size];
                }
            };

    /** @see Parcelable#describeContents(). */
    @Override
    public int describeContents() {
        return 0;
    }

    private void readFromParcel(Parcel parcel, int cmd) {
        switch (cmd) {
            case CMD_DEFAULT:
            case CMD_AVAILABLE:
            case CMD_UNAVAILABLE:
                break;

            case CMD_EQ_ID:
                putParam(parcel.readParcelable(Thread.currentThread().getContextClassLoader()));
                break;

            case CMD_EQ_IDS:
                ArrayList<ParcelUuid> result = new ArrayList<>();
                parcel.readList(result, Thread.currentThread().getContextClassLoader());
                putParam(result);
                break;

            case CMD_HAS_TYPE:
                putParam(EntityType.values()[parcel.readInt()]);
                break;

            case CMD_HAS_FLAG:
            case CMD_NOT_HAVE_FLAG:
            case CMD_HAS_EXTRA_DATA:
            case CMD_NOT_HAVE_EXTRA_DATA:
            case CMD_EQ_NAME:
                putParam(parcel.readString());
                break;

            case CMD_MATCH_EXTRA_DATA:
            case CMD_NOT_MATCH_EXTRA_DATA:
                putParam(parcel.readString());
                putParam(parcel.readString());
                break;

            case CMD_AND:
            case CMD_OR:
            case CMD_XOR:
            case CMD_EXCLUDE:
                putParam(parcel.readParcelable(Thread.currentThread().getContextClassLoader()));
                putParam(parcel.readParcelable(Thread.currentThread().getContextClassLoader()));
                break;

            default:
                throw new IllegalStateException(UNKNOWN_CMD_MESSAGE + getCmd());
        }
    }

    /**
     * Serialize entity query to Parcel object.
     *
     * @see Parcelable#writeToParcel(Parcel, int).
     */
    @Override
    public void writeToParcel(Parcel parcel, int i) {
        Iterator<Object> parameters = mParameters.iterator();
        int cmd = getCmd();

        parcel.writeInt(cmd);
        switch (cmd) {
            case CMD_DEFAULT:
            case CMD_AVAILABLE:
            case CMD_UNAVAILABLE:
                break;

            case CMD_EQ_ID:
                parcel.writeParcelable((ParcelUuid) parameters.next(), i);
                break;

            case CMD_EQ_IDS:
                parcel.writeList((List) parameters.next());
                break;

            case CMD_HAS_TYPE:
                parcel.writeInt(((EntityType) parameters.next()).ordinal());
                break;

            case CMD_HAS_FLAG:
            case CMD_NOT_HAVE_FLAG:
            case CMD_HAS_EXTRA_DATA:
            case CMD_NOT_HAVE_EXTRA_DATA:
            case CMD_EQ_NAME:
                parcel.writeString((String) parameters.next());
                break;

            case CMD_MATCH_EXTRA_DATA:
            case CMD_NOT_MATCH_EXTRA_DATA:
                parcel.writeString((String) parameters.next());
                parcel.writeString((String) parameters.next());
                break;

            case CMD_AND:
            case CMD_OR:
            case CMD_XOR:
            case CMD_EXCLUDE:
                parcel.writeParcelable((EntityQuery) parameters.next(), i);
                parcel.writeParcelable((EntityQuery) parameters.next(), i);
                break;

            default:
                throw new IllegalStateException(UNKNOWN_CMD_MESSAGE + cmd);
        }
    }

    /** @return short string representation of EntityQuery. Overridden for logdog. */
    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("{c:");
        switch (getCmd()) {
            case CMD_DEFAULT:
                result.append("DEF");
                break;

            case CMD_AVAILABLE:
                result.append("AV");
                break;

            case CMD_UNAVAILABLE:
                result.append("UAV");
                break;

            case CMD_EQ_ID:
                result.append("ED");
                break;

            case CMD_EQ_IDS:
                result.append("EDS");
                break;

            case CMD_HAS_TYPE:
                result.append("HT");
                break;

            case CMD_HAS_FLAG:
                result.append("HF");
                break;

            case CMD_NOT_HAVE_FLAG:
                result.append("NHF");
                break;

            case CMD_MATCH_EXTRA_DATA:
                result.append("MED");
                break;

            case CMD_NOT_MATCH_EXTRA_DATA:
                result.append("NMED");
                break;

            case CMD_HAS_EXTRA_DATA:
                result.append("HED");
                break;

            case CMD_NOT_HAVE_EXTRA_DATA:
                result.append("HHED");
                break;
            case CMD_EQ_NAME:
                result.append("EN");
                break;

            case CMD_AND:
                result.append("AND");
                break;

            case CMD_OR:
                result.append("OR");
                break;

            case CMD_XOR:
                result.append("XOR");
                break;

            case CMD_EXCLUDE:
                result.append("EXCL");
                break;

            default:
                throw new RuntimeException(UNKNOWN_CMD_MESSAGE + getCmd());
        }
        result.append(", p:").append(getParameters()).append("}");
        return result.toString();
    }

    /** Transform parameter to one string. */
    @NonNull
    private String getParameters() {
        return "["
                + mParameters.stream()
                        .map(
                                o -> {
                                    String str = "" + o;
                                    if (o instanceof ParcelUuid) {
                                        str = Utils.shortenUuid((ParcelUuid) o);
                                    }
                                    return str;
                                })
                        .collect(Collectors.joining(","))
                + "]";
    }

    private static void checkEmptyString(String param, String paramName) {
        if (param == null || param.isEmpty()) {
            throw new IllegalArgumentException(
                    "Parameter: " + paramName + " should not be null or empty.");
        }
    }
}
