-- 初始数据

-- 角色数据
INSERT INTO sys_role (role_name, role_code, description) VALUES 
('超级管理员', 'SUPER_ADMIN', '系统超级管理员，拥有所有权限'),
('管理员', 'ADMIN', '普通管理员'),
('普通用户', 'USER', '移动端普通用户');

-- 菜单数据
INSERT INTO sys_menu (menu_name, parent_id, path, component, icon, type, sort, perms, status) VALUES 
('系统管理', 0, '/system', 'Layout', 'system', 1, 1, NULL, 1),
('用户管理', 1, '/system/user', 'system/user/index', 'user', 2, 1, 'system:user:list', 1),
('角色管理', 1, '/system/role', 'system/role/index', 'role', 2, 2, 'system:role:list', 1),
('菜单管理', 1, '/system/menu', 'system/menu/index', 'menu', 2, 3, 'system:menu:list', 1),

('房源管理', 0, '/house', 'Layout', 'house', 1, 2, NULL, 1),
('公寓管理', 5, '/house/apartment', 'house/apartment/index', 'apartment', 2, 1, 'house:apartment:list', 1),
('房间管理', 5, '/house/room', 'house/room/index', 'room', 2, 2, 'house:room:list', 1),
('属性配置', 5, '/house/attribute', 'house/attribute/index', 'config', 2, 3, 'house:attribute:list', 1),

('预约管理', 0, '/appointment', 'Layout', 'appointment', 1, 3, NULL, 1),
('看房预约', 9, '/appointment/viewing', 'appointment/viewing/index', 'viewing', 2, 1, 'appointment:viewing:list', 1),

('租约管理', 0, '/lease', 'Layout', 'contract', 1, 4, NULL, 1),
('租约列表', 11, '/lease/contract', 'lease/contract/index', 'contract', 2, 1, 'lease:contract:list', 1),
('租约审批', 11, '/lease/audit', 'lease/audit/index', 'audit', 2, 2, 'lease:audit:list', 1),
('租金管理', 11, '/lease/rent', 'lease/rent/index', 'money', 2, 3, 'lease:rent:list', 1);

-- 房间属性配置
INSERT INTO room_attribute (attr_name, attr_code, attr_type, sort) VALUES 
('一居室', 'YJS', 'room_type', 1),
('两居室', 'EJS', 'room_type', 2),
('三居室', 'SJS', 'room_type', 3),
('四居室', 'SSJS', 'room_type', 4),

('东', 'EAST', 'orientation', 1),
('南', 'SOUTH', 'orientation', 2),
('西', 'WEST', 'orientation', 3),
('北', 'NORTH', 'orientation', 4),
('南北通透', 'N_S', 'orientation', 5),

('毛坯', 'MK', 'decoration', 1),
('简装', 'JZ', 'decoration', 2),
('精装', 'JINGZ', 'decoration', 3),
('豪装', 'HZ', 'decoration', 4),

('空调', 'KT', 'facility', 1),
('洗衣机', 'XYJ', 'facility', 2),
('冰箱', 'BX', 'facility', 3),
('热水器', 'RSQ', 'facility', 4),
('宽带', 'KD', 'facility', 5),
('电视', 'DS', 'facility', 6),
('床', 'CHUANG', 'facility', 7),
('衣柜', 'YIGUI', 'facility', 8),
('沙发', 'SHAFA', 'facility', 9),
('餐桌', 'CANZHUO', 'facility', 10);

-- 管理员账号 (密码: admin123)
INSERT INTO sys_user (username, password, nickname, phone, user_type, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5', '系统管理员', '13800138000', 2, 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 角色菜单关联
INSERT INTO sys_role_menu (role_id, menu_id) VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14);

-- 示例公寓数据
INSERT INTO apartment (apartment_name, address, province, city, district, total_rooms, available_rooms, min_price, max_price, description, status) VALUES 
('阳光公寓', '北京市朝阳区建国路88号', '北京市', '北京市', '朝阳区', 50, 35, 3500.00, 6500.00, '阳光公寓位于CBD核心区域，交通便利，配套完善', 1),
('绿城花园', '上海市浦东新区张江高科技园区', '上海市', '上海市', '浦东新区', 80, 60, 4000.00, 8000.00, '绿城花园紧邻张江高科，是年轻白领的理想居所', 1),
('幸福里社区', '广州市天河区珠江新城', '广东省', '广州市', '天河区', 120, 90, 3000.00, 7500.00, '幸福里社区，给你一个温馨的家', 1);

-- 示例房间数据
INSERT INTO room (apartment_id, room_number, floor, area, price, deposit, room_type, orientation, decoration, status) VALUES 
(1, '101', 1, 35.5, 3500.00, 7000.00, '一居室', '南', '精装', 1),
(1, '102', 1, 45.0, 4200.00, 8400.00, '两居室', '南北通透', '精装', 1),
(1, '201', 2, 38.0, 3800.00, 7600.00, '一居室', '东', '简装', 1),
(2, '101', 1, 42.0, 4500.00, 9000.00, '一居室', '南', '精装', 1),
(2, '102', 1, 55.0, 5500.00, 11000.00, '两居室', '南北通透', '豪装', 1),
(3, '101', 1, 30.0, 3000.00, 6000.00, '一居室', '南', '简装', 1);