/**
 * gpio.c - GPIO驱动实现
 * 继电器控制: PD4 推挽输出, 高电平吸合/低电平断开
 */

#include "gpio.h"

void GPIO_Init(void)
{
    /* 初始化PD4为推挽输出, 初始低电平(继电器断开) */
    GPIO_Init(RELAY_PORT, RELAY_PIN, GPIO_MODE_OUT_PP_LOW_FAST);
    Relay_Off();
}

void Relay_On(void)
{
    GPIO_WriteHigh(RELAY_PORT, RELAY_PIN);
}

void Relay_Off(void)
{
    GPIO_WriteLow(RELAY_PORT, RELAY_PIN);
}