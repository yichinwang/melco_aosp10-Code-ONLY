package com.siriusxm.emmademo;

import android.content.Context;
import android.content.res.TypedArray;
import android.preference.Preference;
import androidx.appcompat.widget.AppCompatCheckBox;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import com.siriusxm.emma.platform.clientinfo.IClientInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DataServicesMultiCheckPreference extends Preference {

    private static final String DEFAULT_VALUE = "";
    private String value = DEFAULT_VALUE;

    private final List<AppCompatCheckBox> checkBoxes = new ArrayList<>();

    public DataServicesMultiCheckPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public DataServicesMultiCheckPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public DataServicesMultiCheckPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public DataServicesMultiCheckPreference(Context context) {
        super(context);
    }

    @Override
    protected View onCreateView(ViewGroup parent) {
        super.onCreateView(parent);

        LayoutInflater li = (LayoutInflater)getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        return li.inflate( R.layout.data_services_preferences, parent, false);
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);

        AppCompatCheckBox check_fuel = view.findViewById(R.id.check_fuel);
        AppCompatCheckBox check_canfuel = view.findViewById(R.id.check_canfuel);
        AppCompatCheckBox check_ev = view.findViewById(R.id.check_ev);
        AppCompatCheckBox check_parking = view.findViewById(R.id.check_parking);
        AppCompatCheckBox check_movies = view.findViewById(R.id.check_movies);
        AppCompatCheckBox check_sports = view.findViewById(R.id.check_sports);
        AppCompatCheckBox check_phonetics = view.findViewById(R.id.check_phonetics);
        AppCompatCheckBox check_apgtraffic = view.findViewById(R.id.check_apgtraffic);
        AppCompatCheckBox check_wxtab = view.findViewById(R.id.check_wxtab);
        AppCompatCheckBox check_stocks = view.findViewById(R.id.check_stocks);
        AppCompatCheckBox check_wxagw = view.findViewById(R.id.check_wxagw);
        AppCompatCheckBox check_wxma = view.findViewById(R.id.check_wxma);
        AppCompatCheckBox check_safety = view.findViewById(R.id.check_safety);
        AppCompatCheckBox check_wxalerts = view.findViewById(R.id.check_wxalerts);
        AppCompatCheckBox check_v2v = view.findViewById(R.id.check_v2v);
        AppCompatCheckBox check_v2vcrl = view.findViewById(R.id.check_v2vcrl);
        AppCompatCheckBox check_wbmd = view.findViewById(R.id.check_wbmd);
        AppCompatCheckBox check_ivsm = view.findViewById(R.id.check_ivsm);
        AppCompatCheckBox check_cclogo = view.findViewById(R.id.check_cclogo);
        AppCompatCheckBox check_bcatimage = view.findViewById(R.id.check_bcatimage);
        AppCompatCheckBox check_gd = view.findViewById(R.id.check_gd);
        AppCompatCheckBox check_sportslogo = view.findViewById(R.id.check_sportslogo);
        AppCompatCheckBox check_promo = view.findViewById(R.id.check_promo);
        AppCompatCheckBox check_fishmap = view.findViewById(R.id.check_fishmap);

        checkBoxes.add(check_fuel);
        checkBoxes.add(check_canfuel);
        checkBoxes.add(check_ev);
        checkBoxes.add(check_parking);
        checkBoxes.add(check_movies);
        checkBoxes.add(check_sports);
        checkBoxes.add(check_phonetics);
        checkBoxes.add(check_apgtraffic);
        checkBoxes.add(check_wxtab);
        checkBoxes.add(check_stocks);
        checkBoxes.add(check_wxagw);
        checkBoxes.add(check_wxma);
        checkBoxes.add(check_safety);
        checkBoxes.add(check_wxalerts);
        checkBoxes.add(check_v2v);
        checkBoxes.add(check_v2vcrl);
        checkBoxes.add(check_wbmd);
        checkBoxes.add(check_ivsm);
        checkBoxes.add(check_cclogo);
        checkBoxes.add(check_bcatimage);
        checkBoxes.add(check_gd);
        checkBoxes.add(check_sportslogo);
        checkBoxes.add(check_promo);
        checkBoxes.add(check_fishmap);

        CompoundButton.OnCheckedChangeListener checkedChangeListener = new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                List<String> enabledList = buildEnabledServicesList();
                persistString(android.text.TextUtils.join(",", enabledList));
            }
        };

        check_fuel.setOnCheckedChangeListener(checkedChangeListener);
        check_canfuel.setOnCheckedChangeListener(checkedChangeListener);
        check_ev.setOnCheckedChangeListener(checkedChangeListener);
        check_parking.setOnCheckedChangeListener(checkedChangeListener);
        check_movies.setOnCheckedChangeListener(checkedChangeListener);
        check_sports.setOnCheckedChangeListener(checkedChangeListener);
        check_phonetics.setOnCheckedChangeListener(checkedChangeListener);
        check_apgtraffic.setOnCheckedChangeListener(checkedChangeListener);
        check_wxtab.setOnCheckedChangeListener(checkedChangeListener);
        check_stocks.setOnCheckedChangeListener(checkedChangeListener);
        check_wxagw.setOnCheckedChangeListener(checkedChangeListener);
        check_wxma.setOnCheckedChangeListener(checkedChangeListener);
        check_safety.setOnCheckedChangeListener(checkedChangeListener);
        check_wxalerts.setOnCheckedChangeListener(checkedChangeListener);
        check_v2v.setOnCheckedChangeListener(checkedChangeListener);
        check_v2vcrl.setOnCheckedChangeListener(checkedChangeListener);
        check_wbmd.setOnCheckedChangeListener(checkedChangeListener);
        check_ivsm.setOnCheckedChangeListener(checkedChangeListener);
        check_cclogo.setOnCheckedChangeListener(checkedChangeListener);
        check_bcatimage.setOnCheckedChangeListener(checkedChangeListener);
        check_gd.setOnCheckedChangeListener(checkedChangeListener);
        check_sportslogo.setOnCheckedChangeListener(checkedChangeListener);
        check_promo.setOnCheckedChangeListener(checkedChangeListener);
        check_fishmap.setOnCheckedChangeListener(checkedChangeListener);

        List<String> currentPersisted = Arrays.asList(android.text.TextUtils.split(getPersistedString(""), ","));

        for(AppCompatCheckBox checkBox : checkBoxes) {
            String service = checkBox.getText().toString().toUpperCase();

            // Disable default-handled services
            if(Arrays.asList(IClientInfo.DEFAULT_DATA_SERVICES).contains(IClientInfo.DataService.valueOf(service))) {
                checkBox.setChecked(true);
                checkBox.setEnabled(false);
                checkBox.setOnCheckedChangeListener(null);
            }

            // Assign values to what is in preferences already
            if(currentPersisted.contains(service)) {
                checkBox.setChecked(true);
            }
        }
    }

    private List<String> buildEnabledServicesList() {
        List<String> enabledServicesList = new ArrayList<>();
        for(AppCompatCheckBox checkBox : checkBoxes) {
            if(checkBox.isChecked()) {
                enabledServicesList.add(checkBox.getText().toString());
            }
        }

        return enabledServicesList;
    }

    @Override
    protected void onSetInitialValue(boolean restorePersistedValue, Object defaultValue) {
        if (restorePersistedValue) {
            value = getPersistedString(DEFAULT_VALUE);
        } else {
            value = (String) defaultValue;
            persistString(value);
        }
    }

    @Override
    protected Object onGetDefaultValue(TypedArray a, int index) {
        String val = a.getString(index);
        return val == null ? DEFAULT_VALUE : val;
    }
}
