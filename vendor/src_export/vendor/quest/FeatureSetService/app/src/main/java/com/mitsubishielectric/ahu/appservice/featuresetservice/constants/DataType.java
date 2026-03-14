package com.mitsubishielectric.ahu.appservice.featuresetservice.constants;

/**
 * @author Suhail KK
 * @file DataType.java
 * @brief Enumerator defining the return type for the feature type.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
   ALL RIGHTS RESERVED
 */
public enum DataType {
    /**
     * Feature set data-type constants.
     */
    BOOLEAN(0),
    INT(1),
    FLOAT(2);
    /**
     * Variable to store feature datatype Id.
     */
    private int mDataTypeId;

    /**
     * @param id : return-type for corresponding feature type
     * @brief Enumerator constructor
     */
    DataType(int id) {
        this.mDataTypeId = id;
    }

    /**
     * @return integer : return type
     * @brief Get return-type based on feature type.
     */
    public int getDataTypeId() {
        return this.mDataTypeId;
    }
}
