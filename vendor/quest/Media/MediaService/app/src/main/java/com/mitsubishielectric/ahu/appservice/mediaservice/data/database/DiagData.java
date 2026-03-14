/**
 * @file        DiagData.java
 * @brief       DiagData defines entity and columns related to DB
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jimmy Venattu
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

/**
 * @brief DiagData defines columns related to DB
 */
public class DiagData {

    /**
     * Constant to indicate default value
     */
    private static final int DEFAULT_VALUE = 0;

    /**
     * Constant to indicate default value
     */
    private static final float DEFAULT_ELAPSED_TIME_VALUE = 0;

    /**
     * Member variable for source type
     */
    protected int mSourceType;

    /**
     * Member variable for ElapsedTime
     */
    protected float mElapsedTime;

    /**
     * Member variable for MemoryCount
     */
    protected int mMemoryInsertions;

    /**
     * Member variable for IndexingCount
     */
    protected int mIndexingCount;


    /**
     * @brief Public constructor for DiagData
     * @param sourceType : Source Type
     * @param elapsedTime : Elapsed Time to set
     * @param memoryInsertions : Memory Count to set
     * @param indexingCount : Indexing Count to set
     */
    public DiagData(int sourceType, float elapsedTime, int memoryInsertions, int indexingCount) {
        mSourceType = sourceType;
        mElapsedTime = elapsedTime;
        mMemoryInsertions = memoryInsertions;
        mIndexingCount = indexingCount;
    }

    /**
     * @brief Public constructor for DiagData
     * @param sourceType : Source Type
     */
    public DiagData(int sourceType) {
        mSourceType = sourceType;
        mElapsedTime = DEFAULT_ELAPSED_TIME_VALUE;
        mMemoryInsertions = DEFAULT_VALUE;
        mIndexingCount = DEFAULT_VALUE;
    }

    /**
     * @brief Method to get Port Number
     * @return int : Source Type
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * @brief Method to set Source Type
     * @param sourceType : Source Type to be set
     */
    public void setSourceType(int sourceType) {
        mSourceType = sourceType;
    }

    /**
     * @brief Method to get Elapsed Time
     * @return int : Elapsed Time
     */
    public float getElapsedTime() {
        return mElapsedTime;
    }

    /**
     * @brief Method to set Elapsed Time
     * @param elapsedTime : Elapsed Time to be set
     */
    public void setElapsedTime(float elapsedTime) {
        mElapsedTime = elapsedTime;
    }

    /**
     * @brief Method to get Memory Count
     * @return int : Memory Count
     */
    public int getMemoryCount() {
        return mMemoryInsertions;
    }

    /**
     * @brief Method to set Memory Insertions
     * @param memoryInsertions : Memory Insertions to be set
     */
    public void setMemoryInsertion(int memoryInsertions) {
        mMemoryInsertions = memoryInsertions;
    }

    /**
     * @brief Method to get Indexing Count
     * @return int : Indexing Count
     */
    public int getIndexingCount() {
        return mIndexingCount;
    }

    /**
     * @brief Method to set Indexing Count
     * @param indexingCount : Indexing Count to be set
     */
    public void setIndexingCount(int indexingCount) {
        mIndexingCount = indexingCount;
    }

    /**
     * @brief Method to clear the source state data
     */
    public void clear() {
        mSourceType = DEFAULT_VALUE;
        mElapsedTime = DEFAULT_ELAPSED_TIME_VALUE;
        mMemoryInsertions = DEFAULT_VALUE;
        mIndexingCount = DEFAULT_VALUE;
    }
}
