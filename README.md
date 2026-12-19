# «Бюро находок» (Вариант 15)


## Сущности

| Сущность | Эндпоинт | Поля |
|---|---|---|
| Пользователь | `/api/users` | name, email, phone |
| Заявление о пропаже | `/api/loss-reports` | userId, description, category, status |
| Найденный предмет | `/api/found-items` | description, category, location, status, text |
| Претензия на предмет | `/api/item-claims` | lossReportId, foundItemId, evidence, status |
| Акт передачи | `/api/handover-records` | claimId, date, confirmed |

## CRUD-операции (для всех сущностей)

| Метод | Шаблон | Ответ |
|---|---|---|
| GET | `/api/{resources}` | 200 + JSON-массив ресурсов |
| GET | `/api/{resources}/{id}` | 200 + JSON ресурса; 404, если не найден |
| POST | `/api/{resources}` | 201 + JSON созданного ресурса с id (заголовок Location) |
| PATCH | `/api/{resources}/{id}` | 200 + JSON обновлённого ресурса; 404, если не найден |
| DELETE | `/api/{resources}/{id}` | 204; 400, если есть связанные объекты |

## Бизнес-операции (`/api/business`)

| № | Операция | Правила выполнения | Затрагиваемые сущности |
|---|---|---|---|
| 1 | Подача претензии: `POST /api/business/claims?foundItemId=&lossReportId=` | вещь в хранилище (FOUND), отчёт открыт (OPEN), категории совпадают | FoundItem, ItemClaim, LossReport |
| 2 | Одобрение и выдача: `POST /api/business/claims/{id}/approve-and-handover?receiverName=` | заявка в статусе SUBMITTED, вещь FOUND; заявка → APPROVED, вещь → HANDED_OVER, создаётся акт передачи | ItemClaim, FoundItem, HandoverRecord |
| 3 | Отклонение претензии: `POST /api/business/claims/{id}/reject` | только заявка в статусе SUBMITTED | ItemClaim |
| 4 | Сопоставление вещей и отчётов: `GET /api/business/matches` | пары «вещь — отчёты» по совпадению категорий; учитываются только вещи FOUND и отчёты OPEN | FoundItem, LossReport |
| 5 | Закрытие отчёта после выдачи: `POST /api/business/claims/{id}/close-report` | заявка APPROVED, акт передачи существует, отчёт ещё не закрыт | ItemClaim, HandoverRecord, LossReport |

Операции 1, 2 и 5 затрагивают 2–3 сущности одновременно; результат каждой
операции зависит от текущего состояния связанных объектов. Недопустимые
переходы отклоняются с кодом 409. Целостность операций 2 и 5 обеспечивается
транзакциями Spring (`@Transactional`): при ошибке в середине операции все
изменения откатываются целиком, данные остаются согласованными.

