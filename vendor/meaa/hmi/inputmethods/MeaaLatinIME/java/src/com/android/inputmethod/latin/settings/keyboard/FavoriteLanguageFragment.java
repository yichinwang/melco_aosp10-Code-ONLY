/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.settings.keyboard;

import android.graphics.Rect;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodSubtype;
import android.widget.ImageView;

import com.android.inputmethod.latin.R;
import com.android.inputmethod.latin.language.LanguageManager;

import java.util.List;

import com.mitsubishielectric.ahu.verticalscroll.ScrollController;
import com.mitsubishielectric.ahu.verticalscroll.ScrollData;


/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class FavoriteLanguageFragment extends Fragment {

    static final String TAG = FavoriteLanguageFragment.class.getSimpleName();

    private View mRootView;

    private ImageView mBtnBack;
    private RecyclerView mRvLanguages;
    private LanguageAdapter mLanguageAdapter;
    private KeyboardPopupManager mKeyboardPopupManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mKeyboardPopupManager = new KeyboardPopupManager(getContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView()");
        mRootView = inflater.inflate(R.layout.fragment_favorite_language, container, false);
        initAdapter();
        return mRootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        Log.d(TAG, "onViewCreated()");
        super.onViewCreated(view, savedInstanceState);
        initViews();
        initListeners();
    }

    private void initAdapter() {
        Log.d(TAG, "initAdapter()");

        mLanguageAdapter = new LanguageAdapter(new LanguageAdapter.LanguagesSelectListener() {
            @Override
            public void onLanguagesSelect(final List<InputMethodSubtype> subtypes) {
                String subtypeLocales = subtypes.stream()
                        .map(InputMethodSubtype::getLocale)
                        .reduce((s, s2) -> s + "," + s2)
                        .orElse("");
                Log.d(TAG, "initAdapter() languages selected from Adapter: " + subtypeLocales);

                LanguageManager.getInstance().saveFavoriteSubtypes(subtypes);
            }

            @Override
            public void onLanguageLimitReached() {
                mKeyboardPopupManager.showLimitPopup(getContext());
            }
        });
        mLanguageAdapter.setItems(LanguageManager.getInstance().getAvailableSubtypes());
        mLanguageAdapter.setFavoriteSubtypes(LanguageManager.getInstance().getFavoriteSubtypes());
        mLanguageAdapter.notifyDataSetChanged();
    }

    private void initViews() {
        Log.d(TAG, "initViews()");

        mBtnBack = mRootView.findViewById(R.id.btn_back);
        initRecyclerView();
        initScroll();
    }

    private void initScroll() {
        int maxAppsForPage = getResources().getInteger(R.integer.max_language_item_per_page);
        int itemHeight = getResources().getDimensionPixelSize(R.dimen.favorite_language_list_item_height);
        ScrollData scrollData = new ScrollData.ScrollDataBuilder()
                .setRootView(getView())
                .setRecyclerView(mRvLanguages)
                .setScrollContainer(getView().findViewById(R.id.include_tabs_scroll_layout))
                .setVisibleItemForGrid(maxAppsForPage)
                .setIsUseInternalScrollBar(getResources().getBoolean(hmi.common.resources.R.bool.use_internal_scroll_bar))
                .setHeightItemWithDimens(itemHeight)
                .build();
        ScrollController mScrollController = new ScrollController();
        mScrollController.init(scrollData);
        mScrollController.recalculateRangeRecyclerView();
    }

    private void initRecyclerView() {
        Log.d(TAG, "initRecyclerView()");


        mRvLanguages = mRootView.findViewById(R.id.rv_languages);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getContext());
        mRvLanguages.setLayoutManager(layoutManager);
        mRvLanguages.setAdapter(mLanguageAdapter);
    }

    private void initDecorator(int layoutDirection) {
        int height = getResources().getDimensionPixelSize(R.dimen.favorite_language_list_item_margin_bottom);
        mRvLanguages.addItemDecoration(new DividerItemDecoration(getContext(), layoutDirection) {
            @Override
            public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
                super.getItemOffsets(outRect, view, parent, state);
                outRect.bottom = height;
            }
        });
    }

    private void initListeners() {
        Log.d(TAG, "initListeners()");

        mBtnBack.setOnClickListener(v -> {
            Log.d(TAG, "initListeners(); onBackClicked");
            FragmentActivity activity = getActivity();
            if (activity != null) {
                activity.onBackPressed();
            }
        });
    }

    @Override
    public void onDestroy() {
        if (mKeyboardPopupManager != null) {
            mKeyboardPopupManager.destroy(getContext());
            mKeyboardPopupManager = null;
        }
        super.onDestroy();
    }

    @Override
    public void onStop() {
        if (mKeyboardPopupManager != null) {
            mKeyboardPopupManager.closePopup();
        }
        super.onStop();

    }
}
