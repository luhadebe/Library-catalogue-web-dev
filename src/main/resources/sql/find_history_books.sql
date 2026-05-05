SELECT COUNT(*) AS history_count
FROM Books b
JOIN Genres g ON b.genre_code = g.code
WHERE g.description = 'History';
