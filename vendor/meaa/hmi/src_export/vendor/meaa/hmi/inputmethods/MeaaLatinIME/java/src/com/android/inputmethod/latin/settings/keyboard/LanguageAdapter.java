/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.settings.keyboard;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodSubtype;
import android.widget.RadioButton;

import com.android.inputmethod.latin.R;
import com.android.inputmethod.latin.language.LanguageManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.mitsubishielectric.ahu.textviewsupportlib.R1TextView;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.ViewHolder> {

    private static final String TAG = LanguageAdapter.class.getSimpleName();

    private final LanguagesSelectListener mListener;
    private List<InputMethodSubtype> mItems = new ArrayList<>();
    private List<InputMethodSubtype> mSelectedSubtypes = new ArrayList<>(LanguageManager.MAX_FAVORITE_SUBTYPE_COUNT);

    LanguageAdapter(final LanguagesSelectListener listener) {
        mListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
        Log.d(TAG, "onCreateViewHolder()");
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite_language, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        String logString = String.format(Locale.US, "onBindViewHolder(%d)", position);
        Log.d(TAG, logString);
        InputMethodSubtype subtype = mItems.get(position);

        Context context = holder.itemView.getContext();
        String name = subtype.getDisplayName(context,
                context.getPackageName(),
                context.getApplicationInfo())
                .toString();
        holder.mTvLanguage.setText(name);

        boolean isFavorite = mSelectedSubtypes.stream()
                .map(InputMethodSubtype::getLocale)
                .anyMatch(s ->
                        s.equals(subtype.getLocale())
                );
        holder.mRbLanguage.setChecked(isFavorite);

        holder.mTvLanguage.setOnClickListener(v -> {
                    selectFavoriteSubtype(subtype);
                    mListener.onLanguagesSelect(mSelectedSubtypes);
                    notifyDataSetChanged();
                }
        );
        holder.mRbLanguage.setOnClickListener(v -> {
                    selectFavoriteSubtype(subtype);
                    mListener.onLanguagesSelect(mSelectedSubtypes);
                    notifyDataSetChanged();
                }
        );
    }

    private void selectFavoriteSubtype(final InputMethodSubtype subtype) {
        String logString = String.format(Locale.US, "selectFavoriteSubtype(%s)", subtype.getLocale());
        Log.d(TAG, logString);

        if (mSelectedSubtypes.contains(subtype)) {
            removeLanguage(subtype);
        } else {
            addLanguage(subtype);
        }
    }

    private void removeLanguage(final InputMethodSubtype subtype) {
        if (mSelectedSubtypes.size() > 1) {
            mSelectedSubtypes.remove(subtype);
        } else {
            mListener.onLanguageLimitReached();
        }
    }

    private void addLanguage(final InputMethodSubtype subtype) {
        if (mSelectedSubtypes.size() < LanguageManager.MAX_FAVORITE_SUBTYPE_COUNT) {
            mSelectedSubtypes.add(subtype);
        } else {
            mListener.onLanguageLimitReached();
        }
    }

    @Override
    public int getItemCount() {
        return mItems == null ? 0 : mItems.size();
    }

    void setItems(List<InputMethodSubtype> items) {
        String subtypeLocales = items.stream()
                .map(InputMethodSubtype::getLocale)
                .reduce((s, s2) -> s + "," + s2)
                .orElse("");
        Log.d(TAG, "setItems() => " + subtypeLocales);

        mItems = items;
    }

    void setFavoriteSubtypes(final List<InputMethodSubtype> selectedSubtypes) {
        String subtypeLocales = selectedSubtypes.stream()
                .map(InputMethodSubtype::getLocale)
                .reduce((s, s2) -> s + "," + s2)
                .orElse("");
        Log.d(TAG, "setFavoriteSubtypes() => " + subtypeLocales);

        mSelectedSubtypes = selectedSubtypes.stream()
                .limit(LanguageManager.MAX_FAVORITE_SUBTYPE_COUNT)
                .collect(Collectors.toList());
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final RadioButton mRbLanguage;
        final R1TextView mTvLanguage;

        ViewHolder(View itemView) {
            super(itemView);
            mRbLanguage = itemView.findViewById(R.id.rb_language);
            mTvLanguage = itemView.findViewById(R.id.tv_language);
        }
    }

    interface LanguagesSelectListener {
        void onLanguagesSelect(List<InputMethodSubtype> subtypes);
        void onLanguageLimitReached();
    }
}
