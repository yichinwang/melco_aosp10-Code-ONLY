package com.siriusxm.emmademo;

import android.content.Context;
import android.content.res.TypedArray;
import android.preference.Preference;
import androidx.appcompat.widget.AppCompatCheckBox;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;

import com.siriusxm.emma.platform.clientinfo.IClientInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DataServicesLoggingPreference extends Preference {

    private static final String DEFAULT_VALUE = "";

    static class ServiceBoxes {
        ServiceBoxes(EditText _debugArea, EditText _debugType, AppCompatCheckBox _all, AppCompatCheckBox _none) {
            debugArea = _debugArea;
            debugType = _debugType;
            all = _all;
            none = _none;
        }

        EditText debugArea;
        EditText debugType;
        AppCompatCheckBox all;
        AppCompatCheckBox none;
    }

    private ArrayList<ServiceBoxes> inputBoxes = new ArrayList<>();


    public DataServicesLoggingPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public DataServicesLoggingPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public DataServicesLoggingPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public DataServicesLoggingPreference(Context context) {
        super(context);
    }

    @Override
    protected View onCreateView(ViewGroup parent) {
        super.onCreateView(parent);

        LayoutInflater li = (LayoutInflater)getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        return li.inflate( R.layout.sxe_logging_preferences, parent, false);
    }

    private String stateString() {
        StringBuilder builder = new StringBuilder();
        int count = 0;
        for (ServiceBoxes boxes : inputBoxes) {
            builder.append(count++ == 0 ? "" : ",");
            builder.append(boxes.debugArea.getText());
            builder.append(',');
            builder.append(boxes.debugType.getText());
        }
        return builder.toString();
    }

    private static int parseIntOrDefault(String str, int defaultValue) {
        int ret;
        try {
            ret = Integer.parseInt(str);
        } catch (NumberFormatException ex) {
            ret = defaultValue;
        }
        return ret;
    }

    static final int allDebugAreasMask = (1 << IClientInfo.SxmDebugArea.values().length) - 1;
    static final int allDebugTypesMask = (1 << IClientInfo.SxmDebugType.values().length) - 1;

    private void updateCheckboxes() {
        for (ServiceBoxes boxes : inputBoxes) {
            int debugArea = parseIntOrDefault(boxes.debugArea.getText().toString(), 0);
            int debugType = parseIntOrDefault(boxes.debugType.getText().toString(), 0);
            boolean all = (debugArea & allDebugAreasMask) == allDebugAreasMask && (debugType & allDebugTypesMask) == allDebugTypesMask;
            boolean none = debugArea == 0 && debugType == 0;
            boxes.all.setChecked(all);
            boxes.none.setChecked(none);
        }
    }

    static IClientInfo.LogConfigDataService[] dataServiceValues = new IClientInfo.LogConfigDataService[] {
            IClientInfo.LogConfigDataService.SATFWUMANAGER,
            IClientInfo.LogConfigDataService.WBMDAUDIO,
            IClientInfo.LogConfigDataService.IVSM,
            IClientInfo.LogConfigDataService.PHONETICS,
            IClientInfo.LogConfigDataService.DL,
    };



    @Override
    protected void onBindView(View view) {
        super.onBindView(view);

        {
            ArrayList<ServiceBoxes> newBoxes = new ArrayList<>();

            // TODO: This is gross (especially in the XML), we should create some kind of subview.
            newBoxes.add(new ServiceBoxes(
                    view.findViewById(R.id.logDebugAreaValueSatFwu),
                    view.findViewById(R.id.logDebugTypeValueSatFwu),
                    view.findViewById(R.id.logDebugTypeAllSatFwu),
                    view.findViewById(R.id.logDebugTypeNoneSatFwu)));
            newBoxes.add(new ServiceBoxes(
                    view.findViewById(R.id.logDebugAreaValueWbmd),
                    view.findViewById(R.id.logDebugTypeValueWbmd),
                    view.findViewById(R.id.logDebugTypeAllWbmd),
                    view.findViewById(R.id.logDebugTypeNoneWbmd)));
            newBoxes.add(new ServiceBoxes(
                    view.findViewById(R.id.logDebugAreaValueIvsm),
                    view.findViewById(R.id.logDebugTypeValueIvsm),
                    view.findViewById(R.id.logDebugTypeAllIvsm),
                    view.findViewById(R.id.logDebugTypeNoneIvsm)));
            newBoxes.add(new ServiceBoxes(
                    view.findViewById(R.id.logDebugAreaValuePhonetics),
                    view.findViewById(R.id.logDebugTypeValuePhonetics),
                    view.findViewById(R.id.logDebugTypeAllPhonetics),
                    view.findViewById(R.id.logDebugTypeNonePhonetics)));
            newBoxes.add(new ServiceBoxes(
                    view.findViewById(R.id.logDebugAreaValueDL),
                    view.findViewById(R.id.logDebugTypeValueDL),
                    view.findViewById(R.id.logDebugTypeAllDL),
                    view.findViewById(R.id.logDebugTypeNoneDL)));
            inputBoxes = newBoxes;
        }

        String str = getPersistedString(DEFAULT_VALUE);

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) { }
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) { }
            @Override
            public void afterTextChanged(Editable s) {
                updateCheckboxes();
                persistString(stateString());
            }
        };

        for (ServiceBoxes boxes : inputBoxes) {
            ServiceBoxes box = boxes;
            box.all.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean b = box.all.isChecked();
                    String text = b ? "-1" : "0";
                    box.debugArea.setText(text);
                    box.debugType.setText(text);
                    updateCheckboxes();
                    persistString(stateString());
                }
            });
            box.none.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean b = box.none.isChecked();
                    String text = b ? "0" : "-1";
                    box.debugArea.setText(text);
                    box.debugType.setText(text);
                    updateCheckboxes();
                    persistString(stateString());
                }
            });

            box.debugArea.addTextChangedListener(textWatcher);
            box.debugType.addTextChangedListener(textWatcher);
        }

        setInputStates(str);
    }

    public static IClientInfo.SatServiceLogConfig[] valueToConfigs(String str) {
        String[] parts = android.text.TextUtils.split(str, ",");
        if (parts.length != 2 * dataServiceValues.length) {
            return new IClientInfo.SatServiceLogConfig[] {};
        }

        IClientInfo.SatServiceLogConfig[] configs = new IClientInfo.SatServiceLogConfig[dataServiceValues.length];
        for (int i = 0; i < dataServiceValues.length; i++) {
            IClientInfo.SatServiceLogConfig cfg = new IClientInfo.SatServiceLogConfig();
            cfg.serviceName = dataServiceValues[i];
            cfg.logDebugArea = parseIntOrDefault(parts[2 * i], 0);
            cfg.logDebugType = parseIntOrDefault(parts[2 * i + 1], 0);
            configs[i] = cfg;
        }

        return configs;
    }

    private void setInputStates(String str) {

        IClientInfo.SatServiceLogConfig[] configs = valueToConfigs(getPersistedString(""));

        for (int i = 0; i < inputBoxes.size(); i++) {
            ServiceBoxes boxes = inputBoxes.get(i);
            IClientInfo.LogConfigDataService serviceName = dataServiceValues[i];
            for (IClientInfo.SatServiceLogConfig cfg : configs) {
                if (cfg.serviceName == serviceName) {
                    boxes.debugArea.setText(String.valueOf(cfg.logDebugArea));
                    boxes.debugType.setText(String.valueOf(cfg.logDebugType));
                }
            }
        }

        updateCheckboxes();

    }

    @Override
    protected void onSetInitialValue(boolean restorePersistedValue, Object defaultValue) {
        if (restorePersistedValue) {
            String value = getPersistedString(DEFAULT_VALUE);
            setInputStates(value);
        } else {
            String value = (String) defaultValue;
            persistString(value);
            setInputStates(value);
        }
    }

    @Override
    protected Object onGetDefaultValue(TypedArray a, int index) {
        String val = a.getString(index);
        return val == null ? DEFAULT_VALUE : val;
    }
}
