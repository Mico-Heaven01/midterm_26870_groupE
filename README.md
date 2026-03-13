# Word Counter API (Spring Boot + PostgreSQL)

This project is a Spring Boot RESTful application that analyzes text (word/character/sentence/paragraph counts), stores results in PostgreSQL, and demonstrates Spring Data JPA features such as layered architecture, entity relationships, sorting, pagination, and existence checks.

## Tech stack

- **Java**: 17
- **Spring Boot**: 4.0.2
- **Spring Web MVC**: REST endpoints
- **Spring Data JPA (Hibernate)**: persistence + relationships
- **PostgreSQL**: database (`spring.jpa.hibernate.ddl-auto=update`)

## AUTHOR; MICO HEAVEN ID: 26870


## How to run

1. Create a PostgreSQL database (default configured):
   - DB: `wordcounterdb`
   - Port: `5432`
2. Configure credentials (defaults are provided via environment variable fallbacks):
   - `DB_USERNAME` (default: `postgres`)
   - `DB_PASSWORD` (default: `postgres`)
3. Start the application:

```bash
mvn spring-boot:run
```

The server runs on **port `8081`** (see `src/main/resources/application.properties`).

---

## Requirements explanation (Q1 → Q8)

### 1) Entity Relationship Diagram (ERD) — **at least 5 tables**

This project contains **6 tables/entities** in `src/main/java/auca/ac/rw/wordCounter/domain/`:

- `Location` → table `locations`
- `User` → table `users`
- `TextDocument` → table `text_documents`
- `AnalysisResult` → table `analysis_results`
- `Word` → table `words`
- `WordFrequency` → table `word_frequencies`

#### ERD (logical view)

```mermaid
erDiagram
  LOCATION ||--o{ LOCATION : "parent_id (hierarchy)"
  LOCATION ||--o{ USER : "users.location_id"

  USER ||--o{ TEXT_DOCUMENT : "text_documents.user_id"
  TEXT_DOCUMENT ||--|| ANALYSIS_RESULT : "analysis_results.text_id (unique logical link)"

  TEXT_DOCUMENT ||--o{ WORD_FREQUENCY : "word_frequencies.text_id"
  WORD ||--o{ WORD_FREQUENCY : "word_frequencies.word_id"
```

#### Relationship logic (what it means)

- **Location hierarchy (self-relationship)**:
  - `Location.parent` is a `@ManyToOne` referencing another `Location` via `parent_id`.
  - `Location.children` is a `@OneToMany(mappedBy="parent")`.
  - This models a Rwanda-like administrative structure: `PROVINCE → DISTRICT → SECTOR → CELL → VILLAGE` (see `ELocationType`).
- **Location → Users (One-to-Many)**:
  - Each `User` belongs to **one** `Location` (`users.location_id`).
  - A `Location` can have **many** users.
- **User → TextDocument (One-to-Many)**:
  - Each `TextDocument` belongs to **one** `User` (`text_documents.user_id`).
  - A `User` can submit **many** text documents.
- **TextDocument → AnalysisResult (One-to-One)**:
  - Each analyzed document produces exactly **one** `AnalysisResult`.
  - The foreign key is stored in `analysis_results.text_id`.
- **TextDocument ↔ Word (Many-to-Many via join table/entity)**:
  - A document contains many words; a word can appear in many documents.
  - This is implemented using an explicit join entity `WordFrequency` (table `word_frequencies`) which holds:
    - `text_id` (FK → `text_documents`)
    - `word_id` (FK → `words`)
    - `frequency_count` (extra attribute)

#### ERD

<img width="760" height="526" alt="image" src="https://github.com/user-attachments/assets/e2f205ab-b396-42e0-9786-12c8c2a010b9" />


---

### 2) Implementation of **saving Location** (storage + relationships)

#### Endpoint

- `POST /api/locations/save`
  - Body: a `Location` JSON
  - Optional query param: `parentId` (UUID string)

#### How it is stored

1. The controller `LocationController` delegates to `LocationService.saveChildLocation(location, parentId)`.
2. In `LocationService.saveChildLocation`:
   - If `parentId` is provided:
     - it is parsed as `UUID`
     - the parent `Location` is loaded via `locationRepository.findById(...)`
     - the relationship is set with `location.setParent(parentLocation)`
   - If `parentId` is not provided:
     - only `PROVINCE` is allowed to be parentless
     - non-province locations must have a parent, otherwise the service returns a validation message
3. Before saving, it enforces uniqueness using:
   - `locationRepository.existsByCode(location.getCode())`
4. Finally, it persists using:
   - `locationRepository.save(location)`

