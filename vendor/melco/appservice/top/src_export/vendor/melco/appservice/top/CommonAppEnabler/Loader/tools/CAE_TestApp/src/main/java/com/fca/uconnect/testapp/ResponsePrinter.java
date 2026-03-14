/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import android.os.Handler;

import java.io.File;
import java.io.PrintWriter;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.time.LocalTime;

import com.fca.uconnect.testapp.rpc.RpcParser;

// This class is responsible for printing test app's responses
// to logcat in the rpc format and show them as Toasts at the same time
public class ResponsePrinter {
    public static final String TAG = "CAE_TestApp";
    public static final int RPC_DEF_ID = 0;
    public static final int RPC_GUI_ID = 1;

    private static final String mFolderNameBuffer = "logs";
    private static final String mFileNameBufferRpc = "buffer_rpc.txt";
    private static final String mFileNameBufferUi = "buffer_ui.txt";

    public static void print(Context context, int id, String text, int logLevel) {
        print(context, id, text, logLevel, true);
    }

    public static void print(Context context, int id, String text,
            int logLevel, boolean printToUI) {
        String rpcRes = RpcParser.composeRpcResponse(id, text);
        String uiRes = composeToastMsg(text, logLevel);

        printToLogCat(uiRes, logLevel);
        printToPersistStorage(context, rpcRes, uiRes);
        if (printToUI) {
            printToUI(context, uiRes);
        }
    }

    public static void printToLogCat(String text, int logLevel) {
        // print to logcat in rpc format
        switch (logLevel) {
            case Log.VERBOSE:
                Log.v(TAG, text);
                break;
            case Log.DEBUG:
                Log.d(TAG, text);
                break;
            case Log.INFO:
                Log.i(TAG, text);
                break;
            case Log.WARN:
                Log.w(TAG, text);
                break;
            case Log.ERROR:
                Log.e(TAG, text);
                break;
        }
    }

    public static void printToPersistStorage(Context context, String textRpc, String textUi) {
        // store message to persistent storage
        File logBufferDir = context.getDir(mFolderNameBuffer, Context.MODE_PRIVATE);

        File logBufferFileRpc = new File(logBufferDir.getPath() + "/" + mFileNameBufferRpc);
        File logBufferFileUi = new File(logBufferDir.getPath() + "/" + mFileNameBufferUi);

        try {
            // save data in rpc format
            try (PrintWriter writer = new PrintWriter(
                    new FileOutputStream(logBufferFileRpc, true))) {
                writer.println(textRpc);
            }

            // save data in UI format
            try (PrintWriter writer = new PrintWriter(
                    new FileOutputStream(logBufferFileUi, true))) {
                writer.println(textUi);
            }
        } catch (FileNotFoundException e) {

        }
    }

    public static void printToUI(Context context, String text) {
        // Note that we cannot queue them in order to be able to cancel part of them
        // during destroying process of the test application since Toast.addCallback() is only
        // available in API 30. Currently we cannot be notified about status of Toast in any way.
        Handler h = new Handler(context.getMainLooper());
        h.post(() -> Toast.makeText(context, text, Toast.LENGTH_LONG).show());
    }

    private static String composeToastMsg(String text, int logLevel) {
        StringBuilder strBuilder = new StringBuilder();

        strBuilder.append(LocalTime.now());
        strBuilder.append(" : ");
        switch (logLevel) {
            case Log.VERBOSE:
                strBuilder.append("V: ");
                break;
            case Log.DEBUG:
                strBuilder.append("D: ");
                break;
            case Log.INFO:
                strBuilder.append("I: ");
                break;
            case Log.WARN:
                strBuilder.append("W: ");
                break;
            case Log.ERROR:
                strBuilder.append("E: ");
                break;
        }

        return strBuilder.append(text).toString();
    }
}
