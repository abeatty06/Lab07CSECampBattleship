public enum CellState {
    BLANK,   // no ship, not fired at
    SHIP,    // ship present, not hit yet
    HIT,     // ship cell that has been hit
    MISS     // fired at, no ship
}
