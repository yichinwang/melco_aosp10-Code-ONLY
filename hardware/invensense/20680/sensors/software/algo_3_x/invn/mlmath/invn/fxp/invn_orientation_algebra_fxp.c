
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
#include "invn_orientation_algebra_fxp.h"

void invn_math_convert_to_body_fxp(uint16_t orientation, const int32_t *input, int32_t *output)
{
    output[0] = input[orientation      & 0x03] * SIGNSET(orientation & 0x004);
    output[1] = input[(orientation>>3) & 0x03] * SIGNSET(orientation & 0x020);
    output[2] = input[(orientation>>6) & 0x03] * SIGNSET(orientation & 0x100);
}

void invn_math_convert_to_chip_fxp(uint16_t orientation, const int32_t *input, int32_t *output)
{
    output[orientation & 0x03]      = input[0] * SIGNSET(orientation & 0x004);
    output[(orientation>>3) & 0x03] = input[1] * SIGNSET(orientation & 0x020);
    output[(orientation>>6) & 0x03] = input[2] * SIGNSET(orientation & 0x100);
}


void invn_math_convert_to_body_with_scale_fxp(uint16_t orientation,
                                    int32_t scale,
                                    const int32_t *input, int32_t *output)
{
    output[0] = invn_math_mult_q30_fxp(input[orientation & 0x03] *
                             SIGNSET(orientation & 0x004), scale);
    output[1] = invn_math_mult_q30_fxp(input[(orientation>>3) & 0x03] *
                             SIGNSET(orientation & 0x020), scale);
    output[2] = invn_math_mult_q30_fxp(input[(orientation>>6) & 0x03] *
                             SIGNSET(orientation & 0x100), scale);
}

void invn_math_col_major_triad_NED_fxp(const int32_t *accel, const int32_t *compass, int32_t *rot_q30)
{
//if (norm(accel)==0 || norm(compass)==0 )%|| norm(accel)> 1.1)
//    q=qCurrent;
//    return
//end
//
//Z = accel/norm(accel);
//compass = compass/norm(compass);
//
//X = cross(compass, Z);
//X = X/norm(X);
//Y = cross(Z, X);
//
//R = [X, Y, Z]';
//q = dcmToQuat(R);

    int32_t tmp;
    int32_t R[9];//rot[9];
    int32_t *X, *Y, *Z;
    int32_t shift, pow2;

    X = R;
    Y = (int32_t*)(R+3);
    Z = (int32_t*)(R+6);

   // Normalize
	tmp = (int32_t)((	(int64_t)accel[0] * accel[0] + 
                    (int64_t)accel[1] * accel[1] + 
                    (int64_t)accel[2] * accel[2]) >> 30) ;

    tmp = invn_math_inv_sqrt_q30_fxp(tmp, &pow2);
	if (tmp > 0)
	{
        shift = 30 - pow2;
		Z[0] = (int32_t)(((int64_t)accel[0] * tmp) >> shift) ;
		Z[1] = (int32_t)(((int64_t)accel[1] * tmp) >> shift) ;
		Z[2] = (int32_t)(((int64_t)accel[2] * tmp) >> shift) ;
	}
	else
		return;


    // Cross product Z x compass and get Y
    // Cross Vert x compass --> North direction
    Y[0] = (int32_t)((	(int64_t)Z[1] * compass[2] - (int64_t)Z[2] * compass[1]) >> 30);
    Y[1] = (int32_t)((	(int64_t)Z[2] * compass[0] - (int64_t)Z[0] * compass[2]) >> 30);
    Y[2] = (int32_t)((	(int64_t)Z[0] * compass[1] - (int64_t)Z[1] * compass[0]) >> 30);

    tmp = (int32_t)((	(int64_t)Y[0] * Y[0] + 
                    (int64_t)Y[1] * Y[1] + 
                    (int64_t)Y[2] * Y[2]) >> 30) ;

    tmp = invn_math_inv_sqrt_q30_fxp(tmp, &pow2);
	if (tmp > 0)
	{
        shift = 30 - pow2;
		Y[0] = (int32_t)(((int64_t)Y[0] * tmp) >> shift) ;
		Y[1] = (int32_t)(((int64_t)Y[1] * tmp) >> shift) ;
		Y[2] = (int32_t)(((int64_t)Y[2] * tmp) >> shift) ;
	}
	else
		return;

    // Cross product: YxZ and get X
    // Cross Vert x East -- > North direction
    // Result is unit norm since both vectors are normalized.
    X[0] = (int32_t)((	(int64_t)Y[1] * Z[2] - (int64_t)Y[2] * Z[1]) >> 30);
    X[1] = (int32_t)((	(int64_t)Y[2] * Z[0] - (int64_t)Y[0] * Z[2]) >> 30);
    X[2] = (int32_t)((	(int64_t)Y[0] * Z[1] - (int64_t)Y[1] * Z[0]) >> 30);

	rot_q30[0] = R[0];
	rot_q30[3] = R[1];
	rot_q30[6] = R[2];

	rot_q30[1] = R[3];
	rot_q30[4] = R[4];
	rot_q30[7] = R[5];

	rot_q30[2] = R[6];
	rot_q30[5] = R[7];
	rot_q30[8] = R[8];

	//inv_rotation_to_quaternion_fxp(rot, quat);


    return;
}

