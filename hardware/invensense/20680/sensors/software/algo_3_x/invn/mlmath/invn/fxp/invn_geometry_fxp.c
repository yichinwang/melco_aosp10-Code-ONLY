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
#include "invn_geometry_fxp.h"

int32_t invn_math_scalar_product_fxp(const int32_t x_q30[3], const int32_t y_q30[3])
{
	return invn_math_mult_q30_fxp(x_q30[0], y_q30[0]) + invn_math_mult_q30_fxp(x_q30[1], y_q30[1]) + invn_math_mult_q30_fxp(x_q30[2], y_q30[2]);
}

void invn_math_quat_to_rotation_vector_fxp(const int32_t *quat_q30, int32_t *rot_q30)
{
    rot_q30[0] = quat_q30[1];
    rot_q30[1] = quat_q30[2];
    rot_q30[2] = quat_q30[3];

    if (quat_q30[0] < 0.0) {
        rot_q30[0] = -rot_q30[0];
        rot_q30[1] = -rot_q30[1];
        rot_q30[2] = -rot_q30[2];
    }
}

int32_t invn_math_atan2_q15_fxp(int32_t y_q15, int32_t x_q15)
{
    int32_t absy, absx, maxABS, tmp, tmp2, tmp3, Z, angle;
    static int32_t constA7[4] = {32740, -10503,  4751, -1254}; // int32(2^15*[0.999133448222780 -0.320533292381664 0.144982490144465,-0.038254464970299]); %7th order
    static int32_t PI15 = 102944; // int32(2^15*pi): pi in Q15

    absx=ABS(x_q15);
    absy=ABS(y_q15);

    maxABS=MAX(absx, absy);
    // SCALE arguments down to protect from roundoff loss due to 1/x operation.
    //% Threshold for scaling found by numericaly simulating arguments
    //% to yield optimal (minimal) error of less than 0.01 deg through
    //% entire range (for Chebycheff order 7).
//    while ( maxABS >> 13) {  --> Or it can be done this way if DMP code is more efficient
    while ( maxABS > 8192L) {
            maxABS=maxABS/2;
            absx=absx/2;
            absy=absy/2;
    }

    {
        if (absx >= absy) // (0, pi/4]: tmp = abs(y)/abs(x);
            tmp = invn_math_mult_q15_fxp(absy, invn_math_inverse_q15_fxp(absx));
        else             // (pi/4, pi/2): tmp = abs(x)/abs(y);
            tmp = invn_math_mult_q15_fxp(absx, invn_math_inverse_q15_fxp(absy));

        tmp2=invn_math_mult_q15_fxp(tmp, tmp);
         // Alternatively:
        tmp3 = invn_math_mult_q15_fxp(constA7[3], tmp2);
        tmp3 = invn_math_mult_q15_fxp(constA7[2] + tmp3, tmp2);
        tmp3 = invn_math_mult_q15_fxp(constA7[1] + tmp3, tmp2);
        Z    = invn_math_mult_q15_fxp(constA7[0] + tmp3, tmp);

        if (absx < absy)
            Z = PI15/2 - Z;

        if (x_q15 < 0) { // second and third quadrant
            if (y_q15 < 0)
                Z = -PI15 + Z;
            else
                Z = PI15 - Z;
        }
        else { // fourth quadrant
            if (y_q15 < 0)
                Z = -Z;
        }
        angle = Z; // Note the result is angle in radians, expressed in Q15.
    }
    return angle;
}


