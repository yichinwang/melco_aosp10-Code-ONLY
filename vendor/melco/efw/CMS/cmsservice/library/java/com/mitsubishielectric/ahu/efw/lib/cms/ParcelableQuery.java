/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Created by VM61991 on 2018/09/25. */
public abstract class ParcelableQuery<T extends ParcelableQuery, E> implements Parcelable {

    private static final int TYPE_MASK = 0xffff0000;
    private static final int ID_MASK = 0xffff;

    private static final int OP_INVALID = 0;

    private static final int NONPARAM_TYPE = 0x10000;
    private static final int HAS_QUERY_TYPE = 0x20000;
    private static final int HAS_STRING_TYPE = 0x30000;
    private static final int HAS_INT_TYPE = 0x40000;
    private static final int HAS_INT_ARRAY_TYPE = 0x50000;
    private static final int HAS_TWO_STRING_TYPE = 0x60000;

    private final List<OpsHolder<E>> mOps = new ArrayList<>();
    private final ThreadLocal<Boolean> mGuardFlag =
            new ThreadLocal<Boolean>() {
                @Override
                @NonNull
                protected Boolean initialValue() {
                    return false;
                }
            };

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface BindQuery {
        int id();
    }

    public interface IQueryCallback<E> {
        @NonNull
        Stream<E> query(@NonNull List<E> all, @NonNull Stream<E> current);
    }

    public interface IQueryCallbackMono<E, T1> {
        @NonNull
        Stream<E> query(@NonNull List<E> all, @NonNull Stream<E> current, @NonNull T1 t1);
    }

    public interface IQueryCallbackBi<E, T1, T2> {
        @NonNull
        Stream<E> query(
                @NonNull List<E> all, @NonNull Stream<E> current, @NonNull T1 t1, @NonNull T2 t2);
    }

    public interface IWriteParcelCallback {
        void writeParams(@NonNull Parcel p);
    }

    private class OpsHolder<E> {
        private int mCode;
        private IQueryCallback<E> mCallback;
        private IWriteParcelCallback mWriter;
        private String mParamRepresent = "";

        public OpsHolder(
                int code,
                @NonNull IQueryCallback<E> callback,
                @NonNull IWriteParcelCallback writer) {
            mCode = code;
            mCallback = callback;
            mWriter = writer;
        }

        int getCode() {
            return mCode;
        }

        @NonNull
        IQueryCallback<E> getQueryCallback() {
            return mCallback;
        }

        @NonNull
        IWriteParcelCallback getWriteParcelCallback() {
            return mWriter;
        }

        @NonNull
        public OpsHolder<E> addParamRepresent(@NonNull String param) {
            mParamRepresent = param;
            return this;
        }

        @Override
        @NonNull
        public String toString() {
            return ""
                    + "op:"
                    + (getCode() & ID_MASK)
                    + (mParamRepresent.isEmpty() ? "" : (",p:" + mParamRepresent + ""));
        }
    }

    @NonNull
    protected T apply(int id, @NonNull IQueryCallback<E> op) {
        synchronized (mOps) {
            mOps.add(new OpsHolder<E>(NONPARAM_TYPE | (id & ID_MASK), op, (p) -> {}));
        }
        return (T) this;
    }

    @NonNull
    protected T applyQuery(int id, @NonNull T query, @NonNull IQueryCallbackMono<E, T> op) {
        synchronized (mOps) {
            mOps.add(
                    new OpsHolder<E>(
                                    HAS_QUERY_TYPE | (id & ID_MASK),
                                    (all, current) -> op.query(all, current, query),
                                    (p) -> {
                                        query.writeToParcel(p, 0);
                                    })
                            .addParamRepresent(query.toString()));
        }
        return (T) this;
    }

    @NonNull
    protected T applyInt(int id, int value, @NonNull IQueryCallbackMono<E, Integer> op) {
        synchronized (mOps) {
            mOps.add(
                    new OpsHolder<E>(
                                    HAS_INT_TYPE | (id & ID_MASK),
                                    (all, current) -> op.query(all, current, value),
                                    (p) -> {
                                        p.writeInt(value);
                                    })
                            .addParamRepresent(Integer.toString(value)));
        }
        return (T) this;
    }

    @NonNull
    protected T applyIntArray(
            int id, @NonNull int[] value, @NonNull IQueryCallbackMono<E, int[]> op) {
        mOps.add(
                new OpsHolder<E>(
                                HAS_INT_ARRAY_TYPE | (id & ID_MASK),
                                (all, current) -> op.query(all, current, value),
                                (p) -> {
                                    p.writeInt(value.length);
                                    p.writeIntArray(value);
                                })
                        .addParamRepresent(Arrays.toString(value)));
        return (T) this;
    }

