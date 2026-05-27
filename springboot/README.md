### 一、项目目录
&nbsp;&nbsp; fastbee-admin     ------------- 主程序入口<br/>
&nbsp;&nbsp; fastbee-common    ---------- 公共模块<br />
&nbsp;&nbsp; fastbee-framework -------- 开发框架<br />
&nbsp;&nbsp; fastbee-gateway   ----------- 消息通道转发<br/>
&nbsp;&nbsp; fastbee-open-api  ---------- 系统开放接口<br />
&nbsp;&nbsp; fastbee-plugs     --------------- 拓展插件<br/>
&nbsp;&nbsp; fastbee-protocol  ------------ 编解码协议<br />
&nbsp;&nbsp; fastbee-server    --------------- 传输层服务端 （netty-mqtt）<br />
&nbsp;&nbsp; fastbee-service   -------------- 核心业务处理<br/>

定时任务接口使用说明：首先这个项目运行在后端8054，所以需要修改8080->8054
483fda502869 是设备码，参照前端界面中的认证信息
步骤	方法	URL	说明
1	POST	http://localhost:8080/iot/device/delay/config?serialNumber=483fda502869&delaySeconds=60	配置延时
2	GET	http://localhost:8080/iot/device/delay/config?serialNumber=483fda502869	查询配置
3	GET	http://localhost:8080/iot/device/delay/status?serialNumber=483fda502869	查询状态
4	POST	http://localhost:8080/iot/device/delay/cancel?serialNumber=483fda502869	取消任务
定时任务测试流程
步骤	操作	说明
1	调用 API 配置延时 10 秒	POST /iot/device/delay/config?serialNumber=483fda502869&delaySeconds=10
2	MQTTX 订阅 /92/483fda502869/function/get	准备接收下发指令
3	MQTTX 发布 {"information":"n1"} 到 /92/483fda502869/property/post	模拟设备开启
4	等待 10 秒	观察后端日志
5	MQTTX 收到消息 {"command":"b1"}	设备收到关闭指令



nihao 
