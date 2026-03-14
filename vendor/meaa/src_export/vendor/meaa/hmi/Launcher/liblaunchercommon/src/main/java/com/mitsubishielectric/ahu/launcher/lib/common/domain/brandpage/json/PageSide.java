/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public enum PageSide {

    UL("UL", 0), // Up-Left
    UR("UR", 1), // Up-Right
    BL("BL", 2), // Bottom-Left
    BR("BR", 3); // Bottom-Right

    private final String mName;
    private final int mIndex;

    PageSide(final String name, final int index) {
        mName = name;
        mIndex = index;
    }

    public String getName() {
        return mName;
    }

    public int getIndex() {
        return mIndex;
    }

    public static PageSide create(String name) {
        switch (name){
            default:
            case "UL": return UL;
            case "UR": return UR;
            case "BL": return BL;
            case "BR": return BR;
        }
    }
}