    @NonNull
    protected T applyString(
            int id, @NonNull String value, @NonNull IQueryCallbackMono<E, String> op) {
        synchronized (mOps) {
            mOps.add(
                    new OpsHolder<E>(
                                    HAS_STRING_TYPE | (id & ID_MASK),
                                    (all, current) -> op.query(all, current, value),
                                    (p) -> {
                                        p.writeString(value);
                                    })
                            .addParamRepresent(nonNull(value)));
        }
        return (T) this;
    }

    @NonNull
    protected T applyTwoString(
            int id,
            @NonNull String value1,
            @NonNull String value2,
            @NonNull IQueryCallbackBi<E, String, String> op) {
        synchronized (mOps) {
            mOps.add(
                    new OpsHolder<E>(
                                    HAS_TWO_STRING_TYPE | (id & ID_MASK),
                                    (all, current) -> op.query(all, current, value1, value2),
                                    (p) -> {
                                        p.writeString(value1);
                                        p.writeString(value2);
                                    })
                            .addParamRepresent(nonNull(value1) + "," + nonNull(value2)));
        }
        return (T) this;
    }

    @NonNull
    private static String nonNull(@Nullable String s) {
        return s == null ? "" : s;
    }

    public ParcelableQuery() {}

    @NonNull
    public Stream<E> evalToStream(@NonNull List<E> all) throws IllegalArgumentException {
        if (mGuardFlag.get()) {
            throw new IllegalArgumentException();
        }
        try {
            mGuardFlag.set(true);
            Stream<E> current = all.stream();
            synchronized (mOps) {
                for (OpsHolder<E> o : mOps) {
                    current = o.getQueryCallback().query(all, current);
                }
            }
            return current;
        } finally {
            mGuardFlag.set(false);
        }
    }

    @NonNull
    public List<E> eval(@NonNull List<E> all) throws IllegalArgumentException {
        return evalToStream(all).collect(Collectors.toList());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        synchronized (mOps) {
            dest.writeInt(mOps.size());
            for (OpsHolder<E> op : mOps) {
                dest.writeInt(op.getCode());
                op.getWriteParcelCallback().writeParams(dest);
            }
        }
    }

    @Override
    @NonNull
    public String toString() {
        String result;
        synchronized (mOps) {
            result = mOps.toString();
        }
        return result;
    }

    /**
     * QueryInvoker is for calling methods of T by Ops ID.
     *
     * @param <T> callee class. This class must includes BindQuery annotated methods. QueryInvoker
     *     collects target methods by BindQuery annotation.
     */
    // This class can not be used from public API.
    // Generic exceptions in scope of static private class is applicable.
    @SuppressWarnings("squid:S00112")
    private static class QueryInvoker<T extends ParcelableQuery> {
        private interface ConsumerE<T, E extends Exception> {
            void consume(@NonNull T t) throws E;
        }

        private interface BiConsumerE<T, T2, E extends Exception> {
            void consume(@NonNull T t, @NonNull T2 t2) throws E;
        }

        private interface TriConsumerE<T1, T2, T3, E extends Exception> {
            void consume(@NonNull T1 t1, @NonNull T2 t2, @NonNull T3 t3) throws E;
        }

        private HashMap<Integer, ConsumerE<T, Exception>> mNonParamMethods =
                new HashMap<Integer, ConsumerE<T, Exception>>();
        private HashMap<Integer, BiConsumerE<T, T, Exception>> mSubQueryMethods =
                new HashMap<Integer, BiConsumerE<T, T, Exception>>();
        private HashMap<Integer, BiConsumerE<T, String, Exception>> mHaveStringMethods =
                new HashMap<Integer, BiConsumerE<T, String, Exception>>();
        private HashMap<Integer, TriConsumerE<T, String, String, Exception>> mTwoStringMethods =
                new HashMap<Integer, TriConsumerE<T, String, String, Exception>>();
        private HashMap<Integer, BiConsumerE<T, Integer, Exception>> mHaveIntMethods =
                new HashMap<Integer, BiConsumerE<T, Integer, Exception>>();
        private HashMap<Integer, BiConsumerE<T, int[], Exception>> mHaveIntArrayMethods =
                new HashMap<Integer, BiConsumerE<T, int[], Exception>>();

        private QueryInvoker() {}

        @NonNull
        public static <T extends ParcelableQuery> QueryInvoker<T> create(@NonNull Class<T> cls) {
            QueryInvoker<T> ret = new QueryInvoker<>();
            ret.collectAnnotatedMethods(cls);
            return ret;
        }

