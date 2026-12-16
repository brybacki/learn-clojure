# Learning plan: Clojure through a small Metabase-style app

Status: draft, 2026-12-15. Week 1 is built: five lesson pages in `docs/lessons/w01/` and three check tests
in `test/todo/`.

## Goal

After 12 weeks I can read and change Metabase backend code without help. To get there, I build a small
todo app with the same libraries and patterns that Metabase uses. Each lesson teaches one thing, shows
where Metabase does the same thing, and ends with tasks that I type by hand.

The plan covers five tracks:

1. **Clojure**, the language.
2. **Metabase**, how its backend is built.
3. **Libraries** that Metabase uses: Ring, Jetty, Compojure, Malli, next.jdbc, HoneySQL, Liquibase,
   Toucan 2, Methodical, Quartzite, Integrant.
4. **The REPL**: how to run, change and test everything from the REPL.
5. **Tooling**: deps.edn aliases, clj-kondo, mage (Babashka tasks), the test runner, the build.

## How a lesson works

Each lesson is one HTML page. Every page has the same sections, in this order:

1. **Goal.** One sentence: what I can do after this lesson.
2. **Explanation.** Short text with one or two diagrams. When it helps, a Java comparison.
3. **In Metabase.** Links to the Metabase code that uses the same pattern. The links point at a fixed
   commit, so they keep working when the code moves.
4. **Tasks.** Five to eight small tasks that I do by hand (see the task types below). Each task shows
   the result I should see.
5. **Check.** A test in the repo that fails before the lesson and passes after it.
6. **Recall.** Three questions about this lesson. The next lesson starts with them.

### Task types

These task types train the hands and the memory, not only the eyes:

- **Type it.** Type the code in the REPL or the editor. Do not paste it.
- **Break it.** Make one deliberate mistake, read the error and the stack trace, then fix it.
- **Find it.** Find the same pattern in Metabase with grep or clojure-lsp, and open it in the REPL.
- **Run it in Metabase.** Start the Metabase dev REPL and call the function from the lesson.
- **From memory.** Write again, without notes, something from an earlier lesson.
- **Explain it.** Write three lines in `~/kb` that explain the idea in my own words.

### Rules for the AI tutor

- The tutor writes the lesson page, the diagrams and the failing test.
- I write the solution code. The tutor reviews it and does not write it.
- The finished code for each lesson is on a `solutions` branch, with one tag per lesson. I look at it
  only after I finish the tasks.

## Lesson size

Decided on 2026-12-15: option C, mixed. Three options were compared:

| Option | Shape of a week | Good for |
|---|---|---|
| A. Five micro lessons | 5 lessons of 20 minutes, one per work day | daily habit, short sessions |
| B. Three lessons | 3 lessons of 45 minutes: Learn, Build, Explore | fewer, deeper sessions |
| C. Mixed (chosen) | weeks 1 to 3 use option A, weeks 4 to 12 use option B | small first steps, then larger ones |

With option C, a week in the second phase has these three lessons:

- **Learn**: the Clojure topic and the library, in the REPL only.
- **Build**: add the feature to the todo app, make the check test pass.
- **Explore**: the same pattern in Metabase, plus the tooling topic of the week.

## Weeks 1 to 3: the micro lessons

Each micro lesson takes about 20 minutes and has one goal. The track column says which of the five
tracks the lesson trains. Lessons 1 to 4 of a week work on the todo app. Lesson 5 always goes into
Metabase.

### Week 1: from the REPL to a running server

| Lesson | Goal | Track | Tasks, in short |
|---|---|---|---|
| w01-l1 | Start a REPL and evaluate code from the editor | REPL | start `clojure -M:nrepl`, connect Calva, evaluate forms in a `comment` block, `require` a namespace with `:reload` |
| w01-l2 | Model a todo as a map | Clojure | build a todo map, read keys with `get` and with a keyword as a function, change it with `assoc` and `update`, see that the old map stays the same |
| w01-l3 | Write a Ring handler as a plain function | Libraries | a handler takes a request map and returns a response map; call it in the REPL with a request map that you type, no server |
| w01-l4 | Serve the handler with Jetty | Libraries, REPL | start Jetty with `run-jetty` and `:join? false`, call it with curl, pass the var `#'handler` so a change shows without a restart, stop the server |
| w01-l5 | Find how Metabase starts Jetty | Metabase | start the Metabase dev REPL, open `metabase.server.instance`, find the call that starts Jetty, find where `metabase.core.bootstrap` begins |

