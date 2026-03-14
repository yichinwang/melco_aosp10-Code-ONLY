package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.never;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import android.os.RemoteException;

import android.graphics.Bitmap;

import java.lang.reflect.Constructor;
import java.util.List;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.VariantCoding;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27)
public class RadioStandard_UnitTest {

    /*
     * UnitTest_RadioStandard_1
     */
    @Test
    public void UnitTest_RadioStandard_1() throws Exception {

        Class<?> asClass = Class.forName("com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard");
        Constructor<?> constructor = asClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        RadioStandard radioStandard = (RadioStandard)object;

        assertEquals(true, radioStandard instanceof RadioStandard);
    }

    /*
     * UnitTest_checkHdRadioSubChanne_1
     */
    @Test
    public void UnitTest_checkHdRadioSubChanne_1() {
        assertEquals(true, RadioStandard.checkHdRadioSubChannel(RadioStandard.HDRADIO_SUBCHANNEL_OFF));
    }

    /*
     * UnitTest_checkHdRadioSubChanne_2
     */
    @Test
    public void UnitTest_checkHdRadioSubChanne_2() {
        assertEquals(true, RadioStandard.checkHdRadioSubChannel(RadioStandard.HDRADIO_SUBCHANNEL_MPS));
    }

    /*
     * UnitTest_checkHdRadioSubChanne_3
     */
    @Test
    public void UnitTest_checkHdRadioSubChanne_3() {
        assertEquals(true, RadioStandard.checkHdRadioSubChannel(RadioStandard.HDRADIO_SUBCHANNEL_SPS1));
    }

    /*
     * UnitTest_checkHdRadioSubChanne_4
     */

    @Test
    public void UnitTest_checkHdRadioSubChanne_4() {
        assertEquals(true, RadioStandard.checkHdRadioSubChannel(RadioStandard.HDRADIO_SUBCHANNEL_SPS2));
    }

    /*
     * UnitTest_checkHdRadioSubChanne_5
     */

    @Test
    public void UnitTest_checkHdRadioSubChanne_5() {
        assertEquals(true, RadioStandard.checkHdRadioSubChannel(RadioStandard.HDRADIO_SUBCHANNEL_SPS3));
    }

    /*
     * UnitTest_checkHdRadioSubChanne_6
     */

    @Test
    public void UnitTest_checkHdRadioSubChanne_6() {
        assertEquals(true, RadioStandard.checkHdRadioSubChannel(RadioStandard.HDRADIO_SUBCHANNEL_SPS4));
    }

    /*
     * UnitTest_checkHdRadioSubChanne_7
     */

    @Test
    public void UnitTest_checkHdRadioSubChanne_7() {
        assertEquals(true, RadioStandard.checkHdRadioSubChannel(RadioStandard.HDRADIO_SUBCHANNEL_SPS5));
    }

    /*
     * UnitTest_checkHdRadioSubChanne_8
     */

    @Test
    public void UnitTest_checkHdRadioSubChanne_8() {
        assertEquals(true, RadioStandard.checkHdRadioSubChannel(RadioStandard.HDRADIO_SUBCHANNEL_SPS6));
    }

    /*
     * UnitTest_checkHdRadioSubChanne_9
     */

    @Test
    public void UnitTest_checkHdRadioSubChanne_9() {
        assertEquals(true, RadioStandard.checkHdRadioSubChannel(RadioStandard.HDRADIO_SUBCHANNEL_SPS7));
    }

    /*
     * UnitTest_checkHdRadioSubChanne_10
     */

    @Test
    public void UnitTest_checkHdRadioSubChanne_10() {
        assertEquals(false, RadioStandard.checkHdRadioSubChannel(8));// 不正な値
    }

    /*
     * UnitTest_checkRdsType_1
     */

    @Test
    public void UnitTest_checkRdsType_1() {
        assertEquals(true, RadioStandard.checkRdsType(RadioStandard.RDS_TYPE_NONE));
    }

    /*
     * UnitTest_checkRdsType_2
     */

    @Test
    public void UnitTest_checkRdsType_2() {
        assertEquals(true, RadioStandard.checkRdsType(RadioStandard.RDS_TYPE_RDS));
    }

    /*
     * UnitTest_checkRdsType_3
     */

    @Test
    public void UnitTest_checkRdsType_3() {
        assertEquals(true, RadioStandard.checkRdsType(RadioStandard.RDS_TYPE_RBDS));
    }

    /*
     * UnitTest_checkRdsType_4
     */

    @Test
    public void UnitTest_checkRdsType_4() {
        assertEquals(false, RadioStandard.checkRdsType(3));
    }

    /*
     * UnitTest_checkDabChannel_1
     */

    @Test
    public void UnitTest_checkDabChannel_1() {
        //assertEquals(true, RadioStandard.checkDabChannel(RadioStandard.DAB_CHANNEL_TYPE_EU));
    }

    /*
     * UnitTest_checkDabChannel_2
     */

    @Test
    public void UnitTest_checkDabChannel_2() {
        //assertEquals(true, RadioStandard.checkDabChannel(RadioStandard.DAB_CHANNEL_TYPE_ROW));
    }

    /*
     * UnitTest_checkDabChannel_3
     */

    @Test
    public void UnitTest_checkDabChannel_3() {
        //assertEquals(true, RadioStandard.checkDabChannel(2));
    }

    /*
     * UnitTest_checkRdsPty_1
     */

