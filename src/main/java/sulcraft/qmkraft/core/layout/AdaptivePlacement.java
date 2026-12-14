package sulcraft.qmkraft.core.layout;

import java.util.List;

public final class AdaptivePlacement {

    private AdaptivePlacement() {}

    public record Rect(int x, int y, int width, int height) {

        public int right() {
            return x + width;
        }

        public int bottom() {
            return y + height;
        }

        public boolean contains(double px, double py) {
            return px >= x && px < right()
                && py >= y && py < bottom();
        }

        public boolean intersects(Rect other, int gap) {
            return x < other.right() + gap
                && right() + gap > other.x()
                && y < other.bottom() + gap
                && bottom() + gap > other.y();
        }
    }

    public static boolean valid(
            Rect candidate,
            Rect area,
            List<Rect> occupied,
            int gap) {

        if (candidate.width() <= 0
                || candidate.height() <= 0
                || candidate.x() < area.x()
                || candidate.y() < area.y()
                || candidate.right() > area.right()
                || candidate.bottom() > area.bottom())
            return false;

        for (Rect obstacle : occupied) {
            if (candidate.intersects(obstacle, gap))
                return false;
        }

        return true;
    }

    public static Rect place(
            Rect preferred,
            Rect previous,
            Rect area,
            List<Rect> occupied,
            int gap) {

        if (valid(preferred, area, occupied, gap))
            return preferred;

        if (previous != null
                && previous.width() == preferred.width()
                && previous.height() == preferred.height()
                && valid(previous, area, occupied, gap))
            return previous;

        Rect best = null;
        long bestDistance = Long.MAX_VALUE;

        // Search obstacle edges rather than every screen pixel.
        var xs = new java.util.TreeSet<Integer>();
        var ys = new java.util.TreeSet<Integer>();

        xs.add(area.x());
        xs.add(area.right() - preferred.width());
        ys.add(area.y());
        ys.add(area.bottom() - preferred.height());

        xs.add(Math.max(area.x(), Math.min(
            preferred.x(),
            area.right() - preferred.width()
        )));

        ys.add(Math.max(area.y(), Math.min(
            preferred.y(),
            area.bottom() - preferred.height()
        )));

        for (Rect obstacle : occupied) {
            xs.add(obstacle.x() - gap - preferred.width());
            xs.add(obstacle.right() + gap);
            ys.add(obstacle.y() - gap - preferred.height());
            ys.add(obstacle.bottom() + gap);
        }

        for (int x : xs) {
            for (int y : ys) {
                Rect candidate = new Rect(
                    x, y,
                    preferred.width(),
                    preferred.height()
                );

                if (!valid(candidate, area, occupied, gap))
                    continue;

                long dx = (long) x - preferred.x();
                long dy = (long) y - preferred.y();
                long distance = dx * dx + dy * dy;

                if (distance < bestDistance) {
                    best = candidate;
                    bestDistance = distance;
                }
            }
        }

        return best;
    }
}
