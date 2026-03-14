/**
 * @file        EmDisplayControlInterface.java
 * @brief       Stub class for Engineering mode display control interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayControlInterface;

import com.mitsubishielectric.ahu.normalrvc.IEMDisplayControl;

/**
 * @brief Stub class for Engineering mode display control interfaces.
 */
public class EmDisplayControlInterface extends IEMDisplayControlInterface.Stub {

    /**
     * Member variable to store {@link IEMDisplayControl} object.
     */
    private IEMDisplayControl mIEmDisplayControl;

    /**
     * @brief Constructor for this class
     * @param displayControl : object of IEMDisplayControl
     */
    EmDisplayControlInterface(IEMDisplayControl displayControl) {
        mIEmDisplayControl = displayControl;
    }

    /**
     * @brief Api to get start X position
     * @return int : X start position
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getStartPositionX() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getStartPositionX();
    }

    /**
     * @brief Api to set start X position
     * @param x : x start position
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setStartPositionX(int x) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setStartPositionX(x);
    }

    /**
     * @brief Api to get start Y position
     * @return int : Y start position
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getStartPositionY() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getStartPositionY();
    }

    /**
     * @brief Api to set start Y position
     * @param y : y start position
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setStartPositionY(int y) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setStartPositionY(y);
    }

    /**
     * @brief Api to get top position
     * @return int : top position
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getTop() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getTop();
    }

    /**
     * @brief Api to set top position
     * @param top : top position to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setTop(int top) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setTop(top);
    }

    /**
     * @brief Api to get down position
     * @return int : down position
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getDown() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getDown();
    }

    /**
     * @brief Api to set down position
     * @param bottom : bottom position to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setDown(int bottom) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setDown(bottom);
    }

    /**
     * @brief Api to get left position
     * @return int : left position
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getLeft() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getLeft();
    }

    /**
     * @brief Api to set left position
     * @param left : left position to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setLeft(int left) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setLeft(left);
    }

    /**
     * @brief Api to get right position
     * @return int : right position
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getRight() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getRight();
    }

    /**
     * @brief Api to set right position
     * @param right : right position to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setRight(int right) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setRight(right);
    }

    /**
     * @brief Api to get brightness
     * @return int : brightness value
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getBrightness() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getBrightness();
    }

    /**
     * @brief Api to set brightness
     * @param brightness : brightness value to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setBrightness(int brightness) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setBrightness(brightness);
    }

    /**
     * @brief Api to get contrast
     * @return int : contrast value
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getContrast() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getContrast();
    }

    /**
     * @brief Api to set contrast
     * @param contrast : contrast value to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setContrast(int contrast) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setContrast(contrast);
    }

    /**
     * @brief Api to get hue
     * @return int : hue value
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getHue() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getHue();
    }

    /**
     * @brief Api to set hue
     * @param hue : hue value to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setHue(int hue) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setHue(hue);
    }

    /**
     * @brief Api to get saturation
     * @return int : saturation value
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public float getSaturation() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getSaturation();
    }

    /**
     * @brief Api to set saturation
     * @param saturation : saturation value to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setSaturation(int saturation) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setSaturation(saturation);
    }

    /**
     * @brief Api to get appearance
     * @return int : appearance value
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getAppear() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getAppear();
    }

    /**
     * @brief Api to set appearance
     * @param appearance : appearance value to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setAppear(int appearance) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setAppear(appearance);
    }

    /**
     * @brief Api to get scaling
     * @return int : scaling value
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getScaling() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayControl.getScaling();
    }

    /**
     * @brief Api to set scaling
     * @param scaling : scaling value to set
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void setScaling(int scaling) throws RemoteException, IllegalStateException,
            NullPointerException {
        mIEmDisplayControl.setScaling(scaling);
    }
}
