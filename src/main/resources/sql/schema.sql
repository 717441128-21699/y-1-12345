-- 危险化学品全链条监管系统数据库脚本
-- PostgreSQL 13+

-- 创建扩展
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ========== 系统基础表 ==========

-- 部门表
CREATE TABLE sys_dept (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    parent_id BIGINT DEFAULT 0,
    ancestors VARCHAR(500),
    order_num INTEGER DEFAULT 0,
    leader VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    status SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_dept IS '部门表';
COMMENT ON COLUMN sys_dept.name IS '部门名称';
COMMENT ON COLUMN sys_dept.parent_id IS '父部门ID';

-- 用户表
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    real_name VARCHAR(50),
    avatar VARCHAR(255),
    email VARCHAR(100),
    phone VARCHAR(20),
    gender SMALLINT DEFAULT 0,
    dept_id BIGINT,
    status SMALLINT DEFAULT 1,
    last_login_time TIMESTAMP,
    last_login_ip VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_user IS '用户表';
COMMENT ON COLUMN sys_user.username IS '用户名';
COMMENT ON COLUMN sys_user.password IS '密码';
COMMENT ON COLUMN sys_user.status IS '状态 0禁用 1正常';

-- 角色表
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    sort INTEGER DEFAULT 0,
    status SMALLINT DEFAULT 1,
    data_scope SMALLINT DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_role IS '角色表';
COMMENT ON COLUMN sys_role.code IS '角色编码';
COMMENT ON COLUMN sys_role.data_scope IS '数据权限 1全部 2本部门 3本部门及以下 4本人';

-- 菜单表
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    parent_id BIGINT DEFAULT 0,
    order_num INTEGER DEFAULT 0,
    path VARCHAR(200),
    component VARCHAR(200),
    query VARCHAR(255),
    is_frame SMALLINT DEFAULT 1,
    is_cache SMALLINT DEFAULT 0,
    type CHAR(1) NOT NULL,
    visible SMALLINT DEFAULT 1,
    status SMALLINT DEFAULT 1,
    perms VARCHAR(100),
    icon VARCHAR(100) DEFAULT '#',
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_menu IS '菜单表';
COMMENT ON COLUMN sys_menu.type IS '类型 M目录 C菜单 F按钮';

-- 用户角色关联表
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
);

-- 角色菜单关联表
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
);

-- 角色部门关联表
CREATE TABLE sys_role_dept (
    role_id BIGINT NOT NULL,
    dept_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, dept_id)
);

-- 操作日志表
CREATE TABLE sys_oper_log (
    id BIGINT PRIMARY KEY,
    title VARCHAR(50),
    business_type SMALLINT DEFAULT 0,
    method VARCHAR(100),
    request_method VARCHAR(10),
    operator_type SMALLINT DEFAULT 0,
    oper_name VARCHAR(50),
    dept_name VARCHAR(50),
    oper_url VARCHAR(255),
    oper_ip VARCHAR(128),
    oper_location VARCHAR(255),
    oper_param TEXT,
    json_result TEXT,
    status SMALLINT DEFAULT 1,
    error_msg TEXT,
    oper_time TIMESTAMP,
    cost_time BIGINT
);

CREATE INDEX idx_sys_oper_log_oper_time ON sys_oper_log(oper_time);

