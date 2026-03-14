/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

final class Counter implements ICounter {

    private IFileOperationWrapper mFileOperations;

    Counter(IFileOperationWrapper fileOperationWrapper) {
        mFileOperations = fileOperationWrapper;
    }

    @Override
    public void clear() {
        mFileOperations.writeInt(0);
    }

    @Override
    public int getValue() {
        int res = 0;
        if (mFileOperations.exists()) {
            res = mFileOperations.readInt();
        }
        return res;
    }

    @Override
    public boolean increment() {
        int currentValue = 0;
        if (mFileOperations.exists()) {
            currentValue = mFileOperations.readInt();
        }
        return mFileOperations.writeInt(currentValue + 1);
    }

    @Override
    public boolean set(int value) {
        return mFileOperations.writeInt(value);
    }
}
