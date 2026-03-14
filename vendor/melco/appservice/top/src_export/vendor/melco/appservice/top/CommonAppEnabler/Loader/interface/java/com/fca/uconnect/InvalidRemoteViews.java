package com.fca.uconnect;

/**
 * CallSequenceInvalid would be thrown in cases where an app is requesting a call state change without the 
 * required predecessor state changes.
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
 *          <td style="text - align: left; ">2021-07-02
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">MY23, added to support changes in the statusbar manager.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-10-25
 *          </td>
 *          <td style="text - align: left; ">3.2
 *          </td>
 *          <td style="text - align: left; ">DCR 19975
 *          </td>
 *          <td style="text - align: left; ">MY23, version number updated as part of the package
 *          release.
 *          </td>
 *      </tr>
 *</table>
 *
 */
public class InvalidRemoteViews extends  Exception{

    /**
     * Generated
     */
    private static final long serialVersionUID = 1L;

    /**
     * InvalidRemoteViews is to be thrown in case an app tries to use any RemoveViews update API without providing a fresh new
     * RemoveViews object.
     */
    public InvalidRemoteViews(){};

    public InvalidRemoteViews(String message){
        super(message);
    }

}
