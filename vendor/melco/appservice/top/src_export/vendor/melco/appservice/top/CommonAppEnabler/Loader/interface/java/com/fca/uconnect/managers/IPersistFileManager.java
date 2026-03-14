package com.fca.uconnect.managers;

import com.fca.uconnect.PersistFileException;

/**
 * IPersistFileManager provides for apps access to store and retrieve files on the OEM partition. 
 * 
 * NOTE: this interface contains synchronous calls, do not call from a callback thread.
 *
 * Apps will not have access to the partition directly, but will only be able to request a file in their own data 
 * space be stored and removed in the partition, to have a file in the partition copied to their data space, and to 
 * retrieve a list of its own files.
 *
 * Each app will only have access to its own files. The files stored by an app in one profile can be accessed by the same
 * app in another profile.
 *
 * When a write operation is called, the firmware will be responsible to mount the OEM file system as 
 * writable, copy the selected files, and re-mount as read-only.
 * 
 * Space for this partition is limited to 10MB for all apps.
 * 
 * On a factory reset all of the data stored in this partition that is created by these API will be deleted.
 *
 * Expected use-cases (No other files will be on this partition):
 * IVH content
 * IVA ign counter
 * KIM repository
 * 
 * @author Fiat Chrysler Automobiles
 * 
 * <b>Change Log</b> 
 * 
 *<table>
 *      <tr>
 *          <th class="colFirst" scope="col">Date</th>
 *          <th class="colFirst" scope="col">Version</th>
 *          <th class="colFirst" scope="col">CR</th>
 *          <th class="colLast" scope="col">Description</th>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-03-22
 *          </td>
 *          <td style="text-align: left;">1.0
 *          </td>
 *          <td style="text-align: left;">DCR 13822
 *          </td>
 *          <td style="text-align: left;">MY21 R1, initial version.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2019-08-12
 *          </td>
 *          <td style="text - align: left; ">1.1
 *          </td>
 *          <td style="text - align: left; ">DCR 14223, 14224
 *          </td>
 *          <td style="text - align: left; ">MY21, updated version number to be consistent 
 *          with the other MY21 API.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-09-25
 *          </td>
 *          <td style="text-align: left;">1.2
 *          </td>
 *          <td style="text-align: left;">DCR 14629
 *          </td>
 *          <td style="text-align: left;">MY21, added method permissions, comments about space limit, comment
 *          about file overwrite.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-01-13
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">MY21, added comments that data is cleaned up on factory reset.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-01-13
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">MY21, added comments that data is cleaned up on factory reset.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-24
 *          </td>
 *          <td style="text - align: left; ">1.4
 *          </td>
 *          <td style="text - align: left; ">DCR 15836-15838
 *          </td>
 *          <td style="text - align: left; ">MY21, clarified writePersistFiles to use abs path for file path.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-27
 *          </td>
 *          <td style="text - align: left; ">1.5
 *          </td>
 *          <td style="text - align: left; ">DCR 15834-15835
 *          </td>
 *          <td style="text - align: left; ">MY21, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-06-08
 *          </td>
 *          <td style="text - align: left; ">2.0
 *          </td>
 *          <td style="text - align: left; ">DCR 16054-16055
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-07-21
 *          </td>
 *          <td style="text - align: left; ">2.1
 *          </td>
 *          <td style="text - align: left; ">DCR 16346-16347
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-07-21
 *          </td>
 *          <td style="text - align: left; ">2.2
 *          </td>
 *          <td style="text - align: left; ">DCR 16562-16563
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-12-09
 *          </td>
 *          <td style="text - align: left; ">2.3
 *          </td>
 *          <td style="text - align: left; ">DCR 17648-17649
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">2.4
 *          </td>
 *          <td style="text - align: left; ">DCR 17816-17941
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">2.5
 *          </td>
 *          <td style="text - align: left; ">DCR 18410
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-05-13
 *          </td>
 *          <td style="text - align: left; ">3.0
 *          </td>
 *          <td style="text - align: left; ">DCR 18784
 *          </td>
 *          <td style="text - align: left; ">MY23, added interface requirement that an apps files are shared across
 *          profiles.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-07-02
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">MY23, includes changes from 2.6 DCR 18819-18820 and 
 *          2.7 DCR 18872. Version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *             <td style="text - align: left; ">2021-10-25
 *             </td>
 *             <td style="text - align: left; ">3.2
 *             </td>
 *             <td style="text - align: left; ">DCR 19975
 *             </td>
 *             <td style="text - align: left; ">MY23, version number updated as part of the package
 *              release.
 *            </td>
 *       </tr>
 *</table>
 *  
 */
public interface IPersistFileManager extends IFcaBaseInterface {

    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
    /**
     * Write one or more files to the persisted file partition.
     * 
     * NOTE: synchronous call do not call from a callback thread.
     * 
     * @param absFilePaths is an array to the file(s) to write that exist in an apps data partition.
     * @return true when entire process is complete, otherwise false.
     * @throws PersistFileException for any file i/o or other exception conditions.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_WRITE_LOW)
     */
    boolean writePersistFiles(String[] absFilePaths) throws PersistFileException;
    
    /**
     * Retrieve one or more files to the persisted file partition. Retrieved files will be returned
     * to the apps data partition and will overwrite existing files.
     * 
     * Space for this partition is limited to 10MB for all apps.
     *  
     * NOTE: synchronous call do not call from a callback thread.
     * 
     * @param relFilePaths for the file(s) to read. The file will be returned to the apps data
     * directory using the relFilePath.
     * @return true when entire process is complete, otherwise false.
     * @throws PersistFileException for any file i/o or other exception conditions.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_WRITE_LOW)
     */
    boolean retrievePersistFiles(String[] relFilePaths) throws PersistFileException;
    
    /**
     * Delete one or more files from the persisted file partition.
     * 
     * NOTE: synchronous call do not call from a callback thread.
     * 
     * @param relFilePaths for the file(s) to delete from the OEM persist file partition. 
     * @return true when entire process is complete, otherwise false.
     * @throws PersistFileException for any file i/o or other exception conditions.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_WRITE_LOW)
     */
    boolean deletePersistFiles(String[] relFilePaths) throws PersistFileException;
    
    /**
     * Retrieve a list of files in an apps director in the persisted file partition.
     * 
     * @return an array of relFilePaths for the file(s) that exist in the OEM persisted file partition
     * for the calling app.
     * @throws PersistFileException for any file i/o or other exception conditions.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_READ_LOW)
     */
    String[] getPersistFilesList() throws PersistFileException;
}
