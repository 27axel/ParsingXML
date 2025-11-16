import xml.XmlService;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {

    private final XmlService xmlService;
    private final Scanner scanner;

    public ConsoleApp(XmlService xmlService) {
        this.xmlService = xmlService;
        scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("=======Menu=======");
        System.out.println("1. Вывести названия таблиц из XML");
        System.out.println("2. Создать sql-запрос для создания таблицы из XML");
        System.out.println("3. Создать таблицу из XML в бд");
        System.out.println("4. Обновить данные в таблицах бд");
        System.out.println("5. Обновить данные в указанной таблице бд");
        System.out.println("6. Вывести наименование столбцов указанной таблицы\n");
        System.out.println("Чтобы выйти из программы введите \"exit\"");


        String line;

        while (true) {
            System.out.print("> ");
            line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("exit")) break;

            try {
                handleCommand(line);
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
        System.out.println("Выход из программы.");
    }

    private void handleCommand(String line) {
        switch (line) {
            case "1" -> {
                List<String> tables = xmlService.getTableNames();
                System.out.println("=======Tables=======");
                for (String table : tables) {
                    System.out.println(table);
                }
            }
            case "2" -> {
                System.out.println("Введите название таблицы: ");
                String sql = xmlService.getTableDDL(scanner.nextLine());
                System.out.println("=====SQL-запрос=====");
                System.out.println(sql);
            }
            case "3" -> {
                System.out.println("Введите название таблицы: ");
                String table = scanner.nextLine();
                String sql = xmlService.getTableDDL(table);
                xmlService.createTable(sql);
                System.out.println("Таблица " + table + " успешно создана");
            }
            case "4" -> {
                xmlService.update();
                System.out.println("Данные в таблицах успешно обновлены");
            }
            case "5" -> {
                System.out.println("Введите название таблицы: ");
                String table = scanner.nextLine();
                xmlService.update(table);
                System.out.println("Данные в таблице " + table + " успешно обновлены");
            }
            case "6" -> {
                System.out.println("Введите название таблицы: ");
                String table = scanner.nextLine();
                List<String> fields = xmlService.getColumnNames(table);
                System.out.println("=======Fields=======");
                for (String field : fields) {
                    System.out.println(field);
                }
            }
            default -> System.out.println("Неизвестная команда");
        }

    }

}
