package com.siriusxm.emma.platform.dbfault;

public class NullDbRestoreStatus implements IDbRestoreStatus {

    @Override
    public DbRestoreState getSXeDbStatus(byte[] service) {
        return DbRestoreState.FAILURE;
    }

    @Override
    public Status restoreSXeDb(byte[] service) {
        return Status.OPERATION_ERROR;
    }
}
