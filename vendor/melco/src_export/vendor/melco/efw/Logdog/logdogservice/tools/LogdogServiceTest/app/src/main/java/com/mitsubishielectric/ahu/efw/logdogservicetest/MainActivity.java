package com.mitsubishielectric.ahu.efw.logdogservicetest;

import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        this.createUI();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    private void createUI() {
        final Button btnStartDiagServiceTest =
                (Button)findViewById(R.id.btn_start_diagService);
        btnStartDiagServiceTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent startIntent = new Intent(MainActivity.this, LogdogDiagServiceActivity.class);
                MainActivity.this.startActivity(startIntent);
            }
        });

        final Button btnStartLogdogFileCollectionTest =
                (Button)findViewById(R.id.btn_start_fileCollectionService);
        btnStartLogdogFileCollectionTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent startIntent = new Intent(MainActivity.this, LogdogFileCollectionActivity.class);
                MainActivity.this.startActivity(startIntent);
            }
        });

        final Button btnStartLogRequestTest =
                (Button)findViewById(R.id.btn_start_logRequestService);
        btnStartLogRequestTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent startIntent = new Intent(MainActivity.this, LogdogLogRequestActivity.class);
                MainActivity.this.startActivity(startIntent);
            }
        });
    }
}
