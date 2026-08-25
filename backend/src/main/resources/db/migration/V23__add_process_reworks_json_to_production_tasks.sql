alter table production_tasks
    add column process_reworks_json longtext not null after process_reports_json;

update production_tasks
set process_reworks_json = '[]'
where process_reworks_json is null;
