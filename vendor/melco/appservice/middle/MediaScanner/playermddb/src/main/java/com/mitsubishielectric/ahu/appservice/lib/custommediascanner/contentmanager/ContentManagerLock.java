/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ContentManagerの外部要求に対する排他処理を提供する.
 * 以下のように使用すること
 * LockTokenHolder.lockXxx();
 * try {
 * // some operation
 * } finally {
 * LockTokenHolder.unlockXxx();
 * }
 */
final class ContentManagerLock {
    @NonNull
    private static final Lock S_ALL_STORAGE_LOCK = new ReentrantLock();
    @NonNull
    private static final Map<StorageVolumeInfo.Id, Lock> S_STORAGE_LOCK_MAP = new ConcurrentHashMap<>();

    /**
     * Don't let anyone instantiate this class.
     */
    private ContentManagerLock() {

    }

    /**
     * 全てのStorageVolumeに対するlock取得.
     * このlockは個別lockが取られていない状況で取得でき、
     * lock取得中は個別lockは取得待ちとなる。
     */
    static void lockAllStorage() {
        // このsynchronizedでLock順(A->B)と(B->A)両方存在時のデッドロックも防ぐ
        synchronized (S_STORAGE_LOCK_MAP) {
            // 全体のLockを取るために、全Lockを一旦取る(S_STORAGE_LOCK_MAPで排他しているため、ループ中に増減はない
            for (Lock lock : S_STORAGE_LOCK_MAP.values()) {
                lock.lock();
            }

            S_ALL_STORAGE_LOCK.lock();

            for (Lock lock : S_STORAGE_LOCK_MAP.values()) {
                lock.unlock();
            }
        }
    }

    /**
     * 全てのStorageVolumeに対するlock解除.
     */
    static void unlockAllStorage() {
        S_ALL_STORAGE_LOCK.unlock();
    }

    /**
     * 個別のStorageVolumeに対するlock取得.
     * 全体のlockが取得されている場合は、その終了を待って取得される。
     *
     * @param id 　StorageVolumeID
     */
    static void lockStorage(@NonNull final StorageVolumeInfo.Id id) {
        // このsynchronizedでLock順(A->B)と(B->A)両方存在時のデッドロックも防ぐ
        synchronized (S_STORAGE_LOCK_MAP) {
            // 全体Lock時は個別Lock取得できない
            S_ALL_STORAGE_LOCK.lock();

            if (!S_STORAGE_LOCK_MAP.containsKey(id)) {
                S_STORAGE_LOCK_MAP.put(id, new ReentrantLock());
            }
            S_STORAGE_LOCK_MAP.get(id).lock();

            S_ALL_STORAGE_LOCK.unlock();
        }
    }

    /**
     * 個別のStorageVolumeに対するlock解除.
     *
     * @param id 　StorageVolumeID
     */
    static void unlockStorage(@NonNull final StorageVolumeInfo.Id id) {
        if (S_STORAGE_LOCK_MAP.containsKey(id)) {
            S_STORAGE_LOCK_MAP.get(id).unlock();
        }
    }
}
