INSERT INTO policies VALUES
('BOP-10284', 'Cedar & Stone Bakery', 'BOP', 'Austin, TX', 'Lone Star Brokerage', 'Active', '2026-07-01', '2027-07-01', 1, 4800.00, 0),
('CPP-20841', 'Northline Fabrication', 'CPP', 'Columbus, OH', 'Midwest Risk Partners', 'Active', '2026-03-01', '2027-03-01', 3, 18400.00, 0),
('BOP-10312', 'Juniper Design Studio', 'BOP', 'Denver, CO', 'Summit Insurance', 'Active', '2026-01-15', '2027-01-15', 1, 2150.00, 0),
('CPP-20790', 'Atlas Wholesale Supply', 'CPP', 'Phoenix, AZ', 'Desert Risk Advisors', 'Expired', '2025-10-01', '2026-10-01', 2, 9600.00, 0);

INSERT INTO coverages VALUES
('COV-101', 'BOP-10284', '01', '01', 'BAKERY', 'BPP', 'On premises', 150000.00),
('COV-102', 'BOP-10284', '01', '01', 'BAKERY', 'AR', 'On premises', 15000.00),
('COV-103', 'BOP-10284', '01', '01', 'RETAIL', 'AR', 'On premises', 10000.00),
('COV-104', 'BOP-10284', '01', '01', 'RETAIL', 'AR', 'Off premises', 5000.00),
('COV-201', 'CPP-20841', '01', '01', 'MANUFACTURING', 'BPP', 'On premises', 800000.00),
('COV-202', 'CPP-20841', '01', '01', 'MANUFACTURING', 'AR', 'On premises', 50000.00),
('COV-203', 'CPP-20841', '02', '01', 'WAREHOUSE', 'BPP', 'On premises', 300000.00),
('COV-301', 'BOP-10312', '01', '01', 'DESIGN', 'BPP', 'On premises', 75000.00),
('COV-401', 'CPP-20790', '01', '01', 'WHOLESALE', 'BPP', 'On premises', 500000.00);

INSERT INTO document_jobs VALUES
('DOC-1001', 'CPP-20841', 3, 'evt-seed-1001', 'Failed', 3,
 'Template service timeout (training example)',
 'HARBOR TRAINING SUMMARY - NOT A CONTRACT. Northline Fabrication, CPP-20841, version 3. BPP location 01: 800000 USD; location 02: 300000 USD.',
 '2026-12-10T09:15:00Z', 0);

INSERT INTO audit_records (policy_id, actor, action, detail, created_at)
VALUES ('CPP-20841', 'document-worker', 'Document failed', 'DOC-1001 needs retry', '2026-12-10T09:15:00Z');
