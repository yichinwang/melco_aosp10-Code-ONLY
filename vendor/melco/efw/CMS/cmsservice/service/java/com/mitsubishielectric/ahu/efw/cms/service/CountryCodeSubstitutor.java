/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.cms.service;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CountryCodeSubstitutorEnum.CREATE_DIRECTORIES;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CountryCodeSubstitutorEnum.REMOVE_SUBSTITUTE_COUNTRY_CODE_TABLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CountryCodeSubstitutorEnum.UPDATE_SUBSTITUTED_COUNTRY_CODE_TABLE_FOR_BAND;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.COUNTRY_CODE_SUBSTITUTOR;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.FW_TESTMODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.COUNTRY_CODE_TABLE_ROOT_PATH_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUBSTITUTE_COUNTRY_CODE_TABLE_NAME;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class CountryCodeSubstitutor {
    private static final LogdogCMS mLogdog = new LogdogCMSImpl(COUNTRY_CODE_SUBSTITUTOR);
    private final ConnectionManagementService mContext;

    public CountryCodeSubstitutor(@NonNull ConnectionManagementService service) {
        mContext = service;
    }

    public int updateSubstitutedCountryCodeTableForBand(int band) {
        mLogdog.m(UPDATE_SUBSTITUTED_COUNTRY_CODE_TABLE_FOR_BAND, band);
        int result = FAILURE_STATUS;
        removeSubstituteCountryCodeTable();
        List<CountryCodeRecord> originalTable = getOriginalTable();
        String file =
                band <= 0
                        ? convertToTable(originalTable)
                        : convertToTableAndUpdateChannels(band, originalTable);

        String path =
                mContext.getSharedPreferences()
                        .getString(
                                COUNTRY_CODE_TABLE_ROOT_PATH_KEY,
                                DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH);
        if (createDirectories(path)) {
            try (FileOutputStream substituteFile =
                    new FileOutputStream(path + SUBSTITUTE_COUNTRY_CODE_TABLE_NAME)) {
                substituteFile.write(file.getBytes());
                mContext.setSystemProperty(FW_TESTMODE, Boolean.toString(band > 0));
                result = SUCCESS_STATUS;
            } catch (Exception e) {
                mLogdog.w(UPDATE_SUBSTITUTED_COUNTRY_CODE_TABLE_FOR_BAND, e.getMessage());
            }

        } else {
            mLogdog.w(
                    UPDATE_SUBSTITUTED_COUNTRY_CODE_TABLE_FOR_BAND,
                    "create directories " + "by path:" + path + " failed");
        }

        mLogdog.i(UPDATE_SUBSTITUTED_COUNTRY_CODE_TABLE_FOR_BAND, result);
        return result;
    }

    private static boolean createDirectories(@NonNull String path) {
        mLogdog.m(CREATE_DIRECTORIES, path);
        boolean result = false;
        try {
            Files.createDirectories(Paths.get(path));
            result = true;
        } catch (IOException e) {
            mLogdog.w(CREATE_DIRECTORIES, e.getMessage());
        }
        return result;
    }

    @NonNull
    public static String convertToTableAndUpdateChannels(
            int band, @NonNull List<CountryCodeRecord> originalTable) {
        return originalTable.stream()
                .map(r -> updateChannels(band, r))
                .map(CountryCodeSubstitutor::toString)
                .collect(Collectors.joining("\n"));
    }

    @NonNull
    public static String convertToTable(@NonNull List<CountryCodeRecord> originalTable) {
        return originalTable.stream()
                .map(CountryCodeSubstitutor::toString)
                .collect(Collectors.joining("\n"));
    }

    @NonNull
    private static String toString(@NonNull CountryCodeRecord r) {
        List<String> values =
                Arrays.asList(
                        Integer.toString(r.getId()),
                        r.getISO(),
                        Integer.toString(r.getAndroidAutoBand()),
                        Integer.toString(r.getCarPlayBand()),
                        Integer.toString(r.getAndroidAutoBand2_4()),
                        Integer.toString(r.getCarPlayBand2_4()),
                        r.getComment());
        return String.join(",", values);
    }

    @NonNull
    private List<CountryCodeRecord> getOriginalTable() {
        List<CountryCodeRecord> result;
        try {
            result = Objects.requireNonNull(mContext.getOriginalCountryCodeTable()).readTable();
        } catch (IOException e) {
            result = Collections.emptyList();
        }
        return result;
    }

    @NonNull
    private static CountryCodeRecord updateChannels(int band, @NonNull CountryCodeRecord row) {
        int cp24 = -1, cp = -1, aa24 = -1, aa = -1;
        if (band < 31) {
            cp24 = aa24 = band;
        } else {
            cp = aa = band;
        }
        return new CountryCodeRecord(
                row.getId(), row.getISO(), aa, cp, aa24, cp24, row.getComment());
    }

    private void removeSubstituteCountryCodeTable() {
        mLogdog.m(REMOVE_SUBSTITUTE_COUNTRY_CODE_TABLE);
        String path =
                mContext.getSharedPreferences()
                        .getString(
                                COUNTRY_CODE_TABLE_ROOT_PATH_KEY,
                                DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH);
        File countryCodeTableFile = new File(path + SUBSTITUTE_COUNTRY_CODE_TABLE_NAME);
        if (countryCodeTableFile.exists()) {
            try {
                Files.delete(Paths.get(path + SUBSTITUTE_COUNTRY_CODE_TABLE_NAME));
            } catch (IOException e) {
                mLogdog.w(REMOVE_SUBSTITUTE_COUNTRY_CODE_TABLE, e.getMessage());
            }
        } else {
            mLogdog.w(REMOVE_SUBSTITUTE_COUNTRY_CODE_TABLE.ordinal(), "file was not found");
        }
    }
}
