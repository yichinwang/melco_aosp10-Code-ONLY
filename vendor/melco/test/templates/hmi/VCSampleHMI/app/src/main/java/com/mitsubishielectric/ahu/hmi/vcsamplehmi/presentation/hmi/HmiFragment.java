/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.vcsamplehmi.presentation.hmi;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import com.mitsubishielectric.ahu.appservice.lib.vcsampleappmanager.VCSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.vcsamplehmi.R;

public class HmiFragment extends Fragment implements HmiContract.View, View.OnClickListener {

    private static final String TAG = "VCSampleHMI:HmiFragment";
    private HmiContract.Presenter mPresenter;
    Button mButtonRead          = null;
    Button mButtonWrite         = null;
    EditText mEditTextConfName  = null;
    EditText mEditTextConfValue = null;
    Spinner mSpinnerConfType    = null;
    TextView mConfigResult      = null;

    String[] mConfTypeArray  = {"INT", "BYTE", "ARRAY", "STRING"};
    private VCSampleAppManager mVcSampleAppManager          = null;
    private static final int ERROR_OK                       = 0;

    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    /**
     * Fragment OnCreateView.
     * @param inflater inflater
     * @param container container view
     * @param savedInstanceState saved state bundle.
     * @return
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreateView()");

        View root = inflater.inflate(R.layout.fragment_layout, container, false);
        /* view initialisation  */
        mButtonRead         = root.findViewById(R.id.btnReadConfig);
        mEditTextConfName   = root.findViewById(R.id.editconfigname);
        mEditTextConfValue  = root.findViewById(R.id.configValueEditText);
        mSpinnerConfType    = root.findViewById(R.id.spinnerType);
        mConfigResult       = root.findViewById(R.id.configResultTextView);

        /* view adapter and listener settings */
        mButtonRead.setOnClickListener(this);
        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(getActivity(),
            android.R.layout.simple_spinner_item, mConfTypeArray);
        spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mSpinnerConfType.setAdapter(spinnerArrayAdapter);

        return root;
    }

    /**
     * Function to set Presenter instance to view.
     * @param presenter Presenter instance
     */
    @Override
    public void setPresenter(HmiContract.Presenter presenter) {
        mPresenter = presenter;
    }

    /**
     * Set getVehicleConfig result returned from service to view.
     * @param result result string.
     */
    @Override
    public void setConfigValueEditText(final String result) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mEditTextConfValue.setText(result);
            }
        });
    }

    /**
     * Set getVehicleConfig result status(SUCCESS/FAILURE) returned from service to view.
     * @param result result status ERROR/OK
     */
    @Override
    public void setConfigResultTextView(final int result) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (result == ERROR_OK) {
                    mConfigResult.setText(R.string.config_read_success);
                } else {
                    mConfigResult.setText(R.string.config_read_failed);
                }
            }
        });
    }

    @Override
    public boolean isActive() {
        return isAdded();
    }

    @Override
    public void onClick(View view) {
        /* clear previous errors */
        mConfigResult.setText("");
        if (mEditTextConfName.getText().length() == 0) {
            mConfigResult.setText(R.string.input_error_name);
            return;
        }
        String configName   = mEditTextConfName.getText().toString();
        Bundle configValue  = new Bundle();
        int configType = mSpinnerConfType.getSelectedItemPosition();
        if (view.getId() == R.id.btnReadConfig) {
            mPresenter.readConfig(configName, configType, configValue);
        }
    }
}
