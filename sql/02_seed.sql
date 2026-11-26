-- ============================================================
-- 种子数据：管理员 admin / admin123
-- 普通用户（示例）统一密码：123456
-- 示例用户密保：自定义密保码 / cumt2026
-- 重复执行会覆盖同 ID 的示例数据，不会清空其他数据
-- ============================================================
USE comment_together;
SET NAMES utf8mb4;

INSERT INTO app_user (uid, username, password, nickname, avatar, role, status, security_question, security_code_hash, created_at) VALUES
(10000, 'admin', '$2b$10$7SR7sTvlbGeHpdG9ARV7NOmxw4QD8a/ZzmbJJNVpPgqj6FSOVJygm', '平台管理员', NULL, 'ADMIN', 'NORMAL', NULL, NULL, DATE_SUB(NOW(), INTERVAL 180 DAY)),
(10001, 'xiaoyu', '$2b$10$wGmH1v4Uvk41H1Mjlor57es/CFIm7GzfB5Bb1aIuTHr6TLnEHt5iG', '小雨', NULL, 'USER', 'NORMAL', 'CUSTOM', '$2b$10$yKra7wUvTadjOWQRvazugOwVHzDE7y2.HRzw8Yb9YNH5HW1PJRtdO', DATE_SUB(NOW(), INTERVAL 96 DAY)),
(10002, 'kanshan', '$2b$10$wGmH1v4Uvk41H1Mjlor57es/CFIm7GzfB5Bb1aIuTHr6TLnEHt5iG', '看山', NULL, 'USER', 'NORMAL', 'CUSTOM', '$2b$10$yKra7wUvTadjOWQRvazugOwVHzDE7y2.HRzw8Yb9YNH5HW1PJRtdO', DATE_SUB(NOW(), INTERVAL 88 DAY)),
(10003, 'tangyuan', '$2b$10$wGmH1v4Uvk41H1Mjlor57es/CFIm7GzfB5Bb1aIuTHr6TLnEHt5iG', '汤圆', NULL, 'USER', 'NORMAL', 'CUSTOM', '$2b$10$yKra7wUvTadjOWQRvazugOwVHzDE7y2.HRzw8Yb9YNH5HW1PJRtdO', DATE_SUB(NOW(), INTERVAL 64 DAY)),
(10004, 'ajie', '$2b$10$wGmH1v4Uvk41H1Mjlor57es/CFIm7GzfB5Bb1aIuTHr6TLnEHt5iG', '阿杰', NULL, 'USER', 'NORMAL', 'CUSTOM', '$2b$10$yKra7wUvTadjOWQRvazugOwVHzDE7y2.HRzw8Yb9YNH5HW1PJRtdO', DATE_SUB(NOW(), INTERVAL 51 DAY)),
(10005, 'mianmian', '$2b$10$wGmH1v4Uvk41H1Mjlor57es/CFIm7GzfB5Bb1aIuTHr6TLnEHt5iG', '绵绵', NULL, 'USER', 'NORMAL', 'CUSTOM', '$2b$10$yKra7wUvTadjOWQRvazugOwVHzDE7y2.HRzw8Yb9YNH5HW1PJRtdO', DATE_SUB(NOW(), INTERVAL 38 DAY)),
(10006, 'laoyu', '$2b$10$wGmH1v4Uvk41H1Mjlor57es/CFIm7GzfB5Bb1aIuTHr6TLnEHt5iG', '老鱼', NULL, 'USER', 'NORMAL', 'CUSTOM', '$2b$10$yKra7wUvTadjOWQRvazugOwVHzDE7y2.HRzw8Yb9YNH5HW1PJRtdO', DATE_SUB(NOW(), INTERVAL 22 DAY)),
(10007, 'nanguo', '$2b$10$wGmH1v4Uvk41H1Mjlor57es/CFIm7GzfB5Bb1aIuTHr6TLnEHt5iG', '南果', NULL, 'USER', 'NORMAL', 'CUSTOM', '$2b$10$yKra7wUvTadjOWQRvazugOwVHzDE7y2.HRzw8Yb9YNH5HW1PJRtdO', DATE_SUB(NOW(), INTERVAL 9 DAY))
ON DUPLICATE KEY UPDATE
    password = VALUES(password), nickname = VALUES(nickname), avatar = VALUES(avatar),
    role = VALUES(role), status = VALUES(status),
    security_question = VALUES(security_question), security_code_hash = VALUES(security_code_hash);

