-- OPTIONAL MANUAL LABORATORY DATA. Not run by the application or tests.
-- Review before execution. Select your ParkingLot database first.
-- Requires an EXISTING lab admin whose password is already SHA-256/Hex/UTF-8.
-- Does not create accounts, modify passwords, or supply explicit IDs.
SET @lab_admin_username = 'admin';

INSERT INTO usergroups (USERNAME, USERGROUP)
SELECT u.username, permitted.group_name
FROM users u
CROSS JOIN (
    SELECT 'READ_CARS' AS group_name
    UNION ALL SELECT 'WRITE_CARS'
    UNION ALL SELECT 'READ_USERS'
    UNION ALL SELECT 'WRITE_USERS'
) permitted
LEFT JOIN usergroups existing_group
  ON existing_group.USERNAME = u.username
 AND existing_group.USERGROUP = permitted.group_name
WHERE u.username = @lab_admin_username
  AND existing_group.USERGROUP IS NULL;
