-- SELECT * FROM pg_indexes WHERE indexname LIKE 'idx%';
-- SELECT * FROM pg_indexes;
-- SELECT * FROM pg_am;

-- пусть нам нужно доставать историю
-- n последних записей (по времени changed_at)
-- нужна информация о полях:
--         ticket_id
--         changed_bu_user_id
--         old_agent_id
--         new_agent_id

-- EXPLAIN (ANALYZE, BUFFERS)
-- SELECT ticket_id, changed_by_user_id, old_agent_id, new_agent_id
-- FROM ticket_history
-- ORDER BY changed_at DESC
-- LIMIT 100000;

/*
"Limit  (cost=1613962.86..1625609.51 rows=100000 width=24) (actual time=5618.921..5682.926 rows=100000.00 loops=1)"
"  Buffers: shared hit=13622 read=216338, temp read=82767 written=163083"
"  ->  Gather Merge  (cost=1613962.86..3943302.00 rows=20000082 width=24) (actual time=5618.919..5676.760 rows=100000.00 loops=1)"
"        Workers Planned: 2"
"        Workers Launched: 2"
"        Buffers: shared hit=13622 read=216338, temp read=82767 written=163083"
"        ->  Sort  (cost=1612962.84..1633796.26 rows=8333368 width=24) (actual time=5515.894..5520.789 rows=34170.33 loops=3)"
"              Sort Key: changed_at DESC"
"              Sort Method: external merge  Disk: 220984kB"
"              Buffers: shared hit=13622 read=216338, temp read=82767 written=163083"
"              Worker 0:  Sort Method: external merge  Disk: 215552kB"
"              Worker 1:  Sort Method: external merge  Disk: 213984kB"
"              ->  Parallel Seq Scan on ticket_history  (cost=0.00..313219.67 rows=8333368 width=24) (actual time=0.024..1551.565 rows=6666666.67 loops=3)"
"                    Buffers: shared hit=13548 read=216338"
"Planning:"
"  Buffers: shared hit=6 dirtied=1"
"Planning Time: 1.952 ms"
"Execution Time: 5714.854 ms"
*/

CREATE INDEX idx_ticket_history_changed_at_desc
ON ticket_history (changed_at DESC) 
INCLUDE (ticket_id, changed_by_user_id, old_agent_id, new_agent_id);

-- 19 secs 763 msec.

/*
"Limit  (cost=0.56..3492.51 rows=100000 width=24) (actual time=0.420..61.527 rows=100000.00 loops=1)"
"  Buffers: shared hit=86109 read=497"
"  ->  Index Only Scan using idx_ticket_history_changed_at_desc on ticket_history  (cost=0.56..698393.78 rows=20000082 width=24) (actual time=0.418..52.551 rows=100000.00 loops=1)"
"        Heap Fetches: 255"
"        Index Searches: 1"
"        Buffers: shared hit=86109 read=497"
"Planning:"
"  Buffers: shared hit=49 read=1 dirtied=1"
"Planning Time: 2.014 ms"
"Execution Time: 67.480 ms"
*/

-- ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

-- пусть нужно раскидать накопившиеся тикеты по агентам
-- надо выбрать тикеты со статусом 'open' и assigned_agent_id IS NULL

-- EXPLAIN (ANALYZE, BUFFERS)
-- SELECT ticket_id
-- FROM tickets
-- WHERE assigned_agent_id IS NULL
--   AND status_id = (SELECT status_id FROM ticket_statuses WHERE status_name='open')
-- ORDER BY created_at ASC;

/*
"Gather Merge  (cost=7238.31..7719.55 rows=4132 width=12) (actual time=104.427..113.729 rows=8070.00 loops=1)"
"  Workers Planned: 2"
"  Workers Launched: 2"
"  Buffers: shared hit=5178"
"  InitPlan 1"
"    ->  Seq Scan on ticket_statuses  (cost=0.00..1.06 rows=1 width=4) (actual time=0.032..0.034 rows=1.00 loops=1)"
"          Filter: ((status_name)::text = 'open'::text)"
"          Rows Removed by Filter: 4"
"          Buffers: shared hit=1"
"  ->  Sort  (cost=6237.22..6241.53 rows=1722 width=12) (actual time=17.900..18.363 rows=2690.00 loops=3)"
"        Sort Key: tickets.created_at"
"        Sort Method: quicksort  Memory: 445kB"
"        Buffers: shared hit=5177"
"        Worker 0:  Sort Method: quicksort  Memory: 25kB"
"        Worker 1:  Sort Method: quicksort  Memory: 25kB"
"        ->  Parallel Seq Scan on tickets  (cost=0.00..6144.67 rows=1722 width=12) (actual time=0.009..16.537 rows=2690.00 loops=3)"
"              Filter: ((assigned_agent_id IS NULL) AND (status_id = (InitPlan 1).col1))"
"              Rows Removed by Filter: 63979"
"              Buffers: shared hit=5103"
"Planning Time: 0.230 ms"
"Execution Time: 114.722 ms"
*/

