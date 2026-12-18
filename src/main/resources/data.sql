INSERT INTO users (id, name, email, phone) VALUES
                                               (1, 'Иван Иванов', 'ivan@example.com', '+7-900-111-22-33'),
                                               (2, 'Пётр Петров', 'petr@example.com', '+7-900-444-55-66');

INSERT INTO found_items (id, description, category, location, status, text) VALUES
                                                                                (1, 'Чёрный рюкзак с ноутбуком', 'Сумки',  'Зал ожидания, камера хранения', 'FOUND', 'Найден у входа №2'),
                                                                                (2, 'Связка ключей с брелоком',  'Прочее', 'Стойка информации',             'FOUND', 'Найдены на полу зала'),
                                                                                (3, 'Зонт синего цвета',         'Прочее', 'Гардероб',                      'FOUND', NULL);

INSERT INTO loss_reports (id, user_id, description, category, status) VALUES
                                                                          (1, 1, 'Потерял чёрный рюкзак с документами', 'Сумки',  'OPEN'),
                                                                          (2, 2, 'Потерял ключи от квартиры',           'Прочее', 'OPEN');

INSERT INTO item_claims (id, loss_report_id, found_item_id, evidence, status) VALUES
    (1, 1, 1, 'Могу описать содержимое рюкзака', 'SUBMITTED');

-- выравниваем счётчики id, чтобы API мог создавать новые записи
SELECT setval('users_id_seq',           (SELECT MAX(id) FROM users));
SELECT setval('found_items_id_seq',     (SELECT MAX(id) FROM found_items));
SELECT setval('loss_reports_id_seq',    (SELECT MAX(id) FROM loss_reports));
SELECT setval('item_claims_id_seq',     (SELECT MAX(id) FROM item_claims));
SELECT setval('handover_records_id_seq', (SELECT COALESCE(MAX(id), 1) FROM handover_records));
