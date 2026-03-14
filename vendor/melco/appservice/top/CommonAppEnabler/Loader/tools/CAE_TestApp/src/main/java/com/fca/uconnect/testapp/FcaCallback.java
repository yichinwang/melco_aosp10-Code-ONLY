/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp;

import android.content.Context;
import android.util.Log;


public class FcaCallback {

    private Context mContext = null;
    private int mLogId = 0;

    public void setContext(Context ctx) {
        mContext = ctx;
    }

    public void setLogId(int id) {
        mLogId = id;
    }

    protected void printCallbackResult(String res) {
        ResponsePrinter.print(mContext, mLogId, res, Log.INFO);
    }
}