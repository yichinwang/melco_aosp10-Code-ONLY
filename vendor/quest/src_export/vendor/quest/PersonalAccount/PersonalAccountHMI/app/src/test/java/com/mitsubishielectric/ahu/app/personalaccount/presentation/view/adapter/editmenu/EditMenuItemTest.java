package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

public class EditMenuItemTest {

    private EditMenuItem editMenuItem;

    @Before
    public void setUp() throws Exception {
        editMenuItem = new EditMenuItem(hmi.common.resources.R.string.pa_text_edit_profile_list_item_delete_profile);
    }

    @After
    public void tearDown() throws Exception {
        editMenuItem = null;
    }


    @Test
    public void getMenuName() {
        int name = editMenuItem.getMenuName();
        assertEquals(hmi.common.resources.R.string.pa_text_edit_profile_list_item_delete_profile, name);
    }

    @Test
    public void getListItemType() {
        int type = editMenuItem.getListItemType();
        assertEquals(EditMenuItem.TYPE_LIST, type);
    }

    @Test
    public void setListItemType() {
        editMenuItem.setListItemType(EditMenuItem.TYPE_RADIO);
        int type = editMenuItem.getListItemType();
        assertEquals(EditMenuItem.TYPE_RADIO, type);
    }

    @Test
    public void getRadio1Name() {
        assertNull(editMenuItem.getRadio1Name());
    }

    @Test
    public void setRadio1Name() {
        editMenuItem.setRadio1Name("radio1");
        assertEquals(editMenuItem.getRadio1Name(), "radio1");
    }

    @Test
    public void getRadio2Name() {
        assertNull(editMenuItem.getRadio2Name());
    }

    @Test
    public void setRadio2Name() {
        editMenuItem.setRadio2Name("radio2");
        assertEquals(editMenuItem.getRadio2Name(), "radio2");
    }

    @Test
    public void getRadio3Name() {
        assertNull(editMenuItem.getRadio3Name());
    }

    @Test
    public void setRadio3Name() {
        editMenuItem.setRadio3Name("radio3");
        assertEquals(editMenuItem.getRadio3Name(), "radio3");
    }

    @Test
    public void isAffectedByDd() {
        assertTrue(editMenuItem.isAffectedByDd());
    }

    @Test
    public void isRadio1TextType() {
        assertTrue(editMenuItem.isRadio1TextType());
    }

    @Test
    public void isRadio2TextType() {
        assertTrue(editMenuItem.isRadio2TextType());
    }

    @Test
    public void isRadio3TextType() {
        assertTrue(editMenuItem.isRadio3TextType());
    }

    @Test
    public void getRadio1Type() {

        assertEquals(EditMenuItem.RADIO_TYPE_TEXT, editMenuItem.getRadio1Type());
    }

    @Test
    public void setRadio1Type() {
        editMenuItem.setRadio1Type(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO);
        assertEquals(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO, editMenuItem.getRadio1Type());
    }

    @Test
    public void getRadio2Type() {
        assertEquals(EditMenuItem.RADIO_TYPE_TEXT, editMenuItem.getRadio2Type());
    }

    @Test
    public void setRadio2Type() {
        editMenuItem.setRadio2Type(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO);
        assertEquals(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO, editMenuItem.getRadio2Type());
    }

    @Test
    public void getRadio3Type() {
        assertEquals(EditMenuItem.RADIO_TYPE_TEXT, editMenuItem.getRadio3Type());
    }

    @Test
    public void setRadio3Type() {
        editMenuItem.setRadio3Type(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO);
        assertEquals(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO, editMenuItem.getRadio3Type());
    }

    @Test
    public void getMenuHint() {
        assertEquals(EditMenuManager.EMPTY, editMenuItem.getMenuHint());
    }

    @Test
    public void setMenuHint() {
        editMenuItem.setMenuHint("hint");
        assertEquals("hint", editMenuItem.getMenuHint());
    }

    @Test
    public void getNavDrawable() {
        assertNotEquals(0, editMenuItem.getNavDrawable());
    }

    @Test
    public void setNavDrawable() {
        editMenuItem.setNavDrawable(1);
        assertEquals(1, editMenuItem.getNavDrawable());
    }

    @Test
    public void getRadio1Drawable() {
        assertEquals(0, editMenuItem.getRadio1Drawable());
    }

    @Test
    public void setRadio1Drawable() {
        editMenuItem.setRadio1Drawable(1);
        assertEquals(1, editMenuItem.getRadio1Drawable());
    }

    @Test
    public void getRadio2Drawable() {
        assertEquals(0, editMenuItem.getRadio2Drawable());
    }

    @Test
    public void setRadio2Drawable() {
        editMenuItem.setRadio2Drawable(1);
        assertEquals(1, editMenuItem.getRadio2Drawable());
    }

    @Test
    public void getRadio3Drawable() {
        assertEquals(0, editMenuItem.getRadio3Drawable());
    }

    @Test
    public void setRadio3Drawable() {
        editMenuItem.setRadio3Drawable(1);
        assertEquals(1, editMenuItem.getRadio3Drawable());
    }
}