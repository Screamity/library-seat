-- 重置演示数据：先执行本脚本清空数据，再执行 02-data.sql
USE library_seat;

TRUNCATE TABLE reservation_slot;
TRUNCATE TABLE reservation;
TRUNCATE TABLE credit_log;
TRUNCATE TABLE seat;
TRUNCATE TABLE area;
TRUNCATE TABLE `user`;
