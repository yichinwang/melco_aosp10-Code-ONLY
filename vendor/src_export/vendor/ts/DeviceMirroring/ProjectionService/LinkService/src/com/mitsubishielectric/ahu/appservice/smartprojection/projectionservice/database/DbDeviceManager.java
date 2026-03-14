///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DbDeviceManager.java
/// @brief   The device db manager class.
/// @details The device db manager class.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-14
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-14                 bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.database;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.hardware.usb.UsbDevice;
import android.os.Parcelable;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DatabaseOpenHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;



/**
 * The device db manager class.
 */
public class DbDeviceManager {

    private static final String TAG = "DbDeviceManager";

    /**
     * Construcion method.
     */
    private DbDeviceManager() {

    }


    /**
     * Returns the single instance of DbDeviceManager.
     *
     * @return DbDeviceManager object.
     */
    public static DbDeviceManager getInstance() {
        return DbDeviceManagerInner.mDbDeviceManager;
    }


    /**
     * Static inner class.
     */
    public static class DbDeviceManagerInner {
        /**
         * DbDeviceManager object.
         */
        public static DbDeviceManager mDbDeviceManager = new DbDeviceManager();
    }


    /**
     * Returns the sql of create device table.
     *
     * @return the sql of create device table.
     */
    public String getCreateTableSql() {

        StringBuffer sql = new StringBuffer();
        sql.append("create table if not exists ").append(DbDeviceInfo.TABLE_NAME)
                .append(" ( ")
                .append(DbDeviceInfo.COLUMN_USB_DEVICE_UUID).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_TEXT).append(" primary key ,")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_MODE).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_INTEGER).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_STATUS).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_INTEGER).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_LINKTYPE).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_INTEGER).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_NAME).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_TEXT).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_MANFACTURER_NAME).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_TEXT).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_PRODUCT_NAME).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_TEXT).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_VERSION).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_TEXT).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_SERIAL_NUMBER).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_TEXT).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_VENDOR_ID).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_INTEGER).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE_PRODUCT_ID).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_INTEGER).append(",")

                .append(DbDeviceInfo.COLUMN_BT_ADDRESS).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_TEXT).append(",")

                .append(DbDeviceInfo.COLUMN_USB_DEVICE).append(" ")
                .append(DatabaseOpenHelper.COLUMN_TYPE_BLOB).append(" ")

                .append(" ) ");


        return sql.toString();
    }

    /**
     * Create device table .
     *
     * @return true:create table successful,false:create table failed.
     */
    public boolean createTable(SQLiteDatabase sqLiteDatabase) {
        boolean isCreated = false;
        if (sqLiteDatabase != null) {
            String sql = getCreateTableSql();
            LogUtil.info(TAG, "Create table " + DbDeviceInfo.TABLE_NAME + " sql:" + sql);
            try {
                sqLiteDatabase.execSQL(sql);
                isCreated = true;
            } catch (Exception ex) {
                isCreated = false;
                LogUtil.error(TAG, "Create table " + DbDeviceInfo.TABLE_NAME + " failed.");
            } finally {

            }
        }

        return isCreated;
    }


    /**
     * Save device list into database.
     *
     * @param sqLiteDatabase   SQLiteDatabase object.
     * @param dbDeviceInfoList DbDeviceInfo list object.
     * @return true:insert successfully,false:insert failed.
     */
    public boolean saveDeviceList(SQLiteDatabase sqLiteDatabase,
                                  List<DbDeviceInfo> dbDeviceInfoList) {
        boolean isSave = false;
        if (sqLiteDatabase != null && dbDeviceInfoList != null && !dbDeviceInfoList.isEmpty()) {
            try {
                sqLiteDatabase.beginTransaction();
                int size = dbDeviceInfoList.size();
                for (int i = 0; i < size; i++) {
                    DbDeviceInfo dbDeviceInfo = dbDeviceInfoList.get(i);
                    if (dbDeviceInfo != null) {
                        save(sqLiteDatabase, dbDeviceInfo);
                    }
                }
                isSave = true;
            } catch (Exception ex) {
                isSave = false;
                LogUtil.error(TAG, "insert list into table: "
                        + DbDeviceInfo.TABLE_NAME + " fail.");
            } finally {
                sqLiteDatabase.setTransactionSuccessful();
                sqLiteDatabase.endTransaction();
                //sqLiteDatabase.close();
            }
        }

        return true;
    }

    /**
     * The method of insert or update device into db.
     *
     * @param dbDeviceInfo DbDeviceInfo object.
     * @return true:insert successfully,false:insert failed.
     */
    public boolean save(SQLiteDatabase sqLiteDatabase, DbDeviceInfo dbDeviceInfo) {
        boolean isSave = false;
        LogUtil.info(TAG, "save dbDeviceInfo:" + (dbDeviceInfo == null));
        if (sqLiteDatabase != null && dbDeviceInfo != null) {
            String uuid = dbDeviceInfo.getUuid();
            LogUtil.info(TAG, "save uuid:" + uuid);
            if (TextUtils.isEmpty(uuid)) {
                isSave = inert(sqLiteDatabase, dbDeviceInfo);
            } else {
                isSave = update(sqLiteDatabase, dbDeviceInfo);
            }
        }
        return true;
    }

    /**
     * The method of insert device info into db.
     *
     * @param dbDeviceInfo DbDeviceInfo object.
     * @return true:insert successfully,false:insert failed.
     */
    public boolean inert(SQLiteDatabase sqLiteDatabase, DbDeviceInfo dbDeviceInfo) {
        boolean isInsert = false;
        if (sqLiteDatabase != null && dbDeviceInfo != null) {
            try {
                dbDeviceInfo.setUuid(UUID.randomUUID().toString());
                long count = sqLiteDatabase.insert(DbDeviceInfo.TABLE_NAME,
                        null, dbDeviceInfo.getDeviceData());
                if (count > 0) {
                    isInsert = true;
                }
                LogUtil.info(TAG, "insert count: " + count + " isInsert:" + isInsert);
            } catch (Exception ex) {
                isInsert = false;
                LogUtil.error(TAG, "insert table: " + DbDeviceInfo.TABLE_NAME + " fail.");
            } finally {
                //sqLiteDatabase.close();
            }

        }
        return isInsert;
    }

    /**
     * The method of update device info from db.
     *
     * @param dbDeviceInfo DbDeviceInfo object.
     * @return true:update successfully,false:update failed.
     */
    public boolean update(SQLiteDatabase sqLiteDatabase, DbDeviceInfo dbDeviceInfo) {
        boolean isUpdate = false;
        if (sqLiteDatabase != null && dbDeviceInfo != null) {
            try {
                int count = sqLiteDatabase.update(DbDeviceInfo.TABLE_NAME,
                        dbDeviceInfo.getDeviceData(), DbDeviceInfo.COLUMN_USB_DEVICE_UUID,
                        new String[]{dbDeviceInfo.getUuid()});
                if (count > 0) {
                    isUpdate = true;
                }
                LogUtil.info(TAG, "Update count: " + count + " isUpdate:" + isUpdate);
            } catch (Exception ex) {
                isUpdate = false;
                LogUtil.error(TAG, "update table: " + DbDeviceInfo.TABLE_NAME + " fail.");
            } finally {
                //sqLiteDatabase.close();
            }

        }
        return isUpdate;
    }

    /**
     * Delete the device from db.
     *
     * @param sqLiteDatabase SQLiteDatabase object.
     * @param uuid           The primary key.
     * @return true:delete successfully,false:delete failed.
     */
    public boolean delete(SQLiteDatabase sqLiteDatabase, String uuid) {
        boolean isDel = false;
        if (sqLiteDatabase != null && !TextUtils.isEmpty(uuid)) {
            try {
                StringBuffer sql = new StringBuffer();
                sql.append("delete from ").append(DbDeviceInfo.TABLE_NAME)
                        .append(" where ").append(DbDeviceInfo.COLUMN_USB_DEVICE_UUID)
                        .append(" = ").append("'" + uuid + "'");
                sqLiteDatabase.execSQL(sql.toString());
                isDel = true;
                LogUtil.info(TAG, "Update sql: " + sql.toString());
            } catch (Exception ex) {
                isDel = false;
                LogUtil.error(TAG, "delete device from "
                        + DbDeviceInfo.TABLE_NAME + " failed.");
            } finally {
                //sqLiteDatabase.close();
            }
        }
        return isDel;
    }


    /**
     * Returns the DbDeviceInfo object which the serialnumber is equal the serialNumber of paramter.
     *
     * @param serialNumber The device serial number.
     * @return DbDeviceInfo object.
     */
    public DbDeviceInfo getDbDeviceInfo(SQLiteDatabase sqLiteDatabase, String serialNumber) {
        DbDeviceInfo dbDeviceInfo = null;
        Cursor cursor = null;
        if (!TextUtils.isEmpty(serialNumber) && sqLiteDatabase != null) {
            try {
                StringBuffer sql = new StringBuffer();
                sql.append("select * from ").append(DbDeviceInfo.TABLE_NAME)
                        .append(" where ").append(DbDeviceInfo.COLUMN_USB_DEVICE_SERIAL_NUMBER)
                        .append(" = ").append("'" + serialNumber + "'");
                cursor = sqLiteDatabase.rawQuery(sql.toString(), null);
                LogUtil.info(TAG, "getDbDeviceInfo sql:" + sql.toString());
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToNext();
                    dbDeviceInfo = toDbDeviceInfo(cursor);
                }
                LogUtil.info(TAG, "getDbDeviceInfo dbDeviceInfo:" + (dbDeviceInfo == null));

            } catch (Exception ex) {
                LogUtil.error(TAG, "Select table: " + DbDeviceInfo.TABLE_NAME + " fail.");
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
                //sqLiteDatabase.close();
            }
        }
        return dbDeviceInfo;
    }

    /**
     * Returns all device list in database.
     *
     * @return All device list in database.
     */
    public List<DbDeviceInfo> getAllDbDeviceList(SQLiteDatabase sqLiteDatabase) {

        List<DbDeviceInfo> deviceList = null;
        Cursor cursor = null;
        if (sqLiteDatabase != null) {
            try {

                StringBuffer sql = new StringBuffer();
                sql.append("select * from ").append(DbDeviceInfo.TABLE_NAME);
                LogUtil.info(TAG, "Select table " + DbDeviceInfo.TABLE_NAME
                        + " sql:" + sql.toString());
                cursor = sqLiteDatabase.rawQuery(sql.toString(), null);
                if (cursor != null && cursor.getCount() > 0) {
                    deviceList = new ArrayList<DbDeviceInfo>();
                    while (cursor.moveToNext()) {
                        deviceList.add(toDbDeviceInfo(cursor));
                    }
                }

                if (deviceList != null) {
                    LogUtil.info(TAG, "deviceList size:" + deviceList.size());
                }

            } catch (Exception ex) {
                LogUtil.error(TAG, "Select list from table: "
                        + DbDeviceInfo.TABLE_NAME + " fail.");
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
                //sqLiteDatabase.close();
            }
        }

        return deviceList;
    }


    /**
     * Conver from cursor to DbDeviceInfo object.
     *
     * @param cursor Cursor object.
     * @return DbDeviceInfo object.
     */
    private DbDeviceInfo toDbDeviceInfo(Cursor cursor) {
        DbDeviceInfo deviceInfo = null;
        if (cursor != null) {
            final String uuid = cursor.getString(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_UUID));
            final int mode = cursor.getInt(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_MODE));
            final int status = cursor.getInt(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_STATUS));
            final int linkType = cursor.getInt(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_LINKTYPE));
            final String deviceName = cursor.getString(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_NAME));
            final String manfacturerName = cursor.getString(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_MANFACTURER_NAME));
            final String productName = cursor.getString(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_PRODUCT_NAME));
            final String version = cursor.getString(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_VERSION));
            final String serialNumber = cursor.getString(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_SERIAL_NUMBER));
            final int vendorId = cursor.getInt(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_VENDOR_ID));
            final int productId = cursor.getInt(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_USB_DEVICE_PRODUCT_ID));
            final String btAddress = cursor.getString(cursor.getColumnIndex(
                    DbDeviceInfo.COLUMN_BT_ADDRESS));
            final byte[] usbDeviceBytes = cursor.getBlob(
                    cursor.getColumnIndex(DbDeviceInfo.COLUMN_USB_DEVICE));

            deviceInfo = new DbDeviceInfo();
            deviceInfo.setUuid(uuid);
            deviceInfo.setMode(mode);
            deviceInfo.setLinkType(linkType);
            deviceInfo.setDeviceName(deviceName);
            deviceInfo.setManufacturerName(manfacturerName);
            deviceInfo.setProductName(productName);
            deviceInfo.setVersion(version);
            deviceInfo.setSerialNumber(serialNumber);
            deviceInfo.setVendorId(vendorId);
            deviceInfo.setProductId(productId);
            deviceInfo.setBtAddress(btAddress);
            UsbDevice usbDevice = deviceInfo.byteToParcelable(usbDeviceBytes, UsbDevice.CREATOR);
            deviceInfo.setUsbDevice(usbDevice);

        }
        return deviceInfo;
    }
}
