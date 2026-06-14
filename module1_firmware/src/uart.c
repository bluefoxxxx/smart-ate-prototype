/**
 * uart.c - UART驱动实现
 * UART1: 115200bps, 8N1, 接收中断 + JSON格式发送
 */

#include "uart.h"
#include <string.h>

/* 环形接收缓冲区 */
static uint8_t rx_buffer[UART_RX_BUF_SIZE];
static volatile uint8_t rx_head = 0;
static volatile uint8_t rx_tail = 0;

/* 最新指令 */
static volatile uint8_t latest_command = 0;
static volatile uint8_t command_pending = 0;

void UART_Init(void)
{
    /* 使能UART1时钟 */
    CLK_PeripheralClockConfig(CLK_PERIPHERAL_UART1, ENABLE);

    UART1_DeInit();

    /* 配置UART1: 115200, 8N1, 接收中断使能 */
    UART1_Init(115200,
               UART1_WORDLENGTH_8D,
               UART1_STOPBITS_1,
               UART1_PARITY_NO,
               UART1_SYNCMODE_CLOCK_DISABLE,
               UART1_MODE_TXRX_ENABLE);

    /* 使能接收中断 */
    UART1_ITConfig(UART1_IT_RXNE_OR, ENABLE);

    /* 使能UART1 */
    UART1_Cmd(ENABLE);
}

void UART_SendString(const char *str)
{
    while (*str) {
        /* 等待发送寄存器空 */
        while (UART1_GetFlagStatus(UART1_FLAG_TXE) == RESET);
        UART1_SendData8((uint8_t)*str);
        str++;
    }
}

void UART_SendVoltage(float voltage)
{
    char buf[UART_TX_BUF_SIZE];
    /* 格式: {"V": 3.25}\n */
    int volts = (int)voltage;
    int cents = (int)((voltage - (float)volts) * 100.0f + 0.5f);
    if (cents < 0) cents = 0;
    if (cents > 99) cents = 99;

    sprintf(buf, "{\"V\": %d.%02d}\n", volts, cents);
    UART_SendString(buf);
}

uint8_t UART_GetCommand(void)
{
    uint8_t cmd = 0;
    if (command_pending) {
        __disable_interrupt();
        cmd = latest_command;
        command_pending = 0;
        __enable_interrupt();
    }
    return cmd;
}

/**
 * 接收中断处理: 将接收字节存入环形缓冲区,
 * 识别0x01/0x00指令
 */
void UART1_RX_IRQHandler(void)
{
    if (UART1_GetITStatus(UART1_IT_RXNE) != RESET) {
        uint8_t data = UART1_ReceiveData8();

        /* 只对指令字节(0x00/0x01)做出响应 */
        if (data == CMD_START || data == CMD_STOP) {
            latest_command = data;
            command_pending = 1;
        }
    }
}