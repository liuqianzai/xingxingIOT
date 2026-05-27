package com.fastbee.mini.controller;

import com.alibaba.fastjson2.JSONObject;
import com.fastbee.common.core.controller.BaseController;
import com.fastbee.common.core.domain.AjaxResult;
import com.fastbee.common.core.mq.InvokeReqDto;
import com.fastbee.common.enums.ThingsModelType;
import com.fastbee.iot.domain.DeviceLog;
import com.fastbee.iot.domain.FunctionLog;
import com.fastbee.iot.service.IDeviceRuntimeService;
import com.fastbee.mini.service.IDeviceLogMiniService;
import com.fastbee.mq.service.IFunctionInvoke;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 小程序专属设备控制接口
 * 绕过了 Spring Security 权限校验
 */
@RestController
@RequestMapping("/mini/api")
@Api(tags = "小程序专属接口")
public class XingXingMiniController extends BaseController {

    @Autowired
    private IFunctionInvoke functionInvoke;

    @Resource
    private IDeviceRuntimeService runtimeService;

    @Resource
    private IDeviceLogMiniService deviceLogMiniService;

    /**
     * 设备服务下发 (用于开关、调温等操作)
     */
    @PostMapping("/invoke")
    @ApiOperation(value = "小程序服务下发")
    public AjaxResult miniInvoke(@Valid @RequestBody InvokeReqDto reqDto) {
        if (reqDto.getRemoteCommand() != null) {
            reqDto.setValue(new JSONObject(reqDto.getRemoteCommand()));
        }
        String messageId = functionInvoke.invokeNoReply(reqDto);
        return AjaxResult.success("指令下发成功", messageId);
    }

    /**
     * 小程序获取指令执行结果 (回执)
     */
    @GetMapping("/getReply")
    @ApiOperation(value = "小程序获取指令执行结果")
    public AjaxResult getMiniReply(String serialNumber) {
        if (serialNumber == null) {
            return AjaxResult.error("设备编号不能为空");
        }
        List<FunctionLog> replyList = runtimeService.runtimeReply(serialNumber);
        return AjaxResult.success(replyList);
    }

    /**
     * 严格只查 iot_device_log 表
     * 自动聚合设备返回的所有不同标识符（status, rssi, buttonstatus 等）
     */
    @GetMapping("/deviceResponse")
    @ApiOperation(value = "小程序获取设备响应数据") // 补充Swagger注解
    public AjaxResult getDeviceResponse(String serialNumber) {
        // 1. 调用Service的校验逻辑
        String validateMsg = deviceLogMiniService.validateSerialNumber(serialNumber);
        if (validateMsg != null) {
            return AjaxResult.error(validateMsg);
        }

        // 2. 调用Service的核心业务逻辑
        Map<String, String> resultMap = deviceLogMiniService.getDeviceResponseBySerialNumber(serialNumber);

        // 3. 返回响应
        return AjaxResult.success(resultMap);
    }

}