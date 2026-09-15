# Conflict diagnosis — PARTITION pathology

2288 simplexes · 3 contested · 209 sequence-pairs

| class | count | meaning |
|---|--:|---|
| genuine | 3 | real dispute (keep) |

## genuine (3)

- [request.processing] +[filter.intercept_request] → session.store_attribute | set.mdc_user_id | set.mdc_userid
- [—] +[user.list] → transaction.begin_scope | delay.3_units & out::log.users_fetch_all
- [—] +[vaadin.validate_binder] → accept.bold_tag | validation.reject_input
