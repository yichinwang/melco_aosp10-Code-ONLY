/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.vehicleconfigservicetestapp;

import static android.view.Gravity.BOTTOM;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.support.design.widget.TextInputEditText;
import android.support.design.widget.TextInputLayout;
import android.support.v7.app.AppCompatActivity;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {
    private static final int GET_BYTE = 0;
    private static final int SET_BYTE = 1;
    private static final int GET_BYTEARRAY = 2;
    private static final int SET_BYTEARRAY = 3;
    private static final int GET_INT = 4;
    private static final int SET_INT = 5;
    private static final int GET_STRING = 6;
    private static final int SET_STRING = 7;
    private static final int GET_VALUESIZEINBYTES = 8;
    private static final int INITIALIZEALLCONFIG = 9;

    private boolean mBound;
    private TextView mScroll;
    private ExtSrvManager mESM;
    private VehicleConfigManager mManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initDropDownSpinner();
        initLogSpinner();
        connectToEsm();

        Button btn = findViewById(R.id.button2);
        btn.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {
                        mScroll.append("Connecting to services...\n");
                        if (mBound) {
                            mESM = ExtSrvManager.getInstance();
                            IBinder wr = mESM.getService(Const.VEHICLE_CONFIG_WRITER_SERVICE);
                            IBinder rr = mESM.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
                            if (wr != null && rr != null) {
                                VehicleConfigManager.setReaderBinder(rr);
                                VehicleConfigManager.setWriterBinder(wr);
                                mManager = VehicleConfigManager.getInstance();
                                mScroll.append("Services ready\n");
                                view.setVisibility(View.INVISIBLE);
                                makeVisible();
                            } else {
                                mScroll.append("Failed to getService()\n");
                            }
                        } else {
                            mScroll.append("Failed. Not connected to ESM.\n");
                        }
                    }
                });

        btn = findViewById(R.id.button);
        btn.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {
                        Spinner dropdown = findViewById(R.id.spinner);
                        String key = getStringFromUI(R.id.input_edittext2);
                        String value = getStringFromUI(R.id.input_edittext1);
                        switch (dropdown.getSelectedItemPosition()) {
                            case GET_BYTE:
                                {
                                    mScroll.append("getByte()\n");
                                    VCByte byt = new VCByte();
                                    int ret = mManager.getByte(key, byt);
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                    mScroll.append("Result value: " + byt.value + "\n");
                                    break;
                                }
                            case SET_BYTE:
                                {
                                    mScroll.append("setByte()\n");
                                    if (value == null || value.isEmpty()) {
                                        mScroll.append("No value to set. Abort.\n");
                                        return;
                                    }
                                    byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
                                    if (bytes.length > 1) {
                                        mScroll.append("More than one byte provided. Use first.\n");
                                    }
                                    int ret = mManager.setByte(key, bytes[0]);
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                    break;
                                }
                            case GET_BYTEARRAY:
                                {
                                    mScroll.append("getByteArray()\n");
                                    VCInt size = new VCInt();
                                    int ret = mManager.getValueSizeInBytes(key, size);
                                    if (ret != 0) {
                                        mScroll.append("Cannot get size. Abort.\n");
                                        return;
                                    }
                                    byte[] result = new byte[size.value];
                                    ret = mManager.getByteArray(key, result);
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                    String str = new String(result, StandardCharsets.UTF_8);
                                    mScroll.append("Result value: " + str + "\n");
                                    break;
                                }
                            case SET_BYTEARRAY:
                                {
                                    mScroll.append("setByteArray()\n");
                                    if (value == null || value.isEmpty()) {
                                        mScroll.append("No value to set. Abort.\n");
                                        return;
                                    }
                                    byte[] vals = value.getBytes(StandardCharsets.UTF_8);
                                    int ret = mManager.setByteArray(key, vals);
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                    break;
                                }
                            case GET_INT:
                                {
                                    VCInt val = new VCInt();
                                    mScroll.append("getInt()\n");
                                    int ret = mManager.getInt(key, val);
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                    mScroll.append(
                                            "Result value: " + Integer.toString(val.value) + "\n");
                                    break;
                                }
                            case SET_INT:
                                {
                                    mScroll.append("setInt()\n");
                                    if (value == null || value.isEmpty()) {
                                        mScroll.append("No value to set. Abort\n");
                                        return;
                                    }
                                    int ret = mManager.setInt(key, Integer.parseInt(value));
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                    break;
                                }
                            case GET_STRING:
                                {
                                    VCString byt = new VCString();
                                    mScroll.append("getString()\n");
                                    int ret = mManager.getString(key, byt);
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                    mScroll.append("Result value: " + byt.value + "\n");
                                    break;
                                }
                            case SET_STRING:
                                {
                                    mScroll.append("setString()\n");
                                    if (value == null || value.isEmpty()) {
                                        mScroll.append("No value to set. Abort\n");
                                        return;
                                    }
                                    int ret = mManager.setString(key, value);
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                    break;
                                }
                            case GET_VALUESIZEINBYTES:
                                {
                                    mScroll.append("getValueSizeInBytes()\n");
                                    VCInt val = new VCInt();
                                    int ret = mManager.getValueSizeInBytes(key, val);
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                    mScroll.append(
                                            "Result value: " + Integer.toString(val.value) + "\n");
                                    break;
                                }
                            case INITIALIZEALLCONFIG:
                                {
                                    mScroll.append("initializeAllConfig()\n");
                                    int ret = mManager.initializeAllConfig();
                                    mScroll.append(
                                            "Result code: "
                                                    + (ret == 0 ? "success" : "error")
                                                    + "\n");
                                }
                        }
                    }
                });
        mScroll.setText("onCreate() success. Welcome!\n");
    }

    private void makeVisible() {
        mScroll.setVisibility(View.VISIBLE);
        TextView tmp = findViewById(R.id.textView3);
        tmp.setVisibility(View.VISIBLE);
        tmp = findViewById(R.id.textView4);
        tmp.setVisibility(View.VISIBLE);
        tmp = findViewById(R.id.textView5);
        tmp.setVisibility(View.VISIBLE);
        Spinner sp = findViewById(R.id.spinner);
        sp.setVisibility(View.VISIBLE);
        TextInputLayout inp = findViewById(R.id.input1);
        inp.setVisibility(View.VISIBLE);
        inp = findViewById(R.id.input2);
        inp.setVisibility(View.VISIBLE);
        Button btn = findViewById(R.id.button);
        btn.setVisibility(View.VISIBLE);
    }

    private void connectToEsm() {
        ServiceConnection sConn =
                new ServiceConnection() {
                    public void onServiceConnected(ComponentName name, IBinder binder) {
                        mScroll.append("ESM - onServiceConnected()\n");
                        if (binder == null) {
                            mScroll.append("E: null binder\n");
                            return;
                        }
                        mBound = true;
                        ExtSrvManager.setBinder(binder);
                    }

                    public void onServiceDisconnected(ComponentName name) {
                        mScroll.append("ESM - onServiceDisconnected()\n");
                        mBound = false;
                    }
                };
        Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        bindService(intent, sConn, BIND_AUTO_CREATE);
    }

    private void initDropDownSpinner() {
        Spinner dropdown = findViewById(R.id.spinner);
        String[] items =
                new String[] {
                    "getByte", "setByte", "getByteArray", "setByteArray",
                    "getInt", "setInt", "getString", "setString",
                    "getValueSizeInBytes", "initializeAllConfig"
                };
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items);
        dropdown.setAdapter(adapter);
    }

    private void initLogSpinner() {
        mScroll = findViewById(R.id.textView8);
        mScroll.setGravity(BOTTOM);
        mScroll.setMaxLines(8);
        mScroll.setMovementMethod(new ScrollingMovementMethod());
    }

    private String getStringFromUI(int id) {
        String ret = null;
        TextInputEditText txt = findViewById(id);
        CharSequence input = txt.getText();
        if (input != null) {
            ret = input.toString();
        }
        return ret;
    }
}
