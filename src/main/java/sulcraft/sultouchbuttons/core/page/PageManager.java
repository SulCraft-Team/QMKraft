package sulcraft.sultouchbuttons.core.page;

import java.util.*;

public final class PageManager {

    private final Map<String, List<String>> pages;
    private final Deque<String> history = new ArrayDeque<>();

    private String current = "home";

    public PageManager(Map<String, List<String>> definitions) {
        var copy = new LinkedHashMap<String, List<String>>();

        definitions.forEach((id, layers) ->
            copy.put(id, List.copyOf(layers))
        );

        copy.putIfAbsent("home", List.of());
        pages = Map.copyOf(copy);
    }

    public String current() {
        return current;
    }

    public Set<String> activeLayers() {
        return Set.copyOf(pages.get(current));
    }

    public String parent() {
        int slash = current.lastIndexOf('/');

        return slash < 0
            ? "home"
            : current.substring(0, slash);
    }

    public boolean canNavigate(String target) {
        if (target == null) return false;

        return switch (target) {
            case "@back" -> !history.isEmpty();
            case "@parent" ->
                !current.equals("home")
                && pages.containsKey(parent());
            default -> pages.containsKey(target)
                && !current.equals(target);
        };
    }

    public boolean navigate(String target) {
        if (!canNavigate(target)) return false;

        if ("@back".equals(target)) {
            current = history.removeLast();
            return true;
        }

        String next = "@parent".equals(target)
            ? parent()
            : target;

        history.addLast(current);

        // Bound navigation history.
        if (history.size() > 128) {
            history.removeFirst();
        }

        current = next;
        return true;
    }
}
