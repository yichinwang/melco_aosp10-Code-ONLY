/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
/**
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.annotation.IntDef;
import android.annotation.LongDef;
import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Parcel;
import android.os.Parcelable;

import java.util.Collections;
import java.util.Set;
import java.util.HashSet;

/**
 * StationList管理クラス
 * <p>
 * StationListの情報を管理するためのクラス<BR>
 * 既存の流用のために残しているのみで原則このクラス単体では使用しない
 */
public final class StationList implements AutoCloseable {

    /** Filter Type PTYCode */
    public static final int FILTER_TYPE_PTYCODE     = 0;
    /** Filter Type EnsembleId */
    public static final int FILTER_TYPE_ENSAMBLEID  = 1;
    /** Filter Type MFN */
    public static final int FILTER_TYPE_MFN         = 2;
    @IntDef(prefix = { "FILTER_TYPE_" }, value = {
        FILTER_TYPE_PTYCODE,
        FILTER_TYPE_ENSAMBLEID,
        FILTER_TYPE_MFN,
    })
    public @interface FilterType {}
    /** Filter Type Min */
    private static final int FILTER_TYPE_MIN    = FILTER_TYPE_PTYCODE;
    /** Filter Type Max */
    private static final int FILTER_TYPE_MAX    = FILTER_TYPE_MFN;

    /** Filter Value OFF */
    public static final long FILTER_VALUE_OFF    = 0;
    /** Filter Value ON */
    public static final long FILTER_VALUE_ON     = 1;
    @LongDef(prefix = { "FILTER_VALUE_" }, value = {
        FILTER_VALUE_OFF,
        FILTER_VALUE_ON,
    })
    public @interface FilterValue {}
    /** Filter Value Min */
    private static final long FILTER_VALUE_MIN    = FILTER_VALUE_OFF;
    /** Filter Value Max */
    private static final long FILTER_VALUE_MAX    = FILTER_VALUE_ON;

    /** StationList */
    private Set<RadioManager.ProgramInfo> mList;

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-StationList-StationList-V01#
     * @param list  [in] StationList
     */
    StationList(@Nullable Set<RadioManager.ProgramInfo> list) {
        if(list == null) {
            mList = Collections.emptySet();
        } else {
            mList = new HashSet<RadioManager.ProgramInfo>(list.size());
            for(RadioManager.ProgramInfo Info : list) {
                mList.add(Info.cloneInstance());
            }
        }
    }

    /**
     * Disables list updates and releases all resources.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-StationList-close-V01#
     */
    public void close() {
        mList.clear();
    }

    /**
     * StationListの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-StationList-getList-V01#
     * @return stationlist
     */
    public Set<RadioManager.ProgramInfo> getList() {

        HashSet<RadioManager.ProgramInfo> list = new HashSet<RadioManager.ProgramInfo>(mList.size());
        for(RadioManager.ProgramInfo Info : mList) {
            list.add(Info.cloneInstance());
        }
        return list;
    }

    /**
     * Filterクラス
     * <p>
     * RadioDBから取得するStationList用フィルタ<BR>
     * AOSPのフィルタクラスとは別物なので注意
     */
    public static final class Filter implements Parcelable {

        /** フィルタ種別({@link FilterType}) */
        private final int mFilterType;
        /** 値 */
        private final long mValue;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Filter-Filter-V01#
         * <p>
         * このコンストラクタに渡された配列はこのオブジェクトによって所有され、後でそれらを変更しま
         * @param filterType    [in] フィルタ種別({@link FilterType})
         * @param value         [in] 値
         */
        public Filter(@FilterType int filterType, long value) {
            mFilterType = filterType;
            mValue = value;
        }

        /**
         * フィルタ種別の取得
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Filter-getFilterType-V01#
         * @return フィルタ種別({@link FilterType})
         */
        public @FilterType int getFilterType() {
            return mFilterType;
        }

        /**
         * 値の取得
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Filter-getValue-V01#
         * @return value
         */
        public long getValue() {
            return mValue;
        }

        /**
         * Parcelを入力とするコンストラクタ
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Filter-Filter-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する
         * @param in Parcel保存データ
         * @throws none
         */
        private Filter(@NonNull Parcel in) {
            mFilterType = in.readInt();
            mValue = in.readLong();
        }

