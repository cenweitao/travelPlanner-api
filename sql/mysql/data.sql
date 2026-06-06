INSERT INTO places (id, name, city, image_url, category, summary, detail, open_hours, recommended_duration, address, rating, latitude, longitude)
VALUES
('0A9A8A50-04F2-4F87-A2F1-111111111111', '豫园', '上海', 'https://picsum.photos/seed/yuyuan-shanghai/600/400', 'landmark', '老城厢经典园林，适合慢逛和拍照。', '豫园是上海非常有代表性的古典园林，适合与周边城隍庙路线一起安排。', '9:00 - 16:30', '1.5 - 2 小时', '上海市黄浦区福佑路 168 号', 4.7, 31.227300, 121.492600),
('0A9A8A50-04F2-4F87-A2F1-222222222222', '世纪公园', '上海', 'https://picsum.photos/seed/century-park-shanghai/600/400', 'nature', '大草坪和湖景都很舒适，适合慢节奏行程。', '世纪公园适合晨跑、散步和亲子活动，是城市里的高质量绿地。', '5:00 - 21:00', '2 - 3 小时', '上海市浦东新区锦绣路 1001 号', 4.6, 31.222200, 121.544600),
('0A9A8A50-04F2-4F87-A2F1-333333333333', '上海中心观光厅', '上海', 'https://picsum.photos/seed/shanghai-tower-view/600/400', 'landmark', '俯瞰浦江两岸的高空观景点。', '建议在日落前后前往，能同时看到白天和夜景两个状态。', '9:00 - 22:00', '1 - 1.5 小时', '上海市浦东新区银城中路 501 号', 4.8, 31.233500, 121.505300);

INSERT INTO place_gallery_images (place_id, image_url, sort_order)
VALUES
('0A9A8A50-04F2-4F87-A2F1-111111111111', 'https://picsum.photos/seed/yuyuan-1/960/720', 1),
('0A9A8A50-04F2-4F87-A2F1-111111111111', 'https://picsum.photos/seed/yuyuan-2/960/720', 2),
('0A9A8A50-04F2-4F87-A2F1-333333333333', 'https://picsum.photos/seed/tower-1/960/720', 1);

INSERT INTO place_story_sections (id, place_id, title, body, sort_order)
VALUES
('10000000-0000-0000-0000-000000000001', '0A9A8A50-04F2-4F87-A2F1-111111111111', '景点亮点', '古典园林与老城厢氛围融合，细节丰富。', 1),
('10000000-0000-0000-0000-000000000003', '0A9A8A50-04F2-4F87-A2F1-333333333333', '最佳时段', '日落前后观景层次最丰富。', 1);

INSERT INTO place_tags (place_id, tag_text, sort_order)
VALUES
('0A9A8A50-04F2-4F87-A2F1-111111111111', '园林', 1),
('0A9A8A50-04F2-4F87-A2F1-333333333333', '夜景', 1);

INSERT INTO place_tips (place_id, tip_text, sort_order)
VALUES
('0A9A8A50-04F2-4F87-A2F1-111111111111', '节假日建议尽早出发', 1),
('0A9A8A50-04F2-4F87-A2F1-333333333333', '节假日建议提前购票', 1);

INSERT INTO place_nearby_transit (place_id, transit_text, sort_order)
VALUES
('0A9A8A50-04F2-4F87-A2F1-111111111111', '地铁 10 号线豫园站', 1),
('0A9A8A50-04F2-4F87-A2F1-333333333333', '地铁 2 号线陆家嘴站', 1);

INSERT INTO trips (id, title, destination, date_range, budget_note)
VALUES ('E40C6B91-5A7A-4E00-B456-000000000001', '上海 3 日轻旅行', '上海', '6 月 12 日 - 6 月 14 日', '舒适型预算，优先减少换乘和绕路');

INSERT INTO trip_days (id, trip_id, day_number, title, weather)
VALUES
('E40C6B91-5A7A-4E00-B456-000000000101', 'E40C6B91-5A7A-4E00-B456-000000000001', 1, '老城厢与陆家嘴初印象', '晴，18 - 25C');

INSERT INTO trip_stops (id, day_id, place_id, period, note, sort_order)
VALUES
('20000000-0000-0000-0000-000000000001', 'E40C6B91-5A7A-4E00-B456-000000000101', '0A9A8A50-04F2-4F87-A2F1-111111111111', 'morning', '先逛园林和老城步道。', 1),
('20000000-0000-0000-0000-000000000003', 'E40C6B91-5A7A-4E00-B456-000000000101', '0A9A8A50-04F2-4F87-A2F1-333333333333', 'evening', '天气好就看夜景。', 2);

INSERT INTO packing_items (id, title, category, is_packed)
VALUES
('30000000-0000-0000-0000-000000000001', '护照 / 身份证件', '证件', TRUE),
('30000000-0000-0000-0000-000000000003', '充电器和移动电源', '电子设备', TRUE);

INSERT INTO journal_entries (id, created_at, title, place_name, mood_symbol, content)
VALUES
('40000000-0000-0000-0000-000000000001', '2026-06-01 19:30:00', '第一眼上海', '豫园', '晴', '从豫园一路走到老城厢，节奏比预期更舒服。');

INSERT INTO transport_tickets (id, type, number, provider, origin, destination, departure_date, departure_time, arrival_time, duration, price, seat_info, remaining_count)
VALUES
('50000000-0000-0000-0000-000000000001', 'flight', 'MU5101', '东方航空', '上海', '北京', '2026-06-12', '08:10', '10:25', '2小时15分', 980, '经济舱', 9);

INSERT INTO theme_routes (id, name, tagline, system_image)
VALUES
('E40C6B91-5A7A-4E00-B456-000000001002', '情侣慢游', '夜景、书店与滨江，适合两人同行', 'heart.fill');

INSERT INTO theme_route_places (theme_route_id, place_id, sort_order)
VALUES
('E40C6B91-5A7A-4E00-B456-000000001002', '0A9A8A50-04F2-4F87-A2F1-333333333333', 1),
('E40C6B91-5A7A-4E00-B456-000000001002', '0A9A8A50-04F2-4F87-A2F1-111111111111', 2);

INSERT INTO favorite_places (user_key, place_id)
VALUES
('demo-user', '0A9A8A50-04F2-4F87-A2F1-111111111111'),
('demo-user', '0A9A8A50-04F2-4F87-A2F1-333333333333');
