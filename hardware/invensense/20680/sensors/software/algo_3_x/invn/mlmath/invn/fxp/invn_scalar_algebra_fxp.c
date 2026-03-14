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
#include "invn_scalar_algebra_fxp.h"


int32_t invn_math_mult_qfix_fxp(int32_t a, int32_t b, uint8_t qfix)
{
#ifdef UMPL_ELIMINATE_64BIT
    int32_t result;
    result = (int32_t)((float)a * b / (1L << qfix));
    return result;
#else
    int64_t temp;
    int32_t result;
    temp = (int64_t)a * b;
    result = (int32_t)(temp >> qfix);
    return result;
#endif
} 
int32_t invn_math_mult_q15_fxp(int32_t a_q15, int32_t b_q15)
{
	int32_t out = (int32_t)(((int64_t)a_q15 * (int64_t)b_q15) >> 15);
	return out;
}

int32_t invn_math_mult_q29_fxp(int32_t a_q29, int32_t b_q29)
{
#ifdef UMPL_ELIMINATE_64BIT
    int32_t result;
    result = (int32_t)((float)a_q29 * b_q29 / (1L << 29));
    return result;
#else
    int64_t temp;
    int32_t result;
    temp = (int64_t)a_q29 * b_q29;
    result = (int32_t)(temp >> 29);
    return result;
#endif
}

int32_t invn_math_mult_q30_fxp(int32_t a_q30, int32_t b_q30)
{
#ifdef UMPL_ELIMINATE_64BIT
    int32_t result;
    result = (int32_t)((float)a_q30 * b_q30 / (1L << 30));
    return result;
#else
    int64_t temp;
    int32_t result;
    temp = (int64_t)a_q30 * b_q30;
    result = (int32_t)(temp >> 30);
    return result;
#endif
}


#ifndef UMPL_ELIMINATE_64BIT
	int32_t invn_math_fast_divide_q30_fxp(int32_t a_q30, int32_t b_q30)
	{
		int64_t temp;
		int32_t result;
		temp = (((int64_t)a_q30) << 30) / b_q30;
		result = (int32_t)temp;
		return result;
	}
	int32_t invn_math_shift_mult_fxp(int32_t a, int32_t b, int32_t shift)
	{
		int32_t result;
		result = (int32_t)(((int64_t)a * b) >> shift);
		return result;
	}
#endif


static uint16_t inv_row_2_scale(const int8_t *row)
{
    uint16_t b;

    if (row[0] > 0)
        b = 0;
    else if (row[0] < 0)
        b = 4;
    else if (row[1] > 0)
        b = 1;
    else if (row[1] < 0)
        b = 5;
    else if (row[2] > 0)
        b = 2;
    else if (row[2] < 0)
        b = 6;
    else
        b = 7; // error
    return b;
}

uint16_t invn_math_matrix_to_scalar_fxp(const int8_t *mtx)
{

    uint16_t scalar;

    /*
       XYZ  010_001_000 Identity Matrix
       XZY  001_010_000
       YXZ  010_000_001
       YZX  000_010_001
       ZXY  001_000_010
       ZYX  000_001_010
     */

    scalar = inv_row_2_scale(mtx);
    scalar |= inv_row_2_scale(mtx + 3) << 3;
    scalar |= inv_row_2_scale(mtx + 6) << 6;


    return scalar;
}