### Week 2: lists of todos and the first endpoints

| Lesson | Goal | Track | Tasks, in short |
|---|---|---|---|
| w02-l1 | Work with a list of todos | Clojure | a vector of todo maps; `map`, `filter`, `remove`, `reduce`; count the open todos; see that `map` returns a lazy sequence |
| w02-l2 | Read and write threading macros | Clojure | rewrite w02-l1 with `->` and `->>`; use `macroexpand` to see the nested form |
| w02-l3 | Route requests with Compojure and return JSON | Libraries | `GET /api/todo` and `GET /api/todo/:id`; encode the body with Cheshire; call both with curl; write one todo as JSON and as EDN (`pr-str`), read both back, and see which one keeps the keywords |
| w02-l4 | Test a handler with `clojure.test` | REPL, tooling | `deftest`, `is`, `testing`; build requests with `ring-mock`; run one test and one namespace from the REPL |
| w02-l5 | Read a Metabase endpoint and its test | Metabase, tooling | find one `defendpoint` for `GET`, call it with curl on the dev server, run its test with `./bin/test-agent` |

### Week 3: input data and its shape

| Lesson | Goal | Track | Tasks, in short |
|---|---|---|---|
| w03-l1 | Take maps apart with destructuring | Clojure | destructure a todo in `let` and in function arguments, use `:keys`, `:or` and `:as`; destructure a Ring request |
| w03-l2 | Handle a missing value | Clojure | `if`, `when`, `cond`, `some->`; `if` treats `nil` as false; return 404 when no todo has the id |
| w03-l3 | Describe a todo with a Malli schema | Libraries | write the `Todo` schema, check maps with `m/validate`, read `m/explain`, make the error readable with `me/humanize` |
| w03-l4 | Check the body of `POST /api/todo` | Libraries | parse the JSON body, validate it with the schema, return 400 with the humanized error, add a test for a bad body |
| w03-l5 | Run clj-kondo, read Malli in Metabase | Tooling, Metabase | run clj-kondo on this repo and fix one warning; in Metabase, read `mu/defn` and one schema in `metabase.lib.schema`; run `./bin/mage kondo` on one file |

From week 4 the lessons get larger: Learn, Build and Explore, as in the 12-week table below.

## The 12 weeks

