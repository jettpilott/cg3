
package com.cgvsu.objreader;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ObjWriter {

    private ObjWriter() {
    }

    public static void write(Model model, Path path) throws IOException {

        if (model == null) {
            throw new IllegalArgumentException("Model must not be null");
        }

        StringBuilder result = new StringBuilder();

        // Записываем вершины
        for (Vector3f vertex : model.vertices) {
            result.append("v ")
                    .append(vertex.getX()).append(" ")
                    .append(vertex.getY()).append(" ")
                    .append(vertex.getZ()).append("\n");
        }

        // Записываем текстурные координаты
        for (Vector2f texture : model.textureVertices) {
            result.append("vt ")
                    .append(texture.getX()).append(" ")
                    .append(texture.getY()).append("\n");
        }

        // Записываем нормали
        for (Vector3f normal : model.normals) {
            result.append("vn ")
                    .append(normal.getX()).append(" ")
                    .append(normal.getY()).append(" ")
                    .append(normal.getZ()).append("\n");
        }

        // Записываем полигоны
        for (Polygon polygon : model.polygons) {

            if (polygon == null) {
                throw new IllegalArgumentException(
                        "Model contains null polygon");
            }

            int vertexCount = polygon.getVertexIndices().size();

            boolean hasTextures =
                    !polygon.getTextureVertexIndices().isEmpty();

            boolean hasNormals =
                    !polygon.getNormalIndices().isEmpty();

            if (hasTextures &&
                    polygon.getTextureVertexIndices().size() != vertexCount) {
                throw new IllegalArgumentException(
                        "Invalid texture indices in polygon");
            }

            if (hasNormals &&
                    polygon.getNormalIndices().size() != vertexCount) {
                throw new IllegalArgumentException(
                        "Invalid normal indices in polygon");
            }

            result.append("f");

            for (int i = 0; i < vertexCount; i++) {

                int vertexIndex =
                        polygon.getVertexIndices().get(i);

                checkIndex(vertexIndex, model.vertices.size());

                result.append(" ").append(vertexIndex + 1);

                if (hasTextures || hasNormals) {

                    result.append("/");

                    if (hasTextures) {
                        int textureIndex =
                                polygon.getTextureVertexIndices().get(i);

                        checkIndex(textureIndex,
                                model.textureVertices.size());

                        result.append(textureIndex + 1);
                    }

                    if (hasNormals) {

                        result.append("/");

                        int normalIndex =
                                polygon.getNormalIndices().get(i);

                        checkIndex(normalIndex,
                                model.normals.size());

                        result.append(normalIndex + 1);
                    }
                }
            }

            result.append("\n");
        }

        Files.writeString(path, result.toString());
    }

    private static void checkIndex(int index, int size) {

        if (index < 0 || index >= size) {
            throw new IllegalArgumentException(
                    "Invalid index: " + index);
        }
    }
}