int32_t invn_math_inv_sqrt_fxp(int32_t x0_q30, int32_t*rempow)
{
    //% Inverse sqrt NR in the neighborhood of 1.3>x>=0.65
    //% x(k+1) = x(k)*(3 - x0*x(k)^2)

    //% Seed equals 1. Works best in this region.
    //xx0 = int32(1*2^30);

    int32_t oneoversqrt2, oneandhalf, x0_2;
    uint32_t xx;
	int32_t pow2, sq2scale, nr_iters;
    //int32_t upscale, sqrt_upscale, upsclimit;
    //int32_t downscale, sqrt_downscale, downsclimit;

    // Precompute some constants for efficiency
    //% int32(2^30*1/sqrt(2))
    oneoversqrt2=759250125L;
    //% int32(1.5*2^30);
    oneandhalf=1610612736L;

    //// Further scaling into optimal region saves one or more NR iterations. Maps into region (.9, 1.1)
    //// int32(0.9/log(2)*2^30)
    //upscale = 1394173804L;
    //// int32(sqrt(0.9/log(2))*2^30)
    //sqrt_upscale = 1223512453L;
    // // int32(1.1*log(2)/.9*2^30)
    //upsclimit = 909652478L;
    //// int32(1.1/log(4)*2^30)
    //downscale = 851995103L;
    //// int32(sqrt(1.1/log(4))*2^30)
    //sqrt_downscale = 956463682L;
    // // int32(0.9*log(4)/1.1*2^30)
    //downsclimit = 1217881829L;

    nr_iters = invn_math_test_limits_and_scale_fxp(&x0_q30, &pow2);
    
	sq2scale=pow2%2;  // Find remainder. Is it even or odd?
    // Further scaling to decrease NR iterations
    // With the mapping below, 89% of calculations will require 2 NR iterations or less.
    // TBD


    x0_2 = x0_q30 >>1; // This scaling incorporates factor of 2 in NR iteration below.
    // Initial condition starts at 1: xx=(1L<<30);
    // First iteration is simple: Instead of initializing xx=1, assign to result of first iteration:
    // xx= (3/2-x0/2);
    //% NR formula: xx=xx*(3/2-x0*xx*xx/2); = xx*(1.5 - (x0/2)*xx*xx)
    // Initialize NR (first iteration). Note we are starting with xx=1, so the first iteration becomes an initialization.
    xx = oneandhalf - x0_2;
    if ( nr_iters>=2 ) {
        // Second NR iteration
        xx = invn_math_mult_q30_fxp( xx, ( oneandhalf - invn_math_mult_q30_fxp(x0_2, invn_math_mult_q30_fxp(xx,xx) ) ) );
        if ( nr_iters==3 ) {
            // Third NR iteration. 
            xx = invn_math_mult_q30_fxp( xx, ( oneandhalf - invn_math_mult_q30_fxp(x0_2, invn_math_mult_q30_fxp(xx,xx) ) ) );
            // Fourth NR iteration: Not needed due to single precision.
        }
    }
	if (sq2scale) {
        *rempow = (pow2>>1) + 1; // Account for sqrt(2) in denominator, note we multiply if s2scale is true
        return (invn_math_mult_q30_fxp(xx,oneoversqrt2));
    }
    else {
        *rempow = pow2>>1;
        return xx;
    }
}

int32_t invn_math_fast_sqrt_fxp(int32_t x0_q30)
{

	//% Square-Root with NR in the neighborhood of 1.3>x>=0.65 (log(2) <= x <= log(4) )
    // Two-variable NR iteration:
    // Initialize: a=x; c=x-1;  
    // 1st Newton Step:  a=a-a*c/2; ( or: a = x - x*(x-1)/2  )
    // Iterate: c = c*c*(c-3)/4
    //          a = a - a*c/2    --> reevaluating c at this step gives error of approximation

	//% Seed equals 1. Works best in this region.
	//xx0 = int32(1*2^30);

	int32_t sqrt2, oneoversqrt2, one_pt5;
	int32_t xx, cc;
	int32_t pow2, sq2scale, nr_iters;

	// Return if input is zero. Negative should really error out. 
	if (x0_q30 <= 0L) {
		return 0L;
	}

	sqrt2 =1518500250L;
	oneoversqrt2=759250125L;
	one_pt5=1610612736L;

	nr_iters = invn_math_test_limits_and_scale_fxp(&x0_q30, &pow2);
	
	sq2scale = 0;
	if (pow2 > 0) 
		sq2scale=pow2%2;  // Find remainder. Is it even or odd?
	pow2 = pow2-sq2scale; // Now pow2 is even. Note we are adding because result is scaled with sqrt(2)

	// Sqrt 1st NR iteration
	cc = x0_q30 - (1L<<30);
	xx = x0_q30 - (invn_math_mult_q30_fxp(x0_q30, cc)>>1);
 	if ( nr_iters>=2 ) {
		// Sqrt second NR iteration
		// cc = cc*cc*(cc-3)/4; = cc*cc*(cc/2 - 3/2)/2;
		// cc = ( cc*cc*((cc>>1) - onePt5) ) >> 1
		cc = invn_math_mult_q30_fxp( cc, invn_math_mult_q30_fxp(cc, (cc>>1) - one_pt5) ) >> 1;
		xx = xx - (invn_math_mult_q30_fxp(xx, cc)>>1);
		if ( nr_iters==3 ) {
			// Sqrt third NR iteration
			cc = invn_math_mult_q30_fxp( cc, invn_math_mult_q30_fxp(cc, (cc>>1) - one_pt5) ) >> 1;
			xx = xx - (invn_math_mult_q30_fxp(xx, cc)>>1);
		}
	}
	if (sq2scale)
		xx = invn_math_mult_q30_fxp(xx,oneoversqrt2);
	// Scale the number with the half of the power of 2 scaling
	if (pow2>0)
		xx = (xx >> (pow2>>1)); 
	else if (pow2 == -1)
		xx = invn_math_mult_q30_fxp(xx,sqrt2);
	return xx;
}

