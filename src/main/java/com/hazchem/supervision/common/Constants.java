package com.hazchem.supervision.common;

public class Constants {

    private Constants() {
    }

    public static final String TOKEN_PREFIX = "Bearer ";

    public static final String TOKEN_HEADER = "Authorization";

    public static final String DEFAULT_PASSWORD = "123456";

    public static final Integer STATUS_NORMAL = 1;

    public static final Integer STATUS_DISABLE = 0;

    public static final Integer DELETED_NO = 0;

    public static final Integer DELETED_YES = 1;

    public static final Integer YES = 1;

    public static final Integer NO = 0;

    public static final String SUPER_ADMIN_ROLE = "admin";

    public static final String SAFETY_INSPECTOR_ROLE = "safety_inspector";

    public static final String ENVIRONMENTAL_ROLE = "environmental";

    public static final String FIREFIGHTER_ROLE = "firefighter";

    public static final String ENTERPRISE_ROLE = "enterprise";

    public static final String EMERGENCY_COMMANDER_ROLE = "emergency_commander";

    public static final Integer ENTERPRISE_TYPE_PRODUCER = 1;

    public static final Integer ENTERPRISE_TYPE_STORAGE = 2;

    public static final Integer ENTERPRISE_TYPE_TRANSPORTER = 3;

    public static final Integer ENTERPRISE_TYPE_CONSUMER = 4;

    public static final Integer ENTERPRISE_TYPE_DISPOSAL = 5;

    public static final Integer RISK_LEVEL_LOW = 1;

    public static final Integer RISK_LEVEL_MEDIUM = 2;

    public static final Integer RISK_LEVEL_HIGH = 3;

    public static final Integer RISK_LEVEL_VERY_HIGH = 4;

    public static final Integer PERMIT_STATUS_DRAFT = 0;

    public static final Integer PERMIT_STATUS_PENDING = 1;

    public static final Integer PERMIT_STATUS_APPROVING = 2;

    public static final Integer PERMIT_STATUS_APPROVED = 3;

    public static final Integer PERMIT_STATUS_REJECTED = 4;

    public static final Integer PERMIT_STATUS_REVOKED = 5;

    public static final Integer DEPT_TYPE_SAFETY = 1;

    public static final Integer DEPT_TYPE_ENVIRONMENT = 2;

    public static final Integer DEPT_TYPE_FIRE = 3;

    public static final Integer APPROVE_PENDING = 0;

    public static final Integer APPROVE_PASS = 1;

    public static final Integer APPROVE_REJECT = 2;

    public static final Integer PLAN_STATUS_DRAFT = 0;

    public static final Integer PLAN_STATUS_PENDING = 1;

    public static final Integer PLAN_STATUS_AUDITED = 2;

    public static final Integer PLAN_STATUS_TRANSPORTING = 3;

    public static final Integer PLAN_STATUS_COMPLETED = 4;

    public static final Integer PLAN_STATUS_CANCELED = 5;

    public static final Integer WAYBILL_STATUS_PENDING = 1;

    public static final Integer WAYBILL_STATUS_TRANSPORTING = 2;

    public static final Integer WAYBILL_STATUS_ARRIVED = 3;

    public static final Integer WAYBILL_STATUS_ABNORMAL = 4;

    public static final Integer WAYBILL_STATUS_COMPLETED = 5;

    public static final Integer PERSONNEL_TYPE_DRIVER = 1;

    public static final Integer PERSONNEL_TYPE_ESCORTER = 2;

    public static final Integer PERSONNEL_TYPE_SAFETY = 3;

    public static final Integer ALERT_TYPE_ROUTE_DEVIATION = 1;

    public static final Integer ALERT_TYPE_OVERSPEED = 2;

    public static final Integer ALERT_TYPE_TEMPERATURE = 3;

    public static final Integer ALERT_TYPE_PRESSURE = 4;

    public static final Integer ALERT_TYPE_LEVEL = 5;

    public static final Integer ALERT_TYPE_VEHICLE_FAULT = 6;

    public static final Integer ALERT_TYPE_OTHER = 7;

    public static final Integer ALERT_LEVEL_GENERAL = 1;

    public static final Integer ALERT_LEVEL_SERIOUS = 2;

    public static final Integer ALERT_LEVEL_SEVERE = 3;

    public static final Integer ALERT_LEVEL_CRITICAL = 4;

    public static final Integer ALERT_STATUS_PENDING_ASSIGN = 0;

    public static final Integer ALERT_STATUS_HANDLING = 1;

    public static final Integer ALERT_STATUS_HANDLED = 2;

    public static final Integer ALERT_STATUS_UPGRADED = 3;

    public static final Integer ALERT_STATUS_CLOSED = 4;

    public static final Integer TEAM_TYPE_FIRE = 1;

    public static final Integer TEAM_TYPE_TRAFFIC = 2;

    public static final Integer TEAM_TYPE_MEDICAL = 3;

    public static final Integer TEAM_TYPE_ENVIRONMENT = 4;

    public static final Integer TEAM_TYPE_COMPREHENSIVE = 5;

    public static final Integer MSG_TYPE_SYSTEM = 1;

    public static final Integer MSG_TYPE_APPROVAL = 2;

    public static final Integer MSG_TYPE_ALERT = 3;

    public static final Integer MSG_TYPE_WAYBILL = 4;

    public static final Integer MSG_TYPE_PERMIT = 5;

    public static final Integer MSG_PRIORITY_HIGH = 1;

    public static final Integer MSG_PRIORITY_MEDIUM = 2;

    public static final Integer MSG_PRIORITY_LOW = 3;

    public static final Integer USAGE_STATUS_DRAFT = 0;

    public static final Integer USAGE_STATUS_PENDING = 1;

    public static final Integer USAGE_STATUS_APPROVED = 2;

    public static final Integer USAGE_STATUS_REJECTED = 3;

    public static final Integer USAGE_STATUS_OUTBOUND = 4;

    public static final Integer USAGE_STATUS_CANCELED = 5;

    public static final Integer WASTE_STATUS_PENDING = 0;

    public static final Integer WASTE_STATUS_TRANSFERRING = 1;

    public static final Integer WASTE_STATUS_DISPOSING = 2;

    public static final Integer WASTE_STATUS_COMPLETED = 3;

    public static final Integer MANIFEST_STATUS_PENDING_CONFIRM = 0;

    public static final Integer MANIFEST_STATUS_PENDING_TRANSPORT = 1;

    public static final Integer MANIFEST_STATUS_TRANSPORTING = 2;

    public static final Integer MANIFEST_STATUS_PENDING_RECEIVE = 3;

    public static final Integer MANIFEST_STATUS_RECEIVED = 4;

    public static final Integer MANIFEST_STATUS_DISPOSING = 5;

    public static final Integer MANIFEST_STATUS_COMPLETED = 6;

    public static final Integer PHASE_PRODUCTION = 1;

    public static final Integer PHASE_STORAGE = 2;

    public static final Integer PHASE_TRANSPORT = 3;

    public static final Integer PHASE_USAGE = 4;

    public static final Integer PHASE_DISPOSAL = 5;

    public static final Integer APPROVAL_TIMEOUT_HOURS = 2;

    public static final Integer ALERT_UPGRADE_MINUTES = 30;
}
