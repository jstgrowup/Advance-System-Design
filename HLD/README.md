# HLD Revision Guide

A single place to revise everything in the `HLD` folder: system design basics, databases, scalability, APIs, and cloud computing.

**How to read this guide**

- Every point from your notes is here, regrouped under clear headings and written in simpler words.
- Each section starts with a **Quick recap**. Read only the recaps for a fast revision, or read the full section for the details.
- > 💡 **Added explanation:** blocks are short extras that are _not_ in your notes. They are only there to help understanding.
- > ⚠️ **Check this:** blocks mark places where the notes are unfinished, unclear, or look wrong. The original wording is kept, so nothing is lost.
- > 💡 **Added explanation (diagram):** blocks hold flow diagrams (Mermaid). They show as pictures on GitHub and in VS Code's markdown preview.
- > 💡 **Added explanation (remember it):** lines are one-line memory hooks.
- The [Cheat Sheet](#cheat-sheet) near the end has the key facts of every section on one page.
- All the unclear places are also listed at the end in [Notes to Double Check](#notes-to-double-check).

---

## Table of Contents

1. [Introduction](#1-introduction)
   - [1.1 Functional Requirements](#11-functional-requirements)
   - [1.2 Non-Functional Requirements](#12-non-functional-requirements) (Availability, Maintainability, Scalability, Fault Tolerance, Reliability)
   - [1.3 Domain Name System (DNS)](#13-domain-name-system-dns)
   - [1.4 Rate Limiting](#14-rate-limiting)
   - [1.5 API Rate Limit Strategies](#15-api-rate-limit-strategies)
   - [1.6 Latency and Throughput](#16-latency-and-throughput)
   - [1.7 Performance Testing](#17-performance-testing)
   - [1.8 k6 Demo](#18-k6-demo)
2. [DBMS](#2-dbms)
   - [2.1 Databases](#21-databases)
   - [2.2 SQL Basics](#22-sql-basics)
   - [2.3 Pagination, Constraints and Keys](#23-pagination-constraints-and-keys)
   - [2.4 Joins](#24-joins)
   - [2.5 Relationships](#25-relationships)
   - [2.6 Design DB for LeetCode](#26-design-db-for-leetcode)
   - [2.7 Which Database to Choose](#27-which-database-to-choose)
   - [2.8 Transactions](#28-transactions)
   - [2.9 ACID](#29-acid)
   - [2.10 Isolation and Isolation Levels](#210-isolation-and-isolation-levels)
   - [2.11 Locking](#211-locking)
   - [2.12 Distributed Cache-Based Lock](#212-distributed-cache-based-lock)
3. [Understanding Scalability](#3-understanding-scalability)
   - [3.1 Traffic Patterns](#31-traffic-patterns)
   - [3.2 Two Scalability Patterns](#32-two-scalability-patterns)
   - [3.3 Availability SLA](#33-availability-sla)
   - [3.4 Case Study: LeetCode](#34-case-study-leetcode)
4. [REST APIs](#4-rest-apis)
   - [4.1 What is an API?](#41-what-is-an-api)
   - [4.2 Ways to Make APIs](#42-ways-to-make-apis)
   - [4.3 REST](#43-rest)
   - [4.4 RPC](#44-rpc)
   - [4.5 gRPC](#45-grpc)
   - [4.6 tRPC](#46-trpc)
   - [4.7 GraphQL](#47-graphql)
   - [4.8 REST vs gRPC vs GraphQL](#48-rest-vs-grpc-vs-graphql)
5. [Databases at Scale](#5-databases-at-scale)
   - [5.1 The Database as a Bottleneck](#51-the-database-as-a-bottleneck)
   - [5.2 Stateful vs Stateless](#52-stateful-vs-stateless)
   - [5.3 Scaling Databases](#53-scaling-databases)
   - [5.4 Partitioning](#54-partitioning)
   - [5.5 Partitioning Tables Across DB Servers](#55-partitioning-tables-across-db-servers)
   - [5.6 Sharding](#56-sharding)
   - [5.7 Scaling the Shards](#57-scaling-the-shards)
   - [5.8 Replication](#58-replication)
   - [5.9 Caching](#59-caching)
   - [5.10 Choosing a Database and Transactions (Recap with Demos)](#510-choosing-a-database-and-transactions-recap-with-demos)
6. [AWS](#6-aws)
   - [6.1 Cloud Computing](#61-cloud-computing)
7. [Cheat Sheet](#cheat-sheet)
8. [Notes to Double Check](#notes-to-double-check)
9. [Glossary](#glossary)

---

## The Big Picture

```text
HLD
├── 1. Introduction         -> what a system must do and how well (requirements, DNS, rate limits, latency)
├── 2. DBMS                 -> where the data lives (SQL, transactions, isolation, locking)
├── 3. Understanding Scalability -> how to survive heavy traffic (scaling, LeetCode case study)
├── 4. REST APIs            -> how the outside world talks to your system (REST, RPC, gRPC, GraphQL)
├── 5. Databases at Scale   -> when the DB is the bottleneck (stateful vs stateless, scaling, partitioning, sharding, replication, caching, choosing a DB)
└── 6. AWS                  -> where the servers actually run (cloud computing, cloud providers)
```

---

# 1. Introduction

> **Quick recap**
>
> - **Functional** = features. **Non-functional** = how the system behaves (availability, maintainability, scalability, fault tolerance, reliability).
> - **Availability** = uptime. **Scalability** = coping with more load: bigger machine (vertical) or more machines (horizontal).
> - **DNS** maps names to IPs, via a hierarchy plus caches.
> - **Rate limiting** caps requests per client: fixed window, leaky bucket, token bucket, quotas.
> - **Latency** = wait for one request. **Throughput** = requests done per unit time.
> - Check performance with load, spike, stress and soak tests (tool: k6).

## 1.1 Functional Requirements

- The actual features we build. A **PRD** is usually written from them.
- **Uber:** start and end points, payment, probable final price.
- **Uber wallet:** load money from a CC or DC (credit or debit card), see balance, see history, pay another user.

## 1.2 Non-Functional Requirements

- Not the crucial requirements. They describe the system's **behavior** (scalability, availability, maintainability, etc.).
- Keep a balanced approach next to the functional requirements.

### 1.2.1 Availability

- A highly available system has little downtime and is always up. It is simply **uptime**: the percentage of time clients can use a service in normal conditions.
- Example: live stream for Hotstar.

| Availability | Downtime per year | Downtime per month |
| ------------ | ----------------- | ------------------ |
| 99%          | 3.65 days         | 7.2 hr             |
| 99.9%        | 8.7 hrs           | 43.2 min           |
| 99.99%       | 52 min            | 4.3 min            |
| 99.999%      | 5.26 min          | -                  |
| 99.9999%     | 31.5 sec          | -                  |

- High availability costs extra, so skipping it is fine when not needed. Otherwise, maximize uptime.

> 💡 **Added explanation:** every extra "9" cuts the allowed downtime roughly 10 times, but it also costs more. That is why you only aim for high availability where the business really needs it.

### 1.2.2 Maintainability

- Keep the system **evolvable** without major disruption. Costs a lot of effort, long-term.
- Think about: the right code structure, monitoring, modularity, migrations that break nothing else, extendibility (extendible means maintainable), easy migration (e.g. MySQL to SQL).

### 1.2.3 Scalability

- Handle a growing workload without hurting performance (many user requests, World Cup scale, load testing).
- **Hotstar:** Dhoni bats, so traffic rises from many sources. He gets out, users click back to the homepage, and all of them hit the recommendation and history APIs. If those are not ready, blunder. Gradual growth is fine, but a sudden spike leaves no time to boot servers, so Hotstar keeps **warm instances**.

> 💡 **Added explanation (diagram):** the Hotstar traffic flow.
>
> ```mermaid
> flowchart TD
>   A["Dhoni is batting: traffic goes up"] --> B["Dhoni gets out"] --> C["Users click back to the homepage"]
>   C --> D["Many concurrent users call the recommendation and history APIs"] --> E{"Are the APIs ready for the load?"}
>   E -- No --> F["Blunder"]
>   E -- Yes --> G["Homepage keeps working"]
>   H["Sudden spike: no time to boot servers, so keep warm instances"] --> G
> ```

**Vertical vs horizontal**

|       | Vertical                  | Horizontal                                         |
| ----- | ------------------------- | -------------------------------------------------- |
| Idea  | One more powerful machine | Many instances of the same server                  |
| Limit | Has a ceiling             | -                          |
| Cost  | Big machine costs more    | -                                                  |
| Extra | -                         | Load balancer on top reroutes requests             |

**Load balancer (LB)**

- Spreads requests across servers using its algorithm. Examples: Nginx, AWS ELB.
- The ELB can be a **SPOF** (single point of failure), so add a secondary ELB.

```text
                 +--> Server 1
Clients --> LB --+--> Server 2
                 +--> Server 3
```

> 💡 **Added explanation (diagram):** horizontal scaling with a load balancer and a secondary load balancer.
>
> ```mermaid
> flowchart LR
>   C["Clients"] --> LB1["Load balancer"]
>   C -.-> LB2["Secondary load balancer (avoids the SPOF)"]
>   LB1 --> S1["Server 1"] & S2["Server 2"] & S3["Server 3"]
>   LB2 -.-> S1 & S2 & S3
> ```

**Auto scaling**

- We provision the rules, the cloud (e.g. AWS) adds machines automatically and kills them when traffic drops. Set a **min and max** machine count.
- Catch: it can take a couple of minutes.
- "When it reaches 60", spin up a new machine early to avoid cold start.
- Depends on the case: Diwali orders can grow gradually. Diljit Dosanjh ticket sales spike at once.
- Also noted: ELB.

> ⚠️ **Check this:** "When it reaches 60" does not say 60 of what (for example 60% CPU). The last bullet "ELB" is a single word in the notes.

> 💡 **Added explanation (remember it):** gradual load means auto scale, sudden spike means warm instances.

### 1.2.4 Fault Tolerance

- Another technique for high availability. Ways: Replication, Load balancer, Backup systems, Monitoring.

### 1.2.5 Reliability

- Reliable = does its job correctly and consistently, even when faults happen.

| Availability      | Reliability                 |
| ----------------- | --------------------------- |
| Is the system up? | Is it doing what it should? |

- A system can be available but not reliable. Users lose trust faster in one that gives wrong answers than in one that sometimes goes down.

## 1.3 Domain Name System (DNS)

**Why DNS**

- A phone number is unique per mobile, and a unique **IP address** identifies a computer. So a phone book can work.
- DNS is the **internet phone book**: it maps domain names to IPs. We cannot remember IPs, so it translates human-readable addresses and sends the user to that IP. (Notes also say "DNS infra has an internet handbook".)

**Name servers and resource records**

- A group of servers, the **Name Servers**, plus **resource records** (smallest unit in the DNS DB: **Type**, **Name**, **Value**) make DNS a lookup system that gets users to the right site.

| Record    | Meaning                                          |
| --------- | ------------------------------------------------ |
| **A**     | IPv4 (32-bit address)                            |
| **AAAA**  | IPv6 (128-bit address)                           |
| **CNAME** | Canonical Name: alias pointing one domain to another |
| **MX**    | SMTP mail servers that receive a domain's email  |

- A device's IP can change on a different network (most get dynamic addresses).
- DNS is only a mapping, it does not allocate IPs. Like domain registration, no two people register the same domain.

### DNS hierarchy

```text
Root
 └── TLD            (.com, .net, .io)
      └── Domain    (algocamp)
           ├── Subdomain   (blog.algocamp.io)
           └── Hostname    (www, ftp, mail)
```

- **Root:** "Main directory for the main". **TLD** (Top Level Domain): one level of split, e.g. `.com`, `.net`.
- **Domain:** below the TLD, e.g. algocamp. **Subdomain** (second level domain): e.g. `blog.algocamp.io`. **Hostname:** www, ftp, mail.
- ISPs have a fixed IP pool, so they reuse IPs across clients. That is why nobody gets a static IP.

### Iterative and recursive query resolution

**Example:** you type `www.algocamp.io` and your computer needs its IP.

|           | Recursive                                                         | Iterative                                            |
| --------- | ----------------------------------------------------------------- | ---------------------------------------------------- |
| Mindset   | "Get me the final answer, I don't want to do the work"            | "If you don't know, tell me who to ask next"         |
| Who works | Resolver (usually the ISP's) does it all, returns only the final IP | Resolver asks each server; each only points onward   |
| Real life | A friend finds a shop's number and brings it back                 | Reception says "3rd floor", then "room 302", which helps |

Iterative steps: Root says "ask the `.io` TLD server", TLD says "ask the name server of `algocamp.io`", and that name server returns the IP.

**In practice both are used:** computer to resolver is recursive, resolver to Root, TLD and name server is iterative.

```text
Browser --(recursive)--> Resolver --(iterative)--> Root server
                                  --(iterative)--> .io TLD server
                                  --(iterative)--> algocamp.io name server --> IP
```

> 💡 **Added explanation (diagram):** recursive and iterative DNS query, step by step.
>
> ```mermaid
> sequenceDiagram
>   Browser->>Resolver: Recursive: IP of www.algocamp.io?
>   Resolver->>Root: Iterative: IP of www.algocamp.io?
>   Root-->>Resolver: I don't know, ask the .io TLD server
>   Resolver->>TLD: IP of www.algocamp.io?
>   TLD-->>Resolver: I don't know, ask the name server of algocamp.io
>   Resolver->>NameServer: IP of www.algocamp.io?
>   NameServer-->>Resolver: The IP
>   Resolver-->>Browser: The final IP
> ```

### Caching in DNS

- Like taking notes: do not fetch again and again, ask the system itself.
- Cache order: **browser** (Chrome, Firefox), then **OS**, then **DNS resolver** (ISP). Policies listed: **LRU**, **LFU**.

> 💡 **Added explanation (diagram):** the order in which DNS caches are checked.
>
> ```mermaid
> flowchart LR
>   Q["Need an IP"] --> B{"Browser cache?"}
>   B & O & D -- Hit --> R1["Use the IP"]
>   B -- Miss --> O{"OS cache?"}
>   O -- Miss --> D{"DNS resolver cache?"}
>   D -- Miss --> F["Ask the DNS servers: Root, TLD, name server"]
> ```

> ⚠️ **Check this:** "Root - Main directory for the main" looks unfinished. The original numbering also jumps from "1. DNS Hierarchy" to "3. Caching in DNS" (no section 2).

> 💡 **Added explanation (remember it):** read a web address right to left to follow the hierarchy: Root, TLD, Domain, Hostname.

## 1.4 Rate Limiting

- Limits how many requests a service fulfills. Example: an API allowed 500 requests per minute blocks that client once it goes over.

```text
Client -> API Gateway -> Usage Plan -> Rate Limit
```

| Step                     | What it does                                               |
| ------------------------ | ---------------------------------------------------------- |
| **Client**               | User or system making the API request                      |
| **API Gateway**          | AWS service handling incoming API requests                 |
| **Usage Plan**           | Checks the API Key, fetches its limits and quotas          |
| **Rate Limit Quota**     | The actual limits, used to allow or deny the request       |
| **Backend Service**      | Gets allowed requests, runs the business logic             |
| **Throttle Response**    | Sent to the client when the limit is exceeded              |

> 💡 **Added explanation (diagram):** the rate limiting request flow.
>
> ```mermaid
> flowchart LR
>   C["Client"] --> G["API Gateway"]
>   G --> U["Usage Plan: check the API key, get the limits and quotas"]
>   U --> L{"Within the rate limit and quota?"}
>   L -- Allow --> B["Backend service"]
>   L -- Deny --> T["Throttle response to the client"]
> ```

## 1.5 API Rate Limit Strategies

- Control how many requests a client may send in a time window.

| Strategy              | How it works                                                                                      | Pros                                     | Cons                                                         |
| --------------------- | ------------------------------------------------------------------------------------------------- | ---------------------------------------- | ------------------------------------------------------------ |
| **1. Fixed window**   | Count requests per fixed window. E.g. 100 req/hour, resets at the top of every hour               | Simple to build and understand           | Potential business issues at the window boundaries: bursts at the end of one window and the start of the next |
| **2. Leaky bucket**   | Each request is a drop; overflow means denied. Processed at a consistent rate, excess dropped     | Simple. Smooths bursts with a steady rate | Some requests lost in bursts                                 |
| **3. Token bucket**   | Very commonly used. Each request takes a token, tokens refill at a fixed rate                     | -                                        | -                                                            |
| **4. Request quotas** | Quota per user or API key, e.g. 1000 API requests per month. When used up: denied or charged more | -                                        | -                                                            |

> 💡 **Added explanation (diagram):** leaky bucket.
>
> ```mermaid
> flowchart LR
>   R["Incoming request, like a drop"] --> F{"Bucket full?"}
>   F -- No --> Q["Bucket"] -- "leaks at a consistent rate" --> P["Request processed"]
>   F -- Yes --> D["Request denied"]
> ```

> 💡 **Added explanation (diagram):** token bucket.
>
> ```mermaid
> flowchart LR
>   A["Tokens added at a fixed rate"] --> T["Token bucket"] --> C{"Token available?"}
>   R["Request"] --> C
>   C -- Yes --> U["Use one token and process the request"]
>   C -- No --> X["Request denied"]
> ```

> 💡 **Added explanation (remember it):** leaky bucket smooths the output rate, token bucket allows bursts up to the saved tokens.

## 1.6 Latency and Throughput

|         | Latency                                  | Throughput                                       |
| ------- | ---------------------------------------- | ------------------------------------------------ |
| Meaning | End-to-end wait for the client           | Messages a server processes per interval, the **rate of doing work** |
| Measure | Time from request sent to response received | Completed requests / time taken               |
| Note    | Basically the total **response time**    | Total requests per unit of time                  |

**Train and plane** ([article](https://dsoguy.blogspot.com/2007/06/latency-v-throughput.html)): a west coast processor needs 100 units of coal per hour.

|         | Plane                      | Train                                                         |
| ------- | -------------------------- | ------------------------------------------------------------- |
| Load    | 100 units                  | 10,000 units                                                  |
| Time    | 12 hours                   | 48 hours                                                      |
| Wins on | **Lower latency**: one quick delivery | **Higher throughput**: about 100 units/hour over a full round trip, keeps the processor fed, steady supply |

- "Which is faster?" depends on whether you care about latency or throughput.
- Infrastructure software usually wants high throughput with acceptable latency.

## 1.7 Performance Testing

- Checks the **latency and throughput** of the app and shows which scenarios break it.

| Test             | What we do                                                 | What it shows                              |
| ---------------- | ---------------------------------------------------------- | ------------------------------------------ |
| **Load** (Avg)   | Normal, expected traffic                                   | Works well on a regular day                |
| **Spike**        | Huge traffic suddenly, in a very short time                | Survives the jump and recovers afterwards  |
| **Stress**       | Keep raising traffic past the normal limit until it breaks | Maximum load the app can take              |
| **Soak**         | Normal traffic for a very long time (hours or days)        | Slow problems, e.g. memory creeping up     |

- Tool: **K6**. **P95** = the 95th percentile of responses.
- **Improving latency and throughput**, listed as "reasons for latency": network latency, application latency, read/write latency, geographic load balancing, least connections, minimizing network hops and cross-continent calls.
- **Application LB vs Network LB:** in 99% of cases, Application LB.

> ⚠️ **Check this:** the notes list "Geographic load balancing" and "Least connections" under "Reasons for latency". They read more like ways to improve it. Also, the notes do not explain the ALB vs NLB difference.

> 💡 **Added explanation (remember it):** load = normal day, spike = sudden jump, stress = until it breaks, soak = for a long time.

## 1.8 k6 Demo

The folder `(1) Introduction/k6-demo` has a very basic Node server (built-in `http` module, no packages) with k6 tests.

- **Routes:** `/` replies instantly, `/slow` replies after 200ms.
- **Run:**
  1. Install k6 once: `brew install k6`
  2. Start the server: `npm start`
  3. In another terminal, run one test: `npm run test:load`, `npm run test:spike`, `npm run test:stress`, or `npm run test:soak` (about 1 hour)
- **Port 3000 busy?** `PORT=3001 npm start`, then `BASE_URL=http://localhost:3001 npm run test:load`

---

# 2. DBMS

> **Quick recap**
>
> - Files break with many concurrent users, so we use **databases**: **RDBMS (SQL)** or **NoSQL**.
> - RDBMS (MySQL, PGSQL, MSSQL) = tables + SQL standard (each with its own flavour) + **ACID**.
> - Core SQL: create, insert, select, update, delete, `LIMIT`/`OFFSET`, constraints, foreign keys, joins.
> - Choose the DB by use case: graph, document, key-value, geospatial, relational, blob.
> - **Transaction** = all-or-nothing. **ACID** = Atomicity, Consistency, Isolation, Durability.
> - **Isolation levels:** Read Uncommitted, Read Committed, Repeatable Read, Serializable (safer = slower).
> - Locking approaches: **pessimistic lock**, **optimistic lock**, **Redis distributed lock**.

## 2.1 Databases

- **Old way:** file storage. It fails with concurrent readers and writers.
  - Notebook picture: two people use different registers, so each ends up with a different version of the data.
- **Databases** fix this by storing and fetching data in an organised way.
- Two families: **RDBMS (SQL)** (Structured Query Language) and **NoSQL**.

- **Database** = the storage part. **DBMS** = the final layer the client calls.
- **SQL** = the standard for how a query language should work. It is the rulebook if you build your own DB and want to expose a query language.
- DBs that implement it mostly fall under **RDBMS** (Relational Database Management System).

- RDBMS examples: PGSQL, MySQL, MSSQL. All derive from the SQL standard, store data in tables, and are **ACID** compliant.
- Each adds its **own flavour**, so MySQL syntax may not run on PGSQL.

> 💡 **Added explanation (remember it):** SQL is the language rulebook, an RDBMS is the product that follows it.

## 2.2 SQL Basics

- `CREATE DATABASE FBDB` makes a database, then `USE FBDB`.
- Datatypes: `INT`, `BIGINT`, `TINYINT`, `DECIMAL`, etc. String = `VARCHAR`, JSON = `JSON`, date and time = `DATE`, `TIME`.

- **Schema** = blueprint of how a table looks.
- **Primary key** can never repeat. Email could be the primary key too.

```sql
-- Create a table
CREATE TABLE USERS (
  EMAIL VARCHAR(50),
  USERNAME VARCHAR(50),
  ID INT PRIMARY KEY AUTO_INCREMENT -- this is a unique identifier
);
-- Describe the table
DESC USERS;
-- Insert into the table
INSERT INTO USERS (
  USERNAME, EMAIL, PASSWORD
) VALUES ('SANKET', 'SANKET@GMAIL.COM', '123456');
-- Insert data into the table
INSERT INTO USERS (USERNAME, EMAIL, PASSWORD) VALUES ('SARTHAK', 'SJ@GMAIL.com', '123456');
-- Select data from the table
SELECT ID, EMAIL, USERNAME FROM USERS;
-- Insert multiple data into the table
INSERT INTO USERS (USERNAME, EMAIL, PASSWORD) VALUES (), (), ();
-- Create a posts table with ID, CONTENT, USER_ID, CREATED_AT
CREATE TABLE POSTS (
  ID INT PRIMARY KEY AUTO_INCREMENT,
  CONTENT VARCHAR(255),
  USER_ID INT, -- to whom the post belongs
  CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- Insert data into the table
INSERT INTO POSTS (CONTENT, USER_ID) VALUES ('HELLO WORLD', 1);
-- Select all the data from the table
SELECT * FROM POSTS;
-- Select with conditions
SELECT * FROM USERS WHERE ID > 3;
SELECT * FROM POSTS WHERE USER_ID = 1 AND CONTENT = 'HEllo world';
SELECT * FROM POSTS WHERE CONTENT LIKE '%hello%';
-- Sort the data
SELECT * FROM POSTS ORDER BY CREATED_AT DESC;
-- Delete the row from the table
DELETE FROM POSTS WHERE ID = 1;
-- Delete a table
DROP TABLE POSTS;
-- Update a row in the table
UPDATE POSTS SET CONTENT = 'my world' WHERE ID = 2;
```

> ⚠️ **Check this:** `USERS` is created with `EMAIL`, `USERNAME`, `ID` only, but the inserts use a `PASSWORD` column. "Insert multiple" uses empty `()` placeholders.

## 2.3 Pagination, Constraints and Keys

### Pagination

- With a huge table (say 5 lakh users), fetching everything to the frontend overloads the database.
- **Pagination** fetches only a slice: `LIMIT` caps the rows, `OFFSET` says where to start.

```sql
-- Fetch only 2 rows
SELECT * FROM USERS LIMIT 2;
-- Fetch only 2 rows starting from the 3rd row
SELECT * FROM USERS LIMIT 2 OFFSET 4;
```

- Notes say "Offset = 2 means start from 2, and 3 means start from the 3rd record".

> ⚠️ **Check this:** the heading says "starting from the 3rd row" but the query uses `OFFSET 4`. 💡 In SQL, `OFFSET n` skips the first `n` rows, so `OFFSET 4` starts at the 5th row and `OFFSET 2` starts at the 3rd row.

### Deleting all rows and constraints

- `DELETE FROM COMMENTS;` is the not-preferred way. `TRUNCATE TABLE COMMENTS;` deletes all the rows: it deallocates all the records, so we drop the table and recreate it.
- Take preventive steps while creating tables: the first `LIKES` table allows a null user ID, so the second adds `NOT NULL` (and `UNIQUE` on the id).
- Such rules are called **constraints** in MySQL.

```sql
CREATE TABLE COMMENTS (
  ID INT PRIMARY KEY AUTO_INCREMENT,
  CONTENT VARCHAR(355),
  USER_ID
);
DELETE FROM COMMENTS;
TRUNCATE TABLE COMMENTS;
CREATE TABLE LIKES (
  ID INT PRIMARY KEY AUTO_INCREMENT,
  USER_ID INT,
  CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  LIKABLE_ID INT,
  LIKABLE_TYPE ENUM('post', 'comment')
);
CREATE TABLE LIKES (
  ID INT PRIMARY KEY AUTO_INCREMENT UNIQUE,
  USER_ID INT NOT NULL,
  CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  LIKABLE_ID INT,
  LIKABLE_TYPE ENUM('post', 'comment')
);
```

### Foreign key

- Problem: how do we know the user and the post really exist?
- Fix: make `USER_ID` and `POST_ID` **foreign keys**.
- **Joins** then combine the tables (next section).

```sql
CREATE TABLE COMMENTS (
  ID INT PRIMARY KEY AUTO_INCREMENT,
  CONTENT VARCHAR(255),
  USER_ID INT, -- the user who made the comment
  POST_ID INT, -- the post on which the comment is made
  FOREIGN KEY (USER_ID) REFERENCES USERS(ID),
  FOREIGN KEY (POST_ID) REFERENCES POSTS(ID)
);
```

> 💡 **Added explanation (diagram):** how the tables point to each other through foreign keys.
>
> ```mermaid
> erDiagram
>   USERS ||--o{ POSTS : "USER_ID"
>   USERS ||--o{ COMMENTS : "USER_ID"
>   POSTS ||--o{ COMMENTS : "POST_ID"
> ```

> ⚠️ **Check this:** the first `COMMENTS` table has `USER_ID` with no datatype, and "we are filtering the things out depending" never says depending on what.

> 💡 **Added explanation (remember it):** constraints guard a column's value, foreign keys guard the link between tables.

## 2.4 Joins

- **Joins** combine tables, but support differs per DBMS. MySQL joins (even inner join) can differ from PGSQL.
- So SQL join examples may not run on MySQL: SQL is only a standard.

| Join | What you get |
| --- | --- |
| **Inner** | only records present in both tables (the **intersection**), e.g. posts that have comments (some posts have comments and some do not) |
| **Right** (posts without comments too) | all posts, with null comment columns where none exist |
| **Full outer** | everything from both sides. Does not work in MySQL |

```sql
SELECT * FROM COMMENTS RIGHT JOIN POSTS ON COMMENTS.POST_ID = POST_ID;
```

> 💡 **Added explanation:**
>
> ```text
> INNER JOIN       -> only rows found in BOTH tables (the overlap)
> RIGHT JOIN       -> all rows from the right table (POSTS) + matching rows from the left (COMMENTS)
> FULL OUTER JOIN  -> all rows from both tables
> ```

## 2.5 Relationships

| Type | Notes' example | Rule |
| --- | --- | --- |
| **1:1** | a supplier has one account, an account belongs to one supplier | in the accounts table the supplier ID is unique, and vice versa |
| **1:N** | a book has one author, an author has many books. A comment belongs to one post, a post has many comments | in the book table the author ID is unique |
| **N:1** | - | - |
| **N:M** | a physician treats many patients, a patient sees many physicians | needs a third (mapping) table. "The third table is basically ..." |

> 💡 **Added explanation (diagram):** the relationships.
>
> ```mermaid
> erDiagram
>   SUPPLIER ||--|| ACCOUNT : "1 to 1"
>   AUTHOR ||--o{ BOOK : "1 to N"
>   POST ||--o{ COMMENT : "1 to N"
>   PHYSICIAN ||--o{ MAPPING_TABLE : "has"
>   PATIENT ||--o{ MAPPING_TABLE : "has"
> ```

> ⚠️ **Check this:** nothing is written under **N:1**, and the **N:M** note stops at "The third table is basically".

> 💡 **Added explanation (remember it):** many-to-many always breaks into two one-to-many links through a middle table.

## 2.6 Design DB for LeetCode

| Table | Columns |
| --- | --- |
| **User** | `id`, `email`, `password`, `subscription_type` |
| **Problems** | `id`, `name`, `details` (markdown string, not HTML, because it can be written as a script) |
| **Tag** | `id`, `name` |
| **Problems_tags** | `problem_id`, `tag_id` |
| **Submission** | `user_id`, `problem_id`, `status`, `lang`, `code` |

> 💡 **Added explanation:** `Problems_tags` is the "third table" for the many-to-many link between problems and tags.

> 💡 **Added explanation (diagram):** how the LeetCode tables connect.
>
> ```mermaid
> erDiagram
>   USER ||--o{ SUBMISSION : makes
>   PROBLEMS ||--o{ SUBMISSION : has
>   PROBLEMS ||--o{ PROBLEMS_TAGS : has
>   TAG ||--o{ PROBLEMS_TAGS : has
> ```

## 2.7 Which Database to Choose

- No single database solves everything, and there are many kinds to pick from.

| If you have | Pick |
| --- | --- |
| a team that knows one DB well | favour that DB (e.g. good **RDBMS** knowledge, so **RDBMS**) |
| graph-like data (social media) | graph DBs: **Neo4j**, **InfiniteGraph** |
| unstructured, schemaless data | **document** DBs |
| **key-value** pairs (user ID <-> connection data) | **Redis**, **DynamoDB** |
| geolocation data | **geospatial** DBs: **Redis** geospatial, **Firebase** geospatial |
| structured relational data | **RDBMS** |
| transactional data | **RDBMS** |
| bookings | **RDBMS** (good for concurrency too) |
| files (images, videos, any file) | **Blob storage** (binary large object), e.g. AWS S3 |

> ⚠️ **Check this:** the notes end this list with a single word, "SQL".

## 2.8 Transactions

- A **transaction** is a logical unit of work made of several steps. All of them succeed or none do, so there is no partial completion.
- All steps done = **commit**. Some done, some not = the DB rolls everything back, called **ABORT**.
- RDBMS has end-to-end transaction support. **MongoDB** offers transactions too.

```sql
START TRANSACTION;
-- Code Steps
COMMIT;
```

> 💡 **Added explanation (diagram):** commit or abort.
>
> ```mermaid
> flowchart LR
>   S["START TRANSACTION"] --> St["Run all the steps"]
>   St --> D{"Did all the steps complete?"}
>   D -- Yes --> C["COMMIT: the changes persist"]
>   D -- No --> A["ABORT: the DB rolls back all the operations"]
> ```

**Demo: two debits in one transaction**

```sql
CREATE DATABASE TransactionDemoDB;
USE TransactionDemoDB;
CREATE TABLE ACCOUNTS (
  BALANCE INT NOT NULL,
  ACCOUNT_ID INT PRIMARY KEY AUTO_INCREMENT,
  ACCOUNT_HOLDER VARCHAR(50) NOT NULL
);
DESC ACCOUNTS;
INSERT INTO ACCOUNTS (ACCOUNT_HOLDER, BALANCE) VALUES ('ABC', 1000), ('XYZ', 2000);
SELECT * FROM ACCOUNTS;
START TRANSACTION;
UPDATE ACCOUNTS SET BALANCE = BALANCE - 200 WHERE ACCOUNT_HOLDER = 'ABC';
UPDATE ACCOUNTS SET BALANCE = BALANCE - 200 WHERE ACCOUNT_HOLDER = 'XYZ';
COMMIT;
```

## 2.9 ACID

**Reference:** <https://en.wikipedia.org/wiki/Isolation_(database_systems)>

| Property | Meaning |
| --- | --- |
| **Atomicity** | a transaction runs fully or any partial work is rolled back (no partial updates). Good way to do it: **log-based recovery** |
| **Consistency** | data moves from one valid state to another. A highly consistent DB never leaves data inconsistent |
| **Isolation** | defines how concurrent transactions are handled |
| **Durability** | once committed, changes survive even a DB crash |

- **Isolation example:** two users booking the same ticket at once.
- Concurrency problems:
  - **Dirty read:** you read a row another transaction changed but has not committed.
  - **Non-repeatable read:** you read a row twice, and another transaction committed an update to it in between.

- **Serializable** = top isolation level, lock-based. Read and write locks are held until the transaction ends. It costs more system resources.
- A DB with all four properties is **ACID compliant** and favours transactions.

> 💡 **Added explanation (remember it):** **A**ll-or-nothing, **C**orrect state, **I**solated from others, **D**urable after commit.

## 2.10 Isolation and Isolation Levels

- Isolation is how DBs handle **concurrency**: the **I** in ACID.
- Two or more transactions running together should each behave as if it ran alone.
- An ACID DB has built-in ways to control it.
- **Question:** what happens if we ignore isolation between transactions?

### Isolation levels (solutions provided by MySQL)

- A level = how independent two transactions are. MySQL gives 4 in general.

| Level | What can still happen | Notes |
| --- | --- | --- |
| **1. Read Uncommitted** (lowest isolation) | everything: phantom, dirty and non-repeatable reads | like no isolation at all. Higher levels cost MySQL extra effort. Fine for read-only work, and fast |
| **2. Read Committed** | no dirty reads, the rest remain | two identical reads in one transaction can differ (non-repeatable). Transactions never see an uncommitted ... |
| **3. Repeatable Reads** | phantom reads | no dirty and no non-repeatable reads |
| **4. Serializable** (highest isolation) | nothing, all problems solved | acts as if transactions run one after another, not in parallel. Keep it as high as possible, but it is slow |

```sql
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED
```

- **Question from the notes:** is there a faster way to get this safety? The next section lists the locking approaches.

> 💡 **Added explanation (diagram):** a dirty read (the values are only an illustration).
>
> ```mermaid
> sequenceDiagram
>   participant T1 as Transaction 1
>   participant DB as Database
>   participant T2 as Transaction 2
>   T1->>DB: UPDATE a row (not committed yet)
>   T2->>DB: SELECT the same row
>   DB-->>T2: Returns the uncommitted value
>   T1->>DB: ROLLBACK
>   Note over T2: T2 used a value that never became real (dirty read)
> ```

> 💡 **Added explanation (diagram):** a non-repeatable read (the values are only an illustration).
>
> ```mermaid
> sequenceDiagram
>   participant T1 as Transaction 1
>   participant DB as Database
>   participant T2 as Transaction 2
>   T1->>DB: SELECT the row (value 10)
>   T2->>DB: UPDATE the row to 20 and COMMIT
>   T1->>DB: SELECT the same row again (value 20)
>   Note over T1: Same read, different value (non-repeatable read)
> ```

> ⚠️ **Check this:** the Read Committed note ends with "will never see an uncommitted" and the sentence is unfinished.

> 💡 **Added explanation (remember it):** going down the list (1 to 4) removes one problem at each step and adds more slowness.

## 2.11 Locking

- **Locking** = a synchronization primitive that stops state from being changed or accessed by many threads at once.

### 2.11.1 Pessimistic locking

- "Pessimist" = prepare for the worst.
- Two ways: use **Repeatable Read** (no dirty read), or use **Read Committed** plus a **LOCK** on the row.
- `SELECT ... FOR UPDATE` locks the row for the transaction until it commits.

**The deadlock problem**

```text
Txn1 -> A (locks) and B
Txn2 -> B (locks) and A
```

1. Txn1 needs A and B, and locks A first.
2. Meanwhile Txn2 needs B and A, and locks B first.
3. Now Txn1 holds A and wants B, while Txn2 holds B and wants A. Locks taken in opposite order cause a **Deadlock**.

- This is the issue with pessimistic locking.

```text
Txn1 holds A ──waits for──> B
Txn2 holds B ──waits for──> A      (each waits for the other, so neither can move)
```

> 💡 **Added explanation (diagram):** the deadlock.
>
> ```mermaid
> flowchart LR
>   T1["Txn1"] -- "holds lock on" --> A["Resource A"]
>   T2["Txn2"] -- "holds lock on" --> B["Resource B"]
>   T1 -. "waits for" .-> B
>   T2 -. "waits for" .-> A
> ```

### 2.11.2 Optimistic locking

- No lock at all. Keep a **version number** (a timestamp can serve as the version).
- Updating a row bumps its version by +1.
- Many transactions run in parallel, so isolation is lowest.
- Before committing, each transaction compares its version with the DB's current one: same = commit, different = roll back.
- Faster than pessimistic locking.
- Hotel rooms: check the remaining room count.

> 💡 **Added explanation:** a small walk-through of the version check.
>
> ```text
> Row version = 5.  Txn A and Txn B both read it (version 5).
> Txn A commits first  -> checks version is still 5 -> OK -> writes, version becomes 6.
> Txn B tries to commit -> its copy says 5, DB now says 6 -> mismatch -> rollback (retry).
> ```

> 💡 **Added explanation (diagram):** optimistic locking with a version number.
>
> ```mermaid
> sequenceDiagram
>   participant A as Txn A
>   participant DB as Database
>   participant B as Txn B
>   A->>DB: Read the row (version 5)
>   B->>DB: Read the row (version 5)
>   A->>DB: Commit: is the version still 5?
>   DB-->>A: Yes, write it and set the version to 6
>   B->>DB: Commit: is the version still 5?
>   DB-->>B: No, it is 6 now, so roll back and retry
> ```

### Pessimistic vs optimistic

| | Pessimistic | Optimistic |
| --- | --- | --- |
| Lock taken | yes (`SELECT ... FOR UPDATE`) | no |
| Isolation | Repeatable Read, or Read Committed + row lock | lowest, transactions run in parallel |
| How conflicts are handled | row lock (`SELECT ... FOR UPDATE`) | version check at commit, else rollback |
| Speed | - | even faster than pessimistic |
| Problem | **Deadlock** | rollback when versions differ |

> 💡 **Added explanation (remember it):** pessimistic = lock first and ask later, optimistic = ask at the end whether anyone changed it.

### Booking example (why locking hurts payments)

1. Pick a hotel, open its details, and a dummy **pending booking** is created.
2. Complete the booking by paying.

- Payment is already very expensive, so keep it as fast as possible.
- Users who reach payment expect the booking to complete, so no serialization or locking can be afforded there. We also can't hurt the user experience by optimising the booking.
- So put the concurrency control **only while filling in the details**, for a better experience.
- The catch: locking a record is itself expensive, because all the locking happens inside the RDBMS.

## 2.12 Distributed Cache-Based Lock

- Lock on the **Redis** cache instead of the DB. Reading the cache is much better.
- Example: user 1 picks room 10. If another user tries it, the app checks Redis whether the Airbnb is already taken. If it is, no more bookings.
- **TTL:** with 30s, an unconfirmed record is deleted and evicted automatically when the TTL expires.
- If two Redis entries arrive concurrently:
  - Redis writes (the `SET` operation) are **serialized**, one after another.
  - So we get serialized locking without locking in the database.
  - It is also easy to implement.
  - Redis can distribute the data among all the servers.

```text
User 1 picks room 10 -> app checks Redis -> free -> SET the room key (TTL 30s)
User 2 picks room 10 -> app checks Redis -> taken -> booking not allowed
If User 1 never confirms -> TTL expires after 30s -> record deleted -> room is free again
```

> 💡 **Added explanation (diagram):** the Redis lock with TTL.
>
> ```mermaid
> sequenceDiagram
>   participant U1 as User 1
>   participant U2 as User 2
>   participant App as App
>   participant R as Redis
>   U1->>App: Pick room 10
>   App->>R: Is room 10 taken?
>   R-->>App: Free
>   App->>R: SET room:10 with TTL 30s
>   U2->>App: Pick room 10
>   App->>R: Is room 10 taken?
>   R-->>App: Taken
>   App-->>U2: Booking not allowed
>   Note over R: If User 1 never confirms, the TTL expires after 30s and the room is free again
> ```

> 💡 **Added explanation (remember it):** a Redis lock with a TTL cleans itself up if the user walks away.

---

# 3. Understanding Scalability

> **Quick recap**
>
> - **Scalability** = coping with more traffic (memory and latency). Every app has its own traffic pattern.
> - **Vertical** = bigger machine (capped). **Horizontal** = more machines (uncapped).
> - **Auto scaling** is too slow for sudden spikes, so Hotstar kept **warm instances** ready and tested early.
> - **Availability** = uptime / (uptime + downtime).
> - **LeetCode:** 100K-user target in 2 weeks. Result: 75K users, about 1M submissions, under 150ms, errors under 0.01%.

## 3.1 Traffic Patterns

- **Scalability** = how well a system handles growing traffic, in terms of both memory and latency.
- Each system has its own traffic pattern. It differs from app to app.

| App / event | Pattern |
| --- | --- |
| LeetCode contest | traffic ... (unfinished in notes) |
| Stranger Things final episode | huge traffic, a sudden jump |
| UPI | quieter at night |
| IPL (Dream11) | huge traffic during the match |
| Hotstar | streaming platform |

![Concurrency pattern](images/concurrency-pattern.png)

> ⚠️ **Check this:** the LeetCode row "During any LeetCode contest as well, the traffic" stops mid-sentence.

## 3.2 Two Scalability Patterns

| | Vertical scaling | Horizontal scaling |
| --- | --- | --- |
| Idea | one machine, better specs and compute | many machines share the traffic (e.g. 10 instead of 1) |
| Limit | a limit to the maximum you can scale | - |

### Auto scaling (the Hotstar story)

- Hotstar did **not** use auto scaling: AWS may not hand over 200 new machines quickly, and going from 16M to 25M leaves no time to set them up. It fails when machines are needed almost instantly.
- Hotstar's fix: keep **warm instances** prepared in advance.
- Test early with **spike, chaos and stress testing**. Find failures before match day. The testing infrastructure itself deserves attention.

> 💡 **Added explanation (diagram):** auto scaling vs warm instances.
>
> ```mermaid
> flowchart LR
>   A["Traffic goes up"] --> B{"Can auto scaling add machines in time?"}
>   B -- "Yes, gradual increase" --> C["Auto scaling adds machines"]
>   B -- "No, sudden jump like 16M to 25M" --> D["Use warm instances prepared before the match"]
> ```

> ⚠️ **Check this:** "From 16M to 25M" has no unit (the notes give no unit).

> 💡 **Added explanation (remember it):** vertical = scale up (taller), horizontal = scale out (wider). Sudden spike means warm up, don't wait.

## 3.3 Availability SLA

- **Availability** = how often the system is up, reachable and able to do its job.
- Availability SLA = `uptime / (uptime + downtime)`

> 💡 **Added explanation:** up 999 minutes, down 1 minute: 999 / 1000 = 99.9%.

## 3.4 Case Study: LeetCode

### The problem

- The interview platform used to serve about 3K to 5K users, with a peak of 10K.
- The new goal: **100K concurrent users** for a test, within **2 weeks**.

### Existing architecture

| Part | What they used |
| --- | --- |
| Database | single MySQL 5.6 on AWS RDS |
| App servers | Ruby on Rails on many EC2 machines, behind an Elastic Load Balancer |
| Code submissions | Docker instances on the same server |
| Redis | ElastiCache, also used for jobs |
| Async jobs | Sidekiq |
| Test cases | AWS S3 and more |

- It was all one monolith, and not the best monolith.

> 💡 **Added explanation (diagram):** the LeetCode architecture.
>
> ```mermaid
> flowchart TD
>   U["Users"] --> LB["Elastic Load Balancer"]
>   LB --> APP["Rails app servers on many EC2"]
>   APP --> DB["MySQL 5.6 on AWS RDS"] & RD["Redis (ElastiCache) + Sidekiq async jobs"]
>   APP --> DK["Docker instances for code submissions, same server"] & S3["AWS S3 for test cases"]
> ```

### Optimizations

| # | Optimization | What they did | Why |
| --- | --- | --- | --- |
| 1 | **Fix N+1 queries** | remove or improve queries that fetch again and again instead of once | - |
| 2 | **Better indexes** | add extra data structures to speed up search | this alone won't solve the issue |
| 3 | **Spread the start** | give each user a random start time, 3:00 to 3:05 (e.g. 3 PM 1 min 2 seconds) | contests peak at the start and end. The start is randomly distributed (dispersed by the traffic pattern), so the initial load is spread and servers aren't overwhelmed |
| 4 | **Bulk writes** | write to a scaled Redis, a cron bulk-writes to the DB every 10 seconds, users see a loader meanwhile (called eager loading) | reads are faster than writes |
| 5 | **Beat the cold start** | send test traffic (e.g. Locust) before 3 PM | TCP connections, Redis and the infra are slow to start, so warm them up |
| 6 | **Bigger MySQL** | scale the instance up vertically to `m5.16xlarge` | - |

- Redis was scaled vertically too.

**N+1 query example:**

- 1 query: all the posts of a user.
- Then 1 query per post for its recent 5 comments, so N queries.
- Total = N + 1.

> ⚠️ **Check this:** under "Improvement on indexes", "There might be a query pattern" is unfinished. "3 PM 1 min 2 seconds" is kept as written.

> 💡 **Added explanation (diagram):** the N+1 query.
>
> ```mermaid
> flowchart TD
>   Q1["1 query: all the posts of a user"] --> P["For each of the N posts"]
>   P --> Q2["1 query per post: the recent 5 comments"]
>   Q2 --> T["Together: N + 1 queries"]
> ```

> 💡 **Added explanation (diagram):** spreading the start of the contest.
>
> ```mermaid
> flowchart LR
>   U["Users for the 3 PM contest"] --> R["Random start time for each user"]
>   R --> S1["3:00"] & S2["3:01 and so on"] & S3["Up to 3:05"]
>   S1 & S2 & S3 --> L["Initial load is spread out"]
> ```

> 💡 **Added explanation (diagram):** bulk writes through Redis.
>
> ```mermaid
> flowchart LR
>   U["Users"] --> A["App servers"]
>   A -- "write the queries" --> R["Scaled Redis"]
>   R --> C["Cron job (every 10 seconds)"]
>   C -- "bulk write" --> DB["MySQL"]
>   A -. "show a loader until then" .-> U
> ```

> 💡 **Added explanation (remember it):** fix the queries, spread the users, batch the writes, warm up early, then scale up.

### Result

- Load tests showed the infra could take **150K** concurrent users.
- On contest day, **75K** took the test.
- About **1M** code submissions.
- All endpoints **< 150ms**.
- Errors **< 0.01%**.

---

# 4. REST APIs

> **Quick recap**
>
> - **API** = a contract so other systems can use your software (how to talk, inputs/outputs, success and error cases).
> - Styles: **REST**, **GraphQL**, **RPC** (plus SOAP).
> - **REST** = recommendations: resources with unique IDs, HTTP methods, plural URLs, query params, versioning, JSON. Not type safe.
> - **gRPC** = call remote functions, fast, type safe. **tRPC** = the TypeScript flavour.
> - **GraphQL** = one `/graphql` URL, the client picks only the fields it needs.

## 4.1 What is an API?

- A system wants to expose its modules to the outside world.
- Example, a URL shortener must: create, get all, edit and delete short URLs, and return the original URL for a short one.
- We build that logic, but it is useless if the outside world cannot reach it (e.g. a frontend team lets users shorten URLs). **APIs** fix this.
- Consumers: frontend teams in our own organization, or a third organization that only needs our logic.
- Real example: CodeChef used SPOJ as its backend service.

> 💡 **Added explanation (diagram):** why we need an API.
>
> ```mermaid
> flowchart LR
>   F["Frontend team or another organization"] --> API["API: the contract"]
>   API --> S["URL shortener service: create, get all, edit, delete, get the original URL"]
> ```

- **API** = **Application Programming Interface**: a contract that lets any system talk to your software and use its functionality.
- The contract defines: how to communicate, what the inputs and outputs are, which success and error cases to handle.
- **Platform independence:** it must never work on Windows but break on Mac or Linux. About a 1% chance an engineer builds a platform-specific feature (Android or Apple, like the bottom buttons in an app, given by the Google engineers).
- **Service evolution:** adding logic should need few changes to the APIs, probably only an enhancement.
- **Note:** clients usually consume APIs over a network, unless they download your logic.

> ⚠️ **Check this:** "Platform independence" (the "1% chance" bit), "Service evolution" (ends at "probably we have to enhance") and the **Note** ("Until and unless they download your logic...") are unclear or unfinished.

## 4.2 Ways to Make APIs

- Most relevant today: **REST**, **GraphQL**, **RPC**.
- Others exist, e.g. **SOAP** (Simple Object Access Protocol).

## 4.3 REST

### What REST is

- **Representational State Transfer**, a way to prepare APIs.
- A set of **recommendations** (an architectural style), not rules. Analogy: bank rules in India differ from London (about 99% of transactions need an OTP in India, elsewhere not).
- Independent of the protocol. Most people use HTTP/HTTPS, but you are free.
- Why not invent our own style? Other devs must understand the code. Everyone follows the same recommendations, so nobody rereads them.

### Recommendations

- **Design around resources:** any object, data, service or real-life entity (URL shortener: `shortUrls`, `originalUrls`).
- **Every resource has a unique ID:** e.g. a `productId` (iPhone 11, 33) in e-commerce, an ID for each short and original URL.
- **Use JSON** as the message format. Example response for fetching short and original URLs:

  ```json
  {
    "shortUrlId": 22,
    "originalUrlId": 102,
    "shortUrl": "bitly/xyz",
    "originalUrl": "www.google.com"
  }
  ```

- **HTTP methods describe the call** (also only a recommendation). GET = get a resource, POST = create one, DELETE = "associating some resource" (see check note), PUT = update (used in the examples below).
- **URL = resource name + ID.** Example, resource `customer`:

| #   | URL                              | Method | Does                       |
| --- | -------------------------------- | ------ | -------------------------- |
| 1   | `https://www.mykar/customers/1`  | GET    | fetch customer with ID 1   |
| 2   | `https://www.mykar/customers`    | GET    | fetch all customers        |
| 3   | `https://www.mykar/customers/12` | DELETE | delete customer with ID 12 |
| 4   | `https://www.mykar/customers`    | POST   | create a customer          |
| 5   | `https://www.mykar/customers/1`  | PUT    | update a customer          |

> 💡 **Added explanation (diagram):** a client calling a REST API.
>
> ```mermaid
> flowchart LR
>   C["Client"] -- "GET /customers/1" --> A["REST API"]
>   C -- "GET /customers" --> A
>   C -- "POST /customers" --> A
>   C -- "PUT /customers/1" --> A
>   C -- "DELETE /customers/12" --> A
>   A --> R["customer resource, sent as JSON"]
> ```

- **Plural names**, and hierarchy follows ownership: an order exists because of a customer, so the customer comes first.
- Show an ID in a URL like this:
  - `http://www.mykart.com/customers/:customerId/orders/:orderId`
  - `http://www.mykart.com`
- Unfinished line about sending data in the resource that is not directly related to the resource.

### Query params

- Use them to **filter or sort** the output: `/search?price_start=52000&price_end=75000&category=electronics`
- Everything after `?` is key-value pairs joined by `&`.

```text
/search ? price_start=52000 & price_end=75000 & category=electronics
         \_______________ key=value pairs joined by & _______________/
```

### Versioning

- Version tag in the URL: `/v1/customers/customers/{customerId}/orders/{orderId}`
- Or in the headers.

### Problems with REST

- Serious problems, but it is easy to understand and the whole ecosystem supports it.
- **Not type safe:** JSON cannot enforce types. `roll_number: "23"` goes through, so we validate manually. Java or TypeScript does not remove this.

> ⚠️ **Check this:** DELETE row ("Probably associating some resource") may mean "deleting". URL `mykar` differs from `mykart` used later. The versioning example repeats `customers/customers`. "If you want to send the data in the resource which is not directly related to the resource" is unfinished.

> 💡 **Added explanation (remember it):** REST = nouns in the URL (`/customers/1`), verbs in the HTTP method.

## 4.4 RPC

- **Remote Procedure Call** = from my machine, call a function that lives on someone else's machine. Google enforces RPC.

| REST                                        | RPC                                            |
| ------------------------------------------- | ---------------------------------------------- |
| We define URLs, methods and so on ourselves | The creator defines and implements functions   |
| Consumer deals with URLs and methods        | Consumer only calls the functions              |

- The call is automatically converted into an HTTP request (or another protocol). Developers skip the URL and HTTP method, as RPC handles it.

> 💡 **Added explanation (diagram):** an RPC call.
>
> ```mermaid
> sequenceDiagram
>   participant C as Consumer
>   participant R as RPC layer
>   participant S as Creator's server
>   C->>R: Call a function
>   R->>S: Converted automatically to an HTTP request or another protocol
>   S->>S: Run the function the creator defined
>   S-->>R: Result
>   R-->>C: Return value
> ```

## 4.5 gRPC

- An RPC framework from Google.
- Sends **protocol buffers** instead of JSON and can **enforce types**: type safe, each language handles it itself, so it stays consistent.

  ```protobuf
  message Person {
    optional string name = 1;
    optional int32 id = 2;
    optional string email = 3;
  }
  ```

- REST URLs are **resource-oriented**, gRPC functions are **action-oriented** (explicit names recommended).
- **Much faster** than REST: light protocol buffers, binary conversion (serialization and deserialization) is lighter than JSON, and the latest HTTP by default (REST uses slower HTTP 1.1).
- Downside: a small learning curve.
- Also noted: "gRPC is relatively new, that's why".

> 💡 **Added explanation (diagram):** how gRPC sends data.
>
> ```mermaid
> flowchart LR
>   A["Client: message in protocol buffer"] -- "serialize to binary" --> N["Network: light payload"]
>   N -- "deserialize" --> B["Server: message in protocol buffer"]
> ```

> ⚠️ **Check this:** the notes say "In gRPC, we don't send the data via protocol buffer". That contradicts the rest of the section (the `message Person` example uses protocol buffers). It probably means "we send the data via protocol buffer". Also, "gRPC is relatively new, that's why" does not say why what.

> 💡 **Added explanation (remember it):** gRPC = Google + protobuf: binary, typed, fast.

## 4.6 tRPC

- <https://trpc.io/>, another RPC technology made for **TypeScript**.

## 4.7 GraphQL

- **Problem:** client 1 wants roll number and name (one endpoint), client 2 wants address and marital status, then another wants more. A new API per client does not scale, and sending all student info is bad since REST and JSON are already slow.
- **Answer:** the client asks for **only the fields it wants** and gets just those. The backend exposes all fields by default and cherry-picks the requested ones. On the server we only expose the data.
- The call is still plain HTTP (just a communication standard). The URL is always `/graphql`, the payload changes.
- Tools: **Apollo GraphQL** <https://www.apollographql.com/>, **Apollo Client** <https://www.apollographql.com/docs/react>

> 💡 **Added explanation (diagram):** GraphQL.
>
> ```mermaid
> flowchart LR
>   C1["Client 1"] -- "asks: roll number, name" --> G["/graphql, one URL"]
>   C2["Client 2"] -- "asks: address, marital status" --> G
>   G --> S["Backend exposes all the fields and cherry-picks the requested ones"]
>   S --> R["Only the requested fields come back"]
> ```

## 4.8 REST vs gRPC vs GraphQL

_(Built only from the points in the notes above.)_

|                           | REST                                            | gRPC                                           | GraphQL                                            |
| ------------------------- | ----------------------------------------------- | ---------------------------------------------- | -------------------------------------------------- |
| **Style**                 | Resource-oriented URLs                          | Action-oriented functions (RPC)                | One `/graphql` URL, payload changes                |
| **Data format**           | JSON                                            | Protocol buffers (binary)                      | Only the requested fields (notes say nothing more) |
| **Type safety**           | Not type safe, validate manually                | Type safe                                      | -                                                  |
| **Speed**                 | Slower (HTTP 1.1)                               | Much faster (latest HTTP, light payload)       | -                                                  |
| **Who defines the calls** | You define URLs and methods                     | Creator defines functions, consumer calls them | Client picks the fields                            |
| **Learning curve**        | Easy, whole ecosystem supports it               | A little bit of a learning curve               | -                                                  |

---

# 5. Databases at Scale

> **Quick recap**
>
> - App servers get all the scaling love, but the **database server** can be the bottleneck too.
> - **Stateful** = DB inside the app server (hash-based LB pins each user). **Stateless** = DB outside.
> - One DB server can crash. **Vertical scaling** has a ceiling, needs data migration and is still a SPOF.
> - **Partitioning** = smaller chunks to search (column, row, range, or tables per DB server by feature).
> - **Sharding** = one table's data spread over several DB servers (e.g. by region). Each shard still needs scaling.
> - **Replication** = copies of the data. **Sync** is consistent but slow. **Async** is fast but can serve stale reads (master-slave, multi-master, masterless).
> - **Caching** keeps hot data in a small store so reads skip the DB. LRU or LFU decide what goes out. It fills lazily or eagerly. Redis and Memcached are the usual servers.
> - **Choosing a DB:** pick by use case and team knowledge (graph, document, key-value, geospatial, RDBMS, blob). **Transactions** are all-or-nothing: commit or abort (rollback).

## 5.1 The Database as a Bottleneck

- Usually only the app server gets scaled. The DB server is often ignored, yet it can choke too.
- Setup: **3 app servers, all using one DB**.
- Question: where should the data live? Two answers: stateful or stateless (5.2).

## 5.2 Stateful vs Stateless

| | Stateful | Stateless |
| --- | --- | --- |
| Where is the DB? | Inside the app server | Outside, separate from the app servers |
| Routing | Hash-based load balancer pins each user to one server | - |
| Pick it when | The app needs context (e.g. chat) | Interviewers want every failure point covered |

### Stateful example: ChatGPT

- Put the ML model (an LLM) **inside** the app server, not on another server.
  - Saves the network latency between app and model.
  - These app servers are powerful enough.
- Context management: the context lives in the DB server.
- **Issue:** on the 2nd message, the app fetches the context from the DB and then hands it to the LLM. Bad.
- **Fix:** DB inside the app server, plus a **hash-based load balancer**.
  - User 1 always goes to server A, and every user gets a server of their own.
  - So we get smaller DB instances, and the server already knows who sent the request.
- Need context? Stateful is better.

> 💡 **Added explanation (diagram):** the issue with the DB outside, and the fix with a hash-based load balancer.
> ```mermaid
> sequenceDiagram
>   User->>App: 2nd message
>   App->>DB: Fetch the context
>   DB-->>App: Context
>   App->>LLM: Message with the context
>   LLM-->>App: Reply
>   App-->>User: Reply
>   Note over App,DB: Extra trip to the DB server on every message (the issue)
> ```

> 💡 **Added explanation (diagram):** stateful with a hash-based load balancer.
> ```mermaid
> flowchart LR
>   U1["User 1"] & U2["User 2"] --> LB["Hash-based load balancer"]
>   LB -- "User 1 always goes here" --> SA["Server A: app + small DB"]
>   LB -- "every user gets a server of their own" --> SB["Server B: app + small DB"]
> ```

### Stateless

- The DB sits outside the app servers, as its own instance.
- Interviewers expect **all failure points covered**, the DB server included.

> 💡 **Added explanation (diagram):** three application servers using the same database (here, a stateless setup).
> ```mermaid
> flowchart LR
>   A1["Application server 1"] & A2["Application server 2"] & A3["Application server 3"] --> DB[("Database outside the application servers")]
> ```

> 💡 **Added explanation:**
>
> - Benefit of stateless: any application server can handle any request, so scaling the application servers is easy.
> - Trade-off: every request needs an extra network call to the database.
> - Typical failure points: application server, load balancer, database server, network.

> ⚠️ **Check this:** the Stateful point says "DB instances inside the application server", but the example puts an ML model inside it. Unclear whether the model is an analogy for the DB.

### Case study: GitHub

- Primary key was an **auto-increment ID**.
- An int has a cap (no infinite values, say in C++).
- One of their databases hit that limit and the databases started breaking.

> 💡 **Added explanation:**
>
> - A signed 32-bit int tops out at 2,147,483,647.
> - A common fix is a 64-bit `BIGINT` ID.
> - This is an example of a database failure point.

> 💡 **Added explanation (remember it):** stateful = the user sticks to a server, stateless = any server will do.

## 5.3 Scaling Databases

### 1. Arranging the data properly

#### DB sharding

- Goal: protect ourselves from DB problems.
- Simplest problem: the DB runs on one AWS server, load creeps up to **1M/sec**, and the server crashes. It is only a server, and servers fail.
- To add capacity we choose vertical or horizontal scaling.

#### Vertical scaling

- Has an **upper limit** on machine size.
- Needs a **migration from M1 to M2**:
  1. Bring the old machine down and the new one up.
  2. Point all app servers at the new DB.
- New data keeps arriving during the migration, so we migrate again and again as we scale.
- **AWS RDS** gives a ready database server with the DB hosted. On an EC2 instance you host the DB yourself.
- Still a **SPOF**.

> 💡 **Added explanation (diagram):** vertical scaling and migration.
> ```mermaid
> flowchart TD
>   A["The DB machine cannot handle the load"] --> B["Get a bigger machine M2"]
>   B --> C["Migrate the data from M1 to M2 (new data keeps coming in)"]
>   C --> D["Bring the old machine down and the new machine up"]
>   D --> E["All the application servers point to M2"]
>   E --> F["Still a SPOF"]
> ```

> ⚠️ **Check this:** "1. Arranging the data properly" is the only numbered item, and the "DB sharding" heading under it only covers server failure and scaling, not sharding itself. Sharding is explained later in [5.6](#56-sharding).

## 5.4 Partitioning

- Partitioning = divide the data into parts (example tables: T1, T2, T3).
- **Why:** a table with 100M records is slow to search. Cut the data to 1/100 and the whole DB is not scanned.

### Types

| Type | What is split | Example from the notes |
| --- | --- | --- |
| **Column-based** | Many fields are spread over other tables | |
| **Row-based** | Very big table: all fields stay in one DB, rows are split | One sheet for standard 10-11, another for 12:10, etc. |
| **Range** | Rows grouped by value ranges | First 1000 records in one partition, 1000-10000 in the next |

> 💡 **Added explanation:**
>
> - Column-based partitioning is also called vertical partitioning. Row-based is horizontal partitioning.
> - Partitioning splits data inside one DB. Sharding spreads it across multiple DB servers.

> 💡 **Added explanation (diagram):** partitioning types, including range partitioning.
> ```mermaid
> flowchart TD
>   T["Big table"] --> C["Column-based: split the fields (columns) among other tables"]
>   T --> R["Row-based: all the fields in one DB, split the rows"]
>   R --> P1["Partition 1: first 1000 records"] & P2["Partition 2: records 1000 to 10000"]
> ```

### Range partitioning

- Nothing complex is needed to create the partitions.
- MySQL makes **separate files**, so searching takes less time.
- Adding indexes is much faster too.

> 💡 **Added explanation:** Indexes are built per partition, which is why adding them is faster.

> ⚠️ **Check this:** "12:10" in the row-based example may mean "12th". "We actually take the data and put that into the column" does not say which type it belongs to. The last range partitioning line ("read from multiple…") is unfinished.

### Hands-on: range partitioning in MySQL

- Set up an RDS instance and connected to it from the local machine.

**1. Create the database and table**

```sql
show databases;
create database test
use test
CREATE TABLE bookings {
  booking_id INT PRIMARY KEY,
  user_id INT,
  bookin_date DATE,
  status VARCHAR(50)
  PRIMARY KEY (booking_id,booking_date)
}
```

**2. Partition query** (range on the booking date)

```sql
PARTITION BY RANGE (YEAR(booking_date)*100+MONTH(booking_date))(
  PARTITION p202301 VALUES LESS THAN (202301)
  PARTITION p202302 VALUES LESS THAN (202302)
  PARTITION p202303 VALUES LESS THAN (202303)
  PARTITION p202304 VALUES LESS THAN (202304)
  PARTITION p202305 VALUES LESS THAN (202305)
  PARTITION p202306 VALUES LESS THAN (202306)
  PARTITION pmax VALUES LESS THAN MAXVALUE
)
```

**3. Changing the partition logic**

- Write the partition logic when you create the table.
- To change it later: back up the data and recreate the table, or use `TRUNCATE TABLE`.

> 💡 **Added explanation:**
>
> - The `PARTITION BY` clause goes at the end of the `CREATE TABLE` statement, after the closing `)`.
> - `TRUNCATE TABLE` removes all the rows but keeps the partition definition.

**4. Insert data**

```sql
INSERT INTO bookings (booking_id,user_id,booking_date,status)
VALUES(1,101,'2023-01-15','confirmed'),(2,102,'2023-01-20','canceled')
```

- No need to think about partition logic. MySQL picks the partition itself.

> 💡 **Added explanation:** each partition holds values `LESS THAN` its number, so the January 2023 rows (value 202301) land in `p202302`.

> 💡 **Added explanation (diagram):** where an inserted row goes.
> ```mermaid
> flowchart LR
>   I["INSERT a booking with booking_date 2023-01-15"] --> V["Value = 2023*100+1 = 202301"]
>   V --> P{"Which partition is LESS THAN a bigger number?"}
>   P --> P2["p202302: the first partition whose limit is above 202301"]
> ```

**5. Query a partition**

```sql
select * from bokings partition(p202303)
```

- Normal queries also need no partition choice. MySQL searches the right one.
- The notes call this whole thing row-based partitioning.

> 💡 **Added explanation:** the table is named `bookings`, so `bokings` in the query above is a typo.

> ⚠️ **Check this:** the SQL is kept as written but would not run. `CREATE TABLE` uses `{ }` instead of `( )`, `status VARCHAR(50)` has no comma after it, the column is `bookin_date` but the rest uses `booking_date`, and the partitions have no commas between them.

> 💡 **Added explanation (remember it):** partition = smaller piles, so each search touches less data.

## 5.5 Partitioning Tables Across DB Servers

- Split by **feature**, one DB server each:
  - User DB server: user tables.
  - Order DB server: order tables.
  - Product DB server: product tables.
- **Why it helps:** in a sale, window shoppers jump 10X, but far fewer people order. So scale only the Product/catalogue DB server.
- Looks like **microservice architecture**.
- Still partitioning: tables are divided across DB servers by application logic.

> 💡 **Added explanation:** this is often called functional partitioning. The data is split by feature (users, orders, products), not by rows.

> 💡 **Added explanation (diagram):** tables split across DB servers.
> ```mermaid
> flowchart LR
>   APP["Application"] --> U[("User DB server: user tables")] & O[("Order DB server: order tables")] & P[("Product DB server: product tables")]
> ```

## 5.6 Sharding

### Partitioning vs sharding

| | Partitioning (all of the above) | Sharding |
| --- | --- | --- |
| Idea | Divide data (columns, rows, ranges, or tables by feature) | One level up: same table's data spread across **multiple DB servers** |
| Example | Tables split by feature | One server holds range 1-100, another 101-200 |

### Example: orders by country

- Store a `countryId` in the orders table (the country of the order).
- Use it for hash-based partitioning on `countryId`.
- A group like Asia's orders goes to one DB server, so all of Asia hits only the Asia DB server.
- Few USA users order in India, so cross-continent calls drop.

> 💡 **Added explanation:** grouping orders by region like this is often called geo-based sharding.

### Example: Uber

- Flow: Client --> LB --> many app servers --> DB infrastructure (3 shards).
- Shard 1: Europe ride and booking writes. Shard 2: America. Shard 3: Asia.
- 3M records in total, 1M per shard.

> 💡 **Added explanation (diagram):** Uber with three shards.
> ```mermaid
> flowchart LR
>   C["Client"] --> LB["Load balancer"]
>   LB --> APP["Multiple application servers"]
>   APP --> S1[("Shard 1: Europe")] & S2[("Shard 2: America")] & S3[("Shard 3: Asia")]
> ```

**Problems** (a huge offer in Asia sends more traffic to Shard 3)

- **Scalability:** each shard runs on only one instance.
- **Availability:** that machine can crash, or the Asia data center or DB server can go down.

> 💡 **Added explanation:** a common fix is to give each shard replicas (a primary and standbys), so that another copy can take over if one machine crashes. See [5.8](#58-replication).

> ⚠️ **Check this:** the orders example says "hash-based partitioning on `countryId`" but puts all Asia orders on one server, which is grouping by region, not hashing. "We still have our problem here" does not say which problem.

> 💡 **Added explanation (remember it):** partitioning cuts the table, sharding also moves the cuts to different servers.

## 5.7 Scaling the Shards

- Every shard must scale well. Two ways:

| | Vertical | Horizontal |
| --- | --- | --- |
| What | Add computing resources | Many instances per shard, not one |
| Good | Handles scale | Give more instances to the busy shard and control cost |
| Bad | Upper limit | Hard: DBs are stateful (app servers were easy because stateless) |

- **The horizontal issue:** which instance of the shard gets the write?
  - Write to all of them: slow.
  - Keep them separate: consistency problems.
  - Example: payment written on instance 1, read from instance 2 gives an inconsistency.

> 💡 **Added explanation (diagram):** the consistency issue (the timing is only an illustration).
> ```mermaid
> sequenceDiagram
>   Client->>Instance1: Payment (write)
>   Client->>Instance2: Read the payment
>   Instance2-->>Client: Not there yet
>   Note over Instance1,Instance2: Instance 2 is not synced yet, so the data is inconsistent
> ```

## 5.8 Replication

**How to scale DBs horizontally?** Replication = exact copies of the data on all the important DB servers, fully synced and consistent.

### Example

- Shard 3 has DB 1 (Singapore), DB 2 (China) and DB 3 (Middle East).
- Middle East DB goes down, so its requests are redirected to Singapore.
- That works only if Singapore is properly replicated and synced. Otherwise it cannot host the Middle East traffic.

> 💡 **Added explanation (diagram):** redirecting when one DB is down.
> ```mermaid
> flowchart LR
>   ME["Middle East requests"] -. "DB 3 is down" .-> DB3[("DB 3: Middle East")]
>   ME --> DB1[("DB 1: Singapore, fully replicated")]
>   DB1 --- DB2[("DB 2: China")] & DB3
> ```

**The problem:** how to replicate properly over all three? A write to DB 1 must reach DB 2 and DB 3.

### Synchronous vs asynchronous

| | Synchronous | Asynchronous |
| --- | --- | --- |
| How | Write to DB 1, then write to DB 2 and DB 3. Respond only after all syncs finish | A **primary** server replicates to the secondaries |
| Benefit | **Extremely high consistency** | Less time per request |
| Problem | **Biggest issue: latency** | Consistency: secondaries may not have it yet, so reads are stale |
| Use for | Payments and transaction systems (not for highly available ones like Twitter) | |
| Extra | One of three fails: retry it | Open: primary fails? secondary fails? |

- Sync: nothing goes to the client until all three parallel writes finish.

> 💡 **Added explanation (diagram):** synchronous replication.
> ```mermaid
> sequenceDiagram
>   Client->>DB1: Write request
>   DB1->>DB2: Write
>   DB1->>DB3: Write
>   DB2-->>DB1: Done
>   DB3-->>DB1: Done
>   DB1-->>Client: Response, only after all the syncs are done
> ```

### Async setups

| | Master-slave | Multi-master | Masterless |
| --- | --- | --- | --- |
| Writes | To the one master | To any master | No notes yet |
| Reads | From the slaves | | |
| Fits | Read-heavy systems (about 75/25) | No-conflict cases like login | |
| Weak spot | Reads can be stale (async) | Same-row conflicts | |

#### Master-slave

- 1 master + 3 slaves (together a **cluster**).
- Writes hit the master. It later replicates to the slaves. Reads come from the slaves.
- For read-heavy systems, writes about 25% and reads 75%.
  - E-commerce: lots of window shopping in a sale, less buying.
  - Social media: reads beat writes.

> 💡 **Added explanation (diagram):** master-slave.
> ```mermaid
> flowchart LR
>   W["Write requests"] --> M[("Master")]
>   M -- "replicates later" --> S1[("Slave 1")] & S2[("Slave 2")] & S3[("Slave 3")]
>   S1 & S2 & S3 --> R["Read requests"]
> ```

**How does the master pass data to the slaves?**

| Method | How it works | Notes |
| --- | --- | --- |
| **Statement-based** (run queries directly) | Queries go to a log file, sent to the slaves, which read and execute them | Async. Write timestamp can differ and slaves get data later. DBs do this by default |
| **WAL** (Write-Ahead Log) | Log holds the set of changes, not the queries. Slaves get the log | MongoDB **Oplog**: <https://www.mongodb.com/docs/manual/core/replica-set-oplog/>. Atlas makes a 3-node replica set (the slaves) and routes requests by type. Many slaves: add a load balancer or read strategies: <https://www.mongodb.com/docs/manual/core/read-preference/> |
| **Row-based** (MySQL) | On a row change or add, record the whole row and copy it to the slaves as is | |

> 💡 **Added explanation:** statement-based replication re-runs the same SQL on each slave, which is why things like timestamps can differ. WAL-based replication copies the actual changes, so the slaves end up with the same data.

#### Multi-master

- Several masters. A write can go to any of them.
- Example: upload from the phone to iCloud and see it on the PC after a while.
- Writes spread over masters: better performance and scaling.
- **Disadvantage:** two users book the same recliner seat 1 of the same show. User 1 goes to M1, user 2 to M2, and both update the same row.
- No conflicts (e.g. login)? Multi-master is fine.
- **Conflict handling:** custom logic such as reconciliation after the transaction.
  - Double booking: manual reconcile, and one booking resolves it.
  - With a time difference, "first write wins" can work.

> 💡 **Added explanation:** multi-master needs conflict handling because two masters can accept different writes to the same row at the same time.

> 💡 **Added explanation (diagram):** the seat booking conflict.
> ```mermaid
> sequenceDiagram
>   User1->>M1: Book recliner seat 1
>   User2->>M2: Book recliner seat 1
>   M1-->>User1: Booked
>   M2-->>User2: Booked
>   Note over M1,M2: Same row updated on two masters, so a conflict needs reconciliation
> ```

> ⚠️ **Check this:** "What if the primary server fails? What if a secondary server fails?" has no answer yet. "Masterless architecture" has no notes. "Multi-master is good, like for login" is not explained. "Biggest issue: latency altogether" is kept as written.

> 💡 **Added explanation (remember it):** sync = safe but slow, async = fast but maybe stale.

---

## 5.9 Caching

### Why cache?

- Hot data (iPhone 17, TVs, hot-sale items) is asked for again and again, and costs the DB a lot (joins and similar).
- Instead of sending every request to the DB, keep it closer so it travels less. That is a **cache**, and it cuts DB load.
- A cache is small, so data is constantly added and removed.

> 💡 **Added explanation:** a cache keeps a copy of hot data in fast storage (usually memory), so repeated reads skip the DB.

### What gets removed?

- The rule for it is a **cache replacement policy**. Two named: **LRU** and **LFU**.

> 💡 **Added explanation:** LRU (Least Recently Used) removes the data that was not used for the longest time. LFU (Least Frequently Used) removes the data that was used the fewest times.

### Where the cache lives

- **Inside the app server.**
- **Separate cache server** (e.g. Redis): all app servers talk to it.
- Either way, decide which type of data goes in.

> 💡 **Added explanation (diagram):** a separate cache server shared by the app servers.
> ```mermaid
> flowchart LR
>   A1[App server 1] & A2[App server 2] --> C[(Redis cache server)]
>   A1 & A2 --> D[(Database)]
> ```

### Example: Slack channels

- Admin creates a new channel. Users see cached channel details for a while, then get the latest after a reload.

> ⚠️ **Check this:** the original reads unfinished ("Maybe all the users, after a delay, when we reload, we cache the details of the channel…"), so this is a best reading.

### Tools and levels

- Caching happens at many levels: React Query, ORM or ODM, and browser.
- Sometimes the cache must be **forcefully invalidated**.

> 💡 **Added explanation:** invalidating means removing or refreshing cached data when the original data changes, so users do not see stale data.

### Filling the cache: lazy vs eager

| | Lazy (on-demand) | Eager (preloading) |
| --- | --- | --- |
| How | Ask the cache. On a miss, fetch from the DB, then populate the cache | Load data we know will be hot beforehand |
| Best when | We don't know which data will be hit | We know which data will be hit |
| Benefit | - | More predictable performance |
| Example | | Mobile app pre-populating its cache. Social events during an election |

> 💡 **Added explanation (diagram):** lazy population, a cache miss and then a hit.
> ```mermaid
> sequenceDiagram
>   App->>Cache: Get data
>   Cache-->>App: Miss
>   App->>DB: Fetch data
>   DB-->>App: Data
>   App->>Cache: Populate cache
>   App->>Cache: Next request
>   Cache-->>App: Hit
> ```

### Overloaded cache server

- Under huge load the cache stops shielding the DB, which then takes all the traffic and may crash.
- Fix: scale the cache server vertically and horizontally.
- A cache is a data store too, so partition (shard) or replicate it.

### Caching infrastructure

- **Memcached** and **Redis**, both key-value stores.
- Redis also offers queueing, "location cache" and replication.

> ⚠️ **Check this:** "location cache" is unclear. Redis supports queues and geospatial data (location lookups), which may be what is meant.

### Indexing

- Indexes also speed up DB queries.
- **Geospatial indexes** (e.g. Redis geospatial indexes) work on coordinates: they let you … coordinates and search for them, and are built for finding …

> 💡 **Added explanation:** Redis geospatial indexes store coordinates (longitude and latitude) and find points near a location or within a radius.

> ⚠️ **Check this:** the Redis geospatial lines are unfinished (a missing word and a sentence that stops at "finding"). The notes also end with a stray line: "No, one database doesnt care for hte sposte". Both are kept as written.

> 💡 **Added explanation (remember it):** lazy = fetch on a miss, eager = fill it before the rush.

## 5.10 Choosing a Database and Transactions (Recap with Demos)

- We choose the database based on the application.
- There is no single database that can solve all problems.
- This section goes over the same ground as [2.7](#27-which-database-to-choose) and [2.8](#28-transactions), with a few extra examples and demos.

### Which DB to choose?

| If you have | Pick | Notes |
| --- | --- | --- |
| a team that already knows a DB | favour that DB | Making 10 devs learn a DB they know nothing about can cause a lot of timeline changes. So team knowledge can also decide the DB. |
| graph-like data (social media) | graph DB: **Neo4j**, **InfiniteGraph** | |
| unstructured (schema-less) data | **document** DB, e.g. **MongoDB** | Store it as documents. Example: an e-commerce app has many products, and some carry extra information. A mobile has fields that a TV or a washing machine does not. |
| **key-value** pairs (`userId` to connection IP) | **Redis**, **DynamoDB** | Redis can also be used for caching. |
| geolocation data | **geospatial** DB: **Redis** geospatial, **Firebase** geospatial | |
| relational data that is also structured | **RDBMS** | |
| transactional data | **RDBMS** | Payments, or any case where the queries must either happen completely or not at all (not "3 happened and 2 failed out of 5"). You never want wrong balances in bank accounts. Bookings must never have a duplicate booking. |
| files (images and other files) | **Blob storage** (Binary Large Object): **S3**, GCP blob storage | |

- Data that is **not** transactional: adding a like to a post.
- Different use cases need different storages, so we choose accordingly.

> 💡 **Added explanation:** Other common factors: relational DBs (PostgreSQL, MySQL) for structured data needing ACID transactions and joins; document/key-value stores (MongoDB, Redis, DynamoDB) for flexible schemas and simple fast lookups; wide-column stores (Cassandra) for very high write throughput.

> 💡 **Added explanation:** Document stores (MongoDB) suit flexible schemas: each document can have its own fields. Key-value stores (Redis, DynamoDB) give very fast lookups by key. The all-or-nothing behaviour of transactional data is called **atomicity** (the "A" in ACID).

### What is a transaction?

- A transaction is a sequence of operations executed as a single unit. Either all the operations go through or none of them do.
- There cannot be a partial completion stage.
- In DB terms:
  - All steps completed = **commit**.
  - Some completed and a few failed = the DB rolls back all the operations. This is called an **abort**.
- It is not only an RDBMS that supports transactions. Mongo and Redis also give some level of transaction support.
- A transaction is also easy to set up in an RDBMS: `START TRANSACTION`, then your steps, then `COMMIT`.

```sql
START TRANSACTION;
-- WRITE YOUR STEPS
COMMIT;
```

> 💡 **Added explanation:** A rollback undoes the steps that already ran, so the data returns to its state before the transaction started.

> ⚠️ **Check this:** the notes write `COMIT` (typo) in this snippet. The standard keyword is `COMMIT`. To abort and undo the steps instead, use `ROLLBACK`.

### Demo: the accounts table

```sql
CREATE DATABASE TransactionDemoDB;
USE TransactionDemoDB;

CREATE TABLE ACCOUNTS (
  BALANCE INT NOT NULL,
  ACCOUNT_ID INT PRIMARY KEY AUTO_INCREMENT,
  ACCOUNT_HOLDER VARCHAR(50) NOT NULL
);

DESC ACCOUNTS;
```

> 💡 **Added explanation:** `DESC ACCOUNTS;` shows the table's columns and types.

> ⚠️ **Check this:** the notes write `USER TransactionDemoDB`. In MySQL the command to select a database is `USE`, so it is corrected above.

### Demo: inserting and updating

```sql
INSERT INTO ACCOUNTS (ACCOUNT_HOLDER, BALANCE) VALUES ('ABC', 1000), ('XYZ', 2000);

SELECT * FROM ACCOUNTS;

START TRANSACTION;
UPDATE ACCOUNTS SET BALANCE = BALANCE + 200 WHERE ACCOUNT_HOLDER = 'ABC';
UPDATE ACCOUNTS SET BALANCE = BALANCE - 200 WHERE ACCOUNT_HOLDER = 'ABC';
COMMIT;
```

> ⚠️ **Check this:** both updates in the notes change account `ABC` (+200, then -200), so the net change is zero. A real transfer would credit one account and debit another.

> 💡 **Added explanation:** in a money transfer, the credit and the debit usually go to two different accounts, and both steps sit inside one `START TRANSACTION ... COMMIT` so they succeed or fail together.

### Demo: rollback

```sql
START TRANSACTION;
UPDATE ACCOUNTS SET BALANCE = BALANCE + 200 WHERE ACCOUNT_HOLDER = 'ABC';
ROLLBACK;
UPDATE ACCOUNTS SET BALANCE = BALANCE - 200 WHERE ACCOUNT_HOLDER = 'ABC';
COMMIT;
```

> 💡 **Added explanation:** `ROLLBACK` undoes the `+200` update and ends the transaction. The `-200` update then runs outside a transaction (auto-committed), so `ABC` ends up 200 lower, and the final `COMMIT` has nothing left to commit.

> 💡 **Added explanation (diagram):** what the rollback demo does to `ABC`'s balance.
>
> ```mermaid
> flowchart LR
>   S["START TRANSACTION"] --> U1["+200 on ABC"]
>   U1 --> R["ROLLBACK: the +200 is undone"]
>   R --> U2["-200 on ABC (auto-committed)"]
>   U2 --> E["ABC ends 200 lower"]
> ```

> 💡 **Added explanation (remember it):** transaction = all or nothing. Commit keeps it, abort or rollback undoes it.

---

# 6. AWS

> **Quick recap**
>
> - A **client** (any machine that can make a request) talks to a **server**, which is software that processes requests and sends a response.
> - Servers must run somewhere. Personal laptops cannot match the scale of an app like Zomato.
> - Instead we rent machines from **cloud providers** (Azure, AWS, GCP). The **cloud** means data centers somewhere on earth, and you pay to rent them.

## 6.1 Cloud Computing

### Client and server

- Take Zomato. The **client** is any machine capable of making a request. This is where the end user interacts.
- When you add something to the cart, the client talks to a **server**. The server collects and processes the requests and returns the response.
- A server is also just a piece of software running on a machine.

### Where do servers run?

- Where are these servers deployed? They are software, so where do we run them?
- Personal laptops are not at the scale of Zomato.
- A personal laptop has a logical limit. Even if it could cope, it would have to run 24\*7 because of the servers.

> 💡 **Added explanation:** The answer to where servers run is the cloud: instead of owning machines, we rent computing power (servers, storage, databases) from a provider like AWS over the internet and pay for what we use.

### Renting machines: cloud providers

- What if you rent some machines, and those rented machines...
- Companies like **Azure**, **AWS** and **GCP** rent those machines to you. They are called **cloud providers**.
- The **cloud**, also known as **data centers**, is made of remote places somewhere on earth. You rent them and pay some money.

> ⚠️ **Check this:** the first point stops mid-sentence ("those rented machines"). It probably ends with: ...run your servers, so you don't have to own the hardware.

> 💡 **Added explanation (diagram):** where the servers run.
>
> ```mermaid
> flowchart LR
>   C["Client (any machine making a request)"] --> S["Server (software)"]
>   S --> M["Rented machine in a data center"]
>   M --> P["Cloud provider: AWS, Azure, GCP"]
> ```

> 💡 **Added explanation (remember it):** do not buy the machines, rent them from a cloud provider.

---

# Cheat Sheet

The key facts of each section on one page.

**1. Introduction**

- Functional = features (Uber: start/end, payment, price; wallet: load via CC/DC, balance, history, pay user). Non-functional = behavior. PRD comes from functional requirements.
- Uptime per year: 99% = 3.65 days, 99.9% = 8.7 hrs, 99.99% = 52 min, 99.999% = 5.26 min, 99.9999% = 31.5 sec.
- Vertical = bigger machine (limit, costly). Horizontal = more instances plus LB (Nginx, AWS ELB); ELB is a SPOF, so add a secondary.
- Sudden spike (Hotstar, Diljit tickets) = warm instances. Gradual (Diwali) = auto scaling, takes a couple of minutes.
- DNS records: Type, Name, Value. A = IPv4 (32-bit), AAAA = IPv6 (128-bit), CNAME = alias, MX = mail. Tree: Root, TLD, Domain, Hostname.
- Browser asks resolver recursively; resolver asks Root, TLD, name server iteratively. Caches: browser, OS, resolver (LRU, LFU).
- Rate limit flow: Client, API Gateway, Usage Plan, Rate Limit, then Allow (backend) or Deny (throttle). Example 500 req/min. Strategies: fixed window, leaky bucket, token bucket, quotas (1000/month).
- Latency = response time; throughput = completed requests / time. Plane = low latency, train = high throughput.
- Tests: load, spike, stress, soak (about 1 hour in the demo), tool k6, P95 = 95th percentile. Application LB in 99% of cases.

**2. DBMS**

- RDBMS (MySQL, PGSQL, MSSQL): tables, SQL standard plus own flavour, ACID. NoSQL is the other family.
- `LIMIT n OFFSET m` for pagination. `TRUNCATE` over `DELETE` to clear a table. `NOT NULL` and foreign keys keep data valid.
- Joins: inner = intersection, right join keeps all posts, full outer is not in MySQL.
- N:M relationships need a third mapping table (e.g. `Problems_tags`, physician-patient).
- DB choice: graph = Neo4j, key-value = Redis/DynamoDB, geo = Redis/Firebase geospatial, bookings/transactions = RDBMS, files = blob (S3).
- Transaction: `START TRANSACTION` ... `COMMIT`. All steps done = commit, partial = ABORT and rollback.
- ACID: Atomicity (log-based recovery), Consistency, Isolation, Durability (survives a crash).
- Isolation levels: Read Uncommitted (all problems), Read Committed (no dirty reads), Repeatable Read (phantom only), Serializable (none, slow).
- Pessimistic lock = `SELECT ... FOR UPDATE`, risk of deadlock. Optimistic lock = version number +1, no lock, faster.
- Redis lock: serialized `SET`, TTL 30s auto-releases an unconfirmed room, no DB locking.

**3. Understanding Scalability**

- Scalability = handle more traffic in memory and latency. Patterns differ: LeetCode contests, Stranger Things finale, UPI (quiet at night), IPL/Dream11, Hotstar.
- Vertical = better machine, has a limit. Horizontal = e.g. 10 machines, no limit.
- Hotstar skipped auto scaling (AWS may not give 200 machines in time, 16M to 25M) and used pre-prepared warm instances.
- Test ahead: spike, chaos, stress testing.
- Availability SLA = uptime / (uptime + downtime).
- LeetCode: 3K-5K users (peak 10K) to 100K target in 2 weeks. Stack: MySQL 5.6 RDS, Rails on EC2 + ELB, Docker, Redis + Sidekiq, S3.
- Fixes: N+1 queries, indexes, random start spread (3:00 to 3:05), Redis bulk writes every 10s, Locust warm-up before 3 PM, MySQL `m5.16xlarge`.
- Result: ready for 150K, 75K took it, about 1M submissions, under 150ms, errors under 0.01%.

**4. REST APIs**

- **API** = contract: how to communicate, input/output, success/error. Keep it platform independent and easy to evolve.
- Ways to make APIs: **REST**, **GraphQL**, **RPC** (also SOAP).
- **REST** = recommendations, protocol independent, usually HTTP/HTTPS + JSON. Design around **resources with unique IDs**.
- GET = fetch, POST = create, PUT = update, DELETE = delete. **Plural** URLs: `/customers/1`, `/customers/:customerId/orders/:orderId`.
- **Query params** (`?a=1&b=2`) filter or sort. **Versioning** via `/v1/...` or a header.
- REST weakness: **not type safe** (`roll_number: "23"`), so validate manually.
- **RPC** = creator defines functions, consumer just calls them. **gRPC** = Google, protocol buffers, type safe, much faster (binary, latest HTTP vs HTTP 1.1), small learning curve. **tRPC** = TypeScript.
- **GraphQL** = single `/graphql` URL over HTTP, client asks only for the fields it wants.

**5. Databases at Scale**

- DB server can be the bottleneck too (GitHub: auto-increment int ID hit its cap). Stateful = DB inside the app server (hash-based LB, one user to one server). Stateless = DB outside.
- Vertical scaling: upper limit, repeated M1 to M2 migration, still a SPOF. RDS = AWS-hosted DB.
- Partitioning: 100M records cut to 1/100 for faster search. Column-based, row-based, range (separate MySQL files, faster indexes).
- Tables across DB servers (user, order, product) is like microservices. In a sale, scale the Product DB.
- Sharding = same table across multiple DB servers (e.g. Uber: Europe, America, Asia, 1M records each). Problems: scalability and availability.
- Horizontal scaling of a shard breaks consistency (payment on instance 1, read on instance 2). DBs are stateful.
- Replication: sync = very consistent but slow (payments). Async = fast but stale reads (Twitter-like).
- Master-slave: writes to master, reads from slaves, about 75/25 read-heavy. Replication by statement, WAL (MongoDB Oplog) or row (MySQL).
- Multi-master: any master takes writes. Conflicts on the same row (seat booking), so reconcile or "first write wins". Masterless has no notes.
- Cache: LRU or LFU replacement. Lazy (unknown hot data) vs eager (known). Redis and Memcached, both key-value. Scale, shard or replicate the cache.
- Choose the DB by use case and team knowledge: graph = Neo4j, document = MongoDB (schema-less), key-value = Redis/DynamoDB, geo = Redis/Firebase, RDBMS = structured and transactional (payments, no duplicate bookings), blob = S3. A like on a post is not transactional.
- Transaction = all or nothing: commit if all steps pass, abort (rollback) if any fails. Mongo and Redis offer some transaction support too.

**6. AWS**

- Client makes the request, server (software) processes it. Servers need machines at Zomato scale, so rent them from cloud providers (Azure, AWS, GCP). Cloud = data centers, you pay to rent.

---

# Notes to Double Check

These are the places in your notes that look unfinished, unclear or possibly wrong. They are also marked in the sections above.

**1. Introduction**

- Auto scaling: "When it reaches 60" (60 of what?) and a lone "ELB" bullet.
- DNS: "Root - Main directory for the main" looks unfinished. Section numbering jumps from 1 to 3.
- Latency: "Geographic load balancing" and "Least connections" sit under "Reasons for latency". The ALB vs NLB difference is not explained.

**2. DBMS**

- The `USERS` table has no `PASSWORD` column, but the inserts use it. "Insert multiple" uses empty `()` placeholders.
- Pagination: "starting from the 3rd row" with `OFFSET 4`.
- `COMMENTS` table: `USER_ID` has no datatype. "filtering the things out depending" ends without saying what on.
- Relationships: nothing under **N:1**, and **N:M** stops at "The third table is basically".
- "Which database to choose" ends with a lone "SQL".
- Read Committed: "will never see an uncommitted" is unfinished.

**3. Understanding Scalability**

- "During any LeetCode contest as well, the traffic" is unfinished.
- "From 16M to 25M" does not say what is counted.
- "There might be a query pattern" is unfinished.

**4. REST APIs**

- "Platform independence" (1% chance), "Service evolution" (ends at "probably we have to enhance"), and the **Note** sentence.
- DELETE: "Probably associating some resource".
- URL typos or oddities: `mykar` vs `mykart`, and `/v1/customers/customers/...`.
- "If you want to send the data in the resource which is not directly related to the resource" is unfinished.
- gRPC: "we don't send the data via protocol buffer" looks like the opposite of what is meant. "gRPC is relatively new, that's why" is unfinished.

**5. Databases at Scale**

- Stateful: "DB instances inside the application server" vs the example about an ML model inside the application server.
- "1. Arranging the data properly" has no item 2, and the "DB sharding" heading does not explain sharding itself yet.
- Partitioning: "12:10" in the row-based example, "We actually take the data and put that into the column", and the unfinished "read from multiple…".
- Hands-on partitioning SQL: `{ }` instead of `( )`, a missing comma after `status VARCHAR(50)`, `bookin_date` vs `booking_date`, no commas between partitions, and `bokings` vs `bookings`.
- Sharding: "hash-based partitioning on `countryId`" but all Asia orders go to one server (that is grouping by region). "We still have our problem here" does not say which problem.
- Replication: "What if the primary server fails? What if a secondary server fails?" has no answer yet. "Masterless architecture" has no notes. "Multi-master is good, like for login" is not explained.
- Caching: the Slack channel example ("Maybe all the users, after a delay, when we reload, we cache…") is unfinished. "Redis also gives queueing and location cache" is unclear. The Redis geospatial index lines are unfinished. The note ends with a stray line, "No, one database doesnt care for hte sposte".
- Choosing a DB / transactions (5.10): the SQL has `COMIT` and `USER TransactionDemoDB` (should be `COMMIT` and `USE`). Both demo updates change account `ABC` (+200, then -200), so the net change is zero.

**6. AWS**

- "What if you rent some machines, and those rented machines" is unfinished.
- "It should be running 24\*7 because of the servers" is unclear.

---

# Glossary

| Term                      | Meaning                                                                                           |
| ------------------------- | ------------------------------------------------------------------------------------------------- |
| **PRD**                   | Product Requirements Document, made from the functional requirements                              |
| **Uptime**                | The time a system is up and running                                                               |
| **SPOF**                  | Single Point of Failure, for example a single load balancer                                       |
| **LB / ELB**              | Load balancer / AWS Elastic Load Balancer                                                         |
| **Warm instances**        | Servers kept ready in advance so spikes don't wait for boot-up                                    |
| **DNS**                   | Domain Name System, the internet phone book mapping names to IPs                                  |
| **TLD**                   | Top Level Domain, for example `.com`, `.io`                                                       |
| **CNAME / A / AAAA / MX** | DNS record types (alias / IPv4 / IPv6 / mail servers)                                             |
| **Rate limiting**         | Limiting how many requests a client can send in a time window                                     |
| **Latency**               | End-to-end wait time (response time) for a request                                                |
| **Throughput**            | Number of completed requests per unit of time                                                     |
| **P95**                   | 95th percentile of the response times                                                             |
| **RDBMS**                 | Relational Database Management System (MySQL, PGSQL, MSSQL)                                       |
| **Primary key**           | A unique identifier column that can never be duplicated                                           |
| **Foreign key**           | A column that points to a row in another table and is checked against it                          |
| **Constraint**            | A rule on a table, such as `NOT NULL`, `UNIQUE` or a foreign key                                  |
| **Transaction**           | A group of steps that either all complete (commit) or all roll back (abort)                       |
| **ACID**                  | Atomicity, Consistency, Isolation, Durability                                                     |
| **Dirty read**            | Reading a row changed by another transaction that is not yet committed                            |
| **Non-repeatable read**   | Reading a row twice and getting different values because another transaction committed in between |
| **Phantom read**          | A repeated read that sees new or missing rows (still possible in Repeatable Read)                 |
| **Deadlock**              | Two transactions each holding a lock the other needs, so neither can proceed                      |
| **Pessimistic locking**   | Lock the row first (`SELECT ... FOR UPDATE`)                                                      |
| **Optimistic locking**    | No lock, use a version number and roll back on mismatch                                           |
| **TTL**                   | Time To Live, how long a Redis record stays before it is evicted automatically                    |
| **N+1 query**             | One query for the list, then one extra query for each item in it                                  |
| **Cold start**            | The time a system needs to warm up (connections, Redis, infra) before it is fast                  |
| **API**                   | Application Programming Interface, a contract for how other systems talk to your software         |
| **REST**                  | Representational State Transfer, a set of recommendations for designing APIs                      |
| **RPC / gRPC / tRPC**     | Remote Procedure Call / Google's RPC framework / RPC technology for TypeScript                    |
| **Protocol buffers**      | Light, binary message format used by gRPC                                                         |
| **GraphQL**               | The client requests only the fields it wants through a single `/graphql` URL                      |
| **SOAP**                  | Simple Object Access Protocol, another way to make APIs                                           |
| **Stateful**              | The DB lives inside the application server, and each user is routed to the same server            |
| **Stateless**             | The DB lives outside the application servers                                                      |
| **Hash-based LB**         | A load balancer that always routes the same user to the same server                               |
| **AWS RDS**               | AWS service that gives you a database server with the complete DB hosted                          |
| **Partitioning**          | Dividing the data so a search covers less data (column-based, row-based, range)                   |
| **Range partitioning**    | Splitting rows into partitions by ranges, for example the first 1000 records in partition 1       |
| **Functional partitioning** | Splitting tables across DB servers by feature (users, orders, products)                         |
| **Sharding**              | Partitioning where the data of the same table is distributed among multiple DB servers            |
| **Replication**           | Keeping exact copies of the data on several DB servers                                            |
| **Synchronous replication** | The write is copied to all the DBs before the client gets a response (high consistency, slow)   |
| **Asynchronous replication** | A primary copies the data to the secondaries later (fast, but reads can be stale)              |
| **Master-slave**          | One master takes the writes and replicates to slaves that serve the reads                         |
| **Multi-master**          | Several masters can take writes, so conflicts need reconciliation                                 |
| **WAL**                   | Write-Ahead Log, a log of the data changes that is sent to the slaves                             |
| **Stale data**            | Old data read from a replica that was not synced yet                                              |
| **Cache** | A small, fast store that keeps copies of hot data so requests skip the DB |
| **LRU** | Least Recently Used, a replacement policy that removes the data not used for the longest time |
| **LFU** | Least Frequently Used, a replacement policy that removes the data used the fewest times |
| **Cache invalidation** | Removing or refreshing cached data when the original data changes |
| **Lazy population** | The cache is filled on demand: a miss fetches from the DB and then populates the cache |
| **Eager population** | Known hot data is loaded into the cache ahead of time (preloading) |
| **Redis / Memcached** | Key-value stores commonly used as cache servers |
| **Geospatial index** | An index over coordinates so a search can find nearby locations |
| **Commit** | The step that keeps all the changes of a transaction once every step has completed |
| **Abort / rollback** | The DB undoes all the steps of a transaction when some of them fail |
| **Blob storage** | Storage for files such as images, kept as binary large objects (S3, GCP blob storage) |
| **Document DB** | A database that stores schema-less data as documents (MongoDB) |
| **Server** | A piece of software that collects and processes requests and returns the response |
| **Cloud provider** | A company that rents machines to you (Azure, AWS, GCP) |
| **Cloud / data center** | Remote places on earth where the rented machines live |
