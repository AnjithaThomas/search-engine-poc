# Search POC: MariaDB vs Apache Lucene

## 1. Goal
Evaluate whether modern MariaDB features
(full-text search, JSON functions) can replace
Apache Lucene to reduce system complexity
and maintenance in SprengnetterONE.

## 2. Search Data Model

| Field | Type | Search Usage |
|---|---|---|
| `title` | VARCHAR | FULLTEXT search |
| `description` | TEXT | FULLTEXT search |
| `city` | VARCHAR | FULLTEXT + filter |
| `price` | DOUBLE | Range filter + sort |
| `amenities` | JSON | JSON_CONTAINS filter |
| `property_type` | VARCHAR | Filter |

## 3. MariaDB Index Structure
```sql
-- Full text search
FULLTEXT INDEX ft_idx (title, description, city)

-- Filter indexes
INDEX idx_city (city)
INDEX idx_property_type (property_type)
```


## 4. Lucene Index Structure

| Field | Type | Purpose |
|---|---|---|
| `title` | TextField | Full-text search |
| `description` | TextField | Full-text search |
| `city` | StringField | Exact match filter |
| `price` | DoublePoint | Range queries |
| `price_sort` | DoubleDocValuesField | Sorting |
| `id` | StoredField | DB lookup reference |

Lucene uses **TF-IDF scoring** for relevance
ranking and pre-indexes sort fields for
fast sorting operations.

## 5. Dataset Generation

- **Volume:** 500,000 property records
- **Cities:** 9 German cities
  (Berlin, Munich, Hamburg etc.)
- **Property Types:** 6 types
  (apartment, house, villa etc.)
- **Price Range:** €50,000 - €2,500,000
- **Realistic Data:** Generated using
  JavaFaker library
- **JSON Features:** Random amenities,
  condition, heating type

## 6. Benchmark Methodology

| Parameter | Value |
|---|---|
| Records | 500,000 |
| Iterations per scenario | 10 runs |
| Warmup | 1 run before measurement |
| Metric | Average response time (ms) |
| Limit | 100 results per query |


## 7. Benchmark Results

| Scenario | MariaDB | Lucene | Winner |
|---|------|---|---|
| Full Text Search | 24ms | 7ms | Lucene (70.8%) |
| City Filter | 24ms | 6ms | Lucene (75.0%) |
| Price Range | 24ms | 6ms | Lucene (75.0%) |
| Sorted By Price | 240ms | 9ms | Lucene (96.3%) |


## 8. Setup & Run

### Test Environment
- Hardware: MacBook Air Apple Silicon
- RAM: 16GB
- OS: macOS
- Java: OpenJDK 21
- Spring Boot 3.x
- MariaDB: 10.11 (Docker)
- Apache Lucene 9.9.1

### Prerequisites
- Java 21
- Docker Desktop

### Start MariaDB
```bash
docker-compose up -d
```

### Run Application
```bash
./mvnw spring-boot:run
```

On first startup:
- Generates 500,000 test properties
- Builds Lucene index automatically

## 9. API Endpoints

### MariaDB Search
```
GET /api/mariadb/search?query=apartment
GET /api/mariadb/search/city?query=apartment&city=Berlin
GET /api/mariadb/search/price?query=house&minPrice=100000&maxPrice=500000
GET /api/mariadb/search/sorted?query=villa
GET /api/mariadb/search/amenity?query=apartment&amenity=PARKING
```

### Lucene Search
```
GET /api/lucene/search?query=apartment
GET /api/lucene/search/city?query=apartment&city=Berlin
GET /api/lucene/search/price?query=house&minPrice=100000&maxPrice=500000
GET /api/lucene/search/sorted?query=villa
```

### Benchmark & Visualization
```
GET /api/benchmark/run
```

## 10. Run Tests
```bash
mvn test
```

## 11. Architecture
```
com.searchengine.searchpoc
├── controller/          → REST endpoints
├── model/               → Data entities
├── repository/          → Database queries
├── search/
│   ├── SearchService    → Common interface
│   ├── lucene/          → Lucene implementation
│   └── mariadb/         → MariaDB implementation
├── benchmark/           → Performance tests
└── generator/           → Test data generation
```

## 12. Migration Strategy

Key Findings:
1. Lucene is 70-96% faster than MariaDB
2. MariaDB sorting is fundamentally limited
   by filesort after full-text search
3. MariaDB native JSON support is unique
   advantage over Lucene
4. Lucene index staleness is a real
   production concern
5. Lucene uses significant memory
   (~250MB for 500k records)
6. MariaDB 24ms is acceptable for
   B2B property search platform

Safe approach to migrate from Lucene to MariaDB :

### Phase 1 — Run in Parallel (2-4 weeks)
```
→ Both engines running simultaneously
→ Compare results in production
→ Monitor performance differences
→ Validate result quality
```

### Phase 2 — Shadow Mode (2-4 weeks)
```
→ MariaDB serves production traffic
→ Lucene runs in background
→ Compare results automatically
→ Alert on significant differences
```

### Phase 3 — Full Switch
```
→ Remove Lucene completely
→ Monitor MariaDB performance
→ Rollback plan ready if needed
```

## 13. Recommendation

### Option A — Keep Lucene
✅ 70-96% faster than MariaDB
✅ Better relevance scoring
❌ Index staleness complexity
❌ Extra memory usage
❌ Two systems to maintain

### Option B — Replace with MariaDB ✅
✅ Native JSON support
✅ Always consistent
✅ Already in existing stack
✅ Single query for complex searches
✅ Less infrastructure
❌ Slower than Lucene


### Final Recommendation
**Replace Lucene with MariaDB** for
SprengnetterONE because need to reduce system complexity
and maintenance :

1. MariaDB performance (24ms) is acceptable
   for property search use case
2. Native JSON eliminates need for
   separate search engine
3. Operational simplicity outweighs
   performance difference
4. No index sync complexity
5. Reduced infrastructure costs

**Consider Elasticsearch only if:**
- Search becomes core feature
- Dataset grows beyond 10M+ records
- Advanced relevance tuning needed