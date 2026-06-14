/**
 * adc.c - ADC驱动实现
 * 单次转换模式, 通道AIN4 (PD3), 10-bit -> 3.3V映射
 */

#include "adc.h"

void ADC_Init(void)
{
    /* 使能ADC1时钟 */
    CLK_PeripheralClockConfig(CLK_PERIPHERAL_ADC, ENABLE);

    ADC1_DeInit();

    /* 配置ADC1: 单次转换, 通道4 (AIN4/PD3), fADC = fMASTER/2 */
    ADC1_Init(ADC1_CONVERSIONMODE_SINGLE,
              ADC1_CHANNEL_4,
              ADC1_PRESSEL_FCPU_D2,
              ADC1_EXTTRIG_TIM,
              DISABLE,
              ADC1_ALIGN_RIGHT,
              ADC1_SCHMITTTRIG_CHANNEL4,
              DISABLE);

    /* 使能ADC1 */
    ADC1_Cmd(ENABLE);
}

uint16_t ADC_ReadRaw(void)
{
    /* 启动转换 */
    ADC1_StartConversion();

    /* 等待转换完成 */
    while (ADC1_GetFlagStatus(ADC1_FLAG_EOC) == RESET);

    /* 清除EOC标志, 返回10-bit结果 */
    ADC1_ClearFlag(ADC1_FLAG_EOC);
    return ADC1_GetConversionValue();
}

float ADC_ReadVoltage(void)
{
    uint16_t raw = ADC_ReadRaw();
    return ((float)raw / ADC_MAX_VALUE) * VREF;
}