-- Data every environment needs. Adding a currency is one row.
insert into public.currencies (code, name, symbol, minor_digits) values
  ('INR', 'Indian rupee', '₹', 2),
  ('USD', 'US dollar', '$', 2),
  ('EUR', 'Euro', '€', 2),
  ('GBP', 'Pound sterling', '£', 2),
  ('AED', 'UAE dirham', 'AED', 2),
  ('SGD', 'Singapore dollar', 'S$', 2),
  ('AUD', 'Australian dollar', 'A$', 2),
  ('CAD', 'Canadian dollar', 'C$', 2),
  ('CHF', 'Swiss franc', 'CHF', 2),
  ('THB', 'Thai baht', '฿', 2),
  ('JPY', 'Japanese yen', '¥', 0);

insert into public.categories (name, emoji, colour) values
  ('Groceries', '🛒', '#2fae66'),
  ('Food', '🍽️', '#f2555a'),
  ('Travel', '🚕', '#3b82f6'),
  ('Bills', '🧾', '#8b5cf6'),
  ('Home', '🏠', '#d98a00'),
  ('Shopping', '🛍️', '#e0488b'),
  ('Health', '💊', '#ef4444'),
  ('Fun', '🎬', '#0ea5a4'),
  ('Unknown', '❓', '#8a8fa8'),
  ('Transfer', '🔁', '#64748b'),
  ('Card payment', '💳', '#64748b'),
  ('Income', '💰', '#0c9a6c'),
  ('Refund', '↩️', '#0c9a6c');
