/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

/**
 * Provide a letter picker and its index of CategoryList.
 *
 * <p class="japanese">レターピッカーとインデックスを提供する。
 */
public class SectionIndex {

    private final String mSection;
    private final int mIndex;

    /**
     * Constructor.
     *
     * @param section Section letter
     * @param index Section index
     */
    SectionIndex(String section, int index) {
        mSection = section;
        mIndex = index;
    }

    /**
     * Return Section start position.
     *
     * <p class="japanese">Sectionの開始位置を返却する。
     *
     * @return Section start position. More 1. <span class="japanese">(Sectionの開始位置。1以上。)</span>
     */
    public int getIndex() {
        return mIndex;
    }

    /**
     * Return Section string.
     *
     * <p class="japanese">Section文字を返却する。
     *
     * @return Section string. Not {@code null}. <span class="japanese">(Section文字。非{@code null})</span>
     */
    public String getSection() {
        return mSection;
    }
}
