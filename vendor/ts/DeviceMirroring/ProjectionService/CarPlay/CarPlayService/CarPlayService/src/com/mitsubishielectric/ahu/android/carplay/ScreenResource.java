package com.mitsubishielectric.ahu.android.carplay;

public final class ScreenResource extends CarPlayResourceManager.Resource {

    public ScreenResource() {
        mNative = CarPlayNative.getInstance();
    }

    @Override
    public int  acquire(CarPlayResourceManager.ResourceChange resourceChange) throws java.lang.Exception {
        if (mNative != null)
            return mNative.acquireResource(CarPlayResourceManager.SCREEN, resourceChange);
        else
            throw new Exception("mNative is null");
    }

    @Override
    public  int available() throws java.lang.Exception {
        if (mNative != null)
            return mNative.availableResource(CarPlayResourceManager.SCREEN);
        else
            throw new Exception("mNative is null");
    }

    public int release(int transfer) throws java.lang.Exception {
        return 0;
    }

    public static final class Change extends CarPlayResourceManager.ResourceChange {
        public Change() {
            super();
        }

        public Change(int transferType, int transferPriority, int takeConstraint, int borrowOrUnborrowConstraint, String borrowID) {
            super(transferType , transferPriority , takeConstraint , borrowOrUnborrowConstraint, borrowID);
        }
    }

}
