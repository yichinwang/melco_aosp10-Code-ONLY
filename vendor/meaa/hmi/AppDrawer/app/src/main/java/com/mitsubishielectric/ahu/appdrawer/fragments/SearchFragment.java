/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.fragments;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import static com.mitsubishielectric.ahu.appdrawer.fragments.AllAppsFragment.MIN_NUMBER_CHAR_TO_SEARCH;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */

public class SearchFragment extends Fragment {
    private static final String TAG = SearchFragment.class.getSimpleName();
    public static final String SAVE_SEARCH_TEXT = "SAVE_SEARCH_TEXT";

    private EditText mSearch;
    private AllAppsFragment.AllAppsSearchInterface mAllAppsSearchInterface;
    private SharedPreferences mPreferences;
    private String str;
    private SearchFragmentControl mSearchFragmentControl;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mPreferences = context.getSharedPreferences(context.getPackageName(), Context.MODE_PRIVATE);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_search, container, false);
        v.setOnTouchListener((v1, event) -> {
            /*
            Prevents touches being passed to the layer beneath Search view
            in order to avoid app launching by a misclick
             */
            GLog.i(TAG, "onTouchListener: touch has been absorbed");
            return true;
        });
        return v;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final String searchSaveText = mPreferences.getString(SAVE_SEARCH_TEXT, "");
        mSearch = view.findViewById(R.id.search_edit_text);
        if (!searchSaveText.isEmpty()) {
            mSearch.setText(searchSaveText);
        }
        mSearch.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                if (mAllAppsSearchInterface != null) {
                    str = mSearch.getText().toString();
                    mAllAppsSearchInterface.search(str);
                    saveSearchText(str);
                    mSearchFragmentControl.closeSearchFragment();
                }
                return true;
            }
            return false;
        });
        view.findViewById(R.id.search_apps_back_button).setOnClickListener(v -> {
            str = mSearch.getText().toString();
            if (str.length() == 0) {
                mAllAppsSearchInterface.search(str);
                saveSearchText(str);
            }
            mSearchFragmentControl.closeSearchFragment();
        });

    }

    @Override
    public void onResume() {
        super.onResume();
        InputMethodManager imm
                = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.toggleSoftInputFromWindow(mSearch.getApplicationWindowToken(), InputMethodManager.SHOW_FORCED, 0);
        mSearch.requestFocus();
    }

    @Override
    public void onPause() {
        super.onPause();
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(getView().getWindowToken(), 0);
    }

    public void setSearchInterface(AllAppsFragment.AllAppsSearchInterface allAppsSearchInterface) {
        mAllAppsSearchInterface = allAppsSearchInterface;
    }

    private void saveSearchText(String s) {
        if (s.length() < MIN_NUMBER_CHAR_TO_SEARCH) {
            s = "";
        }
        SharedPreferences.Editor editor = mPreferences.edit();
        editor.putString(SAVE_SEARCH_TEXT, s);
        editor.apply();
    }

    public void setSearchFragmentControl(SearchFragmentControl searchFragmentControl) {
        mSearchFragmentControl = searchFragmentControl;
    }
}