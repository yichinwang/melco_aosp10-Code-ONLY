/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import android.content.SharedPreferences;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Context of ConnectionManager<br>
 * Context is used to establish simple access from one component to another with low coupling
 */
public interface ICmsContext {

    /** Retrieves and returns system property by key */
    @Nullable
    String getSystemProperty(@NonNull String key);

    /** Sets system property by key */
    void setSystemProperty(@NonNull String key, @Nullable String val);

    /**
     * Returns local service which is defined only in ConnectionManager
     *
     * @throws RuntimeException in case if required service is not defined in ConnectionManager
     */
    @NonNull
    <T> T getLocalService(@Nullable Class<T> srvClass);

    /** Returns Melco service */
    @NonNull
    <T> T getMelcoService(@Nullable Class<T> srvClass);

    /** Returns system service which is defined in AOSP's Context */
    @Nullable
    <T> T getAndroidService(@Nullable Class<T> srvClass);

    /** Returns ConnectionManager's runtime properties */
    @NonNull
    ICmsProperties getProperties();

    @NonNull
    List<String> getWirelessConfig(@NonNull String key);

    /** Returns state of processing requests by ConnectionManager */
    boolean isRejectStateMachineRequest();

    /** Sets processing state for requests by ConnectionManager */
    void setRejectStateMachineRequestState(boolean rejectState);

    /** Returns ConnectionManager's shared preferences */
    @NonNull
    SharedPreferences getSharedPreferences();

    /**
     * Creates new or returns existed ExecutorService with one thread by name.
     *
     * @param name - Name provided for specific ExecutorService.
     */
    @NonNull
    ExecutorService getSingleThreadExecutorByName(@NonNull String name);

    /**
     *
     *
     * <pre>
     * W/A for CACAQ-13670.
     * Hotfix for CarPlay certification.
     *
     * Root cause of issue is CACDF-75846.
     * </pre>
     */
    @NonNull
    CountryCodeTableProvider getOriginalCountryCodeTable();

    /** Properties are used to manage behaviour of object */
    interface ICmsProperties {

        /** Returns runtime property by key */
        @Nullable
        String getProperty(@NonNull String key);

        /** Sets runtime property by key */
        void setProperty(@NonNull String key, @Nullable String value);
    }

    @NonNull
    Handler getContextHandler();

    boolean checkFileExists(@NonNull String path);
}
