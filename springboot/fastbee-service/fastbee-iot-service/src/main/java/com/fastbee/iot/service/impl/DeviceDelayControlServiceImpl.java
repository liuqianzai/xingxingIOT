package com.fastbee.iot.service.impl;

import com.fastbee.iot.domain.Device;
import com.fastbee.iot.service.IDeviceDelayControlService;
import com.fastbee.iot.service.IDeviceService;
import com.fastbee.mqttclient.PubMqttClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 设备延时控制服务实现
 * 使用Redis ZSet实现延时队列
 *
 * @author fastbee
 */
@Slf4j
@Service
public class DeviceDelayControlServiceImpl implements IDeviceDelayControlService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private PubMqttClient pubMqttClient;

    @Autowired
    private IDeviceService deviceService;

    /** Redis延时队列Key */
    private static final String DELAY_QUEUE_KEY = "iot:device:delay_close";

    /** 设备延时秒数配置Key前缀 */
    private static final String DELAY_SECONDS_KEY = "iot:device:delay_seconds:";

    @Override
    public void startDelayTask(String deviceNumber, int delaySeconds) {
        try {
            long triggerTime = System.currentTimeMillis() + (delaySeconds * 1000L);
            redisTemplate.opsForZSet().add(DELAY_QUEUE_KEY, deviceNumber, triggerTime);
            log.info("设备 [{}] 延时关闭任务已创建，{} 秒后执行，触发时间: {}", deviceNumber, delaySeconds, triggerTime);
        } catch (Exception e) {
            log.error("创建设备 [{}] 延时关闭任务失败: {}", deviceNumber, e.getMessage(), e);
        }
    }

    @Override
    public void cancelDelayTask(String deviceNumber) {
        try {
            Long removed = redisTemplate.opsForZSet().remove(DELAY_QUEUE_KEY, deviceNumber);
            log.info("设备 [{}] 延时关闭任务已取消，移除结果: {}", deviceNumber, removed);
        } catch (Exception e) {
            log.error("取消设备 [{}] 延时关闭任务失败: {}", deviceNumber, e.getMessage(), e);
        }
    }

    @Override
    public void setDeviceDelaySeconds(String deviceNumber, int delaySeconds) {
        try {
            String key = DELAY_SECONDS_KEY + deviceNumber;
            redisTemplate.opsForValue().set(key, String.valueOf(delaySeconds));
            log.info("设备 [{}] 延时秒数配置为: {} 秒", deviceNumber, delaySeconds);
        } catch (Exception e) {
            log.error("设置设备 [{}] 延时秒数失败: {}", deviceNumber, e.getMessage(), e);
        }
    }

    @Override
    public int getDeviceDelaySeconds(String deviceNumber) {
        try {
            String key = DELAY_SECONDS_KEY + deviceNumber;
            String value = redisTemplate.opsForValue().get(key);
            return value != null ? Integer.parseInt(value) : 0;
        } catch (Exception e) {
            log.error("获取设备 [{}] 延时秒数失败: {}", deviceNumber, e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public Double getTriggerTime(String deviceNumber) {
        try {
            return redisTemplate.opsForZSet().score(DELAY_QUEUE_KEY, deviceNumber);
        } catch (Exception e) {
            log.error("获取设备 [{}] 触发时间失败: {}", deviceNumber, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 后台消费者：每隔 1 秒扫描一次 Redis ZSet
     */
    @Scheduled(fixedDelay = 1000)
    public void consumeDelayTask() {
        try {
            long now = System.currentTimeMillis();

            // 查出所有分数（触发时间）小于等于当前时间的设备
            Set<String> readyDevices = redisTemplate.opsForZSet().rangeByScore(DELAY_QUEUE_KEY, 0, now);

            if (readyDevices != null && !readyDevices.isEmpty()) {
                for (String deviceNumber : readyDevices) {
                    // 尝试删除，利用 Redis 单线程特性作为简单的分布式锁防重复执行
                    Long removed = redisTemplate.opsForZSet().remove(DELAY_QUEUE_KEY, deviceNumber);

                    if (removed != null && removed > 0) {
                        executeCloseCommand(deviceNumber);
                    }
                }
            }
        } catch (Exception e) {
            // 定时任务中的异常必须 catch，否则会导致后续定时调度中断
            log.error("消费设备延时队列发生异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 实际执行 MQTT 下发关闭指令的方法
     */
    private void executeCloseCommand(String deviceNumber) {
        log.info("延时时间到！准备向设备 [{}] 下发关闭指令...", deviceNumber);

        try {
            Device device = deviceService.selectDeviceBySerialNumber(deviceNumber);
            if (device == null) {
                log.error("设备 [{}] 不存在，无法下发关闭指令", deviceNumber);
                return;
            }

            // 构建关闭指令（直接使用设备期望的格式）
            String payload = "{\"command\":\"b1\"}";

            // 构建Topic: /{productId}/{serialNumber}/function/get
            String topic = "/" + device.getProductId() + "/" + deviceNumber + "/function/get";

            // 发送MQTT消息
            pubMqttClient.publish(1, false, topic, payload);
            log.info("已向设备 [{}] 下发关闭指令，Topic: [{}], Payload: {}", deviceNumber, topic, payload);
        } catch (Exception e) {
            log.error("向设备 [{}] 下发关闭指令异常: {}", deviceNumber, e.getMessage(), e);
        }
    }
}
