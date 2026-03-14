package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi;

import android.app.Dialog;
import android.content.Context;
import android.support.annotation.NonNull;
import android.text.method.ScrollingMovementMethod;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.UsbModeUpdateCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;

public class DialogRequestUsbMode extends Dialog {
    private final String[] mUsbModes = {
            "HOST_GENERAL",
            "AOAP_SWITCH",
            "VBUS_RESET",
            "PERIPHERAL",
            "PERIPHERAL_CARPLAY",
            "PERIPHERAL_CARLIFE",
            "AOAP_CARLIFE"
    };

    private final String[] mWaitResponseFlag = {
            "FLAG_NO_WAIT_RECONNECTING",
            "FLAG_WAIT_RECONNECTING"
    };

    public DialogRequestUsbMode(
            @NonNull Context context) {
        super(context);
        prepareDialog(context);
    }

    private void prepareDialog(Context context) {
        this.setContentView(R.layout.dlg_usb_switch_mode);
        this.setTitle("Switch Usb mode");

        Spinner spinnerUsbMode = this.findViewById(R.id.spnUsbMode);
        ArrayAdapter<String> usbModeAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_item, mUsbModes);
        usbModeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUsbMode.setAdapter(usbModeAdapter);

        Spinner waitResponse = this.findViewById(R.id.spnFlagWaitResponse);
        ArrayAdapter<String> waitResponseAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_item, mWaitResponseFlag);
        waitResponseAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        waitResponse.setAdapter(waitResponseAdapter);

        Button cancelButton = this.findViewById(R.id.idCloseUsbSwitchDialog);
        cancelButton.setOnClickListener(v -> this.dismiss());

        Button switchButton = this.findViewById(R.id.idSwitchUsbMode);
        switchButton.setOnClickListener(v -> {
            EditText textUsbPortNumber = this.findViewById(R.id.txtUsbPortNumber);
            TextView textCallbackResult = this.findViewById(R.id.idCallbackResult);
            textCallbackResult.setMovementMethod(new ScrollingMovementMethod());
            UsbModeRequest request = new UsbModeRequest(
                    Integer.parseInt(textUsbPortNumber.getText().toString()),
                    spinnerUsbMode.getSelectedItemPosition() + 1,
                    waitResponse.getSelectedItemPosition());
            UsbModeUpdateCallback usbModeUpdateCallback = new UsbModeUpdateCallback();
            usbModeUpdateCallback.setEditText(textCallbackResult);
            ConnectionManagementServiceManager
                    .getInstance()
                    .requestUsbMode(request, usbModeUpdateCallback);
        });
        this.show();
    }
}
