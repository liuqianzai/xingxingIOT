package com.fastbee.mini.service.impl;

import com.fastbee.iot.domain.DeviceLog;
import com.fastbee.iot.mapper.DeviceLogMapper;
import com.fastbee.mini.service.IDeviceLogMiniService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 小程序设备日志专属服务实现类
 */
@Service
public class DeviceLogMiniServiceImpl implements IDeviceLogMiniService {

    // 注入Mapper（数据访问层）
    @Resource
    private DeviceLogMapper deviceLogMapper;

    /**
     * 核心业务逻辑：查询并聚合设备响应数据
     */
    @Override
    public Map<String, String> getDeviceResponseBySerialNumber(String serialNumber) {
        // 1. 构建查询条件
        DeviceLog query = new DeviceLog();
        query.setSerialNumber(serialNumber);

        // 2. 查询设备日志列表（数据访问）
        List<DeviceLog> logs = deviceLogMapper.selectDeviceLogList(query);

        // 3. 业务逻辑：行转列聚合（核心处理）
        return logs.stream()
                .collect(Collectors.toMap(
                        DeviceLog::getIdentify,  // key = 标识符（status/rssi/buttonstatus等）
                        DeviceLog::getLogValue,  // value = 日志值
                        (v1, v2) -> v1           // 重复标识符保留最新值（依赖SQL的倒序排序）
                ));
    }

    /**
     * 通用校验逻辑：抽离到Service层复用
     */
    @Override
    public String validateSerialNumber(String serialNumber) {
        if (serialNumber == null || serialNumber.trim().isEmpty()) {
            return "设备号不能为空";
        }
        return null; // 合法返回null
    }
}