-- 通知公告表
CREATE TABLE sys_notice (
    id BIGINT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    type SMALLINT NOT NULL,
    content TEXT,
    status SMALLINT DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

-- ========== 基础数据 ==========

-- 危险化学品目录表
CREATE TABLE haz_chemical (
    id BIGINT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    alias VARCHAR(500),
    cas_no VARCHAR(50) UNIQUE,
    un_no VARCHAR(20),
    hazard_class VARCHAR(50),
    hazard_category VARCHAR(100),
    physical_state SMALLINT,
    flash_point DECIMAL(10,2),
    boiling_point DECIMAL(10,2),
    density DECIMAL(10,4),
    solubility TEXT,
    hazard_description TEXT,
    storage_requirement TEXT,
    transport_requirement TEXT,
    disposal_method TEXT,
    emergency_measure TEXT,
    status SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE haz_chemical IS '危险化学品目录表';
COMMENT ON COLUMN haz_chemical.cas_no IS 'CAS号';
COMMENT ON COLUMN haz_chemical.un_no IS 'UN编号';
COMMENT ON COLUMN haz_chemical.hazard_class IS '危险性分类';

-- 企业表
CREATE TABLE ent_enterprise (
    id BIGINT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    credit_code VARCHAR(18) UNIQUE,
    type INTEGER NOT NULL,
    legal_person VARCHAR(50),
    legal_phone VARCHAR(20),
    contact_person VARCHAR(50),
    contact_phone VARCHAR(20),
    address VARCHAR(500),
    longitude DECIMAL(10,6),
    latitude DECIMAL(10,6),
    region_code VARCHAR(20),
    region_name VARCHAR(100),
    area DECIMAL(12,2),
    scale SMALLINT,
    industry_type VARCHAR(100),
    business_scope TEXT,
    register_date DATE,
    status SMALLINT DEFAULT 1,
    risk_level SMALLINT,
    safety_manager VARCHAR(50),
    safety_manager_phone VARCHAR(20),
    emergency_manager VARCHAR(50),
    emergency_manager_phone VARCHAR(20),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE ent_enterprise IS '企业表';
COMMENT ON COLUMN ent_enterprise.type IS '企业类型 1生产企业 2储存企业 3运输企业 4使用企业 5废弃处置企业';
COMMENT ON COLUMN ent_enterprise.risk_level IS '风险等级 1低 2中 3高 4极高';

CREATE INDEX idx_ent_enterprise_type ON ent_enterprise(type);
CREATE INDEX idx_ent_enterprise_region ON ent_enterprise(region_code);

-- 生产企业详细信息
CREATE TABLE ent_producer_detail (
    id BIGINT PRIMARY KEY,
    enterprise_id BIGINT NOT NULL,
    process_type VARCHAR(100),
    production_scale VARCHAR(100),
    storage_capacity DECIMAL(12,2),
    storage_unit VARCHAR(20),
    major_hazard_source SMALLINT DEFAULT 0,
    major_hazard_level SMALLINT,
    safety_standard_level SMALLINT,
    process_equipment TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

CREATE UNIQUE INDEX idx_ent_producer_detail_ent ON ent_producer_detail(enterprise_id);

-- 运输企业详细信息
CREATE TABLE ent_transporter_detail (
    id BIGINT PRIMARY KEY,
    enterprise_id BIGINT NOT NULL,
    transport_qualification TEXT,
    vehicle_count INTEGER DEFAULT 0,
    driver_count INTEGER DEFAULT 0,
    escorter_count INTEGER DEFAULT 0,
    transport_routes TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

CREATE UNIQUE INDEX idx_ent_transporter_detail_ent ON ent_transporter_detail(enterprise_id);

-- 使用企业详细信息
CREATE TABLE ent_consumer_detail (
    id BIGINT PRIMARY KEY,
    enterprise_id BIGINT NOT NULL,
    use_category TEXT,
    annual_usage DECIMAL(12,2),
    max_storage DECIMAL(12,2),
    storage_location VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

CREATE UNIQUE INDEX idx_ent_consumer_detail_ent ON ent_consumer_detail(enterprise_id);

-- 处置企业详细信息
CREATE TABLE ent_disposal_detail (
    id BIGINT PRIMARY KEY,
    enterprise_id BIGINT NOT NULL,
    disposal_qualification TEXT,
    disposal_types TEXT,
    disposal_capacity DECIMAL(12,2),
    disposal_methods TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

CREATE UNIQUE INDEX idx_ent_disposal_detail_ent ON ent_disposal_detail(enterprise_id);

-- 车辆表
CREATE TABLE veh_vehicle (
    id BIGINT PRIMARY KEY,
    plate_no VARCHAR(20) NOT NULL UNIQUE,
    enterprise_id BIGINT NOT NULL,
    vehicle_type VARCHAR(50),
    tonnage DECIMAL(10,2),
    tank_volume DECIMAL(10,2),
    tank_material VARCHAR(50),
    transport_items TEXT,
    device_no VARCHAR(50),
    status SMALLINT DEFAULT 1,
    insurance_expire DATE,
    inspection_expire DATE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE veh_vehicle IS '车辆表';
COMMENT ON COLUMN veh_vehicle.device_no IS '终端设备编号';

CREATE INDEX idx_veh_vehicle_ent ON veh_vehicle(enterprise_id);

-- 人员表（驾驶员、押运员）
CREATE TABLE per_personnel (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    id_card VARCHAR(18) UNIQUE,
    phone VARCHAR(20),
    type SMALLINT NOT NULL,
    enterprise_id BIGINT NOT NULL,
    qualification_no VARCHAR(50),
    qualification_type VARCHAR(100),
    qualification_issue_date DATE,
    qualification_expire_date DATE,
    status SMALLINT DEFAULT 1,
    photo VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE per_personnel IS '人员表';
COMMENT ON COLUMN per_personnel.type IS '类型 1驾驶员 2押运员 3安全员';

CREATE INDEX idx_per_personnel_ent ON per_personnel(enterprise_id);
CREATE INDEX idx_per_personnel_type ON per_personnel(type);

-- ========== 生产许可模块 ==========

-- 许可申请表
CREATE TABLE per_permit_application (
    id BIGINT PRIMARY KEY,
    application_no VARCHAR(50) UNIQUE NOT NULL,
    enterprise_id BIGINT NOT NULL,
    permit_type SMALLINT NOT NULL,
    chemical_id BIGINT,
    chemical_name VARCHAR(200),
    production_scale DECIMAL(12,2),
    storage_capacity DECIMAL(12,2),
    process_description TEXT,
    safety_evaluation_report VARCHAR(255),
    environmental_report VARCHAR(255),
    fire_safety_report VARCHAR(255),
    risk_level SMALLINT,
    risk_score DECIMAL(5,2),
    risk_factor TEXT,
    recommended_conditions TEXT,
    status SMALLINT DEFAULT 0,
    current_step INTEGER DEFAULT 0,
    submit_time TIMESTAMP,
    approve_time TIMESTAMP,
    valid_from DATE,
    valid_to DATE,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE per_permit_application IS '许可申请表';
COMMENT ON COLUMN per_permit_application.permit_type IS '许可类型 1生产许可 2储存许可 3使用许可';
COMMENT ON COLUMN per_permit_application.status IS '状态 0草稿 1待审批 2审批中 3已通过 4已驳回 5已撤销';
COMMENT ON COLUMN per_permit_application.current_step IS '当前审批步骤';

CREATE INDEX idx_permit_application_ent ON per_permit_application(enterprise_id);
CREATE INDEX idx_permit_application_status ON per_permit_application(status);

-- 审批记录表
CREATE TABLE per_approval_record (
    id BIGINT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    step INTEGER NOT NULL,
    dept_type SMALLINT NOT NULL,
    dept_id BIGINT,
    dept_name VARCHAR(100),
    approver_id BIGINT,
    approver_name VARCHAR(50),
    approve_result SMALLINT,
    approve_opinion TEXT,
    approve_time TIMESTAMP,
    deadline_time TIMESTAMP,
    is_reminded SMALLINT DEFAULT 0,
    remind_count INTEGER DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE per_approval_record IS '审批记录表';
COMMENT ON COLUMN per_approval_record.dept_type IS '部门类型 1安监 2环保 3消防';
COMMENT ON COLUMN per_approval_record.approve_result IS '审批结果 0待审批 1通过 2驳回';

CREATE INDEX idx_approval_record_app ON per_approval_record(application_id);
CREATE INDEX idx_approval_record_status ON per_approval_record(approve_result);

-- 许可证表
CREATE TABLE per_permit (
    id BIGINT PRIMARY KEY,
    permit_no VARCHAR(50) UNIQUE NOT NULL,
    application_id BIGINT,
    enterprise_id BIGINT NOT NULL,
    permit_type SMALLINT NOT NULL,
    chemical_name VARCHAR(200),
    production_scale DECIMAL(12,2),
    storage_capacity DECIMAL(12,2),
    issue_date DATE,
    valid_from DATE,
    valid_to DATE,
    issue_dept VARCHAR(100),
    conditions TEXT,
    status SMALLINT DEFAULT 1,
    qr_code VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE per_permit IS '许可证表';

CREATE INDEX idx_permit_ent ON per_permit(enterprise_id);
CREATE INDEX idx_permit_status ON per_permit(status);

-- ========== 运输管理模块 ==========

-- 运输计划表
CREATE TABLE trans_plan (
    id BIGINT PRIMARY KEY,
    plan_no VARCHAR(50) UNIQUE NOT NULL,
    enterprise_id BIGINT NOT NULL,
    transporter_id BIGINT NOT NULL,
    chemical_id BIGINT,
    chemical_name VARCHAR(200),
    chemical_quantity DECIMAL(12,2),
    chemical_unit VARCHAR(20),
    package_type VARCHAR(50),
    origin_address VARCHAR(500),
    origin_longitude DECIMAL(10,6),
    origin_latitude DECIMAL(10,6),
    destination_address VARCHAR(500),
    dest_longitude DECIMAL(10,6),
    dest_latitude DECIMAL(10,6),
    planned_departure_time TIMESTAMP,
    planned_arrival_time TIMESTAMP,
    vehicle_id BIGINT,
    plate_no VARCHAR(20),
    driver_id BIGINT,
    driver_name VARCHAR(50),
    escorter_id BIGINT,
    escorter_name VARCHAR(50),
    route_points TEXT,
    route_distance DECIMAL(10,2),
    route_duration INTEGER,
    risk_assessment TEXT,
    status SMALLINT DEFAULT 0,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE trans_plan IS '运输计划表';
COMMENT ON COLUMN trans_plan.status IS '状态 0草稿 1待审核 2已审核 3运输中 4已完成 5已取消';

CREATE INDEX idx_trans_plan_ent ON trans_plan(enterprise_id);
CREATE INDEX idx_trans_plan_status ON trans_plan(status);

-- 运单表
CREATE TABLE trans_waybill (
    id BIGINT PRIMARY KEY,
    waybill_no VARCHAR(50) UNIQUE NOT NULL,
    plan_id BIGINT,
    enterprise_id BIGINT NOT NULL,
    transporter_id BIGINT NOT NULL,
    chemical_id BIGINT,
    chemical_name VARCHAR(200),
    chemical_quantity DECIMAL(12,2),
    chemical_unit VARCHAR(20),
    un_no VARCHAR(20),
    hazard_class VARCHAR(50),
    origin_address VARCHAR(500),
    origin_longitude DECIMAL(10,6),
    origin_latitude DECIMAL(10,6),
    destination_address VARCHAR(500),
    dest_longitude DECIMAL(10,6),
    dest_latitude DECIMAL(10,6),
    departure_time TIMESTAMP,
    estimated_arrival_time TIMESTAMP,
    actual_arrival_time TIMESTAMP,
    vehicle_id BIGINT,
    plate_no VARCHAR(20),
    driver_id BIGINT,
    driver_name VARCHAR(50),
    driver_qualification_no VARCHAR(50),
    escorter_id BIGINT,
    escorter_name VARCHAR(50),
    escorter_qualification_no VARCHAR(50),
    route_points TEXT,
    status SMALLINT DEFAULT 1,
    abnormal_flag SMALLINT DEFAULT 0,
    abnormal_reason VARCHAR(500),
    temperature_min DECIMAL(8,2),
    temperature_max DECIMAL(8,2),
    pressure_min DECIMAL(8,2),
    pressure_max DECIMAL(8,2),
    qr_code VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE trans_waybill IS '运单表';
COMMENT ON COLUMN trans_waybill.status IS '状态 1待发车 2运输中 3已到达 4异常 5已完成';

CREATE INDEX idx_waybill_ent ON trans_waybill(enterprise_id);
CREATE INDEX idx_waybill_status ON trans_waybill(status);
CREATE INDEX idx_waybill_vehicle ON trans_waybill(vehicle_id);

-- 实时定位数据表
CREATE TABLE mon_gps_data (
    id BIGINT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    plate_no VARCHAR(20),
    waybill_id BIGINT,
    longitude DECIMAL(10,6) NOT NULL,
    latitude DECIMAL(10,6) NOT NULL,
    speed DECIMAL(8,2),
    direction INTEGER,
    altitude DECIMAL(8,2),
    temperature DECIMAL(8,2),
    pressure DECIMAL(8,2),
    liquid_level DECIMAL(8,2),
    status SMALLINT,
    collect_time TIMESTAMP NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE mon_gps_data IS '实时定位数据表';

CREATE INDEX idx_gps_vehicle ON mon_gps_data(vehicle_id);
CREATE INDEX idx_gps_waybill ON mon_gps_data(waybill_id);
CREATE INDEX idx_gps_time ON mon_gps_data(collect_time DESC);

-- ========== 告警模块 ==========

-- 告警表
CREATE TABLE alert_alert (
    id BIGINT PRIMARY KEY,
    alert_no VARCHAR(50) UNIQUE NOT NULL,
    alert_type SMALLINT NOT NULL,
    alert_level SMALLINT NOT NULL,
    source_type SMALLINT NOT NULL,
    source_id BIGINT,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    vehicle_id BIGINT,
    plate_no VARCHAR(20),
    waybill_id BIGINT,
    enterprise_id BIGINT,
    longitude DECIMAL(10,6),
    latitude DECIMAL(10,6),
    location_desc VARCHAR(500),
    happened_time TIMESTAMP,
    status SMALLINT DEFAULT 0,
    handler_id BIGINT,
    handler_name VARCHAR(50),
    handler_dept VARCHAR(100),
    handle_time TIMESTAMP,
    handle_result TEXT,
    handle_duration INTEGER,
    assigned_team_id BIGINT,
    assigned_team_name VARCHAR(100),
    assigned_time TIMESTAMP,
    upgrade_count INTEGER DEFAULT 0,
    deadline_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE alert_alert IS '告警表';
COMMENT ON COLUMN alert_alert.alert_type IS '告警类型 1路线偏离 2超速 3温度异常 4压力异常 5液位异常 6车辆故障 7其他';
COMMENT ON COLUMN alert_alert.alert_level IS '告警级别 1一般 2较重 3严重 4特别严重';
COMMENT ON COLUMN alert_alert.status IS '状态 0待分派 1处理中 2已处理 3已升级 4已关闭';

CREATE INDEX idx_alert_type ON alert_alert(alert_type);
CREATE INDEX idx_alert_level ON alert_alert(alert_level);
CREATE INDEX idx_alert_status ON alert_alert(status);
CREATE INDEX idx_alert_vehicle ON alert_alert(vehicle_id);
CREATE INDEX idx_alert_time ON alert_alert(create_time DESC);

-- 告警处置记录表
CREATE TABLE alert_handle_record (
    id BIGINT PRIMARY KEY,
    alert_id BIGINT NOT NULL,
    handler_id BIGINT,
    handler_name VARCHAR(50),
    handler_dept VARCHAR(100),
    action SMALLINT NOT NULL,
    description TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE alert_handle_record IS '告警处置记录表';
COMMENT ON COLUMN alert_handle_record.action IS '操作类型 1分派 2接单 3到场 4处置中 5处理完成 6升级 7关闭';

CREATE INDEX idx_alert_handle_alert ON alert_handle_record(alert_id);

-- 应急队伍表
CREATE TABLE emg_team (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type SMALLINT NOT NULL,
    dept_id BIGINT,
    leader VARCHAR(50),
    phone VARCHAR(20),
    address VARCHAR(500),
    longitude DECIMAL(10,6),
    latitude DECIMAL(10,6),
    member_count INTEGER DEFAULT 0,
    equipment TEXT,
    capability TEXT,
    status SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE emg_team IS '应急队伍表';
COMMENT ON COLUMN emg_team.type IS '类型 1消防 2交警 3医疗 4环保 5综合应急';

-- ========== 库存与领用模块 ==========

-- 仓库表
CREATE TABLE stk_warehouse (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) UNIQUE,
    enterprise_id BIGINT NOT NULL,
    address VARCHAR(500),
    longitude DECIMAL(10,6),
    latitude DECIMAL(10,6),
    area DECIMAL(12,2),
    capacity DECIMAL(12,2),
    storage_type SMALLINT,
    hazard_level SMALLINT,
    manager VARCHAR(50),
    manager_phone VARCHAR(20),
    fire_facility TEXT,
    status SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE stk_warehouse IS '仓库表';

CREATE INDEX idx_warehouse_ent ON stk_warehouse(enterprise_id);

-- 库存表
CREATE TABLE stk_inventory (
    id BIGINT PRIMARY KEY,
    warehouse_id BIGINT NOT NULL,
    chemical_id BIGINT NOT NULL,
    chemical_name VARCHAR(200),
    batch_no VARCHAR(50),
    quantity DECIMAL(12,2),
    unit VARCHAR(20),
    production_date DATE,
    expire_date DATE,
    storage_location VARCHAR(100),
    temperature DECIMAL(8,2),
    last_check_time TIMESTAMP,
    status SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE stk_inventory IS '库存表';

CREATE UNIQUE INDEX idx_inventory_wh_chem_batch ON stk_inventory(warehouse_id, chemical_id, batch_no);
CREATE INDEX idx_inventory_chemical ON stk_inventory(chemical_id);

-- 入库单
CREATE TABLE stk_inbound (
    id BIGINT PRIMARY KEY,
    inbound_no VARCHAR(50) UNIQUE NOT NULL,
    warehouse_id BIGINT NOT NULL,
    enterprise_id BIGINT NOT NULL,
    source_type SMALLINT,
    source_id BIGINT,
    chemical_id BIGINT,
    chemical_name VARCHAR(200),
    batch_no VARCHAR(50),
    quantity DECIMAL(12,2),
    unit VARCHAR(20),
    production_date DATE,
    expire_date DATE,
    operator_id BIGINT,
    operator_name VARCHAR(50),
    inbound_time TIMESTAMP,
    status SMALLINT DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE stk_inbound IS '入库单';

-- 领用申请表
CREATE TABLE stk_usage_application (
    id BIGINT PRIMARY KEY,
    application_no VARCHAR(50) UNIQUE NOT NULL,
    enterprise_id BIGINT NOT NULL,
    warehouse_id BIGINT,
    applicant_id BIGINT,
    applicant_name VARCHAR(50),
    applicant_dept VARCHAR(100),
    chemical_id BIGINT,
    chemical_name VARCHAR(200),
    apply_quantity DECIMAL(12,2),
    unit VARCHAR(20),
    usage_purpose TEXT,
    usage_date DATE,
    historical_avg_usage DECIMAL(12,2),
    current_inventory DECIMAL(12,2),
    is_over_limit SMALLINT DEFAULT 0,
    limit_reason VARCHAR(500),
    status SMALLINT DEFAULT 0,
    approver_id BIGINT,
    approver_name VARCHAR(50),
    approve_opinion TEXT,
    approve_time TIMESTAMP,
    actual_quantity DECIMAL(12,2),
    outbound_time TIMESTAMP,
    operator_id BIGINT,
    operator_name VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE stk_usage_application IS '领用申请表';
COMMENT ON COLUMN stk_usage_application.status IS '状态 0草稿 1待审批 2审批通过 3审批驳回 4已出库 5已取消';

CREATE INDEX idx_usage_application_ent ON stk_usage_application(enterprise_id);
CREATE INDEX idx_usage_application_status ON stk_usage_application(status);

-- 出库单
CREATE TABLE stk_outbound (
    id BIGINT PRIMARY KEY,
    outbound_no VARCHAR(50) UNIQUE NOT NULL,
    warehouse_id BIGINT NOT NULL,
    enterprise_id BIGINT NOT NULL,
    source_type SMALLINT,
    source_id BIGINT,
    chemical_id BIGINT,
    chemical_name VARCHAR(200),
    batch_no VARCHAR(50),
    quantity DECIMAL(12,2),
    unit VARCHAR(20),
    receiver VARCHAR(50),
    receiver_phone VARCHAR(20),
    operator_id BIGINT,
    operator_name VARCHAR(50),
    outbound_time TIMESTAMP,
    status SMALLINT DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE stk_outbound IS '出库单';

-- ========== 废弃处置模块 ==========

-- 废弃产生记录表
CREATE TABLE dis_waste_record (
    id BIGINT PRIMARY KEY,
    record_no VARCHAR(50) UNIQUE NOT NULL,
    enterprise_id BIGINT NOT NULL,
    chemical_id BIGINT,
    chemical_name VARCHAR(200),
    waste_type SMALLINT,
    quantity DECIMAL(12,2),
    unit VARCHAR(20),
    hazard_category VARCHAR(100),
    waste_description TEXT,
    generate_date DATE,
    storage_location VARCHAR(200),
    status SMALLINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE dis_waste_record IS '废弃产生记录表';
COMMENT ON COLUMN dis_waste_record.status IS '状态 0待转移 1转移中 2处置中 3已完成';

-- 转移联单
CREATE TABLE dis_transfer_manifest (
    id BIGINT PRIMARY KEY,
    manifest_no VARCHAR(50) UNIQUE NOT NULL,
    waste_record_id BIGINT,
    generator_id BIGINT NOT NULL,
    generator_name VARCHAR(200),
    disposal_unit_id BIGINT NOT NULL,
    disposal_unit_name VARCHAR(200),
    transporter_id BIGINT,
    transporter_name VARCHAR(200),
    chemical_id BIGINT,
    chemical_name VARCHAR(200),
    quantity DECIMAL(12,2),
    unit VARCHAR(20),
    package_type VARCHAR(50),
    waste_category VARCHAR(100),
    waste_code VARCHAR(50),
    transport_route TEXT,
    expected_transport_date DATE,
    actual_departure_time TIMESTAMP,
    actual_arrival_time TIMESTAMP,
    transporter_sign VARCHAR(50),
    transporter_sign_time TIMESTAMP,
    receiver_sign VARCHAR(50),
    receiver_sign_time TIMESTAMP,
    status SMALLINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE dis_transfer_manifest IS '转移联单';
COMMENT ON COLUMN dis_transfer_manifest.status IS '状态 0待确认 1待运输 2运输中 3待接收 4已接收 5处置中 6已完成';

CREATE INDEX idx_manifest_generator ON dis_transfer_manifest(generator_id);
CREATE INDEX idx_manifest_disposal ON dis_transfer_manifest(disposal_unit_id);
CREATE INDEX idx_manifest_status ON dis_transfer_manifest(status);

-- 处置记录表
CREATE TABLE dis_disposal_record (
    id BIGINT PRIMARY KEY,
    manifest_id BIGINT NOT NULL,
    disposal_unit_id BIGINT NOT NULL,
    chemical_name VARCHAR(200),
    quantity DECIMAL(12,2),
    unit VARCHAR(20),
    disposal_method VARCHAR(100),
    disposal_start_time TIMESTAMP,
    disposal_end_time TIMESTAMP,
    disposal_result TEXT,
    disposal_report VARCHAR(255),
    operator VARCHAR(50),
    status SMALLINT DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE dis_disposal_record IS '处置记录表';

-- ========== 统计报表模块 ==========

-- 日报表
CREATE TABLE rpt_daily (
    id BIGINT PRIMARY KEY,
    report_date DATE NOT NULL UNIQUE,
    total_enterprises INTEGER DEFAULT 0,
    total_permits INTEGER DEFAULT 0,
    new_permits INTEGER DEFAULT 0,
    total_waybills INTEGER DEFAULT 0,
    new_waybills INTEGER DEFAULT 0,
    transport_quantity DECIMAL(15,2) DEFAULT 0,
    total_alerts INTEGER DEFAULT 0,
    handled_alerts INTEGER DEFAULT 0,
    alert_response_avg_time DECIMAL(10,2),
    serious_alerts INTEGER DEFAULT 0,
    total_disposals INTEGER DEFAULT 0,
    disposal_quantity DECIMAL(15,2) DEFAULT 0,
    compliance_rate DECIMAL(5,2),
    accident_count INTEGER DEFAULT 0,
    generate_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE rpt_daily IS '日报表';

-- 区域统计表
CREATE TABLE rpt_region_stat (
    id BIGINT PRIMARY KEY,
    stat_date DATE NOT NULL,
    region_code VARCHAR(20) NOT NULL,
    region_name VARCHAR(100),
    enterprise_count INTEGER DEFAULT 0,
    permit_count INTEGER DEFAULT 0,
    waybill_count INTEGER DEFAULT 0,
    transport_quantity DECIMAL(15,2) DEFAULT 0,
    alert_count INTEGER DEFAULT 0,
    serious_alert_count INTEGER DEFAULT 0,
    disposal_count INTEGER DEFAULT 0,
    disposal_quantity DECIMAL(15,2) DEFAULT 0,
    compliance_rate DECIMAL(5,2),
    accident_count INTEGER DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_region_stat_date_region ON rpt_region_stat(stat_date, region_code);

-- 环节统计表
CREATE TABLE rpt_phase_stat (
    id BIGINT PRIMARY KEY,
    stat_date DATE NOT NULL,
    phase SMALLINT NOT NULL,
    phase_name VARCHAR(50),
    total_count INTEGER DEFAULT 0,
    compliant_count INTEGER DEFAULT 0,
    compliance_rate DECIMAL(5,2),
    incident_count INTEGER DEFAULT 0,
    avg_response_time DECIMAL(10,2),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE rpt_phase_stat IS '环节统计表';
COMMENT ON COLUMN rpt_phase_stat.phase IS '环节 1生产 2储存 3运输 4使用 5废弃处置';

CREATE UNIQUE INDEX idx_phase_stat_date_phase ON rpt_phase_stat(stat_date, phase);

-- ========== 消息通知模块 ==========

-- 消息表
CREATE TABLE msg_message (
    id BIGINT PRIMARY KEY,
    msg_type SMALLINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    biz_type SMALLINT,
    biz_id BIGINT,
    sender_id BIGINT,
    sender_name VARCHAR(50),
    priority SMALLINT DEFAULT 2,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE msg_message IS '消息表';
COMMENT ON COLUMN msg_message.msg_type IS '消息类型 1系统通知 2审批通知 3告警通知 4运单通知 5许可通知';

CREATE INDEX idx_msg_type ON msg_message(msg_type);
CREATE INDEX idx_msg_time ON msg_message(create_time DESC);

-- 消息接收表
CREATE TABLE msg_receiver (
    id BIGINT PRIMARY KEY,
    message_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    receiver_type SMALLINT,
    is_read SMALLINT DEFAULT 0,
    read_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_msg_receiver_user ON msg_receiver(receiver_id, is_read);
CREATE INDEX idx_msg_receiver_msg ON msg_receiver(message_id);

-- ========== 周边敏感点表 ==========

CREATE TABLE base_sensitive_point (
    id BIGINT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    type SMALLINT NOT NULL,
    address VARCHAR(500),
    longitude DECIMAL(10,6) NOT NULL,
    latitude DECIMAL(10,6) NOT NULL,
    radius INTEGER DEFAULT 500,
    population INTEGER,
    contact_person VARCHAR(50),
    contact_phone VARCHAR(20),
    description TEXT,
    status SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE base_sensitive_point IS '周边敏感点表';
COMMENT ON COLUMN base_sensitive_point.type IS '类型 1学校 2医院 3居民区 4水源地 5政府机关 6其他';

CREATE INDEX idx_sensitive_point_type ON base_sensitive_point(type);

-- ========== 初始化数据 ==========

-- 初始化超级管理员用户
INSERT INTO sys_user (id, username, password, nickname, real_name, status)
VALUES (1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', '系统管理员', 1);

-- 初始化角色
INSERT INTO sys_role (id, name, code, sort, status, data_scope) VALUES
(1, '超级管理员', 'admin', 1, 1, 1),
(2, '安监人员', 'safety_inspector', 2, 1, 2),
(3, '环保人员', 'environmental', 3, 1, 2),
(4, '消防人员', 'firefighter', 4, 1, 2),
(5, '企业用户', 'enterprise', 5, 1, 4),
(6, '应急指挥', 'emergency_commander', 6, 1, 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 初始化部门
INSERT INTO sys_dept (id, name, parent_id, order_num, status) VALUES
(1, '应急管理局', 0, 1, 1),
(2, '安全生产监督管理科', 1, 1, 1),
(3, '环境保护科', 1, 2, 1),
(4, '消防救援支队', 1, 3, 1),
(5, '应急指挥中心', 1, 4, 1);

-- ========== 消息模块表 ==========

-- 消息表
CREATE TABLE msg_message (
    id BIGINT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    msg_type SMALLINT NOT NULL DEFAULT 1,
    priority SMALLINT DEFAULT 2,
    business_id BIGINT,
    business_type VARCHAR(50),
    sender_id BIGINT,
    sender_name VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE msg_message IS '消息表';
COMMENT ON COLUMN msg_message.title IS '消息标题';
COMMENT ON COLUMN msg_message.content IS '消息内容';
COMMENT ON COLUMN msg_message.msg_type IS '消息类型 1系统通知 2审批通知 3告警通知 4运单通知 5许可通知';
COMMENT ON COLUMN msg_message.priority IS '优先级 1高 2中 3低';
COMMENT ON COLUMN msg_message.business_id IS '业务ID';
COMMENT ON COLUMN msg_message.business_type IS '业务类型';
COMMENT ON COLUMN msg_message.sender_id IS '发送人ID';
COMMENT ON COLUMN msg_message.sender_name IS '发送人名称';

CREATE INDEX idx_msg_message_type ON msg_message(msg_type);
CREATE INDEX idx_msg_message_create_time ON msg_message(create_time);
CREATE INDEX idx_msg_message_business ON msg_message(business_type, business_id);

-- 消息接收表
CREATE TABLE msg_receiver (
    id BIGINT PRIMARY KEY,
    message_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    receiver_name VARCHAR(50),
    is_read SMALLINT DEFAULT 0,
    read_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE msg_receiver IS '消息接收表';
COMMENT ON COLUMN msg_receiver.message_id IS '消息ID';
COMMENT ON COLUMN msg_receiver.receiver_id IS '接收人ID';
COMMENT ON COLUMN msg_receiver.receiver_name IS '接收人名称';
COMMENT ON COLUMN msg_receiver.is_read IS '是否已读 0未读 1已读';
COMMENT ON COLUMN msg_receiver.read_time IS '阅读时间';

CREATE INDEX idx_msg_receiver_message_id ON msg_receiver(message_id);
CREATE INDEX idx_msg_receiver_receiver_id ON msg_receiver(receiver_id);
CREATE INDEX idx_msg_receiver_unread ON msg_receiver(receiver_id, is_read);
