import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class LinkService {
    private final Map<String, ShortLink> links = new HashMap<>();
    private final Map<String, List<String>> userLinks = new HashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    // Запуск фоновой очистки
    public void start() {
        scheduler.scheduleAtFixedRate(this::cleanupExpiredLinks, 1, 1, TimeUnit.MINUTES);
    }

    // Сокращение URL
    public String createShortLink(String originalUrl, String userId, int maxHits, long durationMinutes) {
        String id = generateId();
        ShortLink link = new ShortLink(id, originalUrl, userId, maxHits, durationMinutes);
        links.put(id, link);

        userLinks.computeIfAbsent(userId, k -> new ArrayList<>()).add(id);
        return "clck.ru/" + id;
    }

    // Переход по короткой ссылке
    public String resolveLink(String shortId) {
        ShortLink link = links.get(shortId);
        if (link == null) {
            return "Ошибка: ссылка не найдена.";
        }
        if (link.isExpired()) {
            links.remove(shortId);
            return "Ошибка: срок действия ссылки истёк.";
        }
        if (link.isLimitReached()) {
            return "Ошибка: лимит переходов исчерпан.";
        }

        link.incrementHits();
        return link.getOriginalUrl();
    }

    // Генерация уникального ID (упрощённо)
    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 6);
    }

    // Очистка просроченных ссылок
    private void cleanupExpiredLinks() {
        List<String> expired = new ArrayList<>();
        for (Map.Entry<String, ShortLink> entry : links.entrySet()) {
            if (entry.getValue().isExpired()) {
                expired.add(entry.getKey());
            }
        }
        for (String id : expired) {
            links.remove(id);
            System.out.println("Ссылка " + id + " удалена (срок истёк).");
        }
    }

    // Получение всех ссылок пользователя
    public List<ShortLink> getUserLinks(String userId) {
        return userLinks.getOrDefault(userId, Collections.emptyList())
                .stream()
                .map(id -> links.get(id))
                .filter(Objects::nonNull)
                .toList();
    }
}