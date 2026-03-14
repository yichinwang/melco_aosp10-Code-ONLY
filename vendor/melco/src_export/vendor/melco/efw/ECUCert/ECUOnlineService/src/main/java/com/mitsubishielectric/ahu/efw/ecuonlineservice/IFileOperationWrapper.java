/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ecuonlineservice;

interface IFileOperationWrapper {

    /*
     * Check if file exist on file system
     *
     * @return true if file exist
     */
    boolean exists();

    /*
     * Read data frome file
     *
     * @return content as string
     */
    String readData();

    /*
     * Read integer value from file
     *
     * @return integer value
     */
    int readInt();

    /*
     * Write integer value to file
     *
     * @return operation result
     */
    boolean writeInt(int value);
}
