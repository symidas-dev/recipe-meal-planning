# ADR 005: Paginated Read Strategy, N+1 Elimination and Connection Budget

- **Status:** Accepted
- **Date:** 2026-12-06
- **Author:** Javier Liaño Rioz
- **Project Context:** P20 - Recipe and Meal Planning (Algebra Bernays University)

---

## 1. Context and Problem Statement

`RecipeService.listActiveCookbook` renders the paginated cookbook (`GET /recipes`). It fetches one
page of `Recipe` rows and then maps every row to its response DTO, and that mapping walks
`recipe.getIngredients()`, and per ingredient line `theoreticalIngredient`
(note: `sub_recipe_id` and `NutritionalComponent` were subsequently archived to `archive/subrecipes`).

Nothing in the page query loads those associations, so each traversal is an extra round trip.
ADR 001 (§4) claimed the problem was mitigated with "explicit Entity Graphs and Fetch Joins"; that
claim was never true for the paginated listing and is corrected there. This ADR replaces the
intention with measurement:

```
Page GET /recipes, authenticated as planner, 12 recipe cards, Hibernate SQL log:

  select count(*) from recipes r1_0 where r1_0.is_archived=false
  select r1_0.id,r1_0.cook_time_minutes,... from recipes r1_0 where r1_0.is_archived=false
         order by r1_0.id desc fetch first ? rows only
  -- repeated 12 times, once per recipe:
  select i1_0.recipe_id,i1_0.id,i1_0.canonical_grams,i1_0.display_amount,i1_0.display_unit,
         i1_0.sub_recipe_id,i1_0.theoretical_ingredient_id
    from recipe_ingredients i1_0 where i1_0.recipe_id=?
  -- and once per ingredient line, 91 times in total:
  select ti1_0.id,ti1_0.canonical_name,... from theoretical_ingredients ti1_0 where ti1_0.id=?

  total: 105 statements for one page
```

The same request also exposed an unbudgeted resource: `spring.datasource.*` carried no pool
settings (Hikari defaults, ceiling 10) while Quartz defaults to 10 worker threads that each borrow
from that same pool.

---

## 2. Considered Alternatives

### Option A: `join fetch` on the paginated query
- **Drawbacks:** A fetch join over a collection combined with `Pageable` makes Hibernate paginate in
  memory — it reads every matching row and truncates in Java. Worse than the N+1 on a real
  cookbook, and the `total` count query stops matching the page.

### Option B: `@EntityGraph` on the paged query
- **Drawbacks:** Same failure mode as Option A. An entity graph over `ingredients` is still a join
  fetch; only the declaration syntax differs.

### Option C: `@BatchSize` on `Recipe.ingredients`
- **Drawbacks:** Works, but the batch size lands on the entity and is invisible to operations; it
  also has to be repeated for every collection that gets traversed.

### Option D: `hibernate.default_batch_fetch_size` plus an explicit Hikari budget (Selected)
- **Approach:** One global batch size for lazy association loads, one explicit pool ceiling, and a
  Quartz worker count that cannot exhaust it.

---

## 3. Decision Outcome

We adopt **Option D**.

```properties
spring.jpa.properties.hibernate.default_batch_fetch_size=50

spring.datasource.hikari.maximum-pool-size=${SPRING_DATASOURCE_POOL_SIZE:10}
spring.datasource.hikari.minimum-idle=2
spring.datasource.hikari.connection-timeout=10000

spring.quartz.properties.org.quartz.threadPool.threadCount=3
```

### Measured result on the same page

```
  select count(*) from recipes r1_0 where r1_0.is_archived=false
  select r1_0.id,r1_0.cook_time_minutes,... from recipes r1_0 where r1_0.is_archived=false
         order by r1_0.id desc fetch first ? rows only
  select i1_0.recipe_id,i1_0.id,... from recipe_ingredients i1_0 where i1_0.recipe_id = any (?)
  select ti1_0.id,ti1_0.canonical_name,... from theoretical_ingredients ti1_0 where ti1_0.id = any (?)
  select ti1_0.id,ti1_0.canonical_name,... from theoretical_ingredients ti1_0 where ti1_0.id = any (?)

  total: 5 statements (105 before), 12 cards rendered in both cases
```

Each lazy load now resolves one collection for up to 50 owners per statement: the page costs
`1 (count) + 1 (page) + ceil(associations / 50)` instead of `1 + 1 + N + lines`.

### Connection budget

| Resource | Before | After | Why |
| :--- | :--- | :--- | :--- |
| Hikari pool ceiling | 10 (default, unstated) | 10 (explicit, `SPRING_DATASOURCE_POOL_SIZE`) | Managed Postgres free tiers allow ~100 connections; the number is now a decision, not an accident |
| Hikari minimum idle | 10 (default) | 2 | A dev box does not need 10 warm sockets |
| Hikari connection timeout | 30 s (default) | 10 s | Fail fast under saturation instead of piling up request threads |
| Quartz worker threads | 10 (default) | 3 | 10 workers would claim the whole pool and starve web requests |

---

## 4. Consequences and Trade-offs

- **Positive:** Constant statement count per page regardless of card count; the paginated SQL keeps
  its real `LIMIT`/`OFFSET`.
- **Positive:** The pool ceiling and Quartz worker count are visible in one file and overridable per
  environment without editing code.
- **Negative:** The first traversal of an association costs one extra statement per batch of 50, so
  a page with fewer than 50 recipes still issues at least one statement per association.
- **Negative:** Batch size 50 is a tuning constant; it was chosen to exceed the largest page size
  (100 is the API ceiling, 12 the default) in one or two hops, not measured against production
  cardinality.
- **Guarantee kept:** `GET /recipes` still renders 12 cards, the test suite stays green, and the
  regression matrix (menu board, REST API, i18n) is unaffected — this is a fetch-strategy change,
  not a behavioral one.
