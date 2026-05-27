package com.fastbee.iot.service;

/**
 * 设备延时控制服务接口
 *
 * @author fastbee
 */
public interface IDeviceDelayControlService {

    /**
     * 启动设备延时关闭任务
     *
     * @param deviceNumber 设备唯一编号
     * @param delaySeconds 延时时间（秒）
     */
    void startDelayTask(String deviceNumber, int delaySeconds);

    /**
     * 取消设备延时关闭任务
     *
     * @param deviceNumber 设备唯一编号
     */
    void cancelDelayTask(String deviceNumber);

    /**
     * 设置设备默认延时秒数
     *
     * @param deviceNumber 设备唯一编号
     * @param delaySeconds 延时时间（秒）
     */
    void setDeviceDelaySeconds(String deviceNumber, int delaySeconds);

    /**
     * 获取设备延时配置
     *
     * @param deviceNumber 设备唯一编号
     * @return 延时秒数，0表示未配置
     */
    int getDeviceDelaySeconds(String deviceNumber);

    /**
     * 获取设备延时任务触发时间
     *
     * @param deviceNumber 设备唯一编号
     * @return 触发时间戳（毫秒），null表示不在队列中
     */
    Double getTriggerTime(String deviceNumber);
}