INSERT INTO merchant (sid, name, image, description, category, created_at) VALUES
(20001, '川味小厨', '/images/merchants/chuanwei.jpg', '南门旁开了七年的川湘小馆，辣子鸡和回锅肉是招牌。', '川湘菜', DATE_SUB(NOW(), INTERVAL 120 DAY)),
(20002, '麦香汉堡', '/images/merchants/burger.jpg', '现烤面包胚与厚切牛肉饼，学生党夜宵常客。', '汉堡炸鸡', DATE_SUB(NOW(), INTERVAL 115 DAY)),
(20003, '轻食研究所', '/images/merchants/salad.jpg', '低卡但不寡淡，主打鸡胸肉沙拉和能量碗。', '轻食沙拉', DATE_SUB(NOW(), INTERVAL 108 DAY)),
(20004, '兰州拉面', '/images/merchants/noodle.jpg', '一清二白三红四绿，冬天最治愈的一碗热汤面。', '面食', DATE_SUB(NOW(), INTERVAL 101 DAY)),
(20005, '元气寿司', '/images/merchants/sushi.jpg', '校门口的高性价比日料，午市套餐很能打。', '日料', DATE_SUB(NOW(), INTERVAL 95 DAY)),
(20006, '老矿大烧烤', '/images/merchants/bbq.jpg', '炭火现烤，图书馆闭馆后的人间烟火。', '烧烤宵夜', DATE_SUB(NOW(), INTERVAL 89 DAY)),
(20007, '茶语时光', '/images/merchants/tea.jpg', '真茶真奶，桂花乌龙和茉莉奶绿是常点款。', '奶茶饮品', DATE_SUB(NOW(), INTERVAL 80 DAY)),
(20008, '南门鸡公煲', '/images/posts/grill.jpg', '南门夜市的人气鸡公煲，酱香浓郁，配菜可以自选。', '川湘菜', DATE_SUB(NOW(), INTERVAL 14 DAY)),
(20009, '食堂二楼麻辣香锅', '/images/posts/spicy-chicken.jpg', '自选食材现炒，麻辣干香，是赶课日的快速选择。', '食堂风味', DATE_SUB(NOW(), INTERVAL 12 DAY)),
(20010, '一口面包', '/images/posts/bakery.jpg', '南门新开的社区面包店，海盐卷和肉桂卷值得一试。', '烘焙甜品', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(20011, '小锅米线', '/images/posts/noodle-bowl.jpg', '一人一锅现煮米线，汤底清爽，适合下雨天。', '米线面食', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(20012, '鲜果茶铺', '/images/posts/milk-tea.jpg', '主打鲜果茶与现萃茶，下课后来一杯刚刚好。', '奶茶饮品', DATE_SUB(NOW(), INTERVAL 6 DAY))
ON DUPLICATE KEY UPDATE
    image = VALUES(image), description = VALUES(description), category = VALUES(category);

INSERT INTO post (pid, uid, sid, title, content, rating, images, deleted, featured, created_at) VALUES
(30012, 10001, 20001, '一口入魂！川味小厨辣子鸡测评',
 '今天赶完小组作业，果断点了川味小厨的辣子鸡。鸡肉是炸过再炒的，外皮干香，里面的肉还嫩，花椒和干辣椒的香气很足。\n\n分量对两个人刚好，配米饭很下饭，缺点就是油稍微有点大。整体五星，冬天吃这一口太满足了。',
 5, JSON_ARRAY('/images/posts/spicy-chicken.jpg', '/images/posts/rice.jpg'), 0, 1, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(30011, 10004, 20006, '图书馆闭馆后的深夜食堂：老矿大烧烤',
 '十点半从图书馆出来，和朋友直奔老矿大烧烤。烤五花肉油脂烤得很透，撒料偏孜然口，烤茄子蒜蓉给得很实在。\n\n人均三十多，适合几个人一起。建议错峰，十一点之后要等位。',
 5, JSON_ARRAY('/images/posts/bbq-skewers.jpg'), 0, 1, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(30010, 10003, 20003, '轻食研究所：减脂期也能吃得开心',
 '连续吃了一周轻食研究所，最推荐香煎鸡胸能量碗。鸡胸不柴，南瓜和藜麦给得很足，酱汁可以单独装。\n\n这一份大概 450 大卡，下午上课不会饿。唯一的小建议是生菜有时切得有点大块。',
 5, JSON_ARRAY('/images/posts/salad-bowl.jpg'), 0, 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(30009, 10002, 20002, '麦香汉堡新品双层芝士牛堡，真实测评',
 '被朋友圈安利来试新品。牛肉饼比常规款厚，芝士能拉丝，酸黄瓜很解腻。\n\n外卖送到的时候薯条有一点点软，汉堡本体还是热的。建议在宿舍楼下自提，口感会好很多。四星。',
 4, JSON_ARRAY('/images/posts/burger-stack.jpg'), 0, 0, DATE_SUB(NOW(), INTERVAL 28 HOUR)),
(30008, 10005, 20004, '兰州拉面，汤清面劲，冬天续命',
 '降温的晚上来一碗真的太舒服了。汤底清亮，萝卜片给得不少，辣子单独加。面条选了二细，泡一会儿也不会坨。\n\n牛肉片略薄，但十几块的价格可以接受。',
 4, JSON_ARRAY('/images/posts/noodle-bowl.jpg'), 0, 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(30007, 10006, 20005, '元气寿司的午市套餐值不值？',
 '午市套餐 38 元，八贯寿司加味增汤和茶碗蒸。醋饭温度合适，三文鱼和甜虾新鲜度在线，玉子烧偏甜。\n\n在学校周边算很能打的日料了，适合偶尔犒劳自己。',
 5, JSON_ARRAY('/images/posts/sushi-platter.jpg'), 0, 1, DATE_SUB(NOW(), INTERVAL 53 HOUR)),
(30006, 10003, 20007, '茶语时光的黑糖波波，少糖刚刚好',
 '黑糖挂壁很漂亮，鲜奶底顺滑，波波煮得有嚼劲。点三分糖刚好，不会盖住茶香。\n\n外卖封口很严，没有洒。唯一的小问题是冰块化得有点快，建议尽快喝。',
 4, JSON_ARRAY('/images/posts/milk-tea.jpg'), 0, 0, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(30005, 10002, 20001, '川味小厨的红油抄手，皮薄馅足',
 '红油抄手是这次的新发现。皮薄但不破，肉馅紧实，红油香而不燥，带一点回甜。\n\n一份十只，女生吃刚好，男生建议再加一份米饭。外卖送到时汤和抄手是分开装的，没有坨。',
 4, JSON_ARRAY('/images/posts/dumplings.jpg'), 0, 0, DATE_SUB(NOW(), INTERVAL 79 HOUR)),
(30004, 10004, 20003, '轻食研究所的鸡胸肉沙拉，分量可以',
 '分量在轻食里算大的，但今天鸡胸稍微有点干，可能是我这份烤过头了。蔬菜新鲜，油醋汁不错。\n\n三星半吧，下次想试试牛肉能量碗。',
 3, JSON_ARRAY('/images/posts/salad-close.jpg'), 0, 0, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(30003, 10001, 20002, '汉堡薯条还是趁热吃，外卖会软',
 '味道本身没问题，鸡腿堡的酱给得很足。但外卖二十分钟送到，薯条已经不太脆了。\n\n建议点汉堡类不要点薯条，或者去店里吃。三星半。',
 3, JSON_ARRAY('/images/posts/burger-fries.jpg'), 0, 0, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(30002, 10005, 20006, '老矿大烧烤的烤五花，油脂香气拉满',
 '烤五花是厚切的，边缘焦脆，配生菜和蒜片很绝。烤鸡翅腌得也入味。\n\n环境就是普通路边摊，不能要求太多。冲着味道来，五星。',
 5, JSON_ARRAY('/images/posts/grill.jpg'), 0, 0, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(30001, 10006, NULL, '随手记：南门新开的面包店',
 '今天路过南门发现新开了一家面包店，买了海盐卷和肉桂卷。海盐卷咸香有嚼劲，肉桂卷偏甜。\n\n还没记住店名，暂时不关联商家，等下次去补一张门头照。',
 4, JSON_ARRAY('/images/posts/bakery.jpg'), 0, 0, DATE_SUB(NOW(), INTERVAL 7 DAY))
ON DUPLICATE KEY UPDATE
    title = VALUES(title), content = VALUES(content), rating = VALUES(rating),
    images = VALUES(images), sid = VALUES(sid), deleted = 0, featured = VALUES(featured);

INSERT INTO comment (cid, pid, uid, content, deleted, created_at) VALUES
(40015, 30012, 10002, '看饿了，辣子鸡确实是他家招牌，花椒味很正。', 0, DATE_SUB(NOW(), INTERVAL 95 MINUTE)),
(40014, 30012, 10003, '两个人吃一份够吗？我胃口比较大哈哈。', 0, DATE_SUB(NOW(), INTERVAL 80 MINUTE)),
(40013, 30012, 10001, '够的，再点一份米饭和青菜刚刚好～', 0, DATE_SUB(NOW(), INTERVAL 65 MINUTE)),
(40012, 30011, 10005, '烤茄子真的必点，蒜蓉给得好多。', 0, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(40011, 30011, 10002, '上次十一点去等了二十分钟，建议早点去。', 0, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(40010, 30010, 10004, '能量碗的南瓜很好吃，酱汁确实建议单放。', 0, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(40009, 30010, 10006, '这家我吃了半个月，体重真的没涨。', 0, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(40008, 30009, 10001, '双层芝士听起来就很罪恶，周末去试试。', 0, DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(40007, 30008, 10003, '二细党握手，他家的辣子很香。', 0, DATE_SUB(NOW(), INTERVAL 46 HOUR)),
(40006, 30007, 10004, '午市套餐确实划算，茶碗蒸很嫩。', 0, DATE_SUB(NOW(), INTERVAL 50 HOUR)),
(40005, 30006, 10005, '黑糖波波三分糖 +1，波波很Q。', 0, DATE_SUB(NOW(), INTERVAL 68 HOUR)),
(40004, 30005, 10001, '红油抄手确实香，红油给得很足。', 0, DATE_SUB(NOW(), INTERVAL 75 HOUR)),
(40003, 30004, 10003, '鸡胸肉品控确实有点不稳定，可以试试牛肉碗。', 0, DATE_SUB(NOW(), INTERVAL 92 HOUR)),
(40002, 30003, 10002, '外卖薯条真的没办法，还是堂食吧。', 0, DATE_SUB(NOW(), INTERVAL 101 HOUR)),
(40001, 30002, 10006, '烤五花配蒜片，懂的都懂。', 0, DATE_SUB(NOW(), INTERVAL 128 HOUR))
ON DUPLICATE KEY UPDATE
    content = VALUES(content), deleted = 0;

-- 调整自增起点（显式插入后自动递增通常已经正确，这里兜底）
ALTER TABLE app_user AUTO_INCREMENT = 10100;
ALTER TABLE merchant AUTO_INCREMENT = 20020;
ALTER TABLE post AUTO_INCREMENT = 30100;
ALTER TABLE comment AUTO_INCREMENT = 40100;
