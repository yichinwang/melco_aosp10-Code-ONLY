/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.language;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.RemoteException;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodSubtype;

import com.android.inputmethod.latin.RichInputMethodManager;
import com.android.inputmethod.latin.personalaccount.LanguageSource;
import com.android.inputmethod.latin.personalaccount.PersonalAccountManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class LanguageManager {

    private static final String TAG = LanguageManager.class.getSimpleName();

    public static final int MAX_FAVORITE_SUBTYPE_COUNT = 3;
    private static final int INVALID_LANG_CODE = -1;

    private final PersonalAccountManager mPersonalAccountManager;
    private final PersonalAccountManager.AccountChangeListener mAccountChangeListener = new PersonalAccountManager.AccountChangeListener() {
        @Override
        public void onInitialized(final boolean isInitialized) { }

        @Override
        public void onLanguagesLoaded() {
            languagesLoaded();
        }
    };

    private final List<InputMethodSubtype> mSubtypes = new ArrayList<>();

    private LanguageSource mLanguageSource;
    private final List<String> mFavoriteLocaleList = new ArrayList<>();
    private String mCurrentLocale;
    private LanguagesLoadedListener mLanguagesLoadedListener;
    private Context mContext;

    public static LanguageManager getInstance() {
        return InstanceHolder.sInstance;
    }

    private LanguageManager() {
        mPersonalAccountManager = PersonalAccountManager.getInstance();
    }

    public void init(Context context, LanguagesLoadedListener listener) {
        String logString = String.format(Locale.US, "init(%s)", context);
        GLog.d(TAG, logString);

        mContext = context;
        mLanguageSource = new LanguageSource(context);
        PersonalAccountManager.getInstance().init(context);
        mPersonalAccountManager.subscribePersonalAccountListener(mAccountChangeListener);
        mLanguagesLoadedListener = listener;
    }

    public void deInit() {
        GLog.d(TAG, "deInit()");

        PersonalAccountManager.getInstance().deInit();
        mPersonalAccountManager.unsubscribePersonalAccountListener(mAccountChangeListener);
        mLanguagesLoadedListener = null;
        mContext = null;
    }

    public List<InputMethodSubtype> getAvailableSubtypes() {
        return mSubtypes;
    }

    public List<InputMethodSubtype> getFavoriteSubtypes() {
        GLog.d(TAG, "getFavoriteSubtypes() mFavoriteLocaleList: " + mFavoriteLocaleList);
        List<InputMethodSubtype> result = new ArrayList<>();
        if (mFavoriteLocaleList.isEmpty()) {
            if (mCurrentLocale != null) {
                mFavoriteLocaleList.add(mCurrentLocale);
            } else {
                InputMethodSubtype currentSubtype = RichInputMethodManager.getInstance()
                        .getCurrentSubtype().getRawSubtype();
                mFavoriteLocaleList.add(currentSubtype.getLocale());
            }
        }
        mFavoriteLocaleList.stream()
                .limit(MAX_FAVORITE_SUBTYPE_COUNT)
                .forEachOrdered(locale ->
                        mSubtypes.stream()
                                .filter(inputMethodSubtype -> inputMethodSubtype.getLocale().equals(locale))
                                .findFirst()
                                .ifPresent(result::add));

        String subtypeLocales = result.stream()
                .map(InputMethodSubtype::getLocale)
                .reduce((s, s2) -> s + "," + s2)
                .orElse("");
        GLog.d(TAG, "getFavoriteSubtypes() => " + subtypeLocales);

        if (result.isEmpty() && !mSubtypes.isEmpty()) {
            result.add(mSubtypes.get(0));
        }
        return result;
    }

    public InputMethodSubtype getNextFavoriteSubtype(InputMethodSubtype currentSubtype) {
        int currentIndex = mFavoriteLocaleList.indexOf(currentSubtype.getLocale());
        int nextIndex = (currentIndex + 1) % mFavoriteLocaleList.size();

        InputMethodSubtype result;
        if (nextIndex < mFavoriteLocaleList.size()) {
            String nextLocale = mFavoriteLocaleList.get(nextIndex);
            result = mSubtypes.stream()
                    .filter(inputMethodSubtype -> inputMethodSubtype.getLocale().equals(nextLocale))
                    .findFirst()
                    .orElse(currentSubtype);
        } else {
            result = currentSubtype;
        }

        String logString = String.format(Locale.US, "getNextFavoriteSubtype(%s) => %s",
                currentSubtype.getLocale(), result.getLocale());
        GLog.d(TAG, logString);

        return result;
    }

    public void saveFavoriteSubtypes(final List<InputMethodSubtype> favoriteSubtypes) {
        mFavoriteLocaleList.clear();
        mFavoriteLocaleList.addAll(favoriteSubtypes.stream()
                .filter(Objects::nonNull)
                .map(InputMethodSubtype::getLocale)
                .collect(Collectors.toList()));

        String logString = String.format(Locale.US, "saveFavoriteSubtypes(%s)",
                String.join(",", mFavoriteLocaleList));
        GLog.d(TAG, logString);

        mLanguageSource.saveLocales(mFavoriteLocaleList);

        if (!mFavoriteLocaleList.contains(mCurrentLocale)) {
            mLanguagesLoadedListener.onLanguagesLoaded(favoriteSubtypes.get(0));
        }
    }

    public void saveCurrentLocale(String currentLocale) {
        mCurrentLocale = currentLocale;
        if (mPersonalAccountManager.isInitialized()) {
            mLanguageSource.saveCurrentLocale(currentLocale);
        } else {
            GLog.d(TAG, "saveCurrentLocale() PA is not initialized. Skip");
        }
        checkFavoriteLocales();
    }

    private void checkFavoriteLocales() {
        if (!mFavoriteLocaleList.contains(mCurrentLocale) && mCurrentLocale != null) {
            if (getSubtypeByCurrentLocale() == null) {
                GLog.d(TAG, "checkFavoriteLocales() Current locale is not available."
                        + " mCurrentLocale: " + mCurrentLocale);
                return;
            }
            if (mFavoriteLocaleList.size() >= MAX_FAVORITE_SUBTYPE_COUNT) {
                mFavoriteLocaleList.remove(MAX_FAVORITE_SUBTYPE_COUNT - 1);
            }
            mFavoriteLocaleList.add(mCurrentLocale);
            mLanguageSource.saveLocales(mFavoriteLocaleList);
        }
    }

    public InputMethodSubtype getSubtypeByCurrentLocale() {
        if (mCurrentLocale != null) {
            return getSubtypeByLocaleString(mCurrentLocale);
        }
        return null;
    }

    public InputMethodSubtype getSubtypeByLocale(Locale locale) {
        GLog.d(TAG, "getSubtypeByLocale() locale: " + locale);
        InputMethodSubtype result = getSubtypeByLocaleString(locale.toString());

        if (result == null) {
            for (InputMethodSubtype subtype : mSubtypes) {
                if (subtype.getLocale().equals(locale.getLanguage())) {
                    result = subtype;
                    break;
                }
            }
        }
        return result;
    }

    private InputMethodSubtype getSubtypeByLocaleString(String locale) {
        for (InputMethodSubtype subtype : mSubtypes) {
            if (subtype.getLocale().equals(locale)) {
                return subtype;
            }
        }
        return null;
    }

    private void languagesLoaded() {
        GLog.d(TAG, "onLanguagesLoaded()");

        try {
            int[] basicVehicleLanguages = mPersonalAccountManager.getPersonalAccountVehicleInterface().getTextLanguagetSet();
            int[] additionalVehicleLanguages = mPersonalAccountManager.getPersonalAccountVehicleInterface().getAdditionalLanguagetSet();

            GLog.d(TAG, "basicVehicleLanguages: " + Arrays.toString(basicVehicleLanguages));
            GLog.d(TAG, "additionalVehicleLanguages: " + Arrays.toString(additionalVehicleLanguages));
            if (basicVehicleLanguages.length == 0) {
                GLog.d(TAG, "onLanguagesLoaded() vehicleLanguages list is empty");
                return;
            }

            int[] vehicleLanguages = new int[basicVehicleLanguages.length + additionalVehicleLanguages.length];
            System.arraycopy(basicVehicleLanguages, 0, vehicleLanguages, 0, basicVehicleLanguages.length);
            System.arraycopy(additionalVehicleLanguages, 0, vehicleLanguages, basicVehicleLanguages.length, additionalVehicleLanguages.length);

            List<InputMethodSubtype> subtypes = getFullSubtypesList();

            mSubtypes.clear();
            Arrays.stream(vehicleLanguages)
                    .filter(langCode -> langCode != INVALID_LANG_CODE)
                    .mapToObj(Language::createFromAtlantisId)
                    .forEach(systemLanguage -> {
                        subtypes.stream()
                                .filter(inputMethodSubtype -> {
                                    return systemLanguage.getLocale().equals(inputMethodSubtype.getLocale());
                                })
                                .findFirst()
                                .ifPresent(mSubtypes::add);
                    });

            String subtypeLocales = mSubtypes.stream()
                    .map(InputMethodSubtype::getLocale)
                    .reduce((s, s2) -> s + "," + s2)
                    .orElse("");
            GLog.d(TAG, "onLanguagesLoaded: mSubtypes.size() = " + mSubtypes.size());
            GLog.d(TAG, "onLanguagesLoaded: mSubtypes => " + subtypeLocales);

            String vehicleLanguagesString = Stream.of(vehicleLanguages)
                    .map(String::valueOf)
                    .reduce((s, s2) -> s + "," + s2)
                    .orElse("");
            GLog.d(TAG, "onLanguagesLoaded: vehicleLanguages.length = " + vehicleLanguages.length);
            GLog.d(TAG, "onLanguagesLoaded: vehicleLanguages => " + vehicleLanguagesString);

            mCurrentLocale = mLanguageSource.loadCurrentLocale();
            InputMethodSubtype loadedSubtype = getSubtypeByCurrentLocale();
            if (loadedSubtype == null) {
                GLog.d(TAG, "onLanguagesLoaded: Try to load subtype using system locale");
                Locale locale = mContext.getResources().getConfiguration().locale;
                loadedSubtype = getSubtypeByLocale(locale);
            }
            if (loadedSubtype != null) {
                GLog.d(TAG, "onLanguagesLoaded: loadedSubtype: " + loadedSubtype.getLocale());
                mLanguagesLoadedListener.onLanguagesLoaded(loadedSubtype);
            } else {
                GLog.d(TAG, "onLanguagesLoaded: Use subtype from RichInputMethodManager");
                loadedSubtype = RichInputMethodManager.getInstance().getCurrentSubtype().getRawSubtype();
            }

            mFavoriteLocaleList.clear();
            List<String> favoriteLocale = new ArrayList<>(mLanguageSource.loadLocales());
            favoriteLocale.stream()
                    .filter(locale -> getSubtypeByLocaleString(locale) != null)
                    .forEach(mFavoriteLocaleList::add);
            if (mFavoriteLocaleList.isEmpty()) {
                mFavoriteLocaleList.add(loadedSubtype.getLocale());
                mLanguageSource.saveLocales(mFavoriteLocaleList);
            } else if (favoriteLocale.size() != mFavoriteLocaleList.size()) {
                mLanguageSource.saveLocales(mFavoriteLocaleList);
            }
        } catch (RemoteException remoteException) {
            GLog.d(TAG, "onLanguagesLoaded: remoteException = " + remoteException.getMessage());
        }
    }

    private List<InputMethodSubtype> getFullSubtypesList() {
        RichInputMethodManager inputMethodManager = RichInputMethodManager.getInstance();
        List<InputMethodSubtype> fullSubtypeList = new ArrayList<>();
        InputMethodInfo inputMethod = inputMethodManager.getInputMethodInfoOfThisIme();
        for (int i = 0; i < inputMethod.getSubtypeCount(); i++) {
            fullSubtypeList.add(inputMethod.getSubtypeAt(i));
        }

        String subtypeLocales = fullSubtypeList.stream()
                .map(InputMethodSubtype::getLocale)
                .reduce((s, s2) -> s + "," + s2)
                .orElse("");
        GLog.d(TAG, "getFullSubtypesList => " + subtypeLocales);

        return fullSubtypeList;
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final LanguageManager sInstance = new LanguageManager();
    }

    public interface LanguagesLoadedListener {
        void onLanguagesLoaded(InputMethodSubtype loadedSubtype);
    }
}
