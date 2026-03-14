/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerDisplayViewConverter.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

bool TrailerDisplayViewConverter::isTrailerViewReqMatchToTrailerDisplayView(
    const ETrailerDisplayView& dispView,
    const ETrailerViewReq viewReq)
{
    bool passed{false};

    switch (dispView) {
    case ETrailerDisplayView::VIEW_1:
    case ETrailerDisplayView::VIEW_2:
    case ETrailerDisplayView::VIEW_3:
    case ETrailerDisplayView::VIEW_4:
        passed = viewReq == ETrailerViewReq::VIEW_1;
        break;
    case ETrailerDisplayView::VIEW_5:
        passed = viewReq == ETrailerViewReq::VIEW_2;
        break;
    case ETrailerDisplayView::VIEW_6:
        passed = viewReq == ETrailerViewReq::VIEW_3;
        break;
    case ETrailerDisplayView::VIEW_7:
        passed = viewReq == ETrailerViewReq::VIEW_4;
        break;
    case ETrailerDisplayView::VIEW_8:
        passed = viewReq == ETrailerViewReq::VIEW_5;
        break;
    default:
        break;
    }

    return passed;
}

bool TrailerDisplayViewConverter::convertTrailerViewReqToTrailerDisplayView(
    ETrailerDisplayView& dispView,
    const ETrailerViewReq viewReq)
{
    bool converted{true};

    switch (viewReq) {
    case ETrailerViewReq::VIEW_1:  // Trailer SVC view
        dispView = ETrailerDisplayView::VIEW_1;
        break;
    case ETrailerViewReq::VIEW_2:  // Rear Trailer camera view
        dispView = ETrailerDisplayView::VIEW_5;
        break;
    case ETrailerViewReq::VIEW_3:  // Front Trailer camera view
        dispView = ETrailerDisplayView::VIEW_6;
        break;
    case ETrailerViewReq::VIEW_4:  // Left Trailer camera view
        dispView = ETrailerDisplayView::VIEW_7;
        break;
    case ETrailerViewReq::VIEW_5:  // Right Trailer Camera
        dispView = ETrailerDisplayView::VIEW_8;
        break;
    default:
        dispView = ETrailerDisplayView::OFF;
        converted = false;
    }

    return converted;
}