CREATE INDEX idx_tickets_unassigned_created
ON tickets (created_at ASC)
WHERE assigned_agent_id IS NULL;


-- DROP INDEX idx_tickets_unassigned_created;


/*

"Sort  (cost=5922.78..5932.72 rows=3975 width=12) (actual time=16.914..17.566 rows=8070.00 loops=1)"
"  Sort Key: tickets.created_at"
"  Sort Method: quicksort  Memory: 445kB"
"  Buffers: shared hit=5030 read=57"
"  InitPlan 1"
"    ->  Seq Scan on ticket_statuses  (cost=0.00..1.06 rows=1 width=4) (actual time=0.015..0.017 rows=1.00 loops=1)"
"          Filter: ((status_name)::text = 'open'::text)"
"          Rows Removed by Filter: 4"
"          Buffers: shared hit=1"
"  ->  Bitmap Heap Scan on tickets  (cost=332.65..5684.08 rows=3975 width=12) (actual time=2.877..14.786 rows=8070.00 loops=1)"
"        Recheck Cond: (assigned_agent_id IS NULL)"
"        Filter: (status_id = (InitPlan 1).col1)"
"        Rows Removed by Filter: 12133"
"        Heap Blocks: exact=5029"
"        Buffers: shared hit=5030 read=57"
"        ->  Bitmap Index Scan on idx_tickets_unassigned_created  (cost=0.00..331.66 rows=19874 width=0) (actual time=2.136..2.136 rows=20203.00 loops=1)"
"              Index Searches: 1"
"              Buffers: shared read=57"
"Planning:"
"  Buffers: shared hit=52 read=1"
"Planning Time: 1.845 ms"
"Execution Time: 18.493 ms"

*/

-- ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

-- пусть нужно отобразить пользователю историю тикета
-- вывести все операции, связанные с конкретным тикетом
-- сортировка по времени

-- EXPLAIN(ANALYZE, BUFFERS)
-- SELECT
--   history_id, changed_at, changed_by_user_id,
--   old_status_id, new_status_id,
--   old_agent_id, new_agent_id, comment
-- FROM ticket_history
-- WHERE ticket_id = 123456
-- ORDER BY changed_at DESC
-- LIMIT 200;


/*

"Limit  (cost=335060.76..335084.05 rows=200 width=57) (actual time=1260.632..1269.138 rows=100.00 loops=1)"
"  Buffers: shared hit=7967 read=221993"
"  ->  Gather Merge  (cost=335060.76..335116.67 rows=480 width=57) (actual time=1260.630..1269.124 rows=100.00 loops=1)"
"        Workers Planned: 2"
"        Workers Launched: 2"
"        Buffers: shared hit=7967 read=221993"
"        ->  Sort  (cost=334060.74..334061.24 rows=200 width=57) (actual time=1180.126..1180.128 rows=33.33 loops=3)"
"              Sort Key: changed_at DESC"
"              Sort Method: quicksort  Memory: 25kB"
"              Buffers: shared hit=7967 read=221993"
"              Worker 0:  Sort Method: quicksort  Memory: 25kB"
"              Worker 1:  Sort Method: quicksort  Memory: 38kB"
"              ->  Parallel Seq Scan on ticket_history th  (cost=0.00..334053.09 rows=200 width=57) (actual time=914.585..1179.963 rows=33.33 loops=3)"
"                    Filter: (ticket_id = 123456)"
"                    Rows Removed by Filter: 6666633"
"                    Buffers: shared hit=7893 read=221993"
"Planning:"
"  Buffers: shared hit=27"
"Planning Time: 0.376 ms"
"Execution Time: 1269.204 ms"

*/


