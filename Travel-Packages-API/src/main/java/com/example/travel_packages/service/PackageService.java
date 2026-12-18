
package com.example.travel_packages.service;

import com.example.travel_packages.model.TravelPackage;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class PackageService {

    private final List<TravelPackage> packages = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong(1);

    private final Set<String> fields = Set.of(
        "name", "destination", "category",
        "pricePerPerson", "durationDays", "includesFlight"
    );

    private void validate(Map<String, Object> body, boolean partial) {
        if (body == null) throw new IllegalArgumentException("Invalid body");

        if (partial && body.keySet().stream().noneMatch(fields::contains))
            throw new IllegalArgumentException("No recognised fields");

        if (!partial && !body.keySet().containsAll(fields))
            throw new IllegalArgumentException("All fields are required");

        if (body.containsKey("name")) {
            if (!(body.get("name") instanceof String s))
                throw new IllegalArgumentException("Invalid name");
            String v = s.trim();
            if (v.length() < 3 || v.length() > 60)
                throw new IllegalArgumentException("Invalid name");
            body.put("name", v);
        }

        if (body.containsKey("destination")) {
            if (!(body.get("destination") instanceof String s))
                throw new IllegalArgumentException("Invalid destination");
            String v = s.trim();
            if (v.length() < 2 || v.length() > 40)
                throw new IllegalArgumentException("Invalid destination");
            body.put("destination", v);
        }

        if (body.containsKey("category")) {
            Object v = body.get("category");
            if (!(v instanceof String) ||
                !Set.of("Beach", "Hill", "Heritage",
                "Adventure", "Pilgrimage").contains(v))
                throw new IllegalArgumentException("Invalid category");
        }

        if (body.containsKey("pricePerPerson")) {
            Object v = body.get("pricePerPerson");
            if (!(v instanceof Number n) ||
                !Double.isFinite(n.doubleValue()) ||
                n.doubleValue() <= 0 || n.doubleValue() > 200000)
                throw new IllegalArgumentException("Invalid pricePerPerson");
        }

        if (body.containsKey("durationDays")) {
            Object v = body.get("durationDays");
            if (!(v instanceof Number n) ||
                n.doubleValue() != n.intValue() ||
                n.intValue() < 1 || n.intValue() > 60)
                throw new IllegalArgumentException("Invalid durationDays");
        }

        if (body.containsKey("includesFlight") &&
            !(body.get("includesFlight") instanceof Boolean))
            throw new IllegalArgumentException("Invalid includesFlight");
    }

    private TravelPackage createObject(Long id, Map<String, Object> b) {
        return new TravelPackage(
            id,
            (String) b.get("name"),
            (String) b.get("destination"),
            (String) b.get("category"),
            ((Number) b.get("pricePerPerson")).doubleValue(),
            ((Number) b.get("durationDays")).intValue(),
            (Boolean) b.get("includesFlight")
        );
    }

    private Map<String, Object> toMap(TravelPackage p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("name", p.getName());
        m.put("destination", p.getDestination());
        m.put("category", p.getCategory());
        m.put("pricePerPerson", p.getPricePerPerson());
        m.put("durationDays", p.getDurationDays());
        m.put("includesFlight", p.isIncludesFlight());
        return m;
    }

    public Map<String, Object> create(Map<String, Object> body) {
        validate(body, false);
        TravelPackage p = createObject(counter.getAndIncrement(), body);
        packages.add(p);
        return toMap(p);
    }

    public Map<String, Object> getOne(String id) {
        return packages.stream()
            .filter(p -> String.valueOf(p.getId()).equals(id))
            .findFirst().map(this::toMap)
            .orElseThrow(() -> new NoSuchElementException("Record not found"));
    }

    private TravelPackage find(String id) {
        return packages.stream()
            .filter(p -> String.valueOf(p.getId()).equals(id))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("Record not found"));
    }

    public Map<String, Object> replace(String id, Map<String, Object> body) {
        TravelPackage old = find(id);
        validate(body, false);
        TravelPackage updated = createObject(old.getId(), body);
        packages.set(packages.indexOf(old), updated);
        return toMap(updated);
    }

    public Map<String, Object> patch(String id, Map<String, Object> body) {
        TravelPackage old = find(id);
        validate(body, true);

        Map<String, Object> merged = toMap(old);
        for (String key : fields) {
            if (body.containsKey(key)) merged.put(key, body.get(key));
        }

        validate(merged, false);
        TravelPackage updated = createObject(old.getId(), merged);
        packages.set(packages.indexOf(old), updated);
        return toMap(updated);
    }

    public void delete(String id) {
        packages.remove(find(id));
    }

    public Map<String, Object> list(Map<String, String> q) {

        int page = positiveInt(q.get("page"), 1, Integer.MAX_VALUE);
        int limit = positiveInt(q.get("limit"), 10, 50);

        String search = q.getOrDefault("search", "").trim();
        String category = q.get("category");
        String flight = q.get("includesFlight");
        Double min = queryNumber(q.get("minPricePerPerson"));
        Double max = queryNumber(q.get("maxPricePerPerson"));

        if (category != null &&
            !Set.of("Beach", "Hill", "Heritage",
            "Adventure", "Pilgrimage").contains(category))
            throw new IllegalArgumentException("Invalid category");

        if (flight != null && !flight.equals("true") && !flight.equals("false"))
            throw new IllegalArgumentException("Invalid includesFlight");

        String sort = q.get("sort");
        
if (sort != null && !Set.of("name", "priceperperson",
        "durationdays").contains(sort.toLowerCase()))
    throw new IllegalArgumentException("Invalid sort");

        String order = q.getOrDefault("order", "asc");
        if (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc"))
            throw new IllegalArgumentException("Invalid order");

        List<TravelPackage> result = new ArrayList<>(packages);

        if (category != null)
            result.removeIf(p -> !p.getCategory().equals(category));

        if (flight != null)
            result.removeIf(p -> p.isIncludesFlight() != Boolean.parseBoolean(flight));

        if (min != null)
            result.removeIf(p -> p.getPricePerPerson() < min);

        if (max != null)
            result.removeIf(p -> p.getPricePerPerson() > max);

        if (min != null && max != null && min > max)
            result.clear();

        if (!search.isEmpty()) {
            String s = search.toLowerCase();
            result.removeIf(p ->
                !p.getName().toLowerCase().contains(s) &&
                !p.getDestination().toLowerCase().contains(s));
        }

        if (sort != null) {
            Comparator<TravelPackage> comparator = switch (sort.toLowerCase()) {
                case "name" -> Comparator.comparing(
                    p -> p.getName().toLowerCase());
                case "priceperperson" ->
                    Comparator.comparingDouble(TravelPackage::getPricePerPerson);
                default ->
                    Comparator.comparingInt(TravelPackage::getDurationDays);
            };

            if (order.equalsIgnoreCase("desc"))
                comparator = comparator.reversed();

            result.sort(comparator);
        }

        int total = result.size();
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / limit);
        int start = (page - 1) * limit;

        List<Map<String, Object>> data = start >= total
            ? List.of()
            : result.subList(start, Math.min(start + limit, total))
                .stream().map(this::toMap).collect(Collectors.toList());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("data", data);
        response.put("page", page);
        response.put("limit", limit);
        response.put("total", total);
        response.put("totalPages", totalPages);

        return response;
    }

    private int positiveInt(String value, int defaultValue, int maximum) {
        if (value == null) return defaultValue;
        if (!value.matches("[0-9]+"))
            throw new IllegalArgumentException("Invalid pagination");
        try {
            int n = Integer.parseInt(value);
            if (n < 1 || n > maximum)
                throw new IllegalArgumentException("Invalid pagination");
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid pagination");
        }
    }

    private Double queryNumber(String value) {
        if (value == null) return null;
        try {
            double n = Double.parseDouble(value);
            if (!Double.isFinite(n))
                throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid price filter");
        }
    }
}
