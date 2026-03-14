package com.mitsubishielectric.ahu.efw.cms.demo.testcases.switchbt;

import android.bluetooth.BluetoothAdapter;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

public class SwitchBtFragment extends Fragment {
    TextView mLog;

    static final int BT_SWITCH_ENABLE_MASK = 0x8000;
    static final int BT_SWITCH_DISABLE_MASK = 0;
    static final boolean BT_SWITCH_DO_SWITCH_FLAG = true;
    static final boolean BT_SWITCH_DO_NOT_SWITCH_FLAG = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_switch_bt, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.switch_bt_switch_disable_button).setOnClickListener(view1 -> {
            mLog.append('\n' + "disable bluetooth");

            long timestamp = System.currentTimeMillis();
            boolean result = ConnectionManagementServiceManager.getInstance()
                    .switchBtMode(BT_SWITCH_DISABLE_MASK, BT_SWITCH_DO_SWITCH_FLAG);

            mLog.append(". Operation result = " + result);
            logCurrentBtState();
            mLog.append(". time spent on operation = " + (System.currentTimeMillis() - timestamp)
                    + " ms");
        });
        view.findViewById(R.id.switch_bt_switch_enable_button).setOnClickListener(view1 -> {
            mLog.append('\n' + "enable bluetooth");

            long timestamp = System.currentTimeMillis();
            boolean result = ConnectionManagementServiceManager.getInstance()
                    .switchBtMode(BT_SWITCH_ENABLE_MASK, BT_SWITCH_DO_SWITCH_FLAG);

            mLog.append(". Operation result = " + result);
            logCurrentBtState();
            mLog.append(". time spent on operation = " + (System.currentTimeMillis() - timestamp)
                    + " ms");
        });
        view.findViewById(R.id.switch_bt_get_current_state).setOnClickListener(view1 -> {
            mLog.append('\n' + "get current state");
            logCurrentBtState();
        });
        view.findViewById(R.id.switch_bt_clear_log_btn).setOnClickListener(view1 -> {
            mLog.append('\n' + "clear");
            mLog.setText(null);
        });
        mLog = view.findViewById(R.id.switch_bt_text);
    }

    private void logCurrentBtState() {
        boolean btState = BluetoothAdapter.getDefaultAdapter().isEnabled();
        mLog.append(". current bt state = " + (btState ? "enabled" : "disabled"));
    }
}