| Week | Clojure | Library and todo feature | In Metabase | REPL and tooling |
|---|---|---|---|---|
| 1 | data literals, maps, keywords, functions, namespaces | Ring and Jetty: `GET /api/health` | `metabase.core.bootstrap`, `metabase.server.instance` | nREPL, Calva, `comment` blocks, `require :reload` |
| 2 | sequences, `map`, `filter`, `reduce`, threading macros | Compojure routes, JSON with Cheshire: `GET /api/todo` | `metabase.api.macros` (`defendpoint`), `metabase.util.json` | `clojure.test`, run one test from the REPL |
| 3 | destructuring, `let`, `if`, `when`, `cond`, `nil` | Malli: check the body of `POST /api/todo` | `metabase.util.malli.defn` (`mu/defn`), `metabase.lib.schema` | clj-kondo in the editor, `.clj-kondo/config.edn` |
| 4 | higher-order functions, closures, atoms | Ring middleware: request log, a request counter in an atom, errors as 400 or 404 | `metabase.server.middleware.*` | `tools.logging`, log4j2, `metabase.util.log` |
| 5 | EDN: the data notation, tagged literals, `clojure.edn`; code as data | HoneySQL 2 and next.jdbc on H2: a query is an EDN map, store the todos | `lock-databases!` in `metabase.warehouses.db`, `mi/transform-edn`, `sql.qp/->honeysql` | inspect the H2 database from the REPL, `tap>` |
| 6 | EDN files as resources (`io/resource`, readers for tags), Java interop | Liquibase: create the `todo` table with a changeset | `resources/migrations`, the `app-db-migrations` skill | Babashka and mage: `./bin/mage -h`, `new-migration` |
| 7 | protocols, multimethods | Toucan 2: `:model/Todo`, hooks for defaults | `t2/select` on `:model/Card`, the `backend-model-rules` skill | query the Metabase app DB from its REPL |
| 8 | hierarchies, `:before` and `:after` methods | Methodical: export the list as CSV or JSON | the driver hierarchy, notification channels | `macroexpand`, clj-kondo hooks for macros |
| 9 | dynamic vars, `binding`, `delay` | settings from env vars with environ: `TODO_PAGE_SIZE` | `defsetting` in `metabase.settings` | `with-redefs` and `binding` in tests |
| 10 | lifecycle, components, reload | Integrant: the server and the database become components | `metabase.global-system` (see `AGENTS.md`) | reloaded workflow with `tools.namespace`, `dev/src/user.clj` |
| 11 | futures, concurrency, `java.time` | Quartzite: a job that marks overdue todos | `task/defjob` in `metabase.task.impl` | Hawk, `./bin/test-agent`, `^:parallel` tests, `mt/with-temp` |
| 12 | macros: write a small `defendpoint` | modules and the build: an uberjar | `.clj-kondo/config/modules/config.edn`, `bin/build` | `mage kondo-ratchets`, `fix-modules-config`, `project-tests` |

### Week 5 in detail: EDN and SQL as data

