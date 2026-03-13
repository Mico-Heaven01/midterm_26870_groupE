# Entity Relationship Diagram (ERD)
## Word Counter API Project

---

## Visual ERD Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         WORD COUNTER API - ERD                              │
└─────────────────────────────────────────────────────────────────────────────┘

┌──────────────────────────┐
│      LOCATIONS           │
│──────────────────────────│
│ PK: location_id (UUID)   │
│     code (UNIQUE)        │
│     name                 │
│     type (ENUM)          │
│ FK: parent_id ────┐      │
└──────────────────────────┘
         │                 │
         │ Self-Reference  │
         │ (Hierarchy)     │
         └─────────────────┘
         │
         │ 1
         │
         │ Many
         ▼
┌──────────────────────────┐
│        USERS             │
│──────────────────────────│
│ PK: user_id (UUID)       │
│     email (UNIQUE)       │
│     name                 │
│     created_at           │
│ FK: location_id          │◄────── Must be VILLAGE type
└──────────────────────────┘
         │
         │ 1
         │
         │ Many
         ▼
┌──────────────────────────┐
│    TEXT_DOCUMENTS        │
│──────────────────────────│
│ PK: text_id (UUID)       │
│     title                │
│     content (TEXT)       │
│     submitted_at         │
│ FK: user_id              │
└──────────────────────────┘
         │                 │
         │ 1               │ 1
         │                 │
         │ 1               │ Many
         ▼                 ▼
┌──────────────────────┐  ┌──────────────────────────┐
│  ANALYSIS_RESULTS    │  │   WORD_FREQUENCIES       │
│──────────────────────│  │──────────────────────────│
│ PK: analysis_id      │  │ PK: frequency_id (UUID)  │
│     word_count       │  │ FK: text_id              │
│     character_count  │  │ FK: word_id              │
│     sentence_count   │  │     frequency_count      │
│     paragraph_count  │  └──────────────────────────┘
│     analysis_date    │           │
│ FK: text_id (UNIQUE) │           │ Many
└──────────────────────┘           │
                                   │ 1
                                   ▼
                          ┌──────────────────────────┐
                          │        WORDS             │
                          │──────────────────────────│
                          │ PK: word_id (UUID)       │
                          │     word_text (UNIQUE)   │
                          └──────────────────────────┘
```

---

## Detailed Entity Descriptions

### 1. **LOCATIONS** (Self-Referencing Hierarchy)
**Purpose**: Stores Rwanda's administrative divisions in a hierarchical structure.

**Columns:**
- `location_id` (UUID, PK) - Primary key
- `code` (VARCHAR, UNIQUE) - Unique location code
- `name` (VARCHAR) - Location name
- `type` (ENUM) - Location type: PROVINCE, DISTRICT, SECTOR, CELL, VILLAGE
- `parent_id` (UUID, FK) - References locations.location_id (self-reference)

**Relationships:**
- **Self-Referencing (1:Many)**: One location can have many child locations
- **One-to-Many with Users**: One location (village) can have many users

**Business Rules:**
- PROVINCE type has no parent (parent_id = NULL)
- All other types must have a parent
- Code must be unique across all locations

---

### 2. **USERS**
**Purpose**: Stores user information with location assignment.

**Columns:**
- `user_id` (UUID, PK) - Primary key
- `email` (VARCHAR, UNIQUE) - User email (unique constraint)
- `name` (VARCHAR) - User full name
- `created_at` (TIMESTAMP) - Account creation timestamp
- `location_id` (UUID, FK) - References locations.location_id

**Relationships:**
- **Many-to-One with Location**: Many users belong to one location
- **One-to-Many with TextDocuments**: One user can submit many documents

**Business Rules:**
- Email must be unique
- User must be assigned to a VILLAGE type location only
- Cannot be null location

---

### 3. **TEXT_DOCUMENTS**
**Purpose**: Stores text content submitted by users for analysis.

**Columns:**
- `text_id` (UUID, PK) - Primary key
- `title` (VARCHAR) - Document title
- `content` (TEXT) - Full text content
- `submitted_at` (TIMESTAMP) - Submission timestamp
- `user_id` (UUID, FK) - References users.user_id

**Relationships:**
- **Many-to-One with User**: Many documents belong to one user
- **One-to-One with AnalysisResult**: Each document has one analysis result
- **One-to-Many with WordFrequencies**: One document has many word frequencies
- **Many-to-Many with Words** (via WordFrequencies): Documents contain many words

**Business Rules:**
- Must belong to a user
- Content stored as TEXT type for large content

---

### 4. **ANALYSIS_RESULTS**
**Purpose**: Stores statistical analysis results for each document.

**Columns:**
- `analysis_id` (UUID, PK) - Primary key
- `word_count` (INTEGER) - Total words in document
- `character_count` (INTEGER) - Total characters
- `sentence_count` (INTEGER) - Total sentences
- `paragraph_count` (INTEGER) - Total paragraphs
- `analysis_date` (TIMESTAMP) - When analysis was performed
- `text_id` (UUID, FK, UNIQUE) - References text_documents.text_id

**Relationships:**
- **One-to-One with TextDocument**: Each analysis belongs to exactly one document

**Business Rules:**
- text_id must be unique (one analysis per document)
- Cannot be null text_id

---

### 5. **WORDS** (Dictionary Table)
**Purpose**: Stores unique words to avoid duplication across documents.

**Columns:**
- `word_id` (UUID, PK) - Primary key
- `word_text` (VARCHAR, UNIQUE) - The actual word (unique constraint)

**Relationships:**
- **One-to-Many with WordFrequencies**: One word can appear in many documents

**Business Rules:**
- word_text must be unique (each word stored once)
- Words are stored in lowercase

---

### 6. **WORD_FREQUENCIES** (Junction Table)
**Purpose**: Links documents to words with frequency count (Many-to-Many with extra data).

**Columns:**
- `frequency_id` (UUID, PK) - Primary key
- `text_id` (UUID, FK) - References text_documents.text_id
- `word_id` (UUID, FK) - References words.word_id
- `frequency_count` (INTEGER) - How many times word appears in document

**Relationships:**
- **Many-to-One with TextDocument**: Many frequencies belong to one document
- **Many-to-One with Word**: Many frequencies reference one word
- **Creates Many-to-Many**: Between TextDocuments and Words

**Business Rules:**
- Composite relationship (text_id + word_id should be unique per document)
- Stores additional data (frequency_count) beyond simple many-to-many

---

## Relationship Summary

### **One-to-One (1:1)**
| Parent Entity    | Child Entity      | Foreign Key | Description                          |
|------------------|-------------------|-------------|--------------------------------------|
| TextDocument     | AnalysisResult    | text_id     | Each document has one analysis       |

### **One-to-Many (1:Many)**
| One Side         | Many Side         | Foreign Key  | Description                          |
|------------------|-------------------|--------------|--------------------------------------|
| Location         | Location          | parent_id    | Self-referencing hierarchy           |
| Location         | User              | location_id  | One village has many users           |
| User             | TextDocument      | user_id      | One user submits many documents      |
| TextDocument     | WordFrequency     | text_id      | One document has many word records   |
| Word             | WordFrequency     | word_id      | One word appears in many documents   |

### **Many-to-Many (Many:Many)**
| Entity 1         | Entity 2          | Junction Table    | Extra Data       |
|------------------|-------------------|-------------------|------------------|
| TextDocument     | Word              | WordFrequency     | frequency_count  |

---

## Cardinality Notation

```
Location (1) ──────< (Many) Location [Self-Reference]
Location (1) ──────< (Many) User
User (1) ──────< (Many) TextDocument
TextDocument (1) ────── (1) AnalysisResult
TextDocument (1) ──────< (Many) WordFrequency
Word (1) ──────< (Many) WordFrequency

