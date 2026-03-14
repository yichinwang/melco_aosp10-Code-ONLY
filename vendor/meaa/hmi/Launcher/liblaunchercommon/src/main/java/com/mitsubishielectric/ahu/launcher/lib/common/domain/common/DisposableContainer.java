/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.common;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

/**
 * A disposable container that can hold onto multiple CompletableFutures and
 * offers O(1) add and removal complexity.
 */

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 23.04.20
 */
public class DisposableContainer {
    private static final String LOG_TAG = DisposableContainer.class.getSimpleName();

    private Set<CompletableFuture<?>> mContent;

    private volatile boolean mIsDisposed;

    public DisposableContainer() {
        mContent = new HashSet<>();
    }

    public DisposableContainer(DisposableContainer container) {
        mContent = new HashSet<>(container.mContent);
    }

    /**
     * Disposes (cancels without thread interruption) all the ongoing CompletableFuture instances
     * which are stored in the container
     */
    public void dispose() {
        if (mIsDisposed) {
            return;
        }
        Set<CompletableFuture<?>> set;
        synchronized (this) {
            if (mIsDisposed) {
                return;
            }
            mIsDisposed = true;
            set = mContent;
            mContent = null;
            GLog.d(LOG_TAG, "dispose() set size " + (set == null ? null : set.size()));
        }

        dispose(set);
    }

    /**
     * Dispose the contents of the provided Set
     *
     * @param entrySet the Set to dispose elements of
     */
    private void dispose(Set<CompletableFuture<?>> entrySet) {
        if (entrySet == null) {
            return;
        }

        Iterator<CompletableFuture<?>> iterator = entrySet.iterator();
        while (iterator.hasNext()) {
            CompletableFuture<?> entry = iterator.next();
            if (entry != null) {
                GLog.d(LOG_TAG, "dispose(): cancel " + entry.toString());
                entry.cancel(true);
            }
        }
    }

    /**
     * Adds a CompletableFuture to this container or cancels it if the
     * container has been disposed.
     *
     * @param entry the CompletableFuture to add, not null
     * @return true if successful, false if this container has been disposed
     */
    public boolean add(@NonNull CompletableFuture<?> entry) {
        if (!mIsDisposed) {
            synchronized (this) {
                if (!mIsDisposed) {
                    if (mContent == null) {
                        mContent = new HashSet<>();
                    }
                    mContent.add(Objects.requireNonNull(entry));
                    entry.exceptionally(throwable -> {
                        GLog.d(LOG_TAG, "Exception in CompletableFuture");
                        return null;
                    });
                    entry.whenCompleteAsync(
                            (BiConsumer<Object, Throwable>) (o, throwable) -> remove(entry)
                    );
                    return true;
                }
            }
        }
        entry.cancel(true);
        return false;
    }

    /**
     * Removes and cancels the given CompletableFuture if it is part of this container.
     *
     * @param entry the CompletableFuture to remove and cancel, not null
     * @return true if the operation was successful
     */
    public boolean remove(@NonNull CompletableFuture<?> entry) {
        if (delete(entry)) {
            entry.cancel(true);
            return true;
        }
        return false;
    }

    /**
     * Removes (but does not cancel) the given CompletableFuture if it is part of this container.
     *
     * @param entry the CompletableFuture to remove, not null
     * @return true if the operation was successful
     */
    public boolean delete(@NonNull CompletableFuture<?> entry) {
        if (mIsDisposed) {
            return false;
        }

        synchronized (this) {
            if (mIsDisposed) {
                return false;
            }

            if (mContent == null || !mContent.remove(Objects.requireNonNull(entry))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the number of currently held CompletableFutures.
     *
     * @return the number of currently held CompletableFutures
     */
    public int size() {
        if (mIsDisposed) {
            return 0;
        }
        synchronized (this) {
            if (mIsDisposed) {
                return 0;
            }
            return mContent != null ? mContent.size() : 0;
        }
    }

    /**
     * Returns the status of the container. If it is already disposed it can not be used further.
     * If you need to use the container after its disposal - the container should be re-created
     *
     * @return - dispose status of the container
     */
    public boolean isDisposed() {
        return mIsDisposed;
    }
}
