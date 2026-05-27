package com.fastbee.mini.service;

import com.fastbee.common.core.domain.AjaxResult;
import com.fastbee.iot.domain.DeviceLog;

import java.util.List;
import java.util.Map;

/**
 * 小程序设备日志专属服务接口
 * 处理小程序端设备日志相关的业务逻辑
 */
public interface IDeviceLogMiniService {

    /**
     * 根据设备编号查询设备响应数据（行转列聚合）
     * @param serialNumber 设备编号
     * @return 聚合后的设备响应数据 Map（key=标识符，value=最新值）
     */
    Map<String, String> getDeviceResponseBySerialNumber(String serialNumber);

    /**
     * 校验设备编号合法性
     * @param serialNumber 设备编号
     * @return 合法返回null，不合法返回错误信息
     */
    String validateSerialNumber(String serialNumber);
}