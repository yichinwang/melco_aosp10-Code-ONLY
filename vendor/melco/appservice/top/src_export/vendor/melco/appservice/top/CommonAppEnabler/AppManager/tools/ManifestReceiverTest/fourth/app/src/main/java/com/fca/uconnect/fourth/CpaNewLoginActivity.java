package com.fca.uconnect.fourth;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

public class CpaNewLoginActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cpa_new_login_activity);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.i("FOURTH_APP_INFO", "CpaNewLogin activity is active");
    }
}