void invn_math_col_major_triad_ENU_fxp(const int32_t *accel, const int32_t *compass, int32_t *rot_q30)
{
//if (norm(accel)==0 || norm(compass)==0 )%|| norm(accel)> 1.1)
//    q=qCurrent;
//    return
//end
//
//Z = accel/norm(accel);
//compass = compass/norm(compass);
//
//X = cross(compass, Z);
//X = X/norm(X);
//Y = cross(Z, X);
//
//R = [X, Y, Z]';
//q = dcmToQuat(R);

    int32_t tmp;
    int32_t R[9];//,rot[9];
    int32_t *X, *Y, *Z;
    int32_t shift, pow2;

    X = R;
    Y = (int32_t*)(R+3);
    Z = (int32_t*)(R+6);

   // Normalize
	tmp = (int32_t)((	(int64_t)accel[0] * accel[0] + 
                    (int64_t)accel[1] * accel[1] + 
                    (int64_t)accel[2] * accel[2]) >> 30) ;

    tmp = invn_math_inv_sqrt_q30_fxp(tmp, &pow2);
	if (tmp > 0)
	{
        shift = 30 - pow2;
		Z[0] = (int32_t)(((int64_t)accel[0] * tmp) >> shift) ;
		Z[1] = (int32_t)(((int64_t)accel[1] * tmp) >> shift) ;
		Z[2] = (int32_t)(((int64_t)accel[2] * tmp) >> shift) ;
	}
	else
		return;

	/*
	X[0] = - mag[2] * Z[1] + mag[1] * Z[2];
	X[1] =   mag[2] * Z[0] - mag[0] * Z[2];
	X[2] = - mag[1] * Z[0] + mag[0] * Z[1];
	*/

    // Cross product compass x Z and get X
    X[0] = (int32_t)((	- (int64_t)Z[1] * compass[2] + (int64_t)Z[2] * compass[1]) >> 30);
    X[1] = (int32_t)((	- (int64_t)Z[2] * compass[0] + (int64_t)Z[0] * compass[2]) >> 30);
    X[2] = (int32_t)((	- (int64_t)Z[0] * compass[1] + (int64_t)Z[1] * compass[0]) >> 30);

    tmp = (int32_t)((	(int64_t)X[0] * X[0] + 
                    (int64_t)X[1] * X[1] + 
                    (int64_t)X[2] * X[2]) >> 30) ;

    tmp = invn_math_inv_sqrt_q30_fxp(tmp, &pow2);
	if (tmp > 0)
	{
        shift = 30 - pow2;
		X[0] = (int32_t)(((int64_t)X[0] * tmp) >> shift) ;
		X[1] = (int32_t)(((int64_t)X[1] * tmp) >> shift) ;
		X[2] = (int32_t)(((int64_t)X[2] * tmp) >> shift) ;
	}
	else
		return;

	/*
	Y[0] = - Z[2] * X[1] + Z[1] * X[2];
	Y[1] =   Z[2] * X[0] - Z[0] * X[2];
	Y[2] = - Z[1] * X[0] + Z[0] * X[1];
	*/

    // Cross product: ZxX and get Y
    Y[0] = (int32_t)((	- (int64_t)X[1] * Z[2] + (int64_t)X[2] * Z[1]) >> 30);
    Y[1] = (int32_t)((	- (int64_t)X[2] * Z[0] + (int64_t)X[0] * Z[2]) >> 30);
    Y[2] = (int32_t)((	- (int64_t)X[0] * Z[1] + (int64_t)X[1] * Z[0]) >> 30);


    rot_q30[0] = R[0];
	rot_q30[3] = R[1];
	rot_q30[6] = R[2];

	rot_q30[1] = R[3];
	rot_q30[4] = R[4];
	rot_q30[7] = R[5];

	rot_q30[2] = R[6];
	rot_q30[5] = R[7];
	rot_q30[8] = R[8];

	//inv_rotation_to_quaternion_fxp(rot, quat);
    return;
}

