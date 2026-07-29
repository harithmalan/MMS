-- MycoTech Supabase starter/import data.
-- Run this after the backend has created the schema with Liquibase.
-- It replaces JHipster faker/demo rows with practical farm records.

begin;

delete from app_notification;
delete from daily_summary;
delete from distribution_trip;
delete from customer;
delete from farm_task;
delete from cultivation_batch;
delete from inventory_item;
delete from mushroom_strain;
delete from demand_record;
delete from farm;

insert into farm (
  id, name, code, location, timezone, status, created_at, updated_at
) values (
  1, 'MycoTech Farm', 'MYCOTECH', 'Galle', 'Asia/Colombo', 'ACTIVE', now(), now()
);

insert into demand_record (
  id, demand_date, source, expected_quantity_kg, actual_quantity_kg, market_price, notes, farm_id
) values
  (10, current_date, 'MANUAL', 95.00, 0.00, 0.00, 'Neluwa', 1),
  (11, current_date, 'MANUAL', 77.00, 0.00, 0.00, 'Pelawatta', 1),
  (12, current_date, 'MANUAL', 60.00, 0.00, 0.00, 'Thawalama', 1),
  (13, current_date, 'MANUAL', 48.00, 0.00, 0.00, 'Baddegama', 1);

insert into mushroom_strain (
  id, name, species, supplier_name, ideal_substrate, expected_incubation_days,
  expected_fruiting_days, notes, farm_id
) values
  (20, 'Oyster', 'Pleurotus ostreatus', 'Local spawn supplier', 'Sawdust bags', 21, 7, 'Fast cycle and strong local market demand.', 1),
  (21, 'Shiitake', 'Lentinula edodes', 'Premium culture supplier', 'Hardwood logs', 35, 10, 'Premium variety for steady buyers.', 1),
  (22, 'Button', 'Agaricus bisporus', 'Local spawn supplier', 'Compost substrate', 28, 7, 'Reliable everyday production.', 1);

insert into inventory_item (
  id, name, sku, category, unit, quantity_on_hand, reorder_level,
  storage_location, expiry_date, active, farm_id, supplier_id
) values
  (30, 'Oyster Mushroom Spawn', 'INV-OYSTER-SPAWN', 'SPAWN', 'kg', 42.00, 8.00, 'Cold storage', null, true, 1, null),
  (31, 'Substrate Sawdust', 'INV-SAWDUST', 'SUBSTRATE', 'kg', 12.00, 25.00, 'Dry room', null, true, 1, null),
  (32, 'Polypropylene Bags', 'INV-BAGS', 'PACKAGING', 'pcs', 85.00, 40.00, 'Packing shelf', null, true, 1, null),
  (33, 'Calcium Carbonate', 'INV-CACO3', 'SUBSTRATE', 'kg', 3.20, 5.00, 'Dry room', null, true, 1, null);

insert into cultivation_batch (
  id, code, batch_number, stage, status, start_date, expected_harvest_date,
  completed_date, spawn_weight_kg, substrate_weight_kg, expected_yield_kg,
  actual_yield_kg, notes, created_at, updated_at, farm_id, room_id, strain_id
) values
  (40, 'BATCH-OYS-A3-202606', 'Bay A3 Oyster Batch', 'INCUBATION', 'ACTIVE',
   current_date - interval '24 days', current_date + interval '4 days', null,
   18.00, 320.00, 85.00, null, 'Maintain humidity above 82%.', now(), now(), 1, null, 20),
  (41, 'BATCH-SHI-C-202606', 'Log Row C Shiitake', 'HARVESTING', 'ACTIVE',
   current_date - interval '38 days', current_date + interval '7 days', null,
   8.00, 140.00, 45.00, null, 'Harvest every morning this week.', now(), now(), 1, null, 21);

insert into customer (
  id, name, contact_name, phone, email, address, active, farm_id
) values
  (50, 'Neluwa Market', 'Neluwa', '077 123 4567', null, '{"address":"Main market road, Neluwa","notes":"Prefers morning oyster deliveries."}', true, 1),
  (51, 'Pelawatta Hub', 'Pelawatta', '077 765 4321', null, '{"address":"Pelawatta junction","notes":"Bulk buyer for mixed varieties."}', true, 1),
  (52, 'Thawalama Fresh', 'Thawalama', '071 222 3344', null, '{"address":"Thawalama town","notes":"Needs chilled crates."}', true, 1);

insert into distribution_trip (
  id, trip_code, route_name, vehicle_number, driver_name, status,
  scheduled_at, started_at, completed_at, notes, farm_id
) values
  (60, 'ROUTE-NELUWA-AM', 'Neluwa Market', 'Mobile', 'Neluwa', 'IN_TRANSIT',
   now(), null, null, '{"description":"Direct route","distanceKm":8.2,"deliveryKg":85}', 1),
  (61, 'ROUTE-PELAWATTA-AM', 'Pelawatta Hub', 'Mobile', 'Pelawatta', 'LOADING',
   now(), null, null, '{"description":"Via Baddegama","distanceKm":14.5,"deliveryKg":50}', 1);

insert into daily_summary (
  id, summary_date, total_harvest_kg, total_sales_amount, active_batch_count,
  open_issue_count, completed_task_count, low_stock_item_count, notes, farm_id
) values
  (70, current_date - interval '1 day', 248.00, 220.00, 2, 0, 7, 6, 'Oyster output was strong; substrate stock needs reorder.', 1),
  (71, current_date - interval '2 days', 228.00, 205.00, 2, 0, 6, 8, 'Demand rose in Neluwa and Pelawatta.', 1);

insert into farm_task (
  id, title, description, priority, status, due_at, completed_at, created_at,
  farm_id, room_id, batch_id, assigned_to_id, created_by_id
) values
  (80, 'Ventilation and humidity check', 'Inspect Bay A3 and record humidity.', 'HIGH', 'TODO', now() + interval '2 hours', null, now(), 1, null, 40, null, 1),
  (81, 'Reorder substrate sawdust', 'Stock is below reorder level.', 'URGENT', 'TODO', now() + interval '1 day', null, now(), 1, null, null, null, 1);

insert into app_notification (
  id, notification_type, status, title, message, action_url, created_at, read_at,
  farm_id, recipient_id
) values
  (90, 'CULTIVATION', 'UNREAD', 'Ventilation check overdue', 'Bay A3 needs ventilation and humidity inspection.', null, now(), null, 1, 1),
  (91, 'INVENTORY', 'UNREAD', 'Substrate stock low', 'Sawdust stock is below the configured alert level.', null, now(), null, 1, 1);

select setval('sequence_generator', 1050, true);

commit;
