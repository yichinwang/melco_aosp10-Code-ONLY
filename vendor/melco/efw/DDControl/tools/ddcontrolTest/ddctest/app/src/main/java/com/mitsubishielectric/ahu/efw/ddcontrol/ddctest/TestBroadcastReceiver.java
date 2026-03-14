// package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;
//
// import android.content.BroadcastReceiver;
// import android.content.Context;
// import android.content.Intent;
// import android.util.Log;
//
// import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
//
// public class TestBroadcastReceiver extends BroadcastReceiver {
//    private static final String TAG = "ddctest.BroadcastReceiver";
//    private final JudgmentProviderInterface mJudgmentProvider;
//
//    public TestBroadcastReceiver(JudgmentProviderInterface judgmentProvider) {
//        mJudgmentProvider = judgmentProvider;
//    }
//
//    @Override
//    public void onReceive(Context context, Intent intent) {
//        Log.i(TAG, "Got intent!!!!!");
//        int judgmentType = intent.getIntExtra("judgment", -1);
//        if (judgmentType != -1) {
//            Log.i(TAG, "Asking for judgment for: " + judgmentType);
//        }
//
//        EJudgmentType judgmentTypeEnum = EJudgmentType.values()[judgmentType];
//        Log.i(TAG, "Judgment type " + judgmentType + " value: " +
// judgmentProvider.getState(judgmentTypeEnum));
//    }
// }