void invn_math_triad_NED_fxp(const int32_t *accel, const int32_t *compass, int32_t *quat_q30)
{
//if (norm(accel)==0 || norm(compass)==0 )%|| norm(accel)> 1.1)
//    q=qCurrent;
//    return
//end
//
//Z = accel/norm(accel);
//compass = compass/norm(compass);
//
//X = cross(compass, Z);
//X = X/norm(X);
//Y = cross(Z, X);
//
//R = [X, Y, Z]';
//q = dcmToQuat(R);

    int32_t tmp;
    int32_t R[9];
    int32_t *X, *Y, *Z;
    int32_t shift, pow2;

    X = R;
    Y = (int32_t*)(R+3);
    Z = (int32_t*)(R+6);

   // Normalize
	tmp = (int32_t)((	(int64_t)accel[0] * accel[0] + 
                    (int64_t)accel[1] * accel[1] + 
                    (int64_t)accel[2] * accel[2]) >> 30) ;

    tmp = invn_math_inv_sqrt_q30_fxp(tmp, &pow2);
	if (tmp > 0)
	{
        shift = 30 - pow2;
		Z[0] = (int32_t)(((int64_t)accel[0] * tmp) >> shift) ;
		Z[1] = (int32_t)(((int64_t)accel[1] * tmp) >> shift) ;
		Z[2] = (int32_t)(((int64_t)accel[2] * tmp) >> shift) ;
	}
	else
		return;


    // Cross product Z x compass and get X
    // Cross Vert x compass --> North direction
    Y[0] = (int32_t)((	(int64_t)Z[1] * compass[2] - (int64_t)Z[2] * compass[1]) >> 30);
    Y[1] = (int32_t)((	(int64_t)Z[2] * compass[0] - (int64_t)Z[0] * compass[2]) >> 30);
    Y[2] = (int32_t)((	(int64_t)Z[0] * compass[1] - (int64_t)Z[1] * compass[0]) >> 30);

    tmp = (int32_t)((	(int64_t)Y[0] * Y[0] + 
                    (int64_t)Y[1] * Y[1] + 
                    (int64_t)Y[2] * Y[2]) >> 30) ;

    tmp = invn_math_inv_sqrt_q30_fxp(tmp, &pow2);
	if (tmp > 0)
	{
        shift = 30 - pow2;
		Y[0] = (int32_t)(((int64_t)Y[0] * tmp) >> shift) ;
		Y[1] = (int32_t)(((int64_t)Y[1] * tmp) >> shift) ;
		Y[2] = (int32_t)(((int64_t)Y[2] * tmp) >> shift) ;
	}
	else
		return;

    // Cross product: YxZ and get X
    // Cross Vert x East -- > North direction
    // Result is unit norm since both vectors are normalized.
    X[0] = (int32_t)((	(int64_t)Y[1] * Z[2] - (int64_t)Y[2] * Z[1]) >> 30);
    X[1] = (int32_t)((	(int64_t)Y[2] * Z[0] - (int64_t)Y[0] * Z[2]) >> 30);
    X[2] = (int32_t)((	(int64_t)Y[0] * Z[1] - (int64_t)Y[1] * Z[0]) >> 30);

    invn_math_matrix_to_quat_fxp(R, quat_q30);

    return;
}
