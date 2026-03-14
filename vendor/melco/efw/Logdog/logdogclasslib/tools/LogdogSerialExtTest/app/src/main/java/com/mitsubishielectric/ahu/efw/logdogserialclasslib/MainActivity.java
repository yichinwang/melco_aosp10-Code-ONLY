package com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        final EditText buffId = (EditText)findViewById(R.id.edtBuffId);
        final Spinner prio = (Spinner)findViewById(R.id.spnPrio);
        final EditText tag = (EditText)findViewById(R.id.edtTag);
        final EditText msg = (EditText)findViewById(R.id.edtMsg);

        final Button send = (Button)findViewById(R.id.btnDoLog);
        send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int _id = Integer.parseInt(buffId.getText().toString());
                final String _tag = tag.getText().toString();
                final String _msg = msg.getText().toString();
                switch (prio.getSelectedItem().toString()) {
                    case "WARN":
                        LogdogSerialExt.w(_id, _tag, _msg);
                        break;
                    case "INFO":
                        LogdogSerialExt.i(_id, _tag, _msg);
                        break;
                    case "DEBUG":
                        LogdogSerialExt.d(_id, _tag, _msg);
                        break;
                    case "VERB":
                        LogdogSerialExt.v(_id, _tag, _msg);
                        break;
                    default: // default ERROR
                        LogdogSerialExt.e(_id, _tag, _msg);
                        break;
                }
            }
        });
    }
}
