/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import java.util.Objects;

/**
 * Provides information on scan status.
 *
 * <p class="japanese">スキャン状態に関する情報を提供する。
 */
public class ScanInfo {
    private boolean mIsMddbSizeLimitReached;
    private boolean mIsContentNumLimitReached;
    private boolean mIsMddbError;
    private @ScanStatus int mScanStatus;

    /**
     * Constructor.
     */
    ScanInfo() {
        this.mScanStatus = ScanStatus.UNEXECUTE;
        this.mIsMddbSizeLimitReached = false;
        this.mIsContentNumLimitReached = false;
        this.mIsMddbError = false;
    }

    /**
     * Constructor.
     *
     * @param scanStatus Scan status
     * @param isMddbSizeLimitReached Whether or not the DB size limit has been reached
     * @param isContentNumLimitReached Whether or not the limit of the number of contents has been reached
     * @param isMddbError Whether a DB error occurred
     */
    ScanInfo(@ScanStatus int scanStatus,
             boolean isMddbSizeLimitReached,
             boolean isContentNumLimitReached,
             boolean isMddbError) {
        this.mScanStatus = scanStatus;
        this.mIsMddbSizeLimitReached = isMddbSizeLimitReached;
        this.mIsContentNumLimitReached = isContentNumLimitReached;
        this.mIsMddbError = isMddbError;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ScanInfo scanInfo = (ScanInfo) o;
        return mIsMddbSizeLimitReached == scanInfo.mIsMddbSizeLimitReached
                && mIsContentNumLimitReached == scanInfo.mIsContentNumLimitReached
                && mIsMddbError == scanInfo.mIsMddbError
                && mScanStatus == scanInfo.mScanStatus;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {

        return Objects.hash(mIsMddbSizeLimitReached, mIsContentNumLimitReached, mIsMddbError, mScanStatus);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "ScanInfo{"
                + "mIsMddbSizeLimitReached=" + mIsMddbSizeLimitReached
                + ", mIsContentNumLimitReached=" + mIsContentNumLimitReached
                + ", mIsMddbError=" + mIsMddbError
                + ", mScanStatus=" + mScanStatus
                + '}';
    }

    /**
     * Return whether total capacity of MDDB and CoverArt exceeds the maximum value of regulations or not.
     *
     * <p class="japanese">MDDBとカバーアートの総容量が、規定の最大値を超過したかどうかを返却する。
     *
     * @return presence or absence of exceeding the maximum capacity. Presence:{@code true}. Absence:{@code true}.
     * <span class="japanese">(最大容量超過の有無。有:{@code true}。無:{@code false}。)</span>
     */
    public boolean isMddbSizeLimitReached() {
        return mIsMddbSizeLimitReached;
    }

    /**
     * Return whether the number of Scanned music contents exceed the maximum number per 1 Volume.
     *
     * <p class="japanese">Scan済みの音楽コンテンツ数が、1Volume当たりの最大数を超過したかどうかを返却する。
     *
     * @return presence or absence of exceeding the maximum music content number per 1 Volume. Presence{@code true}.
     *          Absence{@code false}.
     * <span class="japanese">(1Volume当たり最大音楽コンテンツ数超過の有無。有:{@code true}。無:{@code false}。)</span>
     */
    public boolean isContentNumLimitReached() {
        return mIsContentNumLimitReached;
    }

    /**
     * Return presence or absence of error occurrence by DB access error.
     *
     * <p class="japanese">DBアクセスエラーによるエラー発生の有無を返却する。
     *
     * @return presence or absence of DB access error. Presence:{@code true}. Absence:{@code false}.
     * <span class="japanese">(DBアクセスエラーの有無。有:{@code true}。無:{@code false}。)</span>
     */
    public boolean isMddbError() {
        return mIsMddbError;
    }

    /**
     * Return ScanStatus.
     *
     * <p class="japanese">ScanStatusを返却する。
     *
     * @return ScanStatus. Parameter which can be returned is as below of {@link ScanStatus}.
     * <span class="japanese">(ScanStatus。返却され得るパラメータは{@link ScanStatus}の内、以下の通りである。)</span>
     * <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000" style="border-collapse: collapse">
     * <tr><th>{@link ScanStatus}<th>Explanation  <span class="japanese">(説明)</span></th></tr>
     * <tr><td>{@link ScanStatus#UNEXECUTE}</td><td>Non-scan  <span class="japanese">(未スキャン)</span></td></tr>
     * <tr><td>{@link ScanStatus#FOLDEFFILE}</td>
     * <td>In Scanning FolderFile  <span class="japanese">(フォルダファイルのスキャン中)</span></td></tr>
     * <tr><td>{@link ScanStatus#METADATA}</td>
     * <td>In scanning Metadata  <span class="japanese">(メタデータのスキャン中)</span></td></tr>
     * <tr><td>{@link ScanStatus#COVERART}</td>
     * <td>In scanning CoverArt  <span class="japanese">(カバーアートのスキャン中)</span></td></tr>
     * <tr><td>{@link ScanStatus#COMPLETE}</td>
     * <td>Finished scanning  <span class="japanese">(スキャン完了)</span></td></tr>
     * <tr><td>{@link ScanStatus#PENDING}</td>
     * <td>Interruption by changing scan target  <span class="japanese">(スキャン対象変更による中断)</span></td></tr>
     * </table>
     */
    @ScanStatus
    public int getScanStatus() {
        return mScanStatus;
    }

    void setScanStatus(int scanStatus) {
        this.mScanStatus = scanStatus;
    }

    void setIsMddbSizeLimitReached(boolean isMddbSizeLimitReached) {
        this.mIsMddbSizeLimitReached = isMddbSizeLimitReached;
    }

    void setIsContentNumLimitReached(boolean isContentNumLimitReached) {
        this.mIsContentNumLimitReached = isContentNumLimitReached;
    }

    void setIsMddbError(boolean isMddbError) {
        this.mIsMddbError = isMddbError;
    }
}
