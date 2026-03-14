package com.siriusxm.emma.platform.dbfault;

public interface IDbRestoreStatus {

    //void setListener(long nativePtr);
    enum DbRestoreState {
        /// Platform completed the Db Restoration
        COMPLETED,
        /// Platform has not started the DbRestoration task for the given service.
        NOT_STARTED,
        /// Platform is in the process of restoring the DB for the given service.
        IN_PROGRESS,
        /// Platform failed to restore the Db
        FAILURE
    }

    enum Status {
        OPERATION_OK,
        OPERATION_ERROR
    }

    // region jni-called methods
    Status restoreSXeDb(byte[] service);
    DbRestoreState getSXeDbStatus(byte[] service);
    // endregion
}
