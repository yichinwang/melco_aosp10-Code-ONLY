/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDisplayViewConverter.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

bool CameraDisplayViewConverter::isDisplayStsMatchToCameraDisplayView(
    const EDisplayView& view,
    const ECameraDisplaySts status,
    const ETRSCStatus trscSts)
{
    bool passed{false};

    // SYAD3-IF-CAM-D0412
    // [DT]/[HDCC(Gen4)] [Camera Type]= TRSC-CVPM
    switch (trscSts) {
    case ETRSCStatus::STANDBY:
    case ETRSCStatus::PREACTIVE:
    case ETRSCStatus::ACTIVE:
    case ETRSCStatus::SNA:
        passed = true;
        break;
    case ETRSCStatus::CALIBRATING:
    default:
        passed = false;
        break;
    }

    passed &= isDisplayStsMatchToCameraDisplayView(view, status);

    return passed;
}

bool CameraDisplayViewConverter::isDisplayStsMatchToCameraDisplayView(
    const EDisplayView& view,
    const ECameraDisplaySts status)
{
    bool passed{false};

    // SYAD3-IF-CAM-D0412
    // [HDCC]/[DT] [Camera Type]= SVC
    switch (view) {
    case EDisplayView::VIEW_1:
        passed = (status == ECameraDisplaySts::VIEW_1 || status == ECameraDisplaySts::VIEW_12);
        break;
    case EDisplayView::VIEW_2:
        passed = (status == ECameraDisplaySts::VIEW_1 || status == ECameraDisplaySts::VIEW_14);
        break;
    case EDisplayView::VIEW_3:
        passed = (status == ECameraDisplaySts::VIEW_1 || status == ECameraDisplaySts::VIEW_3 ||
                  status == ECameraDisplaySts::VIEW_13);
        break;
    case EDisplayView::VIEW_4:
        passed = (status == ECameraDisplaySts::VIEW_1 || status == ECameraDisplaySts::VIEW_11);
        break;
    case EDisplayView::VIEW_5:
        passed = status == ECameraDisplaySts::VIEW_2;
        break;
    case EDisplayView::VIEW_6:
        passed = status == ECameraDisplaySts::VIEW_4;
        break;
    case EDisplayView::VIEW_7:
        passed = (status == ECameraDisplaySts::VIEW_5 || status == ECameraDisplaySts::VIEW_6 ||
                  status == ECameraDisplaySts::VIEW_7);
        break;
    case EDisplayView::VIEW_8:
        passed = status == ECameraDisplaySts::VIEW_3;
        break;
    default:
        break;
    }

    return passed;
}

bool CameraDisplayViewConverter::convertDisplayStsToCameraDisplayView(
    EDisplayView& view,
    const ECameraDisplaySts status)
{
    bool converted{true};

    switch (status) {
    case ECameraDisplaySts::VIEW_2:  // backup Cam view
        view = EDisplayView::VIEW_5;
        break;
    case ECameraDisplaySts::VIEW_1:  // SVC view
        view = EDisplayView::VIEW_1;
        break;
    case ECameraDisplaySts::VIEW_3:  // FFC view
        view = EDisplayView::VIEW_8;
        break;
    case ECameraDisplaySts::VIEW_4:  // CHMSL view
        view = EDisplayView::VIEW_6;
        break;
    case ECameraDisplaySts::VIEW_5:  // TRG view
    case ECameraDisplaySts::VIEW_6:  // Full left pan TRG view / Left Trailer Tow Camera view
    case ECameraDisplaySts::VIEW_7:  // Full right pan TRG view / Right Trailer Tow Camera view
        view = EDisplayView::VIEW_7;
        break;
    case ECameraDisplaySts::VIEW_11:  // Top + Front View
        view = EDisplayView::VIEW_11;
        break;
    case ECameraDisplaySts::VIEW_12:  // Top + Rear View
        view = EDisplayView::VIEW_12;
        break;
    case ECameraDisplaySts::VIEW_13:  // Front Crosspath View
        view = EDisplayView::VIEW_13;
        break;
    case ECameraDisplaySts::VIEW_14:  // Rear Crosspath View
        view = EDisplayView::VIEW_14;
        break;
    default:
        view = EDisplayView::OFF;
        converted = false;
    }

    return converted;
}
