package com.mitsubishielectric.ahu.appservice.fcacarserviceappmanagerservicetest;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceAppManagerInterface;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.LidValue;

public class MainActivity extends AppCompatActivity {
    final static String TAG = "FcaCarServiceAppManagerServiceTest";

    IFcaCarServiceAppManagerInterface mService;
    final ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (service != null) {
                try {
                    mService = IFcaCarServiceAppManagerInterface.Stub.asInterface(service);
                } catch (ClassCastException|NullPointerException|SecurityException e) {
                    Log.e(TAG, "cast binder to IFcaCarServiceAppManagerInterface failed");
                }
            } else {
                Log.w(TAG, "empty binder");
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        final EditText edtLID = (EditText)findViewById(R.id.edtLID);

        final Button btnRequestScreenshot = (Button)findViewById(R.id.btnGET);
        btnRequestScreenshot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    final String lidName = edtLID.getText().toString();
                    Log.i(TAG, "Get LID: " + lidName);
                    LidValue lid = mService.get(lidName);
                    Log.i(TAG, "Ret LID: " + lid.name());
                    switch (lid.type()) {
                    case LidValue.TYPE_ERR_GENERIC:
                        Toast.makeText(getApplicationContext(), "Result: generic error", Toast.LENGTH_SHORT).show();
                        break;

                    case LidValue.TYPE_ERR_NOT_SUPPORTED:
                        Toast.makeText(getApplicationContext(), "Result: lid not supported", Toast.LENGTH_SHORT).show();
                        break;

                    case LidValue.TYPE_INT:
                        Toast.makeText(getApplicationContext(), "Result: INT -> " + lid.intValue(), Toast.LENGTH_SHORT).show();
                        break;

                    case LidValue.TYPE_FLOAT:
                        Toast.makeText(getApplicationContext(), "Result: FLOAT -> " + lid.floatValue(), Toast.LENGTH_SHORT).show();
                        break;
                    }
                } catch (RemoteException|NullPointerException|SecurityException e) {
                    Log.e(TAG, "IFcaCarServiceAppManagerInterface.get failed");
                }
            }
        });

        Intent fcaIntent = new Intent();
        fcaIntent.setClassName("com.mitsubishielectric.ahu.appservice.fcacarservice", "com.mitsubishielectric.ahu.appservice.fcacarservice.FcaCarServiceAppManagerService");
        try {
            if (!bindService(fcaIntent, mServiceConnection, BIND_AUTO_CREATE)) {
                Log.e(TAG, "bind to FcaCarServiceAppManagerService failed");
            }
        } catch (SecurityException e) {
            Log.e(TAG, "bind to FcaCarServiceAppManagerService failed by security");
        }
    }
}