    @Test
    public void UnitTest_checkRdsPty_1() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_NONE));
    }

    /*
     * UnitTest_checkRdsPty_2
     */

    @Test
    public void UnitTest_checkRdsPty_2() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_NEWS));
    }

    /*
     * UnitTest_checkRdsPty_3
     */

    @Test
    public void UnitTest_checkRdsPty_3() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_AFFAIRS));
    }

    /*
     * UnitTest_checkRdsPty_4
     */

    @Test
    public void UnitTest_checkRdsPty_4() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_INFO));
    }

    /*
     * UnitTest_checkRdsPty_5
     */

    @Test
    public void UnitTest_checkRdsPty_5() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_SPORT));
    }

    /*
     * UnitTest_checkRdsPty_6
     */

    @Test
    public void UnitTest_checkRdsPty_6() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_EDUCATE));
    }

    /*
     * UnitTest_checkRdsPty_7
     */

    @Test
    public void UnitTest_checkRdsPty_7() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_DRAMA));
    }

    /*
     * UnitTest_checkRdsPty_8
     */

    @Test
    public void UnitTest_checkRdsPty_8() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_CULTURE));
    }

    /*
     * UnitTest_checkRdsPty_9
     */

    @Test
    public void UnitTest_checkRdsPty_9() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_SCIENCE));
    }

    /*
     * UnitTest_checkRdsPty_10
     */

    @Test
    public void UnitTest_checkRdsPty_10() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_VARIED));
    }

    /*
     * UnitTest_checkRdsPty_11
     */

    @Test
    public void UnitTest_checkRdsPty_11() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_POP_M));
    }

    /*
     * UnitTest_checkRdsPty_12
     */

    @Test
    public void UnitTest_checkRdsPty_12() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_ROCK_M));
    }

    /*
     * UnitTest_checkRdsPty_13
     */

    @Test
    public void UnitTest_checkRdsPty_13() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_EASY_M));
    }

    /*
     * UnitTest_checkRdsPty_14
     */

    @Test
    public void UnitTest_checkRdsPty_14() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_LIGHT_M));
    }

    /*
     * UnitTest_checkRdsPty_15
     */

    @Test
    public void UnitTest_checkRdsPty_15() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_CLASSICS));
    }

    /*
     * UnitTest_checkRdsPty_16
     */

    @Test
    public void UnitTest_checkRdsPty_16() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_OTHER_M));
    }

    /*
     * UnitTest_checkRdsPty_17
     */

    @Test
    public void UnitTest_checkRdsPty_17() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_WEATHER));
    }

    /*
     * UnitTest_checkRdsPty_18
     */

    @Test
    public void UnitTest_checkRdsPty_18() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_FINANCE));
    }

    /*
     * UnitTest_checkRdsPty_19
     */

    @Test
    public void UnitTest_checkRdsPty_19() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_CHILDREN));
    }

    /*
     * UnitTest_checkRdsPty_20
     */

    @Test
    public void UnitTest_checkRdsPty_20() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_SOCIAL));
    }

    /*
     * UnitTest_checkRdsPty_21
     */

    @Test
    public void UnitTest_checkRdsPty_21() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_RELIGION));
    }

    /*
     * UnitTest_checkRdsPty_22
     */

    @Test
    public void UnitTest_checkRdsPty_22() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_PHONE_IN));
    }

    /*
     * UnitTest_checkRdsPty_23
     */

    @Test
    public void UnitTest_checkRdsPty_23() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_TRAVEL));
    }

    /*
     * UnitTest_checkRdsPty_24
     */

    @Test
    public void UnitTest_checkRdsPty_24() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_LEISURE));
    }

    /*
     * UnitTest_checkRdsPty_25
     */

    @Test
    public void UnitTest_checkRdsPty_25() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_JAZZ));
    }

    /*
     * UnitTest_checkRdsPty_26
     */

    @Test
    public void UnitTest_checkRdsPty_26() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_COUNTRY));
    }

    /*
     * UnitTest_checkRdsPty_27
     */

    @Test
    public void UnitTest_checkRdsPty_27() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_NATION_M));
    }

    /*
     * UnitTest_checkRdsPty_28
     */

    @Test
    public void UnitTest_checkRdsPty_28() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_OLDIES));
    }

    /*
     * UnitTest_checkRdsPty_29
     */

    @Test
    public void UnitTest_checkRdsPty_29() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_FOLK));
    }

    /*
     * UnitTest_checkRdsPty_30
     */

    @Test
    public void UnitTest_checkRdsPty_30() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_DOCUMENT));
    }

    /*
     * UnitTest_checkRdsPty_31
     */

    @Test
    public void UnitTest_checkRdsPty_31() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_TEST));
    }

    /*
     * UnitTest_checkRdsPty_32
     */

    @Test
    public void UnitTest_checkRdsPty_32() {
        assertEquals(true, RadioStandard.checkRdsPty(RadioStandard.RDS_PTY_ALARM));
    }

    /*
     * UnitTest_checkRdsPty_33
     */

    @Test
    public void UnitTest_checkRdsPty_33() {
        assertEquals(false, RadioStandard.checkRdsPty(32));// 不正な値
    }

    /*
     * UnitTest_checkRbdsPty_1
     */

    @Test
    public void UnitTest_checkRbdsPty_1() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_NONE));
    }

    /*
     * UnitTest_checkRbdsPty_2
     */

    @Test
    public void UnitTest_checkRbdsPty_2() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_NEWS));
    }

    /*
     * UnitTest_checkRbdsPty_3
     */

    @Test
    public void UnitTest_checkRbdsPty_3() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_INFORM));
    }

    /*
     * UnitTest_checkRbdsPty_4
     */

    @Test
    public void UnitTest_checkRbdsPty_4() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_SPORTS));
    }

    /*
     * UnitTest_checkRbdsPty_5
     */

    @Test
    public void UnitTest_checkRbdsPty_5() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_TALK));
    }

    /*
     * UnitTest_checkRbdsPty_6
     */

    @Test
    public void UnitTest_checkRbdsPty_6() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_ROCK));
    }

    /*
     * UnitTest_checkRbdsPty_7
     */

    @Test
    public void UnitTest_checkRbdsPty_7() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_CLS_ROCK));
    }

    /*
     * UnitTest_checkRbdsPty_8
     */

    @Test
    public void UnitTest_checkRbdsPty_8() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_ADLT_HIT));
    }

    /*
     * UnitTest_checkRbdsPty_9
     */

    @Test
    public void UnitTest_checkRbdsPty_9() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_SOFT_RCK));
    }

    /*
     * UnitTest_checkRbdsPty_10
     */

    @Test
    public void UnitTest_checkRbdsPty_10() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_TOP_40));
    }

    /*
     * UnitTest_checkRbdsPty_11
     */

    @Test
    public void checkRbdsPty11() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_COUNTRY));
    }

    /*
     * UnitTest_checkRbdsPty_12
     */

    @Test
    public void checkRbdsPty12() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_OLDIES));
    }

    /*
     * UnitTest_checkRbdsPty_13
     */

    @Test
    public void checkRbdsPty13() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_SOFT));
    }

    /*
     * UnitTest_checkRbdsPty_14
     */

    @Test
    public void checkRbdsPty14() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_NOSTALGA));
    }

    /*
     * UnitTest_checkRbdsPty_15
     */

    @Test
    public void UnitTest_checkRbdsPty_15() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_JAZZ));
    }

    /*
     * UnitTest_checkRbdsPty_16
     */

    @Test
    public void UnitTest_checkRbdsPty_16() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_CLASSICL));
    }

    /*
     * UnitTest_checkRbdsPty_17
     */

    @Test
    public void UnitTest_checkRbdsPty_17() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_R_AND_B));
    }

    /*
     * UnitTest_checkRbdsPty_18
     */

    @Test
    public void UnitTest_checkRbdsPty_18() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_SOFT_R_AND_B));
    }

    /*
     * UnitTest_checkRbdsPty_19
     */

    @Test
    public void UnitTest_checkRbdsPty_19() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_LANGUAGE));
    }

    /*
     * UnitTest_checkRbdsPty_20
     */

    @Test
    public void UnitTest_checkRbdsPty_20() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_REL_MUSC));
    }

    /*
     * UnitTest_checkRbdsPty_21
     */

    @Test
    public void UnitTest_checkRbdsPty_21() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_REL_TALK));
    }

    /*
     * UnitTest_checkRbdsPty_22
     */

    @Test
    public void UnitTest_checkRbdsPty_22() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_PERSNLTY));
    }

    /*
     * UnitTest_checkRbdsPty_23
     */

    @Test
    public void UnitTest_checkRbdsPty_23() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_PUBLIC));
    }

    /*
     * UnitTest_checkRbdsPty_24
     */

    @Test
    public void UnitTest_checkRbdsPty_24() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_COLLEGE));
    }

    /*
     * UnitTest_checkRbdsPty_25
     */

    @Test
    public void UnitTest_checkRbdsPty_25() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_HABL_ESP));
    }

    /*
     * UnitTest_checkRbdsPty_26
     */

    @Test
    public void UnitTest_checkRbdsPty_26() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_MUSC_ESP));
    }

    /*
     * UnitTest_checkRbdsPty_27
     */

    @Test
    public void UnitTest_checkRbdsPty_27() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_HIP_HOP));
    }

    /*
     * UnitTest_checkRbdsPty_28
     */

    @Test
    public void UnitTest_checkRbdsPty_28() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_UNASSIGNED_1));
    }

    /*
     * UnitTest_checkRbdsPty_29
     */

    @Test
    public void UnitTest_checkRbdsPty_29() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_UNASSIGNED_2));
    }

    /*
     * UnitTest_checkRbdsPty_30
     */

    @Test
    public void UnitTest_checkRbdsPty_30() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_WEATHER));
    }

    /*
     * UnitTest_checkRbdsPty_31
     */

    @Test
    public void UnitTest_checkRbdsPty_31() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_TEST));
    }

    /*
     * UnitTest_checkRbdsPty_32
     */

    @Test
    public void UnitTest_checkRbdsPty_32() {
        assertEquals(true, RadioStandard.checkRbdsPty(RadioStandard.RBDS_PTY_ALERT));
    }

    /*
     * UnitTest_checkRbdsPty_33
     */

    @Test
    public void UnitTest_checkRbdsPty_33() {
        assertEquals(false, RadioStandard.checkRbdsPty(32));// 不正な値
    }
    /*
     * UnitTest_checkDabPty_1
     */

    @Test
    public void UnitTest_checkDabPty_1() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_NONE));
    }

    /*
     * UnitTest_checkDabPty_2
     */

    @Test
    public void UnitTest_checkDabPty_2() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_NEWS));
    }

    /*
     * UnitTest_checkDabPty_3
     */

    @Test
    public void UnitTest_checkDabPty_3() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_AFFAIRS));
    }

    /*
     * UnitTest_checkDabPty_4
     */

    @Test
    public void UnitTest_checkDabPty_4() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_INFO));
    }

    /*
     * UnitTest_checkDabPty_5
     */

    @Test
    public void UnitTest_checkDabPty_5() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_SPORT));
    }

    /*
     * UnitTest_checkDabPty_6
     */

    @Test
    public void UnitTest_checkDabPty_6() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_EDUCATE));
    }

    /*
     * UnitTest_checkDabPty_7
     */

    @Test
    public void UnitTest_checkDabPty_7() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_DRAMA));
    }

    /*
     * UnitTest_checkDabPty_8
     */

    @Test
    public void UnitTest_checkDabPty_8() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_ARTS));
    }

    /*
     * UnitTest_checkDabPty_9
     */

    @Test
    public void UnitTest_checkDabPty_9() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_SCIENCE));
    }

    /*
     * UnitTest_checkDabPty_10
     */

    @Test
    public void UnitTest_checkDabPty_10() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_TALK));
    }

    /*
     * UnitTest_checkDabPty_11
     */

    @Test
    public void checkDabPty11() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_POP));
    }

    /*
     * UnitTest_checkDabPty_12
     */

    @Test
    public void checkDabPty12() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_ROCK));
    }

    /*
     * UnitTest_checkDabPty_13
     */

    @Test
    public void checkDabPty13() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_EASY));
    }

    /*
     * UnitTest_checkDabPty_14
     */

    @Test
    public void checkDabPty14() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_CLASSICS1));
    }

    /*
     * UnitTest_checkDabPty_15
     */

    @Test
    public void UnitTest_checkDabPty_15() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_CLASSICS2));
    }

    /*
     * UnitTest_checkDabPty_16
     */

    @Test
    public void UnitTest_checkDabPty_16() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_OTHER_M));
    }

    /*
     * UnitTest_checkDabPty_17
     */

    @Test
    public void UnitTest_checkDabPty_17() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_WEATHER));
    }

    /*
     * UnitTest_checkDabPty_18
     */

    @Test
    public void UnitTest_checkDabPty_18() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_FINANCE));
    }

    /*
     * UnitTest_checkDabPty_19
     */

    @Test
    public void UnitTest_checkDabPty_19() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_CHILDREN));
    }

    /*
     * UnitTest_checkDabPty_20
     */

    @Test
    public void UnitTest_checkDabPty_20() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_FACTUAL));
    }

    /*
     * UnitTest_checkDabPty_21
     */

    @Test
    public void UnitTest_checkDabPty_21() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_RELIGION));
    }

    /*
     * UnitTest_checkDabPty_22
     */

    @Test
    public void UnitTest_checkDabPty_22() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_PHONE_IN));
    }

    /*
     * UnitTest_checkDabPty_23
     */

    @Test
    public void UnitTest_checkDabPty_23() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_TRAVEL));
    }

    /*
     * UnitTest_checkDabPty_24
     */

    @Test
    public void UnitTest_checkDabPty_24() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_LEISURE));
    }

    /*
     * UnitTest_checkDabPty_25
     */

    @Test
    public void UnitTest_checkDabPty_25() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_JAZZ));
    }

    /*
     * UnitTest_checkDabPty_26
     */

    @Test
    public void UnitTest_checkDabPty_26() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_COUNTRY));
    }

    /*
     * UnitTest_checkDabPty_27
     */

    @Test
    public void UnitTest_checkDabPty_27() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_NATION_M));
    }

    /*
     * UnitTest_checkDabPty_28
     */

    @Test
    public void UnitTest_checkDabPty_28() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_OLDIES));
    }

    /*
     * UnitTest_checkDabPty_29
     */

    @Test
    public void UnitTest_checkDabPty_29() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_FOLK));
    }

    /*
     * UnitTest_checkDabPty_30
     */

    @Test
    public void UnitTest_checkDabPty_30() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_DOCUMENT));
    }

    /*
     * UnitTest_checkDabPty_31
     */

    @Test
    public void UnitTest_checkDabPty_31() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_NOTUSED1));
    }

    /*
     * UnitTest_checkDabPty_32
     */

    @Test
    public void UnitTest_checkDabPty_32() {
        assertEquals(true, RadioStandard.checkDabPty(RadioStandard.DAB_PTY_NOTUSED2));
    }

    /*
     * UnitTest_checkDabPty_33
     */

    @Test
    public void UnitTest_checkDabPty_33() {
        assertEquals(false, RadioStandard.checkDabPty(32));// 不正な値
    }
    /*
     * UnitTest_checkPtyType_1
     */

    @Test
    public void UnitTest_checkPtyType_1() {
        assertEquals(true, RadioStandard.checkPtyType(RadioStandard.PTY_TYPE_RDS));
    }

    /*
     * UnitTest_checkPtyType_2
     */

    @Test
    public void UnitTest_checkPtyType_2() {
        assertEquals(true, RadioStandard.checkPtyType(RadioStandard.PTY_TYPE_RBDS));
    }

    /*
     * UnitTest_checkPtyType_3
     */

    @Test
    public void UnitTest_checkPtyType_3() {
        assertEquals(true, RadioStandard.checkPtyType(RadioStandard.PTY_TYPE_DAB));
    }

    /*
     * UnitTest_checkPtyType_4
     */

    @Test
    public void UnitTest_checkPtyType_4() {
        assertEquals(true, RadioStandard.checkPtyType(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA));
    }

    /*
     * UnitTest_checkPtyType_5
     */

    @Test
    public void UnitTest_checkPtyType_5() {
        assertEquals(false, RadioStandard.checkPtyType(100));// 不正な値
    }

    /*
     * UnitTest_checkDeemphasis_1
     */

    @Test
    public void UnitTest_checkDeemphasis_1() {
        assertEquals(true, RadioStandard.checkDeemphasis(RadioStandard.DEEMPHASIS_UNKOWN));
    }

    /*
     * UnitTest_checkDeemphasis_2
     */

    @Test
    public void UnitTest_checkDeemphasis_2() {
        assertEquals(true, RadioStandard.checkDeemphasis(RadioStandard.DEEMPHASIS_D50));
    }

    /*
     * UnitTest_checkDeemphasis_3
     */

    @Test
    public void UnitTest_checkDeemphasis_3() {
        assertEquals(true, RadioStandard.checkDeemphasis(RadioStandard.DEEMPHASIS_D75));
    }

    /*
     * UnitTest_checkDeemphasis_4
     */

    @Test
    public void UnitTest_checkDeemphasis_4() {
        assertEquals(false, RadioStandard.checkDeemphasis(3));// 不正な値
    }

    /*
     * UnitTest_checkAfType_1
     */

    @Test
    public void UnitTest_checkAfType_1() {
        assertEquals(true, RadioStandard.checkAfType(0));
    }

    /*
     * UnitTest_checkAfType_2
     */

    @Test
    public void UnitTest_checkAfType_2() {
        assertEquals(true, RadioStandard.checkAfType(1));
    }

    /*
     * UnitTest_checkAfType_3
     */

    @Test
    public void UnitTest_checkAfType_3() {
        assertEquals(true, RadioStandard.checkAfType(2));
    }

    /*
     * UnitTest_checkAfType_4
     */

    @Test
    public void UnitTest_checkAfType_4() {
        assertEquals(true, RadioStandard.checkAfType(3));
    }

    /*
     * UnitTest_checkAfType_5
     */

    @Test
    public void UnitTest_checkAfType_5() {
        assertEquals(false, RadioStandard.checkAfType(5));// 不正な値
    }

    /*
     * UnitTest_checkHdRadioType_1
     */

    @Test
    public void UnitTest_checkHdRadioType_1() {
        assertEquals(true, RadioStandard.checkAfType(RadioStandard.HDRADIO_TYPE_OFF));
    }

    /*
     * UnitTest_checkHdRadioType_2
     */

    @Test
    public void UnitTest_checkHdRadioType_2() {
        assertEquals(true, RadioStandard.checkAfType(RadioStandard.HDRADIO_TYPE_ON));
    }

    /*
     * UnitTest_checkHdRadioType_3
     */

    @Test
    public void UnitTest_checkHdRadioType_3() {
        assertEquals(true, RadioStandard.checkAfType(RadioStandard.HDRADIO_TYPE_ANALOGONLY));
    }

    /*
     * UnitTest_checkHdRadioType_4
     */

    @Test
    public void checkHdRadioType4() {
        assertEquals(true, RadioStandard.checkAfType(RadioStandard.HDRADIO_TYPE_DIGITALONLY));
    }

    /*
     * UnitTest_checkHdRadioType_5
     */

    @Test
    public void UnitTest_checkHdRadioType_5() {
        assertEquals(false, RadioStandard.checkAfType(4));// 不正な値
    }

    /*
     * UnitTest_checkHideAlternativeServiceType_1
     */

    @Test
    public void UnitTest_checkHideAlternativeServiceType_1() {
        //assertEquals(true, RadioStandard.checkHideAlternativeServiceType(RadioStandard.HIDE_ALTERNATIVESERVICE_TYPE_OFF));
    }

    /*
     * UnitTest_checkHideAlternativeServiceType_2
     */

    @Test
    public void UnitTest_checkHideAlternativeServiceType_2() {
        //assertEquals(true, RadioStandard.checkHideAlternativeServiceType(RadioStandard.HIDE_ALTERNATIVESERVICE_TYPE_ON));
    }

    /*
     * UnitTest_checkHideAlternativeServiceType_3
     */

    @Test
    public void UnitTest_checkHideAlternativeServiceType_3() {
        //assertEquals(false, RadioStandard.checkHideAlternativeServiceType(2));//無効な値
    }

    /*
     * UnitTest_checkServiceLinkType_1
     */

    @Test
    public void UnitTest_checkServiceLinkType_1() {
        assertEquals(true,
                RadioStandard.checkServiceLinkType(0));
    }

    /*
     * UnitTest_checkServiceLinkType_2
     */

    @Test
    public void UnitTest_checkServiceLinkType_2() {
        assertEquals(true,
                RadioStandard.checkServiceLinkType(1));
    }

    /*
     * UnitTest_checkServiceLinkType_3
     */

    @Test
    public void UnitTest_checkServiceLinkType_3() {
        assertEquals(true,
                RadioStandard.checkServiceLinkType(2));
    }

    /*
     * UnitTest_checkServiceLinkType_4
     */

    @Test
    public void UnitTest_checkServiceLinkType_4() {
        assertEquals(true,
                RadioStandard.checkServiceLinkType(3));
    }

    /*
     * UnitTest_checkServiceLinkType_5
     */

    @Test
    public void UnitTest_checkServiceLinkType_5() {
        assertEquals(true, RadioStandard.checkServiceLinkType(4));
    }

    /*
     * UnitTest_checkServiceLinkType_6
     */

    @Test
    public void UnitTest_checkServiceLinkType_6() {
        assertEquals(true, RadioStandard.checkServiceLinkType(5));
    }

    /*
     * UnitTest_checkServiceLinkType_7
     */

    @Test
    public void UnitTest_checkServiceLinkType_7() {
        assertEquals(true, RadioStandard.checkServiceLinkType(6));
    }

    /*
     * UnitTest_checkServiceLinkType_8
     */

    @Test
    public void UnitTest_checkServiceLinkType_8() {
        assertEquals(true, RadioStandard.checkServiceLinkType(7));
    }

    /*
     * UnitTest_checkServiceLinkType_9
     */

    @Test
    public void UnitTest_checkServiceLinkType_9() {
        assertEquals(true, RadioStandard.checkServiceLinkType(8));
    }

    /*
     * UnitTest_checkServiceLinkType_10
     */

    @Test
    public void UnitTest_checkServiceLinkType_10() {
        assertEquals(true, RadioStandard.checkServiceLinkType(9));
    }

    /*
     * UnitTest_checkServiceLinkType_11
     */

    @Test
    public void UnitTest_checkServiceLinkType_11() {
        assertEquals(true, RadioStandard.checkServiceLinkType(10));
    }

    /*
     * UnitTest_checkServiceLinkType_12
     */

    @Test
    public void UnitTest_checkServiceLinkType_12() {
        assertEquals(true, RadioStandard.checkServiceLinkType(11));
    }

    /*
     * UnitTest_checkServiceLinkType_13
     */

    @Test
    public void UnitTest_checkServiceLinkType_13() {
        assertEquals(true, RadioStandard.checkServiceLinkType(12));
    }

    /*
     * UnitTest_checkServiceLinkType_14
     */

    @Test
    public void UnitTest_checkServiceLinkType_14() {
        assertEquals(true, RadioStandard.checkServiceLinkType(13));
    }

    /*
     * UnitTest_checkServiceLinkType_15
     */

    @Test
    public void UnitTest_checkServiceLinkType_15() {
        assertEquals(true, RadioStandard.checkServiceLinkType(14));
    }

    /*
     * UnitTest_checkServiceLinkType_16
     */

    @Test
    public void UnitTest_checkServiceLinkType_16() {
        assertEquals(true, RadioStandard.checkServiceLinkType(15));
    }

    /*
     * UnitTest_checkServiceLinkType_17
     */

    @Test
    public void UnitTest_checkServiceLinkType_17() {
        assertEquals(false, RadioStandard.checkServiceLinkType(16));
    }


    /*
     * UnitTest_getDabChannelTable_1
     */

    @Test
    public void UnitTest_getDabChannelTable_1() {
        //assertEquals(RadioStandard.DAB_CHANNEL_TABLE_EU, RadioStandard.getDabChannelTable(RadioStandard.DAB_CHANNEL_TYPE_EU));
    }

    /*
     * UnitTest_getDabChannelTable_2
     */

    @Test
    public void UnitTest_getDabChannelTable_2() {
        // assertEquals(RadioStandard.DAB_CHANNEL_TABLE_ROW, RadioStandard.getDabChannelTable(RadioStandard.DAB_CHANNEL_TYPE_ROW));
    }

    /*
     * UnitTest_getDabChannelTable_3
     */

    @Test
    public void UnitTest_getDabChannelTable_3() {
        try {
            //RadioStandard.getDabChannelTable(3);// 不正な値
        } catch (UnsupportedOperationException expected) {
            assertEquals(("NOT_SUPPORTED : 3"), expected.getMessage());
        }
    }

    /*
     * UnitTest_getGenre_1
     */

    @Test
    public void UnitTest_getGenre_1() {
        assertEquals(RadioStandard.GENRE_NONE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_NONE));
        assertEquals(RadioStandard.GENRE_NEWS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_NEWS));
        assertEquals(RadioStandard.GENRE_AFFAIRS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_AFFAIRS));
        assertEquals(RadioStandard.GENRE_INFO, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_INFO));
        assertEquals(RadioStandard.GENRE_SPORTS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_SPORT));
        assertEquals(RadioStandard.GENRE_EDUCATE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_EDUCATE));
        assertEquals(RadioStandard.GENRE_DRAMA, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_DRAMA));
        assertEquals(RadioStandard.GENRE_CULTURE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_CULTURE));
        assertEquals(RadioStandard.GENRE_SCIENCE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_SCIENCE));
        assertEquals(RadioStandard.GENRE_VARIED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_VARIED));
        assertEquals(RadioStandard.GENRE_POP_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_POP_M));
        assertEquals(RadioStandard.GENRE_ROCK_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_ROCK_M));
        assertEquals(RadioStandard.GENRE_EASY_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_EASY_M));
        assertEquals(RadioStandard.GENRE_LIGHT_CLASSICAL_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_LIGHT_M));
        assertEquals(RadioStandard.GENRE_SERIOUS_CLASSICAL_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_CLASSICS));
        assertEquals(RadioStandard.GENRE_OTHER_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_OTHER_M));
        assertEquals(RadioStandard.GENRE_WEATHER, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_WEATHER));
        assertEquals(RadioStandard.GENRE_FINANCE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_FINANCE));
        assertEquals(RadioStandard.GENRE_CHILDREN, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_CHILDREN));
        assertEquals(RadioStandard.GENRE_SOCIAL, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_SOCIAL));
        assertEquals(RadioStandard.GENRE_RELIGION, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_RELIGION));
        assertEquals(RadioStandard.GENRE_PHONE_IN, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_PHONE_IN));
        assertEquals(RadioStandard.GENRE_TRAVEL, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_TRAVEL));
        assertEquals(RadioStandard.GENRE_LEISURE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_LEISURE));
        assertEquals(RadioStandard.GENRE_JAZZ, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_JAZZ));
        assertEquals(RadioStandard.GENRE_COUNTRY, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_COUNTRY));
        assertEquals(RadioStandard.GENRE_NATION_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_NATION_M));
        assertEquals(RadioStandard.GENRE_OLDIES, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_OLDIES));
        assertEquals(RadioStandard.GENRE_FOLK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_FOLK));
        assertEquals(RadioStandard.GENRE_DOCUMENT, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_DOCUMENT));
        assertEquals(RadioStandard.GENRE_ALARM_TEST, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_TEST));
        assertEquals(RadioStandard.GENRE_ALARM, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, RadioStandard.RDS_PTY_ALARM));
        assertEquals(RadioStandard.GENRE_NONE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_NONE));
        assertEquals(RadioStandard.GENRE_NEWS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_NEWS));
        assertEquals(RadioStandard.GENRE_INFO, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_INFORM));
        assertEquals(RadioStandard.GENRE_SPORTS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_SPORTS));
        assertEquals(RadioStandard.GENRE_TALK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_TALK));
        assertEquals(RadioStandard.GENRE_ROCK_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_ROCK));
        assertEquals(RadioStandard.GENRE_CLS_ROCK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_CLS_ROCK));
        assertEquals(RadioStandard.GENRE_ADLT_HIT, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_ADLT_HIT));
        assertEquals(RadioStandard.GENRE_SOFT_RCK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_SOFT_RCK));
        assertEquals(RadioStandard.GENRE_TOP_40, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_TOP_40));
        assertEquals(RadioStandard.GENRE_COUNTRY, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_COUNTRY));
        assertEquals(RadioStandard.GENRE_OLDIES, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_OLDIES));
        assertEquals(RadioStandard.GENRE_SOFT, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_SOFT));
        assertEquals(RadioStandard.GENRE_NOSTALGA, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_NOSTALGA));
        assertEquals(RadioStandard.GENRE_JAZZ, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_JAZZ));
        assertEquals(RadioStandard.GENRE_CLASSICAL_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_CLASSICL));
        assertEquals(RadioStandard.GENRE_R_AND_B, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_R_AND_B));
        assertEquals(RadioStandard.GENRE_SOFT_R_AND_B, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_SOFT_R_AND_B));
        assertEquals(RadioStandard.GENRE_LANGUAGE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_LANGUAGE));
        assertEquals(RadioStandard.GENRE_REL_MUSC, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_REL_MUSC));
        assertEquals(RadioStandard.GENRE_REL_TALK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_REL_TALK));
        assertEquals(RadioStandard.GENRE_PERSNLTY, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_PERSNLTY));
        assertEquals(RadioStandard.GENRE_PUBLIC, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_PUBLIC));
        assertEquals(RadioStandard.GENRE_COLLEGE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_COLLEGE));
        assertEquals(RadioStandard.GENRE_HABL_ESP, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_HABL_ESP));
        assertEquals(RadioStandard.GENRE_MUSC_ESP, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_MUSC_ESP));
        assertEquals(RadioStandard.GENRE_HIP_HOP, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_HIP_HOP));
        assertEquals(RadioStandard.GENRE_UNASSIGNED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_UNASSIGNED_1));
        assertEquals(RadioStandard.GENRE_UNASSIGNED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_UNASSIGNED_2));
        assertEquals(RadioStandard.GENRE_WEATHER, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_WEATHER));
        assertEquals(RadioStandard.GENRE_EMERGENCY_TEST, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_TEST));
        assertEquals(RadioStandard.GENRE_EMERGENCY, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RBDS, RadioStandard.RBDS_PTY_ALERT));
        assertEquals(RadioStandard.GENRE_NONE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_NONE));
        assertEquals(RadioStandard.GENRE_NEWS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_NEWS));
        assertEquals(RadioStandard.GENRE_AFFAIRS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_AFFAIRS));
        assertEquals(RadioStandard.GENRE_INFO, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_INFO));
        assertEquals(RadioStandard.GENRE_SPORTS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_SPORT));
        assertEquals(RadioStandard.GENRE_EDUCATE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_EDUCATE));
        assertEquals(RadioStandard.GENRE_DRAMA, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_DRAMA));
        assertEquals(RadioStandard.GENRE_CULTURE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_ARTS));
        assertEquals(RadioStandard.GENRE_SCIENCE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_SCIENCE));
        assertEquals(RadioStandard.GENRE_VARIED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_TALK));
        assertEquals(RadioStandard.GENRE_POP_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_POP));
        assertEquals(RadioStandard.GENRE_ROCK_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_ROCK));
        assertEquals(RadioStandard.GENRE_EASY_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_EASY));
        assertEquals(RadioStandard.GENRE_LIGHT_CLASSICAL_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_CLASSICS1));
        assertEquals(RadioStandard.GENRE_SERIOUS_CLASSICAL_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_CLASSICS2));
        assertEquals(RadioStandard.GENRE_OTHER_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_OTHER_M));
        assertEquals(RadioStandard.GENRE_WEATHER, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_WEATHER));
        assertEquals(RadioStandard.GENRE_FINANCE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_FINANCE));
        assertEquals(RadioStandard.GENRE_CHILDREN, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_CHILDREN));
        assertEquals(RadioStandard.GENRE_SOCIAL, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_FACTUAL));
        assertEquals(RadioStandard.GENRE_RELIGION, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_RELIGION));
        assertEquals(RadioStandard.GENRE_PHONE_IN, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_PHONE_IN));
        assertEquals(RadioStandard.GENRE_TRAVEL, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_TRAVEL));
        assertEquals(RadioStandard.GENRE_LEISURE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_LEISURE));
        assertEquals(RadioStandard.GENRE_JAZZ, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_JAZZ));
        assertEquals(RadioStandard.GENRE_COUNTRY, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_COUNTRY));
        assertEquals(RadioStandard.GENRE_NATION_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_NATION_M));
        assertEquals(RadioStandard.GENRE_OLDIES, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_OLDIES));
        assertEquals(RadioStandard.GENRE_FOLK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_FOLK));
        assertEquals(RadioStandard.GENRE_DOCUMENT, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_DOCUMENT));
        assertEquals(RadioStandard.GENRE_NOT_USED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_NOTUSED1));
        assertEquals(RadioStandard.GENRE_NOT_USED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB, RadioStandard.DAB_PTY_NOTUSED2));
        assertEquals(RadioStandard.GENRE_NONE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_NONE));
        assertEquals(RadioStandard.GENRE_NEWS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_NEWS));
        assertEquals(RadioStandard.GENRE_INFO, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_AFFAIRS));
        assertEquals(RadioStandard.GENRE_SPORTS, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_INFO));
        assertEquals(RadioStandard.GENRE_TALK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_SPORT));
        assertEquals(RadioStandard.GENRE_ROCK_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_EDUCATE));
        assertEquals(RadioStandard.GENRE_CLS_ROCK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_DRAMA));
        assertEquals(RadioStandard.GENRE_ADLT_HIT, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_ARTS));
        assertEquals(RadioStandard.GENRE_SOFT_RCK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_SCIENCE));
        assertEquals(RadioStandard.GENRE_TOP_40, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_TALK));
        assertEquals(RadioStandard.GENRE_COUNTRY, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_POP));
        assertEquals(RadioStandard.GENRE_OLDIES, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_ROCK));
        assertEquals(RadioStandard.GENRE_SOFT, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_EASY));
        assertEquals(RadioStandard.GENRE_NOSTALGA, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_CLASSICS1));
        assertEquals(RadioStandard.GENRE_JAZZ, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_CLASSICS2));
        assertEquals(RadioStandard.GENRE_CLASSICAL_M, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_OTHER_M));
        assertEquals(RadioStandard.GENRE_R_AND_B, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_WEATHER));
        assertEquals(RadioStandard.GENRE_SOFT_R_AND_B, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_FINANCE));
        assertEquals(RadioStandard.GENRE_LANGUAGE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_CHILDREN));
        assertEquals(RadioStandard.GENRE_REL_MUSC, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_FACTUAL));
        assertEquals(RadioStandard.GENRE_REL_TALK, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_RELIGION));
        assertEquals(RadioStandard.GENRE_PERSNLTY, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_PHONE_IN));
        assertEquals(RadioStandard.GENRE_PUBLIC, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_TRAVEL));
        assertEquals(RadioStandard.GENRE_COLLEGE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_LEISURE));
        assertEquals(RadioStandard.GENRE_RESERVED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_JAZZ));
        assertEquals(RadioStandard.GENRE_RESERVED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_COUNTRY));
        assertEquals(RadioStandard.GENRE_RESERVED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_NATION_M));
        assertEquals(RadioStandard.GENRE_RESERVED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_OLDIES));
        assertEquals(RadioStandard.GENRE_RESERVED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_FOLK));
        assertEquals(RadioStandard.GENRE_WEATHER, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_DOCUMENT));
        assertEquals(RadioStandard.GENRE_NOT_USED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_NOTUSED1));
        assertEquals(RadioStandard.GENRE_NOT_USED, RadioStandard.getGenre(RadioStandard.PTY_TYPE_DAB_NORTH_AMERICA, RadioStandard.DAB_PTY_NOTUSED2));
    }

    /*
     * UnitTest_getGenre_2
     */

    @Test
    public void UnitTest_getGenre_2() {
        assertEquals(RadioStandard.GENRE_NONE, RadioStandard.getGenre(5000, RadioStandard.DAB_PTY_NONE));   // 種別不正
    }

    /*
     * UnitTest_getGenre_3
     */

    @Test
    public void UnitTest_getGenre_3() {
        assertEquals(RadioStandard.GENRE_NONE, RadioStandard.getGenre(RadioStandard.PTY_TYPE_RDS, 33));     // PTY不正
    }

}
