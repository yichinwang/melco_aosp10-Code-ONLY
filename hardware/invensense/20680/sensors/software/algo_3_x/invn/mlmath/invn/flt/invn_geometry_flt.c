//----------------------------------------------------------------------------- 
/*
    Copyright © 2014-2015 InvenSense Inc. Portions Copyright © 2014-2015 Movea. All rights reserved.

    This software, related documentation and any modifications thereto (collectively “Software”) is subject
    to InvenSense and its licensors' intellectual property rights under U.S. and international copyright
    and other intellectual property rights laws.

    InvenSense and its licensors retain all intellectual property and proprietary rights in and to the Software
    and any use, reproduction, disclosure or distribution of the Software without an express license agreement
    from InvenSense is strictly prohibited.
*/
//-----------------------------------------------------------------------------
#include "invn_geometry_flt.h"

float invn_math_norm_3d_flt(const float x[3])
{
    return sqrtf(x[0]*x[0]+x[1]*x[1]+x[2]*x[2]);
}

void invn_math_cross_product_flt(const float x[3], const float y[3], float *cgcross)  
{
    cgcross[0] = (float)x[1] * y[2] - (float)x[2] * y[1];
    cgcross[1] = (float)x[2] * y[0] - (float)x[0] * y[2];
    cgcross[2] = (float)x[0] * y[1] - (float)x[1] * y[0];
}

void invn_math_normalize_flt(int32_t *vec, int32_t length)
{
    float normSF = 0;
    int32_t ii;
    for (ii = 0; ii < length; ii++) {
        normSF +=
            INVN_FXP_TO_FLT(vec[ii],30) * INVN_FXP_TO_FLT(vec[ii],30);
    }
    if (normSF > 0) {
        normSF = 1.f / sqrtf(normSF);
        for (ii = 0; ii < length; ii++) {
            vec[ii] = (int32_t)((float)vec[ii] * normSF);
        }
    } else {
        vec[0] = 1073741824L;
        for (ii = 1; ii < length; ii++) {
            vec[ii] = 0;
        }
    }
}

float invn_math_angle_diff_flt(float ang1, float ang2)
{
    float d;
    ang1 = invn_math_wrap_angle_flt(ang1);
    ang2 = invn_math_wrap_angle_flt(ang2);
    d = ang1 - ang2;
    if (d > M_PI)
        d -= 2 * (float)M_PI;
    else if (d < -(float)M_PI)
        d += 2 * (float)M_PI;
    return d;
}

float invn_math_wrap_angle_flt(float angle)
{
    if (angle > M_PI)
        return angle - 2 * (float)M_PI;
    else if (angle <= -(float)M_PI)
        return angle + 2 * (float)M_PI;
    else
        return angle;
}

float invn_math_quat_to_angle_flt(const int32_t *quat) 
{
    float quat0 = (float)quat[0] / 1073741824;
    if (quat0 > 1.0f) {
        quat0 = 1.0f;
    } else if (quat0 < -1.0f) {
        quat0 = -1.0f;
    }

    return acosf(quat0)*2.f*180.f/((float)M_PI);
}
