import java.time.Instant;

public class ShortLink {
    private final String id;           // короткий идентификатор
    private final String originalUrl;
    private final String userId;
    private int maxHits;               // лимит переходов
    private int hits = 0;            // количество переходов
    private final long expiresAt;     // время жизни (в мс)

    public ShortLink(String id, String originalUrl, String userId, int maxHits, long durationMinutes) {
        this.id = id;
        this.originalUrl = originalUrl;
        this.userId = userId;
        this.maxHits = maxHits;
        this.expiresAt = Instant.now().toEpochMilli() + durationMinutes * 60 * 1000;
    }

    public String getId() { return id; }
    public String getOriginalUrl() { return originalUrl; }
    public String getUserId() { return userId; }
    public int getMaxHits() { return maxHits; }
    public int getHits() { return hits; }
    public long getExpiresAt() { return expiresAt; }

    public boolean isExpired() {
        return Instant.now().toEpochMilli() > expiresAt;
    }

    public boolean isLimitReached() {
        return hits >= maxHits;
    }

    public void incrementHits() {
        hits++;
    }
}