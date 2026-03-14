package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;

public class NavigationInfo {

    /**
     * Variable to store the value of navigation command.
     */
    private AbstractCommand mNavigationmsg;

    /**
     * Variable to store the boolean state of sending data.
     */
    private boolean mIsValid;

    /**
     * @brief Getter method to get the value of navigation command.
     * @return AbstractCommand : navigation info in the form of abstract command.
     */
    public AbstractCommand getNavigationMsg() {
        return mNavigationmsg;
    }

    /**
     * @brief Setter method to set the value of navigation command.
     * @param navigationmsg : navigation info in the form of abstract command.
     */
    public void setNavigationMsg(AbstractCommand navigationmsg) {
        this.mNavigationmsg = navigationmsg;
    }

    /**
     * @brief Getter method to get the boolean value to denote navigation info is valid.
     * @return boolean : denotes whether navigation info valid.
     */
    public boolean isValid() {
        return mIsValid;
    }

    /**
     * @brief Setter method to set the boolean value to denote navigation info is valid.
     * @param valid : boolean value which denotes whether navigation info valid.
     */
    public void setValid(boolean valid) {
        mIsValid = valid;
    }

}