        // collect bindquery annotated methods. and map opid to method.
        private void collectAnnotatedMethods(@NonNull Class<T> cls) {
            for (Method m :
                    Arrays.stream(cls.getMethods())
                            .filter(i -> i.isAnnotationPresent(BindQuery.class))
                            .collect(Collectors.toList())) {
                Class<?>[] t = m.getParameterTypes();
                BindQuery q = m.getAnnotation(BindQuery.class);
                if (t.length == 0) {
                    mNonParamMethods.put(NONPARAM_TYPE | (q.id() & ID_MASK), m::invoke);
                } else if (t.length == 1) {
                    if (t[0].equals(Integer.class) || t[0].equals(Integer.TYPE)) {
                        mHaveIntMethods.put(HAS_INT_TYPE | (q.id() & ID_MASK), m::invoke);
                    } else if (t[0].equals(String.class)) {
                        mHaveStringMethods.put(HAS_STRING_TYPE | (q.id() & ID_MASK), m::invoke);
                    } else if (t[0].equals(int[].class)) {
                        mHaveIntArrayMethods.put(
                                HAS_INT_ARRAY_TYPE | (q.id() & ID_MASK), m::invoke);
                    } else {
                        if (t[0].equals(cls)) {
                            mSubQueryMethods.put(HAS_QUERY_TYPE | (q.id() & ID_MASK), m::invoke);
                        }
                    }
                } else if (t.length == 2) {
                    if (t[0].equals(String.class) && t[1].equals(String.class)) {
                        mTwoStringMethods.put(HAS_TWO_STRING_TYPE | (q.id() & ID_MASK), m::invoke);
                    }
                } else {
                    throw new IllegalArgumentException();
                }
            }
        }

        public void invokeNonParamQuery(@NonNull T instance, int op) throws Exception {
            mNonParamMethods.get(op).consume(instance);
        }

        public void invokeIntArrayQuery(@NonNull T instance, int op, int[] value) throws Exception {
            mHaveIntArrayMethods.get(op).consume(instance, value);
        }

        public void invokeIntQuery(@NonNull T instance, int op, int value) throws Exception {
            mHaveIntMethods.get(op).consume(instance, value);
        }

        public void invokeSubQuery(@NonNull T instance, int op, @NonNull T sub_query)
                throws Exception {
            mSubQueryMethods.get(op).consume(instance, sub_query);
        }

        public void invokeTwoStringQuery(
                @NonNull T instance, int op, @NonNull String value1, @NonNull String value2)
                throws Exception {
            mTwoStringMethods.get(op).consume(instance, value1, value2);
        }

        public void invokeStringQuery(@NonNull T instance, int op, @NonNull String value)
                throws Exception {
            mHaveStringMethods.get(op).consume(instance, value);
        }
    }

    protected static class ParcelableQueryCreator<T extends ParcelableQuery> implements Creator<T> {
        private static final LogCMS mLog = new LogCMS(ParcelableQueryCreator.class.getSimpleName());

        private Class<T[]> mArrayClass;
        private Class<T> mClass;
        private QueryInvoker<T> mInvoker;

        public ParcelableQueryCreator(@NonNull Class<T> cls, @NonNull Class<T[]> array_cls) {
            mClass = cls;
            mArrayClass = array_cls;
            mInvoker = QueryInvoker.create(cls);
        }

        @Override
        @Nullable
        public T createFromParcel(@NonNull Parcel source) {
            try {
                T ret = mClass.newInstance();
                // reproduce method invocation.
                for (int remain = source.readInt(); remain > 0; --remain) {
                    int op = source.readInt();
                    // call methods by op id.
                    switch (op & TYPE_MASK) {
                        case NONPARAM_TYPE:
                            mInvoker.invokeNonParamQuery(ret, op);
                            break;
                        case HAS_INT_ARRAY_TYPE:
                            {
                                int[] tmp = new int[source.readInt()];
                                source.readIntArray(tmp);
                                mInvoker.invokeIntArrayQuery(ret, op, tmp);
                                break;
                            }
                        case HAS_INT_TYPE:
                            mInvoker.invokeIntQuery(ret, op, source.readInt());
                            break;
                        case HAS_QUERY_TYPE:
                            T s = createFromParcel(source);
                            if (s != null) {
                                mInvoker.invokeSubQuery(ret, op, s);
                            } else {
                                mLog.e("createFromParcel() null in subQuery");
                            }
                            break;
                        case HAS_STRING_TYPE:
                            mInvoker.invokeStringQuery(ret, op, source.readString());
                            break;
                        case HAS_TWO_STRING_TYPE:
                            {
                                String s1 = source.readString();
                                String s2 = source.readString();
                                mInvoker.invokeTwoStringQuery(ret, op, s1, s2);
                                break;
                            }
                        default:
                            mLog.uml1("Unknown operation id:" + (op & TYPE_MASK));
                    }
                }
                return ret;
            } catch (Exception e) {
                mLog.e("createFromParcel() exception", e);
                return null;
            }
        }

        @Override
        @Nullable
        public T[] newArray(int size) {
            T[] result;
            try {
                result = (T[]) Array.newInstance(mClass, size);
            } catch (Exception e) {
                mLog.e("newArray() exception", e);
                result = null;
            }
            return result;
        }
    }

    @NonNull
    protected static <T extends ParcelableQuery> Creator<T> generateCreator(
            @NonNull Class<T> cls, @NonNull Class<T[]> arcls) {
        return new ParcelableQueryCreator<T>(cls, arcls);
    }
}