int32_t invn_math_inverse_fxp(int32_t x0_q30, int32_t*pow)
{
    //% NR for 1/x in the neighborhood of log(2) => x => log(4)
    //%    y(k+1)=y(k)*(2 – x0*y(k))
    //% with y(0) = 1 as the starting value for NR

    int32_t two, xx;
    int32_t numberwasnegative, nr_iters, did_upscale, did_downscale;

    int32_t upscale, downscale, upsclimit, downsclimit;

    *pow = 0;
    // Return if input is zero. 
    if (x0_q30 == 0L) {
        return 0L;
    }

    // This is really (2^31-1), i.e. 1.99999... .
    // Approximation error is 1e-9. Note 2^31 will overflow to sign bit, so it can't be used here.
    two = 2147483647L; 

    // int32(0.92/log(2)*2^30)
    upscale = 1425155444L;
    // int32(1.08/upscale*2^30) 
    upsclimit = 873697834L;

    // int32(1.08/log(4)*2^30)
    downscale = 836504283L;
    // int32(0.92/downscale*2^30) 
    downsclimit = 1268000423L;

    // Algorithm is intended to work with positive numbers only. Change sign:
    numberwasnegative = 0;
    if (x0_q30 < 0L) {
        numberwasnegative = 1;
        if (x0_q30 == INT32_MIN)
            x0_q30 = INT32_MAX;
        else
            x0_q30 = -x0_q30;
    }

    nr_iters = invn_math_test_limits_and_scale_fxp(&x0_q30, pow);

    did_upscale=0;
    did_downscale=0;
    // Pre-scaling to reduce NR iterations and improve accuracy:
    if (x0_q30<=upsclimit) {
        x0_q30 = invn_math_mult_q30_fxp(x0_q30, upscale);
        did_upscale = 1;
        // The scaling ALWAYS leaves the number in the 2-NR iterations region:
        nr_iters = 2;
        // Is x0 in the single NR iteration region (0.994, 1.006) ?
        if (x0_q30 > 1067299373 && x0_q30 < 1080184275)
            nr_iters = 1;
    } else if (x0_q30>=downsclimit) {
        x0_q30 = invn_math_mult_q30_fxp(x0_q30, downscale);
        did_downscale = 1;
        // The scaling ALWAYS leaves the number in the 2-NR iterations region:
        nr_iters = 2;
        // Is x0 in the single NR iteration region (0.994, 1.006) ?
        if (x0_q30 > 1067299373 && x0_q30 < 1080184275)
            nr_iters = 1;
    }

    xx = (two - x0_q30) + 1; // Note 2 will overflow so the computation (2-x) is done with "two" == (2^30-1)
    // First NR iteration
    xx = invn_math_mult_q30_fxp( xx, (two - invn_math_mult_q30_fxp(x0_q30, xx)) + 1 );
    if ( nr_iters>=2 ) {
        // Second NR iteration
        xx = invn_math_mult_q30_fxp( xx, (two - invn_math_mult_q30_fxp(x0_q30, xx)) + 1 );
        if ( nr_iters==3 ) {
            // THird NR iteration. 
            xx = invn_math_mult_q30_fxp( xx, (two - invn_math_mult_q30_fxp(x0_q30, xx)) + 1 );
            // Fourth NR iteration: Not needed due to single precision.
        }
    }

    // Post-scaling
    if (did_upscale)
        xx = invn_math_mult_q30_fxp( xx, upscale);
    else if (did_downscale)
        xx = invn_math_mult_q30_fxp( xx, downscale);

    if (numberwasnegative) 
        xx = -xx;
    return xx;
}

