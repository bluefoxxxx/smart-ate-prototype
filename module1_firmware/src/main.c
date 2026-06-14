/**
 * main.c - ATE固件主程序
 * STM8S103F3P6 @ 16MHz (HSI)
 *
 * 工作流程:
 *   1. 上电初始化: CLK→GPIO→UART→ADC
 *   2. 主循环等待UART指令
 *   3. 收到0x01 → 闭合继电器 + 开始ADC采样发送
 *   4. 收到0x00 → 断开继电器 + 停止采样
 *
 * 上位机接口: 接收0x01/0x00, 发送 {"V": x.xx}\n
 */

#include "stm8s.h"
#include "gpio.h"
#include "adc.h"
#include "uart.h"

/* 系统运行状态 */
typedef enum {
    STATE_IDLE = 0,      /* 待机: 继电器断开, 不采样 */
    STATE_RUNNING = 1    /* 运行: 继电器闭合, 持续采样发送 */
} SystemState;

static SystemState g_state = STATE_IDLE;

/* 系统时钟初始化: HSI 16MHz */
static void CLK_Init(void)
{
    CLK_DeInit();

    /* 使用HSI 16MHz作为主时钟 */
    CLK_HSICmd(ENABLE);
    CLK_SYSCLKConfig(CLK_PRESCALER_CPUDIV1);    /* fCPU = fMASTER = 16MHz */

    /* 等待HSI稳定 */
    while (CLK_GetFlagStatus(CLK_FLAG_HSIRDY) == RESET);
}

/* 简单毫秒延时 (粗略, 非精确) */
static void DelayMs(uint16_t ms)
{
    while (ms--) {
        uint16_t i = 800;
        while (i--) {
            __no_operation();
        }
    }
}

void main(void)
{
    uint8_t cmd;

    /* ---- 系统初始化 ---- */
    __disable_interrupt();

    CLK_Init();
    GPIO_Init();
    UART_Init();
    ADC_Init();

    __enable_interrupt();

    /* 上电握手信号 */
    UART_SendString("ATE Ready\r\n");

    /* ---- 主循环 ---- */
    while (1)
    {
        /* 检查UART指令 */
        cmd = UART_GetCommand();

        switch (cmd) {
            case CMD_START:
                if (g_state == STATE_IDLE) {
                    Relay_On();
                    g_state = STATE_RUNNING;
                    UART_SendString("STARTED\r\n");
                }
                break;

            case CMD_STOP:
                if (g_state == STATE_RUNNING) {
                    Relay_Off();
                    g_state = STATE_IDLE;
                    UART_SendString("STOPPED\r\n");
                }
                break;

            default:
                break;
        }

        /* 运行状态下周期性ADC采样并发送 */
        if (g_state == STATE_RUNNING) {
            float voltage = ADC_ReadVoltage();
            UART_SendVoltage(voltage);

            /* 采样间隔约100ms (10Hz采样率) */
            DelayMs(100);
        }
        else {
            /* 待机状态低功耗轮询 */
            DelayMs(50);
        }
    }
}