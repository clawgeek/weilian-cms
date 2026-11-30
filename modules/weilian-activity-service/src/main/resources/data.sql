-- 演示数据：示例活动与奖品池。生产环境由后台配置写入数据库。
INSERT INTO campaign (id, code, type, title, daily_limit, status)
VALUES (1, 'C-DEMO', 'roulette', '双十二幸运大转盘', 1, 'ONLINE');

INSERT INTO prize (campaign_id, code, name, prize_type, weight, total_stock, remain_stock, amount, wheel_index)
VALUES
(1, 'P-CASH',    '8.8元现金红包', 'CASH',    5,  20,   20,  880, 0),
(1, 'P-COUPON',  '满50减10优惠券', 'COUPON', 20, 100, 100,    0, 1),
(1, 'P-POINTS',  '20 积分',       'POINTS', 30, 200, 200,   20, 2),
(1, 'P-GOODS',   '精美周边',       'GOODS',   5,  10,  10,    0, 3),
(1, 'P-NOTHING', '谢谢参与',       'NOTHING',40, 9999,9999,   0, 4);
