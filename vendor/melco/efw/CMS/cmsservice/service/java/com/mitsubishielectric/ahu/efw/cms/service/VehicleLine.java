package com.mitsubishielectric.ahu.efw.cms.service;

import android.support.annotation.NonNull;
import android.text.TextUtils;
import java.util.Arrays;

/** Supported carline descriptor values VehicleConfig stored value */
public enum VehicleLine {
    DEFAULT(-1, "", "2261", 0xFF),
    FIAT_TORO(0x35, "Toro", "226", 0xFF),
    FIAT_STRADA(0x66, "", "2810", 0xFF),
    FIAT_500BEV(0x69, "", "332", 0xFF),
    FIAT_TIPO(0x5A, "", "356", 0xFF),
    FIAT_DUCATO(0x71, "", "250", 0xFF),
    FIAT_MOBI(0x5C, "", "3410", 0xFF),
    JEEP_RENEGADE(0x58, "", "521", 0xFF),
    JEEP_GRAND_CHEROKEE(0x65, "", "WL", 0xFF),
    JEEP_COMPASS_M1(0x56, "", "M1", 0xFF),
    JEEP_COMPASS_MP(0x5D, "", "MP", 0xFF),
    JEEP_COMPASS_M4(0x62, "", "M4", 0xFF),
    JEEP_COMPASS_M6(0x63, "", "M6", 0xFF),
    JEEP_COMPASS_MV(0x6A, "", "MV", 0xFF),
    FIAT_TORO_MCA(0x35, "Toro MCA", "2261", 0xFF),
    FIAT_B_UV(0x67, "", "363", 0xFF),
    JEEP_D_UV(0x6E, "", "598", 0xFF),
    PROMASTER(0x72, "", "637", 0xFF),
    RAM_1500(0x35, "DT", "DT", 0xFF),
    RAM_1500_25DT(0x7C, "DT", "DT", 0xFF),
    RAM_3500_25HDCC(0x7C, "DT", "DT", 0x82),
    RAM_2500(0x22, "", "DJ", 0xFF),
    RAM_3500(0x1F, "", "D2", 0xFF),
    RAM_3500_DD(0x1F, "", "DD", 0x20),
    RAM_3500_DP(0x1F, "", "DP", 0x21),
    RAM_3500_DF(0x1F, "", "DF", 0x30),
    FIAT_FASTBACK(0x6F, "", "376", 0xFF),
    RAM_CLASSIC(0x1D, "", "DS", 0xFF),
    PACIFICA(0x2D, "", "RU", 0xFF);

    private final int mCarline;
    private final String mModel;
    private final String mCarlineCode;
    private final int mCarlineConfiguration;

    VehicleLine(
            int carline,
            @NonNull String model,
            @NonNull String carlineCode,
            int carlineConfiguration) {
        mCarline = carline;
        mCarlineCode = carlineCode;
        mModel = model;
        mCarlineConfiguration = carlineConfiguration;
    }

    @NonNull
    public final String getCarlineCode() {
        return mCarlineCode;
    }

    @NonNull
    public static VehicleLine findValueBy(byte carline, @NonNull String model, byte carlineConfig) {
        return Arrays.stream(values())
                .filter(v -> v.mCarline == Byte.toUnsignedInt(carline))
                .filter(v -> TextUtils.equals(v.mModel, model) || "".equals(v.mModel))
                .filter(v -> v.mCarlineConfiguration == Byte.toUnsignedInt(carlineConfig))
                .findFirst()
                .orElse(DEFAULT);
    }
}