**Relationship handling**: the `parent_id` FK is persisted because the `Location` entity has `@ManyToOne @JoinColumn(name="parent_id")`.

#### Screenshot placeholder (Q2)

## Controller endpoint:

<img width="888" height="667" alt="image" src="https://github.com/user-attachments/assets/96d35052-864b-4dca-97a4-d3a4f43d3d2f" />

## Service logic (validation + parent relationship + save + existsBy):

<img width="869" height="709" alt="image" src="https://github.com/user-attachments/assets/c3d0c2bb-2e63-41d1-b455-bd578c077fad" />

## Parent FK mapping (relationship proof):

<img width="350" height="78" alt="image" src="https://github.com/user-attachments/assets/3cb1fcd5-eee3-45e9-bfd9-7e3d8bfcd1e7" />





---

### 3) Sorting + Pagination implementation (and why it improves performance)

Sorting and pagination are implemented for retrieving `TextDocument` records.

#### Endpoint

- `GET /api/analysis/documents`
  - Query params:
    - `page` (default `0`)
    - `size` (default `10`)
    - `sortBy` (default `submittedAt`)
    - `direction` (default `desc`)

#### How sorting is implemented

In `TextAnalysisService.getAllDocuments(page, size, sortBy, direction)`:

- A `Sort` object is built:
  - descending when `direction=desc`
  - ascending otherwise
- A `Pageable` is built with `PageRequest.of(page, size, sort)`
- Data is fetched from the database using:
  - `textDocumentRepository.findAll(pageable)` (returns a `Page<TextDocument>`)

This uses Spring Data JPA’s database-level `ORDER BY`, not in-memory sorting.

#### How pagination works (performance benefit)

Pagination returns only a **subset** of rows per request (e.g., 10 documents at a time), rather than loading the entire dataset.

- **Performance benefits**:
  - Less DB work per request (bounded rows).
  - Less network payload.
  - Less memory usage in the application.
  - Enables stable UI/API consumption with `Page` metadata (total elements, total pages, etc.).

#### API endpoint with page/size/sortBy/direction:

<img width="670" height="201" alt="image" src="https://github.com/user-attachments/assets/47084ad8-563e-4b7c-b77f-526e5f6c69c8" />

#### Implementation (Sort + Pageable + PageRequest):

<img width="506" height="88" alt="image" src="https://github.com/user-attachments/assets/da1b1a27-caaf-4938-a749-2144e74a19b9" />

#### Repository support:

<img width="705" height="449" alt="image" src="https://github.com/user-attachments/assets/2708e30d-c1f5-45fe-ab0d-b827f224f2a6" />

---

### 4) Many-to-Many relationship implementation (join table and mapping)

The many-to-many relationship is **TextDocument ↔ Word**, implemented through an explicit join entity:

- Join entity/table: `WordFrequency` (`word_frequencies`)
- Foreign keys:
  - `word_frequencies.text_id` → `text_documents.text_id`
  - `word_frequencies.word_id` → `words.word_id`
- Extra column:
  - `frequency_count` (stores how many times the word appeared in the document)

#### How it is mapped in JPA

- In `WordFrequency`:
  - `@ManyToOne @JoinColumn(name="text_id") private TextDocument textDocument;`
  - `@ManyToOne @JoinColumn(name="word_id") private Word word;`
- In `TextDocument`:
  - `@OneToMany(mappedBy="textDocument") private List<WordFrequency> wordFrequencies;`
- In `Word`:
  - `@OneToMany(mappedBy="word") private List<WordFrequency> wordFrequencies;`

#### Where it is populated

In `TextAnalysisService.analyzeText(...)`:

1. It computes a word → count map (`calculateWordFrequency`).
2. For each word:
   - loads or creates a `Word` (`wordRepository.findByWordText(...)`, else `save`)
   - creates `WordFrequency` with `textDocument`, `word`, and `frequencyCount`
   - persists with `wordFrequencyRepository.save(...)`

#### Join entity: 

<img width="433" height="207" alt="image" src="https://github.com/user-attachments/assets/97028d04-dd68-4b35-b28b-fcc28a3c6a15" />

### Back-references:
TextDocument.java screenshot

<img width="390" height="62" alt="image" src="https://github.com/user-attachments/assets/d8bf51ce-f824-4ffa-b5c7-bc4b12b5ad16" />

Word.java screenshot

<img width="413" height="64" alt="image" src="https://github.com/user-attachments/assets/06e606d2-0736-47bd-916d-cf927c9759ee" />


### Where join rows are created: 

