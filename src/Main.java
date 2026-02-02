import java.awt.Desktop;
import java.net.URI;
import java.util.Scanner;
import java.util.List;

public class Main {
    private static final LinkService service = new LinkService();
    private static User currentUser;

    public static void main(String[] args) {
        service.start();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Добро пожаловать в сервис сокращения ссылок!");

        // Создание нового пользователя.
        currentUser = new User();
        System.out.println("Ваш UUID: " + currentUser.getUuid());

        while (true) {
            System.out.println("\nВыберите действие:");
            System.out.println("1. Создать короткую ссылку");
            System.out.println("2. Перейти по короткой ссылке");
            System.out.println("3. Посмотреть мои ссылки");
            System.out.println("4. Выход");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> createLink(scanner);
                case 2 -> openLink(scanner);
                case 3 -> showUserLinks();
                case 4 -> {
                    System.out.println("До свидания!");
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void createLink(Scanner scanner) {
        System.out.print("Введите URL: ");
        String url = scanner.nextLine();

        System.out.print("Лимит переходов (число): ");
        int maxHits = scanner.nextInt();

        System.out.print("Время жизни (минуты): ");
        long duration = scanner.nextLong();
        scanner.nextLine();

        String shortUrl = service.createShortLink(url, currentUser.getUuid(), maxHits, duration);
        System.out.println("Короткая ссылка: " + shortUrl);
    }

    private static void openLink(Scanner scanner) {
        System.out.print("Введите ID ссылки (после clck.ru/): ");
        String id = scanner.nextLine();

        String targetUrl = service.resolveLink(id);
        if (targetUrl.startsWith("http")) {
            try {
                Desktop.getDesktop().browse(new URI(targetUrl));
                System.out.println("Перенаправление выполнено.");
            } catch (Exception e) {
                System.out.println("Ошибка открытия ссылки: " + e.getMessage());
            }
        } else {
            System.out.println(targetUrl); // сообщение об ошибке
        }
    }

    private static void showUserLinks() {
        List<ShortLink> links = service.getUserLinks(currentUser.getUuid());
        if (links.isEmpty()) {
            System.out.println("У вас нет ссылок.");
            return;
        }

        System.out.println("Ваши ссылки:");
        for (ShortLink link : links) {
            String status = link.isLimitReached() ? "лимит исчерпан" :
                    link.isExpired() ? "срок истёк" :
                            "активна (" + link.getHits() + "/" + link.getMaxHits() + ")";
            System.out.printf("ID: %s | URL: %s | Статус: %s%n",
                    link.getId(), link.getOriginalUrl(), status);
        }
    }
}