uint32_t invn_math_gyro_square_norm_fxp(const int32_t *gyro)
{
    uint32_t gmag = 0;
    int32_t temp;
    int8_t kk;

    for (kk = 0; kk < 3; ++kk) {
        temp = gyro[kk] >> (16 - (GYRO_MAG_SQR_SHIFT / 2));
        gmag += temp * temp;
    }

    return gmag;
}


int32_t invn_math_test_limits_and_scale_fxp(int32_t *x0_q30, int32_t *pow)
{
    int32_t lowerlimit, upperlimit, oneiterlothr, oneiterhithr, zeroiterlothr, zeroiterhithr;

    // Lower Limit: ll = int32(log(2)*2^30);
    lowerlimit = 744261118L;
    //Upper Limit ul = int32(log(4)*2^30);
    upperlimit = 1488522236L;
    //  int32(0.9*2^30)
    oneiterlothr = 966367642L;
    // int32(1.1*2^30)
    oneiterhithr = 1181116006L;
    // int32(0.99*2^30)
    zeroiterlothr=1063004406L;
    //int32(1.01*2^30)
    zeroiterhithr=1084479242L;

    // Scale number such that Newton Raphson iteration works best:
    // Find the power of two scaling that leaves the number in the optimal range,
    // ll <= number <= ul. Note odd powers have special scaling further below
	if (*x0_q30 > upperlimit) {
		// Halving the number will push it in the optimal range since largest value is 2
		*x0_q30 = *x0_q30>>1;
		*pow=-1;
	} else if (*x0_q30 < lowerlimit) {
		// Find position of highest bit, counting from left, and scale number 
		*pow=invn_get_highest_bit_position((uint32_t*)x0_q30);
		if (*x0_q30 >= upperlimit) {
			// Halving the number will push it in the optimal range
			*x0_q30 = *x0_q30>>1;
			*pow=*pow-1;
		}
		else if (*x0_q30 < lowerlimit) {
			// Doubling the number will push it in the optimal range
			*x0_q30 = *x0_q30<<1;
			*pow=*pow+1;
		}
	} else {
		*pow = 0;
	}
    
    if ( *x0_q30<oneiterlothr || *x0_q30>oneiterhithr )
        return 3; // 3 NR iterations
    if ( *x0_q30<zeroiterlothr || *x0_q30>zeroiterhithr )
        return 2; // 2 NR iteration

    return 1; // 1 NR iteration
}



int32_t invn_math_inv_sqrt_q15_fxp(int32_t x_q15)
{
    int32_t oneoversqrt2 = 23170L; // int32(2^15*1/sqrt(2))
    int32_t oneandhalf = 49152L; // int32(1.5*2^15);
    int32_t upperlimit = 45426; // int32(log(4)*2^15);
    int32_t lowerlimit = 22713; // int32(log(2)*2^15); 
    int32_t xx, x0_2, invsqrtx;
    int32_t pow2;

    if (x_q15 <= 0)
        return 0L;

    pow2 = 0;
    xx = x_q15;
    if (xx > upperlimit) {
downscale:
        if (xx > upperlimit) {
            xx = xx/2;
            pow2 = pow2 - 1;
            goto downscale;
        }
        goto newton_raphson;
    }

    if (xx < lowerlimit) {
upscale:
        if (xx < lowerlimit) {
            xx = xx*2;
            pow2 = pow2 + 1;
            goto upscale;
        }
        goto newton_raphson;
    }

newton_raphson:
    // 3 NR iterations. In some cases second and/or third iteration may not be needed, however
    // for code simplicity always iterate three times. Fourth iteration is below bit precision.
    x0_2 = xx >>1;
    xx = oneandhalf - x0_2;
    xx = invn_math_mult_q15_fxp( xx, ( oneandhalf - invn_math_mult_q15_fxp(x0_2, invn_math_mult_q15_fxp(xx,xx) ) ) );
    xx = invn_math_mult_q15_fxp( xx, ( oneandhalf - invn_math_mult_q15_fxp(x0_2, invn_math_mult_q15_fxp(xx,xx) ) ) );

    if (pow2 & 1) { // This checks if the number is even or odd.
        pow2 = (pow2>>1) + 1; // Account for sqrt(2) in denominator
        invsqrtx = (invn_math_mult_q15_fxp(xx,oneoversqrt2));
    }
    else {
        pow2 = pow2>>1;
        invsqrtx =  xx;
    }

    if (pow2 < 0)
        invsqrtx = invsqrtx>>ABS(pow2);
    else if (pow2>0)
        invsqrtx = invsqrtx <<pow2;

    return invsqrtx;
}

