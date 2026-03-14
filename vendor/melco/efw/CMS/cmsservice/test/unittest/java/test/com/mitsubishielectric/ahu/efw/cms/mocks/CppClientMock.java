package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.networkcontroller.ICppClient;

import java.util.ArrayList;
import java.util.List;

public class CppClientMock implements ICppClient {
    private static final int EXEC_RET_OK = 0;
    private static final int EXEC_RET_ERROR = -1;

    private boolean mConnected = true;
    private int mResult = EXEC_RET_OK;
    private final List<String> mCommandsList = new ArrayList<>();

    @Override
    public boolean callConnect() {
        return mConnected;
    }

    @Override
    public void callDisconnect() {
    }

    @Override
    public int callSendCommand(@NonNull String buf) {
        if(mResult == EXEC_RET_OK) {
            mCommandsList.add(buf);
        }
        return mResult;
    }

    public void setResultOk() {
        mResult = EXEC_RET_OK;
    }

    public void setResultError() {
        mResult = EXEC_RET_ERROR;
    }

    public void setConnected(boolean connected) {
        mConnected = connected;
    }

    public  List<String> getCommandsList() {
        return mCommandsList;
    }

    public int getCallCounter() {
        return mCommandsList.size();
    }
}
