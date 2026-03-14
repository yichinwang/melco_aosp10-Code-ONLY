package com.siriusxm.emma.platform.dbfault;

public interface ISXeDbFaultHandler {

    //void setListener(long nativePtr);
    enum DbRestoreStatus {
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
    Status getSXeDbStatus(byte[] service, DbRestoreStatus dbRestoreStatus);
    Status restoreSXeDb(byte[] service, DbRestoreStatus dbRestoreStatus);
    // endregion
}