EDN (extensible data notation, https://github.com/edn-format/edn) is the text format of Clojure data:
maps, vectors, sets, keywords, strings, numbers, and tagged values such as `#inst` and `#uuid`. A
`.clj` file is Clojure code written in EDN syntax. `deps.edn`, `bb.edn` and the clj-kondo config are
plain EDN data. HoneySQL takes this idea to SQL: a query is a Clojure map, and `honey.sql/format` turns
the map into a SQL string and its parameters. You build the query with `assoc` and `update`, as you built
the todo map in lesson w01-l2.

The values below come from a run with HoneySQL 2.7.1437, the version that Metabase uses, on 2026-12-16.

**Learn: EDN in the REPL.**

- Write a todo with a set of tags and a date, and print it with `pr-str`:
  `{:id 1, :title "Buy milk", :done? false, :tags #{:home :shop}, :due #inst "2026-12-20T10:00:00.000-00:00"}`.
  `clojure.edn/read-string` reads that string back into a map that is `=` to the first one.
- Write the same todo as JSON with Cheshire and read it back. Cheshire returns
  `{"id" 1, "title" "Buy milk", "done?" false, "tags" ["home" "shop"], "due" "2026-12-20T10:00:00Z"}`:
  the keys are strings, the set is a vector, and the date is a string.
- `clojure.edn/read-string` reads data only. It reads `(+ 1 2)` as a list and does not run it. It throws
  `No dispatch macro for: =` on `#=(+ 1 2)`, which `clojure.core/read-string` can evaluate. So programs read
  files and request bodies with `clojure.edn`, not with `clojure.core/read-string`.
- A tag needs a reader function. `#inst` and `#uuid` work by default. `(edn/read-string "#t \"2026-12-20\"")`
  throws `No reader function for tag t` until you pass `{:readers {'t ...}}`.

**Build: the todo table with HoneySQL and next.jdbc.**

- Write the queries as maps, and print each one with `sql/format` before you run it:
  `(sql/format {:select [:id :title] :from [:todo] :where [:= :done false] :order-by [[:id :desc]]})`
  returns `["SELECT id, title FROM todo WHERE done = FALSE ORDER BY id DESC"]`.
- Run the queries on H2 with `next.jdbc/execute!`. Each row comes back as a map.
- Add a filter only when the request has a `done` parameter: `(cond-> base-query done? (assoc :where ...))`.
  HoneySQL passes numbers and strings as parameters (`?`), so a value in the request cannot change the SQL.

**Explore: EDN and HoneySQL in Metabase.**

- `lock-databases!` in `metabase.warehouses.db` (https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/warehouses/db.clj#L30-L39) passes
  `{:select [:id] :from [...] :where [:in :id %] :for [:update]}` to `t2/query`. For the ids 1, 2 and 3,
  `sql/format` returns `["SELECT id FROM metabase_database WHERE id IN (?, ?, ?) FOR UPDATE" 1 2 3]`.
- `sql.qp/->honeysql` (https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/driver/sql/query_processor.clj#L322-L326) is a multimethod. It turns
  each MBQL clause of a question into a HoneySQL form, per driver. `format-honeysql`
  (https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/driver/sql/query_processor/format.clj#L43) then turns the HoneySQL form into the SQL that
  the warehouse runs. MBQL is data too, so a question goes from data to data to a SQL string.
- `mi/transform-edn` (https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/models/interface.clj#L272-L278) stores Clojure data in an app DB column
  as an EDN string: `pr-str` on write, `edn/read-string` on read. The docstring says why: EDN keeps keywords
  and sets, and JSON does not.
- `load-supported-db-versions` in `metabase.app-db.setup` (https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/app_db/setup.clj#L146-L152) reads
  `resources/metabase/app_db/supported-db-versions.edn`, a map of the oldest app DB versions that Metabase
  supports.
- The Clojure reader loads `resources/data_readers.clj` (https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/resources/data_readers.clj) at startup, so `.clj` code can use the `#t` tag.
  `clojure.edn` does not use that file, so a custom migration passes the reader itself:
  `(edn/read {:readers {'t u.date/parse}} ...)` (https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/app_db/custom_migrations.clj#L1102).

### Metabase links for the lessons

All links use commit `c5ea8dd` of `metabase/metabase`, so they keep working:

- Startup: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/core/bootstrap.clj
- Jetty server: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/server/instance.clj
- `defendpoint`: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/api/macros.clj
- Middleware: https://github.com/metabase/metabase/tree/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/server/middleware
- `mu/defn`: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/util/malli/defn.clj
- Migrations: https://github.com/metabase/metabase/tree/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/resources/migrations
- HoneySQL query in app DB code: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/warehouses/db.clj#L30-L39
- MBQL to HoneySQL: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/driver/sql/query_processor.clj#L322-L326
- EDN in an app DB column: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/models/interface.clj#L272-L278
- `defsetting`: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/settings/models/setting.clj
- Global system: https://github.com/metabase/metabase/tree/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/global_system
- `defjob`: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/src/metabase/task/impl.clj
- Module config: https://github.com/metabase/metabase/blob/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/.clj-kondo/config/modules/config.edn
- mage tasks: https://github.com/metabase/metabase/tree/c5ea8ddad66adfe2b4615facf101fa3bb68a3e47/mage/src/mage

## Repo layout

This repo (`learn-clojure`) holds the lessons and the todo app. GitHub Pages serves the `docs/` folder,
so every lesson page is readable at `https://brybacki.github.io/learn-clojure/`.

```text
learn-clojure/
  README.md               how to start, link to the Pages site
  deps.edn                the todo app, and the :test and :nrepl aliases
  src/learn_clojure/      the existing scratch namespaces
  src/todo/               the todo app, written by me in the lessons
  test/todo/              the check tests, one namespace per lesson: w01_l2_test.clj
  docs/
    index.html            list of all lessons
    plan.md               this file
    assets/lesson.css     the shared style of the lesson pages
    lessons/w01/l1-repl.html ... l5-metabase-start.html
```

Later weeks add `bb.edn` with small Babashka tasks, like mage (`bb check w02-l3`), and `dev/user.clj` for
the reloaded workflow of week 10. The todo app stays in the root of this repo, in the `todo.*`
namespaces.

Branches and tags:

- `main` has the lesson pages and the failing check tests.
- `solutions` has my finished code. Tag `w01-l3` marks the state after week 1, lesson 3.

## Weekly routine

1. Monday: the tutor writes the pages and the check tests for the week.
2. During the week: I do the lessons. Each lesson starts with the recall questions of the one before.
3. Friday: a short review of my code, and a note in `~/kb` with what I learned.

## Existing tutorials

A search on 2026-12-15 found no free course in this exact shape. No course has one cloned repo, lessons
with typed exercises, explainer pages and the stack of a large production app. No tutorial teaches
Toucan 2 or Methodical; both have only reference docs. These resources cover parts of the plan, and
lessons can link to them:

| Resource | What it has | Use it for |
|---|---|---|
| Kit workshop (ClojureStream), https://github.com/clojurestream/kit-workshop | a repo in 7 sections, one checkpoint branch per section; Integrant, Reitit, Malli, next.jdbc | the repo shape, week 10 |
| EDN spec, https://github.com/edn-format/edn | the short definition of the format, with every built-in type and tag | week 5 |
| HoneySQL docs, https://cljdoc.org/d/com.github.seancorfield/honeysql | the clause reference and how `format` works | week 5 |
| clojure-doc.org Basic Web Development, https://clojure-doc.org/articles/tutorials/basic_web_development/ | Ring, Jetty, Compojure, next.jdbc, H2, deps.edn, Clojure 1.12 | weeks 1, 2 and 5 |
| Practicalli Clojure Web Services, https://practical.li/clojure-web-services | explainer pages for Ring, Compojure, next.jdbc, HoneySQL; a rewrite is planned | background reading |
| Sean Corfield's usermanager-example, https://github.com/seancorfield/usermanager-example | a small, maintained Ring and next.jdbc app | a second example to read |
| clojure-stack-lite, https://github.com/abogoyavlensky/clojure-stack-lite | a template with Integrant, Ring, Malli, next.jdbc, HoneySQL | a reference for the todo app |
| rich4clojure, https://github.com/PEZ/rich4clojure (already in `~/ws/rich4clojure`) | small REPL exercises | warm-up katas, weeks 1 to 4 |
| Exercism Clojure track, https://exercism.org/tracks/clojure | 88 exercises with mentors | extra language practice |
| Toucan 2 docs, https://cljdoc.org/d/io.github.camsaul/toucan2 | the guides for models and before/after methods | week 7 |
| Methodical README, https://github.com/camsaul/methodical | the reference for multimethods with `:before` and `:after` | week 8 |

## Diagrams

Week 1 uses Mermaid inside the HTML pages, loaded from a CDN at a fixed version (11.4.1), and plain
HTML boxes for call chains. This needs no build step, so GitHub Pages can serve the `docs/` folder as it is.

For the architecture of the todo app, which grows every week, two tools fit:

| Tool | What it is | Cost for this repo |
|---|---|---|
| LikeC4, https://likec4.dev | architecture as code in the C4 model: one model file, many views (system, containers, components); `npx likec4 build` makes a static site | Node.js, and a GitHub Actions workflow that builds the site and deploys it to Pages (the template repo https://github.com/likec4/template has one) |
| Excalidraw, https://excalidraw.com | hand-drawn diagrams; the `.excalidraw` file is JSON, and you export an SVG for the page | no build; you draw by hand, so the diagram does not follow the code |

Proposal: add LikeC4 in week 4, when the app has middleware, and grow one model with one new view per
week. The model file is a task too: drawing the app's parts by hand trains the same memory as typing the
code. Keep Mermaid for the small figures inside the lessons.

## Side quests

Optional lessons, outside the 12-week path:

- **Understand Anything.** A Claude Code plugin that scans a codebase and builds an interactive
  knowledge graph of its files, functions and dependencies (https://github.com/Egonex-AI/Understand-Anything;
  web sources name more than one GitHub owner, so check the real repo before installing). Try it on the
  todo app after week 6 and on one Metabase module, such as `metabase.server`. Compare its graph with your
  own LikeC4 model and with the call chain of lesson w01-l5. Reviews say that it struggles with very large
  codebases, so do not run it on the whole Metabase repo first.

## Open questions

- Editor: Calva in VS Code (as in this repo now), or IntelliJ with Cursive, which Metabase also supports?
- Should the tutor prepare each week on its own every Monday (a scheduled task), or only when I ask?
