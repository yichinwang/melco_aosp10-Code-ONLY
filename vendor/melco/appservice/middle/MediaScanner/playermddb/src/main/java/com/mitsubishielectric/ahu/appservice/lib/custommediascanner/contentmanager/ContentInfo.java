/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import java.util.Objects;

/**
 * Information on a Content.
 */
public class ContentInfo {

    private @ContentKind int mContentKind;
    private boolean mIsExistScannedContent;
    private boolean mIsExistUnScannedContent;

    /**
     * Constructor.
     *
     * @param contentKind Kind of content
     */
    ContentInfo(@ContentKind int contentKind) {
        this.mContentKind = contentKind;
        this.mIsExistScannedContent = false;
        this.mIsExistUnScannedContent = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ContentInfo that = (ContentInfo) o;
        return mContentKind == that.mContentKind
                && mIsExistScannedContent == that.mIsExistScannedContent
                && mIsExistUnScannedContent == that.mIsExistUnScannedContent;
    }

    @Override
    public int hashCode() {
        return Objects.hash(mContentKind, mIsExistScannedContent, mIsExistUnScannedContent);
    }

    @Override
    public String toString() {
        return "ContentInfo{"
                + "mContentKind=" + mContentKind
                + ", mIsExistScannedContent=" + mIsExistScannedContent
                + ", mIsExistUnScannedContent=" + mIsExistUnScannedContent
                + '}';
    }

    /**
     * Return Content class.
     *
     * <p class="japanese">Content種別を返却する。
     *
     * @return Content class. Return and acquire the following parameter of {@link ContentKind}.
     *                          (種別。{@link ContentKind}の内、以下のパラメタを返却し得る。)
     * <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000" style="border-collapse: collapse">
     * <tr><th>{@link ContentKind}<th>Explanation  (説明)</th></tr>
     * <tr><td>{@link ContentKind#FOLDERFILE}</td>
     * <td>Folder content <span class="japanese">(フォルダファイルコンテンツ)</span></td></tr>
     * <tr><td>{@link ContentKind#METADATA}</td>
     * <td>Metadata content <span class="japanese">(メタデータコンテンツ)</span></td></tr>
     * <tr><td>{@link ContentKind#COVERART}</td>
     * <td>CoverArtContent <span class="japanese">(カバーアートコンテンツ)</span></td></tr>
     * </table>
     */
    public int getContentKind() {
        return mContentKind;
    }

    /**
     * Return presence or absence of scanned content.
     *
     * <p class="japanese">スキャン済コンテンツの有無を返却する。
     *
     * @return Presence or absence of scanned content. Presence:{@code true}. Absence:{@code false}.
     * <span class="japanese">(スキャン済コンテンツの有無。有:{@code true}。無:{@code false}。)</span>
     */
    public boolean isExistScannedContent() {
        return mIsExistScannedContent;
    }

    /**
     * Return presence or absence of non-scanned content.
     *
     * <p class="japanese">未スキャンコンテンツの有無を返却する。
     *
     * @return presence or absence of non-scanned content. Presence:{@code true}. Absence:{@code false}.
     * <span class="japanese">(未スキャンコンテンツの有無。有:{@code true}。無:{@code false}。)</span>
     */
    public boolean isExistUnScannedContent() {
        return mIsExistUnScannedContent;
    }

    /**
     * Set whether there is scanned content or not.
     *
     * <p class="japanese">スキャン済みコンテンツの有無を設定する。
     *
     * @param isExistScannedContent Whether there is scanned content
     */
    void setIsExistScannedContent(boolean isExistScannedContent) {
        this.mIsExistScannedContent = isExistScannedContent;
    }

    /**
     * Set whether there is unscanned content or not.
     *
     * <p class="japanese">未スキャンコンテンツの有無を設定する。
     *
     * @param isExistUnScannedContent Whether there is unscanned content
     */
    void setIsExistUnScannedContent(boolean isExistUnScannedContent) {
        this.mIsExistUnScannedContent = isExistUnScannedContent;
    }
}
