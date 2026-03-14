/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import android.util.Pair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


@RunWith(MockitoJUnitRunner.class)
public class PopupContainerTest {

    @Mock
    private IBacklightController mBacklightController;

    @Mock
    private PopupManager mPopupManager;

    private PopupContainer mPopupContainer;

    @Before
    public void setUp() throws Exception {
        mPopupContainer = new PopupContainer(mBacklightController, mPopupManager);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new PopupContainer(null, mPopupManager);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg1() {
        new PopupContainer(mBacklightController, null);
    }

    @Test
    public void addAndRemoveWithBacklightOffFalse() {
        final int popupId = 1;
        final int sequenceNumber = 2;
        final boolean backlightOff = false;

        mPopupContainer.add(popupId, sequenceNumber, backlightOff);
        mPopupContainer.removeByPopupId(popupId);

        verify(mBacklightController, never()).turnOff();
    }

    @Test
    public void addAndRemoveWithBacklightOffTrue() {
        final int popupId = 1;
        final int sequenceNumber = 2;
        final boolean backlightOff = true;

        mPopupContainer.add(popupId, sequenceNumber, backlightOff);
        mPopupContainer.removeByPopupId(popupId);

        verify(mBacklightController, times(1)).turnOff();
    }

    @Test
    public void addTwiceAndRemoveWithBacklightOffFalse() {
        final int popupId = 1;
        final int sequenceNumber = 2;
        final boolean backlightOff = false;

        mPopupContainer.add(popupId, sequenceNumber, backlightOff);
        mPopupContainer.add(popupId, sequenceNumber, backlightOff);
        mPopupContainer.removeByPopupId(popupId);

        verify(mBacklightController, never()).turnOff();
    }

    @Test
    public void addTwiceAndRemoveWithBacklightOffTrue() {
        final int popupId = 1;
        final int sequenceNumber = 2;
        final boolean backlightOff = true;

        mPopupContainer.add(popupId, sequenceNumber, backlightOff);
        mPopupContainer.add(popupId, sequenceNumber, backlightOff);
        mPopupContainer.removeByPopupId(popupId);

        verify(mBacklightController, times(1)).turnOff();
    }

    @Test
    public void removeWithoutAdd() {
        final int popupId = 1;

        mPopupContainer.removeByPopupId(popupId);

        verify(mBacklightController, never()).turnOff();
    }

    @Test
    public void addWithoutTurnOffAndWithTurnOffAndRemoveWithTurnOff() {
        final int popupIdWithoutTurnOff = 1;
        final int popupSequenceNumberWithoutTurnOff = 11;
        final int popupIdWithTurnOff = 2;
        final int popupSequenceNumberWithTurnOff = 22;

        mPopupContainer.add(popupIdWithoutTurnOff, popupSequenceNumberWithoutTurnOff, false);
        mPopupContainer.add(popupIdWithTurnOff, popupSequenceNumberWithTurnOff, true);

        mPopupContainer.removeByPopupId(popupIdWithTurnOff);

        verify(mBacklightController, times(1)).turnOff();
    }

    @Test
    public void addWithoutTurnOffAndWithTurnOffAndRemoveWithOutTurnOff() {
        final int popupIdWithoutTurnOff = 1;
        final int popupSequenceNumberWithoutTurnOff = 11;
        final int popupIdWithTurnOff = 2;
        final int popupSequenceNumberWithTurnOff = 22;

        mPopupContainer.add(popupIdWithoutTurnOff, popupSequenceNumberWithoutTurnOff, false);
        mPopupContainer.add(popupIdWithTurnOff, popupSequenceNumberWithTurnOff, true);

        mPopupContainer.removeByPopupId(popupIdWithoutTurnOff);

        verify(mBacklightController, never()).turnOff();
    }

    @Test
    public void addTwoPopupWithTurnOffAndOneRemove() {
        final int popupId1 = 1;
        final int popupSequenceNumber1= 11;
        final int popupId2 = 2;
        final int popupSequenceNumber2= 22;


        mPopupContainer.add(popupId1, popupSequenceNumber1, true);
        mPopupContainer.add(popupId2, popupSequenceNumber2, true);

        mPopupContainer.removeByPopupId(popupId1);

        verify(mBacklightController, never()).turnOff();
    }

    @Test
    public void addTwoPopupWithTurnOffAndTwoRemove() {
        final int popupId1 = 1;
        final int popupSequenceNumber1= 11;
        final int popupId2 = 2;
        final int popupSequenceNumber2= 22;


        mPopupContainer.add(popupId1, popupSequenceNumber1, true);
        mPopupContainer.add(popupId2, popupSequenceNumber2, true);

        mPopupContainer.removeBySequenceId(42);
        mPopupContainer.removeBySequenceId(popupSequenceNumber1);
        mPopupContainer.removeBySequenceId(popupSequenceNumber2);

        verify(mBacklightController, times(1)).turnOff();
    }

    @Test
    public void testRemoveFromContainerWithRemoteException() throws RemoteException {
        final int popupId = 1;
        final int popupSequenceNumber = 11;

        doThrow(RemoteException.class).when(mPopupManager).cancel(popupId, true);
        mPopupContainer.add(popupId, popupSequenceNumber, false);
        assertFalse(mPopupContainer.removeBySequenceId(11));
    }

    @Test
    public void testClearOnShutdown() throws RemoteException {
        int popupsAmount = 3;
        List<Pair<Integer, Integer>> popupsData = new ArrayList<>();
        for (int i = 0; i < popupsAmount; i++) {
            popupsData.add(new Pair<>(i, i));
        }
        popupsData.forEach(p -> mPopupContainer.add(p.first, p.second, false));
        mPopupContainer.clear(true);
        for (int i = 0; i < popupsAmount; i++) {
            verify(mPopupManager, times(1)).cancel(i, true);
        }
    }

    @Test
    public void testClearOnStateTransition() throws RemoteException {
        Pair<Integer, Integer> backlightExpected = new Pair<>(1, 1);
        Pair<Integer, Integer> backlightNotExpected = new Pair<>(2, 2);
        mPopupContainer.add(backlightExpected.first, backlightExpected.second, true);
        mPopupContainer.add(backlightNotExpected.first, backlightNotExpected.second, false);
        mPopupContainer.clear(false);
        verify(mPopupManager, times(1)).cancel(backlightExpected.first, true);
        verifyNoMoreInteractions(mPopupManager);
    }
}
