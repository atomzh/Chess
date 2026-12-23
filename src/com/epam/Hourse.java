package com.epam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Hourse {
    private static final int[][] MOVES = {{-2,1},{-2,-1},{2,1},{2,-1},{1,2},{-1,2},{1,-2},{-1,-2}};

    private final int n;
    private final int[][] board;
    private final int width;
    private final int height;
    private final int startX;
    private final int startY;
    private final Random random = new Random(1);
    private boolean shuffleTies;
    private long visitsLeft;

    public Hourse(int width, int height, int x, int y) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("Board size must be positive: " + width + "x" + height);
        }
        if (x < 1 || x > width || y < 1 || y > height) {
            throw new IllegalArgumentException("Start (" + x + "," + y + ") is outside the board " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.startX = x - 1;
        this.startY = y - 1;
        n = width * height;
        board = new int[width][height];
    }

    public void getResult() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                System.out.print(" {" + board[i][j] + "}");
            }
            System.out.println();
        }
    }

    /**
     * Finds a knight's tour and prints its steps.
     *
     * @return false if no tour exists from the start cell; the board is then left empty
     */
    public boolean startWorking() {
        // Every move changes the cell colour, so on a board with an odd number of cells
        // a tour can only start on the more frequent colour.
        boolean wrongColour = n % 2 == 1 && (startX + startY) % 2 == 1;
        if (wrongColour || !findTour()) {
            System.out.println("No tour exists from " + startX + " " + startY);
            return false;
        }
        printSteps();
        return true;
    }

    /**
     * Repeats the search with a growing limit on visited positions, because one unlucky early
     * choice can make a single search last practically forever. A search that ends before
     * reaching its limit has tried everything, so its negative answer is final.
     */
    private boolean findTour() {
        for (long limit = 10L * n; ; limit *= 2) {
            for (int[] column : board) {
                Arrays.fill(column, 0);
            }
            visitsLeft = limit;
            if (visit(startX, startY, 1)) {
                return true;
            }
            if (visitsLeft > 0) {
                return false;
            }
            shuffleTies = true;
        }
    }

    private boolean visit(int x, int y, int step) {
        if (visitsLeft == 0) {
            return false;
        }
        visitsLeft--;
        board[x][y] = step;
        if (step == n) {
            return true;
        }
        if (isHopeless(x, y)) {
            board[x][y] = 0;
            return false;
        }
        for (int[] next : nextSteps(x, y)) {
            if (visit(next[0], next[1], step + 1)) {
                return true;
            }
        }
        board[x][y] = 0;
        return false;
    }

    /**
     * A free cell with a single way in can only be the last one, so two such cells,
     * or one cell with no way in, rule out a tour. (x, y) is the knight's position.
     */
    private boolean isHopeless(int x, int y) {
        int lastCells = 0;
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (board[i][j] != 0) {
                    continue;
                }
                int ways = stepFinder(i, j);
                if (Math.abs((i - x) * (j - y)) == 2) {
                    ways++;
                }
                if (ways == 0 || (ways == 1 && ++lastCells > 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Free cells reachable from (x, y) as {x, y, onward moves}, fewest onward moves first
     * (Warnsdorff's rule), ties broken by the greater distance from the board centre
     * or, in repeated searches, at random.
     */
    private List<int[]> nextSteps(int x, int y) {
        List<int[]> result = new ArrayList<>();
        for (int[] move : MOVES) {
            int nextX = x + move[0];
            int nextY = y + move[1];
            if (isFree(nextX, nextY)) {
                result.add(new int[]{nextX, nextY, stepFinder(nextX, nextY)});
            }
        }
        Comparator<int[]> order = Comparator.comparingInt(s -> s[2]);
        if (shuffleTies) {
            Collections.shuffle(result, random);
        } else {
            order = order.thenComparingInt(s -> -distanceFromCentre(s[0], s[1]));
        }
        result.sort(order);
        return result;
    }

    /** Number of free cells reachable from (x, y). */
    public int stepFinder(int x, int y) {
        int quantityOfSteps = 0;
        for (int[] move : MOVES) {
            if (isFree(x + move[0], y + move[1])) {
                quantityOfSteps++;
            }
        }
        return quantityOfSteps;
    }

    private boolean isFree(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height && board[x][y] == 0;
    }

    private int distanceFromCentre(int x, int y) {
        int dx = 2 * x - (width - 1);
        int dy = 2 * y - (height - 1);
        return dx * dx + dy * dy;
    }

    private void printSteps() {
        int[][] path = new int[n][];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                path[board[i][j] - 1] = new int[]{i, j};
            }
        }
        for (int i = 0; i < n; i++) {
            System.out.println((i + 1) + ") " + path[i][0] + " " + path[i][1] + " | ");
        }
    }
}
