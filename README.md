# Spring Boot Redis Cache Demonstration

A comprehensive Spring Boot project demonstrating Redis caching capabilities with practical examples and detailed documentation.

## 🎯 Features

- **Spring Boot 3.2** with Java 21
- **Redis Integration** using Spring Data Redis
- **Cache Annotations** demonstration:
  - `@Cacheable`: Cache method results
  - `@CacheEvict`: Remove cached entries on updates
- **RESTful API** endpoints for testing caching behavior
- **Production-ready** configuration with connection pooling
- **Detailed logging** to observe cache hits and misses

## 📋 Table of Contents

- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Redis Setup](#redis-setup)
- [Project Structure](#project-structure)
- [Caching Implementation](#caching-implementation)
- [API Endpoints](#api-endpoints)
- [Testing the Cache](#testing-the-cache)
- [Configuration](#configuration)
- [Monitoring Redis](#monitoring-redis)
- [Build and Run](#build-and-run)
- [Troubleshooting](#troubleshooting)

## 🔧 Prerequisites

### Required Software
- **Java 17** or later
- **Maven 3.6+** or **Gradle 7+**
- **Redis 6.0+** (local or remote)
- **IDE** (IntelliJ IDEA, VS Code, or Eclipse) - Optional

### Verify Installation

```bash
# Check Java version
java -version  # Should show version 21+

# Check Maven version
mvn -version

# Check Redis connection
redis-cli ping  # Should return "PONG"
```

## 🚀 Quick Start

### 1. Start Redis Server

#### On macOS (Homebrew)
```bash
brew install redis
brew services start redis
```

#### On Ubuntu/Debian
```bash
sudo apt-get install redis-server
sudo systemctl start redis
sudo systemctl enable redis
```

#### On Windows
```bash
# Using WSL2 (Recommended)
wsl --install
# Then follow Ubuntu instructions above

# OR Download Redis for Windows from official sources
```

#### Using Docker (Recommended for consistency)
```bash
docker run -d \
  --name redis-cache-demo \
  -p 6379:6379 \
  -e REDIS_ARGS="--appendonly yes" \
  redis:alpine
```

### 2. Build the Project

```bash
mvn clean package
```

### 3. Run the Application

```bash
# Using Maven
mvn spring-boot:run

# Or run the JAR
java -jar target/redis-cache-demo-1.0-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

### 4. Verify It's Running

```bash
curl http://localhost:8080/actuator/health
# Or open browser to http://localhost:8080/api/products
```

## 🔴 Redis Setup

### Local Installation

#### macOS
```bash
# Install
brew install redis

# Start service
brew services start redis

# Check status
brew services list | grep redis

# Stop service
brew services stop redis
```

#### Ubuntu/Debian
```bash
sudo apt-get update
sudo apt-get install redis-server

# Check if running
sudo systemctl status redis

# Start/stop/restart
sudo systemctl start redis
sudo systemctl stop redis
sudo systemctl restart redis
```

#### Windows with Docker (Easiest)
```bash
# Pull Redis image
docker pull redis:alpine

# Run Redis container
docker run -d \
  --name redis-server \
  -p 6379:6379 \
  redis:alpine

# Check if running
docker ps | grep redis

# Stop container
docker stop redis-server

# Remove container
docker rm redis-server
```

#### Docker Compose (Recommended for development)

Create `docker-compose.yml` in project root:

```yaml
version: '3.8'

services:
  redis:
    image: redis:7-alpine
    container_name: redis-cache-demo
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    command: redis-server --appendonly yes
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

volumes:
  redis-data:
```

Start with:
```bash
docker-compose up -d
docker-compose logs -f  # View Redis logs
```

## 📁 Project Structure

```
src/main/java/com/example/demo/
├── RedisCacheDemoApplication.java  # Main Spring Boot application
├── config/
│   ├── CacheConfig.java           # Enables caching (@EnableCaching)
│   └── DataLoader.java            # Initializes sample data
├── controller/
│   └── ProductController.java     # REST API endpoints
├── service/
│   └── ProductService.java        # Business logic with caching
├── repository/
│   └── ProductRepository.java     # Spring Data JPA repository
└── model/
    └── Product.java               # Entity/model class

src/main/resources/
└── application.properties        # Configuration including Redis settings
```

## 💡 Caching Implementation

### `@Cacheable` Annotation

Caches method results in Redis. Check the Redis logs to see caching behavior.

```java
@Cacheable(value = "products", key = "#id")
public Product getProductById(Long id) {
    logger.info("Fetching product {} from database...", id);
    return productRepository.findById(id).orElse(null);
}
```

- **First call**: Database query executed, result cached in Redis
- **Subsequent calls**: Data retrieved from Redis (cache hit)
- **Cache key format**: `products::1` (default prefix)
- **TTL**: 10 minutes (600000ms) - configurable

### `@CacheEvict` Annotation

Removes cached entries when data changes.

```java
@CacheEvict(value = "products", allEntries = true)
public Product saveProduct(Product product) {
    return productRepository.save(product);
}
```

- Evicts all entries from `products` cache
- Ensures subsequent reads get fresh data from database

### Cache Key Strategies

1. **By ID**: `@Cacheable(value = "products", key = "#id")`
   - Key: `products::1`, `products::2`, etc.
2. **By Category (Conditional)**: `@Cacheable(value = "products", key = "#category", condition = "#price > 100")`
   - Only caches if price > 100
3. **All Products**: `@Cacheable(value = "products", key = "'all'")`
   - Fixed key: `products::all`

## 🌐 API Endpoints

### Products API

| Method | Endpoint | Description | Cache Behavior |
|--------|----------|-------------|----------------|
| GET | `/api/products` | Get all products | Caches with key `all` |
| GET | `/api/products/{id}` | Get product by ID | Caches per ID |
| GET | `/api/products/category/{category}?price=150` | Filter by category | Conditional cache |
| POST | `/api/products` | Create product | Evicts all caches |
| PUT | `/api/products` | Update product | Evicts specific entry |
| DELETE | `/api/products/{id}` | Delete product | Evicts specific entry |
| DELETE | `/api/products/cache/clear` | Clear all caches | Manual cache clear |

### Example API Calls

```bash
# Get all products (first call hits DB)
curl http://localhost:8080/api/products

# Get all products again (should hit cache)
curl http://localhost:8080/api/products

# Get specific product (first call hits DB)
curl http://localhost:8080/api/products/1

# Get same product again (should hit cache)
curl http://localhost:8080/api/products/1

# Create new product (evicts cache)
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"id":6,"name":"Tablet","category":"Electronics","price":499.99}'

# Clear all caches manually
curl -X DELETE http://localhost:8080/api/products/cache/clear
```

### JSON Example

```json
{
  "id": 6,
  "name": "Tablet",
  "category": "Electronics",
  "price": 499.99
}
```

## 🧪 Testing the Cache

### Step-by-Step Cache Testing

1. **Clear Redis cache first** (optional):
   ```bash
   redis-cli FLUSHALL
   ```

2. **Check Redis keys before**:
   ```bash
   redis-cli KEYS "*"
   # Should return empty or few keys
   ```

3. **Make API call**:
   ```bash
   curl http://localhost:8080/api/products
   ```

4. **Check Redis keys after** (should see cached data):
   ```bash
   redis-cli KEYS "*"
   # Should see keys like: spring-boot-cache:products::all
   ```

5. **Check cache TTL**:
   ```bash
   redis-cli TTL spring-boot-cache:products::all
   # Should return remaining seconds (default 600)
   ```

6. **Make same call again** - watch application logs:
   ```bash
   tail -f logs/spring.log
   # Should NOT see "Fetching all products from database..."
   ```

7. **Update a product** (evicts cache):
   ```bash
   curl -X PUT http://localhost:8080/api/products \
     -H "Content-Type: application/json" \
     -d '{"id":1,"name":"Laptop Pro","category":"Electronics","price":1499.99}'
   ```

8. **Check Redis** - old cache key might still exist but is stale:
   ```bash
   # After update, cache is evicted
   redis-cli KEYS "*"
   ```

## ⚙️ Configuration

### application.properties Explained

```properties
# Server port
server.port=8080

# Redis connection settings
spring.redis.host=localhost          # Redis server host
spring.redis.port=6379               # Redis port (default: 6379)
spring.redis.timeout=2000ms          # Connection timeout
spring.redis.lettuce.pool.max-active=8    # Max connections
spring.redis.lettuce.pool.max-idle=8      # Max idle connections
spring.redis.lettuce.pool.min-idle=0      # Min idle connections

# Cache settings (Redis)
spring.cache.type=redis             # Cache provider
spring.cache.redis.time-to-live=600000     # TTL in ms (10 minutes)
spring.cache.redis.cache-null-values=false # Don't cache nulls
spring.cache.redis.use-key-prefix=true     # Prefix all keys
spring.cache.redis.key-prefix=spring-boot-cache::  # Key prefix

# Logging (set to DEBUG to see cache operations)
logging.level.org.springframework.cache=DEBUG
logging.level.org.springframework.data.redis=DEBUG
```

### Customize Cache Settings

#### Different TTL per cache:
```java
@Cacheable(value = "products", key = "#id")
@Cacheable(value = "categories", key = "#category")
// Apply different TTLs via CacheManager configuration
```

#### Disable key prefix:
```properties
spring.cache.redis.use-key-prefix=false
```

#### Cache null values:
```properties
spring.cache.redis.cache-null-values=true
```

## 📊 Monitoring Redis

### Using redis-cli

```bash
# Connect to Redis
redis-cli

# Inside Redis CLI:

# List all keys
KEYS *

# Count keys
DBSIZE

# Get specific key value
GET spring-boot-cache:products::all

# Check TTL
TTL spring-boot-cache:products::all

# Flush all data
FLUSHALL

# See Redis memory usage
INFO memory

# Monitor all commands in real-time
MONITOR
```

### Using RedisInsight (GUI Tool)

1. Download RedisInsight from https://redis.com/redis-enterprise/redis-insight/
2. Add connection: `localhost:6379`
3. Browse keys, view values, monitor queries

### Using Docker logs

```bash
# View Redis container logs
docker logs -f redis-cache-demo

# Monitor Redis commands
docker exec redis-cache-demo redis-cli MONITOR
```

## 🔨 Build and Run

### With Maven

```bash
# Clean and package
mvn clean package

# Run
mvn spring-boot:run

# Or run the built JAR
java -jar target/redis-cache-demo-1.0-SNAPSHOT.jar
```

### With Spring Boot DevTools (Hot Reload)

```bash
# DevTools is included in spring-boot-starter
# Changes to code will auto-reload
mvn spring-boot:run
```

### Build Docker Image

```dockerfile
# Dockerfile
FROM eclipse-temurin:21-jre-alpine
VOLUME /tmp
COPY target/redis-cache-demo-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

```bash
# Build image
docker build -t redis-cache-demo:latest .

# Run container
docker run -d \
  --name redis-demo-app \
  -p 8080:8080 \
  --link redis-cache-demo:redis \
  -e SPRING_REDIS_HOST=redis \
  redis-cache-demo:latest
```

## 🐛 Troubleshooting

### Common Issues

#### 1. "Could not connect to Redis"
```
Error: org.springframework.data.redis.RedisConnectionFailureException: Unable to connect to Redis
```

**Solution**:
- Ensure Redis is running: `redis-cli ping`
- Check host and port in `application.properties`
- Verify firewall rules: `sudo ufw allow 6379`

#### 2. Cache not working / Always hitting DB

**Check**:
1. Caching is enabled: `@EnableCaching` in `CacheConfig.java`
2. Method is `public` (required for proxy-based caching)
3. Class is a Spring Bean (`@Service` or `@Component`)
4. Application logs show "Fetching from database..." on every call - cache not working

**Debug**:
```bash
# Check Redis keys
redis-cli KEYS "*"

# Should see keys like:
# 1) "spring-boot-cache:products::1"
# 2) "spring-boot-cache:products::all"
```

**Solution**:
- Enable DEBUG logging in `application.properties`:
  ```properties
  logging.level.org.springframework.cache=DEBUG
  ```

#### 3. "ClassNotFoundException: redis.clients.jedis.Jedis"

**Cause**: Missing Redis client dependency

**Solution**: The `spring-boot-starter-data-redis` includes Jedis by default. If you prefer Lettuce:
```xml
<exclusions>
    <exclusion>
        <groupId>redis.clients</groupId>
        <artifactId>jedis</artifactId>
    </exclusion>
</exclusions>
```

#### 4. Cache persists too long / not expiring

**Check TTL**:
```bash
redis-cli TTL spring-boot-cache:products::all
# -1 = no expiration
# -2 = key doesn't exist
```

**Solution**:
```properties
# Set TTL in milliseconds (6 minutes = 360000 ms)
spring.cache.redis.time-to-live=360000

# Or use @Cacheable with custom TTL via CacheManager
```

#### 5. Redis out of memory

**Check memory usage**:
```bash
redis-cli INFO memory
```

**Solutions**:
- Set maxmemory in Redis config: `CONFIG SET maxmemory 256mb`
- Add eviction policy: `CONFIG SET maxmemory-policy allkeys-lru`
- Increase Redis container memory: `docker update --memory 512m redis-cache-demo`

### Enable Detailed Logging

Update `application.properties`:
```properties
logging.level.org.springframework.cache.interceptor=TRACE
logging.level.org.springframework.data.redis.core=DEBUG
logging.level.org.springframework.beans.factory.support.DefaultListableBeanFactory=DEBUG
```

Check logs:
```bash
tail -f logs/spring.log | grep -i cache
```

### Reset Everything

```bash
# 1. Stop all services
docker-compose down
mvn spring-boot:stop

# 2. Clear Redis cache
redis-cli FLUSHALL

# 3. Clean Maven build
mvn clean

# 4. Rebuild and restart
mvn clean package
docker-compose up -d
mvn spring-boot:run
```

## 📚 Additional Resources

### Spring Boot Documentation
- [Caching Abstraction](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#features.caching)
- [Spring Data Redis](https://docs.spring.io/spring-data/redis/docs/current/reference/html/)

### Redis Documentation
- [Redis Official Documentation](https://redis.io/docs/)
- [Redis Commands Reference](https://redis.io/commands/)

### Advanced Topics to Explore
1. **Custom Cache Manager**: Configure different cache strategies
2. **Cache Synchronization**: Using @CachePut for updates
3. **Cache Error Handling**: Spring Retry with caching
4. **Redis Cluster**: For high availability and sharding
5. **Redis Streams**: Event-driven cache invalidation
6. **Metrics**: Integrate Spring Boot Actuator + Prometheus + Grafana

## 🤝 Contributing

This is a demonstration project. Feel free to fork and extend:

1. Add more entity types (User, Order, etc.)
2. Implement pagination
3. Add JWT authentication
4. Add Swagger/OpenAPI documentation
5. Implement query caching with @Query annotation
6. Add integration tests with @DataRedisTest
7. Create custom cache key generators
8. Implement cache statistics and monitoring dashboard

## 📝 License

This project is created for educational purposes. Feel free to use and modify as needed.

## 🙏 Acknowledgments

- Spring Boot Team
- Redis Labs
- Open Source Community

---

**Built with ❤️ using Spring Boot & Redis**

For issues or questions, please open an issue in the repository.