<img width="647" height="341" alt="image" src="https://github.com/user-attachments/assets/ffb75d7f-4dcb-45f5-a8c7-38305a310e96" />

---

### 5) One-to-Many relationship implementation (mapping + foreign key)

Example: **User → TextDocument**

- In `TextDocument`:
  - `@ManyToOne`
  - `@JoinColumn(name="user_id", nullable=false)`
- In `User`:
  - `@OneToMany(mappedBy="user")`

This creates/uses the foreign key **`text_documents.user_id`** pointing to `users.user_id`.

Another One-to-Many is **Location → User** (FK `users.location_id`) and **Location → Location (children)** (FK `locations.parent_id`).

#### Screenshot 

<img width="660" height="806" alt="image" src="https://github.com/user-attachments/assets/ab05ebd6-85dd-4e2a-afca-fc295bed0467" />


---

### 6) One-to-One relationship implementation (how entities are connected)

Relationship: **TextDocument ↔ AnalysisResult**

- In `AnalysisResult` (owning side):
  - `@OneToOne`
  - `@JoinColumn(name="text_id", nullable=false)`
- In `TextDocument` (inverse side):
  - `@OneToOne(mappedBy="textDocument")`

How it works in the app:

- `TextAnalysisService.analyzeText(...)` saves a `TextDocument`
- then creates and saves an `AnalysisResult` with `analysisResult.setTextDocument(textDocument)`
- the `analysis_results.text_id` FK connects the two

#### Screenshot 

<img width="747" height="804" alt="image" src="https://github.com/user-attachments/assets/b362ea28-fa88-44c0-b817-a79bb4680c4b" />

<img width="632" height="738" alt="image" src="https://github.com/user-attachments/assets/9880b0b5-f01f-4dbc-9ea2-58a37e5e4ebc" />



---

### 7) Implementation of `existsBy()` method (existence checking in Spring Data JPA)

Spring Data JPA generates SQL for methods that follow naming conventions like `existsBy...`.
This project uses several:

- `LocationRepository.existsByCode(String code)`
  - used in `LocationService.saveChildLocation(...)` to prevent duplicate `Location.code`
- `UserRepository.existsByEmail(String email)`
  - used in `UserService.saveUser(...)` to prevent duplicate user emails
- `WordRepository.existsByWordText(String wordText)` (available)
  - the analysis flow primarily uses `findByWordText(...)` and creates when missing

Conceptually, `existsByX(...)` runs an efficient existence query (commonly implemented by the provider as a `SELECT ... WHERE ... LIMIT 1` / `SELECT COUNT` check), returning `true`/`false` without loading full entity data.

#### Screenshot 
<img width="649" height="448" alt="image" src="https://github.com/user-attachments/assets/be5d5d36-d0fb-40c8-b091-d417f329da7e" />

---

### 8) Retrieve all users from a given province using **province code OR province name**

#### Endpoints

- `GET /api/users/byProvinceCode?provinceCode=...`
- `GET /api/users/byProvinceName?provinceName=...`

#### Query logic and repository method used

1. **Resolve the Province location**:
   - `LocationService.getProvinceByCode(code)` → `LocationRepository.findProvinceByCode(...)`
   - `LocationService.getProvinceByName(name)` → `LocationRepository.findProvinceByName(...)`
   - Both repository methods use JPQL filters ensuring `l.type = 'PROVINCE'`.

2. **Retrieve all descendant locations (district → ... → village) and users in that tree**:
   - `UserService.retrieveUsersByProvinceCode/Name(...)` calls:
     - `userRepository.findUsersByProvinceViaHierarchy(province.getId())`
   - This uses a **native recursive CTE**:
     - Starts from the province id
     - Recursively walks `locations.parent_id`
     - Returns users whose `users.location_id` is inside the computed hierarchy set

This approach guarantees that users attached anywhere under a province (including villages) can be returned by following the stored `Location.parent_id` hierarchy.

<img width="571" height="759" alt="image" src="https://github.com/user-attachments/assets/c23051f5-3851-4c35-bf8c-48790220b048" />


---

## API quick reference

### Location

- `POST /api/locations/save?parentId=<uuid?>`

### Users

- `POST /api/users/save`
- `GET /api/users/byProvinceCode?provinceCode=<code>`
- `GET /api/users/byProvinceName?provinceName=<name>`

### Text analysis

- `POST /api/analysis/analyze?userId=<uuid>&title=<title>&content=<text>`
- `GET /api/analysis/documents/byUser?identifier=<emailOrName>`
- `GET /api/analysis/documents?page=0&size=10&sortBy=submittedAt&direction=desc`