int32_t invn_math_sqrt_q15_fxp(int32_t x_q15)
{
    int32_t sqrtx;
    if (x_q15 <= 0L) {
        sqrtx = 0L;
        return sqrtx;
    }
    sqrtx = invn_math_inv_sqrt_q15_fxp(x_q15); // invsqrtx

    sqrtx = invn_math_mult_q15_fxp(x_q15, sqrtx);

    return sqrtx;
}

int32_t invn_math_inverse_q15_fxp(int32_t x_q15)
{
    int32_t y;
    int32_t negx;

	if (x_q15 == 0) {
		y = 0L;
		return y;
	}

    negx=0;
    if (x_q15 < 0 ) {
        x_q15 = -x_q15;
        negx = 1;
    }

	if(x_q15 >= 1073741824L) { // 2^15 in Q15; underflow number
        if (negx)
            y=-1L;
        else
            y = 1L;
		return y;
	}

    y = invn_math_inv_sqrt_q15_fxp(x_q15); // sqrt(y)
    y = invn_math_mult_q15_fxp(y, y);

    if (negx)
        y=-y;
    return y;
}

uint32_t invn_math_abacus_sqrt_fxp(uint32_t x_u32)
{
uint32_t op;
uint32_t one;
uint32_t sqrt_x_q15 = 0U;
	op = x_u32;
	one = 1073741824U;
	while (one > op) {
		one >>= 1;
		op <<= 1;
	}
	op >>= 1;
	one >>= 1;
	while ((uint32_t)one != 0) {
		if (op >= sqrt_x_q15 + one) {
			op = (op - sqrt_x_q15) - one;
			sqrt_x_q15 += one << 1;
		}
		op <<= 1;
		one >>= 1;
	}
	return sqrt_x_q15 ;
}

uint32_t invn_math_abacus_inv_sqrt_q15_fxp(uint32_t x_u32)
{
	if (x_u32 == 0)
		return 0;
	else
		return (uint32_t) (( ( (int64_t)1U << 60 ) / (int64_t) invn_math_abacus_sqrt_fxp(x_u32) ) >> 15) ;
}


int32_t invn_math_inv_sqrt_q30_fxp(int32_t x_q30, int32_t *pow2)
{
    int32_t oneoversqrt2 = 759250125L; // int32(2^30*1/sqrt(2))
    int32_t oneandhalf = 1610612736L; // int32(1.5*2^30);
    int32_t upperlimit = 1488522236; // int32(log(4)*2^30);
    int32_t lowerlimit = 744261118; // int32(log(2)*2^30); 
    int32_t xx, x0_2, invsqrtx;

    *pow2 = 0;
	if (x_q30 <= 0) {
        return 1L<<30;
	}

    xx = x_q30;
    if (xx > upperlimit) {
downscale:
        if (xx > upperlimit) {
            xx = xx/2;
            *pow2 = *pow2 - 1;
            goto downscale;
        }
    }

    if (xx < lowerlimit) {
upscale:
        if (xx < lowerlimit) {
            xx = xx*2;
            *pow2 = *pow2 + 1;
            goto upscale;
        }
    }

    // 3 NR iterations. In some cases second and/or third iteration may not be needed, however
    // for code simplicity always iterate three times. Fourth iteration is below bit precision.
    x0_2 = xx >>1;
    xx = oneandhalf - x0_2;
    xx = invn_math_mult_q30_fxp( xx, ( oneandhalf - invn_math_mult_q30_fxp(x0_2, invn_math_mult_q30_fxp(xx,xx) ) ) );
    xx = invn_math_mult_q30_fxp( xx, ( oneandhalf - invn_math_mult_q30_fxp(x0_2, invn_math_mult_q30_fxp(xx,xx) ) ) );

    if (*pow2 & 1) { // This checks if the number is even or odd.
        *pow2 = (*pow2>>1) + 1; // Account for sqrt(2) in denominator
        invsqrtx = (invn_math_mult_q30_fxp(xx,oneoversqrt2));
    }
    else {
        *pow2 = *pow2>>1;
        invsqrtx =  xx;
    }

    return invsqrtx;
}