CREATE INDEX idx_ticket_history_ticket_changed_at_desc
ON ticket_history (ticket_id, changed_at DESC);


/*

"Limit  (cost=0.56..359.45 rows=200 width=56) (actual time=0.166..0.254 rows=100.00 loops=1)"
"  Buffers: shared read=7"
"  ->  Index Scan using idx_ticket_history_ticket_changed_at_desc on ticket_history th  (cost=0.56..870.86 rows=485 width=56) (actual time=0.161..0.239 rows=100.00 loops=1)"
"        Index Cond: (ticket_id = 123456)"
"        Index Searches: 1"
"        Buffers: shared read=7"
"Planning:"
"  Buffers: shared hit=51 read=1"
"Planning Time: 2.344 ms"
"Execution Time: 0.288 ms"

*/


-- ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

-- пусть нужно реализовать поиск по темам тикетов
-- EXPLAIN (ANALYZE, BUFFERS)
-- SELECT ticket_id, subject
-- FROM tickets
-- WHERE subject ILIKE '%refund status update%'
-- ORDER BY created_at DESC
-- LIMIT 200;


/*

"Limit  (cost=7399.37..7422.66 rows=200 width=53) (actual time=207.207..219.270 rows=200.00 loops=1)"
"  Buffers: shared hit=5177"
"  ->  Gather Merge  (cost=7399.37..9046.32 rows=14141 width=53) (actual time=207.205..219.246 rows=200.00 loops=1)"
"        Workers Planned: 2"
"        Workers Launched: 2"
"        Buffers: shared hit=5177"
"        ->  Sort  (cost=6399.35..6414.08 rows=5892 width=53) (actual time=129.852..129.915 rows=166.67 loops=3)"
"              Sort Key: created_at DESC"
"              Sort Method: top-N heapsort  Memory: 69kB"
"              Buffers: shared hit=5177"
"              Worker 0:  Sort Method: top-N heapsort  Memory: 70kB"
"              Worker 1:  Sort Method: top-N heapsort  Memory: 70kB"
"              ->  Parallel Seq Scan on tickets  (cost=0.00..6144.70 rows=5892 width=53) (actual time=0.053..127.471 rows=4662.67 loops=3)"
"                    Filter: ((subject)::text ~~* '%refund status update%'::text)"
"                    Rows Removed by Filter: 62006"
"                    Buffers: shared hit=5103"
"Planning Time: 0.480 ms"
"Execution Time: 219.394 ms"

*/

CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_tickets_subject_trgm
ON tickets USING GIN (subject gin_trgm_ops);


/*

"Limit  (cost=6195.76..6196.26 rows=200 width=53) (actual time=56.510..56.592 rows=200.00 loops=1)"
"  Buffers: shared hit=4988 read=14"
"  ->  Sort  (cost=6195.76..6231.12 rows=14142 width=53) (actual time=56.507..56.570 rows=200.00 loops=1)"
"        Sort Key: created_at DESC"
"        Sort Method: top-N heapsort  Memory: 69kB"
"        Buffers: shared hit=4988 read=14"
"        ->  Bitmap Heap Scan on tickets  (cost=304.78..5584.55 rows=14142 width=53) (actual time=16.245..52.963 rows=13988.00 loops=1)"
"              Recheck Cond: ((subject)::text ~~* '%refund status update%'::text)"
"              Heap Blocks: exact=4806"
"              Buffers: shared hit=4988 read=14"
"              ->  Bitmap Index Scan on idx_tickets_subject_trgm  (cost=0.00..301.24 rows=14142 width=0) (actual time=15.303..15.303 rows=13988.00 loops=1)"
"                    Index Cond: ((subject)::text ~~* '%refund status update%'::text)"
"                    Index Searches: 1"
"                    Buffers: shared hit=196"
"Planning:"
"  Buffers: shared hit=44"
"Planning Time: 2.234 ms"
"Execution Time: 57.227 ms"

*/

-- ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~


-- пусть нужно для списка тикетов показать последний комментарий
-- EXPLAIN(ANALYZE, BUFFERS)
-- SELECT t.ticket_id, t.subject, lc.created_at AS last_comment_at
-- FROM tickets t
-- LEFT JOIN (
-- 	SELECT DISTINCT ON (ticket_id)
-- 		ticket_id, created_at
-- 	FROM comments
-- 	ORDER BY ticket_id, created_at DESC
-- ) lc ON lc.ticket_id = t.ticket_id
-- ORDER BY t.created_at DESC
-- LIMIT 5000;

