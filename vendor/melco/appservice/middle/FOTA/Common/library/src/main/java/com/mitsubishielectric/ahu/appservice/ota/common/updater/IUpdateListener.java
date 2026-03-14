/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater;

public interface IUpdateListener {
    void onUpdateProgress(EEcuType type, int percent, int phase);
    void onUpdateProgress(EEcuType type, int percent);
    void onUpdateCompletion(EEcuType type, int phase);
    void onUpdateError(EEcuType type, String message, int code);
    default void onRollbackProgress(EEcuType type, int percent) {}
    default void onRollbackCompletion(EEcuType type, int phase) {}
    default void onRollbackError(EEcuType type, String message, int code) {}
}