TextDocument (Many) ──────< WordFrequency >────── (Many) Word
```

---

## Database Constraints

### Primary Keys
- All tables use UUID as primary key
- Generated automatically using `GenerationType.UUID`

### Foreign Keys
- `users.location_id` → `locations.location_id`
- `locations.parent_id` → `locations.location_id`
- `text_documents.user_id` → `users.user_id`
- `analysis_results.text_id` → `text_documents.text_id`
- `word_frequencies.text_id` → `text_documents.text_id`
- `word_frequencies.word_id` → `words.word_id`

### Unique Constraints
- `users.email` - UNIQUE
- `locations.code` - UNIQUE
- `words.word_text` - UNIQUE
- `analysis_results.text_id` - UNIQUE

### Not Null Constraints
- All foreign keys are NOT NULL
- `users.email`, `users.name` - NOT NULL
- `locations.code`, `locations.name`, `locations.type` - NOT NULL
- `words.word_text` - NOT NULL

---

## Special Features

### 1. **Hierarchical Data (Location)**
- Self-referencing relationship allows unlimited depth
- Province → District → Sector → Cell → Village
- Recursive queries traverse the hierarchy

### 2. **Junction Table with Extra Data (WordFrequency)**
- Not just a simple many-to-many
- Stores `frequency_count` for each word-document pair
- Allows tracking word usage statistics

### 3. **Normalized Design**
- Words stored once in dictionary (WORDS table)
- Reused across multiple documents
- Reduces storage and ensures consistency

### 4. **UUID Primary Keys**
- Globally unique identifiers
- Better for distributed systems
- No auto-increment conflicts

---

## Query Examples

### Get all users in a province (Recursive)
```sql
WITH RECURSIVE location_hierarchy AS (
  SELECT id, parent_id FROM locations WHERE id = :provinceId
  UNION ALL
  SELECT l.id, l.parent_id FROM locations l
  INNER JOIN location_hierarchy lh ON l.parent_id = lh.id
)
SELECT u.* FROM users u
WHERE u.location_id IN (SELECT id FROM location_hierarchy)
```

### Get document with analysis and word frequencies
```sql
SELECT d.*, a.*, wf.*, w.*
FROM text_documents d
LEFT JOIN analysis_results a ON d.text_id = a.text_id
LEFT JOIN word_frequencies wf ON d.text_id = wf.text_id
LEFT JOIN words w ON wf.word_id = w.word_id
WHERE d.text_id = ?
```

---

## ERD Legend

- **PK** = Primary Key
- **FK** = Foreign Key
- **UNIQUE** = Unique Constraint
- **1** = One (Cardinality)
- **Many** = Many (Cardinality)
- **──** = Relationship Line
- **◄──** = Foreign Key Direction
- **▼** = Flows To

---

## Total Tables: 6
## Total Relationships: 7
- 1 One-to-One
- 5 One-to-Many (including self-reference)
- 1 Many-to-Many (via junction table)