int32_t invn_math_sin_q15_fxp(int32_t x_q15)
{
    // http://devmaster.net/forums/topic/4648-fast-and-accurate-sinecosine/
    // Method is based on a parabola fit for the sine function. Q, P are chosen to minimize error.
    // Input argument, constants and calculations are Q15. 
    // Argument (scaled Q15) must reside between (-pi, pi).
    // For more accurate results, use the Q29 version.
    int32_t PI15 = 102944L;
    int32_t two_over_pi = 20861L; // int32(2/pi*2^15)
    int32_t Q = 25395L; // = int32(0.775*2^15)
    int32_t P = 7373L; // = int32(0.225*2^15)
    int32_t small_angle = 6131L; // = int32(0.1871*2^15) Angle threshold for better accuracy, about 10.7 deg.
    int32_t y, absx;
    
    // Early cop-out for smaller angles:
    if (ABS(x_q15) < small_angle)
        return x_q15; 
    // Fix for arguments outside (-pi, pi)
    if (ABS(x_q15) > PI15)
        x_q15 = x_q15%(2*PI15);
    if (x_q15>PI15)
        x_q15 = x_q15 - 2*PI15;
    if (x_q15<-102944L)
        x_q15 = x_q15 + 2*PI15;
    // First iteration
    // y = x*(B  - C * abs(x))  Scale. As a result B=2, C=1.
    // y = x*(2 - abs(x)) after scaling.
    x_q15 = invn_math_mult_q15_fxp(x_q15, two_over_pi); //
    absx = ABS(x_q15);
    y = invn_math_mult_q15_fxp( x_q15, (2L<<15) - absx );
    // Second iteration
    //  %y = Q * y + P * y * abs(y) = y *(Q + P*abs(y))
    y = invn_math_mult_q15_fxp( y, Q + invn_math_mult_q15_fxp( P, ABS(y) ) );

    return y;
}

int32_t invn_math_cos_q15_fxp(int32_t x_q15)
{
    int32_t pi_over_2 = 51472L; // int32(pi/2*2^15)
    int32_t PI15 = 102944L;
    // Fix for arguments larger than (-pi, pi)
    if (ABS(x_q15) > PI15)
        x_q15 = x_q15%(2*PI15);
    if (x_q15>PI15)
        x_q15 = x_q15 - 2*PI15;
    if (x_q15<-102944L)
        x_q15 = x_q15 + 2*PI15;

    if (x_q15 < 0)
        x_q15 = x_q15 + pi_over_2;
    else
        x_q15 = pi_over_2 - x_q15;

    return invn_math_sin_q15_fxp(x_q15);
}

int32_t invn_math_sin_q30_fxp(int32_t x_q29)
{
    // http://devmaster.net/forums/topic/4648-fast-and-accurate-sinecosine/
    // Method is based on a parabola fit for the sine function. Q, P are chosen to minimize error.
    // Input argument, constants and calculations are Q29. Result is promoted to Q30 before return.
    // Argument (scaled Q29) must reside between (-pi, pi).
    int32_t two_over_pi = 341782638L; // int32(2/pi*2^29)
    int32_t Q = 416074957L; // = int32(0.775*2^29)
    int32_t P = 120795955L; // = int32(0.225*2^29)
    int32_t small_angle = 100448548L; // = int32(0.1871*2^29) Angle threshold for better accuracy, about 10.7 deg.
    int32_t y, absx;
    
    // Early cop-out for smaller angles:
    if (ABS(x_q29) < small_angle)
        return x_q29<<1; // Promote to 30 bits. Note this is a signed-int shift.
    // First iteration
    // y = x*(B  - C * abs(x))  Scale. As a result B=2, C=1.
    // y = x*(2 - abs(x)) after scaling.
    x_q29 = invn_math_mult_q29_fxp(x_q29, two_over_pi); //
    absx = ABS(x_q29);
    y = invn_math_mult_q29_fxp( x_q29, (2L<<29) - absx );
    // Second iteration
    //  %y = Q * y + P * y * abs(y) = y *(Q + P*abs(y))
    y = invn_math_mult_q29_fxp( y, Q + invn_math_mult_q29_fxp( P, ABS(y) ) );

    return y<<1;// Promote to 30 bits. Note this is a signed-int shift.
}

int32_t invn_math_cos_q30_fxp(int32_t x_q29)
{
    // Input argument, constants and calculations are Q29. Result is promoted to Q30 before return  
    int32_t pi_over_2 = 843314857L;

    if (x_q29 < 0)
        x_q29 = x_q29 + pi_over_2;
    else
        x_q29 = pi_over_2 - x_q29;

    return invn_math_sin_q30_fxp(x_q29);
}
