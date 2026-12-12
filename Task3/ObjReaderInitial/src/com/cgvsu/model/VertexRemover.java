
package com.cgvsu.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;


public final class VertexRemover {

    public static Model removeVertices(
            Model source,
            Collection<Integer> indices) {

        Objects.requireNonNull(source, "source model must not be null");
        Objects.requireNonNull(indices, "indices must not be null");

        int vertexCount = source.vertices.size();

        Set<Integer> removed = new HashSet<>();

        // находим индексы удаляемых вершин
        for (Integer index : indices) {

            if (index == null) {
                throw new IllegalArgumentException(
                        "Vertex index must not be null");
            }

            if (index < 0 || index >= vertexCount) {
                throw new IllegalArgumentException(
                        "Vertex index out of range: " + index
                                + ", vertex count: " + vertexCount);
            }

            removed.add(index);
        }

        Model result = new Model();

        // таблица перенумерации вершин
        int[] remap = new int[vertexCount];

        int nextIndex = 0;

        for (int i = 0; i < vertexCount; i++) {

            if (removed.contains(i)) {
                remap[i] = -1;
            } else {
                remap[i] = nextIndex++;
                result.vertices.add(source.vertices.get(i));
            }
        }

        // сохраняем текстурные координаты и нормали
        result.textureVertices.addAll(source.textureVertices);
        result.normals.addAll(source.normals);

        for (Polygon polygon : source.polygons) {

            if (polygon == null) {
                throw new IllegalArgumentException(
                        "Model contains null polygon");
            }

            boolean touchesRemovedVertex = false;

            for (Integer vertexIndex : polygon.getVertexIndices()) {

                if (vertexIndex == null
                        || vertexIndex < 0
                        || vertexIndex >= vertexCount) {

                    throw new IllegalArgumentException(
                            "Model contains invalid polygon vertex index: "
                                    + vertexIndex);
                }

                if (removed.contains(vertexIndex)) {
                    touchesRemovedVertex = true;
                    break;
                }
            }

            if (touchesRemovedVertex) {
                continue;
            }

            Polygon copy = new Polygon();

            ArrayList<Integer> mappedVertices = new ArrayList<>();

            for (Integer oldIndex : polygon.getVertexIndices()) {
                mappedVertices.add(remap[oldIndex]);
            }

            copy.setVertexIndices(mappedVertices);

            copy.setTextureVertexIndices(
                    new ArrayList<>(polygon.getTextureVertexIndices()));

            copy.setNormalIndices(
                    new ArrayList<>(polygon.getNormalIndices()));

            result.polygons.add(copy);
        }

        return result;
    }
}