        /**
         * Parcelデータ書き込み
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Filter-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む
         * @param dest      [in] Parcel保存データ
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ
         * @throws none
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mFilterType);
            dest.writeLong(mValue);
        }

        /**
         * オブジェクトの種類返却
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Filter-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する
         * @return 0
         * @throws none
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<Filter> CREATOR = new Parcelable.Creator<Filter>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-StationList-Filter-Creator-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public Filter createFromParcel(Parcel in) {
                return new Filter(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-StationList-Filter-Creator-newArray-V01#
             * @param size  [in] size
             * @return Instance
             */
            public Filter[] newArray(int size) {
                return new Filter[size];
            }
        };
    }

    /**
     * Chunkクラス
     * <p>
     * StationListの更新通知を管理するためのクラス<BR>
     * StationListはサイズが大きいため分割送信可能なように設計されています<BR>
     * ただし実運用上、分割送信されるケースはないと思われる
     * <p>
     * for framework use only
     */
    public static final class Chunk implements Parcelable {
        /** 放送局リストクリア状態フラグ */
        private final boolean mCleared;

        /**
         * 放送局リスト構築完了フラグ
         * <p>
         * このフラグがfalseの場合、まだ継続して通知されることを意味します
         */
        private final boolean mCompleted;

        /** 追加された項目 */
        private final @NonNull Set<RadioManager.ProgramInfo> mAdded;
        /** 更新された項目 */
        private final @NonNull Set<RadioManager.ProgramInfo> mUpdated;
        /** 削除された項目 */
        private final @NonNull Set<ProgramSelector.Identifier> mDeleted;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-Chunk-V01#
         * @param cleared   [in] 放送局リストクリア状態フラグ
         * @param completed [in] 放送局リスト構築完了フラグ
         * @param added     [in] 追加された項目
         * @param updated  [in] 更新された項目
         * @param deleted   [in] 削除された項目
         */
        public Chunk(boolean cleared, boolean completed,
                @Nullable Set<RadioManager.ProgramInfo> added,
                @Nullable Set<RadioManager.ProgramInfo> updated,
                @Nullable Set<ProgramSelector.Identifier> deleted) {
            mCleared = cleared;
            mCompleted = completed;
            mAdded = (added != null) ? added : Collections.emptySet();
            mUpdated = (updated != null) ? updated : Collections.emptySet();
            mDeleted = (deleted != null) ? deleted : Collections.emptySet();
        }

        /**
         * 放送局リストクリア状態フラグの取得
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-isCleared-V01#
         * @return {@code true} クリア
         * {@code false} 未クリア
         */
        public boolean isCleared() {
            return mCleared;
        }

        /**
         * 放送局リスト構築完了フラグの取得
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-isCompleted-V01#
         * @return {@code true} 完了
         * {@code false} 未完了
         */
        public boolean isCompleted() {
            return mCompleted;
        }

        /**
         * Parcelを入力とするコンストラクタ
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-Chunk-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する
         * @param in Parcel保存データ
         */
        private Chunk(@NonNull Parcel in) {
            mCleared = in.readByte() != 0;
            mCompleted = in.readByte() != 0;
            mAdded = RadioUtils.createSetbyParcel(in, RadioManager.ProgramInfo.CREATOR);
            mUpdated = RadioUtils.createSetbyParcel(in, RadioManager.ProgramInfo.CREATOR);
            mDeleted = RadioUtils.createSetbyParcel(in, ProgramSelector.Identifier.CREATOR);
        }

        /**
         * Parcelデータ書き込み
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む
         * @param dest      [in] Parcel保存データ
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ
         * @throws none
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeByte((byte) (mCleared ? 1 : 0));
            dest.writeByte((byte) (mCompleted ? 1 : 0));
            RadioUtils.parcelToSet(dest, mAdded);
            RadioUtils.parcelToSet(dest, mUpdated);
            RadioUtils.parcelToSet(dest, mDeleted);
        }

        /**
         * オブジェクトの種類返却
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する
         * @return 0
         * @throws none
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<Chunk> CREATOR = new Parcelable.Creator<Chunk>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-StationList-Chunk-Creator-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public Chunk createFromParcel(Parcel in) {
                return new Chunk(in);
            }

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-StationList-Chunk-Creator-newArray-V01#
             * @param size  [in] size
             * @return Instance
             */
            public Chunk[] newArray(int size) {
                return new Chunk[size];
            }
        };

        /**
         * リストのサイズが更新されたか？
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-isChangedListSize-V01#
         * <p>
         * @return {@code true} AddedもしくはRemovedにデータは存在する
         * {@code false} AddedもしくはRemovedにデータは存在しない
         */
        public boolean isChangedListSize() {
            if (mAdded != null) {
                if(mAdded.size() >= 1) {
                    return true;
                }
            }
            if (mDeleted != null) {
                if(mDeleted.size() >= 1) {
                    return true;
                }
            }
            return false;
        }

        /**
         * リストの項目が更新されているか？
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-isChangedListItem-V01#
         * <p>
         * @return {@code true} Modifiedにデータは存在する
         * {@code false} Modifiedにデータは存在しない
         */
        public boolean isChangedListItem() {
            if (mUpdated != null) {
                if(mUpdated.size() >= 1) {
                    return true;
                }
            }
            return false;
        }

        /**
         * 追加された項目の取得
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-getAdded-V01#
         * @return 追加された項目
         */
        public @NonNull Set<RadioManager.ProgramInfo> getAdded() {

            HashSet<RadioManager.ProgramInfo> list = new HashSet<>(mAdded.size());
            for(RadioManager.ProgramInfo Info : mAdded) {
                list.add(Info.cloneInstance());
            }
            return list;
        }

        /**
         * 更新された項目の取得
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-getUpdated-V01#
         * @return 更新された項目
         */
        public @NonNull Set<RadioManager.ProgramInfo> getUpdated() {

            HashSet<RadioManager.ProgramInfo> list = new HashSet<>(mUpdated.size());
            for(RadioManager.ProgramInfo Info : mUpdated) {
                list.add(Info.cloneInstance());
            }
            return list;
        }

        /**
         * 削除された項目の取得
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Chunk-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-StationList-Chunk-getDeleted-V01#
         * @return 削除された項目
         */
        public @NonNull Set<ProgramSelector.Identifier> getDeleted() {

            HashSet<ProgramSelector.Identifier> list = new HashSet<>(mDeleted.size());
            for(ProgramSelector.Identifier Info : mDeleted) {
                list.add(Info.cloneInstance());
            }
            return list;
        }
    }

    /**
     * FilterTypeパラメータチェック
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-StationList-checkFilterType-V01#
     * @param value [in] 値({@link FilterType})
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkFilterType(@FilterType int value){
        if((FILTER_TYPE_MIN <= value) && (value <= FILTER_TYPE_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * FilterValueパラメータチェック
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-StationList-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-StationList-checkFilterValue-V01#
     * @param value [in] 値({@link FilterValue})
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkFilterValue(@FilterValue long value){
        if((FILTER_VALUE_MIN <= value) && (value <= FILTER_VALUE_MAX)) {
            return true;
        }
        return false;
    }
}
