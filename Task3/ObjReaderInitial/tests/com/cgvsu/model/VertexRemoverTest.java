
package com.cgvsu.model;

import com.cgvsu.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VertexRemoverTest {

    // Создание тестовой модели с пятью вершинами
    // и двумя полигонами
    private Model createModel() {

        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            model.vertices.add(new Vector3f(i, 0, 0));
        }

        model.polygons.add(createPolygon(0, 1, 2));
        model.polygons.add(createPolygon(2, 3, 4));

        return model;
    }

    // Вспомогательный метод создания полигона
    private Polygon createPolygon(Integer... indices) {

        Polygon polygon = new Polygon();

        polygon.setVertexIndices(
                new ArrayList<>(List.of(indices)));

        polygon.setTextureVertexIndices(new ArrayList<>());
        polygon.setNormalIndices(new ArrayList<>());

        return polygon;
    }

    // 1. Проверяем удаление одной вершины
    @Test
    void removeSingleVertex() {

        Model model = createModel();

        Model result = VertexRemover.removeVertices(
                model, List.of(1));

        assertEquals(4, result.vertices.size());
        assertEquals(1, result.polygons.size());
    }

    // 2. Проверяем удаление всех связанных полигонов
    @Test
    void removeConnectedPolygons() {

        Model model = createModel();

        Model result = VertexRemover.removeVertices(
                model, List.of(2));

        // Вершина 2 присутствует в обоих полигонах
        assertTrue(result.polygons.isEmpty());
    }

    // 3. Проверяем перенумерацию вершин
    @Test
    void renumberVertices() {

        Model model = createModel();

        Model result = VertexRemover.removeVertices(
                model, List.of(1));

        // Второй полигон не затронут.
        // Старые индексы [2, 3, 4] становятся [1, 2, 3]
        assertEquals(
                List.of(1, 2, 3),
                result.polygons.get(0).getVertexIndices());
    }

    // 4. Проверяем удаление нескольких вершин
    @Test
    void removeMultipleVertices() {

        Model model = createModel();

        Model result = VertexRemover.removeVertices(
                model, List.of(0, 3));

        assertEquals(3, result.vertices.size());

        // Оба полигона содержат удаляемые вершины
        assertTrue(result.polygons.isEmpty());
    }

    // 5. Проверяем повторяющиеся индексы
    @Test
    void removeDuplicateIndices() {

        Model model = createModel();

        Model result = VertexRemover.removeVertices(
                model, List.of(1, 1, 1));

        assertEquals(4, result.vertices.size());
        assertEquals(1, result.polygons.size());
    }

    // 6. Проверяем пустой список
    @Test
    void removeNoVertices() {

        Model model = createModel();

        Model result = VertexRemover.removeVertices(
                model, List.of());

        assertEquals(5, result.vertices.size());
        assertEquals(2, result.polygons.size());

        // Исходная и результирующая модели — разные объекты
        assertNotSame(model, result);
    }

    // 7. Проверяем удаление всех вершин
    @Test
    void removeAllVertices() {

        Model model = createModel();

        Model result = VertexRemover.removeVertices(
                model, List.of(0, 1, 2, 3, 4));

        assertTrue(result.vertices.isEmpty());
        assertTrue(result.polygons.isEmpty());
    }

    // 8. Проверяем отрицательный индекс
    @Test
    void rejectNegativeIndex() {

        Model model = createModel();

        assertThrows(
                IllegalArgumentException.class,
                () -> VertexRemover.removeVertices(
                        model, List.of(-1)));
    }

    // 9. Проверяем индекс за пределами модели
    @Test
    void rejectOutOfRangeIndex() {

        Model model = createModel();

        assertThrows(
                IllegalArgumentException.class,
                () -> VertexRemover.removeVertices(
                        model, List.of(5)));
    }

    // 10. Проверяем передачу null вместо модели
    @Test
    void rejectNullModel() {

        assertThrows(
                NullPointerException.class,
                () -> VertexRemover.removeVertices(
                        null, List.of()));
    }

    // 11. Проверяем передачу null вместо списка
    @Test
    void rejectNullIndices() {

        Model model = createModel();

        assertThrows(
                NullPointerException.class,
                () -> VertexRemover.removeVertices(
                        model, null));
    }

    // 12. Проверяем null внутри списка индексов
    @Test
    void rejectNullIndex() {

        Model model = createModel();

        List<Integer> indices = new ArrayList<>();
        indices.add(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> VertexRemover.removeVertices(
                        model, indices));
    }

    // 13. Проверяем, что исходная модель не изменяется
    @Test
    void originalModelRemainsUnchanged() {

        Model model = createModel();

        VertexRemover.removeVertices(
                model, List.of(1));

        assertEquals(5, model.vertices.size());
        assertEquals(2, model.polygons.size());
    }

    // 14. Проверяем обработку null-полигона
    @Test
    void rejectNullPolygon() {

        Model model = createModel();
        model.polygons.add(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> VertexRemover.removeVertices(
                        model, List.of()));
    }
}
