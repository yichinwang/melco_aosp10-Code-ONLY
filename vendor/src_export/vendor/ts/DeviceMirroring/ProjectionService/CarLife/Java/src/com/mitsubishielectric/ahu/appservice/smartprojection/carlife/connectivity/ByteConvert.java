///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    ByteConvert.java
/// @brief   The ByteConvert utils.
/// @details The ByteConvert utils.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-10
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-10                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity;

/**
 * ByteConvert utils.
 */
class ByteConvert {
    private static final int ONE_BYTE_FF = 0xff;

    private static final int FIRST_BYTE = 0;
    private static final int SECOND_BYTE = 1;
    private static final int THIRD_BYTE = 2;
    private static final int FOURTH_BYTE = 3;

    private static final int SHIFT_8_BIT = 8;
    private static final int SHIFT_16_BIT = 16;
    private static final int SHIFT_24_BIT = 24;

    private static final int BYTE_LENGTH = 4;

    /**
     * convert int to network byte order byte[].
     *
     * @param n the int value to be converted
     * @return byte[]
     */
    protected static byte[] intToBytes(int n) {
        byte[] result = new byte[BYTE_LENGTH];
        result[FOURTH_BYTE] = (byte) (n & ONE_BYTE_FF);
        result[THIRD_BYTE] = (byte) (n >> SHIFT_8_BIT & ONE_BYTE_FF);
        result[SECOND_BYTE] = (byte) (n >> SHIFT_16_BIT & ONE_BYTE_FF);
        result[FIRST_BYTE] = (byte) (n >> SHIFT_24_BIT & ONE_BYTE_FF);
        return result;
    }

    /**
     * convert network byte order byte array to int.
     *
     * @param source the byte array to be converted
     * @return the int result
     */
    protected static int bytesToInt(byte[] source) {
        return source[FOURTH_BYTE] & ONE_BYTE_FF
               | (source[THIRD_BYTE] & ONE_BYTE_FF) << SHIFT_8_BIT
               | (source[SECOND_BYTE] & ONE_BYTE_FF) << SHIFT_16_BIT
               | (source[FIRST_BYTE] & ONE_BYTE_FF) << SHIFT_24_BIT;
    }

    /**
     * bytesToInt.
     *
     * @param firstByte  firstByte
     * @param secondByte secondByte
     * @param thirdByte  thirdByte
     * @param fourthByte fourthByte
     * @return the int result
     */
    protected static int bytesToInt(byte firstByte,byte secondByte,byte thirdByte,byte fourthByte) {
        return fourthByte & ONE_BYTE_FF
               | (thirdByte & ONE_BYTE_FF) << SHIFT_8_BIT
               | (secondByte & ONE_BYTE_FF) << SHIFT_16_BIT
               | (firstByte & ONE_BYTE_FF) << SHIFT_24_BIT;
    }

    /**
     * convert network byte order byte array to short.
     *
     * @param source the byte array to be converted
     * @return the short result
     */
    protected static short bytesToShort(byte[] source) {
        return (short) (source[SECOND_BYTE] & ONE_BYTE_FF
                        | (source[FIRST_BYTE] & ONE_BYTE_FF) << SHIFT_8_BIT);
    }

}