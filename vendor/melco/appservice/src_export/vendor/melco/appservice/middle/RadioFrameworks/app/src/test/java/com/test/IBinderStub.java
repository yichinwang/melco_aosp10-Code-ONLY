package com.test;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ResultReceiver;
import android.os.ShellCallback;

import java.io.FileDescriptor;

public class IBinderStub implements IBinder {
    public final static int NON_EXCEPTION = 0;
    public final static int UNSUPPORTED_OPERATION_EXCEPTION = 1;
    public final static int RUNTIME_EXCEPTION = 2;
    public final static int REMOTE_EXCEPTION = 3;
    public final static int OUT_OF_MEMORY_ERROR = 4;
    public final static int ILLEGAL_ARGUMENT_EXCEPTION = 5;
    public final static int PROPERTIES_REMOTE_EXCEPTION = 6;
    public final static int CLASS_CAST_EXCEPTION = 7;

    private int mException = NON_EXCEPTION;

    public void setException(int exception){
        mException = exception;
    }


    @Override
    public @Nullable
    String getInterfaceDescriptor() {
        return "";
    }

    @Override
    public boolean pingBinder(){
        return false;
    }

    @Override
    public boolean isBinderAlive(){
        return false;
    }

    @Override
    public @Nullable IInterface queryLocalInterface(@NonNull String descriptor){
        switch (mException){
            case CLASS_CAST_EXCEPTION:
                throw new ClassCastException("failed to queryLocalInterface");

        }
        return null;
    }

    @Override
    public void dump(@NonNull FileDescriptor fd, @Nullable String[] args) {
    }

    @Override
    public void dumpAsync(@NonNull FileDescriptor fd, @Nullable String[] args) {
    }


    public void shellCommand(FileDescriptor fileDescriptor, FileDescriptor fileDescriptor1, FileDescriptor fileDescriptor2, String[] strings, ShellCallback shellCallback, ResultReceiver resultReceiver) throws RemoteException {

    }

    @Override
    public boolean transact(int code, @NonNull Parcel data, @Nullable Parcel reply, int flags) {
        return false;
    }

    @Override
    public void linkToDeath(@NonNull DeathRecipient recipient, int flags) {
    }

    @Override
    public boolean unlinkToDeath(@NonNull DeathRecipient recipient, int flags){
        return false;
    }
}

