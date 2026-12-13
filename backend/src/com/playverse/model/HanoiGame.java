package com.playverse.model;

import java.util.List;

/** Each tower lists disk sizes from bottom to top. */
public record HanoiGame(String id, int disks, List<List<Integer>> towers, int moves) {
    public boolean won() { return towers.get(2).size() == disks; }
    public int minimumMoves() { return (1 << disks) - 1; }
}
