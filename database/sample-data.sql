-- =====================================================================
-- Sample data for Smart Queue. Run AFTER schema.sql:
--   mysql -u root -p smart_queue_bank < sample-data.sql
-- Demo logins (passwords are stored as BCrypt hashes):
--   admin@smartqueue.com    / Admin@123
--   staff1@smartqueue.com   / Staff@123   (Counter 1)
--   staff2@smartqueue.com   / Staff@123   (Counter 2)
--   staff3@smartqueue.com   / Staff@123   (Counter 3 - New Account Opening only)
--   customer@smartqueue.com / Customer@123
-- =====================================================================
USE smart_queue_bank;

INSERT INTO bank_branches (id, name, code, address, city, active) VALUES
 (1, 'Main Branch', 'BR001', 'MG Road', 'Hyderabad', b'1'),
 (2, 'Gachibowli Branch', 'BR002', 'Financial District', 'Hyderabad', b'1');

INSERT INTO bank_services (id, name, code, description, avg_service_minutes, active) VALUES
 (1, 'Cash Deposit',            'CD', 'Deposit cash into an account', 4, b'1'),
 (2, 'Cash Withdrawal',         'CW', 'Withdraw cash from an account', 4, b'1'),
 (3, 'Cheque Deposit',          'CH', 'Deposit a cheque for clearing', 5, b'1'),
 (4, 'Passbook Update',         'PB', 'Print transactions in the passbook', 3, b'1'),
 (5, 'Account Enquiry',         'AE', 'Questions about account details and balance', 6, b'1'),
 (6, 'New Account Opening',     'NA', 'Open a new savings or current account', 20, b'1'),
 (7, 'General Banking Services','GB', 'Any other banking assistance', 8, b'1');

INSERT INTO counters (id, branch_id, name, service_id, active) VALUES
 (1, 1, 'Counter 1', NULL, b'1'),
 (2, 1, 'Counter 2', NULL, b'1'),
 (3, 1, 'Counter 3', 6,    b'1'),
 (4, 1, 'Counter 4', NULL, b'1'),
 (5, 2, 'Counter 1', NULL, b'1');

INSERT INTO users (id, full_name, email, password_hash, phone, role, active) VALUES
 (1, 'Branch Manager', 'admin@smartqueue.com',    '$2a$10$lZI7CiSfrGlpVMCxrWU6/uCHQoGYHTRbnzPECbliMv61SkFaDxwDS', '9000000001', 'ADMIN',    b'1'),
 (2, 'Ravi Kumar',     'staff1@smartqueue.com',   '$2a$10$vQ4qcx6txX2ZWcriAP4qauHs3EKGr.rP.cbzIn47TwRgsMu5B2sL.', '9000000002', 'STAFF',    b'1'),
 (3, 'Anita Sharma',   'staff2@smartqueue.com',   '$2a$10$vQ4qcx6txX2ZWcriAP4qauHs3EKGr.rP.cbzIn47TwRgsMu5B2sL.', '9000000003', 'STAFF',    b'1'),
 (4, 'Suresh Reddy',   'staff3@smartqueue.com',   '$2a$10$vQ4qcx6txX2ZWcriAP4qauHs3EKGr.rP.cbzIn47TwRgsMu5B2sL.', '9000000004', 'STAFF',    b'1'),
 (5, 'Demo Customer',  'customer@smartqueue.com', '$2a$10$5vV2eqgIPZzCYRkN10akJOZ3Zu322/ghItpGC1Yj9YuNI7R2lvcLe', '9000000005', 'CUSTOMER', b'1'),
 (6, 'Priya Singh',    'priya@smartqueue.com',    '$2a$10$5vV2eqgIPZzCYRkN10akJOZ3Zu322/ghItpGC1Yj9YuNI7R2lvcLe', '9000000006', 'CUSTOMER', b'1');

INSERT INTO customers (id, user_id) VALUES (1, 5), (2, 6);

INSERT INTO staff (id, user_id, employee_code, branch_id, counter_id) VALUES
 (1, 2, 'EMP001', 1, 1),
 (2, 3, 'EMP002', 1, 2),
 (3, 4, 'EMP003', 1, 3);

-- A few finished tokens from yesterday so the analytics charts have data.
INSERT INTO token_sequences (branch_id, service_id, business_date, last_value) VALUES
 (1, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 2),
 (1, 4, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1);

INSERT INTO tokens (token_number, seq, business_date, branch_id, service_id, customer_id, counter_id, status,
                    approach_notified, created_at, called_at, started_at, completed_at, version) VALUES
 ('CD-001', 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, 1, 1, 1, 'COMPLETED', b'1',
  TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '10:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '10:06:00'),
  TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '10:06:30'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '10:10:00'), 0),
 ('CD-002', 2, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, 1, 2, 2, 'COMPLETED', b'1',
  TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '10:05:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '10:12:00'),
  TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '10:12:30'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '10:17:00'), 0),
 ('PB-001', 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, 4, 1, NULL, 'CANCELLED', b'1',
  TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '11:00:00'), NULL, NULL, NULL, 0);
