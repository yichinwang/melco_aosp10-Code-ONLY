/**
 * @file      TelematicInfoMessage.java
 * @brief     This class is for storing the Telematic Info Message message data.
 *            for telematic request data.
 * @see RequestQueueManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;

/**
  *@brief Class contains the current message details.
  */
public class TelematicInfoMessage extends IpcRequestData {

    /**
     * Serialization id.
     */
    private static final long serialVersionUID = 1;

    /**
     * Variable to store the info code of message;
     */
    private int mInfoCode;

    /**
      *Variable to store the First message data.
      */
    private String mFirstMessage;

    /**
     *Variable to store the Second message data.
     */
    private String mSecondMessage;

    /**
     *Variable to store the Third message data.
     */
    private String mThirdMessage;

    /**
     * @brief Default constructor.
     */
    public TelematicInfoMessage(int infoCode, String firstMessage,
                                String secondMessage, String thirdMessage) {
        this.mInfoCode = infoCode;
        this.mFirstMessage = firstMessage;
        this.mSecondMessage = secondMessage;
        this.mThirdMessage = thirdMessage;
    }

    /**
     * @brief Getter method to get the value of InfoCode.
     * @return int : Value of InfoCode.
     */
    public int getInfoCode() {
        return mInfoCode;
    }

    /**
     * @brief Getter method to get the value of FirstMessage.
     * @return String : Value of FirstMessage.
     */
    public String getFirstMessage() {
        return mFirstMessage;
    }

    /**
     * @brief Setter method to set value of FirstMessage
     * @param mFirstMessage : Value received in mFirstMessage
     */
    public void setFirstMessage(String mFirstMessage) {
        this.mFirstMessage = mFirstMessage;
    }

    /**
     * @brief Getter method to get the value of SecondMessage.
     * @return String : Value of SecondMessage.
     */
    public String getSecondMessage() {
        return mSecondMessage;
    }

    /**
     * @brief Getter method to get the value of ThirdMessage.
     * @return String : Value of ThirdMessage.
     */
    public String getThirdMessage() {
        return mThirdMessage;
    }

    @Override
    public String toString() {
        return "TelematicInfoMessage{"
                + "mInfoCode=" + mInfoCode
                + ", mFirstMessage='" + mFirstMessage + '\''
                + ", mSecondMessage='" + mSecondMessage + '\''
                + ", mThirdMessage='" + mThirdMessage + '\''
                + '}';
    }
}
