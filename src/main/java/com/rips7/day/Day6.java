package com.rips7.day;

import com.rips7.Util.Grid;
import com.rips7.Util.Position;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Day6 extends Day<String, String> {

    @Override
    protected String part1(final List<String> input) {
        final Map<Integer, Set<Integer>> connections = parseConnections(input);
        final Grid<Integer> grid = reconstructGrid(connections);
        return String.valueOf(grid.get(grid.height() / 2, grid.width() / 2));
    }

    @Override
    protected String part2(final List<String> input) {
        final Map<Integer, Set<Integer>> connections = parseConnections(input);
        final Grid<Integer> grid = reconstructGrid(connections);

        final Position target1 = new Position(47, 30);
        final Position target2 = new Position(29, 59);
        final Position target3 = new Position(56, 35);

        final Predicate<Grid<Integer>> conditions = g -> {
            final Position p1 = g.find(1).orElseThrow();
            final Position p2 = g.find(2).orElseThrow();
            final Position p3 = g.find(3).orElseThrow();
            return p2.subtract(p1).equals(target2.subtract(target1)) &&
                    p3.subtract(p1).equals(target3.subtract(target1));
        };
        final Grid<Integer> oriented = grid.orientations().stream()
                .filter(conditions)
                .findFirst()
                .orElseThrow();
        final Position translation = target1.subtract(
                oriented.find(1).orElseThrow());

        return oriented.find(2026)
                .orElseThrow()
                .add(translation)
                .toString();
    }

    private Map<Integer, Set<Integer>> parseConnections(final List<String> input) {
        final Map<Integer, Set<Integer>> connections = new HashMap<>();
        for (final String line : input) {
            final String[] parts = line.split("-");
            final int from = Integer.parseInt(parts[0]);
            for (final String value : parts[1].split(",")) {
                final int to = Integer.parseInt(value);
                connections.computeIfAbsent(from, k -> new HashSet<>()).add(to);
                connections.computeIfAbsent(to, k -> new HashSet<>()).add(from);
            }
        }
        return connections;
    }

    private Grid<Integer> reconstructGrid(final Map<Integer, Set<Integer>> connections) {
        // Keep track of placed ids with their position on the grid
        final Map<Integer, Position> placed = initialiseGrid(connections);

        while (placed.size() < connections.size()) {
            placeByRectangleCompletion(connections, placed);
            placeByNeighbourElimination(connections, placed);
        }

        return toGrid(placed);
    }

    private Map<Integer, Position> initialiseGrid(final Map<Integer, Set<Integer>> connections) {
        final Map<Integer, Position> placed = new HashMap<>();
        // Arbitrarily choose the top-left as one of the ids with exactly 2 neighbours
        final Integer topLeft = connections.entrySet().stream()
                .filter(e -> e.getValue().size() == 2)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cannot find id with 2 neighbours"))
                .getKey();
        // Arbitrarily choose right and down neighbours
        final List<Integer> topLeftNeighbours = new ArrayList<>(connections.get(topLeft));
        final Integer neighbourRight = topLeftNeighbours.getFirst();
        final Integer neighbourDown = topLeftNeighbours.get(1);
        // Place these 3 ids
        placed.put(topLeft, new Position(0, 0));
        placed.put(neighbourRight, new Position(0, 1));
        placed.put(neighbourDown, new Position(1, 0));
        return placed;
    }

    private void placeByRectangleCompletion(final Map<Integer, Set<Integer>> connections, final Map<Integer, Position> placed) {
        // Rule 1: place nodes with 2+ placed neighbours (rectangle completion)
        connections.forEach((id, neighbours) -> {
            if (placed.containsKey(id)) return; // already placed
            final List<Integer> placedNeighbours = neighbours.stream()
                    .filter(placed::containsKey)
                    .toList();
            if (placedNeighbours.size() < 2) return; // not enough placed neighbours
            final Position neighbour1 = placed.get(placedNeighbours.getFirst());
            final Position neighbour2 = placed.get(placedNeighbours.get(1));
            final Position anchorCandidate1 = new Position(neighbour1.r(), neighbour2.c());
            final Position anchorCandidate2 = new Position(neighbour2.r(), neighbour1.c());
            final Position anchor = placed.containsValue(anchorCandidate1) ? anchorCandidate1 : anchorCandidate2;
            final Position placement = new Position(neighbour1.r() + neighbour2.r() - anchor.r(), neighbour1.c() + neighbour2.c() - anchor.c());
            placed.put(id, placement);
        });
    }

    private void placeByNeighbourElimination(final Map<Integer, Set<Integer>> connections, final Map<Integer, Position> placed) {
        final Predicate<Position> isValidPosition = p -> p.r() >= 0 && p.c() >= 0;
        // Rule 2: for each placed node with exactly 1 unplaced neighbour, that neighbour must occupy the only free adjacent direction
        final Map<Integer, Position> newlyPlaced = new HashMap<>();
        placed.forEach((id, pos) -> {
            final List<Integer> unplacedNeighbours = connections.get(id).stream()
                    .filter(n -> !placed.containsKey(n))
                    .toList();
            if (unplacedNeighbours.size() != 1) return;
            final int candidate = unplacedNeighbours.getFirst();
            // Find which adjacent position around pos is not taken by any placed neighbour
            final Set<Position> takenPositions = connections.get(id).stream()
                    .filter(placed::containsKey)
                    .map(placed::get)
                    .collect(Collectors.toSet());
            final List<Position> freePositions = pos.adjacent().stream()
                    .filter(p -> !takenPositions.contains(p))
                    .filter(isValidPosition)
                    .toList();
            if (freePositions.size() == 1) {
                newlyPlaced.put(candidate, freePositions.getFirst());
            }
        });
        placed.putAll(newlyPlaced);
    }

    private Grid<Integer> toGrid(final Map<Integer, Position> placed) {
        final int gridSize = placed.values().stream()
                .mapToInt(Position::r)
                .max()
                .orElseThrow(() -> new RuntimeException("Cannot determine grid size"));

        final Integer[][] data = new Integer[gridSize + 1][gridSize + 1];
        placed.forEach((id, pos) -> data[pos.r()][pos.c()] = id);
        return new Grid<>(data);
    }
}