/*

"Limit  (cost=162417.10..162999.43 rows=5000 width=61) (actual time=1155.607..1182.752 rows=5000.00 loops=1)"
"  Buffers: shared hit=28449 read=12139, temp read=9542 written=9588"
"  ->  Gather Merge  (cost=162417.10..185711.09 rows=200006 width=61) (actual time=1155.606..1182.355 rows=5000.00 loops=1)"
"        Workers Planned: 2"
"        Workers Launched: 2"
"        Buffers: shared hit=28449 read=12139, temp read=9542 written=9588"
"        ->  Sort  (cost=161417.07..161625.41 rows=83336 width=61) (actual time=1082.220..1082.809 rows=2051.00 loops=3)"
"              Sort Key: t.created_at DESC"
"              Sort Method: top-N heapsort  Memory: 1493kB"
"              Buffers: shared hit=28449 read=12139, temp read=9542 written=9588"
"              Worker 0:  Sort Method: top-N heapsort  Memory: 1502kB"
"              Worker 1:  Sort Method: top-N heapsort  Memory: 1506kB"
"              ->  Merge Left Join  (cost=138236.76..155880.35 rows=83336 width=61) (actual time=675.013..1050.516 rows=66668.67 loops=3)"
"                    Merge Cond: (t.ticket_id = comments.ticket_id)"
"                    Buffers: shared hit=28435 read=12139, temp read=9542 written=9588"
"                    ->  Parallel Index Scan using tickets_pkey on tickets t  (cost=0.42..9144.08 rows=83336 width=53) (actual time=0.044..31.330 rows=66668.67 loops=3)"
"                          Index Searches: 1"
"                          Buffers: shared hit=6089"
"                    ->  Unique  (cost=138236.34..143236.34 rows=197495 width=12) (actual time=674.521..957.310 rows=199402.67 loops=3)"
"                          Buffers: shared hit=22346 read=12139, temp read=9542 written=9588"
"                          ->  Sort  (cost=138236.34..140736.34 rows=1000000 width=12) (actual time=674.518..832.417 rows=997010.67 loops=3)"
"                                Sort Key: comments.ticket_id, comments.created_at DESC"
"                                Sort Method: external merge  Disk: 25456kB"
"                                Buffers: shared hit=22346 read=12139, temp read=9542 written=9588"
"                                Worker 0:  Sort Method: external merge  Disk: 25456kB"
"                                Worker 1:  Sort Method: external merge  Disk: 25456kB"
"                                ->  Seq Scan on comments  (cost=0.00..21488.00 rows=1000000 width=12) (actual time=0.678..239.243 rows=1000000.00 loops=3)"
"                                      Buffers: shared hit=22338 read=12139"
"Planning Time: 0.286 ms"
"Execution Time: 1189.738 ms"

*/

