package com.hazchem.supervision.common;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),

    LOGIN_ERROR(1001, "用户名或密码错误"),
    TOKEN_EXPIRED(1002, "Token已过期"),
    TOKEN_INVALID(1003, "Token无效"),
    ACCOUNT_DISABLED(1004, "账号已禁用"),

    PERMIT_NOT_EXIST(2001, "许可申请不存在"),
    PERMIT_STATUS_ERROR(2002, "许可状态不允许此操作"),
    APPROVAL_TIMEOUT(2003, "审批超时"),

    WAYBILL_NOT_EXIST(3001, "运单不存在"),
    DRIVER_QUALIFICATION_EXPIRED(3002, "驾驶员资质已过期"),
    ESCORTER_QUALIFICATION_EXPIRED(3003, "押运员资质已过期"),
    ROUTE_PLAN_FAILED(3004, "路线规划失败"),

    ALERT_NOT_EXIST(4001, "告警不存在"),
    ALERT_HANDLED(4002, "告警已处理"),

    INVENTORY_INSUFFICIENT(5001, "库存不足"),
    USAGE_EXCEED_LIMIT(5002, "领用数量超出限制"),

    DISPOSAL_UNIT_NOT_QUALIFIED(6001, "处置单位无相关资质"),

    ENTERPRISE_NOT_EXIST(7001, "企业不存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
