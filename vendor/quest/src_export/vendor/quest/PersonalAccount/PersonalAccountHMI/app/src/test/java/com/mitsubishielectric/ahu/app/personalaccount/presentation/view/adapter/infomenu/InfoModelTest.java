package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.infomenu;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class InfoModelTest {

    private InfoModel infoModel;

    @Before
    public void setUp() throws Exception {
        infoModel = new InfoModel();
    }

    @After
    public void tearDown() throws Exception {
        infoModel = null;
    }

    @Test
    public void getInfoTitle() {
        assertEquals(0, infoModel.getInfoTitle());
    }

    @Test
    public void setInfoTitle() {
        infoModel.setInfoTitle(1);
        assertEquals(1, infoModel.getInfoTitle());
    }

    @Test
    public void getInfoDrawable() {
        assertEquals(0, infoModel.getInfoDrawable());
    }

    @Test
    public void setInfoDrawable() {
        infoModel.setInfoDrawable(1);
        assertEquals(1, infoModel.getInfoDrawable());
    }

    @Test
    public void getInfoItems() {
        assertEquals(0, infoModel.getInfoItems().size());
    }

    @Test
    public void setInfoItems() {
        List<Integer> list = new ArrayList<>();
        list.add(1);
        infoModel.setInfoItems(list);
        assertEquals(1, infoModel.getInfoItems().size());
    }
}