-- 车辆表
CREATE TABLE IF NOT EXISTS sys_vehicle (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    vehicle_no VARCHAR(50) COMMENT '车辆编号',
    plate_number VARCHAR(20) UNIQUE COMMENT '车牌号',
    vin VARCHAR(50) COMMENT '车架号(VIN)',
    brand VARCHAR(50) COMMENT '品牌',
    model VARCHAR(50) COMMENT '车型',
    type VARCHAR(50) COMMENT '车辆类型',
    is_new_energy TINYINT(1) DEFAULT 0 COMMENT '是否新能源',
    color VARCHAR(20) COMMENT '颜色',
    daily_rate DECIMAL(10,2) COMMENT '日租金',
    mileage INT DEFAULT 0 COMMENT '当前里程',
    next_service_mileage INT DEFAULT 10000 COMMENT '下次保养里程',
    location VARCHAR(100) COMMENT '停放位置',
    insurance_company VARCHAR(100) COMMENT '当前保险公司',
    insurance_expiry DATE COMMENT '保险到期日期',
    last_service DATE COMMENT '上次保养日期',
    purchase_date DATE COMMENT '购置日期',
    purchase_cost DECIMAL(10,2) COMMENT '购置成本',
    expected_years INT DEFAULT 10 COMMENT '预计使用年限(年)',
    battery_capacity DECIMAL(10,1) COMMENT '电池容量(kWh)',
    battery_health INT COMMENT '电池健康度(%)',
    max_range INT COMMENT '最大续航(km)',
    status VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '状态: AVAILABLE/RENTED/MAINTENANCE/RESERVED',
    image_paths TEXT COMMENT '车辆图片路径，逗号分隔',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- 客户表
CREATE TABLE IF NOT EXISTS sys_customer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    customer_type VARCHAR(20) DEFAULT 'PERSONAL' COMMENT '客户类型: PERSONAL/COMPANY',
    name VARCHAR(50) COMMENT '姓名/单位名称',
    manager_name VARCHAR(50) COMMENT '单位负责人姓名',
    phone VARCHAR(20) COMMENT '手机号',
    id_card VARCHAR(20) COMMENT '身份证号',
    email VARCHAR(100) COMMENT '邮箱',
    gender VARCHAR(10) COMMENT '性别',
    license_no VARCHAR(50) COMMENT '驾驶证号',
    license_expiry DATE COMMENT '驾驶证有效期',
    member_level VARCHAR(20) DEFAULT 'NORMAL' COMMENT '会员等级',
    credit_score INT DEFAULT 600 COMMENT '信用分(300-950)',
    points INT DEFAULT 0 COMMENT '积分',
    total_spent DECIMAL(10,2) DEFAULT 0 COMMENT '累计消费',
    total_rentals INT DEFAULT 0 COMMENT '累计租赁次数',
    balance DECIMAL(10,2) DEFAULT 0 COMMENT '账户余额',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    register_time DATETIME COMMENT '注册时间',
    last_rental_time DATETIME COMMENT '最近租赁时间',
    blacklisted TINYINT(1) DEFAULT 0 COMMENT '是否黑名单',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 客户信用分计算日志
CREATE TABLE IF NOT EXISTS sys_customer_credit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    previous_score INT DEFAULT 0 COMMENT '刷新前信用分',
    new_score INT DEFAULT 0 COMMENT '刷新后信用分',
    base_score INT DEFAULT 0 COMMENT '基础分',
    spending_score INT DEFAULT 0 COMMENT '消费分',
    member_bonus INT DEFAULT 0 COMMENT '会员等级加分',
    blacklisted TINYINT(1) DEFAULT 0 COMMENT '是否黑名单',
    reason VARCHAR(50) DEFAULT 'MANUAL_REFRESH' COMMENT '刷新原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户信用分计算日志';

-- 订单表
CREATE TABLE IF NOT EXISTS sys_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_no VARCHAR(50) UNIQUE COMMENT '订单编号',
    customer_id BIGINT COMMENT '客户ID',
    vehicle_id BIGINT COMMENT '车辆ID',
    reserve_start_time DATETIME COMMENT '预约开始时间',
    reserve_end_time DATETIME COMMENT '预约结束时间',
    actual_pickup_time DATETIME COMMENT '实际取车时间',
    actual_return_time DATETIME COMMENT '实际还车时间',
    pickup_location VARCHAR(100) COMMENT '取车停放点',
    return_location VARCHAR(100) COMMENT '还车停放点',
    rental_days INT COMMENT '租赁天数',
    daily_rate DECIMAL(10,2) COMMENT '日租金',
    base_rent DECIMAL(10,2) COMMENT '基础租金',
    service_fee DECIMAL(10,2) DEFAULT 0 COMMENT '服务费',
    insurance_fee DECIMAL(10,2) DEFAULT 0 COMMENT '保险费',
    coupon_discount DECIMAL(10,2) DEFAULT 0 COMMENT '优惠券折扣',
    total_amount DECIMAL(10,2) COMMENT '总金额',
    deposit_amount DECIMAL(10,2) COMMENT '押金',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 优惠券表
CREATE TABLE IF NOT EXISTS sys_coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    code VARCHAR(50) UNIQUE COMMENT '优惠券码',
    name VARCHAR(100) COMMENT '优惠券名称',
    type VARCHAR(20) COMMENT '类型: CASH/DISCOUNT',
    value DECIMAL(10,2) COMMENT '值',
    min_amount DECIMAL(10,2) DEFAULT 0 COMMENT '最低消费金额',
    valid_from DATE COMMENT '有效期开始',
    valid_to DATE COMMENT '有效期结束',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    total_count INT DEFAULT 0 COMMENT '总数量',
    used_count INT DEFAULT 0 COMMENT '已使用数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 停放点表
CREATE TABLE IF NOT EXISTS sys_parking_location (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) COMMENT '停放点名称',
    code VARCHAR(50) COMMENT '停放点编码',
    address VARCHAR(200) COMMENT '地址',
    capacity INT COMMENT '容量',
    current_vehicles INT DEFAULT 0 COMMENT '当前停放车辆数',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/INACTIVE',
    manager VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    description TEXT COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停放点表';

-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（明文示例，生产环境请加密存储）',
    real_name VARCHAR(50) COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像地址',
    role VARCHAR(50) COMMENT '角色编码，如 ADMIN',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '账号状态: ACTIVE/DISABLED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(200) COMMENT '描述',
    permissions TEXT COMMENT '权限标识列表，逗号分隔',
    status TINYINT(1) DEFAULT 1 COMMENT '状态: 1 启用, 0 禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    menu_name VARCHAR(100) NOT NULL COMMENT '菜单名称',
    menu_code VARCHAR(50) DEFAULT NULL COMMENT '菜单编码',
    parent_id VARCHAR(32) DEFAULT '0' COMMENT '父菜单ID，0 表示根节点',
    order_num INT DEFAULT 0 COMMENT '排序号',
    path VARCHAR(200) DEFAULT NULL COMMENT '前端路由路径',
    component VARCHAR(200) DEFAULT NULL COMMENT '前端组件路径',
    icon VARCHAR(50) DEFAULT NULL COMMENT '菜单图标',
    status VARCHAR(20) DEFAULT 'ENABLED' COMMENT '状态: ENABLED/DISABLED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 车辆品牌表
CREATE TABLE IF NOT EXISTS sys_vehicle_brand (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '品牌名称',
    status TINYINT(1) DEFAULT 1 COMMENT '状态: 1 启用, 0 禁用',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆品牌表';

-- 车辆类型表
CREATE TABLE IF NOT EXISTS sys_vehicle_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '类型名称',
    status TINYINT(1) DEFAULT 1 COMMENT '状态: 1 启用, 0 禁用',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆类型表';

-- 车辆颜色表
CREATE TABLE IF NOT EXISTS sys_vehicle_color (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '颜色名称',
    status TINYINT(1) DEFAULT 1 COMMENT '状态: 1 启用, 0 禁用',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆颜色表';

-- 车辆维修记录表
CREATE TABLE IF NOT EXISTS sys_vehicle_repair (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    manager_name VARCHAR(50) NOT NULL COMMENT '维修负责人',
    manager_phone VARCHAR(20) NOT NULL COMMENT '负责人电话',
    amount DECIMAL(10,2) NOT NULL COMMENT '维修金额',
    description TEXT NOT NULL COMMENT '维修描述',
    repair_start_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '维修开始时间',
    repair_end_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '维修完成时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆维修记录表';

-- 车辆续保记录表
CREATE TABLE IF NOT EXISTS sys_vehicle_insurance_renewal (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    manager_name VARCHAR(50) NOT NULL COMMENT '续保负责人',
    manager_phone VARCHAR(20) NOT NULL COMMENT '负责人电话',
    amount DECIMAL(10,2) NOT NULL COMMENT '续保金额',
    insurance_company VARCHAR(100) COMMENT '保险公司',
    description TEXT COMMENT '续保描述',
    renewal_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '续保时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆续保记录表';

-- 车辆保养记录表
CREATE TABLE IF NOT EXISTS sys_vehicle_maintenance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    manager_name VARCHAR(50) NOT NULL COMMENT '保养负责人',
    manager_phone VARCHAR(20) NOT NULL COMMENT '负责人电话',
    amount DECIMAL(10,2) NOT NULL COMMENT '保养金额',
    next_service_mileage INT NOT NULL COMMENT '下次保养里程',
    description TEXT NOT NULL COMMENT '保养描述',
    service_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '保养时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆保养记录表';

-- 财务流水表
CREATE TABLE IF NOT EXISTS sys_finance_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    biz_type VARCHAR(50) COMMENT '业务类型: ORDER_RENTAL/VEHICLE_REPAIR/VEHICLE_RENEWAL/VEHICLE_MAINTENANCE/YEAR_CLOSE',
    biz_id BIGINT COMMENT '业务主键ID',
    order_id BIGINT COMMENT '订单ID',
    vehicle_id BIGINT COMMENT '车辆ID',
    customer_id BIGINT COMMENT '客户ID',
    direction TINYINT NOT NULL COMMENT '方向: 1 收入, 2 支出',
    category VARCHAR(50) COMMENT '分类: 租赁/维修/续保/保养/年结',
    amount DECIMAL(12,2) NOT NULL COMMENT '金额',
    occur_time DATETIME NOT NULL COMMENT '发生时间',
    operator VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务流水表';

INSERT INTO car_rental.sys_menu (menu_name,menu_code,parent_id,order_num,`path`,component,icon,status,create_time,update_time) VALUES
	 ('首页','dashboard:view','0',0,'/dashboard','dashboard/Dashboard','DataAnalysis','ENABLED','2026-03-16 09:50:29','2026-03-16 09:51:59'),
	 ('车辆中心',NULL,'0',2,'/vehicle',NULL,'Van','ENABLED','2026-03-16 09:50:29','2026-03-16 09:50:29'),
	 ('用车管理',NULL,'0',0,'/order','','Tickets','ENABLED','2026-03-16 09:50:29','2026-03-16 15:52:26'),
	 ('客户管理',NULL,'0',4,'/customer',NULL,'User','ENABLED','2026-03-16 09:50:29','2026-03-16 09:50:29'),
	 ('财务管理',NULL,'0',5,'/finance',NULL,'Money','ENABLED','2026-03-16 09:50:29','2026-03-16 09:50:29'),
	 ('系统设置',NULL,'0',6,'/settings',NULL,'Setting','ENABLED','2026-03-16 09:50:29','2026-03-16 09:50:29'),
	 ('车辆管理','vehicle:list','2',0,'/vehicle/list','vehicle/VehicleList','Van','ENABLED','2026-03-16 09:50:29','2026-03-16 14:29:52'),
	 ('车辆入库','vehicle:add','2',2,'/vehicle/entry','vehicle/VehicleEntry','Plus','ENABLED','2026-03-16 09:50:29','2026-03-16 09:50:29'),
	 ('车辆维修记录','vehicle:repair:record','2',3,'/vehicle/repair-records','vehicle/VehicleRepairRecords','List','ENABLED','2026-03-18 10:20:00','2026-03-18 10:20:00'),
	 ('车辆续保记录','vehicle:renewal:record','2',4,'/vehicle/renewal-records','vehicle/VehicleRenewalRecords','List','ENABLED','2026-03-18 10:20:00','2026-03-18 10:20:00'),
	 ('车辆保养记录','vehicle:maintenance:record','2',5,'/vehicle/maintenance-records','vehicle/VehicleMaintenanceRecords','List','ENABLED','2026-03-18 10:20:00','2026-03-18 10:20:00'),
	 ('租赁列表','order:list','3',0,'/order/list','order/OrderList','Tickets','ENABLED','2026-03-16 09:50:29','2026-03-16 16:05:57'),
	 ('申请用车','order:create','3',0,'/order/create','order/OrderCreate','Plus','ENABLED','2026-03-16 09:50:29','2026-03-16 15:53:14');
INSERT INTO car_rental.sys_menu (menu_name,menu_code,parent_id,order_num,`path`,component,icon,status,create_time,update_time) VALUES
	 ('优惠券管理','order:coupon','3',3,'/order/coupon','order/OrderCoupon','Ticket','ENABLED','2026-03-16 09:50:29','2026-03-16 09:50:29'),
	 ('客户列表','customer:list','4',1,'/customer/list','customer/CustomerList','User','ENABLED','2026-03-16 09:50:29','2026-03-16 09:50:29'),
	 ('财务流水','finance:list','5',0,'/finance/records','finance/FinanceRecords','List','ENABLED','2026-03-16 09:50:29','2026-03-16 10:10:14'),
	 ('财务年结','finance:yearclose','5',1,'/finance/year-close','finance/FinanceYearClose','DataAnalysis','ENABLED','2026-03-24 16:10:00','2026-03-24 16:10:00'),
	 ('停放点管理','system:store','2',0,'/settings/store','settings/SettingsStore','OfficeBuilding','ENABLED','2026-03-16 09:50:29','2026-03-16 10:43:37'),
	 ('用户管理','system:user','6',1,'/settings/user','settings/SettingsUser','UserFilled','ENABLED','2026-03-16 09:50:29','2026-03-16 09:54:08'),
	 ('菜单设置','system:menu','6',4,'/settings/menu','settings/MenuSettings','Menu','ENABLED','2026-03-16 09:50:29','2026-03-16 09:50:29'),
	 ('角色设置','system:role','6',1,'/settings/role','settings/RoleSettings','Key','ENABLED','2026-03-16 09:50:29','2026-03-16 09:54:20'),
	 ('车辆类型','vehicle:type','2',4,'/vehicle/type','vehicle/VehicleType','List','ENABLED','2026-03-16 14:52:42','2026-03-16 14:52:42'),
	 ('车辆品牌','vehicle:brand','2',5,'/vehicle/brand','vehicle/VehicleBrand','PriceTag','ENABLED','2026-03-16 14:52:42','2026-03-16 14:52:42'),
	 ('车辆颜色','vehicle:color','2',6,'/vehicle/color','vehicle/VehicleColor','Memo','ENABLED','2026-03-16 14:52:42','2026-03-16 14:52:42');
