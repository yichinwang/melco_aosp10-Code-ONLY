/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows.contextualtheme;


import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.preference.PreferenceManager;
import androidx.annotation.NonNull;
import android.text.TextUtils;
import android.view.ViewGroup;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarVideoWindow;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class ContextualThemeAnimationManager extends MeaaStatusBarVideoWindow {

    private static final String TAG = ContextualThemeAnimationManager.class.getSimpleName();
    private static final String DATE_PATTERN = "MM/dd/yyyy";
    private static final String THEME_PLAYED = "theme_played";
    private static final String THEME_PREPARED = "theme_prepared";
    private static final String MARKET_PREF_KEY = "market_pref_key";

    @ContextualTheme.Type
    private int mType;
    private ContextualTheme mCandidateThemeToRun;
    private boolean mIsFeatureSupported;
    private List<ContextualTheme> mThemes;
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mVCCallback;

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final ContextualThemeAnimationManager INSTANCE = new ContextualThemeAnimationManager();
    }

    public static ContextualThemeAnimationManager getInstance() {
        return ContextualThemeAnimationManager.LazyHolder.INSTANCE;
    }

    private ContextualThemeAnimationManager() {
    }

    @Override
    @SuppressLint("ApplySharedPref")
    public void init(@NonNull Context context) {
        mThemes = ThemesParser.initThemes(context);
        mType = context.getResources().getBoolean(R.bool.config_is_north_semisphere_type)
                ? ContextualTheme.TYPE_NORTH
                : ContextualTheme.TYPE_SOUTH;
        mIsFeatureSupported = context.getResources().getBoolean(
                hmi.common.resources.R.bool.config_support_contextual_theme);
        mCandidateThemeToRun = getCandidateTheme();
        mPlatformServicesManager =
                SysUiServiceProvider.getComponent(context, PlatformServicesManager.class);
        mPlatformServicesManager.subscribeVehicleConfigService(mVCCallback = binder -> {
            if (binder != null) {
                VehicleConfigManager.setReaderBinder(binder);
                final VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
                int marketArea = VehicleConfig.getMarketArea(vehicleConfigManager);
                GLog.d(TAG, "market=" + marketArea);
                SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(context);
                sp.edit().putInt(MARKET_PREF_KEY, marketArea).commit();
            }
        });
        super.init(context);
    }

    public void tearDown() {
        if (mPlatformServicesManager != null && mVCCallback != null) {
            mPlatformServicesManager.unsubscribe(mVCCallback);
        }
        mPlatformServicesManager = null;
        mVCCallback = null;
    }

    @Override
    public void onStart(ViewGroup parent, OnCompleteCallback c) {
        mOnCompleteCallback = c;
        mShouldComplete = true;
        if (!shouldRun()) {
            complete();
        } else {
            checkPreparedAnimationValidity();
            super.onStart(parent, c);
        }
    }

    private void checkPreparedAnimationValidity() {
        GLog.d(TAG, "checkPreparedAnimationValidity()");
        ContextualTheme themePrepared = getThemeFromPreferences(THEME_PREPARED);
        if (themePrepared == null | themePrepared != mCandidateThemeToRun) {
            GLog.d(TAG, "checkPreparedAnimationValidity() - invalid");
            ensurePlayerReady();
            release();
            prepareSync();
        } else {
            GLog.d(TAG, "checkPreparedAnimationValidity() - valid");
        }
    }

    @Override
    protected String getTag() {
        return TAG;
    }

    @Override
    protected AssetFileDescriptor getVideoFileAssetFileDescriptor() {
        if (mCandidateThemeToRun == null) {
            GLog.i(TAG, "getVideoFileAssetFileDescriptor null");
            return null;
        }
        return mContext.getResources().openRawResourceFd(mCandidateThemeToRun.getAnimationResId());
    }

    @Override
    protected void complete() {
        saveThemeToPreferences(mCandidateThemeToRun, THEME_PLAYED);
        super.complete();
    }

    @Override
    public void prepareVideoPlayerAsync(OnVideoPlayerPreparedCallback c) {
        super.prepareVideoPlayerAsync(success -> {
            saveThemeToPreferences(mCandidateThemeToRun, THEME_PREPARED);
            GLog.d(TAG, "prepareVideoAssetsAsync() prepared for "
                    + mCandidateThemeToRun.getName());
            c.onPrepared(success);
        });
    }

    @Override
    protected byte[] prepareVideoAssetsSync() {
        byte[] result = super.prepareVideoAssetsSync();
        saveThemeToPreferences(mCandidateThemeToRun, THEME_PREPARED);
        GLog.d(TAG, "prepareVideoAssetsSync() prepared for "
                + mCandidateThemeToRun.getName());
        return result;
    }

    @Override
    public void invalidateAssets() {
        mIsFeatureSupported = mContext.getResources().getBoolean(
                hmi.common.resources.R.bool.config_support_contextual_theme);
        super.invalidateAssets();
    }

    private boolean shouldRun() {
        boolean shouldRun;
        GLog.i(TAG, "shouldRun isFeatureSupported=" + mIsFeatureSupported);
        if (!mIsFeatureSupported) {
            shouldRun = false;
        } else {
            mCandidateThemeToRun = getCandidateTheme();
            ContextualTheme savedTheme = getThemeFromPreferences(THEME_PLAYED);
            shouldRun = savedTheme == null || !savedTheme.equals(mCandidateThemeToRun);
        }
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(mContext);
        if (!sp.contains(MARKET_PREF_KEY)) {
            GLog.i(TAG, "UNKNOWN_MARKET");
        } else {
            if (sp.getInt(MARKET_PREF_KEY, -1) != VCConstants.MarketAreaProxy.LATAM) {
                GLog.i(TAG, "Non-LATAM market - refusing to run");
                shouldRun = false;
            }
        }
        GLog.i(TAG, "shouldRun = " + shouldRun);
        return shouldRun;
    }

    private ContextualTheme getCandidateTheme() {
        final Date currentDate = new Date();
        final long currentDateTime = currentDate.getTime();
        Supplier<Stream<ContextualTheme>> streamSupplier = () -> mThemes.stream();
        //sort the themes from min to max with filtering
        final Comparator<ContextualTheme> comparator = (theme1, theme2) -> {
            long delta1 = currentDateTime - getTime(theme1);
            long delta2 = currentDateTime - getTime(theme2);
            int result = 0;
            if (delta1 > delta2) {
                result = 1;
            } else if (delta1 < delta2) {
                result = -1;
            }
            return result;
        };

        List<ContextualTheme> mThemeSorted = streamSupplier.get().
                sorted(comparator).
                filter(contextualTheme -> contextualTheme.getType() == mType).
                collect(Collectors.toList());

        ContextualTheme candidateThemeToRun;
        ContextualTheme contextualThemeWithMinDelta = mThemeSorted.get(mThemeSorted.size() - 1);
        long candidateDelta = currentDateTime - getTime(contextualThemeWithMinDelta);
        if (candidateDelta < 0) {
            //case when current date in begin of year
            candidateThemeToRun = mThemeSorted.get(0);
        } else {
            candidateThemeToRun = streamSupplier.get().
                    sorted(comparator).
                    filter(contextualTheme -> {
                        long timeTheme = getTime(contextualTheme);
                        long delta = currentDateTime - timeTheme;
                        return delta > 0 && contextualTheme.getType() == mType;
                    }).findFirst().get();
        }
        return candidateThemeToRun;
    }

    private void saveThemeToPreferences(ContextualTheme contextualTheme, String key) {
        if (contextualTheme != null) {
            GLog.d(TAG, "saveThemeToPreferences " + contextualTheme.toString() + " key " + key);
            PreferenceManager.
                    getDefaultSharedPreferences(mContext).edit()
                    .putString(Keys.DATE + key, contextualTheme.getDate())
                    .putInt(Keys.TYPE + key, contextualTheme.getType()).apply();
        } else {
            GLog.d(TAG, "saveThemeToPreferences contextualTheme == null");
        }
    }

    private ContextualTheme getThemeFromPreferences(String key) {
        String date = PreferenceManager.getDefaultSharedPreferences(mContext)
                .getString(Keys.DATE + key, null);
        int type = PreferenceManager.getDefaultSharedPreferences(mContext).
                getInt(Keys.TYPE + key, 0);
        if (TextUtils.isEmpty(date)) {
            return null;
        }
        return findTheme(date, type);
    }

    private long getTime(ContextualTheme contextualTheme) {
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_PATTERN);
        String year = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
        try {
            return formatter.parse(contextualTheme.getDate() + "/" + year).getTime();
        } catch (ParseException e) {
            GLog.w(TAG, "error to parse date " + e.getLocalizedMessage());
        }
        return 0;
    }

    private ContextualTheme findTheme(final String date, int type) {
        return mThemes.stream().
                filter(contextualTheme -> date.equals(contextualTheme.getDate())
                        && contextualTheme.getType() == type).findFirst().get();
    }

    private interface Keys {
        String DATE = "_theme_date_";
        String TYPE = "_theme_type_";
    }
}