int32_t invn_math_sqrt_q30_fxp(int32_t x_q30)
{
    int32_t sqrtx;
    int32_t pow2;

    if (x_q30 <= 0L) {
        sqrtx = 0L;
        return sqrtx;
    }
    sqrtx = invn_math_inv_sqrt_q30_fxp(x_q30, &pow2); // invsqrtx

    sqrtx = invn_math_mult_q30_fxp(x_q30, sqrtx);

power_up:
    if (pow2 > 0) {
        sqrtx = 2*sqrtx;
        pow2=pow2-1;
        goto power_up;
    }
power_down:
    if (pow2 < 0) {
        sqrtx = sqrtx/2;
        pow2=pow2+1;
        goto power_down;
    }

    return sqrtx;
}

int32_t invn_math_inverse_q30_fxp(int32_t x_q30, int32_t *pow2)
{
    int32_t y;
    int32_t negx;

	if (x_q30 == 0) {
		y = 0L;
        *pow2 = 0;
		return y;
	}

    negx=0;
    if (x_q30 < 0 ) {
        if (x_q30 == INT32_MIN)
            x_q30 = INT32_MAX;
        else
            x_q30 = -x_q30;
        negx = 1;
    }

    y = invn_math_inv_sqrt_q30_fxp (x_q30, pow2); // sqrt(y)
    if (y > 1518500249L) // y > int32(sqrt(2) -1 : Largest number that won't overflow q30 multiplication of y*y
        y = INT32_MAX;
    else
        y = invn_math_mult_q30_fxp(y, y);
    *pow2 = *pow2*2;  // Must double exponent due to multiply 

    if (negx)
        y=-y;
    return y;
}

int32_t invn_math_divide_q30_fxp(int32_t num_q30, int32_t den_q30, int32_t *pow2)
{
    int32_t oneoverDen;
    int32_t neg;
    int32_t one = 1L<<30;
    int32_t onehalf = 536870912L; // int32(2^29)

    *pow2 = 0;
    if (num_q30 == 0 || den_q30 == 0) {  // Return with zero.
		return 0L;
	}

    neg = 0;
    if  (num_q30 < 0) {
        if (num_q30 == INT32_MIN)
            num_q30 = INT32_MAX;
        else
            num_q30 = -num_q30;
        if (den_q30 > 0 )
            neg = 1;
        else { // If both negative, flip both signs because code below works only with positive numbers
            if (den_q30 == INT32_MIN)
                den_q30 = INT32_MAX;
            else
                den_q30 = -den_q30;
        }
    }
    else {
        if (den_q30 < 0 ) {
            if (den_q30 == INT32_MIN)
                den_q30 = INT32_MAX;
            else
                den_q30 = -den_q30;
            neg = 1;
        }
    }

    if (den_q30 == one) { 
        if (neg == 0)
            return num_q30;
        else
            return -num_q30;
	}

    oneoverDen = invn_math_inverse_q30_fxp(den_q30, pow2);

    while (num_q30 <= onehalf) {
        num_q30 = num_q30<<1;
        *pow2 = *pow2 - 1;
    }
    while (num_q30 > onehalf) {
        num_q30 = num_q30>>1;
        *pow2 = *pow2 + 1;
    }
    num_q30 = invn_math_mult_q30_fxp(num_q30, oneoverDen);
    // The above while loops guarantee the result of 
    // the division will be always less than One.
    
    if (neg)
        num_q30=-num_q30;

    return num_q30;
}