CREATE INDEX IF NOT EXISTS idx_comments_ticket_created_desc
ON comments (ticket_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_tickets_created_desc
ON tickets (created_at DESC);


/*

"Limit  (cost=52152.76..52735.09 rows=5000 width=61) (actual time=507.462..524.541 rows=5000.00 loops=1)"
"  Buffers: shared hit=17684"
"  ->  Gather Merge  (cost=52152.76..75446.75 rows=200006 width=61) (actual time=507.460..524.062 rows=5000.00 loops=1)"
"        Workers Planned: 2"
"        Workers Launched: 2"
"        Buffers: shared hit=17684"
"        ->  Sort  (cost=51152.73..51361.07 rows=83336 width=61) (actual time=436.695..437.444 rows=2093.33 loops=3)"
"              Sort Key: t.created_at DESC"
"              Sort Method: top-N heapsort  Memory: 1491kB"
"              Buffers: shared hit=17684"
"              Worker 0:  Sort Method: top-N heapsort  Memory: 1503kB"
"              Worker 1:  Sort Method: top-N heapsort  Memory: 1499kB"
"              ->  Merge Left Join  (cost=0.84..45616.01 rows=83336 width=61) (actual time=30.418..401.412 rows=66668.67 loops=3)"
"                    Merge Cond: (t.ticket_id = comments.ticket_id)"
"                    Buffers: shared hit=17670"
"                    ->  Parallel Index Scan using tickets_pkey on tickets t  (cost=0.42..9143.81 rows=83336 width=53) (actual time=0.065..34.522 rows=66668.67 loops=3)"
"                          Index Searches: 1"
"                          Buffers: shared hit=6183"
"                    ->  Unique  (cost=0.42..32908.43 rows=201766 width=12) (actual time=0.604..298.873 rows=199646.67 loops=3)"
"                          Buffers: shared hit=11487"
"                          ->  Index Only Scan using idx_comments_ticket_created_desc on comments  (cost=0.42..30408.42 rows=1000000 width=12) (actual time=0.603..178.662 rows=998230.67 loops=3)"
"                                Heap Fetches: 0"
"                                Index Searches: 3"
"                                Buffers: shared hit=11487"
"Planning Time: 0.505 ms"
"Execution Time: 525.048 ms"

*/


-- более оптимальные запрос с подзапросом
-- EXPLAIN (ANALYZE, BUFFERS)
-- SELECT t.ticket_id,
--        t.subject,
--        (
--          SELECT c.created_at
--          FROM comments c
--          WHERE c.ticket_id = t.ticket_id
--          ORDER BY c.created_at DESC
--          LIMIT 1
--        ) AS last_comment_at
-- FROM tickets t
-- ORDER BY t.created_at DESC
-- LIMIT 5000;


/* 
"Limit  (cost=0.42..6853.30 rows=5000 width=61) (actual time=0.288..46.815 rows=5000.00 loops=1)"
"  Buffers: shared hit=20016"
"  ->  Index Scan using idx_tickets_created_desc on tickets t  (cost=0.42..274123.92 rows=200006 width=61) (actual time=0.287..46.276 rows=5000.00 loops=1)"
"        Index Searches: 1"
"        Buffers: shared hit=20016"
"        SubPlan 1"
"          ->  Limit  (cost=0.42..1.24 rows=1 width=8) (actual time=0.006..0.007 rows=1.00 loops=5000)"
"                Buffers: shared hit=15001"
"                ->  Index Only Scan using idx_comments_ticket_created_desc on comments c  (cost=0.42..4.51 rows=5 width=8) (actual time=0.006..0.006 rows=1.00 loops=5000)"
"                      Index Cond: (ticket_id = t.ticket_id)"
"                      Heap Fetches: 0"
"                      Index Searches: 5000"
"                      Buffers: shared hit=15001"
"Planning Time: 0.306 ms"
"Execution Time: 47.280 ms"
*/

-- индекс для поиска тикетов по клиенту и статусу
CREATE INDEX IF NOT EXISTS idx_tickets_customer_status
ON tickets (customer_id, status_id)
WHERE customer_id IS NOT NULL;

-- индекс для поиска тикетов по агенту и статусу
CREATE INDEX IF NOT EXISTS idx_tickets_agent_status
ON tickets (assigned_agent_id, status_id)
WHERE assigned_agent_id IS NOT NULL;

-- индекс для поиска тикетов по категории и статусу
CREATE INDEX IF NOT EXISTS idx_tickets_category_status
ON tickets (category_id, status_id);

-- индекс для поиска тикетов по приоритету и статусу
CREATE INDEX IF NOT EXISTS idx_tickets_priority_status
ON tickets (priority_id, status_id);

-- индекс для поиска пользователей по роли и активности
CREATE INDEX IF NOT EXISTS idx_users_role_active
ON users (role_id, is_active)
WHERE is_active = TRUE;

-- индекс для поиска внутренних комментариев
CREATE INDEX IF NOT EXISTS idx_comments_internal
ON comments (is_internal, ticket_id)
WHERE is_internal = TRUE;

-- индекс для истории тикетов по пользователю и дате (для отчетов)
CREATE INDEX IF NOT EXISTS idx_ticket_history_user_changed
ON ticket_history (changed_by_user_id, changed_at DESC);

-- индекс для истории тикетов по агенту (старый и новый)
CREATE INDEX IF NOT EXISTS idx_ticket_history_agents
ON ticket_history (old_agent_id, new_agent_id)
WHERE old_agent_id IS NOT NULL OR new_agent_id IS NOT NULL;


ANALYZE tickets;
ANALYZE ticket_history;
ANALYZE comments;
ANALYZE users;

