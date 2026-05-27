package com.fastbee.data.controller;

import com.fastbee.common.annotation.Anonymous;
import com.fastbee.common.core.controller.BaseController;
import com.fastbee.common.core.domain.AjaxResult;
import com.fastbee.iot.service.IDeviceDelayControlService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * 设备延时控制Controller
 *
 * @author fastbee
 */
@Anonymous
@Api(tags = "设备延时控制")
@RestController
@RequestMapping("/iot/device/delay")
public class DeviceDelayController extends BaseController {

    @Autowired
    private IDeviceDelayControlService delayControlService;

    /**
     * 设置设备延时关闭时间
     */
    @PostMapping("/config")
    @ApiOperation("设置设备延时关闭时间")
    public AjaxResult setDelaySeconds(@RequestParam String serialNumber,
                                      @RequestParam int delaySeconds) {
        if (delaySeconds <= 0) {
            return AjaxResult.error("延时秒数必须大于0");
        }
        delayControlService.setDeviceDelaySeconds(serialNumber, delaySeconds);
        return AjaxResult.success("配置成功");
    }

    /**
     * 获取设备延时配置
     */
    @GetMapping("/config")
    @ApiOperation("获取设备延时配置")
    public AjaxResult getDelaySeconds(@RequestParam String serialNumber) {
        int delaySeconds = delayControlService.getDeviceDelaySeconds(serialNumber);
        return AjaxResult.success().put("delaySeconds", delaySeconds);
    }

    /**
     * 手动取消延时任务
     */
    @PostMapping("/cancel")
    @ApiOperation("手动取消延时任务")
    public AjaxResult cancelDelayTask(@RequestParam String serialNumber) {
        delayControlService.cancelDelayTask(serialNumber);
        return AjaxResult.success("取消成功");
    }

    /**
     * 手动创建延时任务
     */
    @PostMapping("/start")
    @ApiOperation("手动创建延时任务")
    public AjaxResult startDelayTask(@RequestParam String serialNumber,
                                     @RequestParam int delaySeconds) {
        if (delaySeconds <= 0) {
            return AjaxResult.error("延时秒数必须大于0");
        }
        delayControlService.startDelayTask(serialNumber, delaySeconds);
        return AjaxResult.success("任务创建成功");
    }

    /**
     * 查询设备延时任务状态
     */
    @GetMapping("/status")
    @ApiOperation("查询设备延时任务状态")
    public AjaxResult getDelayTaskStatus(@RequestParam String serialNumber) {
        Double score = delayControlService.getTriggerTime(serialNumber);
        if (score != null) {
            long remaining = (long) (score - System.currentTimeMillis());
            return AjaxResult.success()
                    .put("inQueue", true)
                    .put("triggerTime", new Date(score.longValue()))
                    .put("remainingSeconds", Math.max(0, remaining / 1000));
        }
        return AjaxResult.success().put("inQueue", false);
    }
}
