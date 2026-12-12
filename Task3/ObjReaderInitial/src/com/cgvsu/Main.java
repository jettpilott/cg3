
package com.cgvsu;

import com.cgvsu.model.Model;
import com.cgvsu.model.VertexRemover;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objreader.ObjWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        try {

            // 1. Получаем путь к исходной модели
            System.out.println("=== УДАЛЕНИЕ ВЕРШИН 3D-МОДЕЛИ ===");

            System.out.print("Введите путь к OBJ-файлу: ");

            String inputPath = scanner.nextLine().trim();

            if (inputPath.isEmpty()) {
                System.out.println("Путь к файлу не указан.");
                return;
            }

            Path sourcePath = Path.of(inputPath);

            if (!Files.exists(sourcePath)) {
                System.out.println("Файл не найден.");
                return;
            }

            if (!Files.isRegularFile(sourcePath)) {
                System.out.println("Указанный путь не является файлом.");
                return;
            }

            // 2. Загружаем модель
            System.out.println("\nЗагрузка модели...");

            String fileContent = Files.readString(sourcePath);

            Model model = ObjReader.read(fileContent);

            System.out.println("Модель успешно загружена!");

            System.out.println("Количество вершин: "
                    + model.vertices.size());

            System.out.println("Количество текстурных координат: "
                    + model.textureVertices.size());

            System.out.println("Количество нормалей: "
                    + model.normals.size());

            System.out.println("Количество полигонов: "
                    + model.polygons.size());

            // 3. Получаем номера вершин для удаления
            System.out.println("\nВведите номера вершин для удаления.");
            System.out.println("Нумерация начинается с 1.");
            System.out.println("Несколько номеров вводите через запятую.");
            System.out.println("Например: 1, 3, 5");
            System.out.println("Чтобы ничего не удалять, оставьте строку пустой.");

            System.out.print("Вершины: ");

            String input = scanner.nextLine().trim();

            List<Integer> indices = new ArrayList<>();

            if (!input.isEmpty()) {

                String[] parts = input.split(",");

                for (String part : parts) {

                    String value = part.trim();

                    if (value.isEmpty()) {
                        throw new IllegalArgumentException(
                                "Обнаружен пустой номер вершины.");
                    }

                    int vertexNumber;

                    try {
                        vertexNumber = Integer.parseInt(value);
                    } catch (NumberFormatException exception) {
                        throw new IllegalArgumentException(
                                "Номер вершины должен быть целым числом: "
                                        + value);
                    }

                    if (vertexNumber <= 0) {
                        throw new IllegalArgumentException(
                                "Номера вершин должны начинаться с 1.");
                    }

                    // Переводим нумерацию пользователя
                    // в индексы массива, начинающиеся с нуля
                    indices.add(vertexNumber - 1);
                }
            }

            // 4. Удаляем вершины
            System.out.println("\nОбработка модели...");

            int oldVertexCount = model.vertices.size();
            int oldPolygonCount = model.polygons.size();

            Model result = VertexRemover.removeVertices(
                    model, indices);

            System.out.println("Обработка завершена!");

            System.out.println("Удалено вершин: "
                    + (oldVertexCount - result.vertices.size()));

            System.out.println("Удалено полигонов: "
                    + (oldPolygonCount - result.polygons.size()));

            System.out.println("Осталось вершин: "
                    + result.vertices.size());

            System.out.println("Осталось полигонов: "
                    + result.polygons.size());

            // 5. Получаем путь сохранения
            System.out.print("\nВведите путь для сохранения OBJ-файла: ");

            String outputPath = scanner.nextLine().trim();

            if (outputPath.isEmpty()) {
                System.out.println("Путь сохранения не указан.");
                return;
            }

            Path destinationPath = Path.of(outputPath);

            // Создаём родительские папки, если необходимо
            Path parent = destinationPath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            // 6. Сохраняем результат
            ObjWriter.write(result, destinationPath);

            System.out.println("\nМодель успешно сохранена!");
            System.out.println("Файл: " + destinationPath.toAbsolutePath());

        } catch (IOException exception) {

            System.out.println("Ошибка чтения или записи файла: "
                    + exception.getMessage());

        } catch (IllegalArgumentException exception) {

            System.out.println("Ошибка: " + exception.getMessage());

        } catch (RuntimeException exception) {

            System.out.println("Ошибка обработки модели: "
                    + exception.getMessage());
        }
    }
}
