import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

// ==================== КЛАССЫ ====================

@Data
@NoArgsConstructor
@AllArgsConstructor
class Book {
    private String name;
    private String author;
    private int publishingYear;
    private String isbn;
    private String publisher;

    @Override
    public String toString() {
        return String.format("\"%s\" - %s (%d)", name, author, publishingYear);
    }
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class Visitor {
    private String name;
    private String surname;
    private String phone;
    private boolean subscribed;
    private List<Book> favoriteBooks;

    @Override
    public String toString() {
        return String.format("%s %s (телефон: %s, подписка: %s, книг: %d)",
                name, surname, phone, subscribed ? "Да" : "Нет", favoriteBooks.size());
    }
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class SmsMessage {
    private String phone;
    private String message;

    @Override
    public String toString() {
        return String.format("Номер: %s | Сообщение: %s", phone, message);
    }
}

// ==================== ГЛАВНЫЙ КЛАСС ====================
public class LibraryApp {

    public static void main(String[] args) throws IOException {
        // Загружаем JSON
        String jsonContent = new String(Files.readAllBytes(Paths.get("books.json")));
        Gson gson = new Gson();
        List<Visitor> visitors = gson.fromJson(jsonContent, new TypeToken<List<Visitor>>(){}.getType());

        // Задание 1
        task1(visitors);

        // Задание 2
        task2(visitors);

        // Задание 3
        task3(visitors);

        // Задание 4
        task4(visitors);

        // Задание 5
        task5(visitors);

        // Задание 6
        task6(visitors);
    }

    // ==================== ЗАДАНИЕ 1 ====================
    // Вывести список посетителей и их количество
    public static void task1(List<Visitor> visitors) {
        System.out.println("\n========== ЗАДАНИЕ 1: ПОСЕТИТЕЛИ И ИХ КОЛИЧЕСТВО ==========");

        List<Visitor> sortedVisitors = visitors.stream()
                .sorted(Comparator.comparing(Visitor::getName))
                .collect(Collectors.toList());

        System.out.println("\nСписок всех посетителей:");
        sortedVisitors.forEach(v -> System.out.println("  " + v));

        System.out.println("\nОбщее количество посетителей: " + visitors.size());
    }

    // ==================== ЗАДАНИЕ 2 ====================
    // Вывести список и количество книг без повторений
    public static void task2(List<Visitor> visitors) {
        System.out.println("\n========== ЗАДАНИЕ 2: УНИКАЛЬНЫЕ КНИГИ ===========");

        List<Book> uniqueBooks = visitors.stream()
                .flatMap(v -> v.getFavoriteBooks().stream())
                .distinct()
                .sorted(Comparator.comparing(Book::getName))
                .collect(Collectors.toList());

        System.out.println("\nСписок уникальных книг:");
        uniqueBooks.forEach(b -> System.out.println("  " + b));

        System.out.println("\nОбщее количество уникальных книг: " + uniqueBooks.size());
    }

    // ==================== ЗАДАНИЕ 3 ====================
    // Отсортировать по году издания и вывести список книг
    public static void task3(List<Visitor> visitors) {
        System.out.println("\n========== ЗАДАНИЕ 3: КНИГИ ОТСОРТИРОВАНЫ ПО ГОДУ ==========");

        List<Book> sortedByYear = visitors.stream()
                .flatMap(v -> v.getFavoriteBooks().stream())
                .distinct()
                .sorted(Comparator.comparing(Book::getPublishingYear))
                .collect(Collectors.toList());

        System.out.println("\nКниги, отсортированные по году издания:");
        sortedByYear.forEach(b -> System.out.println("  " + b));
    }

    // ==================== ЗАДАНИЕ 4 ====================
    // Проверить, есть ли книга автора "Jane Austen"
    public static void task4(List<Visitor> visitors) {
        System.out.println("\n========== ЗАДАНИЕ 4: ПОИСК КНИГ JANE AUSTEN ==========");

        boolean hasAusten = visitors.stream()
                .flatMap(v -> v.getFavoriteBooks().stream())
                .anyMatch(b -> b.getAuthor().equals("Jane Austen"));

        System.out.println("\nКниги Jane Austen в избранном: " + (hasAusten ? "ДА" : "НЕТ"));

        if (hasAusten) {
            System.out.println("\nПосетители, у которых есть книги Jane Austen:");
            visitors.stream()
                    .filter(v -> v.getFavoriteBooks().stream()
                            .anyMatch(b -> b.getAuthor().equals("Jane Austen")))
                    .forEach(v -> System.out.println("  " + v.getName() + " " + v.getSurname()));
        }
    }

    // ==================== ЗАДАНИЕ 5 ====================
    // Вывести максимальное число добавленных в избранное книг
    public static void task5(List<Visitor> visitors) {
        System.out.println("\n========== ЗАДАНИЕ 5: МАКСИМАЛЬНОЕ КОЛИЧЕСТВО КНИГ ==========");

        int maxBooks = visitors.stream()
                .mapToInt(v -> v.getFavoriteBooks().size())
                .max()
                .orElse(0);

        List<Visitor> maxBookLovers = visitors.stream()
                .filter(v -> v.getFavoriteBooks().size() == maxBooks)
                .collect(Collectors.toList());

        System.out.println("\nМаксимальное количество книг в избранном: " + maxBooks);
        System.out.println("Посетители с максимальным количеством книг:");
        maxBookLovers.forEach(v -> System.out.println("  " + v.getName() + " " + v.getSurname() + " (" + v.getFavoriteBooks().size() + " книг)"));
    }

    // ==================== ЗАДАНИЕ 6 ====================
    // Отправить SMS в зависимости от количества избранных книг
    public static void task6(List<Visitor> visitors) {
        System.out.println("\n========== ЗАДАНИЕ 6: SMS РАССЫЛКА ===========");

        // Вычисляем среднее количество книг
        double averageBooks = visitors.stream()
                .mapToInt(v -> v.getFavoriteBooks().size())
                .average()
                .orElse(0);

        System.out.println("\nСреднее количество книг на одного посетителя: " + String.format("%.2f", averageBooks));

        // Фильтруем подписчиков и создаём SMS
        List<SmsMessage> smsMessages = visitors.stream()
                .filter(Visitor::isSubscribed)
                .map(v -> {
                    String message;
                    int bookCount = v.getFavoriteBooks().size();

                    if (bookCount > averageBooks) {
                        message = "you are a bookworm";
                    } else if (bookCount < averageBooks) {
                        message = "read more";
                    } else {
                        message = "fine";
                    }

                    return new SmsMessage(v.getPhone(), message);
                })
                .collect(Collectors.toList());

        System.out.println("\nSMS сообщения подписчикам:");
        smsMessages.forEach(sms -> System.out.println("  " + sms));

        // Статистика
        long bookworms = smsMessages.stream().filter(s -> s.getMessage().equals("you are a bookworm")).count();
        long readMore = smsMessages.stream().filter(s -> s.getMessage().equals("read more")).count();
        long fine = smsMessages.stream().filter(s -> s.getMessage().equals("fine")).count();

        System.out.println("\nСтатистика:");
        System.out.println("  'you are a bookworm': " + bookworms);
        System.out.println("  'read more': " + readMore);
        System.out.println("  'fine': " + fine);
    }
}