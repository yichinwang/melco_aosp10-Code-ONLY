package com.mitsubishielectric.ahu.efw.cms.logdog;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

public interface LogdogCMS {

    /** @deprecated please use #m */
    @Deprecated
    @NonNull
    LogdogCMS putMethodCall(int methodNum);

    /** @deprecated please use #m */
    @Deprecated
    @NonNull
    LogdogCMS putMethodCall(int methodNum, @Nullable String value);

    /** @deprecated please use #m */
    @Deprecated
    @NonNull
    <E extends Enum<E>> LogdogCMS putMethodCall(E method, @NonNull Object... params);

    /** Logs method entry */
    @NonNull
    default <E extends Enum<E>> LogdogCMS m(@NonNull E method, @Nullable Object... params) {
        return putMethodCall(method, params != null ? params : new Object[] {"null"});
    }

    @NonNull
    LogdogCMS i(int methodNum, @Nullable Object obj);

    @NonNull
    default <E extends Enum<E>> LogdogCMS i(@NonNull E method, @Nullable Object obj) {
        return i(method.ordinal(), obj);
    }

    @NonNull
    LogdogCMS w(int methodNum, @Nullable Object obj);

    @NonNull
    default <E extends Enum<E>> LogdogCMS w(@NonNull E method, @Nullable Object obj) {
        return w(method.ordinal(), obj);
    }

    @NonNull
    LogdogCMS e(int methodNum, @Nullable String message);

    @NonNull
    default <E extends Enum<E>> LogdogCMS e(@NonNull E method, @Nullable String message) {
        return e(method.ordinal(), message);
    }

    @NonNull
    LogdogCMS e(int methodNum, @Nullable String message, @Nullable Throwable ex);

    void initialize();

    void terminate();
}
