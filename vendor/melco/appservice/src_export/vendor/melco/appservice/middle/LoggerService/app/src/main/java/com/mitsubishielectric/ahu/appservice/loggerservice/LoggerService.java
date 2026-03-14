/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.loggerservice;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import androidx.annotation.Nullable;
//import android.util.Log;

import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComUtil;

import java.util.ArrayList;
import java.util.List;

public class LoggerService extends Service {
    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // メンバ変数
    private final UserInterface mUserInterface = UserInterface.getInstance();

    @Override
    public void onDestroy() {
        mUserInterface.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        startUserInterface();
    }

    @SuppressWarnings("EmptyMethod")
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }

    private void startUserInterface() {
        Intent intent = new Intent(LoggerService.this, UserInterface.class);
        startService(intent);
    }

    //CyclicLog出力パターン確認
    @SuppressWarnings({"UnusedAssignment", "ConstantConditions", "unused"}) //Test用処理のため
    private void testCyclicLogOutput() {
        int count; //番号

        //初期化
        count = 1;

        //■文字列出力型
        //ログ数=1
        //(行数=1
        //(データサイズ:0))
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("");
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=1
        //(行数=1
        //(データサイズ:1))
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("1");
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=1
        //(行数=1
        //(データサイズ:1行最大数(72)))
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("123456789012345678901234567890123456789012345678901234567890123456789012");
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=1
        //(行数=2
        //(データサイズ:1行最大数(72) + 1))
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("1234567890123456789012345678901234567890123456789012345678901234567890123");
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=1
        //(行数=7
        //(データサイズ:1行最大数(72) * 7) = 504)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "1234");
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=2
        //(行数=8
        //(データサイズ:1行最大数(72) * 7 + 1) = 505)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345");
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=3
        //(行数=15
        //(データサイズ:1行最大数(72) * 14 + 1) = 1009)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "123456789");
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //■DUMP出力型(指定:配列型)
        byte[] test;
        //初期化
        test = null;
        //ログ数=1
        //(行数=1
        //(データサイズ:0))
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[0];
        ComUtil.outputDebugHexDump(test, test.length);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ループカウンタ
        int i;

        //ログ数=1
        //(行数=1
        //(データサイズ:1))
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[1];
        for (i = 0; i < 1; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=1
        //(行数=1
        //(データサイズ:1行最大数(16)))
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[16];
        for (i = 0; i < 16; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=1
        //(行数=2
        //(データサイズ:1行最大数(16) + 1) = 17)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[17];
        for (i = 0; i < 17; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=1
        //(行数=7
        //(データサイズ:1行最大数(16) * 7) = 112)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[112];
        for (i = 0; i < 112; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=2
        //(行数=8
        //(データサイズ:1行最大数(16) * 7 + 1) = 113)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[113];
        for (i = 0; i < 113; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=3
        //(行数=15
        //(データサイズ:1行最大数(16) * 14 + 1) = 225)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[225];
        for (i = 0; i < 225; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //■DUMP出力型(指定:List型)
        List<Byte> dataList = new ArrayList<>();    //テストデータ(List)
        //ログ数=1
        //(行数=1
        //(データサイズ:0))
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebugHexDump(dataList);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=1
        //(行数=1
        //(データサイズ:1))
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 1; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=1
        //(行数=1
        //(データサイズ:1行最大数) = 16)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 16; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=1
        //(行数=2
        //(データサイズ:1行最大数 + 1) = 17)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 17; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=1
        //(行数=7
        //(データサイズ:1行最大数 * 7) = 112)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 112; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=2
        //(行数=8
        //(データサイズ:1行最大数 * 7 + 1) = 113)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 113; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=3
        //(行数=15
        //(データサイズ:1行最大数 * 14 + 1) = 225)
        //Log.d("LoggerService", "--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 225; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        //Log.d("LoggerService", "-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //タイトルサイズ確認試験
        testCyclicLogTitle12345678901234567890123();

        testCyclicLogTitle123456789012345678901234();
    }

    //ログタイトルサイズ確認用関数
    private void testCyclicLogTitle12345678901234567890123() {
        //Log.d("LoggerService", "--Start--");    //統合試験用
        ComUtil.outputDebug("FunctionNameTest No.1");
        //Log.d("LoggerService", "-- End --");    //統合試験用
    }

    private void testCyclicLogTitle123456789012345678901234() {
        //Log.d("LoggerService", "--Start--");    //統合試験用
        ComUtil.outputDebug("FunctionNameTest No.2");
        //Log.d("LoggerService", "-- End --");    //統合試験用
    }
}