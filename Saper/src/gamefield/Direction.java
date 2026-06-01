package gamefield;

public class Direction {
    private final int _hours;

    private Direction(int hours) {
        hours = hours % 12;
        if (hours < 0) { hours += 12; }
        _hours = hours;
    }

    public static Direction north() { return new Direction(0); }
    public static Direction south() { return new Direction(6); }
    public static Direction east() { return new Direction(3); }
    public static Direction west() { return new Direction(9); }
    public static Direction northeast() { return new Direction(1); }
    public static Direction northwest() { return new Direction(11); }
    public static Direction southeast() { return new Direction(5); }
    public static Direction southwest() { return new Direction(7); }

    public Direction clockwise() { return new Direction(this._hours + 3); }
    public Direction anticlockwise() { return new Direction(this._hours - 3); }
    public Direction opposite() { return new Direction(this._hours + 6); }

    @Override
    public boolean equals(Object other) {
        if (other == null || !(other instanceof Direction)) return false;
        return _hours == ((Direction) other)._hours;
    }

    @Override
    public int hashCode() {
        return 53 * 5 + this._hours;
    }

    public int getDx() {
        if (_hours == 1 || _hours == 3 || _hours == 5) return 1;
        if (_hours == 7 || _hours == 9 || _hours == 11) return -1;
        return 0;
    }

    public int getDy() {
        if (_hours == 1 || _hours == 11 || _hours == 0) return -1;
        if (_hours == 5 || _hours == 6 || _hours == 7) return 1;
        return 0;
    }
}