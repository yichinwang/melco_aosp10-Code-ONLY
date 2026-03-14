package com.fca.uconnect;

/**
 * TimeoutException would be thrown in cases where an app is synchronously requesting information from another entity
 * and does not get a return value.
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
 *          <td style="text-align: left;">2019-09-25
 *          </td>
 *          <td style="text-align: left;">1.2
 *          </td>
 *          <td style="text-align: left;">DCR 14629
 *          </td>
 *          <td style="text-align: left;">MY21, initial version to support TBMController.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-01-13
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">MY21, no changes. This version released  as part of the package.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-24
 *          </td>
 *          <td style="text - align: left; ">1.4
 *          </td>
 *          <td style="text - align: left; ">DCR 15836-15838
 *          </td>
 *          <td style="text - align: left; ">MY21, version number updated as part of the package release.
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
 *</table>
 */
public class TimeoutException extends Exception
{
    /**
     * Gnerated ID.
     */
    private static final long serialVersionUID = 6240192826015236582L;
}
