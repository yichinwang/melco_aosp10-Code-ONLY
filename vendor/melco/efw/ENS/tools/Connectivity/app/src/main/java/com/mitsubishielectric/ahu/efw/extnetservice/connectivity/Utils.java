package com.mitsubishielectric.ahu.efw.extnetservice.connectivity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.app.AlertDialog;
import android.text.Html;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import java.io.IOException;
import java.net.InetAddress;

public final class Utils {

    private Utils() {}

    public static final String BASE_TAG = "ENSConnectivity";
    public static final String TAG = getTag(Utils.class.getSimpleName());
    public static final int CONDVAR_WAIT_TIME = 500;

    private static Logger mLog = new Logger(TAG);

    @NonNull
    public static String isNull(@Nullable Object object) {
        return object == null ? "null" : "not null";
    }

    public static boolean checkPermission(Context context) {
        mLog.d("checkPermission");
        boolean result = false;
        int permissionCheck = context.checkSelfPermission(Manifest.permission.READ_LOGS);
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            result = true;
        }
        return result;
    }

    public static void showDialog(Context context, String text) {
        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        alertDialog.setMessage(Html.fromHtml(text, Html.FROM_HTML_MODE_COMPACT));
        alertDialog.setButton(
                AlertDialog.BUTTON_NEUTRAL, "OK", (dialog, which) -> dialog.dismiss());
        alertDialog.show();
    }

    public static boolean pingServer() {
        System.out.println("executeCommand");
        Runtime runtime = Runtime.getRuntime();
        try {
            Process mIpAddrProcess = runtime.exec("/system/bin/ping -c 1 8.8.8.8");
            int mExitValue = mIpAddrProcess.waitFor();
            System.out.println(" mExitValue " + mExitValue);
            if (mExitValue == 0) {
                return true;
            } else {
                return false;
            }
        } catch (InterruptedException ignore) {
            ignore.printStackTrace();
            System.out.println(" Exception:" + ignore);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println(" Exception:" + e);
        }
        return false;
    }

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    public static boolean isInternetAvailable() {
        boolean result;
        try {
            InetAddress inAddress = InetAddress.getByName("http://google.com");
            if (inAddress.equals("")) {
                result = false;
            } else {
                result = true;
            }
        } catch (Exception e) {
            result = false;
        }
        return result;
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm =
                (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        View view = activity.getCurrentFocus();
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public static void saveData(Context context, String key, String value) {
        SharedPreferences sp = context.getSharedPreferences("Connectivity", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.putString(key, value);
        editor.apply();
    }

    public static String loadData(Context context, String key) {
        SharedPreferences sp = context.getSharedPreferences("Connectivity", Context.MODE_PRIVATE);
        return sp.getString(key, "");
    }

    public static String getTag(String tagSuffix) {
        return BASE_TAG + tagSuffix;
    }

    public static String toStringOrNull(Object object) {
        return object == null ? "null" : object.toString();
    }
}
